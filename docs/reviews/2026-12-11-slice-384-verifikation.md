# Verifikation: slice-384 — 2026-12-11

**Gegenstand:** slice-384 (wave-012-teststufen), Zweig `slice-384`, HEAD `4c0279f91`, Basis `8eb651445` auf `main`.
**Prüfgrundlage:** DoD des Plans, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 bis 4 a) und
§Übergang, `SPEC-542` Anm. 10, `SPEC-513` Anm. 6,
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
Review-Befunde F-1 bis F-4 aus [`2026-12-11-slice-384-review.md`](2026-12-11-slice-384-review.md).
**Rolle:** Verifier · **Modell:** claude-opus-5-5.

Die Durchstiche fährt die Verifikation nicht und verlangt keinen Beleg
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); sie laufen an der Closure.

## Selbst gefahrene Sensoren

- `make gates` (MemoryMax 12G) auf `4c0279f91`: Exit 0. `stempel-probe` 311 Fälle, `integration-probe` 171 Fälle, je
  0 abweichend; `contract-test` 556 PASS; `stempel-check` gültig und nennt keine Integrations- oder Generator-Einheit
  ohne gültigen Stempel; Arbeitsbaum danach unverändert.
- `make docs-check` auf `4c0279f91` mit diesem Bericht: 0 Befunde.

## Review-Befunde F-1 bis F-4

- **F-1 behoben:** Satz `fixtures-integration` und sein Stempel entfernt; `make stempel-probe` ruft
  `tools/repo/integration-probe.sh`, nie übernommen (`repo.mk`, `e9d9b3784`), wie `SPEC-542` Anm. 10 Nr. 10.
- **F-2 entfallen mit F-1:** Es gibt keinen gestempelten Satz mehr, dessen Eingang unvollständig sein könnte.
- **F-3 behoben:** Die Probe startet die echte `gradle.sh test` gegen einen Stellvertreter von `gradlew`, mit `docker`
  und Standard-Socket beim Aufrufer; sie prüft `docker fehlt`, `DOCKER_HOST` ins Laufverzeichnis, fehlenden Socket und
  keinen Docker-Aufruf.
- **F-4 behoben:** `4bfa14dc1` ist ein reiner Move (100 %), der Inhalt folgt in `795dc4467`; die Zusicherungen sind
  gegenüber dem Move unverändert, nur der Klassenname der Testumgebung wechselt.

## DoD

- **Stufengrenzen — erfüllt.** Der Klassenpfad-Wächter wird im gestellten Build rot für Komposition, Core direkt,
  transitiv, zur Laufzeit, im Hauptquellsatz und für einen zweiten Adapter; erlaubte Kanten bleiben ohne Befund.
  a-check `shapes` mit Beispiel B36; Unit-Wächter siehe F-3.
- **Einheit und Aggregat — erfüllt.** Proben für Vorbedingungen, Form, Eingänge, Stichprobe (Löschen, Exit 1),
  `stempel-check` (`durchstich-*`, `e2e-embedded-*` rot) und Vergleich (Fall fehlt, Fall zu viel, Port fehlt).
- **Archiv umgestellt — erfüllt.** Quellsatz `integration` mit den Fällen aus `ArchiveDurchstichTest`, die aus
  `durchstich` entfernt sind; Stempel `integration-blf-archive-postgresql-jdk21` und `ddl-blf-archive-postgresql`
  gültig; Zeile „Umgestellte Adapter“ in `SPEC-542` Anm. 10 Nr. 9; die Träger in `.claude/` decken sich mit
  §Übergang; Zeilen in `harness/README.md` §Sensors und `harness/sensors/integration-test.md`.
- **R-3 aus slice-382 — erfüllt.** Proben für `type: image`, Fluss-Schreibweise und `${…}` mit Exit 2 vor Docker;
  `SPEC-542` Anm. 10 Nr. 3 nachgezogen (`c76c0ab87`).
- **`make gates` grün — erfüllt**, siehe oben; Durchstiche und Aggregat laufen an der Closure.
- **Review — erfüllt**, der Report liegt vor.
- **Übrige Closure-Pflichten — offen**, Sache der Closure.

Abgleich mit „Ausdrücklich NICHT“: Das DDL-Fixture nach Nr. 8 ist im Plan per Entscheidung des Menschen in den Slice
geholt (Plan des Laufs, vor dem Code); kein zweiter Adapter, kein Gate mit Docker, keine E2E-Targets. Kein Befund.

## Befunde

- **LOW-1:** Die DoD trägt fünf Liefer-Punkte statt höchstens drei; bewusst so entschieden und im Plan begründet. Keine
  Auflage.

## Verdikt

**Bestätigt.** Kein DoD-Punkt ohne Beleg, kein Widerspruch zu
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md), `SPEC-542` Anm. 10 oder dem Lastenheft, F-1 bis F-4
erledigt, `make gates` grün.

**An die Closure:** die drei Durchstich-Targets und `make integration-test` auf dem Stand, der nach `main` geht, Exit 0
mit Commit und Dauer in §7; danach `make stempel-check` ohne genannte Integrations- oder Generator-Einheit. Die
Finding-Klassen des Reviews und die Ausgänge der vier Risiken aus §6 gehören in §7.
