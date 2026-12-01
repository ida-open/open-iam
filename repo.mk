# repo.mk — die Make-Targets dieses Repos.
#
# Diese Datei gehoert dem Repo. Der Bootstrap legt sie an, wo sie fehlt, und
# schreibt sie danach nie wieder; harness/mk/ und das Root-Makefile dagegen
# schreibt jeder Lauf neu. Das Root-Makefile bindet sie nach den Fragmenten
# unter harness/mk/ ein (-include repo.mk); fehlt sie, laeuft make ohne sie.
#
# Ein eigenes Target steht hier wie in jedem Makefile. Ein eigenes Gate haengt
# sich an die Gate-Kette mit
#   GATE_CHECKS += <target>
# und laeuft dann in `make gates`, vor dem Gate-Nachweis. Jedes Target dieser
# Datei, Gate oder nicht, bekommt seine Zeile in harness/README.md, Abschnitt
# Sensors: das Doku-Gate (.d-check.yml, Modul targets) meldet ein Target ohne
# Zeile als gate-undocumented.
#
# Eine weitere Make-Datei, die diese Datei per include einbindet, liest das
# Doku-Gate im Wurzelverzeichnis (Glob "*.mk" in makefiles:). Grenze: liegt sie in einem
# Unterverzeichnis, laufen ihre Targets mit make, das Doku-Gate sieht sie nicht.
#
# Eine Vorgabe fuer einen Marker der Fragmente (dort mit ?= belegt) steht hier
# mit einfachem = und gewinnt, weil diese Datei nach den Fragmenten gelesen wird.

# Traeger: v0.11.0 kennt die Kennungs-Form wave-; das Fragment harness/mk/traeger.mk pinnt v0.10.0.
# Die Zeile entfaellt, sobald das Fragment selbst mindestens v0.11.0 pinnt.
TRAEGER_TAG = v0.11.0

.PHONY: d-check-verify environment-check-repo

d-check-verify: ## Version des abgelegten d-check ist die gepinnte — in gates
	@"$(DCHECK_CARRIER)" --print-mk | grep -qxF 'DCHECK_IMAGE ?= $(DCHECK_IMAGE)' \
	  || { echo "d-check-verify: $(DCHECK_CARRIER) ist nicht $(DCHECK_IMAGE) — make dcheck-fetch" >&2; exit 1; }

environment-check-repo: ## Werkzeuge der Repo-Skripte vorhanden (tools/repo/environment-inventory.txt) — in gates
	@bash tools/harness/environment-check.sh --inventar tools/repo/environment-inventory.txt

# Reihenfolge: erst die Umgebung, dann die d-check-Version, dann das Doku-Gate.
environment-check-repo: environment-check
docs-check-host: d-check-verify
GATE_CHECKS := environment-check-repo $(GATE_CHECKS) d-check-verify

.PHONY: test build-fetch build-checksums

test: ## Alle Artefakte uebersetzen und auf jeder JDK ab dem Ziel testen, ohne Netz — in gates
	@bash tools/repo/gradle.sh test

build-fetch: ## Gradle-Distribution, Plugins und Bibliotheken holen (braucht Netz) — KEIN Gate
	@bash tools/repo/gradle.sh fetch

build-checksums: ## Pruefsummen nach geaenderten Abhaengigkeiten ergaenzen (braucht Netz) — KEIN Gate
	@bash tools/repo/gradle.sh checksums

GATE_CHECKS += test
