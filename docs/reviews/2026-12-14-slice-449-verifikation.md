# Verifikations-Report: slice-449 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-14-slice-449-review.md`). Es folgt keine weitere Nachschau.

**Gegenstand:** slice-449, Zweig `slice-449`, Kopf `2be6c0f05`. Basis `d05bd69f5`; `main` steht auf `485ee278b` und
liegt im Zweig (Merge `5ac63f4a1`). Nacharbeit zum Review: `c26e24c98` (KDoc und Tags, Plan §3) und `2be6c0f05`
(Matrix).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff. Die Läufe unten habe ich selbst gefahren, unter `systemd-run --scope` mit
`MemoryMax` und `timeout`; vor jedem Lauf `free -g` (20 GB verfügbar) und `pgrep -ax make` (höchstens ein fremdes
`make gates` eines anderen Slice). Kein `make gates`, kein `make test`, kein E2E-Target, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `git diff --stat d05bd69f5..HEAD -- ':!docs' ':!stempel'` und gegen `main` (`485ee278b`) | gleich: 8 Dateien, 185 Zeilen hinzu, 0 weg — `AuditEventDraftTest`, `AuditIdentityChangesTest`, `AuditSourceAndTargetChangesTest`, `RecalculationJobTest` (`blf-api`), `CommandRecordJsonTest`, `PersistenceSettingsTest`, `PostgresPolicyBudgetTest`, `PostgresUnitOfWorkTest` (Persistenz). Kein Hauptcode, nichts unter `tools/repo/solid/`, keine Änderung an `spec/`, `Makefile`, `repo.mk`, `tools/repo/durchstich*`: kein E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Dateien des Zweigs außer Kotlin: Matrix, Plan, Review, Stempel, und die von `main` gekommenen Pläne slice-450 und slice-451 |
| Nur-Kommentare-Vergleich, Basis gegen Kopf und `main` gegen Kopf (eigenes Wegwerfskript; Kommentare, auch geschachtelte, außerhalb von Zeichenketten, Raw-Strings und Zeichenliteralen entfernt, Leerzeilen und Einrückung getrimmt) | alle 8 Dateien gleich (Zeilen: 29, 42, 59, 69, 293, 321, 309, 35) |
| Gegenprobe des Vergleichs | `//` und `/*` in Literalen bleiben, `'"'` bleibt, Kommentar fällt; Mutation `assertEquals` zu `assertNotEquals` in der ersten Datei: ungleich; in `RecalculationJobTest` die Mutation `assertThrows` zu `assertThrowsX`: ungleich |
| Zählung (Wegwerfskript über `git show <Stand>:<Datei>`; Fälle = `@Test`, `@TestFactory`, `@ParameterizedTest`, `@RepeatedTest` in `src/test`, Tag am Fall oder an der Klasse), Fälle / mit Tag je Modul | Basis: `blf-api` 96/50, Persistenz 60/32, Archiv 2/2 (ohne Tag 46 + 28 + 0 = 74); Kopf: 96/87, 60/42, 2/2 (ohne Tag 9 + 18 + 0 = 27). `build/spec-abdeckung/faelle.tsv` (07:28, vor dem Matrix-Commit, Inhalt zum Kopf passend): eindeutige Unit-Fälle mit `SPEC-`-Kennung 87, 42, 2 — gleich |
| `make stempel-check` (dreimal) | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 stempelbaren Einheiten übernommen, Stichprobe rotiert (`fixtures-umzugsbilanz`, `test-open-iam-provisioning-jdk25`) PASS; keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `stempel/` trägt die drei `integration-*`-Stempel |
| `make solid-check` | Exit 0, 1 Befund (`SOLID-ZEIT-01` PASS einer bestehenden Ausnahme in `TenantModelPolicyTest`), 0 FAIL; `tools/repo/solid/` unberührt |
| `make umzugsbilanz` | PASS; Basis `485ee278b`; Fälle 2309 gegen 2309; bilanzpflichtig 0, Befunde 0 |
| `make spec-abdeckung-selbsttest` | Exit 0; PASS, 24 Beispiele, 47 Mutationen |
| `git diff --stat --diff-filter=D d05bd69f5..HEAD -- stempel` | leer: kein Stempel gelöscht |
| `git status` | sauber (vor diesem Report) |
| `git merge-tree --write-tree HEAD main` | Exit 0, keine Konflikte |
| `.harness/state/gates-passed.head` / `.diffsha` | Kopf-Datei `5ac63f4a1` (nicht `2be6c0f05`); `gates-passed.diffsha` (07:24) `652e657b…` gegen `tools/harness/working-tree-hash.sh` jetzt `f8d92ac3…`: der Nachweis gehört zu einem früheren Inhalt (siehe A-1) |
| `make docs-check-host` | siehe Commit-Nachricht |

`make spec-abdeckung` habe ich nicht neu gefahren (es führt `make test` aus, schwer; ein fremdes `make gates` lief).
Die Matrix (`docs/developer/spec-abdeckung.md`, Commit `2be6c0f05`) liegt nach dem letzten Merge von `main`
(`5ac63f4a1`) und nach dem letzten Quellcommit (`c26e24c98`); die Messdatei stimmt mit der Zählung am Kopf überein.

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Zuordnen: jeder Fall der Gegenstandsliste (68) trägt `@spec` oder steht mit Grund da; Kandidaten abgearbeitet | **am Code erfüllt; Gründe in §3, nicht in §7 (A-2)** | 47 getaggt, 21 ohne Tag mit Grund und Suchbegriffen in der Tabelle in Plan §3 (8 `blf-api`: JVM-Konstruktoren 4, `CauseSet` 1, `ErrorCode` 2, `Recalculation` 1; 13 Persistenz: `PersistenceSettings` 1, `VaultSetup` 3, `ConnectionPool` 8, `Bind` 1); 21 + 47 = 68; jeder Kandidat aus §1 ist abgearbeitet (getaggt oder in der Tabelle) |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit nach dem letzten Merge | **erfüllt, nicht neu gefahren** | siehe oben; Review hat den Lauf gefahren (Exit 0, 0 Befunde), Nacharbeit hat die Matrix neu erzeugt; Selbsttest PASS |
| 3 | `make gates` grün; Stempel committet; `make stempel-check` ohne Einheit ohne gültigen Stempel; `make umzugsbilanz` ohne Wegfall | **teilweise belegt (A-1)** | `make stempel-check` und `make umzugsbilanz` selbst grün; kein Stempel gelöscht; ein Gate-Nachweis zum Kopf liegt nicht vor |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-14-slice-449-review.md`; F-1 bis F-8 unten |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | nur Testkommentare, Matrix, Stempel, Plan, Review |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 7 | Beobachtungs-Register fortgeschrieben; §7 nennt Beleg oder Ausgang | offen (Closure) | nichts unter `docs/plan/planning/observations/` im Diff |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Laufs |

**DoD gegen „Ausdrücklich NICHT“ (§1) und Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1 ausschließt. Es gibt
keine neuen Fälle und keine geänderten Assertions (Nur-Kommentare-Vergleich), keinen Tag an einem der sechs Fälle von
slice-448 (Zählung: 27 ohne Tag = 21 + 6), keine Tags in Hilfsdateien, keine Änderung an Fällen mit Tag aus slice-419,
keine neuen Sätze in `spec/`, keinen strengen Modus, kein Umbenennen (`make umzugsbilanz` PASS), keine Fälle aus
`src/integration`. Die Slice-Nummern im Plan (`slice-307`, `-309`, `-338`, `-340`, `-347`, `-350`, `-419`, `-426`,
`-428`, `-445`, `-448`, `-449`) haben je einen Träger unter `docs/plan/planning/`. Die Kommentare im Diff nennen
keine Slice-, Befund- oder Wellen-Kennung (Suche über die hinzugefügten Zeilen ohne Treffer; AGENTS.md §3.7).

---

## Die Befunde des Reviews

| ID | Stand | Beleg |
|---|---|---|
| F-1 | **geschlossen** | `AuditIdentityChangesTest` „Ruhende Stellungen …“: KDoc „`linkRef` führt die Rollen-, Angebots- oder Kampagnenkennung als UUID-Text“, Tags `SPEC-341 Nr. 3 a)` und `SPEC-314 Nr. 8 b)`; die Verneinung ist weg. `SPEC-314` Nr. 8 b) geöffnet: „UUID in Kleinbuchstaben … sind `roleId`, `offerId`, … `campaignId`“; `SPEC-341` Nr. 3 a) nennt `linkRef` als `ref` der Stellung. Rumpf: UUID-Text gilt, „campaign-1“ und „1-2-3-4-5“ scheitern |
| F-2 | **geschlossen** | `AuditEventDraftTest` Policy-Werte: Tags `SPEC-480 Nr. 6 b)`, `SPEC-497`, `SPEC-267 Nr. 11 a) und b)`; KDoc „… den Aussteller-Parameter `TOKEN_RSA_MIN_BITS` und die beiden Transport-Parameter“. `SPEC-480` Nr. 6 b) nennt `policyChange { parameter = "TOKEN_RSA_MIN_BITS", scope = … }`, `SPEC-497` die Grenzen 2048 bis 4096 |
| F-3 | **geschlossen** | `AuditEventDraftTest` Allowlist und Regelpaket: `SPEC-336 Nr. 1 und Nr. 3`; Nr. 1 (geöffnet) trägt `ALLOWLIST_CHANGE` mit `REJECTED` ohne `allowlistChange` |
| F-4 | **geschlossen** | `AuditSourceAndTargetChangesTest` „Ersetztes Konto …“: `SPEC-366 Nr. 3 e)` und `SPEC-365 Nr. 5 f)`; Nr. 5 f) (geöffnet): „`REPLACED` … und dem bestätigenden Principal als `actor`“ |
| F-5 | **geschlossen** | `AuditIdentityChangesTest` „Restore-Marker …“: `SPEC-123 a)` mit KDoc „ein Restore ändert keinen rechterelevanten Wert“; `SPEC-123` a) (geöffnet): „`rightsChange` nur bei Änderungen rechterelevanter Werte und Beziehungen“. Das Review (F-5) war „vergessene Zuordnung“; der Grund `NON_MUTATION_ACTIONS` steht nicht mehr im Bestand |
| F-6 | **geschlossen** | `PostgresPolicyBudgetTest` „Verbindungsverlust …“: `SPEC-382 Nr. 1 b)`, KDoc beschränkt auf den geprüften Teil („prüft nicht, auf welche `TransactionFailed` der Träger ihn abbildet“); `SPEC-382` Nr. 1 b) (geöffnet) nennt `SPEC-441` Nr. 2 für `TransactionFailed`. Rumpf: `assertSame(original, assertThrows<SQLException> …)`, keine Abbildung |
| F-7 | **geschlossen** (INFO) | `Rückführung …`: `SPEC-239 Nr. 5 und Nr. 7 b)` und `SPEC-239 Nr. 2 und Nr. 7 (Systemkontext der technischen Phasen)`, KDoc „`grantId` bei `TARGET_APPLY` und `MIGRATION` … gilt so im Code; Nr. 5 nennt `grantId?` ohne Bedingung“ (Spec geöffnet: Nr. 5 `grantId?`, Nr. 2 `system`/`provisioning-worker`; stimmt); `Verweisentfernung …`: `SPEC-501 Nr. 7 a), b), d) und e)`; `Quellenlauf Bestandsaufnahme …`: `SPEC-366 Nr. 3 c) und d)` und `SPEC-359 Nr. 10 b)`, KDoc zu den Ausgängen; Kontofreigabe: `SPEC-483 Nr. 9 b) und d)`. Zu Nr. 7 (SPEC-501) siehe INFO V-1 |
| F-8 | **geschlossen am Plan** (INFO) | Plan §3: Tabelle „Fälle ohne Tag (21 im Slice nach dem Review …)“ mit Grund und Suchbegriffen je Gruppe. Die drei berichtigten Gründe stimmen: (a) JVM-Konstruktoren: „Kein Satz nennt …; der Stand von `make port-signaturen-check` ist nach `SPEC-532` Anm. 7 Nr. 1 keine Kompatibilitätsaussage“ (Spec geöffnet: Anm. 7 Nr. 1 „Der Stand ist keine Kompatibilitätsaussage“; die Suche nach „JVM-Konstruktor“ und „Defaultmaske“ in `spec/specification.md` bleibt ohne Treffer); (b) `ErrorCode`: `SPEC-204` Nr. 2 nennt `make usability-check`, das Target gibt es nicht; (c) `Recalculation`: `SPEC-004` i) legt die Gleichheit nahe, sagt sie nicht |

**Spec-Stellen selbst gelesen:** `SPEC-314` Nr. 8 b), `SPEC-341` Nr. 3, `SPEC-480` Nr. 6 b) und `SPEC-497`,
`SPEC-336` Nr. 1,
`SPEC-365` Nr. 5 f), `SPEC-123` a), `SPEC-382` Nr. 1 b), `SPEC-239` Nr. 2, 5, 7, `SPEC-501` Nr. 3 und 7, `SPEC-366`
Nr. 3 d) und e), `SPEC-483` Nr. 9 d), `SPEC-514`, `-515`, `-530`, `SPEC-532` Anm. 7, dazu die Rümpfe von
Rückführung, Verweisentfernung, Quellenlauf, Ersetztes Konto, Kontofreigabe, Ruhende Stellungen, Verbindungsverlust
und `AuditEventDraftTest` (Kettenkennung). 12 von 47 Tags; kein Tag nennt mehr, als sein Rumpf prüft. Jede „nennt …
nicht“-Aussage dieser Fälle stimmt: `SPEC-514`, `-515`, `-530` nennen den Code `INSTALLATION_CONFIGURATION_INVALID`,
nicht den Ausnahmetyp (Spec: die Wörter `IllegalArgumentException` stehen dort nicht); `SPEC-483` Nr. 9 d) nennt
`confirmedBy`; `SPEC-366` Nr. 3 c) nennt `REJECTED`; die Suche nach den Typ- und Kennungsnamen ergab keinen Satz, der
eine Verneinung widerlegt.

---

## Befunde

Keine Verletzung von DoD, Plan, ADR oder Hard Rule am Code. Zwei Auflagen zur Closure und zwei Hinweise.

**A-1 (DoD 3, Closure):** Zum Kopf `2be6c0f05` liegt kein Gate-Nachweis vor: `.harness/state/gates-passed.head` nennt
`5ac63f4a1`, `gates-passed.diffsha` stimmt nicht mit dem Hash des jetzigen Arbeitsbaums überein. Die KDoc-Änderungen
der Nacharbeit (`c26e24c98`) und die Matrix (`2be6c0f05`) stehen nach dem Lauf von 07:24. `make stempel-check` ist am
Kopf grün, also gehören die Stempel zu den Quellen; der Lauf von `make gates` am Stand, der nach `main` geht (nach dem
Merge von `main` mit slice-445 und slice-441 muss die Matrix ohnehin neu entstehen), ersetzt den Nachweis. Stelle:
DoD-Zeile „`make gates` grün“ in Plan §2.

**A-2 (DoD 1, Closure):** DoD und §1 verlangen, dass ein Fall ohne Tag „in §7 mit Grund“ steht. Die Gründe stehen in
der Tabelle in Plan §3; §7 ist leer. Die Closure-Notiz in Plan §7 nennt die 21 Fälle je Gruppe mit Grund oder verweist
auf die Tabelle in §3 (ein Satz genügt, keine zweite Fassung).

**V-1 (INFO, blockiert nicht):** `AuditIdentityChangesTest` „Verweisentfernung …“: Der Rumpf prüft `actor = system`
als Abweisung; `SPEC-501` Nr. 3 („Systemkontexte werden abgewiesen“) trägt das und steht nicht im Tag, das KDoc
sagt nur, Nr. 7 nenne den Akteur nicht. Der Satz stimmt; die Zuordnung ist weiter als der Tag.

**V-2 (INFO):** `AuditSourceAndTargetChangesTest` „Quellenlauf …“: Das KDoc sagt „jeder andere Ausgang als `EXECUTED`
und `REJECTED` wird abgewiesen, gilt so im Code; Nr. 3 c) nennt allein `REJECTED`“; `SPEC-123` d) nennt die Menge
allgemein. Die Aussage stimmt; ein Tag auf `SPEC-123 d)` wäre möglich.

---

## Zahlen

| Größe | Plan / Auftrag | Gemessen |
|---|---|---|
| Fälle in den drei Modulen | 158 | 96 + 60 + 2 = 158 |
| ohne Tag vorher | 74 | 46 + 28 + 0 = 74 |
| ohne Tag jetzt | 27 | 9 + 18 + 0 = 27 |
| davon slice-448 | 6 | 1 (`blf-api`) + 5 (Persistenz); 27 − 6 = 21 |
| im Slice getaggt | 47 von 68 (vorher 0) | 87 − 50 = 37, 42 − 32 = 10; 47 |
| Plan §1, §3, DoD | 68 = 45 + 23 | gleich; 45 `blf-api` + 23 Persistenz; die Tabelle der 21 summiert 8 + 13 |

---

## Offen für die Closure (nur benannt)

- **Abweichungen und Spec-Lücken mit Träger:** die sechs Fälle bei slice-448; die Verneinungen „Kein Satz nennt …“ der
  21 Fälle (JVM-Konstruktoren, Gleichheit `CauseSet`, Namensform der Codes und fehlendes `make usability-check` nach
  `SPEC-204` Nr. 2, Bezeichner der Einrichtung des Tresors, Zweige des Vorrats, JDBC-Bindung) sind Lücken der
  Spezifikation und gehören dem Architect; Träger: slice-448 oder ein neuer Slice in `open/`.
- **Flackernder Fall:** `EngineContractsTest` „voller Puffer …“ in `blf-testing` (einmal rot, beim Wiederholen grün):
  das Register führt `BEO-ALL/flackernder-fall-unter-last` (Belege `slice-361`, `slice-401`); die Closure fügt den
  Beleg dieses Laufs an.
- **Restrisiko `NON_MUTATION_ACTIONS`:** Eine Größe im Code trägt nach `SPEC-123` a) die Aktionen ohne `rightsChange`;
  `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` führt sie (Beleg `slice-420`); weiter offen, kein Fehler
  dieses Slice.
- **Matrix und Stempel nach dem Merge** von slice-445 und slice-441 in `main`: neu erzeugen, nie von Hand lösen
  (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`); `git merge-tree` heute ohne Konflikt.
- **Risiken §6:** (1) Tag ohne Rumpf-Deckung — eingetreten und behoben (F-2 bis F-4, F-7), Ausgang „eingetreten“;
  (2) Verneinung ohne Suche — eingetreten (F-1), behoben, Suchbegriffe im Plan §3; (3) Eingang vieler Einheiten —
  eingetreten, `make stempel-check` grün; (4) veraltete Matrix — entfallen am Kopf, weiter offen nach dem
  nächsten Merge.

---

## Verdikt

**Erfüllt mit Auflagen.** Der Diff ist reiner Kommentar (Vergleich und Gegenprobe), kein Hauptcode, keine Spec, kein
E2E-Auslöser; die Zahlen aus Plan, DoD und Messung stimmen; F-1 bis F-8 sind geschlossen; die gelesenen Tags tragen,
was ihr Rumpf prüft. Auflagen, beide zur Closure: **A-1** `make gates` am Stand, der nach `main` geht (Gate-Nachweis
passt nicht zum Kopf); **A-2** Plan §7 trägt die Gründe der 21 Fälle oder verweist auf die Tabelle in §3. V-1 und V-2
blockieren nicht.
