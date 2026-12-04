# Review-Report: slice-151 (Verifikation) — 2026-12-04

**Rolle:** Verifier (Modul 11), frischer Kontext. **Frage:** Bauen wir es richtig, gemessen an Plan und DoD?

**Andere Maschine als der Bauer:** Bauer ist w3, die Verifikation macht ein Subagent von w1. Anders als bei slice-175
und slice-177 ist die Maschine eine andere und der Kontext neu.

**Gegenstand:** `slice-151` (Lifecycle `in-progress/`). Beiträge zum Slice:
- Plan vor Code: `8171064f`.
- Code: `acaa6543`, `39ecc40b`, `191fadef`, `2783d812`.
- Plan nach Code: `6fb05df0`.
- Review-Bericht: `d4015473` (0 HIGH, 2 MEDIUM, 3 LOW, 6 INFO).
- Nacharbeit: `4c413343` (Code), `9adf0944` (Plan).
- Stempel: `8a1b0a56`, `3c42241d`.

**Stand:** `origin/main` nach `git pull`, Spitze **`3c42241d`**. Die Spitze ist der Stempel-Commit von w3. Der
Code-Stand der Nacharbeit ist `4c413343`, `8a1b0a56` und `3c42241d` ändern danach nur `stempel/`. Der Arbeitsbaum von
`/Development/open-iam` war sauber.

**Wie geprüft:** Ich habe im Wegwerf-Worktree `../open-iam-ver151` auf `3c42241d` (detached) gearbeitet.
`.harness/state/bin` habe ich kopiert, den Symlink `tools` neu gesetzt. Der Worktree ist entfernt und `git worktree
prune` gelaufen. Kein Commit, kein Push, keine Datei im Repo geschrieben. Das Docker-Verbot und das Verbot von `make
gates` habe ich eingehalten.

**Modell:** claude-sonnet-5-5 · **Skill/Rolle:** `.claude/agents/verifier` · **Datum:** 2026-12-04

**Eingangs-Kontext** (Verträge, gegen die geprüft wurde):
- `slice-151` Plan §1 Ziel und Abgrenzung, §2 DoD, §3 Plan mit „Gebaut", „Mutationsproben", „Benannt statt gebaut" und
  den elf Fragen an den Architect, §6 Risiken.
- `SPEC-446` Nr. 1 bis Nr. 6, `SPEC-441` Nr. 2 g), Nr. 3 d), Nr. 9 (`PERS-CT-01`, `-09`, `-10`, `-11`, `-14`, `-18`),
  Nr. 10 (Teile-Regel), `SPEC-301` Nr. 1, `SPEC-304` Nr. 1 (`ISO-01` bis `ISO-04`), `SPEC-181` (Schwelle 11), `SPEC-082`
  (Negative Fixtures).
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a);
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung).
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4, §6.
- Review-Report `2026-12-04-slice-151-review` (F-1 bis F-11).

**Sensor-Belege.** Der Implementer (w3) meldet `make gates` grün auf `3c42241d` mit 224 Fällen, die Durchstiche laufen
gerade.
- **Bestätigt:** Ich habe `tools/repo/gradle.sh contract` auf `3c42241d` voll gefahren (`:blf-testing:test` und
  `:open-iam-testing:test`, JDK `default`). Ergebnis `BUILD SUCCESSFUL`, 25 Tasks ausgeführt. In `blf-testing` stehen
  1802 Tests in den Ergebnisdateien, 0 Fehler, 0 übersprungen.
- **Nicht bestätigt:**
  - `make gates` grün auf `3c42241d`: Der Beleg ist die Commit-Zeile „nach grünem make gates", keine Ausgabe. Ich habe
  `make gates` nicht gefahren und `make stempel-check` nicht.
  - „224 Fälle": Keine Target-Zeile nennt die Zahl, ich habe sie nicht gezählt.
  - `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`: kein Beleg im Repo, ich habe nichts
  gefahren (V-1).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Slice ändert Nicht-Markdown-Dateien in `blf/`, `referenzanwendung/` und `iam/`. Für die drei Durchstich-Targets liegt kein Beleg vor, weder in Commit-Meldungen noch im Plan noch im Review. Der Review sagt ausdrücklich „kein `make durchstich`". DoD Zeile 1 sagt „`make durchstich` grün" zu. Die Adapter-Aussagen, die der Plan als „im Durchstich gehalten" führt, sind damit nur aus dem Code gelesen: `descending` mit fehlenden Werten zuerst, `after` über anderes `limit`, die 23 Adapter-Mutationen, `getConstraint()`/`getColumn()` per Reflexion. Beleg offen, w3 fährt gerade; auf dem verifizierten Stand fehlt er ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `slice-151` §2 DoD Zeile 1; `AGENTS.md` §6 (Beleg mit Commit) | `slice-151-…md` · „`make durchstich` grün"; `docs/reviews/2026-12-04-slice-151-review.md` · „Kein `make gates`, kein Docker, kein `make durchstich`" | ja, Exit 0 der drei Targets auf dem Stand ab `4c413343`, mit Spitze und Commit auf dem Hauptzweig | Beleg der Durchstich-Targets fehlt auf dem verifizierten Stand |
| V-2 | LOW | Die Nacharbeit `4c413343` hat die Zeile von `make durchstich` in `harness/README.md` umformuliert und dabei „aus Compose" und „1. Lauf Netz" gestrichen. Die Zeilen von `make durchstich-keycloak`, `make durchstich-ganzer-weg` und `make skalierungsmessung` führen „Docker, 1. Lauf Netz" weiter. Review F-10 verlangte nur Verben (anlegen, ändern, zuweisen, entziehen). Die Zeile nennt jetzt die Voraussetzung Netz nicht mehr, obwohl das Target Docker-Images zieht. Eine Zahl aus dem Bestand steht nicht in der Zeile (§4 gehalten). | `AGENTS.md` §4 (Zeile nennt, was das Target fährt); Review F-10 | `harness/README.md` · „PostgreSQL ([Skript](../../tools/repo/durchstich.sh)); Docker" (Zeile 85) | ja, Vergleich mit den drei Nachbarzeilen und `git show 4c413343 -- harness/README.md` | Voraussetzung der Zeile mit der Nacharbeit entfallen |
| V-3 | LOW | Die Doku-Zeile der DoD ist nicht entschieden. `docs/user/eigenen-adapter-schreiben.md` sagt „der Adapter erfüllt dieselben Verträge wie der mitgelieferte". Der mitgelieferte Adapter weicht nach Plan §3 in drei Punkten von den Fällen ab: `insert` mit belegtem Primärschlüssel ist `CONFLICT` statt `RecordViolation` mit `primary_key`; `eraseTenant` des `RecordStore` wirft `UnsupportedOperationException`; `get` mit Sperre ohne Datensatz sperrt nichts. Die Datei ist im Slice nicht berührt (Review F-6, an den Verifier verwiesen). Der Plan §3 hat keine Zeile „Doku" und sagt nicht, dass keine nötig ist; `RecordStore` und `Tenant` sind öffentlicher Vertrag in `blf-api`. | `slice-151` §2 DoD („Doku-Update, falls ein öffentlicher Vertrag berührt ist"); Review F-6 | `docs/user/eigenen-adapter-schreiben.md` · „der Adapter erfüllt dieselben Verträge wie der mitgelieferte" (Zeile 107) | ja, Lesen der Zeile gegen Plan §3 „Benannt statt gebaut" | Doku sagt Gleichheit mit einem Adapter mit benannten Abweichungen |
| V-4 | LOW | Review F-7, F-8 und F-11 sind im Plan nicht eingearbeitet. F-7: Die Ordnung von `TEXT` im `RecordStore` ist nicht festgelegt; der Adapter ordnet nach der Sortierfolge der Datenbank, das Double nach UTF-16. Das steht weder unter den elf Fragen noch unter „Benannt statt gebaut". F-8: Die Lesart „Seiten zu einem Datensatz" (Seiten mit 5 bis 13 Datensätzen, kein Lauf mit `limit` 1) ist ebenfalls nirgends benannt. F-11: Die Träger heißen jetzt „Architect-Frage, Träger offen, Trigger: seine Antwort". Das ist besser als vorher, aber weiter kein Artefakt: kein Slice in `open/`, keine Kennung einer Zeile der Spezifikation. §6 trägt die Fragen als ein Sammelrisiko „Ausgang: bei Closure". | `slice-151` §3 (elf Fragen „ehrlich als offen"), §6; Modul 8 „Kein Pfeil ohne benennbares Artefakt" | `slice-151-…md` · „**Fragen an den Architect, vor dem Bau benannt**" und „Träger offen, Trigger: seine Antwort"; Review F-7, F-8, F-11 | ja, Suche nach „Text"/„Sortierfolge" im Plan ohne Treffer | Plan hinter dem Review; Träger einer Frage ist eine Rolle |
| V-5 | INFO | Beleg von `make gates` grün auf `3c42241d` ist die Commit-Zeile „Stempel des Laufs nach grünem make gates", keine Ausgabe. Das ist bestätigt als Behauptung, nicht als Beleg. Die Stempel der beiden letzten Commits ändern nur `stempel/`; ob sie zu einem beobachteten `PASS` gehören, prüft `make stempel-check`, das ich nicht gefahren habe (§3.8). | `AGENTS.md` §3.8, §6 Schritt 8; [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | `3c42241d`, `8a1b0a56` · „Stempel des Laufs nach grünem make gates" | ja, `make gates` und `make stempel-check` auf dem Stand | Sensor-Beleg als Behauptung, nicht als Ausgabe |
| V-6 | INFO | `PostgresRecordStore.serverField` liest `getConstraint`/`getColumn` per Reflexion mit `runCatching { … }.getOrNull()`. Fehlt Methode oder Klasse (anderer Treiber, Versionssprung), liefert sie `null`, und die `RecordViolation` entfällt still; 23505 wird dann `CONFLICT`, 23503 und 23502 bleiben rohe Ausnahmen. Das ist dieselbe Fehlerfolge wie vor der Nacharbeit, nur an anderer Ursache. Das KDoc nennt die Folge. Der Durchstich fährt den Pfad mit englischer Servermeldung und würde bei einem Treiberwechsel rot. Einen Server mit anderem `lc_messages` fährt kein Test. Der Review-Befund F-2 ist in der Sache behoben, die „in jeder Sprache"-Zusage bleibt ungefahren. | Review F-2; `SPEC-446` Nr. 3 g) | `PostgresStores.kt` · „`serverField(failure, "getConstraint")`" und „fehlt das Feld, bleibt die `SQLException` unverändert" | ja, nur mit `make durchstich` und einem Server mit anderem `lc_messages` | Erkennung der Verletzung über Reflexion mit stillem Rückfall |
| V-7 | INFO | Der Review-Report weicht von der Form der Vorlage ab. Die „Zählung" steht doppelt im Kopf (Zeilen 3 und 6), und die Findings stehen als Abschnitte statt in der Tabelle. Alle Felder (Quelle, Pfad, Befund, Verifizierbar, Klasse) sind vorhanden und die Zählung 0/2/3/6 stimmt mit den Abschnitten überein. Kein Befund an Code oder DoD. | Baseline `v7.0.0` · `templates/docs/reviews/review-report.template.md` | `docs/reviews/2026-12-04-slice-151-review.md` · „**Zählung:** HIGH 0, MEDIUM 2, LOW 3, INFO 6." | ja | Report-Form weicht von der Vorlage ab |
| V-8 | INFO | DoD-Kästchen, Closure-Notiz (§7), Beobachtungs-Register, Ausgänge der Risiken aus §6 und die Paarungen sind offen. §7 steht auf „offen bis zur Closure". Das ist in dieser Stufe richtig, wie bei slice-175 V-7; die Häkchen kommen bei der Closure. Dort ist je Frage 1 bis 11 und je Risiko ein Ausgang zu führen, und die Klassen des Reviews sind einzutragen. | `slice-151` §2, §5, §6, §7 | `slice-151-…md` · „offen bis zur Closure" | ja | — |

---

## DoD-Zeilen gegen Beleg

| DoD-Zeile | Beleg | Ergebnis |
|---|---|---|
| `RecordStore` und `Tenant` tragen Operationen, Typen, Felder; `RecordQuery` mit `from`, `after`, `descending`, Seiten | `Persistence.kt` im Diff gelesen: `insertIfAbsent`, `delete`, `count`, `eraseTenant`, `RecordViolation`, `RecordCursor`, `RecordPage.next`, `RecordQuery.from/descending/after`; `Tenant` mit `since` (Pflicht) und vier optionalen Feldern. Typen wie in Plan §3 Frage 3, `SPEC-301` Nr. 1 gegengelesen. `RecordStore` hat 8 Operationen (Schwelle 11, `SPEC-181`), `SPEC-441` Nr. 10 braucht keine Teile. | bestätigt |
| …Aufrufer nachgezogen, `make durchstich` grün | Aufrufer: kompiliert, `blf-testing` und `open-iam-testing` grün in meinem Lauf; die Änderungen der Aufrufer in `blf-process`, `blf-security`, `blf-engine`, `iam/` und `referenzanwendung/` sind im Diff, im Test oder in `src/main` nur mechanisch (benannte Argumente, `since`). `make durchstich` nicht belegt. | **teilweise** (V-1) |
| Fälle `PERS-CT-09`, `-10`, `-14` (ohne `uuid`), `ISO-02`, `ISO-04`, `PERS-CT-18` grün gegen konformes Double, rot gegen eines mit Verletzung | `RecordStoreContract.cases` führt `PERS-CT-01`, `-09`, `-10`, `-14` (Teil-Vermerk „ohne den Typ uuid"), `-18`, `ISO-01` bis `ISO-04`; `TenantRegistryContract` `PERS-CT-11`. `gradle.sh contract` grün; `ContractViolationTest` hat 69 Einträge für `RecordStore` und `TenantRegistry` und ist grün. | bestätigt (Mutationen unten) |
| …dazu die Teile, die `slice-134` §3 als „nicht baubar" führt | `PERS-CT-11` mit fünf Feldern, `insertIfAbsent`/`delete`/`count`/`eraseTenant` unter `PERS-CT-01` und `PERS-CT-10`; je Feld ein Satz mit einem Unterschied, `update` schrittweise, Rücknahme von `deletionDueAt` (Zeilen 168 bis 197 von `TenantRegistryContract.kt`) | bestätigt |
| `make gates` grün | Commit-Zeile `8a1b0a56`/`3c42241d`; Ausgabe nicht gesehen, nicht gefahren | Behauptung, nicht bestätigt (V-5) |
| Review durchgeführt, Report unter `docs/reviews/` | `docs/reviews/2026-12-04-slice-151-review.md` liegt vor (`d4015473`); Einarbeitung unten | bestätigt, Häkchen offen (V-8) |
| Doku-Update, falls öffentlicher Vertrag berührt | nicht entschieden | offen (V-3) |
| Closure-Notiz, Register, Ausgänge §6, Paarungen | offen bis Closure | offen (V-8) |

**Plan-vs-Diff.** Die 97 Nicht-Stempel-Dateien der Commits `8171064f` bis `9adf0944` liegen in `blf/`, `iam/`,
`referenzanwendung/`, dem Plan und `harness/README.md`. Plan §3 nennt genau diese Gruppen. Außerhalb davon liegt nichts:
keine Änderung an `spec/`, `.a-check.yml`, den `solid`-Ausnahmen, Build-Dateien oder an einer Schwelle (§3.6). In den
Commits der Nacharbeit gibt es kein `@Suppress`, `@SuppressWarnings` und kein `noqa` (§3.2). In den neuen Kommentaren
stehen keine Slice- oder Wellen-Kennungen und kein Konjunktiv über verworfene Alternativen (§3.7); ich habe nur gegrept,
kein Review der Kommentare gemacht.

**Einarbeitung des Reviews (F-1 bis F-11):**
- **F-1 (MEDIUM):** behoben. `twoColumns(...)` mit `equals g1/null`, `g1/2`, `null/null` in `find` und `count`; neue
  Verletzungen `RECORD_FIND_EQUALS_FIRST_ONLY` und `RECORD_COUNT_EQUALS_FIRST_ONLY` im Katalog, je `PERS-CT-10`.
- **F-2 (MEDIUM):** in der Sache behoben (`getConstraint`/`getColumn`), ungefahren (V-6).
- **F-3 (LOW):** behoben. `deletes` legt `del`/`del2` in getrennten Transaktionen an; neue Verletzung
  `RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH`. Ich habe die Wirkung nachgeprüft (Mutation M1).
- **F-4 (LOW):** behoben (KDoc des Adapters nennt `get` mit Sperre ohne Datensatz).
- **F-5 (LOW):** behoben (Plan Fragen 5 und 7 sagen jetzt, was der Durchstich hält).
- **F-6:** nicht behoben (V-3).
- **F-7, F-8, F-11:** nicht eingearbeitet (V-4).
- **F-9 (Zeilenlänge außerhalb `src/main`):** teilweise; die Nacharbeit bricht mehrere Zeilen um (`MemoryDoublesTest`,
  `ContractGateTest`, `MemoryRegistryAndAudit`).
- **F-10:** behoben, mit Nebenwirkung V-2.

**Die elf Fragen an den Architect (Plan §3):** ehrlich als offen geführt, nichts erfunden. Ich habe sie gegen den Code
gelesen.
- Frage 1 (`RecordCursor(position: List<TypedValue?>)`), 2 (`tenantId` Pflicht, nur `TEXT`/`BIGINTEGER`/`BOOLEAN` in
  `TypedValue`) und 3 (Typen der Felder von `Tenant`) stimmen mit `Persistence.kt` überein.
- Frage 3: Kein Fall speichert `keyDestructionPending = false` oder eine leere Liste. Das habe ich mit Mutation M3
  bestätigt (unten).
- Frage 4 (`PERS-CT-11` nennt die fünf Felder nicht): Die Fälle laufen unter dieser Zeile; `SPEC-441` Nr. 3 d) sagt
  „`insert` und `update` speichern jedes Feld unverändert".
- Fragen 5 bis 11: gewählt oder benannt; keine Lesart steht als Zusage in der DoD. Der Adapter weicht in `primary_key` →
  `CONFLICT` (Frage 10) ausdrücklich ab. Das ist der Fall `ARCH-NEG-03` aus `SPEC-082`, dessen Träger der Lauf der
  Port-Contracts gegen den Adapter ist (`wave-003-persistenz`, benannt).
- Offen: Die Antworten sind nicht datiert; die Zeile in `SPEC-441` Nr. 9 fehlt noch (V-4).

**Konformität PERS-CT-*, SPEC-441 Nr. 10, SPEC-082:**
- `PERS-CT-09`, `-10`, `-14`, `-18` und `ISO-01` bis `ISO-04` decken die Spalten Aufbau/Orakel der Zeilen in `SPEC-441`
  Nr. 9. Beim Teil `uuid` von `PERS-CT-14` setzt `RecordStoreContract` den Teil-Vermerk; `ContractGateTest` prüft, dass
  allein `PERS-CT-14` einen trägt.
- `SPEC-441` Nr. 10: `RecordStore` mit 8 Operationen braucht keine Teile; `.a-check.yml` ist nicht berührt.
- `SPEC-082`: Der Slice nennt keinen `ARCH-NEG`-Fall und ändert keine Regel, `architecture-check` ist nicht berührt.

## Mutationen (Stichprobe 3, Wegwerf-Worktree, engster Test)

Aufruf: `tools/repo/gradle.sh contract`, in der Wegwerf-Kopie auf `:blf-testing:test --tests '*ContractViolationTest'
--tests '*ContractGateTest' --tests '*MemoryDoublesTest'` verengt. Basis `3c42241d`.

| # | Mutation | Erwartung laut Plan | Ergebnis |
|---|---|---|---|
| M1 | In `RecordStoreRules.uniqueAndPrimaryKey` den Schritt „zwei Datensätze ohne Wert" samt Oracle entfernt | „färbt diesen Fall nicht mehr (Katalog würde rot)" | bestätigt: 788 Tests, genau 1 rot, `ContractViolationTest … record-store RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH FAILED` |
| M2 | `MemoryRecordStore.find`: Sperre der gelieferten Datensätze ausgeschaltet (nicht im Katalog) | `PERS-CT-09` hält die Sperre bei `find` | bestätigt: `ContractGateTest … vertragskonformes Testdouble` rot mit „PERS-CT-09 (memory): SHARED hinter wartender EXCLUSIVE …"; dazu 42 Katalog-Tests rot wegen der zusätzlichen roten Fälle |
| M3 | `MemoryTenantRegistry.stored`: `keyDestructionPending = false` und leeres `recordedDestroyedKeys` zu `null` normalisiert (nicht im Katalog) | Plan Frage 3: „kein Fall hält die Unterscheidung" | überlebt wie benannt: 0 rote Fälle von `tenant-registry`. Die Lücke ist im Plan ehrlich geführt, kein Befund |

Der Worktree ist entfernt, `git worktree list` zeigt ihn nicht mehr, im Repo blieb nichts.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `Persistence.kt`: `RecordStore` (8 Operationen), `RecordQuery`, `RecordCursor`, `RecordViolation`, `Tenant` gegen `SPEC-446` Nr. 3 und `SPEC-301` Nr. 1 | geprüft, ohne Befund |
| `RecordStoreContract.cases`: Fall-Kennungen und Teil-Vermerk gegen `SPEC-441` Nr. 9 | geprüft, ohne Befund |
| Plan-vs-Diff: Dateien der 8 Slice-Commits gegen Plan §3 | geprüft, ohne Befund |
| `spec/`, `.a-check.yml`, `solid`-Ausnahmen, Build-Dateien, Schwellen unverändert (§3.6) | geprüft, ohne Befund |
| Kein `@Suppress`/`@SuppressWarnings`/`noqa` im Diff (§3.2) | geprüft, ohne Befund |
| Kommentare im Diff: Konjunktiv, abwesender Text, Slice-/Wellen-Kennungen (§3.7) | gegrept, ohne Befund |
| Stempel (§3.8): Commits `8a1b0a56`, `3c42241d` ändern allein `stempel/`; kein Stempel von Hand | geprüft, ohne Befund (`make stempel-check` nicht gefahren, V-5) |
| `harness/README.md` §4: keine Zahl aus dem Bestand in der Zeile von `make durchstich` | geprüft, ohne Befund (Befund V-2 betrifft die Voraussetzung) |
| DoD gegen „Benannt statt gebaut": keine DoD-Zeile sagt Ungebautes zu (uuid, Adapter-Abweichungen, Löschlauf) | geprüft, ohne Befund |
| Schema `durchstich.sql` (fünf Spalten `blf_tenant`) gegen Adapter (`checkNotNull` bei fehlendem `since`) | geprüft, ohne Befund |
| Beleg von `make gates`, Durchstichen, „224 Fälle" | nicht geprüft, nicht gefahren (V-1, V-5) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Beleg der Durchstich-Targets fehlt auf dem verifizierten Stand · Voraussetzung der
Zeile mit der Nacharbeit entfallen · Doku sagt Gleichheit mit einem Adapter mit benannten Abweichungen · Plan hinter dem
Review; Träger einer Frage ist eine Rolle · Sensor-Beleg als Behauptung, nicht als Ausgabe · Erkennung der Verletzung
über Reflexion mit stillem Rückfall · Report-Form weicht von der Vorlage ab

## Verdikt

**Merge-blockierend:** nein für den Code. Die drei Port-Zeilen der DoD (Signaturen, Fälle, Verletzungen) sind gegen Code
und Spezifikation bestätigt, die drei Mutationen verhalten sich wie im Plan geführt. **Closure-blockierend:** ja, bis
V-1 aufgelöst ist. Die DoD-Zeile 1 („`make durchstich` grün") und die Beleg-Pflicht nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind erst erfüllt, wenn w3
`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` mit Exit 0 auf einem Stand ab `4c413343`
belegt, mit Spitze und Commit auf dem Hauptzweig. `make gates` ist nur als Behauptung bestätigt und gehört vor der
Closure als Ausgabe belegt (V-5).

**Übergabe an den Planner:**
- V-1 mit dem Beleg von w3 schließen.
- V-3: Doku-Update entscheiden und in §3 festhalten, entweder die Zeile in `eigenen-adapter-schreiben.md` anpassen oder
  „keine Änderung" begründen.
- V-4: Fragen zu `TEXT`-Ordnung (F-7) und „Seiten zu einem Datensatz" (F-8) als Fragen 12 und 13 in den Plan; je Frage 1
  bis 13 einen Ausgang in §7 führen.
- V-2: „1. Lauf Netz" in der Zeile von `make durchstich` wieder nennen.

Die Finding-Klassen gehen in die Closure §7. Dieser Bericht ersetzt keinen Sensor-Lauf: Bestätigt ist, was oben als
„bestätigt" steht, alles andere ist als offen gekennzeichnet.

Betroffene Pfade:
`/Development/open-iam/docs/plan/planning/in-progress/slice-151-recordstore-und-mandantensatz-rest-der-signaturen-und-faelle.md`,
`/Development/open-iam/docs/reviews/2026-12-04-slice-151-review.md`, `/Development/open-iam/harness/README.md`,
`/Development/open-iam/docs/user/eigenen-adapter-schreiben.md`.
