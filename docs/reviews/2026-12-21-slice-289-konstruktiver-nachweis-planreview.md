# Review-Report: slice-289 — konstruktiver Nachweis, Vor-Bau-Prüfung — 2026-12-21

**Review-Art:** Design-/Planreview der weitergehenden lokalen Nachweiskonstruktion.

**Gegenstand:** Einfrierdokument `289-konstruktiver-nachweis-entwurf.md` mit SHA-256
`b1ccffd14fb031e0398875b390c099feb6ed00dacf8fbde6601fd6a251beb2c7`, Produktstand `796c8715d`,
Berichtsstand `b9542bf77`. Gezielte Nachschau der Ergänzung R2 in
`289-konstruktiver-nachweis-entwurf-r2.md`, SHA-256
`3c8e81f9b4bbcdd3b2b96157ef32176e3504f59a1b842eb9beb95a1ab2f68e08`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §3, [Verifikation](2026-12-21-slice-289-verifikation.md), V-1 bis V-4,
  [Code-Nachschau](2026-12-21-slice-289-code-review-nachschau.md) und
  [WorkResult-Vorzustandsbeleg](2026-12-21-slice-289-workresult-vorzustandsbeleg.md).
- SPEC-005, SPEC-041, SPEC-082, SPEC-124, SPEC-256, SPEC-386, SPEC-401, SPEC-402, SPEC-429,
  SPEC-440, SPEC-441, SPEC-446, SPEC-454, SPEC-457, SPEC-462, SPEC-463, SPEC-486, ARC-004.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [ADR-0021](../plan/adr/0021-workflow-engine.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md §§3–6, Harness-Konventionen, `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen und `regelwerk/modul-13-quality-gates.md`
  §Fitness Function aus einem ADR-Satz.
- Reale kommittete Quellen und vorherige Prüfberichte aus `796c8715d` und `b9542bf77`,
  während der Vorabprüfung präzisierte Entwurfsanker, getrennt eingefrorene R1/R2-Dateien.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, in R2 behoben | Für den Broker-Prozesseingang setzt der ursprüngliche Entwurf eine bereits erworbene frühe Rechtesperre voraus. `Basiskomposition` bindet die Prozessrolle als `BrokerRoleHandler`-Lambda mit leerem `beforeTrace`-Standard, während der Intake vor `verify` gerade diesen Hook aufruft. Die vorausgesetzte frühe Bindung ist dort im Bestandsstand ungeklärt; der konkrete Nachweisweg muss diese tatsächliche Rolle einbeziehen. | SPEC-386 Nr. 6, SPEC-429, SPEC-005 Nr. 3 und 4, Entwurf §3 | `Basiskomposition.kt` · `processBrokerHandler`; `BrokerIntakeBinding.kt` · `beforeTrace`; `BrokerMessageIntake.kt` · `receiveAdmitted` | ja, gewöhnliche wirkliche Brokeraufnahme mit beobachteter früher Rechtesperre, nachfolgender regulärer Prüfung und Reentry desselben Schlüssels | Tatsächliche Aufruferbindung fehlt im Besitzbeleg |

## Negativbefunde und gezielte Nachschau

| Bereich | Ergebnis |
|---|---|
| F-1 · wirklicher Brokerpfad | Behoben im R2-Entwurf §7.2. Der vorhandene `BrokerRoleHandler.beforeTrace`-Hook wird im produktiven Prozessanschluss vor `verify` mit dem realen Rights-Erwerb derselben Transaktion belegt. `CalculationBrokerRole` zeigt die bereits vorhandene Hook-Form. `ProcessBrokerIntakeTest` und `ProzessBrokerDurchstichTest` sind reale Träger. Das normale `VerifiedBrokerEvent` bleibt Ergebnis von `verify`, und die spätere Aufnahme bindet an denselben gehaltenen Schlüssel. Die normale Objektmutation erhält denselben Reentry-Beleg für ihre bereits früh gesperrte Transaktion. Keine Änderung der Nachrichtenprüfung oder nachträgliche Umordnung. |
| U/R · Portunterbau | `UnitOfWorkContract` trägt PERS-CT-01/03/27 und ISO-07. `RecordStoreContract` trägt seine Rollback-, CAS-, geordneten Auswahl-, Bound-/Seiten-/Count- und Scope-Fälle PERS-CT-01/09/10/14/18/28 und ISO-01 bis ISO-04. `ContractViolationTest` enthält die entsprechenden vorhandenen Orakel-Fälle. Für den konkreten mehrteiligen primären Schlüssel mit Prefix und offenem numerischem Bound benennt der Entwurf einen zusätzlichen neutralen Portfall; die reale gemeinsame Query-Ausführung ist gegen dessen Vertrag zu lesen. Die Vollständigkeitslesung unter der gehaltenen fachlichen Sperre verbindet tatsächliche Quellen, eindeutige Schlüssel und gleiche Kardinalität. |
| L · tatsächlicher Lock und Reentry | `CounterStoreContract` PERS-CT-02 nutzt `LockSubject` mit `reentry = false` und ADVANCE als exklusiven Modus. `PostgresCounterStoreIntegrationTest.checkPriority` trägt SHARED→SHARED-Wiedereintritt vor wartendem EXCLUSIVE bzw. ADVANCE für beide Zählerarten. `checkIndependent` hält die tatsächliche Unabhängigkeit von Mandant und Paketschlüssel fest. Der Entwurf ergänzt den Modusfall SHARED nach schon gehaltenem EXCLUSIVE bzw. ADVANCE, ohne Zähleränderung und bei fortdauernder Exklusivsperre, gegen beide realen Adapterbindungen und in der Norm. Die Speicherimplementierung `MemoryLocks.grant` behält EXCLUSIVE bei erneutem SHARED; der PostgreSQL-Port verwendet denselben transaktionsgebundenen Sperrschlüssel. Der konstruktive Nachweis bleibt an den wirklichen früh erworbenen Scope/Key, Reentry-Vertrag, beobachtete Portaufrufe und korrekte Sicht nach Lock gebunden. |
| A · Auditunterbau | `AuditLogContract` PERS-CT-01/07 und ISO-06 sowie `AuditChainStoreContract` und vorhandene Orakel tragen Transaktions- und Kettenbindung. `ChainedAuditWriter.append` versiegelt den übergebenen Draft in der tatsächlich übergebenen Transaktion und prüft den Geltungsraum. Die fachlichen Markerwerte und spätere Ereigniswerte werden gesondert vom autoritativen Ursprung hergeleitet und in der echten Persistenz beobachtet; das Adapterlemma allein wird dafür nicht ausgeweitet. |
| V-1 · vollständige lokale Entscheidung | Der Entwurf enthält die endliche Parserrelation, tatsächliche Teilnehmer-/Deklarationsquelle, vollständige andere aktive Stände unter Sperre, exakte historische Zeugen, eindeutigen aktivierten Metadatenschlüssel, Wirkbeginn- und Markierungsrelation. Die geschlossene lokale Java-Form hält die Prädikatsfälle und die tatsächlichen Kotlin-Quellbrücken halten Schlüssel- und Datenbindung. Die gewöhnlichen vorhandenen Reader-, Katalog-, Sequenz- und Prozessfälle bleiben fachliche Beobachtung des tatsächlichen Stands. Keine isolierte Modellrechnung anstelle der realen Quelle. |
| V-1 · vollständige Wirkungskanten | Die reale Inventur umfasst `ProcessKernel` und `ProcessEvents`, `ProcessAborts`, `ProcessInstances`, `ProcessActivation`, `ProcessCommandStep` mit Kandidaten-`apply` nach vorbereitender Prüfung und Folgeinstanz, `ProcessDispatch` und `ProcessAwaiting`. Die Zustandsübergabe unterscheidet wirkende Fortsetzung, Start, Fehler/Leaseabschluss, Abbruch und Wartungsfelder. Die gebundenen Modulstores schützen die Tabellenzuordnung; die vorhandene Katalog-/Prozesstabellen-Erasure des Mandantenlöschlaufs ist ausdrücklich eigenes autoritatives Ende, mit der Modulregistrierungsarbeit abzugleichen. Die produktive normale Wirkung erhält den passenden autoritativen Kontext statt eines freien Rohschreibzugangs. |
| V-2 · Sperr-/Committedatenlemma | Die Katalogaktivierung erwirbt die Paket-EXCLUSIVE-Sperre, der wirksame Schritt die Paket-SHARED-Sperre, jeweils am selben tatsächlichen Paket-/Mandantenschlüssel bis zu Commit. Die für die Konstruktion vorgesehene konkrete Key-/Tx-Bindung und erneute Entscheidung unter Lock schließen die Kante zwischen vorgelagertem Lesen und wirkender Routine. Der reale PG-Träger mit regulärer Commitordnung und beobachteten Locks bleibt Pflicht; die neue neutrale Strukturfitness prüft den konkreten konstruktiven Kontext. Die vorgelagerte Rechtesperre bleibt Teil des realen Betriebswegs. |
| V-3 · atomare Aktivierung | Die benannte Ein-Tx-Publikationsroutine konsumiert den tatsächlichen Ursprung, wendet Katalogstatus, Lifecycle, Teilnehmerzustand, bestehende Aufträge und Audit gemeinsam an und bestätigt den erwarteten vollständigen Nachzustand. `ProcessActivation` prüft die tatsächliche Vor-/Nachrelation unter derselben Sperre. Der bisherige F-5-PG-Fall enthält die wirklich neue Wirkbeginnzeile und den normalen Auditfehler; der neue strukturelle Ein-Transaktionsbeleg ergänzt U/R/A. Kein Erfolg aus abgewiesenem oder unbekanntem Commit. |
| V-3 · regulärer Entwicklungs-Installer | Die vorhandenen beiden CREATE TABLE und ein CREATE INDEX sind exakt die real erzeugte kleine DDL-Form. Die typisierte Quelle `PostgresSchema.recordModuleTables`, `SchemaTable`, `SchemaTableValidation` und der tatsächliche Modulressourcenpfad machen den geschlossenen Vergleich mit der konkreten neutralen Erweiterung ausführbar. Der Installer konstruiert den positiven Altbestandswert aus seinem eigenen gesperrten Ausgangskatalog und liest das tatsächliche DDL vollständig; der CLI-Wert liefert keine zusätzliche fachliche Freigabe. Die realen vier Integrationsfälle, drei JDBC-Fälle, reguläre Neuaktivierung und die Betreiberanleitung bleiben fällig. Die zusätzliche neutrale Strukturprüfung der SQL-/JDBC-Form führt keine fehlerhafte DDL aus. |
| V-3 · Restore | `ProzessAktivierungDurchstichTest` verwendet tatsächlich `createProbeDatabase` mit Template des geschlossenen vorherigen PG-Bestands. Die vollständige relevante Zustandsprojektion umfasst die für den gewählten regulären Fall benötigten Katalog-, Prozess-, Ledger-, Empfangs-, Audit- und Mandantendaten der beiden Quellen. Der neue Runtimezustand wird ausschließlich aus der wirklichen getrennten PG-Kopie gebunden und verwendet dieselbe Transitionsrelation. Ein alter Marker wird nicht aus einem Runtimecache übernommen. Der vorhandene reguläre Fall prüft Fortsetzung bis zur erneuten Aktivierung; kein neues allgemeines Backupwerkzeug ist vorausgesetzt. |
| V-4 · vollständiger Ursprung | Der `RegularPublication`-Ursprung übernimmt tatsächlich aufgelösten Actor, tatsächlichen Aktivierungszeitpunkt und alle Unterzeichnenden. Die tatsächliche neue Markerzeile wird vollständig gegen diese Herkunft bestätigt. Die erste maßgebliche Markierung liefert den späteren Abort-/Audit-Actor, das Audit hat seinen eigenen tatsächlichen Abbruchzeitpunkt. Der wirkliche PG-Träger F-7 liest bereits beide Markierungen mit vollständigem Actor, Aktivierungszeiten und CauseSets und die späteren tatsächlichen Actors. Die neuen geschlossenen Werte und ihre strukturelle Kausalform verknüpfen Quelle, Speicherung und Verbrauch. |
| Konkrete Werkzeugkraft und Modulgrenze | Der geplante `JavacTask.parse/analyze`-Prüfer mit tatsächlichen Gradle-Main-Quellen und Klassenpfaden kann die begrenzten Java-Methodenformen sowie die aufgelösten Aufrufsymbole prüfen. Die gepinnte JVM-Prüfung über `javap` kann die tatsächlichen lokalen Instruktions- und Deskriptorformen inklusive synthetischer Zugänge lesen. `PublicationContext` liegt im API-Modul mit dessen Typen, die überprüften Inhaltsmodelle bleiben beim Katalog; Transitionen mit `ProcessDefinition` im Prozessmodul. Die API-Fabrikgrenze muss tatsächlich im gebauten erlaubten JVM-Kreis geprüft werden. Der Entwurf nennt getrennte neutrale Struktur-Fixtures für jede lokale Konstruktion, reguläre Produktbeobachtungen und die tatsächlichen Gradle-Hauptartefakte beider JDKs. Die Semantik beliebiger fremder JVM-Anwendungen ist außerhalb dieser kleinen lokalen Aussage. |
| Plan- und Normbindung | Abschnitt 6 nennt die betroffenen realen Dateigruppen, bestehende ADR-Grundlage und gezielte neue Spec-/ADR-/Fitness-Festlegungen. Abschnitt 7/7.1 ordnet V-1 bis V-4 vollständige technische Konstruktionen, reale bestehende Träger, neue normale Beobachtungen und rote harmlose Struktur-Fixtures zu. Die Rollen entscheiden vor dem Bau gemeinsam über Norm und Schreibpfadübergabe mit 545/564. Der bisherige Code und die Abnahmen bleiben erhalten; ein neuer Bau allein beweist die behauptete Gleich-/Höherwertigkeit noch nicht. |

## Summary

| Kategorie | Anzahl R1 | Offen nach R2 |
|---|---:|---:|
| HIGH | 1 | 0 |
| MEDIUM | 0 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tatsächliche Aufruferbindung fehlt im Besitzbeleg.

## Verdikt

**Freigabefähig als Vor-Bau-Machbarkeitsentscheidung auf R2.** Die vier Verifikationsbereiche besitzen
konkrete lokale technische und tatsächlich ausführbare Prüfwege. Der Vor-Bau-Befund zur Prozess-Brokerrolle
ist in §7.2 vollständig berücksichtigt. Die konkrete Norm-/ADR-/Planfassung ist auf dieser Grundlage
mit den benannten Rollen gemeinsam zu prüfen und dem Operator vorzulegen. Kein universeller formaler
Compiler- oder Datenbanknachweis ist erforderlich.

Die tatsächliche Realisierung und vollständige unabhängige Prüfung der neuen technischen Nachweiskonstruktion,
ihrer grünen und kausalen roten Fitness-Belege sowie der ursprünglichen Fach-/E2E-Abnahmen sind ausstehend.
Die bestehende Abnahmeregelung, die kritischen vier Verifikationsbefunde und der konkrete WorkResult-Beleg
bleiben im Slice bis zum tatsächlichen Nachweis verankert. Erst eine spätere unabhängige Entscheidung am
gebauten Stand kann Gleich- oder Höherwertigkeit gegenüber den bisherigen kritischen Belegen feststellen.

**Übergabe:** Architect und Planner erhalten den freigabefähigen Machbarkeitsentscheid zur Norm- und
Bauvorbereitung; Implementer und Verifier erhalten die konkret gebundenen Prüfgegenstände. Diese Rolle hat
keinen Test gestartet, keine Produkt-/Repository-Dateien verändert und keine Closure erklärt.
