# Slice slice-216: Lücken von Rückführung und Läufen: Architect-Entscheid, danach Fälle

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
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-443` · `SPEC-484` · `SPEC-239` · `SPEC-236` · `SPEC-346` Nr. 3 · `SPEC-348` Nr. 4, 5

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-167`, §3 „Benannt statt gebaut“ (G-167-1 bis G-167-4), Review- und Verifikationsbericht von
**Herkunft:** `slice-167` (F-1: Träger fehlen im Repo).

**Ziel:** Die vier Lücken, die `slice-167` benennt statt gebaut hat (Punkte 1 bis 4), und die vier Punkte aus
`slice-217` (Punkte 5 bis 8) stehen fest — die Lücken in der Spezifikation, die Fälle an `ReidentificationPort`
und `PseudonymizationRunPort` in `blf-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der
Architect entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)); wo es schweigt,
schärft die Spezifikation und kennzeichnet die Lesart. Die Lücken:

1. `G-167-1` Die Stelle der Form der `commandId` gegenüber der Berechtigung an `request`, `decide` und `resume`:
   `SPEC-443` Nr. 1 und `SPEC-484` Nr. 4 legen sie nicht fest. Die Fälle von `slice-167` rufen mit Berechtigung auf
   und ordnen sie nicht.
2. `G-167-2` Die Gleichheit am Ablauf der Aufbewahrung (`SPEC-443` Nr. 7: „Vielfaches von 24 Stunden“, „danach gilt
   die Kennung als neu“): ob die Kennung am Rand selbst noch gilt. `PSEUDO-E2E-006.18` prüft davor und lange danach,
   `PSEUDO-E2E-009.11` (`resume`, aus `slice-219`) einen Tag davor und einen Tag danach, nicht den Rand; der Fall
   am Rand folgt dem Entscheid in beiden.
3. `G-167-3` Selbst-`REJECT` durch den Anfordernden: `SPEC-484` Nr. 1 nennt für `REJECT` Berechtigung, Zustand und
   Frist; `SPEC-239` Nr. 3 c) spricht von der „Freigabe“, ohne `APPROVE` und `REJECT` zu trennen. Das Double weist ihn
   ab, strenger als `SPEC-484` Nr. 1; kein Fall prüft es.
4. `G-167-4` Die Stelle von `PSEUDONYMIZATION_UNAVAILABLE` gegenüber dem Zustand der Freigabe bei `execute`:
   `SPEC-239` Nr. 4 b) nennt sie nicht, `PSEUDO-E2E-006.16` nimmt für ein benutztes oder nicht freigegebenes Grant
   `PSEUDONYMIZATION_UNAVAILABLE` und `REIDENTIFICATION_GRANT_INVALID` hin. Frage an den Architect: Ausfall vor oder
   nach dem Zustand.

Dazu vier Punkte aus `slice-217`, ohne eigenen Slice; 5 und 6 mit Vorschlagstext, 7 und 8 sind Fälle, keine Lücken:

5. `G-217-1` Die Rangfolge von `SPEC-346` Nr. 3 b) gegen c) und d): nennt der Sicherheitskontext eine fremde Identität
   und trägt die Zeile eine nicht geführte oder nicht aktive, folgt `IDENTITY_CONTEXT_MISMATCH` nur aus der Listenfolge,
   die Spezifikation sagt es nicht ausdrücklich (Lesart, Frage an den Architect). Vorschlagstext für `SPEC-346` Nr. 3:
   „Die Schritte a) bis d) gelten in dieser Reihenfolge; ein Kontext, der eine fremde Identität nennt, endet nach b)
   mit `IDENTITY_CONTEXT_MISMATCH`, auch wenn die Identität der Zeile nach c) oder d) abzuweisen wäre.“ Der Fall steht
   in `PSEUDO-E2E-006.20` als Teil-Vermerk (`slice-217`) und folgt dem Entscheid.
6. Zu `G-167-3`: das Double von `PSEUDO-E2E-006.19` (`slice-217`) wendet den Vergleich der Personen
   (`SPEC-348` Nr. 5) wie den der Principals auf `APPROVE` und `REJECT` an. Vorschlag: Entscheidet der Architect
   `REJECT` für den Anfordernden frei, fällt der Vergleich der Personen im Double auf `APPROVE`; entscheidet er ihn
   abgewiesen, bekommt `REJECT` durch dieselbe Person einen Fall und eine Verletzung.
7. `G-217-3` Stand des Handelnden ohne eingebundene Identitätsverwaltung (`SPEC-239` Nr. 3 c) letzter Satz,
   `SPEC-348` Nr. 4): `requestedBy` und `approvedBy` tragen dort nur Aussteller und `principalId`. Das Double hält
   es, kein Fall und keine Verletzung prüft es (eine Mutation, die den Stand auch ohne Einbindung mit Identität und
   Person füllt, bleibt grün). Die Spezifikation ist eindeutig, es fehlt der Fall: ein Szenario ohne
   `bindIdentityManagement`, das nach `request` und `decide` den Stand liest, und eine Verletzung dazu; die
   Fixture-Mittel liegen vor. Der Teil-Vermerk von `PSEUDO-E2E-006.19` nennt es noch nicht; er zieht beim Fall nach.
8. `G-217-4` Genannte Identität im Verwaltungskontext (ohne `tenantId`): `SPEC-346` Nr. 3 e) nennt dort
   `IDENTITY_CONTEXT_MISMATCH`; das Double nimmt sie an und ist damit lockerer als die Spezifikation. Kein Orakel
   verlangt etwas Engeres, aber auch kein Fall und kein Vermerk. Fall und Verletzung, soweit sich ein Kontext ohne
   `tenantId` am Port herstellen lässt; sonst ein Teil-Vermerk von `PSEUDO-E2E-006.20`.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-176` trägt `G-166-1` (Sortierfolge) und `G-166-2`
(Übergang nach `EXPIRED`), keinen der Punkte 1 bis 8; `slice-169` nennt sie nicht, `slice-168` allein `G-217-2`
(Aufbau ohne Identitätsverwaltung, kein Punkt hier); die Selbst-`REJECT`-Frage trägt allein dieser Slice.
`slice-176` und dieser Slice ändern dieselben Szenarien von
`ReidentificationPort` und laufen nacheinander.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung.
- Die Fälle, die `slice-167` schon baut (Fehlercodes, Form und Wiederholung der `commandId`) — sie liegen dort; dieser
  Slice trägt nur, was mangels Festlegung fehlt.
- Ereignisse und Audit der Rückführung — am Port nicht sichtbar, `slice-168`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Lücken 1 bis 4 stehen in der Spezifikation fest (Entscheid des Architect, Lastenheft zuerst, mit
      Lesart-Kennzeichnung); `G-217-1` (Punkt 5) ebenso, und der Entscheid zu Punkt 6 steht im Double
      `MemoryReidentification` (`blf-testing`), das dieser Slice ändert.
- [ ] Je Festlegung, die am Port sichtbar ist, ein Fall oder Szenario in `blf-testing` mit einer Verletzung, die es
      und nur die Fälle färbt, die dieselbe Zusage prüfen; das Double von Selbst-`REJECT` folgt dem Entscheid
      (strenger als die Festlegung wäre ein Befund); was am Port nicht sichtbar ist, steht als Teil-Vermerk. Dazu
      die Fälle der Punkte 7 und 8, je mit einer Verletzung, die sie und nur die Fälle färbt, die dieselbe Zusage
      prüfen.
- [ ] Doku und Register: Teil-Vermerke von `PSEUDO-E2E-006.16` und `.18` nachgezogen, die Zeile von `make
      contract-test` in `harness/README.md` bei geänderter Bindung.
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
| `spec/specification.md` | update (Architect) | die Festlegungen zu `SPEC-443`, `SPEC-484`, `SPEC-239`, `SPEC-346` Nr. 3 (Punkt 5); nicht dieser Lauf |
| `blf/testing/blf-testing/src/main`, `src/test` | update | Fälle zu `PSEUDO-E2E-006` und `-009`, Doubles und Katalog der Verletzungen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

**G-167-4 und G-217-1 festgelegt.** Die Rückführung greift erst nach Berechtigung und Prüfung des Freigabezustands
auf Provider und Tresor zu (`SPEC-239` Nr. 4 b)). Eine genannte abweichende Identität wird vor der Zustandsprüfung
der zugeordneten Identität abgewiesen (`SPEC-346` Nr. 3). `make gates` endete auf `58888604` mit Exit 0.
[Spec-Review](../../../reviews/2026-12-07-slice-216-spec-review-g4-g5.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken 1 bis 5, `slice-167` liegt in
**Start** (`next` → `in-progress`): `done/`, und kein Slice, der dieselben Dateien in `blf-testing` ändert, liegt in
**Start** (`next` → `in-progress`): `in-progress/`. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als eine Familie (Form, Zeit,
  Zustand); der Slice teilt sich dann nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine Lücke anders fest, als ein Fall von
  `slice-167` sie liest, und ändert damit eine `SPEC-*` des Ports.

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

- Der Architect entscheidet eine Lücke anders, als `slice-167` sie liest; Fälle und Doubles von `slice-167` sind dann
  nachzuziehen — **Ausgang:** bei Closure.
- Eine Festlegung ist am Port nicht sichtbar (etwa ein Zustand, den die Fixture des Ports nicht herstellt);
  sie steht als Teil-Vermerk statt als Fall — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
**Vorgelagert — offene Beobachtungen sichten:** jede Lücke trägt diesen Slice als Datei;
**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): der Befund
**Vorgelagert — offene Beobachtungen sichten:** steht hier, nicht als „Vorschlag“;
**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
**Vorgelagert — offene Beobachtungen sichten:** bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
