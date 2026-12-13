# Verifikations-Report: slice-334 — 2026-12-13

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und die Hard Rules (`AGENTS.md`
§3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“. Der Diff-Review liegt in `2026-12-13-slice-334-review.md` mit Nachschau.

**Gegenstand:** slice-334, Zweig `slice-334`, Kopf `f6cb189f6`, Basis `d5071dac2` (Merge-Basis mit `main`). `main` steht
bei `0cd436d17`.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingang:** DoD-Bestätigung und Sensor-Belege des Implementers (laut Auftrag), Plan, Review mit Nachschau. Die Belege
sind nicht
übernommen, die Läufe unten selbst gefahren. Kein `make gates`, kein E2E-Target, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die Sensor-Datei.

---

## Läufe (selbst gefahren; schwere Läufe unter `systemd-run --user --scope -p MemoryMax=…` mit `timeout`, nach `free -g`
und `pgrep -ax make`, nie neben einem fremden `make`)

| Lauf | Ergebnis |
|---|---|
| `git diff --stat d5071dac2 HEAD` | 28 Dateien. Außerhalb von `src/test`, `docs/`, `stempel/` allein `spec/specification.md` (Zeile `SPEC-539` und eine Historienzeile) und `tools/repo/coverage/untergrenzen.txt` (`blf-engine` 80 auf 85) — beides nach DoD „Reiner Test-Slice“ zugelassen. Kein Produktionscode: alle zehn Quelldateien liegen unter `blf/core/blf-engine/src/test/` |
| `make umzugsbilanz` | PASS; Fälle der Basis 2193, des Arbeitsbaums 2273; bilanzpflichtig 0, Befunde 0. Die 80 Mehrfälle gleichen den 80 im Diff hinzugefügten Fällen |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“, keine Integrations- oder Generator-Einheit ohne Stempel |
| `make spec-abdeckung` (8G) | Exit 0, 0 Befunde; `git status` danach leer, die Matrix ist byte-gleich zum Commit. 46 von 48 Einheiten übernommen, Stichprobe fuhr `test-blf-rules-jdk25` und `test-open-iam-access-jdk25` (nicht `blf-engine`) |
| `make coverage-check` (4G) | Exit 0, 22 Module, 0 unter der Untergrenze. `blf-engine` Zeilen 2787/3201 (87,0 %; 87,07 %), Zweige 1860/2584, Untergrenze 85, **kein** Hinweis auf eine höhere Untergrenze; `open-iam-access` 94,2 % (90), `open-iam-identity` 98,4 % (95), beide ohne Hinweis |
| `make solid-check` (4G) | Exit 0, 0 FAIL; der eine Befund (`SOLID-ZEIT-01`, `TenantModelPolicyTest`) ist PASS einer Ausnahme und liegt nicht im Diff |
| `git merge-tree --write-tree HEAD main` | zwei Inhaltskonflikte, siehe „Rückführung“ |
| Mutationsproben | siehe unten; 22 Mutationen im Wegwerfbaum `../open-iam-s334-ver` (entfernt) |
| `make docs-check-host` | vor dem Commit dieses Reports, siehe Commit |

---

## DoD je Punkt

Haken setzt die Closure. Spalte „Stand“ nennt, was der Beleg trägt.

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Lesesicht und Schreiben: Fälle zu `MutationReadView`, `EngineObjectWriter`, `ObjectComponent`, `ObjectWriteBack`, `Evaluator` | erfüllt | je eine Testklasse mit neuen, getaggten Fällen; alle 80 neuen Fälle tragen `@spec` am Fall. Vorbehalt V-3 |
| 2 | Löschen: `ObjectDeletionCleanup` hat Fälle zu [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary und Negative (Relationen des gelöschten Objekts) | teilweise | Boundary: vier Fälle mit `[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary`, einer davon in `ObjectDeletionCleanupTest`. Negative: kein Fall trägt `[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative` (die Matrix führt es „ohne Nachweis“); `ObjectDeletionCleanup` berührt keine Relationen, der Fall `OBJECT_REFERENCED` liegt in `ObjectMutationCommandRightsTest` und trägt nur `SPEC-441` Nr. 4 c). Siehe V-5 |
| 3 | Rechte: `RecalculationRightCheck` hat Fälle zu `SPEC-126` und [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) | teilweise | 19 Fälle, getaggt mit `SPEC-386`, `SPEC-388`, `SPEC-402`; `SPEC-126` trägt allein ein Fall in `ObjectAttributeChecksTest`, [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) keiner. Mandantenkennung der Aufrufe: siehe V-2. Siehe V-5 |
| 4 | Vorschau: Fälle zu `SPEC-388` Nr. 1 d), Paare vorhanden/fehlend, Aufwand aus `SPEC-172`, Proben V1 und V2 rot | erfüllt | Fälle gelesen (Anlage, Löschung, Anlage ohne Beziehung); V1, V2 sind Plan-Einträge, nicht neu gefahren. Vorbehalt: `SPEC-172` nennt „jede geprüfte Beziehung“ nicht, das steht in `SPEC-388` Nr. 1 d) (INFO V-9) |
| 5 | Untergrenze: Zeile in `untergrenzen.txt` und `SPEC-539` gleich, Historie, kein Hinweis | erfüllt | `blf-engine 85` in beiden, Historienzeile da, `make coverage-check` ohne Hinweis. Das Pin-Gate fährt `make docs-check-host` mit dem Commit |
| 6 | KDoc nennt die Stelle; keine Erwartung aus dem Ist-Lauf | erfüllt mit Vorbehalt | Stichprobe: keine Erwartung erkennbar aus dem Ist übernommen; V-1 und V-4 nennen Fälle, die das Ist festschreiben |
| 7 | Mutationsproben je Teil, Tabelle in §3 | erfüllt mit Vorbehalt | 221 Einträge in §3 (gezählt); eigene Proben fanden grüne Mutationen an Stellen, die die Tabelle nicht führt (V-2) |
| 8 | Tags `@spec`; Matrix committet; §7 nennt Zahlen der Fälle je Festlegung | teilweise | Tags und Matrix erfüllt (Matrix byte-gleich). §7 trägt noch die Vorlage; die Zahlen fehlen (Closure) |
| 9 | Reiner Test-Slice, belegt in §7 mit `git diff --stat` | Code erfüllt, §7 offen | Diff-Beleg oben; §7 leer (Closure) |
| 10 | `make gates` grün; E2E nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) | offen (Closure) | nicht gefahren (Auftrag). Kein E2E-Auslöser, siehe unten |
| 11 | Review durchgeführt | erfüllt | Report mit Nachschau liegt vor; vier MEDIUM der Nachschau (N-1 bis N-4) als geschlossen gemeldet, hier nachgeprüft: N-1 bis N-3 und N-4 haben Fälle (Stichprobe), Nachschau-Beleg liegt aber nicht vor |
| 12 | Doku-Update öffentlicher Vertrag | entfällt | kein Vertrag berührt |
| 13 | Closure-Notiz, Register, Risiken aus §6, Paarungen | offen (Closure) | §7 leer; §6 trägt Ausgänge (`entfallen`: 87,07 % gegen 80 % Ziel; `eingetreten`: sechzehn Stellen in slice-434) |

**DoD gegen „Ausdrücklich NICHT“ (§1) und Vorgänger-Grenzen:** Keine Zeile sagt zu, was §1 ausschließt (keine
Durchstich-Tests, kein Produktionscode, keine
Vorschau-Fälle außer den zwei aus slice-326, kein `EngineJfr`, kein Fall allein für die Prozentzahl, kein Fall, der
gegen die Spezifikation festschreibt).
Der letzte Ausschluss wird vom Code nicht ganz gehalten (V-1). Kein Befund an der DoD selbst, ausgenommen Punkt 2 und 3
(V-5): Sie nennen Gegenstände
und Kriterien, die der Zuschnitt der Klassen nicht trägt.

## Plan gegen Diff

Der Diff berührt nichts, was §3 nicht nennt (`blf/core/blf-engine/src/test/`, `SPEC-539` und Historie,
`untergrenzen.txt`, `spec-abdeckung.md`, `stempel/`, dazu
Pläne und Review). Testnähte: keine (`InMemory.kt` ist Testquellsatz, vier Zeilen: `InMemoryAudit.scopes`). Die zwölf
Stempel-Dateien gehören zu
`blf-engine`, `blf-policy`, `blf-testing`, `referenzanwendung` (abhängige Einheiten) und sind vom Lauf geschrieben
(`make stempel-check` grün).

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

Der Diff berührt nichts unter `referenzanwendung/`, kein E2E-Skript unter `tools/repo/` (die Datei
`tools/repo/coverage/untergrenzen.txt` ist keines), keinen Rahmen, kein
Compose, kein `src/test/` eines Moduls, dessen Fixture ein Szenario liest. Kein Auslöser; kein E2E-Lauf nötig.

## Rückführung von `main` (`git merge-tree --write-tree HEAD main`)

Erwartete Konflikte (Inhalt): `spec/specification.md` (beide Seiten hängen eine Zeile an das Ende der Historie: Zeilen
beider Seiten behalten) und
`docs/developer/spec-abdeckung.md` (mehrere Blöcke, Matrix; **nie von Hand**, nach dem Merge mit `make spec-abdeckung`
neu erzeugen). Ohne Konflikt gemischt, danach ungültig:
`stempel/test-blf-engine-jdk21`, `….abdeckung`, `…-jdk25`, `stempel/test-blf-policy-jdk21`, `….abdeckung`, `…-jdk25`,
`stempel/test-blf-testing-jdk21`, `….abdeckung`, `…-jdk25`,
`stempel/test-referenzanwendung-jdk21`, `….abdeckung`, `…-jdk25` — `main` ändert `blf-policy` (Hauptcode), `blf-model`
und Tests, `slice-423` die Provisionierung. Der Merge-Treiber
behält die eigene Seite; `make gates` schreibt sie neu. `wave-004-kern.md` ist diesmal kein Konflikt. Danach `make
spec-abdeckung`, `make gates`, Matrix und Stempel committen. Slice-424 liegt in Arbeit und ändert Matrix und Stempel
ebenfalls: die Reihenfolge der Merges entscheidet, wer neu fährt.

## Stichprobe Fall gegen Wortlaut

**Geprüft: 30 Fälle** (20 zufällig, `random.seed(334)` über die 80 neuen Fälle, dazu 10 gezielt: N-2, N-3, N-4,
`coalesce`, `trim`, Vorschau Anlage und Löschung, bestandenes
Rückschreiben, Urheber vereinigen, `attribute.read`/`HIDE`; Review-Fälle ausgespart, außer N-2 bis N-4). Gelesen: Name,
KDoc, Rumpf gegen den Wortlaut in `spec/specification.md`.
**Urteil: 21 tragen, 5 knapp oder mittelbar, 4 mit Befund** (V-1, V-3, V-4, V-6).

Mit Befund: der Fall zur gescheiterten Freigabe beim Löschen (Reihenfolge der Schritte, Tag `Nr. 3 f)`); die Fälle zu
`rightsChange` und zum Rückschreiben an eine geänderte
Version (Reihenfolge); `eine Abweisung schreibt den Vermerk nur bei Vorteil und Grenze, jede andere wirft` (Name,
Schleife über ein Element).
Knapp oder mittelbar: Seitenfall der Lesesicht (Tag `SPEC-388` Nr. 1 b), die Grenze `limit` steht in `SPEC-441` Nr. 4
e)); `eine Form als Befehlswert` (Reaktion folgt aus „Eingabe ist stets
Klartext“ und Nr. 4 Datentyp); `ein unbekannter Typ und ein berechnetes Attribut` (das berechnete Attribut steht in
`SPEC-440` Nr. 2 g), der Tag nennt Nr. 3); N-3 (`POLICY_UNAVAILABLE` folgt aus `SPEC-386` Nr. 5, der Tag nennt
`SPEC-041` i)); N-4 (`comparedPseudonymAttributes` ist ein Feld von `blf-api`, die Spezifikation führt die Felder der
Änderung am `MutationGuard` nicht, V-6).
Tragend ohne Vorbehalt unter anderem: `isNull`/`exists`, `coalesce`, `trim` (Liste der `White_Space`-Zeichen stimmt mit
Unicode), Sammlung mit unbestimmtem Element, `relations` bei 101 Einträgen, `ScopeViolation` der Sicht, N-2
(`TENANT(t)`), Abweisung mit Audit, Vorschau Anlage und Löschung, `OBJECT_REFERENCED`, Eindeutigkeit mit Attribut,
Quellschutz.

## Mutationsproben (Wegwerfbaum des committeten Stands, Sensor `:blf-engine:test`, bei grünem Ausgang zusätzlich
`:blf-testing:test`)

22 Mutationen, keine aus der Tabelle des Plans übernommen. Grundprobe: mit den Mutationen als einziger Änderung laufen
208 Fälle von `blf-engine` (mutierte Läufe ohne Ausfall belegen die grüne Grundlage).

| Mutation | `blf-engine` | `blf-testing` (4537 Fälle) |
|---|---|---|
| `ObjectWriteBack`: `job.ruleVersion` nicht übergeben | rot | — |
| `ObjectWriteBack`: `reasonCode` der Abweisung ohne Fachschreiben `null` | rot (`die abgewiesene Rueckschreibung …`) | — |
| `RecalculationRightCheck`: Code `OWN_ADVANTAGE_REJECTED` nie gesetzt | rot | — |
| `RecalculationRightCheck`: Abweisung ohne `UndeterminedValue` | rot | — |
| `RecalculationRightCheck`: Pfadobjekte nicht in den Knoten | rot | — |
| `Evaluator`: `and` zu `any`; `not` ohne Negation; `eq`/`ne` vertauscht | je rot (`logische Funktionen …`) | — |
| `ObjectWriteBack`: Mandant im `objects.update`; `EngineObjectWriter`: Mandant im `find` | rot (18; 23) | — |
| `ObjectComponent`: `checkManaged` des `update` entfernt | **grün** | rot (2 Fälle) |
| `RecalculationRightCheck`: fremder Mandant in `openCauses`, `blockAccess.of`, `guard.open`, `removeBlock` | **grün**, je | rot (41, 41, 41, 8) |
| `ObjectDeletionCleanup`: fremder Mandant in `objects.versions` | **grün** | rot (19) |
| `ObjectComponent`: `checkManaged` in `create`, `delete`, zwei Relationspfaden entfernt | **grün**, je | nicht gefahren |
| `ObjectWriteBack`: fremder Mandant in `mutations.applied` | **grün** | **grün** |
| `ObjectDeletionCleanup`: fremder Mandant im `AttributeContext` der Freigabe | **grün** | **grün** |

Folge: Die Doubles in `RecalculationRightCheckTest` und `ObjectDeletionCleanupTest` werten die Mandantenkennung nicht
aus; `blf-testing` fängt vier von sechs. Zwei Mutationen bleiben in beiden Modulen grün (V-2). Die Mutationen zu
`checkManaged` (`MANAGED_TYPE_WRITE_REJECTED`) trägt `blf-testing`, nicht `blf-engine`; für `create`, `delete` und die
Relationspfade lief `blf-testing` nicht.

## slice-434

Jede der sechzehn Stellen benennt eine Reaktion der Engine, den Wortlaut der Stelle und fällt keine Entscheidung. Die
Bezüge der Pläne (Nr. 1 bis 12, 15, 16 in §3 von slice-334) stimmen mit der Nummerierung überein. Gelesen gegen die
Spezifikation:

- Nr. 13 (Fehlercode bei Ausfall des Tresors): `SPEC-236` Nr. 8 und `SPEC-441` Nr. 2 e) sind richtig zitiert, drei
  Lesarten, keine Entscheidung. Es fehlt `SPEC-236` Nr. 5 samt Nr. 5 c): Sie nennen den Ausfall des Tresors ausdrücklich
  `PSEUDONYMIZATION_UNAVAILABLE` („Die erforderlichen Tresoroperationen bleiben Teil derselben Transaktion. Ihr Ausfall
  führt zu `PSEUDONYMIZATION_UNAVAILABLE`“). Die Lesart 1 hat damit mehr Gewicht, als die Stelle zeigt (V-7).
- Nr. 14 (Reihenfolge der Fragen und Zählungen): `SPEC-385` Nr. 7 und `SPEC-440` Nr. 4 a) nennen keine Reihenfolge —
  stimmt. Die Stelle nennt nicht die Reihenfolge von `rightsChange` im Audit (V-1).
- Nr. 7 (Sperre beim Aktualisieren): nennt `SPEC-440` Nr. 5 g); `SPEC-386` Nr. 6 (Sperrreihenfolge „Objektzeilen“) und
  `SPEC-441` Nr. 4 b) (`forUpdate` sperrt die Zeile) fehlen im Wortlaut (V-7).
- Nr. 1 schreibt „`SPEC-172` zählt jede geprüfte Beziehung“; `SPEC-172` nennt Ausdrucksknoten und Elemente der
  Sammlungsfunktionen, die Beziehung steht in `SPEC-388` Nr. 1 d) (V-9).

**INFO:** Der Review-Report nennt noch die alten Nummern (zum Beispiel „Nr. 16, 17“ und „Nr. 18“ für Stellen, die jetzt
15 und 16 sind, und „zwölf“ und „18 Stellen“ statt sechzehn); nicht geändert.

---

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Klasse „Fall hält das Ist fest, wo die Spezifikation schweigt“ (Reihenfolge) kehrt wieder, nach F-4 und seiner Behebung nur an den Stellen des Reviews. Fest geschrieben sind (a) die Reihenfolge von `rightsChange.attributeIds` (`AuditRightsChange(listOf("owner", "summary"), …)` aus `setOf("summary", "owner")`, zwei Fälle; die Mutationen W5b und W11 des Plans hängen daran) — `SPEC-388` Nr. 3 und `SPEC-123` nennen keine Ordnung; (b) die Reihenfolge Objekt, Ereignis, Mitschreibende, Aufruferschritt, Audit (`SPEC-440` Nr. 5 l) listet „Aufträge und offene Urheber“ vor den Ereignissen, der Fall legt den Aufruferschritt dahinter); (c) „räumt nichts“ nach gescheiterter Freigabe und „weder Ereignis noch Audit“ nach verlorenem Update: der Wert hängt an der Reihenfolge der Schritte, die Transaktion rollt nach `SPEC-441` Nr. 2 a) alles zurück. slice-434 Nr. 14 deckt (a) bis (c) nicht ab | Plan §1 letzter Ausschluss; `SPEC-388` Nr. 3; `SPEC-440` Nr. 5 l); `SPEC-441` Nr. 2 a) | `ObjectWriteBackTest.kt` · `rechterelevante Attribute stehen sortiert im Audit …`, `die abgewiesene Rueckschreibung schreibt allein das Audit …`, `das Rueckschreiben schreibt Objekt, Ereignis und Mitschreibende vor dem Audit`, `ein Rueckschreiben an eine inzwischen geaenderte Version …`; `ObjectDeletionCleanupTest.kt` · `eine gescheiterte Freigabe bricht die Loeschung ab …` | ja — Lesen der Assertions; `rightsChange`-Reihenfolge nach dem Spec-Wortlaut | Fall hält das Ist fest, wo die Spezifikation schweigt (Wiederholung der Klasse aus F-2 bis F-4) |
| V-2 | MEDIUM | Die Mandantenkennung an Aufrufen der Engine ist in `blf-engine` nicht belegt. Der Plan nennt §3 „Rechteprüfung ohne Mandant“ als Mutationsprobe und die DoD (Punkt 3) [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); die Tabelle führt keine Mutation der Mandantenkennung. Eigene Proben: fremder Mandant in `RecalculationRightCheck` (`openCauses`, `blockAccess.of`, `guard.open`, `removeBlock`), in `ObjectDeletionCleanup` (`versions`) bleibt in `:blf-engine:test` grün, die Doubles werten ihn nicht aus; `blf-testing` fängt sie. Zwei bleiben in beiden Modulen grün: `mutations.applied(tx, job.tenantId, …)` in `ObjectWriteBack` und der Mandant im `AttributeContext` der Freigabe in `ObjectDeletionCleanup`. Dieselbe Klasse „Tragende Stelle ohne Fall“ trug F-5, F-6, N-2, N-4: ihre vollständige Abdeckung steht aus, nicht eine Einzelkorrektur. Dazu `MANAGED_TYPE_WRITE_REJECTED`: die fünf `checkManaged`-Stellen von `ObjectComponent` sind in `blf-engine` ungeprüft (für `update` rot in `blf-testing`) und stehen nicht in der Liste „Zeilen und Zweige ohne Fall“, weil die Zeilen ausgeführt sind | `SPEC-441` Nr. 2 g); `SPEC-388` Nr. 1; [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); Plan §2 Punkt 3 und 7, §3 | `RecalculationRightCheck.kt` · `jobs.openCauses(tx, job.tenantId, nodes)`; `ObjectWriteBack.kt` · `mutations.applied(tx, job.tenantId, …)`; `ObjectDeletionCleanup.kt` · `AttributeContext(tenantId, …)` | ja — Mutationsläufe im Wegwerfbaum (Tabelle oben) | Tragende Stelle ohne Fall (Wiederholung der Klasse) |
| V-3 | LOW | Zwei Fälle nennen mehr, als sie prüfen. `eine Abweisung schreibt den Vermerk nur bei Vorteil und Grenze, jede andere wirft`: der Name blieb, die Schleife läuft über `POLICY_UNAVAILABLE` allein; F-8 galt als „geschlossen: Namen angeglichen“. `die Urheber vereinigen Herkunft, Handelnde und unbekannte Urheber`: die Assertions prüfen Herkunft und `unknown`, nicht die Handelnden. Im Fall `ein bestandenes Rueckschreiben …` vergleicht die letzte Assertion allein `origins` einer früheren Entscheidung | Plan §1 letzter Ausschluss; `AGENTS.md` §3.7 | `RecalculationRightCheckTest.kt` · `jede andere wirft`; `die Urheber vereinigen …` | ja — Lesen | Name nennt mehr, als der Fall prüft; Behauptung „geschlossen“ ohne Bestätigung |
| V-4 | LOW | Der Tag `SPEC-441` Nr. 3 f) an vier Fällen (`jeder Einstieg weist …`, `ein gescheitertes Zaehlen im Tresor …`, `eine fremde Mandantenkennung …`, `eine gescheiterte Freigabe …`) nennt die Festlegung zum Mandantensatz (`TenantRegistry`); die Regel, die die Fälle prüfen (Speicher mit Mandant, der nicht zum `scope` passt), steht in Nr. 2 g). Das Werkzeug prüft nur die Form, die Matrix führt Nr. 3 f) als gedeckt, Nr. 2 g) nur einmal. Die Nachschau nennt Nr. 3 f) „`work` ohne Wirkung“, das ist Nr. 2 f) | `SPEC-441` Nr. 2 g), Nr. 3 f); [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6 | `EngineObjectWriterTest.kt`, `ObjectDeletionCleanupTest.kt` · `@spec SPEC-441 Nr. 3 f)` | ja — Gegenlesen von `SPEC-441` Nr. 2 und 3 | Tag nennt Festlegung, die der Fall nicht prüft |
| V-5 | LOW | DoD Punkt 2 und 3 sagen zu, was die Klassen nicht tragen: `ObjectDeletionCleanup` räumt Tresorverweise und Daten der Neuberechnung, keine Relationen, und [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative (Löschen) trägt kein Fall; `RecalculationRightCheck` hat Fälle zu `SPEC-386`, `SPEC-388`, `SPEC-402`, keine zu `SPEC-126` und [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation). Befund an der DoD, nicht am Code; der Planner entscheidet, ob die Zeilen enger gefasst werden oder ein Folge-Slice die Fälle trägt | Plan §2 Punkt 2 und 3 | Plan §2 | ja — `make spec-abdeckung`: `[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative` und `[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)` ohne Nachweis | DoD-Zeile sagt zu, was der Zuschnitt nicht trägt |
| V-6 | LOW | N-4 prüft, dass die Engine `comparedPseudonymAttributes` an den `MutationGuard` gibt. Die Spezifikation führt die Felder der Änderung am `MutationGuard` nicht (`SPEC-366` Nr. 1 a) nennt `change`, `SPEC-356` Nr. 7 die Gleichheit der Form); der Fall hängt am Feld von `blf-api`. Keine Stelle in slice-434 | `SPEC-356` Nr. 7; `SPEC-366` Nr. 1 a) | `ObjectMutationCommandRightsTest.kt` · `eine Aktualisierung mit Relationen gibt die verglichenen Pseudonyme an den Guard` | ja — `git grep comparedPseudonym spec/` ohne Treffer | Fall prüft Feld ohne Spezifikationsstelle (Träger fehlt) |
| V-7 | LOW | slice-434 nennt bei Nr. 13 den Wortlaut ohne `SPEC-236` Nr. 5 und Nr. 5 c) (Tresorausfall ist `PSEUDONYMIZATION_UNAVAILABLE`), bei Nr. 7 ohne `SPEC-386` Nr. 6 und `SPEC-441` Nr. 4 b) (Sperre der Objektzeilen). Die Stellen entscheiden nichts, aber die Lesarten sind unvollständig; G32 steht als K, obwohl eine Festlegung der Sperre zu lesen ist | slice-434 §1 Nr. 7, 13 | `slice-434-…md` · §1 | ja — Gegenlesen | Wortlaut unvollständig |
| V-8 | INFO | §7 von slice-334 und von slice-434 trägt die Vorlage: Zahlen der Fälle je Festlegung (DoD Punkt 8), `git diff --stat`, Closure-Notiz, Register, Lerneintrag und die Finding-Klassen der Läufe (Tag nennt mehr; Tragende Stelle ohne Fall; Ist festgehalten; Kommentar der falschen Stelle) | Plan §2, §7 | Plan §7 | ja | Auflage an die Closure |
| V-9 | INFO | Plan §2 Punkt 4 und slice-434 Nr. 1 schreiben „aus `SPEC-172` (jede geprüfte Beziehung …)“; die Beziehung steht in `SPEC-388` Nr. 1 d). Der Review-Report führt alte Nummern und Zahlen von slice-434 (siehe oben) | `SPEC-172`; `SPEC-388` Nr. 1 d) | Plan §2; Review-Report | ja | Zitat der falschen Stelle |

Zur Klasse: V-1 und V-2 wiederholen Klassen, die der Review in zwei Runden fand („Fall hält das Ist fest, wo die
Spezifikation schweigt“, „Tragende Stelle ohne Fall“). Verlangt ist ihre **vollständige Abdeckung**, nicht die
Einzelkorrektur: V-1 über alle Assertions auf Reihenfolge und auf „nichts geschrieben“ nach einer Ausnahme in den neun
Klassen, V-2 über jedes Mandanten-Argument eines Aufrufs an Speicher, Tresor, Guard und Participant in den Klassen des
Gegenstands. Findet die dritte Runde noch einen, legt der Bericht die Wahl vor: weiterarbeiten oder den Rest als Slice
in `open/`; dem Auftrag nach folgt hier keine Nachschau, die Wahl liegt beim Planner und beim Menschen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 (V-1, V-2) |
| LOW | 5 (V-3 bis V-7) |
| INFO | 2 (V-8, V-9) |

## Verdikt

**Konform mit Auflagen.** Der Diff tut, was der Plan nennt, und nicht mehr: reiner Test-Slice (zehn Testdateien,
`SPEC-539`, Untergrenze, Matrix, Stempel, Pläne), 80 neue Fälle bei 2193 gegen 2273 ohne
Wegfall, `make umzugsbilanz`, `make stempel-check`, `make solid-check` und `make coverage-check` (87,07 % gegen 85)
grün, `make spec-abdeckung` ohne Befund und mit unveränderter Matrix, kein E2E-Auslöser.
Von 30 gelesenen Fällen tragen 21 ohne Vorbehalt. Nicht erfüllt sind DoD Punkt 2 und 3 in ihrem Wortlaut (V-5), die
Mutationsabdeckung der Mandantenkennung (V-2) und die Fälle, die eine Reihenfolge festschreiben (V-1); offen sind die
Punkte der Closure (§7, Notiz, Register, `make gates`, Paarungen).

Auflagen vor der Closure, in dieser Reihenfolge: (1) V-1 und V-2 in der Klasse beheben (Fälle oder Aufnahme in slice-434
und Tag auf das Festgelegte; Entscheidung bei Implementer und Planner), V-4 und V-3 mitnehmen; (2) `main` in den Zweig
holen, die Historie in `specification.md` von Hand zusammenführen, Matrix und Stempel nie von Hand, danach `make
spec-abdeckung` und `make gates` auf dem gemergten Stand; (3) §7 füllen (V-8), Register fortschreiben, DoD Punkt 2 und 3
vom Planner klären lassen (V-5).

Der Report ist ein Lauf-Beleg (dieser Diff, dieser Stand, dieses Modell, dieses Verdikt) und ersetzt weder die
Validierung gegen den Bedarf noch den Review.
