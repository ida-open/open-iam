"""Lokaler Start von make e2e-embedded unter dem gemeinsamen Rechnerbudget."""
import argparse
import errno
import fcntl
import functools
import json
import os
import re
import signal
import subprocess as sp
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "0239"))
from budget import EMBEDDED, GIB, admit, capacity, demand, owner, read_slot, reserve

CONTROL = (100, GIB // 4)
# Kopplung: --memory und --cpus in tools/repo/durchstich-schema.sh und DerivedSchemaProbe.kt.
GENERATOR = (100, 3 * GIB // 8)
ONE = [(300, 3 * GIB), *EMBEDDED[1:], GENERATOR, CONTROL]
TWO = [(600, 3 * GIB), *EMBEDDED[1:], *EMBEDDED[1:], GENERATOR, GENERATOR, CONTROL]
ROOT = Path(__file__).resolve().parents[5]
STATE = Path(os.environ["XDG_RUNTIME_DIR"]) / "adr239-host"
REPORT = ROOT / "build/e2e/embedded/durchstichTest"
PROFILE = STATE / "embedded.proof"
SOURCES = "referenzanwendung/src/durchstich"
KOTLIN = "kotlin/io/github/pt9912/openiam/referenzanwendung/"
# Dateien, die den Lauf starten, seine Dienste beschreiben oder ihn überwachen.
BOUND = ("tools/repo/durchstich.sh", "tools/repo/durchstich-schema.sh", "tools/repo/e2e-lauf.sh",
         "tools/repo/gradle.sh", "gradle.properties", "build-logic/src/main/kotlin/openiam.library.gradle.kts",
         "referenzanwendung/build.gradle.kts", "referenzanwendung/compose.yaml",
         "referenzanwendung/compose-archive.yaml", SOURCES + "/" + KOTLIN + "EmbeddedInventory.kt",
         "referenzanwendung/src/test/" + KOTLIN + "EmbeddedResultCheck.kt",
         "docs/plan/adr/belege/0239/budget.py", "docs/plan/adr/belege/0241/embedded.py")
# Merkmale einer Datei des Quellsatzes, die einen Dienst startet oder die Gruppe einrichtet.
MARKS = ('"docker"', "openiam.embedded")
# Kopplung: excludeTags von durchstichTest in referenzanwendung/build.gradle.kts.
EXCLUDED = ('@Tag("keycloak")', '@Tag("ganzer-weg")')


class Violation(RuntimeError):
    """Verstoß gegen Isolation, Grenzen, Speicher oder Abbau. Im Lauf mit zwei Gruppen erlischt damit die Freigabe."""


def call(*args):
    return sp.check_output(args, timeout=30, text=True, cwd=ROOT).strip()


def select(held, total, available, parallel, trial, waiting):
    budget = (0, total - 2 * GIB)
    free = available - 2 * GIB
    minimum = TWO if trial else ONE
    if budget[1] < demand(minimum)[1]:
        raise RuntimeError(f"RAM-Fehlbedarf {demand(minimum)[1] - budget[1]} Bytes")
    if waiting:
        return None
    if parallel and admit(held, TWO, budget, free):
        return TWO
    if not trial and admit(held, ONE, budget, free):
        return ONE
    return None


def clean():
    return not call("git", "status", "--porcelain", "--", ".", ":(exclude)stempel")


def digest():
    script = "tools/harness/working-tree-hash.sh"
    return "sha256:" + sp.check_output(["bash", script], timeout=600, text=True, cwd=ROOT).strip()


def profile(cpu, ram):
    """Eingänge der Freigabe, je Datei ihre Git-Objektkennung an HEAD."""
    patterns = [part for mark in MARKS for part in ("-e", mark)]
    found = [row.split(":", 1)[1] for row in
             call("git", "grep", "-lF", *patterns, "HEAD", "--", SOURCES).splitlines()]
    services = [path for path in found if not any(tag in call("git", "show", "HEAD:" + path) for tag in EXCLUDED)]
    rows = [row.split("\t", 1) for row in call("git", "ls-tree", "HEAD", "--", *BOUND, *services).splitlines()]
    return dict(cpu=cpu, ram=ram, parts=[list(part) for part in TWO], boot=owner(os.getpid())[2],
                target=call("make", "-n", "--no-print-directory", "e2e-embedded"),
                **{path: entry for entry, path in rows})


def deviations(cpu, ram):
    """Abweichungen vom Stand der Freigabe. Eine leere Liste heißt: Die Freigabe gilt."""
    if not PROFILE.exists():
        return ["kein Freigabelauf"]
    proof, current = json.loads(PROFILE.read_text()), profile(cpu, ram)
    changed = [key for key in sorted(proof.keys() | current.keys()) if proof.get(key) != current.get(key)]
    return changed + ([] if clean() else ["geänderter Arbeitsbaum"])


def waiting(held, slots, total, available, trial, busy):
    """Art und Text des Grundes beim Warten."""
    if busy:
        return "Platz", "belegter Platz " + ", ".join(sorted(path.stem for path in slots))
    needed = demand(TWO if trial else ONE)[1]
    free = min(available, total - sum(row[1] for row in held)) - 2 * GIB
    if free < needed:
        return "Speicher", f"zu wenig Speicher, Bedarf {needed} Bytes, Bestand nach Reserve {free} Bytes"
    return "Vorrang", "vorrangiger Abschluss"


def book(name, mode, closure, control=False):
    trial = mode in ("trial", "abort")
    queue = STATE / (name + ".waiting")
    identity = owner(os.getpid())
    started = time.monotonic()
    shown = None
    try:
        while True:
            with (STATE / "lock").open("a") as lock:
                fcntl.flock(lock, fcntl.LOCK_EX)
                if closure and not queue.exists():
                    queue.write_text(json.dumps(identity))
                pending = False
                for entry in STATE.glob("*.waiting"):
                    who = json.loads(entry.read_text())
                    try:
                        active = owner(who[0]) == who
                    except (FileNotFoundError, ProcessLookupError, ValueError):
                        active = False
                    if not active:
                        entry.unlink()
                    elif entry != queue:
                        pending = True
                # Weitere E2E-Profile benötigen einen eigenen Paarbeleg.
                slots = list(STATE.glob("*.json"))
                held = [read_slot(path) for path in slots]
                busy = any(json.loads(path.read_text()).get("kind") != "check" for path in slots)
                cpu, ram, available = capacity()
                changed = deviations(cpu, ram)
                parallel = trial or (mode == "auto" and not control and not changed)
                parts = select(held, ram, available, parallel, trial, busy or (pending and not closure))
                if parts:
                    with (STATE / (name + ".json")).open("x") as stream:
                        json.dump(dict(owner=identity, limits=demand(parts), kind="embedded"), stream)
                    reason = ("Versuch" if trial else "Freigabe" if parts == TWO else
                              "Kontrolle nach rotem Lauf" if control else "Kontrolle" if mode == "serial" else
                              "keine Freigabe: " + ", ".join(changed) if changed else "RAM")
                    print("Profil", reason, parts, "Wartezeit_s", round(time.monotonic() - started, 3),
                          "RAM", ram, "verfügbar", available, "belegt", held, flush=True)
                    return parts
                kind, text = waiting(held, slots, ram, available, trial, busy)
                if kind != shown:
                    print("WARTEN:", text, flush=True)
                    shown = kind
            time.sleep(3)
    finally:
        with (STATE / "lock").open("a") as lock:
            fcntl.flock(lock, fcntl.LOCK_EX)
            queue.unlink(missing_ok=True)


def metadata():
    try:
        return dict(line.split("\t", 1) for line in (REPORT / "lauf.tsv").read_text().splitlines() if "\t" in line)
    except FileNotFoundError:
        return {}


def vanishing(reader):
    """Meldet einen beendeten Prozess und seine entfernte Kontrollgruppe einheitlich als FileNotFoundError."""
    @functools.wraps(reader)
    def read(*args):
        try:
            return reader(*args)
        except OSError as error:
            # Endet der Prozess zwischen Öffnen und Lesen, meldet der Kernel ESRCH oder ENODEV.
            if error.errno in (errno.ESRCH, errno.ENODEV):
                raise FileNotFoundError(error.errno, str(error)) from error
            raise
    return read


@vanishing
def scope_of(pid):
    relative = Path(f"/proc/{pid}/cgroup").read_text().strip().split("::")[1].lstrip("/")
    return Path("/sys/fs/cgroup") / relative


@vanishing
def sample(path, limits):
    cpu, ram = limits
    quota, period = (path / "cpu.max").read_text().split()
    if ((path / "memory.max").read_text().strip() != str(ram) or quota == "max"
            or int(quota) * 100 != cpu * int(period)):
        raise Violation(f"Abweichendes Limit für {path}")
    stat = dict(line.split() for line in (path / "cpu.stat").read_text().splitlines())
    events = dict(line.split() for line in (path / "memory.events").read_text().splitlines())
    if int(events["oom_kill"]):
        raise Violation(f"Speicherabbruch in {path}")
    return dict(peak=int((path / "memory.peak").read_text()), cpu_us=int(stat["usage_usec"]),
                throttle_us=int(stat["throttled_usec"]))


def resources(run):
    if call("docker", "ps", "-aq", "--filter", "label=openiam.embedded=" + run):
        return {"schema-generator"}
    result = set()
    for kind in ("container", "network", "volume"):
        rows = call("docker", kind, "ls", *(["-a"] if kind == "container" else []),
                    "--filter", "label=com.docker.compose.project",
                    "--format", '{{.Label "com.docker.compose.project"}}' if kind == "container" else "{{.Name}}")
        for row in rows.splitlines():
            project = row.split("_", 1)[0]
            if re.fullmatch(re.escape(run) + r"(?:-g2)?(?:-iam-[0-9a-f]{8})?", project):
                result.add(project)
    return result


def generator_ids(complete=False):
    ids = set()
    for path in (REPORT / "generators").glob("*"):
        value = path.read_text().strip()
        if not re.fullmatch("[0-9a-f]{64}", value) or value in ids:
            if complete:
                raise RuntimeError("Fehlende oder doppelte Generator-ID: " + path.name)
            continue
        ids.add(value)
    return ids


def inspect_generators(run, groups, stats, finished):
    active = 0
    for generator in generator_ids() - finished:
        try:
            item = json.loads(call("docker", "inspect", generator))[0]
            if item["Config"]["Labels"].get("openiam.embedded") != run:
                raise RuntimeError("Fremder Schemagenerator")
            pid = item["State"]["Pid"]
            if pid:
                active += 1
                stats["schema-" + generator] = sample(scope_of(pid), GENERATOR)
            if item["State"]["OOMKilled"]:
                raise Violation("Speicherabbruch " + generator)
        except (FileNotFoundError, sp.CalledProcessError):
            if generator not in call("docker", "ps", "-q", "--no-trunc").split():
                finished.add(generator)
    if active > groups:
        raise Violation("Zu viele gleichzeitige Generatoren")


def inspect_services(run, groups, stats):
    ids = call("docker", "ps", "-q", "--filter", "name=^/" + run + "-").split()
    if not ids:
        return
    try:
        rows = json.loads(call("docker", "inspect", *ids))
    except sp.CalledProcessError:
        if set(ids) <= set(call("docker", "ps", "-q").split()):
            raise
        return
    allocations = [list(EMBEDDED[1:]) for _ in range(groups)]
    current = [set() for _ in range(groups)]
    for row in rows:
        project = row["Config"]["Labels"]["com.docker.compose.project"]
        group = int(project.startswith(run + "-g2"))
        host = row["HostConfig"]
        limits = (host["NanoCpus"] // 10_000_000, host["Memory"])
        if limits not in allocations[group]:
            raise Violation(f"Dienst mit fremden Grenzen oder über der vorgesehenen Zahl: {row['Name']} {limits}")
        allocations[group].remove(limits)
        if row["State"]["OOMKilled"]:
            raise Violation("Speicherabbruch " + row["Name"])
        try:
            stats[row["Name"]] = sample(scope_of(row["State"]["Pid"]), limits)
        except FileNotFoundError:
            continue
        net = row["NetworkSettings"]
        current[group].update(("file", m["Source"]) for m in row["Mounts"] if m["RW"] and m["Source"])
        current[group].update(("net", n["NetworkID"]) for n in net["Networks"].values() if n["NetworkID"])
        current[group].update(("port", b["HostPort"]) for items in net["Ports"].values() for b in items or [])
    if groups == 2 and current[0] & current[1]:
        raise Violation("Gemeinsam genutzte Testressource")


def stop(proc):
    if proc.poll() is None:
        os.killpg(proc.pid, signal.SIGTERM)
        try:
            proc.wait(timeout=45)
        except sp.TimeoutExpired as error:
            raise Violation("Target endet nach dem Stopp nicht") from error


def check_samples(stats, run, groups):
    if "build" not in stats or "control" not in stats:
        raise RuntimeError("Messung des Build- oder Steuerungsprozesses fehlt")
    generators = generator_ids(complete=True)
    if len(generators) < 2 or any("schema-" + key not in stats for key in generators):
        raise RuntimeError("Messung des Schemagenerators fehlt")
    for group in range(groups):
        project = "/" + run + ("-g2" if group else "")
        if project + "-postgres-1" not in stats:
            raise RuntimeError("Messung von PostgreSQL fehlt: " + project)
    archives = {"/" + path.name + "-archive-1" for path in (REPORT / "archives").glob("*")}
    if not archives or not archives.issubset(stats):
        raise RuntimeError("Messung des Archivs fehlt")


def monitor(proc, unit, parts, previous, mode, begun):
    """Überwacht das Target. [begun] erhält einen Eintrag, sobald die Einrichtung der zweiten Umgebung beginnt."""
    run, stats = None, {}
    finished = set()
    next_check = 0
    aborted = False
    interrupted_worker = None
    continuation = 0
    started = time.monotonic()
    control = scope_of("self")
    path = control.parent / (unit + ".scope")
    while proc.poll() is None:
        work = STATE / (unit + ".work")
        if not begun and work.exists() and (Path(work.read_text().strip() or "/dev/null") / "2" / "project").exists():
            begun.append(unit)
        try:
            stats["build"] = sample(path, parts[0])
        except FileNotFoundError:
            pass
        current = metadata().get("runId")
        if current and current != previous and re.fullmatch(r"openiam-durchstich-\d+-\d+", current):
            if run and run != current:
                raise RuntimeError("Geänderte Laufkennung")
            run = current
            groups = 2 if parts == TWO else 1
            inspect_generators(run, groups, stats, finished)
            if time.monotonic() >= next_check:
                inspect_services(run, groups, stats)
                next_check = time.monotonic() + 1
            if mode == "abort" and not aborted:
                work = STATE / (unit + ".work")
                if work.exists() and work.read_text().strip():
                    group = Path(work.read_text().strip()) / "1"
                    journal = group / "events"
                    other = group.parent / "2" / "events"
                    if all(p.exists() and "start\t" in p.read_text() for p in (journal, other)):
                        pid = int((group / "pid").read_text())
                        if scope_of(pid) != path:
                            raise RuntimeError("Testprozess außerhalb des eigenen Scopes")
                        other_pid = int((other.parent / "pid").read_text())
                        if pid == other_pid or scope_of(other_pid) != path:
                            raise RuntimeError("Fehlender zweiter Testprozess")
                        interrupted_worker = pid
                        print("Abbruchprobe: beende Fork", pid, "neben", other_pid, flush=True)
                        before_abort = other.read_text().count("pass\t")
                        killed_at = time.monotonic()
                        os.kill(pid, signal.SIGTERM)
                        aborted = True
            if mode == "abort" and aborted:
                if time.monotonic() - killed_at > 90:
                    raise RuntimeError("Kein Fortschritt nach Abbruch des ersten Forks")
                if not Path(f"/proc/{interrupted_worker}").exists() and other.exists():
                    completed = other.read_text().count("pass\t")
                    if completed > before_abort:
                        if scope_of(other_pid) != path:
                            raise RuntimeError("Fremder zweiter Testprozess")
                        print("Zweiter Fork arbeitet weiter:", before_abort, "auf", completed, flush=True)
                        continuation = completed - before_abort
                        stop(proc)
        try:
            proc.wait(timeout=0.25)
        except sp.TimeoutExpired:
            pass
    stats["control"] = sample(control, CONTROL)
    elapsed = time.monotonic() - started
    print("Prozesszeit_s", round(elapsed, 2), "Exit", proc.returncode, "Messung", stats, flush=True)
    if not run or "build" not in stats:
        raise RuntimeError("Lauf oder Scope nicht beobachtet")
    if mode == "abort":
        if not continuation or proc.returncode in (0, 124) or metadata().get("exit") == "0":
            raise RuntimeError("Fehlgeschlagene Abbruchprobe")
    elif proc.returncode or "exit" in metadata():
        raise RuntimeError("Embedded-Lauf fehlgeschlagen")
    else:
        check_samples(stats, run, 2 if parts == TWO else 1)
    return dict(run=run, metadata=metadata(), elapsed=elapsed, metrics=stats,
                interrupted=interrupted_worker, continuation=continuation)


def check_cleanup(name, current, previous):
    scope = scope_of("self").parent / (name + ".scope") / "cgroup.events"
    work = STATE / (name + ".work")
    for _ in range(50):
        try:
            if "populated 1" not in vanishing(scope.read_text)():
                break
        except FileNotFoundError:
            break
        time.sleep(0.1)
    else:
        raise Violation("Scope belegt, Reservierung bleibt bestehen: " + name)
    if work.exists() and Path(work.read_text().strip()).exists():
        raise Violation("Arbeitsverzeichnis belegt, Reservierung bleibt bestehen: " + name)
    if current and current != previous and resources(current):
        raise Violation("Reste der Testumgebung, Reservierung bleibt bestehen: " + name)
    work.unlink(missing_ok=True)


def publish(result):
    if metadata() != result["metadata"] or "exit" in result["metadata"]:
        raise RuntimeError("Geänderter Laufnachweis")
    with (REPORT / "lauf.tsv").open("a") as stream:
        stream.write("exit\t0\n")
    result["metadata"]["exit"] = "0"


def run(mode, closure):
    sample(scope_of("self"), CONTROL)
    return execute(mode, closure)


def require_control(state):
    """Vermerkt am Laufnachweis, dass der nächste Aufruf an diesem Stand die serielle Kontrolle ist."""
    current = metadata().get("artifactDigest")
    if current not in (None, state):
        return
    REPORT.mkdir(parents=True, exist_ok=True)
    with (REPORT / "lauf.tsv").open("a") as stream:
        stream.write(("" if current else f"artifactDigest\t{state}\n") + "kontrolle\toffen\n")


def settle(parts, control, failures, begun):
    """Entscheidet über Freigabe und Kontrolle, solange der Platz noch belegt ist."""
    if control:
        if failures:
            require_control(control)
        elif metadata().get("artifactDigest") == control:
            PROFILE.unlink(missing_ok=True)
            print("Freigabe erloschen: Fehler nur im Parallelbetrieb", flush=True)
    elif parts == TWO and any(isinstance(error, Violation) for error in failures):
        PROFILE.unlink(missing_ok=True)
        print("Freigabe erloschen:", *failures, flush=True)
    elif parts == TWO and begun and failures and all(isinstance(error, Exception) for error in failures):
        require_control(metadata()["artifactDigest"])
        print("Der nächste Aufruf an diesem Stand ist die serielle Kontrolle", flush=True)


def execute(mode, closure):
    name = f"embedded-{os.getpid()}-{time.monotonic_ns()}"
    before = metadata()
    previous = before.get("runId")
    control = None
    if mode in ("auto", "serial") and "kontrolle" in before and before.get("artifactDigest") == digest():
        control = before["artifactDigest"]
    grant = STATE / (name + ".grant")
    used = STATE / (name + ".used")
    parts = book(name, mode, closure, control is not None)
    started = time.monotonic()
    proc = None
    begun, failures = [], []
    try:
        if mode == "abort":
            # Der neue Freigabelauf ersetzt die vorige Freigabe.
            PROFILE.unlink(missing_ok=True)
        (REPORT / "lauf.tsv").unlink(missing_ok=True)
        env = os.environ.copy()
        env.pop("OPENIAM_EMBEDDED_SLOT", None)
        env["OPENIAM_EMBEDDED_CONTROL"] = name
        if parts == TWO:
            grant.write_text(str(ROOT))
            env["OPENIAM_EMBEDDED_SLOT"] = name
            env["OPENIAM_EMBEDDED_LIMITS"] = ", ".join(map(str, demand(parts)))
        cpu, ram = parts[0]
        proc = sp.Popen(["systemd-run", "--user", "--scope", "-q", "--unit=" + name + ".scope",
                         "-p", f"CPUQuota={cpu}%", "-p", f"MemoryMax={ram}", "-p", "MemorySwapMax=0",
                         "timeout", "-k", "30s", "5400", "make", "e2e-embedded"],
                        cwd=ROOT, env=env, start_new_session=True)
        result = monitor(proc, name, parts, previous, mode, begun)
        if parts == TWO and not used.exists():
            raise RuntimeError("Gruppenfreigabe nicht eingelöst")
        if mode != "abort":
            result["cases"] = cases(REPORT)
            result["groups"] = len(list(REPORT.glob("group-*.tsv")))
            if result["groups"] != (2 if parts == TWO else 1):
                raise RuntimeError("Fehlender Gruppenbeleg")
    except BaseException as error:
        failures.append(error)
        raise
    finally:
        try:
            if proc:
                stop(proc)
            check_cleanup(name, metadata().get("runId"), previous)
        except BaseException as error:
            failures.append(error)
            raise
        finally:
            settle(parts, control, failures, begun)
        grant.unlink(missing_ok=True)
        if used.exists():
            used.rmdir()
        reserve(STATE, name, [], None, None, release=True)
    if mode != "abort":
        publish(result)
    result["elapsed"] = time.monotonic() - started
    print("Laufzeit_s", round(result["elapsed"], 2), flush=True)
    return result


def cases(report):
    import xml.etree.ElementTree as xml
    rows = []
    for path in (report / "junit").glob("*.xml"):
        for test in xml.parse(path).findall("./testcase"):
            if any(test.find(key) is not None for key in ("failure", "error", "skipped")):
                raise RuntimeError("Kein bestandener Test: " + test.attrib["name"])
            rows.append((test.attrib["classname"], test.attrib["name"]))
    identities = []
    for path in report.glob("group-*.tsv"):
        for line in path.read_text().splitlines():
            event, uid, owner_class, display, _ = line.split("\t")
            if event == "pass":
                identities.append((uid, owner_class, display))
    if sorted(rows) != sorted((c, name) for _, c, name in identities):
        raise RuntimeError("Fallprotokolle und JUnit-Berichte weichen ab")
    if len(set(uid for uid, _, _ in identities)) != len(identities):
        raise RuntimeError("Doppelte Fallidentität")
    if not rows:
        raise RuntimeError("Leere Testmenge")
    return sorted(identities)


def qualify():
    before = profile(*capacity()[:2])
    if not clean():
        raise RuntimeError("Geänderter Stand")
    commit = call("git", "rev-parse", "HEAD")
    results = {}
    for mode in ("abort", "trial", "serial"):
        result = run(mode, False)
        data = result["metadata"]
        if data.get("commit") != commit or data.get("sauber") != "ja":
            raise RuntimeError("Abweichender Stand")
        results[mode] = result
        evidence = ROOT / "build" / "embedded-profile"
        evidence.mkdir(exist_ok=True)
        (evidence / (mode + ".json")).write_text(json.dumps(result, indent=2))
    if len({r["metadata"]["artifactDigest"] for r in results.values()}) != 1:
        raise RuntimeError("Abweichende Eingänge")
    if results["serial"]["cases"] != results["trial"]["cases"]:
        raise RuntimeError("Abweichende Fälle")
    if not clean() or before != profile(*capacity()[:2]):
        raise RuntimeError("Geändertes Rechnerprofil")
    tmp = PROFILE.with_suffix(".tmp")
    tmp.write_text(json.dumps(before))
    tmp.replace(PROFILE)
    print("Freigabe:", len(results["trial"]["cases"]), "gleiche Fälle, Abbruch geprüft")



def interrupted(signum, frame):
    raise SystemExit(128 + signum)


def main():
    signal.signal(signal.SIGTERM, interrupted)
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mode", choices=["auto", "serial", "qualify"], default="auto", nargs="?")
    parser.add_argument("--closure", action="store_true")
    args = parser.parse_args()
    STATE.mkdir(mode=0o700, exist_ok=True)
    if os.environ.get("OPENIAM_DURCHSTICH_ABDECKUNG"):
        raise RuntimeError("Abdeckung über make durchstich-abdeckung ausführen")
    with (ROOT / ".cache-gradle" / "embedded.lock").open("a") as lock:
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        if args.mode == "qualify":
            qualify()
        else:
            run(args.mode, args.closure)


if __name__ == "__main__":
    main()
