# Slice slice-696: Validierungen am Prozessbefehl auswerten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-461` Nr. 3 a) bis d) und f), Nr. 6 · `SPEC-401` Nr. 1, Nr. 3 b) und e), Nr. 4 d) ·
`SPEC-440` Nr. 5 · `SPEC-123`, „Ausgewertete Regeln“ a) bis c) · `SPEC-340` Nr. 3 d) · `SPEC-402` Nr. 7 f) (offene
Frage in §6) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ändert ein Prozess ein Objekt oder eine nicht verwaltete Relation, gelten dieselben Validierungen wie bei
der Änderung durch eine Person. Eine verletzte Validierung verhindert die Änderung, und das Audit nennt sie. Ein eigener
Vorteil geht dabei vor: Verletzt der gesperrte Stand N eine Validierung und nützte er der auslösenden Person, wirkt der
Stand des Ereignisses O.

**Die Lücke:** [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) schließt die
Validierungen an die Objektbefehle an,
[slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) baut die Objektbefehle eines
Prozesses ohne sie. Bis zu diesem Slice schreibt ein Prozess Werte und Relationen, die eine Validierung abwiese.

**Ist im Code** (Zweig von slice-650): `ObjectProcessObjectCommands.kt` prüft in der Vorbereitung Schema, Teilnehmer,
eigene Vorteile und Eindeutigkeit; `ObjectProcessRelationCommands.kt` prüft Enden, Teilnehmer und eigene Vorteile. Beide
führen `execute` als `apply` nach `prepare` aus. Der Anschluss gehört hinter die letzte dieser Prüfungen, einmal je
Handler. Die Auswertung selbst (`CommandValidation`, `ObjectValidations`) liefert slice-302 und bleibt unverändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine pseudonymisierten Attribute in Validierungen —
  [slice-615](slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) liefert den
  Vergleich.
- Keine ungezählte Wiederholung bei `PSEUDONYMIZATION_UNAVAILABLE` —
  [slice-633](slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md). Dieser Slice
  hält allein fest, dass der Code keinen Rückgriff auf O auslöst.
- Kein `DECIDE` und kein `REQUEST_ACTION` — [slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
- Keine Szenarien `PSEUDO-E2E-024` (d) und (e) —
  [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
- Kein eigener Vorteil einer neuen, ruhenden Beziehung —
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md).
- Kein Rückgriff auf O, wenn N ohne eigenen Vorteil an einer Validierung scheitert: `SPEC-401` Nr. 4 d) führt ihn nicht.
  Ob ein Prozess dann weiterlaufen soll, ist eine offene Frage an den Operator; dieser Slice nimmt sie nicht vorweg.
- Keine Validierung bei `ASSIGN_ROLE`, `END_ASSIGNMENT` und `REQUEST_ASSIGNMENT`: Sie schreiben keine nicht verwaltete
  Relation (`SPEC-461` Nr. 3 a)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Objektbefehle:** `CREATE_OBJECT` und `UPDATE_OBJECT` eines Prozesses werten die Validierungen am vorgesehenen
      Stand aus. Eine Verletzung ist `CommandRejected` mit `VALIDATION_RULE_REJECTED`, ohne Teilzustand.
- [ ] **Relationsbefehle:** Dasselbe gilt für `CREATE_RELATION`, `DELETE_RELATION` und `REPLACE_RELATION` am
      Objekt der Quelle.
- [ ] **Vorrang des eigenen Vorteils:** Verletzt N eine Validierung und bringt einen eigenen Vorteil, wirkt O
      (`OWN_ADVANTAGE_FALLBACK`); fällt die Vorteilsprüfung aus, gilt ihr Fehler.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review; die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessObjectCommands.kt` | update | Auswertung nach Vorteil und Eindeutigkeit; `evaluations` am Ereignis |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessRelationCommands.kt` | update | Auswertung nach der Vorteilsprüfung; `evaluations` am Ereignis |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessCommands.kt`, `ObjectComponent.kt` | update | beide Handler erhalten die Bindung der Validierungen aus slice-302 |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectValidations.kt` | Abgleich | wiederverwendet; geändert nur, wenn die Aufrufform nicht passt |
| `ObjectProcessObjectCommandsTest.kt`, `ObjectProcessRelationCommandsTest.kt` (`blf-engine`) | update | Zellen der Stufe Unit |
| `blf-process`: `ProcessCommandStepTest.kt` oder der Träger, den slice-650 für P20 führt | update | W1 bis W5: Wahl zwischen N und O |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, `BlfModelComposition.kt` | update | produktive Bindung |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt`, `ValidierungDurchstichTest.kt` (aus slice-302) | update | Zellen der Stufe E2E |
| `docs/user/regelpakete.md` | update | Validierungen gelten auch für Prozesse; Folge für den Prozess |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa acht Kotlin-Dateien, 19 Zellen, drei Liefer-Punkte.

**Zustandsraum:** Befehlsart (fünf) × Ergebnis der Validierung (zugelassen, verletzt, Auswertungsfehler, keine Regel,
keine Wirkung) × Weg (Standwahl mit `prepare`/`apply`, `execute`) × eigener Vorteil (nein, ja, Prüfung fällt aus) ×
Eindeutigkeit (frei, verletzt). Rangfolge: eigener Vorteil vor Eindeutigkeit vor Validierung.

U ist die auslösende Person, N der gesperrte Stand, O der Stand des Ereignisses.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | `CREATE_OBJECT` und `UPDATE_OBJECT`, je zugelassen und verletzt; die Regel liest den neuen Wert | zugelassen: geschrieben; verletzt: `CommandRejected` mit `VALIDATION_RULE_REJECTED`, kein Objekt, keine Version, kein Ereignis der Änderung | Unit, E2E | keine Auswertung; sie liest den gespeicherten Wert |
| A2 | `CREATE_RELATION` und `DELETE_RELATION`, je zugelassen und verletzt; die Regel zählt die Beziehungen der Quelle | wie A1, die neue Beziehung zählt mit, die entfernte nicht | Unit, E2E | ein Relationsbefehl ist ausgenommen; `DELETE_RELATION` gilt als Entzug ohne Validierung |
| A3 | `REPLACE_RELATION`, verletzt allein der Zwischenstand; verletzt der Endstand | geschrieben, eine Auswertung je Regel; abgewiesen, die bisherige Beziehung bleibt | Unit | Auswertung nach dem Entfernen vor dem Anlegen |
| A4 | Zwei Pakete, zwei Regeln verletzt, eine nicht zutreffend, eine ohne `when` | alle ausgewertet; `rejections` nach `packageId`, `ruleId` | Unit | Abbruch nach der ersten; Folge der Aktivierung |
| A5 | Befehl ohne Wirkung an einem Objekt, das eine Validierung verletzt; `UPDATE_OBJECT`, `CREATE_RELATION`, `DELETE_RELATION`, `REPLACE_RELATION` | `NO_EFFECT`, keine Auswertung, kein Ereignis | Unit | die Auswertung läuft vor der Entscheidung über die Wirkung |
| A6 | Auswertungsfehler: ruhende Beziehung bestimmt das Ergebnis (`EVALUATION_BASIS_DORMANT`); Ausdruck scheitert (`EVALUATION_ERROR`); auch bei `DELETE_RELATION` | Abweisung mit dem Code, nichts geschrieben | Unit | der Fehler gilt als „nicht verletzt“ |
| A7 | Regelstand nicht ladbar | keine Wirkung; der Versuch erfasst die Ladeabweisung wie am Objektport | Unit, E2E | der Ladefehler gilt als leerer Regelbestand |
| A8 | Handler ohne gebundene Validierungen, mit und ohne aktiven Regelstand | `PORT_NOT_CONFIGURED`, keine Wirkung; ohne Regelstand geschrieben | Unit | fehlende Bindung schreibt |
| A9 | `ASSIGN_ROLE` und `END_ASSIGNMENT` mit verletzter Validierung auf `identity` | beide wirken, keine Auswertung | Unit | die Auswertung hängt am gemeinsamen Befehlsweg |
| B1 | Objektbefehl verletzt Eindeutigkeit und Validierung, ohne Vorteil | `UNIQUENESS_VIOLATED`, keine Auswertung | Unit | Validierung vor Eindeutigkeit |
| B2 | Befehl einer Activity (`execute`), zugelassen und verletzt; die Activity fängt die Ausnahme | wie A1 und A2; der Versuch gilt als gescheitert, Wirkungen früherer Befehle des Schritts entfallen | Unit | allein `prepare` der Standwahl wertet aus; die gefangene Ausnahme zählt als Erfolg |
| B3 | Verletzung über alle Versuche; Verletzung, die vor dem zweiten Versuch behoben ist | nach dem letzten Versuch `FAILED`; der zweite Versuch wirkt genau einmal; keine Aufzeichnung der `commandId` vor der Wirkung | Unit, E2E | ungezählte Wiederholung; die Abweisung ist als Ergebnis aufgezeichnet |
| W1 | N verletzt eine Validierung und nützt U, O nicht; je ein Objekt- und ein Relationsbefehl | O wirkt (`OWN_ADVANTAGE_FALLBACK`), der folgende `END_ASSIGNMENT` für U wirkt; von N bleibt kein Zustand | Unit, E2E | **die Validierung bricht vor der Vorteilsprüfung ab** |
| W2 | dieselbe Verletzung ohne Vorteil | `VALIDATION_RULE_REJECTED`, kein Rückgriff, gescheiterter Versuch | Unit, E2E | jeder Fehler von N führt zu O |
| W3 | N verletzt eine Validierung, die Vorteilsprüfung fällt aus: `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` | deren Fehler, kein Rückgriff, kein gezählter Versuch | Unit | der Validierungsfehler verdrängt den Ausfall |
| W4 | N nützt U, und die Validierung endet mit `EVALUATION_BASIS_DORMANT` bzw. `EVALUATION_ERROR` | O wirkt | Unit | allein `VALIDATION_RULE_REJECTED` tritt hinter den Vorteil zurück |
| W5 | Rückgriff auf O, O verletzt selbst eine Validierung; N endet mit `PSEUDONYMIZATION_UNAVAILABLE` (gestellter Fehler) | `VALIDATION_RULE_REJECTED` für O, keine Wirkung; kein Rückgriff | Unit | O wirkt ungeprüft; der Ausfall führt zu O |
| D1 | Audit bei Erfolg, bei Abweisung je Versuch und nach dem Rückgriff | `evaluations` nennt jede Auswertung des gewählten Kandidaten, auch ohne Treffer; Abweisung `REJECTED` mit Code und abweisender Regel, Handelndem, Paket und `decisionId` der Instanz; kein Attributwert in Audit, Fehler und Log | Unit, E2E | Auswertungen fehlen; die von N stehen am Ereignis von O; der Wert steht im Fehler |
| D2 | die Validierung liest ein verbundenes Objekt, dessen Stand eine andere Person schrieb | Urheber des Befehls nach der Antwort auf die Frage in §6 | Unit | die Urheber fehlen bzw. stehen entgegen der Antwort darin |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-461` Nr. 3 a): Anlegen und Ändern, Relation anlegen und entfernen, gleich wer schreibt; am neuen Stand | A1 bis A3, B2 |
| a), Satz aus slice-302: ohne Wirkung keine Auswertung | A5 |
| b): `when` wahr oder fehlend; alle Validierungen; `rejections`; Reihenfolge nach der Eindeutigkeit; nichts gespeichert | A4 · A4 · A4 · B1 · A1, A2 |
| c): Fehler der Auswertung | A6 |
| d): `DELETE_RELATION` und `REPLACE_RELATION` eines Prozesses bleiben geprüft | A2, A3 |
| e): Zurückschreiben | Ausnahme: kein Befehl eines Prozesses |
| `SPEC-401` Nr. 3 b): Vorbereitung führt alle fachlichen Prüfungen aus und schreibt nichts | A1, W1 |
| Nr. 3 e): `CommandRejected` mit `event`; Rollback; keine Aufzeichnung; Folge nach `retryPolicy` | A1, D1; B2; B3; B3 |
| Nr. 3 e) (3): Ausfall der Vorteilsprüfung ohne Versuch | W3 |
| Nr. 3 e) (3): `PSEUDONYMIZATION_UNAVAILABLE` ohne Versuch | Ausnahme: [slice-633](slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); kein Rückgriff W5 |
| Nr. 4 d) mit `SPEC-440` Nr. 5: der eigene Vorteil und der Ausfall seiner Prüfung gehen der Validierung vor, sonst gilt der zuerst gefundene Fehler | W1, W3, W4; W2 |
| `SPEC-123`, „Ausgewertete Regeln“ a) bis c) | D1; ausgeführte `EVALUATE_RULE` der Instanz [slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) |
| `SPEC-041` i): Ladeaudit | A7 |
| `SPEC-402` Nr. 7 f) | D2 |
| [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 | W1, W2; die Fitness Function wird beim Übergang nach `in-progress` Zeile für Zeile zugeordnet |
| DoD Objektbefehle / Relationsbefehle / Vorrang | A1, A4 bis A9, B1 bis B3, D1, D2 / A2 bis A6, D1, D2 / W1 bis W5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md),
[slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) und
[slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) liegen in `done/`, die Frage
in §6 zu `SPEC-402` Nr. 7 f) ist in der Spezifikation entschieden, und der Operator hat den Bau freigegeben. Der Planner
liest §3 dann gegen den Stand auf `main`.
[slice-633](slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) und
[slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) ändern dieselben Dateien (`Basiskomposition.kt`
und `soll.tsv` bzw. `ObjectProcessObjectCommands.kt`); dieser Slice läuft nicht neben ihnen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) beginnt, bevor `wave-004-kern`
schließt und damit vor dem ersten Release (`wave-008-release`): Bis dahin umgeht ein Prozess jede Validierung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Relationsbefehle (A2, A3 und ihr Teil von W1) gehen in einen eigenen Slice, der
  dieselbe Bindung nach außen trägt.
- `in-progress` → `open` (blockiert): Die Auswertung aus slice-302 lässt sich in der Vorbereitung nicht ohne Schreibung
  aufrufen; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Offene Frage an den Architect, vor dem Start zu klären:** Bringt ein Stand, den eine Validierung liest, seine
  Urheber in den Befehl ein? `SPEC-402` Nr. 7 f) verlangt das für jede Bedingung nach `SPEC-401` Nr. 2, die einen Stand
  liest; Nr. 2 nennt die Validierungen aber nicht, und keine Ausnahme nennt sie. Empfehlung: ja. Sonst kann U eine
  Validierung durch eine Änderung am verbundenen Objekt öffnen und erscheint nicht unter den Urhebern der Wirkung, die
  sie dadurch erhält. Die Vorteilsprüfung läuft vor der Validierung; bei „ja“ müssen die gelesenen Stände deshalb vor
  ihr feststehen — **Ausgang:** offen; bei der Closure.
- Ein bestehender Prozess kann nach diesem Slice an einer Validierung scheitern, die er bisher umging. Es gibt noch kein
  Release; `docs/user/regelpakete.md` nennt die Folge — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine` und die
Referenzanwendung, dazu Tests in `blf-process`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
