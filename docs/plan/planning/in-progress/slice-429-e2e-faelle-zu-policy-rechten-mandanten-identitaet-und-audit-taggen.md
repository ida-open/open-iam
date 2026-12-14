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

**Berührte Spec-Stellen:** —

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

- Die übrigen E2E-Dateien des Quellsatzes `src/durchstich` und der Quellsatz `src/test` gehören zu
  [slice-431](../open/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).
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

- [ ] Tags: Für alle 128 Fälle aus §3 ist die Zuordnung geprüft. Trägt ein Katalog-Szenario den Fall, nennt `@spec`
      die Anforderung (`LH-FA-<NN>` mit Kriterium) und die Katalog-Kennung des Szenarios
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)). Jeder Fall ohne Szenario steht mit Datei und
      Fallname in §7.
- [ ] Matrix und Bericht: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form, die Matrix liegt mit Commit vor;
      `make e2e-report` meldet den Befund `ohne-szenario` allein für die Fälle, die §7 als ohne Szenario nennt, und
      keinen Befund `nicht-ausgefuehrt` für einen Fall dieses Slice.
- [ ] Läufe: `make gates` grün; die Stempel sind committet; jedes bestehende E2E-Target nach `SPEC-542` Anm. 10 Nr. 1
      ist auf dem Stand grün, der nach `main` geht
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); Exit und Commit in §7);
      `make stempel-check` nennt keine Einheit ohne gültigen Stempel.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

**Dateien des Gegenstands.** Gemessen auf `main` (`33e02aa77`, 2026-12-14) mit
`git ls-files -- 'referenzanwendung/src/durchstich/*.kt' 'referenzanwendung/src/durchstich/*.java'`.
Fälle zählt je Datei `grep -cE '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'`.
Kennungen und Fundorte stammen aus Treffern für `LH-`, `SPEC-`, `-E2E-` und `-SC-` im Dateiinhalt.
Der Quellsatz enthält 61 Kotlin-Dateien, davon 44 mit 184 Fällen. Die Tabelle erfasst 33 Testdateien mit 128 Fällen
und 15 Hilfsdateien. Die übrigen 11 Testdateien mit 56 Fällen und zwei Hilfsdateien stehen in §3 von
[slice-431](../open/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).

| Gruppe | Testdateien (Fälle) | Dateien mit `@spec` (getaggte Fälle) | Dateien mit Kennung im Kommentar ohne `@spec` (Fälle) | Dateien mit Kennung im Code ohne `@spec` (Fälle) | Dateien ohne Kennung (Fälle) |
|---|---|---|---|---|---|
| 1 | 14 (61) | 0 (0) | 5 (19) | 1 (3) | 8 (39) |
| 2 | 19 (67) | 1 (1) | 4 (27) | 0 (0) | 14 (38) |

Der Lauf misst am Start neu (Schritt 12 von `implement-slice.md`). Bei Abweichung zieht er §1, die DoD und die
Dateitabelle im selben Commit nach.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Bestand | erwartete Festlegungen |
|---|---|---|---|---|
| `TenantPolicyGraphDurchstichTest.kt` | 5 | 0 | `POL-E2E-001`, `POL-E2E-004`, `POL-E2E-006`, `POL-E2E-011` (im KDoc mit Kurzformen) | Vier Katalog-Zeilen, Zuordnung je Fall am Start |
| `TenantPolicyRuleDurchstichTest.kt` | 2 | 0 | — | Szenario und Anforderung am Start zu messen |
| `TenantModelPostgresTest.kt` | 10 | 0 | — | Szenario und Anforderung am Start zu messen |
| `TenantAllowlistPostgresTest.kt` | 6 | 0 | SPEC-336 | Szenario und Anforderung am Start zu messen |
| `MutationRightsPostgresTest.kt` | 3 | 0 | — | Szenario und Anforderung am Start zu messen |
| `MutationRightsBackgroundPostgresTest.kt` | 2 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | Szenario und Anforderung am Start zu messen |
| `ProzessRechtePostgresTest.kt` | 5 | 0 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | Szenario und Anforderung am Start zu messen |
| `AccessReadDurchstichTest.kt` | 3 | 0 | — | Szenario und Anforderung am Start zu messen |
| `AccessSourcesContractDurchstichTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `OperatorBindingPostgresTest.kt` | 6 | 0 | — | Szenario und Anforderung am Start zu messen |
| `AuditVerifierDurchstichTest.kt` | 3 | 0 | `AVR-SC-01`, `AVR-SC-02`, `AVR-SC-03` (Literale im ersten Fall) | `SPEC-482` Nr. 9 führt sie als Prüffälle einer Aufzählung. Zuordnung zu einem Tabellen-Szenario je Fall prüfen |
| `AustrittUeberAlleModuleTest.kt` | 1 | 0 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-301 SPEC-446 | Szenario und Anforderung am Start zu messen |
| `PrincipalIdentityDurchstichTest.kt` | 13 | 0 | — | Szenario und Anforderung am Start zu messen |
| `SourcePseudonymEqualityDurchstichTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `AuditVerifierPostgresFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `MutationRightsFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `MutationRightsModel.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ProzessRechteFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `TenantPolicyGraphFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `TenantPolicyGraphModel.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ArchivePostgresFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `Mandanten.kt` | 0 | — | SPEC-453 | kein Fall, kein Tag-Ziel |
| `DurchstichTest.kt` | 12 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-249 | Szenario und Anforderung am Start zu messen |
| `NeuberechnungTest.kt` | 11 | 0 | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) SPEC-249 | Szenario und Anforderung am Start zu messen |
| `CalculationMessagingDurchstichTest.kt` | 4 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RecalculationCatchupDurchstichTest.kt` | 4 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RecalculationPriorityPostgresTest.kt` | 2 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RecalculationStandUpgradePostgresTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `ModelRecalculationPostgresTest.kt` | 8 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RuleActivationPostgresTest.kt` | 7 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RuleActivationProcessTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `MultiRelationPathDurchstichTest.kt` | 2 | 3 | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) `REG-E2E-016` `SPEC-460` | Die drei Tags stehen am ersten Fall. Zuordnung je Fall am Start prüfen |
| `ObjectDeletionCleanupDurchstichTest.kt` | 1 | 0 | SPEC-256 | Szenario und Anforderung am Start zu messen |
| `ObjectDeletionCauseLockDurchstichTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `ObjectMutationLockDurchstichTest.kt` | 3 | 0 | SPEC-386 | Szenario und Anforderung am Start zu messen |
| `ObjectVersionProvenancePostgresTest.kt` | 3 | 0 | — | Szenario und Anforderung am Start zu messen |
| `ProvenanceUpgradeCatalogTest.kt` | 2 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RegistryObjectPortDurchstichTest.kt` | 2 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RegistryLegacyDurchstichTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `RegistryTextUpgradeDurchstichTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
| `PostgresSchemaDurchstichTest.kt` | 1 | 0 | — | Szenario und Anforderung am Start zu messen |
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
[slice-431](../open/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md).

- Vorgehen ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)): Ein Fall der
  E2E-Stufe trägt `@spec LH-FA-<NN>` mit Kriterium und die Katalog-Kennung seines Szenarios (`<PRÄFIX>-E2E-<NNN>`,
  Tabellen der Spezifikation; `make e2e-report` liest das Szenario aus der Kennung, die weder mit `SPEC-` noch mit
  `LH-` beginnt). Der Lauf liest je Fall: Welches Szenario des Katalogs führt dieser Fall aus? Der Bestand nennt
  Szenarien fast nie (nur zwei Dateien), also ist das Zuordnung, nicht Umformen: Szenario und Anforderung folgen dem
  Wortlaut der Szenario-Zeile, nicht dem Ist des Falls.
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
[slice-353](../open/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md) führen Unit-Quellen und
Testnähte.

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
  Katalog-Kennung gegen die Szenario-Zeile der Spezifikation.
- Viele Fälle des Bestands können ohne Szenario bleiben, weil der Durchstich Verhalten prüft, das der Katalog nicht
  als Szenario führt. Das ist kein Fehler des Slice, sondern eine benannte Spec-Lücke mit Träger (Architect); §7 zählt
  sie je Datei.
- Die E2E-Läufe der Closure dauern zusammen rund neun Minuten und laufen allein, mit gedeckeltem Speicher; sie sind
  der teuerste Teil des Slice.
- Der Slice bündelt zwei Gruppen mit 33 Dateien in einem Review; die Befundzahl wächst mit der Zahl der Fälle, nicht der
  Lieferpunkte. Das Review liest jede Gruppe einzeln. Reicht ein Lauf nicht, teilt der Planner nach Gruppen (§4).
- Die Matrix im Repo ist nach einem Merge von `main` veraltet; sie wird neu erzeugt, nie von Hand gelöst.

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
