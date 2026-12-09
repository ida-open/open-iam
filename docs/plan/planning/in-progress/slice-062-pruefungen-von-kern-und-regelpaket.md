# Slice slice-062: Prüfungen von Kern und Regelpaket

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Scope);
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md).

**Berührte Spec-Stellen:** `SPEC-042` · `SPEC-442` · `SPEC-494` · `SPEC-460` · `SPEC-461` · `SPEC-041` · `SPEC-486`

**Verantwortlich:** Codex (Zweig `slice-062`).

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Kern und Regelkatalog prüfen nach der Spezifikation: die Korrelationskennung in der Form nach
`CORRELATION_ID_TOKEN_MAX_LENGTH` (`SPEC-494`); `RuleChecker` weist allein ab, was `SPEC-460` und `SPEC-461` Nr. 1, 3
bis 5 verbieten; ein Stand, dessen Laden scheitert, erzeugt sein Ereignis (`SPEC-041` i)); der Läufer der Neuberechnung
beantwortet andere Arbeit nach `SPEC-486`. Der Slice gehört zum Umfang von `wave-004-kern`, weil `RuleChecker` erst mit
der Regelsprache der Welle Gültiges annehmen kann; die Roadmap führt ihn dort.

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-1, R-19, R-20 und R-21 auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Regelsprache über die Prüfung hinaus — übriger Umfang von `wave-004-kern`.
- Unterschriften, Freigabenachweis und Allowlist (`SPEC-041` a) bis g)) — `wave-004-kern`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Korrelationskennung wird in der Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH` geprüft (`SPEC-494`); Fall an der
      Grenze, rot unter Mutation.
- [ ] `RuleChecker` nimmt an, was `SPEC-460` und `SPEC-461` Nr. 1, 3 bis 5 zulassen, und ein Stand, dessen Laden
      scheitert, erzeugt sein Ereignis (`SPEC-041` i)); je Fall rot unter Mutation.
- [ ] `RecalculationRunner` beantwortet andere Arbeit nach `SPEC-486`; Fall je Art der Arbeit.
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
| `blf-model`, `blf-engine`, `blf-catalog`, Referenzkompositionen | update | Ein installierter Parameter legt die Kennungsform für Objekt-, Schema- und Katalogports fest. Falsch konfigurierte Grenzen scheitern vor Datenzugriff. |
| `blf-catalog`, `blf-engine` | update | Laden regulärer Stände reicht Stand und Fehler an den Transaktionseigner weiter. Objektmutation, Katalogaktivierung und Neuberechnung schreiben das Ladeereignis nach dem Rückrollen. |
| Tests | update | Gemischte UUID, Token an der Grenze, ungültige Konfiguration, Ladefehler mit unverändertem Zustand, fremde Arbeit je Art. |

Der Läufer der Neuberechnung implementiert nur `RECALCULATION`. Die Abweisung anderer Arten entspricht
`SPEC-486` Nr. 3. Der Fall prüft jede übrige Art, den unzulässigen Geltungsraum und den unbekannten Mandanten.

Die Prüfung der Regelsprache hängt an der Auswertung. Der Leser kennt derzeit `SET_CALCULATED_ATTRIBUTE` und
`DECIDE`. Für `REJECT` fehlt die synchrone Validierung der betroffenen Schreibpfade. Für `REQUEST_ACTION` fehlen
die Dekodierung, die Auswertung und die Wirkung im Ergebnis. Die Lieferpunkte bleiben bis zur Zerlegung offen.

Die Katalognutzung durch Objektmutation, Katalogaktivierung und Neuberechnung trägt den Ladefehler zum jeweiligen
Transaktionseigner. Offen sind die Ladewege von Prozessschritten und Aktivierungsaufträgen, die produktiven
Runtime-Operationen sowie der flächendeckende Einsatz der Kennungsform an weiteren Driving Ports.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` ist eröffnet und führt diesen Slice in ihrer Slice-Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Annahme nach `SPEC-460` verlangt die Auswertung einer
  Sprachform, die die Welle noch nicht baut; DoD Punkt 2 wartet dann auf deren Slice.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-486` wird für die Arbeitsarten geändert.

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
- Die Spezifikation sagt nicht, was ein Worker nach `SPEC-486` mit einem Fehler der Laufzeit (`java.lang.Error`) tut,
  der nach `SPEC-382` Nr. 1 b) den Aufrufer unverändert erreicht: weiterlaufen, Faden verlieren oder den Prozess
  beenden. Richtung, wenn der Slice den Läufer berührt: Der Prozess endet, der Betrieb startet neu (fail-closed); den
  Satz trägt dann `SPEC-486` bzw. `SPEC-531`, nicht der Code allein — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
