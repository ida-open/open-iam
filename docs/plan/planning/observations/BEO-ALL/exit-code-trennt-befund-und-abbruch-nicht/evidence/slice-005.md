**Vorgang:** slice-005
**Fund:** In `tools/repo/solid-check.sh` endete ein scheiterndes `rm -rf` des Berichts mit 1 statt 2, und ein
scheiterndes `sort` in einer Prozess-Substitution hinterließ eine leere Befundliste mit Exit 0 (Review F-11, gelesen,
nicht beobachtet).
