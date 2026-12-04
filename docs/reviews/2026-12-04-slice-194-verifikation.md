# Review-Report: slice-194 — Verifikation, 2026-12-04

**Zählung:** HIGH 0, MEDIUM 4, LOW 5, INFO 3.

**Review-Art:** Verifikation (Modul 11) — Code und Artefakte gegen DoD, Plan, Spec und Lastenheft.
Kein Review des Diffs.

**Gegenstand:** `slice-194`, Stand `origin/main` = `b2988b66`. Die Commits des Slice sind `0e0df0d5`, `bc9330d8`,
`83042c1e`, `c1cc68ac`, `84ad3332`, `5ae8a47e`, `ef8c67ae`, `9b3817e1` und `b2988b66`, dazu `19fbfddb`
(Review-Report).

**Skill:** `.harness/skills/reviewer.md` · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

**Rolle und Kontext:** Verifier, andere Maschine als der Bauer (Bauer: w3, Verifier: w1). Der Bericht liegt als Text
vor und nicht als Datei, auf Weisung des Aufrufers. Dort steht auch: kein Commit, kein Push.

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Plan `slice-194` (Stand `b2988b66`), DoD §2, §3 „Benannt statt gebaut“, §3 Architect-Fragen, §6
- `docs/reviews/2026-12-04-slice-194-review.md` (0 HIGH, 9 MEDIUM, 5 LOW, 4 INFO)
- `SPEC-311`, `SPEC-312` (Abgrenzung), `SPEC-313`, `SPEC-337` Nr. 5, `SPEC-348` Nr. 5, `SPEC-412`
- Lastenheft [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte)
- `slice-199`, `slice-200`, `slice-202` (Träger-Dateien)
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4, §6
- `harness/README.md` §Sensors; `tools/repo/contract-test.sh` (Zusage)

**Eigener Lauf (Wegwerf-Worktree `../open-iam-ver194`, detached `b2988b66`, danach entfernt):**

- `bash tools/repo/gradle.sh test`, Ausgangslage: Exit 0, 3 min 9 s. 41 von 44 Einheiten kamen aus dem Stempel,
  darunter `test-open-iam-testing-jdk21` und `-jdk25`. Das belegt, dass der Hash des Arbeitsbaums zum
  eingecheckten Stempel passt. Die Szenarien liefen dabei nicht neu.
- Vier Mutationen an den vertragskonformen Doubles (`src/test/.../memory/`). Jede änderte den Hash und erzwang
  einen echten Lauf. Nach jedem Lauf stellte `git checkout` den Stand wieder her, am Ende war der Worktree
  sauber.
- Das gesamte `make gates`, Docker und die drei Durchstiche habe ich bewusst nicht gefahren. Der Auftrag schloss
  sie aus.

| Nr. | Port | Mutation | Ergebnis |
|---|---|---|---|
| M1 | Deputy | `mayEnd`: die Vorgesetzte braucht `deputy.appoint` statt `deputy.end` | rot: `ContractGateTest` „jeder Fall besteht“ schlägt fehl (Exit 1) |
| M2 | Sod | Höchstdauer 90 → 91 Tage | rot: `ContractGateTest` schlägt fehl |
| M3 | Report | `SCHEDULED` schon bei `validFrom` gleich `now` | rot: `ContractGateTest` schlägt fehl |
| M4 | Sod, `limit`-Reihenfolge | `conflicts` prüft `limit` vor der Berechtigung | `ContractGateTest` bleibt grün. Der Lauf endet rot allein an `ViolationTests` (`ZERO_ACCEPTED`, `NEGATIVE_ACCEPTED`, `ABOVE_MAX_ACCEPTED` für `sod-exception`). |

Bei M1 bis M3 weiß ich nur, dass das Gate rot wurde, nicht welches Szenario. Der Log hält die Meldung nicht. Bei M4
färbt die Mutation die Violation-Tests, weil sie die Nachsicht des Doubles gegenüber `limit` 0 entfernt. Das ist
eine Nebenwirkung. Die Reihenfolge „`limit` vor Berechtigung“ prüft kein Szenario (F-1).

---

## Findings

**F-1 · LOW** — Reihenfolge von `limit`-Prüfung und Berechtigung bei den Listen ist ungeprüft

- Quelle: Mutation M4; Plan §3 „Gegenbeispiele je Feld“ (nennt `limit`, nicht seine Reihenfolge zur Berechtigung)
- Pfad: `SodExceptionContract.kt` · `reportsConflicts`/`paging`; `MemorySodExceptions.kt` · `conflicts` (Z. 248 ff.)
- Befund: Ein Aufruf von `conflicts` mit `limit` 0 und ohne `sod.conflict.read` kommt in keinem Szenario vor. Ein
  Adapter, der `limit` vor der Berechtigung prüft, besteht alle Szenarien. Die Spezifikation legt die Reihenfolge
  `limit` gegen Berechtigung nicht ausdrücklich fest (`SPEC-314` Nr. 3 nennt „Berechtigung zuerst“ nur für die
  Bedingung). Darum ist es LOW. Als Teil-Vermerk steht es nicht, bei keiner der fünf Listen.
- Verifizierbar: ja — M4 (Rezept im Kopf)
- Klasse: Reihenfolge der Prüfungen nur teilweise belegt

**F-2 · MEDIUM** — Träger `slice-201` hat keine Datei

- Quelle: Plan §3 „Benannt statt gebaut“ und §6 („Träger `slice-201` (den legt w1 an)“); `harness/README.md`
  §Sensors („Träger `slice-201`“); `slice-200` §1; `BEO-ALL/benannt-statt-gebaut-ohne-traeger`
- Pfad: `docs/plan/planning/{open,next,in-progress,done}/` (kein `slice-201-*`); `harness/README.md` Z. 118
- Befund: In keinem Lifecycle-Verzeichnis liegt eine Datei `slice-201-*`, und auch kein Kandidat ist umbenannt
  worden. Es gibt `slice-199` (`AccessRequestPort`/`RecertificationPort`, `open/`), `slice-200` (Lücken der
  Spezifikation, `open/`) und `slice-202` (Reste der Ports von Zugriff und Rollen, nicht Governance). Ein Träger
  für die Punkte „zu den gebauten Ports“ fehlt also:
  - Zeitsteuerung (`EXPIRED`, `SPEC-315` Nr. 4, 5)
  - Wirkung des Lebenszyklus und des Wechsels der Vorgesetzten (`SPEC-412` Nr. 4 b) bis e), `SPEC-311` Nr. 4 e))
  - Entscheidung in Vertretung (`SPEC-412` Nr. 6)
  - Trennung der Ausnahme von Anfrage und Zuweisung (`SPEC-311` Nr. 5)
  - Audit und Ereignisse (`SPEC-314` Nr. 4, 5)
  - Meldung nach Ablauf einer Ausnahme (`SPEC-311` Nr. 6)
  - Codes, die `ErrorCode` nicht führt

  `slice-200` (§1 „Ausdrücklich NICHT“) verweist auf „den Folge-Slice, den die Closure von `slice-194` anlegt“.
  Die README, die vom Gate `docs-check` geprüft wird, zitiert den Träger als Kennung ohne Auflösung. Der Plan sagt
  selbst „den legt w1 an“, das ist ein Zugriff auf die Closure-Schuld. Der Befund trifft die DoD-Zeile „Die drei
  Paarungen (Anker · Folge-Slice · Register) sind getragen“ und die Zeile „Jedes Risiko aus §6 trägt einen
  Ausgang“. Die Closure ist noch nicht gelaufen. Bis `slice-201` in `open/` liegt, kann die DoD nicht erfüllt
  sein.
- Verifizierbar: ja — `ls docs/plan/planning/*/ | grep slice-201`
- Klasse: Träger ohne Datei

**F-3 · MEDIUM** — Vier Fälle verlangen eine Lesart, die `SPEC-412` Nr. 9 und `SPEC-348` Nr. 5 ausdrücklich
ausnehmen

- Quelle: `SPEC-412` Nr. 9 („Der Selbstausschluss erfasst nicht zwei Identitäten eines Menschen, die das System
  nicht als dieselbe Person erkennt“); `SPEC-348` Nr. 5 („Die Person einer Identität der Art `PERSON` ist sie
  selbst“); `slice-200` „Vorprüfung“ (Lesung des Planners: „zwei Identitäten dieser Art sind nie dieselbe
  Person“)
- Pfad: `DeputyContract.kt` · `refusesSelfAppointment` („einer anderen Identität der eigenen Person“, Z. 228 und
  236); `SodExceptionContract.kt` · „approve für eine Identität der eigenen Person“; `identityIds` (Frage 8);
  `AccessFixture.kt` · `IdentitySeed.person`
- Befund: `DEP-SC-04` und `SOD-SC-02` erwarten `SELF_APPOINTMENT_REJECTED` bzw. `FOUR_EYES_VIOLATION` für eine
  zweite Identität der Art `PERSON` derselben Person. Das ist in der Spezifikation keine Person (für `DEP-SC-04`
  ist die vertretende Identität zwingend `PERSON`, `SPEC-412` Nr. 3 b)). Ein Adapter, der die Spezifikation
  wörtlich liest, fällt durch. Der Plan hat es nach dem Review als Frage 8 geführt und in vier Teil-Vermerken
  (`DEP-SC-04`, `SOD-SC-01`, `SOD-SC-02`, Katalog) gekennzeichnet. Das Kennzeichnen ist ehrlich. Es behebt F-7 des
  Reviews aber nicht, die Fälle bleiben in der Pflichtmenge. Zwischen Plan §3 und `slice-200` steht ein
  Widerspruch: `slice-200` liest als Vorschlag das Gegenteil dessen, was die Doubles prüfen. Entweder nimmt der
  Architect die Lesart an, oder die Fälle gehen aus der Menge. Das ist ein Plan-Entscheid und kein Code-Befund.
- Verifizierbar: nein (Lesen Spezifikation gegen Fall)
- Klasse: Lesart im Orakel, gekennzeichnet, nicht behoben

**F-4 · MEDIUM** — Durchstich-Beleg liegt nicht als Artefakt vor

- Quelle: `AGENTS.md` §6 („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“; Durchsetzung:
  Review und Verifikation);
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), Kopf des
  Verifier-Typs
- Pfad: `slice-194-*.md` §7 (leer), `docs/reviews/` (kein Durchstich-Beleg)
- Befund: Der Slice ändert Kotlin-Dateien unter `iam/testing/open-iam-testing/` (nicht Markdown, außerhalb
  `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`). Damit verlangt das Repo den Beleg von `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg`. Die Zusage „Durchstiche laufen auf `b2988b66`“ kam
  allein in der Nachricht. Kein Artefakt nennt Commit, Datum oder Exit-Code. Ich habe die Targets weder gefahren
  (Auftrag: kein Docker) noch einen Beleg gesehen. `b2988b66` liegt auf `origin/main`; wenn der Beleg diesen
  Commit nennt, ist `git diff --stat` Beleg-Stand..`b2988b66` leer und die Belegform erfüllt. Nennt er einen
  früheren Stand, müssen die Dateien dazwischen genannt werden. Mit dieser Behauptung ist das noch nicht
  bestätigt. `open-iam-testing` ist keine Abhängigkeit von `referenzanwendung`, der Beleg ist also mit hoher
  Wahrscheinlichkeit trivial erfüllbar. Er fehlt aber.
- Verifizierbar: ja — Beleg des Implementers mit Commit und Exit-Codes nachreichen
- Klasse: Behauptung ohne Beleg

**F-5 · MEDIUM** — Die README sagt „Träger `slice-201`“ und zieht damit F-2 in einen geprüften Vertrag

- Quelle: `AGENTS.md` §4 („Ändert ein Lauf, was ein Target fährt, zieht er dessen Zeile … nach“); Verifier-Auftrag
  „Zeile gegen die Zusage von `slice-203`“
- Pfad: `harness/README.md` Z. 112 bis 119 (Absatz „`make contract-test` fährt nichts …“) gegen
  `tools/repo/contract-test.sh` Z. 1 bis 25
- Befund: Die Zeile selbst stimmt mit dem Skript überein. Geprüft: „fährt nichts“; Bericht „aus diesem Lauf oder
  aus dem Stempel“; `herkunft` je Modul; Exit 0, 1, 2; die Stichprobe von `make test`; das Release-Gate fährt
  seine Tests selbst. Sie nennt keine Zahl aus dem Bestand. Die Aufzählung der Nicht-Prüfungen von `DeputyPort`,
  `SodExceptionPort` und `AccessReportPort` stimmt mit den Teil-Vermerken im Code überein. Die Sensor-Zeile
  (Spalte „Vertrag“) trägt auch keine Zahl. Zwei Mängel bleiben:
  1. Der Träger `slice-201` (F-2).
  2. `docs/developer/bauen-und-testen.md` (Zeile `make contract-test`) sagt für dieselben drei Ports „Audit,
     Ereignisse und Zeitsteuerung, die Entscheidung in Vertretung, die Wirkung des Lebenszyklus … und einen
     Code …“. Die README nennt zusätzlich die Zuteilung allein an die Systemrolle, die Berichtsfelder
     `identityAttributes`, `responsible`, `lastRecertification`, `exceptions` und den Träger. Beide Aussagen
     decken sich nicht (Doku-Drift). Der Mangel ist nicht schwer, weil die README maßgeblich ist (Rang 7 gegen
     `docs/developer`, Rang 6 oder tiefer, je nach Einordnung).
- Verifizierbar: ja
- Klasse: Doku gegen Doku; Verweis ohne Ziel

**F-6 · LOW** — Plan nennt `gradle.sh contract`, das nicht mehr existiert

- Quelle: Plan §3 „Mutationsprobe“ (zweimal: „`gradle.sh contract`“); Prüf-Hinweis des Aufrufers;
  `tools/repo/gradle.sh` Z. 3 („Aufruf: gradle.sh test|version|fetch|…“, kein `contract`)
- Pfad: `slice-194-*.md` §3 „Mutationsprobe“, Satz 1
- Befund: Die Probe, wie sie der Plan nennt, lässt sich so nicht wiederholen. Der engste Lauf ist
  `bash tools/repo/gradle.sh test` (jeder Hashwechsel erzwingt einen echten Lauf der Einheit). Die Mutationsprobe
  der Nacharbeit (Nr. 7 bis 13) nennt keinen Lauf. Das ist kein Befund an der Zusage, sondern an der
  Wiederholbarkeit.
- Verifizierbar: ja — `bash tools/repo/gradle.sh contract` endet mit Exit 2 („Aufruf: …“)
- Klasse: Verweis auf nicht vorhandenes Kommando

**F-7 · LOW** — Plan führt das Lastenheft als gelesen nicht aus

- Quelle: Auftrag „Lastenheft zuerst“; Plan §3 „Gelesen wurden“; `slice-200` Ziel („das Lastenheft zuerst“)
- Pfad: `slice-194-*.md` §3 „Gelesen wurden (nicht geändert)“
- Befund: Die Liste nennt nur `SPEC-*`-Stellen.
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) und
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) stehen im Bezug,
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) (Befristete Zuweisungen, für
  `GovernanceFixture` mit Gültigkeit) fehlt im Bezug und in der Liste. Inhaltlich habe ich
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c) (90 Tage, Ende, Security Officer,
  Ablauf), [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) l) und die
  Spec-Lesarten dazu gegengelesen. Die Fälle gehen nicht über das Lastenheft hinaus. Das Lastenheft schweigt zu
  Beginn und Schritt von `version`, zur Grenze von `validFrom` und zum Code bei unbekannter Identität; die
  Spezifikation schärft das nicht, der Plan führt es als Fragen 1, 4, 5. Die Lesarten der Spezifikation sind im
  Plan als solche gekennzeichnet („Lesart der Spezifikation“ in `SPEC-311` Nr. 6 d), `SPEC-313` Nr. 1 und 2). Es
  ist ein Nachweis-Mangel: Der Plan belegt nicht, dass das Lastenheft zuerst gelesen wurde.
- Verifizierbar: nein
- Klasse: Belegform

**F-8 · LOW** — Offene Punkte mit Träger ohne Beleg im Plan

- Quelle: DoD („Jedes Risiko aus §6 trägt einen Ausgang“); `AGENTS.md` §3.7 (Zustandsfelder)
- Pfad: `slice-194-*.md` §6 und §3 („Träger `slice-199` für die beiden Ports, … `slice-200` für die Lücken der
  Spezifikation; Trigger: die Closure dieses Slice, für `slice-200` die Antwort des Architect“)
- Befund: `slice-199` und `slice-200` liegen in `open/`. §6 nennt sie als Träger „bei Closure“. Das ist ein
  offener Ausgang, kein erledigter, §7 ist erwartungsgemäß leer. Zwei Dinge noch klären: `slice-199` nennt im
  Gegenstand `AccessRequestPort` und `RecertificationPort` (bestätigt, Z. 41), `slice-200` die elf Fragen
  (bestätigt, wörtlich übernommen, mit Frage 7 an `slice-197`/`slice-183`). Der Wortlaut „(den legt w1 an)“ in
  einem Plan, der wechselnde Läufe liest, ist ein Zustand der Maschine, keine Zusage des Repos. LOW, bis F-2
  behoben ist.
- Verifizierbar: ja
- Klasse: Zustandsangabe im Plan

**F-9 · LOW** — Review-Report trägt die Zählzeile zweimal

- Quelle: `.harness/baseline/v7.0.0/templates/docs/reviews/review-report.template.md` (Kopf)
- Pfad: `docs/reviews/2026-12-04-slice-194-review.md` Z. 3 und Z. 6
- Befund: Die Zeile „**Zählung:** HIGH 0, MEDIUM 9, LOW 5, INFO 4.“ steht doppelt. Der Report trägt außerdem weder
  die Zusage der Nacharbeit noch einen Hinweis, welche Findings behoben sind. Das ist in Ordnung, weil er ein
  Protokoll ist; der Abgleich steht in diesem Bericht (Spalte „Review-Findings behoben?“ unten).
- Verifizierbar: ja
- Klasse: Form

**F-10 · INFO** — Commit-Nachrichten nennen
[LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries), das nicht im Bezug
steht

- Pfad: `b2988b66`, `9b3817e1`, `19fbfddb`, `59b22b18` (Betreff „…
  [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries): …“); Plan-Kopf
  „Bezug“
- Befund: Der Hook `commit-msg` verlangt eine `LH-*`-Kennung, sie ist da. Dass sie nicht zum Bezug des Plans
  gehört, ist schon F-18 des Reviews; unverändert, ohne Wirkung auf das Verhalten.

**F-11 · INFO** — Datei- und Wellen-Namen nennen weiterhin fünf Ports

- Pfad: `slice-194-szenarien-der-governance-ports-anfrage-vertretung-ausnahme-rezertifizierung-bericht.md`
  (Dateiname); `wave-002-ports.md`, `roadmap.md` (nach Review F-17)
- Befund: Plan-Kopf, §1 und DoD führen drei Ports. Das ist ein Befund an Welle und Roadmap, nicht an der DoD; der
  Planner führt sie bei der Closure nach. Der Dateiname ändert sich nur per `git mv` (AGENTS.md §3.3).

**F-12 · INFO** — [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ist `Proposed`

- Pfad: `docs/plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md` (Status)
- Befund: Der Plan nennt das selbst im Bezug. Die Szenarien hängen an `Proposed`; ein Statuswechsel ändert nichts
  an ihnen, aber Accepted-ADRs sind unveränderlich (AGENTS.md §3.5), und der Plan schreibt die ADR nicht um. Kein
  Befund an der DoD.

---

## Review-Findings: behoben?

| Review | Nacharbeit in `84ad3332`, `5ae8a47e`, `ef8c67ae` | Verifier |
|---|---|---|
| F-1 `end` beendet nur diese Vertretung | `fourth` entsteht vor dem letzten `end`, Mutation Nr. 7 des Plans | bestätigt im Code (Fall und Verletzung `END_ENDS_ALL_ACTIVE_OF_REPRESENTED`); nicht neu gefahren |
| F-2 Vorgesetzte mit `LEFT` bei `end` | `endsNotByAFormerManager` aufgerufen, Plan §3 `DEP-SC-07` | bestätigt (Aufruf im Szenario); nicht neu gefahren |
| F-3 `packageId` im Stand der Ausnahmen | Ausnahme in zweitem Paket mit gleicher Regelkennung, Verletzung `EXCEPTIONS_IGNORE_PACKAGE` | bestätigt im Plan und im Code |
| F-4 Ordnung nach `assignmentId` | vier weitere Zugriffe, Probe 13 nennt die Zufallsgrenze | bestätigt im Plan (ehrlicher Zusatz) |
| F-5 `limit` der fünf Listen | `checksTheLimit` in allen fünf Listen (`DeputyContract` Z. 481, `SodExceptionContract` Z. 328, `AccessReportContract` Z. 329, 334, 343) | bestätigt im Code; ich habe die fünf Aufrufstellen gelesen |
| F-6 `list` einer unbekannten Identität | Orakel akzeptiert Abweisung oder leere Seite | bestätigt (Code Z. 404 ff.) |
| F-7 Lesart zwei `PERSON`-Identitäten | gekennzeichnet (Frage 8, vier Teil-Vermerke), nicht behoben | siehe F-3 oben |
| F-8 Berechtigung vor Bedingung | Fall ohne Berechtigung und Identität, `CONDITION_BEFORE_PERMISSION` nach der Existenz | bestätigt im Plan und im Katalog |
| F-9 Träger fehlt | `slice-199`, `slice-200` liegen; `slice-201` nicht | siehe F-2 oben |
| F-10 bis F-14 (LOW) | Zeilenlänge: keine Zeile über 120 im Diff (geprüft mit `awk` über alle ergänzten Kotlin-Zeilen); Kommentare: nicht einzeln neu gelesen | Zeilenlänge bestätigt, Rest nicht geprüft |
| F-13 Wiederholung ohne Berechtigung | `DEP-SC-09` und `SOD-SC-04` um den Fall ergänzt (Plan §3, Verletzung `REPLAY_SKIPS_PERMISSION`) | bestätigt |

## DoD je Zeile

| DoD-Zeile | Befund |
|---|---|
| Vertretung: `DeputyPort` mit Fixture-Kennung, `portId`, grün/rot, Teil-Vermerke | im Code vorhanden: `DEP-SC-01` bis `-09`, `portId` `deputy`, Teil-Vermerke je Szenario; Ausgangslauf grün; M1 rot. Lesart-Vorbehalt: F-3 |
| Ausnahme: `SodExceptionPort` ebenso | im Code vorhanden: `SOD-SC-01` bis `-05`, `portId` `sod-exception`; M2 und M4 siehe oben |
| Bericht: `AccessReportPort` ebenso | im Code vorhanden: `RPT-SC-01` bis `-08`, `portId` `access-report`; M3 rot; Ordnung von `kind` als Teil-Vermerk benannt |
| `make gates` grün | von w3 gemeldet (85 s); von mir nicht gefahren, wie im Auftrag. Der Ausgangslauf von `gradle.sh test` war grün |
| Review durchgeführt, Report liegt unter `docs/reviews/` | erfüllt, `docs/reviews/2026-12-04-slice-194-review.md`; Rollenwechsel Reviewer ≠ Bauer |
| Doku-Update | README-Zeile und `bauen-und-testen.md` geändert, aber F-5 |
| Closure-Notiz, Beobachtungs-Register, Risiko-Ausgänge, drei Paarungen | offen bis zur Closure, wie vorgesehen. §7 trägt „offen bis zur Closure“; die Paarung „Folge-Slice“ ist wegen F-2 heute nicht erfüllbar |
| Häkchen | alle offen, wie gefordert (kein `[x]` im Plan) |

## „Benannt statt gebaut“ und „Ausdrücklich NICHT“ gegen die DoD

- `AccessRequestPort` und `RecertificationPort` sind weder in der DoD noch im Code zugesagt. Plan §1 und §3 führen
  sie ausdrücklich unter „Ausdrücklich NICHT“ und „Benannt statt gebaut“. Kein Szenario trägt eine Kennung
  `REQ-SC`/`REC-SC`. `slice-199` trägt sie als Gegenstand. **Kein Befund** an der DoD.
- Die Zeile „Ausdrücklich NICHT: die zwölf Architect-Fragen aus `slice-178` §3“ steht neben „offen“ in §6; Träger
  `slice-197`. `slice-197` liegt in `in-progress/`. Das stimmt mit §6 überein.
- Die elf Fragen aus §3 stehen ehrlich offen. `slice-200` führt sie wörtlich (Fragen 1 bis 6 und 8 bis 11; Frage 7
  beim Träger `slice-197`/`slice-183`) und trennt „als gelesen vorgeschlagen“ von „Lücken“. Die Antwort wird nicht
  vorweggenommen. Der Plan wählt in keiner Frage eine Antwort.
- Teil-Vermerke gegen den Code: Die `partial(...)`-Texte nennen jeweils, was nicht geprüft wird. Gegengelesen habe
  ich `DEP-SC-01` bis `-08`, `SOD-SC-01` bis `-05` und `RPT-SC-01` bis `-08`. Sie decken, was Plan §3 in der
  Teil-Vermerk-Spalte nennt.
- Die Zeile von `slice-203` („keine Zahl, Aussage stimmt mit `contract-test.sh`“) ist erfüllt (F-5).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| AGENTS.md §3.2 Suppression (`@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`) in den Kotlin-Dateien des Diffs | geprüft, ohne Befund |
| AGENTS.md §3.6 Gates gelockert (Schwellen, Allowlist) | geprüft: keine Änderung an `tools/repo/solid/ausnahmen.txt`, `.a-check.yml`, Schwellen im Slice-Diff; ohne Befund |
| AGENTS.md §3.8 Stempel von Hand | geprüft: Stempel stammen aus dem Lauf, Hash im Ausgangslauf übernommen (`uebernommen PASS`); ohne Befund |
| AGENTS.md §3.5 ADR überschrieben | geprüft: keine ADR im Slice-Diff geändert; ohne Befund |
| AGENTS.md §3.4 Sicht meilensteinfrei | geprüft: `spec/architecture.md` nicht im Diff; ohne Befund |
| `spec/` im Slice-Diff | geprüft: nur durch `slice-196`/`slice-197` (nicht Gegenstand), nicht durch `slice-194`; ohne Befund |
| Zeilenlänge der ergänzten Kotlin-Zeilen (≤ 120) | geprüft, ohne Befund |
| Slice greift nicht über §3 hinaus | geprüft mit Auffälligkeit: `84ad3332` ändert `RoleAssignmentContract.kt` (3 Zeilen gelöscht, `days` nach `IamCases.kt` gehoben, zugehörig zu F-15 des Reviews). Die Datei steht nicht in der §3-Tabelle (dort: „`src/main` neu“). Folge: Änderung einer Datei von `slice-178`, vertretbar als Aufräumen kopierter Hilfen, aber ungenannt. Kein Befund, nur Notiz |
| `git mv` und Inhalt in einem Commit | geprüft, ohne Befund (Moves reine `slice-mv`-Commits) |
| Commit-Kennungen (Anforderung und ADR, keine Struktur-ID) | geprüft, ohne Befund (F-10 betrifft nur den Bezug) |
| Mutation M1 bis M3 an den vertragskonformen Doubles | alle drei rot, keine überlebt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 (F-2, F-3, F-4, F-5) |
| LOW | 5 (F-1, F-6, F-7, F-8, F-9) |
| INFO | 3 (F-10, F-11, F-12) |

**Finding-Klassen dieses Laufs:** Träger ohne Datei · Behauptung ohne Beleg (Durchstich) · Lesart im Orakel,
gekennzeichnet, nicht behoben · Doku gegen Doku · Reihenfolge der Prüfungen nur teilweise belegt · Verweis auf nicht
vorhandenes Kommando

## Verdikt

**Die DoD ist heute nicht erfüllbar. Der Code ist bis auf offene Plan-Entscheide in Ordnung.**

- **Vor der Closure zu beheben, durch den Planner:** F-2/F-5 (kein `slice-201` in `open/`; sonst löst die
  README-Zeile ins Leere auf und die DoD-Paarung „Folge-Slice“ ist leer). Dazu F-3 (Entscheid des Architects oder
  des Planners zu Frage 8: Lesart annehmen oder die vier Fälle aus der Pflichtmenge nehmen). Zur README gehört, den
  Träger zu ändern oder `slice-201` anzulegen.
- **Vor der Closure nachzureichen, durch den Implementer:** F-4. Der Durchstich-Beleg mit Commit und Exit-Codes
  aller drei Targets. Er darf nur einen Commit nennen, der auf dem Hauptzweig liegt; Ist es nicht `b2988b66`,
  nennt er die Dateien dazwischen.
- **Kein HIGH.** Keine Schranke des Produkts, kein ADR-Verstoß, keine Suppression, kein Spec-Bruch im Diff von
  `slice-194`.
- **Das Gate-Verhalten ist plausibel belegt.** Der Stempel passt zum Stand (`uebernommen PASS`); drei von vier
  Mutationen färben das vertragskonforme Double, die vierte (F-1) ist eine Lücke ohne Spezifikationsgrundlage.
- **Die Häkchen der DoD bleiben bis zur Closure offen.**

**Merge-blockierend:** ja — F-2, F-3, F-4 und F-5 (MEDIUM) blockieren die Closure, nicht den Code auf `main`.

**Übergabe:** F-2, F-3, F-5, F-8 und F-11 an den Planner; F-4, F-6, F-7 und F-9 an den Implementer; F-1 optional
als Fall in `slice-200`.

**Aufräumen:** Der Wegwerf-Worktree `../open-iam-ver194` ist entfernt (`git worktree list` zeigt ihn nicht mehr).
Commit, Push und Dateien im Repo gab es nicht.

## Nachtrag

- **F-2 erledigt.** `slice-201` liegt seit `ec3806a1` in `open/` (Szenarien zu Zeitsteuerung, Lebenszyklus, Audit
  und Ereignissen der Governance-Ports). Der Träger der README-Zeile löst damit auf; die DoD-Paarung „Folge-Slice“
  ist erfüllbar. F-5 Mangel 1 entfällt damit, Mangel 2 (Doku-Drift) bleibt.
- **Entscheid zu F-3.** Die vier Fälle „zweite `PERSON`-Identität derselben Person“ (`DEP-SC-04`, `SOD-SC-01`,
  `SOD-SC-02` und der Katalog-Eintrag) gehen aus der Pflichtmenge, bis `slice-200` (Frage 8) entschieden hat. Die
  Pläne von `slice-194`, `slice-200` und `slice-201` ändert dieser Nachtrag nicht; die Umsetzung gehört dem Bauer
  (w3) und dem Träger der Frage (w1).
- **Ablage.** Der Bericht lag zunächst nur als Text vor, wie im Kopf unter „Rolle und Kontext“ gesagt; dieser
  Nachtrag ist die Ablage als Datei.
