# Review-Report: slice-680 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Entscheidung und Spezifikation, dazu Plan gegen Code.

**Gegenstand:** Zweig `slice-680` @ `1e2d5d22b`, Basis `8a734a333`; darin die Behebung von F-1, F-2 und F-4 des Reviews.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-680 mit den Zellen K-1 bis K-11, W-1 bis W-5, T-1 und T-2; Review vom selben Tag
- [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)
- SPEC-135, SPEC-137 Nr. 11 c) und d), SPEC-166, SPEC-450 Nr. 6, SPEC-542 Anm. 10 Nr. 6 und Nr. 7
- Protokolle und Mutationsausgaben des Implementers

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Kein Fall des Connectors hält, dass `STOPPED` auch einen unbekannten Ausgang nennt, auf den vor dem `STOP` noch ein anderer Fehler folgte. In beiden Läufen von K-6 ist der unbekannte Ausgang der letzte Fehler. Die Mutation „`STOPPED` nennt ihn nur, wenn er der letzte Fehler ist“ überlebt alle Fälle des Connectors. Der Code ist richtig. Es fehlt ein dritter Lauf in K-6: Deaktivieren 503, Entzug der Rolle 429, dann `STOP`. | DoD „`STOP` nach unbekanntem Ausgang“; SPEC-450 Nr. 6 b) | `KeycloakTargetOutcomeTest.kt` · `nach einem unbekannten Ausgang STOP` | ja — Mutation an `Collected.unknown()` | Reihenfolge der Fehler nur einseitig geprüft |
| V-2 | LOW | Zwei Dateien der Behebung von F-1 stehen im Diff, aber nicht in der Dateitabelle: `MemoryContracts.kt` und `ProvisioningTargetCapabilityTest.kt`. Beide Änderungen sind richtig und gehören zu T-2. | Plan slice-680 §3 | Plan §3 · Dateitabelle | ja — `git diff --name-only` | Datei im Diff fehlt im Plan |

## DoD-Punkte

Die ersten drei Punkte sind korrektheitskritisch: Geht ein unbekannter Ausgang verloren, gilt der Auftrag als geklärt,
und ein später wirkender Entzug nimmt ein neu erteiltes Recht wieder weg.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Rang am Connector | erfüllt | K-1 bis K-5, K-8 bis K-11, W-1, W-2 grün, Mutationen rot; „Zellen“ |
| `STOP` nach unbekanntem Ausgang | erfüllt, Beleg mit Lücke V-1 | K-6, K-7, W-3 bis W-5 grün, Mutationen des Plans rot; `OrderProcessor.kt` und `OrderStateMachine.kt` unverändert |
| Testkit | erfüllt | T-1, T-2 grün; ohne den vierten und siebten Fall fallen die Defekte nicht mehr auf |
| Zustands- und Satztabelle | erfüllt | §3; der Satz zu SPEC-135 ist mit K-11 ergänzt |
| Rot vor Grün | erfüllt | selbst gefahren: neun rote Fälle auf `7b1fb5e7f`, fünf auf `431327e36`, wie in §7 |
| Bestand | erfüllt | Umzugsbilanz im Protokoll von `make gates`: 3948 zu 3971 Fällen, keiner bilanzpflichtig |
| Mutationen auf committetem Stand | erfüllt | §7, dazu eigene Läufe |
| Tags und Matrix | erfüllt für den Zweig | `make spec-abdeckung` ohne Befund; Lauf nach dem Merge von `main` offen |
| Port-Signaturen | erfüllt | Prüfung selbst gefahren, ohne Abweichung |
| Integration | erfüllt | Keycloak-Einheit neu gelaufen, `PASS`; `stempel.sh check` selbst gefahren: Exit 0, keine Einheit genannt |
| E2E | erfüllt | „E2E-Auslöser“ |
| `make gates` | erfüllt | Exit 0 auf `0f24250ae`; danach ändert sich allein der Plan |
| Review und Verifikation | erfüllt | Review ohne HIGH, F-1, F-2 und F-4 behoben; dieser Bericht |
| Doku | erfüllt | kein öffentlicher Vertrag geändert; KDoc nennt den Rang |
| Closure-Notiz, Register, Risiken aus §6 | ausstehend | Sache der Closure |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

„Eigen“ heißt: in einer Wegwerfkopie selbst mutiert. „Protokoll“ heißt: Ausgabe des Implementers gelesen.

| Zelle | Ergebnis der Mutation | Beleg |
|---|---|---|
| K-1, K-2 | rot | eigen, zusammen mit K-10; je eigene rote Fälle |
| K-3 | rot | eigen: größtes `Retry-After` der Klasse statt des ersten; Protokoll |
| K-4, K-6, K-9 | rot | eigen, zusammen; je eigene rote Fälle. Zu K-6 siehe V-1 |
| K-5, K-7, K-8 | rot | Protokoll |
| K-10 | rot | eigen; Protokoll |
| K-11 | rot | eigen auf `0f24250ae`: Größe vor Status, Text eines schreibenden Aufrufs gelesen, Grenze beim Lesen entfallen |
| W-1, W-2, W-5 | rot | Protokoll |
| W-3, W-4 | rot | eigen |
| T-1, T-2 | rot | eigen: ohne beide Fälle fünf Defekte unerkannt; am echten Ziel Protokoll |

Eine weitere eigene Probe überlebt ohne Befund: Eine frühere Abweisung geht einer danach fehlenden Anmeldung vor. Beide
sind dauerhaft, und die Spezifikation gibt dafür keinen Rang vor; der Plan lässt das Verhalten ausdrücklich, wie es ist.

## Plan gegen Code

Bis auf V-2 stehen alle geänderten Dateien außerhalb von `stempel/` in §3, und jede dort genannte Änderung ist im Diff.

Der Auftrag nennt vier Abweichungen, ohne sie aufzuzählen. Aus dem Verlauf des Plans abgeleitet sind es diese:

| Abweichung | Bewertung |
|---|---|
| `Retry-After` bei 5xx als vierte Stelle (K-10) | zulässig; SPEC-166 verlangt es, der Plan nennt es |
| Eigene Testklassen statt der geplanten | zulässig; kein Fall geht verloren |
| Weiterer Defekt `STOPPED_NAMES_ANY_FAILURE`, `IGNORES_STOP` auch in `TGT-CT-14` rot | zulässig; schärft T-2 |
| K-3 und K-9 geschärft | zulässig; mehr Fälle, keine Zusage entfällt |

Aus dem Review kamen K-11 und die freie Reihenfolge der Entzüge in T-2 hinzu. Beides steht im Plan. Beim Lesen gilt für
eine angenommene, zu lange Antwort weiter `OPERATION_REJECTED`.

## E2E-Auslöser

Der Diff von `8a734a333` bis `1e2d5d22b` nennt keine Datei unter `referenzanwendung/`, `referenzanwendung-typen/`,
`tools/` oder im Rahmen des Builds. Nach SPEC-542 Anm. 10 Nr. 7 löst er kein E2E aus.

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung` | `4837871d1`, Angabe des Implementers | Exit 0; Protokolle gelesen, nicht wiederholt. Sie nennen den Commit nicht. |
| `make gates` | `0f24250ae`, Angabe des Implementers | Exit 0; Protokoll gelesen, nicht wiederholt |
| Tests des Connectors | `0f24250ae`, eigen | 181 Fälle grün |
| Tests von Worker und Testkit | `15577530c`, eigen | 341 und 1625 Fälle grün |
| Eigene Mutationen | `15577530c`, K-11 auf `0f24250ae` | „Zellen“ |
| Rot vor Grün | `7b1fb5e7f`, `431327e36`, eigen | neun und fünf Fälle rot |

`Rejections.kt` und die Fälle zu K-6 sind zwischen `15577530c` und `1e2d5d22b` unverändert; V-1 gilt für den Endstand.

## Offen, kein Befund

- Läufe nach dem Merge von `main`: Matrix, ungültig gewordene Stempel, `make gates`.
- Das `Retry-After` nach `STOPPED` (F-3 des Reviews) trägt slice-660 mit U-71.
- F-5 der Nachschau (Zeitgrenze ohne den Text der Antwort) ist Bestand und braucht einen Folge-Slice.

## Verdikt

**Bestätigt: ja.** Der Slice baut, was Plan und Spezifikation verlangen; kein HIGH, kein MEDIUM. V-1 und V-2 sind je
eine kleine Ergänzung und gehören in diesen Slice, eine weitere Verifikationsrunde brauchen sie nicht.
