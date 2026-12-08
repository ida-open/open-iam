# Verifikation slice-118: Standard-Rolle außerhalb der Positivliste endet mit PRIVILEGE_EXCEEDED — 2026-12-03

**Vorbehalt:** gleiche Maschine, anderer Kontext: Der Bauer ist ein w3-Subagent, der Reviewer ein w3-Subagent und der
Verifier ein w3-Subagent, je in frischem Kontext (Modul 8). Keine Aussage des Bauers oder des Reviews ist ungeprüft
übernommen.

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§1, §3,
§6), die Spezifikation (`SPEC-137` Nr. 8 und Nr. 11 a), `SPEC-220` Nr. 6 a)) und die Anforderungen
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel). Kein zweites Review des Diffs; der
Report des Reviews (`docs/reviews/2026-12-03-slice-118.md`, `84cdacd0`) ist Eingabe, F-1 bis F-8 sind einzeln
nachgeprüft.

**Gegenstand:** Code `cb6e2a5b`, Nacharbeit nach dem Review `0ac91d87`, Spec-Schärfung `bdddcc3d`.
**Stand:** `0ac91d87`, zugleich `origin/main`. Arbeitsbaum detached außerhalb des Repos, Mutationen in einer
Wegwerfkopie von `git archive`.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Der Liefer-Punkt der DoD (Reihenfolge) und die Zeile zu `KeycloakTargetVerbotTest` sind im Stand
erfüllt; alle Mutationen laufen rot wie angegeben, die zwei als äquivalent geführten laufen grün. Offen bleiben die
Closure-Punkte (`make gates`, Closure-Notiz, Ausgänge aus §6, Beleg der Durchstiche im Artefakt). Kein HIGH, kein
MEDIUM; drei LOW am Plan und am Beleg.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 3 | 4 |

## Befunde

| ID | Stufe | Befund | Beleg |
|---|---|---|---|
| V-1 | LOW | Plan §3 führt `ProvisioningFixture.kt` nicht in der Dateitabelle, obwohl der Diff sie ändert (`managedGrants` nimmt `wanted: List<TargetGrant>?`, für den fünften Fall). Die Tabelle „Fälle je Zusage“ nennt vier Zeilen, der Test hat fünf Fälle (die Dateitabelle sagt „fünf“). Kopf hinter Diff, Klasse `kopf-des-plans-hinter-diff-und-dod`. | `git diff cb6e2a5b..HEAD` ändert die Fixture; `grep ProvisioningFixture` im Plan: kein Treffer |
| V-2 | LOW | §6 trägt für sechs von sieben Risiken „Ausgang: bei Closure“ oder keinen; keiner der drei Ausgänge (eingetreten, entfallen, weiter offen) ist gesetzt, und was bei der Closure zu setzen ist, steht nur bei den Grenzen (Träger: „nennt die Closure“). Die letzte Grenze (weiterer Aufrufer von `Revocations.goal`) nennt keinen Träger. Das ist an der Form erkennbar; der Slice darf so nicht nach `done/` (DoD-Zeile „Jedes Risiko aus §6 trägt einen Ausgang“). Der Stand legt die Ausgänge nahe: Risiken 1 und 3 entfallen (Fälle und `Betroffene Arten` belegen es), Risiko 2 hängt am Durchstich-Beleg, die zwei Grenzen sind weiter offen (Register oder `open/`-Slice). | Plan §6, Modul 5 §Offene Risiken |
| V-3 | LOW | Der Beleg von `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) steht in keinem Artefakt des Repos (Plan §7 „offen bis zur Closure“, Commit-Messages ohne Beleg); er liegt allein in der Aussage des Auftrags („`cb6e2a5b` Exit 0“). Dieser Lauf hat die Targets nicht gefahren (Docker belegt). Der Beleg gilt für den Produktcode, soweit er sich wirklich auf `cb6e2a5b` bezieht: Seit `cb6e2a5b` ändert sich in `iam/` und `blf/` allein KDoc (`Revocations.kt`, `Rules.kt` aus slice-112) und Test-Code (Diff unten); die Closure-Notiz nennt den Commit und diese Dateiliste (`AGENTS.md` §6). | `git diff cb6e2a5b..HEAD -- iam blf` |
| V-4 | INFO | Review F-6 ist überholt: `SPEC-137` Nr. 8 trägt seit `c090682e` (2026-12-03, 08:30, vor dem Review) „wird nie aufgerufen, auch nicht zum Lesen“ wörtlich; der Verweis in Nr. 11 a) („auch nicht zum Lesen: SPEC-137 Nr. 8“) stimmt mit dem Wortlaut. Zu `cb6e2a5b` und `bdddcc3d` stand der Zusatz noch nicht; der Code folgte der Lesart, die die Spezifikation danach festlegt. Kein Gang an den Architect nötig. | `git log -S'nie aufgerufen, auch'`, Zeilen 19 bis 23 von `SPEC-137` |
| V-5 | INFO | Abgrenzung (§1) sagt, der Slice berühre allein die Standard-Rolle; der Schnitt (`permitted()`) kürzt jede Zuordnung außerhalb der Positivliste, und DoD (1) sagt „keine Zuordnung außerhalb der Positivliste“. Gebaut ist die breitere Fassung; die Ergebnisse ändern sich allein bei der Standard-Rolle („Betroffene Arten“ in §3, Mutation M05 färbt 58 bestehende Fälle). Die DoD sagt nichts Ungebautes zu; allein die Formulierung in §1 ist enger als der Schnitt. | Plan §1, §3 |
| V-6 | INFO | `FakeTarget.violatingGrant` beantwortet nach der Nacharbeit allein `readState` mit `MAPPING_VIOLATION`; `apply` mit ihr zeichnet nur auf. DoD (1) „wie der Keycloak-Connector beantwortet“ gilt für das Lesen; die Seite von `apply` hält `assertNeverSeen` (Mutation M02 rot). Der Plan sagt es (Tabelle §3 und KDoc stimmen). | `Doubles.kt`, M02 |
| V-7 | INFO | Nicht gefahren, nicht beurteilt: `make gates` als Ganzes, `make architecture-check`, `make architecture-fixtures` (a-check in Docker), `make stempel-check` (hängt an `architecture-fixtures`), die drei Durchstiche. Echtheit der Stempel unter `stempel/` ungeprüft. | — |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Kein Kästchen gesetzt,
nichts nach `done/` bewegt.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | `OrderProcessor` reicht dem Ziel beim Lesen und bei `apply` keine Zuordnung außerhalb der Positivliste; Auftrag mit Standard-Rolle außerhalb endet mit `PRIVILEGE_EXCEEDED` mit und ohne Treffer, mit und ohne ausstehenden Entzug, nach den Entzügen; Test auf Auftragsebene mit einem Ziel, das die Standard-Rolle mit `MAPPING_VIOLATION` beantwortet | Das Ziel wird allein an zwei Stellen gerufen (`grep` in `src/main`: `readState` in `Attempt.read` (Zeile 353, über `permitted(obj)`), `apply` in `Attempt.execute` (Zeile 215)); `execute` bekommt `current.desired` nur ohne Sperre, sonst die Entzugsvorgabe aus `permitted()`. `StandardRolleAusserhalbPositivlisteTest`: fünf Fälle, alle grün; `assertNeverSeen` prüft `read` und `applied`, `assertEndedPrivilegeExceeded` prüft `QUARANTINED`, `PRIVILEGE_EXCEEDED`, `CONNECTOR_PERMANENT_FAILURE`; der Fall „mit Entzug“ prüft die Rollenmenge nach dem Entziehen. Rot-Beleg (unten): ohne die Kürzung in `read` rot (vier Fälle, `expected: <PRIVILEGE_EXCEEDED> but was: …`), ohne sie in `plan` rot (zwei Fälle, „das Ziel sah die Standard-Rolle“) | ja |
| (2) | `KeycloakTargetVerbotTest.assertNeverAssigned` (beide Fälle) grün und unverändert | `git diff a82c02e0^ HEAD -- iam/adapters` leer, die Datei hat keine Änderung seit `79d09324`; `:open-iam-connector-keycloak:test --tests '*KeycloakTargetVerbotTest*'`: 14 Tests, 0 Fehler (Exit 0), darunter die zwei Fälle, die `assertNeverAssigned` rufen | ja |
| (3) | `make gates` grün; `make test` fährt die Tests mit Stempel | `make gates` nicht gefahren (a-check braucht Docker, Docker belegt). Gefahren: `:open-iam-provisioning:test --rerun-tasks` (224 Tests, 0 Fehler, 0 übersprungen, Exit 0) und `make solid-check` (Exit 0, 7 Befunde, 0 FAIL, alle als Ausnahme geführt). `make stempel-check` und `make architecture-check` nicht gefahren (V-7) | teils (nicht gefahren: Gesamtlauf) |
| (4) | Review durchgeführt, Report liegt vor, kein Self-Review | `docs/reviews/2026-12-03-slice-118.md` (`84cdacd0`), Reviewer in frischem Kontext, 0 HIGH, 0 MEDIUM, 2 LOW, 6 INFO; Befunde einzeln nachgeprüft (unten) | ja |
| (5) | Closure-Notiz mit Steering-Loop-Lerneintrag; `make durchstich-keycloak` an der Closure, falls `KeycloakTarget` berührt | §7 „offen bis zur Closure“; `KeycloakTarget` ist nicht berührt (`git diff` auf `iam/adapters` leer), der Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) steht in keinem Artefakt (V-3) | nein (offen) |
| (6) | Jedes Risiko aus §6 trägt einen Ausgang | siehe V-2: einer von sieben („entfallen“), sechs „bei Closure“ | nein (offen) |

**Keine Zeile sagt Ungebautes zu.** Verglichen mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“ (Prüfung im
Connector, Änderung der Spezifikation, Sicht, andere Zuordnungsarten als eigener Gegenstand, Standard-Rolle innerhalb
der Positivliste, Connector-Vertrag): Keine DoD-Zeile verlangt davon etwas; V-5 nennt die einzige Unschärfe (Wortlaut
von §1). Die Grenzen des Vorgängers
[slice-048](../plan/planning/done/wave-002-ports/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md)
(Connector lehnt die Standard-Rolle in `readState` und `apply` ab, Lücke „Standard-Rolle in der Vorgabe“)
widerspricht keine Zeile; der Slice löst die dort benannte Lücke auf der Seite des Auftrags.

**Doku-Update:** Die DoD sagt keines zu, und keines ist geschehen (`docs/user` unverändert für diesen Slice). Nötig ist
keines: `docs/user/ziele-und-quellen.md` nennt `PRIVILEGE_EXCEEDED` für „Zuordnung außerhalb der Positivliste“
allgemein, und `docs/user/betrieb-rechte-im-ziel.md` rät, die Standard-Rolle nicht in die Positivliste zu schreiben;
beides bleibt gültig. Eine Aussage zur Standard-Rolle außerhalb der Positivliste steht dort nicht, also kein
Widerspruch.

## Plan §3 gegen den Diff (nur Gelesenes)

| Zusage des Plans | Befund |
|---|---|
| `OrderProcessor.kt`: `permitted`, `read`, beide `Revocations.goal`-Aufrufe | stimmt (Zeilen 193, 213, 349 bis 353); `plan` und `blockedReason` rechnen mit `current.desired` (Zeile 184, 206) |
| Test-Datei neu, fünf Fälle | stimmt (fünf `@Test`) |
| `Doubles.kt`: `violatingGrant` nur `readState`, `read` zeichnet auf | stimmt; der `apply`-Zweig ist entfernt (`earlyFailure()` ohne Parameter) |
| `Revocations.kt`: nur KDoc | stimmt: Diff `cb6e2a5b..HEAD` ist ein Satz KDoc, der Code bleibt |
| „Nicht berührt“: `Grants.kt`, `KeycloakTarget.kt`, `ProvisioningTest.kt` | stimmt (nicht im Diff seit dem Anspruch) |
| Dateitabelle vollständig | nein: `ProvisioningFixture.kt` fehlt (V-1); die Stempel entstehen im Lauf |
| Kopf nennt `SPEC-137` Nr. 11 a) | stimmt |

## Mutationen, nachgefahren

Wegwerfkopie von `git archive 0ac91d87`, `:open-iam-provisioning:test`, je eine Mutation, danach zurück.

| Nr. | Mutation | Plan sagt | Ergebnis |
|---|---|---|---|
| M01 | `read` reicht `obj` statt `permitted(obj)` | rot: vier Fälle | rot: 4 (ohne Treffer, Treffer ohne Entzug, mit Entzug, Deaktivieren; `expected: <PRIVILEGE_EXCEEDED>`), der fünfte Fall bleibt grün (er hat keine verletzende Zuordnung) — bestätigt |
| M02 | `Revocations.goal` in `plan` aus `current.desired` | rot: Fälle mit Entzug und Deaktivieren | rot: 2 (mit Entzug, Deaktivieren; „das Ziel sah die Standard-Rolle“) — bestätigt |
| M05 | Kürzung entfernt jede Zuordnung (`filter { false }`) | rot: bestehende Fälle | rot: 58 in 11 Klassen, darunter 14 in `ProvisioningTest` — bestätigt |
| M06 | `permitted` mit `orEmpty()` statt `?.` | rot: Fall ohne Angabe | rot: 1 (`expected: <VERIFIED> but was: …`) — bestätigt |
| M03 | `Revocations.goal` in `execute` (`revoking`) aus `current.desired` | keiner, äquivalent | grün, Exit 0 — bestätigt (`pending` liest nur `differences` und `state`, `Revocations.kt` Zeile 41 und 42) |
| M10 | Pfad ohne Sperre: `execute(permitted(), …)` statt `current.desired` | keiner, äquivalent | grün, Exit 0 — bestätigt |

Der Rot-Beleg nach Modul 11 §Bewusstes Brechen liegt damit für die sicherheitskritische Zusage (das Ziel sieht die
Zuordnung nie) an beiden Stellen vor, an denen das Ziel erreicht wird (`read` und `plan` zu `apply`), und aus dem
richtigen Grund: Die Fehlermeldungen nennen `PRIVILEGE_EXCEEDED` bzw. die gesehene Standard-Rolle.

## Review-Befunde F-1 bis F-8 nachgeprüft

| ID | Stand | Beleg |
|---|---|---|
| F-1 (KDoc von `goal`) | behoben | `Revocations.kt`: „Sie rechnet aus der Vorgabe, die der Aufrufer ihr reicht; die Positivliste greift im Aufrufer vor dem Aufruf (`OrderProcessor.Attempt.permitted`, SPEC-137 Nr. 8)“; Indikativ, Verhalten unverändert |
| F-2 (Plan-Kopf) | behoben | „`SPEC-137` Nr. 8 und Nr. 11 a)“ im Kopf, Lesart in §6 mit Ausgang „entfallen“ |
| F-3 (äquivalente Mutationen) | behoben | beide Zeilen in der Mutationstabelle mit Begründung; selbst nachgefahren (M03, M10) |
| F-4 (Zweig `assignments == null`) | behoben | fünfter Fall; M06 rot |
| F-5 (`apply`-Zweig von `violatingGrant`) | behoben | Zweig entfernt, KDoc und Plan-Zeile angepasst; Suite grün |
| F-6 (Wortlaut Nr. 8) | überholt durch `c090682e` | V-4 |
| F-7 (Grenze in §6) | teils | beide Grenzen stehen in §6; Ausgang „bei Closure“, bei der zweiten ohne Träger (V-2) |
| F-8 (nicht gefahren) | offen, benannt | V-7; hier nachgetragen: `solid-check`, Modul-Tests, `KeycloakTargetVerbotTest`; nicht: a-check, Stempel, Durchstiche |

## Hard Rules

| Regel | Befund |
|---|---|
| Suppression (`AGENTS.md` §3.2) | `grep @Suppress` im Modul: kein Treffer; `make solid-check` 0 FAIL |
| Commit-Messages ohne `SPEC-`/`ARC-` (§5 Nr. 1) | `cb6e2a5b`, `84cdacd0`, `0ac91d87`: kein Treffer, jede nennt [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) |
| Kommentar im Indikativ, ohne verworfene Alternative (§3.7) | gelesen: KDoc von `permitted`, `goal`, `violatingGrant`, Test-KDoc; kein Konjunktiv, kein „früher“ |
| Stempel von Hand (§3.8) | Diff der Stempel seit `cb6e2a5b` ist je Datei eine `hash`-Zeile; Echtheit nicht geprüft (V-7) |
| Spec-Stratum (§3.4, Decken-Regel) | `bdddcc3d` ändert allein `spec/specification.md`; die Historie-Zeile nennt keine ADR und keinen Slice |

## Zweitlesen der Spec-Schärfung `bdddcc3d` (`SPEC-137` Nr. 11 a))

Die Entzugsvorgabe nennt allein verlangte Zuordnungen, die das Objekt schon trägt und die innerhalb der Positivliste
liegen; eine Zuordnung außerhalb nennt das Framework dem Ziel nie, auch nicht zum Lesen. Das deckt sich mit Nr. 8 (nach
`c090682e`), `SPEC-220` Nr. 6 a) und dem Schnitt im Aufrufer, und der Code folgt dem Wortlaut; die Schärfung
präzisiert und erweitert nichts (Konfliktregel Lastenheft vor Spezifikation).

## Negativbefunde

| Gesucht | Ergebnis |
|---|---|
| Weiterer Pfad, auf dem eine Zuordnung außerhalb der Positivliste das Ziel erreicht (`readState(`, `.apply(` in `src/main`) | nicht gefunden: zwei Aufrufstellen, beide hinter `permitted()` oder ohne Treffer außerhalb |
| Änderung am Produktcode seit `cb6e2a5b` über KDoc hinaus (`git diff cb6e2a5b..HEAD -- iam blf`) | nicht gefunden: `Revocations.kt` und `Rules.kt` nur Kommentar, Rest Test-Code |
| Änderung an `iam/adapters` seit dem Anspruch des Slice | nicht gefunden (Diff leer) |
| DoD-Zeile, die „Benannt statt gebaut“ oder „Ausdrücklich NICHT“ verletzt (`dod-sagt-ungebautes-zu`) | nicht gefunden (V-5 nur als Wortlaut-Unschärfe) |
| `@Suppress`, `@SuppressWarnings`, Konjunktiv-Kommentare im Diff | nicht gefunden |
| `SPEC-`/`ARC-`-Kennung in den Commit-Messages des Slice | nicht gefunden |
| Ein Mutant im Diff, der überlebt und eine Zusage trüge | nicht gefunden: überlebt haben nur M03 und M10, beide als äquivalent begründet und geprüft |
| Abweichung zwischen Plan-Tabelle „Fälle je Zusage“ und fünf Fällen | gefunden (V-1) |

## Summary

0 HIGH, 0 MEDIUM, 3 LOW, 4 INFO. DoD bestätigt: (1), (2), (4); teils: (3) (Gesamtlauf `make gates` und Stempel nicht
gefahren); nicht bestätigt (offen bis zur Closure): (5), (6). Vor `done/`: Ausgänge aus §6 setzen, Beleg der drei
Durchstiche mit Commit und Dateiliste in die Closure-Notiz, `make gates` fahren, Plan-Tabellen nachziehen.
