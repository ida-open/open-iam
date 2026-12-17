# Verifikation für Slice 454 vom 2026-12-17, zweite Runde

**Gegenstand:** `4cb787bf8` auf Zweig `slice-454-claude`, Basis `64eaa31d3`, nach der Nacharbeit zu V-1.
**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-17.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

## Prüfgrundlage

- slice-454 §1 bis §8 am Stand `4cb787bf8`, die Listen „Benannt statt gebaut“ und „Ausdrücklich NICHT“.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), `SPEC-004` j)
  mit dem Absatz „Gelesen und unverändert“, `SPEC-441` Nr. 6 (Absatz zu `due`), beide nach `79cd4da8e` und
  `1e3405962`; `SPEC-486` Nr. 1 und 1 a), `SPEC-510`, `SPEC-512`, `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md), `AGENTS.md`,
  `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `4cb787bf8`, gleich dem geprüften Stand;
  `gates-passed.diffsha` stimmt mit `tools/harness/working-tree-hash.sh` an diesem Stand überein. Danach liegen
  allein Berichtsdateien auf dem Zweig (`4b330bab4`, dieser Bericht).
- **`make stempel-check`** ohne Docker, Exit 0, „Selbstprobe und Stempel gueltig“. Die Prüfung der Integrations-
  und Generator-Einheiten meldet keine Einheit ohne oder mit ungültigem Stempel; die Stempel
  `integration-blf-persistence-postgresql-jdk21`, `integration-blf-archive-postgresql-jdk21` und
  `integration-open-iam-connector-keycloak-jdk21` tragen `PASS` und sind in `4cb787bf8` nach dem Vertragsfall
  (`26fda12e1`) geschrieben. Der Vertragsfall `dueSkipsOwnChanges` lief damit gegen PostgreSQL.
- **E2E-Auslöser.** Der Diff `64eaa31d3..4cb787bf8` ändert keinen Pfad nach `SPEC-542` Anm. 10 Nr. 7 (kein
  `referenzanwendung/`, kein Skript unter `tools/repo/`, kein Rahmen). Keine E2E-Pflicht an der Closure.
- **Gezielte Tests und Mutationen** in einer Wegwerfkopie aus `tools/repo/worktree-add.sh` auf `4cb787bf8`, je Lauf
  `:blf-engine:test --tests '*RecalculationLoadAuditTest*'` und `:blf-testing:test` mit
  `RecalculationRunnerClaimTest` und `ContractGateTest`, unter `systemd-run -p MemoryMax=6G` mit `timeout`, höchstens
  ein weiterer schwerer Lauf daneben. Die Kopie ist entfernt.

| Lauf | Änderung | Ergebnis |
|---|---|---|
| Basis | keine | grün: 9 + 11 + 7 Fälle |
| (a) | eine Runde mit `limit = claimSize` (`break` nach der ersten Runde) | rot: beide Fälle zu zurückgestellten Leases, `WorkResult(0, true)` statt `(1, true)` bzw. `(1, false)` |
| (d) | Schleife `claimed + written + unchanged < claimSize` | rot: dieselben beiden Fälle, `WorkResult(0, true)` |
| (f) | Schleife `claimed < claimSize`, `limit` ohne `written` | rot: „Uebersprungener Kandidat …“ `(2, false)` statt `(1, true)`; V-1 `(1, false)` statt `(0, true)` |
| VB | `due` des Doubles liest Kandidaten aus dem festgeschriebenen Bestand und liefert den Stand vor der Sperre | rot: `PERS-CT-12 (memory)`, das zweite `due` nennt Auftrag `…0003` |
| alt | `MemoryRecalculationStoreJobs.kt` aus `64eaa31d3` | grün, wie §3 angibt |
| VX | `due` des Doubles überspringt Zeilen, die die eigene Transaktion schon sperrt | **grün**: alle Fälle (Befund F-2) |

## Nachrechnung der Pflichtfälle

Engine-Double `InMemoryJobs`: `due` ordnet stabil nach `nextRunAt` über eine `LinkedHashMap`, also bei Gleichstand
in Einfügefolge; eigene Änderungen sind sofort sichtbar. Grenze = `claimSize`; „Gruppe“ = `claimed + written`.

**V-1** (`Rest hinter zurueckgestellter letzter Lease haengt vom faelligen Nachfolger ab`, Grenze 1,
`maxAttempts` 1). Vorlauf: J1 übernommen, `attempts` 1, Lease bis T; `now = T`; Policy aus.

1. Aufruf: Runde 1 `due(1)` = [J1], erschöpft, `expireFailure` = `null` → unverändert {J1}; `limit` = 1 + 1 = 2.
   Runde 2 `due(2)` = [J1], nichts Neues → Ende. Gruppe 0 ≤ 1. Restprobe `due(2)` = [J1] ⊂ Menge → `WorkResult(0,
   false)`, J1 unverändert. Erwartet ebenso.
2. J2 angelegt (`nextRunAt = T`). Runde 1 [J1] → unverändert; Runde 2 `due(2)` = [J1, J2], neu J2 → übernommen,
   Gruppe 1, Ende. Verarbeitung: Rechtequelle `POLICY_UNAVAILABLE`, J2 nach `PENDING`, `attempts` 0,
   `leaseVersion` 1, Backoff 2 s ± 20 %. Restprobe `due(2)` = [J1] → `WorkResult(1, false)`. Erwartet ebenso.
3. Sofort erneut: Runde 1 [J1], Runde 2 [J1] → Ende; Rest nein → `WorkResult(0, false)`.
4. Policy da, `now = nextRunAt(J2)`: Runde 1 [J1] → `recoverExhausted` schreibt `QUARANTINED`, `written` 1, Gruppe
   voll, Ende ohne Übernahme. Restprobe `due(1)` = [J2] ∉ Menge → `WorkResult(0, true)`.
5. Nächster Aufruf übernimmt J2 und schließt ab, Rest nein → `WorkResult(1, false)`, J2 `COMPLETED`.

**Fall 2** (`Uebernahme liest an zwei zurueckgestellten letzten Leases vorbei`, Grenze 1). Vorlauf: J1, J2 je
übernommen, Lease bis T; `now = T`; Policy aus; J3, J4 mit `nextRunAt = T` angelegt (Ordnung J1, J2, J3, J4).

1. Runde 1 `due(1)` = [J1] → unverändert, `limit` 2; Runde 2 [J1, J2] → J2 unverändert, `limit` 3; Runde 3
   [J1, J2, J3] → J3 übernommen, Gruppe 1, Ende. J3 nach `PENDING` mit Backoff. Restprobe `due(3)` = [J1, J2, J4],
   J4 ∉ Menge → `WorkResult(1, true)`; fällig und `PENDING` bleibt allein J4. Erwartet ebenso.
2. Runden wie oben, Runde 3 [J1, J2, J4] → J4 übernommen; Restprobe [J1, J2] → `WorkResult(1, false)`; J1, J2
   unverändert `IN_PROGRESS`, J3 und J4 mit `nextRunAt > now`. Erwartet ebenso.

**„Uebersprungener Kandidat verkuerzt die Gruppe und der dritte Auftrag bleibt faellig“** (Testkit-Double,
Grenze 2). E erschöpft mit Lease bis `now`, S und R `PENDING`, Ordnung E, S, R. Runde 1 `due(2)` = [E, S]: E →
`QUARANTINED`, `written` 1; S übernommen. Gruppe 2 = Grenze, `limit` 0, Ende. S abgeschlossen. Restprobe `due(1)`
= [R] → `WorkResult(1, true)`. Zweiter Aufruf: Runde 1 [R] übernommen, `limit` 1; Runde 2 leer → Ende, Rest nein →
`WorkResult(1, false)`. Erwartet ebenso; unter (f) zählt E nicht, Runde 2 übernimmt R → `(2, false)`.

**Sperre der Restprobe.** Folge eines Aufrufs mit einem Auftrag: Übernahme `lock SHARED`, `find`; Verarbeitung je
`lock`, `find`; Restprobe `lock SHARED`, `find`. Erste und letzte zwei Ereignisse sind `lock SHARED`, `find`. Ohne
Sperre in der Restprobe endet die Folge mit `find`, `find`; mit vertauschter Folge mit `find`, `lock SHARED`; ohne
`active` mit `find`, `lock SHARED`: jeweils rot.

**`dueSkipsOwnChanges`.** Zustand vor dem Fall aus den vorangehenden Fällen: fällig in A sind `low` (…0003) und
`high` (…8000…0002, beide `now − 1000 s`), `later` (`now − 999 s`), `early` (`now − 300 s`), `expired`, `onTheDot`.
`due(A, 4)` = [low, high, later, early]. In einer Transaktion: `due(2)` = [low, high] und sperrt beide; `low` →
`IN_PROGRESS`, Lease `now + 30 s`, nicht mehr fällig; `high` → `QUARANTINED`. Zweites `due(2)`: `low` und `high`
fallen nach dem Zustand nach der Sperre heraus → [later, early]. Orakel stimmt. Unter VB liefert der festgeschriebene
Bestand `low` im Stand vor der Sperre → rot; unter dem alten Double sind die eigenen Schreibvorgänge schon in
`jobs(tx)` → grün.

## Definition of Done

| DoD-Zeile | Stand und Beleg |
|---|---|
| Rest | **Nicht erfüllt.** Die genannten Ergebnisse sind belegt: Grenze 2 mit zwei bzw. drei fälligen (`Volle letzte Gruppe …`, `Eine volle Gruppe mit Rest …`), später fällige, gültig geleaste, ruhende und fremde Arbeit, übersprungene Kandidaten, `ALL_TENANTS`, zwei gleichzeitige Aufrufe. Die Übernahmegrenze hält der Code aber nur, solange jede Runde alle unverändert gelassenen Aufträge wieder im Fenster hat (F-1, F-2). |
| Wartezeit | Erfüllt. `Thread.sleep(idleWait)` mit `Duration`; JFR hält 1 ns, 999.999 ns, 1 ms und 37 ms; Null und −1 ns abgewiesen; Fortsetzung bei Rest jeder der drei Arbeiten; `close` unterbricht. |
| `make gates` grün, Stempel, E2E | Erfüllt für `4cb787bf8` (Gate-Nachweis gleich Stand, `make stempel-check` ohne Befund, kein E2E-Auslöser). Die Closure braucht den Lauf auf dem Stand nach der Zusammenführung mit dem fortgeschrittenen `main`. |
| Review und Verifikation getrennt | Erfüllt: `2026-12-17-slice-454-review-2.md` und dieser Bericht. |
| Doku-Update | Teilweise: `harness/sensors/test.md` nachgezogen; der neue Vertragsfall fehlt in den Sensor-Beschreibungen (F-5). |
| Closure-Notiz, Register, Risiken, Wellen-Closure | Offen, wie vor der Closure erwartet; das dritte Risiko aus §6 trägt seine Auflösung, den Ausgang setzt die Closure. |

**Gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“:** Keine DoD-Zeile sagt einen Runner gegen PostgreSQL zu;
die Zeile zu gleichzeitigen Aufrufen stützt sich auf das Testkit-Double, wie die erste Benennung es sagt. Die
Wartezeit-Zeile verlangt keine Last- oder Uhrenschwelle und berührt weder Aktivierung noch Nachholen. Keine Zeile
widerspricht der zweiten Benennung (alle erschöpften Leases je Aufruf). Ohne Befund an der DoD.

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Eine Runde übernimmt jeden neuen Auftrag ihres Fensters. Werden zwischen zwei Runden früher geordnete Zeilen frei, verdrängen sie unverändert gelassene aus dem Fenster, und die Gruppe übersteigt `claimSize`. Nachgerechnet bei Grenze 1: A, B fremd gesperrt (etwa von der Restprobe eines zweiten Fadens), Runde 1 liefert D unverändert, `limit` 2; Runde 2 liefert A, B, beide übernommen, Gruppe 2. | `SPEC-486` Nr. 1 („höchstens eine Gruppe“), `SPEC-004` j) | `RecalculationRunner.kt` · `fresh.forEach { job ->` | ja — Fall mit fremder Sperre, die vor der zweiten Runde endet | Gruppengrenze hängt an der Lieferform von `due` |
| F-2 | MEDIUM | `SPEC-441` Nr. 6 sagt zu, dass `due` einen unverändert gelassenen Auftrag derselben Transaktion wieder liefert; die Grenzformel trägt darauf. Kein Fall prüft das: Mutation VX (eigene gesperrte Zeilen überspringen) bleibt in allen Fällen grün. | `SPEC-441` Nr. 6 | `RecalculationStoreContract.kt` · `oracle(second == listOf(third, fourth))` | ja — VX oben | Gruppengrenze hängt an der Lieferform von `due` |
| F-3 | LOW | Kopf und §3 nennen nicht alles, was der Diff ändert: „Berührte Spec-Stellen“ ohne `SPEC-441` Nr. 6; die Tabelle in §3 ohne `RecalculationStoreContract.kt`, `ContractGateTest.kt`, `PersistenzVertragsfaelleTest.kt` und `spec/specification.md`. Die Prosa unter der Tabelle nennt die ersten beiden. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Rücksprungkanten-Regeln | Slice-Plan · `**Berührte Spec-Stellen:** \`SPEC-004\` j)` | nein | Datei-Tabelle hinter dem Diff |
| F-4 | LOW | `recoverExhausted` meldet `true`, auch wenn `recordFailure` am `update` scheitert (`DISCARDED`); ein solcher Auftrag zählt als geschrieben, §3 ordnet ihn der Menge der unverändert gelassenen zu. Unter der Sperre aus `due` nicht erwartet. | slice-454 §3 | `RecalculationRunner.kt` · `recordFailure(tx, job, failure)` vor `return true` | nein | Rückgabewert eines Schreibers verworfen |
| F-5 | LOW | Der neue Fall in `PERS-CT-12` läuft in `make test` und `make integration-test-blf-persistence-postgresql`; keine der beiden Sensor-Beschreibungen nennt ihn. | `AGENTS.md` §4 | `harness/sensors/integration-test.md` | nein | Neuer Fall ohne Zeile in der Sensor-Beschreibung |
| F-6 | INFO | Seit `4cb787bf8` liegt `main` weiter (`f3da7ee1e`); `gates-passed.head` gilt für `4cb787bf8`, nicht für den Stand nach der nächsten Zusammenführung. | [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | `.harness/state/gates-passed.head` | ja — `make gates` nach der Zusammenführung | Gate-Nachweis an einem Zwischenstand |

F-1 und F-2 sind eine Klasse: **Die Gruppengrenze hängt an der Lieferform von `due`.** Die Grenze folgt aus
`limit = unchanged.size + claimSize − claimed.size − written` nur, wenn jede Runde alle unverändert gelassenen wieder
im Fenster hat. Verlangt ist die vollständige Abdeckung der Klasse, nicht eine Einzelkorrektur: Die Grenze gilt für
jede Zusammensetzung des Fensters (eigene unverändert gelassene, fremd frei gewordene, neu festgeschriebene Zeilen),
und jede dieser Zusammensetzungen hat einen Fall, der unter Bruch der Grenze rot wird. F-1 und F-2 decken sich mit
F-1 und F-2 des Reviews; F-4 und F-5 mit dessen F-3 und F-4. V-1 der ersten Runde gehört zu einer anderen Klasse
(Bearbeitbarkeit in der Restmeldung); sie ist behoben.

## Bewertung des Restrisikos zum Vertragsfall

„Der Vertragsfall wird unter dem alten Double nicht rot, nur unter VB“ — bestätigt (Läufe „alt“ und VB). Das alte
Double las eigene Schreibvorgänge schon über `jobs(tx)`; seine Änderung betrifft eine fremde Festschreibung zwischen
Lesen und Sperre, die die Benennung in §3 ausdrücklich nicht als Fall baut. Insoweit ist der Rest tragbar.

`SPEC-441` Nr. 6 sagt drei Dinge zu: (1) Lieferung im Zustand nach der Sperre, auch nach eigener Änderung; (2) ein
übernommener oder nach `QUARANTINED` gesetzter Auftrag fehlt im zweiten `due`; (3) ein unverändert gelassener wird
wieder geliefert. Der Fall hält (2) und den Teil von (1), der (2) bewirkt, gegen Double und PostgreSQL. (3) prüft er
nicht (VX grün), und genau darauf ruht die Grenzformel der Runden. Der Fall hält damit nicht, was `SPEC-441` Nr. 6
zusagt; das ist F-2.

## Verdikt

**Nicht verifiziert.** Wartezeit, Restmeldung im sequentiellen Ablauf, V-1, Gate-Nachweis und Stempel sind
belegt; die Mutationen (a), (d), (f) und VB werden rot wie geplant. Die Übernahmegrenze nach `SPEC-486` Nr. 1 hält
der Code nicht für jede Lieferform von `due` (F-1), und der Vertragsfall deckt die tragende Zusage nicht (F-2).
Übergabe an den Planner: Klasse F-1/F-2 vollständig abdecken, F-3 bis F-5 im selben Zug nachziehen, danach dritte
Verifikationsrunde. Findet eine Nachrunde die Klasse wieder, nennt ihr Bericht sie erneut; findet die dritte
Nachrunde noch einen Befund, legt der Bericht dem Menschen die Wahl vor: weiterarbeiten oder den Rest als Slice in
`open/`.
