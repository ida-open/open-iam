# Slice slice-475: Abweisung fehlender und nicht typprüfbarer Regelstände belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:**
[SPEC-030](../../../../spec/specification.md#4-fehler-codes-und-logging-felder)
als einzige Matrixzuordnung.
[SPEC-463](../../../../spec/specification.md#spec-463--paketdatei-digest-und-unterschriften)
Nr. 5 und
[SPEC-457](../../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) Nr. 2
zur Bestandsbindung. SPEC-542 Anm. 10 und SPEC-545 Anm. 12 regeln Prüfstand und Matrix.

**Verantwortlich:** Codex (Zweig `slice-475`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die regulären Unit-Tests belegen, dass die Auswertung bei einem fehlenden gebundenen Regelstand
und die Objektanlage bei einem nicht mehr typprüfbaren aktiven Stand mit `RULE_SNAPSHOT_UNAVAILABLE` enden und
keine fachliche Mutation hinterlassen.

Der Schnitt umfasst die zwei Testdateien aus §3 und ihre Nachweisführung. Die bestehende Digest-Abweisung ist
ein Begleitorakel. Laufzeit-, Port- und Datenbankverträge, die Coverage-Untergrenzen und die vollständigen
Verträge aus SPEC-457 sowie SPEC-463 folgen ihren bestehenden Trägern.

## 2. Definition of Done

- [ ] Der Prozessschritt verliert in der Fixture seinen zuvor gebundenen Stand und erhält
      `RULE_SNAPSHOT_UNAVAILABLE`. Der bestehende Lesepfad führt keine ausstehende Schreiboperation ein.
- [ ] Eine gültige Objektanlage erzeugt zuerst einen Auftrag. Derselbe gespeicherte aktive Stand ist beim
      nächsten Start gegen ein boolesches statt textuelles Zielattribut nicht typprüfbar. Die neue Anlage
      meldet `RULE_SNAPSHOT_UNAVAILABLE` mit der Typursache. Objektbestand, Historie, Outbox, Befehlsbuch
      und Nachberechnungsaufträge sind nach dem Fehler gleich dem vorigen sichtbaren Stand.
- [ ] `make test` belegt beide Unit-Orakel auf JDK 21 und JDK 25. `make spec-abdeckung` bindet beide geprüften
      Fälle an SPEC-030. Gegen den veröffentlichten Ausgangsstand geht exakt diese Zeile aus *Ohne Nachweis* ab.
      Die Zugangs- und Befundlisten sind leer.
- [ ] `make contract-test`, `make gates` und der Stempelabgleich sind am technischen Nachweisstand belegt.
      Ungültige Integrations- oder Generator-Einheiten werden nach der geltenden Stempelregel erneuert.
- [ ] Sensorindex und Beschreibung der Unit-Prüfung folgen der neuen Fallbindung.
- [ ] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`; §7 enthält sie, Risikoausgänge,
      die Registersichtung und den Steering-Loop-Lerneintrag.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [`RecalculationRuleStandTest.kt`](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRuleStandTest.kt) | neu | Produktiver Objektpfad und Typprüfung mit Fixture-Neustart, fachliche Bestände vor und nach Abweisung vergleichen. |
| [`ProcessStepEvaluationTest.kt`](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProcessStepEvaluationTest.kt) | update | Fest gebundene Version in der Fixture entfernen, neueren Stand behalten und den tatsächlichen Fehler prüfen. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Regelstand-Fallbindung für die beiden Unit-Module dokumentieren. |
| [`docs/developer/spec-abdeckung.md`](../../../developer/spec-abdeckung.md) | erzeugt | Regulären Matrixlauf und Vergleich mit veröffentlichtem Ausgang festhalten. |
| `stempel/` | Läufe schreiben | Gelaufene und bestandene Einheiten samt Bericht und Messdateien liefern. |

Ausgangsinventar auf `d85f4f8dd` nach Testdatei, `@Test`-Methoden und `@spec`-Zeilen im Quelltext.

| Datei | Fälle | Vorhandene Tag-Zeilen | Geplante Zuordnung |
|---|---:|---:|---|
| `RecalculationRuleStandTest.kt` | 0 | 0 | SPEC-030 am neuen Typdriftfall in eigener Klasse. |
| `ProcessStepEvaluationTest.kt` | 5 | 5 | SPEC-030 am vorhandenen Fall mit nun lebensnaher Bindungs-Fixture. |

| Satz aus SPEC-030 | Vollständiges Orakel im Schnitt |
|---|---|
| Gepinnter Stand fehlt. | `ProcessStepEvaluationTest`: „fehlende gebundene Version und abweichender Digest melden verschiedene Fehler“. Die zuvor verfügbare Version wird entfernt, während die neuere aktive bleibt. Der fehlende Stand meldet den eigenen Fehler. |
| Der aktive Stand ist gegen die Typen nicht mehr prüfbar. | `RecalculationRuleStandTest`: „Anlage nach Typwechsel lehnt den aktiven Regelstand ab“. Die gültige Voranlage und ihr Auftrag zeigen den zuvor benutzbaren Stand. Neue Komponente und Typprüfung treffen danach auf den unveränderten Regelstand und den geänderten Attributtyp. |
| Die Ablehnung liefert einen expliziten Fehler und keine Mutation. | Beide Wege prüfen den Fehlercode. Der Prozessfall benutzt die bestehende Schreiblistenprüfung. Der Objektfall prüft die fachlich sichtbaren Bestände nach der Transaktionsrücknahme. |

Die Objektprüfung vergleicht den sichtbaren Zustand nach Abschluss der Transaktion. Der Entfernungsfall benutzt
den Zustand des Testkatalogs. Die Matrix erhält nur SPEC-030. Der Verifier prüft in separater Prüfkopie gezielte
Gegenwerte für das jeweilige Fehlerorakel und berichtet die tatsächlich beobachteten Assertion-Ausgänge je JDK.

Der vorgesehene Diff betrifft zwei Unit-Testdateien, Markdown und erzeugte Stempel. Er trifft keine
Kompositionsdatei unter `referenzanwendung/`, kein E2E-Skript und keinen Rahmen nach SPEC-513 Anm. 6 Satz 3.
Daher löst dieser Schnitt keine E2E-Pflicht nach SPEC-542 Anm. 10 Nr. 7 aus. Der Abgleich erfolgt am
tatsächlichen Lieferdiff. Der gültige Stand aller Integrations- und Generatorstempel bleibt eine Pflicht.

**Erster Vorablauf:** Auf `d85f4f8dd` endete `make coverage-check spec-abdeckung` um 16:32:30 MEZ mit Exit 0.
Zu diesem Messstand befand sich der neue Fall in `RecalculationTest`. Beide JDKs führten dort 31 Fälle und in
`ProcessStepEvaluationTest` fünf Fälle aus, jeweils ohne Fehler und Auslassung. Die Fallliste wies beide Methoden
mit `SPEC-030` und `PASS` aus. Die offene Matrix fiel von 496 auf 495 Festlegungen. Der einzige Abgang war
`SPEC-030`. Zugänge und Befunde waren leer.

Die eigene Klasse hält die vom Vollgate geprüfte Klassengröße ein. Die Fallbindung der aufgeteilten Suite wird
im technischen Nachweislauf erneut gemessen.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 473](../done/slice-473-schemasummen-und-pseudonymformate-belegen.md) ist veröffentlicht abgeschlossen.
Der reguläre Vorablauf belegt beide Unit-Orakel auf beiden JDKs und genau die Zuordnung SPEC-030.
Beim Anspruch sind die Testdateien, Sensorbindung, Matrix- und Stempelpfade mit den aktiven Läufen abgeglichen.
Die WIP-Regel der Modulfolge gilt. Gemeinsame Veröffentlichungsdateien werden nacheinander übernommen.

**Rückführungen**

- `in-progress` → `next`, wenn ein Zeilennachweis einen weiteren Produktionspfad oder eine eigene Etappe braucht.
- `in-progress` → `open`, wenn der Vorabbeleg auf der Anspruchsbasis ausbleibt oder die Pfade belegt sind.

## 5. Closure-Trigger

Auf dem technischen Nachweisstand bestehen die beiden Unit-Orakel auf beiden JDKs. Die Fallliste weist
beide Zuordnungen aus, und die Matrixdifferenz enthält genau den belegten Abgang. Vollgate, echte Stempel,
getrennte Rollenberichte und E2E-Triggerprüfung liegen vor. §7 verankert Stand, Ausgänge und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein bereits geladener Regelstand könnte die erneute Typprüfung überdecken. Das Orakel verwendet eine frische
  Objektkomponente mit neuem Typkatalog und denselben gespeicherten Stand. **Ausgang** · bei Closure eintragen.
- Ein Fehler nach vorgemerkten Schreibzugriffen könnte als Fehler vor allen Zugriffen gelesen werden.
  Das Orakel prüft den fachlichen Zustand nach der Rücknahme. **Ausgang** · bei Closure eintragen.

## 7. Closure-Notiz

- **Was hat funktioniert:** Bei Closure aus den Laufbelegen übernehmen.
- **Was ging anders als geplant:** Bei Closure aus Review und Verifikation übernehmen.
- **Prüfbelege und Matrixdifferenz:** Laufstand, Exit, Uhrzeit, JDK-Berichte und tatsächliche Schlüssel ergänzen.
- **Steering-Loop-Eintrag, Register und Risikoausgänge:** Bei Closure mit den auflösbaren Belegen ergänzen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Repo-Sub-Area `*` (ALL) umfasst die zwei Unit-Module
und die gebundene Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
führt die Grenze je Orakel. Beide Tags benennen den jeweils beobachteten Zweig von SPEC-030.

Alle berührten Sub-Areas sind GF.
