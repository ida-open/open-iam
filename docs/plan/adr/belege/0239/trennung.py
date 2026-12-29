"""Begleitmessung der aktiven Ports, beschreibbaren Mounts und Netzwerke."""
import json
import sys
import subprocess as sp
import time
from pathlib import Path

out = Path(sys.argv[1])
root = Path.cwd().parent
trees = [root / ("adr239-mix-" + s) for s in "ab"]
for folder in (".cache-gradle", "build", ".gradle"):
    a, b = [t / folder for t in trees]
    if a.exists() and b.exists():
        assert not a.samefile(b)
        print("GETRENNT", folder, a.stat().st_ino, b.stat().st_ino, flush=True)


def docker(*args):
    return sp.check_output(["docker", *args], text=True, timeout=20).strip()


seen = set()
while Path("/proc", sys.argv[2]).exists():
    groups = []
    for tree in trees:
        ids = set()
        for file in (tree / "build/e2e/embedded").glob("*/lauf.tsv"):
            row = dict(line.split("\t", 1) for line in file.read_text().splitlines() if "\t" in line)
            if row.get("target") in ("e2e-embedded", "keycloak-e2e-embedded") and "exit" not in row:
                ids.add(row["runId"])
        groups.append(ids)
    if all(groups):
        rights = [set(), set()]
        for item in docker("ps", "--format", "{{.ID}} {{.Names}}").splitlines():
            cid, name = item.split()
            for i, projects in enumerate(groups):
                if not any(name.startswith(p + "-") for p in projects):
                    continue
                try:
                    data = json.loads(docker("inspect", "-f",
                        "[{{json .Mounts}},{{json .NetworkSettings.Networks}},{{json .NetworkSettings.Ports}}]", cid))
                except sp.CalledProcessError:
                    continue
                mounts, nets, ports = data
                resources = {"mount:" + m["Source"] for m in mounts if m["RW"] and m["Source"]}
                resources.update("net:" + n["NetworkID"] for n in nets.values() if n["NetworkID"])
                resources.update("port:" + b["HostPort"] for items in ports.values() for b in items or [])
                if resources and name not in seen:
                    print(int(time.time()), i, name, sorted(resources), flush=True)
                    seen.add(name)
                rights[i].update(resources)
        if rights[0] & rights[1]:
            raise RuntimeError("Geteilte Ressource: " + repr(rights[0] & rights[1]))
    time.sleep(2)
