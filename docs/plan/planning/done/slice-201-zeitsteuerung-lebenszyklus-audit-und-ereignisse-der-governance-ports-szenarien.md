# Slice slice-201: Szenarien zu Zeitsteuerung, Lebenszyklus, Audit und Ereignissen von Vertretung, Ausnahme und Bericht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung);
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod);
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen);
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`).

**Berührte Spec-Stellen:** `SPEC-315` · `SPEC-412` · `SPEC-311` · `SPEC-314` · `SPEC-313` · `SPEC-299`
· `SPEC-531` · `SPEC-402` · `SPEC-123` · `SPEC-348`

**Verantwortlich:** Codex (Zweig `slice-201`)

**Autor:** Claude Code (Maschine w3). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien von `DeputyPort`, `SodExceptionPort` und `AccessReportPort` in `open-iam-testing` prüfen, was
`slice-194` benannt statt gebaut hat: Zeitsteuerung der Vertretung und der Ausnahme (`EXPIRED`), Wirkung des
Lebenszyklus und des Wechsels der Vorgesetzten auf Vertretung und Ausnahme, die Trennung der Ausnahme von Anfrage und
Zuweisung, Audit und Ereignisse, die Meldung nach Ablauf einer Ausnahme und die Berichtsfelder, die `slice-194` nicht
fährt. Sie laufen gegen ein vertragskonformes Testdouble und werden unter eingespielter Verletzung rot, in der Form von
`slice-178` und `slice-194` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port, Katalog der Verletzungen je Zusage).
Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan nicht, er nennt sie als Lücke an den
Architect.

**Übernimmt:** `slice-194` (Punkt „Zu den gebauten Ports“ in dessen §3 unter „Benannt statt gebaut“).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien von `AccessRequestPort` und `RecertificationPort` einschließlich der Entscheidung in Vertretung
  (`SPEC-412` Nr. 6) — `slice-199`; die Entscheidung in Vertretung gehört zu diesen beiden Ports.
- Die Architect-Fragen aus `slice-194` §3 (Frage 2 und Frage 8 u. a.) — `slice-200`; dieser Slice wählt keine Antwort
  und prüft nur, was die Spezifikation schon festlegt.
- Die Fehlercodes, die `ErrorCode` nicht führt (`DEPUTYSHIP_INVALID`, `DEPUTYSHIP_CONFLICT`,
  `DEPUTYSHIP_STATE_INVALID`, `SELF_APPOINTMENT_REJECTED`, `SOD_EXCEPTION_INVALID`) — `wave-005-iam`; ein Szenario
  prüft die Abweisung ohne Zustandsänderung, keinen Code.
- Umsetzung der Ports in `open-iam-governance` — `wave-005-iam`; die Szenarien laufen gegen Doubles des Testkits.
- Signaturstand und Vollständigkeit von `make contract-test` gegen die Portliste — `slice-147`.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Zeitsteuerung und Lebenszyklus: je Port von `DeputyPort` und `SodExceptionPort` ein Satz Szenarien zu `EXPIRED`,
      zur Wirkung des Lebenszyklus und des Wechsels der Vorgesetzten und zur Meldung nach Ablauf. Beim Austritt prüft
      der Ausnahmefall das sofortige Audit und den Zustand nach der Rückkehr. Die Fälle laufen grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine); was ein Szenario
      nicht prüft, steht als Teil-Vermerk im Bericht.
- [x] Audit, Ereignisse und Bericht: ebenso für Audit und Ereignisse von `DeputyPort` und `SodExceptionPort` und für
      die Berichtsfelder von `AccessReportPort`, die `slice-194` nicht fährt, soweit die Spezifikation die Form des
      Aufbaus festlegt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist (`docs/developer/bauen-und-testen.md`, Zeile von `make
contract-test` in `harness/README.md`).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)


Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/src/main` | update | Szenarien und Fixture-Schnittstelle (Zeit, Lebenszyklus, Audit, Ereignisse) für `DeputyPort`, `SodExceptionPort`, `AccessReportPort`, in der Form von `slice-194` |
| `iam/testing/open-iam-testing/src/test` | update | Doubles im Speicher, Katalog der Verletzungen, Prüfung der Verletzungen |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

| Fall / portId | Zusage und tragende Stelle | Teil-Vermerk |
|---|---|---|
| DEP-SC-10 / `deputy` | `GOVERNANCE_DUE` lässt die Vertretung bis eine Sekunde vor `validTo` unverändert, setzt sie auf der Grenze auf `EXPIRED` und wiederholt den Übergang nicht (SPEC-412 Nr. 4 c), SPEC-315 Nr. 4, 5 und 7, SPEC-531). | Wirksamkeit bei der Entscheidung liegt bei den entscheidenden Ports. |
| DEP-SC-11 / `deputy` | Austritt beider beteiligten Identitäten und Sicherheitssperre der festlegenden Person beenden die Vertretung. Rückkehr und Aufhebung reaktivieren sie nicht (SPEC-412 Nr. 4 b), e)). | Löschung, andere Zugangswege zum Anlass und Nebenläufigkeit bleiben benannt. |
| DEP-SC-12 / `deputy` | Wechsel der Vorgesetzten beendet ihre Vertretung, lässt eine selbst festgelegte bestehen. Wiederherstellung der Beziehung reaktiviert sie nicht (SPEC-412 Nr. 4 d)). | Weitere Wege zum Wechsel bleiben benannt. |
| DEP-SC-13 / `deputy` | Audit und Outbox bei Festlegung, Beendigung und Ablauf mit Urhebern (SPEC-412 Nr. 7, SPEC-314 Nr. 4 und 5, SPEC-402 Nr. 2). | Vollständige Ablehnungsformen, `assignmentRevision` und Transaktionsfehler bleiben benannt. |
| SOD-SC-06 / `sod-exception` | Ablauf an `validUntil`, eine Meldung mit Audit und Ereignis für einen bestehenden Konflikt einer einzelnen PERSON, kein Entzug, keine Wiederholung (SPEC-311 Nr. 4 c) und Nr. 6, SPEC-315 Nr. 4 und 5, SPEC-531). | Mehrdeutige Personenauflösung bleibt bei slice-200. |
| SOD-SC-07 / `sod-exception` | Audit bei Genehmigung und Ablauf der Ausnahme, Begründung bleibt aus dem Audit (SPEC-314 Nr. 4 und 5). | Weitere Ablehnungsformen und Transaktionsfehler bleiben benannt. |
| SOD-SC-08 / `sod-exception` | Austritt erzeugt sofort Audit mit `ENDED`. Nach Rückkehr führt der Konfliktbericht die Ausnahme weiter als `ENDED` (SPEC-311 Nr. 4 e) und 6 d)). | Lesen des physischen Zustands vor der Rückkehr, Löschung und Wechsel der Verantwortlichen bleiben benannt. |
| SOD-SC-09 / `sod-exception` | Ablauf ohne Konflikt erzeugt keine Konfliktmeldung (SPEC-311 Nr. 6). | |
| RPT-SC-09 / `access-report` | Berichtsfelder an einer gültigen Ausnahme, an einer Beziehung ohne Datensatz sowie an ihren passenden Sichten (SPEC-313 Nr. 2 bis 5). | JSON-Transport, konsistenter Lesestand unter Gleichzeitigkeit und weitere Herkunftsarten bleiben benannt. |
| RPT-SC-10 / `access-report` | Gültigkeitsfelder eines Zugriffs vor dem Ende, an der Grenze in Abruf und Export ausgeblendet, physisch unverändert (SPEC-313 Nr. 2, 4 und 5, SPEC-315 Nr. 6). | Die Zeitsteuerung des Zugriffs trägt der Zugriffsport. |

**Benannt statt gebaut:** Die Fragen 2, 8 und 9 sowie die mehrdeutige Zuordnung mehrerer PERSON-Identitäten
liegen bei slice-200. Die Trennung von Anfrage, direkter Zuweisung und Benennung bleibt als
portübergreifende Prüfung offen (SPEC-311 Nr. 5).
Die Berichtsfelder `identityAttributes`, `responsible`, `lastRecertification` sowie
`origin` mit `RULE` und `REQUEST` brauchen gesonderte Aufbauten. Die Teil-Vermerke benennen diese Grenzen.
Der produktive Nachweis für diese offenen Fälle steht in der [Roadmap](../in-progress/roadmap.md#nächste-wellen).
Der Testkit-Aufbau nutzt `FixtureReads`, `FixtureClock` und echte Auslöser einer Zustandsänderung. `work` läuft
als separater Port desselben Aufbaus (SPEC-299 Nr. 2 d) (1), (2) b) bis e)).

## 4. Trigger


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-194` liegt in `done/` (Form des Aufbaus, des Katalogs und der Kennungen ist
gebaut und verifiziert), und kein Slice, der dieselben Dateien in `open-iam-testing` ändert (`slice-195`, `slice-199`),
liegt in `in-progress/`. Wie ein Driving-Adapter-Aufbau Zeit, Audit und Ereignisse herstellt, legt der Architect fest
(`slice-183` Lücke 5, `slice-200`); der Slice baut nur Szenarien, deren Aufbau die Spezifikation trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt wächst über seinen Port hinaus; er trennt
  sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect ändert die Form des Aufbaus (`slice-183`), die dieser
  Slice nutzt.

## 5. Closure-Trigger


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Unbestimmte Wirkung eines Szenarios — **Ausgang:** weiter offen für die benannten
  Randvarianten aus §3. Die Teil-Vermerke grenzen den Nachweis ein. Die Ausnahme wird beim Austritt
  über das Audit und nach Rückkehr über den Konfliktbericht beobachtet. Das physische Lesen unmittelbar
  nach dem Austritt steht als Teil-Vermerk.
- Fragen 2 und 8 aus `slice-194` — **Ausgang:** weiter offen bei `slice-200`.
  Der eindeutige Konfliktfall verwendet eine einzelne PERSON. Fragen 2, 8 und 9 bleiben in §3 benannt.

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

- **Was hat funktioniert:** `4168fe50` ergänzt die Vertretungs-, SoD- und Berichtsszenarien aus §3.
  `GovernanceChangeFixture` vereinigt die öffentlichen Mittel mit den Auslösern. `work` bleibt ein
  separater Port desselben Aufbaus. Die Ablauf-Fälle prüfen Scheduler und fachlichen Urheber in
  ihrer jeweiligen Rolle, einschließlich `personId` im Urheber. Neue Audit-Fälle verlangen `EXECUTED`.
- **Was ging anders als geplant:** `SOD-SC-08` beobachtet sofort das Austritts-Audit mit `ENDED` und
  liest `ENDED` nach Rückkehr im Konfliktbericht. Das Orakel besitzt keinen physischen Zwischenstand.
  Die Nacharbeit schärfte außerdem den Ablauf ohne Konflikt und die Beobachtung unveränderter Relationen.
  [Code-Review](../../../reviews/2026-12-07-slice-201-code-review.md) (F-1 bis F-6),
  [Nachreview](../../../reviews/2026-12-07-slice-201-code-review-r2.md) (zusätzlich F-7) und
  [Schlussreview](../../../reviews/2026-12-07-slice-201-code-review-r3.md) auf `4168fe50`.
- **Belege:** Auf `4168fe50` endete `make gates` mit Exit 0. Die erzeugten Belege stehen in
  `770510f1`. Der Vertragsbericht meldet 514 Fälle `PASS` (369 BLF, 145 IAM). Beide IAM-Läufe bestanden auf
  JDK 21 und 25 mit je 1.506 JUnit-Tests. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten dort mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-201-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Beim Test eines
  Hintergrundübergangs Zustand, Audit und Ereignis den jeweils beobachtbaren Zeitpunkten zuordnen.
  Technischen Akteur und fachlichen Urheber getrennt prüfen. Ein passender Gegenfall prüft auch
  das Ausbleiben einer Meldung.
- **Beobachtungs-Register:** `BEO-ALL/pruefumfang-kleiner-als-die-zusage` hält die bestätigten Orakellücken fest.
  [Registerbeleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-201.md)
- **Folge-Slices:** `slice-200` trägt die offenen Fragen. `wave-005-iam` trägt die öffentlichen
  Fehlercodes für Vertretung und Ausnahme und die produktiven Governance-Pfade.
  [Roadmap](../in-progress/roadmap.md#nächste-wellen)
  Die produktiven Prüfungen der portübergreifenden Trennung, des Zustands unmittelbar nach dem Austritt und
  der weiteren Berichtsfelder trägt dieselbe Welle, sobald der Adapter die nötigen Aufbauten bereitstellt.
  `slice-147` übernimmt den Signaturstand entsprechend dem Wellenplan.
- **Risiken aus §6:** Die Fälle belegen die beschriebenen Beobachtungspunkte. Die weiter offenen
  Varianten und Fragen sind in §3 abgegrenzt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/dod-sagt-ungebautes-zu` als Risiko in §6; die Szenarien tragen je Zusage einen Fall mit Gegenbeispiel, und die
DoD sagt nur zu, was §3 nicht als „benannt statt gebaut“ führt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

