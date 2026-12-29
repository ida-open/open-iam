"""Startprüfung für den lokalen Paarversuch. CPU in Prozent, Speicher in Bytes."""
import fcntl
import json
import os
from pathlib import Path

GIB = 1024 ** 3
# Scope, PostgreSQL, Archiv der Anwendung und drei eigenständige Archiv-Fixtures.
EMBEDDED = [(300, 3 * GIB), (200, GIB)] + [(100, GIB // 2)] * 4
# Keycloak nutzt zwei Archivplätze und einen eigenen Dienst.
KEYCLOAK = EMBEDDED[:4] + [(200, 3 * GIB // 2)]


def capacity():
    cpu = len(os.sched_getaffinity(0)) * 100
    info = Path("/proc/meminfo").read_text().splitlines()
    ram, available = [int(line.split()[1]) * 1024 for line in info
                      if line.startswith(("MemTotal:", "MemAvailable:"))]
    root = Path("/sys/fs/cgroup")
    path = root / Path("/proc/self/cgroup").read_text().strip().split("::")[1].lstrip("/")
    # Der Beobachter besitzt einen eigenen Deckel. Die Test-Scopes sind seine Geschwister.
    if path.name.startswith("run-") and path.name.endswith(".scope"):
        path = path.parent
    while path != root:
        quota, period = (path / "cpu.max").read_text().split()
        if quota != "max":
            cpu = min(cpu, int(quota) * 100 // int(period))
        limit = (path / "memory.max").read_text().strip()
        if limit != "max":
            ram = min(ram, int(limit))
            available = min(available, int(limit) - int((path / "memory.current").read_text()))
        path = path.parent
    return cpu, ram, available


def demand(parts):
    if not parts or any(cpu <= 0 or ram <= 0 for cpu, ram in parts):
        raise ValueError("Fehlendes Limit")
    return [sum(values) for values in zip(*parts)]


def admit(held, new, budget, free):
    # Das erste Feld der Limits bleibt für Diagnose und bestehende Platzdateien erhalten.
    _, ram = demand(new)
    return ram + sum(row[1] for row in held) <= budget[1] and ram <= free


def owner(pid):
    # Feld 22 folgt dem geklammerten Prozessnamen und den Feldern 3 bis 21.
    fields = Path("/proc", str(pid), "stat").read_text().rsplit(")", 1)[1].split()
    if fields[0] in ("Z", "X"):
        raise ValueError("Beendeter Teilnehmer")
    return [pid, int(fields[19]), Path("/proc/sys/kernel/random/boot_id").read_text().strip()]


def read_slot(path):
    slot = json.loads(path.read_text())
    identity = slot["owner"]
    if (not isinstance(identity, list) or len(identity) != 3
            or type(identity[0]) is not int or type(identity[1]) is not int or identity != owner(identity[0])):
        raise ValueError("Verwaister Platz: " + path.name)
    limits = slot["limits"]
    if not isinstance(limits, list) or len(limits) != 2 or any(type(v) is not int or v <= 0 for v in limits):
        raise ValueError("Ungültige Limits: " + path.name)
    return limits


def reserve(directory, name, parts, budget, free, release=False):
    with (directory / "lock").open("a") as lock:
        fcntl.flock(lock, fcntl.LOCK_EX)
        entry = directory / (name + ".json")
        if release:
            if json.loads(entry.read_text())["owner"] != owner(os.getpid()):
                raise RuntimeError("Fremde Reservierung: " + name)
            entry.unlink()
            return
        try:
            held = [read_slot(p) for p in directory.glob("*.json")]
        except (OSError, ValueError, TypeError, IndexError, KeyError) as error:
            print("WARTEN: Reservierung prüfen", error)
            return False
        if entry.exists() or not admit(held, parts, budget, free):
            return False
        temp = entry.with_suffix(".tmp")
        temp.write_text(json.dumps({"owner": owner(os.getpid()), "limits": demand(parts)}))
        temp.replace(entry)
        return True


def controls(parts):
    import multiprocessing
    mp = multiprocessing.get_context("fork")
    import tempfile
    budget = demand(parts)
    cpu, ram = budget
    assert admit([], [(cpu + 1, ram)], budget, ram)
    assert admit([budget], parts, (cpu, 2 * ram), ram)
    assert admit([], parts + [(100, GIB)], (cpu, ram + GIB), ram + GIB)
    assert not admit([], [(100, ram + 1)], budget, ram + 1)
    assert not admit([budget], parts, (2 * cpu, 2 * ram - 1), ram)
    assert not admit([], parts + [(100, GIB)], (cpu + 100, ram + GIB - 1), ram + GIB)
    assert not admit([], parts, budget, budget[1] - 1)
    for row in [(0, GIB), (100, 0)]:
        try:
            demand([row])
        except ValueError:
            continue
        raise AssertionError(row)
    print("PASS CPU-Überbuchung einzeln, parallel und mit Dienst. RAM, verfügbarer RAM und Limits geprüft")
    with tempfile.TemporaryDirectory() as path:
        root = Path(path)
        # Beide Reservierungen übersteigen zusammen das CPU-Profil und passen exakt in den RAM.
        shared = (cpu, 2 * ram)
        for name in ("left", "right"):
            assert reserve(root, name, parts, shared, ram)
        assert not reserve(root, "full", parts, shared, ram)
        for name in ("left", "right"):
            reserve(root, name, [], None, None, release=True)
        barrier = mp.Barrier(2)
        def contender(name):
            barrier.wait(timeout=10)
            granted = reserve(root, name, parts, (2 * cpu, ram), ram)
            barrier.wait(timeout=10)
            return granted
        def run(name):
            raise SystemExit(0 if contender(name) else 1)
        jobs = [mp.Process(target=run, args=(name,)) for name in ("a", "b")]
        for job in jobs:
            job.start()
        for job in jobs:
            job.join(15)
        assert sorted(job.exitcode for job in jobs) == [0, 1]
        double = demand(parts + parts)
        assert admit([budget], parts, double, double[1])
        assert not reserve(root, "orphan", parts, double, double[1])
        print("PASS letzter Platz: 1 zugelassen, 1 wartet; verwaister Platz blockiert trotz Restbudget")


if __name__ == "__main__":
    print("CPU %, RAM Bytes, verfügbar", capacity())
    for parts in (EMBEDDED, EMBEDDED + KEYCLOAK):
        print("Bedarf", demand(parts))
        controls(parts)
