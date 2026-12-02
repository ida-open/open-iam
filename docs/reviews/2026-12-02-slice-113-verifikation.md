# Verifikation slice-113: Lesen aller verlangten Entzüge vor dem dauerhaften Ende des Auftrags — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
die Zusagen von `SPEC-137` Nr. 11 c) (1), (3), (4), `SPEC-155` (`PROV-E2E-022`), `SPEC-139` und `SPEC-210` mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), nicht gegen den Diff; den hat das
[Review](2026-12-02-slice-113.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-113 w3, reviewt hat der Reviewer auf w1
(0 HIGH, 3 MEDIUM, 1 LOW, 3 INFO). Verifiziert hat w2 (Arbeitsbaum `/Development/open-iam-verif-113`, detached).
Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge, §3 des Plans und der
Review-Report. Keine Aussage daraus ist ohne eigenen Lauf übernommen.

**Stand:** Code-Stand `77f9c39`; `origin/main` liegt auf `ebf865d`, dazwischen liegen allein Dateien von slice-106
unter `docs/reviews/`. Die Slice-Commits mit Code sind `c880246`, `a8b7e42`, `d0e69a7`, `13a546e`, `d7b3c1f`; der Diff
`0beed14^..77f9c39` enthält auch Dateien von slice-060, slice-106 und slice-107, deshalb ist er je Commit gelesen.
Der Arbeitsbaum war vor und nach allen Läufen sauber (`git status` leer; `.harness/state` ist ignoriert).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** DoD (2) und (3), `make gates`, `make docs-check` (Teil von `make gates`) und die drei Durchstiche sind
bestätigt. DoD (1) ist **teilweise** bestätigt: Der Produktcode liest vor dem Ende und hält den Auftrag bei Lesefehler
oder ohne Treffer offen, wertet aber allein „Treffer ohne Fehler“, nicht, ob ein Entzug noch aussteht (F-1 des Reviews;
Probe P-1 selbst gefahren, V-1). Das ist in §3 als benannte Grenze mit Träger slice-116 ehrlich geführt; kein Test
behauptet mehr, als er belegt, bis auf einen Satz im KDoc (V-2). Die Behebung von F-2 und F-3 hält: X-1 bis X-4 sind
je rot. Elf eigene Mutationen: acht rot, drei grün an Stellen ohne Fall (V-3). Offen sind die Closure-Punkte.

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg (selbst geprüft oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | (1) Lesen vor dem Ende: `FAILED` liest jeden verlangten Entzug; ein ausstehender Entzug hält offen, der nächste Versuch sendet allein, was fehlt; Ende mit `reasonCode` der ersten Abweisung, wenn nichts mehr aussteht; Fehler ohne Entzug unverändert | Code gelesen (`settleFailed`, `readBeforeEnd`, Z. 204 bis 230): Eintritt nur bei `revoking && writeSent && PERMANENT`; Lesefehler `PERMANENT` endet mit dessen Grund, `AMBIGUOUS` mit `MATCH_AMBIGUOUS`, `OUTCOME_UNKNOWN`, `RETRYABLE` und kein Treffer bleiben `RETRYABLE`, mehrere Treffer `MATCH_AMBIGUOUS`; Fehler ohne Entzug: Test „ohne verlangten Entzug“ grün, M-6-Reihe im Plan. **Aber** `else -> rejection`: ein Treffer mit noch stehendem, nicht abgewiesenem `REVOKE` beendet den Auftrag mit der Abweisung (P-1, siehe V-1) | teils (V-1) |
| 2 | (2) `FakeTarget.calls` führt Lese- und Schreibaufrufe in Reihenfolge; `PROV-E2E-022` Fall 3 prüft in beiden Reihenfolgen, dass das letzte Lesen nach dem letzten Entzug liegt, Ende mit `reasonCode` der Abweisung, nie `VERIFIED` | `Doubles.kt`: `calls` (`read`, `write:<Schlüssel>`, `create`), `lastCallIsRead()`; `rejectedAndTransient` ruft `assertReadAfterLastWrite()` und `endedWith("INSUFFICIENT_RIGHTS")`; zwei Tests (erste, zweite Reihenfolge) grün; M-1 und M-2 machen beide rot | ja |
| 3 | (3) Mutationsbeleg: der Fall rot ohne das Lesen, grün mit ihm, Wegwerfkopie, Beleg in der Closure-Notiz | M-1 (Lesen entfernt): selbst gefahren, rot, 10 Fälle, darunter Fall 3 in beiden Reihenfolgen; Stand ohne Mutation: 119 Fälle, 0 rot. Die Notiz steht aus (§7 „offen bis zur Closure“) | Beleg ja; Notiz offen |
| 4 | `make docs-check` und `make gates` grün | `make gates` Exit 0, 56 s, `d-check: 673 Datei(en) geprüft, 0 Befund(e)`, `gesamt: 0 Befund(e)`, `solid-check: 7 Befund(e), davon 0 FAIL`, `stempel-check: Selbstprobe und Stempel gueltig`, `28 von 30 stempelbaren Einheiten uebernommen`; `git status` danach sauber (kein neuer Stempel) | ja |
| 5 | `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` je Exit 0 auf dem Stand | alle drei Exit 0 (Tabelle unten) | ja |
| 6 | Review durchgeführt, Report liegt vor, kein Self-Review | [Report](2026-12-02-slice-113.md) von w1 (Bauer w3); das Kästchen setze ich nicht | Report ja; Kästchen offen |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 steht auf „offen bis zur Closure“ | nein, steht aus |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | §6 nennt vier Risiken, Ausgänge „bei Closure“ bzw. „slice-116 trägt“; kein Wert eingetragen | nein, steht aus |

## Plan gegen Code

| §3 Zeile | Code-Stand | Urteil |
|---|---|---|
| `OrderProcessor.kt` Punkt 1 (Eintritt, `readBeforeEnd`, Ausgänge) | `c880246`, `d0e69a7` (Zerlegung), `13a546e` (`settleFailed`); Plan-Satz „Lesefehler `PERMANENT` oder `AMBIGUOUS` → Ende mit dessen Grund“ gleich `applyFailed` | gleich |
| `Doubles.kt` Punkt 2 (Zähler) | `calls`, `lastCallIsRead`, dazu `rejectApply`, `duplicateMatchAfterApply`, `unavailableRetryAfter` (Letzteres gehört zu slice-106) | gleich; Test-Hilfen über §3 hinaus sind in §3 als Fälle je Ausgang gedeckt |
| `RevocationOutcomeTest.kt` Punkt 3 (Fall je Ausgang) | verifiziert (zwei Reihenfolgen), vorübergehend, ohne Treffer, dauerhaft, ohne verlangten Entzug, Eintritt `PERMANENT`, Eintritt `writeSent`, mehrere Treffer, `OUTCOME_UNKNOWN` | gleich; die fünf Teilfall-Namen sind umbenannt (`grep` „Teilfall ohne Lesen“ in `src/test`: 0) |
| `OrderStateMachine.kt` ungeändert (Plan Nr. 1) | Der Diff der Slice-Commits berührt die Datei nicht; die Änderungen darin stammen von slice-106 (`retryAfter`) und slice-060 (`TARGET_DEFINITION_MISSING`) | gleich |
| Review-Report | liegt | gleich |

Spec: `SPEC-137` Nr. 11 c) (3) „Scheitert danach ein lesender Aufruf, der die Entzüge bestimmt, vorübergehend, ist es
dieser Fehler und nicht eine frühere Abweisung“: gehalten (Fall „vorübergehend“, `RETRYABLE`, `attempts` zählt,
`readRetries` 0). (4) „Der nächste Versuch liest zuerst und sendet allein, was fehlt“: gehalten, die Wiederholung in
`rejectedAndTransient` sendet allein den fehlenden Entzug. (1) „Solange ein Entzug aussteht … trägt der Auftrag nie den
`reasonCode` eines anderen Teils“: im Weg über `apply` gehalten, im Weg über das Lesen nur, soweit das Lesen einen
Fehler oder kein Ergebnis liefert (V-1). `SPEC-210` (zusätzliches Lesen ist kein schreibender Versuch, zählt nicht
gegen `PROVISIONING_MAX_READ_RETRIES`): M-5 rot, `readRetries` 0 geprüft. `SPEC-139` (`MATCH_AMBIGUOUS`, Timeout beim
Lesen als „temporär“): gehalten, X-3 und X-4 je rot.

**Zerlegung von `execute` verhaltensgleich.** Der alte `FAILED`-Zweig war
`val failure = result.failure ?: ConnectorFailure(OUTCOME_UNKNOWN); finish { applyFailed(it, failure, writeSent, now)
}`;
der `else`-Zweig von `settleFailed` ist wortgleich. `revoking` wird vor `apply` aus `match` und `current.desired`
gebildet (`Revocations.goal` und `pending` sind reine Funktionen, gelesen) und hängt von nichts ab, was `apply` ändert.
Alle übrigen Ausgänge von `execute` sind im Diff unberührt. Die ganze Suite des Moduls lief auf dem Stand grün
(119 Fälle).

## Behebung von F-2 und F-3

| Befund des Reviews | Fall | Beleg (eigener Lauf, Wegwerfkopie von `77f9c39`) | gehalten |
|---|---|---|---|
| F-2 `PERMANENT` | `PROV-E2E-022 geht ein Entzug vorübergehend aus, liest der Versuch nicht zusätzlich …` | X-1 (Bedingung entfernt): rot, genau dieser Fall | ja |
| F-2 `writeSent` | `PROV-E2E-022 weist das Ziel ab, bevor ein schreibender Aufruf geht, endet der Auftrag ohne zusätzliches Lesen` | X-2: rot, genau dieser Fall | ja |
| F-3 mehrere Treffer | `PROV-E2E-022 trägt das Lesen … mehrere Treffer, endet der Auftrag mit MATCH_AMBIGUOUS` | X-3: rot, genau dieser Fall | ja |
| F-3 `OUTCOME_UNKNOWN` | `PROV-E2E-022 endet das Lesen … mit unbekanntem Ausgang, bleibt der Auftrag RETRYABLE` | X-4: rot, genau dieser Fall | ja |
| F-4 Commit löst nicht auf | `c849b9e` steht nicht mehr im Plan | `grep c849b9e` im Slice: kein Treffer | ja |

F-1 und das Sichtbarkeitsfenster: In §3 „Benannte Grenzen“ steht die Grenze mit Träger slice-116 (liegt in
`docs/plan/planning/open/`, mit Festlegung des Architect, DoD und Mutationen für P-1 und P-2). §6 nennt sie als
Risiko mit Ausgang „slice-116 trägt den ersten Teil“. Das ist ehrlich: Der Plan sagt, dass `readBeforeEnd` allein
„Treffer ohne Fehler“ wertet. Die Tests belegen, dass gelesen wird, nicht, dass der Entzug verifiziert ist. Ein Fall,
der
das Gegenteil behauptet, liegt nicht vor; ein Satz im KDoc tut es (V-2).

## Mutationen (eigene, am Produktcode, Wegwerfkopie)

Kopie aus `git archive 77f9c39` im Scratchpad des Laufs, nie im Arbeitsbaum; ohne `stempel/`, damit nichts übernommen
wird; je Lauf `:open-iam-provisioning:test --rerun` mit den Einstellungen von `tools/repo/gradle.sh` (JDK 21, ohne
Netz, `--dependency-verification strict`); Ergebnis aus den JUnit-XML gezählt. Ohne Mutation: 119 Fälle, 0 rot.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M-1 | `if (false && revoking && …)`: Lesen in `FAILED` entfällt | rot, 10 Fälle (alle Fälle mit Lesen vor dem Ende, Fall 3 in beiden Reihenfolgen) |
| M-2 | `readBeforeEnd` wertet das Lesen vor `apply` statt eines neuen Lesens | rot, dieselben 10 Fälle |
| M-5 | `readFailed` statt `applyFailed` (zählt gegen `PROVISIONING_MAX_READ_RETRIES`) | rot, 3 Fälle (vorübergehend, ohne Ergebnis, unbekannter Ausgang) |
| X-1 | Bedingung `PERMANENT` entfernt | rot, 1 Fall (Eintritt `PERMANENT`) |
| X-2 | Bedingung `writeSent` entfernt | rot, 1 Fall (Abweisung vor jedem Schreiben) |
| X-3 | Zweig `matches.size > 1` entfernt | rot, 1 Fall (`MATCH_AMBIGUOUS`) |
| X-4 | Umwandlung `OUTCOME_UNKNOWN` nach `RETRYABLE` entfernt | rot, 1 Fall (unbekannter Ausgang) |
| N-4 | `revoking` zusätzlich nur ohne verlangte Zuordnungen (Entzug neben neuer Zuordnung zählt nicht) | rot, 3 Fälle (`PROV-E2E-019` (b) zweimal, zwei Entzüge mit abgewiesenem ersten) |
| N-1 | `if (lost) return` nach `apply` in `execute` entfernt (Lease verloren) | **grün**, kein Fall |
| N-2 | Vorgabe bei `FAILED` ohne Fehler `PERMANENT` statt `OUTCOME_UNKNOWN` | **grün**, kein Fall |
| N-3 | `settleFailed` übergibt dem Lesen `goal` ohne `externalId` des Treffers | **grün**, kein Fall |

N-1 bis N-4 liegen an Stellen ohne Tabellenzeile in §3 (Lease-Prüfung, Vorgabe ohne Fehler, Parameter des Lesens,
Bildung von `revoking`). Die Reihenfolge der Entzüge (M-7) habe ich nicht neu gefahren; sie ist im Plan als nicht
wächterrelevant benannt. M-3, M-3b, M-4, M-6 habe ich nicht neu gefahren; M-6 deckt N-4 teilweise.

**Probe P-1 (nur Probe, nicht im Repo):** Test in der Kopie: zwei Entzüge, `editor` abgewiesen, `afterWrite` setzt
`viewer` nach jedem Schreiben wieder. Ausgabe:
`state=QUARANTINED reason=INSUFFICIENT_RIGHTS roles=[editor, viewer] calls=[read, write:disable, write:revoke:…editor,
write:revoke:…viewer, read]`. Der Auftrag endet, obwohl `viewer` weder abgewiesen noch verifiziert ist (F-1 bestätigt).

## Läufe

| Lauf | Ergebnis | Dauer |
|---|---|---|
| `docker ps -a` vor jedem Durchstich | leer (kein fremdes Compose-Projekt) | — |
| `make durchstich` | Exit 0 (`DurchstichTest` 7, `NeuberechnungTest` 11, `ProzessTest` 11, `ProvisionierungsspeicherTest` 4; 0 übersprungen) | 52 s |
| `make durchstich-keycloak` | Exit 0 (`KeycloakDurchstichTest` 10, 0 übersprungen) | 46 s |
| `make durchstich-ganzer-weg` | Exit 0 (`GanzerWegTest` 1) | 40 s |
| `make gates` | Exit 0, `0 Befund(e)`, solid-check 0 FAIL, stempel-check gültig | 56 s |
| Modul-Test ohne Mutation (Kopie, JDK 21) | 119 Fälle, 0 rot | 38 s |

Seriell gefahren auf dem Stand `77f9c39`. Der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt, weil der Slice Code
unter
`iam/` ändert. Die Targets führen die Tests dieses Slice nicht aus; sie belegen den Stand der Testumgebung. Stempel:
`make gates` hat nichts neu geschrieben.

## Befunde

**HIGH:** keine.

**MEDIUM**

- **V-1: DoD (1) nur teilweise: „Treffer ohne Fehler“ gilt als verifiziert (F-1 des Reviews).** `readBeforeEnd` endet
mit
  `else -> rejection`, ohne `differences` zu lesen. P-1 oben zeigt `QUARANTINED` mit `INSUFFICIENT_RIGHTS`, während ein
  nicht abgewiesener Entzug steht; `SPEC-137` Nr. 11 c) (1) verlangt dort offen. Gemildert: Der Auftrag ist nicht
  `VERIFIED`, die Quarantäne ist sichtbar, die Wiederaufnahme liest zuerst. Die Grenze steht ehrlich in §3 und §6, der
  Träger slice-116 ist in `open/` angelegt (Festlegung, DoD, Mutationen). Folge: Das Kästchen (1) darf mit der Grenze
  benannt gesetzt werden, nicht als „SPEC-137 Nr. 11 c) erfüllt“; die Closure-Notiz sagt „teilweise, Rest slice-116“.

**LOW**

- **V-2: Ein KDoc sagt mehr, als der Test belegt.** `RevocationOutcomeTest.kt` Z. 108: „nachdem der Auftrag die Entzüge
  durch Lesen verifiziert hat (SPEC-137 Nr. 11 c))“. Der Test belegt das Lesen nach dem letzten Schreiben und den
  Endzustand, nicht, dass das Lesen die Entzüge als wirksam zeigt (V-1). Ein Leser nimmt den Fall als Beleg für
  „verifiziert“. Der Satz gehört auf „liest vor dem Ende“; §3 sagt es richtig.
- **V-3: Drei Stellen im neuen Code ohne Fall (N-1, N-2, N-3 grün).** N-3 betrifft eine Zeile dieses Slice
  (`goal.copy(externalId = current.externalId ?: match?.externalId, …)` in `settleFailed`): Das Doppel findet das Konto
  auch über das Abgleichsmerkmal, deshalb prüft kein Fall, dass das Lesen mit der Kennung des Treffers geht. N-1 und N-2
  liegen in altem, wortgleich verschobenem Code (`if (lost) return`, Vorgabe `OUTCOME_UNKNOWN`); N-1 ist die benannte
  Grenze „Lease-Ablauf“ (§3), N-2 hat keine Zeile in §3. Kein Verhalten dieses Slice fällt dadurch unbelegt; die Zeilen
  wären Kandidaten für einen Fall in slice-116.

**INFO**

- **V-4: Zahlen in §3 sind überholt.** M-1 nennt „8 Fälle“, M-2 „dieselben 8“, M-5 „2 Fälle“; auf dem Stand sind es
10, 10
  und 3, weil `13a546e` zwei Fälle ergänzte (mehrere Treffer, unbekannter Ausgang), die unter M-1, M-2 und M-5 mitrot
  werden. §3 nennt den Stand der M-Reihe ehrlich als früheren; die Closure-Notiz zieht die Zahlen nach oder lässt sie
  weg.
- **V-5: Lease im Fall 3.** §6 verlangt, dass die Prüfung nennt, ob ein Lease-Ablauf im Fall 3 vorkommt: Er kommt nicht
  vor. Kein Fall stellt die Uhr innerhalb eines Laufs vor (`later()` allein zwischen zwei Läufen, `LEASE` ist 300 s);
  N-1 bestätigt, dass die Prüfung `lost` nach `apply` in keinem Fall liegt. Das Lesen nach `apply` hat kein eigenes
  Lease-Budget; bei Verlust scheitert der Compare-and-Set in `finish`, der Versuch schreibt nichts.
- **V-6: `AUS-005` im Bericht von `solid-check` nicht benutzt.** `tools/repo/solid/ausnahmen.txt` führt `AUS-005`
  (`OrderProcessor.kt`, Komplexität, Frist 2027-03-31, `slice-064`); `befunde.txt` des Laufs nennt `AUS-001` bis
  `AUS-004`,
  `AUS-006`, `AUS-007`, nicht `AUS-005`. `run` ist in diesem Slice unverändert; woher die Absenkung kommt, habe ich
  nicht
  geklärt. Hinweis für slice-064.
- **V-7: Grund des Lesens ist die Klasse.** Ein vorübergehend gescheitertes Lesen trägt als Grund allein die
Fehlerklasse
  (`RETRYABLE`), nicht den `reasonCode` des Lesens (`retryAfterWrite` persistiert keinen); §3 benennt es. Der Fall prüft
  `assertNotEquals("INSUFFICIENT_RIGHTS", …)` nicht mehr als Beleg dafür.

## Offen für die Closure

Kein Kästchen ist gesetzt (nicht meine Rolle). Offen:

- **Vor der Closure:** V-2 (ein Satz im KDoc, Zeile 108), die Zahlen in §3 (V-4) und der Wortlaut von DoD (1) bzw. der
  Notiz („teilweise, Rest slice-116“, V-1).
- **In die Closure:** `CO-008` R-41 (Zeile 142) nennt `OrderProcessor.kt` „Z. 196 bis 199 `Outcome.FAILED`“ und
  „beendet den Auftrag, ohne die übrigen verlangten Entzüge vorher zu lesen“. Heute steht der Zweig in `execute` Z. 197,
  `settleFailed` Z. 204 bis 211, `readBeforeEnd` Z. 219 bis 230; der Mangel „ohne zu lesen“ ist behoben, der Rest
  (abgewiesen oder ausstehend) ist Gegenstand von slice-116. R-41 wird geschlossen oder auf diesen Rest umgeschrieben;
  `CO-008` nennt slice-116 heute nicht (`grep`: kein Treffer).
- **In die Closure:** Closure-Notiz mit Mutationsbeleg (M-1 und die X-Reihe, Stand `77f9c39`), Steering-Loop-Lerneintrag
  (Kandidat: eine Zusage-Zeile der Spec wird erst mit dem Fall belegt, der den Inhalt des Lesens prüft, nicht nur sein
  Stattfinden), Ausgänge der vier Risiken in §6, Haken für Review, `make gates`, Durchstiche und Mutationsbeleg.
- **slice-116 als Träger von F-1:** liegt in `open/`, der Plan nimmt P-1, P-2, X-1 bis X-4 auf; V-3 (N-3) und V-5
  gehören dorthin.

## Grenzen

- Die drei Durchstich-Targets führen `RevocationOutcomeTest` nicht; ihr Exit 0 belegt die Testumgebung auf `77f9c39`,
  nicht diese Fälle. Die Fälle habe ich in der Kopie mit JDK 21 gefahren; JDK 25 stützt sich auf den übernommenen
  Stempel von `make gates`.
- „Wirksam“ am Ziel ist der Zustand des `FakeTarget`; die Wirkung am echten Keycloak prüft kein Fall dieses Slice.
- Elf Mutationen, nicht erschöpfend; M-3, M-3b, M-4, M-6 und M-7 sind nicht neu gefahren.
- P-1 ist eine Probe am Doppel; ob ein echtes Ziel einen angenommenen Entzug wieder setzt, sagt sie nicht.
