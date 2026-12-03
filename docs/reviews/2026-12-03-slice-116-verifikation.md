# Verifikation slice-116: Abgewiesene Entzüge im Ergebnis von `apply` — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und die Zusagen von `SPEC-450` Nr. 2 h), `SPEC-137` Nr. 11 c) (1) bis (4), `SPEC-138` Nr. 5, `SPEC-139`, `SPEC-210`
mit [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), nicht gegen den Diff.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-116 w3; verifiziert hat w1 auf der
Maschine open-iam-w1 (Arbeitsbaum `/Development/open-iam-verif-116`, detached). **Ein Review-Report liegt nicht
vor** (`ls docs/reviews | grep slice-116` leer, auch im Hauptbaum): Dies ist eine Verifikation vor dem Review (Befund
V-1). Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge und §3 des Plans. Keine
Aussage daraus ist ohne eigenen Lauf übernommen.

**Stand:** `65b4c47`, zugleich `origin/main`. Spec-Commits `a69221c`, `ce03426`, `679af90`, `267ff9e`, `50d5ade`;
Slice-Commits `cbdc971` (Plan), `ef9eee8` (Code), `23560de` (Fälle), `75d21f2` (Mutationstabelle), `65b4c47` (Stempel).
Der Arbeitsbaum war nach allen Läufen sauber (`git status`: allein `.harness/state`). `docker ps -a` war vor und nach
den Läufen leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die beiden Code-Punkte (2) und (3) der DoD und der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind bestätigt (alle Läufe
Exit 0, sechs von sechs eigenen Mutationen rot); der Spec-Punkt (1) ist im Text bestätigt, der zweite Leser liegt
nicht vor; nicht bestätigt sind Review, Closure-Notiz und die Ausgänge aus §6, die noch offen sind.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 1 | 3 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage (§2) | Beleg (selbst geprüft oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | Spec-Commits vor dem Code, `SPEC-450` Nr. 2 h) und `SPEC-137` Nr. 11 c) (3) | fünf Commits liegen vor `cbdc971`; Text gelesen: Nr. 2 h) nennt Typ, `kind`/`name`/`reasonCode`, Reihenfolge, auch leer, null; Nr. 11 c) (3) die Wertung samt Fenster; kein Slice, keine ADR, keine Welle in den hinzugefügten Zeilen (je 0 Treffer) | ja, im Text |
| 1 | Review der Spezifikation (zweiter Leser) | liegt als Zusage von w2 auf dem Topic, nicht Gegenstand dieser Prüfung | vermerkt |
| 2 | `ProvisioningResult.rejectedRevocations: List<RejectedRevocation>? = null` (`kind`, `name`, `reasonCode`) | `Provisioning.kt`: `data class RejectedRevocation(kind: DifferenceKind, name, reasonCode: String)`; Feld mit Vorgabe `null`, KDoc nennt `null` als „nicht geliefert oder `reasonCode` nicht nennbar“ | ja |
| 2 | `null` verhält sich wie bisher | `afterRead`: `rejected == null -> unsettled(order, rejection)`, Ende mit `failure` wie zuvor; Fall „liefert das Ziel … nicht“; V3 rot | ja |
| 2 | Liste angegeben (auch leer) und nicht abgewiesener Entzug im Lesen sichtbar: im Fenster `visibilityWait` (`RECONCILING`, kein `apply`, kein Versuch), sonst `RETRYABLE` als Versuch ohne gespeicherten Code | `afterRead`: `waitsForVisibility() -> OrderStateMachine.visibilityWait`, sonst `ConnectorFailure(RETRYABLE)` ohne `reasonCode`; Fälle P-2 (`attempts` 1, ein `apply`, `lastReasonCode` null) und „außerhalb des Fensters“ (`readRetries` 0); V4 rot | ja |
| 2 | sonst Ende mit `reasonCode` des ersten Eintrags, bei leerer Liste aus `failure`, erst wenn das Lesen keinen Entzug mehr zeigt | `rejection.copy(reasonCode = rejected.firstOrNull()?.reasonCode ?: rejection.reasonCode)` nach `outstanding(...).isEmpty()`; Fälle „erster Eintrag“, „leere Liste“; V5, V6 rot | ja |
| 2 | `Revocations.outstanding`: `REVOKE`, `DEACTIVATE`, `DELETE`, Vergleich nach `kind` und `name` | `Revocations.kt`: `REVOCATIONS = {REVOKE, DEACTIVATE, DELETE}`, Menge der Paare `kind to name`; `RevocationsTest` (Art und Name, Nicht-Entzüge) | ja |
| 2 | `KeycloakTarget`/`Rejections.kt`: Reihenfolge Deaktivieren, Realm-Rollen, Clients, Gruppen | `change`: Deaktivieren zuerst, dann `revokeWrites` (`realm`, `byClient`, `groups` in dieser Folge), je `failures.attempt(revoke.revokes)`; Fall „Reihenfolge der Entzüge“ | ja |
| 2 | vorübergehender Fehler und fehlende Anmeldung stehen nicht in der Liste | `Collected.record`: nur `PERMANENT` außerhalb `NOT_REJECTIONS` (`CREDENTIALS_INVALID`, `TRANSPORT_NOT_SECURED`) wird gesammelt; Fälle „vorübergehend … steht allein der abgewiesene“, „fehlende Anmeldung“ | ja |
| 2 | fehlt ein `reasonCode`, ist die ganze Liste `null` | `Collected.rejected()`: `takeIf { null !in it }`; Fall „nennt eine Abweisung keinen reasonCode“ | ja |
| 2 | gemeinsamer Aufruf der Realm-Rollen: jede Rolle abgewiesen | `Write.revokes` trägt alle Rollen des Aufrufs; Fall „gemeinsamen Aufruf der Realm-Rollen“ | ja |
| 3 | P-1 (`editor` abgewiesen, `viewer` wieder gesetzt: offen, nicht `QUARANTINED`/`INSUFFICIENT_RIGHTS`) | `RejectedRevocationsTest` Fall 1: `RETRYABLE`, `lastReasonCode` null, danach Ende mit `INSUFFICIENT_RIGHTS` nach zweitem `viewer`-Entzug | ja |
| 3 | P-2 (im Fenster offen bis zum Ende des Fensters) | Fall 3: `RECONCILING`, drei Wiederholungen ohne Versuch, ein `apply`, nach dem Fenster Ende; V4 rot | ja |
| 3 | leere Liste mit `PERMANENT`, `null`, Versuch/Fenster, erster Eintrag | je ein Fall in `RejectedRevocationsTest` (sechs Fälle), V3 bis V6 rot | ja |
| 3 | `KeycloakTargetRejectedTest` (`TGT-CT-14` Fall 6, drei Ziele) | abgewiesen und angenommen; ohne abgewiesenen Entzug (leer); ohne Angabe (`null` über fehlenden `reasonCode`) | ja |
| 3 | Wächter „abgewiesen = ausstehend“ und umgekehrt, je rot | V1 und V2 rot (siehe Mutationen) | ja |
| 3 | je Mutation rot, mit Stand und Commit auf dem Hauptzweig | §3 nennt Stand `23560de`, auf `main`; eigene Mutationen auf `65b4c47` rot | ja |
| — | `make docs-check` und `make gates` grün | `make gates` Exit 0 (77 s); `make docs-check-host` siehe unten | ja |
| — | drei Durchstiche je Exit 0 | `make durchstich` 0, `make durchstich-keycloak` 0 (zweimal), `make durchstich-ganzer-weg` 0 | ja |
| — | Review durchgeführt, Report liegt vor | **fehlt** (V-1) | nein |
| — | Closure-Notiz mit Lerneintrag | Plan trägt keine; Closure ist Sache nach dieser Verifikation | nein (offen) |
| — | Risiken aus §6 tragen einen Ausgang | alle vier stehen mit „Ausgang: bei Closure“, keiner aufgelöst | nein (offen) |

## Plan gegen Code

- §3 Dateiliste: `Provisioning.kt`, `Revocations.kt`, `OrderProcessor.kt`, `KeycloakTarget.kt` samt `Rejections.kt` und
  `Grants.kt` (`Write.revokes`), `Doubles.kt`, `RejectedRevocationsTest`, `RevocationsTest`,
  `KeycloakTargetRejectedTest` liegen im Diff; keine weitere Produktdatei. `harness/README.md` §Sensors blieb ohne
  Änderung: kein Target fährt neue Fälle über eine neue Zeile hinaus, `make test` bleibt der Träger.
- „Ausdrücklich NICHT“: `OrderStateMachine`, Backoff und Zahl der Versuche unverändert (nicht im Diff); kein neuer
  `reasonCode`, keine neue Fehlerklasse (der offene Auftrag trägt `RETRYABLE` ohne eigenen Code); `spec/` allein in den
  fünf Spec-Commits; Lastenheft unberührt; kein anderes Ziel als Keycloak ändert sich (andere Ziele erben `null`).
- Vergleich der DoD mit „Benannt statt gebaut“: Der Plan führt keine Liste dieses Namens; die Grenzen N-1 (Lease nach
  `apply`) und „kein Fall mit abgestellter Lease“ stehen in §3 und §6, und keine DoD-Zeile sagt sie zu.
- R-41 in [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) nennt `slice-116` noch als Rest;
  die Auflösung gehört zur Closure (Befund V-4).

## Mutationen

Eigene Wegwerfkopie des Stands `65b4c47` im Scratchpad (nie im Arbeitsbaum), je `make test` (beide JDKs), Basis ohne
Mutation Exit 0. Rot heißt Exit 2 von `make test` mit roten Fällen in `open-iam-provisioning`; kein Übersetzungsfehler.

| # | Mutation | Ergebnis |
|---|---|---|
| V1 | abgewiesen gleich ausstehend (`outstanding` filtert nicht) | rot, 11 Fälle (P-1, Fenster, erster Eintrag, `RevocationsTest` 2, `RevocationOutcomeTest` 5, `ProvisioningTest` 1) |
| V2 | umgekehrt (nur abgewiesene gelten als ausstehend) | rot, 13 Fälle |
| V3 | `null` wie leere Liste | rot, 1 Fall (Ziel ohne Angabe) |
| V4 | Fenster ignoriert (Zweig `waitsForVisibility` entfernt; Lesen im Fenster zählt als Versuch) | rot, 1 Fall (P-2) |
| V5 | `reasonCode` des letzten statt des ersten Eintrags | rot, 1 Fall (erster Eintrag) |
| V6 | Rückfall auf `failure` zu früh (leere Liste beendet sofort) | rot, 1 Fall (leere Liste) |

Sechs von sechs rot. Die Zahl roter Fälle liegt bei V1 und V2 um eins über der des Plans (M-1: 10, M-2a: 12); ich zähle
jeden Fall einmal über beide JDKs, die Abweichung ändert den Befund nicht (V-5).

## Läufe

| Lauf | Exit | Dauer |
|---|---|---|
| `docker ps -a` vorher | leer | — |
| `make durchstich` | 0 | 63 s |
| `make durchstich-keycloak` (1) | 0 | 53 s |
| `make durchstich-keycloak` (2) | 0 | 45 s |
| `make durchstich-ganzer-weg` | 0 | 36 s |
| `make gates` | 0 | 77 s |
| `docker ps -a` nachher | leer | — |
| `make docs-check-host` (Bericht) | 0 | siehe Rückgabe |

Die Läufe liefen seriell; der Arbeitsbaum blieb danach sauber, `stempel/` unverändert.

## Befunde

**HIGH:** keine.

**MEDIUM**

- **V-1 Review fehlt, Verifikation vor Review.** Unter `docs/reviews/` liegt kein Report zu slice-116; die DoD-Zeile
  „Review durchgeführt“ ist offen. Die Closure braucht ihn, und Befunde des Reviews fließen in diese Verifikation nicht
  ein. Ausgang: Review (w2) abwarten, danach diese Verifikation gegen dessen Befunde nachziehen.

**LOW**

- **V-2 Plan §1 und DoD (2) sagen zum „Ziel ohne Angabe“ Verschiedenes.** §1 („Ausdrücklich NICHT“, letzter Punkt):
  ein Ziel ohne abgewiesene Entzüge „liefert die leere Liste, und das Verhalten bleibt wie bisher“. Die Spezifikation
  (`SPEC-450` Nr. 2 h)) und der Code trennen: `null` verhält sich wie bisher, die leere Liste schaltet die neue
  Wertung ein (ausstehender Entzug hält offen). Der Code folgt der Spezifikation, die DoD (2) nennt „ohne Angabe“ ohne
  Wert; allein §1 des Plans ist veraltet. Ein Befund am Plan, nicht am Code. Ausgang: §1 in der Closure-Notiz
  nachziehen oder benennen.

**INFO**

- **V-3 Nicht gefahrene Grenzen, benannt.** (a) Lease-Verlust im Lesen nach `apply` (N-1, V-5 von `slice-113`) ist
  ohne Fall; Plan §3 und §6 nennen das so. (b) `DELETE` ist in `Revocations.outstanding` über `RevocationsTest`
  gedeckt, aber kein heutiges Ziel weist ein Löschen einzeln ab; ein Fall gegen ein echtes Ziel gibt es nicht. (c) Der
  `null`-Zweig kommt im Keycloak-Test allein über `Collected` (fehlender `reasonCode`) vor, nicht über ein Ziel, das
  die Angabe grundsätzlich nicht liefert; dieses Verhalten hält allein der Fall mit dem Fake-Ziel (`reportsRejections =
  false`). (d) Die Fälle laufen gegen Doubles (`FakeTarget`) und einen HTTPS-Server, nicht gegen Keycloak selbst; die
  Durchstiche fahren den Pfad „abgewiesener Entzug“ nicht.
- **V-4 Closure offen.** `CO-008` R-41 nennt `slice-116` als Rest; Closure-Notiz, Lerneintrag und die Ausgänge der
  vier Risiken in §6 fehlen noch. Das ist der Stand vor der Closure, kein Fehler.
- **V-5 Zählweise der Mutationen.** Meine Zahlen (11 und 13 rote Fälle) unterscheiden sich um eins von der Tabelle
  des Plans (10 und 12). Beide Zählungen sind rot und nennen dieselben Fälle bis auf den einen Grenzfall; keine
  Wirkung auf die Bestätigung.

## Grenzen dieser Verifikation

- Der Spec-Review durch den zweiten Leser (w2) ist nicht geprüft, nur vermerkt.
- Ein Pfad ist gelesen, aber nicht gefahren: Kommt `CREDENTIALS_INVALID` aus einem Entzug, nachdem ein früherer Aufruf
  schon wirkte, liefert `KeycloakTarget` die (dann möglicherweise leere) Liste; das Lesen derselben Anmeldung scheitert
  voraussichtlich ebenso und beendet den Auftrag mit diesem Fehler. Ein Fall mit gültigem Lesen und ungültigem
  Schreiben ist weder Pflichtfall noch Test; ich habe ihn nicht probiert.
- Mutationen betreffen Produktcode von `open-iam-provisioning`; Mutationen an `KeycloakTarget`/`Rejections.kt`
  (K-1 bis K-10 des Plans) habe ich nicht wiederholt, ihre Roten sind die Behauptung des Plans.
- Die Durchstiche fahren `make test` nicht neu; ein Teil der Tests übernimmt Stempel
  ([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)), die Stichprobe
  wählte bei `make gates` nach dem Hash des Arbeitsbaums.
