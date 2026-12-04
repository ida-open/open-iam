# Slice slice-167: Fälle zu drei Fehlercodes und zur commandId an den Driving Ports der Pseudonymisierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-484` · `SPEC-443` · `SPEC-348` · `SPEC-239` · `SPEC-428` · `SPEC-236`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-167

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Was `slice-138` im Teil-Vermerk benennt, trägt einen Fall: `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING` und
`PSEUDONYMIZATION_UNAVAILABLE` (`SPEC-484` Nr. 6, kein Fall in `blf-testing`), die ungültige Form der `commandId` an
`decide` und `resume` (`SPEC-443` Nr. 1; `PSEUDO-E2E-006.11` prüft allein `request`, `resume` im Double ohne Prüfung)
und die Wiederholung einer `commandId` (`SPEC-443` Nr. 4: Berechtigung bei der Wiederholung, Ergebnis aus der
Aufzeichnung bei mehreren Principals). Alle Festlegungen stehen schon in der Spezifikation.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Signaturen und Typen, die die Spezifikation nicht festlegt (G-2 bis G-6, G-9a) — `slice-165` und `slice-166`; hier
  steht jede Festlegung schon auf `main`.
- Fälle, die den Kern brauchen (Ereignisse, Scanner, Läufe über 501 Objekte, `REKEY_VAULT`) — `slice-168`; am Port ist
  dort nichts sichtbar.
- `randomBytes` und `activeKeyId` von `PseudonymKeyProvider` — `activeKeyId` hängt an G-3 (`slice-165`); `randomBytes`
  bleibt Teil-Vermerk von `slice-138`, solange die Spezifikation keinen beobachtbaren Rand nennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Code `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING` und `PSEUDONYMIZATION_UNAVAILABLE` steht ein Szenario oder
      Fall, rot gegen ein Double mit Verletzung; ist der Aufbau an keinem Port herstellbar, steht der Code mit Grund
      als Teil-Vermerk im Bericht (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`).
- [x] Je `request`, `decide` und `resume` steht ein Fall mit ungültiger Form der `commandId` (leer, 129 Zeichen, ein
      Zeichen außerhalb von `[A-Za-z0-9_.:-]`) und je Rand (1 und 128 Zeichen) einer ohne Abweisung; das Double von
      `resume` prüft die Form wie die anderen beiden.
- [x] Die Wiederholung einer `commandId` hat Fälle: dieselbe Berechtigung liefert das Ergebnis der Aufzeichnung, eine
      fehlende Berechtigung wird auch bei der Wiederholung abgewiesen, und das Ergebnis aus der Aufzeichnung bei
      mehreren Principals ist je Principal getrennt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Der Review (`54553424`) prüfte den Stand vor der Nacharbeit (`25080027`, `c17edec4`, `d2bad53b`); sie hatte
      keinen zweiten Review-Lauf, die Verifikation las und fuhr sie (§7); ein zweiter Lauf entfällt (Entscheid des
      Leads, 2026-12-04).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `blf/testing/blf-testing/src/main` | update | `ReidentificationFixture` und `PseudonymizationRunFixture` um die Mittel des Aufrufers (`setReady`, Identitätsverwaltung, Ausfall von Tresor und Provider); fünf Szenarien `PSEUDO-E2E-006.14` bis `.18` und drei `PSEUDO-E2E-009.7` bis `.9` |
| `blf/testing/blf-testing/src/main` | neu | `CommandIdForm` (gültige und ungültige Kennungen auf den Rändern der Form, von beiden Ports geteilt); `ReidentificationCodeScenarios`: die fünf Szenarien von `ReidentificationPort` in einer eigenen Datei (`ReidentificationScenarios` hat 496 Zeilen, die Klassengrenze ist 600) |
| `blf/testing/blf-testing/src/test` | update | `MemoryReidentification` und `MemoryPseudonymizationRuns`: Initialisierung, Identität, Ausfall, Form und Wiederholung nach `SPEC-443` Nr. 1 bis 5; `PseudonymDefect`, `PseudonymViolationTest`: je Zusage ein Einbau; `PseudonymContracts` (Kennungen) |
| `blf/testing/blf-testing/src/test` | neu | `CommandIdCheck`: die Form der `commandId` an einer Stelle für beide Doubles, mit den Einbauten an ihren Rändern |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | keine Änderung | die Zeile von `make contract-test` nennt die Driving Ports ohne Zahl und ohne Fehlercode; keine neue Aussage |
| `docs/plan/planning/open/slice-168-*.md` | update | Absatz zur Fixture-Pflicht um die neuen Mittel (`setReady`, Identitäten, Ausfall, `commandIdRetention`, `principal` mit Aussteller) und eine DoD-Zeile ergänzt |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gemessen vor dem Code (Spezifikation auf `main`, Bestand):** Der Bestand führt `PSEUDO-E2E-006.1` bis `.13` und
`009.1` bis `.6`. `006.11` prüft die Form an `request` (leer, 129, ein Leerzeichen) und einen Rand (128), nicht den
Rand von 1 Zeichen und nicht die Ränder der Zeichenarten; `decide` und `resume` haben keinen Fall zur Form, das Double
von `resume` prüft sie nicht. Die Wiederholung prüft das Double ohne Berechtigung; `NOT_INITIALIZED` und die zwei
anderen Codes kommen in keinem Szenario vor. Für `NOT_INITIALIZED` gilt das Muster der Fixtures von
`RecalculationJobScenarios` (`setReady`).

| Zusage | Stelle | Gebaut (Fall; der Einbau, der ihn rot färbt, steht im Katalog) |
|---|---|---|
| Vor `READY` weist jede Operation beider Ports mit `NOT_INITIALIZED` ab, als erste Prüfung: vor Mandantenkontext, Berechtigung, Form der `commandId`, Form von `limit`, Suche der Kennung | `SPEC-428` Nr. 2 a) | `006.14` je Operation von `ReidentificationPort`, `009.7` je Operation von `PseudonymizationRunPort`; je Aufrufer: berechtigt, ohne Berechtigung, ohne Mandanten; unbekannte und fremde Kennung; `commandId` leer; keine Wirkung vor `READY`, Wirkung danach |
| Freigabe (`APPROVE`) ohne zugeordnete Identität: `IDENTITY_CONTEXT_MISSING`, erst bei eingebundener Identitätsverwaltung; Zuordnung ohne die Bedingung: `ACCESS_DENIED`; nach Berechtigung, Zustand und Frist, vor der Vier-Augen-Regel; `REJECT`, `request` und `execute` tragen die Bedingung nicht | `SPEC-348` Nr. 2 und Nr. 3, `SPEC-239` Nr. 3 c), `SPEC-484` Nr. 1 | `006.15`: ohne Einbindung gelingt `APPROVE`; mit Einbindung ohne Zuordnung `IDENTITY_CONTEXT_MISSING`, Zustand unverändert; `REJECT`, `request`, `execute` gelingen; Zuordnung nicht `ACTIVE`, Austritt fällig, Dienstidentität, im Mandanten nicht geführt: je `ACCESS_DENIED`; ohne Berechtigung `ACCESS_DENIED`, im Zustand `REJECTED` und nach der Frist `REIDENTIFICATION_GRANT_INVALID`, bei Selbstfreigabe ohne Zuordnung `IDENTITY_CONTEXT_MISSING`, mit Zuordnung `REIDENTIFICATION_DENIED` |
| `execute` mit nicht verfügbarem Tresor oder Provider: `PSEUDONYMIZATION_UNAVAILABLE`, ohne Klartext, Freigabe bleibt `APPROVED`, nach Wiederherstellung gelingt dieselbe Freigabe; nicht verfügbar ist nicht `REIDENTIFICATION_NOT_POSSIBLE`; die Berechtigung geht vor (anderer Principal: `ACCESS_DENIED`); nach dem Zustand legt die Spezifikation die Stelle nicht fest (Lesart G-167-4: beide Codes zulässig) | `SPEC-236` Nr. 5, `SPEC-239` Nr. 4 a) und b), `SPEC-242` `PSEUDO-E2E-011` | `006.16` je Ursache (Tresor, Provider) |
| `commandId`: 1 bis 128 Zeichen aus `[A-Za-z0-9_.:-]`, sonst `SCHEMA_VALIDATION_FAILED` ohne Wirkung, an `request`, `decide`, `resume` | `SPEC-443` Nr. 1 | `006.17` (`request`, `decide`), `009.8` (`resume`): gültig 1 Zeichen, 128 Zeichen, jedes Zeichen an den Rändern seiner Art, alle Arten in 128; ungültig leer, 129, je ein Zeichen neben jedem Rand, Nicht-ASCII (auch Ziffern anderer Schrift), Zeilenende am Ende, an erster, mittlerer und letzter Stelle |
| Wiederholung: Ergebnis der Aufzeichnung, Berechtigung (Aktion und Leserecht) mit dem Stand der Wiederholung, Vergleich des Inhalts vor der Berechtigung, kein erneutes Prüfen des Zustands, Aufruf eines anderen Principals, Ausstellers, Mandanten oder derselbe Principal an einer anderen Operation unabhängig, ein Fehler zeichnet nichts auf, Aufbewahrung davor und lange danach (`006.18`) | `SPEC-443` Nr. 2, 4, 5 | `006.18` (`request`, `decide`), `009.9` (`resume`) |

**Benannt statt gebaut (die DoD sagt es nicht zu).** Je Punkt: ob die Spezifikation eine Lücke hat (dann Architect,
Kennung `G-167-n`) oder entscheidet und es fehlt Fixture oder Port (dann Slice in `open/`, Kennung `G-167-n`); jeder
Punkt hat einen Träger im Repo (Wellentabelle `wave-002-ports`):

- **G-167-1, echte Lücke (Architect), Träger `slice-216`:** Die Stelle der Form der `commandId` gegenüber der
  Berechtigung an `request`, `decide` und `resume`; `SPEC-443` Nr. 1 und `SPEC-484` Nr. 4 legen sie nicht fest. Kein
  Fall ordnet sie, die Fälle der Form rufen mit Berechtigung auf.
- **G-167-2, echte Lücke (Architect), Träger `slice-216`:** Die Gleichheit am Ablauf der Aufbewahrung (`SPEC-443` Nr.
  7: „Vielfaches von 24 Stunden“, „danach gilt die Kennung als neu“). `006.18` prüft davor und lange danach, nicht den
  Rand.
- **G-167-3, echte Lücke (Architect), Träger `slice-216`:** Selbst-`REJECT` durch den Anfordernden: `SPEC-484` Nr. 1
  nennt für `REJECT` Berechtigung, Zustand und Frist, `SPEC-239` Nr. 3 c) spricht von der „Freigabe“, ohne `APPROVE`
  und `REJECT` zu trennen. Das Double weist ihn ab, strenger als `SPEC-484` Nr. 1; kein Fall prüft es, und das Double
  bleibt, bis der Architect entschieden hat.
- **G-167-4, Lesart (Architect), Träger `slice-216`:** Die Stelle von `PSEUDONYMIZATION_UNAVAILABLE` nach dem Zustand
  bei `execute` (`SPEC-239` Nr. 4 b) nennt sie nicht): `006.16` nimmt für ein benutztes oder nicht freigegebenes Grant
  beide Codes hin; die Reihenfolge Berechtigung vor Ausfall prüft der Fall (andere Principals: `ACCESS_DENIED`).
- **G-167-5, Spezifikation entscheidet, Fixture fehlt (Planner), Träger `slice-217`:** dieselbe Person der Freigabe
  bei eingebundener Identitätsverwaltung (`SPEC-348` Nr. 5, `REIDENTIFICATION_DENIED` für zwei Principals einer
  Person) und `IDENTITY_CONTEXT_MISMATCH` (`SPEC-346` Nr. 3 b)): die Fixture ordnet einem Principal eine Zuordnung zu,
  keine Person.
- **G-167-6, Spezifikation entscheidet, Fixture fehlt (Planner), Träger `slice-219`:** Wiederholung bei gesperrtem
  Mandanten (`SPEC-443` Nr. 4, erster Schritt) an beiden Ports, bei einem nicht mehr vorhandenen Objekt (Nr. 4, Frage
  auf Typebene; die Fixture löscht kein Objekt) und die Aufbewahrung am Laufport (die Fixture des Laufports hat keine
  Uhr; an `ReidentificationPort` ist sie gebaut).
- **G-167-7, Spezifikation entscheidet, Aufbau nicht herstellbar, Träger `slice-218`:** `PSEUDONYMIZATION_UNAVAILABLE`
  ohne Rückführung (kein aktiver Schlüssel, Siegelungsgrenze, ein bekannter Schlüssel fehlt im Bestand; `SPEC-236` Nr.
  5, `SPEC-246`): kein Aufruf dieser Ports bildet Formen oder siegelt; Teil-Vermerk
  (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`), die Fälle von `PSEUDO-E2E-011` am `ObjectCommandPort`.
- `resume` mit nicht verfügbarem Tresor: der Lauf selbst läuft im Worker des Kerns (`slice-168`).
- Ereignisse und Audit (`REIDENTIFICATION`, `IDENTITY_CONTEXT_REJECTED`, `REJECTED`): am Port nicht sichtbar,
  `slice-168`.
- Einbauten einzelner Randzeichen der Form: gebaut sind Länge, `_`, `A`, `Z`, `z`, `:`, der Bereich, Unicode, das
  Zeilenende und das erste Zeichen; für `a`, Ziffern, Punkt und Bindestrich fehlt der Einbau, weil jeder
  Bestandsfall mit `cmd-1`, `rep.id` oder `same.id` ihn mitfärbte
  (Kopplung); der Fall `006.17` bzw. `009.8` führt die Zeichen.
- `PseudonymDefect` hat 597 Zeilen, die Klassengrenze ist 600: Der Schnitt der Datei steht vor den
  Verletzungen von `slice-168` an.

**Gelesen wurden (nicht geändert):** `SPEC-236` Nr. 5, `SPEC-239` Nr. 3 und 4, `SPEC-242` (`PSEUDO-E2E-006`, `-011`),
`SPEC-246`, `SPEC-300` Nr. 3, `SPEC-346` Nr. 3, `SPEC-348` Nr. 2, 3 und 8, `SPEC-428` Nr. 2, `SPEC-443` Nr. 1 bis 7,
`SPEC-444`, `SPEC-484`. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-138` liegt in `done/` (Doubles, Szenarien und Katalog, die dieser Slice
ändert), und kein Slice, der dieselben Dateien in `blf-testing` ändert, liegt in `in-progress/`. Eine Festlegung der
Spezifikation ist nicht nötig.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die drei Wiederholungs-Fälle verlangen einen Aufbau, der das
  Double umschreibt; sie wandern in einen eigenen Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der Fehlercodes oder der Idempotenz ändert sich vor
  dem Start.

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

- Ein Code ist an keinem Port herstellbar (die Spezifikation verlangt einen Zustand, den kein Aufruf erreicht) —
  **Ausgang:** eingetreten für `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung (kein aktiver Schlüssel,
  Siegelungsgrenze, Schlüssel fehlt im Bestand); der Teil-Vermerk steht in `006.16`, Träger `slice-218` (`G-167-7`).
  `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING` und `PSEUDONYMIZATION_UNAVAILABLE` bei Ausfall von Tresor und Provider
  sind herstellbar und haben Fälle.
- Der Slice wächst an der Aufwandsgrenze von drei Liefer-Punkten (`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte`)
  — **Ausgang:** entfallen; die drei Liefer-Punkte der DoD sind geliefert, weder Review noch Verifikation fanden den
  Slice zu groß, und die Rückführung nach `next` trat nicht ein. Kein Register-Eintrag.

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext. Der Review fand kein HIGH, drei
  MEDIUM (F-1 bis F-3), drei LOW und drei INFO, die Verifikation kein HIGH, ein MEDIUM (F-1: Träger fehlen im Repo),
  drei LOW und drei INFO; ihre drei Gegenproben (G1 bis G3: Form vor Berechtigung, Ausfall vor Zustand, Gleichheit am
  Ablauf der Aufbewahrung) und die sechs Mutationen färbten den erwarteten Fall rot, die spezifikationskonformen
  Umsetzungen blieben grün. Die Verifikation rechnete die Erwartungsmengen der Verletzungen am Quelltext der Doubles
  aus der Wirkung nach, nicht aus dem Lauf. Beleg: `make gates` Exit 0 auf `89384802` (Merge mit `origin/main` auf
  `b2988b66`, Stand von `main` zur Zeit des Laufs; `contract-test`: 432 Fälle `PASS`, 0 `FAIL`; Stempel von dem Lauf,
  Commit danach); `make docs-check-host` grün; `make durchstich`, `make durchstich-keycloak` und `make
  durchstich-ganzer-weg` Exit 0 auf demselben Stand, weil mit `origin/main` Code und `tools/repo/` hereinkamen
  (`slice-192`, `slice-194`, `slice-203`); die Closure ändert danach allein Markdown unter `docs/`. Der Beleg gilt für
  den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Das Orakel von `006.16` war enger als die Spezifikation (F-1): es verlangte bei
  Ausfall für ein benutztes oder nicht freigegebenes Grant nie `PSEUDONYMIZATION_UNAVAILABLE`, obwohl `SPEC-239` Nr. 4
  b) die Stelle nicht festlegt; behoben, die Lesart steht als `G-167-4`. Die vier Achsen von `SPEC-443` Nr. 2
  (Mandant, Aufrufer, Operation, Kennung) hatten drei Fälle (F-2), den Inhaltsvergleich vor der Berechtigung prüfte
  kein Fall an `decide` (F-4). Die benannten Reste standen als „Vorschlag im Bericht“ statt als Slice (F-3,
  Verifikation F-1); sie haben jetzt Kennungen `G-167-1` bis `G-167-7` und Slices (siehe Folge-Slices). Die
  Erwartungsmengen von `REID_IDENTITY_CHECKED_UNBOUND` und der Einbauten der Form wuchsen von Hand mit den Szenarien.
  **Nacharbeit ohne zweiten Review-Lauf (Verifikation F-2):** Der Planner verzichtet auf einen Lauf `-r2` (Entscheid
  des Leads, 2026-12-04) — die Verifikation las die Nacharbeit am Quelltext und fuhr sie mit Gegenproben und
  Mutationen ohne Mangel; eine Lücke, die ein zweiter Lauf fände, ist damit nicht ausgeschlossen. Berichte:
  [Review](../../../reviews/2026-12-04-slice-167-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-167-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Ein Orakel setzt nur,
  was die Spezifikation wörtlich festlegt; wo sie die Stelle offen lässt (hier der Ausfall gegenüber dem Zustand bei
  `execute`), nimmt der Fall alle zulässigen Lesarten hin und der Plan benennt die Lesart mit Kennung und Träger (F-1,
  `006.16`). Eine Zusage mit mehreren Achsen (`SPEC-443` Nr. 2: vier) bekommt je Achse einen Fall und eine Verletzung,
  die sie aus dem Schlüssel nimmt (F-2). Ein Rest, den der Plan „im Bericht“ vorschlägt, hat bei Closure einen Slice
  in `open/` mit Kennung — der Bericht ist kein Artefakt im Repo (F-3). Benannte Spec-Lücken: Stelle der Form der
  `commandId`, Gleichheit am Ablauf der Aufbewahrung, Selbst-`REJECT`, Ausfall bei `execute` — Träger `slice-216`. Es
  wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-167.md` in
  `BEO-ALL/pflichtfall-widerspricht-der-zusage` (F-1), `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-4),
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-3; Verifikation F-1), `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf`
  (Verifikation F-2), `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (F-8), `BEO-ALL/randwert-ohne-fall`
  (Aufbewahrung, F-7) und `BEO-ALL/dod-wortlaut-hinter-dem-ziel` (F-5; Verifikation F-4). Nicht angefallen:
  `BEO-ALL/dod-sagt-ungebautes-zu` (die Verifikation fand keine DoD-Zeile, die Benanntes zusagt),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-6 betraf den Plan, nicht einen Kommentar im Code),
  `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (siehe §6).
- **Folge-Slices:** Angelegt in `open/`, alle in `wave-002-ports` und vor `slice-147`:
  [`slice-216`](../open/slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md)
  (`G-167-1` bis `G-167-4`: Architect-Entscheid, danach Fälle),
  [`slice-217`](../in-progress/slice-217-person-je-zuordnung-in-der-fixture-der-rueckfuehrung-dieselbe-person-und-identity-context-mismatch.md)
  (`G-167-5`: Person je Zuordnung),
  [`slice-218`](../in-progress/slice-218-pseudonymization-unavailable-ohne-rueckfuehrung-am-objectcommandport.md)
  (`G-167-7`:
  `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung) und
  [`slice-219`](../open/slice-219-wiederholung-einer-command-id-bei-gesperrtem-mandanten-geloeschtem-objekt-und-aufbewahrung-am-laufport.md)
  (`G-167-6`: Mandantenzustand, Uhr, Löschen). `slice-176` trägt die Lücken nicht (Sortierfolge und `EXPIRED`),
  `slice-168` nur die Umsetzung der Fixture-Mittel im Kern; seine Fixture-Pflicht nennt Person, Mandantenzustand, Uhr
  und Löschen. Die Selbst-`REJECT`-Frage steht allein in `slice-216`, nicht zusätzlich in `slice-217`.
- **Risiken aus §6:** je ein Ausgang, siehe dort (eingetreten mit Träger `slice-218` · entfallen).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert);
`BEO-ALL/randwert-ohne-fall` (verkörpert): die Ränder der Form haben je einen Fall;
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (verkörpert); `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte`
(offen): drei Liefer-Punkte, gezählt in §2.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
