# Review-Report: slice-152 (Verifikation) — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 3, LOW 1, INFO 4.

**Review-Art:** Verifikation nach Modul 11 (DoD und Spec, Plan-vs-Code), andere Maschine als der Bauer (Bauer: w3).

**Gegenstand:** `origin/main` @ `3d3674ea`. Verifiziert in der Wegwerf-Kopie `../open-iam-ver152` (detached), die ist
entfernt. Slice-152-Commits: `0713f9ce`, `f6255c2b`, `a0749e04`, `a8a8f820`, `d4157cf0`, `a34770b9` und die
Stempel-Commits.

**Skill:** `.harness/skills/reviewer.md` und Baseline-Regelwerk Modul 11 · **Modell:** Sonnet 5.5 · **Datum:**
2026-12-04

**Eingangs-Kontext:**
- Plan `slice-152` (§1 bis §3, §6)
- Review `docs/reviews/2026-12-04-slice-152-review.md` (0 HIGH, 5 MEDIUM, 3 LOW, 4 INFO) und die Nacharbeit `a34770b9`
- `SPEC-450` Nr. 10, `SPEC-500`, `SPEC-501` Nr. 11, `SPEC-358`, `SPEC-509` Nr. 1, `SPEC-304` Nr. 1, `SPEC-299` Nr. 2,
  `SPEC-081`
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`)
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4
- `slice-136` (done), `slice-175` (done), `slice-179` und `slice-185` (open)

**Läufe dieses Verifiers**, alle ohne Docker und ohne `make gates`:
- `bash tools/repo/gradle.sh contract` (blf-testing und open-iam-testing): grün.
- `bash tools/repo/contract-test.sh`: Status PASS, 299 Fälle PASS (blf-testing 280, open-iam-testing 19). Das deckt
  sich mit der Zahl von w3.
- Vier Mutationen am Double, jeweils auf frisch zurückgesetztem Stand (Tabelle unten).
- Der Rechner hat `tools/repo/gradle.sh` ohne Ausführbit. Ich habe es mit `bash` gestartet.

**Nicht gefahren:** `make gates`, `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, `make
stempel-check`. Auftragsgemäß kein Docker und kein `make gates`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | **Die DoD sagt zu, was der Plan als „Benannt statt gebaut“ führt.** DoD Zeile 1 nennt `REF-CT-01` bis `-03` und `ISO-08`, `ISO-09` ohne Einschränkung. Jeder Fall soll „grün gegen das erste, rot gegen das zweite“ Double laufen. Plan §3 nimmt davon `REF-CT-03` (OID-Paar) und `ISO-09` (`IssuerRejectionPort.record`, `ISSUER_TENANT_REJECTED`, `ISSUER_REJECTION_LIMIT`) aus. Review F-4 ist nur halb behoben: `docs/developer/bauen-und-testen.md` trägt die Teil-Vermerke, die DoD-Zeile und §1 Ziel (Z. 41–49) sind unverändert. §1 Ziel sagt weiter, `ISO-09` „prüft `ISSUER_TENANT_REJECTED` im Audit der Installation“. Dasselbe gilt für DoD Zeile 2: „im Bericht als nicht lauffähig benannt“. Der Bericht von `make contract-test` führt nur gebaute Fälle (`ContractGateTest.expectedFixtures`). Die ausstehenden `TGT-CT` stehen in Plan §3, `harness/README.md` und `bauen-und-testen.md`. Das ist ein Befund an der DoD, nicht am Code. | Verifier-Auftrag (DoD gegen „Benannt statt gebaut“); Review F-4, F-11 | Plan `slice-152` §2 Z. 73–76, 77–79; §1 Z. 43–49; §3 Z. 146–147, 208–211 | ja | DoD sagt Ungebautes zu |
| V-2 | MEDIUM | **Der Durchstich-Beleg fehlt als Artefakt.** Der Slice ändert 14 Nicht-Markdown-Dateien unter `iam/testing/open-iam-testing/` (außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`). [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt den Beleg der drei Durchstich-Targets mit Exit 0 auf dem verifizierten Stand. Vorhanden ist nur die Aussage von w3 („Durchstiche laufen“, gates grün). Plan §3 und §7 tragen keinen Beleg mit Commit auf `main`. Der Stempel-Commit `3d3674ea` sagt „nach grünem make gates“, das ist eine Behauptung. Der Lauf selbst liegt nicht vor. Auftragsgemäß habe ich ohne Docker nichts nachgefahren. **Bestätigung steht aus.** Der Implementer nennt den Beleg mit Commit (auf `main` oder mit Vorgänger und geänderten Dateien nach `AGENTS.md` §6). Das Verdikt unten ist bedingt. | `harness/README.md` (Wächter-Zeile [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 (Beleg mit Commit) | Plan §3, §7 (offen); Commit-Nachricht `3d3674ea` | nein (ohne Docker) | Behauptung ohne Beleg |
| V-3 | MEDIUM | **Die Architect-Fragen haben im Artefakt weiter keinen Träger (Review F-5, nur umbenannt).** Neun Spec-Lücken stehen mit Fundstelle im Plan §3. Die Zeilen 4 bis 9 und die Sichtbarkeit von `runCases`/`ContractCase`/`oracle` sagen jetzt „Architect-Frage, Träger offen / Trigger: seine Antwort“. Das ist ehrlich offen und nichts ist erfunden, wie beauftragt. Es gibt aber weder einen Slice in `open/` noch eine Beobachtung noch einen Ausgang in §6, der sie trägt. Die Zeilen 1–3 sagen nur „Frage an den Architect“. Bei Closure geht der Plan nach `done/`, die Fragen müssen dann in §7 Folge-Slices (oder einem Architect-Anlass) einen benennbaren Träger bekommen. §6 führt sie nicht. | Skill „Kein Pfeil ohne benennbares Artefakt“; Plan §5/§6 | Plan §3 Z. 146–157; §6 | ja (Closure-Prüfung) | Spec-Lücke ohne Träger |
| V-4 | LOW | **Plan §3 ist gegenüber `main` veraltet.** Z. 118–119 sagt, `IssuerRejectionPort` sei in `blf-api` nicht deklariert (`git grep` ohne Treffer) und `slice-136` liege in `in-progress/`. Auf `main` liegt er in `done/`, der Port steht in `IssuerPorts.kt:14`. Die Zeile „ISO-09 … Träger `slice-136` (Port), `slice-175` (Sammelereignis) / Trigger `IssuerRejectionPort` in `blf-api`“ nennt einen Trigger, der eingetreten ist. Der tatsächlich fehlende Träger steht in der Antwort auf Frage 1 unten. `slice-136` hat die Anpassung als Vorschlag (4) ausdrücklich übergeben. | `slice-136` §Träger-Vorschläge (4); `IssuerPorts.kt:14` | Plan §3 Z. 118–119, 146 | ja | Plan veraltet |
| V-5 | INFO | **Die Nacharbeit hat keine Mutationsprobe im Plan.** §3 „Mutationsprobe“ gilt ausdrücklich für den Stand vor der Nacharbeit. Die drei geänderten Klauseln sind `SRC-CT-03` (eindeutige Werte und Ziffer), `TGT-CT-12` (Schleife über drei Störungen) und `TGT-CT-02`/`-14` (Zählung der Wirkung). Meine Mutationen M1 bis M3 decken sie ab. Zu M1 siehe die Tabelle. | Plan §3 Z. 213–214 | Plan §3 | ja | Nachweis nicht dokumentiert |
| V-6 | INFO | **`REF-CT-03`: „gleiches Textende“ und „maskiertes Komma“ sind ein Paar (Review F-10, unverändert).** Die Spec nennt beide getrennt. Ein Paar nur mit gleichem Textende fehlt, der Teil-Vermerk nennt das nicht. Das Label „Hex-Maskierung im Wert der Basis“ beschreibt eine Maskierung im `dn`, nicht in `base`. | `SPEC-501` Nr. 11 `REF-CT-03` | `TargetReferencesContract.kt` Z. 201, 204 | nein | Beschriftung uneindeutig |
| V-7 | INFO | **`SRC-CT-03`: Latente Schwäche beim Orakel „Meldung nennt keinen Wert/Pfad“.** `secrets` enthält `fixture.location`. Ein Aufbau mit leerem `location` macht `message.contains("")` immer wahr und färbt jeden konformen Adapter rot. Der Fall prüft die Voraussetzung nicht. | `SPEC-358` Nr. 1 | `IdentitySourceContract.kt` Z. 162, 181 | ja | Orakel strenger als Spec (Randform) |
| V-8 | INFO | **`TGT-CT-06`: „wiederverwendet“ ist leer wahr.** `again.created.all { it == proof }` ist wahr, wenn die Wiederholung gar nichts festhält. Ein anderes Kennzeichen am Objekt prüft der Fall nach der Wiederholung nicht. Das Gegenstück `RETRY_NEW_PROOF` fängt der Fall über die Objektzahl. | `SPEC-450` Nr. 10 `TGT-CT-06` | `ProvisioningTargetContract.kt` Z. 311 | ja | Orakel schwächer als KDoc |

**Review-Findings F-1 bis F-12 gegen die Nacharbeit** (`a34770b9`):
- **Behoben und im Code belegt:**
  - F-1: eindeutige Werte `Zq-Wert-4711-*`. Der Test `eine Meldung mit Ziffer ist kein gelesener Wert` hält die
    Gegenprobe.
  - F-2: Teil-Vermerk „drei der vier Störungen“. Die Schleife über drei Fehler läuft, und M1 färbt `TGT-CT-12` rot.
  - F-3: `assigns == 1` und die exakten Zählungen `REVOKE 2 / ASSIGN 1 / DEACTIVATE 2`. Neu im Katalog:
    `ASSIGNS_TWICE` und `DEACTIVATES_TWICE`.
  - F-6: Hash `7d74e59d` entfernt.
  - F-7: `UNREACHABLE_AS_LIMIT` und `ABORT_OTHER_CODE` stehen im Katalog.
  - F-8: `isUnreachable` angeglichen (`TransactionFailed` außer `CONFLICT` ist `ERROR`). Die Kopie `IamCases.kt`
    bleibt und ist als Frage offen.
  - Die Lesart „Leerzeichen = ohne Begründung“ ist aus dem Code. M4 beweist das (siehe unten).
  - Die Lesart `touched == {Mandant}` bei Erfolg ist aus dem Code. `expectServed` prüft nur noch `errorCode == null`.
- **Nur teilweise behoben:** F-4 (siehe V-1) und F-5 (siehe V-3).
- **INFO unverändert:** F-9, F-10 (siehe V-6), F-12.
- **F-11 (Frage an den Verifier):** „Bericht“ in DoD Zeile 2 kann nur Plan §3 und der Implementer-Bericht meinen. Der
  JSON/XML-Bericht von `contract-test` führt keinen nicht lauffähigen Fall. Die Formulierung der DoD gehört deshalb
  nach V-1 korrigiert.

---

## Fragen von w3

**1. `IssuerRejectionPort.record`: existiert der Port, und ist ISO-09 damit baubar?**

Der Port existiert:
- Fundstelle: `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/IssuerPorts.kt:14`.
- Signatur: `interface IssuerRejectionPort { fun record(issuer: String, principalId: String, tenantId: TenantId?,
  correlationId: String) }`.
- Er kam mit `slice-136` (done). Daneben steht dort `IssuerKeyRecordPort`.

Er hat aber keine Umsetzung:
- `git grep` über `*.kt` findet nur die Deklaration und den Vermerk-String in `DrivingAdapterContract.kt:72`.
- `blf-security` enthält nur `ChainedAuditWriter` und `DefaultAuthorizationStep`.
- Ereignis-Konstante `ISSUER_TENANT_REJECTED` und `ISSUER_REJECTION_LIMIT` stehen in keiner Kotlin-Datei, nur in der
  Spec und im KDoc.

ISO-09 ist **teilweise** baubar:
- **Aufruf-Hälfte** („jede Abweisung ruft `record`, je Aufruf einmal“):
  - Sie ist jetzt baubar, weil der Port existiert.
  - Es fehlt der Träger im Testkit-Aufbau. `DrivingAdapterHarness` (`DrivingAdapterContract.kt`) hat kein Mittel, mit
    dem der Aufrufer dem Adapter einen `IssuerRejectionPort` übergibt oder die Aufrufe liest. Das ist dieselbe
    Bau-Setzung wie Spec-Lücke 5, `SPEC-299` Nr. 2 d) regelt es nicht.
  - Das Double bräuchte außerdem den Aufruf an der Abweisung.
- **Audit-Hälfte** (`ISSUER_TENANT_REJECTED` im Audit der Installation, unterhalb `ISSUER_REJECTION_LIMIT`,
  Sammelereignis):
  - Sie ist nicht baubar.
  - Es fehlt die Umsetzung des Ports in `blf-security`. `slice-179` nennt sie als `wave-004-kern`. Es fehlen die
    Felder und Ereignisse von `AuditEvent` aus `SPEC-123`. `slice-136` führt das als Lücke G-7, ein Slice dafür ist
    nicht benannt.
  - Es fehlt ein Zugang des Harness zum Audit der Installation (`AuditQueryPort` existiert in `AuditQuery.kt:28`, ist
    aber nicht angeschlossen).
  - Der Sammelereignis-Teil trägt `slice-179` (open, nur `BackgroundWork` in `blf-api` und Testkit).
- Die Szenarien des Ports selbst trägt `slice-185` (open).

**2. Sichtbarkeit `internal` und Kopie `IamCases.kt`** (nur Beschreibung):
- In `blf-testing` sind `oracle`, `ContractCase`, `runCases` und `expectScopeViolation`/`expectProgramError`
  `internal` (`ContractCases.kt` Z. 13, 28, 55, 99, 110).
- Öffentlich sind `ContractViolation`, `ContractError`, `ContractReport`, `CaseResult`, `Verdict`.
- `open-iam-testing` ist ein eigenes Gradle-Modul und hängt per `api(project(":blf-testing"))` von ihm ab. `internal`
  ist dort unsichtbar. `IamCases.kt` kopiert deshalb `oracle`, `IamCase` (mit `partial` und `partialWhen`),
  `runIamCases` und `expectCode`.
- Die Kopie ist zum Stand `a34770b9` in der Einstufung von `TransactionFailed` angeglichen, aber nicht per Compiler
  oder Test an die Vorlage gebunden. Sie driftet bei jeder Änderung an `runCases`, bis die Frage entschieden ist.
  Entschieden wird hier nichts.

---

## Konformität: DoD-Zeile gegen Beleg

| DoD-Zeile | Behauptung | Beleg | Stand |
|---|---|---|---|
| 1 `REF`/`SRC`/`ISO` mit Doubles und Mutationsprobe | je ein konformes und ein verletztes Double, Menge gleich | `ViolationTests` und `TargetCatalog` führen jeden der 19 Fälle in mindestens einer Menge (Gleichheit der Menge, `ViolationSupport`). Basislauf grün. | bestätigt, Wortlaut siehe V-1 |
| 2 `TGT-CT-01` bis `-15` „soweit der Port sie trägt“ | 01–06 voll, 11/12/14 Teil, 07/08/09/10/13/15 benannt | Code gegen `SPEC-450` Nr. 10 gelesen. Kein Stub für `checkMapping`, `listAccounts`, `runDate` oder `lockShared`. Der Port `ProvisioningTarget` trägt diese Operationen nicht. | bestätigt, „im Bericht“ siehe V-1 |
| 3 `make gates` grün, `contract-test` mit `modul` | 299 Fälle, `modul` im Bericht | `contract-test.sh` PASS, 299 Fälle, Summe je Modul in der Ausgabe. Nach `SPEC-081` ist `modul` die `adapterId` (hier `memory`). `make gates` nicht gefahren. | `contract-test` bestätigt, `gates` Behauptung |
| 4 Review durchgeführt | Report liegt unter `docs/reviews/` | Datei vorhanden (228 Zeilen, 0/5/3/4). | bestätigt |
| 5 Doku-Update | `bauen-und-testen.md` | Zeile `make contract-test` und Verzeichnisliste `iam/testing/` aktualisiert, Teil-Fälle genannt. | bestätigt |
| 6–9 Closure-Notiz, Register, Risiken, Paarungen | bewusst offen bis Closure | §7 „offen“, §6 ohne Ausgang. | offen, wie beauftragt |

**„Nicht gebaut“ ohne DoD-Zusage:**
- `TGT-CT-07`, `-08`, `-09`, `-10`, `-13`, `-15` ganz.
- `TGT-CT-11` (`foundBy` `STABLE_ID` und `PRESELECTED_ID`) teilweise.
- `TGT-CT-12` zweiter bis achter Fall und der abgewiesene Wert des ersten.
- `TGT-CT-14` zweiter bis fünfter Fall, gleichnamige Zuordnungen, freigeschaltetes Feld.

Keine dieser Zeilen wird von einer DoD-Zeile ohne Vorbehalt zugesagt. DoD Zeile 2 bindet sie ausdrücklich („soweit der
Port sie heute trägt“). Der Verstoß liegt allein bei V-1 (`REF-CT-03` und `ISO-09`).

**Orakel gegen die Spec** (jeweils den Spec-Satz neben den Code gelegt):
- Es steht nichts Erfundenes darin.
- Die Fälle setzen keine Lesart zu den neun Spec-Lücken. Sie lassen die Stelle aus.
- `ISO-09` prüft zusätzlich „leere Liste“. Das ist als Zusatzfall im Plan begründet (`SPEC-300` Nr. 2 e)).
- `SRC-CT-05`: Die Paare (1) bis (8) stimmen mit der Spec überein, geprüft bis auf Byte-Ebene für (3) U+212A und (5)
  U+0301.

## Mutationsprobe am Double (Stichprobe, 4)

Jede Mutation lief auf frisch zurückgesetztem Stand. Die Basis ist grün.

| Nr. | Mutation (conformes Double) | Erwartet | Ergebnis |
|---|---|---|---|
| M1 | `MemoryProvisioningTarget`: nach `TIMEOUT` am `ASSIGN` den Ausgangszustand des Objekts wiederherstellen (Entzüge zurückgenommen) | `TGT-CT-12` rot | **rot**: `TGT-CT-12 … Zuordnungen im Ziel (TIMEOUT) … erwartet allein g-foreign`. Die dritte Störung der Schleife trägt. |
| M2 | `MemoryIdentitySource`: Abbruch-Pfad nennt den Pfad der Quelle in der Meldung | `SRC-CT-03` rot | **rot**: `Abbruch während des Lesens: die Meldung nennt einen gelesenen Wert oder den Pfad` |
| M3 | `MemoryTargetReferences.within`: abschließendes Komma am `dn` abschneiden | `REF-CT-03` rot | **rot**: `within(…,,) [nicht zerlegbar, abschließendes Komma]: true, erwartet false` |
| M4 | `MemoryDrivingAdapter`: Konfiguration „alle“ mit Leerzeichen-Begründung abweisen | `ISO-09` bleibt grün (Lesart nicht im Code) | **überlebt, wie erwartet**: Der `ContractGateTest` nennt `ISO-09` nicht. Die Lesart ist aus dem Fall gestrichen. |

Der Rest des Laufs färbte nur die erwarteten Fälle rot (`ContractGateTest`). Die Mutationen sind nicht committet, die
Wegwerf-Kopie ist entfernt.

## Hard Rules und Regeln der Nachvollziehbarkeit

- **`AGENTS.md` §3.2:** kein `@Suppress`, `@SuppressWarnings`, `noqa` oder `nolint` unter
  `iam/testing/open-iam-testing/src`. Kein Treffer. Zeilen über 120: keine.
- **§3.6:** kein Gate gelockert. `build.gradle.kts` von `open-iam-testing` und die Allowlist `.a-check.yml` sind im
  Slice unverändert.
- **§3.7:**
  - Der Code trägt keine Slice-, Wellen- oder Befund-Kennung. Kein Treffer auf `slice-`/`wave-`.
  - Die Plan-Aussage „Mutationsprobe auf dem Stand vor der Nacharbeit“ nennt keinen Hash mehr.
  - Offen bleibt V-7: Das KDoc von `SRC-CT-03` sagt, die Meldung nenne den Pfad nicht. Das Orakel prüft das nur mit
    nicht leerem `location`.
- **§3.8:**
  - Die Stempel `stempel/test-open-iam-testing-jdk21` und `-jdk25` stehen nur in Commits „Stempel des Laufs“
    (`3d3674ea`).
  - `make stempel-check` habe ich nicht gefahren. Von Hand geschriebene Stempel sind kein Befund, der Lauf liegt aber
    nicht vor.
- **§4:**
  - Die Zeile `make contract-test` in `harness/README.md` §Sensors nennt keine Zahl aus dem Bestand.
  - Die Aufzählung der ausstehenden Fälle im Absatz „Nicht behauptet“ ist eine Aufzählung von IDs, keine Anzahl. Sie
    wird vom Test `ContractGateTest` gehalten (Menge der Fälle und Teil-Fälle).

## Negativbefunde

- `ContractGateTest`, `ViolationSupport`, `MemoryContracts`, `TargetCatalog` gegen die Fälle: kein Befund außer V-5
  (nur Dokumentation).
- `DrivingAdapterContract.kt` (`ISO-08`, `ISO-09`) gegen `SPEC-304` Nr. 1: Orakel stimmen. Die Konfigurationen „ohne“,
  „beide“ und „leere Liste“ werden abgewiesen. Ein Principal des ersten Ausstellers wird für B lesend, schreibend und
  als Mandantenverwaltung abgewiesen. Die Liste ist für den ersten allein A und für den zweiten A und B.
- Keine toten Stubs für `checkMapping`, `listAccounts`, `runDate`, `lockShared`.
- Die `spec/`-Dateien werden von diesem Slice nicht geändert (Decken-Regel).
- Die Review-Nacharbeit führt kein neues HIGH ein.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 (V-1 DoD-Wortlaut, V-2 Durchstich-Beleg, V-3 Träger der Fragen) |
| LOW | 1 (V-4) |
| INFO | 4 (V-5 bis V-8) |

**Klassen dieses Laufs:** DoD sagt Ungebautes zu · Behauptung ohne Beleg · Spec-Lücke ohne Träger · Plan veraltet
gegenüber `main` · Nachweis der Nacharbeit nicht dokumentiert · Orakel strenger oder schwächer als KDoc (Randformen).

## Verdikt

**Code und Fälle: konform mit der DoD (Zeilen 1 bis 5), soweit gefahren.** Die Review-Mängel F-1, F-2, F-3, F-6, F-7
und F-8 sind behoben und belegt. Drei von vier Mutationen färben rot, die vierte überlebt wie erwartet.

**Closure noch nicht freigegeben, drei MEDIUM:**
- V-1 gehört an die DoD und an §1 Ziel (nicht an den Code). Die Zeilen sind auf die Teil-Fälle zu kürzen.
- V-2: Ohne den Beleg der drei Durchstiche (Exit 0, Commit auf `main`) steht die Zeile des Hauses nicht. Ich habe sie
  auftragsgemäß nicht nachgefahren. Bestätigen muss ein Lauf mit Docker.
- V-3: Die offenen Architect-Fragen brauchen bei Closure einen benennbaren Träger in §7 oder §6.

**Übergabe:** an den Planner und w3 (`Verantwortlich`). Diese Verifikation ändert nichts am Code und nichts am
DoD-Häkchen. Die Häkchen bleiben bis Closure offen.

**Dateien:**
- `/Development/open-iam/docs/plan/planning/in-progress/slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md`
  (Plan, V-1, V-3, V-4)
- `/Development/open-iam/docs/reviews/2026-12-04-slice-152-review.md` (Review, bleibt als Eingang)
- `/Development/open-iam/blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/IssuerPorts.kt` (Antwort
  auf Frage 1)
