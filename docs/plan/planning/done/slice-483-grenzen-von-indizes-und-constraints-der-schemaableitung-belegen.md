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

**Ziel:** Die PostgreSQL-Schemaableitung prüft Schemadeklarationen für Indizes und Fremdschlüssel am
öffentlichen Ressourceneingang. Die Unit-Fälle belegen die zulässigen Formen und die konkrete Abweisung.
Der vorhandene Validator prüft die Spaltentypen von Gleichheitsindizes und erzeugten CHECKs vor der Ausgabe.
Der
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger)
übernimmt die gemessene Zahl der neu gedeckten Unit-Zeilen. Die vollständige Produktabnahme von
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)
umfasst Datenbankanwendung, Mandantenbetrieb, pseudonymisierte Felder, Portverträge bei eigener Persistenz
und DDL-Freiheit. Die Reproduzierbarkeit je Komposition bleibt Teil des gesonderten Abnahmenachweises.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — höchstens drei Liefer-Punkte. Gate-Läufe und Closure-Pflichten zählen getrennt.

- [x] Die öffentliche Ableitung akzeptiert gültige Indizes und Fremdschlüssel. Sie weist eine abweichende
      Spaltenreihenfolge, einen Gleichheitsindex im Quellenformat und eine unbekannte Constraint-Art gezielt ab.
- [x] Der reine Validator prüft Spaltenfolge und Typen der Gleichheitsregel sowie Spalten und Typen der erzeugten
      CHECKs. Der Bericht hält die tatsächlich zusätzlich gedeckten Zeilen und den Modulrest fest.
- [x] `make test` auf beiden JDKs, `make coverage-check`, `make stempel-check` und `make gates` sind grün.
      Der Sensorindex und die Sensorbeschreibung bilden die neue Fallbindung ab.
- [x] Getrennter Review- und Verifier-Bericht liegt in `docs/reviews/`.
- [x] Closure-Notiz mit Laufbelegen, Risikoausgängen, Registersichtung und Steering-Loop-Lerneintrag.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?
Die Tabelle hält Pfad-Kandidaten für §8 fest.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresSchemaTest.kt` in `blf-persistence-postgresql` | Unit-Fälle ergänzen | SPEC-256 Nr. 11 und SPEC-470 Nr. 5, 6 a), 8, 9. Die Ableitung und den reinen Validator an ihren Zusagen beobachten. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | Nachziehen | Die tatsächliche neue Fallbindung dokumentieren. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) | Lauf erzeugt | Die Fälle an die jeweils beobachtete Spec-Stelle binden. |
| `stempel/` | Lauf erzeugt | Echte Ergebnisse der bestandenen Einheiten übernehmen. |

| Fall | Gültiger Stand | Abweichung und beobachteter Ausgang |
|---|---|---|
| Führende Indexspalte | Format `1.0`, Index `[tenant_id, id]` in der Ausgabe | `[id, tenant_id]` scheitert an der führenden Mandantenspalte (SPEC-256 Nr. 11). |
| Format der Indexart | Format `1.0` gibt den gewöhnlichen Index auf `text,json` aus. Der abgeleitete Typstand belegt `1.1`. | `type: equality` in derselben Ressource scheitert an der Indexart (SPEC-470 Nr. 6 a), 8 und 9). |
| Constraint-Art | Der vorhandene Fall mit `linkedTables()` beobachtet den ausgegebenen Fremdschlüssel. | Eine unbekannte Art scheitert mit Ressource und Constraint-Name (SPEC-470 Nr. 5 und 9). |
| Typisierter Gleichheitsindex | Die Typableitung liefert `[tenant_id, a_code]` und der Validator akzeptiert `text,json`. | Der falsche Werttyp oder die umgekehrte Reihenfolge einer Installationstabelle scheitert an der Gleichheitsregel (SPEC-470 Nr. 6 a)). |
| Lokaler Fremdschlüssel | Der vorhandene Fall beobachtet den ausgegebenen Verweis mit führendem `tenant_id`. | Eine andere erste Quellspalte bei gültigem Zielschlüssel scheitert an der Mandantengrenze (SPEC-256 Nr. 11 b)). |
| Typisierter CHECK | Die Typableitung erzeugt den ENUM-CHECK für die TEXT-Spalte. | Falscher Typ oder fehlende Spalte scheitern vor der Ausgabe an der zugeordneten CHECK-Spalte (SPEC-470 Nr. 9). |

Im typisierten Orakel läuft `SchemaTableValidation.validate` auf der aus Snapshots abgeleiteten Struktur.
Die Reihenfolge des Gleichheitsindex wird zusätzlich an einer Installationstabelle geprüft, deren normale
Spalten und Primärschlüssel bei beiden Varianten gültig bleiben. Der CHECK-Fall beobachtet die Spalten- und
Typprüfung der erzeugten Struktur vor der Dateiausgabe.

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

**Lieferung.** Drei Ressourcenfälle prüfen Indexreihenfolge, Indexart im Quellenformat und die Menge der
Constraint-Arten. Ein weiterer Ressourcenfall prüft den lokalen Mandantenbezug im zusammengesetzten Fremdschlüssel.
Zwei Unit-Fälle prüfen im typisierten Schema die Spaltenfolge des Gleichheitsindex und die Spalte eines erzeugten
ENUM-CHECKs. Sie verwenden den produktiven Validator und prüfen jeweils die genaue Fehlerursache.
Die Tags benennen ihre konkreten SPEC-256- und SPEC-470-Aussagen.

**Messung.** Der Lieferstand `17950583b` erreicht 2.319 von 3.240 Unit-Zeilen
(71,5 %), ein Plus von 6 gedeckten Zeilen gegenüber Slice 482. Die Untergrenze beträgt 70 %.
Bis zum Modulziel fehlen 273 Zeilen bei diesem Nenner.

**Läufe.** Die sechs neuen Fälle bestanden auf JDK 21 und JDK 25. Die zulässigen Varianten der Testdaten auf
`d15951cb9` ließen im getrennten Prüfbaum je sechs erwartete Fehler-Assertions scheitern. Die Gegenprobe
endete um 21:15:44 MEZ mit Make-Exit 2. Die Integrations- und Generatorstempel waren gültig.
Neu ausgeführte PostgreSQL-Fälle bestanden vollständig (145).
`make gates` endete auf `17950583b` um 21:25:00 MEZ mit Exit 0.
Der Lieferdiff ist nach SPEC-542 Anm. 10 Nr. 7 auf E2E-Auslöser abgeglichen. Der Diff betrifft
Modul-Unit-Fälle, Harness-Beschreibung und Nachweise.

[Review](../../../reviews/2026-12-16-slice-483-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-483-abschluss-verifikation.md) tragen die getrennten Befunde.

**Validierung.** n/a · reine Test- und Nachweisarbeit.

**Risikoausgänge.** Die spezifischen Diagnoseausgänge unterscheiden die Ablehnungen. Die Matrix-Tags
binden die Satzteile an die bestehenden Eingänge. Das vollständige Boundary-Kriterium wird in der Welle separat geführt.

**Steering-Loop.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist gesichtet. Technische Pfade und Fehlerorakel tragen die jeweils beobachtete Norm. Keine neue Beobachtung.
Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Die Schemaableitung ist im Persistenzadapter mit eigenen Test- und
Coverage-Ausgängen gebunden.

**Vorgelagert — offene Beobachtungen sichten.**
[Aussage über den Messumfang hinaus](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
und [Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md).
Die Tags folgen den tatsächlich geprüften Satzteilen.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
