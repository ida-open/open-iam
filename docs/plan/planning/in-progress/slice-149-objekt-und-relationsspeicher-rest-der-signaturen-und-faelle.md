# Slice slice-149: Objekt- und Relationsspeicher: Rest der Signaturen, Löschprotokoll und die Fälle `ISO-04`, `ISO-05`,
`ISO-06`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-440` · `SPEC-441` · `SPEC-279` · `SPEC-078`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-149`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ObjectStore` und `RelationStore` tragen den Rest ihrer Signaturen nach `SPEC-440` und `SPEC-441` Nr. 4 in
`blf-api`, und die Fälle, die ihn verlangen, laufen im Gerüst von `slice-134` gegen Testdoubles: für den `ObjectStore`
`typeOf`, `delete`, `versions`, `page`, `pageByValue`, `removeForms`, `equalityForms`, das Löschprotokoll und
`eraseTenant`; für den `RelationStore` `find`, `between`, `byTarget` mit `after` und `eraseTenant`. Dazu der
Geltungsraum-Fall `PERS-CT-18` (`SPEC-441` Nr. 9) für beide Ports. Der Slice ist Rest von
[`slice-135`](../done/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md), das als Teilstück schließt
(Liste „benannt statt gebaut“ dort in §3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `OutboxStore` und `RecalculationStore` — `slice-150`; andere Familie, eigene Doubles, eigene Fälle.
- `RecordStore`, `RecordViolation` und die übrigen Felder von `Tenant` — `slice-151`.
- Der Wert `uuid` und die weiteren Typen von `Value` (`TypedValue`) — `slice-059`; `Objects.kt` gehört dort zu einem
  parallelen Lauf.
- Umsetzung durch den PostgreSQL-Adapter, Schemaressourcen und das Anwenden des Löschprotokolls beim Start —
  `wave-003-persistenz`; hier allein Deklaration, Doubles und Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `ObjectStore` und `RelationStore` tragen die Operationen und Typen der genannten Liste (darunter der Eintrag des
  Löschprotokolls und die Seitenform nach `SPEC-440`); die Aufrufer in `blf-engine`, `blf-process`, `blf-security`, den
  IAM-Modulen und der Referenzanwendung sind nachgezogen, `make durchstich` grün.
- [ ] Die Fälle `PERS-CT-04`, `ISO-02` (Objekte), `ISO-04` (Objekte, `UNIQUENESS_VIOLATED`), `ISO-05`, `ISO-06`
  (Löschprotokoll) und `PERS-CT-18` (Geltungsraum, `ScopeViolation`) laufen grün gegen ein vertragskonformes Testdouble
  und rot gegen eines mit eingespielter Verletzung (je Fall eine), dazu die Teile, die `slice-134` §3 für `ObjectStore`
  und `RelationStore` als „nicht baubar“ führt (`delete`, `OBJECT_REFERENCED`, `RELATION_INVALID`, `after` von
  `byTarget`).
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
| `blf-api` (`Persistence.kt`) | update | Rest von `ObjectStore` und `RelationStore`, Typen ihrer Signaturen (Seite, Löschprotokoll-Eintrag, Gleichheitsform) |
| Aufrufer und Implementierer in `blf-engine`, `blf-process`, `blf-security`, `open-iam-*`, Referenzanwendung, `blf-persistence-postgresql` | update | mechanisch, eine Ursache: neue Operationen der beiden Ports |
| `blf/testing/blf-testing/src/main` | update | Fälle `PERS-CT-04`, `ISO-02`, `ISO-04`, `ISO-05`, `ISO-06`, `PERS-CT-18` für `object-store` und `relation-store`, Katalog der Verletzungen |
| `blf/testing/blf-testing/src/test` | update | Doubles `MemoryPersistence` (Objekte, Relationen), Beobachter des Geltungsraums für die neuen Operationen |
| `harness/README.md` | update | nur, falls sich die Zeile von `make contract-test` ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

- Lesung vor dem Code: `SPEC-440` und `SPEC-441` Nr. 4 gegen die Deklaration; was die Spezifikation nicht führt (etwa
  die Gleichheit der Grenze von `page` oder die Ordnung des Löschprotokolls), steht im Bericht als benannte Spec-Lücke
  und wird nicht erfunden.
- Die Fälle halten ihr Gerüst aus `slice-134`; die Beobachter des Geltungsraums aus `slice-135` sind die Orakel für
  `ISO-01` bis `ISO-03` der neuen Operationen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` und `slice-135` liegen in `done/` (Gerüst von `make contract-test`; die
Ports `CounterStore`, `AuditChainStore`, `CommandStore`, `TenantRegistry.update` und die Beobachter des Geltungsraums
stehen), und kein Slice, der dieselbe Datei in `blf-api` (`Persistence.kt`) oder dieselben Doubles in `blf-testing`
ändert, liegt in `in-progress/` — auch nicht einer der Geschwister-Slices `slice-150` und `slice-151`; sie laufen
nacheinander, nicht nebeneinander.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `ObjectStore` und `RelationStore` teilen sich dann in zwei
  Slices (je Port).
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

- Der Slice wächst an der Aufwandsgrenze: Aufrufer in rund zwanzig Implementierern; erreicht
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie eine Lücke und braucht einen eigenen Slice —
  **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa (Löschprotokoll, Seitenform); sie wird
  als Spec-Lücke benannt, nicht erfunden — **Ausgang:** bei Closure.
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
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/dod-sagt-ungebautes-zu` (20×,
verkörpert): Die DoD sagt nur zu, was §3 nicht als „benannt statt gebaut“ führt;
`BEO-ALL/abschliessende-liste-unvollstaendig` (3×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr.
1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
