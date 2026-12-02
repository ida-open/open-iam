#!/usr/bin/env python3
"""Vergleich der Allowlists unter shapes mit den Kanten aus build_edges (a-check v0.25.0).

Aufruf: python3 -I gap.py <kopie-des-repo-baums> <baum-fuer-den-lauf> <konfig-ohne-modul-shapes> <image>
Je Modul M mit Zeile unter shapes wird eine Build-Datei erzeugt, die jedes andere Modul T als
implementation(project(":T")) nennt; a-check meldet je Zeile, ob die Kante nach edges verboten ist.
Gegenuebergestellt werden die erlaubten Ziele der Allowlist (aus den Regex-Zweigen der Zeile von M).
"""
import collections
import re
import shutil
import subprocess
import sys
from pathlib import Path

kopie, baum, konfig, image = Path(sys.argv[1]), Path(sys.argv[2]), Path(sys.argv[3]), sys.argv[4]
settings = (kopie / "settings.gradle.kts").read_text()
mods = {}
for m in re.finditer(r'artifacts\(\s*"([^"]+)",((?:\s*"[^"]+",?)+)\s*\)', settings):
    for n in re.findall(r'"([^"]+)"', m.group(2)):
        mods[n] = f"{m.group(1)}/{n}"
shapes = {}
for zeile in (kopie / ".a-check.yml").read_text().split("\n"):
    m = re.match(r'  - \{files: \["([^"]+)/build\.gradle\.kts"\]', zeile)
    if m and not zeile.startswith('  - {files: ["settings'):
        pm = re.search(r'project\\\(":\(([^)]*)\)"', zeile)
        shapes[m.group(1).split("/")[-1]] = set(pm.group(1).split("|")) if pm else set()
quellen = [n for n in mods if n in shapes and not n.endswith("-bom")]
ziele = [n for n in mods if not n.endswith("-bom")]
shutil.rmtree(baum, ignore_errors=True)
for p in ("blf", "iam", "referenzanwendung"):
    shutil.copytree(kopie / p, baum / p)
(baum / "tools/repo").mkdir(parents=True)
shutil.copy(kopie / "settings.gradle.kts", baum)
shutil.copy(kopie / "tools/repo/architecture-settings.gradle.kts", baum / "tools/repo")
shutil.copy(konfig, baum / ".a-check.yml")
zeilen = {}
for n in quellen:
    deps = [t for t in ziele if t != n]
    text = 'plugins {\n    id("openiam.library")\n}\n\ndependencies {\n'
    text += "".join(f'    implementation(project(":{t}"))\n' for t in deps) + "}\n"
    (baum / mods[n] / "build.gradle.kts").write_text(text)
    zeilen[n] = {6 + i: t for i, t in enumerate(deps)}  # die erste Abhaengigkeit steht in Zeile 6
r = subprocess.run(["docker", "run", "--rm", "--network", "none", "-v", f"{baum}:/src:ro", image, "/src"],
                   capture_output=True, text=True)
verboten = collections.defaultdict(set)
for z in r.stdout.split("\n"):
    m = re.match(r"([^:]+)/build\.gradle\.kts:(\d+): ", z)
    if m:
        verboten[m.group(1).split("/")[-1]].add(int(m.group(2)))
pre = [("blf/ports", "kern-port"), ("blf/domain", "kern-domain"), ("blf/core", "kern"), ("iam/ports", "iam-port"),
       ("iam/domain", "iam-domain"), ("iam/application", "iam-app"), ("iam/types", "iam-types"),
       ("blf/testing", "werkzeug"), ("blf/adapters/driving", "driving"), ("blf/adapters/driven", "driven"),
       ("iam/adapters/driven", "iam-driven")]
schicht = lambda n: next(s for p, s in pre if mods[n].startswith(p))
z = collections.Counter()
luecke = collections.Counter()
je_modul = collections.Counter()
for n in quellen:
    for ln, t in zeilen[n].items():
        allow = t in shapes[n]
        edge_ok = ln not in verboten[n]
        if allow and edge_ok:
            z["beide erlauben"] += 1
        elif not allow and not edge_ok:
            z["beide verbieten"] += 1
        elif not allow:
            z["nur Allowlist verbietet"] += 1
            luecke["gleiche Schicht" if schicht(n) == schicht(t) else "andere Schicht, Kante erlaubt"] += 1
            luecke[f"{schicht(n)} -> {schicht(t)}"] += 1
            je_modul[n] += 1
        else:
            z["nur build_edges verbietet"] += 1
print(f"Module mit Zeile unter shapes (ohne BOM): {len(quellen)}; Paare (Quelle, Ziel): {sum(len(v) for v in zeilen.values())}")
for k, v in z.items():
    print(f"{k}: {v}")
print("Luecke nach Art:")
for k, v in sorted(luecke.items(), key=lambda x: (not x[0].startswith(("gleiche", "andere")), -x[1], x[0])):
    print(f"  {k}: {v}")
ohne = [n for n in quellen if je_modul[n] == 0]
print(f"Module ohne Luecke (Allowlist und build_edges verbieten dieselben Ziele): {len(ohne)}: {', '.join(ohne)}")
print("Luecke je Modul (Ziele, die nur die Allowlist verbietet):")
for n in quellen:
    if je_modul[n]:
        print(f"  {n} ({schicht(n)}): {je_modul[n]}")
