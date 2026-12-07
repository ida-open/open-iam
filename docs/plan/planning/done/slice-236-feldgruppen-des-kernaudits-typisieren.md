# Slice slice-236: Feldgruppen des Kernaudits typisieren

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
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-336` · `SPEC-041` · `SPEC-411` · `SPEC-429` · `SPEC-492` ·
`SPEC-222` · `SPEC-352` · `SPEC-403`

**Verantwortlich:** Codex (Zweig `slice-236`)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der öffentliche Audit-Typ in `blf-api` führt die Feldgruppen evaluations, decisionId,
allowlistChange, ruleApproval, archiveChange, messagingChange, chainMaintenance, rejectionSummary und
confirmation mit der festgelegten Form und der Aktionsbindung aus der Spezifikation.

**Übernimmt:** Teil der Lücke G-7 aus `slice-136`, ausgegliedert aus `slice-186` nach dessen §4.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreiber, produktive Serialisierung der neuen Felder und kanonischer Hash — Umsetzungswelle;
  hier liefern die Port-Typen und ihre Tests die Grundlage.
- Neue fachliche Festlegungen — tatsächlich unbestimmte Felder erhalten eine konkrete Frage an `slice-187`.
  Der Slice übernimmt die aus den genannten Quellen ableitbaren Felder.
- Änderungen an der Installation-/Mandanten-Unterscheidung — `slice-186` liefert diese Grundlage.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die in §1 genannten Felder stehen entsprechend §3 im öffentlichen Audit-Typ. Jede optionale
      Gruppe bleibt für alte Aufrufe abwesend. Die gewählte Form wahrt ihre bestehende Aufrufsemantik.
- [x] Typ- und Formtests prüfen die gültige Bindung und die Abweisung einer unzulässigen Aktion je Gruppe.
      Die vorhandenen Vertragsszenarien laufen grün.
- [x] `make gates` und die nach der Repo-Regel erforderlichen drei Durchstiche grün.
- [x] Unabhängiger Review und Verifikation unter `docs/reviews/`, jeweils mit geprüftem Commit.
- [x] Doku aktualisiert, soweit ein öffentlicher Vertrag oder seine Bedienung sich ändert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [x] Die drei Paarungen prüft die nächste Welle-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main`, `Audit.kt` und gegebenenfalls Datei der Feldfamilie | Update / neu | Öffentliche Feldtypen und Aktionsbindung |
| `blf/ports/blf-api/src/test` | Update | Gültige Gruppe, falsche Aktion, vorhandene Aufrufe |
| Direktverbraucher des Audit-Typs | Update bei Bedarf | Bestehende Kotlin- und Java-Aufrufpfade erhalten |

### Feldmatrix

| Feld | Form und belegte Bindung | Gegenprobe oder Grenze |
|---|---|---|
| `evaluations` | Optionale Liste von `AuditEvaluation` mit Paketkennung, Version als Text, optionaler `decisionId` und `matchedRuleIds`; Ordnung nach Paketkennung und Version bei erhaltener Mehrzahl (SPEC-123, „Ausgewertete Regeln“) | Zwei Stände und eine Policy-Auswertung mit leerer Regelliste; falsche Sortierung und leere optionale Liste. Keine geschlossene Aktionsmenge. |
| `decisionId` | Optionale UUID wie die Entscheidungskennung der Auswertung (SPEC-123, SPEC-462 Nr. 3) | Getrennt von der Kennung je `evaluations`-Eintrag, auch ohne diese Liste beobachtbar. Kein belegter Aktionsfilter. |
| `allowlistChange` | `AllowlistChange` mit `addedKeyIds`, `removedKeyIds` und `changedKeyIds`; `ALLOWLIST_CHANGE` bei der Übernahme, `EXECUTED` (SPEC-336 Nr. 1 und 3, SPEC-123 a)) | Alle drei Listen, falsche Aktion und Abweisung mit Übernahme-Payload. Alte, noch ungefüllte Ereignisse bleiben konstruierbar. |
| `ruleApproval` | `RuleApprovalChange` mit `RuleApprovalTransition`, Version, Digest und optionalen `AuditApprovalSigner`-Werten für `author` und `approver`; `RULE_PACKAGE_CHANGE` (SPEC-041 h) und i), SPEC-123 a)) | `RECEIVED`, `ACTIVATED` und `LOADED`; `LOADED` ist eine Abweisung ohne Unterzeichner; Abweisungen nennen den Fehlercode. Keine behauptete Konsistenzprüfung der Schlüssel selbst. |
| `archiveChange`, `messagingChange` | Gemeinsamer `AuditDecisionJustification` mit Entscheidungsverweis (SPEC-411 Nr. 10, SPEC-429 Nr. 13 und SPEC-492 Nr. 7 e)); `ARCHIVE_DISABLED`, `MESSAGING_DURABILITY_DEVIATION` bzw. `MESSAGING_DELIVERY_RETURN` als ausgeführtes Installationsereignis | Alle drei Aktionen, falscher Geltungsraum/Action und Freitext. Keine Zustellungs- oder Ablagedaten. |
| `chainMaintenance` | `AuditChainMaintenance`; `AuditRetentionRange` trägt Anzahl und Zeitraum einer Überführung oder Entfernung. `AUDIT_RETENTION` trägt nur diese Bereiche und zu einer Entfernung den letzten Hash. `AUDIT_CHAIN_REMOVED` trägt allein Entfernung und Hash in der Installation. `AUDIT_RESTORE` trägt Restore-Kennung, `AuditGap` und gegebenenfalls den Kopf (SPEC-123 a) sowie „Append-only und Aufbewahrung“ c) und e), SPEC-222 Nr. 5, SPEC-352 Nr. 2 und 4) | Alle drei Varianten, fremde Felder und Restore ohne vorhandenen Kopf; kein erfundener Kopf. Hashformat in Kleinbuchstaben nach SPEC-123 „Manipulationserkennung“ a) (3). |
| `rejectionSummary` | `IssuerRejectionSummary` mit Anzahl und Zeitbereich, `ISSUER_REJECTION_SUMMARY` in der Installation mit `REJECTED` und ohne `reasonCode` (SPEC-352 Nr. 7 f)) | Gültiger Abschluss sowie falsche Aktion, Mandantenkette und Einzelgrund. |
| `confirmation` | `CalculationConfirmation` mit `attributeId`; `CALCULATION_CONFIRMATION` in der Mandantenkette (SPEC-403 Nr. 4, SPEC-123 a), SPEC-352 Nr. 6) | Fachliche Kennung, falsche Aktion und Installationskette, keine Werte; verpflichtende Nutzlast für alte Produzenten erst mit deren Umsetzung. |

Die Feldmatrix führt zehn neue Typformen einschließlich der geschlossenen Transition, des geteilten Unterzeichners,
der gemeinsamen Bereichsform und des geteilten Entscheidungsverweises. `AuditGap` und `UUID` werden wiederverwendet.
Die abgegrenzte Familie liegt damit innerhalb der Rückführungsschwelle aus §4. Für die beobachtbare Form bleibt keine
offene kanonische Frage. Die produktive Erzeugung und Abbildung der Felder verbleiben bei `wave-004-kern`.

### Verbraucher und Nachweis

| Verbraucher | Änderung und Beleg |
|---|---|
| `AuditEventDraft`, einschließlich `RulePackageCatalog` und sonstiger Bestandsaufrufe | Neue optionale Felder hinten. Bestehende Kotlin-Quellaufrufe und Konstruktoren mit 13 und 17 Parametern behalten ihre Form. Formtest für den Java-Aufruf beider Konstruktoren; bestehende Aktion ohne neue Nutzlast und alte `copy`-Quellaufrufe bleiben verwendbar. |
| `ChainedAuditWriter` | Die Vorprüfung der gesamten Liste und `content`/`eventHash` weisen neue nicht kodierte Felder ab. Früheres Hash-Verfahren bleibt unverändert. Security-Test je neuer mandantenfähiger Gruppe, auch als nachfolgender Listeneintrag vor dem ersten Append. |
| `AuditEntry`, `AuditRecord`, `AuditLog`, `AuditQueryPort` und Adapter-Sicht | Tragen weiterhin das Ereignis. Die neuen Felder sind durchgereicht, ihre produktive Serialisierung wird nicht erweitert. Die öffentliche Adapter-Anleitung nennt die Form und die Grenze des Bestandsschreibers. |
| Tests in `blf-api` und `blf-security` | Feld- und Aktionsregeln, Entscheidungskette und unveränderte Hash-Probe. `make test` fährt die Unit-Tests; `make gates` und die vorgeschriebenen Durchstiche laufen auf dem festen Stand nach der Umsetzung. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-186` liegt in `done/`. Die Feldmatrix aus §3 ist gegen die
Spezifikation geprüft. Kein Slice ändert gleichzeitig `Audit.kt` oder dieselben Direktverbraucher.
Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Die sachlich bestimmte Feldfamilie überschreitet die §4-Grenze von etwa zehn
  eigenständig geformten Typen und muss nach den Quellen weiter getrennt werden.
- `in-progress` → `open`: Eine offene kanonische Form verhindert, dass die abgegrenzte Familie lieferbar ist.
  Der Rückführungshinweis nennt die genaue Frage und ihren Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, unabhängige Berichte und grüne Laufbelege liegen vor, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Optionale Feldgruppen verändern bestehende Konstruktoren oder ihre Verbraucher.
  **Ausgang:** eingetreten bei der generierten JVM-Kopierform. Die bisherigen Konstruktoren sind belegt.
- Eine Feldform ist auch mit ihrer Querverweisquelle unbestimmt.
  **Ausgang:** entfallen. Die neun Felder folgen den Fachquellen aus §3.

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

- **Was hat funktioniert:** Neun optionale Audit-Felder sind typisiert und gegen Aktions- und Geltungsraumregeln
  geprüft. Java und Kotlin behalten die bisherigen Konstruktoraufrufe. Die sechs im Mandanten verwendbaren
  Feldgruppen werden vor der Hash-Berechnung und vor dem ersten Append eines Stapels separat geprüft.
- **Was ging anders als geplant:** Die Nachschau präzisierte den Geltungsraum der Bestätigung und die Fehlerkennung
  abgewiesener Paketübergänge. Die generierten JVM-Methoden `copy` und `copy$default` führen die erweiterten
  Parameter. `slice-147` erfasst erstmals den öffentlichen Signaturstand.
- **Belege:** Auf `70b03cb3` ist `make gates` mit 541 bestandenen Vertragsfällen belegt.
  Die beobachteten Prüfbelege stehen in `cd8de23f`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `70b03cb3` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-236-verifikation.md).
- **Steering-Loop-Eintrag:** Jedes neue Audit-Feld erhält eine eigene Gegenprobe vor der kanonischen Kodierung.
  Vor einem Stapel-Append prüft der Schreiber alle Eingaben, sodass eine nicht kodierbare Nutzlast keine
  Teiländerung der Kette auslöst.
- **Beobachtungs-Register:** Kein zusätzlicher Eintrag. Typ- und Guard-Nachweise tragen die Bedingungen aus §3.
- **Folge-Slices:** `slice-237` und `slice-238` typisieren die übrigen Feldgruppen. `wave-003-persistenz` trägt die
  kanonische Kodierung im produktiven Audit-Schreiber. [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Die Aufrufformen sind geprüft. Die lokale Änderung der generierten JVM-Kopierform ist im
  Nachreview belegt. Die Feldmatrix ordnet jede Form ihrer fachlichen Quelle zu.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` betrifft nur
tatsächlich offene Feldformen. Beim Planungszuschnitt ist kein weiterer passender Registerfund angefallen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF. Die API hat bestehende Feld- und
Konstruktorkonventionen aus der ersten Audit-Familie. Die technischen Quellen legen die hier typisierte Form fest;
produktive Erzeugung und Speicherung stehen in späteren Phasen. Die sensiblen Grenzen sind Aktion, Kette und Hash.
Form- und Bytebelege halten sie; die nachgelagerten Verbraucher übernehmen die Typen ohne Umplanung ihres Umfangs.
