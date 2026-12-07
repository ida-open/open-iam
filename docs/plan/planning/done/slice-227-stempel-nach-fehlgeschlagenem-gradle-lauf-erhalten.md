# Slice slice-227: Stempel nach einem fehlgeschlagenen Gradle-Lauf erhalten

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

**Berührte Spec-Stellen:** `SPEC-513` Nr. 2, 5, 6 und 8 · `SPEC-081`

**Verantwortlich:** Codex (Implementer), Zweig slice-227

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Gradle-Lauf mit Exit ungleich null erhält einen gültigen Stempel eines nachweislich anderen Eingangs
mit dessen Testkit-Berichten. Dieselbe Eingangskennung wird bei einem fehlgeschlagenen erneuten Lauf ungültig.
Der fehlgeschlagene Gesamtlauf liefert Exit ungleich null und schreibt keine neuen Stempel.

Der aktuelle Abschluss löscht bei Gradle-Exit ungleich null die Stempel aller geplanten, gefahrenen, stempelbaren
Test-Einheiten. Damit geht auch der unabhängige Beleg eines anderen, früheren Eingangs verloren. Die technische
Zusage steht in `SPEC-513` Nr. 5. Die Entscheidung erhält das Prinzip aus Nr. 7 der Stempel-ADR, nach der ein
unpassender Stempel die Einheit laufen lässt. Der Architect prüft diese Präzisierung vor der Umsetzung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Engere Eingänge für den Hash sind Gegenstand von
  [`slice-228`](../in-progress/slice-228-teststempel-nach-wirksamen-eingaben-bilden.md).
- Schreiben bei Gradle-Exit ungleich null bleibt ausgeschlossen. Ein Task-Bericht mit `PASS` allein ist
  in dieser Betriebsart keine neue verlässliche Grundlage für die Übernahme.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Regel zu `SPEC-513` Nr. 5 und ihr Prüfaufbau behalten gültige Altbelege eines anderen Hashs
      bytegleich und entziehen einen passenden Beleg bei einem fehlgeschlagenen erneuten Lauf.
- [x] Die Ablaufproben halten fehlgeschlagenen Gesamtlauf, aktuelle Berichtsherkunft und alle drei Dateien des
      Testkit-Belegs auseinander. Keine erfolglose Ausführung kann einen neuen Stempel oder ein übernommenes
      `PASS` für einen anderen Eingangs-Hash erzeugen.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag oder eine Sensorbindung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [Spezifikation](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) | update | Lösch- und Erhaltungsregel für nicht erfolgreiche Gesamtläufe |
| `tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh` | update | Abschluss, Beleggruppe und Gegenproben |
| `tools/repo/gradle.sh`, `tools/repo/contract-test.sh`, `tools/repo/contract-test-probe.sh` | update | Aktuellen Laufstatus entziehen, vor Zusammenführung prüfen und Exit-Zweige belegen |
| [Bauen und testen](../../../developer/bauen-und-testen.md#stempel-der-test-tasks) | update | Erhalt des Altbelegs und Status des aktuellen Berichts erklären |
| [Harness](../../../../harness/README.md#sensors-feedback-gates) | update | Sensorbeschreibung der neu gebundenen Fälle |

**Fachliche Festlegung:** Die Übernahme bleibt an Kennung, Hash und vollständigen PASS-Beleg gebunden.
Der Abschluss erhält die gültige Gruppe für H0 bei fehlgeschlagenem Gradle-Lauf für H1, sofern sich die
beiden Hashes unterscheiden. Erst nach bestandener Abschlussprüfung bereitet der Abschluss neue Gruppen vollständig
vor. Die Vorbereitung liegt unter `build/stempel/`. Beim Ersetzen entzieht der Abschluss den alten Stempel und
veröffentlicht den neuen Stempel nach beiden Berichtsdateien. Die Entwertung aller Planeinheiten geht der
Berichtsablage voraus.
Der Test-Einstieg entzieht den vorigen Status. Der Abschluss veröffentlicht `laufstatus` im aktuellen
Berichtsverzeichnis mit Exit 0 oder 1. Ohne Plan bleiben die aktuellen Berichte und der Status entzogen (Exit 2).
Übernahme und Stichprobe folgen weiter [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

| Aufbau | Beobachtbares Ergebnis und Gegenprobe |
|---|---|
| Gültiger Altbeleg H0, aktueller Hash H1, Gradle-Exit ungleich null. In getrennten Fällen meldet der Task `FAIL`, fehlt wegen eines Fehlers vor dem Task oder meldet unter `--continue` selbst `PASS`. | H0 und bei Testkit-Einheiten seine JSON-/XML-Dateien bleiben bytegleich. H1 erhält keinen Beleg. Die bisherige Löschung und ein Ersetzen durch H1 werden erkannt. |
| Der Eingangsstand von H0 wird wiederhergestellt, H1 wird in einem weiteren Lauf erneut angefragt. | Bei H0 ist eine normale Übernahme oder Stichprobe zulässig. H1 muss fahren. Der Test erkennt eine Übernahme von H0 als Ergebnis für H1. |
| Stichprobe mit demselben Hash und `FAIL`, `ERROR`, fehlendem oder abweichendem Bericht. Außerdem Gesamtabbruch mit ausgewählter Stichprobe und ohne erfolgreichen Gesamtnachweis. | Stempel und vorhandene Berichtsdateien werden entfernt. Der Lauf bleibt rot. Ein Beibehalten des passenden Stempels oder einzelner Berichtsdateien wird erkannt. |
| H1 ohne Altbeleg, Gesamtlauf rot, eigener Task meldet `PASS`. Daneben bereits übernommene gültige Einheit oder separat ausgeführter Fixture-Satz. | Keine neue Beleggruppe für H1. Die schon übernommene Einheit und der unabhängige Fixture-Lauf behalten ihr eigenes Ergebnis. |
| Gradle-Exit 0 mit roter Stichprobe und frischem PASS einer anderen Einheit | Die Stichprobe verliert ihren Beleg. Die andere Einheit erhält keine neue Gruppe. |
| Blockierte Berichtsausgabe oder unterbrochene Ablage | Auch spätere Stichproben werden entwertet. Eine unterbrochene Teilgruppe bleibt ohne Stempel. Zurückgebliebene Arbeitsdateien blockieren den Wiederholungslauf und die Stempelprüfung nicht. |
| Fehler beim Veröffentlichen einer späteren Beleggruppe oder des Abschlussstatus | Der Abschluss meldet Exit `2`, entzieht bereits neu abgelegte Gruppen und hinterlässt keinen gültigen Abschlussstatus. Unberührte Altbelege bleiben erhalten. |
| Vormerkung oder Veröffentlichung scheitert, der Entzug kann zeitweise scheitern | Die Vormerkung geht der ersten Änderung voraus. Bei offenem Entzug kann der Bericht kein PASS liefern. Der nächste Plan entzieht Status und alle vorgemerkten Gruppen vor der Auswahl. Scheitert die Löschung weiter, bleibt der Entzug offen und die Planung endet mit Exit 2. |
| Erfolgreicher Gesamtlauf mit neuem Hash und frischen vollständigen Testkit-Berichten. | Der Lauf ersetzt den Altbeleg als Gruppe aus Stempel, JSON und XML. Eine Wiederaufnahme nach einem Fehllauf verwendet den aktuellen Bericht ohne Rückfall auf H0. |
| Kaputter oder unvollständiger Altbestand, fehlender Hash oder nicht stempelbare Einheit. | Die bestehende Prüfform erkennt ungültige Gruppen weiterhin. Ein vorübergehend nicht stempelbarer Eingang begründet keine Übernahme. Falls kein verlässlicher Hashvergleich möglich ist, entsteht daraus keine Zusage für Beibehalten oder Übernehmen eines passenden Stempels. |

Beim roten Gradle-Gesamtlauf bleiben frische Diagnoseberichte vom historischen Beleg getrennt. Prüfen, dass weder
eine frische Teilantwort mit Status `PASS` noch ein kopierter Altbericht als aktueller grüner Gesamtnachweis gilt.
Ein roter Abschluss ergibt Exit 1 auch bei zwei gültigen PASS-Zeilen. Ein fehlender oder ungültiger Status ergibt
Exit 2. Beide Pfade entfernen einen früheren Summenbericht und veröffentlichen keinen neuen. Bestandsdateien unter
`stempel/` schreibt und löscht allein das zuständige Werkzeug im beobachteten Lauf.
Engste Sensoren sind `make stempel-probe` und für die Berichtskopplung `make contract-test-probe`.
`make stempel-check` prüft die Beleggruppen im gesamten `make gates`-Lauf.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-191` liegt in `done/`, der Auftrag ist zugeteilt, und die fachlich
geprüfte Präzisierung des Fehllaufverhaltens ist vor dem Werkzeugumbau nachvollziehbar.
Kein anderer aktiver Lauf ändert das
Stempelwerkzeug. Dieser Slice geht `slice-228` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Änderung erfordert einen neuen Berichtspfad über
  mehrere voneinander unabhängige Gates.
- `in-progress` → `open` (blockiert): Der Architect stellt eine Änderung an der bisherigen Nachweiszusage statt
  einer Präzisierung fest.
Die zusätzliche Entscheidung ist vor dem Werkzeugumbau zu treffen.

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

- Der alte Bericht bleibt als Datei erhalten, wird aber irrtümlich zum Bericht des aktuellen Eingangs —
  **Ausgang:** entfallen. `make contract-test-probe` trennt den historischen Hash, die Herkunft des aktuellen
  Berichts und den Laufstatus. Ein fehlender oder ungültiger Status endet mit Exit 2, ein roter Abschluss mit
  Exit 1. In beiden Fällen wird ein vorhandener Summenbericht entfernt. Die Übernahme bleibt an den passenden
  Hash und die vollständige Beleggruppe gebunden.
- Bei einer fehlgeschlagenen gleichhashigen Stichprobe bleibt ein Teil der Beleggruppe stehen —
  **Ausgang:** entfallen. `make stempel-probe` prüft die Entwertung sämtlicher Dateien auch bei einem frühen
  Ablagefehler. Bei blockiertem Löschen bleibt der Entzug vorgemerkt und die Planung endet mit Exit 2 vor
  jeder Übernahme. Sobald der Entzug möglich ist, entfernt der Wiederanlauf die Gruppe und fährt H1 erneut.
  [Verifikation](../../../reviews/2026-12-07-slice-227-verifikation.md#dod-konformität)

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

- **Was hat funktioniert:** Eine gültige Beleggruppe mit anderem Hash bleibt beim roten Lauf bytegleich.
  Der aktuelle Laufstatus hält alte Belege von neuen Abschlüssen getrennt. Der Abschluss schreibt bei
  Gradle-Exit ungleich null keine neue Gruppe. In einem früheren, abgebrochenen Prüflauf meldete Gradle Exit 130.
  Alle 42 abweichenden Altbelege blieben erhalten. `SPEC-513` Nr. 5 und die Dokumentation halten die Regel fest.
- **Was ging anders als geplant:** Der erste Abschluss konnte eine fällige Entwertung bei einem frühen
  Fehler der Berichtsablage überspringen. Außerdem konnte ein abgebrochenes Staging unter `stempel/` den
  Wiederholungslauf an der Stempelprüfung scheitern lassen (F-1 und F-2). `857e2a49` entwertet fällige Belege
  vor der Ablage und bereitet neue Gruppen außerhalb von `stempel/` vor. `bba1f5e3` nimmt begonnene
  Veröffentlichungen bei einem Ablagefehler zurück (V-1). Für zusätzlich blockiertes Löschen (F-3) schreibt
  `f6590f6f` die Vormerkung vor der ersten Änderung. Die nächste Auswahl und der Summenbericht bleiben
  bei offener Vormerkung gesperrt. Die Planung holt den Entzug vor einer Übernahme nach.
- **Belege:** `make stempel-probe` prüfte 254 Zusicherungen, `make contract-test-probe` 33. Beide
  liefen mit Exit 0 auf `f6590f6f`.
  `make gates` endete auf `f6590f6f` mit Exit 0.
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf
  `f6590f6f` jeweils mit Exit 0.
  Zwei frische Berichte lieferten 496 Vertragsfälle mit `PASS`.
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- **Berichte:** [Code-Review](../../../reviews/2026-12-07-slice-227-code-review.md),
  [Nachreview R2](../../../reviews/2026-12-07-slice-227-code-review-r2.md),
  [Nachreview R3](../../../reviews/2026-12-07-slice-227-code-review-r3.md),
  [Nachreview R4](../../../reviews/2026-12-07-slice-227-code-review-r4.md) und
  [Verifikation](../../../reviews/2026-12-07-slice-227-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Wenn ein Abschluss einen
  Beleg entzieht und einen Bericht veröffentlicht, prüft eine Gegenprobe den frühen Ablagefehler vor einem
  späteren Entzug. Eine weitere Probe blockiert Ablage und Rücknahme zugleich und prüft beide Wiederanläufe:
  mit weiter blockiertem und mit wieder möglichem Löschen.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall` erhält den Beleg für die Ablagefehler
  und den zuvor ungeprüften Wiederanlauf.
  [Registerbeleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-227.md)
- **Folge-Slices:** [`slice-228`](../in-progress/slice-228-teststempel-nach-wirksamen-eingaben-bilden.md) prüft
  die Eingänge der Hash-Berechnung und misst den Nutzen vor der Entscheidung über eine feinere Hülle.
- **Risiken aus §6:** Beide entfallen auf der Ebene des Status- und Abschlussverhaltens.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/fitness-mutation-wirkungslos` ist als Risiko für die
Gegenproben relevant. Der bisherige Verlust von H0 und die unzulässige Übernahme für H1 brauchen unterschiedliche
Beobachtungen im Probeaufbau. Auftreten und Registerklasse werden beim Review gegen das tatsächliche Ergebnis gelesen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
