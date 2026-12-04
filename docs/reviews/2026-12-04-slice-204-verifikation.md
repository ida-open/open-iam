# Review-Report: slice-204 — Verifikation (Modul 11) — 2026-12-04

**Review-Art:** Verifikation (Modul 11): DoD- und Entscheidungs-Konformität, Plan gegen Code. Es ist weder eine
Diff-Review noch eine Validierung.

**Gegenstand:** `slice-204` auf `origin/main` `c82fd7c5`. Das ist der Stand nach der Nacharbeit. Geprüft wurde der Plan
nach dem Titelwechsel auf `resumeTarget`, `releasableTargets` und `confirmAccountRelease`.

**Maschine:** w1 — andere Maschine als der Bauer (w3).

**Skill:** Der Verifier-Typ hat keinen eigenen Skill. Die Review-Findings F-1 bis F-15 aus `.harness/skills/reviewer.md`
@ Version 10 sind Eingang.
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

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

- Plan `slice-204` (§1 bis §4, §6). Dazu `slice-205` und `wave-002-ports`.
- Lastenheft zuerst: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) (Kriterium a),
  c), d)). Dazu [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) über die Plan-Verweise.
- [SPEC-483](../../spec/specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 1, 5, 6, 7, 9, 10. Dazu
  [SPEC-119](../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3,
  [SPEC-348](../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 1 bis 4,
  [SPEC-126](../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
  [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) i).
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`), `AGENTS.md` §3.2, §3.6, §3.7,
  §3.8, §4, §6.
- Review-Report `slice-204` (0 HIGH, 6 MEDIUM, 7 LOW, 2 INFO). Er steht auf HEAD `9b09a973`. Für die Nacharbeit gibt es
  keinen `-r2`.
- Die Behauptungen von w3: `make gates` grün in 67 s, Durchstiche Exit 0 auf `9b09a973`.

**Eigener Lauf.** Ich arbeitete in einem Wegwerf-Worktree auf `c82fd7c5`, mit Verknüpfung `tools` und kopiertem `bin`.
Ich fuhr nur `bash tools/repo/gradle.sh test`, ohne Filter, allein. Es lief kein Docker und kein `make gates`.

- **Ausgangslage:** `BUILD SUCCESSFUL`.
  - 41 von 44 Einheiten wurden übernommen. `test-open-iam-testing-jdk21` gehört dazu: Der eingecheckte Stempel passt zum
    Eingang.
  - Die Stichprobe `test-open-iam-testing-jdk25` und `test-blf-engine-jdk21` lief mit PASS. Das stützt `AGENTS.md` §3.8.
- **Mutationen:** je eine Änderung am Double, danach zurückgesetzt. Rot heißt, `ContractGateTest` „jeder Fall besteht“
  schlug an.

| Nr. | Änderung | Ergebnis |
|---|---|---|
| M1 | `resumeTarget`: überholter Auftrag aus der Menge ausgelassen | rot |
| M2 | `releasableTargets`: für die eigene Person eine leere Liste | rot |
| M3 | `confirmAccountRelease`: schreibt die Freigabe des letzten genannten Ziels nicht | rot |
| M4 | Berechtigung nach Existenz, in `releasableTargets` und `confirmAccountRelease` | rot |
| M5 | `resumeTarget`: Zähler der lesenden Wiederholungen bleibt bei der Aufnahme (`readRetries` nicht zurückgesetzt, `attempts` schon) | rot |
| M6 | `confirmAccountRelease`: entfernt das Paar des freigegebenen Ziels | grün, überlebt (V-4) |

Der Hauptbaum ist unverändert. Der Worktree ist entfernt. Es gibt keinen Commit und keinen Push.

**Zähler.** `BatchDefect` führt 31 Verletzungen, `ReleaseDefect` 47. Die Zahl „28 und 43“ stammt aus dem Review-Stand.
Die „71“ steht in keinem Dokument, also gilt `AGENTS.md` §4.

**Nachtrag (nach dem Lauf, Stand `e399d130` und `eedf5d53` auf `main`).**

- V-1 ist erledigt: `slice-205` führt die Fragen als Nr. 11 bis 20 (`e399d130`).
- V-2 ist erledigt: `slice-220` ist als Träger von `InventoryPort` angelegt (`e399d130`).
- V-5: Die Durchstiche liefen von w1 auf `main` `eedf5d53`, je Exit 0. Dieser Stand enthält die Nacharbeit.

Die Findings unten bleiben im Wortlaut des Laufs.

---

## Konformität je DoD-Zeile

Ich habe jede DoD-Zeile mit den Listen „Benannt statt gebaut“ und „Ausdrücklich NICHT“ verglichen. Keine Zeile sagt zu,
was dort steht. `InventoryPort` hat kein Kästchen.

| DoD-Zeile | Stand |
|---|---|
| 1 Sammel-Wiederaufnahme | Das Gate ist grün, und die Verletzungen färben genau ihre Szenarien. Vermerke und Lesarten sind benannt. Die Sicht von `POR-SC-09` auf „betrifft“ ist unvollständig (V-6). |
| 2 Freigabe zum Löschen | Wie Zeile 1. Die Zusage „ändert Ziele, Aufträge und Paare nicht“ ist für Ziele und Paare ohne Fall und ohne Vermerk (V-4). |
| `make gates` grün | Nicht bestätigt. Die Ausgabe liegt nicht vor, und ich habe nicht gefahren (V-5). |
| Review-Report liegt vor | Der Report liegt vor, er ist merge-blockierend. Von F-1 bis F-15 sind F-2 und F-3 nicht behoben. Die Nacharbeit hat keinen Re-Review (V-9). |
| Doku-Update | Erfüllt. `harness/README.md` und `bauen-und-testen.md` nennen dieselben Grenzen (F-12 behoben). Beide tragen `slice-205` als Träger für `ACCOUNT_RELEASE_INVALID`, den es dort nicht gibt (V-1). |
| Closure-Notiz, Register, Risiken §6 | Offen bis zur Closure. Die Häkchen bleiben offen. |

## Review-Findings (F-1 bis F-15)

| Stand | Findings |
|---|---|
| behoben | F-1, F-4 bis F-11, F-13. Dazu ein Katalog-Eintrag je Nacharbeit. |
| dokumentiert, nicht geändert | F-14, F-15 (INFO). Die Probe M3 ist im Plan erklärt, das Orakel von `invalid` ist unverändert. |
| offen | F-2 (V-1), F-3 teilweise (V-2, V-3). |

## Architect-Fragen 10 bis 19

Die Fragen stehen in §3 des Plans. Kein Fall legt eine Lesart als Wahrheit fest. Die Teil-Vermerke nennen jede Lesart.
Geprüft habe ich:

- **Frage 10, 12, 19:** Vermerk in `POR-SC-08` bzw. `NO_RESTRICTED` in `POR-SC-12` und `-15`.
- **Frage 11 und 14:** Die Fälle vergleichen `items` als Menge und nehmen `version` nicht in die Prüfung.
- **Frage 13:** Die Bedingung wird nur mit Auftrag geprüft.
- **Frage 15, 16, 18:** Kein Fall bestätigt zweimal, nennt doppelte Kennungen oder fährt `PLANNED`.
- **Frage 17:** Die Textordnung `t-1`, `t-10`, `t-2` ist die wörtliche Lesart von „aufsteigend nach `targetId`“.

Eine Lesart fehlt: `confirmedBy` (V-8).

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `slice-205` nimmt die Fragen 10 bis 19 nicht an. Seine Nr. 10 ist eine andere Frage, nämlich die übrigen Zeilen aus `slice-195`. Seine Frage 6 nennt `ACCOUNT_RELEASE_INVALID` nicht. Sein §1 schließt `resumeTarget`, `releasableTargets` und `confirmAccountRelease` aus und verweist für gefundene Lücken auf §7 von `slice-204`. Dort stehen sie nicht, sie stehen in §3. `harness/README.md` und `bauen-und-testen.md` nennen `slice-205` als Träger. Das ist Review-F-2, unverändert. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` (der Folge-Slice nimmt den Punkt an); Plan §3 „Benannt statt gebaut“ | `slice-205-…md` · „Fehlercodes … `PROVISIONING_RESUME_REJECTED`“ (§1, Nr. 6) | ja — `grep` nach `ACCOUNT_RELEASE` in `slice-205` ist leer | Träger ohne Aufnahme |
| V-2 | MEDIUM | Der Träger von `InventoryPort` ist eine Datei, die es nicht gibt. In `open/` und `next/` liegt kein Slice dafür, und `wave-002-ports` führt keinen. Die Welle sagt „geht `slice-147` voraus, damit die geschlossene Liste keinen Port ohne Fall führt“, aber der Port hat keinen Fall und keinen Träger. `harness/README.md` und `bauen-und-testen.md` nennen als Anleger den Planner, der Plan nennt w1. Das ist Review-F-3. | Plan §3 „Benannt statt gebaut“; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3; `AGENTS.md` §4 | `harness/README.md` · „der Folge-Slice, den der Planner nach der Zerlegung von `slice-204` anlegt“ | ja — `ls docs/plan/planning/{open,next}` | Träger ohne Datei |
| V-3 | LOW | Der Titel im Plan nennt den Gegenstand, der Dateiname und die Welle nicht. Der Dateiname trägt `szenarien-von-inventoryport-und-den-uebrigen-operationen-…`. Die Zeile von `slice-204` in `wave-002-ports` und der Absatz zu `slice-195` nennen `InventoryPort` als Gegenstand. Landet der Slice so in `done/`, nennt sein Name Szenarien, die es nicht gibt. | Review-F-3; Plan §1 | `wave-002-ports.md` · „Szenarien von `InventoryPort` und den übrigen Operationen“ (Zeile von `slice-204`) | ja — Dateiname gegen Titel | Name verspricht Ungebautes |
| V-4 | MEDIUM | Die Zusage „ändert Ziele, Aufträge und Paare nicht“ (Plan §3, Zeile `POR-SC-13`; [SPEC-483](../../spec/specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 9 e)) hat für Ziele und Paare weder einen Fall noch einen Vermerk. M6 überlebt. Die Liste nach dem Bestätigen liest kein Fall, weil Frage 15 offen ist. Das Paar ist über den Port nicht beobachtbar. Der Vermerk von `POR-SC-13` nennt die Lücke nicht. Die DoD sagt „je Zusage mindestens eine Verletzung“ und „was ein Szenario nicht prüft, steht als Teil-Vermerk“. | DoD §2 Zeile 2; Plan §3 „Gegenbeispiel je Zusage“ | `ProvisioningOrderContract.kt` · `ContractCase("POR-SC-13"`; `MemoryAccountRelease.kt` · `confirmed` | ja — M6 | Zusage ohne Fall und ohne Vermerk |
| V-5 | MEDIUM | Die Belege der Sensoren sind Behauptung. Eine Datei mit Durchstich-Ausgabe oder Gate-Ausgabe gibt es nicht. Der Nachweis „Exit 0 auf `9b09a973`“ und „grün in 67 s“ stammt nur aus der Meldung von w3. Ich habe beide nicht gefahren, weil der Auftrag Docker und `make gates` ausschließt. Die Abdeckung habe ich geprüft: `9b09a973` ist Vorgänger von `c82fd7c5` und liegt auf `main`. Bis `c82fd7c5` ändert sich außerhalb von `docs/`, `harness/README.md` und `stempel/` nur Kotlin in `blf-testing` und `open-iam-testing`. Nur `open-iam-testing` hängt von `blf-testing` ab, kein Durchstich-Modul hängt von beiden ab. Darin stecken auch Commits von `slice-183`. Belegform nach `AGENTS.md` §6 ist damit erfüllt, die Ausgabe fehlt. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 | `git diff --stat 9b09a973..c82fd7c5`; `settings.gradle.kts` | ja — `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, `make gates` auf `c82fd7c5` | Behauptung ohne Bestätigung |
| V-6 | LOW | Der Vermerk von `POR-SC-09` nennt nicht, dass „betrifft“ in `SPEC-119` Nr. 3 e) mehr umfasst als das Quellobjekt (jede Identität des Paars, deren Konto oder Zuordnung der Auftrag ändert). `OrderSeed` kennt nur `subjectId`. | `SPEC-119` Nr. 3 e); `SPEC-348` Nr. 6 | `ProvisioningOrderContract.kt` · „ohne die Personen beim Anlegen (subjectPersonIds)“ | nein | Teil-Vermerk unvollständig |
| V-7 | LOW | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), `SPEC-363`, `SPEC-364` und `SPEC-366` stehen im Plan als Bezug und in den Commit-Nachrichten, doch der Slice liefert nichts davon. Das Lastenheft-Kriterium betrifft die Bestandsaufnahme, und `InventoryPort` ist ausgeschlossen. Eine Rückverfolgung würde [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) diesem Slice zuordnen. | `AGENTS.md` §5 (Bezug sagt, was berührt ist); Plan „Bezug“ und „Berührte Spec-Stellen“ | `slice-204-…md` · „[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)“, „SPEC-363 · SPEC-364 · SPEC-366“ | ja — `make doc-trace` | Bezug ohne Lieferung |
| V-8 | LOW | `ReleaseRecord.confirmedBy` ist im Fall die `principalId` des Aufrufers, ohne Issuer und ohne Identität. `SPEC-483` Nr. 9 d) nennt den Typ nicht. Weder Frage noch Vermerk führt diese Lesart. | Plan §3 „Die Fälle halten diese Lesarten nicht als Wahrheit fest“ | `AccountReleaseScenarios.kt` · `ReleaseRecord(basis, r.run.caller.name, FIXED_NOW)` | ja — `MemoryAccountRelease.record` auf `identityId` ändern | Lesart im Fall statt Frage |
| V-9 | INFO | Die Nacharbeit hat keinen Re-Review. Der Report steht auf `9b09a973` und ist als merge-blockierend geführt. Die Nacharbeit änderte 705c10ec bis c82fd7c5 (Szenarien, Doubles, Katalog, Plan, Doku). | `AGENTS.md` §6 | `docs/reviews/2026-12-04-slice-204-review.md` · „HEAD `9b09a973`“ | nein | Review nicht auf dem verifizierten Stand |
| V-10 | INFO | Zu den Codes, die `ErrorCode` nicht führt, obwohl sie `spec/specification.md` (HTTP 409) listet. Der Plan behandelt sie über Teil-Vermerke, der Träger fehlt für `ACCOUNT_RELEASE_INVALID` (V-1). Das Orakel von `invalid` akzeptiert jeden Code außerhalb der fünf, auch `PERSISTENCE_UNAVAILABLE` und `SCHEMA_VALIDATION_FAILED`; der Vermerk von `POR-SC-14` benennt das. Das ist Review-F-15, unverändert. | Review-F-15; `SPEC-483` Nr. 7 | `AccountReleaseScenarios.kt` · `OTHER_CODES` | nein | Orakel schwächer als Spezifikation |
| V-11 | INFO | Die Probe M3 des Plans ist als überlebend dokumentiert und erklärt (Review-F-14). Ich habe sie nicht erneut gefahren. | Review-F-14 | Plan §3, „M3“ | ja — Wiederholung mit `REPLAY_RERUNS` | Mutationsprobe ohne Nachprobe |
| V-12 | INFO | `wave-002-ports` ordnet `slice-204` hinter `slice-199` bis `-202`, alle in `open/`. Der Start-Trigger in §4 nennt nur `slice-195` und keinen Slice in `in-progress/`, der dieselben Dateien ändert. Der Trigger ist erfüllt, die Welle sagt eine strengere Ordnung. | Plan §4; `wave-002-ports` Abschnitt Reihenfolge | `wave-002-ports.md` · „`slice-204` folgt `slice-195` und den Slices …“ | nein | Reihenfolge der Welle gegen Trigger |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) gegen die Szenarien | geprüft, Befund V-7 (Bezug) |
| `POR-SC-07` bis `-16` gegen `SPEC-483` Nr. 6, 9, 10, `SPEC-119` Nr. 3 d) bis f), `SPEC-348`, `SPEC-443` | geprüft, Lesarten gekennzeichnet, Befunde V-4, V-6, V-8 |
| Teil-Vermerk von `POR-SC-04` (F-1) | geprüft, behoben |
| Katalog der Verletzungen (Mengengleichheit, `SHARED_BETWEEN_OPERATIONS`) | Gate grün auf `c82fd7c5`, ohne Befund |
| Mutationen M1 bis M5 | alle rot, Gate trägt Mandantenfilter, Zähler, eigene Person, Berechtigung vor Existenz und Auslassen |
| `harness/README.md` und `bauen-und-testen.md` | gleiche Grenzen, keine Zahl aus dem Bestand (`AGENTS.md` §4) |
| `AGENTS.md` §3.2 Suppression im Diff nach `9b09a973` | `@Suppress`, `@SuppressWarnings`, `noqa`: keine Treffer |
| `AGENTS.md` §3.6 Gates nicht gelockert | Der Diff berührt weder `tools/`, `gradle/`, `build-logic/` noch `.githooks/` |
| `AGENTS.md` §3.7 Kommentare in Szenarien und Katalog | geprüft, ohne Befund (Konjunktiv und Chronik fehlen) |
| `AGENTS.md` §3.8 Stempel nicht von Hand | Einheit übernommen, Stichprobe mit PASS |
| Kotlin-Zeilenlänge | Eine Zeile in `ResumeTargetScenarios.kt` hat 122 Zeichen. Eine Regel für Kotlin habe ich nicht gefunden, das Doku-Gate gilt für Markdown. |
| Durchstich-Beleg gegen Abdeckung | geprüft, Befund V-5 (Ausgabe fehlt) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 4 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Träger ohne Aufnahme · Träger ohne Datei · Name verspricht Ungebautes · Zusage ohne
Fall und ohne Vermerk · Behauptung ohne Bestätigung · Teil-Vermerk unvollständig · Bezug ohne Lieferung · Lesart im
Fall statt Frage · Review nicht auf dem verifizierten Stand · Orakel schwächer als Spezifikation · Mutationsprobe ohne
Nachprobe · Reihenfolge der Welle gegen Trigger

## Verdikt

**Merge-blockierend:** ja. Die Closure ist nicht zulässig, bis V-1, V-2, V-4 und V-5 geschlossen sind. Stand nach dem
Nachtrag oben: V-1, V-2 und V-5 sind erledigt, V-4 ist offen.

**Übergabe an den Planner:**

- **V-1:** Die Fragen 10 bis 19 sind in `slice-205` aufzunehmen, mit eigener Nummerierung oder Verweis.
  `ACCOUNT_RELEASE_INVALID` kommt in Frage 6, und die Zeile zu `slice-204` in §1 und §7 wird angepasst. Erst danach
  stimmt der Träger in `harness/README.md` und `bauen-und-testen.md`.
- **V-2 und V-3:** Der Folge-Slice für `InventoryPort` (Nummer ab 206) ist anzulegen und in `wave-002-ports` zu führen.
  Danach sind Dateiname und Wellen-Zeile von `slice-204` auf den tatsächlichen Gegenstand umzustellen. Das ist ein
  `git mv` ohne Inhaltsänderung (`AGENTS.md` §3.3).
- **V-7:** Bezug und Spec-Stellen von `slice-204` sind auf das zu kürzen, was geliefert ist.

**Übergabe an den Implementer (w3):**

- **V-4:** Die Zusage für Ziele und Paare ist als Vermerk zu `POR-SC-13` zu ergänzen oder an Frage 15 zu hängen, und die
  Zusage in §3 gleich zu formulieren.
- **V-8:** `confirmedBy` ist als Lesart zu führen.
- **V-6:** Der Vermerk von `POR-SC-09` ist zu ergänzen.

**V-5** blieb offen, bis `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` und `make gates`
mit Ausgabe auf `c82fd7c5` oder einem Nachfolger vorlagen, der außerhalb von `docs/`, `spec/`, `stempel/` und Markdown
nichts ändert; die Durchstiche liegen nun vor (Nachtrag).

Der DoD-Stand ist: Zeile 1 und 2 sind bis auf V-4 und V-6 erfüllt, Zeile 3 und 4 sind offen, Zeile 5 ist erfüllt. Die
Häkchen bleiben bis zur Closure offen.

**Übergabe (Format):** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieser Skill, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht. Der Report ersetzt keine
Verifikation — DoD-/Spec-Konformität prüft der Verifier separat
(Modul 11; anderes Prüf-Artefakt, anderer Eingabe-Kontext).
