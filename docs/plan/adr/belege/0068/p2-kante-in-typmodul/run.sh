#!/usr/bin/env bash
# Probe P2 zu ADR-0068: Wie meldet a-check am gepinnten Stand den Import eines Typmoduls aus dem Kern, einem Fachmodul
# und einem Driven Adapter, ohne Kante zur Schicht der Typmodule und mit Kanten aus allen Schichten ausser dem Kern?
# Laeuft ohne Netz; das Image muss lokal unter dem Digest liegen (make a-check-fetch).
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7" # v0.24.0
umask 022 # der Nutzer im Container liest den Baum
baum="$(mktemp -d)"
trap 'rm -rf "$baum"' EXIT
chmod 755 "$baum"
mkdir -p "$baum/k/x/k" "$baum/t/x/t" "$baum/f/x/f" "$baum/d/x/d"
printf 'package x.t\ndata class Typ(val wert: String)\n' >"$baum/t/x/t/Typ.kt"
printf 'package x.k\nimport x.t.Typ\nclass K\n' >"$baum/k/x/k/K.kt"
printf 'package x.f\nimport x.t.Typ\nclass F\n' >"$baum/f/x/f/F.kt"
printf 'package x.d\nimport x.t.Typ\nclass D\n' >"$baum/d/x/d/D.kt"
konfiguration() {
  cat >"$baum/.a-check.yml" <<YML
version: 1
languages:
  kotlin: ["**/*.kt"]
layers:
  kern: {globs: ["k/**"], role: app}
  typen: {globs: ["t/**"], role: app}
  fach: {globs: ["f/**"], role: app}
  driven: {globs: ["d/**"], role: adapter, direction: driven}
edges:
  - {from: fach, to: kern}
$1
resolution:
  kotlin:
    mode: fixed-root
    package_base: "x"
    roots: [k/x, t/x, f/x, d/x]
YML
}
lauf() {
  echo "== $1"
  docker run --rm --network none -v "$baum:/src:ro" "$IMAGE" 2>&1 && echo "exit 0" || echo "exit $?"
}
konfiguration ""
lauf "Keine Kante zur Schicht typen"
konfiguration "  - {from: fach, to: typen}
  - {from: driven, to: typen}"
lauf "Kanten fach -> typen und driven -> typen, keine aus kern"
