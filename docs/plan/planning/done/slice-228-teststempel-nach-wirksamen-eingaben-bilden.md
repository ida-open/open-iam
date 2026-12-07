# Slice slice-228: Modelltests in ein internes Gradle-Projekt verlagern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** `SPEC-024` · `SPEC-061` · `SPEC-076` · `SPEC-082` · `SPEC-107` · `SPEC-199` ·
`SPEC-279` Nr. 1 · `SPEC-513` Nr. 1, 3 und 6 (Bezug)

**Verantwortlich:** Codex (Zweig slice-228)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die bestehenden Modelltests laufen im internen Gradle-Projekt `:blf-model-tests` auf JDK 21 und 25.
Produktive Verbraucher hängen weiterhin von `:blf-model` ab. Eine Änderung allein an den verlagerten
Testquellen berührt die Projekt-Hülle dieser Verbraucher nicht. Die Hülle aus
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a) gilt für jedes Projekt vollständig.

Der Pilot in §3 belegt das Potenzial an zwei Testkit-Einheiten und die Notwendigkeit eines Produktions-Gegenfalls.
Der freigegebene Zuschnitt bildet die Trennung im Gradle-Graphen ab. Die Pilot-Auslassung bleibt ein Messaufbau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Hash-Regeln und Ausnahmen von der Stempel-Hülle liegen außerhalb der freigegebenen Projektrennung.
  Prüfeinheiten, rotierende Stichprobe und Behandlung von Fehlläufen folgen ihren bestehenden Regeln.
- Das interne Testprojekt gehört nicht zum Framework-Artefaktbestand. Modulmatrix, BOM, Publikation, ABI
  und Produktionssicht bleiben auf dem Stand der veröffentlichten Artefakte.
- Die Modelltests behalten Paket, fachlichen Aufbau und Orakel. Anpassungen an Produktions-API oder
  Sichtbarkeit brauchen einen eigenen fachlichen Entscheid.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Alle bisherigen Modelltests laufen über `make test` im Projekt `:blf-model-tests` auf beiden JDKs.
      Die normierten ausgeführten Testfälle stimmen je JDK vor und nach der Verlagerung überein. Das Modell
      behält seine bestehenden Produktionsabhängigkeiten und seine veröffentlichte API.
- [x] Das neue Projekt ist intern und besitzt genau die Projektabhängigkeit
      `testImplementation(project(":blf-model"))`. Kein anderes Projekt hängt von ihm ab. Ein Negativfall
      belegt, dass die Architekturprüfung eine unerlaubte Abhängigkeitsart dieser Kante abweist.
- [x] Teständerung und Produktions-Gegenprobe belegen getrennt die betroffenen Hashes und Testeinheiten.
      Die alten Modelltest-Stempel sind aus dem Bestand entfernt, die neuen entstehen allein im
      erfolgreichen Testlauf und die Berichte des bestehenden Testkits bleiben vollständig.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag oder eine Sensorbindung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts` | update | Eigenes internes Gradle-Projekt in Einbindung und Sollform |
| Testquellsatz von `blf/domain/blf-model/`, `blf/testing/blf-model-tests/` | Move / neu | Unveränderte Tests im eigenen Projekt, das Modell behält seine Produktionsquellen |
| `.a-check.yml` | update / ergänzen | Exakte Build-Form und verbotene Verbraucherkante prüfen |
| Gradle-Testprojekt oder zugehörige Build-Konvention | neu / update | Quell- und Ressourcendateien im Hauptquellsatz abweisen |
| `stempel/` | Lauf / entfallene Einheiten | Neue Nachweise aus dem Testlauf und zwei verwaiste Modelltest-Stempel entfernen |
| [Bauen und testen](../../../developer/bauen-und-testen.md) und [Harness](../../../../harness/README.md#sensors-feedback-gates) | update bei geänderter Bindung | Internen Testlauf und die tatsächlich geänderte Sensorbindung beschreiben |

**Prüfpunkte vor der Umsetzung.**

1. Der Architect bestätigt die Einordnung als interner Testaufbau nach `SPEC-279` Nr. 1 und prüft
   Veröffentlichung, BOM und Signaturstand gegen die bestehende Projekt- und Artefakttrennung. Das Modul erhält
   eine eigenständige Einbindung außerhalb des Blocks der veröffentlichten Artefakte. Die Einordnung folgt
   [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) und `SPEC-107`.
   `blf-model` behält seine Einbindung und seine öffentliche Aufgabe.
2. Das Baseline-Manifest auf `4eacb645` enthält 26 benannte Modellfälle je JDK, erfasst als Suite und Testfall.
   Den Vergleich am Manifest ausrichten.
   Compile-, Test-Compile- und Test-Runtime-Pfade der beiden Testkit-Einheiten sowie vorhandene direkte
   Pfadzugriffe auf die Modelltests prüfen. Die Testquellen müssen mit bestehenden Produktionssignaturen und
   dem bestehenden Übersetzungsziel 21 auskommen. Ein Bedarf für mehr Sichtbarkeit geht zurück an den Architect.
3. Das Standardprofil `openiam.library` und den normalen Einstieg `jvmMatrixTest` verwenden. Der
   Vergleich zählt je JDK ausgeführte JUnit-Fälle einschließlich identifizierbarer Parameterfälle, nicht
   nur Quelldateien. Die mit `make test` erzeugten Ergebnisse müssen die Baseline ohne Doppelungen abdecken.

**Umsetzung und Abnahme.**

- Die vorhandenen fünf Testdateien in den Testquellsatz des neuen Projekts verschieben. `git mv` erhält die
  Historie. Falls sich Inhalt ändert, folgt dafür ein separater Commit. Kein Zwischenstand mit unterbrochener
  Testabdeckung wird als abgeschlossene Lieferung übernommen.
- Die Architekturprüfung bindet die Build-Datei an genau die benötigten Statements mit `unused: fail`.
  Die einzige Projektkante steht als `testImplementation(project(":blf-model"))` im Dependency-Block.
  Als Negativprobe in einer Wegwerfkopie eine zusätzliche produktive Kante von `blf-testing` zu
  `:blf-model-tests` eintragen. `make architecture-check` muss sie als nicht erlaubte Build-Form abweisen.
  Die Gradle-Konfiguration weist eingehende Projektabhängigkeiten auf das interne Testprojekt schon beim
  Deklarieren ab. Eine Probe mit der Referenzanwendung belegt die Abweisung außerhalb der Build-Form-Prüfung.
  Die Sensor-Zeilen im Harness beschreiben die Build-Form und die Gradle-Prüfung.
- Eine explizite Prüfung in der Gradle-Konfiguration weist Dateien im Hauptquellsatz des Testprojekts ab,
  bevor `jvmMatrixTest` oder ein einzelner Test-Task startet. Die Prüfung umfasst die deklarierten Quell- und
  Ressourcenverzeichnisse und greift auch bei einzeln hinzugefügten Dateien. Eine Probe mit einer Datei im
  Hauptquellsatz beobachtet den Fehlschlag.
- Die Gradle-Hülle ergibt sich aus dem aufgelösten Graphen. `blf-model-tests` umfasst sein eigenes Verzeichnis
  und das Produktionsprojekt. Das Testprojekt erscheint weder im Produktionsgraphen noch in der Hülle von
  `blf-testing`. Der Übergang ändert den gemeinsamen Rahmen durch `settings.gradle.kts`. Beim ersten
  erfolgreichen Lauf erneuert das Werkzeug alle davon betroffenen Stempel. Die beiden entfallenen
  `test-blf-model-jdk21` und `test-blf-model-jdk25` werden als verwaiste Dateien entfernt. Die neuen
  `test-blf-model-tests-jdk21` und `test-blf-model-tests-jdk25` stammen nur aus dem erfolgreichen Lauf.
  Änderungen an der Architektur-Konfiguration können außerdem den zugehörigen Fixture-Stempel erneuern.
- Nach dem Umstellungs- und einem warmen Kontrolllauf in einer Wegwerfkopie eine echte Teständerung in
  `JsonReaderTest` vornehmen, dann getrennt eine Produktionsänderung im privaten Parser von `JsonReader.kt`
  bei gleicher öffentlicher Signatur prüfen. Beide Szenarien laufen mit derselben festgelegten Stichprobe
  außerhalb der betroffenen und verglichenen Einheiten. Die Stichprobenkennungen müssen jeweils passende
  Stempel haben. Die Änderungen bleiben in der Wegwerfkopie.
- Teständerung: Beide Modelltest-Einheiten fahren. Die Modellproduktion behält ihre Eingänge.
  Für beide `blf-testing`-Einheiten bleiben die Hashes gleich und der Bericht weist die Übernahme aus.
  Produktionsänderung: Die Produktionsbytes ändern sich. Beide Modelltest- und beide
  `blf-testing`-Einheiten bekommen neue Hashes und fahren. Die Berichte zeigen Herkunft, Ausführung und
  Status je Einheit. Wandzeit und Anzahl gefahrener Einheiten dokumentieren. Die Pilotzeit bleibt Vergleichswert.
- Engste Sensoren sind `make architecture-check`, `make architecture-fixtures` und `make stempel-check`.
  Der verifizierte Stand trägt `make gates` und die drei Durchstiche nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

### Pilotbeleg

Beide Arme liefen auf `dcb198a4a60a4db847528dd0a019a9866ab771a2` unter Linux x86-64 mit der gepinnten Toolchain.
Die Läufe waren sequenziell. Gemessen wurde die verstrichene Zeit von
`make gates STICHPROBE=test-blf-api-jdk21,test-blf-api-jdk25`. Die Änderung betrifft allein die Meldung
einer bestehenden Gleichheitsprüfung in `JsonReaderTest`. Der Versuchsarm ließ die fünf festgelegten regulären
Kotlin-Testquellen dieser Kante ausschließlich bei unverändertem Paarstand oder der exakt festgelegten
Diagnoseänderung aus. Er prüfte zuvor die üblichen Ausschlussgründe der vollständigen Hülle und die frisch
aufgelösten Klassenpfade. Nach der Werkzeugänderung erzeugte ein Anfangslauf alle 44 Belege in 623,46 s.
Der unveränderte Kontrolllauf des Versuchsarms übernahm 42 Belege in 55,66 s. Der Referenzarm übernahm beim
Aufwärmen ebenfalls 42 Belege, in 96,98 s einschließlich des erstmaligen Kompilierens im Arbeitsbaum.

| Paar und Reihenfolge | Volle Hülle | Versuchsarm | Ersparnis | Übernommen von 44, Referenz / Versuch |
|---|---:|---:|---:|---:|
| 1, Referenz vor Versuch | 609,48 s | 126,01 s | 483,47 s | 8 / 10 |
| 2, Versuch vor Referenz | 608,68 s | 125,47 s | 483,21 s | 8 / 10 |

In beiden Paaren liefen die Modelltests in beiden Armen auf beiden JDKs. Der unabhängige Abgleich bestätigte,
dass sich nur die beiden `blf-testing`-Einheiten in der Auswahl unterschieden. Alle vier Gates meldeten
496 Vertragsfälle mit `PASS`. Der Zeitgewinn erreichte in beiden Paaren die vorab festgelegte Schwelle.
Die beobachteten Klassenpfadlisten des Versuchsarms blieben für beide Paare bytegleich. Sie enthielten bei
`blf-testing` die Produktionsklassen von `blf-model` zur Übersetzung und sein Produktions-JAR zur Laufzeit
auf beiden JDKs. Das Modell-JAR beider Bäume hatte die SHA-256-Prüfsumme
`e21ad5a1c3c591c5009911b875ed3ead0f4b23fa295c3f4f039ddc6ef1f8bc92`. Direkte Dateizugriffe und geteilte
Seiteneffekte beliebiger künftiger Änderungen sind damit noch offen.

Für die Produktions-Gegenprobe änderte der Versuchsarm den Meldungspräfix im privaten Parser von `JsonReader.kt`.
Die öffentliche Signatur blieb gleich. Das Modell-JAR wechselte auf die SHA-256-Prüfsumme
`25a021c48ec209e7bbab2173999b937bc228859eeea348fba08b53a6a4614e5d`. Die vollständige Hülle ergab für beide
`blf-testing`-Einheiten neue Hashes. Beide Tasks liefen und meldeten `PASS`. Die Klassenpfadprüfung allein meldete
weiterhin Produktionspfade. Der zusätzliche Vergleich mit dem Pilotbasisstand erzwang den Rückfall.
Der Gate-Lauf der Gegenprobe endete mit Exit 0 und 496 erfolgreichen Vertragsfällen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-227` liegt in `done/`, der Zuschnitt auf das interne Testprojekt ist
freigegeben und der WIP-Platz frei. Der Architect hat den test-only Projektgraphen und die vorhandene
Governance-Bindung gegen die kanonischen Quellen geprüft.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehrere veröffentlichte Module oder allgemeine
  Stempelregeln müssten für die Trennung geändert werden.
- `in-progress` → `open` (blockiert): Die Tests können ohne API-Erweiterung oder Produktionskante zum
  Testprojekt nicht unverändert ausgeführt werden, oder die geplante Trennung ist an beiden JDKs nicht belegt.

**Grund der vorherigen Rückführung (2026-12-07):** Der Nutzen war für die aufgezeichnete Diagnoseänderung belegt.
Die vollständige Eingangsgrenze bei beliebigen Teständerungen im selben Modellprojekt war offen.
Der neue Zuschnitt legt den Testquellsatz in ein eigenes Projekt. Die Hash-Regel behält ihre bestehende Hülle.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, unabhängiger Review und Verifikation liegen vor, `make gates` ist grün,
und die Closure-Notiz enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Projekttrennung verliert Testfälle oder ändert die JDK-Matrix — **Ausgang:** entfallen. Fünf Testdateien
  sind bytegleich verlagert. Der Verifier bestätigte auf JDK 21 und 25 je exakt dieselben 26 benannten Fälle.
- Ein Produktionsverbraucher zieht das interne Testprojekt oder dessen Quellen in seine Hülle —
  **Ausgang:** entfallen im geprüften Gradle-Hauptbuild. Architekturprüfung und Gradle-Konfiguration
  weisen die hinzugefügten Kanten ab. Die Teständerung ließ beide `blf-testing`-Hashes unverändert.
- Verwaiste Stempel oder ein nicht nachvollziehbarer Wechsel der Belegkennungen verfälschen die Klassen der
  übernommenen und gefahrenen Tests — **Ausgang:** entfallen. Die alten Modelltest-Stempel sind entfernt.
  Die neuen stammen aus dem erfolgreichen Lauf. Die Delta-Proben belegen die Selektion beider JDKs.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Fünf bytegleiche Datei-Moves verlagern die Modelltests in
  `:blf-model-tests`. Die vorhandene JDK-Matrix und die vollständige projektbezogene Stempel-Hülle aus
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) bleiben die Grundlage.
  Das interne Projekt steht außerhalb des veröffentlichten Artefaktbestands.
- **Was ging anders als geplant:** Der erste Stand erfasste Verbraucherkanten in der Build-Allowlist.
  Der Review fand die Referenzanwendung am Rand dieser Prüfung (F-1). `a4ea3bce` weist eingehende
  Projektabhängigkeiten im Gradle-Hauptbuild bei der Konfiguration ab. Der Sensorindex präzisiert,
  dass bei Fehlläufen gültige Belege anderer Hashes erhalten bleiben (F-2).
- **Belege:** `make gates` endete auf `a4ea3bce` mit Exit 0 in 71,36 s. Die drei Durchstiche nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) endeten auf
  demselben Stand mit Exit 0. Die erneuerten Stempel liegen in `d3096a57`. Die unabhängigen Gegenproben auf
  `a4ea3bce` beobachteten je Make-Exit 2 für die Build-Form von `blf-testing`, die ungültige
  Referenzkante sowie eine Ressource im Hauptquellsatz des Testprojekts.
- **Vergleich der Eingänge:** Der unabhängige Vergleich auf `d3096a57` endete mit Exit 0. Der Warmlauf
  übernahm 42 von 44 Einheiten in 93,87 s. Nach der Teständerung übernahm der Lauf 40 von 44 Einheiten
  in 56,54 s. Geändert wurden allein die beiden neuen Modelltest-Stempel. Die beiden `blf-testing`-Belege
  wurden unverändert übernommen. Das Modell-JAR behielt die SHA-256-Prüfsumme
  `e21ad5a1c3c591c5009911b875ed3ead0f4b23fa295c3f4f039ddc6ef1f8bc92`.
  Der Produktionslauf ab diesem Teststand übernahm 8 von 44 Einheiten in 606,48 s. Beide Modelltest-
  und beide `blf-testing`-Einheiten fuhren mit neuen Hashes. Das Modell-JAR hatte danach die Prüfsumme
  `25a021c48ec209e7bbab2173999b937bc228859eeea348fba08b53a6a4614e5d`.
  Test- und Produktionslauf meldeten je 496 Vertragsfälle `PASS`.
- **Berichte:** [Code-Review](../../../reviews/2026-12-07-slice-228-code-review.md),
  [Nachreview](../../../reviews/2026-12-07-slice-228-code-review-r2.md) und
  [Verifikation](../../../reviews/2026-12-07-slice-228-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Bei einem internen
  Testprojekt reicht eine Gegenprobe an der Build-Allowlist nur für die dort erfassten Verbraucher.
  Eine zweite Probe prüft den Gradle-Build an einem Verbraucher außerhalb dieser Liste.
- **Beobachtungs-Register:** `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` erhält den Beleg für F-1.
  [Registerbeleg](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-228.md)
- **Folge-Slices:** Für diese Projektrennung ergibt sich aus dem Review kein neuer Folgeauftrag.
- **Risiken aus §6:** Alle drei entfallen auf dem geprüften Stand. Testparität, Projektgrenze und
  tatsächliche Stempelentscheidungen sind durch die genannten Läufe belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/fitness-mutation-wirkungslos` betrifft die Gegenproben
für Test- und Produktionsänderungen sowie den absichtlich ungültigen Build des Testprojekts. Der ungerundete
Messbefund und die tatsächliche Prüfauswahl werden beim Lauf festgehalten.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
