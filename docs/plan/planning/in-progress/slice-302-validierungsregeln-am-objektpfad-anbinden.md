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

**Ziel:** Die aktive Validierungsregel weist eine unzulässige Objekt- oder Relationsänderung am Objektport am
vorgesehenen neuen Stand ab. Der gemeinsame Kern liefert strukturierte Regelbefunde für die schreibfreie Prüfung. Ein
Prozessbefehl auf einen Typ mit aktiver Validierung endet ohne Wirkung.

**Abgrenzung**

- Die Auswertung von `REJECT` am Prozessbefehl baut slice-696. Bis dahin sperrt dieser Slice den Weg: Führt ein aktiver
  Stand eine Validierung für den Typ des Objekts bzw. der Quelle und änderte der Befehl etwas, endet er mit
  `PORT_NOT_CONFIGURED`.
- Den Entzug ohne Validierung (`validations = NONE`, SPEC-461 Nr. 3 d)) lässt
  [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) im `ObjectWriter` zu;
  [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) (Austritt, Fristende,
  Widerruf) und [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md)
  (Rezertifizierung) benutzen ihn. Bis dahin weist der Writer `NONE` ab, und im Produkt gibt es keinen dieser Wege.
- [Slice 303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) trägt `DECIDE` und `REQUEST_ACTION`.
- [Slice 304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) bindet den vollständigen öffentlichen
  `BusinessLogicRuntime` und trägt sämtliche
  Nachweise des regulären `validate`-Aufrufs nach SPEC-456 einschließlich Schema- und Regelbefunden,
  Aufrufform, Leserechten und Ladeaudit. Der in diesem Slice gebaute Kern wird dafür wiederverwendet.
- Den Vergleich pseudonymisierter Werte über Gleichheitsformen baut
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md);
  [slice-704](../open/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet `REJECT`
  daran, einschließlich gesetzter Werte (SPEC-238 Nr. 1 c)).
- Die benötigten Ausdrucksfamilien folgen den Typ- und Auswertungsregeln aus SPEC-186 und SPEC-460.
  Dieser Slice belegt `REJECT` mit den bereits angebundenen Ausdrücken.
- [Slice 317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) liefert zuerst die
  tatsächliche Pseudonymbildung und Gleichheitsformbindung im gemeinsamen Writer am Objektport. Neue Werte über
  Prozessbefehle liefert [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md).
  317 liefert die fachliche Eindeutigkeitsprüfung am vorgesehenen Speicherstand und die zugehörige
  Datenbankgrenze nach SPEC-253 Nr. 6. 302 bindet seine synchronen Regeln nach dieser integrierten Prüfstufe
  gemäß der Wert-/Gleichheitsformsemantik nach SPEC-235 Nr. 4 und SPEC-238 Nr. 1. Die bereits gelieferten geschützten
  Schreib- und Herkunftsverträge bleiben wirksam.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein signiertes Paket mit gültigem `REJECT` ist übergebbar. Verwaltete Typen und ein berechnetes
      Attribut in beliebiger Pfadtiefe werden mit `ruleId` und dem Pfad der Verletzung abgewiesen.
- [x] Anlage, Änderung und nicht verwaltete Relation prüfen die validierten Eingaben am neuen Stand.
      `REJECT` greift bei fehlendem oder wahrem `when`. Der PostgreSQL-Fall belegt die Sortierung nach
      Paket- und Regelkennung, strukturierte `RuleRejection`-Befunde im regulären Fehlerergebnis, den
      Fehlercode `VALIDATION_RULE_REJECTED`, Audit und unveränderte Fachzeilen, Outbox, Ledger und
      gespeicherte Standurheber. Der gemeinsame Kern bildet Schema- und Regelbefunde für 304 ab.
      Ein wirksamer Objekt- oder Relationsbefehl eines Prozesses auf einen Typ mit aktivem `REJECT` endet ohne Wirkung
      mit `PORT_NOT_CONFIGURED`; ohne solche Regel schreibt er wie zuvor, die Auswertung baut slice-696. Ladeaudit am
      Schreibpfad folgt SPEC-041 i).
      REG-E2E-013 (Objektteil) beobachtet in PostgreSQL die zugelassene und die abgewiesene Änderung eines
      Principals am Typ mit zwei Validierungspaketen und einem Berechnungspaket. `evaluations` nennt jeden
      tatsächlich ausgewerteten Stand samt Version, auch ohne Treffer, sowie das ausgewertete
      Berechtigungsmodell. Abweisung: `REJECTED` mit `VALIDATION_RULE_REJECTED` und abweisender Regel.
      Nach Aktivierung eines neuen Paketstands liest derselbe Durchstich die früheren Auditereignisse;
      deren frühere Versionen und wertfreie Angaben bleiben erhalten (SPEC-123, SPEC-440 Nr. 2 h)).
      303 vervollständigt REG-E2E-013 um den regulären nachgelagerten Prozessbefehl.
- [x] Regulärer Relationsentzug, Objektlöschung und Rückschreibung belegen ihre jeweilige Prüfgrenze
      nach SPEC-461 Nr. 3 d) und e). Jeder Objekt- und Relationsbefehl am Objektport wird geprüft, auch das
      Entfernen von Hand. Der interne `ObjectWriter` wertet selbst keine Validierung aus und weist
      `validations = NONE` ab; den ausgenommenen Entzug nach SPEC-461 Nr. 3 d) und die Prüfung bei Aufrufen anderer
      Module baut [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün: Exit 0 auf `f0f8534c4`; der Lauf auf `main` nach dem Merge steht aus, siehe §7.
- [x] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Das ist eine Vorgabe des Operators vom 2026-12-22
      nach dem roten Closure-Lauf von slice-315; die E2E-Läufe an der Closure bleiben geschuldet.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`: `RulePackage.kt`, `ManagedTypeIds.kt` (neu); `blf-model-tests`: `RejectRuleReaderTest.kt` (neu), `RulePackageReaderTest.kt` | update / neu | Wirkung `REJECT` mit `when`; eine Quelle der verwalteten Typen. |
| `blf-rules`: `RuleChecker.kt`, `RejectRuleCheckerTest.kt` (neu), `PseudonymizedAttributeUseTest.kt` | update / neu | Typprüfung und Lesewege; Matrix aus slice-614 auch für `REJECT`. |
| `blf-catalog`: `TypeRules.kt`, `RejectRuleCatalogTest.kt` (neu) | update / neu | Quelle der verwalteten Typen; Übergabe und Aktivierung. |
| `blf-engine`: `RuleStands.kt`, `Evaluator.kt`, `RelationExpressionReads.kt`, `ValidationRules.kt` (neu), `ValidationReads.kt` (neu), `ValidationRulesTest.kt` (neu), `ValidationReadsTest.kt` (neu) | update / neu | Lesewege am Stand, Lesesichten, Auswertung, Fehlercode des fehlenden Pfads. |
| `blf-api`: `Errors.kt`, `Authorization.kt`; `blf-security`: `DefaultAuthorizationStep.kt` | update | `VALIDATION_RULE_REJECTED`, `ValidationRulesRejected` mit den `RuleRejection`-Befunden; `AuthorizationDenied` trägt den Modellstand einer verneinten Frage bis zum Audit. |
| `blf-engine`: `ObjectValidations.kt` (neu), `EvaluatedStands.kt` (neu), `CalculatedChange.kt` (neu, aus `ObjectComponent` herausgezogen; Klassenlänge nach SPEC-180), `ObjectComponent.kt`, `ObjectRelationWriter.kt`, `ObjectTransactions.kt`, `ObjectMutationRights.kt`, `RecalculationScheduler.kt` | neu / update | Vorgesehener Stand, Auswertung im Schreibpfad, ausgewertete Stände für jedes Ereignis, Befunde bis zum Aufrufer. `EngineObjectWriter.kt` bleibt unverändert. |
| `blf-engine` Tests: `ObjectValidationTest.kt`, `ObjectValidationPlannedStateTest.kt`, `ObjectValidationFixture.kt` (neu), `ObjectMutationRightsOrderTest.kt`, `ObjectRemovalLocksTenantTest.kt`, `ValidationRulesTest.kt`; `blf-security`: `SecurityTest.kt` mit dem Fall zu `AuthorizationDenied`; Bindung in `SpaetereSchemaversionProzessTest.kt` (`blf-testing`) und `ProzessHerkunftSpeicherTest.kt` (`referenzanwendung`) | neu / update | Matrix des Anschlusses. |
| `blf-engine`: `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`, `ObjectProcessCommands.kt`, `ObjectComponent.kt`, `ObjectValidations.kt`; `ProcessValidationLockTest.kt`, `ProcessValidationLockRelationTest.kt` (neu), `ValidationPackages.kt` (neu), `ObjectCommandsFixture.kt`, `RelationCommandsFixture.kt`, `ObjectProcessObjectCommandsTest.kt` (Bindung) | update / neu | Sperre der Prozessbefehle am Ende von `prepare` (Zeilen PB-1 bis PB-5). |
| `docs/user/regelpakete.md` | update | Grenze am Prozessbefehl. |
| `open-iam-identity`: `RestingRelations.kt` (neu), `RecordDormancy.kt`, `IdentityMutationParticipant.kt`; Tests `DormancyTest.kt`, `MutationParticipantTest.kt`, `IdentityWelt.kt`, `PrincipalReadsTest.kt`; `blf-api`: KDoc in `PolicyData.kt` | neu / update | Eine Bedingung für das Ruhen ab der Anlage; der Teilnehmer schreibt danach, `restricted` antwortet danach (SPEC-341 Nr. 1 f)). |
| `spec/specification.md` | update, eigener Commit | Klarstellung zu SPEC-341 Nr. 1 f), SPEC-461 Nr. 3 a) und SPEC-123. |
| `referenzanwendung`: `MutationRightsFixture.kt`, `Basiskomposition.kt`, `BlfModelComposition.kt`, `ValidierungDurchstichTest.kt` (neu); `PrincipalIdentityDurchstichTest.kt`: Ruheeintrag statt Ruhenssicht vor dem Commit (Folge von G2) | update / neu | Produktbindung, Paketannahme, Schreib-/Prozesspfad, REG-E2E-013 Objektteil einschließlich historischem Audit, Abweisung und Rollback. |
| `tools/repo/process-proof/`, `tools/repo/ports/signaturstand.txt`, `harness/README.md`, betroffene `harness/sensors/`, `docs/developer/spec-abdeckung.md` | update / Abgleich | Geänderte Produktformen fachlich prüfen und unabhängig belegen, tatsächlich erzeugter Signatur-/Sensor-/Matrixstand nach main-Abgleich. |

**Stand nach dem Einarbeiten von `main` (`c17c6e6f8`, mit slice-317):** Paketmodell, Regelprüfer und Validierungskern
sind gebaut und getestet ([Review](../../../reviews/2026-12-23-slice-302-kern-review.md)). Der Objektschreibpfad ist
nach der Matrix des Anschlusses angebunden
([Review](../../../reviews/2026-12-23-slice-302-schreibpfad-review.md)). Prozessbefehle
auf Typen mit aktiver Validierung sind gesperrt, bis slice-696 sie auswertet.

| Teil | Stand | Wartet auf |
|---|---|---|
| Lesen der Wirkung `REJECT` mit `when` und Relationspfaden | gebaut | — |
| Typprüfung: verwalteter Typ, berechnetes Attribut, boolesches Ergebnis, pseudonymisierte Attribute | gebaut | — |
| Lesewege je Validierung am geladenen Stand (`LoadedStand.validationReads`) | gebaut | — |
| Lesesichten mit und ohne ruhende Beziehungen (`ValidationReads`), Auswertung (`ValidationRules`) | gebaut | — |
| `VALIDATION_RULE_REJECTED` mit `RuleRejection`-Befunden | gebaut | — |
| Anlage, Änderung, Relation, Rückschreibung, Entzug, Löschung; Audit, Ladeaudit, PostgreSQL-Fall, REG-E2E-013 (Objektteil) | gebaut | — |
| Vergleich pseudonymisierter Werte über Gleichheitsformen und Aufheben der Pfadsperre für `REJECT` | nicht in diesem Slice | [slice-704](../open/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) |
| Prozessbefehl: Sperre bei aktivem `REJECT` | in diesem Slice, Zeilen PB-1 bis PB-5 | — |
| Prozessbefehl: Auswertung | nicht in diesem Slice | [slice-696](../open/slice-696-validierungen-am-prozessbefehl-auswerten.md) |
| Prüfung auf eigene Vorteile bei einer neu angelegten ruhenden Beziehung (Befund F-3 des zweiten Reviews) | nicht in diesem Slice, siehe §6 | slice-623 |

**Anschluss an den Schreibpfad:** Die Regeln laufen nach Pseudonymisierung und Eindeutigkeit am vorgesehenen Stand
(SPEC-440 Nr. 5 j), SPEC-235 Nr. 4, SPEC-253 Nr. 6). `ValidationReads` liest Objekte und Beziehungen aus der Sicht,
die der Aufrufer übergibt; der Writer übergibt den vorgesehenen Stand. Der Beobachter `onEvaluation` geht an das Audit,
auch wenn eine spätere Auswertung scheitert (SPEC-123).

- `ObjectValidations` bildet den vorgesehenen Stand aus dem geplanten Objekt und dem `RelationPlan`: Eine Lesung des
  eigenen Objekts liefert die neuen Werte, eine Lesung seiner Kanten die Menge nach der Änderung. Alles andere kommt aus
  dem Speicher. `ObjectComponent` ruft sie nach `formVersion` und vor der Prüfung auf eigene Vorteile.
- Ausgewertet wird, was sich ändert: ein neues Objekt, eine neue Version oder eine Änderung der Kantenmenge. Eine
  Änderung ohne Wirkung (SPEC-440 Nr. 2 d) und e)) ist kein Ändern im Sinn von SPEC-461 Nr. 3 a).
- Ohne eigene Bindung liest `ObjectComponent` die Stände des gebundenen `RecalculationScheduler`; ohne beide endet ein
  Schreiben bei aktiven Regelständen mit `PORT_NOT_CONFIGURED`. Kein aktives `REJECT` bleibt still ohne Wirkung.
- `evaluations` führt je ausgewerteter Validierung einen Eintrag, auch bei zwei Durchläufen, und je
  Berechtigungsmodell, nach dem eine Frage zur Änderung entschieden wurde, einen (SPEC-123 a) zählt das Modell, nicht
  die Frage).
- `restricted` nennt auch eine Beziehung als ruhend, die es noch nicht gibt, wenn sie ab ihrer Anlage ruht (SPEC-341
  Nr. 1 f)). Der gelesene Zustand der Identität bleibt bis zum Schreiben gleich, weil `lockBeforeObjects` ihre
  `assignmentRevision` vorher sperrt.
- Kosten in der Lesesicht der Policy: `restricted` liest je Beziehung den Ruheeintrag und, wenn keiner besteht, je
  Aufruf und beteiligter Identität höchstens einmal den Lebenszyklus. Beziehungen ohne beteiligte Identität und die
  Arten, die nicht ruhen, lösen keine weitere Lesung aus. Der Aufwand der Policy zählt Schritte der Auswertung, nicht
  diese Lesungen; begrenzt sind sie durch die Frist der Entscheidung.

**Sperre am Prozessbefehl:** `CommandValidation` erhält eine zweite Funktion. Beide Handler rufen sie am Ende von
`prepare`, nach der Prüfung auf eigene Vorteile und allein, wenn der Befehl etwas ändert; `execute` läuft über
`prepare`. Sie wirft `BlfException` mit `PORT_NOT_CONFIGURED`, wenn ein aktiver Stand eine Validierung für den Typ
führt, und ohne gebundene Validierungen bei jedem aktiven Stand, wie am Objektport. Der Code ist keine Abweisung des
Befehls: Es entsteht kein Ereignis `REJECTED`, der Schritt zählt als gescheiterter Versuch, nach dem letzten endet die
Instanz in `FAILED`. Weil die Prüfung auf eigene Vorteile vorher läuft, bleibt der Rückgriff von N auf O (SPEC-401 Nr.
4 d)) unverändert. Auch `DELETE_RELATION` ist gesperrt: Ein Entfernen durch einen Prozess ist kein ausgenommener
Entzug (SPEC-461 Nr. 3 d)).

**Sperre und Ereignisgrundlage (slice-617):** Der Schritt bildet einen Eintrag in `originalState` erst nach
bestandener Vorbereitung. Greift die Sperre, auch beim Rückgriff auf O nach der Prüfung auf eigene Vorteile, scheitert
der Schritt vorher und hält nichts fest; ein späterer Versuch bildet den Eintrag einmal
(`ProcessOriginalStateRecordingTest`). Ein Befehl ohne Wirkung ist nicht gesperrt und hält seinen Eintrag fest.
`PORT_NOT_CONFIGURED` löst kein Weiterlaufen mit O aus (SPEC-401 Nr. 4 k) (1)).

**Pseudonymisierte Attribute:** Für `REJECT` gilt dieselbe Prüfung wie für `DECIDE` und berechnete Attribute
(slice-614). Der Relationspfad zu einem pseudonymisierten Attribut bleibt gesperrt, obwohl SPEC-238 Nr. 1 b) ihn
zulässt: Bis slice-704 den Vergleich aus slice-615 anbindet, vergliche die Engine gespeicherte Formen.

**Matrix des gebauten Teils.** Jede Zeile wurde mit der genannten Änderung am Code einmal rot gesehen.

| Nr. | Stand | Erwartung (Stelle) | Fall in | Rot bei |
|---|---|---|---|---|
| P1 | `REJECT` mit und ohne `when`, mehrstufiger Pfad | gelesen (SPEC-461 Nr. 1, SPEC-460 Nr. 3 c)) | `RejectRuleReaderTest` | `when` bei `REJECT` nicht gelesen |
| P2 | fremdes Feld der Wirkung, unzulässiger Code | `PackageFormatException` mit Pfad (SPEC-461 Nr. 1) | `RejectRuleReaderTest` | Formprüfung des Codes entfernt |
| C1 | jeder der vier verwalteten Typen; nicht verwalteter Typ | abgewiesen mit Regel und Pfad; angenommen (SPEC-461 Nr. 3, SPEC-253 Nr. 10 d)) | `RejectRuleCheckerTest` | Prüfung des Typs entfernt |
| C2 | berechnetes Attribut direkt, verschachtelt, am Pfadende | abgewiesen (SPEC-461 Nr. 3 f)) | `RejectRuleCheckerTest`, `RejectRuleCatalogTest` | Prüfung des berechneten Attributs entfernt |
| C3 | `when` mit anderem Typ als `BOOLEAN` | abgewiesen (SPEC-461 Nr. 1) | `RejectRuleCheckerTest` | Prüfung des Ergebnistyps entfernt |
| C4 | jede Operation mit pseudonymisiertem Attribut, je Argumentstelle; Pfad dorthin | wie bei `DECIDE` (SPEC-238 Nr. 1) | `PseudonymizedAttributeUseTest` | Prüfung bei Validierungen übersprungen |
| L1 | Lesewege im geladenen Stand | jeder gelesene Pfad ist vorbereitet | `ValidationReadsTest` | Lesewege nicht übernommen |
| L2 | gelesener, nicht vorbereiteter Pfad | `EVALUATION_ERROR` (SPEC-461 Nr. 6) | `ValidationRulesTest` | `PORT_NOT_CONFIGURED` im `Evaluator` |
| S1 | keine Beziehung ruht | eine Sicht, ein Auditeintrag je Regel (SPEC-340 Nr. 3 d)) | `ValidationReadsTest` | zweite Sicht immer gebildet |
| S2 | ruhende Beziehung am ersten oder zweiten Pfadschritt | zwei Sichten, Ablehnung in einer genügt (SPEC-340 Nr. 3 d) (2)) | `ValidationReadsTest` | Beziehung nicht ausgelassen; zweite Sicht nicht gewertet |
| S3 | Sammlung mit einer ruhenden und einer anderen Beziehung | zweite Sicht behält die andere (SPEC-340 Nr. 3 d)) | `ValidationReadsTest` | zweite Sicht ohne alle Beziehungen |
| S4 | beide Sichten zusammen über der Eingabegrenze, je Sicht darunter | kein Fehler (SPEC-340 Nr. 3 d)) | `ValidationReadsTest` | ein Budget für beide Sichten |
| S5 | kein Pfad, keine erreichte Beziehung, keine Quelle des Ruhestands | eine Sicht; ohne Beziehung keine Frage (SPEC-341 Nr. 1 f)) | `ValidationReadsTest` | leere Frage gestellt |
| S6 | Quelle des Ruhestands antwortet mit anderer Anzahl | Auswertung endet ohne Ergebnis | `ValidationReadsTest` | Prüfung der Anzahl entfernt |
| K1 | mehrere Stände, Regeln und Typen; Bedingung wahr, falsch, fehlt, ohne Wert | Ablehnung bei wahr, fehlend und ohne Wert, Reihenfolge nach Paket und Regel (SPEC-461 Nr. 3 b), SPEC-460 Nr. 10 e)) | `ValidationRulesTest` | Sortierung umgekehrt; fehlender Wert lehnt nicht ab |
| K2 | Stand ohne Treffer; Fehler nach einer Abweisung | Eintrag je Auswertung, auch vor dem Fehler (SPEC-123) | `ValidationRulesTest` | Beobachtung nur bei Treffer |
| K3 | zwei Pfade mit Fehler, beide Reihenfolgen im Ausdruck | erster Fehler von links (SPEC-460 Nr. 11) | `ValidationReadsTest` | Pfade umgekehrt aufgelöst |
| K4 | `coalesce` vom Typ `DECIMAL` wählt den größten `INTEGER`, danach `add` | Zahlenwert über dem Bereich von `INTEGER`, keine Ablehnung (SPEC-460 Nr. 5) | `ValidationRulesTest` | `decimalChoices` nicht übergeben |
| K5 | Eingabe an der Grenze, ein Attribut vom Typ `UUID` | zählt 16 Bytes: an der Grenze kein Fehler, ein Byte darüber `EVALUATION_BUDGET_EXCEEDED` (SPEC-460 Nr. 4) | `ValidationRulesTest` | `uuidAttributes` nicht übergeben |
| K6 | Ergebnis der Bedingung ist unbestimmt | `EVALUATION_ERROR`, nie `EVALUATION_BASIS_DORMANT` (SPEC-461 Nr. 3 b)) | `ValidationRulesTest` | eigener Zweig mit `EVALUATION_BASIS_DORMANT`; Ergebnis als Zulassung gewertet |

K6 prüft den Kern allein: Unbestimmt ist nur ein berechnetes Attribut, und ein Paket, dessen Validierung eines liest,
weist der Regelprüfer ab (C2).

**Außerhalb dieses Slice, Träger slice-569** (Zeile 16 aus slice-434 §1): Nennt ein Pfad mit höchstens einem Ziel ein
Attribut, das der Zieltyp nicht führt, liefert der `Evaluator` auf `main` einen fehlenden Wert statt `EVALUATION_ERROR`
(SPEC-461 Nr. 6, Befund F-5 des ersten Reviews). Die Prüfung beim Laden weist ein solches Paket vorher ab, sodass keine
Validierung den Wert erreicht.

**Matrix des Anschlusses.** „Kein Rest“ heißt: Objekte, Historie, Beziehungen, Outbox, Aufträge, Ledger und Standurheber
gleichen dem Stand vor dem Aufruf.

| Nr. | Stand | Erwartung (Stelle) | Fall in | Rot bei |
|---|---|---|---|---|
| A1 | Anlegen, Ändern eines Werts, je zulässig und unzulässig | geschrieben; `VALIDATION_RULE_REJECTED`, kein Rest (SPEC-461 Nr. 3 a) und b)) | `ObjectValidationTest` | Aufruf in `applyWrite` entfernt |
| A2 | `createRelation` und `deleteRelation` an der Quelle | wie A1 (SPEC-461 Nr. 3 a)) | `ObjectValidationPlannedStateTest` | Aufruf je Relationsbefehl entfernt |
| A3 | gleiche Werte, bestehende Beziehung erneut verlangt, Regel am gespeicherten Stand verletzt | Ergebnis ohne Auswertung (SPEC-440 Nr. 2 d) und e)) | `ObjectValidationTest` | Bedingung der Wirkung entfernt |
| A4 | Löschen des Objekts, eines Ziels mit Pfad dorthin; Rückschreiben eines berechneten Werts; je Regel verletzt | gelingt, `evaluations` ohne Validierung (SPEC-461 Nr. 3 a), c) und e)) | `ObjectValidationTest`, `ValidierungDurchstichTest` | Auswertung in `delete` bzw. im Rückschreiben ergänzt |
| B1 | neue Beziehung beim Anlegen, Ändern, `createRelation` | Pfad liest sie (SPEC-461 Nr. 3 a) „am neuen Stand“) | `ObjectValidationPlannedStateTest` | rohe Stores übergeben |
| B2 | entfernte Beziehung beim Ändern, `deleteRelation` | Pfad liest sie nicht | `ObjectValidationPlannedStateTest` | rohe Stores übergeben |
| B3 | Ersetzen bei höchstens einem Ziel | Pfad liest allein das neue Ziel | `ObjectValidationPlannedStateTest` | entfernte Kante bleibt in der Sicht |
| B4 | Pfad führt zum eigenen Objekt zurück | neue Werte (SPEC-461 Nr. 3 a)) | `ObjectValidationPlannedStateTest` | Objektleser ohne Überlagerung |
| B5 | mehr Kanten als eine Lesemenge, eine neu, eine entfernt | jede Kante genau einmal | `ObjectValidationPlannedStateTest` | Seite ohne Fortsetzung |
| B6 | Kante anderer Art, Kante eines anderen Objekts; neue Kanten zweier Arten | aus dem Speicher; je Art allein ihre Kanten | `ObjectValidationPlannedStateTest` | Überlagerung ohne Prüfung der Quelle bzw. der Art |
| C1 | zwei Pakete weisen ab | Befunde nach Paket und Regel am Fehler (SPEC-461 Nr. 3 b)) | `ObjectValidationTest` | Befunde nicht weitergegeben |
| C2 | Audit der Abweisung | ein Ereignis der Aktion, `REJECTED`, Code, `evaluations` (SPEC-123 c), SPEC-442) | `ObjectValidationTest` | `evaluations` am Ereignis entfernt |
| D1 | Verletzung der Eindeutigkeit und Validierung zugleich | `UNIQUENESS_VIOLATED` (SPEC-461 Nr. 3 b)) | `ObjectValidationTest` | Auswertung vor `formVersion` |
| D2 | `MutationGuard` bzw. eigener Vorteil und Validierung zugleich | Wächter vor, Vorteil nach der Validierung (SPEC-440 Nr. 5 i) bis k)) | `ObjectMutationRightsOrderTest` | Auswertung nach `check` bzw. vor `checkMutation` |
| E1 | Erfolg mit Objekt- und Beziehungsereignis, Stand ohne Treffer | jedes Ereignis führt die Stände (SPEC-440 Nr. 2 h)) | `ObjectValidationTest` | `evaluations` nicht am `WriteContext` |
| E2 | Berechtigungsmodell bei Autorisierung, bei eigener Vorteilsprüfung, bei verneinter Frage; ohne Modell; Prüfung ohne Auswertung | ein Eintrag je Modell ohne Regeln; sonst keiner (SPEC-123 a)) | `ObjectValidationTest`, `ObjectMutationRightsOrderTest` | je Quelle die Aufnahme entfernt |
| E3 | Abweisung wegen eigenen Vorteils nach Validierungen | Ereignis führt beide (SPEC-123 c)) | `ObjectMutationRightsOrderTest` | Stände nicht am Abweisungsziel |
| F1 | Auswertungsfehler | dessen Code, kein Rest, kein Ereignis (SPEC-461 Nr. 6) | `ObjectValidationTest` | Fehler als Zulassung gewertet |
| F2 | Stand mit falschem Digest | `RULE_PACKAGE_INTEGRITY_FAILED`, Ladeereignis (SPEC-041 i)) | `ObjectValidationTest` | Laden abgefangen |
| F3 | aktive Stände ohne Bindung | `PORT_NOT_CONFIGURED` | `ObjectValidationTest` | Prüfung der Bindung entfernt |
| G1 | ruhende Beziehung am gebundenen Ruhestand | Ablehnung aus der zweiten Sicht (SPEC-340 Nr. 3 d) (2)) | `ObjectValidationPlannedStateTest`, `ValidierungDurchstichTest` | Quelle in `ObjectValidations` bzw. in `Basiskomposition` nicht weitergereicht |
| G2 | Antwort für eine noch nicht bestehende Beziehung: Identität ausgetreten, gelöscht, aktiv, geplant, gesperrt, beurlaubt; `role_assignment`, `account_of`, andere verwaltete und unbekannte Art; `identity_responsible` mit ausgetretener Quelle bzw. ausgetretenem Ziel | wahr genau dort, wo der Teilnehmer danach einen Eintrag schreibt; unbekannte Art allein nach dem Eintrag (SPEC-340 Nr. 1, SPEC-341 Nr. 1 f)) | `DormancyTest`, Abgleich in `MutationParticipantTest` | allein Einträge zählen; `SECURITY_HOLD` zählt mit; Ausnahme für `account_of` entfernt; Quelle von `identity_responsible` zählt mit |
| G2b | mehrere Beziehungen an derselben Identität, eine mit Eintrag, eine ohne beteiligte Identität | je Aufruf und Identität eine Lesung des Lebenszyklus, sonst keine | `DormancyTest` | Lesung je Beziehung |
| G3 | Anlage, `addRelations` und `createRelation` mit erstmaliger Beziehung zu ausgetretener bzw. aktiver Identität; die Regel verlangt die Beziehung | `VALIDATION_RULE_REJECTED`, kein Rest, kein Ruheeintrag; mit aktiver Identität gelingt es (SPEC-461 Nr. 3 a), SPEC-340 Nr. 3 d) (2)) | `ValidierungDurchstichTest` | Bedingung aus G2 entfernt |
| G5 | ruhende Beziehung: Ablehnung allein in der ersten, allein in der zweiten, in keiner Sicht; Fehler in der zweiten nach Ablehnung in der ersten | genau ein Eintrag, mit der Regel bei Ablehnung in einer Sicht; sonst und bei Fehler ohne Treffer (SPEC-123, SPEC-340 Nr. 3 d)) | `ValidationReadsTest`, `ValidationRulesTest` | Eintrag je Durchlauf; nur der erste bzw. nur der zweite Durchlauf zählt; Treffer trotz Fehler |
| H1 | PostgreSQL, zwei Validierungspakete, ein Berechnungspaket, neuer Stand danach | REG-E2E-013 Objektteil: Stände je Ereignis, Befunde nach Paket und Regel, kein Rest, frühere Ereignisse unverändert | `ValidierungDurchstichTest` | Auswertung an der Bindung der Komposition abgeschaltet |
| PB-1 | aktives `REJECT` am Typ, das nicht zutrifft, davor und danach ein Stand ohne Validierung; je Befehlsart `CREATE_OBJECT`, `UPDATE_OBJECT`, `CREATE_RELATION`, `DELETE_RELATION`, `REPLACE_RELATION`; über `prepare` und über `execute` | `PORT_NOT_CONFIGURED`, kein Rest, kein Ereignis; im Prozess nach dem letzten Versuch `FAILED` | `ProcessValidationLockTest`, `ProcessValidationLockRelationTest`, `ValidierungDurchstichTest` | Aufruf fehlt im Objekt- bzw. im Relationshandler; allein der erste bzw. der letzte Stand zählt |
| PB-2 | allein eine Berechnungsregel am Typ; `REJECT` für einen anderen Typ, bei Relationsbefehlen auch für den Typ des Ziels | geschrieben | wie PB-1 | Sperre bei jedem aktiven Stand; Typ nicht verglichen; Typ des Ziels verglichen |
| PB-3 | Befehl ohne Wirkung am Typ mit `REJECT`, je Befehlsart mit solchem Ausgang | `NO_EFFECT` | wie PB-1, ohne PostgreSQL | Sperre vor der Entscheidung über die Wirkung |
| PB-4 | der Befehl von N gibt der auslösenden Person einen Vorteil, der von O ist ohne Wirkung; `REJECT` am Typ | N `OWN_ADVANTAGE_REJECTED` mit Ereignis, O `NO_EFFECT` (SPEC-401 Nr. 4 d)) | `ProcessValidationLockTest`, `ProcessValidationLockRelationTest` | Sperre vor der Prüfung auf eigene Vorteile |
| PB-5 | keine Bindung der Validierungen; aktiver Stand bzw. keiner | `PORT_NOT_CONFIGURED`; geschrieben | wie PB-4 | Prüfung der Bindung entfernt |

PB-1 bis PB-4 sind S1 bis S4 der Vorgabe des Architects, PB-5 ergänzt den Fall ohne Bindung. slice-696 ersetzt die
Sperre durch die Auswertung: PB-1 kehrt sich dann um, PB-2 bis PB-5 bleiben.

**Formprüfung:** `tools/repo/process-proof/` liest die Bedingung, den Endtyp, den Attributkontext und die Lesewege der
Validierung zusammen mit den Prozesslesungen aus slice-566 und der Prüfung aus slice-614. Grundlage der Auswahl ist die
[Freigabe R8](../../../reviews/2026-12-22-slice-302-formfortschreibung-nachschau-r8.md) des Operators vom 2026-12-22.
Der [Istnachweis R8](../../../reviews/2026-12-22-slice-302-formfortschreibung-istnachweis-r8.md) gilt für den Stand
vor dem Einarbeiten von `main`; die Körper von `RuleChecker` und `RulePackage` weichen jetzt davon ab. Das Review
bestätigt das neue Delta unabhängig.

**Läufe:** `make spec-abdeckung` und `make gates` auf dem Stand mit der Sperre am Prozessbefehl liefen ohne Stichprobe
(`STICHPROBE` als leere Liste): Jeder gültige Stempel zählt, keine Einheit fährt zusätzlich. Das ist eine Vorgabe des
Operators vom 2026-12-23; die Läufe davor zogen die Stichprobe.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Registrierter Objekt- und Relationswriter, Typregistratur und
Pfadlesung sind auf PostgreSQL aufrufbar. Die für diese Regeln benötigten Ausdrücke sind typgeprüft.
Die Zuordnung des öffentlichen Runtime-Nachweises in 304 ist freigegeben.

**Anschlüsse innerhalb des Slice:** slice-317 liegt auf `main`, der Objektschreibpfad ist frei; der Vergleich
pseudonymisierter Werte folgt mit slice-704. `ProcessKernel.kt`, `ProcessStandwahl.kt` und `ProcessCommandStep.kt`
ändert dieser Slice nicht; an den beiden Handlern der Prozessbefehle ändert er allein die Sperre.

**Rückführungen**

- `in-progress` → `next`: Ein für den Nachweis nötiger deklarierter Ausdruck braucht einen eigenen Träger.
- `in-progress` → `open`: Das aktive Paket oder der gemeinsame Writer sind im Produktaufbau nicht bindbar.

**Gemeinsam mit slice-650:** `ObjectProcessObjectCommands.kt`, `ObjectComponent.kt`, `Basiskomposition.kt` und
`soll.tsv` teilt dieser Slice mit slice-650, dazu den Vertrag von `EngineObjectWriter.kt`. Wer als Zweiter nach `main`
geht, liest das Delta neu, behält die Sperre am Ende von `prepare` und fährt die Fälle beider Slices samt PB-1 bis
PB-5.

## 5. Closure-Trigger

Der vollständige Objektschreibpfad samt PostgreSQL-Nachweis liegt auf `main`; ein Prozessbefehl auf einen Typ mit
aktivem `REJECT` endet ohne Wirkung mit `PORT_NOT_CONFIGURED`. Die Auswertung am Prozessbefehl baut slice-696. Der
Nachweis umfasst die Anbindung an die integrierte geschützte Writer-Wirkung von slice-317 und deren fachliche
Eindeutigkeitsstufe.
Der reguläre Nachweis belegt ihre tatsächliche Reihenfolge vor der synchronen Validierung.
Die gemeinsame Fachsemantik steht 304 zur Verfügung; die tatsächliche Writer-/Kompositionsintegration
und die Erhaltbelege der zuvor gebauten Pfade liegen vor. `make gates` und die nach SPEC-542 Anm. 10 Nr. 7
geschuldeten seriellen `make e2e-embedded` und `make keycloak-e2e-embedded` bestehen.
Unabhängiger Review und Verifikation sind verankert.

Der Vergleich pseudonymisierter Werte über Gleichheitsformen gehört nicht zu diesem Slice.
[slice-704](../open/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet die
Validierungen mit eigener DoD daran, nach slice-615 und slice-696; keiner von ihnen hält den Abschluss auf. Bis dahin
weist die Übergabe eine Validierung, die ein pseudonymisiertes Attribut über einen Relationspfad liest, mit
`RULE_PACKAGE_REJECTED` ab.

§7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine zugelassene Ausnahme könnte auch einen regulären Relationsentzug von der Prüfung befreien.
  **Ausgang:** entfallen. Eine Ausnahme für den Entzug gibt es in diesem Stand nicht: Am Objektport läuft jeder
  Relationsentzug durch die Auswertung (A2, Mutation V11 der Verifikation), und der Writer weist `NONE` ab.
- Eine abgewiesene Regel könnte ein bereits erzeugtes Ereignis oder eine Teilmutation zurücklassen.
  **Ausgang:** entfallen. A1 und H1 vergleichen nach der Abweisung Objekte, Historie, Beziehungen, Outbox, Aufträge,
  Ledger und Standurheber mit dem Stand davor, H1 auf PostgreSQL; es bleibt allein das Ereignis der Abweisung.
- Die Prüfung auf eigene Vorteile führt eine neu angelegte Beziehung als nicht ruhend
  (`ObjectMutationRights.plannedRelations`) und weist deshalb auch eine Anlage ab, aus der bis zur Bestätigung nichts
  Gewährendes folgt. Das ist strenger als nötig und ohne Austritt und Bestätigung im Produkt unschädlich. Die Lockerung
  kommt mit [slice-623](../open/slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) zusammen
  mit der Prüfung in `DormancyPort.confirm` (Befund F-3 des zweiten Reviews).
  **Ausgang:** eingetreten, übergeben an slice-623 (DoD und Zellen E-1 bis E-4, RU-8, RU-9). Die strengere Abweisung
  ist der gebaute Stand.
- Ohne Pfad vergleicht eine Validierung einen pseudonymisierten Wert allein mit sich selbst. Ohne Form unter einem
  lesbaren Schlüssel, bei nicht lesbarem `keys` und bei beschädigter Form endet sie bis slice-704 nicht mit einem Fehler
  (SPEC-238 Nr. 1 e) und f)); `REJECT` mit `ne(a, a)` lässt die Änderung dann zu.
  **Ausgang:** eingetreten, übergeben an slice-704 (Zelle R3). Die Lücke ist der gebaute Stand.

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

**Closure, 2026-12-23.** Aktive Validierungen weisen unzulässige Objekt- und Relationsbefehle am Objektport ab, mit
Regel und Pfad am Fehler und den ausgewerteten Ständen im Audit. Ein wirksamer Prozessbefehl auf einen solchen Typ endet
mit `PORT_NOT_CONFIGURED`.

- **Was hat funktioniert:** Der Kern ließ sich vor dem Anschluss für sich prüfen. Die Matrix des Anschlusses nannte je
  Zeile die rote Änderung am Code; die eigenen Mutationen der Verifikation fanden im Objektpfad keine Lücke.
- **Was ging anders als geplant:**
  - Die Auswertung am Prozessbefehl ist abgetrennt (slice-696); hier steht dafür die Sperre.
  - Zweites Review, F-1: Eine Beziehung, die ab ihrer Anlage ruht, zählte als nicht ruhend. Teilnehmer und Ruhenssicht
    benutzen jetzt dieselbe Bedingung (`7943abf46`).
  - F-2 dort: `evaluations` führte je Durchlauf einen Eintrag, jetzt je Regel einen (`7943abf46`).
  - V-1: Die DoD sagte die Ausnahme für den Entzug im Writer zu, die niemand baute. Der Satz ist auf das Gebaute
    begrenzt, slice-705 trägt den Rest (`af0352467`).
- **Berichte:** [Kern](../../../reviews/2026-12-23-slice-302-kern-review.md): 1 MEDIUM, 2 LOW, 2 INFO.
  [Schreibpfad](../../../reviews/2026-12-23-slice-302-schreibpfad-review.md) mit Nachschau: 3 MEDIUM, 1 LOW, 2 INFO,
  dann 2 LOW, 1 INFO; nicht blockierend. [Verifikation](../../../reviews/2026-12-23-slice-302-verifikation.md) mit
  Nachtrag:
  1 MEDIUM, 3 LOW, 2 INFO, alle behoben; Verdikt erfüllt.
  F-6 des zweiten Reviews (INFO) bleibt ohne Änderung: Außerhalb der Schreibbefehle erreicht `AuthorizationDenied` den
  Aufrufer mit Kennung und Version des Modells, ohne Attributwerte.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make test`, `make contract-test`, `make integration-test` | `4db46274b` | 0 |
  | `make gates` | `f0f8534c4` | 0 |
  | `make e2e-embedded` (257 Fälle, keiner übersprungen) | `f0f8534c4` | 0 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `f0f8534c4` | 0 |
  | `make spec-abdeckung`, nach dem letzten Merge von `main`: 0 Befunde, Matrix unverändert | `91b638f81` | 0 |
  | Prüfung von `make stempel-check` (`tools/repo/stempel.sh check`): keine Einheit ohne gültigen Stempel | `91b638f81` | 0 |

  Beide E2E-Targets sind geschuldet, weil der Slice Dateien unter `referenzanwendung/` ändert (`SPEC-542` Anm. 10
  Nr. 7). Sie gelten weiter: Seit `f0f8534c4` kamen allein Dateien unter `docs/` und `spec/` hinzu, auch mit dem Merge
  `91b638f81` (Nr. 6 b) dort). `4db46274b` und `f0f8534c4` unterscheiden sich in der Matrix und drei Stempeldateien.

  **Ausstehend:** `make gates` auf `main`, nach dem Merge und vor dem Push. Bringt `main` vorher eine Datei außerhalb
  der Ausnahme, laufen auch die E2E-Targets erneut.
- **Lerneintrag, benannte Spec-Lücke:** `SPEC-341` Nr. 1 f) sagte nicht, was `restricted` für eine Beziehung antwortet,
  die es noch nicht gibt, und `SPEC-123` nicht, ob zwei Durchläufe einer Validierung einen oder zwei Einträge ergeben.
  Beide Lücken zeigten sich erst am vorgesehenen Stand; `dfd931769` schließt sie. Ein Abgleich in
  `MutationParticipantTest` hält die Antwort vor der Änderung gegen die Ruheeinträge danach.
- **Beobachtungs-Register:** Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-302.md)
  (F-1 des Kerns, N-1),
  [Fall legt Fehler fest](../observations/BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest/evidence/slice-302.md)
  (F-2),
  [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-302.md) (V-1),
  [Fall hinter der präzisierten
  Spezifikation](../observations/BEO-ALL/fall-hinter-der-im-bau-praezisierten-spezifikation/evidence/slice-302.md)
  (V-2),
  [neuer Fall ohne Tag](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-302.md) (V-3),
  [Kotlin-Zeile über 120 Zeichen](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-302.md)
  (F-3, F-4, N-2) und
  [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-302.md) (V-5).
- **Folge-Slices:** [slice-696](../open/slice-696-validierungen-am-prozessbefehl-auswerten.md)
  (Prozessbefehl, auch N-3),
  [slice-704](../open/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) (Gleichheitsformen),
  [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) (Entzug im Writer),
  [slice-706](../open/slice-706-entzugswege-unter-validierungen-im-e2e-belegen.md) (E2E dazu). Bestehende Träger:
  slice-623 (eigene Vorteile bei ruhenden Beziehungen) und slice-569 (Attribut, das der Zieltyp nicht führt).
- **Risiken aus §6:** zwei entfallen, zwei eingetreten und übergeben; Begründung dort.

Die drei Paarungen prüft die nächste Wellen-Closure.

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
