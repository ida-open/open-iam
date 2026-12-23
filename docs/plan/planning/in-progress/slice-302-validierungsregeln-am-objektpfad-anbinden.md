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
- Den Vergleich pseudonymisierter Werte über Gleichheitsformen baut
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md);
  dieser Slice schließt `REJECT` daran an, einschließlich gesetzter Werte (SPEC-238 Nr. 1 c)).
- Die benötigten Ausdrucksfamilien folgen den Typ- und Auswertungsregeln aus SPEC-186 und SPEC-460.
  Dieser Slice belegt `REJECT` mit den bereits angebundenen Ausdrücken.
- [Slice 317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) liefert zuerst die
  tatsächliche Pseudonymbildung und Gleichheitsformbindung im gemeinsamen Writer am Objektport. Neue Werte über
  Prozessbefehle liefert [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md);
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
| `blf-model`: `RulePackage.kt`, `ManagedTypeIds.kt` (neu); `blf-model-tests`: `RejectRuleReaderTest.kt` (neu) | update / neu | Wirkung `REJECT` mit `when`; eine Quelle der verwalteten Typen. |
| `blf-rules`: `RuleChecker.kt`, `RejectRuleCheckerTest.kt` (neu), `PseudonymizedAttributeUseTest.kt` | update / neu | Typprüfung und Lesewege; Matrix aus slice-614 auch für `REJECT`. |
| `blf-catalog`: `TypeRules.kt`, `RejectRuleCatalogTest.kt` (neu) | update / neu | Quelle der verwalteten Typen; Übergabe und Aktivierung. |
| `blf-engine`: `RuleStands.kt`, `Evaluator.kt`, `RelationExpressionReads.kt`, `ValidationRules.kt` (neu), `ValidationReads.kt` (neu), `ValidationRulesTest.kt` (neu), `ValidationReadsTest.kt` (neu) | update / neu | Lesewege am Stand, Lesesichten, Auswertung, Fehlercode des fehlenden Pfads. |
| `blf-api`: `Errors.kt`, `Runtime.kt`, bestehende Fehler-/Ergebnisformen und zugehörige Fälle | update / Abgleich | Normierter Fehler mit strukturierten `RuleRejection`-Befunden; die Runtime-Signatur bleibt. |
| `blf-engine`: `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectRelationWriter.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`, `ObjectWriteBack.kt`, `ObjectDeletionCleanup.kt`, `ObjectMutationHooks.kt`, `ObjectTransactions.kt` | update / Abgleich | Gemeinsamer Schreib- und Transaktions-/Auditpfad für tatsächlich ausgeführte Befehle und normierte Prüfgrenzen. |
| `referenzanwendung`: `Basiskomposition.kt`, `BlfModelComposition.kt`, neuer PostgreSQL-Validierungsdurchstich; bestehende `RegistryObjectPortDurchstichTest.kt`, `MultiRelationPathDurchstichTest.kt`, `ProzessLadeauditDurchstichTest.kt` | update / neu | Produktbindung, Paketannahme, Schreib-/Prozesspfad, REG-E2E-013 Objektteil einschließlich historischem Audit, Abweisung und Rollback; bestehende Aufrufer erhalten. |
| `tools/repo/process-proof/`, `tools/repo/ports/signaturstand.txt`, `harness/README.md`, betroffene `harness/sensors/`, `docs/developer/spec-abdeckung.md` | update / Abgleich | Geänderte Produktformen fachlich prüfen und unabhängig belegen, tatsächlich erzeugter Signatur-/Sensor-/Matrixstand nach main-Abgleich. |

**Stand nach dem Einarbeiten von `main` (`e328a3b7f`, mit den Lieferungen 061, 315, 566, 614, 639 und 640):**
Paketmodell, Regelprüfer und Validierungskern sind gebaut und getestet. Der Kern hat noch keinen Aufrufer im
Schreibpfad; ein aktiver Stand mit `REJECT` weist bis dahin keine Änderung ab. Deshalb geht der Slice erst mit dem
Anschluss nach `main`.

| Teil | Stand | Wartet auf |
|---|---|---|
| Lesen der Wirkung `REJECT` mit `when` und Relationspfaden | gebaut | — |
| Typprüfung: verwalteter Typ, berechnetes Attribut, boolesches Ergebnis, pseudonymisierte Attribute | gebaut | — |
| Lesewege je Validierung am geladenen Stand (`LoadedStand.validationReads`) | gebaut | — |
| Lesesichten mit und ohne ruhende Beziehungen (`ValidationReads`), Auswertung (`ValidationRules`) | gebaut | — |
| `VALIDATION_RULE_REJECTED` mit `RuleRejection`-Befunden | offen | erster Verbraucher: Schreibpfad |
| Anlage, Änderung, Relation, Rückschreibung, Entzug, Löschung; Audit, Ladeaudit, PostgreSQL-Fall, REG-E2E-013 | offen | slice-317 |
| Vergleich pseudonymisierter Werte über Gleichheitsformen und Aufheben der Pfadsperre für `REJECT` | offen | [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| Prozessbefehl | offen | slice-617 und slice-650 |

**Anschluss an den Schreibpfad:** Die Regeln laufen nach Pseudonymisierung und Eindeutigkeit am vorgesehenen Stand
(SPEC-440 Nr. 5 j), SPEC-235 Nr. 4, SPEC-253 Nr. 6). `ValidationReads` liest Objekte und Beziehungen aus der Sicht,
die der Aufrufer übergibt; der Writer übergibt den vorgesehenen Stand. Der Beobachter `onEvaluation` geht an das Audit,
auch wenn eine spätere Auswertung scheitert (SPEC-123). Die Fälle dieses Teils plant §3 vor dem Anschluss in einer
eigenen Matrix.

**Pseudonymisierte Attribute:** Für `REJECT` gilt dieselbe Prüfung wie für `DECIDE` und berechnete Attribute
(slice-614). Der Relationspfad zu einem pseudonymisierten Attribut bleibt gesperrt, obwohl SPEC-238 Nr. 1 b) ihn
zulässt: Ohne den Vergleich aus slice-615 vergliche die Engine gespeicherte Formen.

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

**Formprüfung:** `tools/repo/process-proof/` liest die Bedingung, den Endtyp, den Attributkontext und die Lesewege der
Validierung zusammen mit den Prozesslesungen aus slice-566 und der Prüfung aus slice-614. Grundlage der Auswahl ist die
[Freigabe R8](../../../reviews/2026-12-22-slice-302-formfortschreibung-nachschau-r8.md) des Operators vom 2026-12-22.
Der [Istnachweis R8](../../../reviews/2026-12-22-slice-302-formfortschreibung-istnachweis-r8.md) gilt für den Stand
vor dem Einarbeiten von `main`; die Körper von `RuleChecker` und `RulePackage` weichen jetzt davon ab. Das Review
bestätigt das neue Delta unabhängig.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Registrierter Objekt- und Relationswriter, Typregistratur und
Pfadlesung sind auf PostgreSQL aufrufbar. Die für diese Regeln benötigten Ausdrücke sind typgeprüft.
Die Zuordnung des öffentlichen Runtime-Nachweises in 304 ist freigegeben.

**Anschlüsse innerhalb des Slice:** Der Objektschreibpfad folgt, sobald slice-317 auf `main` liegt; der Vergleich
pseudonymisierter Werte folgt auf slice-615; der Prozessbefehl folgt auf slice-617 und slice-650. Bis dahin ändert
dieser Slice weder `ProcessKernel.kt` noch `ProcessStandwahl.kt`, `ProcessCommandStep.kt` oder
`ObjectProcessObjectCommands.kt`.

**Rückführungen**

- `in-progress` → `next`: Ein für den Nachweis nötiger deklarierter Ausdruck braucht einen eigenen Träger.
- `in-progress` → `open`: Das aktive Paket oder der gemeinsame Writer sind im Produktaufbau nicht bindbar.

**Gemeinsam mit slice-650:** `EngineObjectWriter.kt`, `Basiskomposition.kt` und `soll.tsv` teilt dieser Slice mit
slice-650; wer als Zweiter nach `main` geht, liest das Delta neu und fährt die Fälle beider Slices.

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
