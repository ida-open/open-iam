#!/usr/bin/env bash
# auswertung.sh — Dauer je Target und je Rezeptzeile der Proben aus den Protokollen von messlauf.sh.
# Aufruf: auswertung.sh <name>.log ... ; Ausgabe je Target eine Zeile: Target, Sekunden je Lauf, Median.
# Dauer ist der Abstand zwischen der Rezeptzeile eines Targets und der naechsten; die letzte endet mit dem Lauf.
# Teile: `stempel-probe (Skript)` und `integration-probe (Skript)` nach ihrer Rezeptzeile; `Kernprobe` und
# `Listenabgleich` enden mit ihrer Schlusszeile.
set -euo pipefail
export LC_ALL=C
awk -F '\t' '
	function zu(t) { if (ziel != "") { d[ziel, n] += t - ab; if (!(ziel in da)) { da[ziel] = ++m; name[m] = ziel } } }
	function teil(x, t) { d[x, n] += t; if (!(x in da)) { da[x] = ++m; name[m] = x } }
	function teilzu(t) { if (tz != "") teil("  Teil " tz, t - tab); tz = "" }
	FNR == 1 { if (NR > 1) { teilzu(letzte); zu(letzte); ges[n] = letzte } n++; ziel = ""; tz = "" }
	{ letzte = $1; z = substr($0, length($1) + 2) }
	z ~ /^[^ ]*(Makefile|\.mk):[0-9]+: / && match(z, /„[^“]*“/) {
		neu = substr(z, RSTART + 3, RLENGTH - 6)
		if (neu != ziel) { teilzu($1); zu($1); ziel = neu; ab = $1 }
		next
	}
	z ~ /^bash tools\/repo\/stempel-probe\.sh$/ || z ~ /^bash tools\/repo\/stempel-kernprobe\.sh/ { teilzu($1); tz = "stempel-probe"; tab = $1 }
	z ~ /^bash tools\/repo\/integration-probe\.sh$/ || z ~ /satz fixtures-integration-probe$/ { teilzu($1); tz = "integration-probe"; tab = $1 }
	z ~ /^bash tools\/repo\/e2e-report-selbsttest\.sh/ { teilzu($1); tz = "e2e-report-selbsttest"; tab = $1 }
	z ~ /^stempel-kernprobe: PASS/ { teil("  Teil Kernprobe", $1 - tab); tab = $1 }
	z ~ /^e2e-report-selbsttest: Liste der Laeufe PASS/ { teil("  Teil Listenabgleich", $1 - tab); tab = $1 }
	END {
		teilzu(letzte); zu(letzte); ges[n] = letzte
		for (i = 1; i <= m; i++) zeile(name[i], 0)
		zeile("gesamt", 1)
	}
	function zeile(x, g,   j, k, v, w, a) {
		printf "%s", x
		for (j = 1; j <= n; j++) { a[j] = g ? ges[j] : d[x, j] + 0; printf "\t%.1f", a[j] }
		for (j = 1; j <= n; j++) for (k = j + 1; k <= n; k++) if (a[k] < a[j]) { w = a[j]; a[j] = a[k]; a[k] = w }
		printf "\t%.1f\n", n % 2 ? a[(n + 1) / 2] : (a[n / 2] + a[n / 2 + 1]) / 2
	}
' "$@"
