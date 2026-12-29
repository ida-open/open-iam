# Slice slice-738: Prozess durch weitere Ereignisse des Frameworks beginnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0021](../../adr/0021-workflow-engine.md)

**Berührte Spec-Stellen:** `SPEC-465` Nr. 1 und Nr. 4 (Tabelle) · `SPEC-005` Nr. 5 und 5 b) · `SPEC-462` Nr. 2 ·
`SPEC-440` Nr. 6 h) · `SPEC-463` Nr. 1 b) · `SPEC-402` Nr. 8 · `SPEC-542` Anm. 10 Nr. 6 und 7 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-738)

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein `trigger` nennt jedes Ereignis, das ein eingebundenes Modul nach `SPEC-465` Nr. 4 erzeugt. Die Instanz
beginnt an dem Objekt, das die Tabelle dort nennt, oder ohne Objekt, wo sie keines nennt.


**Herkunft:** aus [slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)
  geschnitten; der Auftrag
nannte beides zusammen, und zusammen wären es zwei Reviews.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die IAM-Module schreiben im Hauptcode allein `RoleAssignmentChanged.v1` und
  `AccessGrantChanged.v1`. `AccessGrantChanged.v1` entsteht dabei allein bei der erneuten Anwendung des Löscharchivs.
  Die übrigen Ereignisse schreibt der Slice, der ihre Fachanwendung baut; er fügt dort den E2E-Beginn hinzu. Hier stehen
  ihre Fälle mit gestellten Zeilen in der Stufe Unit.
- Deklarierte Typen und die Regel gegen Kreise —
  [slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Lesen:** Der Reader nimmt jeden Typ der Tabelle an, wenn sein Modul eingebunden ist, und weist jede unzulässige
      Form ab; ein Lauf hält die Menge der Framework-Ereignisse gegen `SPEC-465` Nr. 4 (F1 bis F4, F9).
- [ ] **Beginn:** Je Typ entsteht die Instanz am Objekt nach der Tabelle, bei Ereignissen ohne Objekt ohne eines
      (F5 bis F7).
- [ ] **Komposition:** `AccessGrantChanged.v1` beginnt in der Referenzanwendung einen Prozess (F8).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `make
      process-proof-check` ist grün.
- [ ] Die Anwenderdokumentation nennt je Ereignis das auslösende Objekt und seinen Typ und die Ereignisse ohne Objekt.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt`, `FrameworkEvent.kt` | update | `trigger` je Typ der Tabelle, fester Typ des Objekts |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Prüfung je Typ statt allein für `RoleAssignmentChanged.v1`; Ereignis ohne Objekt |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt`, `ProcessKernel.kt`, `ProcessExecutionAuthority.kt` | update | Objekt und Objekttyp je Ereignis aus einer Tabelle |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt` | update | Ereignistypen des Moduls |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Deklarationen der gebundenen Module |
| `tools/repo/process-proof/soll.tsv` | update | JVM-Form von `ProcessEvents.create` und `ProcessStart.NewStart.matching` |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/`, `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/`, `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/` | neu bzw. update | F1 bis F7 |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`, `referenzanwendung/build.gradle.kts` | neu bzw. update | F9 und Abonnement des Prozesskerns |
| `tools/repo/architecture-referenzanwendung.gradle.kts`, `tools/repo/architecture/beispiele/baum/referenzanwendung/build.gradle.kts`, `harness/sensors/architecture-check.md` | update | Genaue Build-Form mit F9 und Gegenprobe B41 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | update | F2 und F8 in E2E sowie Abonnements bei der Zustellung |
| `docs/user/regelpakete.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Tabelle der Ereignisse, Target-Zeilen, Matrix, Stempel aus den Läufen |

**Größe:** acht Kotlin-Dateien im Hauptcode, keine Datenbanktabelle, keine DDL, kein neuer Port.

**Abgleich mit dem Bestand nach slice-736.** `ProcessEvents.create` in `ProcessKernel.kt` und
`ProcessStart.NewStart.matching` in
`ProcessExecutionAuthority.kt` lassen den Beginn ohne Objekt für deklarierte Typen und die objektlosen
Tabellenzeilen zu (F6). `RulePackageReader` unterscheidet den genannten vom abgeleiteten Typ (F1).
Die Ereignistabelle verwendet die Konstanten des Readers für die Rollenzuweisung. Bei ihr prüft
`ProcessDeclarations.acceptsWait` die Bindung des Warteschritts.
`Basiskomposition.PROZESS_DEKLARATIONEN` bindet die Ereignisse von Identity und Access. Die Broker-Fälle
`KompositionsStartTest`, `ProzessBrokerDurchstichTest` und `CalculationMessagingDurchstichTest` prüfen das Abonnement.
`ArchivwiederanwendungPostgresTest` trägt F2 und F8. Das Archiv liefert unbekannte Urheber. Nach `SPEC-402` Nr. 8
führt die Instanz dann allein entziehende Befehle aus. F8 prüft `DELETE_RELATION` an einer eigenen Quelle mit
je einer Beziehung zu den beiden Identitäten, ohne aktives Berechtigungsmodell oder Kontenbedarf.
`FrameworkTriggerTest`, `RulePackageReaderTest` und
`RuleCheckerTest` tragen F1 bis F4. `FrameworkStartTest` trägt F5 bis F7 mit `ProcessWorld` und einem
gestellten Feldsatz aus Literalen für den Befehl. `FrameworkEventTableTest` trägt F9.

**Gelesen wurden** auch `SPEC-124` (Urheber der Instanz), `SPEC-513` Anm. 6 Nr. 3 und
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4. Beide schließen den Pfad `spec/` aus
dem Stempel aus. F9 läuft deshalb wie der Strukturtest der Typmodule in der JVM-Matrix stets mit dem aktuellen
Dokument, auch bei gültigen Stempeln der Testeinheiten. Jeder Task prüft die Eingabe, der Fall die
Laufzeitversion der JVM. Die Probe ändert die Tabelle bei gültigem Stempel.

Die Sollform des Referenz-Builds hält die Task-Bindung. Sie ändert keine Abhängigkeit und nimmt keine Datei
von der Prüfung aus ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f)).
B41 weicht allein an der Test-Fixtures-Kante ab (`SPEC-082`, `ARCH-NEG-33`).

**Benannt statt gebaut** zu den Grenzen und Gegenfällen von
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse):
F2 hält den unbekannten Ereignistyp. Unbekannte Schritte, unerlaubte Aktionen, Freigabe, Wiederanlauf, Abbruch,
Kreis und Zeitgrenze der Aktivierung liegen außerhalb der Erweiterung der Ereignismenge. Das gilt auch für
Nachrichteninhalt und Echtheit, Aufbewahrung, Sperre sowie Dauerhaftigkeit, Erreichbarkeit und Knotenausfall
des Brokers. Die DoD betrifft Lesen, Beginn und Verdrahtung der Tabellenzeilen.


**Objekt und Typ je Ereignis** (`SPEC-465` Nr. 4, Spalte „Objekt“):

| Ereignis | Objekt | Typ des Objekts |
|---|---|---|
| `IdentityLifecycleChanged.v1`, `AccessRequestChanged.v1`, `SodConflictDetected.v1`, `AccessGrantChanged.v1` | `identityId` | `identity` |
| `DeputyshipChanged.v1` | `representedIdentityId` | `identity` |
| `ServiceIdentityResponsibilityLost.v1` | `serviceIdentityId` | `identity` |
| `RoleChanged.v1` | `roleId` | `role` |
| `AccessOfferChanged.v1` | `offerId` | `access_offer` |
| `RecertificationCampaignChanged.v1`, `RecertificationEscalated.v1`, `SourceRunHeld.v1` | keines | — |

**Zustandsraum:** Typ (elf Zeilen oben) × Modul (eingebunden, nicht) × `typeId` am `trigger` (fehlt, gleich, anders) ×
Objekt (eines, keines) × Definition (liest das Objekt, liest es nicht) × Zeile (lesbar, nicht lesbar).

„E2E“ läuft in `make e2e-embedded`, „Unit“ in `make test`. „Je Typ“ meint einen Fall mit einer Zeile je Ereignis. Die
Zellen F1 bis F8 sind im Planreview gelesen ([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)).
F9 folgt dem Code-Review von slice-296 (F-3).

| Zelle | Lage | Erwartung (Stelle) | Teststufe | Rote Mutation |
|---|---|---|---|---|
| F1 | je Typ: `trigger` ohne `typeId` und, mit Objekt, mit dem festen Typ; `schemaRefs` führt ihn allein, wenn der `trigger` ihn nennt (`SPEC-463` Nr. 1 b)) | gelesen, Typ des Objekts steht fest (`SPEC-462` Nr. 2 a)) | Unit | je Typ: Zeile fehlt; `schemaRefs` muss den festen Typ auch ohne genanntes `typeId` führen |
| F2 | je Typ: Modul nicht eingebunden, am `trigger` und an `WAIT_FOR_EVENT` | `PROCESS_DEFINITION_INVALID` am Feld (`SPEC-465` Nr. 4) | Unit, E2E für einen Typ aus `open-iam-governance` | Prüfung gegen die Tabelle statt gegen die eingebundenen Module |
| F3 | je Typ: `typeId` eines anderen Typs; `change`; `relationTypeId` | je `PROCESS_DEFINITION_INVALID` am Feld (`SPEC-462` Nr. 2 a)) | Unit | je Feld: Prüfung entfällt |
| F4 | Ereignis ohne Objekt: `typeId`, `EVALUATE_RULE`, `resource`; daneben eine Definition ohne sie | die ersten drei `PROCESS_DEFINITION_INVALID`, die letzte gültig (`SPEC-462` Nr. 2 b)) | Unit | Ereignis ohne Objekt gilt als `identity` |
| F5 | je Typ mit Objekt eine gestellte Zeile, deren `aggregateId`, wo die Tabelle es zulässt, eine andere Kennung ist als das Objekt; Regel des Typs | im selben Commit eine Instanz, ihr Objekt ist die Spalte „Objekt“ (`SPEC-465` Nr. 4) | Unit | Objekt ist `aggregateId` |
| F6 | je Typ ohne Objekt; Befehl mit Literalen, danach `EMIT_EVENT` | Instanz ohne Objekt, der Befehl wirkt einmal; das erzeugte Ereignis trägt `instanceId` als `aggregateId` und kein `typeId` | Unit | Beginn verlangt ein Objekt |
| F7 | je Typ mit Objekt: Feld des Objekts fehlt, keine UUID, nicht kanonisch geschrieben | nicht lesbar, Ausnahme an den Schreiber, keine Instanz (`SPEC-440` Nr. 6 h)) | Unit | das Feld gilt als fehlendes Objekt |
| F8 | Die erneute Anwendung des Löscharchivs beendet beim Start der Referenzanwendung den Zugriff einer Identität auf ein gelöschtes Zielobjekt; aktiver Prozess auf `AccessGrantChanged.v1`, sein Befehl entzieht eine Beziehung mit `DELETE_RELATION` | im selben Commit eine Instanz an der Identität, ihre `causes` sind die der Zeile (`unknown`); nach `READY` läuft sie bis `COMPLETED` und die Beziehung fehlt | E2E | Modul nennt den Typ nicht; `unknown` geht an der Instanz verloren |
| F9 | die Menge `FRAMEWORK` in `DeklarierteEreignistypen.kt` und die Tabelle, aus der Reader und Beginn lesen, gegen die Ereignisnamen der Tabelle in `spec/specification.md`, in beide Richtungen | gleiche Menge; ein Name, der auf einer Seite fehlt, wird genannt | Prüfung unter `make test` mit der Spezifikation als Eingang, unabhängig von Stempeln | Name in der Menge gelöscht; Name in der Tabelle ergänzt; Spezifikation nicht als Eingang erklärt |

**Satztabelle:**

| Satz | Zelle oder Ausnahme mit Grund |
|---|---|
| `SPEC-005` Nr. 5: Menge aus Ereignissen der eingebundenen Module | F1, F2 |
| `SPEC-005` Nr. 5 b): `trigger` und `WAIT_FOR_EVENT` nennen Typen dieser Menge | F1, F2; deklarierte Typen: [slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md) |
| `SPEC-465` Nr. 4: Typ gehört zur Menge, wenn sein Modul eingebunden ist | F2, F8 |
| `SPEC-465` Nr. 4: Namen der Tabelle | F9 |
| `SPEC-402` Nr. 8: Entzug einer Beziehung mit `unknown` | F8 |
| `SPEC-465` Nr. 4, Spalte „Objekt“ je Zeile | F5, F6; `ObjectChanged.v2`, `RelationChanged.v2`, `RoleAssignmentChanged.v1`: Bestand |
| `SPEC-462` Nr. 2 a): fester Typ des Objekts, `change` und `relationTypeId` nur bei ihren Typen | F1, F3 |
| `SPEC-462` Nr. 2 b): Ereignis ohne Objekt | F4 |
| `SPEC-463` Nr. 1 b): `schemaRefs` nennt allein genannte Typen | F1 |
| `SPEC-440` Nr. 6 h): Ableitung aus Umschlag und Inhalt, nicht lesbare Zeile | F5, F7 |
| `SPEC-005` Nr. 6, `SPEC-462` Nr. 6: Wirkbeginn, Warten | Ausnahme: Bestand; beides hängt nicht am Typ |
| [ADR-0021](../../adr/0021-workflow-engine.md), Fitness Function, Zeile „Test der Anlage je Ereignistyp“ | F5 und F6 in `make test`, je Typ |
| ebenda, übrige Zeilen (Architekturtests, `PRC-CT`, `PRC-E2E-001`, Konformität, `E2E-004`, `E2E-005`, Smoke) | Ausnahme: gelten Prozess-Adapter, Modulgrenze und Wiederanlauf; dieser Slice ändert sie nicht, der Architekturtest läuft in `make gates` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-25 freigegeben, sobald slice-736 in `done/` liegt.

**Einplanung** (`open` → `next`): Planreview bestanden
([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)).

**Start** (`next` → `in-progress`):
[slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)
  liegt in
`done/`; er bringt den Beginn ohne Objekt, und beide ändern `RulePackage.kt`, `RuleChecker.kt` und `EventTrigger.kt`.
Kein Slice in `in-progress/` nennt in §3 eine dieser Dateien oder `AssignmentGate.kt`. Ausgenommen ist allein die
Prüfung von `REJECT` in `RuleChecker.kt` aus
[slice-704](../in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) §§3 und 4.
Wer später integriert,
belegt die dort genannten gemeinsamen Prüfungen vor dem Merge in §7.

**Bindung nach außen:** in `done/`, bevor [wave-004-kern](../wave-004-kern.md) schließt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): F8 verlangt Änderungen am Schreiber des Zugriffs in
  `open-iam-access`.
- `in-progress` → `open` (blockiert): Das Objekt eines Typs lässt sich aus der Zeile nicht herstellen, oder die Module
  brauchen einen neuen Vertrag, um ihre Ereignisse zu nennen; der Architect entscheidet.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Für zehn Typen gibt es im Hauptcode noch keinen Schreiber; ihre Fälle arbeiten mit gestellten Zeilen. Weicht der
  spätere Schreiber von der Tabelle ab, zeigt das erst sein eigener E2E-Fall. — **Ausgang:** bei der Closure, mit den
  Slices, die die Fälle tragen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-model`, `blf-rules`, `blf-process`, `open-iam-access` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
