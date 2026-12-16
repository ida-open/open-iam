# Slice slice-477: Ablehnungen am Objektport belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** [SPEC-012](../../../../spec/specification.md#4-fehler-codes-und-logging-felder).
[SPEC-042](../../../../spec/specification.md#spec-042--security-context) und
[SPEC-382](../../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 2
beschreiben die benachbarten Voraussetzungen und Prüfschritte.

**Verantwortlich:** Codex (Zweig `slice-477`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der lokale `ObjectCommandPort` belegt bei verweigernder Policy und bei einer inaktiven zugeordneten
Identität den neutralen Fehler `ACCESS_DENIED` und einen unveränderten festgeschriebenen Fachzustand.

Der Slice verwendet gewöhnliche Objektanfragen mit synthetischen Testwerten am bereits implementierten
Anlagepfad. Er liefert Unit-Tests, Fallbindung und Prüfdokumentation.
[SPEC-046](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) bleibt der Verweis auf SPEC-012.
[SPEC-129](../../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes) trägt die Abbildung
im REST-Adapter. Die vollständigen Verträge zu Sicherheitskontext, Policy und Abnahmekriterien haben
eigene Träger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die zwei in §3 beschriebenen fachlich gültigen Anlageanfragen laufen durch `ObjectComponent`
      und den produktiven `DefaultAuthorizationStep`. Die Policy-Verweigerung wird bei einer aktiven
      Identität als genau eine Frage zu `object.create` beobachtet. Bei der aufgelösten inaktiven
      Identität bleibt die Zahl der Policy-Fragen null.
- [ ] Beide Fälle belegen am Aufrufer `BlfException` mit Code und Nachricht exakt `ACCESS_DENIED`
      und ohne angehängte Ursache, unterdrückte Ausnahme oder fachliche Zusatzfelder. Die
      gespeicherten Werte, ihre Historie und die festgeschriebenen Folgeeffekte entsprechen
      dem Vorzustand. Die Satztabelle bindet vorhandene Prüffälle für die ergänzenden Ausprägungen ein.
- [ ] Die Berichte auf JDK 21 und JDK 25 bestätigen beide Fälle. Nach vollständiger fachlicher
      Deckung führen die Fall-Tags zu genau einem Matrixabgang, SPEC-012. Zugangs- und Befundlisten
      bleiben leer. Der Vergleich mit `main` und die JUnit-Berichte stehen in §7.
- [ ] Die Sensoren weisen die neue Fallbindung aus. `make contract-test`, `make gates` und
      `make stempel-check` belegen den exakten Technikstand. Ungültige Integrations- und
      Generatorstempel werden nach der geltenden Stempelregel erneuert.
- [ ] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`.
- [ ] §7 verankert die Closure-Notiz, den Steering-Loop-Lerneintrag, die Registersichtung und
      zu jedem Risiko einen Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing` · Unit-Test `ObjectPortAuthorizationTest.kt` im Paket `io.github.pt9912.openiam.blf.testing` | neu | Zwei reguläre Abweisungen am Anlageport und Vorher-/Nachher-Orakel nach SPEC-012. |
| [`ObjectPortKernelFixture.kt`](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ObjectPortKernelFixture.kt) | update | `bindComponent` nimmt optional den produktiven Autorisierungsschritt für diese Tests an. |
| [`SecurityTest.kt`](../../../../blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/SecurityTest.kt) | bedingt | Falls der vorhandene normale Rollenfall den Fehlertext offen lässt, dort gezielt die neutrale Nachricht ergänzen. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Die Bindung des Objektport-Nachweises an die Unit-Prüfung ausweisen. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) | erzeugt | Regulären Lauf und Vergleich mit veröffentlichtem Ausgang festhalten. |
| `stempel/` | Läufe schreiben | Aktuelle, ausschließlich vom bestandenen Target erzeugte Einheiten liefern. |

| Zulässige fachliche Eingabe | Zustand am Autorisierungsschritt | Erwarteter Ausgang |
|---|---|---|
| Anlage eines gültigen `item` mit frischer Befehlskennung in einem regulären Mandantenkontext | Aufgelöste aktive Person. Die Fixture-Policy beantwortet `object.create` mit `DENY`. | Genau eine aufgezeichnete Frage zum Antrag. Der Aufrufer erhält das gemeinsame Fehlerorakel. Der festgeschriebene Zustand entspricht dem Vorzustand. |
| Dieselbe gültige Anlage mit frischer Befehlskennung und regulär zugeordneter Person | Dieselbe Zuordnung liefert für diese Person `active = false`. Eine grundsätzlich erlaubende Fixture-Policy zeichnet ihre Anfragen auf. | Keine Policy-Frage. Der Aufrufer erhält das gemeinsame Fehlerorakel. Der festgeschriebene Zustand entspricht dem Vorzustand. |

| Satzteil und zugehörige Prüfbedingung | Träger oder begründete Prüfgrenze |
|---|---|
| SPEC-012 · „Policy verweigert“ | Neuer Anlagefall mit aktivem Principal. Das Orakel sieht die fachlich zugehörige `object.create`-Frage und die Verweigerung nach SPEC-382 Nr. 2 f). |
| SPEC-012 · „Principal nicht berechtigt“ | Neuer Anlagefall mit aufgelöster inaktiver Identität und null Policy-Fragen nach SPEC-382 Nr. 2 c). Die veröffentlichten Kontext- und Rollenfälle in `SecurityTest` tragen Ergänzungen nach SPEC-042 a) und SPEC-382 Nr. 2 d). |
| SPEC-012 · `ACCESS_DENIED`, keine Mutation, keine sensiblen Details | Beide neuen Fälle vergleichen den festgeschriebenen Zustand und die neutrale Ausnahme am Port. Der normale Rollenfall erhält bei Bedarf zusätzlich das Nachrichtenorakel. |
| §4 · Die Codes sind transportfrei | Der Aufrufer beobachtet den Bibliotheksfehler. HTTP-Status und Fehlerabbildung trägt SPEC-129. |
| SPEC-042 und SPEC-382 · Einzelregeln der Querverträge | Neue Orakel tragen die beiden Ursachengruppen von SPEC-012. Die übrigen Regeln haben getrennte Nachweispflichten. |
| SPEC-046 · Verweis | SPEC-012 ist die maßgebliche eigene Festlegung. |

Die Testbindung nutzt bestehende Registry, Policy-Lesesicht und Identitätszuordnung. Der Parameter
behält den bisherigen Test-Default. Der Test liest den festgeschriebenen Zustand über
[`ObjectPortKernelState`](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ObjectPortKernelState.kt).
`snapshot()` umfasst Objekte, Relationen, Befehlsbuch, Jobs, offene Ursachen, Neuberechnungsblockaden, Outbox,
Löschprotokoll und Audit. Die separat lesbare Objekthistorie geht zusätzlich in den Vergleich ein.
Für die gewöhnliche Objektanlage umfasst der Vergleich auch das unveränderte Audit der Fixture.

**Ausgang und Messung.** Auf `223f855ee` steht SPEC-012 in der
[Matrix unter „Ohne Nachweis“](../../../developer/spec-abdeckung.md#ohne-nachweis).
`git diff --name-status d12718ce8..223f855ee -- blf/testing/blf-testing/src/test/ blf/core/blf-security/src/test/`
findet keine Abweichung vom Architektur-Sichtstand. Der veröffentlichte Fallbericht zu `9d56d077f`
belegt die vorhandenen Fälle zu inaktivem Principal, Kontext, Systemrolle und Policy-Entscheidung.
Der erste reguläre Lauf misst die zwei neuen Fälle auf beiden JDKs vor der Matrixzuordnung.
Bei fachlich vollständigen und bestandenen Orakeln bindet `make spec-abdeckung` die Fall-Tags an
die Messergebnisse. §7 nennt den Vergleich der beiden Blöcke „Ohne Nachweis“ auf veröffentlichter Basis
und Technikstand und verankert die Fallliste. Eine getrennte Gegenwertprobe mit abweichender
Fehlererwartung belegt je Fall die Wirksamkeit des Fehlerorakels.

Der Zuschnitt erfasst zwei neue Fälle in einer Klasse und eine bestehende Fixture-Datei.
Die bestehende Datei des Rollenfalls kommt bei der beschriebenen Beleglücke hinzu.
Die Testdateien liegen außerhalb der Pfade der PostgreSQL-Slices 474 und 350. Die Lieferfolge koordiniert
Sensorindex, erzeugte Matrix und Stempel auf dem aktuellen `main`. Der Lieferdiff nach dem letzten
Abgleich mit `main` entscheidet über die E2E-Pflicht. Bei einem Auslöser nach SPEC-542 Anm. 10 Nr. 7
laufen alle E2E-Targets nach Nr. 6 b) auf diesem Stand vor der Zusammenführung nach `main`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die veröffentlichte Matrix führt SPEC-012 unter „Ohne Nachweis“.
Der Pfadabgleich zu den laufenden Slices ergibt freie Unit-Dateien für den Objektport. Die
Schreibreihenfolge für Sensorindex, Matrix und Stempel ist mit dem aktuellen Lieferlauf abgestimmt.
[Slice 454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) aus Welle 004
schreibt den Produktionspfad in `blf-engine`. Dieser Slice schreibt Unit-Quellen in `blf-testing`
und bedingt in `blf-security`. Der Pfadabgleich ergibt getrennte Quellsätze.

**Rückführungen**

- `in-progress` → `next`: Ein reguläres Orakel benötigt eine zusätzliche fachliche Fallgruppe außerhalb von §3.
- `in-progress` → `open`: Eine Zusage von SPEC-012 fehlt im vorhandenen Portverhalten oder ein Unit-Pfad ist belegt.

## 5. Closure-Trigger

Die JUnit-Berichte beider JDKs bestätigen beide fachlichen Abweisungen. Die Matrixdifferenz
führt genau SPEC-012. Vollgate, echte Stempel, getrennte Rollenberichte und E2E-Auslöserprüfung
liegen auf dem Lieferstand vor. §7 verankert die Belege und den Steering-Loop-Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine vorgelagerte Abweisung kann denselben Fehlercode liefern. Das Policy-Frageorakel und die beobachtete
  Auflösung der zugeordneten Person halten die beiden fachlichen Pfade auseinander.
  **Ausgang** · bei Closure eintragen.
- Eine Teildeckung der Fehlerzusage würde eine zu breite Matrixzuordnung geben. Die Satztabelle
  und beide Messungen sind Voraussetzung für den Tag.
  **Ausgang** · bei Closure eintragen.

## 7. Closure-Notiz

- **Was hat funktioniert:** Bei Closure aus den Laufbelegen übernehmen.
- **Was ging anders als geplant:** Bei Closure aus Review und Verifikation übernehmen.
- **Prüfbelege und Matrixdifferenz:** Laufstand, JDK-Berichte, Gegenwerte, Stempel und Abgänge eintragen.
- **Steering-Loop und Register:** Befund zum Satzbezug und tatsächlichen Folgepfad eintragen.
- **Risiken aus §6:** Jeweils einen belegten Ausgang eintragen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die
vorhandenen Testmodule und ihre gemeinsame Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
führt im gesichteten Register 33 Belege. Die Satztabelle verbindet den Tag mit den tatsächlich
beobachteten Ursachengruppen, Fehlerdaten und dem festgeschriebenen Zustand.

Alle berührten Sub-Areas sind GF.
