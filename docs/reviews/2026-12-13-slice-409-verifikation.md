# Verifikation: slice-409 — 2026-12-13

**Gegenstand:** slice-409, Zweig `slice-409`, Stand `44885b617` auf der Basis `f667c39ad`. Der Stand enthält die
Nacharbeit zum Review und dessen Nachschau. `main` ist nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 (samt „Ausdrücklich NICHT“), §3 (Entscheidung je Punkt E1 bis E19 und L1 bis L8, Matrix
T1 bis T17, Mutationen, „Benannt statt gebaut“), §5 und §6 des Plans; die DoD von slice-280 und slice-317;
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a), Nr. 4,
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md);
`SPEC-123` (Aufbewahrung, Manipulationserkennung), `SPEC-193`, `SPEC-222` Nr. 2 bis 5, `SPEC-236` Nr. 3 bis 5 und 7,
`SPEC-539`, `SPEC-542` Anm. 10 Nr. 6 und Nr. 7;
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); das Review von slice-409 samt
Nachschau (F-1 bis F-5, I-1 bis I-3, N-1).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `systemd-run --user --scope -p MemoryMax=…` und `timeout`, höchstens einer zur selben Zeit.

- **`make test`** im Arbeitsbaum des Zweigs (8G): Exit 0. 46 von 48 stempelbaren Einheiten übernommen, Stichprobe
  `test-blf-model-tests-jdk21` und `fixtures-coverage-check`, beide `PASS`. Die drei Testklassen des Slice liefen dabei
  nicht, weil ihr Stempel übernommen wurde.
- **`make test` mit `STICHPROBE=test-blf-testing-jdk21,test-blf-testing-jdk25`** (8G): Exit 0. Beide Einheiten liefen
  als Stichprobe mit `PASS`, unter demselben Hash wie der eingecheckte Stempel. Die JUnit-Berichte nennen je JDK
  `AuditPruefoperationTest` mit 20, `PseudonymSiegelTest` mit 15 und `PseudonymSchluesselstandTest` mit 8 Fällen, ohne
  Fehler und ohne Auslassung. Die Zahl stimmt mit den Testmethoden im Quelltext überein. Der Lauf schrieb
  `stempel/test-blf-testing-jdk21.abdeckung` mit einem abweichenden Bit neu (V-4). Die Datei habe ich auf den
  committeten Stand zurückgesetzt.
- **`make stempel-check`** ohne Docker (4G): Exit 0 mit „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit wird mit fehlendem oder ungültigem Stempel genannt
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a), `SPEC-542` Anm. 10 Nr. 6 a)).
- **`make coverage-check`** (4G): Exit 0, 22 Module, keines unter der Untergrenze. `blf-security` hat 97,3 % Zeilen
  (990/1017) bei der Untergrenze 95, und `blf-testing` hat 94,9 % mit der Ausnahme `testkit`.
- **Mutationen** in einem Wegwerf-Arbeitsbaum von `44885b617` (8G, danach entfernt), je ein Lauf von
  `:blf-testing:test` mit der Testklasse. Der Grundlauf beider Klassen ohne Änderung war grün. Ausgewählt habe ich
  vier Mutationen, die das Review nicht gefahren hat:

  | Mutation | Änderung | Ergebnis |
  |---|---|---|
  | M-E2b | `checkOverdue`: `minOf` zu `maxOf` | rot: T2 und „Abstand gleich dem Intervall … aktiv und gelöscht“, wie im Plan |
  | M-E6b | `nextSequence`: Glied `sequence > 0` entfernt | rot: T8 („doppelte keyId, Ausweis mit from nach to und sequence bis 0 …“) |
  | M-E10 | `providerActive`: zweiter Aufruf von `activeKeyId` entfernt | rot: T13 |
  | M-E19 | `acquire`: allein die `keyId` der Zeile verglichen | rot: T15 |

- **`make docs-check-host`** auf dem Stand mit diesem Bericht: Exit 0.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `.harness/state/gates-passed.head` nennt `e50d48809`. Damit ist `make gates` an dem Stand grün durchgelaufen, auf den
  allein die Nachschau des Reviews (`44885b617`, eine Datei unter `docs/reviews/`) folgt. Diese Datei deckt mein Lauf
  von `make docs-check-host` ab.
- Die Commits `4fa9530ef`, `379208267` und `e50d48809` nennen `make integration-test` mit `PASS`. Gültig sind die
  Stempel nach `make stempel-check` (oben).
- Die Mutationstabelle in §3 und die drei Mutationen im Review (M-E5b, M-E4b, M-E13) sowie M-F3 in der Nachschau, alle
  rot.

Nicht gefahren habe ich `make gates`, `make integration-test` und die E2E-Targets. Der Diff ändert keinen Auslöser
nach `SPEC-542` Anm. 10 Nr. 7, siehe V-2.

## DoD

- **Spezifikation:** erfüllt, mit V-1.
  - Jeder Punkt E1 bis E19 und L1 bis L8 hat eine Zeile in „Entscheidung je Punkt“ und einen Satz an der genannten
    Stelle: `SPEC-193` samt Fehlercode, `SPEC-222` Nr. 2 c), Nr. 4 b) (1) und (2), e), f), h), Nr. 5 und `SPEC-236`
    Nr. 4 b), c), d), Nr. 5, Nr. 7 a), b), d). Den Satz habe ich gegen den Hauptcode gelesen. Die vier Mutationen oben
    bestätigen das an E2, E6, E10 und E19.
  - Offen mit Träger sind zwei Teile. Bei E14 bleibt offen, was der Abgleich beim **ersten** Erfassen festhält
    (slice-280). Bei E18 und L8 ist es die Grenze auf eine Wiederholung samt `PSEUDONYMIZATION_UNAVAILABLE` danach
    (slice-317). Was `SPEC-236` Nr. 4 c) und Nr. 7 d) dem Abgleich zuweisen, steht ebenso in der DoD von slice-280:
    Ereignis, Sicht, `REKEY_VAULT` und erster Datensatz anderen Zwecks, je mit Fall. Die Übergabe nach Nr. 7 b) steht
    in der DoD von slice-317, mit Fall.
  - Die Zeile der Historie vom 2026-12-13 nennt keine ADR, keinen Slice, keine Welle und keinen Commit. Sie nennt
    allein `SPEC-*`, einen Fehlercode und Inhalte.
  - Kein Satz widerspricht dem Lastenheft, und das Lastenheft ist unverändert. Einer schreibt einem anderen Träger mehr
    zu, als dieser trägt (V-1).
- **Fälle:** erfüllt.
  - T1 bis T17 liegen als neue Fälle in `AuditPruefoperationTest`, `PseudonymSiegelTest` und
    `PseudonymSchluesselstandTest` vor, über den gebundenen Doubles. Die drei Sichten `PruefSchluesselSicht.doubled`,
    `ZweckSicht` und `AktivierungsSicht` reichen jeden Aufruf weiter und spielen allein ihren Fehler ein.
  - Die vorhandenen Fälle zu L1 bis L6 und L8 sowie zu E9 nennen im KDoc den Satz. Das Wort „Lesart“ kommt in den
    Testquellen nicht mehr vor. Allein beim Fall zu L4 ändert sich die Zusicherung: Sie verlangt jetzt `CHAIN_BROKEN`
    an der `auditId`, wie der Code es liefert (M-L4).
  - Die Matrix steht in §3 im Commit `9db90d72c`, vor den Fällen in `531da4dd1`. Die Mutationstabelle führt je
    tragender Bedingung eine rote Mutation. M-E6b nennt den Grund, warum die Mutation ohne die Zelle mit beschädigtem
    0 grün bliebe.
- **Reiner Spec- und Test-Slice:** erfüllt. Der Diff `f667c39ad..44885b617` ändert außerhalb von `docs/` allein
  `spec/specification.md`, `blf/testing/blf-testing/src/test/` und `stempel/`. Hauptcode ist nicht geändert.
- **`make test`, `make gates`, `make stempel-check`:** erfüllt. `make test`, `make stempel-check` und
  `make coverage-check` habe ich selbst gefahren. Für `make gates` gilt `gates-passed.head`, wie oben beschrieben.
- **Review, Verifikation, Closure-Notiz, Register:** Review und Verifikation liegen vor. Closure-Notiz mit
  Lerneintrag, Fortschreibung des Beobachtungs-Registers und der Ausgang des Risikos aus §6 (V-3) stehen aus und
  gehören zur Closure.
- **DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und die Grenzen von slice-344:** ohne Befund. Keine Zeile
  der DoD verlangt Hauptcode, den Abgleich, die Grenze der Wiederholung, den Weg der `MAC`-Schlüssel oder einen
  E2E-Lauf. Der Satz in `SPEC-236` Nr. 5 gilt nach F-5 allein für den `VAULT`-Schlüssel. Die Fälle aus slice-344
  ändern allein ihr KDoc, mit L4 als der im Plan genannten Ausnahme.

## Entscheidungs-Konformität

- **[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:** Nach der Regel
  ergibt sich bei `blf-security` mit 97,3 % die Untergrenze 95. Das ist die geltende, also bleibt sie. `blf-testing`
  hat die Ausnahme `testkit`, dafür gilt keine Untergrenze. Ein Anheben ist nicht nötig. `SPEC-539` und
  `tools/repo/coverage/untergrenzen.txt` führen dieselbe Zeile. Andere Module mit Hinweis (etwa `blf-engine`,
  `blf-process`) berührt der Slice nicht.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a), Nr. 4:** Alle neuen Fälle sind Unit ohne
  Testumgebung. Die Stempel der Integrationseinheiten sind gültig (Nr. 4 a)). Einen Auslöser nach Nr. 4 b) gibt es
  nicht (V-2).
- **[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md):**
  Die Fälle laufen allein über `MemoryAuditKeys`, `MemoryPseudonymKeys`, `MemoryRecordStore` und
  `MemoryAuditChainStore`. Ein eigenes Port-Double gibt es nicht. §3 führt die eine Testnaht in T6 mit ihrer Folge.
- **Hard Rules:** kein `@Suppress`, keine Wanduhr in den neuen Fällen, kein Move. Jede Betreffzeile nennt
  `slice-409`, und keine Commit-Nachricht nennt `SPEC-` oder `ARC-`.

## Plan gegen Code

Jede Zeile der Tabelle in §3 hat ihre Änderung im Diff. Jede Zelle der Matrix hat ihren Fall mit genauer Erwartung
(`assertEquals` auf Befundmenge bzw. Code und Stelle). T4 trägt die Zelle aus F-2, T5 die genaue Befundmenge aus F-3.
Der Plan-Kopf nennt die Welle
[wave-011-testabdeckung](../plan/planning/done/wave-011-testabdeckung.md), und wave-011 führt
slice-409. Abweichungen vom Plan habe ich nicht gefunden, abgesehen von §5 (V-2).

## Befunde

### V-1 — LOW: `SPEC-222` Nr. 4 b) (1) schreibt dem Aufbewahrungsverfahren mehr zu, als `SPEC-123` c) trägt (N-1)

**Klasse:** „Präzisierung quantifiziert weiter als ihr Träger“, nach F-1 und N-1 jetzt zum dritten Mal in diesem
Slice. N-1 bestätige ich. Der Satz „Das Aufbewahrungsverfahren entfernt nur den Kopf eines Prüfpunkts, … der nicht der
jüngste lesbare ist“ macht eine Aussage über das Aufbewahrungsverfahren. `SPEC-123` Aufbewahrung b), c) und
Manipulationserkennung c) tragen sie nur für den jüngsten Prüfpunkt überhaupt. Ob er lesbar bleibt, entscheidet erst
eine spätere Beschädigung. Die Regel der Kopfprüfung stimmt mit dem Code und mit T4 überein. Falsch ist allein der
Satzgegenstand. Die Schutzwirkung bleibt, weil der beschädigte Prüfpunkt schon `MANIPULATION` ist.

Die DoD verlangt „keine neue Zusage“, und eine Aussage über einen fremden Träger ist eine solche. Weil die Klasse
wiederkehrt, habe ich jeden neuen Satz gelesen, der einem anderen Träger etwas zuweist. Das Ergebnis:

| Satz | Träger | Ergebnis |
|---|---|---|
| `SPEC-222` Nr. 4 b) (1) | Aufbewahrungsverfahren | V-1 |
| `SPEC-222` Nr. 4 f), „nach dem kein Prüfpunkt im Intervall mehr entsteht“ | Nr. 3, `SPEC-301` Nr. 2 c), Nr. 5 c) | getragen: Nr. 3 sagt es für `DELETED` wörtlich, `since` ist `now` im letzten Schritt |
| `SPEC-236` Nr. 4 c), „hält der Abgleich selbst“ | Abgleich | übergeben, DoD von slice-280 |
| `SPEC-236` Nr. 7 b), „der Anwendungsfall der Mutation wiederholt sie genau einmal“ | Anwendungsfall | übergeben, DoD von slice-317 |
| `SPEC-236` Nr. 7 d), „hält der Abgleich selbst“, „schreibt der Abgleich unter derselben … Sperre fort“ | Abgleich, Bestand | übergeben bzw. vom Bestand gehalten (T17, M-E13) |
| `SPEC-193`, „die Prüfoperation prüft den Wert, mit dem sie eingerichtet wird“ | Prüfoperation | getragen (T1, M-E1a/b) |

Weitere Treffer gibt es nicht. **Verlangt:** An der Closure fasst die Spezifikation den Satz als Regel der
Kopfprüfung, nicht als Aussage über das Aufbewahrungsverfahren. Etwa: „Die Kopfprüfung nimmt allein den Kopf eines
Prüfpunkts aus, dem …, und der nicht der jüngste lesbare ist; fehlt der Kopf eines anderen, ist das
`CHECKPOINT_HEAD_MISMATCH`.“ Die Historie bekommt dazu eine Zeile ohne ADR und Slice. Fall und Code bleiben. Falls
die Closure das nicht übernimmt, geht der Punkt als Slice nach `open/` und wird in §7 genannt. Das blockiert den
Merge nicht.

### V-2 — LOW: §5 nennt Durchstiche, der Diff hat keinen Auslöser

§5 verlangt „`make gates` und die Durchstiche sind grün“. Der Diff berührt nichts unter `referenzanwendung/` und
keines der Skripte nach `SPEC-542` Anm. 10 Nr. 7. Nach Nr. 6 b) gilt: „Ein Diff ohne Auslöser fährt keines.“ §1 sagt
dasselbe für den Lauf. Die Closure fährt deshalb keine E2E-Targets und streicht in §5 die Durchstiche, oder sie
verweist dort auf Nr. 6 b).

### V-3 — INFO: Ausgang des Risikos in §6 (I-2)

§6 nennt als Risiko, dass E2 `SPEC-301` Nr. 5 berührt. Die Belege des Reviews (I-2) und die Lesung von `SPEC-222`
Nr. 3 in V-1 tragen den Satz in Nr. 4 f) ohne Änderung am Löschlauf, und M-E2a/b sind rot. Die Closure hält den
Ausgang fest. Nach diesem Stand ist das „entfallen“.

### V-4 — INFO: Abdeckungsstempel von `blf-testing` nicht byte-stabil

Die Stichprobe von `test-blf-testing-jdk21` endete mit `PASS` unter dem eingecheckten Hash. Die Messdatei
`stempel/test-blf-testing-jdk21.abdeckung` weicht trotzdem in genau einem Sondenbit von
`memory/MemoryProcessEngine` ab. Das ist eine Klasse des Testkits, die der Diff nicht berührt. Die Abdeckung hängt
dort also vom Lauf ab. Ein Befund am Slice ist das nicht. Weil `make coverage-check` die Messdatei liest, ist es ein
Kandidat für das Beobachtungs-Register.

## Verdikt

**Die DoD ist bis zur Closure erfüllt. Kein Befund blockiert den Merge.**

- Erfüllt sind Spezifikation, Fälle, die Begrenzung auf Spec und Tests sowie `make test`, `make gates` und
  `make stempel-check`. Jeder Punkt E und L ist durch einen Satz mit Fall entschieden oder mit Träger in der DoD von
  slice-280 bzw. slice-317 offen.
- Vier eigene Mutationen werden rot wie im Plan. Die Untergrenzen bleiben, und `SPEC-539` und Konfiguration sind
  gleich.

Offen für die Closure sind:

- V-1: den Satz in `SPEC-222` Nr. 4 b) (1) als Regel der Kopfprüfung fassen, mit Zeile in der Historie, oder ihn als
  Slice nach `open/` geben;
- V-2: §5 berichtigen, keine E2E-Läufe;
- V-3: Ausgang des Risikos aus §6;
- die Pflichten der Closure aus der DoD: Notiz mit Lerneintrag (die Klasse aus V-1 gehört hinein) und Register (V-4
  als Kandidat).
