# Slice slice-198: Lücken der Einstiegs-Ports aus `slice-171`: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-336` · `SPEC-357` · `SPEC-403` · `SPEC-456` · `SPEC-102` · `SPEC-299` · `SPEC-441` ·
`SPEC-238` · `SPEC-300`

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

**Ziel:** Die Lücken, die `slice-171` bei `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort` und
`UndeterminedValuePort` als „Architect-Frage, Träger offen“ führte (`G-171-1` bis `G-171-6` und `G-171-8`), und die
zwei, die der Plan von `slice-196` an `BusinessLogicRuntime` führt (`G-196-1`, `G-196-2`), stehen in
der Spezifikation fest, und Fälle, Doubles und Teil-Vermerke in `blf-testing` folgen ihr, soweit die Festlegung am
Port sichtbar ist. Der Architect entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wo es schweigt, schärft die
Spezifikation und kennzeichnet die Lesart. Quelle: Plan `slice-171` §3 „Spec-Lücken“ und die Verifikation
`docs/reviews/2026-12-04-slice-171-verifikation.md` (V-6: Die Folge-Slices zu den Lücken fehlten). Die Lücken (nur,
was `slice-173` nicht führt):

1. `G-171-1` `SPEC-336`: Wert der ersten `version` (vor der ersten Übernahme ist der Stand leer, ohne Zahl); Code des
   Fehlers bei scheiternder Transaktion (Nr. 5 „meldet den Fehler“; `PERSISTENCE_UNAVAILABLE` steht in der Fehlerliste
   von Nr. 1); der Auslöser von `INSTALLATION_CONFIGURATION_INVALID` (Nr. 1 nennt keinen); die Kodierung des Schlüssels
   je `algorithm` (Länge, `SubjectPublicKeyInfo`).
2. `G-171-2` `SPEC-357`: Code des Fehlers bei scheiternder Transaktion (Nr. 3); Menge der `adapterType` und Form von
   `location` je Typ; welche Quelle „über das Netz“ liegt (`endpoints`, `secretRefs`); ob das Ereignis `removed` eine
   Kennung ohne Stand nennt.
3. `G-171-3` `SPEC-403`: Fehlerliste des Ports (`NOT_INITIALIZED`, Mandantenzustand); Ordnung von `attributeId` und
   `objectId` in Nr. 2 a) (vorzeichenlose Folge nach `SPEC-441` Nr. 4 e)?); ob `confirm` neben
   `calculated.value.confirm` auch `calculated.value.read` verlangt; die Form der „Person“ eines Urhebers (Nr. 4).
4. `G-171-4` `SPEC-456`: Ordnung von `matchedRuleIds` und `effects`; Inhalt von `decisions` bei `validate`; Ordnung der
   Prüfung von `UNSUPPORTED_CONTRACT_VERSION` gegen `OBJECT_NOT_FOUND` und `ACCESS_DENIED`.
5. `G-171-5` `SPEC-102`, `SPEC-299` Nr. 6: Kennungen der Szenarien der vier Ports (gewählt `business-logic-runtime` und
   `BLR-SC-nn`, `allowlist` und `ALW-SC-nn`, `operator-binding` und `OBP-SC-nn`, `undetermined-value` und
   `UVP-SC-nn`; Vorschlag: Zeilen in `SPEC-299` Nr. 6).
6. `G-171-6` `SPEC-299` Nr. 5, `OWN-ADAPTER-02`: Welches Ergebnis „Abweichung des Ergebnisses“ meint; die Orakel
   prüfen heute jede Verletzung des Katalogs `RT_*`.
7. `G-171-8`, Lesarten, die die Orakel nicht setzen: die Reihenfolge der Liste (`SPEC-357` Nr. 3; `OBP-SC-02` ordnet
   nicht um); `rejections` ohne `simulate` (`SPEC-456` Nr. 3 b); `BLR-SC-06`); ein leerer oder nie genannter Stand
   (`RULE_SNAPSHOT_UNAVAILABLE` oder `SCHEMA_VALIDATION_FAILED`; `BLR-SC-04` nennt `3` und `0`, nicht `""`); der Cursor
   `<objectId>/` ohne `attributeId` (`UVP-SC-02`); der Urheber des Ereignisses `CALCULATION_CONFIRMATION`
   (`SPEC-403` Nr. 4; `ConfirmationRecord` trägt ihn nicht).
8. `G-196-1` `SPEC-238` Nr. 3 a) und c) (Quelle: Plan `slice-196` §3 „Spec-Lücken“, Review
   `docs/reviews/2026-12-04-slice-196-review.md` F-2): Die Prüfreihenfolge nennt `addressUse` `OTHER` für ein nicht
   pseudonymisiertes Attribut (`SCHEMA_VALIDATION_FAILED`) nicht; Schritt (4) nennt `QUERY_ATTRIBUTE_NOT_INDEXED` vor
   „`value`, `cursor`, `limit`“. Bei `NOTE` mit `OTHER` ist offen, welcher Code gilt; `BLR-SC-12` nennt die Kombination
   nicht.
9. `G-196-2` `SPEC-300` Nr. 3 (Quelle wie Nr. 8): Die Prüfung am Driving Port nennt `NOT_INITIALIZED` nicht; offen ist
   die Reihenfolge von `NOT_INITIALIZED` gegen `TENANT_CONTEXT_AMBIGUOUS` und gegen `TENANT_CONTEXT_MISSING` bei einem
   nicht initialisierten Port; `BLR-SC-01` prüft allein `NOT_INITIALIZED` vor `READY`, `BLR-SC-02` allein den Mandanten
   bei `READY`.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-173` führt in seinem §1 die Lücken G-3 bis G-14 und V-4 der
Einstiegs-Ports und nennt keine der Lücken 1 bis 7 oben (`grep` auf den Wert der ersten `version`, den Code der
gescheiterten Transaktion, die Reihenfolge, `rejections`, die Stände `""` und `"0"`, den Cursor und den Urheber ohne
Treffer; `PERSISTENCE_UNAVAILABLE` steht dort allein bei den Fällen von `RecalculationJobPort`).
Überschneidungen, die dort bleiben: Das Verhältnis von `tenantId` der Bindung zu dem der Übergabe (`G-171-2`, dort
`G-6`), die Kodierung von `previewDigest` (`G-171-3`, dort `G-9`) und Pfad und Code von `schemaViolations`
(`G-171-4`, dort `G-10`) trägt `slice-173`, nicht dieser Slice. `G-171-5` setzt `G-7` von
`slice-173` fort (dieselbe Stelle, `SPEC-299` Nr. 6, andere Ports); beide Entscheide gehören zusammen, die Kennungen
sind verschieden. `G-171-7` (drei Einträge in `ErrorCode`) trägt `slice-196`. `G-196-1` und `G-196-2` entstanden
dort und stehen allein in dessen Plan (`grep` auf `G-196` trifft nur diesen Plan, sein Review und diesen Slice);
`slice-196` baut keinen Fall, der eine als Wahrheit setzt, und gibt sie hierher ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Lücken von `slice-173` und `G-171-7` — `slice-173` und `slice-196` tragen sie (siehe oben); ein Gegenstand hat
  einen Träger. Die Einträge in `ErrorCode` und die Fälle von `slice-196` bleiben dort; dieser Slice trägt von
  `slice-196` allein die zwei Lücken `G-196-1` und `G-196-2`.
- Die Szenarien, die `slice-171` gebaut hat — sie bleiben; dieser Slice trägt nur, was dort mangels Festlegung als
  Teil-Vermerk oder Lesart steht.
- Das Testprojekt von `OWN-ADAPTER-02` (Ort, veröffentlichte Artefakte) — `slice-147` nennt es in Ziel und DoD; hier
  allein die Festlegung zu `G-171-6`.
- Die Umsetzung der vier Ports und die Regelsprache, Pseudonyme und Datenhaltung hinter den Szenarien —
  `wave-004-kern`.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Lücken 1 bis 9 aus §1 stehen fest, in `SPEC-336`, `SPEC-357`, `SPEC-403`, `SPEC-456`, `SPEC-299`,
      `SPEC-238` und `SPEC-300` (Architect, Lastenheft zuerst, mit Lesart-Kennzeichnung je Lücke); eine Lücke, die der
      Architect hinter den Port legt, steht mit dieser Angabe in §7.
- [ ] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls in `blf-testing` mit einer
      Verletzung, die ihn und nur die Szenarien färbt, die dieselbe Zusage prüfen oder deren Aufbau die Operation ruft
      (`DrivingViolationTest` hält die Mengengleichheit); die Lesarten von `G-171-8` sind durch die Festlegung ersetzt
      oder bestätigt, und die Teil-Vermerke der vier Ports fallen weg, wo die Festlegung sie schließt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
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
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-336`, `SPEC-357`, `SPEC-403`, `SPEC-456`, `SPEC-299`, `SPEC-238`, `SPEC-300`; nicht dieser Lauf |
| `blf/testing/blf-testing/src/main` | update | Szenarien `BLR-SC` (auch `BLR-SC-01`, `-02`, `-12` zu `G-196-1`, `G-196-2`), `ALW-SC`, `OBP-SC`, `UVP-SC` und die Doubles der vier Ports; Teil-Vermerke |
| `blf/testing/blf-testing/src/test` | update | Katalog `DrivingDefect` und Mengengleichheit in `DrivingViolationTest` je Festlegung |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken 1 bis 7, `slice-171` liegt in
`done/`, und kein Slice, der dieselben Dateien in `blf-testing` ändert (`slice-173`, `slice-196`), liegt in
`in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei der vier Ports; der
  Slice teilt sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-171` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle.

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

- Der Architect entscheidet eine Lücke anders, als ein Orakel von `slice-171` sie liest (`G-171-8`); Fälle und Doubles
  von `slice-171` sind dann nachzuziehen — **Ausgang:** bei Closure.
- Eine Festlegung ist am Port nicht sichtbar (etwa die Ordnung von `effects`, die das Double als Menge hält); sie steht
  als Teil-Vermerk statt als Fall — **Ausgang:** bei Closure.
- Der Architect entscheidet `G-196-1` oder `G-196-2` anders, als `BLR-SC-02` und `BLR-SC-12` aus `slice-196` die
  Prüfreihenfolge lesen (dort ohne Fall für die Kombination); die Fälle sind dann nachzuziehen — **Ausgang:** bei
  Closure.
- Die Entscheide zu `G-171-5` und zu `G-7` von `slice-173` fallen auseinander (verschiedene Muster der Kennungen in
  `SPEC-299` Nr. 6) — **Ausgang:** bei Closure.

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
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-171` stehen hier, nicht als „Architect-Frage, Träger offen“; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
