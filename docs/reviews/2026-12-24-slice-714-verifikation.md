# Review-Report: slice-714 — Verifikation — 2026-12-24

**Review-Art:** Verifikation (Modul 11) — gegen DoD und Spezifikation, dazu Plan gegen Code.

**Gegenstand:** Zweig `slice-714` @ `be7da8742`, Basis `e51c80c4b`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-714 mit den Zellen Z-1 bis Z-13, Protokolle und Mutationsausgaben des Implementers
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md)
- SPEC-135, SPEC-162, SPEC-163 und SPEC-678 Nr. 1 in der Fassung auf `main` @ `cbe1e3d51`; SPEC-119 Nr. 3,
  SPEC-450 Nr. 6, SPEC-542 Anm. 10 Nr. 6 und Nr. 7

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Drei Eigenschaften des Codes hält kein Fall; der Code ist in allen dreien richtig. (a) Ein TLS-Fehler im Text einer 2xx ist vorübergehend, nicht `TRANSPORT_NOT_SECURED`; Z-9 prüft allein das Schließen der Verbindung. (b) Über `MAX_BODY` holt der Connector den Text nicht weiter. (c) `STOPPED` nach einer gelungenen Anlage trägt die Kennung; der Worker kennt sie dann schon aus `recordDelivered`. Keine Zelle und kein DoD-Satz sagt sie zu. | Modul 11, bewusstes Brechen | `Transport.kt` · `onError`, `source.cancel()`; `KeycloakTarget.kt` · `externalId = id` | ja — je eine Mutation, alle 196 Fälle bleiben grün | Eigenschaft ohne Fall |

## DoD-Punkte

Die drei Liefer-Punkte sind korrektheitskritisch: Ein hängender Aufruf hält einen Entzug auf, und ein zweites Senden
ohne Schreibentscheid schreibt einen überholten Stand ins Ziel.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Eine Frist je Aufruf | erfüllt | Z-2 bis Z-4, Z-7, Z-8; „Zellen“ |
| Ausgang nach dem Status | erfüllt | Z-1 bis Z-6, Z-9; „Zellen“ |
| Schreibentscheid vor dem zweiten Senden | erfüllt | Z-10 bis Z-12; `beforeWrite` steht an genau einer Stelle, direkt vor dem Senden und nach dem Token |
| Zustands- und Satztabelle | erfüllt | §3; der Absatz „Text der Antwort“ in SPEC-135 ist auf `main` und im Zweig gleich |
| Rot vor Grün | erfüllt | selbst gefahren auf `edc4dc93c`: 12 von 15 Fällen rot, wie in §7 |
| Bestand | erfüllt | Umzugsbilanz: 4126 zu 4141 Fällen, keiner bilanzpflichtig; keine bestehende Testklasse geändert |
| Mutationen auf committetem Stand | erfüllt | §7 und eigene Stichprobe |
| Tags und Matrix | erfüllt für den Zweig | `make spec-abdeckung` ohne Befund; nach dem Merge von `main` neu zu erzeugen |
| Port-Signaturen | erfüllt | Prüfung selbst gefahren, ohne Abweichung |
| Integration | erfüllt | „Stempel der Integration“ |
| E2E | erfüllt | „E2E-Auslöser“ |
| `make gates` | erfüllt | Exit 0 auf `44a7ffed5`; danach ändert sich allein der Plan |
| Review und Verifikation | erfüllt | Review ohne HIGH und MEDIUM; dieser Bericht. Offen ist die Behebung von F-1 |
| Doku | erfüllt | kein öffentlicher Vertrag geändert; beide KDocs nennen die Frist über den ganzen Aufruf. Genauigkeit: F-1 des Reviews |
| Closure-Notiz, Register, Risiken aus §6 | ausstehend | Sache der Closure |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

„Eigen“ heißt: auf `be7da8742` in einer Wegwerfkopie selbst mutiert, mit eigenem Eingriff. „Protokoll“ heißt: Ausgabe
des Implementers gelesen.

| Zelle | Mutation | Ergebnis | Beleg |
|---|---|---|---|
| Z-1, Z-3, Z-5 bis Z-9, Z-12 | wie im Plan | rot | Protokoll |
| Z-2 | Frist beginnt mit jedem Stück neu | rot | eigen |
| Z-4 | Token ohne wirksame Frist | rot | eigen; die übrigen zwei Protokoll |
| Z-10 | zweites Senden ohne Rückfrage; Rückfrage vor dem Token | rot | eigen, zwei Läufe; der erste färbt auch Z-12 |
| Z-11 | `failure` bleibt leer | rot | eigen |
| Z-13 | schließt nach jeder Antwort auf einen schreibenden Aufruf | rot | eigen; allein der Lauf mit 200 der Länge 0 findet sie, wie §7 sagt |

Z-2, Z-4, Z-11 und Z-13 liefen in einem gemeinsamen Lauf; rot waren genau die vier zugehörigen Fälle.

## Spezifikation

| Stelle | Ergebnis |
|---|---|
| SPEC-135, Tabelle und „Text der Antwort“ | eingehalten; `Location` und `Retry-After` kommen aus den Kopfzeilen |
| SPEC-162, SPEC-163 | eingehalten; der Verbindungsaufbau hat seine eigene Grenze |
| SPEC-678 Nr. 1, „Zeitgrenze“ | eingehalten. Der Aufbau zählt in die 30 s; der Aufruf endet damit früher als die erlaubte Summe von 35 s, nie später. Ein eintreffender Teil verlängert die Frist nicht. |
| SPEC-678 Nr. 1, Ablauf des Aufbaus vor einem schreibenden Aufruf | allgemein vorübergehend, für Keycloak gilt SPEC-135: unbekannt. So gebaut. |
| SPEC-119 Nr. 3, SPEC-450 Nr. 6 b) | eingehalten; zwischen `PROCEED` und dem Senden liegt kein weiterer Aufruf am Ziel |

## Plan gegen Code

Alle geänderten Dateien außer dem Plan selbst stehen in §3, und jede dort genannte Änderung ist im Diff.
`TargetTimeouts`, Testkit, Worker und JDBC sind unverändert, wie §1 es verlangt.

## Stempel der Integration

`stempel.sh integration-hash` ergibt für `integration-open-iam-connector-keycloak-jdk21` am Endstand `813fd601e803…`.
Derselbe Wert steht im Stempel und im Protokoll des Laufs mit `gelaufen PASS`. `stempel.sh check`: Exit 0, keine
Einheit ohne gültigen Stempel genannt.

## E2E-Auslöser

Außerhalb von `docs/` und `stempel/` ändert der Diff allein Dateien unter
`iam/adapters/driven/connectors/open-iam-connector-keycloak/src/`. Nach SPEC-542 Anm. 10 Nr. 7 löst er kein E2E aus.

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung` | `17e59e278`, Angabe des Implementers | Exit 0; Protokolle gelesen, nicht wiederholt. Sie nennen den Commit nicht. |
| `make gates` | `44a7ffed5`, Angabe des Implementers | Exit 0; Protokoll gelesen, nicht wiederholt |
| Alle Tests des Connectors, JDK 21 | `be7da8742`, eigen | 196 Fälle grün, bei einer Systemlast um 30 |
| Eigene Mutationen und Proben | `be7da8742` | „Zellen“ und V-1 |
| Rot vor Grün | `edc4dc93c`, eigen | 12 von 15 Fällen rot |

Zu F-2 des Reviews (Zeitgrenze von 1 s unter Last): In keinem der sieben eigenen Läufe auf `be7da8742` wurde ein Fall
rot, den die Mutation nicht erklärt. Das schließt den Fall nicht aus; die vorgeschlagenen 3 s bleiben sinnvoll.

## Offen, kein Befund

- F-1 des Reviews geht in den Slice ein, F-2 ist empfohlen. Beide ändern Quellen des Connectors, also werden die Stempel
  ungültig: danach `make test`, `make integration-test` und `make gates` neu. Eine neue Verifikation braucht das nicht,
  solange allein KDoc und die Zeiten im Test sich ändern.
- Läufe nach dem Merge von `main`: Matrix, ungültig gewordene Stempel, `make gates`.
- `PTC-CT-28` als Vertragsfall für jeden Connector (§6): Ausgang bei der Closure.

## Verdikt

**Bestätigt: ja.** Der Slice baut, was Plan und Spezifikation verlangen; kein HIGH, kein MEDIUM, kein LOW. V-1 blockiert
nicht; (a) und (b) lassen sich mit F-1 und F-2 zusammen schließen.
