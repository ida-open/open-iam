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
