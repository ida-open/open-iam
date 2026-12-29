"""Prüfe Zeitfenster und Messwerte der seriellen Kontrollen und Paarläufe."""
import ast
import datetime as dt
import sys
from pathlib import Path

from vergleich import compare, groups


def measurements(label, samples, mixed):
    roles = {"scope", "postgres"}
    if mixed or label != "eabort" or any(k.endswith("-archive-1") for k in samples):
        roles.add("archive")
    if label.startswith("k"):
        roles.add("keycloak")
    for role in sorted(roles):
        group = [v for k, v in samples.items() if k == role or k.endswith("-" + role + "-1")]
        if role in ("postgres", "keycloak") and label.startswith("k") and label != "kabort" and len(group) < 2:
            raise ValueError(f"{label} {role}: Dienst fehlt für einen der beiden Tasks")
        if not group or any(len(v) != 4 or v[3] != 0 for v in group):
            raise ValueError(f"{label} {role}: Messwert fehlt oder OOM-Kill")
        print(label, role, len(group), "Peak Bytes", max(v[0] for v in group),
              "CPU-Drosselung µs", sum(v[2] for v in group), "OOM-Kills", sum(v[3] for v in group))


def check(directory, plan):
    labels = [label for group in plan for label in group]
    starts = {}
    ends = {}
    samples = {}
    markers = []
    for line in directory.with_suffix(".log").read_text().splitlines():
        if "Abbruch bei getrennten Ports" in line:
            markers.append(dt.datetime.fromisoformat(line.split()[0]))
            continue
        fields = line.split(maxsplit=3)
        if len(fields) != 4 or fields[1] not in labels:
            continue
        stamp, label, action, data = fields
        if action == "Scope":
            if label in starts:
                raise ValueError("Doppelter Start: " + label)
            starts[label] = dt.datetime.fromisoformat(stamp)
        elif action == "Exit":
            if label in ends:
                raise ValueError("Doppeltes Laufende: " + label)
            ends[label] = dt.datetime.fromisoformat(stamp)
            aborted = label.endswith("abort")
            code = int(data.split()[0])
            if (f"Abbruch {aborted} Timeout False " not in data or (code != 0) != aborted):
                raise ValueError("Unerwartetes Laufende: " + label)
        elif action == "Messung":
            if label in samples:
                raise ValueError("Doppelte Messung: " + label)
            samples[label] = ast.literal_eval(data)
    for label in labels:
        if starts[label] >= ends[label]:
            raise ValueError("Ungültiges Zeitfenster: " + label)
        measurements(label, samples[label], "kpair" in labels)
    previous = None
    for group in plan:
        start = max(starts[label] for label in group)
        end = min(ends[label] for label in group)
        if previous and previous > min(starts[label] for label in group):
            raise ValueError("Überschneidung zwischen Gruppen")
        previous = max(ends[label] for label in group)
        if len(group) == 1:
            continue
        left, right = group
        if start >= end:
            raise ValueError("Keine Überlappung: " + right)
        print(left, right, "Überlappung (s)", int((end - start).total_seconds()))
        if right.endswith("abort"):
            if not markers or not start <= markers.pop(0) <= ends[right] < ends[left]:
                raise ValueError("Abbruch oder Fortsetzung fehlt: " + right)
            print(left, "nach Abbruch (s)", int((ends[left] - ends[right]).total_seconds()))
    if markers:
        raise ValueError("Überzählige Abbrüche")
    compare(directory, plan)


if __name__ == "__main__":
    check(Path(sys.argv[1]), groups(sys.argv[2]))
