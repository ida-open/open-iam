# line-length.mk — Fragment des Repos (gehoert dem Repo, kein Werkzeug schreibt es neu), eingebunden
# aus repo.mk. Gate-Index: harness/README.md, Abschnitt Sensors.
#
# line-length-check — Gate ueber die Zeilenlaenge der Prosa in spec/*.md, docs/plan/adr/*.md und
# docs/user/*.md. Pruefregel und Ausnahmen: SPEC-286 in spec/spezifikation.md; Grenzen, Exit-Codes und
# Ausgabe: harness/sensors/line-length-check.md. Das Skript tools/harness/line-length-check.sh traegt
# die Regeln der Spec als feste Regeln.
#
# Das Bild ist Alpine mit BusyBox (sh, awk) und laeuft ohne Netz mit dem Repo nur lesend
# eingehaengt. Kopplung: derselbe Digest wie das Transport-Bild in tools/harness/traeger-fetch.sh;
# pin-sync-check haelt beide gleich.
LINE_LENGTH_IMAGE ?= curlimages/curl@sha256:463eaf6072688fe96ac64fa623fe73e1dbe25d8ad6c34404a669ad3ce1f104b6

.PHONY: line-length-check
line-length-check: ## Prosazeilen ueber 120 Zeichen in spec/, docs/plan/adr/ und docs/user/ melden (Gate)
	docker run --rm --network none -v "$(CURDIR):/repo:ro" -w /repo --entrypoint /bin/sh $(LINE_LENGTH_IMAGE) tools/harness/line-length-check.sh

GATE_CHECKS += line-length-check
