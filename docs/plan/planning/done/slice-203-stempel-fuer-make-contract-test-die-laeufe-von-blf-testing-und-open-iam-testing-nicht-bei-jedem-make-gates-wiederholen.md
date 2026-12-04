# Slice slice-203: Stempel für `make contract-test` (Läufe des Testkits nicht bei jedem `make gates` wiederholen)

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** `SPEC-513` · `SPEC-081` · `SPEC-299` · `SPEC-024`

**Verantwortlich:** open-iam-w1 (Zweig slice-203)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Dringend, Operator-Anforderung (2026-12-04).** `make gates` dauert etwa 5,5 bis 6 Minuten, vor 24 Stunden waren es
etwa 40 Sekunden. Der Operator: „wir wollten Stempel einsetzen, wir stehen am Anfang“.

**Anlass aus dem Repo:** `make test` fährt stempelbar
([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `stempel/test-*`). Das Gate `contract-test`
(`tools/repo/contract-test.sh`, das `tools/repo/gradle.sh contract` ruft)
fährt dagegen `:blf-testing:test :open-iam-testing:test` ohne Stempel: die vollen Testprojekte (mehr als 1800 Tests
einschließlich der Verletzungstests, rund 409 Contract-Fälle) bei **jedem** `make gates` noch einmal, nur um
`build/reports/contract-test/<modul>/` zu schreiben (gemessen 4 min 44 s bis 4 min 54 s).

**Ziel:** `make gates` wiederholt die Läufe von `blf-testing` und `open-iam-testing` für `contract-test` nicht mehr,
solange ihr Eingang gleich ist: der Bericht je Modul stammt aus einem Stempel oder gespeicherten Ergebnis mit
Herkunft, oder die Prüfeinheit „contract-test je Modul“ ist eine eigene Stempel-Einheit mit dem Hash ihrer Eingänge
wie die übrigen Einheiten — ohne die Zusage zu schwächen (kein Gate gelockert, `AGENTS.md` §3.6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Senkung von Schwelle, Fallzahl oder Verletzungsprobe des Gates — das wäre eine Lockerung nach `AGENTS.md` §3.6
  und braucht eine eigene ADR; übernommen wird ein Ergebnis mit gleichem Eingang, nicht weniger geprüft.
- Die Beschleunigung anderer Gates oder von `make test` — der Operator-Anlass nennt `contract-test` als den Posten;
  was die Messung in Punkt 3 sonst auffällt, bekommt je Befund einen eigenen Slice in `open/`.
- Die Fälle selbst und ihre Ports (`slice-195`, `slice-197` bis `slice-202`) — der Slice ändert, wann sie fahren,
  nicht, was sie prüfen.
- Ein Volllauf zu festen Zeitpunkten oder zum Release —
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) schließt ihn aus; die rotierende Stichprobe
  bleibt deren Mittel.

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Architect-Entscheid: Wie die Einheit „contract-test je Modul“ gestempelt wird (eigene Stempel-Einheit mit Hash der
      Eingänge, oder Bericht aus dem Stempel von `make test` rekonstruiert, wenn `ContractGateTest` den Bericht
      schreibt und derselbe Lauf Test und Bericht liefert), steht in der Spezifikation (`SPEC-513`, `SPEC-081`) oder in
      einer Folge-ADR `Proposed`, die [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) mit
      `Schärft:` ergänzt oder in den genannten Stellen mit `Supersedes:` ablöst; der Architect entscheidet, ob
      `SPEC-513` und `SPEC-081` genügen. Der Entscheid nennt Eingang des Hashes, Selbstprobe und Stichprobenrotation
      der Einheit
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
- [x] Umsetzung in `tools/repo/` und `tools/repo/gradle.sh` nach dem Entscheid: ein `make gates` bei unverändertem
      Eingang fährt `blf-testing` und `open-iam-testing` nicht und schreibt `build/reports/contract-test/` mit
      Herkunft des Stempels; jeder Fall `FAIL` oder `ERROR` und jede geänderte Eingabe fährt den Lauf voll. Belegt durch
      `make contract-test-probe` (Zweige von `contract-test.sh`), `make stempel-probe` (Berichts-Zweige von
      `stempel.sh`, in `make gates`) und eine Mutationsprobe des Stempels (Eingang geändert, Stempel von
      Hand verändert, Stempel ohne `PASS`; `AGENTS.md` §3.8)
      ([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)).
- [x] Messung vorher und nachher von `make gates` und `contract-test` steht in der Closure-Notiz (Dauer, Lauf mit und
      ohne Stempeltreffer); die Target-Zeile in `harness/README.md` §Sensors nennt keine Zahl (`AGENTS.md` §4) und
      wird im selben Commit nachgezogen; Doku in `docs/developer/bauen-und-testen.md`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: `docs/developer/bauen-und-testen.md` und die Zeile von `make contract-test` in `harness/README.md`
      §Sensors (Bindung, ohne Zahl).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
  Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit). Beleg (§7): Anker — `liegt in` `harness/README.md` §Sensors
  und [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md); Folge-Slice — keine, offen
  beim Operator die Annahme von [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)
  und [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md); Register — `evidence/slice-203.md`.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Entscheid des Architect (Liefer-Punkt 1):**
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)
(Proposed; löst [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 und
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1 allein für die Fälle des Testkits
ab) und `SPEC-513` Anm. 6, `SPEC-081`, `SPEC-024`, `SPEC-299` Nr. 2 (im selben Stand geändert). Gewählt ist weder eine
neue Einheit noch ein zweiter Lauf: **`make contract-test` fährt nichts mehr, es liest den Bericht, den der gestempelte
Test-Task des Testkits in `make test` schreibt.** Die Einheiten sind `test-blf-testing-jdk<d>` und
`test-open-iam-testing-jdk<d>` (`<d>` = `default` in `gradle/jvm-targets.properties`, heute 21). Eingang des Hashes,
Selbstprobe und Stichprobenrotation bleiben die der 0070; neu sind zwei Berichtsdateien neben dem Stempel und der
Vergleich des Berichts in der Stichprobe. Lesart: Das Lastenheft ändert sich nicht;
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
verlangen die Freigabe, die unberührt bleibt (das Release-Gate fährt ohne Stempel),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
das grüne Gate vor dem Hauptzweig, und ein übernommenes `PASS` ist ein beobachteter Lauf mit gleichem Eingang.

### Umsetzungsanweisung für den Implementer

Arbeite in dieser Folge; jede Datei steht in der Kopplung der nächsten.

1. **`build-logic/src/main/kotlin/openiam.stempel.gradle.kts`.** Im `doFirst` von `einheiten.configureEach`, nach
   `workingDir = arbeit`, setze `environment("OPENIAM_CONTRACT_BERICHT", arbeit.resolve("bericht").path)`. Damit
   schreibt `ContractGateTest` (unverändert in der Logik) seinen Bericht nach
   `<lauf>/arbeit/<projekt>-<task>/bericht/<modul>/contract-test.json|xml`. Der Kommentar nennt die Kopplung an
   `stempel.sh abschluss`. Ohne `openiam.stempel.lauf` ändert sich nichts.
2. **KDoc beider `ContractGateTest`** (`blf/testing/blf-testing/...` und `iam/testing/open-iam-testing/...`): der
   Satz sagt, dass der Lauf von `make test` die Variable setzt und `stempel.sh` den Bericht ablegt; nur Text, kein Code.
3. **`tools/repo/stempel.sh`** (sein Hash geht in jede Einheit ein, also fahren alle Einheiten einmal):
   - Konstante `BERICHT_MODULE=(blf-testing open-iam-testing)` und eine Funktion `bericht_kennung <modul>` →
     `test-<modul>-jdk<d>`, `<d>` aus `sed -n 's/^default=//p' gradle/jvm-targets.properties`.
   - `plan`: Eine Einheit aus `bericht_kennung` gilt nur dann als `passend` (`uebernommen`), wenn zum Stempel mit
     gleichem Hash beide Dateien `stempel/<Kennung>.bericht.json` und `.bericht.xml` als reguläre Dateien (kein Link)
     vorliegen und der Kopf der JSON `{"gate":"contract-test","status":"PASS"` trägt; sonst `gelaufen`. Der Stempel
     selbst bleibt vier Zeilen, `stempel_lesen` unverändert.
   - `abschluss`: Zu Beginn `rm -rf build/reports/contract-test` und neu anlegen. Je Einheit aus `bericht_kennung`:
     (a) `uebernommen`: kopiere die zwei abgelegten Dateien nach `build/reports/contract-test/<modul>/`;
     (b) sonst: frischer Bericht unter `$lauf/arbeit/<modul>-<task>/bericht/<modul>/` (`<task>` ist `${task##*:}`).
     Ein Task-Ergebnis `PASS` ohne beide Dateien oder mit JSON-Kopf ohne `PASS` wird `ERROR`. Bei `PASS` und Gradle
     Exit 0: zuerst die Berichtsdateien nach `stempel/` schreiben, dann den Stempel (Reihenfolge, damit kein Stempel
     ohne Bericht steht). Bei `stichprobe`: vorher `cmp` des frischen mit dem abgelegten Bericht (beide Dateien); eine
     Abweichung ist Status `FAIL` mit Meldung „Bericht weicht vom abgelegten ab“, `loeschen` entfernt Stempel und beide
     Berichtsdateien, Exit 1. `loeschen` löscht die Berichtsdateien immer mit. Den frischen Bericht legst du in jedem
     Fall (auch bei `FAIL`, wenn er da ist) nach `build/reports/contract-test/<modul>/`, damit der rote Fall im Bericht
     steht.
   - `abschluss` schreibt zudem `build/reports/contract-test/herkunft`, je Modul eine Zeile
     `<modul> <Kennung> <Entscheidung> <Hash oder -> <Ergebnis>` (Felder durch Leerzeichen; Entscheidung wie im Bericht
     von `abschluss`, Ergebnis `PASS`, `FAIL` oder `ERROR`; bei `uebernommen` ist es `PASS`).
   - `check`: Eine Datei `stempel/<K>.bericht.json|xml` ist ein Befund (Exit 1), wenn `<K>` keine Kennung aus
     `bericht_kennung` ist, `stempel/<K>` fehlt, die zweite Berichtsdatei fehlt oder der JSON-Kopf nicht `PASS` ist;
     die Prüfung „gehört zu einer Einheit des letzten Laufs“ gilt für `<K>`, nicht für den Dateinamen. Die Dateien
     tragen nur diese Namen (keine anderen Endungen unter `stempel/`).
   - Kopfkommentar von `stempel.sh` und Abschnitt Kopplung nachziehen. Hash-Funktion, Eingangsliste und
     `SELBSTPROBE_HASH` bleiben.
4. **`tools/repo/contract-test.sh`:** kein Aufruf von Gradle und kein `rm -rf` des Berichtsverzeichnisses; lösche nur
   `contract-test.json` und `contract-test.xml`. Je Modul verlangt es `<modul>/contract-test.json`, `.xml` und eine
   Zeile von `build/reports/contract-test/herkunft`, sonst Exit 2. Ist die Entscheidung nicht `nicht-stempelbar`, muss
   der Hash der Zeile dem in `stempel/<Kennung>` gleichen, sonst Exit 2. Das Ergebnis der Einheit ersetzt den
   Gradle-Exit: Bericht `PASS` mit Ergebnis außer `PASS` ist Exit 1 (Meldung „ein Test des Testkits ist rot“). Die
   Zusammenführung, der Status und die Ausgabezeile bleiben; die Ausgabe nennt zusätzlich je Modul die Entscheidung.
   Die JSON-Feldmenge ändert sich nicht (`herkunft` steht in der Datei daneben). Kopfkommentar und Kopplung
   nachziehen.
5. **`tools/repo/gradle.sh`:** Das Kommando `contract` entfällt (Aufrufzeile, `case`, die Distribution-Prüfung, das
   Argument `:blf-testing:test :open-iam-testing:test` und der Kopfkommentar samt `OPENIAM_CONTRACT_BERICHT`).
6. **`repo.mk`:** Kommentar und Hilfetext von `contract-test` nennen, dass das Target den Bericht des Test-Tasks liest;
   die Ordnungskante `contract-test: | test` bleibt und trägt die Aussage.
7. **`tools/repo/contract-test-probe.sh`:** Der Stub für Gradle entfällt. Je Fall legt die Probe in einem temporären
   Baum `build/reports/contract-test/<modul>/contract-test.json|xml`, die Datei `herkunft` und `stempel/<Kennung>`
   (vier Zeilen mit dem Hash der Zeile) an und fährt die Kopie von `contract-test.sh`. Die bestehenden Fälle bleiben
   mit dem Ergebnis der Einheit statt des Gradle-Exits (`PASS`/`FAIL`/`ERROR`). Neu: `uebernommen` und `gelaufen`
   mit Hash gleich (Exit 0, Ausgabe nennt die Entscheidung), `nicht-stempelbar` ohne Stempel (Exit 0), Hash der Zeile
   ungleich Stempel (Exit 2), Zeile in `herkunft` fehlt (Exit 2), Bericht `PASS` bei Ergebnis `FAIL` (Exit 1),
   Bericht eines früheren Laufs ohne `herkunft` (Exit 2). Kopfkommentar: Der Stub ersetzt `stempel.sh`; ob der Lauf
   die Berichte ablegt, belegt allein `make test`.
8. **Doku im selben Commit wie die Zeile (`AGENTS.md` §4):** die Zeile von `make contract-test` und die Grenze
   „`make contract-test` fährt …“ in `harness/README.md` §Sensors (Bindung zusätzlich
   [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und
   [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); keine
   Zahl; „fährt die Fälle … gegen Testdoubles“ wird „liest den Bericht der gestempelten Einheit“);
   `docs/developer/bauen-und-testen.md`.
9. **Keine Änderung** an `Makefile`, an den Hash-Eingängen, am Format des Stempels, an `ContractGateTest` in der Logik,
   am Lastenheft.

**Stempelnamen und Eingang.** Stempel `stempel/test-blf-testing-jdk<d>` und `stempel/test-open-iam-testing-jdk<d>`
(unverändert), dazu `stempel/<dieselbe Kennung>.bericht.json` und `.bericht.xml`. Eingang des Hashes: wie jede
Test-Einheit nach `SPEC-513` Anm. 6 Satz 3 (Rahmen, `stempel.sh`, Verzeichnis jedes Projekts der Hülle); `blf-api`
(`blf-testing`) und `open-iam-api` (`open-iam-testing`) liegen in der Hülle, sie sind also Eingang. Die Datei
`contract-test.sh` ist kein Eingang: Sie ändert den Bericht der Fälle nicht.

**Belege des Implementers (Mutationsprobe, einmalig, im Wegwerfklon oder eigenen Arbeitsbaum, Ergebnis in die
Closure-Notiz):** (1) zweiter `make gates` ohne Änderung: beide Testkit-Einheiten `uebernommen`, `contract-test`
unter 5 s, Bericht in `build/reports/contract-test/` samt `herkunft`; (2) eine Zeile in `blf-api` oder eine Fixture
des Testkits geändert: Einheit fährt, neuer Bericht und Stempel; (3) Hash im Stempel von Hand geändert: Einheit fährt;
(4) `.bericht.xml` gelöscht, Stempel passend: Einheit fährt; (5) `.bericht.json` von Hand geändert und
`STICHPROBE=test-blf-testing-jdk<d> make test`: Exit 1, Stempel und Berichtsdateien gelöscht; (6) Stempel ohne `PASS`:
`make stempel-check` Exit 1; (7) ein Fall des Testkits unter Verletzung rot: Einheit `FAIL`, kein Stempel,
`make contract-test` Exit 1; (8) `make contract-test-probe` grün. Ein neuer Fixture-Satz entsteht nicht: Die
Selbstprobe der Hash-Funktion ändert sich nicht, die Probe von `contract-test.sh` ist ein Werkzeug, kein Gate.
Der erste `make gates` nach dem Entscheid fährt jede Einheit einmal (Rahmen und `stempel.sh` ändern sich); die
Messung „ohne Stempeltreffer“ der Closure-Notiz ist dieser Lauf.

**Belege des Implementers (2026-12-04, Liefer-Punkte 2 und 3; Messung auf einem Rechner, auf dem andere Läufe
gleichzeitig fuhren, die Dauern sind Größenordnungen):**

- Messung `make gates`: vorher (Stand vor der Umsetzung, alle Einheiten übernommen) 408 s, davon `contract-test` mit
  Gradle 4 min 50 s. Nachher: erster Lauf ohne Stempeltreffer (alle 44 Einheiten fuhren, weil `stempel.sh` Eingang
  jeder Einheit ist) 744 s; nach dem Rebase auf `main` mit sechs gefahrenen Einheiten 611 s; mit Stempeltreffern
  (42 von 44 übernommen, zwei Stichproben) 83 s und 76 s. `contract-test.sh` allein: unter 0,1 s.
- Mutationsprobe in einem Wegwerf-Arbeitsbaum, Reihenfolge des Plans: (1) zweiter Lauf ohne Änderung: beide
  Testkit-Einheiten `uebernommen`, `herkunft` und Bericht liegen. (2) Zeile an `blf-api` geändert: alle Einheiten der
  Hülle fuhren, auch beide Testkit-Einheiten. (3) Hash eines Stempels geändert: Einheit `gelaufen`. (4) `.bericht.xml`
  gelöscht: Einheit `gelaufen`. (5) `.bericht.json` geändert, `STICHPROBE=test-blf-testing-jdk21`: „Bericht weicht vom
  abgelegten ab“, Stempel und beide Berichtsdateien gelöscht, Exit 1. (6) `stempel/<K>` mit `ergebnis FAIL`, Bericht
  ohne Stempel, fehlende zweite Berichtsdatei, JSON-Kopf `FAIL`: je Exit 1 von `stempel.sh check`. (7) Fall des
  Testkits unter Verletzung rot (`CursorKeyContract`): Einheit `FAIL`, kein Stempel; dabei fand die Probe einen Mangel,
  den die Schritte davor nicht zeigten: `contract-test.sh` meldete Exit 2 statt 1, weil der rote Lauf auch den Stempel
  von `open-iam-testing` löschte; behoben, neuer Probefall, ohne die Korrektur rot gesehen. (8) `make
  contract-test-probe`: 29 Fälle, 0 anders. Ein roter Lauf von `open-iam-testing` (`ContractGateTest` und
  `ViolationTests` zu `sod-exception`) trat einmal in einem Wegwerf-Arbeitsbaum auf, in dem zwei `make test`
  überlappten; er trat in keinem späteren Lauf auf und ist nicht erklärt.
- `make stempel-probe` (45 Fälle, in `make gates`) hält die Berichts-Zweige von `stempel.sh`. Je Mutation von
  `stempel.sh` rot gesehen: `bericht_vorhanden` aus `plan` entfernt (4 Fälle rot), der `cmp` der Stichprobe
  abgeschaltet (7), `bericht_status` zu „immer PASS“ (3), die Kopfprüfung in `check` entfernt (2), die Prüfung der
  zweiten Berichtsdatei in `check` entfernt (2), das Ablegen der JSON nach `stempel/` entfernt (Aufbau-Abbruch Exit 2),
  `loeschen` ohne Berichtsdateien (2).
- Durchstiche (Nr. 3 a) der [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)): vom
  Implementer nicht gefahren; der Diff ändert Dateien außerhalb der Ausnahme dieser Nummer, die Läufe gehören zu den
  Belegen.
- **Beleg der Durchstiche (nach `AGENTS.md` §6):** `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` fuhr w1 einzeln nacheinander auf `main` `bb3be955` (enthält die Commits des Slice
  `a1cc45f8` bis `ad6b008c`), je Exit 0, `docker ps` vorher leer; Beleg ist der Bericht von w1. Belegter Stand ist
  `bb3be955` auf `main`, verifizierter Stand `b65efdb2`. Dateien bis dahin (`git diff --name-only bb3be955..b65efdb2`
  außerhalb von Markdown und `stempel/`): `repo.mk` (Target `stempel-probe`), `tools/repo/stempel-probe.sh` und
  Quellen von `open-iam-testing` (`ProvisioningOrderContract`, `ProvisioningOrderFixture`, `TargetChangeScenarios`,
  `TargetConfigFixture`, `TargetMappingContract` sowie Katalog, Memory-Doubles und Tests des Testkits). Keiner davon
  liegt im Weg der Durchstiche: `referenzanwendung/build.gradle.kts` hängt weder von `blf-testing` noch von
  `open-iam-testing` ab, `gradle.sh` und `stempel.sh` stehen im Stand von `bb3be955`, `make stempel-probe` ist kein
  Teil der Durchstich-Targets.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/0094-*.md`, `docs/plan/adr/README.md`, `spec/specification.md` | neu / update | Entscheid des Architect (erledigt) |
| `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` | update | Umgebungsvariable des Berichts je Test-Task |
| `tools/repo/stempel.sh`, `stempel/` | update | Bericht ablegen, lesen, in der Stichprobe vergleichen, prüfen; `stempel/` schreibt allein der Lauf (`AGENTS.md` §3.8) |
| `tools/repo/contract-test.sh`, `tools/repo/gradle.sh`, `repo.mk` | update | kein eigener Lauf; Kommando `contract` entfällt |
| `tools/repo/contract-test-probe.sh` | update | Zweige gegen `herkunft` und Berichte |
| `ContractGateTest` beider Testkits | update (nur KDoc) | Kopplung nennen |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Beschreibung und Zeile von `make contract-test` (Bindung, ohne Zahl), im selben Commit (`AGENTS.md` §4) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): sofort, sobald der Mensch ihn priorisiert (Operator-Anforderung, dringend); kein
anderer Slice, der Dateien in `tools/repo/` zu `contract-test`, Stempel oder `gradle.sh` ändert, liegt in
`in-progress/`. Der Slice geht `slice-147` voraus und läuft parallel zu allem, das diese Dateien nicht berührt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Entscheid verlangt einen Umbau von `make test` oder der
  Stempel-Einheiten insgesamt; der Slice teilt sich dann nach Liefer-Punkt.
- `in-progress` → `open` (blockiert — Carveout?): Der Operator entscheidet zu einer Lockerung nach `AGENTS.md` §3.6, die
  eine ADR vor der Umsetzung braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Messung vorher und nachher steht in der
Closure-Notiz, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Hash der Eingänge deckt eine Quelle nicht, die den Bericht ändert (etwa `blf-api` oder die Fälle der Ports), und
  ein Stempel übernimmt einen Bericht für einen roten Stand — **Ausgang:** bei Closure; die Mutationsprobe des Stempels
  nennt die Eingänge, die sie ändert.
- Die Stempel-Einheit schwächt die Zusage von `contract-test` (Verletzungstests werden nicht mehr
  gefahren) — **Ausgang:** bei Closure; die Stichprobenrotation von
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) fährt sie weiter.
- Ein Entscheid, der die Doppelnutzung mit `make test` wählt, ändert den Stempel der Test-Tasks beider Module für
  alle Läufe — **Ausgang:** bei Closure.
- Ein roter Lauf von `open-iam-testing` (`ContractGateTest`, `ViolationTests` zu `sod-exception`), einmal in einem
  Arbeitsbaum mit zwei überlappenden `make test`, in keinem späteren Lauf wieder; die Fälle sind deterministisch
  (feste Zeit), Ursache plausibel die geteilten `build/`-Verzeichnisse, nicht belegt — **Ausgang:** weiter offen,
  Träger ist die Beobachtung `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` im Register (`evidence/slice-203.md`;
  `AGENTS.md` §6 nennt die Regel).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Entscheid
  ([ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und Spezifikation), Bau,
  Review und Verifikation liefen als eigene Rollen in frischem Kontext. `make contract-test` fährt nichts mehr und liest
  den Bericht der gestempelten Test-Task-Einheiten; die Mutationsprobe (Eingang, Hash, fehlende Berichtsdatei, von Hand
  geänderter Bericht in der Stichprobe, roter Fall) und die Verifikation mit eigenen Mutationen hielten die Zusage;
  `make stempel-probe` färbte sich je Mutation von `stempel.sh` rot. Beleg der Durchstiche: §3 (w1, Exit 0 je Target).
- **Was ging anders als geplant:** Die Mutationsprobe fand, was die Schritte davor nicht zeigten: `contract-test.sh`
  meldete bei rotem Lauf Exit 2 statt 1, weil der Lauf auch den Stempel der anderen Einheit löschte; behoben, mit
  Probefall. Der Durchstich-Beleg stand erst nach der Verifikation (V-1) im Plan, der Träger des offenen roten Laufs
  nannte ein nicht vorhandenes Register-Verzeichnis (V-2); beides ist nachgezogen. Zeilen über 120 Zeichen in zwei
  Shell-Skripten bleiben (V-5, INFO, kein Gate, kein Fix).
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-203.md),
  [Verifikation](../../../reviews/2026-12-04-slice-203-verifikation.md).
- **Steering-Loop-Eintrag:** Das Gate fuhr eine Prüfeinheit bei jedem Lauf doppelt, weil „ohne Stempel“ als Ausnahme der
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) galt und niemand sie gegen den Stempel
  der [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) gehalten hatte; der Posten (`contract-test`,
  rund 4 min 50 s von rund 408 s) fiel erst auf, als `make gates` auf ein Mehrfaches der früheren Dauer stieg.
  **Geschärfte Regel:** Ein Gate, das eine Prüfeinheit ohne Stempel fährt, nennt die Zusage, die den Stempel
  ausschließt; fehlt sie, übernimmt es den Bericht der gestempelten Einheit, statt sie zu wiederholen. Neuer Sensor:
  `make stempel-probe` hält die Berichts-Zweige von `stempel.sh`; die Entscheidung trägt
  [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md). `liegt in` `harness/README.md`
  §Sensors (Zeile `make stempel-probe`) und
  [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) §Fitness Function.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` trat wieder auf
  (der ungeklärte rote Lauf bei überlappenden `make test`); der Fund steht als `evidence/slice-203.md`, vier Dateien,
  der Stand `verkörpert` bleibt, ab 3× nur vermerkt. Die Klassen der Berichte (Beleg ohne Träger im Artefakt ·
  Risikoausgang nennt Träger, der noch nicht existiert · Fitness-Tabelle nennt den haltenden Fall nicht ·
  Zeilenlänge in Shell ohne Gate) sind je Auftreten im Bericht benannt; bestehende Klassen des Registers sind dort
  zitiert, kein neuer Name wird geführt.
- **Folge-Slices:** keine. Offen beim Operator:
  [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) steht auf `Proposed` und ist
  umgesetzt, bevor sie angenommen ist; [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (Testkit
  der IAM-Ports) wartet ebenfalls auf Annahme.
- **Risiken aus §6:** (1) Hash deckt eine Quelle nicht — **entfallen**: die Änderung einer Zeile in `blf-api` ließ alle
  Einheiten der Hülle fahren, beide Testkits eingeschlossen. (2) Zusage geschwächt — **entfallen**: ein roter Fall
  färbt Einheit und Gate, die Stichprobe fährt die Einheiten weiter und vergleicht den Bericht. (3) Stempel der
  Test-Tasks ändern sich für alle Läufe — **eingetreten**, einmalig: der erste Lauf nach der Umstellung fuhr alle 44
  Einheiten. (4) Roter Lauf bei überlappenden `make test` — **weiter offen**, Träger
  `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie`.
- **Messung:** `make gates` vorher rund 330 bis 408 s, davon `contract-test` mit Gradle 4 min 44 s bis 4 min 54 s;
  nachher: erster Lauf nach der Umstellung ohne Stempeltreffer 744 s (einmalig, `stempel.sh` ist Eingang jeder
  Einheit), mit Treffern (42 von 44 übernommen, zwei Stichproben) 76 bis 83 s; `contract-test` allein unter 0,1 s.
  Größenordnungen auf einem Rechner mit Fremdlast.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer, der die Stempel von
`contract-test` nennt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
