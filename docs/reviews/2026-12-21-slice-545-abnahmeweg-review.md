# Review-Report: slice-545 – Entwurf zur verbindlichen Herkunftsprüfung – 2026-12-21

**Review-Art:** Gemeinsames Design- und Spec-Review.

**Gegenstand:** R1 des Entwurfs zur verbindlichen Herkunftsgrundlage der Standwahl auf `61fa48af6`.
Geprüft sind der Proposed-ADR-Entwurf unter `/tmp/545-adr-0141-entwurf/entwurf/docs/plan/adr/`, der zugehörige
Spec- und Architektur-Diff sowie `/tmp/545-adr-0141-entwurf/bau-und-abnahmeentscheidung.md`.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

**Eingangs-Kontext**

- `slice-545` §3, §6 und §7, Stand `61fa48af6`, sowie die
  [Verifikation der dritten Stufe](2026-12-21-slice-545-stufe3-verifikation.md).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- SPEC-401 Nr. 3 und 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5.
- `AGENTS.md` §4 sowie `harness/conventions.md` §Kritikalität von DoD-Punkten.
- `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- Operatorbedingung für neue Produktarbeit: konkret ausführbarer, unabhängig bestätigter vollständiger Abnahmeweg.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Target fehlt. | AGENTS.md §4 | ADR-Entwurf · `make api-compatibility-check` | nein | Fehlender Sensor |

Der Plan führt diesen Release-Sensor erst in `slice-513`. `repo.mk` enthält ihn am geprüften Stand noch nicht.
Die Fitness Function in R1 nennt damit einen zurzeit nicht ausführbaren Sensor. Die Entwurfskorrektur läuft separat.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Produktsemantik und Architektur | geprüft, ohne Befund |
| Zulässige Altformen und übrige Ausführungsprofile | geprüft, ohne Befund |
| Verpflichtende Bindung und Transaktionsausgänge | geprüft, ohne Befund am Zielbild |
| Vollständiger Abnahmeweg | geprüft, Startbedingung fehlt |

Die geplante Produktzusage setzt die tatsächliche, geprüfte Herkunftsgrundlage für Wahl, Wegwechsel, Folgeanlage und
Befehlsvorbereitung voraus. Rückgriff, `NO_EFFECT`, Replay, legitime Altformen und die bestehenden fachlichen Prüfungen
sind dabei einbezogen. Die Beobachtung gilt für die gegenwärtige Auswertung. Für die Historie setzt die Zusage die
semantisch vertragsgetreue Entstehung der gespeicherten Zustände voraus.

Die Zustands- und Satztabellen benennen die erforderlichen Nachweise für Auswertung, Historie, Erzeuger, Ports und
Transaktionen. Dem deduktiven Vorschlag fehlt eine qualifizierte, ausführbare Verifikationstoolchain samt
Refinement-Beweis für den tatsächlichen Kotlin- und SQL-Code und dessen Zusammenschaltung. Ein Beweis eines isolierten
Prüfkerns trägt allein diese Produktgarantie nicht. Die vorhandenen unabhängigen Zusatzbelege bestätigen ihre konkreten
Fälle. Die gemeinsame PostgreSQL-Schutzabnahme nach SPEC-401 Nr. 4 h) und
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) sowie die gegebenenfalls nötige
Entscheidung über tatsächlich gleichwertige Abnahme und Rot-Beleg sind weiterhin offen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlender Sensor.

## Verdikt

**Merge-blockierend:** ja. Der verbindlich geforderte vollständige Abnahmeweg ist nicht nachgewiesen. Die
Entscheidungsvorlage stellt das korrekt dar. Der Entwurf ist als dokumentierte Entwicklungsrichtung geeignet.
Die Annahme der ADR und ein weiterer Produktumbau unter der geltenden Operatorbedingung sind abzulehnen.
F-1 der ursprünglichen Slice-Verifikation bleibt offen. Der Review hat keine Tests ausgeführt.

**Übergabe:** Architect und Operator erhalten die Entscheidungsvorlage und den Befund zum nicht vorhandenen Sensor.
Eine vollständige Beweis- und Abnahmeform ist Voraussetzung einer erneuten Bauentscheidung.
