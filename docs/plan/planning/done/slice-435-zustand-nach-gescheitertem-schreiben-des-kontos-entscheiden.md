# Slice slice-435: Zustand nach gescheitertem Schreiben des Kontos entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 c) (gescheiterte Transaktion des Übergangs nach `VERIFIED`) ·
`SPEC-119` Nr. 3 (beide festgelegt in slice-558, F43; gelesen, nicht geändert).

**Verantwortlich:** Codex (Implementer), Zweig slice-435.

**Autor:** Claude (Implementer, Befund des Reviews von slice-423). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation und der Code sagen verschiedenes über den Zustand eines Auftrags, dessen Schreiben des
`account` beim Übergang nach `VERIFIED` scheitert. Der Folgezustand hängt vom Zustand des Auftrags und vom
schreibenden Aufruf des Versuchs ab. Der Code setzt
`RETRYABLE` (`OrderProcessor.verifiedNotWritten`, dann `OrderStateMachine.readFailed`), und fünf Fälle erwarten das:

- `KontoTest`: „scheitert das Schreiben des Kontos, bleibt der Übergang nach VERIFIED nicht bestehen“.
- `FehlerwegeKontoTest`: „eine andere Ausnahme als TransactionFailed beim Schreiben des Kontos zählt als lesende
  Wiederholung …“, „eine IllegalArgumentException beim Schreiben von VERIFIED zählt …“, „eine ClassCastException beim
  Schreiben von VERIFIED zählt …“, „ein dauerhafter Fehler beim Schreiben des Kontos endet nach den lesenden
  Wiederholungen in der Quarantäne“.

Der Slice zieht die Entscheidung nach. **Festgelegt** (slice-558 §3, F43, 2026-12-18) in `SPEC-119` Nr. 3
und `SPEC-253` Nr. 10 c). Scheitert die Transaktion des Übergangs nach `VERIFIED`, bleibt ein Auftrag aus
`RECONCILING` dort; aus `IN_PROGRESS` geht er nach einem schreibenden Aufruf nach `RECONCILING`, ohne ihn nach
`RETRYABLE`. Jede dieser Wiederholungen zählt gegen `PROVISIONING_MAX_READ_RETRIES`, danach `QUARANTINED` mit
`RETRIES_EXHAUSTED`. Code und die fünf Fälle ändern sich danach auf `RECONCILING`; heute tragen sie bei `SPEC-253`
Nr. 10 c) allein den Teil, den ihr Freitext nennt (Konto und Übergang in einer Transaktion, Zählung der lesenden
Wiederholungen).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung des Lastenhefts — [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) nennt den
  Zustand nicht; ein Widerspruch dort wäre ein Change Request.
- Die bestehenden Atomaritäts- und Fencing-Zusagen bleiben maßgeblich. Drei weitere Fälle prüfen beim Rollback
  nach einer Zielwirkung zusätzlich den Auftragszustand (siehe §3).
- Kein Tag-Umbau der Testquellen — die Tags stehen seit slice-423; die fünf Fälle tragen danach den Zustand nach
  `SPEC-253` Nr. 10 c), ihre Kennungen bleiben und der Freitext nennt die belegte Aussage.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Angleichung: Code und die fünf Fälle stimmen mit `SPEC-119` Nr. 3 und `SPEC-253` Nr. 10 c) überein; je Weg (mit
  und ohne schreibenden Aufruf) wird die Mutation „anderer Zustand nach gescheitertem Schreiben“ in einem eigenen
  Arbeitsbaum rot gesehen.
- [x] Neue und geänderte Fälle tragen die geprüften Festlegungen als `@spec`. Die Matrix aus `make spec-abdeckung`
      ist committet.
- [x] `make gates` grün; die Stempel sind committet.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- Doku-Update bei Änderung eines öffentlichen Vertrags: entfällt (§7).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Ausgangspunkt ist [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3, F43.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [specification.md](../../../../spec/specification.md) | lesen | SPEC-119 Nr. 3 einschließlich Fencing und Versuche b), SPEC-253 Nr. 10 c) und SPEC-210 legen Übergänge und Zählung fest. |
| [OrderProcessor.kt](../../../../iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt) | ändern | `Attempt.store` und `verifiedNotWritten` am gescheiterten Übergang angleichen. `current` ist der zuletzt gespeicherte Auftrag. `writeSent` gehört zum laufenden Versuch. `attempts` und `outcomeUnknown` können aus einem früheren Versuch stammen. |
| [OrderStateMachine.kt](../../../../iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderStateMachine.kt) | ändern | Beim gescheiterten Übergang den Folgezustand nach der Matrix bestimmen. Vorhandene Zählung, Backoff und Quarantäne nutzen. Ein tatsächlich fehlgeschlagener Leseaufruf hat seine eigene Regel in `readFailed`. |
| [KontoTest.kt](../../../../iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/KontoTest.kt) | ändern | Der in §1 genannte Fall belegt nach dem Zielschreiben den Folgezustand und den gemeinsamen Rollback mit dem Konto. |
| [FehlerwegeKontoTest.kt](../../../../iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/FehlerwegeKontoTest.kt) | ändern | Die vier in §1 genannten Fälle, darunter beide Aufrufe von `verifiedFailsWith`, um Zustands-, Zähler- und Wiederanlaufbelege nach der Matrix schärfen. Den Vorab-Abgleich ohne Zielschreiben getrennt belegen. |
| `OrderTransitionConflictTest.kt` | neu | Konflikte beim Speichern von `VERIFIED` und beim Folgezustand innerhalb und an der Grenze des lokalen Budgets. |
| `AuditTest.kt`, `KontoEigentumTest.kt` | ändern | Die Audit- und Kontoersatzfälle prüfen nach dem Zielschreiben neben der Atomarität auch den Zustand des Auftrags. |
| [ProvisioningFixture.kt](../../../../iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningFixture.kt), [Doubles.kt](../../../../iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt) | lesen | Bestehenden Aufbau nutzen. `managedGrants` kann Soll und Ist gleich setzen. `records.failUpdateWhen` kann gezielt den Zustandswechsel nach `VERIFIED` abbrechen. `FakeTarget.read` und `writes` messen Zielaufrufe je Lauf. |
| [README.md](../../../../harness/README.md) §Sensors, [test.md](../../../../harness/sensors/test.md) | ändern | Beim Ergänzen der Fälle die Aussage zu den Provisionierungstests von `make test` mitführen. |
| [spec-abdeckung.md](../../../../docs/developer/spec-abdeckung.md) | ändern (erzeugt) | `make spec-abdeckung` erzeugt die Matrix aus dem geprüften Stand. |
| `stempel/test-open-iam-provisioning-jdk21`, `stempel/test-open-iam-provisioning-jdk25`, `stempel/test-open-iam-provisioning-jdk21.abdeckung` | ändern (erzeugt) | Die Test- und Abdeckungsdateien der Einheit schreiben allein die zuständigen Läufe. |

Die Matrix beobachtet den Auftrag unmittelbar nach dem Fehlschlag und erneut nach Fälligkeit. Die Wiederholung liest
den Istzustand; ist er gleich dem Sollzustand, folgen kein erneutes Zielschreiben und kein neuer schreibender Versuch.

| Zustand vor der Transaktion und Aufbau | Erwartung nach dem Fehlschlag | Wiederholung und Gegenprobe |
|---|---|---|
| `IN_PROGRESS`, der Versuch hat geschrieben. Nach `assign()` scheitert die Kontoanlage. | `RECONCILING`, `readRetries = 1`, `attempts = 1`, kein Konto, `everManaged` bleibt falsch. | Bei wieder schreibbarem Konto wächst die Zahl der Leseaufrufe; `VERIFIED` und Konto stehen gemeinsam, die Zahl der Zielschreiben bleibt gleich. Gegenprobe: `RETRYABLE` nach dem Fehlschlag macht die Zustandsprüfung rot. |
| `IN_PROGRESS`, der Vorab-Abgleich findet das bereits passende verwaltete Ziel. Allein das Speichern von `VERIFIED` scheitert. | `RETRYABLE`, `readRetries = 1`, `attempts = 0`, kein Zielschreiben, Kontostand unverändert. | Nach Fälligkeit erneutes Lesen, bei aufgehobenem Fehler `VERIFIED` mit weiterhin null Zielschreiben. Gegenprobe: pauschales `RECONCILING` macht diesen Fall rot. |
| `RECONCILING`, nach dem ersten Fehler mit Zielschreiben passt das Ziel. Auch der folgende rein lesende Versuch kann `VERIFIED` nicht speichern. | Weiter `RECONCILING`, `readRetries` steigt um eins, `attempts` und Zielschreiben bleiben gleich. | Vor und nach erneuter Fälligkeit Zustand und Aufrufe getrennt prüfen. Eine Entscheidung allein nach `writeSent` würde hier fälschlich `RETRYABLE` liefern. |
| Der Fehler bleibt bis zur Grenze bestehen (`FehlerwegeKontoTest`). | Bis einschließlich `MAX_READ_RETRIES` ist der Auftrag im erwarteten Wiederholzustand. Beim nächsten Fehlschlag `QUARANTINED`, `lastReasonCode = RETRIES_EXHAUSTED`, `readRetries = MAX_READ_RETRIES + 1`. | Kein neues Zielschreiben. Nach weiterer Fälligkeit bleibt der Auftrag unbearbeitet; Quarantäne schon beim letzten erlaubten Wiederholen verletzt den Grenzfall. |

Der gescheiterte Compare-and-Set eines überholten Workers prüft Fencing nach `SPEC-119` Nr. 3. Der bestätigte
Rollback mit gültiger Lease und schreibbarer Folgetransaktion prüft F43. Beim vorhandenen Fall mit
`TransactionFailed(UNAVAILABLE)` diese Voraussetzungen ausdrücklich prüfen: Das Double lässt nur das Einfügen
des Kontos scheitern und simuliert keinen Wechsel der Lease. Für nicht verfügbaren Speicher und unbestätigten
Commit gelten außerdem `SPEC-441` Nr. 2 d) und e).

Vor Änderung der Zustandslogik die beiden Eingänge mit und ohne Zielschreiben als Fälle festhalten. Je Weg in einer
Wegwerfkopie des committeten Stands den falschen Folgezustand rot nachweisen; Testname und beobachtete Abweichung
in §7 festhalten.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `KontoEigentumTest` „scheitert das Anfügen von ACCOUNT_REPLACED, bleiben account, Paar und Auftrag unverändert“ | `KontoEigentumTest` „scheitert ACCOUNT_REPLACED bleiben Konto und Paar unverändert und der Auftrag geht nach RECONCILING“ | Ziel hält alles |
| `FehlerwegeKontoTest` „Grenze - ein TransactionFailed beim Schreiben des Kontos lässt den Auftrag liegen, die abgelaufene Lease holt ihn ohne Zählung zurück“ | `FehlerwegeKontoTest` „ein bestätigter Rollback beim Schreiben des Kontos zählt mit gültiger Lease als lesende Wiederholung“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-423](../done/wave-011-testabdeckung/slice-423-testkommentare-von-open-iam-provisioning-in-tag-form-bringen.md)
ist seit 2026-12-17 geschlossen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Angleichung berührt die Zustandsmaschine über `verifiedNotWritten` hinaus
  (weitere Übergänge nach `RECONCILING`); dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Ein Fall zeigt, dass `SPEC-253` Nr. 10 c) einer Zusage aus
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) widerspricht; dann wartet der Slice auf den
  Change Request.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`SPEC-253` Nr. 10 c) und der Code nennen denselben Zustand, die Fälle belegen ihn, `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Entfallen.** Die Zustandsfälle unterscheiden nach F43 die drei Wege am Worker. Beide vertauschten
  Folgezustände wurden im Rotlauf erkannt (§7). Die Fallliste weist die geprüften Aussagen aus.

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

**Implementierungsbeleg zur Zustandsmutation.** Im eigenen Checkout des Implementierungsstands wurden
in `OrderStateMachine.verifiedNotWritten` die Folgezustände der beiden Zweige vertauscht. `make test` meldete
auf JDK 21 und 25 je die folgenden Abweichungen:

| Weg | Fall | Erwartet | Mit Mutation beobachtet |
|---|---|---|---|
| Mit Zielschreiben | `KontoTest` „scheitert das Schreiben des Kontos, bleibt der Übergang nach VERIFIED nicht bestehen“ | `RECONCILING` | `RETRYABLE` |
| Ohne Zielschreiben | `FehlerwegeKontoTest` „passt das Ziel bereits bleibt ein gescheitertes VERIFIED ohne Zielschreiben wiederholbar“ | `RETRYABLE` | `RECONCILING` |

Auf dem regulären Stand bestanden beide Fälle mit `make test` auf beiden JDKs. Derselbe Lauf prüft den weiteren
lesenden Versuch aus `RECONCILING`, die letzte zulässige Wiederholung und die anschließende Quarantäne.

**Gegenprobe zu F-1 und F-2.** In einer Wegwerfkopie des korrigierten Stands führte
`OrderProcessor.writeWithRetry` die lokale Transaktion genau einmal aus. Die vier Fälle von
`OrderTransitionConflictTest` wurden auf JDK 21 und 25 rot. Ein einmaliger Konflikt ergab
`PERSISTENCE_UNAVAILABLE` anstelle der erfolgreichen Wiederholung. Bei ausgeschöpftem Budget meldeten die Fälle
je einen tatsächlichen Schreibversuch statt fünf beim Übergang nach `VERIFIED` bzw. zwei beim Folgeübergang.
Dieselbe Kopie gab nach `UNAVAILABLE` trotz erfolgreicher Folgepersistenz Erfolg zurück. Der betroffene Fall in
`FehlerwegeKontoTest` beobachtete einen bearbeiteten Auftrag statt null. Auf dem regulären Stand prüft der Fall
auch den zurückgemeldeten Fehlercode und den dauerhaften Folgeauftrag.

**Ergebnis am 2026-12-20.** Scheitert der Übergang nach `VERIFIED`, bleibt der Auftrag aus `RECONCILING` dort.
Aus `IN_PROGRESS` folgt nach einem Zielschreiben `RECONCILING`, beim bereits passenden Ziel ohne Schreibaufruf
`RETRYABLE`. Die lesende Wiederholung zählt bis zur Quarantäne mit `RETRIES_EXHAUSTED`. Die Gegenprobe
am Worker beobachtet den erneuten Leseaufruf und die unveränderte Zahl der Zielschreiben.

**Review und Verifikation.** Die
[Nachschau](../../../reviews/2026-12-20-slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden-r2.md)
bestätigt die Wiederholung der lokalen Transaktion bei Konflikten an beiden Schreibstellen (F-1), den Fehlercode
am Worker bei bestätigtem Rollback trotz gespeichertem Folgezustand (F-2) und den korrigierten Fallnamen (F-3).
Die [Nachverifikation](../../../reviews/2026-12-20-slice-435-verifikation-r2.md) bestätigt die Fallzuordnungen
für die Audit- und Ausfallfälle (V-1) sowie die in §8 benannten Produktions- und Unit-Testquellen (V-2).

**Laufbelege.** Auf dem Lieferstand `9e310369c` mit Hauptzweig-Vorgänger `b399546e1` endeten `make gates`
und `make spec-abdeckung` erfolgreich. Der Verifier bestätigte den Gate-Nachweis für genau diesen Stand.
Die beiden Provisionierungseinheiten liefen auf JDK 21 und 25 mit PASS. Die Matrix enthält die geprüften
Zuordnungen. `make stempel-check` bestätigte gültige Integrations- und Generatorstempel. Die Änderungen an
der Referenzanwendung betreffen deren Stempel. Der Slice-Diff enthält keinen E2E-Auslöser nach SPEC-542
Anm. 10 Nr. 7. Der öffentliche Vertrag ist bereits durch F43 festgelegt. Die Sensorbeschreibung von
[`make test`](../../../../harness/sensors/test.md) führt die erweiterten Nachweise.

**Lerneintrag · neuer Prüffall im vorhandenen Sensor.** `OrderTransitionConflictTest` vergleicht für das Schreiben
von `VERIFIED` und für das Schreiben des Folgezustands die Zahl lokaler Transaktionsausführungen, das Ergebnis
am Aufruf und den gespeicherten Zustand. So fällt ein ins falsche Budget gezählter Konflikt auch dann auf, wenn
der Auftrag in einem späteren Lauf noch erfolgreich abgeschlossen würde. Die Rotbefunde je Schreibstelle stehen
im Abschnitt „Gegenprobe zu F-1 und F-2“.

**Beobachtungsregister.** F-3 ist ein weiterer
[Fallname mit abweichender Aussage](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-435.md).
V-1 ergänzt den Beleg für einen
[geänderten Fall ohne erforderlichen Tag](../observations/BEO-ALL/geaenderter-fall-ohne-tag/evidence/slice-435.md).
Die Paarungsprüfung gehört zur Closure von wave-004.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt die
Produktions- und Unit-Testquellen von `open-iam-provisioning`, deren Sensorbindung, Stempel und Abdeckungsmatrix.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.

