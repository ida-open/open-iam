# pin-sync.mk — Fragment des Repos (gehoert dem Repo, kein Werkzeug schreibt es neu), eingebunden
# aus repo.mk. Gate-Index: harness/README.md, Abschnitt Sensors.
#
# pin-sync-check — Gleichheit gepinnter Werte an mehreren Stellen (Modul pinsync von d-check, Pins in
# .d-check.yml). Laeuft im gepinnten Bild von d-check ohne Netz, das Repo nur lesend eingehaengt.
# Pins, Quellen und Befundarten: SPEC-294 in spec/spezifikation.md; Exit-Codes und Eingabefehler:
# harness/sensors/pin-sync-check.md.
.PHONY: pin-sync-check
pin-sync-check: ## Gepinnte Werte an mehreren Stellen gleich halten (d-check pinsync, Gate)
	docker run --rm --network none -v "$(CURDIR):/repo:ro" $(DCHECK_REF) --enable pinsync --disable links --disable anchors --disable ids --disable matrix --disable codepaths --disable spans --disable planning --disable structure --disable targets

GATE_CHECKS += pin-sync-check
