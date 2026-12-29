"""Nach dem Versuch: Zeitfenster, Isolation und vollständige Falllisten prüfen."""
import ast
import datetime as dt
import hashlib
import json
import sys
from pathlib import Path

path = Path(sys.argv[1])
events = path.with_suffix(".log").read_text().splitlines()
labels = ("econtrol", "epaira", "epairb", "esurvivor", "eabort")
start = {}
end = {}
objects = {}
marker = None
baseline = None
for line in events:
    if "Abbruch bei getrennten Ports" in line:
        marker = dt.datetime.fromisoformat(line.split()[0])
        continue
    fields = line.split(maxsplit=3)
    if len(fields) != 4 or fields[1] not in labels:
        continue
    stamp, label, action, data = fields
    if action == "Scope":
        start[label] = dt.datetime.fromisoformat(stamp)
    if action == "Exit":
        end[label] = dt.datetime.fromisoformat(stamp)
        assert ("Abbruch True" in data) == (label == "eabort")
        assert "Timeout False" in data
        assert (data.split()[0] == "0") == (label != "eabort")
    if action == "Messung":
        objects[label] = ast.literal_eval(data)
for label in labels:
    assert start[label] < end[label]
    assert "scope" in objects[label] and len(objects[label]) >= 2
    assert all(sample[-1] == 0 for sample in objects[label].values())
    if label == "eabort":
        continue
    raw = (path / (label + ".json")).read_bytes()
    rows = json.loads(raw)
    assert rows and not any(row[-1] for row in rows)
    if baseline is None:
        baseline = sorted(rows)
    assert baseline == sorted(rows)
    print(label, len(rows), hashlib.sha256(raw).hexdigest(),
          round((end[label] - start[label]).total_seconds()), "s")
assert end["econtrol"] <= min(start["epaira"], start["epairb"])
overlap = min(end["epaira"], end["epairb"]) - max(start["epaira"], start["epairb"])
assert overlap.total_seconds() > 0
assert max(end["epaira"], end["epairb"]) <= min(start["esurvivor"], start["eabort"])
assert max(start["esurvivor"], start["eabort"]) <= marker <= end["eabort"] < end["esurvivor"]
print("Überlappung (s)", int(overlap.total_seconds()))
print("Abbruchpartner nach Abbruch (s)", int((end["esurvivor"] - end["eabort"]).total_seconds()))
for label, samples in objects.items():
    for role in ("scope", "postgres", "archive"):
        group = [v for k, v in samples.items() if k == role or k.endswith("-" + role + "-1")]
        if not group:
            continue
        print(label, role, len(group), "Peak Bytes", max(v[0] for v in group),
              "CPU-Drosselung µs", sum(v[2] for v in group), "OOM-Kills", sum(v[3] for v in group))
