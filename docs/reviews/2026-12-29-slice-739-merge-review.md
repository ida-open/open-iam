# Review-Report: slice-739 und slice-777 — 2026-12-29

**Review-Art:** Code, statische Prüfung der Zusammenführung

**Gegenstand:** Gemeinsame Änderungen beider Lieferstände auf Basis e11cf7758 von main.
Der geprüfte Merge trägt den Betreff „slice-739: Mandantentrennung aus slice-777 in die Pseudonymisierung
integrieren“. Geprüft wurden beide Elterndiffs, die gemeinsam geänderten Stellen und deren Aufrufpfade.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex · **Datum:** 2026-12-29

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

## Eingangs-Kontext

- slice-739 und slice-777 §§1–3, Erstberichte und Nachschauen beider Slices,
  [Nachschau zu slice-280 und slice-775](2026-12-25-slice-280-775-nachschau.md), AGENTS.md §§3–4.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), ARC-061 und ARC-007.
- [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 6.
  Die Prüfstufen folgen [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- Suche in der Spezifikation nach `PSEUDONYMIZATION_RUN`, `PURGE_KEY_FORMS`, `RUNNING`, `PENDING`, `SPEC-213`,
  `SPEC-486` und `Abbruch des aufrufenden Fadens`. Gelesen wurden SPEC-004 b) bis g), SPEC-213,
  SPEC-241 Nr. 2 a) bis d), SPEC-486 Nr. 1 bis 5 und SPEC-1011.
- Abgrenzung zu slice-567 W13 für gemischte Fehler, slice-740 für die Tresorumstellung und
  slice-813 für die HTTP-Prüfung. Keine Build- oder Mutationsläufe. Sollformen, Stempel und Abdeckungsmatrix
  stehen zur Neugenerierung aus und sind von dieser Prüfung ausgenommen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Wirft `keys` beim fälligen Abgleich eine `InterruptedException`, setzt `PseudonymKeyView.attempt` das Unterbrechungszeichen und liefert null. Im aktiven Mandanten beginnt danach noch eine fällige Löschgruppe samt Übernahme und möglicher Löschung, bevor `TenantRun.all` das Zeichen prüft. | SPEC-486 Nr. 1 b), slice-777 M16 über slice-775 | `PseudonymKeyWork.kt` · `groups.run(tenant.tenantId)` (102) | ja, `make test` mit unterbrochenem Provider und fälliger Gruppe | Weitere Einheit nach Fadenabbruch |
| F-2 | MEDIUM | Nach einem fehlgeschlagenen Löschversuch unterhalb der Höchstzahl setzt die Folgetransaktion nur Lease und Fälligkeit. Während der Wartezeit zeigen `read` und `list` daher weiterhin `RUNNING` an, obwohl der Übergang bei Fehler nach `PENDING` führt. | SPEC-241 Nr. 2 a), SPEC-004 d), ARC-061 | `PurgeGroups.kt` · `clock.now().plusMillis(backoff(attempts))` (112) | ja, `make test` mit Zustand nach dem ersten Ausfall aus B7 | Fehlerübergang bei Wiederholung fehlt |
| F-3 | MEDIUM | Die Zeile zu `make test` und ihre Beschreibung lassen die neuen Unit-Fälle beider Lieferstände aus, darunter die Löschgruppen und den Backoff nach Mandantenausfall. Die Beschreibung der Integration enthält B16a, die Zeilen zu `make integration-test` und `make integration-test-blf-persistence-postgresql` führen die Formlöschung nicht mit. | AGENTS.md §4, Reviewer-Skill zur Wiederholung | `harness/README.md` · `E2E-042-Schema`, `dauerhafte Positionsmengen`, `Audit-Seiten` und `harness/sensors/test.md` · `seit slice-280` | nein, Vergleich mit dem Lieferdiff | Sensor-Beschreibung nicht nachgezogen |

F-1 betrifft beide Geltungsräume. Der Fall „ein Unterbrechen während des Aufrufs am Provider beendet den
Durchgang“ nutzt `AbgleichWelt.work` ohne Objektspeicher. Er beobachtet, ob der nächste Mandant beginnt.
F-2 liegt bereits im Lieferstand von slice-739. B7 beobachtet den nächsten Versuch und den Endzustand.
Für F-3 gilt die Wiederholungsregel nach zwei LOW derselben Klasse an `harness/sensors/test.md`,
[slice-546 F-3](2026-12-23-slice-546-review.md) und
[slice-280 und slice-775 F-2](2026-12-25-slice-280-775-nachschau.md). Der Befund umfasst alle betroffenen
Unit- und Integrationszeilen beider Lieferstände.

## Negativbefunde

- `blf/core/blf-security` im Übrigen geprüft, ohne Befund. Der erste gewöhnliche `Error` bleibt auch bei
  zusätzlichem Mandantenausfall maßgeblich. Ein `VirtualMachineError` beendet den Aufruf sofort.
- `blf/domain/blf-model` geprüft, ohne Befund am Zusammenspiel von Mandantenreihenfolge, Meldung und Backoff.
- `blf/testing/blf-testing` geprüft, ohne weiteren Befund. BGW-SC-07 erreicht die Fehlereinspeisung vor Übernahme.
  Der Vergleich der abgeschlossenen Läufe mit der Formenlöschung bleibt für beide Geltungsräume erhalten.
- `referenzanwendung/src/main` geprüft, ohne Befund. Die Basiskomposition bindet Beobachtungsport,
  Objektspeicher und Gruppengröße gemeinsam und die Laufsicht eigenständig.
- `referenzanwendung/src/durchstich` geprüft, ohne Befund. Die Frist in `heldAtCommit` und die
  Wiederherstellungsparameter der zweiten Instanz bleiben erhalten.
- `harness/sensors` für Vertragsfälle und Embedded-Läufe geprüft, ohne weiteren Befund.

## Summary

HIGH 0 · MEDIUM 3 · LOW 0 · INFO 0

**Finding-Klassen dieses Laufs:** Weitere Einheit nach Fadenabbruch · Fehlerübergang bei Wiederholung fehlt ·
Sensor-Beschreibung nicht nachgezogen

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-3 gehen an den Implementer und anschließend in die unabhängige Nachschau.
