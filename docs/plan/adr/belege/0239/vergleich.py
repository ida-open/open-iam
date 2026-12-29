"""Vergleiche vollständige JUnit-Falllisten mit der seriellen Kontrolle ihres Targets."""
import hashlib
import json
import sys
from pathlib import Path

EMBEDDED = (("econtrol",), ("epaira", "epairb"), ("esurvivor", "eabort"))
MIXED = (("epair", "kpair"), ("kcontrol",), ("econtrol",),
         ("ksurvivor", "eabort"), ("esurvivor", "kabort"))
TASKS = {"e": {"durchstichTest"}, "k": {"keycloakTest", "ganzerWegTest"}}


def groups(profile):
    return {"embedded": EMBEDDED, "mix": MIXED}[profile]


def compare(directory, plan):
    references = {}
    checksums = {}
    for group in sorted(plan, key=len):
        for label in group:
            report = directory / (label + ".json")
            if label.endswith("abort"):
                if report.exists():
                    raise ValueError("Fallliste für abgebrochenen Lauf: " + label)
                continue
            raw = report.read_bytes()
            rows = json.loads(raw)
            target = label[0]
            if {row[0] for row in rows} != TASKS[target] or any(row[-1] != [] for row in rows):
                raise ValueError("Fehlender Task, Fehler oder ausgelassene Tests: " + label)
            if label.endswith("control"):
                references[target] = sorted(rows)
            if references[target] != sorted(rows):
                raise ValueError("Abweichende Fallmenge: " + label)
            checksums[label] = (len(rows), hashlib.sha256(raw).hexdigest())
            print(label, *checksums[label])
    return checksums


if __name__ == "__main__":
    compare(Path(sys.argv[1]), groups(sys.argv[2]))
