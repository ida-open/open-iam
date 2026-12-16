# Slice slice-483: Grenzen von Indizes und Constraints der Schemaableitung belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:**
[SPEC-256](../../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)
Nr. 11 · [SPEC-470](../../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) Nr. 5, 6 a), 8 und 9 ·
[SPEC-446](../../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 2.

**Verantwortlich:** Codex (Zweig `slice-483`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die PostgreSQL-Schemaableitung prüft gewöhnliche Schemadeklarationen für Indizes und Fremdschlüssel
an den bestehenden Eingängen. Die Unit-Fälle belegen die Form zulässiger Indizes und die gezielte Ablehnung
abweichender Deklarationen. Der Schnitt betrifft Schemaformen und ist auf den vorhandenen Validator begrenzt.
Der
[Startabgleich von Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger)
übernimmt die gemessene Zahl der neu gedeckten Unit-Zeilen. Die vollständige Produktabnahme von
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)
folgt den dort beschriebenen Kriterien.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — höchstens drei Liefer-Punkte. Gate-Läufe und Closure-Pflichten zählen getrennt.

- [ ] Die öffentliche Ableitung akzeptiert ein gültiges Grundschema und weist abweichende Indexspalten,
      eine für das Format unzulässige Indexart und eine unbekannte Constraint-Art am richtigen Orakel ab.
- [ ] Der produktive reine Validator prüft die für einen Gleichheitsindex verbindliche Reihenfolge und Spaltentypen.
      Der Bericht hält die tatsächlich zusätzlich gedeckten Zeilen und den Modulrest fest.
- [ ] `make test` auf beiden JDKs, `make coverage-check`, `make stempel-check` und `make gates` sind grün.
      Der Sensorindex und die Sensorbeschreibung bilden die neue Fallbindung ab.
- [ ] Getrennter Review- und Verifier-Bericht liegt in `docs/reviews/`.
- [ ] Closure-Notiz mit Laufbelegen, Risikoausgängen, Registersichtung und Steering-Loop-Lerneintrag.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?
Die Tabelle hält Pfad-Kandidaten für §8 fest.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresSchemaTest.kt` in `blf-persistence-postgresql` | Unit-Fälle ergänzen | SPEC-256 Nr. 11 und SPEC-470 Nr. 5, 6 a), 8, 9. Die Ableitung und den reinen Validator an ihren Zusagen beobachten. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | Nachziehen | Die tatsächliche neue Fallbindung dokumentieren. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) | Lauf erzeugt | Die Fälle an die jeweils beobachtete Spec-Stelle binden. |
| `stempel/` | Lauf erzeugt | Echte Ergebnisse der bestandenen Einheiten übernehmen. |

Die gültige Modulressource verwendet das Quellenprofil `1.0`. Ihre gewöhnliche Indexdefinition beginnt mit
`tenant_id`. Die negative Variante ändert nur die Reihenfolge der Indexspalten und erhält den gültigen
Primärschlüssel. Der Gleichheitsindex in `1.0` scheitert an der Formprüfung. Eine normale Fremdschlüsselressource
wird mit einer unbekannten Constraint-Art variiert. Beide Parserfälle prüfen die konkrete Fehlerursache.
Die positive Modulableitung vergleicht den tatsächlichen Index- bzw. Fremdschlüsselinhalt.

Den Typvertrag für Gleichheitsindizes prüft `SchemaTableValidation.validate` am typisierten Schema mit zwei
unterschiedlichen Spalten. Zum zulässigen Paar `text, json` kommt eine sonst gültige Deklaration mit falschem
Wertspaltentyp. Der Positivbeleg für das Format `1.1` bleibt die aus Typen abgeleitete Datei.

Die Prüfreichweite ergibt sich aus den wirklichen Fällen. Die neuen Tags bezeichnen die geprüften Satzteile.
Die gemessene Ausgangsbasis steht in
[Slice 482 §7](../done/slice-482-jdbc-bindung-von-zaehlersitzung-und-audit-kopf-trennen.md#7-closure-notiz).
Vor dem Review steht eine gezielte Gegenprobe mit synthetischen Testdaten im getrennten Prüfbaum. Das Orakel
vergleicht die konkrete Fehlermeldung. Die Gegenprobe ändert ausschließlich Test-Fixture oder Sollwert.
Der E2E-Auslöser wird am exakten Diff gemäß SPEC-542 Anm. 10 Nr. 7 abgeglichen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Ausgangsmessung in Slice 482 ist auf `main` veröffentlicht.
Der Modulplatz für PostgreSQL-Persistenz ist frei. Die Ableitungsfälle verwenden die vorhandenen Eingänge.

- `in-progress` → `next`: Ein ausgewähltes Orakel erfordert eine Entscheidung zur zugesagten Schemaform.
- `in-progress` → `open`: Ein laufender Slice belegt dieselben Schemaquellen.

## 5. Closure-Trigger

Die neuen Ableitungs- und Validierungsfälle sind auf beiden JDKs grün. Matrix, Messvergleich und die gezielte
Gegenprobe tragen die Testaussagen. Vollgate, gültige Stempel und getrennte Rollenberichte sind verankert.

## 6. Risiken und offene Punkte

- Eine Variante scheitert an einer früheren Regel. Jede Variante beobachtet die vorgesehene Abweisungsursache.
  **Ausgang** · siehe §7.
- Die Matrix kann den Teilbeleg breiter lesen. Die Tags benennen nur die ausgeführten Sätze.
  **Ausgang** · siehe §7.

## 7. Closure-Notiz

Der Lieferlauf trägt hier Messstand, Prüfausgänge, Risikoausgänge, Registersichtung und Steering-Loop ein.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Die Schemaableitung ist im Persistenzadapter mit eigenen Test- und
Coverage-Ausgängen gebunden.

**Vorgelagert — offene Beobachtungen sichten.**
[Aussage über den Messumfang hinaus](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
und [Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md).
Die Tags folgen den tatsächlich geprüften Satzteilen.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
