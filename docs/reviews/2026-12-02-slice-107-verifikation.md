# Verifikation slice-107: Pflichtfälle von TGT-CT-14 und PROV-E2E-022 als Code — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
die Zusagen der Spec-Stellen `SPEC-137` Nr. 11 c), `SPEC-220` Nr. 5, `SPEC-450` Nr. 6 f), `SPEC-155` mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), nicht gegen den Diff; den hat das
[Review](2026-12-02-slice-107.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-107 w2 (nur Testcode), reviewt hat w3
(0 HIGH, 3 MEDIUM, 6 INFO; w2 hat F-1 bis F-3 in `cf311c3` eingearbeitet). Verifiziert hat w1 (Maschine
`open-iam-w1`, Arbeitsbaum `/Development/open-iam-verif-107`, detached). Eine Implementer-Datei liegt nicht vor; die
Behauptung sind die DoD, die Commit-Folge, §3 des Plans und der Review-Report. Keine Aussage daraus ist ohne eigenen
Lauf übernommen.

**Stand:** `e064e81` (Test-Stand `cf311c3`; zwischen beiden liegen nur Dateien von slice-060). Der Arbeitsbaum war vor
und nach den Läufen sauber (nur der verlinkte `.harness/state`). Slice-Commits: `705a758` Plan, `4283b2d` Anspruch,
`64bb1aa`, `92855c3` Code, `896cc57`, `9fc41be`, `c1f8170` Plan §3, `d11849a` Stempel, `0d294de` Review, `cf311c3`
Behebung. Der Diff `4283b2d..e064e81` enthält auch die Dateien anderer Slices; deshalb ist der Diff hier je Commit
des Slice gelesen.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** Je Kennung liegt ein Test mit dem Fall im Code, aber die DoD (1) ist nicht ganz bestätigt: Der Fall
`SECURITY_HOLD` mit (a) von `PROV-E2E-019` hat keinen Test, weil §3 und der Kommentar ihn fälschlich „nicht ausführbar“
nennen (V-1, MEDIUM; ein Probetest in der Wegwerfkopie ist grün). Die Behebung von F-1 bis F-3 hält (Mutation der
Zeitgrenze jetzt rot), vier eigene Mutationen sind rot, die Tests flackern in vier Läufen nicht, die drei
Durchstich-Targets und `make gates` enden mit Exit 0, kein Produktcode im Diff. Offen sind die Closure-Punkte.

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg (selbst geprüft oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | Je ein Test trägt `TGT-CT-12`, `TGT-CT-14`, `PROV-E2E-019`, `PROV-E2E-022` und führt den Fall nach der Spec; `TGT-CT-14` deckt beide Reihenfolgen; `grep` der Kennungen in `*.kt` trifft je Kennung | `grep` trifft je Kennung nur in der einen Klasse: `TGT-CT-12` 4, `TGT-CT-14` 7, `PROV-E2E-019` 7, `PROV-E2E-022` 4 Testnamen (Tabelle unten). Beide Reihenfolgen von `TGT-CT-14` Fall 3: zwei Tests über `transientAndRejected`. Fälle ohne Test: `SECURITY_HOLD` mit (a) (V-1); alles andere ist gedeckt, benannter Teilfall oder `notApplicable` | teils (V-1) |
| 2 | `make gates` grün | Exit 0, 43 s, `28 von 30 stempelbaren Einheiten uebernommen`, `gesamt: 0 Befund(e)`, `solid-check: 7 Befund(e), davon 0 FAIL`, `stempel-check: Selbstprobe und Stempel gueltig`. Die Einheiten von Keycloak und Provisionierung wurden übernommen, nicht gefahren; deshalb habe ich die zwei Klassen selbst gefahren (Mutationen, Flackern) | ja |
| 3 | Review durchgeführt, Report, kein Self-Review | [Report](2026-12-02-slice-107.md) von w3 (Bauer w2), Stand `c1f8170`; Behebung in `cf311c3` (siehe Befunde des Reviews). Das Kästchen setze ich nicht | Report ja; Kästchen offen |
| 4 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 steht auf „offen bis zur Closure“ | nein, steht aus |
| 5 | Jedes Risiko aus §6 trägt einen Ausgang | §6 trägt eine Zeile, Ausgang „bei Closure“, kein Wert; die Abweichung (Teilfälle, slice-113) steht nicht in §6 | nein, steht aus |

Ohne Kästchen, aber im Auftrag: **Kein Produktcode im Diff.** Die Commits des Slice ändern allein sechs Dateien unter
`src/test` (zwei Keycloak: `KeycloakTargetKindsTest.kt`, `TargetTestBase.kt`; vier Provisionierung:
`RevocationOutcomeTest.kt`, `ProvisioningFixture.kt`, `ProvisioningTest.kt`, `Doubles.kt`), den Plan, die sechs Stempel
und den Review-Report; `src/main`: 0 Dateien, `spec/`: 0 Dateien. Plan §3 gleich Diff (sechs Zeilen, sechs Dateien).

## Tabelle: Spec-Fall → Test

`KindsTest` ist `KeycloakTargetKindsTest`, `RevOutTest` ist `RevocationOutcomeTest`; Namen verkürzt. Die Tabelle ist
aus den Spec-Zeilen und dem Code gebildet, nicht aus der Tabelle des Reviews übernommen.

| Kennung, Fall der Spezifikation | Test | Urteil |
|---|---|---|
| `TGT-CT-12` Fall 1, nicht vorhandene Definition | `KindsTest` · `TGT-CT-12 geht neben zwei Entzügen eine Zuordnung ohne Definition raus …` | gedeckt |
| Fall 1, fehlende Fähigkeit | `TGT-CT-12 geht neben zwei Entzügen eine Zuordnung in unbekannter Art raus …` | gedeckt |
| Fall 1, Timeout | `TGT-CT-12 läuft neben zwei Entzügen die Zuordnung in die Zeitgrenze …` | gedeckt, Zeitgrenze geprüft (VZ rot) |
| Fall 1, abgewiesener Wert | — | `notApplicable` im Kommentar; Regel fehlt in der Spec (R-5 des Reviews) |
| Fall 2 | `TGT-CT-12 weist das Ziel den ersten Entzug ab, geht der zweite raus …` | gedeckt |
| Fall 3 bis 8 | — | `notApplicable` (Keycloak ohne Attribute), im Kommentar |
| `TGT-CT-14` Fall 1 (429) | `TGT-CT-14 geht das Deaktivieren vorübergehend aus …` | gedeckt, mit Wiederholung |
| Fall 2 (unbekannter Ausgang, Wirkung) | `TGT-CT-14 ging das Deaktivieren mit Wirkung in die Zeitgrenze …` | gedeckt, mit Wiederholung, Zeitgrenze geprüft |
| Fall 3, Reihenfolge Rolle vorübergehend, Gruppe abgewiesen | `TGT-CT-14 geht erst ein Entzug vorübergehend aus …` | gedeckt, mit Wiederholung |
| Fall 3, Reihenfolge Rolle abgewiesen, Gruppe vorübergehend | `TGT-CT-14 wird erst ein Entzug abgewiesen …` | gedeckt, mit Wiederholung |
| Fall 3, ohne vorübergehenden Fehler | `TGT-CT-14 ohne vorübergehenden Fehler ist das Ergebnis die erste Abweisung` | gedeckt (`SPEC-137` Nr. 11 c) (3)) |
| Fall 4 (`STOP`) | `TGT-CT-14 liefert beforeWrite nach dem Fehler STOP …` | gedeckt, mit Wiederholung |
| Fall 5 (Lesen scheitert) | `TGT-CT-14 scheitert das Lesen nach dem abgewiesenen Deaktivieren …` | gedeckt, mit Wiederholung |
| `PROV-E2E-019` Deaktivieren neben (a) | `RevOutTest` · `PROV-E2E-019 Deaktivieren und Entzüge neben einer Zuordnung außerhalb …` | gedeckt |
| Entzug einer Zuordnung neben (a) | `PROV-E2E-019 der Entzug einer Zuordnung neben einer Zuordnung außerhalb …` | gedeckt |
| `SECURITY_HOLD` mit (a) | — (im Kommentar des ersten Falls als „nicht ausführbar“ genannt) | **ohne Test**, die Begründung stimmt nicht (V-1) |
| Deaktivieren neben (b) | `PROV-E2E-019 Teilfall ohne Lesen vor dem Ende, Deaktivieren und Entzüge neben … Definition …` | Teilfall, im Namen und KDoc benannt |
| Entzug einer Zuordnung neben (b) | `PROV-E2E-019 Teilfall ohne Lesen vor dem Ende, der Entzug einer Zuordnung neben … Definition …` | Teilfall, im Namen und KDoc benannt |
| (c) abgelehnter Attributwert | — | `notApplicable`, im KDoc des ersten Falls genannt |
| Deaktivieren neben (d) | `PROV-E2E-019 läuft die Zuordnung neben dem Entzug bis zur Erschöpfung …` | gedeckt |
| Entzug einer Zuordnung neben (d) | `PROV-E2E-019 läuft die Zuordnung neben dem Entzug einer Zuordnung bis zur Erschöpfung …` | gedeckt (neu seit `cf311c3`) |
| zwei Entzüge, erster abgewiesen, neue Zuordnung, Aktivieren | `PROV-E2E-019 Teilfall ohne Lesen vor dem Ende, weist das Ziel den ersten von zwei Entzügen ab …` | Teilfall, im Namen und KDoc benannt |
| freigeschaltetes, einschränkendes Feld, unbestimmtes Attribut | — | `notApplicable`, im KDoc genannt |
| `PROV-E2E-022` Fall 1 (Zeitüberschreitung, Wirkung) | `RevOutTest` · `PROV-E2E-022 ging das Deaktivieren mit Wirkung in eine Zeitüberschreitung …` | gedeckt, Wiederholung liest zuerst |
| Fall 2 (vorübergehend, dann angenommen) | `PROV-E2E-022 geht ein Entzug vorübergehend aus, folgen die übrigen …` | gedeckt |
| Fall 3, erste Reihenfolge | `PROV-E2E-022 Teilfall ohne Lesen vor dem Ende, … erste Reihenfolge` | Teilfall, im Namen und KDoc benannt |
| Fall 3, zweite Reihenfolge | `PROV-E2E-022 Teilfall ohne Lesen vor dem Ende, … zweite Reihenfolge` | Teilfall, im Namen und KDoc benannt |

Die benannten Teilfälle lesen nicht als gedeckt: Name und KDoc sagen „ohne Lesen vor dem Ende“ und nennen slice-113
(`open/`, Bezug auf slice-107 im Kopf). Der KDoc von `rejectedAndTransient` legt `lastErrorCode` und den Zustand nach
dem ersten Versuch nicht fest, wie §3 sagt.

## Befunde des Reviews: Ausgang je Befund

| Befund | Gehalten durch | Beleg (eigener Lauf) | Ausgang vorhanden |
|---|---|---|---|
| F-1 MEDIUM, Teilfall nur im Plan | Name und KDoc der vier Teilfall-Tests (019 (b) zweimal, zwei Entzüge, 022 Fall 3 zweimal); slice-113 | Namen gelesen, `grep` „Teilfall ohne Lesen vor dem Ende“: 5 Namen | ja; CO-008-Zeile fehlt (siehe Offen) |
| F-2 MEDIUM, Zeitgrenze nicht geprüft | `hang` antwortet erst nach 5 s mit 204 | VZ: Zeitgrenze des Aufrufs auf 60 s, rot in `TGT-CT-14` Fall 2 und `TGT-CT-12` Fall 1, sonst nichts | ja |
| F-3 MEDIUM, (d) für Entzug fehlt | `PROV-E2E-019 läuft die Zuordnung neben dem Entzug einer Zuordnung …` | Test gelesen und im Lauf grün (11 von 11) | ja |

## Mutationen (eigene, am Produktcode, Wegwerfkopie)

Kopie aus `git archive` von `e064e81` im Scratchpad des Laufs (`.../scratchpad/v107/copy`),
nie im Arbeitsbaum; je Lauf beide Klassen (`--rerun`, JDK 21, ohne Stempel). Nach den Läufen ist die Kopie gegen
`git archive` unter `iam/` ohne Unterschied.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| V1 | `KeycloakTarget.change`: `failures.outcome()?.let { throw it }` entfällt (neue Zuordnung nach Fehler) | rot, 12 Fälle, darunter `TGT-CT-14` Fall 1, 2, 3 (beide), „ohne vorübergehenden Fehler“, 5 und `TGT-CT-12` Fall 2 |
| V2 | `OrderProcessor.verify`: `blocked` ignoriert, immer `verified` | rot, 3 Fälle (`PROV-E2E-019` (a) zweimal, `PROV-E2E-022` Fall 2) |
| V3 | `OrderStateMachine.applyFailed`: Zeitüberschreitung nach Schreiben `RETRYABLE` statt `RECONCILING`, `outcomeUnknown` falsch | rot, 1 Fall (`PROV-E2E-022` Fall 1) |
| VZ | Zeitgrenze `.timeout(timeouts.request)` auf 60 s (beide Stellen) | rot, 2 Fälle: `TGT-CT-14` Fall 2, `TGT-CT-12` Fall 1 (Zeitgrenze) |

Vier von vier rot; die Zeitgrenze ist gehalten (anders als im Review mit M5).

## Läufe

| Lauf | Ergebnis | Dauer |
|---|---|---|
| `docker ps -a` vor den Läufen | leer; danach ebenfalls leer | — |
| Flackern, ruhig 1 bis 3 | je Exit 0, `KeycloakTargetKindsTest` 33 Fälle, `RevocationOutcomeTest` 11, 0 Fehler | 40 s, 32 s, 33 s |
| Flackern, unter Last (8 Schleifen `while :; do :; done`, danach beendet, 0 verbleiben) | Exit 0, 33 und 11 Fälle grün; langsamster Fall 1,44 s (nicht die Zeitgrenze) | 47 s |
| Probetest `SECURITY_HOLD` mit (a) (Kopie, danach gelöscht) | grün: Konto deaktiviert, beide Zuordnungen bleiben, `QUARANTINED` mit `PRIVILEGE_EXCEEDED` | 14 s |
| `make durchstich` | Exit 0 (`DurchstichTest` 7, `NeuberechnungTest` 11, `ProzessTest` 11, `ProvisionierungsspeicherTest` 4) | 56 s |
| `make durchstich-keycloak` | Exit 0 (`KeycloakDurchstichTest` 10, 0 übersprungen) | 44 s |
| `make durchstich-ganzer-weg` | Exit 0 (`GanzerWegTest` 1) | 36 s |
| `make gates` | Exit 0, `0 Befund(e)`, solid-check 0 FAIL, stempel-check gültig | 43 s |

Seriell gefahren auf dem Stand `e064e81`. Der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt, weil der Slice
Kotlin-Tests ändert; die Targets führen die Tests dieses Slice nicht aus, belegen den Stand der Testumgebung.
Stempel: `make gates` hat nichts neu geschrieben (`git status` sauber).

## Befunde

**HIGH:** keine.

**MEDIUM**

- **V-1: `SECURITY_HOLD` mit (a) ohne Test, Begründung falsch.** `SPEC-155` führt `SECURITY_HOLD` mit (a) als Fall von
  `PROV-E2E-019`. Plan §3 („Nicht ausführbar am Code“: `DesiredStateRecorder` schreibe nie `DISABLED`) und der KDoc des
  ersten Falls („der Sollzustand des Wegs kennt `DISABLED` nicht“) stimmen nicht: `DesiredStateRecorder.intent` bildet
  `DirectoryState.DISABLED` auf `TargetObjectState.DISABLED` ab und behält bei `SECURITY_HOLD` die Zuordnungen
  (`SollzustandTest` · `bei SECURITY_HOLD ist das Konto deaktiviert, die Zuordnungen bleiben`). Ein Auftrag `DISABLED`
  mit `viewer`, `editor` und `admin` ist in der Fixture schreibbar (Probetest grün). Ein Leser nimmt den Fall als
  „am Code nicht ausführbar“ und legt ihn nicht an. Das Reviewer-Urteil „Teilfall, ausreichend erkennbar“ ruht auf
  der Annahme. Folge: Fall nachtragen und §3 und KDoc ändern, oder als Befund an den Architect, wenn die Abweichung
  gewollt ist. Der Rückweg `in-progress` → `open` (§4) gilt dafür nicht; ein Test genügt.

**LOW**

- **V-2: §3 widerspricht sich zu (d).** Der Ist-Stand nennt „(d) für das Deaktivieren“, der Absatz darunter „(d) läuft
  für das Deaktivieren und für den Entzug einer Zuordnung“. Der Code hält beides (seit `cf311c3`); der erste Satz ist
  überholt.
- **V-3: Slice-Plan ohne Eintrag in §6 und ohne CO-008.** Die Abweichung (kein Lesen vor dem Ende, slice-113) steht in
  §3, nicht in §6, und `CO-008` führt weder slice-107 noch slice-113 (`grep` ohne Treffer). Der Review nannte das als
  Folge; es ist offen.

**INFO**

- **V-4:** `TGT-CT-14` Fall 3: Beide Entzüge der ersten Runde gehen ohne Wirkung aus (429 und 403, zustandsloser
  Server); „wirksam gesendet“ aus der Spec-Zeile prüft allein das Deaktivieren (nicht zweimal gesendet), kein Entzug
  der Gruppe oder Rolle. Spec und Test stimmen sonst überein; wie R-7 des Reviews.
- **V-5:** `TargetTimeouts(request = 500 ms)` gilt auch für Token und Handshake; in vier Läufen kein Flackern,
  langsamster Fall 1,44 s unter Last. Keine Aussage über eine stärker belegte Maschine.
- **V-6:** Das Review-Mutationsprotokoll (M1 bis P7) liegt nicht im Repo; die vier Mutationen oben sind eigene und
  decken nur Teile ab.

## Offen für die Closure

Kein Kästchen ist gesetzt (nicht meine Rolle). Offen: Closure-Notiz mit Steering-Loop-Lerneintrag (§7), Beobachtungs-
Register (`BEO-ALL/zusage-ohne-prueffall`), Ausgang des Risikos in §6 samt Abweichung, die `CO-008`-Zeile mit Verweis
auf slice-113, Behebung oder Entscheid zu V-1, Überholtes in §3 (V-2), Haken für Review und `make gates`.

## Grenzen

- Die Durchstich-Targets führen die Klassen `KeycloakTargetKindsTest` und `RevocationOutcomeTest` nicht; ihr Exit 0
  belegt die Testumgebung auf `e064e81`, nicht diese Fälle. Diese habe ich allein in der Kopie mit JDK 21 gefahren,
  JDK 25 stützt sich auf den übernommenen Stempel.
- Vier Mutationen, nicht erschöpfend; das Protokoll des Bauers (rund 15) ist nicht bewertet.
- „Wirksam“ im Keycloak-Test ist die Antwort 204 eines zustandslosen Servers; die Wirkung am echten Keycloak prüft
  kein Fall dieses Slice.
- Der Fall „Lesen vor dem Ende“ ist bewusst nicht gedeckt (slice-113); diese Verifikation bestätigt das Benennen,
  nicht die Spec-Erfüllung.
