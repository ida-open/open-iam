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

- [ ] Die Fixture von `ObjectCommandScenarios` stellt Schlüsselstand (kein aktiver Schlüssel, Siegelungsgrenze,
      Schlüssel fehlt im Bestand) her.
- [ ] Je Ursache ein Fall mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung am Objekt, rot gegen ein Double mit
      Verletzung: kein aktiver Schlüssel und Siegelungsgrenze (`PSEUDO-E2E-011`), fehlender erfasster Schlüssel
      (`SPEC-236` Nr. 5). Der Ausfall von Provider und Tresor und die übrigen Punkte unter „Benannt statt gebaut“
      (§3) sagt die DoD nicht zu.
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
Ziel `RELATION_INVALID`.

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
Schritte beide Reihenfolgen zu (`G-218-4`).

**Benannt statt gebaut (die DoD sagt es nicht zu):** je Punkt, ob die Spezifikation entscheidet; Träger sind
Vorschläge an den Planner, bis er sie anlegt.

- Der Tresoreintrag, das Ereignis und das Log von `PSEUDO-E2E-011` — am Port nicht sichtbar (Teil-Vermerk der Fälle);
  Träger der Folge-Slice unten (Prüfung am Kern, Szenarien mit dem Tresor), dazu `wave-004-kern` für Audit und Outbox
  wie in `slice-170` §1.
- `SPEC-242` `PSEUDO-E2E-011`, erste Hälfte (Aufruf von Provider oder Tresor scheitert): `SPEC-236` Nr. 5 und Nr. 8
  entscheiden; die Fixture baut nur den Schlüsselstand. Vorschlag (der Planner legt ihn bei der Closure in `open/`
  an): Titel „Weitere Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`“; Start-Trigger: `slice-218`
  liegt in `done/` und `slice-169` hat `G-218-1` bis `G-218-4` entschieden; Dateien: `ObjectPortFixture`,
  `ObjectPseudonymScenarios`, `MemoryObjectPseudonyms`, `ObjectPortDefect`, `ObjectPortViolationTest`; Gegenstand: dem
  Ausfall des Providers und des Tresors, dem Vorrang der Siegelzeile (`SPEC-236` Nr. 7 a), neuer Schlüssel aktiv,
  Abgleich noch nicht gelaufen), der zurückgerollten Siegelung (`SPEC-246`, braucht Eindeutigkeit oder Regeln als
  Aufbau), dem zweimal doppelten Suchschlüssel (`SPEC-237` Nr. 4) und der Wiederholung mit vernichtetem
  `MAC`-Schlüssel der Aufzeichnung (`SPEC-443` Nr. 3).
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

- Eine der drei Ursachen ist an keinem Port herstellbar — **Ausgang:** bei Closure.
- `ObjectCommandScenarios` überschreitet die Klassengrenze der SOLID-Schwellen — **Ausgang:** bei Closure.

**Lücken der Spezifikation, die der Lauf fand (Frage an den Architect; Träger `slice-169`, derselbe Abschnitt
`SPEC-236`, dort als Absatz geführt):**

- `G-218-1` (Lesart `L-218-1`): Welche Mutation braucht welchen Zweck? `SPEC-236` Nr. 5 nennt „die Operation“, die
  Formen oder Suchschlüssel bildet; `SPEC-443` Nr. 3 braucht den `MAC`-Schlüssel für jeden genannten Wert, `SPEC-236`
  Nr. 7 a) den `VAULT`-Schlüssel nur für die Siegelung. Dass ein `DETERMINISTIC`-Wert ohne aktiven `VAULT`-Schlüssel
  gelingt, trägt `SPEC-236` Nr. 7 a) nahe (Tresor allein für Klartext im Tresor); offen ist, ob die Wiederverwendung
  eines Tokens ohne aktiven `VAULT`-Schlüssel gelingt (`SPEC-236` Nr. 7 a) sagt `UNAVAILABLE`, kein Fall prüft es).
  Vorschlagstext für `SPEC-236` Nr. 5: „Eine Mutation braucht die Schlüssel der Zwecke, die sie für ihre genannten
  pseudonymisierten Werte nutzt: den aktiven `MAC`-Schlüssel für jeden (`SPEC-443` Nr. 3, `SPEC-237` Nr. 3), den
  aktiven `VAULT`-Schlüssel allein für eine Siegelung (`TOKENIZED`, neuer Eintrag). Eine Mutation ohne genannten
  pseudonymisierten Wert ist von dieser Nummer nicht betroffen.“
- `G-218-2`: Nennt der Provider einen Schlüssel mit `retiredAt` als aktiv, endet die Mutation nach `SPEC-236` Nr. 5
  nicht ausdrücklich mit `UNAVAILABLE`: Die Aufzählung nennt `revokedAt`, `compromisedFrom`, `destroyedAt` und zu kurze
  Länge, `SPEC-236` Nr. 3 sagt, ein Schlüssel mit `retiredAt` „bildet nichts Neues“. Vorschlagstext: „…, `retiredAt`,
  `revokedAt`, `compromisedFrom`, `destroyedAt` oder zu kurzer Länge als aktiv nennt“.
- `G-218-4`: `SPEC-440` Nr. 5 c) legt die `commandId` vor Berechtigung (e), Version (g) und Schema (h); `SPEC-443` Nr. 3
  bildet ihren Inhalt für jeden genannten pseudonymisierten Wert mit dem aktiven `MAC`-Schlüssel und nennt bei nicht
  nutzbarem Schlüssel `UNAVAILABLE`; `SPEC-235` Nr. 4 setzt die Pseudonymisierung hinter Berechtigung, Version und
  Schema. Bei fehlendem oder untauglichem `MAC`-Schlüssel ist die Reihenfolge damit nicht eindeutig; das Orakel von
  `OCP-SC-17` lässt für Zeilen des `MAC`-Schlüssels beide zu, für `VAULT`, Siegelungsgrenze und fehlenden Schlüssel
  gilt die Reihenfolge von `SPEC-235` Nr. 4. Vorschlagstext für `SPEC-440` Nr. 5 c): „Der Inhalt der `commandId` mit
  einem pseudonymisierten Wert wird erst nach Schritt h) gebildet; bei einer Wiederholung (Vergleich in c)) gilt
  `UNAVAILABLE` bei nicht nutzbarem Schlüssel schon dort.“
- `G-218-3`: Fehlt ein erfasster `VAULT`-Schlüssel in `keys`? `SPEC-236` Nr. 5 spricht von „einem Schlüssel“ ohne Zweck,
  die Operation bildet Formen und Suchschlüssel allein mit `MAC`-Schlüsseln. Vorschlagstext: „…, in `keys` ein
  `MAC`-Schlüssel fehlt …; ein fehlender `VAULT`-Schlüssel hält eine Mutation nur an, wenn sie einen Eintrag mit
  diesem `sealKeyId` öffnen müsste (`SPEC-236` Nr. 7 c))“.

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
