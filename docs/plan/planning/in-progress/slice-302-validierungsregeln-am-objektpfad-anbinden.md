# Slice slice-302: Validierungsregeln am produktiven Objektpfad anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-025 · SPEC-041 · SPEC-123 · SPEC-440 · SPEC-442 · SPEC-456 · SPEC-460 · SPEC-461.

**Verantwortlich:** Claude (Implementer), Zweig slice-302.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die aktive Validierungsregel weist eine unzulässige Objekt- oder Relationsänderung am vorgesehenen
neuen Stand ab. Der gemeinsame Kern liefert strukturierte Regelbefunde für die schreibfreie Prüfung.

**Abgrenzung**

- Die Entzugswege außerhalb des generischen Kerns nutzen den bestehenden Writer-Vertrag
  `validations = NONE` beim jeweiligen Umbau ihres produktiven IAM-Pfads.
- [Slice 303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) trägt `DECIDE` und `REQUEST_ACTION`.
- [Slice 304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) bindet den vollständigen öffentlichen
  `BusinessLogicRuntime` und trägt sämtliche
  Nachweise des regulären `validate`-Aufrufs nach SPEC-456 einschließlich Schema- und Regelbefunden,
  Aufrufform, Leserechten und Ladeaudit. Der in diesem Slice gebaute Kern wird dafür wiederverwendet.
- Beim Einarbeiten von `main` gilt für `REJECT` die Prüfung pseudonymisierter Attribute aus
  [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md).
  Die auf `REJECT` beschränkte zweite Prüfung im `RuleChecker` dieses Zweigs entfällt; es bleibt eine einzige
  (SPEC-238 Nr. 1).
- Die benötigten Ausdrucksfamilien folgen den Typ- und Auswertungsregeln aus SPEC-186 und SPEC-460.
  Dieser Slice belegt `REJECT` mit den bereits angebundenen Ausdrücken.
- [Slice 317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) liefert zuerst die
  tatsächliche Pseudonymbildung und Gleichheitsformbindung im gemeinsamen Writer am Objektport. Neue Werte über
  Prozessbefehle liefert [slice-650](../open/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md);
  der Anschluss von `REJECT` am Prozessbefehl folgt auf ihn.
  317 liefert die fachliche Eindeutigkeitsprüfung am vorgesehenen Speicherstand und die zugehörige
  Datenbankgrenze nach SPEC-253 Nr. 6. 302 bindet seine synchronen Regeln nach dieser integrierten Prüfstufe
  gemäß der Wert-/Gleichheitsformsemantik nach SPEC-235 Nr. 4 und SPEC-238 Nr. 1. Die bereits gelieferten geschützten
  Schreib- und Herkunftsverträge bleiben wirksam.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein signiertes Paket mit gültigem `REJECT` ist übergebbar. Verwaltete Typen und ein berechnetes
      Attribut in beliebiger Pfadtiefe werden mit `ruleId` und dem Pfad der Verletzung abgewiesen.
- [ ] Anlage, Änderung und nicht verwaltete Relation prüfen die validierten Eingaben am neuen Stand.
      `REJECT` greift bei fehlendem oder wahrem `when`. Der PostgreSQL-Fall belegt die Sortierung nach
      Paket- und Regelkennung, strukturierte `RuleRejection`-Befunde im regulären Fehlerergebnis, den
      Fehlercode `VALIDATION_RULE_REJECTED`, Audit und unveränderte Fachzeilen, Outbox, Ledger und
      gespeicherte Standurheber. Der gemeinsame Kern bildet Schema- und Regelbefunde für 304 ab.
      Der reguläre Prozessschreibpfad nutzt denselben Writer; Ladeaudit am Schreibpfad folgt SPEC-041 i).
      REG-E2E-013 (Objektteil) beobachtet in PostgreSQL die zugelassene und die abgewiesene Änderung eines
      Principals am Typ mit zwei Validierungspaketen und einem Berechnungspaket. `evaluations` nennt jeden
      tatsächlich ausgewerteten Stand samt Version, auch ohne Treffer, sowie das ausgewertete
      Berechtigungsmodell. Abweisung: `REJECTED` mit `VALIDATION_RULE_REJECTED` und abweisender Regel.
      Nach Aktivierung eines neuen Paketstands liest derselbe Durchstich die früheren Auditereignisse;
      deren frühere Versionen und wertfreie Angaben bleiben erhalten (SPEC-123, SPEC-440 Nr. 2 h)).
      303 vervollständigt REG-E2E-013 um den regulären nachgelagerten Prozessbefehl.
- [ ] Regulärer Relationsentzug, Objektlöschung und Rückschreibung belegen ihre jeweilige Prüfgrenze
      nach SPEC-461 Nr. 3 d) und e). Der gemeinsame Writer prüft ordnungsgemäße Anwendungsaufrufe und
      bewahrt die vorgesehene Ausnahme für die Träger des fachlich ausgenommenen Entzugs.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Das ist eine Vorgabe des Operators vom 2026-12-22
      nach dem roten Closure-Lauf von slice-315; die E2E-Läufe an der Closure bleiben geschuldet.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`: `RulePackage.kt`; `blf-rules`: `RuleChecker.kt`, vorhandene Reader-/Checker-Fälle | update | Signiertes Paket, Regeltyp und lokalisierte Diagnosen. |
| `blf-engine`: `RuleStands.kt`, `Evaluator.kt`, `RelationExpressionReads.kt`, neuer gemeinsamer Validierungskern, eigene Fälle | update / neu | Bestätigte Stände, geprüfte Schema- und Regelbefunde am vorgesehenen Relations-/Objektbild. |
| `blf-api`: `Errors.kt`, `Runtime.kt`, bestehende Fehler-/Ergebnisformen und zugehörige Fälle | update / Abgleich | Normierter Fehler mit strukturierten `RuleRejection`-Befunden; die Runtime-Signatur bleibt. |
| `blf-engine`: `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectRelationWriter.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`, `ObjectWriteBack.kt`, `ObjectDeletionCleanup.kt`, `ObjectMutationHooks.kt`, `ObjectTransactions.kt` | update / Abgleich | Gemeinsamer Schreib- und Transaktions-/Auditpfad für tatsächlich ausgeführte Befehle und normierte Prüfgrenzen. |
| `referenzanwendung`: `Basiskomposition.kt`, `BlfModelComposition.kt`, neuer PostgreSQL-Validierungsdurchstich; bestehende `RegistryObjectPortDurchstichTest.kt`, `MultiRelationPathDurchstichTest.kt`, `ProzessLadeauditDurchstichTest.kt` | update / neu | Produktbindung, Paketannahme, Schreib-/Prozesspfad, REG-E2E-013 Objektteil einschließlich historischem Audit, Abweisung und Rollback; bestehende Aufrufer erhalten. |
| `tools/repo/process-proof/`, `tools/repo/ports/signaturstand.txt`, `harness/README.md`, betroffene `harness/sensors/`, `docs/developer/spec-abdeckung.md` | update / Abgleich | Geänderte Produktformen fachlich prüfen und unabhängig belegen, tatsächlich erzeugter Signatur-/Sensor-/Matrixstand nach main-Abgleich. |

**Planpräzisierung 2026-12-22 (freigegeben):** SPEC-440 Nr. 5 j)–l), SPEC-235 Nr. 4, SPEC-253 Nr. 6 und
SPEC-461 Nr. 3 b) binden Pseudonymisierung und Eindeutigkeit vor der synchronen Validierung. Die tatsächliche
314-Bindung `Basiskomposition.bindPseudonymEquality` vergleicht vorhandene geführte Werte. Der
061-Bauabschnitt `c8471dd38` enthält bereits den gemeinsamen Writer mit dem bisherigen geschützten
Bestandsvergleich; seine `plan`-Vorschau hat für neu zu schreibende Werte noch keine Gleichheitsformbindung.
317 liefert die tatsächlichen geschützten Schreibformen am gemeinsamen geplanten Stand samt vorgelagerter
fachlicher Eindeutigkeitsprüfung und dem zugehörigen Eindeutigkeitsvertrag der Datenhaltung einschließlich
konkurrierender Schreibvorgänge (SPEC-253 Nr. 6). 302 übernimmt die in 317 regulär nachgewiesene
Prüfstufe und belegt ihre tatsächliche Reihenfolge vor REJECT in derselben Mutation.
Die tatsächlich angebundenen zulässigen geschützten Regelformen verwenden den gemeinsamen Formenleser nach
SPEC-238 Nr. 1. Reguläre Produktfälle belegen den typgeprüften neuen gespeicherten Wertzustand und die
Stufenfolge aus §2 am Objekt- und Prozess-Writer einschließlich der in 317 gebundenen Formen und des
vorhandenen geschützten Bestands. Die vollständigen ursprünglichen Regel-, Fehler-, Audit-, Herkunfts- und
Rollback-Belege gelten am integrierten Produktstand. Der schon disjunkt gebaute Parser-/Checker-/Validierungskern
bleibt Grundlage der Lieferung. Nach der bereits festgelegten Urheberfolge und den tatsächlichen
Writer-/Kompositionsdateiübergaben integriert 302 die vollständige 317-Lieferung auf seinem Zweig, bevor es den
regulären Writeranschluss mit diesem Stand vollendet, und die Lieferung von slice-650 vor dem Prozessanschluss.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

**Planpräzisierung 2026-12-21 (Planner):** Die vier öffentlichen Operationen werden gemeinsam in 304 gebunden.
302 liefert den schon regulär aufrufbaren Objekt-, Relations- und Prozessschreibpfad. Seine semantische
Validierungsgrundlage ist der Eingang von 304. Alle öffentlichen `validate`-Pflichten stehen in 304 §2.

**Schreibübergabe:** Während 061 und 315 ihre tatsächlichen gemeinsamen Writer-/Katalog-/Kompositionsdateien
beanspruchen, bearbeitet 302 in seiner Arbeitskopie Paketmodell, Regelchecker, den eigenen Validierungskern
und seine eigenen Fallträger. 061 → 315 → 566 hat Vorrang bei den gemeinsamen Dateien. Nach der Prüfung und
unabhängigen Sichtung des ersten stabilen Paket-/Checker-Abschnitts gibt 302 die Schreibarbeit an
`RulePackage.kt`, `RuleChecker.kt` und den gemeinsam berührten Reader-/Checker-Fällen bis zur tatsächlichen
Integration von 566 ab. Dieser Teilstand verbleibt bis zur vollständigen 302-Lieferung auf dem Zweig slice-302.
566 kann nach unabhängig geprüfter und freigegebener Umplanung zuerst die in 566 §3 reservierte Paket- und
Typbindung der zulässigen Relationspfade in vorhandenen Prozessregeln und Befehlsfeldern auf der 061-Grundlage
bauen. Der vollständige 566-Anschluss der produktiven Prozesslesungen folgt auf dem integrierten 315-Stand.
Der Start des unabhängigen Abschnitts benötigt keine Teillieferung von 302.
`ObjectProcessObjectCommands.kt` und die übrigen von 566 beanspruchten Prozessdateien bleiben bis zu dessen
Integration vollständig bei 566. Nach dessen Closure integriert 302 den tatsächlich gelieferten 566-Stand in
seinen Zweig und führt die Änderungen an Parser, Checker und ihren Fällen unter Erhalt der Prozesslesungen
zusammen. Die vollständige reguläre REJECT-Writer-/Kompositionsbindung und ihre Abnahme folgen dem integrierten
Stand und prüfen auch den erhaltenen Standursprungs-/Replay-Vertrag. Bis zur Übergabe darf 302 an seinen
konkreten disjunkten Fachkern-Dateien und eigenen Fällen weiterarbeiten. Signaturstand, Strukturprüfungen,
Sensoren und Matrix werden seriell nach Zusammenführung erzeugt. Die Abschlussbelege liegen auf dem
integrierten Produktstand.

- **Startabgleich 2026-12-22:** Die nachgeprüfte Runtime-Umplanung ist mit der Operator-Wellenfreigabe angenommen.
  slice-305 ist nach Gegenstandsübernahme geschlossen, 061 arbeitet an der Objektfortschreibung. Die registrierten
  Objekt-/Relationsspeicher und die typgeprüfte Ausdruckssemantik stehen auf main bereit. Der erste Bauabschnitt
  beschränkt sich auf `RulePackage.kt` mit eigenem Reader-Test, `RuleChecker.kt` mit eigenem Checker-Test und den
  neuen internen Validierungskern mit eigenen Fällen. Evaluator-/Resolver-, Writer-, Kompositions- und
  Prozessdateien bleiben nach den in §3 benannten Übergaben reserviert. Die endgültige produktive Integration
  und ihre reguläre Abnahme folgen dem integrierten 061-/315-/566-Stand.

**Bauabschnitt Paket und gemeinsamer Validierungskern:** Die Typprüfung ermittelt die gelesene Attributposition
mit Endtyp und Relationsweg am tatsächlich gelesenen Ausdrucksknoten. `CheckedPackage.validationReads` führt je
Validierungsregel die vollständigen Lesewege gesondert vom Graphen der Berechnungsregeln. Die geschlossene Menge aus
SPEC-253 Nr. 10 d) erhält in `blf-model` eine gemeinsame Quelle. `TypeRules` in `blf-catalog` übernimmt diese Quelle
nach der reservierten Katalogübergabe. Der Kern wertet mit dem bestehenden `Evaluator` aus und liefert je tatsächlich
bewertetem Paketstand die geordneten abweisenden Kennungen und die wertfreien `AuditEvaluation`-Angaben.
Die tatsächliche `RuleStands.verify`-Bindung übernimmt die geprüften `CheckedPackage.validationReads` in den
`LoadedStand` und daraus die Readerpfade. Der bestehende Evaluator verwendet bei fehlendem vorbereitetem Pfad
`PORT_NOT_CONFIGURED`; der reguläre REJECT-Aufruf gibt bei diesem Lesevertragsbruch `EVALUATION_ERROR`
nach SPEC-461 Nr. 6 zurück. Diese Änderungen erfolgen nach der reservierten Reader-/Evaluator-Übergabe.
Der Aufrufer des Validierungskerns bindet den obligatorischen Auswertungsbeobachter an den tatsächlichen Auditpfad,
auch wenn eine spätere Auswertung den Vorgang mit einem Fehler beendet. Die tatsächliche Gleichheitsformprüfung
pseudonymisierter Werte unter erreichbaren Schlüsseln nach SPEC-238 und SPEC-235 gehört vor die Produktbindung
an den regulären REJECT-Schreibpfad; die lokalen Auswertungsfälle prüfen gewöhnliche Fachwerte.
Die Formprüfung liest zusätzlich die tatsächlich hinzugekommenen REJECT-Reader- und Typprüfbrücken samt
Bedingungskörper, Attributwerttyp, Attributkontext und erzeugten Lesewegen. Die geschlossene Menge der bisherigen
Formen und Wirkungsortregeln bleibt verbindlich. Die tatsächliche Wertprojektion `AttributeRead` mit Endtyp,
Attributkennung und Relationspfad gehört in dieselbe Formprüfung. Der reguläre Checkerfall liest die drei
zurückgegebenen Wertfelder und vergleicht direkt vorgegebene unabhängige Tripel. Das konkrete Formdelta wird
unabhängig vor dem Sollfortschrieb geprüft.
Die folgenden lokalen Fälle belegen die unabhängigen Bausteine; Writer, Ladeaudit, Ruhesicht, Fehlerantwort und
vollständige PostgreSQL-Speicherbeobachtung bleiben verpflichtende Anschlussarbeiten dieses Slice.

| Träger | Regulärer Fall | Erwartung |
|---|---|---|
| Reader | Regel mit und ohne `when`, deklarierter mehrstufiger Weg, Code als zulässige Konstante; anderes Feld bzw. ungültige Codeform | REJECT und deren tatsächlicher Ausdruck in der Paketform; lokalisierter Formverstoß (SPEC-461 Nr. 1/3, SPEC-460 Nr. 2/3). |
| Checker | Nicht verwalteter Typ, boolesche direkte und über Relation erreichte Werte; verwaltete Typen, berechnete direkte oder über mehrstufigen Pfad gelesene Attribute, falscher Ergebnistyp | Vollständige Lesewege und unveränderter Berechnungsgraph; `RULE_PACKAGE_REJECTED` mit Regel und Pfad (SPEC-461 Nr. 1, 3 und 3 f)). |
| Checker | Geschütztes Attribut im direkten und erreichten gleichen Attributkontext, Existenzprüfung und regulärer Gleichheitsvergleich; unzulässige Ausdrucksform | Geschlossene Typzulässigkeit nach SPEC-238 Nr. 1; echte Form- und Schlüsselbindung folgt der Evaluator-Übergabe. |
| `RejectRuleCatalogTest.kt` | Gültige signierte Validierungsregel in bestehender Katalogfixture; nachfolgende signierte Regel mit berechnetem Attribut | Reguläre Annahme und Aktivierung, lokalisierte fachliche Abweisung, aktiver Stand und Datensätze bleiben erhalten; Abweisungsereignis (SPEC-461 Nr. 1/3 f)). |
| Kern | Mehrere Paketstände, mehrere Regeln und Objekttypen, wahre/falsche sowie fehlende Bedingung und fehlendes Ergebnis, normaler Relationswert und ausgewerteter Fehler | Geordnete Abweisungen und ausgewertete Stände einschließlich Ständen ohne Treffer, keine Auswertung fremder Typen, Abweisung bei wahr, fehlender Bedingung oder fehlendem Ergebnis, Fehler bleiben unverändert (SPEC-461 Nr. 3 b), Nr. 6, SPEC-460 Nr. 10 e), SPEC-123, SPEC-120). |

**Teilstand 2026-12-22:** Die nachgeprüften Reader-, Typprüf- und gewöhnlichen Validierungsfälle sowie der signierte
Katalogfall liegen auf dem festen Zweigstand. Die regulären Tests beider JDKs, 592 Vertragsfälle, Coverage, SOLID und
Dokumentationsform bestehen. Die Formprüfung meldet am geänderten Reader/Checker die konkreten zusätzlichen und
geänderten Körper; deren unabhängig geprüfte additive Aufnahme und der vollständige Gate-Nachweis stehen aus.
Der State der produktiven Schreib- und Prozessanschlüsse wird erst nach der vereinbarten Schreibübergabe erreicht.

**Additive Formfortschreibung R8 (2026-12-22):** Die konkrete Formauswahl und das unabhängige Feldorakel sind
nach dem [Formreview R7](../../../reviews/2026-12-22-slice-302-formfortschreibung-review.md) sowie der
[Nachschau R8](../../../reviews/2026-12-22-slice-302-formfortschreibung-nachschau-r8.md) ausdrücklich vom Operator
freigegeben. Der Operator bestätigte die konkrete 302-Formfortschreibung R8 ausdrücklich in der gemeinsamen
Wellenentscheidung am 2026-12-22. Die Prüffassung R8 trägt SHA-256
`5ba6be6a699b4ee7787287a2a216ebf061da757ec4062143286d792d099647ef`. Die tatsächliche Formprüfung beider JDKs,
Feldorakel, unabhängiger fachlicher Sollabgleich und vollständige Gates bleiben geschuldet. Der Sollstand wird erst
nach dem bestätigten tatsächlichen Delta fortgeschrieben. Alle bisherigen Formen, Ortsregeln und Schwellen gelten.

**Tatsächlicher Formabgleich R8:** Der unabhängige
[Istnachweis](../../../reviews/2026-12-22-slice-302-formfortschreibung-istnachweis-r8.md) bestätigt am gebauten
Stand `ff364d355` und dem regulären Belegstand `6017afe9b` das tatsächlich beobachtete konkrete Formdelta und die
Leseprojektion auf beiden JDKs. Die alten getrennten JDK-Quellformbelege bleiben unverändert. Der gemeinsame
Sollstand übernimmt ausschließlich das bestätigte Delta. Der vollständig ausgeführte Form- und Gate-Nachweis auf
seinem tatsächlichen Stand steht noch aus. Produktiver Anschluss und abschließende PG-/E2E-Abnahme bleiben geschuldet.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Registrierter Objekt- und Relationswriter, Typregistratur und
Pfadlesung sind auf PostgreSQL aufrufbar. Die für diese Regeln benötigten Ausdrücke sind typgeprüft.
Die vollständige Zuordnung des öffentlichen Runtime-Nachweises in 304 ist freigegeben. Gemeinsame
Writer- und Kompositionsdateien werden vor der jeweiligen Anschlussarbeit nach §3 übergeben.
Die Prozessdateien `ObjectProcessObjectCommands.kt`, `ProcessKernel.kt` und `ProcessCommandStep.kt`
stehen bis nach der Integration von 566 ausschließlich jenem Slice zur Verfügung.
Danach gehören `ProcessKernel.kt` und `ProcessStandwahl.kt` slice-617 bis zu dessen Closure; 302 bindet den
Prozesspfad erst nach den Lieferungen von 617 und 650 an.

**Rückführungen**

- `in-progress` → `next`: Ein für den Nachweis nötiger deklarierter Ausdruck braucht einen eigenen Träger.
- `in-progress` → `open`: Das aktive Paket oder der gemeinsame Writer sind im Produktaufbau nicht bindbar.

## 5. Closure-Trigger

Der vollständige reguläre Schreib- und Prozesspfad samt PostgreSQL-Nachweis liegt auf `main`, einschließlich
seiner Anbindung an die integrierte geschützte Writer-Wirkung von slice-317 und deren fachliche Eindeutigkeitsstufe.
Der reguläre Nachweis belegt ihre tatsächliche Reihenfolge vor der synchronen Validierung.
Die gemeinsame Fachsemantik steht 304 zur Verfügung; die tatsächliche Writer-/Kompositionsintegration
und die Erhaltbelege der zuvor gebauten Pfade liegen vor. `make gates` und die nach SPEC-542 Anm. 10 Nr. 7
geschuldeten seriellen `make e2e-embedded` und `make keycloak-e2e-embedded` bestehen.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine zugelassene Ausnahme könnte auch einen regulären Relationsentzug von der Prüfung befreien.
  **Ausgang:** bei Closure.
- Eine abgewiesene Regel könnte ein bereits erzeugtes Ereignis oder eine Teilmutation zurücklassen.
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
