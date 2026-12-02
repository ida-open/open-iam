#!/usr/bin/env bash
# Proben zu ADR-0076: Detekt 2.0.0-alpha.6 ueber die Kotlin-Pfade des Baums, wie make solid-check sie bildet, mit je einer
# Konfiguration aus diesem Verzeichnis. Aufruf aus der Wurzel des Repos: bash docs/plan/adr/belege/0076/lauf.sh
# Je Probe entstehen <probe>.yml (Konfiguration), <probe>.txt (Befunde `pfad:zeile: regel`, sortiert) und <probe>.exit
# (Exit-Code von tools/repo/gradle.sh solid; 0 mit und ohne Befund, 1 bei ungueltiger Konfiguration, dann <probe>.log).
# Ohne Netz und ohne Docker; braucht die Werkzeuge nach .viper.sh.
set -euo pipefail
root="$(cd "${BASH_SOURCE[0]%/*}/../../../../.." && pwd)"
hier="$root/docs/plan/adr/belege/0076"
cd "$root"
arbeit="$(mktemp -d)"
sonde="zz-sonde-0076"
trap 'rm -rf "$arbeit" "$root/$sonde"' EXIT
git ls-files -co --exclude-standard -- . ':(exclude)docs' ':(exclude)tools' ':(exclude).harness' | grep '\.kt$' | sort >"$arbeit/liste"
mkdir "$sonde"
cat >"$sonde/Sonde.kt" <<'KT'
interface Port { fun f(): Int }
class Adapter : Port {
    override fun f(): Int = TODO()
    fun g(): Int = throw NotImplementedError("x")
}
KT
echo "$sonde/Sonde.kt" >"$arbeit/liste-sonde"

# probe <name> <liste> <yaml-ohne-kopf>
probe() {
	local name="$1" liste="$2" rumpf="$3"
	printf 'config:\n  validation: true\n%s' "$rumpf" >"$hier/$name.yml"
	mkdir -p "$arbeit/out-$name"
	set +e
	bash tools/repo/gradle.sh solid "$liste" "$hier/$name.yml" "$arbeit/out-$name" >"$arbeit/log-$name" 2>&1
	echo $? >"$hier/$name.exit"
	set -e
	rm -f "$hier/$name.log"
	if [ -f "$arbeit/out-$name/detekt.xml" ]; then
		python3 -I - "$arbeit/out-$name/detekt.xml" "$root" >"$hier/$name.txt" <<'PY'
import re, sys
t = open(sys.argv[1]).read()
out = []
for m in re.finditer(r'<file name="([^"]+)">(.*?)</file>', t, re.S):
    for e in re.finditer(r'line="(\d+)".*?source="detekt\.([A-Za-z]+)"', m.group(2), re.S):
        out.append(f"{m.group(1).removeprefix(sys.argv[2] + '/')}:{e.group(1)}: {e.group(2)}")
print("\n".join(sorted(out)))
PY
	else
		grep -m1 'invalid config property' -A1 "$arbeit/log-$name" | sed 's/Allowed properties: \[.*\]\./Allowed properties: [...]./' >"$hier/$name.log" || true
		: >"$hier/$name.txt"
	fi
}
regel() { printf '%s:\n  active: true\n  %s:\n    active: true\n%s' "$1" "$2" "$3"; }
k=$arbeit/liste
probe ifc4 "$k" "$(regel complexity ComplexInterface '    allowedDefinitions: 4
')"
probe ifc5 "$k" "$(regel complexity ComplexInterface '    allowedDefinitions: 5
')"
probe ifc6 "$k" "$(regel complexity ComplexInterface '    allowedDefinitions: 6
')"
probe cond3 "$k" "$(regel complexity ComplexCondition '    allowedConditions: 3
')"
probe cond4 "$k" "$(regel complexity ComplexCondition '    allowedConditions: 4
')"
probe nest3 "$k" "$(regel complexity NestedBlockDepth '    allowedDepth: 3
')"
probe nest4 "$k" "$(regel complexity NestedBlockDepth '    allowedDepth: 4
')"
for p in true false; do
	probe "objekt11-ignorePrivate-$p" "$k" "complexity:
  active: true
  TooManyFunctions:
    active: true
    allowedFunctionsPerFile: 2147483647
    allowedFunctionsPerClass: 2147483647
    allowedFunctionsPerInterface: 2147483647
    allowedFunctionsPerObject: 11
    allowedFunctionsPerEnum: 2147483647
    ignorePrivate: $p
"
done
for n in 300 350; do
	probe "largeclass$n" "$k" "$(regel complexity LargeClass "    allowedLines: $n
")"
done
probe notimpl-exceptions "$arbeit/liste-sonde" "exceptions:
  NotImplementedDeclaration:
    active: true
"
probe notimpl-style "$arbeit/liste-sonde" "style:
  NotImplementedDeclaration:
    active: true
"
