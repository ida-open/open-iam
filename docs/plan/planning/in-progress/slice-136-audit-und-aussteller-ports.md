# Slice slice-136: Ports des Audits und der Aussteller: Lesen, Prüfen, Aufbewahren, Schlüsselbestand

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) (Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-481` · `SPEC-482` · `SPEC-458` · `SPEC-300` · `SPEC-480` · `SPEC-222` · `SPEC-279` ·
`SPEC-428`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-136

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ports rund um die Audit-Kette stehen nach der Spezifikation in `blf-api`: `AuditQueryPort` (`SPEC-481`),
`AuditVerifier` und `AuditRetention` samt Vertrag `AuditRecovery` (`SPEC-482`), `AuditKeyProvider` (`SPEC-458`),
`IssuerRejectionPort` (`SPEC-300` Nr. 2) und `IssuerKeyRecordPort` (`SPEC-480` Nr. 6 f)). Die Fälle `AKP-CT` (`SPEC-458`
Nr. 5) laufen gegen Testdoubles; für die Driving Ports stehen die Contract-Szenarien, die ihr Abschnitt nennt.

Dazu trägt `InitializationReport` das Feld `auditVerification` vom Typ `ChainVerification` (`SPEC-482` Nr. 4,
`SPEC-428` Nr. 2): `slice-140` hat den Bericht von `FrameworkLifecycle` ohne dieses Feld gebaut, weil der Typ zu diesem
Slice gehört (dort Lücke G-2); hier entsteht der Typ, und der Bericht nimmt das Feld auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `AuditChainStore` und die Persistenz-Ports — `slice-135`; diese Ports lesen und prüfen auf ihm.
- Umsetzung in `blf-security` und die Prüfoperation — `wave-004-kern`; hier allein Deklaration, Fälle, Doubles.
- Der OIDC-Adapter, der `IssuerRejectionPort` ruft — `wave-006-adapter`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die sechs Ports stehen mit den Typen ihrer Signaturen (`SPEC-279` Nr. 2 e)); Name, Operation und Fehlercodes
      entsprechen den genannten `SPEC-*`; `InitializationReport.auditVerification` führt `ChainVerification`.
- [ ] `AKP-CT` (`SPEC-458` Nr. 5) und die Isolationsfälle laufen im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble, rot gegen eines mit Verletzung.
- [ ] Zu jedem Driving Port dieses Slice stehen die Contract-Szenarien, die sein Abschnitt nennt; wo er keine nennt,
      steht die Spec-Lücke im Bericht.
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
| `blf-api` | update | Ports und Typen aus `SPEC-481`, `SPEC-482`, `SPEC-458`, `SPEC-300`, `SPEC-480` |
| `blf-api` (`Lifecycle.kt`) | update | Feld `auditVerification` von `InitializationReport` (`SPEC-428` Nr. 2), Aufrufer des Berichts |
| `blf-model` | update | Datensätze, soweit Domain-Modell |
| `blf-testing` | update | `AKP-CT`, Szenarien der Driving Ports, Doubles |

- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht im Bericht als benannte Spec-Lücke und wird nicht erfunden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`) und `slice-135`
ebenso (`AuditChainStore`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert. Oder [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) wird
  anders angenommen und ändert `IssuerKeyRecordPort`.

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
- [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) steht auf
  `Proposed`; eine abweichende Annahme ändert den Port (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:**
  bei Closure.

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
`BEO-ALL/abweichung-gedeckt-von-proposed-adr` (10×, verkörpert) für die `Proposed`-ADR.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
