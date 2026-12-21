# Review-Report: slice-289 — Konstruktive Verifikation 2026-12-21 (Zwischenstand)

**Review-Art:** Verifikation gegen Plan, DoD, Spec und angenommenen
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md).

**Gegenstand:** `a95a8755b8dc4a46218e82732e5daaacc5ae6ed0` (`slice-289`), feste Archivkopie in
`/tmp/verify289-a95a.o9Fv2m`. Beobachtete Laufberichte werden getrennt vom Quellenstand benannt.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md` ·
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

- `slice-289` §3 konstruktiver Nachweis, ursprüngliche Verifikation V-1 bis V-4,
  angenommener [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) R2b,
  SPEC-005 Nr. 7, SPEC-440 Nr. 6 g), SPEC-441 Nr. 2/3/9,
  SPEC-463 Nr. 1 c), SPEC-082 Prozesswirkung, SPEC-282.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- AGENTS.md §§3–6, Harness-Konventionen §Kritikalität von DoD-Punkten,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- Tatsächlich beobachtete neutrale Strukturberichte und reguläre Unit-XMLs aus dem Implementerlauf.

## Findings

Die übrige Beleglücke V-1 bis V-4 bleibt bis zur vollständigen unabhängigen Leistung offen.
Am realen Produkt wurden die folgenden begrenzten zusätzlichen Nachweisarbeiten festgestellt. Sie betreffen
vorhandene deklarierte technische Zusagen und reguläre Beobachtungen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1a | MEDIUM | Die neue Reader-Ergebniskopplung ist fachlich vorhanden. Die Körperprüfung der unmittelbaren Bridge fehlt. | SPEC-082, SPEC-005 Nr. 7 a) | `JvmProofPolicy.body`, `RulePackageReader.content` | ja, Formprüfung | Unvollständige Quellen-/Wirkungs-Fitness |
| V-3a | MEDIUM | Die tatsächliche Ein-Transaktions-Routine ist im Produkt vorhanden. Die gemeinsamen äußeren Tx- und Retry-Brückenkörper fehlen im Bestand der geschlossenen Form. | [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 1/5, SPEC-005 Nr. 7 g) | `RulePackageCatalog.transaction`, `attempts`, `JvmProofPolicy.body` | ja, Formprüfung | Unvollständige Quellen-/Wirkungs-Fitness |
| V-4a | MEDIUM | Der PG-Durchstich liest die vollständige Herkunft der Markierungen und die tatsächlichen Audit-Actor-Werte. Die Abortzeit im persistenten Audit bleibt unbeobachtet. | SPEC-005 Nr. 7 e), §3 V-4 | `ProzessAktivierungDurchstichTest.abortAudits` | ja, regulärer Closure-Träger | Unvollständiges reguläres Orakel |
| V-4b | MEDIUM | Der getrennte neutrale Werttupel-Projektionsfall bleibt unklar. Die vorhandene neutrale Form zur Projektion ändert gleichzeitig den Empfängertyp und den Writer. | SPEC-082 PROCESS-STRUCTURE-05 | `NeutralProof`, `NeutralFixtures` | ja, neutrale lokale Formprüfung | Unvollständiges neutrales Fitness-Orakel |

Die Punkte sind dem Implementer für den nächsten stabilen Stand übergeben. Er ergänzt die unmittelbaren bestehenden
Brückenkörper, einen regulär beobachteten persistenten Audit-Zeitwert und einen harmlosen, getrennt gebundenen
neutralen Mehrwert-Formfall. Die geplante Abgrenzung bleibt unverändert. Kein Eingriff in produktive Schutzprüfungen.

## Negativbefunde und tatsächlich gelesene Teilzusagen

### V-1 — Geschützte Gültigkeits- und Entscheidungsbedingungen

`RulePackageCatalog.activate` ruft unter der regulären Rights- und ausschließlichen Paketautorität die vollständige
Aktivierungsprüfung auf. `RegularPackageStands.activeForPublication` liest tatsächliche State-Seiten, unabhängigen
Count, eindeutige Schlüssel und beendete Cursorfolge, sortiert die aktiven regulären Stände aus derselben Quelle.
`abortWitnesses` bindet die benötigten IDs an wirklich frühere aktivierte Inhalte desselben Pakets. Der gemeinsam
geprüfte Katalogpfad liefert `CatalogPublicationProof.checked` genau die gelesenen Definitions-, Fremd- und
historischen Mengen sowie den tatsächlichen Teilnehmer. `RegularPublication` bindet denselben geprüften Inhalt,
gleichen Teilnehmer, unveränderte Ursachen, Taktwert und Actor an den erworbenen Hold. `PackageContentReader`
behält Digest-/Approval-/Inhaltsprüfung und die bestehenden Abweisungsformen. `ProcessStateFactsTest` trägt die
unabhängigen vier Publikationsbedingungen als 16 Kombinationen und ergänzt 8 Kombinationen der beiden Listen
und des Teilnehmers. Der Reader beweist die Listenform, den ersten Pfad und geordnete reguläre Werte.

`ProcessActivation` liest vollständige paketgebundene Wirkbeginne und Festlegungen und vergleicht wirklich gespeicherten
Nachzustand gegen die lokal konstruierte Relation in derselben Tx. `ProcessStateFacts.disposition` bestimmt disjunkte
Zustände aus tatsächlichen geordneten Erstzeilen, offener numerischer Grenze und geklärter exakter Sequenz.
`RegularPackageStands.activatedSequence` liest tatsächliche Lifecycle- und Receipt-Schlüssel. `ProcessStart.NewStart`
fordert echten aktiven gebundenen Stand und die Zeit-/Triggerrelation. `ContinueProcess.checked` bindet tatsächliche
Instanz, geladenen Inhalt, Clear und Hold, `AbortProcess.checked` die tatsächlich ermittelte Festlegung.
`InstanceTransition` hat spezialisierte Feldmengen; normale fachliche Zustandsänderung verlangt `ContinueProcess`,
`ProcessInstances.write` konsumiert die entsprechende Tx und den CAS-Stand. Tatsächlicher `execute`-Handler,
Kandidaten-`apply` und Folgeinstanz konsumieren den gebundenen Kontext. Fehler-, Empfangs- und Dispatch-Wege besitzen
getrennte primitive Resultatrelationen und geschlossene Feldmengen. Der bisherige WorkResult-Kausalbeleg bleibt am
aktuellen regulären Pfad und im grünen Aktivierungstest enthalten. Die Portpflichten für RecordStore-Count,
PK-Prefix/Bounds/CAS, tatsächliche Adapter und Fehlerpfade werden zusätzlich durch aktuelle Vertragsbelege getragen.

### V-2 — Besondere Sperrwirkung und Commitordnung

`PackageHold` und `EventRightsHold` besitzen private, unveränderliche Formen und werden nach tatsächlichem Aufruf des
gebundenen CounterStore erworben. Derselbe Mandant, Tx, PaketKey und Mode bleiben am Wirkungstyp. Die Aktivierung
bindet EXCLUSIVE, Schritt und Timer SHARED mit erneuter Entscheidung. Der normale Brokerweg erwirbt Rights vor
Trace im tatsächlichen `Basiskomposition.processBrokerHandler`, die unveränderte `BrokerMessageIntake`-Prüfung
liefert die tatsächliche Nachrichtenquelle. `ProcessKernel.eventAuthority` bindet erneut Rights SHARED.
`ProcessBrokerIntakeTest` beobachtet die tatsächliche reguläre Reihenfolge SHARED, trace, SHARED mit identischer
Tx-Identität und bestätigtem Rücklauf. `CounterStoreContract.sharedReentry` beobachtet den Wert und die fortdauernde
Ausschließlichkeit an drei neutralen unabhängigen Zählern durch die vorhandenen konkurrierenden LockSubject-Fälle.
Der PG-Durchstich beobachtet die tatsächliche zurückgekehrte Paket-Advisory-Sperre im normalen Ablauf und den
Schritt- vor Aktivierungscommit. Die aktuelle echte PG-Ausführung ist noch fällig.

### V-3 — Rücklauf, Bestandswahrung und Restore

`RulePackageCatalog.publishRegular` führt State, konkrete Teilnehmerwirkung, Auftragsanlage und Audit zusammen
mit dem gebundenen Publikationsctx aus. `transaction`/`attempts` betreiben den gemeinsamen Retry-/UoW-Rahmen. Die
Abweisungs-Auditfolge besitzt ihren eigenen Rücklauf nach dem fehlgeschlagenen Vorgang. Der lokale Installerweg
`PostgresProcessActivationUpgrade.installFromModule` bindet die beiden Tabellen an die echte neutrale Modulressource,
validiert deren Form und erzeugt die geschlossene geprüfte DDL-Struktur. `CreateOnlyProcessSchema` liest vollständig
die zugelassene CREATE-Form, vergleicht Tabellen, Spalten/Typen/Schlüssel und Index gegen die tatsächliche Quelle.
`ProcessActivationInstallation` sperrt und prüft zunächst den vollständigen Altbestand, erzeugt einen privaten
`CheckedInstallation` mit genau dem Statement und Schema, führt den CREATE-Aufruf und Commit in derselben JDBC-
Transaktion aus und rollt reguläre Fehler zurück. Die drei JDBC-Fälle beobachten genaue Vorgangsfolge, Rücklauf mit
ursprünglicher Ausnahme und die reguläre Abweisung einer bereits offenen Transaktion. Vier PG-Fälle tragen den
vollständigen Tabellen-/Schema-Vergleich, Stopper und alten Zustand mit Instanz. Der Restore-Durchstich liest die
16-Tabellen-Projektion aus Quelle und tatsächlicher PG-Template-Kopie vor weiterer Verarbeitung, dann wirkende
reguläre Fortsetzung und späteren Abbruch. Die Runtime trägt keinen vergangenen transaktionsübergreifenden Marker-
oder Wirkbeginnwert. Die tatsächliche aktuelle Integration und Durchstichabnahme sind fällig.

### V-4 — Herkunft und Auditdarstellung bei mehreren Abbruchfestlegungen

Die Publikationsquelle trägt genau den tatsächlichen Clock-Wert, Actor/Issuer und unveränderliche vollständige
Ursachenmenge. `markersAfter` erhält vorherige Marker, konstruiert je unterschiedlicher neuer ID den gebundenen
Schlüssel mit tatsächlicher Sequenz und Ursprung. Die Testrelation unterscheidet zwei neue IDs und doppelte
Nennung bei unverändertem altem Marker. Der echte Nachzustandsvergleich umfasst vollständige `Marker`-Werte
(einschließlich Origin und Processing). Der persistente Abbruchweg bindet die erste maßgebliche Festlegung je
Instanz. `finishAbort` verwendet deren Actor, tatsächlichen Clock-Wert der Abbruchtransaktion und Zustand/Audit
in derselben Tx. Der PG-Träger liest die tatsächlichen vollständigen Marker (einschließlich Ursachen) und
beide Audit-Actor-Werte. Die Uhrzeitbeobachtung und der zusätzliche neutrale Mehrwert-Formfall sind V-4a/b.

## Beobachtete Läufe und feste Formprüfung

- `produkt-und-erzeugerregeln.log` unter `/tmp/iam-289-r2b-structure-review/` meldet regulären
  `BUILD SUCCESSFUL in 2m 50s` für die Unit-Matrix und einen weiteren gebauten Hauptartefaktlauf.
  Der Strukturprüflauf endete damals mangels Sollformdateien mit Exit 2. Die tatsächlichen Körperberichte,
  Neutralbefunde und Erzeugerregelberichte liegen je JDK vor.
- Der unabhängige Vergleich `sort | cmp` der eingecheckten gemeinsamen plus JDK-spezifischen Formmenge
  von `a95a8755b` mit den jeweiligen tatsächlich geschriebenen `actual.tsv` ergab für beide JDKs exakt Exit 0.
  Je JDK 2531 Formen, 0 Erzeugerregelbefunde, 8 konkret erwartete neutrale Befunde. Die neutralen Fälle
  lesen dieselbe Compiler-/JVM-Mechanik auf einer Farbsammlung. Die Gradle-Quelle/Moduleingänge und
  ausgewählten Ausdruckskörper wurden gelesen. Gleichheit von Formhashes bestätigt allein keine Fachsemantik.
- Tatsächlich gelesene JUnit-XMLs, je JDK 21/25 (Unit-Matrix vom 21.12., 14:42–14:43 UTC):

| Klasse | JDK 21 | JDK 25 | Fail/Error/Skip |
|---|---:|---:|---:|
| ProcessStateFactsTest | 6 | 6 | 0/0/0 |
| RulePackageReaderTest | 17 | 17 | 0/0/0 |
| RulePackageCatalogTest | 20 | 20 | 0/0/0 |
| ProcessActivationTest | 10 | 10 | 0/0/0 |
| ProcessKernelLoadRejectionTest | 7 | 7 | 0/0/0 |
| ProcessBrokerIntakeTest | 1 | 1 | 0/0/0 |
| PostgresProcessActivationUpgradeTest | 3 | 3 | 0/0/0 |
| BlfModelCompositionTest | 4 | 4 | 0/0/0 |
| BLF ContractGateTest | 12 | 12 | 0/0/0 |

- `/tmp/iam-289-r2b-gates-a95a8755b.log` meldet tatsächlichen Fehler in `docs-check-host` wegen einer
  überlangen Sensors-Tabellenzelle `harness/README.md:67`. Ein neuer exakter vollständiger Lauf ist erforderlich.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 neue Produktbefunde |
| MEDIUM | 4 begrenzte Nachweisarbeiten |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Unvollständige Quellen-/Wirkungs-Fitness · Unvollständiges reguläres Orakel ·
Unvollständiges neutrales Fitness-Orakel. Die bisherigen V-1 bis V-4 haben weiterhin ihre ursprüngliche Einstufung.

## Verdikt

**Merge-blockierend:** ja, Zwischenstand. Die aktualisierte Implementierung stellt die fachlichen
konstruktiven Quellen-/Wirkungsbindungen weitgehend tatsächlich her. Keine neue bestätigte fachliche
Produktabweichung im gelesenen Umfang. Die gezielten Nachweisarbeiten und tatsächlich beobachteten vollständigen
Port-/PG-/Integrations-/Gatebelege fehlen für das abschließende Verdikt. Negative technische Formbelege und
normative Teilablösung der bisherigen Kausalpflichten sind separat zu prüfen. Ausgelöste E2E-Abnahmen bleiben
an der tatsächlichen Closure auf dem endgültigen Stand Pflicht.

**Übergabe:** Implementer und Parent haben die begrenzten Befunde erhalten. Der Verifier hat zum festen
Stand gelesen und vorhandene tatsächliche Berichte verglichen. Kein Produktpatch, kein eigener schwerer Lauf,
keine DoD-Häkchen oder Lifecycle-Entscheidung.
