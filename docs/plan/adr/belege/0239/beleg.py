"""Prüfe Zeitfenster und Messwerte der seriellen Kontrollen und Paarläufe."""
import ast
import datetime as dt
import sys
from pathlib import Path

from vergleich import compare, groups


def measurements(label, samples, projects, mixed, *, legacy=False):
    roles = {"scope", "postgres", "archive"}
    # Im alten Protokoll konnte ein Embedded-Abbruch vor dem ersten Archivstart liegen.
    if legacy and not mixed and label == "eabort" and not any(k.endswith("-archive-1") for k in samples):
        roles.remove("archive")
    if label.startswith("k"):
        roles.add("keycloak")
    if any(len(v) != 4 or v[3] != 0 for v in samples.values()):
        raise ValueError(f"{label}: Messwert unvollständig oder OOM-Kill")
    helpers = [v for k, v in samples.items() if "-keycloak-run-" in k]
    if helpers:
        roles.add("keytool")
    for role in sorted(roles):
        group = [v for k, v in samples.items() if k == role or k.endswith("-" + role + "-1")]
        if role == "keytool":
            group = helpers
        if not group:
            raise ValueError(f"{label} {role}: Messwert fehlt")
        print(label, role, len(group), "Peak Bytes", max(v[0] for v in group),
              "CPU-Zeit µs", sum(v[1] for v in group), "CPU-Drosselung µs", sum(v[2] for v in group),
              "OOM-Kills", sum(v[3] for v in group))
    databases = {name.removesuffix("-postgres-1") for name in samples if name.endswith("-postgres-1")}
    expected = 2 if label.startswith("k") and label != "kabort" else 1
    if len(databases) != expected or not databases <= projects:
        raise ValueError(f"{label}: PostgreSQL-Projekte passen nicht zu den Tasks")
    if label.startswith("k"):
        archives = {name.removesuffix("-archive-1") for name in samples if name.endswith("-archive-1")}
        if not databases <= archives:
            raise ValueError(f"{label}: Archivdienst fehlt für ein Keycloak-Projekt")
        realms = {name.removesuffix("-keycloak-1") for name in samples if name.endswith("-keycloak-1")}
        if realms != databases:
            raise ValueError(f"{label}: Keycloak und PostgreSQL gehören zu verschiedenen Projekten")


def marker(line):
    stamp, text = line.split(" Abbruch bei getrennten Ports, Netzen und Volumes ", 1)
    left, right = text.split("} {", 1)
    resources = (ast.literal_eval(left + "}"), ast.literal_eval("{" + right))
    if resources[0] & resources[1]:
        raise ValueError("Geteilte Ressource beim Abbruch")
    for side in resources:
        for kind in ("network:", "port:", "volume:"):
            if not any(item.startswith(kind) for item in side):
                raise ValueError("Fehlende Ressource beim Abbruch: " + kind)
    return dt.datetime.fromisoformat(stamp), resources


def check(directory, plan):
    labels = [label for group in plan for label in group]
    starts = {}
    ends = {}
    samples = {}
    projects = {}
    waits = {}
    markers = []
    recorded = {}
    for line in directory.with_suffix(".log").read_text().splitlines():
        if "Abbruch bei getrennten Ports" in line:
            markers.append(marker(line))
            continue
        fields = line.split(maxsplit=3)
        if len(fields) != 4 or fields[1] not in labels:
            continue
        stamp, label, action, data = fields
        if action == "Wartezeit_s":
            if label in waits or not 0 <= float(data) < float("inf"):
                raise ValueError("Ungültige Wartezeit: " + label)
            waits[label] = float(data)
        elif action == "Scope":
            if label in starts:
                raise ValueError("Doppelter Start: " + label)
            starts[label] = dt.datetime.fromisoformat(stamp)
        elif action == "Exit":
            if label in ends:
                raise ValueError("Doppeltes Laufende: " + label)
            ends[label] = dt.datetime.fromisoformat(stamp)
            aborted = label.endswith("abort")
            code = int(data.split()[0])
            if f"Abbruch {aborted} Timeout False Projekte " not in data or (code != 0) != aborted:
                raise ValueError("Unerwartetes Laufende: " + label)
            projects[label] = set(ast.literal_eval(data.split(" Projekte ", 1)[1]))
        elif action == "Fälle":
            if label in recorded:
                raise ValueError("Doppelte Fallliste: " + label)
            count, digest = data.split()
            recorded[label] = (int(count), digest)
        elif action == "Messung":
            if label in samples:
                raise ValueError("Doppelte Messung: " + label)
            samples[label] = ast.literal_eval(data)
    if waits and set(waits) != set(labels):
        raise ValueError("Wartezeit fehlt")
    for label in labels:
        if starts[label] >= ends[label]:
            raise ValueError("Ungültiges Zeitfenster: " + label)
        if waits:
            print(label, "Wartezeit (s)", waits[label])
        measurements(label, samples[label], projects[label], "kpair" in labels, legacy=not waits)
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
        if start >= end or projects[left] & projects[right]:
            raise ValueError("Überlappung fehlt oder gemeinsames Projekt: " + right)
        print(left, right, "Überlappung (s)", int((end - start).total_seconds()))
        if right.endswith("abort"):
            if not markers:
                raise ValueError("Abbruchmarker fehlt: " + right)
            stamp, resources = markers.pop(0)
            if not start <= stamp <= ends[right] < ends[left]:
                raise ValueError("Abbruch oder Fortsetzung fehlt: " + right)
            for label, side in zip(group, resources):
                if not any("volume:" + p + "_daten" in side for p in projects[label]):
                    raise ValueError("Abbruchmarker gehört zu anderem Projekt: " + label)
            print(left, "nach Abbruch (s)", int((ends[left] - ends[right]).total_seconds()))
    if markers:
        raise ValueError("Überzählige Abbrüche")
    if recorded != compare(directory, plan):
        raise ValueError("Fallzahlen oder SHA-256 im Protokoll stimmen nicht mit den Falllisten überein")


if __name__ == "__main__":
    check(Path(sys.argv[1]), groups(sys.argv[2]))
