# Verifikation zu slice-321 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation; Plan gegen Code.

**Gegenstand:** `slice-321`, Zweig `slice-321`. Verifizierter Stand `82e29d797`: der Merge `440765859` von `main`
(`1b8d90801`) in den Zweig und ein Stempel-Commit dieses Laufs. Diff des Slice gegen `main`:
`git diff 1b8d90801 82e29d797`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

- Plan `slice-321` §1 bis §6: DoD, Fall- und Mutationstabellen, Entscheidung zum gelöschten `x`, Träger zu F-7.
- Reviews `2026-12-11-slice-321-code.md` (F-1 bis F-9, F-9 an den Verifier) und `2026-12-11-slice-321-code-r2.md`
  (N-1 bis N-5); danach `50b4786f6` und `263b62b5b` (N-1, N-3 bis N-5), `0e73fa38e` (N-2 in slice-322).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- `SPEC-386` Nr. 2, Nr. 4 d) und e), Nr. 5, Nr. 6; `SPEC-440` Nr. 2 e) und Nr. 5 a) bis n); `SPEC-441`; `SPEC-125`
  b) und c); `SPEC-460` Nr. 3 c); E2E-060.
- slice-322 §1 und §2, `wave-004-kern` §5, Zeile `wave-005-iam` und Drift-Log der Roadmap,
  `harness/sensors/durchstich.md`.
- AGENTS.md §3.2, §3.7, §3.8, §4, §6.
- Sensor-Belege des Implementers: Mutationsprotokolle in Plan §3 (Wegwerfkopien auf `7c4ff35d5`, `da9f44b27`,
  `50b4786f6`), Stempel-Commits `913d42026`, `533a2d17a` und `2492b7cc7`. Die Gate- und Durchstich-Läufe unten hat der
  Verifier selbst gefahren.

---

## Eigene Läufe

Strikt nacheinander, jeder mit `systemd-run --user --scope -p MemoryMax=12G`. Vor jedem Durchstich zeigte `docker ps`
nur die Registry von k3d. Nach jedem Lauf hatte das Skript seine Container selbst entfernt.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `440765859` | 0 | 80 s | — | `test-referenzanwendung-jdk21`/`-jdk25` gelaufen PASS mit neuem Hash (Merge von `main`); Stempel als `82e29d797` committet |
| `make gates` | `82e29d797` | 0 | 73 s | — | 46 Einheiten übernommen, Stichprobe zwei Einheiten PASS, kein Diff unter `stempel/`; `contract-test` 556 PASS; `solid-check` 0 Befunde; `coverage-check` 22 Module, 0 unter der Untergrenze; `stempel-check` gültig |
| `make durchstich` | `82e29d797` | 0 | 516 s | `durchstichTest` 378, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | `MutationRightsPostgresTest` 16 von 16, darunter die sechs neuen Fälle |
| `make durchstich-keycloak` | `82e29d797` | 0 | 66 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `82e29d797` | 0 | 51 s | `ganzerWegTest` 1, 0/0/0 | |

Die Fallzahlen stammen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`, nach dem jeweiligen Lauf
neu geschrieben. Der Slice ändert Kotlin-Hauptquelltext in `blf-engine` und `blf-policy`; der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist damit Pflicht, und die
drei Läufe oben sind dieser Beleg.

Die sechs neuen Fälle in `MutationRightsPostgresTest` sind grün: Anlegen einer Relation an eine andere Identität
bzw. an die eigene, Entfernen einer Relation an eine andere Identität bzw. mit Wegfall eines Verbots des Handelnden,
Löschen ohne Weg zum Handelnden bzw. mit Verbot des Handelnden.

**Untergrenzen:** `git diff 1b8d90801 82e29d797` berührt weder `tools/` noch die Build-Konfiguration; keine Untergrenze
ist geändert, keine gesenkt.

### Mutationsproben

Wegwerfkopie: `git clone` des Arbeitsbaums nach `scratchpad/wk321`, Stand `82e29d797`, Verknüpfung
`.harness/state/tools`. Je Probe eine Ersetzung, dann allein der Test-Task des Moduls mit Testfilter über den
Gradle-Wrapper mit den gepinnten JDKs, offline, `MemoryMax=6G`, nacheinander, danach `git checkout`. Unmutiert:
`ObjectMutationCommandRightsTest` 14 von 14 grün. D1 lief als `tools/repo/durchstich.sh` in der Kopie mit eigenem
Compose-Projekt, nachdem eine fremde Keycloak-Umgebung beendet war (8 min gewartet).
Die Kopie ist nach dem Lauf entfernt.

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V1 | `ObjectComponent.delete` | an den Guard allein die ausgehenden Relationen des gelöschten Objekts | rot: »Löschen prüft das Objekt und alle entfernten Relationen …« |
| V2 | `EngineObjectWriter.prepareDeletion` | eingehende Relationsarten nur mit `removedWithTarget` | rot: »Löschen ist erhöhend mit rechterelevantem Attribut oder deklarierter …« |
| V3 | `ObjectComponent.delete` | `rightsChange` allein am Löschereignis, nicht an den Relationsereignissen | rot: »Löschen prüft das Objekt und alle entfernten Relationen …« |
| V4 | `ObjectMutationRights.prepare` | `relationTypes.all` statt `any` | rot: Sperrwahl Löschen und vier Reihenfolgefälle |
| V5 | `ObjectComponent.plannedMutation` | Vorbereitung im Bereich der Installation statt des Mandanten | rot: sieben Fälle |
| S-M21 | `ObjectComponent.deleteRelation` | Rechteprüfung entfällt | rot: Abweisung, Reihenfolge, Wiederholung, Rückfall, Delta |
| S-M22 | `ObjectComponent.createRelation` | Prüfung auch ohne Änderung | rot: »eine bestehende Relation anzulegen prüft nicht« |
| S-M34 | `ObjectComponent.checkRights` | ohne gebundene Prüfung kein `checkActiveModel` | rot: »ohne gebundene Prüfung weist ein aktives Modell die drei Operationen ab« |
| S-R3 | `MutationModelComparison`, `outside` | allein angelegte Objekte | rot: beide Fälle zum gelöschten `x` (`:blf-policy:test`) |
| S-X3 | `MutationModelComparison`, Ziel-Schleife | `typed` statt `typed - outside` | rot: »gelöschtes Objekt zählt auch als Ziel nicht als x« |
| D1 | `ObjectMutationRights.prepareRelation` | Relationsbefehle sperren stets `SHARED` (`make durchstich` in der Kopie) | rot, Exit 1, 553 s: 2 von 378 — »Anlegen einer Relation an eine andere Identität gelingt …«, »Entfernen einer Relation an eine andere Identität gelingt …« (Zähler nicht erhöht) |

V1 bis V5 und D1 sind eigene Proben ohne Gegenstück in Plan §3. S-M21, S-M22, S-M34, S-R3 und S-X3 wiederholen M21, M22,
M34, R3 und X3 des Implementers als Stichprobe; jede wird rot wie in §3 berichtet.

## Was der Diff ändert

`git diff 1b8d90801 82e29d797` ohne Reviews und Stempel: `EngineObjectWriter`, `ObjectComponent`,
`ObjectMutationRights` (`blf-engine`), ein KDoc in `MutationModelComparison` (`blf-policy`); die Testklassen
`ObjectMutationCommandRightsTest` (neu, 14 Fälle) und `MutationModelComparisonTest` (zwei neue Fälle); im Durchstich
`MutationRightsFixture`, `MutationRightsModel` und `MutationRightsPostgresTest` (sechs neue Fälle); `SPEC-386` Nr. 4 e)
und eine Historie-Zeile; `harness/sensors/durchstich.md`; Plan, slice-322, `wave-004-kern` und Roadmap.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 Sperrwahl `ADVANCE`/`SHARED` aus Modell, Regelständen und Lesewegen; Fälle in `blf-engine`, rot unter konstantem Modus und Wegfall einer Quelle | erfüllt | »eine Relation eines Wegs oder Lesewegs macht den Relationsbefehl zum erhöhenden«, »Löschen ist erhöhend …«, »die Sperrwahl liest allein im Bereich des Mandanten«. M01 bis M10 laut §3; dazu eigene Proben V2 (eingehende Deklarationen) und V4 (Quantor) rot |
| 2 Reihenfolge nach `SPEC-440` Nr. 5 mit `RightsChangeGuard`; Abweisung nach `SPEC-386` Nr. 5 ohne Teilmutation, Audit getrennt; Rechteprüfung erreicht keine Abweisung der Versions- oder Wächterprüfung | erfüllt | Reihenfolgefall je Operation (`opening + writing`), »veraltete Version endet vor der Rechteprüfung«, »Abweisung des MutationGuard endet vor der Rechteprüfung«, »Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit« (Objekte, Relationen, Outbox, Aufzeichnung, Teilnehmer unverändert; Audit in eigener Transaktion mit geteilter Sperre). `ObjectMutationRights.check` wirft jeden Code der Entscheidung gleich (`rejection.of(decision.code, …)`); `POLICY_UNAVAILABLE` im Rückfall hält »ohne gebundene Prüfung …«. Eigene Probe V5 und S-M21 rot |
| 3 `make durchstich`: je Operation zulässig mit Objekt bzw. Relation, Outbox und Audit, bei den Relationsbefehlen mit Aufträgen; abgewiesen zu eigenen Gunsten mit unverändertem Bestand und Audit `REJECTED`, darunter Entfernen einer Relation mit Wegfall eines Verbots | erfüllt | eigener Lauf, sechs Fälle grün; Zähler +1, Outbox neu, Aufzeichnung neu, Aufträge an beiden Relationsbefehlen; abgewiesene Fälle vergleichen den ganzen Bestand (`Holdings`) vor und nach. F-9 unten |
| `make gates` grün | erfüllt | eigene Läufe auf `440765859` und `82e29d797` |
| Review | erfüllt | Code-Review und Nachschau r2; deren Merge-blockierende Befunde N-1 bis N-3 sind behoben (unten) |
| Doku-Update bei öffentlichem Vertrag | erfüllt | Kein öffentlicher Port ändert seine Signatur; `SPEC-386` Nr. 4 e) präzisiert, `harness/sensors/durchstich.md` beschreibt die sechs Fälle, Zeile `make durchstich` in `harness/README.md` bindet [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten; Auflagen A-1 bis A-4 |

### F-9 — Liefer-Punkt 3 nach der Angleichung, Löschfall ohne Auftrag

Der Löschfall im Durchstich belegt keinen Auftrag (`assertChanged(…, jobs = false)`); Liefer-Punkt 3 nimmt das Löschen
mit Verweis auf §3 aus. Die Begründung in §3 trägt:

- Ein berechneter Wert liest über `attr` mit `path` allein vorwärts (`SPEC-460` Nr. 3 c)). Ein anderes Objekt erreicht
  das gelöschte also nur über eine eigene Relation, die am gelöschten Objekt eingeht.
- Eine eingehende Referenz weist das Löschen mit `OBJECT_REFERENCED` ab (`SPEC-125` b)). Ausgenommen sind
  `identity_manager`, `identity_responsible` und `account_of`. Sie enden an einer Identität, und eine Identität weist
  `delete` unter aktivem Modell vorher mit `POLICY_UNAVAILABLE` ab (§3 Schritt 4; Träger `wave-005-iam`). Ein Typmodul
  der Anwendung kann `removedWithTarget` nicht deklarieren (E2E-060).
- Das gelöschte Objekt selbst bekommt keinen Auftrag.

Unter aktivem Modell kann ein zulässiges Löschen also keinen Recalculation-Auftrag erzeugen. Die Angleichung beschreibt
das Verhalten der Spezifikation, sie lässt keine Zusage fallen. Der Liefer-Punkt bleibt bei Relation, Outbox, Audit und
Rechtezähler vollständig belegt: Im Löschfall geht die ausgehende Relation mit dem Objekt, Zähler +1 belegt
`ADVANCE`, und beide Auditaktionen stehen auf `EXECUTED`. Ohne Befund.

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger.** Keine DoD-Zeile verspricht etwas, das §1 ausschließt.
Gruppe, Vorgesetzte, Abteilung, zweiter Principal und Dienstidentität sagt keine DoD-Zeile zu; Liefer-Punkt 3 nennt nur
die Relation eines Wegs. Teilnehmerpflichtige Typen, Organisationsbefehle, `IdentityPort.create` und die
Prozessbefehle tauchen in der DoD nicht auf. Der Löschfall der DoD trifft ein Objekt des Prüftyps, nicht eine Identität.
Die Grenze aus slice-291 (eingebettete Relationen am Objektbefehl) bleibt unberührt. Es gibt drei Liefer-Punkte.

## Entscheidungs-Konformität

| Entscheidung / Stelle | Code |
|---|---|
| `SPEC-386` Nr. 6, Sperrwahl vorab aus Deklarationen | `prepareDeletion` nimmt die aus- und eingehenden deklarierten Relationsarten des Typs (`relationDefinitions`, `deletionDeclarations`) und jedes gezählte Attribut des Typs; `prepareRelation` allein die Relationsart. Beide prüfen den Mandantenbereich. Die Vorbereitung läuft in einer Lesetransaktion des Mandanten vor jedem Versuch (`plannedMutation`); `verify` vergleicht nach der Sperre die Stände (unverändertes `executePrepared` aus slice-291) |
| `SPEC-440` Nr. 5 a) bis n), Reihenfolge | Zähler im vorbereiteten Modus, Mandant, Teilnehmersperre, Principal, `RightsChangeGuard.open` vor dem ersten Lesen (`commandAccess`, unverändert, dieselbe Folge wie in `ObjectMutationRightsOrderTest`); Version g), Referenzen h), `MutationGuard` i) vor `check` k); Schreiben l) mit `checked.write`; `deletionCleanup.remove` nach `check` |
| `SPEC-440` Nr. 5 c), Wiederholung | `plannedMutation` liest `Replayed` über das `readReplay` der Operation; der Wiederholungsfall hält alle drei Operationen ohne zweite Prüfung oder Wirkung |
| `SPEC-440` Nr. 5 k), Delta | Löschen: Objekt mit Vorherbild ohne Nachherbild, alle entfernten Relationen ein- und ausgehend mit Ruhenszustand; `createRelation`: neue Relation ab Quelle; `deleteRelation`: entfernte Relation mit Ruhenszustand. V1 rot |
| `SPEC-440` Nr. 2 e) | `createRelation` ohne Änderung prüft nicht (S-M22 rot) |
| `SPEC-386` Nr. 4 e), präzisiert | `outside` umfasst angelegte und gelöschte Objekte, in Quell- und Ziel-Schleife (S-R3, S-X3 rot). Die Präzisierung erweitert nicht: An einem gelöschten Objekt kann nach `SPEC-125` d) und `SPEC-126` kein Recht gewonnen und kein Verbot mehr wirksam werden. Die Decken-Regel ist eingehalten, Text und Historie-Zeile nennen keine ADR und keinen Slice |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) | unverändert; der Vergleich vorher/nachher bleibt, die Menge der `x` legt die Spezifikation fest |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) | eine `UnitOfWork` je Versuch; Abweisung rollt zurück, Audit in eigener Transaktion |
| Rückfallstufe | Ohne gebundene `ObjectMutationRights` ist `prepared` `null`; `checkRights` ruft dann `checkActiveModel` (S-M34 rot). Mit gebundener Prüfung ist `prepared` nie `null`. Teilnehmerpflichtige Typen weist `delete` vor der Prüfung ab |
| AGENTS.md §3.2 | kein `@Suppress`/`@SuppressWarnings` im Diff |
| AGENTS.md §3.7 | N-1 (Konjunktiv) und N-3 (KDoc von `prepare`) behoben: Das KDoc nennt die gezählten Attribute samt Eingaben der Abbildungen und Regeln, die ein gezähltes Attribut schreiben, und deckt damit den Code |
| AGENTS.md §3.8 | Stempel nur in Stempel-Commits (`913d42026`, `533a2d17a`, `2492b7cc7`, `82e29d797`); der zweite Gate-Lauf schreibt nichts fort |
| AGENTS.md §4 | `harness/sensors/durchstich.md` beschreibt die sechs Fälle wie im Test: zulässig mit Zähler, Outbox, Aufzeichnung und Audit `EXECUTED`, Aufträge nur an den Relationsbefehlen; abgewiesen mit unverändertem Bestand |
| AGENTS.md §6, Beleg mit Commit | `7c4ff35d5`, `da9f44b27`, `50b4786f6` und die Stempel-Commits sind Vorfahren von `82e29d797`, der per Merge nach `main` geht |
| Commit-Messages | jede Slice-Commit-Message seit `9a47d8c42` nennt `slice-321` und `LH-*` bzw. `ADR-*`, keine `SPEC-*` oder `ARC-*` |

### Träger der benannten Reste

| Rest | Träger | Stand |
|---|---|---|
| Gruppe, Vorgesetzte, Abteilung, zweiter Principal, Dienstidentität an den vier Befehlen (F-4, N-2) | slice-322 in `open/` | §1 nennt alle vier Befehle. Die DoD nennt Gewinn und Wegfall für Gruppe und Vorgesetzte, Liefer-Punkt 3 jetzt auch den Wegfall eines Verbots über zweiten Principal und Dienstidentität an `deleteRelation` und `delete` (`0e73fa38e`). Das Abteilungsattribut steht nur am Objektbefehl, mit Begründung in §1 |
| Organisationsbefehle, `IdentityPort.create` und übrige Wege aus `SPEC-386` Nr. 2 (F-3) | Zeile `wave-005-iam` der Roadmap | je mit Trigger „Start des Slice, der … baut, spätestens Start dieser Welle“ |
| Löschen teilnehmerpflichtiger Typen (F-3) | Zeile `wave-005-iam` | Trigger wie oben |
| Sperrwahl außerhalb von `ObjectWriter.prepare` (F-7) | Zeile `wave-005-iam` | Trigger „Start des Slice, der Löschen oder Relationen über `ObjectWriter` aus einem führenden Modul schreibt“ |
| Aufwandsgrenze beim Löschen vieler Relationen (§6, F-8) | — | weiter ohne Ausgang (A-2) |

## Plan-vs-Code-Diff

| Plan §3 | Diff | Abweichung |
|---|---|---|
| `ObjectComponent` (drei Operationen), `ObjectMutationRights` | ja | — |
| `EngineObjectWriter` (`prepareDeletion`, `prepareRelation`) | ja | — |
| `ObjectMutationCommandRightsTest` neu | ja, 14 Fälle | — |
| `MutationRightsPostgresTest`, `MutationRightsFixture`, `MutationRightsModel` | ja | — |
| „`ModelRightsChangeGuard` und `MutationModelComparison` bleiben unverändert“ | `MutationModelComparison.kt` trägt ein neues KDoc an `outside`, `MutationModelComparisonTest` zwei Fälle | V-2: die Datei-Tabelle ist nicht nachgezogen, die Entscheidung F-1 weiter unten nennt den Fall |
| Schritt 4, teilnehmerpflichtige Typen | `delete` weist weiter ab | — |
| nicht in der Tabelle: `spec/specification.md`, `harness/sensors/durchstich.md`, Roadmap, `wave-004-kern`, slice-322 | ja | Folgen der Review-Befunde F-1, F-3 bis F-5, F-7 und N-2; im Text von §1 und §3 genannt |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Der Kopf des Plans nennt unter „Berührte Spec-Stellen“ `SPEC-386` Nr. 2, 5 und 6. Der Slice präzisiert aber `SPEC-386` Nr. 4 e) (Entscheidung F-1 in §3, Historie-Zeile vom 2026-12-11). Wer aus dem Kopf liest, welche Spec-Stellen der Slice bewegt, findet die Präzisierung nicht. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | slice-321 Kopf »SPEC-386 Nr. 2, 5 und 6 · SPEC-440 Nr. 5 · SPEC-441« | nein | Kopf des Plans nach Spec-Präzisierung nicht nachgezogen |
| V-2 | LOW | Plan §3 sagt „`ModelRightsChangeGuard` und `MutationModelComparison` bleiben unverändert“. Der Diff ändert `MutationModelComparison.kt` (KDoc an `outside`) und `MutationModelComparisonTest` (zwei Fälle). Die Datei-Tabelle nennt beide nicht. | Baseline `modul-09-implementierung.md` §Rücksprungkanten-Regeln („Der Plan lebt in §3“) | slice-321 §3 »`ModelRightsChangeGuard` und `MutationModelComparison` bleiben unverändert« | ja — `git diff 1b8d90801 82e29d797 -- blf/core/blf-policy` | Datei-Tabelle nach Review-Befund nicht nachgezogen |

## Auflagen an die Closure

- **A-1** — V-1 und V-2: Kopf und Datei-Tabelle von §3 nennen `SPEC-386` Nr. 4 e) bzw. `MutationModelComparison`
  mit Test. Der Satz „bleiben unverändert“ gilt dann nur noch für `ModelRightsChangeGuard`.
- **A-2 (F-8)** — Das Risiko aus §6 bekommt einen Ausgang. Gemessen hat es niemand, und die Grenze nach `SPEC-392` liegt
  bei 100000. Bleibt es „weiter offen“, nennt §7 einen Träger mit Trigger.
- **A-3** — §7 verankert Review (beide Reports) und diese Verifikation, nennt die Finding-Klassen der drei Reports und
  trägt den Steering-Loop-Eintrag zu „Sensor-Beschreibung nicht mit den Fällen nachgezogen“ (drittes Auftreten) und
  „Kommentar sagt mehr als der Code“ (F-6, N-3). Das Beobachtungs-Register wird fortgeschrieben.
- **A-4** — Beim Übergang nach `done/` zieht `make slice-mv` den Verweis aus slice-322 §1 auf
  `../in-progress/slice-321-…` nach.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Kopf des Plans nach Spec-Präzisierung nicht nachgezogen · Datei-Tabelle nach
Review-Befund nicht nachgezogen

## Verdikt

**DoD erfüllt; Merge-blockierend: nein.** Die drei Liefer-Punkte sind auf `82e29d797` belegt. `make gates` und die drei
Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) enden mit
Exit 0. Sperrwahl, Reihenfolge, Delta, Wiederholung und Rückfallstufe folgen `SPEC-386` Nr. 4 e), 5 und 6 und
`SPEC-440` Nr. 5. Eigene Proben an tragenden Stellen werden rot, ebenso die Stichproben aus der Tabelle des
Implementers. F-9 ist geschlossen: Die Ausnahme des Löschens bei den Aufträgen folgt aus der Spezifikation. Die beiden
LOW-Befunde betreffen allein den Plantext; sie und die Auflagen A-1 bis A-4 trägt die Closure.

**Übergabe:** an den Planner (Closure). Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht den Diff
gegen Plan und Hard Rules.
