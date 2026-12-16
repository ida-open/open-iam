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

**Ziel:** Der lokale `ObjectCommandPort` belegt bei verweigernder Policy und bei inaktiver zugeordneter
Identität den neutralen Fehler `ACCESS_DENIED`. Bei der gewöhnlichen Anlage ohne Relation bleiben
Objekt-Insert, Ledger-Put, Event-Writer und Audit-Append jeweils ohne Aufruf.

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

- [x] Die zwei in §3 beschriebenen fachlich gültigen Anlageanfragen laufen durch `ObjectComponent`
      und die produktiv verketteten Schritte `IdentityReadAuthorization` und `DefaultAuthorizationStep`.
      Das Orakel erfasst die Zuordnung in derselben Mandantentransaktion. Die Policy-Verweigerung
      ergibt bei aktiver Identität genau eine Frage zu `object.create`. Bei inaktiver Identität
      bleibt die Zahl der Policy-Fragen null.
- [x] Beide Fälle belegen am Aufrufer `BlfException` mit Code und Nachricht exakt `ACCESS_DENIED`
      und ohne angehängte Ursache, unterdrückte Ausnahme oder fachliche Zusatzfelder. Die
      Wächter für Objekt-Insert, Ledger-Put, Event-Writer und Audit-Append bleiben unangetastet.
      Beide Aufrufe enden vor dem gemeinsamen Schreibpfad der regulären Anlage ohne Relation.
      Die Satztabelle bindet vorhandene Prüffälle für die ergänzenden Ausprägungen ein.
- [x] Die Berichte auf JDK 21 und JDK 25 bestätigen beide Fälle. Nach vollständiger fachlicher
      Deckung führen die Fall-Tags zu genau einem Matrixabgang, SPEC-012. Zugangs- und Befundlisten
      bleiben leer. Der Vergleich mit `main` und die JUnit-Berichte stehen in §7.
- [x] Die Sensoren weisen die neue Fallbindung aus. `make contract-test`, `make gates` und
      `make stempel-check` belegen den exakten Technikstand. Ungültige Integrations- und
      Generatorstempel werden nach der geltenden Stempelregel erneuert.
- [x] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`.
- [x] §7 verankert die Closure-Notiz, den Steering-Loop-Lerneintrag, die Registersichtung und
      zu jedem Risiko einen Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/kotlin/…/komposition/ObjectPortAuthorizationTest.kt` | neu | Zwei reguläre Abweisungen am Anlageport mit echter Identitäts- und Policy-Bindung, neutralem Fehler und vier beobachteten Schreibgrenzen. |
| [`CompositionReadProbe.kt`](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/CompositionReadProbe.kt) | wiederverwenden | Mandantenbestand und Transaktion in derselben Unit-Komposition beobachten. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Die Bindung des Objektport-Nachweises an die Unit-Prüfung ausweisen. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) | erzeugt | Regulären Lauf und Vergleich mit veröffentlichtem Ausgang festhalten. |
| `stempel/` | Läufe schreiben | Aktuelle, ausschließlich vom bestandenen Target erzeugte Einheiten liefern. |

| Zulässige fachliche Eingabe | Zustand am Autorisierungsschritt | Erwarteter Ausgang |
|---|---|---|
| Anlage eines gültigen `item` ohne Relation mit frischer Befehlskennung in einem regulären Mandantenkontext | Aufgelöste aktive Person. Die Fixture-Policy beantwortet `object.create` mit `DENY`. | Genau eine aufgezeichnete Frage zum Antrag. Der Aufrufer erhält die neutrale Ausnahme. Ein Aufruf einer der vier Schreibgrenzen ließe den Test sofort fehlschlagen. |
| Dieselbe gültige Anlage ohne Relation mit frischer Befehlskennung und regulär zugeordneter Person | Dieselbe Zuordnung liefert für diese Person `active = false`. Eine grundsätzlich erlaubende Fixture-Policy zeichnet ihre Anfragen auf. | Keine Policy-Frage. Der Aufrufer erhält die neutrale Ausnahme. Ein Aufruf einer der vier Schreibgrenzen ließe den Test sofort fehlschlagen. |

| Satzteil und zugehörige Prüfbedingung | Träger oder begründete Prüfgrenze |
|---|---|
| SPEC-012 · „Policy verweigert“ | Neuer Anlagefall mit aktivem Principal. Das Orakel sieht die fachlich zugehörige `object.create`-Frage und die Verweigerung nach SPEC-382 Nr. 2 f). |
| SPEC-012 · „Principal nicht berechtigt“ | Neuer Anlagefall mit aufgelöster inaktiver Identität und null Policy-Fragen nach SPEC-382 Nr. 2 c). Die veröffentlichten Kontext- und Rollenfälle in `SecurityTest` tragen Ergänzungen nach SPEC-042 a) und SPEC-382 Nr. 2 d). |
| SPEC-012 · `ACCESS_DENIED`, keine Mutation, keine sensiblen Details | Beide Fälle belegen die neutrale Ausnahme am Port und null Aufrufe von Objekt-Insert, Ledger-Put, Event-Writer und Audit-Append. Die Ablehnung liegt im produktiven Anlagepfad jeweils vor der gemeinsamen Schreibverarbeitung. Der Rollenfall bleibt ergänzender Bestandsbeleg. |
| §4 · Die Codes sind transportfrei | Der Aufrufer beobachtet den Bibliotheksfehler. HTTP-Status und Fehlerabbildung trägt SPEC-129. |
| SPEC-042 und SPEC-382 · Einzelregeln der Querverträge | Neue Orakel tragen die beiden Ursachengruppen von SPEC-012. Die übrigen Regeln haben getrennte Nachweispflichten. |
| SPEC-046 · Verweis | SPEC-012 ist die maßgebliche eigene Festlegung. |

Die Komposition bindet die echte `IdentityReadAuthorization` um den echten `DefaultAuthorizationStep`
wie in
[`Basiskomposition`](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt).
Der [bestehende Objektportfall](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityReadAuthorizationTest.kt)
zeigt die lokale Komposition mit `ObjectComponent`. Für die neuen Fälle liefern Testports einen per
Mandant und Principal zugeordneten Identitätszustand sowie gewöhnliche Policy-Entscheidungen.
Die Auflösung und die gegebenenfalls anschließende Policy-Frage gehören zur selben Transaktion.
Der Aufruf erfolgt über den regulären `ObjectCommandPort.create`.

Das Unit-Orakel beobachtet Objekt-Insert, Ledger-Put, Event-Writer und Audit-Append an den
angebundenen Testports. Jeder Aufruf an einer dieser Grenzen löst sofort einen Assertion-Fehler aus.
Die gewöhnliche Anlage ohne Relation endet in beiden Fällen im produktiven Port vor dem
gemeinsamen Schreibpfad. Der Beleg umfasst diese vier Portgrenzen der konkreten Anlage.
Falls der Zuschnitt dafür eine neue Produktnaht oder Build-Abhängigkeit erfordert,
greift die Rückführung in §4.

**Ausgang und Messung.** Auf dem veröffentlichten `9884d18ec` führt die
[Matrix unter „Ohne Nachweis“](../../../developer/spec-abdeckung.md#ohne-nachweis) weiterhin SPEC-012.
Die ungetaggte Vorprobe auf diesem Anspruch mit zusätzlichem Unit-Diff in `blf-testing` und
`blf-security` endete um 18:03:53 MEZ mit Exit 0. Die JUnit-Berichte zeigen je zwei bestandene
Fälle auf JDK 21 und JDK 25. Diese Belege dienen als Vorprobe außerhalb der Lieferung.
Die neue Referenzbindung wird auf beiden JDKs vor der Matrixzuordnung regulär gemessen.
Bei vollständigen und bestandenen Orakeln bindet `make spec-abdeckung` die beiden Fälle
an SPEC-012. Die Liefermessung vergleicht den offenen Matrixblock, und eine getrennte
Gegenwertprobe prüft die Wirksamkeit des Fehlerorakels.

Die Teständerungen liegen allein im Unit-Paket `komposition` der Referenzanwendung.
Die Lieferfolge koordiniert Sensorindex, erzeugte Matrix und Stempel auf dem aktuellen `main`.
Der Pfad unter `referenzanwendung/` löst nach SPEC-542 Anm. 10 Nr. 7 die E2E-Pflicht aus.
Nach Nr. 6 b) laufen alle E2E-Targets nacheinander auf dem Lieferstand nach dem letzten Abgleich
mit `main` und vor der Zusammenführung. §7 nennt je Target Exit 0 und Commit.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): SPEC-012 steht in der veröffentlichten Matrix unter „Ohne Nachweis“.
Der Komponentenabgleich nach Welle §5 weist freie Unit-Dateien der Referenzanwendung aus. Die
Schreibreihenfolge für Sensorindex, Matrix und Stempel ist mit dem aktuellen Lieferlauf abgestimmt.

[Slice 454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) aus Welle 004
bearbeitet `blf-engine` und den `RecalculationRunnerClaimTest` in `blf-testing`. Damit ist auch
`blf-testing` als Komponente belegt. Slice 477 verwendet den freien Unit-Quellsatz der Referenzanwendung.
Der Rollenfall in `blf-security` dient als vorhandener Beleg.

**Rückführungen**

- `in-progress` → `next`: Ein vollständiges Orakel benötigt eine zusätzliche fachliche Fallgruppe außerhalb von §3.
- `in-progress` → `open`: Der Referenzschnitt trägt die vollständige Schreibgrenze mit bestehenden
  Ports und der aktuellen Testkonfiguration nicht, ein fachlicher Vertrag fehlt im vorhandenen Port
  oder der Referenz-Unit-Pfad wird durch einen anderen Lauf belegt.

## 5. Closure-Trigger

Die JUnit-Berichte beider JDKs bestätigen beide fachlichen Abweisungen. Die Matrixdifferenz
führt genau SPEC-012. Vollgate, echte Stempel, getrennte Rollenberichte und die bestandenen
E2E-Pflichtläufe liegen auf dem Lieferstand vor. §7 verankert die Belege und den Steering-Loop-Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine vorgelagerte Abweisung kann denselben Fehlercode liefern. Das Policy-Frageorakel und die beobachtete
  Auflösung der zugeordneten Person halten die beiden fachlichen Pfade auseinander.
  **Ausgang** · siehe §7.
- Eine Teildeckung der Fehlerzusage würde eine zu breite Matrixzuordnung geben. Die Satztabelle
  und beide Messungen sind Voraussetzung für den Tag.
  **Ausgang** · siehe §7.

## 7. Closure-Notiz

**Lieferung.** Zwei reguläre Anlageanfragen ohne Relation laufen durch den öffentlichen
`ObjectCommandPort` mit produktiver `IdentityReadAuthorization` und `DefaultAuthorizationStep`.
Bei einer aktiven zugeordneten Identität stellt der Port in derselben Mandantentransaktion genau
eine Frage zu `object.create` mit der vorgesehenen Ressource und den vorgeschlagenen Fachwerten.
Die Policy verweigert die Anlage. Die Anfrage der regulär zugeordneten inaktiven Identität endet
ohne Policy-Frage. Beide Aufrufe liefern `BlfException` mit Code und Nachricht `ACCESS_DENIED`
und ohne Ursache oder unterdrückte Ausnahmen. Jeder Aufruf von Objekt-Insert, Ledger-Put,
Event-Writer oder Audit-Append würde die jeweilige Unit-Probe unmittelbar fehlschlagen lassen.
Beide Anfragen enden vor diesen vier Schreibgrenzen.

**Unit und Matrix.** Auf dem veröffentlichten Umschnitt `a334715c2` endete die Unit-Messung
mit dem vorab erfassten Referenz-Testdiff um 18:11:20 MEZ. Die Messung mit Fall-Tags
und Sensoranpassungen endete auf derselben Basis um 18:15:02 MEZ. Auf JDK 21 und JDK 25
bestanden jeweils beide Fälle der `ObjectPortAuthorizationTest` ohne Auslassungen.
`make spec-abdeckung` bindet beide Fälle an SPEC-012. Allein diese Zeile geht im Vergleich mit
der Basis ab. Der offene Block sinkt von 493 auf 492. Zugangs- und Befundlisten sind leer.

**Gegenprobe.** Die separate Prüfkopie verwendet den Technikstand `78bdac9ba`. Sie setzt
ausschließlich den erwarteten Fehlertext der beiden Fälle auf `POLICY_UNAVAILABLE`.
Die Berichte belegen pro JDK zwei Assertion-Fehler, jeweils mit dem tatsächlichen
`ACCESS_DENIED`. Der Lauf der Prüfkopie endete um 18:20:48 MEZ mit Exit 2.

**Prüfbelege.** [Review](../../../reviews/2026-12-16-slice-477-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-477-abschluss-verifikation.md) belegen den
Technikstand `78bdac9ba`. `make gates` einschließlich `make contract-test` und
`make stempel-check` endete um 18:23:28 MEZ mit Exit 0. Die Matrix weist alle drei
Integrationseinheiten als PASS aus. Der Technikcommit umfasst den Referenz-Unit-Quellsatz,
Sensorbeschreibungen, Matrix und erzeugte Prüfnachweise. Sein Vorgänger `2072bcb56` bindet
die beiden Coverage-Messdateien aus dem
[Nachlauf zu Slice 474](../done/slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md#nachlauf-der-klassenmessung).
Die unabhängige PostgreSQL-Nachprüfung bestätigte um 18:20:12 MEZ die Klassenkennung
des neu kompilierten `PostgresOutboxStore`.

**E2E.** Der Lieferdiff unter `referenzanwendung/` löst die Pflichtläufe nach SPEC-542 Anm. 10
Nr. 6 b) und Nr. 7 aus. Beide Targets liefen nacheinander auf dem sauberen Technikstand
`78bdac9ba` nach dem letzten Abgleich mit `main`. Die Laufquittungen tragen denselben Inhalts-Hash
wie der Gate-Marker.

| Target | Ende (MEZ) | Exit | Bestandene Fälle |
|---|---|---|---|
| `make e2e-embedded` | 18:29:17 | 0 | 172 im Durchstich |
| `make keycloak-e2e-embedded` | 18:32:20 | 0 | 12 Keycloak und 1 im ganzen Weg |

**Validierung.** n/a · reine Test- und Nachweisarbeit.

**Risikoausgänge.** Die aufgezeichnete Identitätsauflösung und die Policy-Frage belegen die
beiden Eingangsbedingungen. Die exakte Fehlerform und das Ausbleiben der vier Schreibaufrufe
belegen in beiden Fällen die weiteren Satzteile. Die Matrixzuordnung umfasst SPEC-012.

**Steering-Loop.** Die Satztabelle ordnet beide Ursachen der neutralen Fehlerform und den
vier ausbleibenden Schreibaufrufen zu. Die Sichtung von
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
hält die Zuordnung auf die Tabellenzeile beschränkt. SPEC-046 bleibt deren Verweis.
Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die
vorhandenen Testmodule und ihre gemeinsame Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
führt im gesichteten Register 33 Belege. Die Satztabelle verbindet den Tag mit den tatsächlich
beobachteten Ursachengruppen, Fehlerdaten und dem festgeschriebenen Zustand.

Alle berührten Sub-Areas sind GF.
