# Slice slice-453: Zeitzonen und Principals ohne UTF-8-Form der Identitätssicht entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode wie die übrigen Träger der Welle (etwa
[slice-452](../open/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md)).

**Bezug:** [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-339` Nr. 2 (die zwei Sätze zur unbekannten Zeitzone) · `SPEC-346` Nr. 3 g) und
`SPEC-340` Nr. 3 (Ausgang von `isDormant`, `samePerson`, `belongsTo`, `identitiesOfActors` mit einem Principal ohne
UTF-8-Form).

**Verantwortlich:** Claude · Zweig `slice-453`

**Autor:** Claude (Planner, Closure von
[slice-413](../done/wave-011-testabdeckung/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md);
Review F-1, F-2 und F-5,
Verifikation „Folgepunkte beim Planner“). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für zwei Stellen der Identitätssicht, die slice-413 aufgedeckt hat, steht danach eine Entscheidung des
Architects. Kein offener Slice trägt sie:
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
führt
`RecordAssignmentRevision`, Teilnehmer und Wächter (G1 bis G13), nicht die Ruhenssicht oder den Personenvergleich
eines Principals ohne UTF-8-Form und nicht die Sätze von `SPEC-339` Nr. 2.

1. **Zwei Sätze „unbekannte Zeitzone“ in `SPEC-339` Nr. 2 (Review F-5).** Der Satz zur fehlenden oder unbekannten Zone
   des Mandanten (die Auflösung endet mit `PERSISTENCE_UNAVAILABLE`) steht vor dem Satz „Eine unbekannte Zeitzone ist
   `LIFECYCLE_CONFIGURATION_INVALID`, die erfasste bleibt“. Beide nennen „unbekannte Zeitzone“ mit verschiedenen
   Codes; der Gegenstand (Zeile des Mandanten bei der Auflösung, Zone der Konfiguration bei der Initialisierung)
   trennt sie, nennt es aber nicht. Der Architect legt die Fassung der beiden Sätze fest (Gegenstand je Satz nennen
   oder Reihenfolge ändern); der Code ändert sich dafür nicht.
2. **Ausgang ohne UTF-8-Form (Review F-1, F-2).** `PrincipalRecords.find` weist einen Principal, dessen `issuer` oder
   `principalId` keine UTF-8-Form hat, mit `ACCESS_DENIED` ab; `SPEC-346` Nr. 3 g) nennt allein die Auflösung. Das
   Ist trifft auch `samePerson`, `belongsTo` und `identitiesOfActors` (vorher `IllegalArgumentException` im Paar) und
   `RecordDormancy.isDormant` (über `PrincipalKeys.key`, `mac` wird nicht gefragt); ohne Ruheeintrag der Stellung
   liefert `isDormant` für denselben Principal `false`, nicht `ACCESS_DENIED`. Der Fall `ohne Festlegung ist der
   Ausgang …` in `IdentityViewGapsTest` trägt deshalb keinen Tag.
   - Lesart A: Der Satz in `SPEC-346` Nr. 3 g) gilt für jede Operation der Identitätssicht, die aus einem Principal
     oder Akteur ein Paar oder einen Schlüssel bildet (Auflösung, `isDormant`, Personenvergleich); der Fall bekommt den
     Tag, und ein Fall belegt, ob `isDormant` ohne Ruheeintrag `ACCESS_DENIED` oder `false` liefert.
   - Lesart B: Der Ausgang bleibt der Auflösung vorbehalten; die übrigen Operationen enden anders (etwa
     `IllegalArgumentException` als Vorbedingung), und der Code ändert sich dafür.
   - Beide Lesarten sind Fragen an den Architect; dieser Plan entscheidet keine.

**Hinweis, kein Liefer-Punkt:** Die überlebenden Mutationen `source_id` und `columns` in `RecordSourceAttributes.led`
sind durch Daten nicht erreichbar (beide Spalten `NOT NULL` im Schema); neu zu entscheiden ist es nur, wenn das Schema
die Pflicht aufgibt. Kein Fall, kein Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — Sache des Architects.
- Keine Änderung an E1 bis E8 aus slice-413 — sie sind entschieden und belegt; dieser Slice schärft allein zwei Stellen.
- Keine Änderung des Lastenhefts — keine Lesart steht dort; ein Widerspruch wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung: Der Architect legt je Nummer 1 und 2 eine Fassung fest; die Festlegung steht in
      `spec/specification.md` (`SPEC-339` Nr. 2, `SPEC-346` Nr. 3 g), gegebenenfalls `SPEC-340` Nr. 3) mit Zeile in
      der Historie, ohne ADR und Slice im Text.
- [ ] Angleichung: Der Fall zu Nr. 2 in `IdentityViewGapsTest` trägt `@spec` der gewählten Stelle (bei Lesart B
      zusätzlich eine Änderung am Hauptcode von `open-iam-identity`); je Operation (`isDormant` mit und ohne
      Ruheeintrag, `samePerson`, `belongsTo`, `identitiesOfActors`) belegt ein Fall den Ausgang; jede Mutation
      „Prüfung entfällt“ wird in einem eigenen Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-339` Nr. 2, `SPEC-346` Nr. 3 g), Historie) | update | Fassung der zwei Sätze zur Zeitzone; je Lesart der Geltungsbereich des Ausgangs ohne UTF-8-Form |
| `iam/application/open-iam-identity/src/main/` (`PrincipalRecords`, `RecordDormancy`) | update (bedingt) | nur wo die Entscheidung das Ist ändert (Lesart B) |
| `iam/application/open-iam-identity/src/test/` (`IdentityViewGapsTest`) | update | Tag des Falls `ohne Festlegung ist der Ausgang …`; Fälle je Operation, `isDormant` mit und ohne Ruheeintrag |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: der Architect entscheidet; der Plan wird um die Lesart fortgeschrieben (Fälle und Mutationen je
  Operation).
- Nr. 1 ändert allein die Spezifikation; der Fall zu E2 aus slice-413 (`IdentityViewGapsTest`) bleibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat je Nr. 1 und 2 eine Fassung festgelegt (Plan §3), und slice-413
ist auf `main` gemergt; kein Slice in `in-progress/` ändert `open-iam-identity` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Entscheidung zu Nr. 2 zieht weitere Operationen mit Principal oder Akteur nach
  sich, die den Ausgang bisher nicht tragen; dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Eine Lesart verlangt eine Änderung des Lastenhefts (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fassungen des Architects stehen in der Spezifikation, Fall und gegebenenfalls Hauptcode entsprechen ihnen,
`make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Lesart B ändert den Code von `open-iam-identity`; dann ändern sich die Stempel der Einheit und jeder Einheit, die
  sie im Klassenpfad nennt, und die Fälle von slice-413 zu E4 prüft der Slice gegen die neue Ordnung.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, `open-iam-identity` (bedingt Hauptcode), Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/spec-luecke-ohne-traeger` — die Klasse dieses Slice (Träger der Lücke aus slice-413);
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — der Fall zu Nr. 2 trägt bis zur Entscheidung keinen
Tag.

Alle berührten Sub-Areas GF.
