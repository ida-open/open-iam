# Slice slice-177: Szenarien der Policy-Abfragen ohne Fall und Vollständigkeit der Rechterelevanz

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
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) (Scope);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 1 bis Nr. 7, Nr. 9 und Nr. 10 · `SPEC-385` · `SPEC-386` Nr.
1 · `SPEC-299` Nr. 2 b) · `SPEC-078`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-177`)

**Autor:** Claude Code (Architect, Folge des Reviews von `slice-162`). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Operationen `check`, `explain`, `objects` und `identities` von `PolicyQueryPort` führen Szenarien im
Testkit `blf-testing`, die gegen ein Testdouble laufen und unter Mutation rot werden, und `checkModel` nennt
`rightsRelevant` vollständig nach `SPEC-386` Nr. 1.

`SPEC-299` Nr. 2 b) verlangt Szenarien für jeden Driving Port;
[`slice-162`](../done/slice-162-policy-abfragen-modell-pruefen-simulieren-grenzen-und-pfade.md) baut sie für
`checkModel` und `simulate` (`PQP-SC-01` bis `PQP-SC-13`) und führt die übrigen vier Operationen mit `limits`, `path`,
`unconsidered` und `policy.query` als „benannt statt gebaut“. Der Architect hat die Formen und Lesarten in `SPEC-387`
Nr. 9 und Nr. 10 festgelegt; der Slice leitet daraus die Szenarien ab (Fixture-Kennung `PQP-SC-nn`, fortlaufend nach
`slice-162`, `portId` `policy-query`, Katalog der Verletzungen je Zusage im Muster von `slice-162`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Abfragen in `blf-policy` — `wave-004-kern`; hier stehen Fixture, Szenarien und Double.
- Negativtests der Abfragen über die Mandantengrenze: `PolicyQueryPort` steht nicht in der Liste von `SPEC-304` Nr. 1;
  ob die Spezifikation ihn aufnimmt, trägt Nr. 11 von
  [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md).
  Die Szenarien
  lesen sie nicht.
- Die Lesbarkeit von Werten und Objekten (`SPEC-387` Nr. 5, Nr. 8 Satz 3) und die Offenlegung in `matched`
  (`undisclosed`): Das Szenario hat keine Datenhaltung, der Lesestand ist ohne sie nicht beobachtbar; die Szenarien
  tragen den Teil-Vermerk.
- Der Cursor (`SPEC-387` Nr. 7 c)): Schlüssel und Authentisierung hängen am Driven Port `CursorKeyProvider`, den ein
  Fall eigener Art prüft; die Seiten und `nextCursor` laufen im Szenario, die Authentisierung nicht.
- `limits` bei einem anderen `FAILED` als `POLICY_LIMIT_EXCEEDED` wegen `POLICY_MAX_DEPTH` oder `POLICY_MAX_EFFORT`:
  `SPEC-387` Nr. 10 g) legt sie nicht fest, das Szenario fragt sie nicht ab.
- Die Rückwärts-Auflösung des Wegs (`SPEC-385` Nr. 5, welche Seite zuerst): Sie ist am Port nur über `limits.effort`
  sichtbar und gehört zur Umsetzung.
- `path` einer Regel mit leerem Weg: Ob eine Regel einen leeren Weg haben kann, steht in der Spezifikation nicht; kein
  Szenario liest den Fall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `check` und `explain` führen Szenarien nach `SPEC-387` Nr. 2, Nr. 4, Nr. 6, Nr. 9 d), e) und Nr. 10 e) bis g) —
      Entscheidung des Handelnden und der Abwesenden (`POSSIBLE`, `unconsidered`, `outcome` `DENY` bei allein
      unberücksichtigter Erlaubnis, `complete`), `policy.query` je Eintrag (`ACCESS_DENIED`), Stapel und leere Liste,
      `limits` (`limits.effort` nur als Untergrenze, `limits.depth` nur ohne Verzweigung des Wegs) und `path` (die
      Richtung eines Schritts `REVERSE` nur als Menge von `fromId` und `toId`) — im Gerüst von `slice-134` grün
      gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine, die
      es und nur die Szenarien färbt, die dieselbe Zusage prüfen).
      Nicht gebaut, als Teil-Vermerk benannt (§3): Nr. 2 die Gültigkeit der Rollen zum Zeitpunkt des Abrufs, Nr. 3
      (vorbehaltene Aktion, Systemrolle, Bedingung entscheidender Handlungen; gebaut ist allein die nicht aktive
      Identität), Nr. 5 (Lesbarkeit und `undisclosed`), Nr. 6 der gemeinsame Lesestand.
- [x] `objects` und `identities` führen Szenarien nach `SPEC-387` Nr. 4, Nr. 7 a), b) und Nr. 9 f) — Kandidaten
      aufsteigend, `restrictedToReadable`, `complete`, `nextCursor` auch bei leerer Seite, Abbruch mit `FAILED` ohne
      Teilergebnis, `model` fehlt ohne aktives Modell (`objects` über `SELF` und `check`; `identities` ohne aktives
      Modell ist Lücke 7, §6) — mit derselben Prüfung unter Verletzung. Nicht gebaut, als
      Teil-Vermerk benannt (§3): Nr. 7 c) die Authentisierung des Cursors, Nr. 7 der Lesestand und die Lesbarkeit je
      Wert.
- [x] `rightsRelevant` von `checkModel` nennt die Menge nach `SPEC-386` Nr. 1 und `SPEC-387` Nr. 10 i): `owners` und
      `roleOwner`, `reviewer`, die transitive Hülle berechneter Attribute laut `dependencyGraph`; die Fixture führt
      dafür die Angaben der Modelle, `PQP-SC-01` liest sie, und das Double ohne die Hülle färbt es rot.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit); offen bis `wave-002-ports` schließt.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing` `src/main`: `PolicyQueryFixture`, `PolicyQueryScenarios`, `PolicyQueryModelCases` | update | Objekte, Identitäten, Beziehungen und Grenzen der Konfiguration, Angaben je Regel und je Modell; Katalog `PQP-SC-14` bis `-37`; `PQP-SC-01` liest `owners`, `roleOwner`, `reviewer` und die Hülle berechneter Attribute |
| `blf-testing` `src/main`: `PolicyQueryCheckCases`, `PolicyQueryExplainCases`, `PolicyQueryListKinds`, `PolicyQueryListCases` | new | Szenarien von `check`, `explain`, `objects` und `identities` |
| `blf-testing` `src/test`: `MemoryPolicyQuery`, `PolicyQueryMemoryContracts`, `PolicyQueryViolationTest` | update | das Double beantwortet die vier Operationen; die Kennungen kommen aus dem Katalog; die Deckungsprobe der Liste für `checkModel` und `simulate` gilt bis `PQP-SC-13` |
| `blf-testing` `src/test`: `PolicyQueryAnswerDefect`, `PolicyQueryAnswers`, `PolicyQueryDecisions`, `PolicyQueryListings`, `QueryWorld`, `RightsSources`, `PolicyQueryAnswerViolationTest` | new | eigene Liste der Verletzungen, die Entscheidung, die Listen, der Datenstand und die Hülle von `rightsRelevant` im Double |
| `ContractGateTest`, `PolicyQueryDefect` | unverändert | der Gate-Test liest die Kennungen aus `PolicyQueryMemoryContracts`; die Verletzungen der neuen Operationen stehen in einer eigenen Liste |
| `harness/README.md` | update | §Sensors, Zeile `make contract-test`: die Bindung nennt [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), dessen Abfragen die Fälle `PQP-SC-14` bis `-37` prüfen (`AGENTS.md` §4) |
| `docs/developer/bauen-und-testen.md` | update | die Zeile von `make contract-test` nennt die Operationen des Ports ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Szenarien (gebaut).** Die Fixture führt zusätzlich Objekte und Identitäten eines Mandanten, Beziehungen zwischen
Knoten und je Regel die Angaben: liest `call.*` oder `principal.*`, trifft nur auf bestimmte Objekte bzw. Identitäten
zu, nennt einen Beziehungsweg, scheitert an einer Grenze. Die Szenarien der Listen laufen für `objects` und
`identities` mit demselben Aufbau.

| Kennung | Operation | Zusage |
|---|---|---|
| `PQP-SC-14` | `check` | Handelnder: `ALLOW`, `DENY`, `HIDE` mit `complete`, `model`; `SELF` gleich eigene Identität |
| `PQP-SC-15` | `check` | Abwesender: `POSSIBLE`, `unconsidered` (aufsteigend, nur Aktion und Typ der Frage), `DENY` bei allein unberücksichtigter Erlaubnis, `POSSIBLE` mit `complete` falsch bei allein unberücksichtigtem Verbot neben berücksichtigter Erlaubnis |
| `PQP-SC-16` | `check` | `policy.query` je Eintrag: `DENY` mit `ACCESS_DENIED` für den Eintrag, `SELF` und eigene Identität ohne |
| `PQP-SC-17` | `check` | Stapel: leere Liste, `POLICY_BATCH_MAX`, einer darüber |
| `PQP-SC-18` | `check`, `explain` | nicht aktive Identität: `DENY`; die Erklärung nennt allein `identityStatus` |
| `PQP-SC-19` | `explain` | `matched` nennt jede zutreffende Regel; `NO_PERMIT` allein bei `DENY` ohne Verbot |
| `PQP-SC-20` | `explain` | Abwesender wie bei `check`; `policy.query` fehlt: `ACCESS_DENIED` |
| `PQP-SC-21` | `explain` | `limits`: Tiefe ohne und mit Weg, bei `POLICY_MAX_DEPTH` und `POLICY_MAX_EFFORT` |
| `PQP-SC-22` | `explain` | `path`: Schritte vom Objekt zur Identität; ohne Weg keiner; ein Weg, der nicht an der Identität endet, trifft nicht zu; die Knoten des Wegs sind lesbar |
| `PQP-SC-23` bis `-29` (`objects`), `-30` bis `-36` (`identities`) | Listen | je sieben: Kandidaten in Ordnung, Abwesender (auch bei allein unberücksichtigtem Verbot; über den Aufrufer selbst: bei `objects` `SELF` und die eigene Identität, bei `identities` die eigene Identität unter den Kandidaten), nicht aktive Identität, Seiten und `limit`, Größe der Prüfung, Abbruch ohne Teilergebnis, Form und `policy.query` |
| `PQP-SC-37` | `objects`, `check` | ohne aktives Modell: leere Liste ohne `model`, `DENY` |

**Mutationsproben (Beleg `PolicyQueryAnswerViolationTest`).** Je Zusage eine Verletzung am Double; der Test hält je
Verletzung die Menge der roten Szenarien gleich der erwarteten, jedes Szenario ab `PQP-SC-14` hat mindestens eine
Verletzung, die es rot färbt, und jede Konstante von `PolicyQueryAnswerDefect` ist verbaut. Rot gesehen: die Probe lief
vor dem Festschreiben der Mengen einmal mit allen Verletzungen und lieferte die Menge je Konstante (jedes Szenario ab
`PQP-SC-14` in mindestens einer); die Kopplungen, die sie nannte, stehen im KDoc des Tests. `PQP-SC-01` färbt die
sieben Verletzungen `RIGHTS_*` der Hülle: ohne `owners`, ohne `roleOwner`, ohne `reviewer`, `reviewer` als Attribut,
berechnetes Attribut nur direkt, nicht und mit dem, was keine Regel liest.
Aus dem Review kommen drei Verletzungen dazu, je mit der Menge gleich der erwarteten (`PQP-SC-22`; `-15`, `-24`, `-31`;
`-31`): `PATH_END_NOT_CHECKED` (ein Weg, der nicht an der Identität endet, gilt), `UNCONSIDERED_PROHIBITION_KEEPS_ALLOW`
(ein allein unberücksichtigtes Verbot lässt `complete` wahr und `ALLOW` stehen) und `LIST_CALLER_IDENTITY_AS_ABSENT`
(die eigene Identität unter den Kandidaten von `identities` zählt als abwesend). Rot gesehen: der Lauf von
`PolicyQueryAnswerViolationTest` ohne die Einträge meldete die drei Konstanten als nicht verbaut; mit den Mengen ist er
grün, und jede Menge ist die der Szenarien, die die Konstante färbt.

**Benannt statt gebaut (Teil-Vermerk der Szenarien):** `SPEC-387` Nr. 3 ohne vorbehaltene Aktion, Systemrolle und
Bedingung entscheidender Handlungen; Nr. 2 ohne die Gültigkeit der Rollen zum Zeitpunkt des Abrufs; Nr. 5 und Nr. 8
ohne Lesbarkeit von Werten und Objekten je Bestandteil (lesbar ist, was `object.read` je Objekt erlaubt); Nr. 6 ohne
den gemeinsamen Lesestand; Nr. 7 c) ohne Authentisierung des Cursors; `unconsidered` ohne Doppel (der Aufbau kann
keines herstellen: die `ruleId` ist je Modell eindeutig, `SPEC-384` Nr. 3). Dazu liest `PQP-SC-21` `limits.effort` nur
als Untergrenze und `limits.depth` nur ohne Verzweigung, `PQP-SC-22` die Richtung `REVERSE` nur als Menge von `fromId`
und `toId`; beides steht im Teil-Vermerk des Berichts. Die DoD-Zeile 1 nennt diese Einschränkungen.

**Lücken der Spezifikation, die der Lauf antraf:** kein Szenario liest sie; die Liste und ihr Träger stehen in §6.

**Gelesen wurden** (nicht im Kopf, weil der Diff sie nicht ändert und die DoD sie nicht zitiert): `SPEC-382` Nr. 2 und
Nr. 3, `SPEC-383` (Aktionen), `SPEC-384` Nr. 1 und Nr. 2, `SPEC-288` (`limit` ohne Angabe 100, Grenze 1000), `SPEC-390`
und `SPEC-391` (Grenzen von Tiefe und Aufwand), `SPEC-394`, `SPEC-395`, die Lastenheft-Anforderungen
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) und
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
`slice-162` mit Bericht und Verifikation.

**Belege des Laufs.** Commits auf `main`: `b3ae4a78` (Code und Plan), `ad446afa` (Stempel). `make gates` grün auf
`ad446afa` nach dem Rebase auf `c42c13b6` (Exit 0; `make contract-test`: 248 Fälle PASS, 0 FAIL;
`make solid-check`: 0 Befunde). Die drei Pflicht-Durchstiche je einzeln nacheinander auf `ad446afa`, vorher
`docker ps` ohne Container: `make durchstich` Exit 0, `make durchstich-keycloak` Exit 0,
`make durchstich-ganzer-weg` Exit 0.

**Belege der Einarbeitung von Review und Verifikation.** Commits auf `main`, Vorgänger `74ae9833`: `f26fad05` (Code),
`33f48964` (Bindung), `db5a89e9` (Code, `objects` über die eigene Identität), `c9df9aa1` (Stempel); danach allein Pläne.
`make gates` grün auf dem Stand vor `c9df9aa1` (Exit 0; `make contract-test`: 299 Fälle PASS, 0 FAIL, davon 280 in
`blf-testing`); `c9df9aa1` enthält allein die Stempel dieses Laufs. Die drei Durchstiche je einzeln nacheinander auf
`c9df9aa1`, vorher und nachher `docker ps` ohne Container: `make durchstich`, `make durchstich-keycloak` und
`make durchstich-ganzer-weg` Exit 0.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-162`](../done/slice-162-policy-abfragen-modell-pruefen-simulieren-grenzen-und-pfade.md) liegt in `done/`
(Fixture, Einstieg und Double, auf denen der Slice aufbaut), und kein Slice, der dieselben Dateien in `blf-testing`
ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: `make contract-test` führt dann jede Operation der
Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fixture für berechnete Attribute wächst zu einem eigenen
  Modell (Ausdrücke, `dependencyGraph`); der dritte Liefer-Punkt trennt sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Operationen wird in Name, Operation oder
  Typ geändert.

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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil vier Operationen und die Fixture für berechnete Attribute
  zusammenkommen — **Ausgang: entfallen** (drei Liefer-Punkte, die Verifikation zählte ≤ 3; die Fixture für berechnete
  Attribute wuchs nicht zu einem eigenen Modell).
- Eine Zusage der Operationen lässt sich ohne Datenhaltung nicht beobachten; das Szenario wäre eine Erfindung —
  **Ausgang: eingetreten**, behandelt mit Teil-Vermerk statt Szenario (Lesbarkeit, `undisclosed`, Lesestand, Cursor);
  die
  Vermerke stehen in §3 und im Bericht der Szenarien.

**Lücken der Spezifikation, die der Lauf antraf** (kein Szenario liest sie, außer Lücke 10) — **Ausgang: weiter
offen, Träger:
  [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md)**:

1. `POSSIBLE` und `complete` einer abwesenden Identität, wenn keine Regel `call.*` oder `principal.*` liest (Nr. 2 sagt
   „`complete` ist falsch, statt `ALLOW` steht `POSSIBLE`“, Nr. 7 a) „`complete` allein, ob alle Regeln berücksichtigt
   sind“).
2. `unconsidered` einer Liste über Kandidaten mit verschiedenen Typen: die Szenarien führen Kandidaten eines Typs.
3. `matched.permission`, die Reihenfolge von `matched` und ob eine unberücksichtigte Regel darin steht.
4. Die Richtung von `fromId` und `toId` bei einem Schritt `REVERSE` (das Szenario liest beide als Menge),
   `limits.depth` bei verzweigtem Weg und `limits.effort` genau.
5. `check` und `explain` ohne `attributeId` bei `attribute.*`: Fehler des Eintrags oder des Aufrufs.
6. Die Reihenfolge von Form, `limit` und `policy.query` bei den Listen.
7. `identities` ohne aktives Modell: `ACCESS_DENIED` oder leere Liste (Nr. 9 f) (1) nennt allein die Liste über den
   Aufrufer).
8. `reason` und `complete` bei `FAILED` und bei `NOT_ACTIVE`.
9. Eine nicht aktive eigene Identität des Aufrufers bei `SELF` (`SPEC-382` Nr. 2 c) `ACCESS_DENIED` ohne den Port zu
   fragen gegen `DENY`).
10. Aus dem Review (F-13): `SPEC-387` Nr. 7 a) verweist für `limit` auf `SPEC-288`, ohne die Abweisung von `limit` unter
    1 und über der Grenze mit `SCHEMA_VALIDATION_FAILED` für die Listen zu wiederholen. `PQP-SC-26` und `-33` lesen den
    Verweis als Übernahme; ob die Lesart gilt, entscheidet der Architect.

**Abgleich:** `slice-182` (Lücken der Policy-Abfragen) und `slice-193` (Lücken der Policy-Ports, Maschine w2) berühren
sich in Nr. 8 (Ausfall) und Nr. 11 (aktiver Stand je Geltungsraum); beide sind abzugleichen, bevor einer startet.

**Aktiver Stand je Geltungsraum am Double von `PolicyQueryPort`:** Ein Double, das auf den aktiven Stand eines anderen
Geltungsraums zurückfällt, lässt alle Szenarien grün. `slice-163` führt die Isolationsfälle von `PolicyPort`,
`PolicyDataSource`, `SystemRoleProvider` und `CursorKeyProvider`, nicht von `PolicyQueryPort`; er trägt den Gegenstand
nicht — **Ausgang: weiter offen, Träger:
[`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md)**.

**Befunde des Reviews** (`docs/reviews/2026-12-04-slice-177.md`), je Befund ein Ausgang:

| Befund | Ausgang |
|---|---|
| F-1 (MEDIUM) | behoben: `PQP-SC-21` und `-22` führen `object.read` für den Knoten des Wegs und für die Identitäten; die Knoten sind lesbar, die Regel steht mit `ruleId` und `path`. Das Double kennt keine Lesbarkeit der Knoten und nicht mehr als die Spezifikation; `undisclosed` bleibt ohne Fall (Teil-Vermerk von `PQP-SC-22`) |
| F-2 (MEDIUM) | behoben: `PQP-SC-22` führt `a-elsewhere` (Weg besteht, endet am Knoten statt an der Identität, trifft nicht zu); Verletzung `PATH_END_NOT_CHECKED` färbt `PQP-SC-22` |
| F-3 (MEDIUM) | behoben: `PQP-SC-15` (`check`) und `PQP-SC-24`, `-31` (Listen) führen ein allein unberücksichtigtes Verbot neben berücksichtigter Erlaubnis (`POSSIBLE`, `complete` falsch); Verletzung `UNCONSIDERED_PROHIBITION_KEEPS_ALLOW` |
| F-4 (MEDIUM) | behoben: das KDoc nennt beide Listen; `PQP-SC-31` führt die Identität des Aufrufers unter den Kandidaten von `identities` (ausgewertet wie der Handelnde); Verletzung `LIST_CALLER_IDENTITY_AS_ABSENT` |
| F-5 (MEDIUM) | behoben: DoD-Zeilen 1 und 2 nennen die nicht gebauten Teile (§2); die Liefer-Punkte bleiben offen |
| F-6 (MEDIUM) | behoben: der Teil-Vermerk von `PQP-SC-21` nennt `limits.effort` als Untergrenze und `limits.depth` ohne Verzweigung, der von `PQP-SC-22` die Richtung `REVERSE` als Menge und die Lesbarkeit der Knoten |
| F-7 (LOW) | behoben: das KDoc nennt die nicht aktive Identität, über die gefragt wird |
| F-8 (LOW) | behoben: das KDoc nennt keinen Träger mehr; der Träger des aktiven Stands je Geltungsraum steht oben |
| F-9 (LOW) | behoben: die Bindung von `make contract-test` in `harness/README.md` nennt [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) |
| F-10 (INFO) | hingenommen: die Soll-Liste kommt aus dem Katalog, ein gestrichenes Szenario fällt in `PolicyQueryAnswerViolationTest` auf (Menge der Verletzungen gegen die Szenarien); der Plan benennt es |
| F-11 (INFO) | behoben: die Sichtung in §8 nennt, was die Fälle tragen |
| F-12 (INFO) | behoben: die Zeile in `src/test` ist umbrochen |
| F-13 (INFO) | weiter offen als Lücke 10 (von `PQP-SC-26` und `-33` als Übernahme gelesen), Träger: [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md) |

**Befunde der Verifikation**, je Befund ein Ausgang:

| Befund | Ausgang |
|---|---|
| F-1 (LOW) | behoben: `PQP-SC-24` führt `objects` über die eigene Identität des Aufrufers (`ListCall(own = true)`, ausgewertet wie `SELF`); Verletzung `LIST_OWN_IDENTITY_AS_ABSENT` färbt genau `PQP-SC-24` |
| F-2 (MEDIUM) | behoben: Rebase auf `main`, `make gates` und die drei Durchstiche auf dem Stand des Rebase (Belege oben) |
| F-3, F-4 (LOW) | behoben: DoD-Zeilen 1 und 2 nennen die Einschränkungen von `limits`, `path` und `model` |
| F-5 (INFO) | behoben: Lücke 10 führt, dass `PQP-SC-26` und `-33` sie lesen |
| F-6 (INFO) | hingenommen: die Mengen der Verletzungen stammen aus einem Lauf, die Kopplungen nennt das KDoc des Tests |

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Bau, Review, Verifikation, Einarbeitung und Planner sind „gleiche Maschine, anderer Kontext“
(`modul-08-agentenrollen.md`): Subagenten desselben Kontexts der Maschine `open-iam-w1`, kein zweiter Mensch und keine
zweite Maschine. **Nicht nachverifiziert:** Die Behebung der Befunde F-1 bis F-5 der Verifikation (Commits `f26fad05`
bis `3502c409`, Rebase auf `main`) und der neue Beleg (`make gates` und drei Durchstiche auf dem Stand, so meldet es der
Implementer) hat kein Kontext außerhalb des Baus gelesen oder gefahren; der Nachtrag der Verifikation führt es.

- **Ergebnis:** `blf-testing` führt die Szenarien `PQP-SC-14` bis `PQP-SC-37` für `check`, `explain`, `objects` und
  `identities` von
  `PolicyQueryPort` mit Fixture, einem Double (`MemoryPolicyQuery` mit `PolicyQueryDecisions`, `PolicyQueryListings`)
  und einer eigenen Liste von Verletzungen (`PolicyQueryAnswerDefect`), die `PolicyQueryAnswerViolationTest` je
  Szenario rot sieht; `PQP-SC-01` liest `owners`, `roleOwner`, `reviewer` und die Hülle berechneter Attribute von
  `rightsRelevant`. Bau `b3ae4a78`, Stempel `ad446afa`; Einarbeitung des Reviews `f26fad05`, `33f48964`; der
  Verifikation `db5a89e9`, Stempel `c9df9aa1`, Belege `3502c409`. Review `docs/reviews/2026-12-04-slice-177.md`: 0
  HIGH, 6 MEDIUM, 3 LOW, 4 INFO. Verifikation `docs/reviews/2026-12-04-slice-177-verifikation.md`: 0 HIGH, 1 MEDIUM, 3
  LOW, 2 INFO; drei von vier Mutationen am Double rot, M3 grün (V F-1, behoben).
- **DoD, Stand der Closure:** Zeilen 1 bis 3 (Liefer-Punkte): gebaut, soweit sie nicht als nicht gebaut genannt sind;
  die Teil-Vermerke
  (Gültigkeit der Rollen zum Zeitpunkt des Abrufs, vorbehaltene Aktion, Systemrolle, Bedingung entscheidender
  Handlungen, Lesbarkeit und `undisclosed`, Lesestand, Authentisierung des Cursors, `limits.effort` nur als
  Untergrenze, `limits.depth` nur ohne Verzweigung, `REVERSE` nur als Menge, `model` ohne aktives Modell nur für
  `objects` über `SELF` und `check`) bleiben ungebaut, ihre Träger stehen in §3 und §6. Zeile 4 (`make gates`): Beleg
  in §3, Lauf der Closure unten. Zeilen 5 bis 8: gesetzt. Zeile 9 (drei Paarungen) bleibt offen bis `wave-002-ports`
  schließt. Keine Zeile hängt an einer `Proposed`-ADR:
  [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und
  [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) sind `Accepted`.
- **Was hat funktioniert:** Die Mutationsprobe am Double fand, was Fälle und KDoc als stimmig erscheinen ließen: Von
  fünf Mutationen des Reviews färbten drei kein Szenario rot (Weg-Ende, unberücksichtigtes Verbot, Aufrufer unter den
  Kandidaten); die Verifikation fuhr vier Mutationen nach der Einarbeitung: drei rot, eine (`objects` über die eigene
  Identität) grün und danach behoben. Die Lücken der Spezifikation blieben Lücken mit Träger, statt dass das Double sie
  festlegte.
- **Was ging anders als geplant:**
  - **Review F-1 bis F-12:** behoben vor der Closure, je mit Fall und Verletzung, soweit sie Code betreffen; F-10
    hingenommen, F-13 weiter offen als Lücke 10 mit Träger
    [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md).
  - **Verifikation F-1 bis F-5:** behoben (`db5a89e9`, Plan, Rebase); F-2 (MEDIUM) war ein Beleg auf einem Stand, der
    nicht
    auf dem Hauptzweig lag. F-6 hingenommen. Nicht nachverifiziert, siehe Vorbehalt.
  - **Zusatz der Maschine w2:** Die Zeile „Isolationsfälle der Policy-Ports“ in §1 trägt jetzt „Negativtests der
    Abfragen über die Mandantengrenze“ ohne Verweis; `slice-182` und `slice-193` berühren sich in Nr. 8 und Nr. 11 und
    sind abzugleichen (§6).
- **Steering-Loop-Eintrag:** **Benannte Spec-Lücke:** die zehn Lücken in §6 (`complete` ohne `call.*`, `matched`,
  `REVERSE`, `attributeId`, Reihenfolge von Form und `policy.query`, `identities` ohne Modell, `reason` bei `FAILED`,
  nicht aktive eigene Identität, Verweis auf `SPEC-288`), Träger
  [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md).
  **Gelernt:** Ein
  Fall, dessen Aufbau die
  benannte Grenze voraussetzt, wird von einer Umsetzung nach der Spezifikation rot (F-1); zu jeder Zusage, die eine
  Liste und eine Einzelabfrage gemeinsam tragen, gehört der Fall für jeden Rand (Aufrufer, eigene Identität, allein
  unberücksichtigtes Verbot), und jeder Beleg mit Commit nennt einen Commit auf dem Hauptzweig. **Neuer Sensor:**
  keiner;
  **geschärfte Regel:** keine neu; die Klassen mit Zähler ab 3× tragen ihren Ausgang schon, zwei stehen auf `offen`
  (`BEO-ALL/benannt-statt-gebaut-ohne-traeger`, `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf`), die Verkörperung
  liegt
  beim Menschen.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-177.md`, kein Zähler gesetzt:
  `BEO-ALL/pflichtfall-widerspricht-der-zusage` (F-1), `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-3, F-4, V F-1),
  `BEO-ALL/dod-sagt-ungebautes-zu` (F-5, V F-3, V F-4), `BEO-ALL/auslassung-ohne-benennung` (F-6),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-7, F-8), `BEO-ALL/slice-kennung-als-traeger-im-code-kommentar` (F-8;
  mit dieser Closure 2×, `offen`), `BEO-ALL/target-zeile-hinter-dem-inhalt` (F-9), `BEO-ALL/plan-tabelle-neben-dem-code`
  (F-11), `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V F-2) und `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf`
  (Nacharbeit zur Verifikation; **5×, `offen`**). Die übrigen Klassen der Berichte (Zeile über 120 außerhalb
  `src/main`, Soll-Liste und Erwartungsmenge aus dem Ist, Verweis der Spezifikation als Zusage) haben keinen Eintrag;
  die
  Aufnahme liegt beim Menschen. Schwelle 3: Keine Klasse erreicht mit dieser Closure 3× neu; `wave-002-ports` läuft, der
  Lese-Schritt gehört in ihre Closure (`/close-welle`).
- **Folge-Slices:** keiner neu. Träger der offenen Punkte:
  [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md) (Lücken der
  Spezifikation und aktiver Stand je
  Geltungsraum; Abgleich mit `slice-193`), `slice-147` (Signaturstand mit der Liste der Operationen) und das Register.
- **Risiken aus §6:** alle mit Ausgang: einmal entfallen (Größe), einmal eingetreten (Szenarien ohne Datenhaltung, mit
  Teil-Vermerk), die Lücken und der aktive Stand je Geltungsraum weiter offen mit Träger
  [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md).
- **Drei Paarungen:** Anker: keine neue Regel mit Herkunfts-Anker, keine Zeile in `AGENTS.md` oder Reviewer-Skill.
  Folge-Slice: keiner angelegt; der Träger ist
  [`slice-182`](../in-progress/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md).
  Register: die zehn
  Verzeichnisse oben; jedes trägt ein nicht
  leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
jede DoD-Zeile gegen die Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder
Sicherung ein Fall, der unter ihrem Bruch rot wird, auch für den Verbot-Zweig und die Ränder der Entscheidungsfolge;
`BEO-ALL/benannt-statt-gebaut-ohne-traeger` (offen): jeder Teil, den der Slice nicht baut, hat oben seinen Grund oder
einen Träger; `BEO-ALL/eingabepruefung-vor-berechtigung` (offen): die Listen führen verletzte Berechtigung
(`PQP-SC-29`, `-36`: `policy.query`) und verletzte Form getrennt in einem Fall; `check` führt Berechtigung
(`PQP-SC-16`) und Stapelform (`PQP-SC-17`) getrennt;
`explain` führt allein die verletzte Berechtigung (`PQP-SC-20`), keine verletzte Form. Welche Prüfung zuerst gilt, ist
Lücke 6 (§6).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
