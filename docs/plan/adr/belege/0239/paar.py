"""Lokale Messprobe für zwei eigene, frisch angelegte Worktrees. Keine Closure."""
import hashlib
import signal
import json
import os
import re
import subprocess as sp
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

from budget import GIB, EMBEDDED, KEYCLOAK, admit, capacity, demand, reserve
from vergleich import TASKS, groups

root = Path.cwd()
out = Path(sys.argv[1]).resolve()
out.mkdir(mode=0o700, parents=True, exist_ok=True)
trees = [root.parent / ("adr239-mix-" + letter) for letter in "ab"]
targets = {"e": ("e2e-embedded", EMBEDDED), "k": ("keycloak-e2e-embedded", KEYCLOAK)}
host = Path("/sys/fs/cgroup")
state = Path(os.environ["XDG_RUNTIME_DIR"]) / "adr239-host"
state.mkdir(mode=0o700, exist_ok=True)
host_cpu = 200
reserve_ram = 2 * GIB


def call(*args, cwd=None):
    return sp.check_output(args, cwd=cwd, text=True, timeout=30).strip()


def log(*fields):
    print(time.strftime("%FT%T%z"), *fields, flush=True)


def check_paths(paths):
    if len(set(p.resolve() for p in paths)) != len(paths):
        raise ValueError("geteilte Ablage")


def independent(left, right):
    if left.intersection(right):
        raise RuntimeError("Geteilte Ressource")


def negative():
    for parts in (EMBEDDED * 2, EMBEDDED + KEYCLOAK):
        ram = demand(parts)[1] + reserve_ram
        assert admit_pair(parts, 100, ram, ram)
        assert not admit_pair(parts, 3000, ram - 1, ram)
        assert not admit_pair(parts, 3000, ram, ram - 1)
        assert not admit_pair(parts + [(100, 1)], 3000, ram, ram)
    log("PASS Paarvorprüfung: CPU-Überbuchung, RAM-Budget, verfügbarer RAM und zusätzlicher Dienst")
    for kind in ("volume", "network", "port", "container"):
        try:
            independent({kind + ":1"}, {kind + ":1"})
        except RuntimeError:
            continue
        raise AssertionError(kind)
    try:
        check_paths([trees[0], trees[0] / "."])
    except ValueError:
        log("PASS Kollisionen: Worktree, Volume, Netz, Port, Container")
        return
    raise AssertionError("Worktree")


def objects(kind, project):
    args = {"container": ["ps", "-aq"], "volume": ["volume", "ls", "-q"],
            "network": ["network", "ls", "-q"]}[kind]
    return set(call("docker", *args, "--filter", "label=com.docker.compose.project=" + project).split())


def metrics(path):
    stat = dict(line.split() for line in (path / "cpu.stat").read_text().splitlines())
    events = dict(line.split() for line in (path / "memory.events").read_text().splitlines())
    return [int((path / "memory.peak").read_text()), int(stat["usage_usec"]),
            int(stat["throttled_usec"]), int(events["oom_kill"])]


def reports(tree):
    return (tree / "build/e2e/embedded").glob("*/lauf.tsv")


def reported_ids(tree, target):
    ids = set()
    for report in reports(tree):
        fields = dict(line.split("\t", 1) for line in report.read_text().splitlines() if "\t" in line)
        if fields.get("target") == target and fields.get("runId"):
            ids.add(fields["runId"])
    return ids


def results(tree, label, project):
    cases = []
    run_ids = set()
    for report in sorted(reports(tree)):
        fields = dict(line.split("\t", 1) for line in report.read_text().splitlines())
        if fields["target"] != targets[label[0]][0]:
            continue
        assert fields["commit"] == commit and fields["sauber"] in ("ja", "yes")
        assert fields["exit"] == "0" and fields["runId"] in project
        run_ids.add(fields["runId"])
        for xml in report.parent.glob("junit/TEST-*.xml"):
            for case in ET.parse(xml).iter("testcase"):
                outcome = [e.tag for e in case if e.tag in ("failure", "error", "skipped")]
                cases.append([report.parent.name, case.attrib["classname"], case.attrib["name"], outcome])
    tasks = {row[0] for row in cases}
    assert tasks == TASKS[label[0]] and len(run_ids) == len(tasks)
    assert cases and not any(row[-1] for row in cases)
    data = json.dumps(sorted(cases), ensure_ascii=False).encode()
    (out / (label + ".json")).write_bytes(data)
    log(label, "Fälle", len(cases), hashlib.sha256(data).hexdigest())


class Run:
    def __init__(self, label, tree, requested=None):
        if requested is None:
            requested = time.monotonic()
        self.label = label
        self.tree = tree
        self.target, self.parts = targets[label[0]]
        self.unit = "adr239-" + label + "-" + str(os.getpid())
        self.ports = set()
        self.projects = set()
        self.resources = set()
        self.samples = {}
        self.live = set()
        self.finished = False
        self.finishing = False
        self.aborted = False
        self.path = None
        self.base = ""
        self.previous = reported_ids(tree, self.target)
        self.seen = set()
        self.tmp = out / (label + "-tmp")
        self.tmp.mkdir(mode=0o700)
        assert call("git", "rev-parse", "HEAD", cwd=tree) == commit
        assert not call("git", "status", "--porcelain", "--", ".", ":(exclude)stempel", cwd=tree)
        cpu, ram, available = capacity()
        budget = (cpu, ram - reserve_ram)
        log(label, "CPU %", cpu, "Hostreserve %", host_cpu, "CPU-Limits %", [c for c, _ in self.parts],
            "RAM-Budget", budget[1], "verfügbar", available - reserve_ram, "Bedarf", demand(self.parts)[1])
        if not reserve(state, self.unit, self.parts, budget, available - reserve_ram):
            raise RuntimeError("Budget belegt")
        self.file = (out / (label + ".log")).open("w")
        self.started = time.monotonic()
        log(label, "Wartezeit_s", round(self.started - requested, 3))
        self.proc = sp.Popen(["systemd-run", "--user", "--scope", "-q", "--unit=" + self.unit,
                              "-p", "CPUQuota=300%", "-p", "MemoryMax=3G", "-p", "MemorySwapMax=0",
                              "timeout", "-k", "30s", "3600", "make", self.target], cwd=tree,
                             start_new_session=True, stdout=self.file, stderr=sp.STDOUT, env=dict(os.environ, TMPDIR=str(self.tmp)))

    def observe(self):
        if self.path is None:
            cg = call("systemctl", "--user", "show", self.unit + ".scope", "-p", "ControlGroup", "--value")
            if not cg:
                return
            self.path = host / cg.lstrip("/")
            assert int((self.path / "memory.swap.max").read_text()) == 0
            assert int((self.path / "memory.max").read_text()) == self.parts[0][1]
            quota, period = map(int, (self.path / "cpu.max").read_text().split())
            assert quota * 100 == period * self.parts[0][0]
            log(self.label, "Scope", cg, quota, period, "MemoryMax", self.parts[0][1])
        if (self.path / "memory.peak").exists():
            self.samples["scope"] = metrics(self.path)
        for current in reported_ids(self.tree, self.target) - self.previous - self.seen:
            prefix = "openiam-keycloak" if self.label.startswith("k") else "openiam-durchstich"
            if not re.fullmatch(prefix + r"-[0-9]+-[0-9]+", current):
                raise ValueError("Ungültige Laufkennung")
            self.seen.add(current)
            self.base = current
            self.projects.add(current)
        if not self.base and time.monotonic() - self.started > 120:
            raise RuntimeError("Kein Laufbeleg")
        if not self.base:
            return
        self.live.clear()
        names = call("docker", "ps", "-a", "--format", "{{.ID}} {{.Names}}").splitlines()
        total = [*self.parts[0]]
        for row in names:
            cid, name = row.split()
            if not any(name.startswith(p + "-") for p in self.seen):
                continue
            fmt = ('{{.Id}} {{.State.Pid}} {{.HostConfig.NanoCpus}} {{.HostConfig.Memory}} '
                   '{{index .Config.Labels "com.docker.compose.project"}} {{.State.OOMKilled}} '
                   '[{{json .Mounts}},{{json .NetworkSettings.Networks}},{{json .NetworkSettings.Ports}}]')
            try:
                details = call("docker", "inspect", "-f", fmt, cid)
            except sp.CalledProcessError:
                if cid in call("docker", "ps", "-aq").split():
                    raise
                continue
            ident, pid, nano, mem, project, oom, resources = details.split(maxsplit=6)
            assert oom == "false" and int(nano) > 0 and int(mem) > 0
            if project not in self.seen and not self.archive_project(project):
                continue
            self.projects.add(project)
            limits = (int(nano) // 10000000, int(mem))
            assert limits in self.parts[1:], (name, limits)
            if ident not in self.resources:
                self.resources.add(ident)
                log(self.label, "Container", name, nano, mem)
            total[0] += int(nano) // 10000000
            total[1] += int(mem)
            self.resources.add("container:" + ident)
            mounts, networks, bindings = json.loads(resources)
            current = {"mount:" + m["Source"] for m in mounts if m["RW"] and m["Source"]}
            current.update("net:" + n["NetworkID"] for n in networks.values() if n["NetworkID"])
            current.update("port:" + b["HostPort"] for items in bindings.values() for b in items or [])
            if current - self.resources:
                log(self.label, "Isolation", name, sorted(current))
            self.resources.update(current)
            if pid == "0":
                continue
            self.live.add(name.rsplit("-", 2)[-2])
            path = host / Path("/proc", pid, "cgroup").read_text().strip().split("::")[1].lstrip("/")
            assert self.path not in path.parents
            if (path / "memory.peak").exists():
                self.samples[name] = metrics(path)
        assert all(t <= b for t, b in zip(total, demand(self.parts))), total
        for p in self.projects:
            for kind in ("volume", "network"):
                self.resources.update(kind + ":" + s for s in objects(kind, p))
        for line in call("docker", "ps", "--format", "{{.Names}} {{.Ports}}").splitlines():
            if any(line.startswith(p + "-") for p in self.projects):
                self.ports.update(s.split("->")[0] for s in line.split() if "->" in s)
        self.resources.update("port:" + p for p in self.ports)

    def cleanup_archives(self):
        commands = {"container": ("ps", "-a"), "network": ("network", "ls"), "volume": ("volume", "ls")}
        for kind, args in commands.items():
            fmt = '{{.Label "com.docker.compose.project"}}' if kind == "container" else '{{.Name}}'
            rows = call("docker", *args, "--filter", "label=com.docker.compose.project", "--format", fmt)
            for row in rows.splitlines():
                project = row.split("_", 1)[0]
                if self.archive_project(project) and objects(kind, project):
                    self.projects.add(project)
        for project in sorted(self.projects):
            if not self.archive_project(project):
                continue
            if not any(objects(kind, project) for kind in commands):
                continue
            log(self.label, "Fixture-Abbau", project)
            sp.run(["docker", "compose", "-p", project, "-f", "referenzanwendung/compose.yaml",
                    "-f", "referenzanwendung/compose-archive.yaml", "down", "-v"], cwd=self.tree,
                   env=dict(os.environ, OPENIAM_ARCHIVE_DIR=str(self.tmp)), timeout=45, check=True)

    def archive_project(self, project):
        base, _, suffix = project.rpartition("-iam-")
        return base in self.seen and base not in self.previous and re.fullmatch("[0-9a-f]{8}", suffix) is not None

    def stop(self):
        self.aborted = True
        # Nur die eigene Aufrufkette abbrechen. Die EXIT-Falle räumt das Compose-Projekt auf.
        os.killpg(self.proc.pid, signal.SIGINT)

    def finish(self):
        if self.finishing or self.finished:
            return
        self.finishing = True
        code = self.proc.wait(timeout=45)
        self.file.close()
        if self.aborted:
            self.cleanup_archives()
        log(self.label, "Exit", code, "Sekunden", round(time.monotonic() - self.started),
            "Abbruch", self.aborted, "Timeout", code == 124, "Projekte", sorted(self.projects))
        log(self.label, "Messung", self.samples)
        for project in self.projects:
            for kind in ("container", "network", "volume"):
                if objects(kind, project):
                    raise RuntimeError("Reservierung bleibt bestehen: " + project + " " + kind)
        reserve(state, self.unit, [], None, None, release=True)
        self.finished = True
        if self.aborted:
            assert code != 0
        else:
            assert code == 0 and "scope" in self.samples
            assert all(sample[-1] == 0 for sample in self.samples.values())
            results(self.tree, self.label, self.seen)


def run(labels):
    requested = time.monotonic()
    active = []
    running = sp.run(["pgrep", "-ax", "make"], capture_output=True, text=True)
    if running.stdout.strip():
        raise RuntimeError("Aktive fremde Prüfung: " + running.stdout)
    if running.returncode not in (0, 1):
        raise RuntimeError("Prozessprüfung fehlgeschlagen")
    pair = [part for label in labels for part in targets[label[0]][1]]
    cpu, ram, available = capacity()
    if not admit_pair(pair, cpu, ram, available):
        log("WARTEN", "RAM-Bedarf", demand(pair)[1], "Budget", ram - reserve_ram, "frei", available - reserve_ram)
        raise SystemExit(75)
    try:
        for i, label in enumerate(labels):
            active.append(Run(label, trees[i], requested))
        while not all(job.finished for job in active):
            time.sleep(3)
            for job in active:
                if job.finished:
                    continue
                if job.proc.poll() is not None:
                    job.finish()
                else:
                    try:
                        job.observe()
                    except FileNotFoundError:
                        continue
            if len(active) == 2:
                left, right = active
                independent(left.resources, right.resources)
                if right.label.endswith("abort") and not right.aborted and not left.finished:
                    if (all(j.ports and any(s.startswith("volume:") for s in j.resources) for j in active)
                            and all("postgres" in j.live and "archive" in j.live for j in active)
                            and all("keycloak" in j.live for j in active if j.label.startswith("k"))
                            and time.monotonic() - right.started > 55):
                        log("Abbruch bei getrennten Ports, Netzen und Volumes", left.resources, right.resources)
                        right.stop()
        if len(active) != len(labels) or (labels[-1].endswith("abort") and not active[-1].aborted):
            raise RuntimeError("Unvollständige Paarprobe")
    finally:
        for job in active:
            if not job.finished and job.proc.poll() is None:
                job.stop()
        for job in active:
            if not job.finished and job.aborted:
                job.finish()


def admit_pair(parts, cpu, ram, available):
    return admit([], parts, (cpu, ram - reserve_ram), available - reserve_ram)


if __name__ == "__main__":
    commit = call("git", "rev-parse", "HEAD", cwd=trees[0])
    log("Commit", commit)
    negative()
    for sub in ("", ".cache-gradle", "build"):
        check_paths([p / sub for p in trees])
    plan = tuple(tuple(group.split(",")) for group in sys.argv[2:])
    if plan not in (groups("embedded"), groups("mix")):
        raise SystemExit("Unvollständige oder unbekannte Messfolge")
    for group in plan:
        run(group)
