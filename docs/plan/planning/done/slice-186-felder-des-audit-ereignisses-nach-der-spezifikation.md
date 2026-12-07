# Slice slice-186: Geltungsraum und Lebenszyklus-, Policy- und Mandantenfelder des Audits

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
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-300` · `SPEC-352` · `SPEC-222` · `SPEC-481` · `SPEC-299`

**Verantwortlich:** Codex (Zweig `slice-186`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `AuditEventDraft` und das darauf aufbauende `AuditEvent` unterscheiden Mandantenereignisse von
Installationsereignissen nach `SPEC-123` a). Die Feldgruppen `lifecycle`, `policyChange` und `tenantChange` haben
explizite Typen und sind an die zugehörigen fachlichen Aktionen gebunden. `AuditEntry` trägt das Ereignis. Für
`slice-185` liefert dieser Slice die geschützten Lebenszyklusangaben, die Policy-Änderung und die Installationsform.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreiber und Leser der Felder in `blf-security`, `blf-engine` und den IAM-Modulen sowie der kanonische Inhalt der
  Hash-Berechnung in der Umsetzung — `wave-003-persistenz`; hier allein der Typ, ein Vorgabewert hält jeden Aufrufer
  übersetzbar.
- Szenarien der Driving Ports, die die Felder lesen — `slice-185`.
- Die übrigen Audit-Feldgruppen tragen nach der Rückführung gemäß §4 die drei Folgepläne:
  [`slice-236`](../done/slice-236-feldgruppen-des-kernaudits-typisieren.md),
  [`slice-237`](../done/slice-237-audit-felder-fuer-identitaeten-datenschutz-und-rechte-typisieren.md),
  [`slice-238`](../in-progress/slice-238-audit-felder-fuer-quellen-und-zielsysteme-typisieren.md).
- Eine nach Prüfung offene Form oder Regel legt der Architect mit Träger `slice-187` fest. Die vorhandenen
  Typen für `action` und `outcome` folgen weiterhin dem öffentlichen Vertrag. Dieser Slice typisiert neue Feldgruppen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `AuditEventDraft` und `AuditEvent` führen einen exklusiven Mandanten- oder Installationsgeltungsraum
      und die drei Feldgruppen `lifecycle`, `policyChange` und `tenantChange` mit der Form aus §3.
- [x] API-Tests prüfen die Scope-Zuordnung und Geltung der drei Gruppen. Die bisherigen Mandantenereignisse
      und AuditChainStore-Vertragsfälle laufen grün. Unmittelbare Aufrufer bleiben übersetzbar.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` (`Audit.kt`, ggf. neue Datei je Gruppe) | update, neu | öffentliche Scope-Form und drei typisierte Gruppen |
| `blf/ports/blf-api/src/test` | neu | Form: Gruppe nur zur zugehörigen Aktion, Mandant oder Installation |
| `blf/testing/blf-testing` | update, falls nötig | Scope und Ereignisform in bestehender Audit-Fixture |
| `blf/core/blf-security`, bestehender Durchstich mit Kettenprüfung | update | vorhandener Writer und Prüfer lesen die Mandantenkennung explizit; neue Hash-Eingänge werden nicht still verworfen |
| `docs/user/eigenen-adapter-schreiben.md`, `harness/README.md` | update | öffentliche Repräsentation und Bindung der Audit-Contract-Fälle |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

| Feld | Aktion oder Geltung | Kanonische Quelle |
|---|---|---|
| `tenantId`, `installationId` | genau eine Kette je Ereignis | `SPEC-123` a), `SPEC-352` und `SPEC-354` |
| `lifecycle` | `LIFECYCLE_CHANGE`; einzeln schützbare Gründe und vier Datumsangaben | `SPEC-227` und `SPEC-481` Nr. 4 |
| `policyChange` | `SECURITY_POLICY_RELAXED` | `SPEC-267` Nr. 11 und `SPEC-480` Nr. 6 |
| `tenantChange` | `TENANT_CHANGE`; Form nach Anlass und Ergebnis | `SPEC-301` Nr. 4 |

Die Kettenkennung ist `tenantId: TenantId?` oder `installationId: String?`. Die Konstruktion prüft genau eine
vorhandene Kennung und die Form nach SPEC-354. Der Mandantenkonstruktor behält die bisherigen Parameter in ihrer
Reihenfolge. Die neuen Werte haben Vorgaben, und `AuditLog`- und `AuditChainStore`-Fixturen verwenden eine echte
Installationskennung. Der bisherige Schreiber erhält die kanonischen Bytes bestehender Mandantenereignisse und
weist neue, noch nicht kodierte Eingänge vor dem Anhängen ab. Deren kanonische Ausgabe trägt `wave-003-persistenz`.

- `LifecycleChange` verwendet geschlossene Mengen für Übergang, Zustand, Grund und Auslöser nach SPEC-224/227.
  `fromState` fehlt bei CREATE. Die vier unabhängig geschützten Kalendertage verwenden `LocalDate`, Gründe und Tage
  sind einzeln optional. `deleteSkippedTargets` und `sourceId` tragen Zielkennungen bzw. eine Quellenkennung.
- `PolicyChange` verwendet die vier Parameternamen aus SPEC-267 Nr. 11 und SPEC-480 Nr. 6. Die Werteform gehört
  zum Parameter: RSA-Mindestbitzahl als Ganzzahl, PKCS1 und Rückrufprüfung als getrennte codierte Mengen.
  Geltungsbereich und Begründungsverweis bleiben Zeichenketten.
- `TenantChange` verwendet die geschlossenen Übergänge und den bestehenden `TenantState` aus SPEC-301.
  Bei einem Ereignis für den vorhandenen Mandanten trägt die Gruppe den beschriebenen Zustandsstand.
  `TENANT_CHANGE` mit `REJECTED` im Installationsaudit lässt sich ohne die Zustandsgruppe ausdrücken.
  [Slice 187](../open/slice-187-luecken-der-audit-ports-architect-entscheid-danach-faelle.md) trägt die offene
  Feldform dieser Installationsabweisung. Kein Typ setzt dafür einen Zustand voraus.

Die API-Tests prüfen die Scope-Alternative, die unveränderte Mandanten-Aufrufform sowie Pflicht und Ausschluss
der Gruppen je zugehöriger Aktion. Ein Vergleich fester Hash-Vektoren und die bestehenden Audit-Vertragsfälle
schützen die Mandantenkette. Ein Schreibertest beobachtet die Abweisung der unkodierten Eingänge vor dem Anhängen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-136` liegt in `done/` (`AuditEntry` trägt den Typ), und kein Slice, der
`Audit.kt` in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht `slice-185` und `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Gruppen der Felder wachsen über eine Familie hinaus
  (mehr als etwa zehn Typen mit eigener Form); der Slice teilt sich dann nach den Quellen (`SPEC-123` a) in Gruppen je
  Fachbereich.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-123` oder eine der Stellen, die einen Typ festlegen, wird
  geändert.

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

- Ursprüngliche Audit-Feldgruppen überschreiten die Aufwandsgrenze — **Ausgang:** eingetreten.
  Die erste Familie bleibt in 186. Die Lieferpläne 236 bis 238 tragen die übrigen Feldgruppen.
- Scope-Form berührt bestehende Aufrufer und Lesestellen — **Ausgang:** entfallen.
  Der bisherige öffentliche Java-Konstruktor und der Mandantenpfad sind belegt. Der Schreiber
  prüft Zielkette und den gesamten Eingabestapel vor dem ersten Anhängen. Fixtures verwenden den Installationspfad.
- Nicht vollständig bestimmte Feldformen — **Ausgang:** weiter offen. Die Zustandsgruppe bei
  `TENANT_CHANGE` mit `REJECTED` im Installationsaudit trägt `slice-187`.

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

- **Was hat funktioniert:** `e15bc565` liefert die exklusive Kettenkennung und die aktionsgebundenen Gruppen
  `lifecycle`, `policyChange` und `tenantChange`. Installations-Fixtures tragen eine gültige
  Installationskennung und kanonische Audit-Werte. Der 13-parametrige öffentliche Java-Konstruktor
  bleibt aufrufbar. Die Vorprüfung prüft Zielkette sowie alle Drafts vor dem ersten `AuditLog.append`.
- **Was ging anders als geplant:** Die Rückführung teilte den überschrittenen Umfang in vier Lieferfamilien.
  Die produktive Mandantenform behält die bisherigen Hash-Bytes. Der Schreiber weist neue Eingänge ohne
  kanonische Kodierung vor dem Anhängen ab. Der
  [Code-Review](../../../reviews/2026-12-07-slice-186-code-review.md) und die
  [Nachprüfung](../../../reviews/2026-12-07-slice-186-code-review-r2.md) auf `e15bc565` dokumentieren
  F-1 bis F-3 und ihre Auflösung: Zielkette, Java-Konstruktor und Installations-Fixture.
- **Belege:** Auf `e15bc565` endete `make gates` mit 504 Fällen `PASS` und Exit 0. Die erzeugten Laufbelege
  stehen in `da82fa97`. JDK 21 und 25 führten je sechs API-, 16 Sicherheits- und acht BLF-Gate-Tests frisch aus.
  Der integrierte Stand `5e7d80d6` bestand `make gates` mit 514 Vertragsfällen (369 BLF, 145 IAM) und
  frischen IAM-Berichten auf beiden JDKs. Die erzeugten Laufbelege stehen in `0ada3cf5`. `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten dort mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-186-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Bei einer
  gemeinsamen Audit-Struktur Feldformen vor der Umsetzung nach Fachfamilien inventarisieren.
  Beim Erweitern einer öffentlichen versiegelten Form auch Java-Aufruf und Ablehnung vor dem ersten
  Schreibzugriff gegenprüfen.
- **Beobachtungs-Register:** Kein zusätzlicher Eintrag. Der Umfangsschnitt steht im Roadmap-Drift-Log,
  die offene Form hat einen konkreten Träger.
- **Folge-Slices:** 236 bis 238 liefern die restlichen Feldfamilien vor `slice-147`. `slice-185`
  nutzt Geltungsraum, `lifecycle` und `policyChange`. `slice-187` trägt die Feldentscheidung
  zur abgewiesenen Installationsaktion. `wave-003-persistenz` übernimmt den Audit-Schreiber und die kanonische
  Kodierung der neuen Hash-Eingänge. Fachliche Erzeuger folgen mit ihren Modulen.
  [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Der Umfangsschnitt ist eingetreten. Die Kompatibilität ist im integrierten Stand belegt.
  Die offene Installationsfeldform ist `slice-187` zugeordnet.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen:
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (offen): die Zähler-Stände zählt die Sichtung bei Start;
`BEO-ALL/feld-ohne-leser` (Register): ein Feld ohne Leser im Typ wird als Zusage der Umsetzung benannt, nicht als
Fall; `BEO-ALL/spec-luecke-ohne-traeger` (offen): jede Lücke trägt einen Slice in `open/`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
