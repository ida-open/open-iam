# Slice slice-065: Keycloak-Ziel führt alle Arten der Zuordnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-452` · `SPEC-138` · `SPEC-137` · `SPEC-220`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-065`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Keycloak-Ziel führt die drei Arten der Zuordnung nach `SPEC-452` Nr. 3 — `REALM_ROLE`, `CLIENT_ROLE`
(Rollenname; Client) und `GROUP` (Pfad) — beim Lesen, in der Differenz, beim Zuordnen und beim Entzug. Heute rechnet der
Connector allein `REALM_ROLE`; eine Zuordnung oder ein Entzug jeder anderen Art ergibt keine Differenz, und der Auftrag
endet `VERIFIED`, ohne dass das Ziel geändert ist: Ein Recht bleibt in Keycloak, obwohl der Entzug als verifiziert gilt.
Sicherheitsrelevant, deshalb früh in der Reihenfolge (Drift-Log der Roadmap).

Löst R-25 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf. Befund: Review der Closure
von `wave-010-durchstich` F-1 a); `slice-041` §3 Nr. 7. Dazu N-M-1 der Nachschau zu `slice-031`: `SPEC-137` Nr. 11 c)
lässt einen Auftrag mit zwei Teilen den `reasonCode` des anderen Teils tragen, wenn der Entzug nicht dauerhaft
abgewiesen ist; ein ausstehender Entzug ist dann am Code nicht erkennbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Attribute der Abbildung, Löschen, Selbsttest und Seiten der Suche (`SPEC-220` Nr. 5 übrige, Nr. 9, `SPEC-140`) —
  `wave-006-adapter`, deren Zeile die Connectoren führt; sie ändern kein Recht.
- Vergleich nach den Regeln des Ziels in der Rechtegrenze (`SPEC-452` Nr. 2 e)) — `slice-051` (R-9).
- Die Standard-Rolle `default-roles-<realm>` — `slice-048`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Lesen und Differenz führen `CLIENT_ROLE` und `GROUP` nach `SPEC-452` Nr. 3 wie `REALM_ROLE`; die Art wird
      verglichen, nicht allein der Name. Fall je Art für Zuordnung und Entzug, rot unter Mutation.
- [ ] Zuordnung und Entzug je Art werden geschrieben und zurückgelesen; `VERIFIED` erst, wenn das Zurücklesen den
      Sollzustand zeigt (`SPEC-138` Nr. 7). Fall: Entzug einer `CLIENT_ROLE`, deren Recht danach im Ziel fehlt.
- [ ] Eine Art, die das Ziel nicht kennt, endet nie `VERIFIED`; die Rechtegrenze in `OrderProcessor` vergleicht die Art
      (`SPEC-137` Nr. 8); `SPEC-137` Nr. 11 c) legt fest, welchen `reasonCode` ein Auftrag mit zwei Teilen
      trägt, solange ein Entzug aussteht (N-M-1), und sagt, was bei vorübergehendem oder unbekanntem Ausgang des
      Deaktivierens (5xx, Zeitüberschreitung) mit dem Entzug geschieht — der Connector hört dann auf, der Entzug geht
      erst beim nächsten Versuch raus (Spec-Lücke aus der Closure von `slice-054`); `make durchstich-keycloak` mit einer
      Client-Rolle und einer Gruppe grün.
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
| `open-iam-connector-keycloak` (`KeycloakTarget`) | update | Lesen, Differenz, Zuordnung und Entzug je Art |
| `open-iam-provisioning` (`OrderProcessor`) | update | Rechtegrenze vergleicht die Art |
| Realm der Testinstanz, Durchstich-Tests | update | Client und Gruppe, Fälle je Art |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-054` liegt in `done/`; beide ändern `KeycloakTarget.kt` und
`OrderProcessor.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Gruppen brauchen eine eigene Suche nach Pfad mit Seiten; die Gruppe geht in einen
  eigenen Slice, `CLIENT_ROLE` bleibt.
- `in-progress` → `open` (blockiert): Die Testinstanz erlaubt der technischen Identität das Lesen der Clients nicht,
  ohne `slice-058` vorzuziehen.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/verhalten-erst-im-ganzen-weg` (1×) — der Fall gegen die
Testinstanz läuft im Durchstich-Target, nicht allein am Double.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
