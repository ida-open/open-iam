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
# Doku-Gate nur im Wurzelverzeichnis (Glob "*.mk" in makefiles:). Grenze: liegt
# sie in einem Unterverzeichnis, laufen ihre Targets mit make, das Doku-Gate
# sieht sie nicht und meldet nichts.
#
# Eine Vorgabe fuer einen Marker der Fragmente (dort mit ?= belegt) steht hier
# mit einfachem = und gewinnt, weil diese Datei nach den Fragmenten gelesen wird.

# line-length-check — Gate ueber die Zeilenlaenge der Prosa in spec/*.md, docs/plan/adr/*.md und
# docs/user/*.md. Pruefregel, Ausnahmen und Exit-Codes: SPEC-286 in spec/spezifikation.md; das
# Skript tools/harness/line-length-check.sh traegt sie als feste Regeln.
#
# Das Bild ist Alpine mit BusyBox (sh, awk) und laeuft ohne Netz mit dem Repo nur lesend
# eingehaengt. Kopplung: derselbe Digest wie das Transport-Bild in tools/harness/traeger-fetch.sh;
# die beiden Pins sind unabhaengig, ein Wechsel dort zieht diesen nicht nach.
LINE_LENGTH_IMAGE ?= curlimages/curl@sha256:463eaf6072688fe96ac64fa623fe73e1dbe25d8ad6c34404a669ad3ce1f104b6

.PHONY: line-length-check
line-length-check: ## Prosazeilen ueber 120 Zeichen in spec/, docs/plan/adr/ und docs/user/ melden (Gate)
	docker run --rm --network none -v "$(CURDIR):/repo:ro" -w /repo --entrypoint /bin/sh $(LINE_LENGTH_IMAGE) tools/harness/line-length-check.sh

GATE_CHECKS += line-length-check
