# Review-Report: slice-566 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-566` @ `0f1b3ef55` (nicht auf `main`), verglichen mit `cccec450f` auf `main`, das der
Zweig enthält.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan slice-566 (§1 bis §3 mit Zellen und Satztabelle, §6), Code-Review mit Nachschau, Pläne slice-616 und slice-617
- Lauf- und Mutationsprotokolle des Implementers
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) ·
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
- SPEC-124, SPEC-401 Nr. 4, SPEC-402 Nr. 7 und 8, SPEC-457 Nr. 5 und 6, SEC-53, SPEC-542 Anm. 10
- Review zur ADR „Wirkung auf die Ereignisgrundlage“ vom 2026-12-23, noch nicht auf `main` (F-5 dort)

---

## DoD-Punkte

*Ausstehend* heißt: Der Punkt gehört an die Closure. Die Liefer-Punkte sind sicherheitskritisch: Fehlt ein Urheber,
kann eine Person sich über einen Prozess selbst eine Rolle verschaffen.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Lesungen | Code bestätigt, Wortlaut nicht (V-1) | Quelltext gegen SPEC-402 Nr. 7 gelesen; Zellen L, R, T, B, H im Protokoll des Implementers rot; eigene Mutationen unten |
| Durchstich `SEC-53` | Fälle bestätigt, Wortlaut nicht (V-1, V-2) | D1 bis D7 und Da bis Dg im Protokoll rot; eigener Lauf der Klasse grün; eigene Mutationen unten |
| ND-1, ND-3 | bestätigt | beide Protokolle rot (`BasiskompositionTest`, `ProzessKorrelationDurchstichTest`) |
| Tags und Matrix | bestätigt | `make spec-abdeckung` nach dem Merge von `main`: 0 Befunde, die committete Matrix blieb unverändert |
| `make e2e-embedded` vor dem Review bei geänderter Verdrahtung | bestätigt | Protokoll `BUILD SUCCESSFUL` auf `2496617aa`; bis `0f1b3ef55` ändern sich unter `referenzanwendung/`, `blf/` und `iam/` keine Dateien |
| `make gates`, `make stempel-check` | bestätigt für `0f1b3ef55` | Protokoll endet mit „Selbstprobe und Stempel gueltig“, der Gate-Nachweis nennt den Commit |
| E2E an der Closure | ausstehend | Auslöser liegt vor (Dateien unter `referenzanwendung/`) |
| Review | bestätigt | Bericht mit Nachschau, nicht merge-blockierend; die spätere Korrektur zu F-5 prüft dieser Bericht |
| Doku-Update | bestätigt | `docs/user/regelpakete.md` und Sensor-Beschreibung stimmen mit dem Verhalten überein |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | ausstehend | §6 und §7 |

## Schwerpunkt 1: nur der gespeicherte Beleg zählt

**Stimmt mit SPEC-401 Nr. 4 und SPEC-402 Nr. 7 überein.** Eine frühere Eigenschreibung einer Definition mit
Relationspfad gilt in O nur, wenn ihr Beleg zum Ereignisstand passt; eine Auswertung am heutigen Pfad gibt es dort nicht
mehr. Ist der Beleg nicht eindeutig, endet die Instanz nach SPEC-401 Nr. 4 g) mit `PROVENANCE_MISSING`, im Audit
`REJECTED` mit `EVALUATION_ERROR`. Definitionen ohne Pfad werten wie auf `main` aus.

**Kein Weg gefunden, auf dem eine Person als Urheber fehlt.** Die Korrektur nimmt nur Übernahmen weg. Die Urheber
kommen aus dem Träger der gelesenen Position, der nur wächst, dazu aus der Instanz und bei N aus der Versionshistorie.
Eigene Durchstichproben dazu:

| Probe | Ergebnis |
|---|---|
| V1: U ändert den direkt gelesenen Wert und setzt ihn zurück, bevor der erste Schritt schreibt; danach ändert X den Pfadwert | U bleibt Urheber, `OWN_ADVANTAGE_REJECTED`; mit X statt U entsteht die Rolle |
| V2: Zelle H9 über PostgreSQL, für `ASSIGN_ROLE` und `END_ASSIGNMENT`, Änderung durch U oder X, Pfad danach geändert oder nicht | alle acht Abläufe enden `FAILED` nach einem Versuch, ohne Wirkung |
| V3: U schreibt allein die Position im nicht gewählten Zweig eines berechneten Attributs | `OWN_ADVANTAGE_REJECTED`; mit X entsteht die Rolle |

**Kehrseite aus V2:** Auch `END_ASSIGNMENT` unterbleibt, die Person behält die Rolle, und zwar auch dann, wenn der Pfad
unverändert ist. Das ist spec-konform und liegt bei slice-617, steht aber nicht in §6 (V-3).

## Schwerpunkt 2: Antrag an slice-616

**Stimmt.** `REQUEST_ASSIGNMENT` hat im Produktcode keinen Handler und keine Deklaration; der Name steht nur in einer
Meldung. Ohne Befehl gibt es keine Lesung, deren Urheber fehlen könnten. §1, §2, Satztabelle und §6 nennen slice-616,
und dessen Plan führt Befehl, Urheber und Nachweis.

## Schwerpunkt 3: H13

**Der Beleg reicht jetzt.** Die fehlende Mutation habe ich gefahren:

| Mutation | `:blf-process:test` | `ProzessUrheberDurchstichTest` |
|---|---|---|
| nur der Fremdbeitrag der Versionshistorie entfernt | **rot**, 14 Fälle, darunter `N wirkt mit den Mengen seiner eigenen Lesungen` | grün |
| nur die gelesenen Stände entfernt (Implementer) | — | rot, ein bestehender Fall |
| beide entfernt (Implementer) | — | rot, auch der neue Fall |

Im neuen Durchstichfall liefern beide Quellen dieselbe Person, deshalb hält er keine einzeln. Jede Quelle für sich hält
ein anderer Fall. Eine Ergänzung ist nicht nötig.

## Eigene Mutationen im Durchstich

Wegwerfkopie von `0f1b3ef55`; ohne Mutation 20 von 20 Fällen grün, darunter die drei Proben oben.

| Mutation | Ergebnis |
|---|---|
| direkte Lesung ohne Stand | rot, fünf Fälle des Slice, dazu V1 und V3 |
| Berechnung ohne neue Version vereinigt nicht | rot, vier Fälle des Slice, dazu V3 |
| Fremdbeitrag der Versionshistorie | grün, siehe Schwerpunkt 3 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die DoD sagt Ungebautes zu. Punkt 1 verspricht die Stände nach SPEC-402 Nr. 7 f) Einleitung, dazu gehören die Rollen, die die Funktionstrennung liest; Punkt 2 verspricht jede Mutation der Fitness Function, darunter „Prüfung der Funktionstrennung bringt keine Menge“. Diese Prüfung gibt es nicht. Die Satztabelle sagt das, nennt aber keinen Träger; §1, §2 und §6 schweigen. Der Code hat keine Lücke: Ohne die Prüfung gibt es keine Lesung. | SPEC-402 Nr. 7 f), [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Fall W-5, SEC-53 | Plan §2 Punkt 1 und 2, §3 Satztabelle | ja — Textvergleich; kein Handler liest die Lage einer zweiten Rolle | DoD sagt Ungebautes zu |
| V-2 | LOW | Punkt 2 verspricht alle Fälle `SEC-53` und Mutationen im Durchstich. Einige hält nur `make test`: Ruheeintrag, Schranke ohne Wirkung, nebenläufige Relation, neue Relationsart, nicht gewählter Zweig. Die Satztabelle weist den Punkt trotzdem ganz den Zellen D zu. | SEC-53, [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Fitness Function | Plan §2 Punkt 2, §3 Satztabelle | ja — Fälle je Stufe verglichen | DoD-Wortlaut weiter als der Nachweis |
| V-3 | LOW | §6 nennt bei H9 nur das Ende der Instanz, nicht den unterbliebenen Entzug. In slice-616 §1 „Herkunft“ steht noch, slice-566 sage in §2 die Urheber des Antrags zu. | V2; Plan slice-616 | Plan §6; slice-616 §1 | ja — Text | Folgestelle nicht nachgezogen |
| V-4 | LOW | Fünf geänderte Dateien stehen nicht in der Tabelle in §3: `ProcessReadBinding.kt` (neu, trägt die Bindung der Urheber), `AuthorityRules.java`, `InMemory.kt`, `ProzessLadeauditDurchstichTest.kt`, `ProzessHerkunftPruefer.kt`. | Modul 9 §Rücksprungkanten | Plan §3 | ja — Abgleich mit `git diff --name-only` | Plan hinter dem Diff |

**Klasse zu V-1:** Es ist die Klasse von F-2 aus dem Review, dort Antrag und Angebotslage. Vollständig ist sie, wenn §1,
§2 und Satztabelle auch die Funktionstrennung ausnehmen und einen Träger nennen. Naheliegend ist slice-509, das die
Prüfung baut; dessen DoD braucht dafür eine Zeile zu den Urhebern der gelesenen Zuweisungslagen mit dem Fall W-5. Alle
weiteren Ausnahmen der Satztabelle haben einen Träger.

## Risiken in §6

Keines der übergebenen Risiken ist eine verdeckte DoD-Lücke: H9 und das Feld ohne Pfad enden so, wie SPEC-401 Nr. 4 g)
es verlangt. Zwei Risiken tragen noch „bei Closure“ und brauchen einen Ausgang. Der Rest zur Funktionstrennung fehlt
(V-1).

## Verhältnis zu F-5 aus dem Review zur Ereignisgrundlage

Durch Lesen des Codes geprüft, nicht mit einem Lauf. O verliert eine eigene Schreibung, wenn die Wege von O und N
verschieden waren, auch wenn der Schritt auf beiden gleich wirkt.

- **Definitionen, die `main` zulässt:** keine Verschlechterung. Die Bedingung steht auf `main` gleich; slice-566 ergänzt
  nur Urheber.
- **Definitionen mit Relationspfad:** Sie sind mit slice-566 neu zulässig und haben dieselbe Eigenschaft. Der Kreis der
  betroffenen Definitionen wird also größer. Eine Entscheidung zu F-5 muss sie einschließen.

## Plan gegen Diff

Bis auf V-4 hat jede geänderte Datei ihre Zeile in §3, auch über die Sammelzeilen zu Fixtures und Sollformen. Nichts aus
„Ausdrücklich NICHT“ ist mitgebaut.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Objekt- und Relationsbefehle: Lesung der Träger nach dem Wert unter der Sperre, Verhalten bei `unknown` | gelesen, ohne Befund |
| `EventTrigger` bei `RelationChanged.v2`, Definition mit abweichender Relationsart | gelesen, ohne Befund |
| Ungültige gespeicherte Menge eines Regelresultats | gelesen, Ende in `FAILED` nach SPEC-457 Nr. 6 e) |
| `make gates`, `make e2e-embedded`, Integration | nicht selbst gefahren, Protokolle gelesen |
| `make keycloak-e2e-embedded` | nicht gefahren, gehört an die Closure |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD sagt Ungebautes zu · DoD-Wortlaut weiter als der Nachweis · Folgestelle nicht
nachgezogen · Plan hinter dem Diff

## Verdikt

**Merge-blockierend:** nein für den Code. Vor den Häkchen an Punkt 1 und 2 ist V-1 im Plan zu beheben; V-2 bis V-4
passen in dieselbe Änderung. Kein Codewechsel nötig.

**Übergabe:** V-1 bis V-4 an den Planner, der Abschnitt zur Ereignisgrundlage an den Architect.

---

## Nachprüfung an `ec02933db`

**Gegenstand:** alles seit diesem Bericht: Plan zu V-1 bis V-4, neue Fälle zu D8, L11 und W-4, neue Läufe. Am
Produktcode hat sich nichts geändert.

**Ergebnis:** V-1 bis V-4 sind behoben, die neuen Fälle tragen, die Läufe sind grün. Eine von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) verlangte Prüfung fehlt noch
(N-1). Der Bericht oben hat D5 zu Unrecht als vollständig bestätigt.

### Neue Fälle

| Gegenstand | Urteil | Beleg |
|---|---|---|
| D8 (W-2) | bestätigt | Fünf Lagen, je mit U abgewiesen und mit X wirksam. Rot: „nur gewählter Zweig“ in drei Lagen, „ohne neue Version nicht vereinigt“ in fünf, „nur Ursachen des Auftrags“ in vier; `direkt` bleibt dort erwartet grün, weil der Auftrag U trägt |
| L11 (W-6) | bestätigt | Relationsart und Attribut beginnen ohne `unknown`, die Instanz wirkt; Gegenproben mit `CAUSES_MISSING`. Beide verlangten Mutationen rot, am Double und am JDBC-Träger |
| W-4 | bestätigt | Anlage und Ende ohne Bestätigung vereinigen die Urheber des Aufrufs; je zwei Mutationen rot, dazu „Entfernen vereinigt nicht“ in `DormancyTest`. Stufe `make test` nach Auskunft des Architects |
| V-1 bis V-4 | behoben | W-5 liegt mit Zelle und Mutationen in slice-509; Teststufen, Risiken und Dateitabelle sind nachgezogen |

### Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test`, `make contract-test`, `make integration-test`, `make stempel-check`, `make spec-abdeckung` | `a5264d041` | Exit 0; der Commit danach ändert nur Stempel und Matrix |
| `make e2e-embedded`, erster Lauf | `ec02933db` | Exit 2, 24 von 209 Fällen rot |
| `make e2e-embedded`, zweiter Lauf | `ec02933db` | Exit 0, 231 Fälle, keiner übersprungen |
| `make keycloak-e2e-embedded`, `make gates` | `ec02933db` | Exit 0; der Gate-Nachweis nennt den Commit |

Die Ursache des roten Laufs steht nicht im Protokoll. Der Implementer las sie vor dem zweiten Lauf in den
JUnit-Berichten: 24-mal `No such image` zu d-migrate, sonst keine Meldung. Der Koordinator hat diese Ausgabe im
Sitzungsprotokoll nachgesehen; der Verifier hat sie nicht selbst gesehen, die Berichte sind überschrieben. Selbst
geprüft ist, dass das Image danach neu geholt wurde und derselbe Stand dann grün war.

### Findings der Nachprüfung

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Zu W-1/X-1 fehlt Ablauf A-2': Schritt 1 schreibt nach einer fremden Zwischenversion den gleichen Wert, dann folgt `ASSIGN_ROLE` derselben Instanz unter O. D5 prüft den gleichen Wert mit zwei Prozessen, die fremde Version kommt erst nach der Schreibung. Die Mutation „Menge zur verwendeten Version lesen“ steht weder im Plan noch in einem Protokoll. DoD-Punkt 2 sagt beides zu. | [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Fitness Function, W-1 und X-1; SEC-53 | `ProzessUrheberDurchstichTest.kt`, Fall `eine Prozessschreibung aus einer Pfadlesung trägt deren Urheber weiter`; Plan §3, D5 | ja — eigene Probe unten | verlangte Prüfung der ADR fehlt |
| N-2 | LOW | §3 nennt `SpaetereSchemaversionProzessTest.kt`, `JdbcStandCausesTest.kt`, `MutationParticipantTest.kt`, `ArchivedIdentityDeletionTest.kt` und `harness/sensors/test.md` nicht in der Dateitabelle. Die Tabelle der Teststufen spricht von vier Lagen, es sind fünf. Austritt und Bestätigen gibt der Plan an slice-510; auf `main` trägt sie inzwischen slice-623. | Modul 9 §Rücksprungkanten | Plan §3 | ja — Abgleich mit `git diff --name-only` und `main` | Plan hinter dem Diff (wie V-4) |

**Eigene Probe zu N-1**, Wegwerfkopie, ganze Klasse, 19 Fälle:

| Stand | Ergebnis |
|---|---|
| Code unverändert, Ablauf A-2' ergänzt | grün: mit U `OWN_ADVANTAGE_REJECTED`, mit X entsteht die Rolle |
| Mutation: Ein älterer Kandidat liest an eigenen Positionen nur die Urheber der Anlage | A-2' rot, dazu fünf bestehende Fälle; D5 bleibt grün |

Der Code ist also richtig, es fehlt nur der Fall. Die Mutation ist gröber als die der ADR; dass die fünf bestehenden
Fälle auch unter der genauen Fassung rot würden, ist damit nicht belegt.

**Vollständigkeit der Klasse zu N-1.** Die übrigen Zeilen der Fitness Function haben einen Fall und ein rotes Protokoll
oder eine Ausnahme mit Träger: W-5 mit der Funktionstrennung bei slice-509, `EMIT_EVENT` bei slice-296, Bestätigen eines
Ruheeintrags bei slice-623. Zu
[ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) fehlt nichts. Zur Klasse von N-2:
Die Dateitabelle ist einmal ganz gegen `git diff --name-only` zu halten, nicht nur um die fünf Dateien zu ergänzen.

### Verdikt der Nachprüfung

**Abschlussreif:** noch nicht. Der Liefer-Punkt „Durchstich“ ist bis auf N-1 belegt, die übrigen Liefer-Punkte ganz.

**Rest vor der Closure:**

1. A-2' als Fall im Durchstich mit seiner Mutation, Zelle D5 im Plan ergänzen; N-2 im selben Zug.
2. `main` einarbeiten. Konflikt nur im Plan slice-509. Seit `cccec450f` ändert `main` allein Dateien unter `docs/` und
   `spec/`.
3. Danach beide E2E-Targets neu, weil der neue Fall unter `referenzanwendung/` liegt (SPEC-542 Anm. 10 Nr. 6 b) und
   Nr. 7), dazu Matrix, Stempel und `make gates`.
4. Closure-Notiz, Register, Ausgang der beiden Risiken mit „bei Closure“, Paarungen, Häkchen.

---

## Nachprüfung an `bc16336f8`

**Gegenstand:** N-1, N-2, die Abgrenzung des Punkts „Durchstich“ und die neuen Läufe. Gelesen, nichts selbst gefahren.

| Gegenstand | Urteil | Beleg |
|---|---|---|
| N-1 | behoben | Zelle D5a fährt Ablauf A-2' in einer Instanz unter O: mit U abgewiesen, mit X entsteht die Rolle. Die Mutation merkt sich die Urhebermenge je Objektversion und liest für jeden Kandidaten die zur verwendeten Version. Das ist die Vorgabe der [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md). Rot wird allein dieser Fall, die übrigen 18 der Klasse bleiben grün; ohne ihn hielt also kein Fall die Vorgabe |
| N-2 | behoben | Alle vom Slice geänderten Code-, Test- und Werkzeugdateien stehen in §3; fünf Lagen und slice-623 stimmen |
| Punkt „Durchstich“ auf SEC-53 (a) bis (g) | ehrlich abgegrenzt, Träger unvollständig (N-3) | (n) bis (p) und SPEC-401 Nr. 4 a) (1) bis (5) kamen erst mit `8531e1827` auf `main`; der Plan nennt sie als Ausnahme und sagt, dass H0 bis H13 allein Nr. 4 a) (6) belegen |
| `make test`, `make contract-test`, `make spec-abdeckung`, `make stempel-check` | bestätigt | Exit 0 auf `75caf6c78`; danach nur Plan, Matrix und Stempel |
| `make e2e-embedded`, `make keycloak-e2e-embedded`, `make gates` | bestätigt | Exit 0 auf `bc16336f8`; 232 und 15 Fälle, keiner rot oder übersprungen; der Gate-Nachweis nennt den Commit |
| Stand gegen `main` | bestätigt | Der Zweig enthält `main` (`8531e1827`); die E2E-Läufe liegen nach diesem Merge |

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-3 | LOW | slice-617 ist als Träger genannt, übernimmt den Gegenstand aber nicht. Sein Plan nennt SEC-53 (n) bis (p) nirgends, führt die ADR noch als nicht angenommenen Entwurf und plant eine Angabe je Feldbeleg statt der Liste `originalState`. In §1 von slice-566 fehlt die Ausnahme ebenfalls. | [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), SPEC-401 Nr. 4 a), SEC-53 | Plan slice-617, Bezug, §2 und §3; Plan slice-566 §1 | ja — Textsuche | Ausnahme ohne übernehmenden Träger (wie V-1) |

**Einordnung zu N-3:** Eine Schutzlücke durch die Ausnahme habe ich nicht gefunden. Zu (p) vereinigt
`ProcessWaitingSteps` die Urheber des konsumierten Ereignisses schon; zu (n) hält ein Einheitsfall, dass ein Resultat
ohne `BRANCH` nicht in die Wirkung eingeht. Es fehlen die Durchstichfälle; (o) habe ich nicht am Code geprüft.
Vollständig ist die Klasse, wenn slice-617 (n) bis (p) und SPEC-401 Nr. 4 a) (1) bis (5) in DoD und Zellen führt. Alle
übrigen Ausnahmen der Satztabelle sind davon nicht berührt.

### Verdikt

**Abschlussreif:** ja. Die drei Liefer-Punkte sind belegt, und jede von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
[ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) verlangte Prüfung ist vorhanden oder
als Ausnahme mit Träger benannt. N-3 ist eine Planänderung und gehört vor das Häkchen am Punkt „Durchstich“.

**Rest der Closure:** N-3, Closure-Notiz mit Exit und Commit der E2E-Läufe, Register, Ausgang der beiden Risiken mit
„bei Closure“, Paarungen, Häkchen. Solange sich nur Dateien der Ausnahme nach SPEC-054 ändern, gelten die E2E-Läufe
weiter. Der Zweig enthält über den Merge von `plan-start` vier Plan-Commits zu slice-304, slice-614, slice-615 und
slice-630 bis slice-636, die noch nicht auf `main` liegen; sie gehen mit nach `main`.
