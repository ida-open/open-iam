# Nachschau-Report: slice-065 — 2026-12-02

**Review-Art:** Nachschau zu [Review slice-065](2026-12-02-slice-065.md): prüft allein die behobenen Findings
F-1 bis F-8 und den Spec-Commit. Keine neue Runde.

**Vorbehalt:** Reviewer auf w2 (wie im ersten Lauf); gebaut hat w3. Die Angaben von w3 sind nachgeprüft, jede Aussage
unten trägt einen eigenen Lauf.

**Gegenstand:** `d2378e0` (Code, Fälle, CO-002, Plan) und `e1cc3cb` (nur Spec); Stand `e1cc3cb`, Zweig `review-065b`.

**Skill:** `.harness/skills/reviewer.md` Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

## Ausgang je Finding

| F | Ausgang | Beleg (eigener Lauf) |
|---|---|---|
| F-1 | geschlossen | Fall `eine Abweisung des Deaktivierens gilt nicht, wenn danach das Lesen vorübergehend scheitert …` grün; Mutation N-M1 (die Abweisung gewinnt gegen den Lesefehler) rot, 1 Fall; N-M2 (Auswahl umgekehrt: erste dauerhafte vor nicht dauerhafter) rot, 2 Fälle |
| F-2 | geschlossen | Fall `scheitert ein Entzug, gehen die nach ihm sortierten dennoch raus …`; Mutation „Schleife ohne `failures.attempt`“ rot, 1 Fall |
| F-3 | geschlossen | Fall `eine Realm-Rolle und eine Gruppe mit demselben Namen sind verschieden`; Mutation „Art aus dem Schlüssel“ rot, 1 Fall |
| F-4 | geschlossen als geführter Zwischenstand | Zeile in `CO-002` (Geltungs-Konfiguration, Auflösungs-Trigger, Verifikation), §3 und §6 des Plans; Träger `slice-058`. Dass der Connector unter der Pflichteinrichtung Clients findet, bleibt unbelegt, und der Plan sagt das |
| F-5 | geschlossen | `TEMPORARY` enthält `RETRYABLE`; Fall `bei 429 gehen die übrigen Entzüge dennoch raus …` grün; Mutation „429 hält an“ rot, 1 Fall; Spec stimmt mit Code (SPEC-220 Nr. 5 c)) |
| F-6 | offen, LOW | Nr. 11 c) (2) ist zielneutral gefasst (HTTP-Codes in `SPEC-220` Nr. 5 c)); der Satz zu Zielen mit Sitzung ist unverständlich, JDBC ohne Fall (N-2) |
| F-7 | geschlossen | `SPEC-135`, `SPEC-220` Nr. 5 b) und Nr. 10 b) lesen sich wie der Code (Lesen scheitert, `apply` sendet zuerst die Entzüge und liefert `ACCEPTED`); Satz 2 von c) nennt das dauerhaft scheiternde Lesen |
| F-8 | geschlossen in der Spec, nicht im Code (N-3) | `TGT-CT-14`, `PROV-E2E-022` und die Formel in `PROV-E2E-019` stehen in der Spec |
| F-9 | geschlossen | KDoc von `readFailed` nennt `ACCEPTED` |

## Findings der Nachschau

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Antwort zur Lebendigkeit (c): Dauernd 429 führt nicht zu einem stillen Verlust. Jeder Versuch sendet alle Entzüge (die nach einem 429 sortierten kommen jetzt an), endet `RETRYABLE` mit gezähltem Versuch, nach `PROVISIONING_MAX_ATTEMPTS` (8) `QUARANTINED`/`RETRIES_EXHAUSTED` (`SPEC-165`); jeder Schreibaufruf geht über `beforeWrite` und bleibt im Schreibbudget. Offen bleibt `Retry-After`: `SPEC-166` verlangt `max(Backoff, r)`; `ConnectorFailure.retryAfter` wird in `open-iam-provisioning` nirgends gelesen, und die übrigen Entzüge gehen nach einem 429 ohne Wartezeit raus (je Versuch ein Aufruf mehr, von w3 genannt). Das Erste gilt schon vor slice-065. | `SPEC-166`; `SPEC-165`; `SPEC-119` Nr. 3 | `OrderStateMachine.kt` · `nextRunAt = now.plus(ProvisioningLimits.backoff(order.attempts)),` | ja — `grep retryAfter` | Rate-Limit ohne `Retry-After` |
| N-2 | LOW | Wortlaut ohne Wirkung auf den Code: In `SPEC-137` Nr. 11 c) (2) ist „statt auf den nächsten Versuch zu warten, wo das Ziel dafür getrennte Aufrufe oder Transaktionen kennt, mit ihnen (SPEC-450 Nr. 6 f))“ nicht zu lesen (was gilt für ein Ziel mit einer Transaktion?); in `SPEC-220` Nr. 5 b) sagt „Ihr Entzug fehlt nicht“ nicht, wessen. Für JDBC mit Sitzung führt `TGT-CT-14` `notApplicable`, ein eigener Fall fehlt (w3 nennt es). | `SPEC-137` Nr. 11 c) (2); `SPEC-220` Nr. 5 b) | `spec/specification.md` · `wo das Ziel dafür getrennte Aufrufe oder Transaktionen kennt` | nein | Spec-Satz nicht lesbar |
| N-3 | INFO | Antwort zu (d): `TGT-CT-14` und `PROV-E2E-022` stehen allein in der Spec; kein Test trägt die Kennung, wie bei `TGT-CT-12` und `PROV-E2E-019`, und kein Rahmen für `TGT-CT` ist gebaut. Die Fälle des Keycloak-Connectors decken `TGT-CT-14` bis auf eine Reihenfolge: dritter Fall „in beiden Reihenfolgen“ hat allein „Abweisung zuerst, unbekannter Ausgang danach“ (`put = 403, delete = 500`), nicht die umgekehrte. Die Fälle von `PROV-E2E-022` liegen in `ProvisioningTest` ohne Kennung. | `TGT-CT-14`; `PROV-E2E-022` | `KeycloakTargetKindsTest.kt` · `disabling(put = 403, delete = 500)` | ja — Lesen | Pflichtfall ohne Träger im Code |

## Spec-Commit `e1cc3cb` (b)

Gegen `SPEC-137` Nr. 11 a) bis e), `SPEC-135`, `SPEC-166`, `SPEC-220`, `SPEC-450`,
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p): widerspruchsfrei bis auf N-2.
Nicht überschießend: Die Änderungen führen aus, was p) („führt das System auch dann aus“,
„gilt nie als erfolgreich“) verlangt; der Halt bei 429, der p) verengte, ist weg, und `SPEC-166` wird nicht mehr als
Träger eines Halts genannt. Kein Slice, keine ADR, Welle oder Commit in `spec/` (die Zeile der Historie nennt allein
Spec-Stellen); Zeilenlänge im Text höchstens 120. Die vier Festlegungen (1) bis (4) haben jetzt Pflichtfälle
(`TGT-CT-14`, `PROV-E2E-022`); ob sie ausführbar sind: N-3.

## Läufe

| Befehl | Exit | Maßgebliche Zeilen |
|---|---|---|
| `bash tools/repo/gradle.sh test` (Stand `e1cc3cb`) | 0 | `KeycloakTargetTest`, `KeycloakTargetKindsTest` zusammen 45 Fälle auf beiden JDKs |
| `make gates` | 0 | `solid-check: 8 Befund(e), davon 0 FAIL`; `stempel-check: Selbstprobe und Stempel gueltig` |
| `make durchstich-keycloak`, `make durchstich-ganzer-weg` | 0, 0 | grün |
| Mutationen (je einzeln, danach `git checkout -- .`, `git status` leer) | | N-M1, N-M2, F-2, F-3, F-5: je rot, siehe Tabelle oben |

Hard Rules geprüft, ohne Befund: kein `@Suppress`, Linter-Konfiguration unverändert, keine neue Ausnahme durch die
Aufteilung von `KeycloakTargetTest` auf vier Dateien (`solid-check` ohne `FAIL`), Stempel nur von `make test`
geschrieben, Messages ohne `SPEC-` Kennung.

## Urteil

**Annehmbar: ja.** Kein HIGH und kein MEDIUM bleibt; F-1 ist geschlossen und unter zwei Umkehrungen der Fehlerwahl rot.
Offen sind ein LOW (N-2, Spec-Wortlaut) und zwei INFO (N-1 `Retry-After`, N-3 Pflichtfall ohne Träger im Code).
Übergabe: N-2 an Architect; N-1 an Planner (Slice für `Retry-After`); N-3 an Planner. Der Report ersetzt keine
Verifikation.
