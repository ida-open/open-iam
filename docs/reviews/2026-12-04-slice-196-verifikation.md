# Review-Report: slice-196 — Verifikation (Modul 11) — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 2, LOW 1, INFO 2.

**Review-Art:** Verifikation. Geprüft wird gegen DoD, Spec und Plan, nicht gegen den Diff. Der Reviewer-Bericht liegt
separat vor ([`2026-12-04-slice-196-review.md`](2026-12-04-slice-196-review.md)).

**Gegenstand:** `slice-196`, Plan
`docs/plan/planning/in-progress/slice-196-errorcodes-der-mandantenmehrdeutigkeit-und-der-gleichheitsauswahl-in-blf-api.md`.
Code-Commit `2c2b6a1b`, Nacharbeit `24f22f2c`, Stempel `6dd743ea`.

**Stand:** Wegwerf-Worktree `../open-iam-ver196` auf `origin/main`, nach `git pull` HEAD `59b22b18`. Das ist neuer als
die von w3 gemeldeten `6dd743ea`; der Slice-Stand ist Vorfahr. Der Worktree ist entfernt, der Hauptbaum unverändert.

**Nachtrag zum Stand:** Die Träger zu V-2 stehen inzwischen auf `main`: die Roadmap-Halbsätze in `51cdee08` und die
Lücken 8 und 9 von `slice-198` in `6c04a4b9`. Der Verifier lag auf `59b22b18`; V-2 beschreibt diesen Stand.

**Skill:** Verifier (Modul 11) <!-- d-check:ignore (Rollen-Skill, kein Repo-Pfad) -->
**Rolle/Maschine:** Verifier, andere Maschine als der Bauer (Bauer: w3). **Modell:** claude-sonnet-5-5 ·
**Datum:** 2026-12-04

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

- DoD §2 und Plan §1, §3, §6 und §8.
- Spec: `SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3, `SPEC-300` Nr. 2 a) und Nr. 3, die Fehlertabelle (Status 400/422)
  und `SPEC-532`.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) (Proposed)
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4, §6
- Review `2026-12-04-slice-196-review` (Review-Bericht dieses Slice)
- Roadmap-Drift-Log und die Welle-Zeilen.

**Eigene Läufe:** Alle in der Wegwerf-Kopie, mit `bash tools/repo/gradle.sh contract`, einzeln, ohne Docker und ohne
`make gates`.

- Ohne Mutation: BUILD SUCCESSFUL (5m44).
- Vier Mutationen: je BUILD FAILED, genau eine Verletzung rot (Tabelle unten).
- `ErrorCodeTest` (blf-api) lief **nicht**. `contract` fährt nur `:blf-testing` und `:open-iam-testing`. Belegt ist er
  allein durch den Stempel im Diff und das Lesen.
- `make stempel-check`, `make gates` und `make docs-check` lief ich nicht (Vorgabe); die Gates-Aussage ist die von w3.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v<X.Y.Z>` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill
— Tag einsetzen, denn diese Zeile wandert in den eingefrorenen Report.

<!-- Kein Fließtext, kein Lösungsvorschlag im Befund — je ein Finding pro
     Zeile, 1-2 Sätze. Absichtlich (noch) nicht gate-geprüft: d-check
     `structure` (`table.column[].cell-max-chars`) könnte die Spalten
     `Befund`/`Klasse` zellenlängen-prüfen, sobald genug reale Reports
     zeigen, welche Grenze die gelebte Praxis trägt — verfrüht gesetzt,
     bricht sie am ersten gründlichen Befund. -->

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| **V-1** | MEDIUM | **DoD-Zeile 2 sagt zu, was §3 „Benannt statt gebaut" ausschließt.** Die Zeile nimmt nur „ein Code, den die Eingabe des Ports nicht auslösen kann" vom Fall aus. §3 führt `PSEUDONYM_QUERY_UNSUPPORTED` ausdrücklich als vom Port auslösbar (`addressUse` `VALUE`/`OTHER`, `SPEC-238` Nr. 3 a)) und gibt ihm trotzdem keinen Fall. §1 und §6 sagen es noch anders (§6 nennt ihn als „nicht auslösbar"). Das ist ein Befund an der DoD, nicht am Code: wörtlich genommen ist die Zeile für den dritten Code nicht erfüllt. Das Review (F-1) hat das gemeldet. Seit dem Review-Commit `2dafd9ba` ist die DoD-Zeile unverändert (`git diff 2c2b6a1b..HEAD` auf den Plan zeigt nur die Probe-Tabelle und die Trägervermerke zu G-196). | DoD gegen „Benannt statt gebaut" und „Ausdrücklich NICHT" (Vorgabe der Rolle); Review F-1 | Plan §2 Zeile 2; §3 „Benannt statt gebaut"; §1 Ziel; §6 Risiko 1 | ja (Lesen, `git diff`) | DoD-Zeile hinter dem Entscheid zu „Benannt statt gebaut" |
| **V-2** | MEDIUM | **Träger der Reste und der Lücken G-196-1/-2 ohne verankerte Adresse.** (a) `PSEUDONYM_QUERY_UNSUPPORTED`: „`wave-004-kern`, der Slice, der die Pseudonymabfrage umsetzt". Die Roadmap-Zeile von `wave-004-kern` nennt keine Pseudonymabfrage, keine Fixture mit pseudonymisiertem Attribut und kein `pseudonym.query`. Ein Slice in `open/` dafür gibt es nicht. (b) `TENANT_CONTEXT_AMBIGUOUS` bei Mehrfach-Claim: „der Slice, der `blf-security-oidc` baut". Das Drift-Log trägt `blf-security-oidc` nur für `SEC-111`. (c) G-196-1 und G-196-2 tragen jetzt „Architect-Frage, Träger offen, Trigger: seine Antwort". Sie stehen als `G-196` nur im eigenen Plan und im Review, in keinem Folge-Slice (`slice-198` und `slice-173` führen G-171 und G-6/G-7/G-9/G-10, nicht G-196). Der Trigger „seine Antwort" nennt keinen Auslöser, den jemand beobachten kann. Das ist genau die Klasse, die das Drift-Log mehrfach als „Träger standen allein im Plan" nachzieht (`slice-142`, `-143`, `-170`, `-171`, `-177`, `-178`). Die Antwort auf die Frage zu G-196-1/-2: ehrlich offen, ja; benennbarer Träger, nein. Die Nacharbeit hat nur die Wörter ergänzt, keine Adresse. | Review F-2; Drift-Log der Roadmap; Beobachtung `BEO-ALL/benannt-statt-gebaut-ohne-traeger` und `BEO-ALL/spec-luecke-ohne-traeger` (Plan §8) | Plan §3 „Benannt statt gebaut", „Spec-Lücken"; `roadmap.md` Zeile `wave-004-kern`, Drift-Log | ja (`grep G-196`, `grep -i pseudonymabfrage`) | Benannter Rest ohne verankerten Träger |
| V-3 | LOW | **Stempel und Wortlaut der Probe.** Der Plan schreibt „Rot wurden genau die Verletzungen der Spalte Rot, jede andere blieb grün". Die vier Läufe unten bestätigen das für M1 bis M4, jeweils genau eine Verletzung rot. Die übrigen neun Zeilen der Tabelle habe ich nicht wiederholt. Die Nacharbeit schließt Review F-3 (Probe auf alle 13 Verletzungen) nach Stichprobe, nicht vollständig. | Review F-3 | Plan §3 Mutationsprobe | teilweise | Probe-Aussage durch Stichprobe bestätigt |
| V-4 | INFO | **Durchstich-Belege ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)): von mir nicht gefahren, Beleg nur als Meldung.** Der Slice ändert Kotlin außerhalb der Ausnahmeverzeichnisse (`blf-api/Errors.kt`, `blf-testing`), also braucht er den Beleg der drei Targets. w3 meldet Exit 0 auf `2c2b6a1b`. Das ist Vorfahr von HEAD und liegt auf `main`, also in der Belegform nach §6. Seit `2c2b6a1b` änderten sich nicht-Markdown-Dateien allein in `blf/testing/blf-testing/src/test/.../MemoryRuntime.kt` und `iam/testing/open-iam-testing/**`. Kein Build-File von `referenzanwendung` verweist auf `blf-testing` oder `open-iam-testing`; die Durchstiche (`gradle.sh durchstich\|keycloak\|ganzer-weg`) laufen nur über `referenzanwendung`. `git diff --name-only` weist sonst nur `stempel/` und Markdown aus. Auf diesem Stand ist die Aussage „seither nichts Durchstich-Relevantes" belegt, der Exit 0 selbst bleibt unbelegt. Im Repo steht der Beleg noch nicht (§7 ist offen); er gehört in die Closure-Notiz. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 | `git diff 2c2b6a1b..HEAD`; `referenzanwendung/build.gradle.kts` | Diff ja; Exit 0 nein (Docker) | Beleg als Meldung, nicht als Artefakt |
| V-5 | INFO | **`ErrorCodeTest` nicht gefahren** (Vorgabe: nur `gradle.sh contract`). Die drei Namen und der Meldungsfall wurden nur gelesen (Muster der `SOURCE_*`-Codes, korrekt). | Review F-4 | `ErrorCodeTest.kt` | ja (`make test`) | Prüfumfang |

## DoD je Zeile

| # | DoD-Zeile | Stand | Beleg |
|---|---|---|---|
| 1 | `ErrorCode` mit drei Einträgen, KDoc mit Spec-Stelle, Signaturstand | erfüllt | Alle drei Einträge stehen in `Errors.kt` mit KDoc. Der Wortlaut deckt sich mit der Spec-Spalte „Auslöser" (`SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 2 und 3 a)). Es gibt keine Statusabbildung im Enum; die Tabelle 400/422 steht allein in der Spec. Signaturstand: `slice-147` liegt in `open/`, `make port-signaturen-*` existiert nicht, also ist nichts nachzuziehen. [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ist Proposed und wird nicht vorausgesetzt. |
| 2 | Je Code ein Szenario, grün gegen Double, rot gegen Verletzung | **teilweise** | Siehe V-1. |
| 3 | `make gates` grün | Behauptung | Von w3 gemeldet (384 Fälle), von mir nicht gefahren. Der Stempel-Commit `6dd743ea` liegt auf `main`. |
| 4 | Review-Report liegt vor | erfüllt, Findings offen | Der Bericht liegt vor. F-1 und F-2 des Reviews sind **nicht** behoben (siehe V-1, V-2). |
| 5 | Doku-Update | erfüllt | Die Teil-Vermerke stehen in `bauen-und-testen.md` und in der Zeile von `make contract-test` in `harness/README.md`. Sie nennen dieselben zwei Reste wie `RuntimeScenarios.SEEN`. Die README-Zeile nennt keine Zahl aus dem Bestand (§4). |
| 6 bis 9 | Closure-Notiz, Register, Risiken, Paarungen | offen | Die Häkchen bleiben bis zur Closure offen, wie beauftragt. §7 steht auf „offen bis zur Closure". |

## Mutationen (je allein, Wegwerf-Worktree, danach `git checkout -- blf`)

Der Lauf ohne Mutation war grün. Jeder Lauf fährt `:blf-testing:test` und `:open-iam-testing:test`.

| # | Mutation | Erwartung laut Plan | Beobachtet |
|---|---|---|---|
| M1 | `BLR-SC-02`: Schleife über den Principal ohne Recht entfällt (`calls(nobody, B)` durch leere Liste) | `RT_TENANT_MISMATCH_AFTER_ACCESS` rot | genau diese Verletzung FAILED, sonst nichts; BUILD FAILED |
| M2 | `BLR-SC-02`: Aufruf `findByAttribute` aus `calls` gestrichen | `RT_FIND_TENANT_MISMATCH_ACCEPTED` rot | genau diese Verletzung FAILED; BUILD FAILED |
| M3 | `BLR-SC-12`: Fall „Cursor ohne Kennung" entschärft (`cursor = null`) | `RT_FIND_INDEX_AFTER_CURSOR` rot | genau diese Verletzung FAILED; BUILD FAILED |
| M4 | `BLR-SC-12`: Fall „ohne Index und ohne Leseberechtigung für den Typ" entfernt | `RT_FIND_INDEX_BEFORE_TYPE_READ` rot | genau diese Verletzung FAILED; BUILD FAILED |

Die Zeilen der Mutationsprobe im Plan decken sich in diesen vier Fällen mit dem Lauf. Die Wegwerf-Kopie war nach jedem
Lauf zurückgesetzt, und der Worktree ist entfernt.

## Prüfung der offenen Punkte

- **`PSEUDONYM_QUERY_UNSUPPORTED` ohne Fall und `TENANT_CONTEXT_AMBIGUOUS` bei Mehrfach-Claim: von einer DoD-Zeile
  zugesagt?** Beim zweiten nein. Der Claim entsteht im Driving Adapter vor dem Port; DoD Zeile 2 nimmt „nicht
  auslösbar" ausdrücklich aus, und der Teil-Vermerk mit Träger steht. Beim ersten ja, buchstäblich. Der Port kann ihn
  auslösen, die DoD nimmt ihn nicht aus. Siehe V-1.
- **Spec-Widerspruch, den der Slice als Wahrheit gesetzt hätte?** Nein. Die Orakel sind gegen die Spec gelesen:
  - `SPEC-300` Nr. 3 a) steht vor c): Mandantenkonflikt vor `ACCESS_DENIED`.
  - `SPEC-238` Nr. 3 c) Schritt (1) bis (4): Berechtigung, dann Deklaration, dann Index, dann
    `value`/`cursor`/`limit`.

  Kein Fall deckt `OTHER` bei `NOTE` (G-196-1) oder `NOT_INITIALIZED` mit Mandantenkonflikt (G-196-2).
- **Ist der Slice eine Spec-Änderung?** Nein, `spec/` ist im Slice-Diff unberührt, wie §3 zusagt.
- **Hard Rules.** `AGENTS.md` §3.2: keine Suppression im Diff. §3.6: keine Schwelle gesenkt. §3.7: keine Kommentare im
  Konjunktiv oder als Chronik im Diff; die KDoc der Verletzungen nennen den Zustand. §3.8: Stempel kommen allein aus
  dem Lauf (Commit `6dd743ea`), nicht von Hand; `make stempel-check` lief nicht. §4: keine Zahl aus dem Bestand in den
  Zeilen. Zeilenlänge Kotlin ≤ 120 im Slice-Diff: kein Verstoß. Die Zeile von `make contract-test` in
  `harness/README.md` zieht die Teil-Vermerke im selben Commit nach.
- **Review-Findings behoben?** Die Nacharbeit hat F-3 (Probe, Stichprobe bestätigt) und F-5 (Indexmenge in einer
  `Declared`-Klasse im Double, `MemoryRuntime`) behoben. F-4 bleibt Prüfumfang. **F-1 und F-2 sind nicht behoben**, das
  sind V-1 und V-2. Der Merge-blockierende Satz des Reviews gilt weiter.

## Negativbefunde

<!--
Eine Zeile pro betrachtetem Bereich. Ohne diesen Block ist "keine
Findings" nicht von "nicht geprüft" unterscheidbar (Modul 10
§Reviewer berichtet auch, was er nicht gefunden hat).
-->

| Bereich | Ergebnis |
|---|---|
| `Errors.kt`: KDoc gegen Spec-Spalte „Auslöser" | geprüft, ohne Befund |
| `ErrorCodeTest`: Menge, `valueOf`, Meldung | gelesen, ohne Befund (nicht gefahren, V-5) |
| `RuntimeScenarios`, `RuntimeReadScenarios`: Reihenfolge gegen `SPEC-300`, `SPEC-238` | geprüft, ohne Befund |
| `DrivingViolationTest`, `DrivingDefect`: je 13 Verletzungen mit genau einem Szenario | geprüft, grün, vier Stichproben-Mutationen bestätigt |
| `spec/`, `docs/plan/adr/` im Slice-Diff | unverändert |
| Suppression, Gate-Lockerung, Zeilenlänge | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 (V-1, V-2) |
| LOW | 1 (V-3) |
| INFO | 2 (V-4, V-5) |

**Finding-Klassen dieses Laufs:** DoD-Zeile hinter dem Entscheid zu „Benannt statt gebaut" · Benannter Rest ohne
verankerten Träger · Probe-Aussage durch Stichprobe bestätigt · Beleg als Meldung statt als Artefakt · Prüfumfang

<!--
Die Klassen-Zeile ist der Übergabepunkt in den Steering-Loop-ZÄHLER. Sie
wird bei der Slice-Closure (§7) ins Beobachtungs-Register eingetragen und
dort gezählt; bei 3x wird der Reviewer-Skill geschärft (Modul 10 §Pflege).

DIE KLASSEN-BEZEICHNUNG MUSS ÜBER LÄUFE HINWEG STABIL SEIN. Dieser Report
kennt das Register NICHT (er ist Lauf-Beleg) — die Zuordnung zur Beobachtung
passiert erst bei der Slice-Closure und braucht den wiedererkennbaren Namen.
Ab dann zitiert die Closure die Kennung; dort ist die Bezeichnung nur noch
Label. Niemand muss alte Reports lesen: die Häufung steht im Register, nicht
in einem Archiv-Scan.
-->

## Verdikt

**Merge-blockierend:** ja — **nicht freigegeben für die Closure**, bis V-1 und V-2 gelöst sind. Beide sind Befunde am
Plan, nicht am Code; am Code habe ich keinen gefunden.

- **V-1:** DoD-Zeile 2 an §3 angleichen. Entweder nimmt sie auch einen Code aus, den der Port auslösen kann, dessen
  Fixture aber noch fehlt, mit dem Träger. Oder sie nimmt `PSEUDONYM_QUERY_UNSUPPORTED` namentlich in den Teil-Vermerk.
  Dazu §1 und §6 auf dieselbe Aussage bringen.
- **V-2:** Träger und Trigger der vier Reste vor der Closure verankern, mit Datei und beobachtbarem Auslöser. Das sind
  die Zeile von `wave-004-kern` (Pseudonymabfrage samt Fixture und `pseudonym.query`), `blf-security-oidc`
  (Mehrfach-Claim) und ein Architect-Slice in `open/` für G-196-1 und G-196-2. Nach dem Muster der Drift-Log-Zeilen zu
  `slice-171`/`-178` und mit Verweis in §7 „Folge-Slices". Stand nach dem Lauf: Die Roadmap-Halbsätze (`51cdee08`) und
  die Lücken 8 und 9 von `slice-198` (`6c04a4b9`) stehen auf `main`; die Pläne von `slice-196` sind unverändert.
- **Beleg für die Closure-Notiz:** der Exit 0 der drei Durchstich-Targets mit Commit `2c2b6a1b` (V-4).

Kein Commit, kein Push durch den Verifier; der Hauptbaum blieb sauber.

**Übergabe:** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieser Skill, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht. Der Report ersetzt keine
Verifikation — DoD-/Spec-Konformität prüft der Verifier separat
(Modul 11; anderes Prüf-Artefakt, anderer Eingabe-Kontext).
