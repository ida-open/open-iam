#!/usr/bin/env bash
# Probe P1 zu ADR-0068: Wie meldet a-check am gepinnten Stand den Import eines Ports aus einer Schicht mit der Rolle
# domain, wenn die Konfiguration die Kante erlaubt, und wie den Import eines IAM-Moduls aus derselben Schicht mit der
# Rolle app? Laeuft ohne Netz; das Image muss lokal unter dem Digest liegen (make a-check-fetch).
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7" # v0.24.0
umask 022 # der Nutzer im Container liest den Baum
baum="$(mktemp -d)"
trap 'rm -rf "$baum"' EXIT
chmod 755 "$baum"
mkdir -p "$baum/k/x/k" "$baum/p/x/p" "$baum/i/x/i"
printf 'package x.p\ninterface Port\n' >"$baum/p/x/p/Port.kt"
printf 'package x.i\nclass Iam\n' >"$baum/i/x/i/Iam.kt"
konfiguration() {
  cat >"$baum/.a-check.yml" <<YML
version: 1
languages:
  kotlin: ["**/*.kt"]
layers:
  kp: {globs: ["p/**"], role: port}
  kern: {globs: ["k/**"], role: $1}
  iam: {globs: ["i/**"], role: app}
edges:
  - {from: kern, to: kp}
  - {from: iam, to: kern}
  - {from: iam, to: kp}
resolution:
  kotlin:
    mode: fixed-root
    package_base: "x"
    roots: [k/x, p/x, i/x]
YML
}
lauf() {
  echo "== $1"
  docker run --rm --network none -v "$baum:/src:ro" "$IMAGE" 2>&1 && echo "exit 0" || echo "exit $?"
}
konfiguration domain
printf 'package x.k\nimport x.p.Port\nclass K\n' >"$baum/k/x/k/K.kt"
lauf "Kern mit Rolle domain, importiert allein den Port (Kante kern -> kp erlaubt)"
printf 'package x.k\nimport x.p.Port\nimport x.i.Iam\nclass K\n' >"$baum/k/x/k/K.kt"
lauf "Kern mit Rolle domain, importiert Port und IAM-Modul"
konfiguration app
lauf "Kern mit Rolle app, importiert Port und IAM-Modul"
