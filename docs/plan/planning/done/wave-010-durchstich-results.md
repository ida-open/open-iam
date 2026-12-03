# Welle wave-010-durchstich — Dünner Durchstich der Referenzanwendung — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-010-durchstich
**Abschluss:** 2026-12-02
**Verantwortlich:** Claude Code (Planner, open-iam-w3), Entscheidungen beim Operator

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- Der ganze Weg läuft als ein Target: `make durchstich-ganzer-weg` legt gegen PostgreSQL und Keycloak eine Identität
  an, eine eigene Regel entscheidet, ein Prozess weist die Rolle zu, sie wird in Keycloak angelegt und nach der
  Änderung entzogen ([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)). Meilenstein M3 ist
  erreicht.
- Die Skalierungsquote von [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
  hält auf dem Messrechner am Code des Wegs (`slice-043`); die Zusage bleibt unverändert.
- Was der Weg an der Spezifikation zeigte, hat seinen Ausgang: sieben Spec-Commits, zwei neue ADRs, sieben Carveouts,
  achtzehn Folge-Slices (Zuordnung unten). Nicht entschieden ist die Serialisierung, deren ADR ein offenes HIGH trägt
  (Nachtrag).

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Der dünne Weg als Prüfstein der Spezifikation: Er zeigte Spec-Lücken, die erst beim Bauen sichtbar werden
  (Serialisierung der Instanzen, Inhalt des Audit-Hashes, Verbindungsquelle, fehlende Ports).
- Je Slice ein Review in getrenntem Kontext, eine Verifikation mit Mutationsproben, eine zweite Runde nur bei HIGH.
- Die Liste „benannt statt gebaut“ je Slice und ihre Übergabe an den Closure-Trigger: Kein Punkt ging verloren.

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- Der erste Schnitt war nicht baubar: Eine Regel weist keine Rolle zu, das tut ein Prozess. `slice-040` wurde
  neu geschnitten, `slice-042` bis `slice-044` kamen dazu (Drift-Log der Roadmap).
- Die Listen „benannt statt gebaut“ waren in fünf Slices unvollständig, und tragende Stellen hielten ohne Fall, der
  unter ihrem Bruch rot wurde. Konsequenz: Steering-Loop-Einträge unten.
- Der erste Closure-Durchgang hielt an: Der dritte Closure-Punkt war nicht erfüllt. Die Entscheidung brauchte ein Maß:
  Je Punkt wird am Code entschieden; handelt der Code anders als die Spezifikation, ist das eine Abweichung, fehlt er,
  ohne anders zu handeln, ist es keine, und die Welle, deren Roadmap-Zeile den Gegenstand führt, trägt ihn.
- Die dritte Prozess-Instanz aus dem Zurückschreiben der Neuberechnung zeigte erst der ganze Weg (`slice-044` F-4).

## Entscheidungen der Closure: übergebene Punkte

Je Punkt aus den Listen „Offene Abweichungen … übergeben an den Closure-Trigger“ in §7 von `slice-039` bis
`slice-044`, dazu die Übergaben von `slice-043`. Was im Code anders handelt als die Spezifikation und keinen eigenen
Carveout hat, trägt `CO-008` mit Code-Stelle,
Spec-Stelle und Folge-Slice je Punkt (R-1 bis R-23); die Tabelle hier nennt die R-Nummer statt der Zeile.
„Nicht gebaut“ heißt: keine Abweichung, die genannte Welle trägt den Gegenstand. Die Prüfung je Punkt am Code steht
in der Restliste des Reviews der Carveouts vom 2026-12-02 (Nachtrag); diese Notiz übernimmt sie.

| Punkt | Quelle | Ausgang |
|---|---|---|
| Nr. 1 `CommandLedger`; F-13 Schemaressource | `slice-039` | Carveout `CO-004` Teile 1 und 3, `slice-053` |
| Nr. 2 Rechtezähler und Sperren, 3 Relationen, 6 Eindeutigkeit, 7 Schemadatei, 8 Migrationsschritt | `slice-039` | nicht gebaut; `wave-003-persistenz` (`slice-053` §1) |
| Nr. 4 Regeln | `slice-039` | gebaut in `slice-040`; Abweichungen dort R-19 bis R-21 |
| Nr. 5 Pseudonymisierung | `slice-039` | nicht gebaut; `wave-005-iam` |
| Nr. 9 Modelle der Policy | `slice-039` | nicht gebaut; `wave-004-kern` |
| Nr. 10 Typdeklaration per Annotation | `slice-039` | als Literal gebaut, weicht ab: `CO-008` R-27, `slice-052` |
| Nr. 11 Zuordnung der Identität und Systemrollen | `slice-039` | nicht gebaut; `wave-005-iam` (Zuordnung), `wave-003-persistenz` (Autorisierungsschritt mit Systemrollen) |
| Nr. 12 Log der Ablehnungen | `slice-039` | nicht gebaut; `slice-063` |
| Nr. 13 Form der Korrelationskennung; Nr. 14 `CauseSet` | `slice-039` | `CO-008` R-1, R-3; Spalte ohne Länge R-2 |
| F-10 kanonischer Inhalt des Audit-Ereignisses | `slice-039` | Spec `cb50d6b`, `926f20a`, `fd8c14c`; Code weicht ab → `CO-004` Teil 4, `slice-055` |
| Punkt 1, Liste §3 | `slice-040` | `CO-008` R-19 bis R-21, Freigabenachweis R-26 (`slice-066`); R-22 Spec `4d83c2e`; Relationspfade nicht gebaut, `wave-004-kern` |
| Punkt 2: F-5 `TenantRegistry.list`; F-8, V-1 Zurückschreiben ohne Ledger | `slice-040` | `CO-003`, `slice-052`; `CO-004` Teil 1, `slice-053` |
| Punkt 3: F-7 zwei Auslöse-Maßstäbe | `slice-040` | Spec `cb50d6b` |
| Punkt 4: N-2 `RecordViolation` | `slice-040` | `CO-004` Teil 2, `slice-053` |
| Punkt 1, §3 Nr. 1, 3, 8, 10 (Werte), 13, 14, 15 | `slice-041` | `CO-008` R-4 bis R-10; R-10b gilt seit Spec `1fc5039` |
| Punkt 1, §3 Nr. 6; Nr. 9 (Audit); Nr. 10 (`find`); Nr. 18; Nr. 19 | `slice-041` | `CO-002`; `CO-005`; `CO-003`; `CO-007`; `CO-006` |
| Punkt 1, §3 Nr. 2; Nr. 12; Nr. 7 Client-Rollen und Gruppen; Nr. 5 Standard-Rolle | `slice-041` | gebaut, weichen ab: `CO-008` R-28, R-29 (`slice-060`); R-25 (`slice-065`); R-30 (`slice-048`) |
| Punkt 1, §3 Nr. 5 `checkMapping`, `listAccounts`; Selbsttest und Nr. 7 übrige | `slice-041` | nicht gebaut; `wave-002-ports` (`ProvisioningTarget`); `wave-006-adapter` (Connectoren) |
| Punkt 1, §3 übriges von 9, Nr. 11 und 13 | `slice-041` | nicht gebaut; `wave-005-iam` (`open-iam-provisioning`) |
| Punkt 1, §3 Nr. 16; Nr. 17 | `slice-041` | nicht gebaut; `wave-002-ports` (`TGT-CT-*`) und `wave-006-adapter` (`KC-E2E-*`); `wave-008-release` (ABI-Vergleich) |
| Punkt 2: V-1; V-2, V-3, V-5 | `slice-041` | `CO-005`, `slice-051`; `CO-002`, `slice-048` |
| Punkt 3: F-6 Zwischenform von `RecordStore` | `slice-041` | `CO-003`, `slice-052` |
| Punkt 4: `ProvisioningWorkPort` | `slice-041` | Spec `cb50d6b`, `1fc5039`; [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7 Proposed |
| Punkt 5: `SecretProvider` | `slice-041` | Spec `1fc5039`; [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 Proposed; Code → `CO-007`, `slice-056` |
| Punkte 6, 7: N-2, N-3 | `slice-041` | keine Spec-Lücke, die Spezifikation trägt beides; Code weicht ab → `CO-006`, `slice-054` |
| Punkt 8: `manage-users` | `slice-041` | `CO-002`, `slice-058` |
| Punkt 9: Kopplung von `WRITE_BUDGET` | `slice-041` | `CO-006`, `slice-054` |
| Punkt 1, Liste §3 | `slice-042` | `CO-008` R-12 bis R-18; übrige nicht gebaut, `wave-004-kern` bzw. `wave-005-iam` |
| Punkt 2: F-1 Serialisierung; mit `slice-044` Punkt 1, F-4 | `slice-042` | Spec-Lücke mit Bedrohung, s. unten |
| Punkt 3: `ProcessStarter` | `slice-042` | Spec `1fc5039`; [ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5 Proposed |
| Punkte 4, 5: `decisionId`, Handelnder im Audit | `slice-042` | Spec `cb50d6b`; der Code folgt |
| Punkt 6: Form von `governance` | `slice-042` | Spec `cb50d6b`, `926f20a`; Code weicht ab → `CO-004` Teil 4, `slice-055` |
| Übergaben 1 bis 4 | `slice-043` | Entscheidung `589974b`; Spec `d8d3603`, `4a70ca2`, Folge `slice-050`; Trigger-Audit und Lese-Schritt unten |
| Punkt 2: V-7 Provisionierung ohne Audit | `slice-044` | `CO-005`, `slice-051` |
| Punkte 3, 4: F-5, F-6 Gate-Frage und Widerspruch zu [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 | `slice-044` | [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Accepted |
| Punkt 5: F-2 Hash mit derselben Funktion | `slice-044` | Hinweis, keine Abweichung; Träger `wave-003-persistenz` (`slice-042` V-1) |

**Serialisierung (`slice-042` F-1, `slice-044` F-4).** Der Code folgt `SPEC-462` Nr. 2 c); die Lücke liegt in der
Spezifikation, und an ihr hängt eine Bedrohung: Eine Zuweisung bleibt, obwohl ihre Regel nicht mehr zutrifft.
Ausgang: [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) Proposed, in Überarbeitung, nicht
entschieden; Stand im Nachtrag. Die Bedrohung ist offen in `slice-057` und in `slice-061` (Relationspfade und
Instanzen aus anderen Auslösern). Wird die ADR angenommen und die Spezifikation nachgezogen, gilt R-23 in `CO-008`.

## Trigger-Audit

- **Carveouts:** `CO-001` aufgelöst mit `slice-047`. `CO-002` bis `CO-008` neu, je mit Trigger und Folge-Slice, keiner
  fällig. Keiner nimmt ein Gate aus.
- **Gates mit Reifestufen:** keine. Die Gate-Frage zu `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` (Trigger aus `slice-040` F-9, `slice-041` V-4, `slice-042` F-6) entscheidet
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): kein Gate, Pflichtlauf an der
  Closure; Beleg unter Verifikation.
- **ADRs:**
  - [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): Nr. 3 teilweise abgelöst durch
    [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md); Re-Evaluierungs-Trigger nicht
    eingetreten (`make gates` 27 s, 24 von 26 Einheiten übernommen, Stichprobe ohne Fund).
  - [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): kein Trigger eingetreten. Offen ist
    eine Frage an den Operator: wo die Stufe „Pull Request“ läuft; legt die Spezifikation sie fest, ist der dritte
    Trigger eingetreten.
  - [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md): Trigger für die Messung von
    `slice-043` bestätigt, für das Release-Gate weiter scharf (`589974b`).
  - [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md): Trigger offen bis `slice-049`.
  - [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
    [ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5,
    [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7,
    [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9: Proposed; die Spezifikation ist für die drei
    letzten nachgezogen (`1fc5039`), die Annahme steht aus.
- **Außerhalb dieser Welle benannt:** Die Neubewertung von `THR-031` und die Entscheidung zum SOLID-Gate (`slice-005`)
  gehören zur Closure von `wave-001-geruest-und-gates`. Die Messumgebung weicht von `SPEC-188` ab (`slice-043`
  Risiko 5); Träger ist die Messung des Release-Gates in der Roadmap-Zeile von `wave-008-release`.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

- **Implementer-Ablauf** geschärft: DoD gegen „benannt statt gebaut“, Boundary und Negative je ein Fall oder eine Zeile.
  — liegt in `.claude/commands/implement-slice.md Schritt 13`.
  Auslöser: `BEO-ALL/auslassung-ohne-benennung` (6×).
- **Implementer-Ablauf** ergänzt: Datei-Tabelle in §3 folgt dem gebauten Stand.
  — liegt in `.claude/commands/implement-slice.md Schritt 17`.
  Auslöser: `BEO-ALL/plan-tabelle-neben-dem-code` (3×).
- **Reviewer-Leitfaden** ergänzt (Version 7): MEDIUM „Tragende Stelle ohne Fall“.
  — liegt in `.harness/skills/reviewer.md §Klassifikation`.
  Auslöser: `BEO-ALL/tragende-stelle-ohne-fall` (7×).
- **Reviewer-Leitfaden** ergänzt: MEDIUM „Handlung ohne Port“.
  — liegt in `.harness/skills/reviewer.md §Klassifikation`.
  Auslöser: `BEO-ALL/zugesagte-handlung-ohne-port` (4×).
- **Reviewer-Leitfaden** ergänzt: MEDIUM „Zugesagte Grenze als Default“.
  — liegt in `.harness/skills/reviewer.md §Klassifikation`.
  Auslöser: `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` (3×).
- **Reviewer-Leitfaden** ergänzt: MEDIUM „Wächter-Rand“.
  — liegt in `.harness/skills/reviewer.md §Klassifikation`.
  Auslöser: `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (6×, fünf Belege aus `wave-001-geruest-und-gates`).
- **AGENTS.md** ergänzt: Die Zeile eines Targets folgt im selben Commit dem, was es fährt.
  — liegt in `AGENTS.md §4 Quality Gates`.
  Auslöser: `BEO-ALL/target-zeile-hinter-dem-inhalt` (3×).
- **AGENTS.md** ergänzt: Proben auf festem Stand in einer Wegwerfkopie oder eigenem Arbeitsbaum.
  — liegt in `AGENTS.md §6 Minimal Agent Workflow`.
  Auslöser: `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` (3×).
- **Ablage der Belege** ergänzt: Ein Messbericht leitet keine messbare Zahl ab und urteilt nicht über den Aufbau hinaus.
  — liegt in `docs/plan/adr/belege/README.md Regeln der Ablage`.
  Auslöser: `BEO-ALL/aussage-ueber-den-messumfang-hinaus` (3×).
- **Sensor** neu: Der `commit-msg`-Hook weist `SPEC-*` und `ARC-*` in der Commit-Message ab.
  — liegt in `.githooks/commit-msg STRUKTUR-IDS`.
  Auslöser: `BEO-ALL/struktur-id-in-commit-message` (3×). Rot unter Probe: eine Message mit `SPEC-203` oder `ARC-012`
  endet mit Exit 1; Kommentarzeilen, der Teil nach der Schnittlinie von `git commit -v` und Merge/Revert gehen durch.
  Grenze: umschriebene Nennungen; ohne `make hooks-install` wirkt der Hook nicht.

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*. Danach führt kein Eintrag mit drei oder mehr Belegen den Stand `offen`.

**Werkzeug-Kandidat, ohne Slice:** `make slice-mv` zieht Verweise aus `docs/plan/adr/belege/` nicht nach
(`slice-043`), und `make archive-welle` legt für denselben Verweis einen Umzugs-Stub an, statt ihn nachzuziehen. Der
Kandidat liegt beim Werkzeug, nicht in diesem Repo.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- Wellenlos, Reihenfolge nach dem Drift-Log der Roadmap: `slice-054`, `slice-065` und `slice-066`, `slice-060`,
  `slice-048`, `slice-058`, danach `slice-051` und `slice-056`; daneben `slice-050`.
- Im Umfang späterer Wellen: `slice-052`, `slice-055` (`wave-002-ports`), `slice-053`, `slice-059`
  (`wave-003-persistenz`), `slice-062` (`wave-004-kern`).
- Mit Startbedingung: `slice-049` (Rechtezähler gebaut), `slice-057` (Annahme von
  [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md)), danach `slice-061`; `slice-063`
  (`wave-002-ports` in `done/`).

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- `slice-039` bis `slice-044` liegen in `done/`.
- Pflichtlauf nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b), je
  einmal auf einem frischen Klon von `8e4911d` auf `main` mit dem Commit des Lese-Schritts dieser Closure darauf;
  dieser Commit und alles danach ändern allein Markdown und `.githooks/commit-msg`: `make durchstich` Exit 0 in 42 s,
  `make durchstich-keycloak` Exit 0 in 37 s, `make durchstich-ganzer-weg` Exit 0 in 30 s.
- `make gates` auf demselben Klon: Exit 0 in 27 s, `d-check` 0 Befunde, 24 von 26 Einheiten übernommen, Stempel
  gültig.
- Der dritte Closure-Punkt: Zuordnung oben; der vierte: `589974b`.
- Archiv: `make archive-welle` nahm die sechs Slices der Welle, die wellenlosen `slice-033` bis `slice-035`,
  `slice-037` und `slice-038`, den Plan und 25 Review-Reports nach `done/wave-010-durchstich/archive.zip`. Danach von
  Hand: Kurzfassungen der Reports entfernt, Verweise darauf zeigen auf das Archiv; `Hervorgegangen:` der Kurzfassungen
  gegen das Register abgeglichen; der Umzugs-Stub für den Messbericht in `docs/plan/adr/belege/0023/` entfernt, der
  Verweis dort zeigt auf die Kurzfassung.

## Nachtrag (Gegenlesen)

Gegengelesen von einem anderen Kontext: Review der Closure vom 2026-12-02 (`2026-12-02-wave-010-results.md` unter
`docs/reviews/`), 1 HIGH, 4 MEDIUM, 7 LOW, 2 INFO. Ausgang je Befund:

- **F-1 (HIGH), F-2:** Die Zuordnung oben ist je Punkt am Code nachgezogen. Neu in `CO-008`: R-25 Keycloak-Ziel rechnet
  allein `REALM_ROLE` (`slice-065`, neu), R-26 Pakete ohne Freigabenachweis (`slice-066`, neu), R-27 Typdeklaration
  (`slice-052`), R-28 und R-29 Sollzustand und Auftrag (`slice-060`), R-30 Standard-Rolle (`slice-048`).
  `slice-065` und `slice-066` stehen nach `slice-054` in der Reihenfolge der Roadmap. Die Bedrohung zu R-26 hat ihren
  Ausgang schon: Das Register der Spezifikation führt sie als `THR-006` und `THR-051` mit dem Negativtest `SEC-52`,
  offen bis zum bestandenen Test.
- **F-3:** Träger-Wellen nach den Zeilen der Roadmap berichtigt (Zuordnung oben).
- **F-4:** Stand von [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md): Proposed, vierte
  Fassung `00001cc`; die dritte Nachschau (`e8829dc`) fand 2 HIGH, ihre Lesarten L-1 und L-2 liegen mit Empfehlung beim
  Operator. Die Bedrohung ist offen in `slice-057` und `slice-061`. „Entschieden“ steht oben nicht mehr dort, wo dieses
  HIGH offen ist.
- **F-5:** Auswahlregel des Trigger-Audits: jede ADR, die in `Bezug` oder `Schärft` eine Kennung der Welle nennt (die
  `LH-*` ihrer Slices, ihre Slices, die Welle) oder deren Trigger ein Ergebnis der Welle nennt. Das sind 36 ADRs, 34
  davon `Proposed`; dazu auf Hinweis des Reviews [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
  [ADR-0008](../../adr/0008-generischer-framework-kern.md) und
  [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md). Feststellungen zu den Triggern, die ein Ergebnis der
  Welle nennen:
  - [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md): nicht eingetreten. Der Messbericht
    von `slice-043` weist das Bestimmen betroffener Objekte nicht als Engpass aus, und die Gegenprobe fand in 30 Läufen
    keinen Wert, der vom Neurechnen abweicht.
  - [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
    [ADR-0006](../../adr/0006-transaktionale-outbox.md),
    [ADR-0020](../../adr/0020-persistenz-und-messagingprodukt.md),
    [ADR-0036](../../adr/0036-kafka-als-produkt-des-broker-adapters.md),
    [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md): nicht eingetreten. Die Quote hält, und
    der
    Bericht nennt die Verbindungsquelle als bestimmend, nicht Kettenkopf, Outbox oder Datenbank („Die Kette bindet noch
    nicht“).
  - [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md): nicht eingetreten. Der
    Trigger meint ein Verhalten der gepinnten Keycloak-Version in `PROV-E2E-007`; R-25 ist eine Lücke des Connectors,
    gefunden am Code, nicht in einem Lauf.
  - [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md): nicht eingetreten. Die Welle lief auf drei
    Rechnern mit denselben Pins, und kein Lauf meldet bei gleichem Stand ein anderes Gate-Ergebnis; ein CI-Runner kam
    nicht hinzu.
  - [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md): nicht eingetreten. `ProcessStarter` und
    `ProvisioningWorkPort` sind neu in der Spezifikation; kein Review fand einen Port, den das Gate nicht erkennt.
  - [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md): nicht eingetreten. PostgreSQL- und Keycloak-Adapter sind
    angeschlossen, ohne dass ein Port einen Framework- oder Adaptertyp führt.
  - [ADR-0008](../../adr/0008-generischer-framework-kern.md): nicht eingetreten; `make architecture-check` meldet keine
    Kante vom Kern in ein IAM-Modul.
  - [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): Der Trigger zu Nr. 1 ist
    eingetreten: Die Spezifikation führt keine Stufe „Pull Request“ mehr (`15c7f0f`, Lastenheft 0.93.0 in `80acba0`).
    Die Entscheidung ist bestätigt; die Ausnahme in Nr. 1 ist leer. Der Begründungssatz in `Schärft:` der ADR ist seit
    der Spec-Änderung `7aee545` überholt; die ADR ist Accepted und bleibt. Trigger-Kandidat für eine Folge-ADR: Sobald
    das erste E2E-Target kommt, verlangt Nr. 3 es an jeder Slice-Closure vollständig, und das wird teuer.
  - [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ist Accepted (`33a96bc`); damit ist die Startbedingung
    von `slice-056` erfüllt.
  - Die übrigen ADRs der Menge sind `Proposed`; ihre Trigger nennen kein Ergebnis dieser Welle. Ihre Annahme steht am
    Start der Welle, die sie verlangt.
- **F-6, F-7:** Der `commit-msg`-Hook nimmt allein die Betreffzeilen aus, die git bildet, entfernt Wagenrückläufe vor
  der Schnittlinie und nennt den anderen `core.commentChar` als Grenze. Die Proben stehen in der `state.md` von
  `BEO-ALL/struktur-id-in-commit-message`. `AGENTS.md` §5 Regel 1 und `harness/README.md` §Traceability rules nennen
  den Hook als Durchsetzung; die zwei neuen Regeln in `AGENTS.md` tragen „permanent“ und ihre Durchsetzung.
- **F-8:** Der Beleg bleibt auf `8e4911d`. Der Lauf trägt: Zwischen ihm und dem Closure-Stand ändern sich außer
  Markdown allein `.githooks/commit-msg` und `archive.zip`, und keines davon lesen die drei Targets. Die Form ist als
  Regel nachgezogen (Steering-Loop-Eintrag unten).
- **F-9:** Der Werkzeug-Kandidat hat einen Träger:
  `BEO-ALL/werkzeug-zieht-verweise-der-belege-nicht-nach`.
- **F-10:** Die Notiz nennt `CO-008` als Kennung, nicht über seine Adresse.
- **F-11:** N3 bleibt: [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) ist Accepted, die Begründung wird
  nicht nachgebessert; die Entscheidung deckt Nr. 6. Der `Error` aus der Policy ist offen, als Frage an den Architect:
  ob ein `Error` der Laufzeit als Ausnahme des Adapters nach `SPEC-382` Nr. 1 b) gilt. Heute bricht die Transaktion ab,
  und es wird nichts geschrieben, auch kein Audit.
- **F-12:** Wird [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) abgelehnt oder ersetzt, geht
  R-15 an `slice-059` (`CO-008` §Auflösungs-Trigger).
- **F-13, F-14 (INFO):** ohne Änderung.

**Steering-Loop-Eintrag des Nachtrags:**

- **AGENTS.md** ergänzt: Ein Beleg mit Commit nennt einen Commit auf dem Hauptzweig, nach einem Rebase den Vorgänger
  und den Diff, oder er läuft neu.
  — liegt in `AGENTS.md §6 Minimal Agent Workflow`.
  Auslöser: `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (`slice-001`, `slice-043`, `wave-010-durchstich` — 3×).

## Nachtrag (Nachverifikation)

Nachverifiziert am 2026-12-02 von einem anderen Kontext je Slice: `slice-034`, `slice-035`, `slice-037`, `slice-038`
(Berichte `*-verifikation.md` unter `docs/reviews/`). Ausgang je Befund; HIGH und MEDIUM vollständig, LOW nur, wo er
eine Lücke nennt. Kein Befund ist hier geschlossen; ein Slice in `open/` schließt erst mit seiner Closure. Code weicht
in keinem Befund von der Spezifikation ab, ein Carveout entsteht nicht.

**Träger: Slice in `open/`**

- `slice-034` V-4 (N-L-1 bis N-L-4, N-I-2), V-5; `slice-038` L-4: `slice-100`.
- `slice-035` MEDIUM-1 (Zähler bei nicht auswertbarer Policy), LOW-3, LOW-4: `slice-101`.
- `slice-037` V-2 (Befunde M2 bis M7 und Rest ohne Träger), V-5, V-6: `slice-102`.
- `slice-035` HIGH-1 und `slice-037` V-1 (HIGH; geschlossen ohne Review der Schlussfassung): `slice-103`. Dort auch
  `slice-037` V-4 und `slice-038` V-2: Es fehlt je eine Datei `evidence/` im Register.

**Akzeptiert mit Begründung — Entscheidung beim Operator**

- `slice-034` V-1 (MEDIUM): Die Grenze „gemeinsame Gruppe zweier Mandanten“ steht in `SPEC-501` Nr. 9, in
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h und in der Anwenderdoku;
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) nennt sie als akzeptierte Grenze mit Trigger.
  Offen ist allein, dass die ADR `Proposed` ist und keine Entscheidung des Operators dazu vorliegt. Trigger: Annahme der
  ADR oder Abnahme des Lastenhefts (heute Draft); wer sie nicht trägt, schreibt eine Folge-Fassung.
- `slice-035` MEDIUM-2: Die Ausnahme in
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Entzug, der den Klartext eines
  pseudonymisierten Werts braucht) steht im Lastenheft (Draft) und ist an Wortlaut und Weite geprüft; die Entscheidung
  des Operators vom 2026-12-01 deckt sie nicht. Trigger: Abnahme des Lastenhefts. Die Fassung von
  `slice-101` Punkt 3 schreibt sie weder fort noch zurück.
- `slice-037` V-3 (MEDIUM): Die Abschwächungen von
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) sowie die Voraussetzung „Mandant mit
  Employee Central“ sind Festlegungen der Session, widerrufbar. Trigger: Annahme von
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md), Startbedingung von `wave-006-adapter`. Es
  entscheiden Architect und Operator; vorher entsteht kein Bau auf ihnen.
- `slice-038` L-5: Der Satz zu `blf-policy` in [ADR-0008](../../adr/0008-generischer-framework-kern.md) kam im
  Annahme-Commit nach der Nachprüfung hinzu; die Hard Rule ist nicht verletzt, der geprüfte und der angenommene
  Wortlaut unterscheiden sich um diesen Satz. Entscheidet der Architect, ob das einen Folge-Eintrag braucht.
- `slice-038` L-1: Die Lücke in `AGENTS.md` §3.1 ist zum Teil geschlossen (Absatz zu `verification-metadata.xml`);
  der erste Satz nennt die Build-Konfiguration weiterhin nicht. Rest klein, kein Träger; die nächste Änderung an
  `AGENTS.md` §3.1 zieht ihn nach.

**Beleg nachgetragen, kein Träger nötig**

- `make gates` am Stand der Closure ohne Anker (`slice-034` V-3, `slice-035` LOW-1, `slice-037` V-7,
  `slice-038` L-6): Der Lauf der Welle (Abschnitt Verifikation oben, frischer Klon von `8e4911d`: Exit 0) deckt den
  Stand der vier Slices ab, die nur Markdown ändern; `make docs-check` ist auf den Ständen der Slices grün (eigene
  Läufe der Verifikationen). Die Closure der Slices ist damit belegt, nicht der einzelne Zeitpunkt.
- Kästchen „drei Paarungen“ ungesetzt (`slice-034` V-2, `slice-035` DoD 9, `slice-038` L-2): Die Verifikationen haben
  sie geprüft; die Register-Glieder tragen, die Anker-Glieder sind teils leer wahr (kein `liegt in`). Die Archive sind
  eingefroren, das Kästchen bleibt.
- Plan-Tabelle neben dem Code (`slice-035` LOW-2, `slice-038` L-3): kein Träger, die Beobachtung
  `BEO-ALL/plan-tabelle-neben-dem-code` zählt sie.
- `slice-038` V-1 (MEDIUM): Der Ausgang „entfallen“ des Risikos trägt nicht. Berichtigt auf *eingetreten*:
  [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) (Proposed) löst Stellen von
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) und
  [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md) ab und ist der Träger. Hinweis an den Architect: Der Trigger
  zu Detekt trat in `wave-001-geruest-und-gates` ein (gebaut ist Detekt, die ADR nennt Konsist); ob dafür eine
  Folge-ADR nötig ist, entscheidet er.
- `slice-038` I-4: [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) und
  [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) stehen in keinem Trigger-Audit der Welle; `slice-121`
  liest die Trigger am Stand 2026-12-03, offene Messungen: `wave-008-release`.
