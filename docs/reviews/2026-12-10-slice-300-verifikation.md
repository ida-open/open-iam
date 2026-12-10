# Verifikation zu slice-300 — 2026-12-10

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen, Kriterien und Spezifikation.

**Gegenstand:** `slice-300`, Stand `74541d53b4ac67eb2f74ffe689f723fb075fda08` auf dem Zweig `slice-300`. Grundlage ist
`git diff 8fb2c9c21..74541d53b`. `8fb2c9c21` ist die Merge-Basis und liegt auf `main`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-10.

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

**Eingangs-Kontext**

- `slice-300` §§1–8, darunter die eingeengte DoD, „Benannt statt gebaut“, die Befund- und Mutationstabellen und der
  Entscheidungsvermerk des Architects zu F-2, F-3 und F-9.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und „Negative (eigene Vorteile)“,
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- SPEC-309 Nr. 1 bis 5 und Nr. 8, SPEC-314 Nr. 1, SPEC-386 Nr. 3, 6, 7 und Nr. 9 b), SPEC-401 Nr. 1 b),
  SPEC-402 Nr. 8 und Nr. 9, SPEC-451 Nr. 6.
- Die Code-Reviews `2026-12-10-slice-300-code.md`, `-code-r2.md` und `-code-r3.md`; übergeben sind F-11 und F-19.
- `AGENTS.md` §3.1 bis §3.9, §4 und §6.
- **Eigene Läufe** in einer Wegwerfkopie von `74541d53b` (`git worktree` neben dem Repo, Werkzeuge aus
  `.harness/state` kopiert; danach entfernt):
  - `make gates`: Exit 0. Stempel: 43 von 45 Test-Einheiten übernommen, die Stichprobe fuhr `test-blf-catalog-jdk21`
    und `test-blf-testing-jdk25`. `contract-test` PASS, `coverage-check` ohne Modul unter der Untergrenze. Der
    Arbeitsbaum blieb danach unverändert.
  - `make durchstich`: Exit 0, `durchstichTest` mit 372 Fällen ohne Fehlschlag, Fehler oder Auslassung, darunter
    `ProzessRechtePostgresTest` mit 7 von 7.
  - `make durchstich-keycloak`: Exit 0, `keycloakTest` mit 13 Fällen ohne Fehlschlag.
  - `make durchstich-ganzer-weg`: Exit 0, `ganzerWegTest` mit 1 Fall ohne Fehlschlag.
  - Statische Prüfung am Code. Kein Mutationslauf durch den Verifier.

---

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — `ASSIGN_ROLE` mit Lifecycle, Rollenart, Genehmigungspflicht, Sperr- und Urheberregeln; h) mit der heutigen Person; produktiver Fall trennt zulässig und abgewiesen | erfüllt | `AssignmentGate.assign` prüft in der Reihenfolge von SPEC-309 Nr. 3: `unknown`, Zähler der Zuordnungen, `assignmentRevision` von Identität und Person, b) über `IdentityDirectory.assignee`, c), d), h) vor e), Zustand aus `everActive`. h) liest die Auswahl `triggering` und vergleicht über `AssignmentPeople` mit der heutigen Person; die Person beim Auslösen ist mit Folge-Slice B eingeengt. Fälle in `AssignmentGateTest`, dazu PostgreSQL „fremde Identität zugewiesen, eigene abgewiesen“ mit `FAILED` nach einem Versuch und zurückgerollter `assignmentRevision`. Zur Genehmigungspflicht V-7, zu den Urheberregeln V-2. |
| 2 — `END_ASSIGNMENT` bindet den Rechtezähler, prüft mit tatsächlichen Identitäten und Zuweisungen; Abweisung schreibt allein ihr Audit; nur lebende `RULE`-Zuweisung desselben Pakets | erfüllt | Kern `ADVANCE` (`ProcessKernel`), `rights.open` vor `assignmentRevision`, `RightsChange` im Kontext `PROCESSING` mit der beendeten Zuweisung. `compareEnd` liest die nicht beendeten Zuweisungen aus `roles.unended`, `AssignmentEndComparison` folgt SPEC-386 Nr. 7 samt dem neuen Satz zu `at`. PostgreSQL „Entzug eines eigenen Verbots“: Zuweisungen, Relationen, Outbox und `assignmentRevision` unverändert, letztes Audit `REJECTED` mit `OWN_ADVANTAGE_REJECTED` und `END`. `AssignmentGateTest` „ein abgewiesenes Beenden schreibt nichts als das Ereignis der Abweisung“. Die Einschränkung auf `RULE` und Paket hält `ProzessTest` „END_ASSIGNMENT beendet allein eine Zuweisung RULE desselben Pakets“ in `make durchstich`. |
| 3 — PostgreSQL belegt Zuweisung, Entzug, Wiederholung und Rollback an Zuweisung, Relation, `assignmentRevision`, Outbox, Audit und Sollzustandsauftrag; Keycloak bestätigt Zuweisung und Entzug | erfüllt, mit Grenze (V-3) | `ProzessRechtePostgresTest` liest `iam_role_assignment`, `rel_role_assignment`, `blf_outbox`, `blf_audit`, `blf_process_instance` und `iam_assignment_revision`. Die Wiederholung setzt dieselbe Instanz auf denselben Schritt zurück und vergleicht den ganzen Stand. Der Rollback lässt den Mitschreiber scheitern und findet nichts davon. Den Sollzustand sieht der Fall als Meldung an den Teilnehmer (F-11, V-3). `make durchstich-ganzer-weg` führt Zuweisung und Entzug über die geänderte Schranke bis `VERIFIED` in Keycloak. |
| `make gates` grün | erfüllt | Eigener Lauf auf `74541d53b`, Exit 0. Der Gate-Nachweis des Implementers nennt `95eb40860`; dazwischen liegt allein Markdown. |
| Review mit Report | erfüllt | Drei Reports, der letzte (r3) ist nicht blockierend. |
| Betroffene öffentliche Verträge und Bedienung dokumentiert | erfüllt | `IdentityDirectory.assignee` mit nachgezogenem Signaturstand; `docs/user/regelpakete.md` nennt die beiden Codes ohne Wiederholung; SPEC-386 Nr. 7 mit Historienzeile; `harness/sensors/durchstich.md` und die Zeile von `make durchstich` in `harness/README.md`. Wortlaut: V-4. |
| Closure-Notiz mit Lerneintrag | offen | §7 trägt Platzhalter; erwartbar vor der Closure. |
| Beobachtungs-Register | offen | Kein Beleg und kein Ausgang in §7. |
| Risiken aus §6 mit Ausgang | offen | Beide Risiken stehen auf „bei Closure“. Den Ausgang belegen die Fälle: „Entzug vor der Rechteprüfung“ hält der abgewiesene Entzug (keine Meldung an den Sollzustand), „Wirkung beim Wiederanlauf erneut“ hält der Wiederholungsfall. |
| Drei Paarungen | nicht Gegenstand | Prüft die Wellen-Closure. |

**Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3
a).** Der Diff ändert Kotlin-Quellen, der Beleg ist also verlangt. Alle drei Targets liefen in diesem Lauf auf
`74541d53b` mit Exit 0. Der Hash liegt noch nicht auf `main` (V-8).

## Übergebene Fragen

**F-11: Deckt der PostgreSQL-Fall mit der Liste im Speicher die Zusage „Sollzustandsauftrag“?** Ja, mit Grenze. Die
Schranke schuldet nach SPEC-309 Nr. 3 und SPEC-451 Nr. 6 den Aufruf von `DesiredStateParticipant.changed` in der
Transaktion des Schritts. Der Fall beobachtet genau diesen Aufruf:

- bei der Zuweisung und beim Entzug je eine Meldung mit der Identität,
- bei jeder Abweisung und bei der Wiederholung keine weitere,
- beim Rollback scheitert der Teilnehmer, und Zuweisung, Relation, Outbox, Audit und Revision fehlen danach.

Ein Auftrag in PostgreSQL entstünde dort auch mit dem echten `DesiredStateRecorder` nicht, denn die Fixture bindet
kein Ziel, und ohne Bindung schreibt der Recorder keinen Auftrag. Die echten Aufträge über dieselbe Schranke belegt
`make durchstich-ganzer-weg` für Zuweisung und Entzug, ohne aktives Modell. Die Zusage ist damit nur durch beide Läufe
gemeinsam erfüllt. Einen Auftrag in PostgreSQL unter gebundenem Guard zeigt kein Fall; die Closure nennt diese
Paarung (V-3).

**F-19, erste Hälfte: Reicht die Bindung „der erste Erzeuger von `unknown` landet nicht vor Folge-Slice A“ in §3?**
Nein. Der Befund am Code ist bestätigt: Kein Hauptquelltext bildet ein `CauseSet` mit `unknown`.
`RecalculationRightCheck`, `RecalculationScheduler`, `ProcessWaitingSteps` und `ObjectMutationRights` reichen es
nur weiter, `CauseSetCodec` liest es, und `CAUSES_UNKNOWN` schreibt niemand. Die Bindung steht aber allein in §3
eines Slice, der nach `done/` geht. Folge-Slice A liegt nicht in `open/`. Die Erzeuger nach SPEC-402 Nr. 8
(Fristende, `autoRevoke`, Löschen, Entzug im Ziel) baut `wave-005-iam`, und deren Roadmap-Zeile nennt die Bindung
nicht. Wer den ersten Erzeuger plant, liest sie also nirgends (V-1).

**F-19, zweite Hälfte: SPEC-402 Nr. 9 e) heute unerreichbar?** Ja. Kein Hauptquelltext setzt `onlyBy`
`ACTIVATION` oder `TARGET_CHANGE`; `RulePackageCatalog.activationCauses` bildet die Einträge ohne `onlyBy`, und
allein `CauseSetCodec` liest es. Die Bedingung „solange … nicht dieselbe Person“ ist an `triggering` aber nicht gebaut.
„Benannt statt gebaut“ nennt sie nicht, und das KDoc beruft sich auf Nr. 9 e). Erreichbar wird sie mit dem ersten
Schreiber dieser `onlyBy`. Ein Kandidat ist `slice-324`, dessen Plan die Schranke nicht nennt (V-2).

## Plan gegen Code

| Plan §3 | Code | Abweichung |
|---|---|---|
| `AssignmentGate`, neu `AssignmentPeople` | wie geplant | KDoc zu Nr. 9 e): V-2 |
| `IdentityDirectory.assignee`, `RecordIdentityDirectory` | wie geplant, `responsibility.lost` als Grenze im KDoc | — |
| `ModelRightsChangeGuard`, neu `AssignmentEndComparison` | wie geplant; Ausnahme `endsAssignmentsOnly` im Kontext `PROCESSING` | — |
| `ProcessKernel` | `FINAL_CODES` mit `OWN_ADVANTAGE_REJECTED` und `CAUSES_MISSING` | — |
| `FakeDirectory` | wie geplant | — |
| `Basiskomposition` | ein geteilter `rightsGuard`, Verzeichnis, Revision, Personenvergleich; `rightsChangeGuard` öffentlich (F-18) | — |
| PostgreSQL-Durchstich | `ProzessRechteFixture`, `ProzessRechtePostgresTest`, sieben Fälle | Sollzustand als Liste: V-3 |
| Lückentabelle und Befundtabellen | Je Zeile ein Fall gefunden; F-21 ist nachgezogen | — |
| Entscheidungsvermerk F-9: Satz in SPEC-386 Nr. 7 | vorhanden, mit Historienzeile, ohne ADR-, Slice- oder Commit-Nennung | — |
| Entscheidungsvermerk F-2: „ohne Grenze im KDoc“ | in `74541d53b` umformuliert | Herkunft der Änderung: V-5 |

**Abgrenzung (§1 und „Benannt statt gebaut“).** Nichts Ausgeschlossenes ist gebaut. Es gibt keinen Schreiber von
`validTo`: `AssignmentGate.validTo` liest das Feld allein für den Vergleich. Weder Antrags- noch Kampagnenweg ist
gebunden, und `GrantPolicy` bleibt in der Komposition. Jede DoD-Zeile ist gegen „Benannt statt gebaut“ gehalten:

- Liefer-Punkt 1 ist für h) eingeengt.
- „Genehmigungspflicht“ trägt Nr. 8 nur, weil die Komposition `account` abweist (V-7).
- „Urheberregeln“ trägt Nr. 9 e) nicht, ohne dass §3 das nennt (V-2).
- Liefer-Punkt 2 sagt zu `unknown` nichts zu, also nichts zu F-2.
- Liefer-Punkt 3 sagt keine Kandidatenwahl nach Slice 057 zu.

## Befunde

| ID | Schwere | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | MEDIUM | Die Bindung des akzeptierten Negativs F-2 hat keinen Träger außerhalb von §3 dieses Slice. Folge-Slice A liegt nicht in `open/`, und die Roadmap-Zeile `wave-005-iam` nennt die Bindung nicht, obwohl die dortigen Entzüge die ersten Erzeuger von `unknown` sind. Heute ist der Pfad unerreichbar, der Merge ist also nicht betroffen. Vor `done/` braucht die Bindung aber einen Träger, den der Planner des ersten Erzeugers liest. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; SPEC-402 Nr. 8 | slice-300 §3 »Bindung: Der erste Erzeuger eines `CauseSet` mit `unknown` landet nicht vor Folge-Slice A.« |
| V-2 | LOW | `triggering` nimmt `ACTIVATION` und `TARGET_CHANGE` ohne die Bedingung von SPEC-402 Nr. 9 e) aus, dass beim Stand der Prüfung Ersteller und Freigebender bzw. Vorlegender und Freigebender verschiedene Personen sind. Das KDoc nennt Nr. 9 e) als erfüllt, und „Benannt statt gebaut“ führt die Lücke nicht. Heute ist sie unerreichbar. Erreichbar wird sie mit dem ersten Schreiber dieser `onlyBy`, etwa in `slice-324`, dessen Plan die Schranke nicht nennt. | SPEC-402 Nr. 9 e), `AGENTS.md` §3.7 | `AssignmentGate.kt` »Auslösend ist jeder Eintrag ohne `onlyBy` der Art `ACTIVATION` oder `TARGET_CHANGE` (SPEC-402 Nr. 9 e) und g))« |
| V-3 | INFO | F-11: Den Sollzustandsauftrag aus Liefer-Punkt 3 belegen zwei Läufe gemeinsam. Unter dem Guard zeigt `make durchstich` ihn als Meldung an den Teilnehmer; als echten Auftrag zeigt ihn `make durchstich-ganzer-weg` ohne Guard. Unter gebundenem Guard steht kein Auftrag in PostgreSQL. Die Falltabelle in §3 sagt „je Fall … Auftrag“. | slice-300 §2 Liefer-Punkt 3, SPEC-451 Nr. 6 | `ProzessRechteFixture.kt` »assignmentParticipant = DesiredStateParticipant { _, _, identityIds, _, _ ->« |
| V-4 | LOW | Das Sensorblatt sagt von der Prozessrechteprobe „Sie prüft je Fall Zuweisung, Relation, Ereignis, Audit und `assignmentRevision`“. Der Fall zur Erlaubnis prüft nur Zuweisung, Audit und Instanzen, die Fälle im Kontext `PROCESSING` allein das Ergebnis des Vergleichs. Das KDoc des Tests sagt es richtig. Dazu liest sich „der Identität eines fremden Auslösers“ als Identität des Auslösers. Gemeint ist eine Identität, die nicht zur Person des Auslösers gehört. | `AGENTS.md` §3.7 und §4 | `harness/sensors/durchstich.md` »Sie prüft je Fall Zuweisung, Relation, Ereignis, Audit« · »weist der Identität eines fremden Auslösers die Rolle zu« |
| V-5 | LOW | `74541d53b` ändert den Entscheidungsvermerk des Architects vom 2026-12-10 („ohne Grenze im KDoc“ wird „das KDoc … nennt die Grenze“). Ein Vermerk, dass der Architect die Änderung trägt, fehlt. r3 hatte festgehalten, dass der Vermerk dem Architect gehört und der Implementer ihn nicht ändert. Inhaltlich stimmt der neue Satz mit dem Code. | Rollentrennung `v7.0.0` · `regelwerk/modul-08-agentenrollen.md`; Review r3 F-15 | slice-300 §3 »der Stand bleibt wie gebaut, das KDoc von `AssignmentGate` nennt die Grenze« |
| V-6 | INFO | §1 sagt „Anwendbare Funktionstrennung bleibt gemäß SPEC-314 Nr. 1 wirksam“. Die Schranke prüft g) nicht, und der Katalog liest `segregationRules` nicht. Der Satz gilt allein, weil im Referenzpfad keine Regel anwendbar ist; der Träger ist `slice-233`. Die Closure-Notiz soll das nicht als wirksame Funktionstrennung führen. | SPEC-309 Nr. 3 g), SPEC-314 Nr. 1 | slice-300 §1 »Anwendbare Funktionstrennung bleibt gemäß SPEC-314 Nr. 1 wirksam.« |
| V-7 | INFO | „Genehmigungspflicht“ in Liefer-Punkt 1: Die Schranke liest allein `approvalRequired`. Nach SPEC-309 Nr. 8 c) und f) ist das gleichwertig, denn ohne `account` hat keine Rolle Mehrnutzer- oder Service-Account-Rechte. `Basiskomposition` weist `account` beim Start ab (`PORT_NOT_CONFIGURED`, `DerivedEffectGuard`). Für die Referenzkomposition ist die Zeile erfüllt; den Rest trägt die Zeile „Mehrnutzer- und Service-Account-Rechte“ in `wave-005-iam`. | SPEC-309 Nr. 8 c) und f) | `Basiskomposition.kt` »throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "DerivedEffectGuard")« |
| V-8 | LOW | `main` ist seit der Merge-Basis weitergegangen; auf ihm liegen unter anderem die Closure von `slice-327` und neue Slices von `wave-011`. Die Belege im Plan und in den Reports (`795b4816b`, `ba86a9163`, `13e8d21a9`, `fbecb4c64`, `95eb40860` u. a.) lösen alle auf dem Zweig auf, keiner liegt auf `main`. Die Stempel unter `stempel/` und die Untergrenzen von `coverage-check` sind gegen den Zweigstand bestätigt, nicht gegen den zusammengeführten. | `AGENTS.md` §6 und §3.8, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | `git log 8fb2c9c21..main` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-386 Nr. 7, neuer Satz | `AssignmentEndComparison` wertet `at` und jede Grenze nach `at` aus, `[validFrom, validTo)`, beendete Zuweisungen verleihen nachher nichts. Der Satz trifft das. Ohne Befund. |
| SPEC-386 Nr. 6, Sperrfolge | Zuweisen: Kern geteilt, Zuordnungen, `assignmentRevision`, Objektzeilen. Beenden: Kern `ADVANCE`, `rights.open` mit Zuordnungen, `assignmentRevision`, Zuweisungszeile. Ohne Befund. |
| SPEC-386 Nr. 9 b), SPEC-402 Nr. 8 | `FINAL_CODES` führt nach `FAILED` ohne Wiederholung; `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` bleiben wiederholbar. PostgreSQL: `FAILED` nach einem Versuch. Ohne Befund. |
| `docs/user/regelpakete.md` | Stimmt mit `FINAL_CODES`. Ohne Befund. |
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ | Abgewiesen und auditiert ohne Zustandsänderung; dieselbe Wirkung für eine andere Person gelingt, beim Zuweisen und beim Beenden. Ohne Befund. |
| [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) | Verzeichnis, Personenvergleich und Guard lesen mit dem Mandanten des Kontexts; einen Fall über die Grenze sagt der Plan nicht zu. Ohne Befund. |
| `AGENTS.md` §3.1 | Keine neue Abhängigkeit, kein Werkzeug außerhalb der Pins. Ohne Befund. |
| `AGENTS.md` §3.2 | Kein `@Suppress` oder `@SuppressWarnings` im Diff; `solid-check` 0 Befunde. Ohne Befund. |
| `AGENTS.md` §3.3 | Keine Umbenennung im Diff. Ohne Befund. |
| `AGENTS.md` §3.4, §3.5 | Spezifikation: ein Satz und eine Historienzeile, keine ADR-, Slice- oder Commit-Nennung; Sicht und ADRs unberührt. Ohne Befund. |
| `AGENTS.md` §3.6 | Keine Schwelle und keine Untergrenze geändert. Ohne Befund. |
| `AGENTS.md` §3.7 | Rest V-2, V-4; sonst stimmen die KDocs mit der Stelle. |
| `AGENTS.md` §3.8 | Die Stempel stehen in vier eigenen Commits nach dem Code; mein `make gates` übernahm 43, die Stichprobe von 2 bestand, der Arbeitsbaum blieb unverändert. Ohne Befund. |
| `AGENTS.md` §3.9 | Keine fachliche Gleichheit berührt. Ohne Befund. |
| `AGENTS.md` §4 | Sensorblatt und Zeile von `make durchstich` im selben Commit wie die Fälle (`795b4816b`, `ba86a9163`, `13e8d21a9`), ohne Bestandszahl; Wortlaut V-4. |
| `AGENTS.md` §6 | Jeder zitierte Hash löst auf dem Zweig auf; Mutationsproben liefen in Wegwerfbäumen. Rest V-8. |
| Commits | Jede Nachricht nennt `slice-300` und eine `LH-*`-Kennung, keine `SPEC-*` oder `ARC-*`. Ohne Befund. |
| `make docs-check` | Exit 0 mit diesem Report. |

## Summary

| Schwere | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Bindung eines Negativs ohne Wächter · Bedingung der Spezifikation ohne Träger,
heute unerreichbar · Zusage von zwei Läufen gemeinsam getragen · Sensorblatt sagt mehr als der Fall ·
Vermerk einer anderen Rolle ohne deren Zeichen geändert · Abgrenzung nur leer erfüllt · Zusage über
Kompositionsgrenze erfüllt · Belege nur auf dem Zweig

## Verdikt

Die drei Liefer-Punkte sind erfüllt, der dritte mit der Grenze aus V-3. `make gates` und die drei Durchstiche sind auf
`74541d53b` selbst gefahren und grün. Kein Befund blockiert den Merge.

**Auflagen für den Merge:**

- Zusammenführen mit Merge-Commit, nicht mit Squash oder Rebase, damit die Beleg-Hashes auf `main` auflösen (V-8).
- Danach `make gates` auf dem zusammengeführten Stand fahren und die Stempel committen, die der Lauf schreibt. Grund:
  `main` hat sich seit der Merge-Basis geändert, und `coverage-check` hält die Untergrenzen am neuen Stand (V-8).

**Auflagen für die Closure (vor `done/`):**

- V-1: Folge-Slice A in `open/` anlegen. Die Bindung „kein Erzeuger von `unknown` vor A“ braucht einen Träger, den der
  Planner des ersten Erzeugers liest, etwa die Zeile `wave-005-iam` der Roadmap. Ebenso Folge-Slice B und den Fall
  „`END_ASSIGNMENT` mit `unknown`“ bei `DerivedEffectGuard`, wie der Vermerk sagt.
- V-2: Die Bedingung von SPEC-402 Nr. 9 e) an der Schranke bekommt einen Träger mit Trigger „erster Schreiber von
  `onlyBy` `ACTIVATION` oder `TARGET_CHANGE`“. Das KDoc nennt sie dann als Grenze.
- V-3: Die Closure-Notiz nennt die Paarung beider Läufe für den Sollzustandsauftrag.
- V-5: Der Architect bestätigt die Änderung seines Vermerks oder nimmt sie zurück.
- V-4: Der Wortlaut des Sensorblatts geht an den Implementer.
- §7 vervollständigen: Lerneintrag, Register, Ausgang beider Risiken aus §6 (die Fälle belegen „entfallen“).
  V-6 und V-7 fließen in die Notiz.
