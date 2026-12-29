"""Fallgenauer Vergleich der fertigen Läufe des Embedded-Paars."""
import hashlib
import json
import sys
import time
from pathlib import Path

directory = Path(sys.argv[1])
reference = None
for name in ["econtrol", "epaira", "epairb", "esurvivor"]:
    report = directory / (name + ".json")
    deadline = time.monotonic() + 3900
    while not report.exists() and time.monotonic() < deadline:
        time.sleep(5)
    raw = report.read_bytes()
    rows = json.loads(raw)
    if not rows or any(row[-1] for row in rows):
        raise SystemExit("Fehler oder ausgelassene Tests: " + name)
    if reference is None:
        reference = sorted(rows)
    if sorted(rows) != reference:
        raise SystemExit("Abweichende Fallmenge: " + name)
    print(name, len(rows), hashlib.sha256(raw).hexdigest(), "PASS", flush=True)
protocol = directory.with_suffix(".log").read_text()
if "Abbruch bei getrennten Ports" not in protocol or "eabort Exit 0" in protocol or "eabort Exit " not in protocol:
    raise SystemExit("Abbruch nicht belegt")
print("Ist-Abgleich einschließlich weitergelaufenem Partner bestanden.")
