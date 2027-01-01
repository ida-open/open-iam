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

environment-check-repo: environment-check
GATE_CHECKS := environment-check-repo $(GATE_CHECKS) d-check-verify

# docs-check-host faehrt d-check hinter dem lokalen Stempel (SPEC-513 Anm. 6 Nr. 11, ADR-0211). `private` haelt den Wert
# an seinem Rezept: d-check-verify davor und jedes andere Target rufen das abgelegte Programm.
docs-check-host: private DCHECK_CARRIER := tools/repo/d-check-gestempelt.sh

.PHONY: build-tools-verify test build-fetch build-checksums

build-tools-verify: ## Jedes Werkzeug aus tool-pins.txt und Gradle melden die gepinnte Version; bei unveraendertem Merkmal uebernommen — in gates
	@bash tools/repo/build-tools-verify.sh

test: ## Alle Artefakte uebersetzen und auf jeder JDK ab dem Ziel testen, ohne Netz — in gates
	@bash tools/repo/gradle.sh test

build-fetch: ## Gradle-Distribution, Plugins und Bibliotheken holen, ohne Testlauf (braucht Netz) — KEIN Gate
	@bash tools/repo/gradle.sh fetch

build-checksums: ## Pruefsummen nach geaenderten Abhaengigkeiten ergaenzen (braucht Netz) — KEIN Gate
	@bash tools/repo/gradle.sh checksums

GATE_CHECKS += build-tools-verify test

.PHONY: compose-pin-check e2e-embedded keycloak-e2e-embedded registry-text-upgrade registry-text-upgrade-plan

compose-pin-check: ## Jedes Image der versionierten Compose-Dateien ist per Digest gepinnt — in gates
	@bash tools/repo/compose-pin-check.sh

# E2E der Basiskomposition (SPEC-542 Anm. 10 Nr. 1 c)): der Quellsatz durchstich der Referenzanwendung, nie gestempelt.
# Die Faelle mit den Tags keycloak und ganzer-weg faehrt keycloak-e2e-embedded, je mit eigener Testumgebung; alle
# uebrigen faehrt e2e-embedded. Jeder Lauf legt seinen Nachweis unter build/e2e/ ab (tools/repo/e2e-lauf.sh); welche
# Laeufe e2e-report erwartet, nennt tools/repo/e2e-report/laeufe.tsv.
e2e-embedded: ## E2E der Basiskomposition gegen PostgreSQL aus Docker Compose (Image beim ersten Lauf mit Netz) — KEIN Gate
	@bash tools/repo/durchstich.sh

keycloak-e2e-embedded: ## Keycloak-Integrations-E2E der Basiskomposition gegen PostgreSQL und Keycloak: Provisionierung, dann der ganze Weg (Images beim ersten Lauf mit Netz) — KEIN Gate
	@bash tools/repo/durchstich-keycloak.sh keycloak
	@bash tools/repo/durchstich-keycloak.sh ganzer-weg

export REGISTRY_UPGRADE_DIR

registry-text-upgrade-plan: ## Kataloge und Generatorartefakte für den Registry-Text-Übergang binden
	@test -n "$$REGISTRY_UPGRADE_DIR" || { echo "REGISTRY_UPGRADE_DIR fehlt" >&2; exit 2; }
	@bash tools/repo/gradle.sh schema "$$REGISTRY_UPGRADE_DIR" registry-upgrade-plan

registry-text-upgrade: ## Gebundenen Registry-Text-Übergang der Referenz installieren (REGISTRY_UPGRADE_DIR)
	@test -n "$$REGISTRY_UPGRADE_DIR" || { echo "REGISTRY_UPGRADE_DIR fehlt" >&2; exit 2; }
	@bash tools/repo/gradle.sh schema "$$REGISTRY_UPGRADE_DIR" registry-upgrade

.PHONY: replay-catalog-upgrade
replay-catalog-upgrade: ## Übernimmt vollständig belegte ältere Layouts in den Bestandskatalog
	@bash tools/repo/replay-catalog-upgrade.sh

.PHONY: module-origin-upgrade module-origin-migrate
module-origin-upgrade: ## Nachweis der Modultabellen aus vollständigen Unterlagen des Ausgangsstands einrichten
	@bash tools/repo/module-origin.sh upgrade

module-origin-migrate: ## DDL eines Schemapaars von Modultabellen und ihren Nachweis in einer Transaktion installieren
	@bash tools/repo/module-origin.sh migrate

.PHONY: recalculation-stand-upgrade
recalculation-stand-upgrade: ## Altbestand prüfen und Berechnungsstand-Schema in einer Transaktion installieren
	@bash tools/repo/recalculation-stand-upgrade.sh

.PHONY: recalculation-block-upgrade
recalculation-block-upgrade: ## Spalte der beitragenden Aufträge an den Vermerken in einer Transaktion installieren
	@bash tools/repo/recalculation-block-upgrade.sh

.PHONY: value-form-upgrade
value-form-upgrade: ## Bestand in die Formtabellen der Werte einer Schemadatei in einer Transaktion übernehmen
	@bash tools/repo/value-form-upgrade.sh

.PHONY: process-activation-upgrade
process-activation-upgrade: ## Entwicklungsaltbestand prüfen und Prozessaktivierungstabellen gemeinsam installieren
	@bash tools/repo/process-activation-upgrade.sh

.PHONY: stand-cause-upgrade-plan stand-cause-upgrade
export STAND_CAUSE_UPGRADE_DIR
stand-cause-upgrade-plan: ## Erzeugt und bindet das Einrichtungsupgrade der Urheberträger
	@bash tools/repo/stand-cause-upgrade.sh plan

stand-cause-upgrade: ## Richtet Urheberträger anhand des gebundenen Upgradeplans ein
	@bash tools/repo/stand-cause-upgrade.sh install

.PHONY: stand-cause-confirmation-upgrade
stand-cause-confirmation-upgrade: ## Bestätigungsfelder vorhandener Urheberträger ergänzen
	@bash tools/repo/stand-cause-confirmation-upgrade.sh

.PHONY: object-version-provenance-upgrade-plan object-version-provenance-upgrade
export PROVENANCE_UPGRADE_DIR
object-version-provenance-upgrade-plan: ## Erzeugt und bindet das Katalog-Upgrade der Objektversionsherkunft
	@bash tools/repo/object-version-provenance-upgrade-plan.sh

object-version-provenance-upgrade: ## Installiert das kataloggebundene Upgrade der Objektversionsherkunft
	@test -n "$$PROVENANCE_UPGRADE_DIR" || { echo "PROVENANCE_UPGRADE_DIR fehlt" >&2; exit 2; }
	@bash tools/repo/gradle.sh schema "$$PROVENANCE_UPGRADE_DIR" provenance-upgrade

.PHONY: audit-chain-verify
audit-chain-verify: ## Audit-Ketten der Mandanten und der Installation prüfen (öffentliche Schlüssel, PostgreSQL)
	@bash tools/repo/gradle.sh audit-chain-verify

GATE_CHECKS += compose-pin-check

# Architektur-Gate (SPEC-022, SPEC-076, SPEC-279; ADR-0069). Version und Digest von a-check stehen in a-check.mk.
include a-check.mk
export A_CHECK_REF

.PHONY: architecture-check architecture-fixtures

architecture-check: ## Importe, Textmuster und Allowlists der Build-Dateien mit a-check; Bericht in build/reports — in gates
	@bash tools/repo/architecture-check.sh

architecture-fixtures: ## Die Beispiele von architecture-check in einem Lauf, Schluesselprobe (SPEC-082); passender Stempel wird uebernommen — in gates
	@bash tools/repo/stempel.sh satz fixtures-architecture-check

architecture-check architecture-fixtures: | a-check-verify
GATE_CHECKS += a-check-verify architecture-check architecture-fixtures

# SOLID-Gate (SPEC-077, SPEC-080, SPEC-111; ADR-0014). Detekt und Konsist laufen im Build tools/repo/solid/pruefer.
.PHONY: solid-check solid-fixtures

solid-check: ## Inline-Suppression, Wartezeiten der Wanduhr (SOLID-ZEIT-01), Komplexitaet, Laengen und Interface-Breite mit Detekt und Konsist, Ausnahmen nach SPEC-080; Bericht in build/reports — in gates
	@bash tools/repo/solid-check.sh

solid-fixtures: ## Die Beispiele von solid-check in einem Lauf, Faelle mit Exit 2 je fuer sich; passender Stempel wird uebernommen — in gates
	@bash tools/repo/stempel.sh satz fixtures-solid-check

GATE_CHECKS += solid-check solid-fixtures

.PHONY: process-proof-check

process-proof-check: ## Autoritative Java-/JVM-Formen von Prozessübergängen und Ausdrucksrelationen; beide gepinnten JDKs — in gates
	@bash tools/repo/process-proof.sh

GATE_CHECKS += process-proof-check

# Vertragsfaelle der Ports (SPEC-081, SPEC-299 Nr. 2; LH-FA-21; ADR-0094). Die Faelle stehen im Testkit (blf-testing,
# open-iam-testing) und laufen dort gegen Testdoubles im Speicher, im Test-Task von make test. Das Target faehrt nichts:
# es liest den Bericht, den tools/repo/stempel.sh aus dem Lauf oder dem Stempel der Einheit nach build/reports/
# contract-test/ legt, und fuehrt ihn in tools/repo/contract-test.sh zusammen.
.PHONY: contract-test

contract-test: ## Bericht der Faelle der Ports aus dem Test-Task des Testkits (Lauf oder Stempel), JSON und JUnit XML in build/reports — in gates
	@bash tools/repo/contract-test.sh

GATE_CHECKS += contract-test

.PHONY: contract-test-probe

contract-test-probe: ## Proben der Exit-Zweige von contract-test gegen gestellte Berichte und Stempel, ohne Netz und Docker — KEIN Gate
	@bash tools/repo/contract-test-probe.sh

.PHONY: stempel-probe

# Die Kernprobe faehrt in jedem Lauf vor dem Satz, dessen Uebernahme und roten Ausgang sie haelt. `make docs-check` haelt
# ihre Zeile und die des Listenabgleichs unten gegen SPEC-513 Anm. 6 Nr. 10 (pinsync); unter welchem Target sie steht,
# haelt es nicht.
stempel-probe: ## Kernprobe von stempel.sh, dann gestellte Berichts-, Mess-, Fixture- und Integrationsfaelle und die der lokalen Stempel, ohne Docker; passende Stempel werden uebernommen — in gates
	@bash tools/repo/stempel-kernprobe.sh && bash tools/repo/stempel.sh satz fixtures-stempel-probe
	@bash tools/repo/stempel.sh satz fixtures-integration-probe
	@bash tools/repo/stempel.sh satz fixtures-lokaler-stempel-probe

GATE_CHECKS += stempel-probe

# Der textuelle Prüfstand der Port-Module (SPEC-532).
.PHONY: port-signaturen-check port-signaturen-schreiben

port-signaturen-check: ## Normalisierten Kotlin-Quelltext der Port-Module mit Signaturstand vergleichen — in gates
	@bash tools/repo/ports/port-signaturen.sh check

port-signaturen-schreiben: ## Signaturstand der Port-Module aus dem Quelltext erzeugen — KEIN Gate
	@bash tools/repo/ports/port-signaturen.sh schreiben

GATE_CHECKS += port-signaturen-check

# Abdeckung der Hauptquellen (SPEC-537 bis SPEC-539; ADR-0099). Gemessen wird in den Test-Tasks von make test; das Gate
# faehrt nichts, es wertet die Messdateien aus, die tools/repo/stempel.sh aus dem Lauf oder neben dem Stempel nennt.
.PHONY: coverage-check coverage-fixtures

coverage-check: ## Zeilen je Modul aus den Messdateien der Test-Tasks gegen die Untergrenzen, Bericht in build/reports — in gates
	@bash tools/repo/coverage-check.sh

coverage-fixtures: ## Die Beispiele von coverage-check in einem Lauf; passender Stempel wird uebernommen — in gates
	@bash tools/repo/stempel.sh satz fixtures-coverage-check

GATE_CHECKS += coverage-check coverage-fixtures

# Umzugsbilanz der Testfaelle (SPEC-544 Anm. 11; ADR-0109). Das Gate liest Quelltext und git gegen die Basis aus main
# oder origin/main; es faehrt keinen Test.
.PHONY: umzugsbilanz umzugsbilanz-fixtures

umzugsbilanz: ## Jeder Testfall, der gegenueber der Basis wegfaellt oder den Quellsatz wechselt, steht mit Ziel und Rest in einem Plan im Diff; Bericht in build/reports — in gates
	@bash tools/repo/umzugsbilanz.sh

umzugsbilanz-fixtures: ## Die Beispiele von umzugsbilanz als gestellte git-Repositorys in einem Lauf; passender Stempel wird uebernommen — in gates
	@bash tools/repo/stempel.sh satz fixtures-umzugsbilanz

GATE_CHECKS += umzugsbilanz umzugsbilanz-fixtures

# Abdeckung der Festlegungen (SPEC-545 Anm. 12; ADR-0111). Das Werkzeug liest die Tags @spec im Testquelltext, Lastenheft
# und Spezifikation und die Ablagen des letzten make test. Der Selbsttest ist ein Satz mit gestellten Baeumen.
.PHONY: spec-abdeckung spec-abdeckung-selbsttest

spec-abdeckung: ## Fallliste und Matrix der Festlegungen aus den Tags @spec und den Ergebnissen von make test, Matrix in docs/developer — KEIN Gate
	@bash tools/repo/spec-abdeckung.sh

spec-abdeckung-selbsttest: ## Beispiele und Mutationen an gestellten Baeumen, passender Stempel wird uebernommen — in gates
	@bash tools/repo/stempel.sh satz fixtures-spec-abdeckung-selbsttest

GATE_CHECKS += spec-abdeckung-selbsttest

# Bericht der E2E (SPEC-088, SPEC-089, SPEC-283 Nr. 4; ADR-0102 Nr. 1 c)). Das Berichts-Target faehrt keinen Fall: es
# liest die Fallliste von spec-abdeckung und die Laeufe der E2E-Targets unter build/e2e/, die es nach
# tools/repo/e2e-report/laeufe.tsv erwartet; der Selbsttest haelt diese Liste in jedem Lauf gegen repo.mk und die Tasks
# der Referenzanwendung und liest danach als Satz allein gestellte Laeufe.
.PHONY: e2e-report e2e-report-selbsttest

e2e-report: ## Bericht je Lauf und Matrix LH-FA -> Szenario je Komposition aus den Laeufen der E2E-Targets, nach spec-abdeckung — KEIN Gate
	@bash tools/repo/e2e-report.sh

e2e-report-selbsttest: ## Abgleich der Liste der Laeufe, dann Gegenproben von e2e-report an gestellten Laeufen mit Mutationen, ohne Docker, Netz und Gradle; passender Stempel wird uebernommen — in gates
	@bash tools/repo/e2e-report-selbsttest.sh liste && bash tools/repo/stempel.sh satz fixtures-e2e-report-selbsttest

e2e-report: | spec-abdeckung
GATE_CHECKS += e2e-report-selbsttest

# Abdeckung durch die Tests mit Testumgebung (SPEC-540; ADR-0099 Nr. 9). Ein Werkzeug, kein Gate: es faehrt nach
# make test und make contract-test die Integrationseinheiten und die E2E-Targets mit dem Agent von JaCoCo und
# berichtet je Modul ohne Schwelle.
.PHONY: durchstich-abdeckung

durchstich-abdeckung: ## Zeilen und Zweige je Modul aus Integrationseinheiten und E2E-Targets mit Agent, allein und vereinigt mit make test; braucht Docker — KEIN Gate
	@bash tools/repo/durchstich-abdeckung.sh

durchstich-abdeckung: | contract-test

# Lokale Vorabversion der BLF-Module fuer andere Repositorys desselben Rechners (SPEC-1015; LH-FA-16, LH-FA-17).
# VORABVERSION_ABLAGE nennt einen anderen Ort als ~/.local/share/open-iam/vorabversionen.
.PHONY: vorabversion vorabversion-probe
export VORABVERSION_ABLAGE

vorabversion: ## BLF-Module des Commits mit BOM als lokale Vorabversion ablegen (VORABVERSION_ABLAGE), ohne Netz — KEIN Gate
	@bash tools/repo/vorabversion.sh "$$VORABVERSION_ABLAGE"

vorabversion-probe: ## Ablage der Vorabversion pruefen und mit je einem Verbraucher in Gradle und Maven nutzen; Maven holt beim ersten Lauf Plugins — KEIN Gate
	@bash tools/repo/vorabversion-probe.sh

# Aufzeichnung des Eingangs je Testklasse. Kein Gate: braucht weder Docker noch Netz, aber einige Minuten.
.PHONY: aufzeichnung-probe

aufzeichnung-probe: ## Proben der Aufzeichnung je Testklasse und ihrer Vorschau an gestellten Testklassen, ohne Netz und Docker — KEIN Gate
	@bash tools/repo/aufzeichnung-probe.sh

# Auswahl je Testklasse (ADR-0249). Das Gate liest die Listen neben den Regelsaetzen; die Proben fahren die Auswahl an
# gestellten Testklassen und sind kein Gate.
.PHONY: klassenauswahl-listen klassenauswahl-probe klassenauswahl-freigabe

klassenauswahl-listen: ## Testklassen, die immer fahren, mit Grund und offenem Slice, und Werte, die je Lauf wechseln — in gates
	@bash tools/repo/aufzeichnung/listen-pruefen.sh

klassenauswahl-probe: ## Proben der Auswahl je Testklasse an gestellten Testklassen, ohne Netz und Docker — KEIN Gate
	@bash tools/repo/klassenauswahl-probe.sh

klassenauswahl-freigabe: ## Freigabelauf einer Integrationseinheit (EINHEIT=<projekt>), belegt die Auswahl und schreibt ihre Freigabe; Stunden, braucht Docker — KEIN Gate
	@bash tools/repo/aufzeichnung-freigabe.sh "$(EINHEIT)" $(FREIGABE_ABLAGE)

GATE_CHECKS += klassenauswahl-listen
.PHONY: aufzeichnung-werte-check

aufzeichnung-werte-check: ## Listen wechselnder Werte der Aufzeichnung: Form, und kein Geheimnis unter wert oder verzeichnis — in gates
	@bash tools/repo/aufzeichnung/werte-check.sh

GATE_CHECKS += aufzeichnung-werte-check

# Integrationsstufe (SPEC-542 Anm. 10 Nr. 2 bis 4 und Nr. 8; ADR-0102). Kein Gate: braucht Docker. Laeuft nach make test
# und make contract-test, deren Huelle und Bericht es liest.
.PHONY: integration-test integration-test-blf-archive-postgresql integration-ddl-schreiben-blf-archive-postgresql \
	integration-test-blf-persistence-postgresql integration-ddl-schreiben-blf-persistence-postgresql \
	integration-test-open-iam-connector-keycloak

integration-test: ## Alle Integrations- und Generator-Einheiten ohne passenden Stempel; braucht Docker — KEIN Gate
	@bash tools/repo/stempel.sh integration

integration-test-blf-archive-postgresql: ## Generator- und Integrationseinheit von blf-archive-postgresql; braucht Docker — KEIN Gate
	@bash tools/repo/stempel.sh integration blf-archive-postgresql

integration-test-open-iam-connector-keycloak: ## Integrationseinheit des Keycloak-Connectors gegen Keycloak; braucht Docker — KEIN Gate
	@bash tools/repo/stempel.sh integration open-iam-connector-keycloak

integration-ddl-schreiben-blf-archive-postgresql: ## Neutrales Schema und DDL des Archivs neu schreiben; braucht Docker — KEIN Gate
	@bash tools/repo/integration-test.sh ddl-schreiben blf/adapters/driven/blf-archive-postgresql \
	  blf/adapters/driven/blf-archive-postgresql/src/main/resources/META-INF/open-iam/archive/open-iam-archive.yaml \
	  "$$(sed -n 's/^ *image: *//p' tools/repo/integration/compose-generator.yaml)"

integration-test-blf-persistence-postgresql: ## Generator- und Integrationseinheit von blf-persistence-postgresql; braucht Docker — KEIN Gate
	@bash tools/repo/stempel.sh integration blf-persistence-postgresql

# Die neutralen Schemas leitet der Task ddlAbleitung des Adapters aus dem Snapshot ab (SPEC-542 Anm. 10 Nr. 8 a)).
integration-ddl-schreiben-blf-persistence-postgresql: ## Neutrale Schemas und DDL der Persistenz neu schreiben; braucht Docker — KEIN Gate
	@bash tools/repo/integration-test.sh ddl-schreiben blf/adapters/driven/blf-persistence-postgresql \
	  ableitung:blf-persistence-postgresql \
	  "$$(sed -n 's/^ *image: *//p' tools/repo/integration/compose-generator.yaml)"

# Dieser Block steht zuletzt: er liest die vollstaendige GATE_CHECKS.
# Reihenfolge als Ordnungskanten, auch mit make -j: erst die Umgebung, dann die Versionen, dann jeder andere Check.
# Der eigenstaendige spec-abdeckung-selbsttest braucht die Werkzeugpruefungen ohne Build-Werkzeuge (SPEC-545 Anm. 12 Nr. 5).
TOOL_CHECKS := environment-check environment-check-repo d-check-verify build-tools-verify
d-check-verify build-tools-verify: | environment-check-repo
$(filter-out $(TOOL_CHECKS) spec-abdeckung-selbsttest,$(GATE_CHECKS)): | $(TOOL_CHECKS)
ifeq ($(sort $(MAKECMDGOALS)),spec-abdeckung-selbsttest)
spec-abdeckung-selbsttest: | $(filter-out build-tools-verify,$(TOOL_CHECKS))
else
spec-abdeckung-selbsttest: | $(TOOL_CHECKS)
endif
# Faehrt der Aufruf architecture-check oder architecture-fixtures (stempel-check zieht architecture-fixtures nach),
# laeuft a-check-verify vor jedem anderen inhaltlichen Check des Aufrufs (SPEC-487 Anm. 4). Andere Aufrufe
# verlangen es nicht.
ifneq ($(filter gates record-gates stempel-check architecture-check architecture-fixtures,$(MAKECMDGOALS)),)
$(filter-out $(TOOL_CHECKS) a-check-verify,$(GATE_CHECKS)): | a-check-verify
endif

# Stempel je Pruefeinheit (ADR-0070). Dieser Block steht nach den Ordnungskanten darueber und traegt seine eigenen:
# stempel-check laeuft nach test, dessen Einheitenliste es liest, und nach den Fixture-Saetzen. Die Selbsttests der
# Pruefskripte (SELBSTTEST_ZIELE) lesen die Stichprobenwahl nach test, wenn die Ziele des Aufrufs test einbeziehen; ein
# Einzelaufruf faehrt test nicht.
SELBSTTEST_ZIELE := spec-abdeckung-selbsttest e2e-report-selbsttest stempel-probe
GESTEMPELTE_FIXTURE_ZIELE := architecture-fixtures solid-fixtures coverage-fixtures umzugsbilanz-fixtures
ZIELE_NACH_TEST := contract-test coverage-check spec-abdeckung durchstich-abdeckung stempel-check $(GESTEMPELTE_FIXTURE_ZIELE)
$(ZIELE_NACH_TEST): | test
ifneq ($(filter gates record-gates test e2e-report $(ZIELE_NACH_TEST),$(MAKECMDGOALS)),)
$(SELBSTTEST_ZIELE): | test
process-proof-check: | test
endif
.PHONY: stempel-check stempel-treiber

stempel-check: ## Selbstprobe der Hash-Funktion und jeder Stempel unter stempel/ gehoert einer Einheit, mit PASS — in gates
	@bash tools/repo/stempel.sh check

stempel-treiber: ## Merge-Treiber fuer stempel/ einrichten, die eigene Seite bleibt; Teil von make hooks-install — KEIN Gate
	@git config merge.stempel.name "stempel/: eigene Seite behalten"
	@git config merge.stempel.driver true

stempel-check: | $(GESTEMPELTE_FIXTURE_ZIELE) $(SELBSTTEST_ZIELE) $(TOOL_CHECKS)
# Die Grenzprobe kopiert ihren Startcache nach den im selben Aufruf angeforderten Gradle-Pruefungen.
CACHE_QUELL_CHECKS := solid-check stempel-probe
ifneq ($(filter gates record-gates,$(MAKECMDGOALS)),)
solid-fixtures: | $(CACHE_QUELL_CHECKS)
else
solid-fixtures: | $(filter $(CACHE_QUELL_CHECKS),$(MAKECMDGOALS))
endif
hooks-install: stempel-treiber
GATE_CHECKS += stempel-check

# Push-Schutz fuer main (LH-QA-19). Der Hook liegt unter .githooks/pre-push; die Probe faehrt ihn und den Stop-Hook
# .claude/hooks/stop-require-gates.sh gegen temporaere git-Repos. hooks-install setzt das Ausfuehrbit allein fuer
# commit-msg, und git ruft einen nicht ausfuehrbaren Hook nicht (es meldet das allein als Hinweis): pre-push-traeger
# haelt das Bit fuer pre-push.
.PHONY: pre-push-probe pre-push-traeger

pre-push-probe: ## Proben des pre-push-Hooks und des Stop-Hooks gegen temporaere git-Repos, ohne Netz und Docker — KEIN Gate
	@bash tools/repo/pre-push-probe.sh

pre-push-traeger: ## den pre-push-Traeger im Klon ausfuehrbar halten; Teil von make hooks-install — KEIN Gate
	@test -f .githooks/pre-push || { echo "pre-push-traeger: .githooks/pre-push liegt nicht — ohne den Hook schuetzt hooks-install den Push nicht."; exit 2; }
	@test -x .githooks/pre-push || chmod +x .githooks/pre-push

hooks-install: pre-push-traeger

# Skalierungsmessung der Neuberechnung (SPEC-203 Nr. 2, LH-QA-06). Ein Werkzeug, kein Gate; Protokoll nach PROTOKOLL.
.PHONY: skalierungsmessung

PROTOKOLL ?= build/skalierungsmessung.txt
AUFTRAEGE ?= 10000
LAEUFE ?= 5

skalierungsmessung: ## Neuberechnung mit einem und zwei Worker-Replikaten gegen PostgreSQL aus Docker Compose; braucht Docker, Images beim ersten Lauf mit Netz — KEIN Gate
	@bash tools/repo/skalierungsmessung.sh "$(PROTOKOLL)" "$(AUFTRAEGE)" "$(LAEUFE)"
