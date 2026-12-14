# Slice slice-429: E2E-Fälle zu Policy, Rechten, Identität, Audit, Neuberechnung, Regeln und Registry taggen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1 f) und
Nr. 5) · [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 4) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).

**Berührte Spec-Stellen:** [`SPEC-542`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 10 Nr. 1 und Nr. 6 b) (E2E-Läufe aus der DoD).

**Verantwortlich:** Codex (Implementer, Zweig `slice-429`).

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die E2E-Fälle der Referenzanwendung zu Policy, Rechten, Mandanten, Betreiberbindung, Identität,
Zugriffsquellen, Auditprüfung, Austritt, Neuberechnung, Regelaktivierung, Objektmutation und -löschung, Versionsherkunft
und Registry tragen ihr Szenario und ihre Anforderung als `@spec`, soweit eine Katalog-Zeile sie trägt. §3 misst
33 Kotlin-Dateien mit 128 Fällen in zwei Gruppen.

1. Policy, Rechte, Mandanten, Identität und Audit: 14 Dateien mit 61 Fällen (`TenantPolicyGraphDurchstichTest`,
   `TenantPolicyRuleDurchstichTest`, `TenantModelPostgresTest`, `TenantAllowlistPostgresTest`,
   `MutationRightsPostgresTest`, `MutationRightsBackgroundPostgresTest`, `ProzessRechtePostgresTest`,
   `AccessReadDurchstichTest`, `AccessSourcesContractDurchstichTest`, `OperatorBindingPostgresTest`,
   `AuditVerifierDurchstichTest`, `AustrittUeberAlleModuleTest`, `PrincipalIdentityDurchstichTest`,
   `SourcePseudonymEqualityDurchstichTest`). Ein KDoc nennt `POL-E2E-001`, `-004`, `-006` und `-011`. Die Gruppe hat
   noch keinen Fall mit `@spec`.
2. Neuberechnung, Regeln, Objekte und Registry: 19 Dateien mit 67 Fällen (`DurchstichTest`, `NeuberechnungTest`,
   `CalculationMessagingDurchstichTest`, `RecalculationCatchupDurchstichTest`, `RecalculationPriorityPostgresTest`,
   `RecalculationStandUpgradePostgresTest`, `ModelRecalculationPostgresTest`, `RuleActivationPostgresTest`,
   `RuleActivationProcessTest`, `MultiRelationPathDurchstichTest` (trägt `@spec`),
   `ObjectDeletionCleanupDurchstichTest`, `ObjectDeletionCauseLockDurchstichTest`, `ObjectMutationLockDurchstichTest`,
   `ObjectVersionProvenancePostgresTest`, `ProvenanceUpgradeCatalogTest`, `RegistryObjectPortDurchstichTest`,
   `RegistryLegacyDurchstichTest`, `RegistryTextUpgradeDurchstichTest`, `PostgresSchemaDurchstichTest`). Heute nennt
   einer der beiden Fälle von `MultiRelationPathDurchstichTest` sein Szenario (`REG-E2E-016`) im Tag.

Beide Gruppen laufen im selben Quellsatz hinter `make e2e-embedded`. Die gemeinsame Closure fährt die bestehenden
E2E-Targets einmal. Für beide Gruppen gilt derselbe Start-Trigger in §4.

**Übernimmt:** [slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md) (die Dateien aus §3)
und [slice-430](../done/slice-430-e2e-faelle-zu-neuberechnung-regeln-objekten-und-registry-taggen.md) (Gruppe 2
einschließlich Dateitabelle und DoD).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen E2E-Dateien des Quellsatzes `src/durchstich` trägt
  [slice-431](../in-progress/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).
  Die verbliebenen Unit-Testkommentare unter `src/test` trägt
  [slice-459](../open/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md).
- Keine Tags in den 15 Hilfsdateien der beiden Gruppen (`AuditVerifierPostgresFixture.kt`,
  `MutationRightsFixture.kt`, `MutationRightsModel.kt`, `ProzessRechteFixture.kt`, `TenantPolicyGraphFixture.kt`,
  `TenantPolicyGraphModel.kt`, `ArchivePostgresFixture.kt`, `Mandanten.kt`, `CalculationGraphFixture.kt`,
  `RecalculationPriorityFixture.kt`, `RegistryTextEqualityProbe.kt`, `RegistryTextUpgradePlanProbe.kt`,
  `DeletionRuleProbe.kt`, `DerivedSchemaProbe.kt`, `ModelWritePermissionFixture.kt`) — sie sind Hilfsdateien; ein Tag an
  einer Klasse ohne Fall gilt für keinen Fall und das Werkzeug meldet ihn als Hinweis.
- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5). Ein Fall, den kein
  Szenario des Katalogs trägt, bleibt ohne Katalog-Kennung; §7 nennt ihn.
- Kein neues Szenario im Katalog der Spezifikation und keine Änderung an `make e2e-report` — der Katalog ist
  Fortschreibung des Architects; der Slice meldet, was fehlt (Spec-Lücke mit Träger), und erfindet keine Kennung.
- Kein Verschieben eines Falls in eine andere Teststufe — das ist Umbau und gehört in einen Slice nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), nicht in ein Nachtaggen.
- Kein Ergebnis der E2E-Fälle in der Matrix der Festlegungen — Art E2E zählt getaggt, nicht bestanden
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 c)); das Ergebnis je
  Szenario liefert `make e2e-report`, die Aufnahme in die Matrix trägt
  [slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
- Kein strenger Modus — Re-Evaluierungs-Trigger der ADR, nach dem letzten Nachtag-Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Tags: Für alle 128 Fälle aus §3 ist die Zuordnung geprüft. Trägt ein Katalog-Szenario den Fall, nennt `@spec`
      die Anforderung (`LH-FA-<NN>`) und seine Katalog-Kennung
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)). Ein Kriterium steht am Tag, wenn der Fall den
      zugehörigen Akzeptanzfall vollständig belegt. Jeder Fall ohne Szenario steht mit Datei und Fallname in §7.
- [x] Matrix und Bericht: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form, die Matrix liegt mit Commit vor;
      `make e2e-report` meldet den Befund `ohne-szenario` allein für die Fälle, die §7 als ohne Szenario nennt, und
      keinen Befund `nicht-ausgefuehrt` für einen Fall dieses Slice.
- [x] Läufe: `make gates` grün; die Stempel sind committet; jedes bestehende E2E-Target nach `SPEC-542` Anm. 10 Nr. 1
      ist auf dem Stand grün, der nach `main` geht
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); Exit und Commit in §7);
      `make stempel-check` nennt keine Einheit ohne gültigen Stempel.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags entfällt (interne Testzuordnung).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Die 33 Testdateien aus der folgenden Tabelle unter `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | update | Tag-Form, Anforderung und Szenario nach Nr. 1 f) und Nr. 5 der ADR; nur KDoc und Kommentare |
| `harness/sensors/e2e-report.md` | update | nur im Slice, der als letzter der Gruppe schließt: Satz über den Bestand ohne Tags auf den Ist-Stand bringen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

**Gelesen wurden** die Framework-, Regel-, Mandanten-, Policy-, Governance-, Identitäts- und Pseudonymkataloge
(`SPEC-085`, `SPEC-466`, `SPEC-304`, `SPEC-399`, `SPEC-317`, `SPEC-344`, `SPEC-242`), die Audit-Vertragsfälle
(`SPEC-482` Nr. 9) und die Tag-Form (`SPEC-545` Anm. 12).

**Dateien des Gegenstands.** Gemessen auf `main` (`33e02aa77`, 2026-12-14) mit
`git ls-files -- 'referenzanwendung/src/durchstich/*.kt' 'referenzanwendung/src/durchstich/*.java'`.
Fälle zählt je Datei `grep -cE '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'`.
Kennungen und Fundorte stammen aus Treffern für `LH-`, `SPEC-`, `E2E-`, `ISO-` und `-SC-` im Dateiinhalt.
Der Quellsatz enthält 61 Kotlin-Dateien, davon 44 mit 184 Fällen. Die Tabelle erfasst 33 Testdateien mit 128 Fällen
und 15 Hilfsdateien. Die übrigen 11 Testdateien mit 56 Fällen und zwei Hilfsdateien stehen in §3 von
[slice-431](../in-progress/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).

| Gruppe | Testdateien (Fälle) | Dateien mit `@spec` (getaggte Fälle) | Dateien mit Kennung im Kommentar ohne `@spec` (Fälle) | Dateien mit Kennung im Code ohne `@spec` (Fälle) | Dateien ohne Kennung (Fälle) |
|---|---|---|---|---|---|
| 1 | 14 (61) | 0 (0) | 6 (20) | 1 (3) | 7 (38) |
| 2 | 19 (67) | 1 (1) | 8 (41) | 0 (0) | 10 (24) |

Die Startmessung auf `379a62be7` bestätigt Datei- und Fallmenge. Sie erfasst auch die in KDocs genannten
Katalogformen `E2E-NNN` und `ISO-NN`. §7 nennt die Fälle ohne passende Szenario-Zeile und den jeweiligen Teilbeleg.
Die folgende Zuordnung nennt Fall-Tags und ihre Gegenstände auf dem Stand vor der Änderung.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Bestand | erwartete Festlegungen |
|---|---|---|---|---|
| `TenantPolicyGraphDurchstichTest.kt` | 5 | 0 | `POL-E2E-001`, `POL-E2E-004`, `POL-E2E-006`, `POL-E2E-011` (im KDoc mit Kurzformen) | `SPEC-384` Nr. 2 a) Rollenberechtigung · `SPEC-385` · `SPEC-441` |
| `TenantPolicyRuleDurchstichTest.kt` | 2 | 0 | — | `SPEC-384` · `SPEC-460` |
| `TenantModelPostgresTest.kt` | 10 | 0 | — | `SPEC-384` · `SPEC-386` · `SPEC-042` · `SPEC-041` · `SPEC-385` · `SPEC-441` |
| `TenantAllowlistPostgresTest.kt` | 6 | 0 | SPEC-336 | `SPEC-336` · `SPEC-185` |
| `MutationRightsPostgresTest.kt` | 3 | 0 | — | `SPEC-386` |
| `MutationRightsBackgroundPostgresTest.kt` | 2 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | `SPEC-386` |
| `ProzessRechtePostgresTest.kt` | 5 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | `SPEC-401` · `SPEC-386` · `SPEC-443` · `SPEC-441` |
| `AccessReadDurchstichTest.kt` | 3 | 0 | — | `SPEC-315` |
| `AccessSourcesContractDurchstichTest.kt` | 1 | 0 | `ISO-01` (Vertragskatalog der Verantwortungsquelle) | Fallliste in §7 |
| `OperatorBindingPostgresTest.kt` | 6 | 0 | — | `SPEC-357` |
| `AuditVerifierDurchstichTest.kt` | 3 | 0 | `AVR-SC-01`, `AVR-SC-02`, `AVR-SC-03` (Literale im ersten Fall) | `SPEC-482` · `SPEC-222` |
| `AustrittUeberAlleModuleTest.kt` | 1 | 0 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-301 SPEC-446 | `SPEC-446` |
| `PrincipalIdentityDurchstichTest.kt` | 13 | 0 | — | `SPEC-428` · `SPEC-346` · `SPEC-348` |
| `SourcePseudonymEqualityDurchstichTest.kt` | 1 | 0 | — | `SPEC-443` · `SPEC-356` |
| `AuditVerifierPostgresFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `MutationRightsFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `MutationRightsModel.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ProzessRechteFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `TenantPolicyGraphFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `TenantPolicyGraphModel.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ArchivePostgresFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `Mandanten.kt` | 0 | — | SPEC-453 | kein Fall, kein Tag-Ziel |
| `DurchstichTest.kt` | 12 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-249 | `SPEC-042` · `SPEC-382` · `SPEC-443` · `SPEC-249` · `SPEC-441` · `SPEC-300` · `SPEC-440` · `SPEC-302` |
| `NeuberechnungTest.kt` | 11 | 0 | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) SPEC-249 | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) · `SPEC-249` · `SPEC-461` · `SPEC-041` · `SPEC-004` · `SPEC-386` · `SPEC-301` · `SPEC-300` |
| `CalculationMessagingDurchstichTest.kt` | 4 | 0 | `E2E-002` | `E2E-002` · [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) · `SPEC-386` · [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) |
| `RecalculationCatchupDurchstichTest.kt` | 4 | 0 | — | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) · `SPEC-486` · `SPEC-441` |
| `RecalculationPriorityPostgresTest.kt` | 2 | 0 | `E2E-053` | `SPEC-004` |
| `RecalculationStandUpgradePostgresTest.kt` | 1 | 0 | — | Fallliste in §7 |
| `ModelRecalculationPostgresTest.kt` | 8 | 0 | — | `SPEC-386` · `SPEC-004` · `SPEC-041` |
| `RuleActivationPostgresTest.kt` | 7 | 0 | `E2E-053` | `SPEC-441` · [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) · `SPEC-428` · `SPEC-386` · `SPEC-041` |
| `RuleActivationProcessTest.kt` | 1 | 0 | `E2E-053` | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) |
| `MultiRelationPathDurchstichTest.kt` | 2 | 3 | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) `REG-E2E-016` `SPEC-460` | `REG-E2E-016` · `SPEC-460` · [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) · `SPEC-340` |
| `ObjectDeletionCleanupDurchstichTest.kt` | 1 | 0 | `E2E-011` · SPEC-256 | `SPEC-125` · `SPEC-443` |
| `ObjectDeletionCauseLockDurchstichTest.kt` | 1 | 0 | — | Fallliste in §7 |
| `ObjectMutationLockDurchstichTest.kt` | 3 | 0 | SPEC-386 | `SPEC-386` · `SPEC-443` |
| `ObjectVersionProvenancePostgresTest.kt` | 3 | 0 | — | `SPEC-441` |
| `ProvenanceUpgradeCatalogTest.kt` | 2 | 0 | — | Fallliste in §7 |
| `RegistryObjectPortDurchstichTest.kt` | 2 | 0 | — | `SPEC-440` |
| `RegistryLegacyDurchstichTest.kt` | 1 | 0 | — | Fallliste in §7 |
| `RegistryTextUpgradeDurchstichTest.kt` | 1 | 0 | — | Fallliste in §7 |
| `PostgresSchemaDurchstichTest.kt` | 1 | 0 | — | `SPEC-256` |
| `CalculationGraphFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `RecalculationPriorityFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `RegistryTextEqualityProbe.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `RegistryTextUpgradePlanProbe.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `DeletionRuleProbe.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `DerivedSchemaProbe.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ModelWritePermissionFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |

Kosten der Läufe: Jede Datei unter `referenzanwendung/` ist ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7; die Closure
fährt jedes bestehende E2E-Target nach Nr. 1 dort (`make help` nennt sie), nacheinander und nie zugleich mit einem
anderen Slice ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)): `make e2e-embedded`
und `make keycloak-e2e-embedded` auf dem Stand, der nach `main` geht (nach dem letzten Merge von `main` in den Zweig).
Zur Größenordnung nennt die Closure von wave-012-teststufen 335 s und 175 s; Exit und Commit stehen in §7. Die
Zusammenlegung der Gruppen spart die zweite Closure mit beiden Läufen. Eine
Kommentaränderung in `src/durchstich` ändert zudem den Hash der Test-Einheit `test-referenzanwendung-jdk<z>`
(Verzeichnis des Projekts): `make test` fährt sie neu und `make gates` schreibt den Stempel. Nach den E2E-Läufen fährt
der Lauf `make e2e-report` auf dem sauberen Stand: Für die Fälle dieses Slice meldet er den Befund `ohne-szenario`
allein für die, die §7 als ohne Szenario nennt. Der Gesamt-Exit berücksichtigt auch den übrigen Bestand und
fehlende Szenarien je Anforderung. Die Zuordnung der übrigen E2E-Fälle trägt
[slice-431](../in-progress/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).

- Vorgehen ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)): Ein Fall der
  E2E-Stufe trägt `@spec LH-FA-<NN>` und die Tabellenkennung seines Szenarios. Der Anforderungs-Tag nennt ein
  Kriterium, wenn die Assertions den zugehörigen Akzeptanzfall vollständig belegen. `make e2e-report` liest das
  Szenario aus der Kennung, die weder mit `SPEC-` noch mit `LH-` beginnt. Der Wortlaut der Szenario-Zeile bestimmt,
  welche Schritte und Orakel der Lauf im Fall sucht. Die vorliegenden Hinweise stehen unter „Kennungen im Bestand“.
- Katalog-Kennungen im Bestand: `POL-E2E-001`, `-004`, `-006` und `-011` im KDoc von `TenantPolicyGraphDurchstichTest`
  und `REG-E2E-016` in `MultiRelationPathDurchstichTest` stehen in der ersten Spalte einer Szenarien-Tabelle der
  Spezifikation. `AVR-SC-01` bis `-03` im ersten Fall von `AuditVerifierDurchstichTest` bezeichnen Prüffälle aus der
  Aufzählung in `SPEC-482` Nr. 9. Der Lauf prüft für jeden der drei Audit-Fälle, ob ein Tabellen-Szenario ihn trägt.
- Trägt kein Szenario den Fall, bleibt er ohne Katalog-Kennung und steht in §7 als Befund `ohne-szenario` mit Datei
  und Fall; der Architect entscheidet über ein neues Szenario oder einen anderen Ort des Falls (Folge-Slice aus der
  Closure). Die Zahl ist ein Ergebnis dieses Slice, keine Schätzung.
- Ein Szenario, das mehrere Fälle tragen, steht an jedem von ihnen; `make e2e-report` bewertet es als bestanden, wenn
  jeder Fall mit dem Szenario in jeder Komposition `PASS` ist.
- Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen: Der Slice schreibt keinen Fall.
- Der Satz in `harness/sensors/e2e-report.md` („das Nachtaggen trägt …“) ist nach dem letzten Slice der Gruppe falsch;
  er gehört zur Closure des Slice, der als letzter schließt (§3, letzte Zeile der Tabelle).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und `make e2e-report` stehen in `make help` auf `main`. Die WIP-Ausnahme der
Nachtag-Slices gilt nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Maßstab sind die §3-Dateitabellen
der Pläne in `in-progress/` auf `main`. Umfangreiche Änderungen an Testdateien der Referenzanwendung oder jede Änderung
an einer der Testdateien aus diesem §3 blockieren den Start. Die §3-Dateitabellen von
[slice-351](../open/slice-351-basiskomposition-der-referenzanwendung-abdecken.md),
[slice-352](../open/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) und
[slice-353](../open/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
führen Unit-Quellen und Testnähte.

**E2E-Closure:** Die Closure fährt jedes bestehende Target nach dem letzten Merge von `main` in den Zweig. Sie
wartet mit dem Start, solange eine andere Closure E2E fährt. Die Targets laufen nacheinander. §7 hält je Target
Exit und Commit fest ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Startmessung in §3 liegt oberhalb der Richtgröße von
  etwa 60 Testdateien oder der Review-Report hält fest, dass wegen des Fallumfangs eine zweite Review-Sitzung nötig
  ist. Der Planner prüft den Schnitt entlang der Gruppen aus §1.
- `in-progress` → `open` (blockiert): Die §3-Dateitabelle eines anderen laufenden Slice führt eine Änderung einer
  Testdatei aus diesem §3 oder einen umfangreichen Eingriff in die Testdateien der Referenzanwendung.
- Zurück an den Implementer (E2E-Lauf der Closure rot): Ist ein E2E-Target rot, geht der Slice nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) zurück, auch wenn der Diff nur Kommentare
  ändert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, `make e2e-report` meldet für die
Fälle des Slice den Befund `ohne-szenario` allein für die Fälle, die §7 nennt, `make gates` ist grün, und die
bestehenden E2E-Targets sind auf dem Stand grün, der nach `main` geht.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Zuordnung zu Szenarien ist ein Urteil: Ein falsches Szenario lässt `make e2e-report` ein bestandenes Szenario
  melden, das der Fall nicht ausführt (`BEO-ALL/test-belegt-nicht-was-sein-name-sagt`). Das Review liest jede
  Katalog-Kennung gegen die Szenario-Zeile der Spezifikation. **Ausgang: eingetreten.** F-1 bis F-4 und N-1 sind in
  der Zuordnung behoben. Den offenen fachlichen Nachweis aus F-2 und N-1 trägt
  [slice-455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) §2.
- Viele Fälle des Bestands können ohne Szenario bleiben, weil der Durchstich Verhalten prüft, das der Katalog nicht
  als Szenario führt. Das ist kein Fehler des Slice, sondern eine benannte Spec-Lücke mit Träger (Architect); §7 zählt
  sie je Datei. **Ausgang: eingetreten.** Die Fallliste in §7 unterscheidet Teilbelege und fehlende Orakel.
  [slice-455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) §2 trägt die konkreten
  Architect-Entscheide.
- Die E2E-Läufe der Closure dauern zusammen rund neun Minuten und laufen allein, mit gedeckeltem Speicher; sie sind
  der teuerste Teil des Slice. **Ausgang: entfallen.** Die beiden Targets liefen sequenziell in zusammen 445 s.
  Die Laufnachweise stehen in §7.
- Der Slice bündelt zwei Gruppen mit 33 Dateien in einem Review; die Befundzahl wächst mit der Zahl der Fälle, nicht der
  Lieferpunkte. Das Review liest jede Gruppe einzeln. Reicht ein Lauf nicht, teilt der Planner nach Gruppen (§4).
  **Ausgang: entfallen.** Erstprüfung und Nachschau umfassen beide Gruppen im selben Schnitt. Die Verifikation
  gleicht die 128 Fälle mit §3 ab.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet; sie wird neu erzeugt, nie von Hand gelöst.
  **Ausgang: entfallen.** Der Matrixlauf auf dem kombinierten Stand `a26c30ac5` erzeugt die in `68554e20c`
  übernommene Fassung.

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

### Ergebnis und Belege

**Fallmenge:** Die [Verifikation](../../../reviews/2026-12-14-slice-429-verifikation.md#dod-und-planabgleich) bestätigt
128 Fälle in 33 Dateien. 110 Fälle tragen 126 Tags. Zwei Fälle belegen ein vollständiges Katalogszenario.
Die Fallliste unten führt die übrigen 126 Fälle einschließlich der 18 Fälle ohne Tag.

| Rolle | Verdikt und Beleg |
|---|---|
| Review | Nacharbeit zu F-1 bis F-4 auf `36d1c5556`; [Erstbericht](../../../reviews/2026-12-14-slice-429-review.md#verdikt), Erstcommit `c60cbd579`. |
| Review-Nachschau | F-1 bis F-4 behoben, weitere Nacharbeit zu N-1 auf `ce6dbe53d`; [Nachschau](../../../reviews/2026-12-14-slice-429-review-nachschau.md#verdikt), Erstcommit `57e3baad1`. |
| Verifier | Konform auf `469be16f6`. Der begrenzte Graph-Tag behebt N-1, die fachliche Gegenprobe bleibt offen; [Verifikationsbericht](../../../reviews/2026-12-14-slice-429-verifikation.md), Erstcommit `e81fdba0c`. |
| Validator | Entfällt bei interner Testzuordnung. |

Die drei Berichte sind in `0e1f9f737` übernommen. Der Implementer-Gate-Beleg auf `469be16f6` steht im
[Verifikationsbericht](../../../reviews/2026-12-14-slice-429-verifikation.md#sensorbelege). Der gemeinsame
Stand `a26c30ac5` enthält den Merge von `main` (`dc37976f9`); der Merge ändert keine Datei unter
`referenzanwendung/` gegenüber dem geprüften Slice-Stand.

| Lauf | Stand und Ergebnis |
|---|---|
| `make spec-abdeckung` | `a26c30ac5`, Exit 0, null Formbefunde. Die erzeugte [Matrix](../../../developer/spec-abdeckung.md) und die Unit-Stempel liegen in `68554e20c`. |
| `make contract-test` | `a26c30ac5`, Exit 0, 558 Fälle PASS. |
| `make stempel-check` | `a26c30ac5`, Exit 0, Selbstprobe und Stempel gültig. Alle Integrations- und Generator-Einheiten haben gültige Stempel. |
| `make e2e-embedded` | `f0b9bdb7b`, Exit 0, 171 Fälle PASS, 279 s. |
| `make keycloak-e2e-embedded` | `f0b9bdb7b`, Exit 0, 12 Keycloak-Fälle und der ganze Weg PASS, 166 s. |
| `make e2e-report` | `f0b9bdb7b`, Bericht Exit 1 (`make` Exit 2), 29 s. Der Sollabgleich folgt unten. |
| `make gates` auf dem gemeinsamen Stand | `f0b9bdb7b` auf `main`, Exit 0 einschließlich Stempelprüfung. |

Die drei Laufnachweise nennen jeweils `f0b9bdb7b`, `sauber: ja` und Exit 0. Der Bericht enthält 182 Befunde
`ohne-szenario` und 41 Befunde `fehlend` für Anforderungen ohne bestandenes Szenario. In den 33 Klassen
dieses Slice entsprechen die 126 Befunde `ohne-szenario` nach Klasse und Fallname genau der Fallliste unten.
Der Bericht meldet keinen Fall als `nicht-ausgefuehrt`, `nicht-bestanden` oder `fehler`. Die Closure und der
Lifecycle-Übergang ändern gegenüber dem geprüften Stand allein die Planungsdokumentation.

Der Diff unter `referenzanwendung/` löst die beiden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 7 aus.
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) führen die Laufpflicht.

### Fachliche Übergabe und Steering Loop

**Steering-Loop-Eintrag — benannte Nachweislücke:** Ein Versionskonflikt mit passender History- und Audit-Zählung
belegt für `E2E-007` erst mit dem Rücklesen des Gewinnerwerts, dass der festgeschriebene Wert erhalten bleibt.
Im Policy-Graph
braucht die Auswertung der Zielbedingung eine wirksame Rolle und einen erreichbaren, typgleichen Zielknoten mit
abweichendem Attribut. So kann der Fall einen Bruch der Zielbedingung unabhängig vom Quellenverbot aufdecken.
Die Aktivierungsfälle belegen Teilabläufe von `E2E-053`. Für den vollständigen Nachweis fehlen die durchgehende
Ablauffolge und die in §2 des Folgeslice genannten Gegenproben. Den Abgleich der offenen Pflicht-Orakel mit der
Katalogfassung und ihren Trägern übernimmt
[slice-455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) §2.

**Fallliste und Katalog:** `ohne-szenario` bezeichnet hier den Fall ohne vollständige Katalogzuordnung. Die Liste
enthält Teilbelege zu bestehenden Szenarien, eigenständige Vertragsproben wie `AVR-SC-01` bis `AVR-SC-03` und
technische Varianten wie die Migration offener Neuberechnungsaufträge. Die Vertragsproben haben ihren Bezug in
`SPEC-482` Nr. 9. Die Entscheidung über die Form von Vertragsfall-Kennungen führt
[slice-450](../open/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md).

**Beobachtungs-Register:** Ein Beleg unter
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-429.md)
hält die Reviewklasse fest. Ein Beleg unter
[`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`](../observations/BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet/evidence/slice-429.md)
hält die Neuerzeugung auf dem gemeinsamen Stand fest. Die Wellen-Closure liest beide Beobachtungen.

### Fallzuordnung

Soweit ein Fall eine einzelne Festlegung belegt, nennt sein KDoc die belegte Klausel. Die Tabelle führt die beiden
vollständigen Szenarien.

| Datei | Fall | vollständiges Szenario |
|---|---|---|
| `CalculationMessagingDurchstichTest.kt` | „lokaler Commit und Calculation-Eingang ergeben dieselben Aufträge und Werte“ | `E2E-002` |
| `MultiRelationPathDurchstichTest.kt` | „REG-E2E-016 sortiert Werte und behält Wege sowie beide historischen Ergebnisse“ | `REG-E2E-016` |

Die Nacharbeit zu den vier Reviewbefunden prüft dieselbe Klasse über sämtliche Tags in §3. Der Calculation-Fall
belegt die wiederholte Zustellung. Die Registry-Listen bleiben mit der funktionalen Anforderung verknüpft. Beim
Anzeigenamen prüft der Fall den Zielwert nach Namensänderung und die Regelversion. Die `causeVersion` des Auftrags
ist bei der Anlage geprüft. Für den Konkurrenzfall fehlt die Rückleseprüfung des Gewinnerwerts. Die Modulprobe
beobachtet die direkten Aufrufe von `RecordStore.eraseTenant`. Die Quellschutzprobe verwendet Objektbefehle einer
verknüpften Identität. Die übrigen Klausel-Tags folgen dem jeweils aufgerufenen Port und den geprüften Ergebnissen.

#### Fälle ohne Szenario

**`TenantPolicyGraphDurchstichTest.kt`**

- „signiertes Modell wertet Rolle und beide Richtungen des gespeicherten Graphen aus“ (`ohne-szenario`). Der Graph
  belegt die Rollenberechtigung beim Objektlesen. Alle Relationsfragen verwenden das passende Ziel `PARENT` mit
  `name = oben`. Der DENY-Prüffall greift über das unabhängige Verbot am Quellobjekt. Eine Relationsfrage mit
  abweichendem Zielattribut und wirksamer Rollenberechtigung fehlt. Für POL-E2E-001 fehlen das Zeitfenster und die
  Mutation, für POL-E2E-004 die
  Tiefen-, Aufwands- und Zyklusfälle, für POL-E2E-006 der Principal ohne Identität und für POL-E2E-011 der zweite
  Mandant.
- „ein Fremdcommit nach Modelllesung wird erst in der nächsten Entscheidung sichtbar“ (`ohne-szenario`). Ein
  Fremdcommit wird erst bei der Folgeentscheidung wirksam. POL-E2E-003 fordert weitere Arten des Entzugs sowie
  Entscheidungen einer zweiten Instanz.
- „nicht lesbare Relation liefert einen Fehler statt fachlicher Abwesenheit“ (`ohne-szenario`). Eine nicht lesbare
  Relation führt zu POLICY_UNAVAILABLE; POL-E2E-009 verlangt zusätzlich die asynchrone Verarbeitung und die
  ausgefallene eigene Port-Umsetzung.
- „blockierte Graphlesung hält Aufruferfrist ein und lässt die Lesetransaktion verwendbar“ (`ohne-szenario`). Die
  blockierte Graphlesung hält die Aufruferfrist ein; POL-E2E-004 beschreibt Auswertungsgrenzen für Tiefe und Aufwand.
- „Sperrkonflikt im Graphen behält das Signal des Transaktionsträgers“ (`ohne-szenario`). Der Lock-Timeout bleibt ein
  Konflikt des Transaktionsträgers. POL-E2E-009 beschreibt eine fachliche Nichtverfügbarkeit mit Wiederaufnahme.

**`TenantPolicyRuleDurchstichTest.kt`**

- „Compiler und echter Aufruf vergleichen Zeitpunkte an der Mikrosekundengrenze“ (`ohne-szenario`). Die Staffelung um
  eine Mikrosekunde prüft call.time. In POL-E2E-001 begrenzt die Zeitbedingung eine Änderung über eine
  Eigentümergruppe.
- „signiertes Modell vergleicht Dezimalwerte aus PostgreSQL nach ihrem Zahlenwert“ (`ohne-szenario`).
  PostgreSQL-Dezimalwerte gleicher und verschiedener Zahlenwerte werden verglichen. REG-E2E-004 verlangt eine Reihe
  verschiedener Rechenoperatoren an berechneten Attributen.

**`TenantModelPostgresTest.kt`**

- „ausgeliefertes Modell und Compiler entscheiden mit dem echten Objektwert“ (`ohne-szenario`). Das signierte Modell
  wird geprüft und liest echte Objektwerte. POL-E2E-001 verlangt Rollen und eine Eigentümergruppe, POL-E2E-005 die
  Simulation eines Entwurfs mit unverändert erlaubtem Aufruf.
- „Schemaport der Modellkomposition verwendet die konfigurierte Kennungsform“ (`ohne-szenario`). Der Schemaport
  akzeptiert die eingestellte Kennungsform. E2E-037 verlangt zusätzlich Typliste, Rechteabweisung und Vergleich vor
  der Initialisierung.
- „Mandant Signatur Paketart und hoechste Aktivierungssequenz bleiben an ihren Geltungsraum gebunden“
  (`ohne-szenario`). POL-E2E-012 und E2E-022 verlangen weitere Signaturvarianten, Modelle der Installation und weitere
  Übergabe- bzw. Wiederherstellungsvarianten.
- „Fehler bei Prueffaellen Identitaet und Audit aendern den Modellstand nicht“ (`ohne-szenario`). Der Fall beobachtet
  auch Identitäts- und Auditfehler. POL-E2E-008 verlangt zusätzlich Modelle ohne Prüffall und ohne Freigabe sowie ein
  Skript.
- „ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“ (`ohne-szenario`). Die
  manipulierte aktive Fassung ergibt FAILED und einen Ladebeleg; POL-E2E-009 verlangt zusätzlich asynchrone
  Verarbeitung und Wiederaufnahme.
- „regulärer Objektport behält den Modelllesestand bis zum Ende des Aufrufs“ (`ohne-szenario`). E2E-008 kombiniert den
  Snapshot-Wechsel mit einem fehlenden gepinnten Regelstand. Der Fall beobachtet den Modelllesestand beim Objektlesen.
- „wartende Liste sieht den Rechteentzug nach der regulären exklusiven Sperre“ (`ohne-szenario`). Der Fall misst einen
  wartenden Aufruf nach dem Commit des Entzugs; POL-E2E-003 verlangt weitere Entzugsvarianten und die zweite Instanz.
- „wartende Liste sieht Rechteentzug auch beim ersten Eintrag des Rechtezählers“ (`ohne-szenario`). Der Fall misst den
  Entzug bei der ersten Zählerzeile; POL-E2E-003 geht über diese Sperrvariante hinaus.
- „kalter Modellkatalog verwendet nach verzögerter Metadatenabfrage nur seine Restfrist“ (`ohne-szenario`). Der kalte
  Katalog hat nach einer langsamen Metadatenabfrage ein Restbudget. POL-E2E-004 misst Grenzen der Graphenauswertung.
- „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“ (`ohne-szenario`). Der gespeicherte fremde
  Nachweis führt zu Ladeaudit und POLICY_UNAVAILABLE. E2E-022 prüft unter anderem die fremde Übergabe und Aktivierung.

**`TenantAllowlistPostgresTest.kt`**

- „Mandanten gesperrt, geloescht und getrennt“ (`ohne-szenario`). TEN-E2E-003 und E2E-020 verlangen andere Ports und
  Aufrufkontexte als die Betreiberübergabe der Freigabeschlüssel.
- „Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln“ (`ohne-szenario`). Gemischte
  Altbelege nach Rotation und deren Betreiberbindung sind in E2E-022 nicht als Ablauf beschrieben.
- „Zwei Replikate schreiben denselben Stand einmal und weitere Staende lueckenlos“ (`ohne-szenario`). E2E-022 verlangt
  gleichzeitige Paketaktivierungen, der Fall prüft konkurrierende Schlüsselübergaben.
- „Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op“ (`ohne-szenario`). Ausfall und
  instanzbezogene Sperre bei der Schlüsselübernahme sind in E2E-022 nicht als Fall beschrieben.
- „ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam“ (`ohne-szenario`). Der
  Fall verwendet eine abgewiesene Auditzeile während der Schlüsselübernahme, keine in E2E-022 genannte
  Signaturvariante.
- „parallele Loeschung nach dem ersten Historienlesen wird beim naechsten Paketladeaufruf sichtbar“ (`ohne-szenario`).
  Die historische Schlüsselzeile wird während einer Leseoperation gelöscht. E2E-008 verlangt den fehlenden gepinnten
  Regelstand bei einer Mutation.

**`MutationRightsPostgresTest.kt`**

- „Modellwechsel zwischen Vorbereitung und Sperre wiederholt den Befehl mit neuer Sperrwahl“ (`ohne-szenario`). Der
  Wechsel wird zwischen Vorbereitung und Sperre injiziert; POL-E2E-046 verlangt zwei fachliche Änderungen, die erst
  gemeinsam einen Vorteil ergeben.
- „Aktivierung eines Regelpakets zwischen Vorbereitung und Sperre wiederholt den Befehl“ (`ohne-szenario`). Der
  Regelstand wechselt während der Vorbereitung. E2E-008 fordert auch den fehlenden gepinnten Stand.
- „wiederholter Standwechsel endet an der Versuchsschranke ohne Fachschreibvorgang“ (`ohne-szenario`). Wiederholte
  Standwechsel enden vor der Mutation. E2E-008 beschreibt einen Snapshot-Wechsel während der Auswertung und zusätzlich
  den fehlenden gepinnten Stand.

**`MutationRightsBackgroundPostgresTest.kt`**

- „Neuberechnung und Prozess wirken nach zwei Schritten zugunsten einer anderen Person“ (`ohne-szenario`). POL-E2E-033
  verlangt einen Prozess über EMIT_EVENT und WAIT_FOR_EVENT, der Fall weist nach Rückschreiben eine Rolle über den
  Prozess zu.
- „Rückschreiben und Prozessbefehl zugunsten der auslösenden Person werden nach zwei Schritten abgewiesen“
  (`ohne-szenario`). POL-E2E-033 verlangt zusätzlich einen Command der begünstigten Person und den Policy-Ausfall.
  POL-E2E-044 verlangt die Bestätigung und ihre Gegenfälle.

**`ProzessRechtePostgresTest.kt`**

- „die Verarbeitung weist einer fremden Identitaet die Rolle zu, der eigenen nicht“ (`ohne-szenario`). Eigene
  Rollenzuweisung und Gegenprobe mit fremder Person sind Teil von POL-E2E-038; dort fehlen hier Zugriffsanfrage,
  Entscheidung und Abgleichsmerkmal.
- „die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt“ (`ohne-szenario`).
  POL-E2E-032 verlangt weitere Wege des Entzugs und Rollenänderungen; dieser Fall beobachtet END_ASSIGNMENT im
  Prozess.
- „eine Erlaubnis mit dem Berechtigungsnamen der Rolle ist kein Verbot, die eigene Zuweisung endet“ (`ohne-szenario`).
  Der Gegenfall zum eigenen Verbot ist in POL-E2E-032 nicht als Prozessablauf beschrieben.
- „derselbe Schritt mit derselben commandId hat keine zweite Wirkung“ (`ohne-szenario`). Der Fall wiederholt einen
  Prozessschritt über dieselbe Kennung. E2E-034 verlangt weitere Wiederholungs- und Konfliktvarianten.
- „ein scheiternder Mitschreiber rollt Zuweisung, Relation, Revision, Ereignis und Audit zurueck“ (`ohne-szenario`).
  E2E-032 verlangt Fehler nach jedem Schreiben, beim Commit und weitere konkurrierende Mutationen.

**`AccessReadDurchstichTest.kt`**

- „Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“ (`ohne-szenario`). POL-E2E-003
  beobachtet fachliche Policy-Entscheidungen nach weiteren Entzugsarten. Hier werden die Zuweisungsquellen an ihrer
  Zeitgrenze gelesen.
- „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ (`ohne-szenario, ohne Tag`). Die Access-Lesesicht für
  vorgemerkte Zugriffe und die fehlende Governance-Anbindung sind kein Szenario von POL-E2E-020 oder TEN-E2E-008.
- „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ (`ohne-szenario, ohne Tag`).
  Der Quellenadapter dedupliziert Owner-Paare und berücksichtigt ruhende Zuordnung. GOV-E2E-014 verlangt Ruhen,
  Wiederkehr und Bestätigung in einem fachlichen Ablauf.

**`AccessSourcesContractDurchstichTest.kt`**

- „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“ (`ohne-szenario, ohne Tag`). ISO-01 im Funktionsnamen
  gehört zum Vertragskatalog der Verantwortungsquelle. Die gleichnamigen Tabellenzeilen der Spezifikation betreffen
  RecordStore-/Mandantenisolation beziehungsweise Schlüsselbestände.

**`OperatorBindingPostgresTest.kt`**

- „eine unaufgeloeste Entfernen-ID ohne Teilnehmer sperrt den bisherigen Zugang bis zum Erfolg“ (`ohne-szenario`). Die
  offene Entfernen-Kennung ohne Teilnehmer ist kein Kataloglauf zu Quellen oder Provisionierungszielen.
- „ein freier Wert wartet auf Commit und nach Rollback uebernimmt der zweite Mandant“ (`ohne-szenario`). SEC-45
  behandelt mehrere unerlaubte Zugänge über die fachliche Schnittstelle; die geprüfte Claim-Reservierung bis Commit
  oder Rollback ist davon ein eigener Konkurrenzfall.
- „ein fehlender Mandant hinterlaesst auch nach Restore keinen reaktivierbaren Stand“ (`ohne-szenario`). Die
  Bindungsübergabe und Restore-Nachprüfung für einen nie angelegten Mandanten gehören nicht zu TEN-E2E-006, das einen
  abgeschlossenen Löschlauf wiederholt.
- „Claims werden erst nach dem letzten Verweis frei und Restore entwertet Vollstaende“ (`ohne-szenario`). Geprüft
  werden verbleibende Referenzen vor der Freigabe und das Entwerten der Belegung nach Restore. TEN-E2E-006 prüft einen
  wiederhergestellten gelöschten Mandanten.
- „Claim-Schluessel halten die drei kanonischen Vorräume auseinander“ (`ohne-szenario`). Die drei Wertarten der
  Belegung werden im Persistenzschlüssel verglichen. Die Katalogzeile SEC-45 fordert Abweisung fachlicher Aufrufe.
- „eine spaetere lokale Stoerung kann nicht hinter einem fruehen Commit verschwinden“ (`ohne-szenario`). Der zweite
  Übergabeversuch führt nach einem früheren Commit zur lokalen Sperre; keine passende Katalogvariante zur
  Betreiberübergabe.

**`AuditVerifierDurchstichTest.kt`**

- „die produktive Prüfung erfüllt die drei Fahrszenarien gegen PostgreSQL“ (`ohne-szenario`). AVR-SC-01, AVR-SC-02 und
  AVR-SC-03 stehen in einer Aufzählung mit Vertragsfällen. Die Katalogzeile E2E-028 verlangt einen ganzen
  Initialisierungsablauf.
- „Operator-JVM meldet 0 1 und 2 über PostgreSQL und reale konfigurierbare Prüf-Schlüssel“ (`ohne-szenario`). Die drei
  CLI-Ausgänge werden mit PostgreSQL geprüft. E2E-022 fordert für den Auditanteil ein manipuliertes Ereignis des
  Installationsaudits nach der Paketfreigabe.
- „Operator-JVM meldet allein die Prüfpunktverspätung mit Fenster und Exit 0“ (`ohne-szenario`). SEC-97 fordert
  zusätzlich Signaturausfall, Wiederholungen mit einem parallelen Append und eine Kettenkürzung.

**`AustrittUeberAlleModuleTest.kt`**

- „eraseTenant auf jedem Speicher der Komposition leert die Modultabellen von A und lässt B stehen“ (`ohne-szenario`).
  TEN-E2E-004 verlangt einen Aufruf der Mandantenverwaltung mit Frist und kleinen Gruppen über mehrere Arten von
  Beständen. Der Fall ruft die einzelnen Speicher direkt auf.
  Ob der Löschlauf sämtliche Speicher aufruft, bleibt offen.

**`PrincipalIdentityDurchstichTest.kt`**

- „registrierte Identität verlangt Schlüssel und Archiv vor jeder Anfrage“ (`ohne-szenario`). E2E-028 verlangt auch
  Aufrufe aller Driving Ports während der Initialisierung sowie ausgelöste Arbeit und Meldungen.
- „vorhandener Archivvermerk wird vor der Freigabe des registrierten Profils gelesen“ (`ohne-szenario`). Geprüft wird
  die fehlende Restore-Bindung bei vorhandenem Archivvermerk. E2E-025 verlangt einen tatsächlichen Restore mit
  Wiederanwendung.
- „bereits gebundene Ablage muss beim Start erreichbar sein“ (`ohne-szenario`). RCV-E2E-004 verlangt auch den
  laufenden Betrieb sowie Nachschreiben nach Rückkehr.
- „vorhandene archivierte Löschung hält den Start bis zur Wiederanwendung geschlossen“ (`ohne-szenario`). E2E-025
  verlangt den Restore der Datenhaltung und prüft das danach wieder gelöschte Objekt und eine gesetzte Sperre.
- „fachliche Personenanlage schreibt Objekt und Lifecycle einmalig“ (`ohne-szenario, ohne Tag`). Einmalige
  Personenanlage und Lifecycle-Replay am Fachport. E2E-034 umfasst zusätzliche Lösch-, Konflikt- und
  Wiederholungsvarianten.
- „direkte Organisationsanlage wird ohne Fachänderung erfasst“ (`ohne-szenario, ohne Tag`). Eine direkte Anlage am
  Objektport wird am geschützten Organisationstyp abgewiesen. E2E-060 behandelt mehrere Arten verbotener
  Typdeklarationen beim Registrieren.
- „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“ (`ohne-szenario, ohne Tag`).
  Berechtigung und Wiederholung der Wurzelanlage; IDN-E2E-002 verlangt unter anderem Zyklen, Mandantengrenze und
  Löschen.
- „gewöhnliche Relation wartet auf Revision und legt den Ruheeintrag im Commit ab“ (`ohne-szenario, ohne Tag`). Eine
  gewöhnliche Relation und der Ruheeintrag werden nach einer Revisionssperre festgeschrieben. GOV-E2E-014 fordert
  einen fachlichen Ablauf mit Austritt, Wiederkehr und Bestätigung.
- „geführtes Attribut bleibt unverändert und die freie Änderung hält die Person des Principals fest“ (`ohne-szenario,
  ohne Tag`). Quellschutz und protokollierte Urheberschaft laufen in einem Objektbefehl. QUE-E2E-001 beginnt mit einer
  angewandten Quelle und einer neuen Lieferdatei.
- „Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten“ (`ohne-szenario`). Geprüft werden
  lesende Principal-Auflösung und protokollierter fehlender Kontext. Das Szenario E2E-010 fordert zusätzliche
  fachliche Objekte, Relationen und einen Auftrag.
- „Lesesicht bindet Typregistratur und listet die registrierte Relation“ (`ohne-szenario, ohne Tag`). Der Fall liest
  einen registrierten Relationstyp; E2E-031 umfasst dessen Anlage und Mutation sowie die Versions-, Audit- und
  Schemafälle.
- „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ (`ohne-szenario`). Die
  Ursachen für abgewiesene Auflösung sind Varianten der PostgreSQL-Zuordnung. Kein Katalogablauf vergleicht die drei
  Ausgänge.
- „Personenprojektion enthält Dienstidentität und wartet auf eine konkurrierende Zuordnung“ (`ohne-szenario`). Die
  Projektion und eine konkurrierende Zuordnung werden geprüft. Die Katalogfälle zum Selbstausschluss prüfen fachliche
  Handlungen nach der Zuordnung.

**`SourcePseudonymEqualityDurchstichTest.kt`**

- „geführte gleiche Werte behalten Form, Version und Tresorverweis“ (`ohne-szenario`). PSEUDO-E2E-001 vergleicht
  mehrere Anlagen und Leseergebnisse. Der Fall prüft geführte Werte über Objektbefehle und beobachtet Version,
  Tresor und Audit. Ein Quelllauf mit zurückgehaltenem Wert fehlt.

**`DurchstichTest.kt`**

- „Legacy-Löschung prüft Berechtigung und Pflichtteilnehmer ohne versuchte Relationstabellenabfrage“ (`ohne-szenario,
  ohne Tag`). Der Fall beobachtet Berechtigung und fehlende Pflichtteilnehmer bei der Legacy-Löschung. E2E-011 und
  E2E-012 verlangen eine Löschung bzw. einen konkreten Relationsbestand.
- „gebundener Schemaport verwendet die konfigurierte Kennungsform“ (`ohne-szenario`). E2E-046 verlangt mehrere
  Konfigurationen und Kennungsformen an Commands sowie die Unterscheidung der Fehler.
- „Objektlesen mit inaktiver Identitaet wird im Log und ohne Audit abgewiesen“ (`ohne-szenario`). POL-E2E-007 verlangt
  alle inaktiven Lebenszyklusvarianten mit Rollen und Beziehungen.
- „Principal wiederholt Anlage und Änderung nach Inhaltsvergleich und erneuter Erlaubnis“ (`ohne-szenario`). E2E-034
  verlangt unter anderem gleichzeitig wiederholte Befehle, Lösch-Replay und einen abweichenden pseudonymisierten Wert.
- „gebundene Command-Aufbewahrung gilt einschließlich ihrer Zeitgrenze“ (`ohne-szenario`). Die Command-Aufbewahrung
  wird exakt an der Frist geprüft. E2E-027 prüft die Frist der Messaging-Zustellung.
- „abgewiesener Erstaufruf verbraucht seine Command-ID nicht“ (`ohne-szenario`). E2E-034 verlangt zusätzlich weitere
  Replay-, Konflikt- und Löschvarianten.
- „Identitaet anlegen und aendern bis zur Datenbank“ (`ohne-szenario`). E2E-001 verlangt die ausdrückliche Prüfung der
  abgeleiteten und gespeicherten Schema-Version; der Fall beobachtet Fachzustand, Historie, Outbox, Audit und
  Lifecycle.
- „ein Fehler nach dem Schreiben hinterlaesst nichts, eine Abweisung ebenso“ (`ohne-szenario`). E2E-032 verlangt eine
  Fehlerinjektion an jedem Schreiben und beim Commit sowie mehrere Arten konkurrierender Mutationen.
- „ein zweiter Mandant kann die Identitaet weder lesen noch aendern“ (`ohne-szenario`). E2E-010 setzt zwei Mandanten
  mit gleichen Eindeutigkeitswerten voraus und umfasst auch Löschung, Gleichheitsauswahl, Fremdrelation und weiteren
  Bestand.
- „eine unbekannte Attributkennung weist die Anlage ab und erfasst die Abweisung“ (`ohne-szenario`). E2E-031 verlangt
  neben der unbekannten Attributkennung einen vollständigen Ablauf für Objekte und Relationen.
- „gesperrter und unbekannter Mandant werden vor jedem Schreiben abgewiesen“ (`ohne-szenario`). E2E-020 verlangt
  zusätzlich fehlenden und widersprüchlichen Kontext sowie den Verwaltungskontext am Datenport.
- „zwei gleichzeitige Aenderungen derselben Version - eine gelingt, die andere ist OBJECT_VERSION_CONFLICT“
  (`ohne-szenario`). Der Fall prüft den Erfolg eines Aufrufs, den strukturierten Konflikt des anderen und die Zahl
  der Einträge in Historie und Audit. Das Rücklesen des Gewinnerwerts aus der aktuellen Objektzeile fehlt für
  E2E-007 und das Boundary-Kriterium aus
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).

**`NeuberechnungTest.kt`**

- „Paket aktivieren, dann rechnen Anlage und Aenderung eines gelesenen Attributs den Anzeigenamen neu“
  (`ohne-szenario`). E2E-002 verlangt zusätzlich einen Mehrfachpfad mit Löschung, Neuanlage und doppelt zugestelltem
  Ereignis in beiden Kompositionen. Die Ursachenversion ist für den Anlageauftrag erfasst. Für den Happy Path
  fehlt ihr Nachweis am Auftrag aus der Änderung des Familiennamens.
- „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette“
  (`ohne-szenario`). E2E-018 verlangt direkte und transitive Zyklen mit einem bereits aktiven bisher gültigen Stand.
- „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“
  (`ohne-szenario`). E2E-022 verlangt zusätzliche Signatur- und Scope-Varianten und die Aktivierungsreihenfolge.
- „zwei Replikate auf einer Datenbank - jede Identitaet genau einmal zurueckgeschrieben“ (`ohne-szenario`). Geprüft
  werden konkurrierende Replikate ohne doppelte Ereigniszustellung. Für E2E-005 fehlt der Prozessabbruch nach Commit.
- „PostgreSQL laesst geteilte Worker parallel laufen und die wartende Aktivierung hat Vorrang“ (`ohne-szenario`).
  E2E-053 verlangt Aktivierungsaufträge je Typ und weitere Läufe; der Fall misst Sperrreihenfolge beim laufenden
  Worker.
- „nach Ablauf der Lease rechnet das zweite Replikat, das erste verwirft sein Ergebnis“ (`ohne-szenario`). Geprüft
  wird erneute Übernahme mit verdrängtem Ergebnis des Alt-Workers, nicht ein Prozessabbruch im Sinne von E2E-005.
- „wer die Lease verloren hat, schreibt nicht zurueck, auch bevor der neue Halter verarbeitet“ (`ohne-szenario`). Der
  alte Halter versucht vor dem neuen Halter zu schreiben; E2E-053 vergleicht dagegen zwei zulässige Aufträge
  verschiedener Aktivierungsstände.
- „nach der Sperre des Mandanten schreibt ein uebernommener Auftrag nicht zurueck“ (`ohne-szenario`). TEN-E2E-005
  verlangt zusätzlich Provisionierung und fällige Identitätslöschung während und nach der Sperre.
- „zwei gleichzeitige erste Uebergaben in einem neuen Mandanten gelingen beide“ (`ohne-szenario`). E2E-022 verlangt
  konkurrierende Aktivierungen; hier werden zwei Paketübergaben im leeren Mandanten nummeriert.
- „der Auftrag entsteht im Commit der Mutation - scheitert sie, bleibt auch kein Auftrag“ (`ohne-szenario`). E2E-032
  erfordert Ausfälle an jedem Schreibschritt und beim Commit; der Fall injiziert den Fehler beim Mitschreiber der
  Anlage.
- „Auftraege und Pakete bleiben im Mandanten“ (`ohne-szenario`). E2E-021 verlangt zusätzlich gleichen Aufbau mit
  Pseudonymen, Prozessen, Outbox und Audit in beiden Mandanten.

**`CalculationMessagingDurchstichTest.kt`**

- „gemeinsame Pfadlöschung konvergiert bei unterschiedlichen Aufgabenmengen“ (`ohne-szenario`). E2E-002 beschreibt das
  aufeinanderfolgende Löschen und Wiederanlegen einer Kante. Dieser Fall löscht verschiedene Pfadkanten gemeinsam und
  vergleicht die Auftragsmengen.
- „verspätete Zustellung nach Quellenlöschung überlässt die Wirkung ihren Pfadlöschungen“ (`ohne-szenario`).
  Abweichend von E2E-002 wird die Quelle selbst gelöscht und werden ihre älteren Ereignisse verspätet geliefert.
- „verspätete Blatt-Anlage findet die inzwischen angebundene Wurzel“ (`ohne-szenario`). Die verspätete Anlage und die
  inzwischen verbundene Wurzel sind ein anderer Ablauf als in E2E-002 mit geändertem Attribut und Kantenwechsel.

**`RecalculationCatchupDurchstichTest.kt`**

- „Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen“ (`ohne-szenario`). Das Szenario
  E2E-002 beschreibt Verarbeitung von Ereignissen und deren Replay, keine Nachholung nach Ablauf oder Entfernung der
  Outbox-Zeile.
- „gesperrter Mandant ruht und ein fälliger Rest wird angezeigt“ (`ohne-szenario`). TEN-E2E-005 beobachtet mehrere
  Arbeiten der Mandanten und die Zeitsteuerung. Hier wird der Nachhollauf an seiner Gruppengröße geprüft.
- „PostgreSQL sperrt Quellen nach Typ auch bei umgekehrter Kennungsreihenfolge“ (`ohne-szenario`). Die konkrete
  PostgreSQL-Sperrfolge bei zwei Quelltypen ist kein Ablauf in E2E-002.
- „zwei Nachholläufe zählen einen offenen Anlass ohne Quellenzeile einmal“ (`ohne-szenario`). Zwei Nachholler
  konkurrieren um einen Eintrag ohne Quellobjekt. E2E-002 beobachtet doppelte Ereigniszustellung.

**`RecalculationPriorityPostgresTest.kt`**

- „neuer Gleichwert sperrt nur den betroffenen alten Schreibvorgang nach pausierter Vorbereitung“ (`ohne-szenario`).
  Teilbeleg für die Konkurrenzprobe aus E2E-053; Regelentfall und fehlender gepinnter Stand sind in den E2E-Fällen
  nicht enthalten.
- „alter Auftrag schreibt weitergefuehrtes Attribut solange der Nachfolger aussteht“ (`ohne-szenario`). Teilbeleg zum
  erlaubten älteren Rückschreiben aus E2E-053. Die Probe erfasst außerdem monotonen Stand und die Löschung über die
  Objektversion.

**`RecalculationStandUpgradePostgresTest.kt`**

- „d migrate erhaelt alte Auftraege mit und ohne Paketquittung“ (`ohne-szenario, ohne Tag`). Historische offene
  Aufträge mit und ohne Paketquittung werden über erzeugtes DDL migriert. E2E-053 behandelt fachliche Aktivierung und
  Rückschreiben; dieses Upgrade hat keine Katalogzeile.

**`ModelRecalculationPostgresTest.kt`**

- „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ (`ohne-szenario`).
  POL-E2E-009 verlangt zusätzlich Prozessschritt, Auftrag und erneute Verarbeitung nach Wiederkehr.
- „geteilte Kontrolle und Modellwechsel zur ersten relevanten Bestimmung haben verschiedene Zaehlerwirkung“
  (`ohne-szenario`). Statuswechsel bei der ersten Bestimmung und die geteilte Kontrolle sind Teilvarianten zur
  Nebenläufigkeit. POL-E2E-046 verlangt zwei fachliche Änderungen, die erst gemeinsam einen Vorteil ergeben.
- „Anlage Replay und offener Wert tragen denselben originaren Auftrag im Outbox-Commit“ (`ohne-szenario`). Ursache und
  Replay beim Anlegen werden beobachtet. E2E-034 fordert zusätzlich Löschung, versuchte Inhaltsänderung und weitere
  Gegenfälle.
- „fehlende Anlage und unabgearbeiteter Urheber einer gelesenen Eingabe sperren Erstbestimmung“
  (`ohne-szenario, ohne Tag`). Der Fall unterscheidet Rückstellung bei fehlenden Belegen von erfolgreichem Abschluss
  bei irrelevanter Eingabe. Die Vereinigung von Urhebern verschiedener Änderungen bleibt offen. POL-E2E-037
  verlangt zwei verschiedene Handelnde und einen erst gemeinsamen Vorteil.
- „verlorene Lease und abgewiesenes Audit lassen Ursachen und rechtenrelevanten Wert stehen“ (`ohne-szenario`). Die
  Sperre der Ursachen bei zwei Ausfallarten ist kein Katalogablauf; E2E-053 misst primär die Aktivierungsaufträge.
- „Abschluss entfernt allein das erledigte Token und erhaelt den zweiten Bezug“ (`ohne-szenario`). Die zwei offenen
  Bezüge derselben Ursache sind kein Ablauf der Katalogzeile E2E-002.
- „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ (`ohne-szenario`). Unterscheidung
  zwischen fehlendem Modell, beschädigtem Paket und abgewiesenem Ladeaudit; POL-E2E-009 verlangt zusätzliche
  Verarbeitungsarten und die Wiederkehr der Policy.
- „letzte Lease macht Quarantaene und regulaeres Ladeaudit in PostgreSQL gemeinsam sichtbar“ (`ohne-szenario`).
  E2E-038 verlangt list und resume über den Driving Port samt Berechtigungsgrenze. Hier wird der gemeinsame Commit von
  Ladeaudit und Quarantäne geprüft.

**`RuleActivationPostgresTest.kt`**

- „abgeloester Stand und sein Nachfolger materialisieren getrennt nach Neustart“ (`ohne-szenario`). Teilbeleg für Lauf
  1 von E2E-053. Die Katalogzeile umfasst außerdem Prozessabbruch und Gegenproben beim Rückschreiben.
- „Audit und Abbruch vor dem Commit lassen Aktivierung und Gruppe vollstaendig zurueckrollen“ (`ohne-szenario`).
  Teilbeleg für die Fehlerinjektionen von Lauf 2 in E2E-053. Der tatsächliche Prozessabbruch in
  RuleActivationProcessTest läuft nach der Aktivierung zweier Stände, ohne diese beiden Fehlerinjektionen.
- „zwei Worker lesen denselben Cursor und schreiben jede Seitengruppe einmal“ (`ohne-szenario`). Gleichzeitiges Lesen
  desselben Cursors ist ein anderer Ablauf als das Anhalten und Freigeben in E2E-053.
- „die Referenzkompositionen binden den Aktivierungsport an ihre Initialisierung“ (`ohne-szenario`). E2E-028
  beobachtet alle Driving Ports und mehrere Lebenszyklusphasen.
- „teilt den Rechtezaehler vor Mandant und Aktivierungsauftrag“ (`ohne-szenario`). Die Sperrfolge ist kein Gegenfall
  der Katalogzeile E2E-053.
- „veraenderte historische Quittung stoppt die Gruppe ohne Cursorfortschritt“ (`ohne-szenario`). E2E-053 nennt den
  fehlenden gepinnten Stand beim Rückschreiben; der Fall beobachtet eine beschädigte Quittung beim Anlegen der
  Aufträge.
- „Ladeaudit der Aktivierungsgruppe rollt bei Speicherausfall zurueck und behaelt seine Korrelation“
  (`ohne-szenario`). E2E-053 fordert den Auditfehler der Aktivierung. Der Fall injiziert ihn nachträglich beim Laden
  des bereits aktiven Stands.

**`RuleActivationProcessTest.kt`**

- „neue JVM nimmt aktivierte Stände nach einem Prozessabbruch vollständig auf“ (`ohne-szenario`). Teilbeleg zur
  Wiederaufnahme in Lauf 2 von E2E-053; der Fall aktiviert zwei Stände und enthält die vorangehenden Fehlerpfade der
  Aktivierung nicht.

**`MultiRelationPathDurchstichTest.kt`**

- „ein unbestimmtes Attribut stoppt DECIDE vor dem Prozesszweig mit Folgebefehl“ (`ohne-szenario`). REG-E2E-005
  verwendet fehlende Werte und coalesce; hier bricht ein Prozess vor dem Folgebefehl wegen eines unbestimmten Werts
  ab.

**`ObjectDeletionCleanupDurchstichTest.kt`**

- „Löschen gibt historische Referenzen und wartende Werte atomar frei“ (`ohne-szenario`). Der Fall ist der Kernanteil
  von E2E-011. Die Ausgaben des Audit-Ereignisses und die vollständige Form des Löschprotokolls werden nicht gegen die
  Zeile geprüft.

**`ObjectDeletionCauseLockDurchstichTest.kt`**

- „Löschen und Auftragsabschluss warten in derselben Urheberreihenfolge“ (`ohne-szenario, ohne Tag`). Geprüft wird die
  gemeinsame Sperrordnung über verschiedene Objekte. Die Löschung kann die beobachteten Urheberzeilen selbst
  entfernen. E2E-011 enthält keine Konkurrenz mit einem Auftragsabschluss.

**`ObjectMutationLockDurchstichTest.kt`**

- „wartender abgelaufener Wertbefehl hält den Schlüssel ohne die Befehlszeile zu blockieren“ (`ohne-szenario`).
  E2E-034 behandelt Wiederholungen des Löschens und andere Inhalte, nicht den wartenden ausgelaufenen Befehl mit
  gleichzeitigem Löschen.
- „Digestentzug erfasst einen erst während der Löschplanung festgeschriebenen Wertbefehl“ (`ohne-szenario`). E2E-011
  betrachtet den Löschumfang eines bereits vorhandenen Objekts, nicht den während der Löschplanung festgeschriebenen
  Befehl.
- „gegenläufige Relationen warten am gleichen ersten Ende und beide Transaktionen wirken“ (`ohne-szenario`). E2E-032
  fordert gleichzeitige Relationserzeugung mit gemeinsamer Überschreitung der Kardinalität. Hier gelingen beide
  Schreibvorgänge nach Sperrung desselben ersten Endes.

**`ObjectVersionProvenancePostgresTest.kt`**

- „Objektport bindet die genaue Ereignisherkunft und behält sie nach Outbox-Bereinigung“ (`ohne-szenario`). E2E-001
  und E2E-031 prüfen Anlage bzw. Versionsänderung, aber keinen erhaltenen Herkunftsbeleg nach Outbox-Bereinigung.
- „gebundenes Registry-Upgrade erhält die alte Zeile und der Objektport schreibt mit Beleg“ (`ohne-szenario`). Das
  Registry-Upgrade mit Kataloggegenprobe und nachfolgender Version hat keine Katalogzeile.
- „gebundenes Legacy-Upgrade ergänzt die Historie mit zugehöriger alter Zeile“ (`ohne-szenario`). Die Übernahme
  vorhandener Legacy-Versionen und der zugehörigen Tabellen über den Upgradeweg hat keine Katalogzeile.

**`ProvenanceUpgradeCatalogTest.kt`**

- „Typ audit_history behält die Objekttabelle und ergänzt beide echten Historien“ (`ohne-szenario, ohne Tag`). Die
  Installationsmenge der Objekthistorien wird selbst bei einem Typ mit Namensende history richtig ausgewählt. Der
  Katalog führt den Upgradefall nicht.
- „Teilplan für eine Historie wird gegen beide vollständigen Kataloge vor DDL abgewiesen“ (`ohne-szenario, ohne Tag`).
  Ein Teilplan scheitert vor dem DDL gegen beide vollständigen Kataloge; der Katalog führt keine solche
  Upgradegegenprobe.

**`RegistryObjectPortDurchstichTest.kt`**

- „ein unveraendertes Update haelt Thread und laufende Transaktion am Writer fest“ (`ohne-szenario, ohne Tag`).
  Bindung des Writers an den Thread und die noch laufende Transaktion am No-op. E2E-032 verlangt fachliche
  Transaktionsfehler und Rollback.
- „Spalteneindeutigkeit am Driving Port lehnt Anlage und Aenderung mit Attributpfad ab“ (`ohne-szenario`). ISO-04
  verlangt denselben Wert in zwei Mandanten vor der Abweisung einer weiteren Anlage. Der Fall arbeitet in einem
  Mandanten und prüft auch Änderung und Attributpfad.

**`RegistryLegacyDurchstichTest.kt`**

- „Bestandsdaten behalten Versionen und Relation und der Registry Objektport schreibt weiter“ (`ohne-szenario, ohne
  Tag`). Das Fixture übernimmt Bestandswerte und eine Relation manuell zwischen zwei Aufbauten. E2E-031 verlangt
  fachliche Mutationen, keinen Upgrade- oder Migrationstest.

**`RegistryTextUpgradeDurchstichTest.kt`**

- „gebundener Übergang bewahrt Registry-Altwerte und prüft beide Kataloge“ (`ohne-szenario, ohne Tag`). Geprüft werden
  Textgleichheit, dokumentierte Altwerte und DDL mit Gegenproben am Ausgangs- und Zielkatalog. Der Katalog führt
  keinen solchen Versionswechsel.

**`PostgresSchemaDurchstichTest.kt`**

- „Produktdatenbank enthält die IAM-Modultabellen und das Command-Schema“ (`ohne-szenario`). START-E2E-001 fordert
  einen Start mit mehreren Adaptern; dieser Fall prüft die Tabellen und eindeutigen Indizes des vorbereiteten Schemas.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen des Quellsatzes `durchstich`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
