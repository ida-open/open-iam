# Slice slice-402: Logik von Betreiberbindung, Siegel und Katalog aus dem Durchstich ziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang Schritt 4) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-402`).

**Autor:** Claude (Implementer von `slice-393`, Schnitt nach §4 dort). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall der Liste in §3 läuft als Unit gegen Fakes in `make test` und nicht mehr im Quellsatz
`durchstich`. Der Slice trägt den Teil von
[slice-393](../done/slice-393-logik-von-security-und-katalog-aus-dem-durchstich-ziehen.md), den dessen Lauf
nach §4 dort abgab: Betreiberbindung und Siegel aus `blf-security`, alle Fälle von `blf-catalog` und die sechs Katalog-
und Belegfälle, die `slice-385` an `slice-393` übergab, dazu der Katalogfall, den `slice-392` an `slice-393` übergab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice.
- Keine E2E-Fälle — `slice-389`.
- Keine Fälle der Audit-Kette — `slice-393`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Jeder Fall der Liste in §3 läuft in `make test` gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt, außer
      den vier Fällen, die nach der Durchsicht in §3 die Verdrahtung in `Basiskomposition` prüfen und mit Träger
      slice-395 dort bleiben; ein Fake eines Ports mit Vertragsfällen im Testkit besteht sie (Nr. 1 a)). Beleg: 17
      `@Test` und eine `@TestFactory` in `blf-testing` grün (Verifikation), Umzugsbilanz bilanzpflichtig 14, Befunde 0.
- [x] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung oder dem Fall, der den Rest hält; je Fall wird eine Mutation, die den Durchstich-Fall rot
      machte, im Unit-Fall rot beobachtet, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“, Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/` | neu | verlagerte Unit-Fälle (`OperatorBindingAdoptionTest`, `PseudonymKeyStoreTest`, `RulePackageRejectionTest`, `TenantAllowlistCatalogTest`, `RuleActivationRejectionTest`) und ihre Welten (`SatzWelt`, `KatalogWelt`) |
| `blf/testing/blf-testing/build.gradle.kts` | update | `testImplementation(project(":blf-catalog"))`; die Allowlist von `make architecture-check` führt die Kante schon |
| `referenzanwendung/src/durchstich/` | update | verlagerte Fälle und ihre Helfer ohne Aufrufer verlassen den Quellsatz; die vier Fälle mit Zusicherungen über `Basiskomposition` bleiben mit voller Prüfung (Durchsicht unten) |
| [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) §3 | update | übernimmt die Fälle, die nach [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 c) keine Unit eines Kern-Moduls sind, und den Rest der Paketabweisungen |
| `harness/sensors/durchstich.md` | update | die Beschreibung nennt die verlagerte Zulassungsprobe und die verlagerten Teile der Schlüsselbestandsprobe nicht mehr (`AGENTS.md` §4) |
| `harness/README.md` §Sensors, `docs/developer/bauen-und-testen.md` | update | `make test` fährt Betreiberbindung, Siegel, Freigeberliste und Abweisungen des Katalogs (`AGENTS.md` §4) |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

Übernommene Fälle (Quelle: Klasse „Fall“ im Quellsatz `durchstich`):

- `OperatorBindingPostgresTest` „die Betreiberbindungs-Vertragsfälle laufen gegen PostgreSQL und die echte
  Auditkette“, „unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen“, „Erklaerungen aendern nach
  Wirkung den Rechtezaehler und jede Annahme mit Erklaerung warnt“ (Unit `blf-security` nach `slice-383`).
- `PseudonymKeyStoreDurchstichTest` „MAC Leser behält gebrauchte Kennungen über erneute Komposition und
  Mandantengrenze“, „Erstbindung rollt zurück und ein abweichender Provider ersetzt keinen Siegelstand“ (Unit
  `blf-security`).
- `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der
  Kette“, „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“ (Unit
  `blf-catalog`).
- `TenantAllowlistPostgresTest` „Version null, kanonische Schluessel, Gleichheit und Wertdifferenz in der Kette“,
  „Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands“, „nicht erfassbare Abweisung
  meldet PERSISTENCE_UNAVAILABLE ohne Ereignis und ohne Sperre“, die `@TestFactory` „Kanonische Schluesselhuellen mit
  ungueltigen Punkten aendern den Stand nicht“, „Mandanten gesperrt, geloescht und getrennt“, „Ablehnung, Ersetzung,
  Ablauf und Widerruf betreffen nur neue Aktivierungen“, „Gemischter Altbeleg laedt nach Rotation mit
  operatorgebundenen Altschluesseln“, „warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder
  Folgeaufruf liest neu“, „verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen
  ab“, „Digest und falsche Mandantenbindung werden vor der Schluesselhistorie abgewiesen“ (Unit `blf-catalog`).
- Aus `slice-392` (dort Träger `slice-393`, umgestuft von Unit `blf-engine`, Abweisung und Altstand liegen in
  `RulePackageCatalog`): `RuleActivationPostgresTest` „Aktivierung weist gespeicherten Entwurf ab und erhaelt den
  lesbaren Altstand“ (Katalog).

Summe: 17 `@Test` und eine `@TestFactory` in `blf-testing`. Vier der Quellfälle bleiben zusätzlich im Durchstich,
weil sie die Verdrahtung in `Basiskomposition` prüfen (Durchsicht unten).

**Nach §4 zurückgeführt, Träger**
**[slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md):**
die sechs Fälle aus `slice-385` (dort Träger `slice-393`) bleiben im Durchstich. `TenantModelPostgresTest` „ein defekter
aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“, „Compiler prueft historische Signaturen eines
reinen Autorenentwurfs vor der Auswertung“, „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“,
„Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ binden den Modellkatalog des
Katalogs, den Compiler, die Policy und den Objektport; `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle
halten die registrierte Dezimalgrenze auch in Listen ein“, „fehlendes und leeres Relationsziel nennen Fachcode Regel und
Feldpfad“ den Katalog mit `blf-policy` und Engine. Nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 c) ist ein Fall, der ein zweites Fachmodul oder die Engine bindet, keine Unit seines Moduls; die Komposition der
Referenzanwendung ist sein Ort.

**Durchsicht der 18 Quellfälle auf Zusicherungen über `Basiskomposition`.** `Basiskomposition` nimmt allein eine
JDBC-Verbindung und baut daraus die Adapter von PostgreSQL. Ohne PostgreSQL lässt sie sich mit den gebundenen Doubles
nicht bauen, deshalb gibt es keinen Unit-Fall der Referenzanwendung (Weg a)). Jeder Fall, der die Verdrahtung prüft und
dessen Verdrahtung kein verbliebener Fall hält, bleibt mit voller Prüfung im Durchstich (Weg b)). Träger ist
[slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md), wortgleich in §3 dort.

| Quellfall | Weg im Durchstich | Zusicherung über `Basiskomposition` | gehalten von |
|---|---|---|---|
| `OperatorBindingPostgresTest` drei Fälle | `AdoptOperatorBindings` direkt gebaut | keine | — |
| `PseudonymKeyStoreDurchstichTest` zwei Fälle | `RecordPseudonymKeyStore` und `PseudonymSealBinding` direkt gebaut | keine | — |
| `RuleActivationPostgresTest` „Aktivierung weist gespeicherten Entwurf ab …“ | `Scene` baut `RulePackageCatalog` direkt | keine | — |
| `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen …“ | `app.rules` | Katalog mit Engine verdrahtet: nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an; Audit und Schemastand des Katalogs | Fall bleibt im Durchstich |
| `NeuberechnungTest` „ohne Freigabe und mit fremden Schluesseln …“ | `app.rules` | wie davor, dazu der Rechtezähler der Komposition | Fall bleibt im Durchstich |
| `TenantAllowlistPostgresTest` „Mandanten gesperrt, geloescht und getrennt“ | `allowlistPort`, `app.close()` | `TenantAllowlist` mit `initialized::get`: nach `close()` `NOT_INITIALIZED` | Fall bleibt im Durchstich |
| `TenantAllowlistPostgresTest` „Gemischter Altbeleg laedt nach Rotation …“ | `allowlistPort`, `rules`, Parameter `allowlist` | Parameter `allowlist` als `legacyKeys` des Katalogs | Fall bleibt im Durchstich |
| `TenantAllowlistPostgresTest` „Version null …“, „Abweisung nennt changedBy …“, „nicht erfassbare Abweisung …“ | `allowlistPort` | `allowlistPort` ist `TenantAllowlist` mit dem Auditschreiber der Komposition | `TenantAllowlistPostgresTest` „Auditfehler rollt Liste zurueck …“ und „ungueltiger Auditwert …“ |
| `TenantAllowlistPostgresTest` Fabrik „Kanonische Schluesselhuellen …“, „Ablehnung, Ersetzung …“, „Digest und falsche Mandantenbindung …“ | `allowlistPort`, `rules` | der Katalog prüft gegen dieselbe `TenantAllowlist` und dieselbe `INSTALLATION_ID` | `TenantAllowlistPostgresTest` „Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op“ |
| `TenantAllowlistPostgresTest` „warmer Paketladeaufruf …“, „verschiedene historische Versionen …“ | `rules` als `CatalogView`, `lease` | `rules` ist der Katalog ohne Zwischenspeicher | `TenantAllowlistPostgresTest` „parallele Loeschung nach dem ersten Historienlesen …“ |

Die Unit-Fälle der vier verbliebenen Quellfälle bleiben in `blf-testing`: Sie halten die Logik des Katalogs auf der
Unit-Stufe, der Durchstich hält die Verdrahtung, bis slice-395 sie umzieht.

- Vor dem ersten Code nennt §3 je Fall Stufe, Ziel (Klasse und Testname) und jede Zusicherung mit ihrer Entsprechung;
  einen Rest, den der neue Fall nicht prüft, mit dem Fall, der ihn hält, oder ausdrücklich ohne.
- Ort der Fälle: Die Vertragsfälle der Betreiberbindung laufen allein, wo das Testkit auf dem Klassenpfad liegt
  (`blf-testing`); `blf-security` und `blf-catalog` dürfen nach ihrer Build-Allowlist nicht an `blf-testing` hängen
  (wie in §3 von `slice-393`). Der Satzspeicher im Speicher von `blf-testing` führt allein die Tabelle der
  Vertragsfälle; ein Fall über Tabellen von `blf-security` braucht einen Fake, den die Vertragsfälle von
  `RecordStore` binden, oder er wird nach §4 zurückgeführt.
- `blf-catalog` hat mit `CatalogFixture`, `TenantAllowlistTest`, `UebernommeneAllowlistTest`, `RulePackageCatalogTest`
  und `FreigabenachweisTest` bestehende Fälle; ein Durchstich-Fall, dessen Zusicherungen ein bestehender Fall schon
  hält, wird diesem zugeordnet statt neu geschrieben.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.

### Stufe, Träger und Zusicherungen

Gelesen wurden `SPEC-357` (Betreiberbindung), `SPEC-236` Nr. 4 und 7 (Schlüsselbestand und Siegel), `SPEC-336`
(Allowlist), `SPEC-041` (Freigabenachweis) und `SPEC-457` Nr. 3 (Prozessdefinitionen bei der Aktivierung).

Stufe aller verlagerten Fälle: Unit im Test-Task von `blf-testing`, nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b). Jeder Port mit Vertragsfällen läuft über sein gebundenes Double der Test-Fixtures: `MemoryUnitOfWork`,
`MemoryRecordStore` über die deklarierten Tabellen von `blf-security` und `blf-catalog` samt Probe-Deklaration,
`MemoryTenantRegistry`, `MemoryCounterStore`, `MemoryAuditChainStore`, `MemoryAuditLog`, `MemoryRecalculationStore` und
`MemoryPseudonymKeys`. Eigene Umsetzungen gibt es allein für Ports ohne Vertragsfälle: `AuthorizationStep` (erlaubt
alles) und ein `AuditWriter`, der vor `ChainedAuditWriter` einen Fehler einspielt. Die Kette schreibt
`ChainedAuditWriter`, geprüft wird sie mit `StoredAuditVerifier`, beide aus `blf-security`. Sie sind hier die
Umsetzung der Ports `AuditWriter` und `AuthorizationStep` aus `blf-api` (`SPEC-440` Nr. 6), für die das Testkit weder
Vertragsfälle noch ein gebundenes Double führt, und kein zweites Fachmodul im Sinn von Nr. 2 c): `EngineWorld` und
`ObjectPortKernelFixture` binden ebenso `DefaultCommandLedger` aus `blf-security` als Unit von `blf-engine`. Die sechs
Fälle für slice-395 binden dagegen Entscheidungslogik eines anderen Moduls (`app.policy.check`, `app.policy.decide`,
Objektport). `SatzWelt` und `KatalogWelt` bauen diese Teile zusammen.

- `OperatorBindingAdoptionTest`: Die Szenarien `OBP-SC-*` laufen gegen `AdoptOperatorBindings` über den Doubles. Die
  Fixture schreibt Entfernungen in die Installationstabelle der Probe-Deklaration und spielt den Auditfehler über einen
  `AuditWriter` vor der Kette ein. Die Abweisung unbekannter Quellprofile hält Code, leeren Stand, keine Claims und
  keinen Zustand; die Erklärungen halten Code, Rechtezähler 1, 1, 2, 3, Zustandsversion 2, drei Warnungen mit Ziel und
  Typ und die fünf Übergänge der Kette, ein Zurückziehen ohne Begründung. Jede Zusicherung des Durchstich-Falls hat
  ihre Entsprechung; PostgreSQL als Speicher ist der Rest.
- `PseudonymKeyStoreTest`: `RecordPseudonymKeyStore` über `MemoryRecordStore`. Die Schlüssel der Verwahrung liefert
  `MemoryPseudonymKeys` statt der eigenen Beobachtung des Durchstichs. Erhalten sind gebrauchte Kennungen, CAS mit
  Vorstand, die Vorverlegung des Kompromittierungszeitpunkts, das Lesen nach erneuter Komposition, `ScopeViolation`
  für den fremden Mandanten und der leere Bestand dort. Bei der Erstbindung sind es Rollback ohne Siegel, Bindung,
  `PSEUDONYMIZATION_UNAVAILABLE` bei abweichendem Provider ohne Schlüsselzeile und dasselbe nach Ruhestand des
  Siegelschlüssels.
- `RulePackageRejectionTest`: Für den Zyklus und die Version als Zahl gelten `RULE_CYCLE_DETECTED` und
  `RULE_PACKAGE_REJECTED`. Ein fremder Nachweis ist `RULE_PACKAGE_INTEGRITY_FAILED`, ein Stand ohne Freigabe
  `RULE_PACKAGE_NOT_APPROVED`. In den vier Katalogtabellen steht keine Zeile, es gibt keinen aktiven Stand. Die Kette
  führt die Ereignisse `RULE_PACKAGE_CHANGE` mit Ergebnis und Grund und ist gültig, der Rechtezähler bleibt 0. Die
  Quellfälle bleiben im Durchstich, weil „nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an“ die
  Verdrahtung von Katalog und Engine prüft.
- `TenantAllowlistCatalogTest`: `TenantAllowlist` und `RulePackageCatalog` über `KatalogWelt`. Die Historienlesungen
  zählt ein `RecordStore`, der an das Double weiterreicht und `get` und `find` auf `blf_allowlist` zählt. Der
  Durchstich zählte die SQL-Abfragen auf dieselbe Tabelle; die erwarteten Zahlen sind dieselben. Der Auditfehler der
  nicht erfassbaren Abweisung wird für den Akteur mit unpaarigem Surrogat eingespielt; im Durchstich lehnte PostgreSQL
  dessen Zeichenkette ab. Jede andere Zusicherung über die Logik (Version, Kette, `changedBy`, Punkte,
  Mandantenzustände, Aktivierungen, Altbelege, Digest und Mandantenbindung) steht wörtlich im Unit-Fall; was die
  Fälle über `Basiskomposition` zusichern, steht in der Durchsicht oben.
- `RuleActivationRejectionTest`: Der Bestand wird über das Double vorbelegt, wie es der Durchstich über
  `PostgresRecordStore` tat. Geprüft werden der Code, der Lifecycle, ein Ereignis mehr in der Kette mit Grund
  `PROCESS_DEFINITION_INVALID`, der aktive Stand und sein Inhalt sowie keine Aufträge und keine offenen Aktivierungen
  in `MemoryRecalculationStore`. Danach ist der kollidierende Stand `RULE_PACKAGE_REJECTED`, der aktive Stand bleibt.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `OperatorBindingPostgresTest` „die Betreiberbindungs-Vertragsfälle laufen gegen PostgreSQL und die echte Auditkette“ | `OperatorBindingAdoptionTest` „die Betreiberbindungs-Vertragsfaelle laufen gegen die Uebernahme ueber den Fakes und die verkettete Auditschrift“ | `OperatorBindingPostgresTest` „Claims werden erst nach dem letzten Verweis frei und Restore entwertet Vollstaende“ · `PersistenzVertragsfaelleTest` „AuditChainStore erfüllt die Kettenverträge einschließlich PERS-CT-16“ |
| `OperatorBindingPostgresTest` „unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen“ | `OperatorBindingAdoptionTest` „unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen“ | `OperatorBindingPostgresTest` „Claims werden erst nach dem letzten Verweis frei und Restore entwertet Vollstaende“ |
| `OperatorBindingPostgresTest` „Erklaerungen aendern nach Wirkung den Rechtezaehler und jede Annahme mit Erklaerung warnt“ | `OperatorBindingAdoptionTest` „Erklaerungen aendern nach Wirkung den Rechtezaehler und jede Annahme mit Erklaerung warnt“ | `PersistenzVertragsfaelleTest` „CounterStore erfüllt den Persistenzvertrag“ |
| `PseudonymKeyStoreDurchstichTest` „MAC Leser behält gebrauchte Kennungen über erneute Komposition und Mandantengrenze“ | `PseudonymKeyStoreTest` „MAC Leser behält gebrauchte Kennungen über erneute Komposition und Mandantengrenze“ | `PseudonymKeyStoreDurchstichTest` „Abgleich wartet auf einen Schreiber und spätere Sicht verwendet den fortgeschriebenen Schlüssel“ |
| `PseudonymKeyStoreDurchstichTest` „Erstbindung rollt zurück und ein abweichender Provider ersetzt keinen Siegelstand“ | `PseudonymKeyStoreTest` „Erstbindung rollt zurück und ein abweichender Provider ersetzt keinen Siegelstand“ | `PseudonymKeyStoreDurchstichTest` „wartende Erstbindung wiederholt einmal und sieht die zuvor bestätigte Siegelzeile“ |
| `TenantAllowlistPostgresTest` „Version null, kanonische Schluessel, Gleichheit und Wertdifferenz in der Kette“ | `TenantAllowlistCatalogTest` „Version null, kanonische Schluessel, Gleichheit und Wertdifferenz in der Kette“ | `TenantAllowlistPostgresTest` „Zwei Replikate schreiben denselben Stand einmal und weitere Staende lueckenlos“ · `TenantAllowlistPostgresTest` „Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op“ |
| `TenantAllowlistPostgresTest` „Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands“ | `TenantAllowlistCatalogTest` „Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands“ | `AuditSupplementIntegrationTest` „alle Ergänzungen behalten Bytes und exakte Fachwerte in beiden PostgreSQL-Ketten“ |
| `TenantAllowlistPostgresTest` „nicht erfassbare Abweisung meldet PERSISTENCE_UNAVAILABLE ohne Ereignis und ohne Sperre“ | `TenantAllowlistCatalogTest` „nicht erfassbare Abweisung meldet PERSISTENCE_UNAVAILABLE ohne Ereignis und ohne Sperre“ | `TenantAllowlistPostgresTest` „ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam“ |
| `TenantAllowlistPostgresTest` „Kanonische Schluesselhuellen mit ungueltigen Punkten aendern den Stand nicht“ | `TenantAllowlistCatalogTest` „Kanonische Schluesselhuellen mit ungueltigen Punkten aendern den Stand nicht“ | `TenantAllowlistPostgresTest` „Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op“ |
| `TenantAllowlistPostgresTest` „Ablehnung, Ersetzung, Ablauf und Widerruf betreffen nur neue Aktivierungen“ | `TenantAllowlistCatalogTest` „Ablehnung, Ersetzung, Ablauf und Widerruf betreffen nur neue Aktivierungen“ | `TenantAllowlistPostgresTest` „Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op“ |
| `TenantAllowlistPostgresTest` „warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder Folgeaufruf liest neu“ | `TenantAllowlistCatalogTest` „warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder Folgeaufruf liest neu“ | `TenantAllowlistPostgresTest` „parallele Loeschung nach dem ersten Historienlesen wird beim naechsten Paketladeaufruf sichtbar“ |
| `TenantAllowlistPostgresTest` „verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen ab“ | `TenantAllowlistCatalogTest` „verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen ab“ | `TenantAllowlistPostgresTest` „parallele Loeschung nach dem ersten Historienlesen wird beim naechsten Paketladeaufruf sichtbar“ |
| `TenantAllowlistPostgresTest` „Digest und falsche Mandantenbindung werden vor der Schluesselhistorie abgewiesen“ | `TenantAllowlistCatalogTest` „Digest und falsche Mandantenbindung werden vor der Schluesselhistorie abgewiesen“ | `TenantAllowlistPostgresTest` „Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op“ |
| `RuleActivationPostgresTest` „Aktivierung weist gespeicherten Entwurf ab und erhaelt den lesbaren Altstand“ | `RuleActivationRejectionTest` „Aktivierung weist gespeicherten Entwurf ab und erhaelt den lesbaren Altstand“ | `RuleActivationPostgresTest` „veraenderte historische Quittung stoppt die Gruppe ohne Cursorfortschritt“ · `PersistenzVertragsfaelleTest` „RecalculationStore erfüllt den Persistenzvertrag und hält exakte Werte“ |

### Mutationen

Je Fall eine Mutation am Hauptcode, beobachtet rot im Unit-Fall, im Wegwerfbaum des committeten Stands `4ce555601`
(eigener Arbeitsbaum neben dem Repo, danach entfernt), je Mutation ein Lauf der Testklasse.

| Fall (Unit) | Mutation | rot |
|---|---|---|
| `OperatorBindingAdoptionTest` „die Betreiberbindungs-Vertragsfaelle …“ | `AdoptOperatorBindings`: kein `audit.append` bei der Übernahme | der Fall und „Erklaerungen …“ |
| `OperatorBindingAdoptionTest` „unbekannte Quellprofile …“ | `OperatorBindingValidation.validSource`: Typ ohne Profil gilt als gültig | der Fall |
| `OperatorBindingAdoptionTest` „Erklaerungen aendern …“ | `OperatorBindingChanges.advancesRights` ohne Vergleich der Erklärungen | der Fall |
| `PseudonymKeyStoreTest` „MAC Leser …“ | `PseudonymKeyRecord`: `compromisedFrom` zählt nicht als Gebrauch | der Fall |
| `PseudonymKeyStoreTest` „Erstbindung …“ | `PseudonymSealBinding`: Vergleich mit dem Provider-Siegel entfällt | der Fall |
| `RulePackageRejectionTest` „ein fehlerhaftes Paket …“ | `RulePackageCatalog`: Formfehler ist `RULE_PACKAGE_INTEGRITY_FAILED` statt `RULE_PACKAGE_REJECTED` | der Fall |
| `RulePackageRejectionTest` „ohne Freigabe …“ | `PackageApprovals.checkActivation`: fehlende Unterschrift ist `RULE_PACKAGE_REJECTED` | der Fall |
| `TenantAllowlistCatalogTest` „Version null …“ | `TenantAllowlist`: Einträge ungeordnet verglichen | der Fall |
| `TenantAllowlistCatalogTest` „Abweisung nennt changedBy …“ | `TenantAllowlist.apply`: Abweisung immer mit `system` | der Fall und „nicht erfassbare …“ |
| `TenantAllowlistCatalogTest` „nicht erfassbare Abweisung …“ | `TenantAllowlist.adopt`: Sperre auch nach gescheiterter Abweisung | der Fall |
| `TenantAllowlistCatalogTest` „Kanonische Schluesselhuellen …“ | `Ed25519PublicPoint.isValid` ohne Prüfung der Gruppenordnung; die erste Mutation (ohne `y >= p`) blieb grün | Fall „Ed25519 gemischte Ordnung“ |
| `TenantAllowlistCatalogTest` „Mandanten gesperrt …“ | `TenantAllowlist.requireActive`: `DELETION_PENDING` gilt als aktiv | der Fall |
| `TenantAllowlistCatalogTest` „Ablehnung, Ersetzung …“ | `PackageApprovals.admitted`: Widerruf wird ignoriert | der Fall |
| `TenantAllowlistCatalogTest` „Gemischter Altbeleg …“ | `PackageApprovals.checkLoad`: Beleg ohne Listenversion ohne Altschlüssel | der Fall |
| `TenantAllowlistCatalogTest` „warmer Paketladeaufruf …“ | `PackageApprovals.checkLoad`: Historie je Unterschrift neu gelesen | der Fall |
| `TenantAllowlistCatalogTest` „verschiedene historische Versionen …“ | `PackageApprovals.checkLoad`: Signaturfehler erst nach allen Unterschriften | der Fall |
| `TenantAllowlistCatalogTest` „Digest und falsche Mandantenbindung …“ | `PackageApprovals.checkLoad` ohne `checkBinding` vor der Historie | der Fall |
| `RuleActivationRejectionTest` „Aktivierung weist gespeicherten Entwurf ab …“ | `RuleChecker.checkCreationPaths` prüft nicht; zwei Mutationen an den Code-Zuordnungen in `PackageContentReader` und `RulePackageCatalog` blieben grün, dieser Weg führt nicht dorthin | der Fall |

Die Verdrahtung in `Basiskomposition` halten die vier im Durchstich verbliebenen Fälle. Belegt im Wegwerfbaum des
committeten Stands `1cb08335a`, je Lauf allein `TenantAllowlistPostgresTest` gegen PostgreSQL aus Docker Compose; ohne
Mutation sechs Fälle grün:

| Mutation an `Basiskomposition` | rot |
|---|---|
| `TenantAllowlist(…, clock) { true }` statt `initialized::get` | `TenantAllowlistPostgresTest` „Mandanten gesperrt, geloescht und getrennt“ (`PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED`) |
| `legacyKeys = { emptyList() }` statt `allowlist` | `TenantAllowlistPostgresTest` „Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln“ |


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-393` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle passen nicht in einen Lauf; dann teilt der Planner
  nach Modulen (`blf-security`, `blf-catalog`, Fälle aus `slice-385`).
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger, und der Fall
  bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Durchstich-Targets enden auf dem Closure-Stand mit Exit 0,
und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fake weicht vom Adapter ab, und der verlagerte Fall prüft das Verhalten des Fakes statt der Zusage.
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Rechtezähler im selben
  Fall).
- Die Katalogfälle aus `slice-385` binden Compiler, Policy und Objektport zugleich; ihr Rest außerhalb des Katalogs
  braucht einen Träger in einem anderen Modul.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** 14 der 18 Quellfälle laufen in `make test` von `blf-testing` gegen die gebundenen Doubles
  der Test-Fixtures (17 `@Test` und eine `@TestFactory` in `OperatorBindingAdoptionTest`, `PseudonymKeyStoreTest`,
  `TenantAllowlistCatalogTest`, `RulePackageRejectionTest`, `RuleActivationRejectionTest`; Aufbau `SatzWelt` und
  `KatalogWelt`) und haben den Quellsatz `durchstich` verlassen. Kein Hauptcode, kein neuer Fake eines Ports; neu ist
  allein die Kante `testImplementation(project(":blf-catalog"))`. Die Umzugsbilanz ist grün mit 14 bilanzpflichtigen
  Fällen.
- **Was ging anders als geplant:** Die Durchsicht nach Review F-1 ergab vier Quellfälle, die die Verdrahtung in
  `Basiskomposition` prüfen (zwei von `NeuberechnungTest`, „Mandanten gesperrt, geloescht und getrennt“, „Gemischter
  Altbeleg …“). Sie bleiben mit voller Prüfung im Durchstich, Träger
  [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) §3; DoD 1 nimmt sie aus
  (V-3). Die sechs Katalogfälle aus `slice-385` gingen nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 c)
  ebenfalls an slice-395.
- **Mutationen:** Tabellen in §3. Unit auf `4ce555601`: 18 Mutationen je in ihrem Fall rot, drei grüne Zwischenstufen
  offen genannt. Verdrahtung im Durchstich auf `1cb08335a`: `{ true }` statt `initialized::get` und leere Altschlüssel
  machen je ihren Fall rot (K1, K2). Die Verifikation fügte zwei eigene Mutationen hinzu (A, B), beide rot. Beide
  Commits liegen im Zweig und kommen mit dem Merge auf `main`.
- **Doku-Update:** Zeile `make test` in `harness/README.md`, `docs/developer/bauen-und-testen.md`,
  `harness/sensors/durchstich.md`; kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-402-review.md), merge-blockierend wegen F-1, danach behoben.
  F-1 (MEDIUM, zwei entfernte Fälle prüften die Verdrahtung in `Basiskomposition`, keine Stufe hielt sie) behoben
  durch die Durchsicht aller 18 Quellfälle; die vier mit Verdrahtung bleiben im Durchstich. F-2 (Sensor-Zeile und
  Entwicklerdoku) behoben; F-3 (`legacyKeys` ohne Aufrufer) behoben, „Gemischter Altbeleg …“ ruft ihn wieder; F-4
  (`blf-security` als zweites Modul neben `blf-catalog`) mit Begründung in §3 beantwortet, nach der Verifikation mit
  Nr. 2 c) vereinbar. I-1 bis I-5 angenommen, I-6 behoben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-402-verifikation.md), DoD-konform bis auf die
  Closure-Pflichten. V-1 (drei Integrationsstempel ungültig) erledigt durch `make integration-test` an der Closure,
  Stempel in `065cb13cd`; V-2 (Rest-Zelle „Abweisung nennt changedBy …“ nannte Halter ohne Kettenprüfung) behoben, die
  Zelle nennt `AuditSupplementIntegrationTest` „alle Ergänzungen behalten Bytes und exakte Fachwerte in beiden
  PostgreSQL-Ketten“; V-3 (DoD 1 sagte mehr zu als geliefert) behoben, DoD 1 nimmt die vier Fälle mit Träger
  slice-395 aus.
- **Belege mit Commit:** `main` (`435960fd1`, slice-394) in `904de9f57` gemergt; Konflikte in `harness/README.md`
  (Zeile `make test`) und `docs/developer/bauen-und-testen.md`, beide Seiten behalten. Auf `904de9f57`: `make gates`
  Exit 0, 2 min 3 s; Stempel von `open-iam-access` und Referenzanwendung in `1671753d6`. Auf `1671753d6` nacheinander
  nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), kein anderer
  Durchstich lief: `make durchstich` Exit 0, 195 Fälle, 0 rot, 4 min 33 s; `make durchstich-keycloak` Exit 0,
  12 Fälle, 1 min 14 s; `make durchstich-ganzer-weg` Exit 0, 1 Fall, 1 min 3 s; `make contract-test` Exit 0 (556 Fälle
  PASS, 19 s); `make integration-test` Exit 0 (5 Einheiten PASS, Archiv, Persistenz und Keycloak-Connector gelaufen,
  3 min 24 s); `make stempel-check` Exit 0 (25 s), es nennt danach keine Integrations- oder Generator-Einheit ohne
  gültigen Stempel. Danach `main` (`3de1711d1`, allein Planungsdokumente von slice-406 und slice-407) in `d9b5bfc4b`
  gemergt; Konflikt in slice-395 §3, beide Seiten behalten; die Durchstiche gelten weiter. `make gates` auf dem
  Endstand im Commit danach.
- **Risiken aus §6:**
  - Fake weicht vom Adapter ab: **entfallen** — die Doubles sind an die Vertragsfälle gebunden, und die Reste gegen
    PostgreSQL haben Halter in „Fall → Ziel“.
  - Umzug verliert eine Zusicherung: **eingetreten** — die Verdrahtung in `Basiskomposition` (F-1), behoben vor der
    Verifikation.
  - Rest der Katalogfälle aus `slice-385`: **weiter offen**, Träger slice-395 §3.
- **Lerneintrag (benannte Regel-Lücke, Review statt Lauf):** Ob ein Port-Umsetzer aus `blf-security` neben einem
  Kern-Modul ein „zweites Fachmodul“ nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) ist, entscheidet bisher je Slice der Plan; Nr. 2 c) und die Spezifikation definieren „Fachmodul“ für den
  Kern nicht. Kehrt die Frage wieder, geht sie an den Architect. Dazu die Grenze des Gates: `make umzugsbilanz` prüft,
  dass ein Fall in „Rest gehalten von“ existiert, nicht, was er hält. F-1 und V-2 nannten existierende Fälle ohne die
  zugeschriebene Zusicherung; das fängt allein das Review.
- **Beobachtungs-Register:** Evidenz `slice-402` zu `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`
  ([Eintrag](../observations/BEO-ALL/abdeckung-beim-umzug-der-tests-verloren/observation.md)) für F-1, siebtes
  Auftreten und erstes nach der Verkörperung; `state.md` nennt die Grenze des Gates. V-2 ist eine Nachbarklasse ohne
  Verlust und zählt dort nicht.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen
dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** beim Start durchzugehen; bekannt beim Anlegen:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`.

Alle berührten Sub-Areas GF.
