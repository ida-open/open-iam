# Slice slice-218: `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung: Fälle von `PSEUDO-E2E-011` am `ObjectCommandPort`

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

**Berührte Spec-Stellen:** `SPEC-236` Nr. 3 bis Nr. 5 und Nr. 7 a) · `SPEC-246` · `SPEC-242` (`PSEUDO-E2E-011`) ·
`SPEC-235` Nr. 4 · `SPEC-237` Nr. 3 und Nr. 4 · `SPEC-244` · `SPEC-440` Nr. 2 d), Nr. 3 und Nr. 5 ·
`SPEC-443` Nr. 3 und Nr. 5

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-218

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-167`, §3 „Benannt statt gebaut“ (G-167-7), Review- und Verifikationsbericht von `slice-167`
**Herkunft:** (F-1).

**Ziel:** `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung — kein aktiver Schlüssel, die Siegelungsgrenze, ein
bekannter Schlüssel fehlt im Bestand — steht als Fall am `ObjectCommandPort`, dem Port, an dem Formen gebildet und
gesiegelt werden. Kein Aufruf von `ReidentificationPort` oder `PseudonymizationRunPort` erreicht diesen Zustand
(`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`). Die Spezifikation entscheidet; es fehlt die Fixture, die einen Typ
mit pseudonymisiertem Attribut, Schlüsselstand und Bestand herstellt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Fälle zur Rückführung selbst (`execute` bei Ausfall) — `slice-167`.
- Die Lesart von Ausfall gegenüber dem Zustand der Freigabe — `slice-216` (`G-167-4`).
- Umsetzung der Siegelung und des Schlüsselbestands im Kern — `wave-004-kern`; hier Fälle gegen Testdoubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Fixture von `ObjectCommandScenarios` stellt Schlüsselstand (kein aktiver Schlüssel, Siegelungsgrenze,
      Schlüssel fehlt im Bestand) her.
- [x] Je Ursache ein Fall mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung am Objekt, rot gegen ein Double mit
      Verletzung: kein aktiver Schlüssel und Siegelungsgrenze (`PSEUDO-E2E-011`), fehlender erfasster Schlüssel
      (`SPEC-236` Nr. 5). Der Ausfall von Provider und Tresor und die übrigen Punkte unter „Benannt statt gebaut“
      (§3) sagt die DoD nicht zu.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Der Review prüfte den Stand vor der Nacharbeit (`f029bfc3`); sie hatte keinen zweiten Review-Lauf, die
      Verifikation las und fuhr sie (§7); ein `-r2` entfällt (Entscheid des Leads, 2026-12-04).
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
| `blf/testing/blf-testing/src/main` (`ObjectPortFixture`, `ObjectPseudonymScenarios` neu, `ObjectPseudonymSupport` neu, `ObjectCommandScenarios`) | update, neu | `ObjectPortFixture`: `declareType` nimmt die Pseudonymisierung je Attribut, dazu `setKeys`, `recordKeys`, `limitSeals`; `ObjectPseudonymScenarios`: `OCP-SC-17` bis `-19` (je Ursache ein Fall); `ObjectPseudonymSupport`: Modell `person`, Schlüsselsatz der Fälle, Probe mit den Prüfungen je Aufbau; `ObjectCommandScenarios`: Liste und Teil-Vermerk |
| `blf/testing/blf-testing/src/test` (`memory/ObjectWorld`, `memory/MemoryObjectPseudonyms` neu, `memory/MemoryObjectCommands`, `memory/ObjectPortDefect`, `ObjectPortMemoryContracts`, `ObjectPortViolationTest`) | update, neu | Testdouble: Schlüsselstand, Siegelzähler und Pseudonymisierung der Eingabe; eigene Verletzungen je Zusage; Erwartungsmenge je Verletzung |
| `harness/README.md` | update | Zeile von `make contract-test`: Bindung [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (additiv) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gemessen vor dem Code (Bestand und Spezifikation):** `ObjectPortFixture.declareType` kennt keine Pseudonymisierung,
das Double keine Schlüssel; `PseudonymizedValue` (`TypedValue`), `PseudonymKeyState`, `KeyPurpose` und
`PseudonymizationMode` liegen in `blf-api` und werden wiederverwendet. `ObjectCommandScenarios` führt die Fälle
`OCP-SC-01` bis `-16` aus drei Dateien; die Klasse ist 23 Zeilen groß, die Klassengrenze (Risiko 2) trifft sie nicht.
`ObjectPortFixture` hat 6 Funktionen, mit drei neuen 9 (Grenze `SPEC-181`: 11). Ein Aufruf bildet am Port Formen und
siegelt: `create` und `update` mit einem pseudonymisierten Attribut; damit ist der Aufbau am `ObjectCommandPort`
herstellbar, für alle drei Ursachen.

**Gebaut — Fixture (Mittel des Aufrufers, `SPEC-236` Nr. 1, Nr. 3 und Nr. 4):**

- `declareType(…, pseudonymized: Map<attributeId, PseudonymizationMode>)`: `SPEC-235` Nr. 1.
- `setKeys(tenantId, keys, active)`: der Schlüsselsatz, den der Port der Schlüssel nennt (`keys`) und je Zweck der
  aktive (`activeKeyId`); fehlt ein Zweck in `active`, ist `activeKeyId` eine Ausnahme. Ein frischer Aufbau führt je
  Mandant `mac-1` (`MAC`) und `vault-1` (`VAULT`), je 256 Bit, beide aktiv und erfasst.
- `recordKeys(tenantId)`: der Abgleich nach `SPEC-236` Nr. 4 läuft; was `keys` nennt, ist danach erfasst
  (`activatedAt` für den aktiven, die Zeitpunkte des Zustands, `destroyedAt`).
- `limitSeals(tenantId, remaining)`: der Provider hat unter dem aktiven `VAULT`-Schlüssel noch `remaining`
  Siegelungen (`SPEC-246`); ein neu aktiver Schlüssel beginnt mit 2^32.

**Gebaut — Fälle (Kennung, Quelle, Orakel):**

| Fall | Ursache | Quelle | Orakel (Aufbau durchgerechnet) |
|---|---|---|---|
| `OCP-SC-17` | kein aktiver Schlüssel | `SPEC-236` Nr. 3 und Nr. 5, `SPEC-244`, `SPEC-237` Nr. 3, `SPEC-443` Nr. 3 | `email` (`DETERMINISTIC`) ohne aktiven `MAC`-Schlüssel und `phone` (`TOKENIZED`) ohne aktiven `MAC`- bzw. `VAULT`-Schlüssel: je `create` und `update` `PSEUDONYMIZATION_UNAVAILABLE`; fünf Aufbauten je Zweck: kein Schlüssel aktiv, der Provider nennt einen Schlüssel mit `revokedAt`, `compromisedFrom`, `destroyedAt` oder mit 127 Bit als aktiv; 128 Bit gelingt (Rand von `PSEUDONYM_KEY_BITS`) |
| `OCP-SC-18` | Siegelungsgrenze | `SPEC-246`, `SPEC-237` Nr. 4, `SPEC-236` Nr. 3 | `limitSeals` 2: zwei `create` mit neuen Klartexten gelingen (die letzte erlaubte Siegelung), das dritte und ein `update` mit neuem Klartext enden mit `PSEUDONYMIZATION_UNAVAILABLE`; ohne Siegelung gelingt auch an der Grenze: derselbe Klartext (`addRef`, `SPEC-237` Nr. 4), ein `DETERMINISTIC`-Attribut, kein pseudonymisiertes Attribut; Mandant B ist unberührt; `limitSeals` 0: die erste Siegelung endet mit `UNAVAILABLE`; nach `setKeys` mit neuem aktiven `VAULT`-Schlüssel und `recordKeys` gelingt dieselbe Mutation |
| `OCP-SC-19` | Schlüssel fehlt im Bestand | `SPEC-236` Nr. 3 d), Nr. 4 und Nr. 5 | ein erfasster `MAC`-Schlüssel (nur `retiredAt`, nur `revokedAt`, nur `compromisedFrom`, einst aktiv ohne weiteren Zustand) fehlt in `keys`: je `create` und `update` mit `email` oder `phone` `UNAVAILABLE`; fehlt dagegen ein eingeführter, nie aktiver (erfasst oder nicht erfasst) oder ein vernichteter erfasster, gelingt die Mutation |

Je Fall und Aufbau gilt, aus `SPEC-235` Nr. 4, `SPEC-440` Nr. 5 und `SPEC-443` Nr. 5 gerechnet:
`PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung: `create` legt kein Objekt an (`list`) und keine Relation (`listRelations`),
`update` lässt `version`, Werte und Relationen unverändert (`get`); die Meldung nennt den Klartext nicht; die
Wiederholung desselben Aufrufs mit derselben `commandId` gelingt nach der Wiederherstellung (Neubildung des Stands);
das gelesene Objekt trägt anstelle des Klartexts eine `PseudonymizedValue` (`SPEC-235` Nr. 3, `D1.` bzw. `T1.`).
Die Fehler früherer Schritte gehen vor (`SPEC-235` Nr. 4, `SPEC-440` Nr. 5): ohne Recht `ACCESS_DENIED`, falsche
erwartete Version `OBJECT_VERSION_CONFLICT`, ein unbekanntes Attribut `SCHEMA_VALIDATION_FAILED`, ein fehlendes
Ziel `RELATION_INVALID` — **außer bei fehlendem oder untauglichem aktivem `MAC`-Schlüssel:** Dort lässt das Orakel beide
Reihenfolgen zu (`lenient` der `MAC`-Zeilen von `OCP-SC-17`, `G-218-4`); für `VAULT`, Siegelungsgrenze und fehlenden
Schlüssel gilt die Reihenfolge von `SPEC-235` Nr. 4.

**Gebaut — Verletzungen (`ObjectPortDefect`, Präfix `CMD_PSEUDO_`):** je Zusage eine, mit Erwartungsmenge im Katalog von
`ObjectPortViolationTest`: Klartext statt Fehler, Teilzustand, aufgezeichneter Fehler, Klartext in der Meldung, die
Pseudonymisierung vor Berechtigung, Version, Schema oder Relationsziel, Fehler auch ohne pseudonymisierten Wert; je
Ursache die Ränder: Zustand des genannten aktiven Schlüssels (`revokedAt`, `compromisedFrom`, `destroyedAt`, 127 und
128 Bit), Grenze (eine zu früh, eine zu spät, Wiederverwendung, stabiles Attribut, anderer Mandant, neuer Schlüssel),
fehlender Schlüssel je erfasstem Zustand und je Ausnahme. Bestehende Verletzungen färben die neuen Fälle mit, wo diese
auf ihrer Zusage aufbauen: über `precedes` `CMD_CREATE_RIGHT_UNCHECKED`, `CMD_UPDATE_RIGHT_UNCHECKED`,
`CMD_UNKNOWN_ATTRIBUTE_ACCEPTED`, `CMD_VERSION_UNCHECKED`, `CMD_VERSION_ONLY_LOWER_REJECTED` und
`CMD_RELATION_TARGET_MISSING_NOT_FOUND`, über die Relation der Anlage `CMD_CREATE_IGNORES_RELATIONS` und
`CMD_UPDATE_RELATION_FAILURE_KEEPS_PROPERTIES`; der Kopf von `ObjectPortViolationTest` nennt sie.

**Lesarten und Lücken (Architect, Vorschlagstext in §6):** `L-218-1` (Lesart, in den Fällen gebaut): Eine Mutation,
die kein pseudonymisiertes Attribut nennt (ein `create` eines Typs ohne, ein `update` ohne dieses Attribut), ist von
den Ursachen nicht betroffen, gelesen aus `SPEC-235` Nr. 7 a), `SPEC-236` Nr. 7 a) Satz 4 und `SPEC-443` Nr. 3 (der
Digest braucht den `MAC`-Schlüssel nur für einen genannten Wert). Die Fälle behaupten allein die erste Hälfte von
`G-218-1` (`L-218-1`: Gelingen ohne pseudonymisierten Wert, Verletzung `CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS`); zu
`G-218-2` bis `G-218-4` behaupten sie nichts: Bei fehlendem `MAC`-Schlüssel lässt das Orakel der Fehler früherer
Schritte beide Reihenfolgen zu (`G-218-4`). Der Teil-Vermerk von `OCP-SC-17` bis `-19` nennt auch `G-218-2` (ein als
aktiv genannter Schlüssel mit `retiredAt`), `G-218-3` (fehlender `VAULT`-Schlüssel in `keys`), die Wiederverwendung
ohne aktiven `VAULT`-Schlüssel und das Entfernen eines Werts ohne Schlüssel (V-4 der Verifikation).

**Benannt statt gebaut (die DoD sagt es nicht zu):** je Punkt, ob die Spezifikation entscheidet; Träger sind
Dateien in `open/` (Stand der Closure).

- Der Tresoreintrag, das Ereignis und das Log von `PSEUDO-E2E-011` — am Port nicht sichtbar (Teil-Vermerk der Fälle);
  Träger der Folge-Slice unten (Prüfung am Kern, Szenarien mit dem Tresor), dazu `wave-004-kern` für Audit und Outbox
  wie in `slice-170` §1.
- `SPEC-242` `PSEUDO-E2E-011`, erste Hälfte (Aufruf von Provider oder Tresor scheitert): `SPEC-236` Nr. 5 und Nr. 8
  entscheiden; die Fixture baut nur den Schlüsselstand. Träger:
  [slice-225](../in-progress/slice-225-weitere-ursachen-von-pseudonymization-unavailable-am-objectcommandport.md) (Titel
  „Weitere Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`“; Start: `slice-218` in `done/` und
  `slice-169` hat `G-218-1` bis `G-218-4` entschieden). Gegenstand: Ausfall von Provider und Tresor, Vorrang der
  Siegelzeile (`SPEC-236` Nr. 7 a), neuer Schlüssel aktiv, Abgleich noch nicht gelaufen, dazu die Wiederverwendung eines
  Tokens ohne aktiven `VAULT`-Schlüssel), zurückgerollte Siegelung (`SPEC-246`, braucht Eindeutigkeit oder Regeln als
  Aufbau), zweimal doppelter Suchschlüssel (`SPEC-237` Nr. 4) und Wiederholung mit vernichtetem `MAC`-Schlüssel der
  Aufzeichnung (`SPEC-443` Nr. 3).
- Die Zahl 2^32 selbst: Die Fälle prüfen den Rand an `remaining` des Providers, nicht an 4294967296 Aufrufen; der
  Provider zählt (`SPEC-246`), das Framework zählt nicht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-167` und `slice-170` liegen in `done/`, und kein Slice, der dieselben
**Start** (`next` → `in-progress`): Dateien in `blf-testing` ändert, liegt in `in-progress/` (`slice-180` ändert
**Start** (`next` → `in-progress`): `ObjectCommandScenarios`: beide laufen nacheinander).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fixture für den Schlüsselstand verlangt einen Umbau des
  Doubles; sie wandert in einen eigenen Slice.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-236` Nr. 5 oder `SPEC-246` ändert sich vor dem Start.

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

- Eine der drei Ursachen ist an keinem Port herstellbar — **Ausgang:** entfallen: Alle drei sind am `ObjectCommandPort`
  herstellbar (`OCP-SC-17` bis `-19`, Verifikation).
- `ObjectCommandScenarios` überschreitet die Klassengrenze der SOLID-Schwellen — **Ausgang:** entfallen: Keine Klasse
  der Fälle überschreitet 600 Zeilen, die größte hat 481 (Verifikation); `make solid-check` ist grün.

**Lücken der Spezifikation, die der Lauf fand (Frage an den Architect):** `G-218-1` bis `G-218-4` stehen mit
Begründung und Vorschlagstexten in Ziel, DoD und „Berührte Spec-Stellen“ von
[`slice-169`](../done/slice-169-luecken-von-tresor-und-schluesselsatz-architect-entscheid-danach-faelle.md)
(Träger, Stand der Closure); hier steht allein die Kennung:

- `G-218-1` (Lesart `L-218-1`): welche Mutation welchen Schlüsselzweck braucht. Nur die erste Hälfte ist offen (ein
  `DETERMINISTIC`-Wert ohne aktiven `VAULT`-Schlüssel); die Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel
  entscheidet `SPEC-236` Nr. 7 a) ausdrücklich mit `UNAVAILABLE` und ist ungeprüft, weil das Double keine Siegelzeile
  führt (Verifikation V-3; Träger `slice-225`).
- `G-218-2`: ein als aktiv genannter Schlüssel mit `retiredAt`.
- `G-218-3`: ein fehlender `VAULT`-Schlüssel in `keys`.
- `G-218-4`: die Reihenfolge von `SPEC-440` Nr. 5 c) (`commandId`, `MAC`-Schlüssel nach `SPEC-443` Nr. 3) gegen
  `SPEC-235` Nr. 4 bei fehlendem `MAC`-Schlüssel.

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Der Review fand kein HIGH, vier MEDIUM (F-1 bis F-4), zwei LOW und zwei INFO, die Verifikation kein HIGH, ein MEDIUM
  (V-1), ein LOW (V-2) und fünf INFO (V-3 bis V-7); die sechs Mutationen der Verifikation (M1 bis M6) färbten die
  erwarteten Fälle rot (M1, M2) oder zeigten, dass ein Provider mit zweiter Lesart die Fälle besteht (M3 bis M5), und
  deckten eine ungeprüfte Zusage auf (M6, V-6). Beleg: `make gates` Exit 0 auf `9f8bef86` (Merge `f04270d3` mit
  `origin/main` auf `8cf935b3`, Stand von `main` zur Zeit des Laufs, dazu der Kommentar-Commit `f2f2c0c5` und die
  Closure-Dateien; `contract-test`: 471 Fälle `PASS`, 0 `FAIL`, `blf-testing` 356, `open-iam-testing` 115; beide
  Testkits gelaufen; Stempel von dem Lauf, Commit `0f447c34`); `make docs-check-host` grün; `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf demselben Stand, weil mit `origin/main` Code
  hereinkam; die Closure ändert danach allein Markdown unter `docs/`. Der Beleg gilt für den Zweig; liegt `main` beim
  Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Das Orakel von `OCP-SC-17` war für die `MAC`-Zeilen enger als die Spezifikation
  (F-1: `SPEC-440` Nr. 5 c) legt die `commandId` vor Berechtigung, Version und Schema, `SPEC-235` Nr. 4 die
  Pseudonymisierung dahinter); behoben mit `lenient`, die Lesart steht als `G-218-4`. Die DoD sagte „je Ursache ein Fall
  zu `PSEUDO-E2E-011`“ und meinte nur die zweite Hälfte der Zeile (F-4, behoben). Die Lücken `G-218-1` bis `G-218-4`
  und der Folge-Slice standen als „Vorschlag“ ohne Gegenstück im Träger (F-3, V-1); die Closure zog sie in `slice-169`
  ein und legte `slice-225` an. `G-218-1` war nur zur Hälfte offen: Die Wiederverwendung eines Tokens ohne aktiven
  `VAULT`-Schlüssel entscheidet `SPEC-236` Nr. 7 a) ausdrücklich (V-3); sie geht an `slice-225`, nicht an den Architect.
  Das KDoc von `ObjectPseudonymScenarios` und §3 sagten die Reihenfolge ohne ihre Ausnahme (V-2), der Teil-Vermerk
  nannte nicht alles, was die Fälle auslassen (V-4); beides ist nachgezogen (`f2f2c0c5`, nur Kommentar und Vermerk;
  der Vermerk steht im Bericht, daher neue Stempel). Der Review sagte, kein Code-Commit trage Stempel (V-5): `23a83f7a`
  und `f029bfc3` tragen Code und Stempel im selben Commit; `AGENTS.md` §3.8 verbietet das nicht, die Aussage des Reviews
  stimmte nicht. V-6 (INFO): Die Schlüsselsätze je Mandant (`SPEC-236` Nr. 1) trägt kein Fall, Mutation M6 überlebt; der
  Plan sagt dazu nichts zu, ein Folgefall steht in `slice-225` nicht, die Zeile steht im Register. V-7 (INFO): `main`
  ging nach dem geprüften Stand um 34 Commits weiter; der Merge ist konfliktfrei, `make gates` und die Durchstiche sind
  auf dem Merge-Stand neu gelaufen. **Nacharbeit ohne zweiten Review-Lauf:** Der Planner verzichtet auf einen Lauf
  `-r2` — die Nacharbeit (`f029bfc3`) ist klein (Orakel, Teil-Vermerk, DoD- und Plan-Wortlaut, Erwartungsmengen), die
  Verifikation las sie an Code, Plan und Spezifikation und fuhr sie mit sechs Mutationen; eine Lücke, die ein zweiter
  Review-Lauf fände, ist damit nicht ausgeschlossen. Berichte:
  [Review](../../../reviews/2026-12-04-slice-218-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-218-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Ein Orakel eines Falls
  zu einer Reihenfolge wird gegen **beide** Stellen der Spezifikation gelesen, die sie festlegen (`SPEC-440` Nr. 5 c)
  gegen `SPEC-235` Nr. 4), und lässt beide zu, wo sie sich widersprechen — mit der Lücke als Frage an den Architect
  (F-1); und der Träger einer benannten Lücke steht als Gegenstück in der **tragenden** Plan-Datei (Ziel, DoD,
  „Berührte Spec-Stellen“), nicht als Absatz im eigenen Plan mit „wandert mit der Closure“ (V-1). Benannte Spec-Lücken:
  `G-218-1` bis `G-218-4`, Träger `slice-169`. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-218.md` in
  `BEO-ALL/pflichtfall-widerspricht-der-zusage` (F-1), `BEO-ALL/uebergebener-befund-ohne-traeger` (F-3, V-1),
  `BEO-ALL/tragende-stelle-ohne-fall` (F-8, V-6), `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (kein `-r2`),
  `BEO-ALL/dod-wortlaut-hinter-dem-ziel` (F-4) und `BEO-ALL/kommentar-beschreibt-nicht-den-code` (V-2, V-4); keine
  neue Klasse. Nicht angefallen: `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (keine neue Zeile über 120 Zeichen).
- **Folge-Slices:** Angelegt in `open/`, in `wave-002-ports` und vor `slice-147`:
  [slice-225](../in-progress/slice-225-weitere-ursachen-von-pseudonymization-unavailable-am-objectcommandport.md)
  (Ausfall von Provider und Tresor, Siegelzeile, zurückgerollte Siegelung, zweimal doppelter Suchschlüssel,
  Wiederholung mit vernichtetem `MAC`-Schlüssel; Start nach `slice-218` und der Antwort zu `slice-169`).
  [slice-169](../done/slice-169-luecken-von-tresor-und-schluesselsatz-architect-entscheid-danach-faelle.md)
  trägt jetzt `G-218-1` bis `G-218-4` in Ziel, DoD, „Berührte Spec-Stellen“, Plan, Trigger und Risiken, mit den
  Vorschlagstexten; die Roadmap trägt die Umplanung im Drift-Log. Kein Slice ist verschoben.
- **Risiken aus §6:** je ein Ausgang, siehe dort (entfallen · entfallen).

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
