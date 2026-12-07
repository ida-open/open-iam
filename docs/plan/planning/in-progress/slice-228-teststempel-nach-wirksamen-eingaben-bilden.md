# Slice slice-228: Teststempel nach wirksamen Eingängen bilden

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
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** `SPEC-513` Nr. 3, 4 und 6 · `SPEC-024`

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Test-Task nutzt einen feineren, nachgewiesenen Hash seiner wirksamen Eingänge. Eine Änderung
außerhalb dieses Eingangs lässt bei dokumentiertem Nutzen mehr Test-Einheiten ihren passenden Beleg behalten.
Wo die Gleichheit
der wirksamen Eingänge nicht belegt ist, fährt der Task oder verwendet den bisherigen konservativen Eingang.

Heute ist jedes berührte Projektverzeichnis aus den aufgelösten Klassenpfaden ein Eingang. Dadurch kann etwa eine
reine Änderung an Tests eines Abhängigkeitsprojekts mehrere andere Test-Tasks fahren lassen, obwohl deren Laufzeit-
und Übersetzungseingänge gleich bleiben. Ob eine solche Änderung im konkreten Build unabhängig ist, muss der
aufgelöste Graph samt tatsächlicher Quell- und Ressourcenverwendung zeigen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Fehllaufbehandlung trägt
  [`slice-227`](../done/slice-227-stempel-nach-fehlgeschlagenem-gradle-lauf-erhalten.md).
- Testpflicht, Prüfeinheiten, rotierende Stichprobe, Stempel der Fixture-Sätze und ausgeschlossene Testumgebungen
  folgen den bestehenden Regeln. Der Slice ändert allein die fachlich begründeten Eingänge gestempelter Test-Tasks.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein nachfolgender, angenommener ADR-Entscheid löst gezielt Nr. 4 a) der Stempel-ADR ab und benennt
      Eingangsklassen, konservativen Rückfall, Umstellung, Grenzen und deren Belege. `SPEC-513` führt dieselbe Regel.
- [ ] Für jede weggelassene Eingangsklasse belegen Gegenproben die Entscheidung. Verhaltensrelevante Änderungen
      lassen die betroffenen Tasks fahren. Unklare oder unvollständige Eingänge führen konservativ zum Lauf.
- [ ] Ein gepaarter Messbeleg auf festem Stand zeigt den zuvor festgelegten Nutzen im üblichen Gate-Ablauf.
      Erst nach fachlichem Review von Nutzen, Aufwand und Restgrenzen wird der neue Hash zur Übernahme eingesetzt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag oder eine Sensorbindung berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| ADR-Verzeichnis und Index, [Spezifikation](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) | neu / update | Folgeregel zu Nr. 4 a) und eindeutige Eingangsliste |
| `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` und `tools/repo/stempel.sh` | update nach Entscheid | Gradle liefert aufgelöste, vollständige Eingänge und Reihenfolge, Werkzeug serialisiert sie |
| `tools/repo/stempel-probe.sh` und ADR-Belege | update / neu | Vergleich bisheriger und neuer Auswahl, Gegenproben und Messung |
| [Harness](../../../../harness/README.md#sensors-feedback-gates) | update | tatsächliche Sensorbindung |

**Architekturphase vor Aktivierung.** Der Architect prüft zuerst auf festem Stand in einer Wegwerfkopie den
aufgelösten Compile-, Test-Compile- und Test-Runtime-Pfad samt Task-Eingängen je Projekt und JDK. Mögliche
Eingänge sind eigene Haupt- und Testquellen mitsamt Ressourcen, die tatsächlich benutzten Artefakte oder
vollständigen Byteinhalte der konsumierten Pfade, Varianten, Reihenfolge und Build-Rahmen. Diese Beschreibung
ist ein Prüfauftrag. Es ist offen, welche Teilmengen Gradle in diesem Repo nachweisbar vollständig liefert.

Ein ABI-Hash allein ist keine hinreichende Grundlage für ein `PASS`. Laufzeitverhalten kann sich bei unveränderter
Signatur ändern. Kotlin-`inline`, generierter Code, Ressourcen und Service-Registrierung, Reflexion, Manifest,
Classpath-Reihenfolge und Varianten sind nach ihrer tatsächlichen Wirkung zu berücksichtigen. Änderungen einzelner
Klassendateien oder Ressourcen dürfen hinter einem unveränderten Modulnamen nicht verschwinden. Vor dem Abschneiden
eines Projektpfads prüfen, ob Tests oder Tasks Dateien daraus direkt lesen. Eine fehlende oder mehrdeutige
Abbildung, Ausgaben außerhalb des abgesicherten Geltungsraums und unbekannte Dateitypen fallen auf die bisherige
Hülle zurück oder bleiben nicht stempelbar. Der angenommene ADR legt das genaue Verhalten fest. Auch den
Einmal-Lauf bei Umstellung und die Unterscheidung alter und neuer Hash-Grundlagen festlegen.

| Probe | Beobachtbarer Ergebnisvergleich |
|---|---|
| Änderung privater Implementierung mit gleicher öffentlicher Signatur, Änderung eines Kotlin-`inline`-Rumpfs, Änderung von Ressource oder Service-Registrierung, reflektiv genutzter Typ oder annotierungsabhängige Änderung. | Betroffene Test-Tasks fahren. Eine Stempelübernahme für geändertes Laufzeit- oder Übersetzungsverhalten macht die Gegenprobe rot. |
| Geänderter Klassenpfad in Variante oder Reihenfolge, neuer bzw. entfernter Eintrag, generierter Inhalt, Änderung an Build-Rahmen oder JDK. | Betroffene Einheiten fahren oder sind gemäß unverändertem Vertrag nicht stempelbar. Bei gleichem Artefaktnamen ändert ein relevanter Inhalt weiterhin den Eingang. |
| Neuer oder gelöschter Test in einem Abhängigkeitsprojekt, nachgewiesen ohne Nutzung durch den Verbraucher, und Änderung außerhalb benutzter Quell- oder Ressourcensätze. | Das geänderte Projekt fährt. Nachgewiesen unabhängige Verbraucher behalten ihre Stempel außerhalb der Stichprobe. Eine Verwendung als Test-Artefakt oder direkter Dateizugriff kehrt das Ergebnis um. |
| Unvollständige Auflösung, externe Eingänge, ignorierte Dateien, Symlinks und Gitlinks, geänderter Hash-Melder. | Der Prozess fällt auf sicheren Lauf oder bisherige vollständige Hülle zurück. Eine Übernahme mit unvollständiger Eingangsliste oder ein neu geschriebener unbelegter Stempel ist ein Fehler. |
| Gleiche wirksame Eingänge auf zwei vorbereiteten Bäumen, danach eine ungültige gleichhashige Stichprobe. | Hash und Auswahl sind erklärbar. Die Stichprobe bleibt wirksam und entzieht ihren Beleg nach den bestehenden Regeln. |

**Messung vor der Entscheidung.** Auf demselben Basis-Commit mit gleichem Host, gepinnter Toolchain, vergleichbarem
Warmzustand und kontrollierter Stichprobe bisherige Auswahl und Prototyp vergleichen. Mindestens unveränderten Lauf,
eigene Teständerung eines Abhängigkeitsmoduls und relevante Produktions- oder Ressourcenänderung abdecken. Je
Szenario wiederholte Läufe, Task-Anzahl, Übernahmen, Prognose-/Hash-Aufwand und Gesamtzeit festhalten. Der Architect
legt das Mindest-Nutzensignal vor Aktivierung fest. Die Auswertung nennt den einmaligen Umstellungsaufwand und
tatsächliche Zeitstreuung. Bei fehlendem reproduzierbarem Nutzen oder unbelegter Gleichheit bleibt die bestehende
Hülle maßgeblich. Eine reine Verringerung der Task-Anzahl ohne tragfähigen Eingangsnachweis genügt nicht.
Die regressionsspezifischen Proben laufen über `make stempel-probe`, der Handoff über `make gates`.

**Pilot auf festem Stand.** Zwei getrennte Wegwerfarbeitsbäume verwenden denselben Basis-Commit und dieselben
Teständerungen an der Meldung in `JsonReaderTest` von `blf-model`. Der Versuchsarm untersucht ausschließlich
die Abhängigkeit von `blf-testing` auf die Kotlin-Testquellen von `blf-model`. Die betrachteten Einheiten sind
`test-blf-testing-jdk21` und `test-blf-testing-jdk25`. Die vollständige Hülle bleibt im Vergleichsarm maßgeblich.
Beide Arme schreiben ihre Stempel selbst. Eine feste Stichprobe außerhalb der Versuchseinheiten hält die
Läufe vergleichbar. Die aufgelösten Klassenpfade und Testklassenausgaben werden im Versuch beobachtet.

Zuerst laufen beide Arme unverändert warm. Die erste gepaarte Messung gilt als Sichtung. Beide
Versuchseinheiten müssen im Ziel-Szenario übernommen werden, und die gemessene Gate-Zeit muss mindestens
eine Minute sinken. Ist dieses Signal vorhanden, prüft ein zweites Paar die Wiederholbarkeit in umgekehrter
Reihenfolge. Eine relevante Änderung einer Produktionsdatei und die Gegenproben oben prüfen den Rückfall.
Die Versuchsauswahl wird ausschließlich in der Wegwerfkopie verwendet.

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

**Start** (`next` → `in-progress`): `slice-227` liegt in `done/`, der WIP-Platz ist frei, und der Architect hat den
Auftrag für die Pilotmessung. Für die Aktivierung liegen geprüfte Eingangsgrenzen, belegter Nutzen und ein angenommener
Folge-ADR vor. Der neue ADR trägt `Supersedes` mit begrenztem Ablöseumfang und nennt
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Eingangsprüfung und der Werkzeugumbau bilden nach der
  Pilotmessung zwei eigenständig abnehmbare Lieferungen.
Die Pilot-Ergebnisse bleiben Grundlage für den Folgeschnitt.
- `in-progress` → `open` (blockiert): Die Eingangsmenge lässt sich für die vorgesehenen Fälle nicht vollständig
  nachweisen
oder der gemessene Aufwand zehrt den Nutzen auf. Die bisherige Hülle entscheidet weiter über Übernahmen.

**Grund der Rückführung (2026-12-07):** Der Nutzen ist für die aufgezeichnete Diagnoseänderung belegt. Die
vollständige Eingangsgrenze für beliebige Änderungen der betrachteten Testquellen ist offen. Es fehlen insbesondere
die Nachweise für direkte Lesezugriffe der Verbraucher und für Seiteneffekte der Modelltests auf deren Eingänge.

**Wiederantritt:** Der Architect legt eine nachweisbare Eingangsgrenze mit konservativem Rückfall für die
vorgesehenen Testeinheiten vor. Der Auftrag ist priorisiert und der WIP-Platz frei.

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

- Ein enger Hash erkennt Laufzeit- und Ressourceneffekte nicht, obwohl er gleiche Signaturen sieht —
  **Ausgang:** bei Closure.
- Stabilere Stempel amortisieren die Gradle-Auflösung und den Hash-Aufwand nicht —
  **Ausgang:** bei Closure.
- Der Wechsel der Eingangsform lässt alte Belege versehentlich als gleichwertig gelten —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** siehe die Reihenfolge in §4 und Welle 002.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/fitness-mutation-wirkungslos` betrifft die Gegenproben der
Hash-Gleichheit. Bei der Messung prüfen, ob der Ansatz trotz weniger gefahrener Tasks im normalen Gate-Ablauf
einen Vorteil liefert. Bestandsbelege werden erst nach dem tatsächlichen Lauf ergänzt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
