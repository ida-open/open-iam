# Verifikation slice-044: Der ganze Weg der Referenzanwendung als ein Target — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3 samt
„Plan des Laufs“ und „Fortgeschrieben nach dem Code“, §6) und die Spezifikation, nicht gegen den Diff; das hat das
Review getan.

**Gegenstand:** die Commits mit `slice-044` von `dabf19c` (Plan des Laufs) über `6da4b9e` (Bau), `93c25d8` (Doku),
`955a0ca` (Stempel), `8ae6470` (§3 nach dem Code) und `cfb9572` (Review) bis `53412e8` (Korrekturen zu F-1, F-3, F-7);
geprüft auf `53412e8` im Arbeitsbaum `open-iam-verif-044` (Zweig `verif-044`). Eine Implementer-Datei liegt nicht vor;
die Behauptung sind die DoD, die Commit-Folge, die Commit-Texte und die im Auftrag genannten Mutationen des
Implementers. §7 des Slice steht auf „Offen“ und trägt keine Belege.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w2. Implementer war w3, Review w1.

**Vorbehalt:** Rollen teilen sich Rechner. Dieser Rechner hat slice-043 implementiert, das auf der Warteschlange aus
slice-040 (w3) misst; am Weg von slice-044 — Plan, Code, Review — hat er nicht gearbeitet. Keine Einschätzung des
Implementers ist übernommen; jede Aussage über das Verhalten des Wegs unten ist mit einem eigenen Lauf belegt.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-044-ganzer-weg-als-ein-target.md` (§1 bis §8); Welle
  `wave-010-durchstich` §3
- Review [2026-12-01-slice-044.md](2026-12-01-slice-044.md) (0 HIGH, 1 MEDIUM F-1, 1 LOW F-7, 7 INFO)
- Accepted: [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 1, 4;
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3, 4 a), 7;
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (c)),
  [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) h),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f); `SPEC-225`, `SPEC-451` Nr. 6,
  `SPEC-314` Nr. 4 b), `SPEC-249`
- `GanzerWegTest.kt`, `referenzanwendung/build.gradle.kts`, `tools/repo/durchstich-keycloak.sh`, `tools/repo/gradle.sh`,
  `repo.mk`, `harness/README.md` §Sensors, `docs/developer/bauen-und-testen.md`; zur Mutation `AssignmentGate.kt`
  (`open-iam-access`) und `ObjectComponent.kt` (`blf-engine`)
- `AGENTS.md` §3 (3.1 bis 3.8)

## Urteil

**Der Liefer-Punkt und `make gates` sind bestätigt; das Review liegt vor, F-1 ist geschlossen.** `make
durchstich-ganzer-weg` fährt auf `53412e8` dreimal grün (Exit 0, `GanzerWegTest` 1 von 1, 2,5 s im Test, 39 bis 69 s
mit Compose), räumt Container und Volume ab und lässt den Baum unverändert. Jeder Schritt der DoD hat eine eigene
Zusicherung, und die Zusicherung „berechneter Wert zurückgeschrieben“, die keine bisherige Mutation traf, ist hier rot
belegt (VM-4). F-1 ist geschlossen: `governance` beider `EXECUTED`-Ereignisse wird als ganze Map verglichen; fehlt
`assignmentId` allein beim Entzug (VM-1) oder `identityId` bei beiden (VM-2, die Mutation M-C des Reviews), endet der
Lauf rot an `GanzerWegTest.kt:267`. `make durchstich-keycloak` (5 von 5) und `make durchstich` (31 von 31) bleiben nach
der Umstellung der Test-Tasks grün und fahren `GanzerWegTest` nicht.

**Kein Befund verlangt vor der Closure einen Ausgang im Code (kein HIGH, kein MEDIUM).** Ein LOW: Die Kette zählt zwei
`EXECUTED`-Ereignisse, unterscheidet aber nicht, welches die Zuweisung und welches der Entzug ist; mit fester
Objektversion im Audit-Ereignis bleibt der Weg grün (V-1, VM-3). Die INFO-Befunde sind Übergaben an die Closure der
Welle und Belege für die Ausgänge in §6.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **1 `make`-Target**, PostgreSQL und Keycloak aus Compose mit Digest, frischer Klon, ganzer Weg | bestätigt, mit V-1 | `make durchstich-ganzer-weg` → `durchstich-keycloak.sh ganzer-weg` → `gradle.sh ganzer-weg` → `:referenzanwendung:ganzerWegTest`, offline. Compose-Dateien unverändert, `make compose-pin-check` 11 Image-Zeilen grün. Arbeitsbaum mit leerem `build/` (44 Tasks ausgeführt). Je Schritt: Anlage der Abteilung `berichte` (`GanzerWegTest.kt:135`); `display_name` zurückgeschrieben (Z. 137, VM-4 rot); Zuweisung `ACTIVE`, Herkunft `RULE`, allein über Prozess und Schranke — der Test schreibt weder `iam_role_assignment` noch eine Relation und ruft `desiredState.changed` nicht, die Komposition nennt keinen `assignmentParticipant` (Z. 140–143); Auftrag `VERIFIED` und `viewer` über eigene Aufrufe der Admin-API zurückgelesen (Z. 144–145); Abteilung `vertrieb` (Z. 148); `ENDED`/`REVOKED` (Z. 150); Entzug `VERIFIED`, `viewer` entfernt, zurückgelesen, Konto bleibt (Z. 153–155). Die Zusagen zu `VERIFIED` und zum Entfernen hielten im Review M-A und M-B rot |
| `make gates` grün | bestätigt | `make gates; echo exit=$?` → `exit=0`, 41 s; `22 von 24 stempelbaren Einheiten uebernommen`, Stichprobe `test-blf-persistence-postgresql-jdk21` und `test-blf-process-jdk25` `PASS`; `stempel-check: Selbstprobe und Stempel gueltig`; `d-check: 407 Datei(en) geprüft, 0 Befund(e)`; Architektur `gesamt: 0 Befund(e)`, Fixtures 19 Beispiele wie erwartet. Kein Stempel geändert: `53412e8` berührt keinen Eingang des Rahmens |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report von w1, Implementer w3. F-1, F-3, F-7 in `53412e8` korrigiert; F-1 hier rot belegt (VM-1, VM-2), F-3 (KDoc nennt den Takt) und F-7 (Kopplung nennt den Aufruf) im Text bestätigt, mit V-4 |
| Doku-Update | bestätigt, mit Review F-9 | `harness/README.md` §Sensors: Zeile `make durchstich-ganzer-weg` unter den Werkzeugen mit Bindung an [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e); `bauen-und-testen.md` Tabelle und Absatz; `make help` kennt das Target. F-9 (Zeile `make durchstich` ohne Compose-Pfad) ist offen |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen bis Closure | siehe §Offen bis Closure |

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `open-iam-verif-044` auf `53412e8`, Last ≈ 0,1 bei 8 Kernen. Jede Mutation lag allein im
Arbeitsbaum und wurde nach ihrem Lauf mit `git checkout --` zurückgesetzt; `git status` danach leer. `make` meldet ein
gescheitertes Target mit Exit 2.

| Befehl bzw. Probe | Erwartet | Exit | Maßgebliche Zeilen |
|---|---|---|---|
| `make durchstich-ganzer-weg`, drei Läufe | grün | 0 / 0 / 0 | `GanzerWegTest` tests=1 failures=0; Testzeit 2,53 / 2,57 / 2,55 s; Wandzeit 69 s (erster Lauf, Übersetzen), 40 s, 39 s; danach kein Container und kein Volume `openiam-keycloak-*` |
| VM-1 `AssignmentGate.changed`: `assignmentId` in `governance` allein bei `ACTIVE`, der Entzug ohne | rot an `governance` | 2 | `governance von Zuweisung und Entzug ==> expected: <[{…, assignmentId=…}, {…, assignmentId=…}]> but was: <[{…, assignmentId=…}, {identityId=…, roleId=…}]>` (`GanzerWegTest.kt:267`) |
| VM-2 (= M-C des Reviews) `governance` ohne `identityId` | rot an `governance` | 2 | dieselbe Zeile, beide Maps ohne `identityId` |
| VM-3 `objectRef` des Audit-Ereignisses mit fester Version 1 statt der Version der Zuweisung | Zuweisung und Entzug unterscheidbar | 0 | grün (V-1) |
| VM-4 `ObjectComponent.writeBack` schreibt nichts und liefert `false`, der Auftrag endet trotzdem | rot an `display_name` | 2 | `display_name zurückgeschrieben: nicht erreicht; Neuberechnung [COMPLETED], Instanzen [COMPLETED], Zuweisungen [(ACTIVE, null, RULE)], Aufträge [VERIFIED]`; nach voller Frist, 104 s |
| `make durchstich-keycloak` | grün, ohne `GanzerWegTest` | 0 | `KeycloakDurchstichTest` tests=5 failures=0; allein dieser Bericht unter `keycloakTest/` |
| `make durchstich` | grün, ohne `GanzerWegTest` | 0 | `DurchstichTest` 7, `NeuberechnungTest` 10, `ProvisionierungsspeicherTest` 3, `ProzessTest` 11, je 0 Fehler |
| `bash tools/repo/durchstich-keycloak.sh foo` | Aufruf-Meldung | 2 | `Aufruf: durchstich-keycloak.sh [keycloak\|ganzer-weg]`, vor jedem Start von Compose |
| `gradle.sh ganzer-weg` ohne `OPENIAM_DURCHSTICH_JDBC_URL` | Abbruch vor Gradle | 2 | `OPENIAM_DURCHSTICH_JDBC_URL fehlt — make durchstich-keycloak oder make durchstich-ganzer-weg` |
| `shellcheck` beider Skripte | grün | 0 | — |
| `make gates` | grün | 0 | siehe DoD |
| `make docs-check` mit diesem Bericht | grün | 0 | `d-check: 408 Datei(en) geprüft, 0 Befund(e)` |

## Entscheidungen gegen die Umsetzung

| Entscheidung | Zusage | Ergebnis |
|---|---|---|
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 1 | kein Werkzeug ohne Pin oder Inventar | konform: kein neues Werkzeug, kein neues Image; `environment-check-repo` und `build-tools-verify` in `make gates` grün |
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4 | Compose mit Digest, Endpunkte und Zugangsdaten aus der Umgebung | konform: dieselben Compose-Dateien wie `make durchstich-keycloak`; Geheimnis je Lauf aus `/dev/urandom`, an den Test allein über die Umgebung, nicht als Argument; Umgebung samt Volume beim Ende entfernt |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 | Tests mit Testumgebung nie gestempelt, eigener Task | konform: `ganzerWegTest` im Quellsatz `durchstich`, `durchstichTest` schließt den Tag aus, `keycloakTest` nimmt allein `keycloak`; Spannung zum Wortlaut von Nr. 3 siehe Review F-6 |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a), 7 | Rahmen-Änderung fährt alle Einheiten, Stempel allein aus dem Lauf | konform: `955a0ca` erneuert 24 Stempel nach der Änderung an `gradle.sh` und `repo.mk`; auf `53412e8` übernimmt `make test` 22 und fährt die Stichprobe `PASS` — die Stempel passen zu ihrem Hash |
| [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) | Architektur-Prüfung | konform: 0 Befunde; der Diff berührt keinen Produktivcode |

**Spezifikation:** `SPEC-451` Nr. 6 — die Schranke meldet über `DesiredStateParticipant`, die Basiskomposition bindet
ihn an `open-iam-provisioning`; das trägt der Weg. Dass Objektänderungen die Provisionierung nicht über
`MutationParticipant` erreichen, nennt §3 als benannte Abweichung. Lastenheft, Spezifikation und Sicht sind im Diff
unverändert.

## Plan gegen Code

| Plan-Stelle | Code | Ergebnis |
|---|---|---|
| §3 Tabelle, fünf Zeilen | jede Datei wie genannt; Komposition unverändert | konform |
| §3 Nr. 1 echte Schranke, Double bleibt in `KeycloakDurchstichTest` | so umgesetzt; `make durchstich-keycloak` 5 von 5 | konform |
| §3 Nr. 2 Rolle per SQL mit `approval_required = false` | `GanzerWegTest.kt:102`; Grenze in der KDoc genannt | konform |
| §3 Nr. 3 Abfolge, Warten auf Zustände, Frist mit gelesenem Zustand | so umgesetzt; Meldung unter VM-4 nennt alle Zustände | konform; volle Frist auch bei Endzustand (Review F-8) |
| §3 Nr. 4 drei Worker nebeneinander, Provisionierung im Takt des Tests | so umgesetzt; seit `53412e8` als Grenze in der KDoc | konform |
| §3 Nr. 5 Kette nachgerechnet, je ein `EXECUTED` für Zuweisung und Entzug mit Identität und Rolle | Wurzel, Anschluss, Hash, Sequenz, Kopf; `governance` beider Ereignisse vollständig | konform bei `governance` (VM-1, VM-2); „für Zuweisung und Entzug“ allein als Anzahl (V-1); `governance` im Hash weiter ohne Fall (Review F-2) |
| §3 Nr. 6 Target über das vorhandene Skript, offline | so umgesetzt | konform |
| §3 Nr. 8 Mutationen (a) bis (c) vor Handoff | kein Beleg im Repo | V-3 |
| §3 „Fortgeschrieben nach dem Code“ | dritte Instanz, kein Audit der Provisionierung, kein `MutationParticipant`, Konto bleibt | bestätigt: VM-4 zeigt ohne Rückschreiben eine Instanz statt drei; kein Audit-Schreiben in `open-iam-provisioning` (V-7) |
| §1 Out-of-Scope | keine Funktion in Kern und IAM-Modulen geändert, keine Messung, keine Entscheidung über Abweichungen | konform: Diff allein in Test, Build, Skripten, Doku, Stempel |

## Hard Rules (`AGENTS.md` §3)

| Regel | Ergebnis |
|---|---|
| 3.1 Gepinnte Werkzeuge | konform: kein neues Werkzeug; neues Target in `repo.mk` mit Zeile in `harness/README.md` §Sensors |
| 3.2 Suppression-Verbot | konform: kein `@Suppress` im Diff |
| 3.3 git mv | konform: Moves `71bf9d5`, `d005a2f` rein; kein Move im Bau |
| 3.4 Straten ohne Abwärtsverweis | konform: kein Spec-Stratum berührt |
| 3.5 Accepted-ADRs | konform: keine ADR-Datei berührt |
| 3.6 Lockerung nur mit ADR | konform: keine Schwelle gesenkt; das Target ist Werkzeug, kein Gate |
| 3.7 Kommentare | konform im Inhalt; Form siehe V-4 |
| 3.8 Stempel allein aus dem Lauf | konform: `955a0ca` nach `make gates`; auf `53412e8` passen alle 24 zu ihrem Hash |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW | Plan §3 Nr. 5 sagt je ein `EXECUTED` „für Zuweisung und Entzug“ zu. Die Kette prüft zwei `EXECUTED` mit gleicher `governance`, aber nicht, welches Ereignis die Zuweisung und welches der Entzug ist. Ohne `transition` in `governance` (bekannte Lücke, slice-042 V-2) trägt allein `objectRef.version` (1 bzw. 2) den Unterschied; mit fester Version 1 bleibt der Weg grün (VM-3). Eine Regression, nach der der Entzug im Audit wie eine zweite Zuweisung aussieht, fiele nicht auf. | Plan §3 Nr. 5; [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) h); `SPEC-314` Nr. 4 b) | `GanzerWegTest.kt` · `assertEquals(listOf("EXECUTED", "EXECUTED"), changes.map { it.outcome })` (Z. 260) |
| V-2 | INFO | Der Vergleich aus `53412e8` hält `governance` auf genau `identityId`, `roleId`, `assignmentId` fest. `SPEC-314` Nr. 4 b) führt `transition` als Pflichtfeld (ohne `?`); die Abweichung ist bekannt (slice-042 V-2, im Register). Wird sie zur Spec hin geschlossen, wird `GanzerWegTest` rot und muss mitgezogen werden. Übergabe an den dritten Closure-Punkt der Welle. | `SPEC-314` Nr. 4 b); wave-010-durchstich §3 | `GanzerWegTest.kt` · `` `governance` nennt genau Identität, Rolle und `` (Z. 232) |
| V-3 | INFO | Die Mutationen (a) bis (c) aus Plan §3 Nr. 8 haben im Repo keinen Beleg: kein Commit-Text, §7 „Offen“. Dieser Bericht hat sie nicht wiederholt; belegt sind hier VM-1 bis VM-4, im Review M-A bis M-D. Die Closure-Notiz nennt Ergebnis und Ort der Mutationen des Implementers oder lässt die Zusage fallen. | Plan §3 Nr. 8 | Slice §3 · „Mutationen vor Handoff, je in einer Wegwerfkopie des committeten Stands“ |
| V-4 | INFO | Die Korrektur zu F-7 hat Zeile 12 des Kopfs nicht umbrochen: 192 Zeichen, die übrigen Kopfzeilen enden bei 123. Inhalt zutreffend; kein Gate liest Skripte auf Zeilenlänge. | `AGENTS.md` §3.7 | `tools/repo/durchstich-keycloak.sh` · `` # ihn fort; Projekt und Compose-Dateien bekommt er ueber gradle.sh. Im Aufruf `ganzer-weg` haelt kein Test `` (Z. 12) |
| V-5 | INFO | Daten für Risiko 2 in §6 („zeitabhängig und unzuverlässig“): sechs Läufe erreichten das Ende des Wegs (drei ohne Mutation, VM-1 bis VM-3), Testzeit 2,5 bis 2,7 s gegen eine Frist von 60 s je Warten, Takt 50 ms, Last ≈ 0,1. Unter VM-4 lief die Frist voll aus (Review F-8). Ein Rechner, ohne Last; nicht unter Last geprobt. | Slice §6 Risiko 2 | Slice §6 · „Drei Worker hintereinander machen das Target zeitabhängig“ |
| V-6 | INFO | Daten für Risiko 1 in §6 (Annahmen der Tests von slice-041 gegen die Schranke aus slice-042): `make durchstich-keycloak` 5 von 5 und `make durchstich` 31 von 31 grün auf demselben Stand; das Double in `KeycloakDurchstichTest` und die echte Schranke im ganzen Weg laufen beide. | Slice §6 Risiko 1 | Slice §6 · „Die Annahmen der Tests von `slice-041`“ |
| V-7 | INFO | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c) verlangt für jedes Ergebnis eines Auftrags ein Audit-Ereignis, die Messmethode von [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) Audit-Assertions. `open-iam-provisioning` schreibt kein Audit (kein Treffer für `audit` oder `PROVISIONING_RESULT` unter `src/main`); der Weg prüft entsprechend keines. §3 benennt das (slice-041 Nr. 9) — es ist eine der Abweichungen, die der dritte Closure-Punkt der Welle entscheidet, kein Befund an der Lieferung. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c); wave-010-durchstich §3 | Slice §3 · „Kein Audit-Ereignis der Provisionierung in der Kette“ |

## Nicht geprüft

- Ein frischer Rechner: Images lagen lokal, der Netz-Abruf beim ersten Lauf und `.viper.sh` auf leerem Home liefen
  nicht. „Frischer Klon“ ist hier ein neuer Arbeitsbaum mit leerem `build/` und der Werkzeug-Verknüpfung des Rechners.
- Die Mutationen (a) bis (c) des Implementers und M-A, M-B, M-D des Reviews nicht wiederholt; M-C als VM-2 wiederholt.
  `53412e8` ändert die Nachrechnung des Hashes nicht, F-2 ist damit unverändert offen.
- Läufe unter Last, zwei gleichzeitige Läufe auf einem Rechner, ein zweiter Rechner.
- Inhalt der Lauf-Logs auf das Geheimnis nicht durchsucht; das Skript übergibt es allein über die Umgebung.

## Offen bis Closure

- DoD: keiner der Punkte ist abgehakt; DoD 1 mit V-1.
- Ausgänge der Review-Befunde F-2, F-4, F-5, F-6, F-8, F-9; F-4 bis F-6 gehen laut Review an die Closure der Welle,
  dazu V-2 und V-7 an den dritten Closure-Punkt.
- Ausgänge der zwei Risiken aus §6, mit den Daten aus V-5 und V-6.
- Closure-Notiz mit Lerneintrag; Finding-Klassen des Reviews und dieser Verifikation in §7, Beobachtungs-Register
  fortschreiben oder „keine Beobachtung“; die Mutationen des Implementers belegen oder streichen (V-3).
- Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.
