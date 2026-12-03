# Slice slice-135: Persistenz-Ports vollständig: `CounterStore`, `AuditChainStore`, `CommandStore`, Rest der Signaturen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
(Scope); [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-441` · `SPEC-446` · `SPEC-440` · `SPEC-443` · `SPEC-401` · `SPEC-222` · `SPEC-300` ·
`SPEC-279`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-135`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Persistenz-Ports stehen vollständig nach `SPEC-441` und `SPEC-446` in `blf-api`: neu `CounterStore` (Nr.
3), `AuditChainStore` (Nr. 7) und `CommandStore` (Nr. 8) mit ihren Typen, und die vorhandenen (`ObjectStore`,
`RelationStore`, `OutboxStore`, `RecalculationStore`, `RecordStore`) tragen den Rest der Signaturen, darunter
`RecordQuery` mit `from`, `after`, `descending` und Seiten; dazu die Abweisung eines Befehls eines Prozesses als
`CommandRejected` nach `SPEC-401` Nr. 3 e)
([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-12). Die Fälle `PERS-CT` dieser Ports laufen
im Gerüst von `slice-134` gegen Testdoubles. Adapter, die auf diesen Stand bauen, kommen mit `wave-003-persistenz`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `from`, `after`, `descending` und Seiten sind nicht in `slice-052` — hier; dort allein `find` mit `index?` und
  `list(tx, state?)`.
- Der Audit-Inhalt `AuditEventDraft` und die Rückgabe der Kette — `slice-055`; dieser Slice nutzt den dort festgelegten
  Stand.
- Die Leser und Schreiber der Kette (`AuditQueryPort`, `AuditVerifier`, `AuditRetention`, `AuditKeyProvider`) —
  `slice-136`.
- Umsetzung durch den PostgreSQL-Adapter, Schemaressourcen und `CommandLedger` im Kern — `wave-003-persistenz`
  (`slice-053`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `CounterStore`, `AuditChainStore` und `CommandStore` stehen mit den Typen der Spezifikation (`CounterKey`,
      `AuditHead`, `AuditRecord`, `AuditCheckpoint`, `CommandKey`, `CommandRecord`) in `blf-api`, Datensätze, die
      `SPEC-279` Nr. 2 e) dem Domain-Modell zuweist, in `blf-model`;
      `CommandRejected` trägt `reasonCode` und `event?` nach `SPEC-401` Nr. 3 e) (`CO-008` R-12).
- [ ] Die vorhandenen Persistenz-Ports tragen die Signaturen von `SPEC-441` Nr. 3 bis Nr. 6 und `SPEC-446`; die Aufrufer
      in `blf-engine`, `blf-process`, `blf-security`, den IAM-Modulen und der Referenzanwendung sind nachgezogen, `make
      durchstich` grün.
- [ ] Die Fälle `PERS-CT` und `ISO-01` bis `ISO-07` für diese Ports laufen grün gegen ein vertragskonformes Testdouble
      und rot gegen eines mit eingespielter Verletzung; darin `ISO-06` für den Kettenkopf des `AuditChainStore` und das
      Löschprotokoll des `ObjectStore`, und die Teile, die `slice-134` §3 als „nicht baubar“ führt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` (`Persistence.kt`, `Audit.kt`) | update | drei neue Ports, Rest der Signaturen |
| `blf-api` (`Process.kt`), Handler und Prozesskern | update | `CommandRejected` nach `SPEC-401` Nr. 3 e): `event` optional, Folge je Wirkung zu Gunsten bzw. Versuch |
| `blf-model` | update | Datensätze der Kette und der Aufzeichnungen, soweit Domain-Modell |
| Aufrufer in Kern, IAM-Modulen, `referenzanwendung` | update | mechanisch, eine Ursache: Signaturänderung |
| `blf-testing` | update | Doubles und Fälle dieser Ports im Gerüst von `slice-134` |

- Bekannte Begrenzung des Entwurfs aus [`slice-055`](../done/slice-055-audit-ereignis-nach-der-spezifikation.md):
  `AuditEventDraft` trägt kein Ereignis der Installation (`installationId`) und nicht die übrigen Felder von
  `SPEC-123` (§3 dort, Träger benannt).
- Die Spalte „nicht baubar“ der Tabelle in `slice-134` §3 ist die Liste der Fall-Teile, die dieser Slice zu den
  vorhandenen Fällen nachträgt; ein Fall bleibt unter seiner Kennung, bis alle seine Teile stehen.
- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht im Bericht als benannte Spec-Lücke und wird nicht erfunden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), `slice-052` und
`slice-055` ebenso (Signaturen und Audit-Ereignis, auf denen die Kette aufbaut), und kein Slice, der dieselbe Datei in
`blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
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

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Die Änderung der Signaturen bricht Aufrufer des Durchstichs; `make durchstich` fängt sie — **Ausgang:** bei Closure.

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
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
