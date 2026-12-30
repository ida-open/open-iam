# Slice slice-704: Validierungen über Gleichheitsformen vergleichen, auch über Relationspfade

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln, c)) ·
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 1, 2, 4, 5 und 6)

**Berührte Spec-Stellen:** `SPEC-238` Nr. 1 a) bis f) · `SPEC-461` Nr. 3 a), b), d) und f), Nr. 6 · `SPEC-235` Nr. 4 und
Nr. 7 b) · `SPEC-237` Nr. 4 · `SPEC-340` Nr. 3 d) · `SPEC-388` Nr. 1 b) · `SPEC-401` Nr. 4 a) (2) und d) — gelesen,
nicht geändert.

**Verantwortlich:** Codex (slice-704)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25 und 2026-12-29 (Codex, Planner).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Validierung vergleicht pseudonymisierte Werte richtig: zwischen zwei Objekten, über einen
Schlüsselwechsel und mit dem Wert, den die Änderung gerade setzt. Eine Regel wie „eine Beziehung zwischen zwei Objekten
mit gleicher Personalnummer ist unzulässig“ wird damit angenommen und wirkt, am Objektbefehl und am Befehl eines
Prozesses.

**Bindung:** Der Regelprüfer lässt die einfachen Pfade für die erlaubten Verwendungen zu. Die Validierung prüft
auch beim Vergleich eines stabilen Pseudonyms mit sich selbst, ob es einen lesbaren Schlüssel gibt. Der Vergleich
nutzt die Formen der geplanten Änderung oder liest die gespeicherten Formen mit der Sicht der Auswertung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Entzug über `ObjectWriter` mit `validations = NONE`. Der Writer lässt im vorliegenden Stand nur
  `APPLY` zu. [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) führt den Entzug ein und
  belegt in N1 (c) beide Vergleichsfehler. R6 hier prüft das gewöhnliche Entfernen über `deleteRelation`.
- Kein neuer Vergleich — er steht seit
  [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) an
  einer Stelle;
  dieser Slice bindet ihn an die Validierungen und gibt ihm die Formen gesetzter Werte.
- Keine Auswertung an sich, am Objektbefehl oder am Prozessbefehl —
  [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) bauen sie.
- Kein `validate` und `evaluate` mit vorgegebenen Werten —
  [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
  benutzt die Bindung aus diesem Slice.
- Kein `when` von `DECIDE` und keine Prozessfelder —
  [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
- Keine ungezählte Wiederholung bei einem Ausfall im Prozess —
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Übergabe:** Im `when` von `REJECT` sind `exists`, `isNull` und `eq`/`ne` desselben pseudonymisierten Attributs
      auch über Relationspfade zulässig; jede andere Verwendung bleibt abgewiesen (T1, T2).
- [x] **Objektbefehle:** Validierungen vergleichen über Gleichheitsformen, für einen gesetzten Wert mit den Formen der
      Änderung. Ein nicht entscheidbarer Vergleich ist `EVALUATION_ERROR`, ein Ausfall `PSEUDONYMIZATION_UNAVAILABLE`,
      beides ohne Mutation, auch bei `deleteRelation` (R1 bis R8, C1, C2).
- [x] **Prozessbefehle:** Dasselbe gilt für beide Kandidaten eines Prozessbefehls (B1 bis B3).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Die Nachweise zur Zusammenführung aus §4 stehen auf dem gemeinsamen Stand in §7 des jeweils späteren Slice.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Sperre des Pfads im `when` von `REJECT` durch die Prüfung aus [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) ersetzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectValidations.kt`, `ValidationReads.kt`, `ValidationRules.kt` | update | Vergleich aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) binden; Formen der gesetzten Werte; eine Sicht für beide Lesesichten |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` und `ObjectProcessObjectCommands.kt` | update | `afterEqualityForms` der geplanten Änderung an `CommandValidation` für das jeweilige Objekt |
| `ProtectedEquality.kt`, `ProcessStepEvaluation.kt` (`blf-engine`) | update | Formen des geplanten Objekts vor der gespeicherten Sicht, dieselbe Sicht für Felder und Validierungen aller Kandidaten im Prozess |
| `ValidationReadsTest.kt` | update | die Sicht für Vergleiche an die vorbereiteten Lesungen geben |
| `ObjectProcessRelationCommands.kt` | prüfen | `validation.read` mit geplantem Relationsstand und gespeicherten Objektwerten, ohne gesetzte Formen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | `policySources.evaluation` an `ObjectValidations`, `identity?.dormancy` bleibt gebunden |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelComposition.kt` | prüfen | Kein Typ mit pseudonymisiertem Attribut; bleibt voraussichtlich unverändert. |
| `PseudonymizedAttributeUseTest.kt` (`blf-rules`) | update | T1, T2; Zelle C4 aus [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und der Teil `REJECT` von U5 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) wechseln |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/` (`ProtectedValidationTest.kt`, `ObjectValidationFixture.kt`, `ProcessValidationFixture.kt`) | neu / update | R1, R2 (f) bei Anlage, R3 bis R8 und B3 am Handler, Quelle und Schema für das geschützte Attribut |
| `ObjectPseudonymWorld.kt`, `ProcessPseudonymWorld.kt` in `blf-testing` | update | den Typ der Probe wählen, weil `account` als verwalteter Typ keine Validierung trägt |
| `ProtectedValidationWriteTest.kt` in `blf-testing` | neu | R2 und B1 mit den gebundenen Schlüsseln, dem Tresor und dem Speicher aus `ObjectPseudonymWorld` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/` (`ProcessValidationKernelWorld.kt`, `ProcessValidationStepTest.kt`) | update | B2 und B3 am Prozesskern mit den echten Handlern wie W4 und W5 aus slice-696 |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` (`GeschuetzteBerechnungTest.kt`) | update | C1, C2 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ValidierungDurchstichTest.kt` | update | R1 bis R3 und B1 mit PostgreSQL |
| `tools/repo/process-proof/soll.tsv` | update | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/regelpakete.md` | update | Vergleiche in Validierungen, Fehler nach der Vernichtung eines Schlüssels |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PseudonymizedAttributeUseTest` „der Vergleich am Pfad bleibt in Validierungen gesperrt“ | `PseudonymizedAttributeUseTest` „Validierungen lesen geschuetzte Einzelwerte entlang der genannten Pfade“ | Ziel hält alles |

Der Fall prüft den Vergleich zwischen einem Wert auf dem Pfad und dem unmittelbar gelesenen Wert desselben Attributs.
Nach `SPEC-238` Nr. 1 und der Bindung an die geschützte Auswertung gilt Annahme mit beiden Lesungen (T1).
T2 hält die übrigen Verbote.

**Gelesen wurden** außerdem die Anforderungen an die Ausgabe aus `SPEC-235` Nr. 5, der Leseweg aus `SPEC-388` Nr. 7 b),
die Lesungen der Validierungen aus `SPEC-402` Nr. 7 und die Grenzen der Transaktion aus `SPEC-441` Nr. 2 b).
Die Regelfelder und die Validierung an einem Prozessbefehl teilen sich `ProcessEqualityViews` im selben `work`.
Die Formen der Mutation gelten je Kandidat, die Sicht für gespeicherte Werte bleibt gemeinsam.
Am Objektport gibt `EngineObjectWriter.plan` die neuen Formen bei geänderter Form und bei Anlage mit.
Unveränderte Formen liest die Validierung aus der Sicht. `BlfModelComposition` führt keinen betroffenen Typ.
Bei der Anlage liest `ObjectRelationWriter.targetRead` das Ziel vor dem Schreiben des neuen Objekts. Der Port weist
eine Beziehung zur frischen Kennung mit `RELATION_INVALID` ab. R2 (f) prüft diese Grenze am Port und die Rückkehr
zur neuen Kennung direkt an `ObjectValidations.check` mit dem geplanten Objekt und der geplanten Beziehung.
Bei der Änderung prüft R2 (f) die Rückkehr über eine bestehende Beziehung am Port.

**Paralleler Schnitt** (Plan und Diff ab dem gemeinsamen Vorgänger mit `main`):

- [slice-563](../done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) ergänzt in
  `ObjectValidations.kt` allein `is StandKey.Protection -> false` bei `ReadValidations.ofObject`. Beide Prozesshandler
  behalten seine Schutzlagen an `checks.guarded` und der Relationsbefehl seine Sperre am Quelltyp. Hier ändert sich
  die Übergabe an `validation.read`. `ProcessCommandChecks.kt` bleibt bei slice-563. In beiden Fixtures bleiben
  `resourceType`, der Vorgabewert `article` und die Fälle für `identity` erhalten.
- [slice-738](../done/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) prüft in
  `RuleChecker.kt` die Prozessauslöser, dieser Slice die Ausdrücke von `REJECT` (`Use.VALIDATION`).
- In `Basiskomposition.kt` bindet dieser Slice allein die Quelle der Validierungen. Quelltyp am Identitätswächter und
  Objektspeicher am Zugriffsteilnehmer gehören zu slice-563, `PROZESS_DEKLARATIONEN` zu slice-738 und die Erfassung
  der Abweisungen am Aussteller zu slice-745.

**Zustandsraum:** Herkunft jedes verglichenen Werts (gespeichert, gesetzt, fehlt) × Art (`DETERMINISTIC`, `TOKENIZED`) ×
Formen (gemeinsamer lesbarer Schlüssel, keiner, `keys` fällt aus) × Lage (dasselbe Objekt, über Pfad) × Befehl (Anlage,
Änderung, Beziehung anlegen oder entfernen, Prozessbefehl). Rangfolge: fehlender Wert vor
Ausfall und Fehler.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | Zellen U1 und U2 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) im `when` von `REJECT` | angenommen, Lesewege im Stand | Unit | Sperre bleibt; Pfadlesung nicht aufgenommen |
| T2 | Zellen U3 und U4 dort; berechnetes Attribut neben dem zulässigen Vergleich | `RULE_PACKAGE_REJECTED` mit `ruleId` und Ausdruckspfad | Unit | für `REJECT` entfällt jede Prüfung; Prüfung auf berechnete Attribute übersprungen |
| R1 | Beziehung anlegen, `eq` zwischen Quelle und Ziel, beide Werte gespeichert: gleicher Klartext unter zwei Schlüsseln mit gemeinsamem lesbarem; verschiedener; eigener Lauf: Beziehung entfernen | `VALIDATION_RULE_REJECTED`, nichts geschrieben; geschrieben | Unit; E2E | Vergleich der Form im Objektzustand |
| R2 | Gesetzter Wert, `eq` gegen ein Objekt am Pfad: (a) Anlage; (b) Änderung von ungleich zu gleich und umgekehrt; (c) dasselbe mit `TOKENIZED`; (d) `eq(a, a)` am gesetzten Wert, dessen vorheriger Schlüssel vernichtet ist; (e) der gesetzte Wert hat denselben Klartext wie der gespeicherte, unter demselben und unter einem neuen aktiven Schlüssel; (f) der Pfad führt zum geänderten Objekt zurück, bei Anlage und Änderung | der neue Wert entscheidet; (d) wahr; (e) derselbe Ausgang wie bei unverändertem Wert; (f) wie (d): beide Seiten tragen den gesetzten Wert, `eq` ist wahr | Unit; E2E für (a), (b) | Formen des gespeicherten Werts; angelegtes Objekt in der Datenhaltung gesucht (`CONFLICT`); (d) Formen unter dem alten Schlüssel; (e) ohne Eintrag in `afterEqualityForms` gilt der Wert als formlos; (f) Formen am Pfadende stets aus der Datenhaltung |
| R3 | Nicht entscheidbar bei unverändertem Wert: (a) kein gemeinsamer lesbarer Schlüssel; (b) `ne(a, a)` ohne lesbare Form, die Änderung setzt ein anderes Attribut; (c) `D1` neben `T1` | `EVALUATION_ERROR`, keine Version, kein Ereignis der Änderung, kein Auftrag | Unit; E2E für (a), (b) | „ungleich“ statt Fehler; (b) dieselbe Position gilt ohne Form als gleich, die Änderung wird geschrieben |
| R4 | `keys` fällt aus: (a) Beziehung anlegen unter `eq`; (b) dieselbe Beziehung unter einer Validierung ohne Vergleich; (c) `TOKENIZED` gegen `TOKENIZED`; danach behoben | (a) `PSEUDONYMIZATION_UNAVAILABLE`, nichts geschrieben, danach gelingt sie; (b) und (c) ausgewertet | Unit | `POLICY_UNAVAILABLE` durchgereicht; Formen vorab gelesen |
| R5 | Ein Wert fehlt, mit und ohne Ausfall von `keys` | `VALIDATION_RULE_REJECTED` nach `SPEC-461` Nr. 3 b), keine Lesung der Formen | Unit | Fehler des Vergleichs geht vor; fehlend gilt als „nicht verletzt“ |
| R6 | `deleteRelation` mit `APPLY`, `ne(a, a)` am verbleibenden Objekt. (a) Keine Form unter einem lesbaren Schlüssel, (b) `keys` ausgefallen, (c) Form lesbar | Formenquelle in jedem Fall erreicht, (a) `EVALUATION_ERROR` und (b) `PSEUDONYMIZATION_UNAVAILABLE` ohne Entfernung, (c) entfernt | Unit | Validierung übersprungen oder Fehler ignoriert |
| R7 | Pfad mit ruhender Beziehung, zwei Lesesichten; mehrere Validierungen in einem `work`; aufzeichnende Quelle | jede Sicht vergleicht ihr Objekt; höchstens eine Sicht der Quelle, allein `valueEqualityForms`, Mandant und Transaktion der Änderung | Unit | zweite Lesesicht vergleicht die Form; Sicht je Validierung |
| R8 | Audit, Fehler und Log bei Abweisung, R3 und R4 | weder Form noch `keyId` noch Klartext | Unit | Form in der Meldung |
| C1 | gebaute Basiskomposition, ohne und mit `blf-policy`: Schlüssel vernichtet, Formen gespeichert, `REJECT` mit `eq` über einen Pfad; Gegenprobe im selben Aufbau mit lesbarem Schlüssel | `EVALUATION_ERROR`; Gegenprobe: `VALIDATION_RULE_REJECTED` bei gleichem, geschrieben bei verschiedenem Klartext | Unit (`make test`) | Quelle ohne Dekorator oder gar nicht gebunden |
| C2 | gebaute Basiskomposition ohne `blf-policy`, Typen allein mit `TOKENIZED`, ohne Quelle: `REJECT` mit `eq` über einen Pfad | abgewiesen bei gleicher, geschrieben bei verschiedener Form | Unit (`make test`) | Validierung verlangt die Quelle bei jedem Vergleich |
| B1 | `CREATE_OBJECT`, `UPDATE_OBJECT` und `CREATE_RELATION` eines Prozesses mit R1 und R2 (a), (b) | wie am Objektbefehl; Verletzung ist `CommandRejected` ohne Teilzustand | Unit; E2E für `UPDATE_OBJECT` | Prozessweg vergleicht die Form; Formen des gespeicherten Werts |
| B2 | Rückgriff auf O, dessen Wert aus gespeicherten Eingaben entsteht; N und O setzen verschiedene Werte | O wird mit den Formen seines Werts ausgewertet | Unit | O mit den Formen von N |
| B3 | Objekt- und Relationsbefehl, N mit nicht entscheidbarem Vergleich (R3) oder Ausfall beim Vergleich (R4), jeweils mit und ohne eigenen Vorteil, mit und ohne abweisenden Wächter | Wächterabweisung geht vor. Ohne Abweisung führt R3 bei eigenem Vorteil zu O, R4 zu `PSEUDONYMIZATION_UNAVAILABLE` vor der Vorteilsprüfung ohne Rückgriff. Ohne Vorteil gilt bei R3 `EVALUATION_ERROR` | Unit | Meldung beim Lesen vor den Wächtern, Fehler vor Vorteilsprüfung bei R3 oder Rückgriff bei R4 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-238` Nr. 1 Satz 1: zulässige Formen über Pfade; jede andere abgewiesen | T1; T2 |
| Satz 2: gleich, ungleich, nicht entscheidbar | R1, R3 |
| „Zwei Formen `T1` sind genau bei gleicher Form gleich“ | R2 (c), R4 (c) |
| a) Leseweg, eine Sicht, Mandant, Transaktion | R7, C1, C2 |
| b) nur genannte Werte, nichts in der Ausgabe | R7, R8; fremder Mandant: gemeinsamer Vergleich, Pfade bleiben im Mandanten |
| b) Leserechte und `pseudonym.query` des Aufrufs | Ausnahme: gilt für `validate` und `evaluate` — [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) Satz 1: gesetzter Wert mit den Formen der Mutation | R2, B1, B2 |
| c) Satz 2: Wert aus `validate` oder `change` | Ausnahme: [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) Satz 3: Wert auf der Ereignisgrundlage aus gespeicherten Eingaben | Ausnahme: [slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) (O6, O14) |
| d) Formen des gelesenen Werts | R1; frühere Version mit [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| e) nicht entscheidbar, auch an derselben Position; fehlender Wert geht vor | R3, R5 |
| f) Ausfall ohne Schreibung; erst beim Vergleich; Fehler der Datenhaltung und Grenzen | R4; V8 und S2 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| `SPEC-461` Nr. 3 a) und b): Anlage, Änderung, Beziehung; weist ab bei wahr und fehlend; ruhende Beziehung | R1, R2, R5; R7 |
| `SPEC-461` Nr. 3 d): Das gewöhnliche Entfernen bleibt geprüft | R6. Entzug mit `NONE` bei beiden Vergleichsfehlern in N1 (c) von [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) |
| `SPEC-461` Nr. 3 f): kein berechnetes Attribut | T2 |
| `SPEC-388` Nr. 1 b): Wert mit gleicher Form gilt nicht als gesetzt | R2 (e) |
| `SPEC-235` Nr. 4: Validierung nach Pseudonymisierung und Eindeutigkeit | bestehender Fall aus [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md); R2 |
| `SPEC-401` Nr. 4 d) und L14 aus slice-561, W4 und W5 aus slice-696 | B2, B3. Für B2 liefert eine gewöhnliche Eingabe je Kandidat den zu setzenden Wert, die Validierung prüft dessen Formen |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, a-check und Start | Bestand [slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md), Q5 (`make architecture-check`, `make architecture-fixtures`) und Q1a bis Q3 (Unit) |
| Gebaute Komposition, Engine-Tests zu Werten, Sicht und Ausfall | Unit C1, R1 bis R4, R7 und V8 aus slice-615 |
| Frühere Version und Ausfall im Prozesskern | Unit P1 und P2 aus slice-635 und [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) |
| Port-Contract-Fixtures | Vertrag und Integration `PDS-CT-07` aus [slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) |
| E2E der Fitness Function und Regelteil von `PSEUDO-E2E-005` | [slice-636](../done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) E1 bis E7, darunter `PSEUDO-E2E-011`, `PSEUDO-E2E-014` und `PSEUDO-E2E-023` |
| DoD Übergabe / Objektbefehle / Prozessbefehle | T1, T2 / R1 bis R8, C1, C2 / B1 bis B3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach
slice-615 und slice-434. Es liegen in `done/`:

- [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md), der
  den Vergleich
      baut,
- [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md), der die Auswertung am Objektbefehl
      baut,
- [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md), der sie am Prozessbefehl baut:
  Beide Wege
  bekommen den Vergleich in einem Zug, und beide Slices ändern `ObjectValidations.kt`.

[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
`main`. [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) liegt in `done/`.
Die Sperre für parallele Änderungen an `read` aus dem [Planreview](../../../reviews/2026-12-25-slice-704-plan-review.md)
bleibt bestehen. Kein anderer laufender Slice beansprucht `ObjectComponent.kt` oder `ObjectValidations.kt` mit
Ausnahme des in §3 abgegrenzten Falls in `ofObject` für slice-563. Vor dem Start sind die laufenden Pläne (§3) und die
Änderungen in deren Zweigen samt Arbeitsbaum dagegen geprüft und das unabhängige Planreview bestätigt den Schnitt.
Bei einer Überschneidung außerhalb des Schnitts bleibt die betroffene Stelle bis zur Klärung beim ersten Lauf.

**Zusammenführung:** Jeder Lauf arbeitet in eigenem Zweig und Arbeitsbaum. Wer jeweils später nach `main` geht,
übernimmt zuvor den aktuellen Hauptzweig und prüft auf dem gemeinsamen Stand vor dem Merge:

- Alle einschlägigen Bindungen aus §3 und die Fälle der Fixtures bleiben erhalten. Hinweise in `regelpakete.md`
  und Sensoren zusammenführen, `make spec-abdeckung` erneut ausführen und die Sollform anhand der Änderungen aus
  `make process-proof-check` für beide JDKs prüfen und neu bilden. Stempel schreiben allein die zuständigen Läufe.
- `make test` belegt T1/T2, R1 bis R8, C1/C2 und B1 bis B3 mit L14, W4 und W5, zusammen mit den Unit-Fällen
  zu den Schutzlagen von slice-563 bzw. den Framework-Auslösern von slice-738, sobald die jeweiligen Änderungen
  enthalten sind. Mit slice-563 zusätzlich B3 an beiden Handlern mit U allein aus `Protection`.
  Ein Wächter, der bei U abweist, geht dem Ausfall vor. Ohne diesen Wächter geht der Ausfall dem eigenen Vorteil
  vor. Bei R3 gilt `OWN_ADVANTAGE_REJECTED`. Die Gegenprobe ohne U im Schutzstand ergibt bei R3
  `EVALUATION_ERROR`. §7 nennt den Test oder die Probe mit Gegenprobe.
  `make process-proof-check` und `make gates` sind grün.
- Die Closure fährt alle E2E-Targets nach `SPEC-542` Anm. 10 Nr. 7 auf diesem Stand. `make e2e-embedded` enthält
  die E2E-Anteile von R1 bis R3 und B1 sowie bei gemeinsamer Lieferung die von P1 und P5 aus slice-563 bzw.
  F2 und F8 aus slice-738. §7 nennt den geprüften Stand und die Ergebnisse. Der zusätzliche Lauf vor Review bleibt.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-636](../done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) und
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) beginnen und bevor
`wave-004-kern` schließt,
damit vor dem ersten Release (`wave-008-release`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): B1 bis B3 gehen in einen eigenen Slice mit derselben Bindung nach außen. Die Sperre
  der Pfade fällt erst mit ihm, sonst vergliche der Prozessbefehl gespeicherte Formen.
- `in-progress` → `open` (blockiert): Ein Vergleich braucht Formen, die weder die geplante Änderung noch die
  Datenhaltung führt; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Schlüsselvernichtung kann die nächste Änderung bei einem Selbstvergleich mit `EVALUATION_ERROR`
  beenden. **Ausgang entfallen.** Ohne lesbare Form verlangt `SPEC-238` Nr. 1 e) genau diesen Fehler. R3
  belegt ihn ohne Schreibwirkung. Die [Anleitung](../../../user/regelpakete.md) nennt die Folge.
- Eine zusätzliche Lesung der Formen je verglichenem Objekt kann das Schreiben verlangsamen.
  **Ausgang weiter offen.** R7 belegt die gemeinsame Sicht. Die Dauer der Lesungen bleibt ungemessen
  ([Beleg](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-704.md)).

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

**Abschluss am 29.12.2026.** Die [Verifikation](../../../reviews/2026-12-29-slice-704-verifikation.md)
bestätigt die drei Lieferpunkte. T1 und T2 belegen die erlaubten Einzelpfade und die Abweisung der übrigen
Verwendungen. R1 bis R8 und C1/C2 prüfen Objektbefehle und die Bindung der Formenquelle, B1 bis B3 die
Prozessbefehle mit den Werten des jeweiligen Kandidaten.

**Was hat funktioniert.** Beim Rückweg zum geänderten Objekt entscheidet der gesetzte Wert. An der Anlage
weist der Port die Beziehung zur neuen Kennung schon mit `RELATION_INVALID` ab. R2 (f) erreicht den Rückweg
für diesen Fall direkt an `ObjectValidations.check`. Bei der Änderung führt eine bestehende Beziehung über
den Port zurück. Die Proben ohne geplante Formen und ohne gemeinsamen Vergleich in beiden Lesesichten
scheiterten. Der zusätzliche Lauf von `make e2e-embedded` vor dem Review bestand auf `93f6abbbc`
mit 403 Fällen und Exit 0.

**Validierung.** Der [Validator](../../../reviews/2026-12-29-slice-704-validierung.md) bestätigt den Nutzen
für Regelverantwortliche und Anwender der Befehle. Mit gemeinsamem lesbarem Schlüssel gilt die Regel auch
über den Schlüsselwechsel. Fehlt er, scheitert der Vergleich ohne Schreibwirkung. Die
[Anleitung](../../../user/regelpakete.md) erklärt diese Grenze. Eine persönliche Nutzerabnahme ist damit nicht belegt.

**Was ging anders als geplant.** Der [Review](../../../reviews/2026-12-29-slice-704.md) fand in R3 und R5
zu weit reichende Angaben. Beim Durchstich fehlte die Zuordnung zum Schlüsselwechsel. Die
[Nachschau](../../../reviews/2026-12-29-slice-704-nachschau.md) bestätigt die Korrekturen F-1 bis F-3.

**Steering-Loop-Eintrag — geschärfte Prüfung.** Für jeden Teil eines Vergleichsfalls die Eingaben und die
zugehörige Prüfung im selben Test suchen. In R3 belegt der Vergleich zweier Objekte keinen Selbstvergleich.
In R5 belegt die Zahl der geöffneten Sichten keine Geheimhaltung im Fehlertext. Den Durchstich zusätzlich
in der Fallliste unter der Teilzusage zum Schlüsselwechsel suchen. Die Formprüfung erkennt weder einen
inhaltlich zu weiten noch einen fehlenden Tag.

**Risiken und Träger.** §6 nennt beide Ausgänge. Den Entzug mit `NONE` bei beiden Vergleichsfehlern prüft
[slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) in N1 (c). Vorgegebene Werte
bei `validate` und `evaluate` sowie Leserechte und `pseudonym.query` trägt
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) mit E4, E9 und P1 bis P4.
Die vollständigen Szenarien einschließlich E2 zum Schlüsselwechsel und E3 zum Ausfall der Schlüsselquelle
trägt [slice-636](../done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).

**Beobachtungs-Register.** Die Wellen-Closure von `wave-004-kern` prüft die drei Paarungen, die Einträge
über der Schwelle und wegen 1784 s Gesamtlaufzeit ohne Wartezeit erneut T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

- F-1, `BEO-ALL/kommentar-beschreibt-nicht-den-code`
  ([Beleg](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-704.md))
- F-2, `BEO-ALL/neuer-fall-ohne-tag`
  ([Beleg](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-704.md))
- F-3, `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`
  ([Beleg](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-704.md))
- §6, `BEO-ALL/aufwand-der-formen-je-wert-ungemessen`
  ([Beleg](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-704.md))
- T3, `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`
  ([Beleg](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-704.md))

### Zusammenführung nach §4

Der [Review der Zusammenführung](../../../reviews/2026-12-29-slice-704-verbund-review.md)
und die [ergänzende Verifikation](../../../reviews/2026-12-29-slice-704-verbund-verifikation.md)
betreffen den gemeinsamen Stand mit slice-563, slice-738 und slice-745. Beide Handler behalten
die Schutzlagen, die Fixtures den Quelltyp mit Vorgabe `article` und die optionale Quelle.
Die Komposition bindet die Auswertung mit den ruhenden Beziehungen, die Prozessdeklarationen und
die Abweisungen am Aussteller. Auch die Hinweise in der Anleitung und die Sensoren sind zusammengeführt.

B3 in `ProtectedValidationTest` führt U für `UPDATE_OBJECT` und `CREATE_RELATION` allein über
`Protection` ein. Die Abweisung des Wächters geht vor. Ohne Abweisung führt R4 bereits vor der
Vorteilsprüfung zu `PSEUDONYMIZATION_UNAVAILABLE`. Bei R3 entscheidet der eigene Vorteil mit
`OWN_ADVANTAGE_REJECTED`, mit V anstelle von U gilt `EVALUATION_ERROR`. Das Entfernen der Schutzlage
an jeweils einem Handler färbte genau diesen Fall rot.

`make test` belegt auf JDK 21 und 25 je 77 bestandene Fälle der zehn betroffenen Klassen, darunter L14,
W4, W5, T1/T2, R1 bis R8, C1/C2, B1 bis B3, Schutzlagen und Framework-Auslöser. Die Änderungen an
`RuleChecker.attributeValueType` und am Konstruktor der Basiskomposition sind je JDK abgeglichen.
`make process-proof-check` bestätigte je 3956 Formen einschließlich der jeweiligen Zusatzform.

Auf `b00cc3d92` bestanden `make test`, `make contract-test` mit 626 Fällen, `make integration-test`,
`make spec-abdeckung` mit 4705 Fällen mit Kennung, `make stempel-check`, `make process-proof-check`
und `make gates`. Alle fünf Integrations- und Generatoreinheiten haben gültige Stempel. Der geprüfte
Baum entspricht nach Übernahme der Matrix und Stempel `899f98441`. Die Übernahme von `3b595b73d`
in `d74bd00bd` ändert gegenüber diesem Baum ausschließlich Markdown unter `docs/`. Matrix und
Stempel sind identisch. Damit gilt die Ausnahme in `SPEC-542` Anm. 10 Nr. 6 b).
Auf `d74bd00bd` bestanden auch `make docs-check-host` und `make stempel-check` mit gültigen Stempeln.

### Abschlussläufe

Nach [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) liefen beide
Targets nacheinander auf dem sauberen Stand.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `899f98441` | 0 | 418 | 324,502 s | 1609 s |
| `make keycloak-e2e-embedded` | `899f98441` | 0 | 15 | 0,428 s | 175 s |

Alle Fälle des Stands von slice-738 blieben grün. Der Fall zum Schlüsselwechsel kam hinzu.
`ValidierungDurchstichTest` belegt R1, R2 (a, b), R3 (a, b) und B1 für `UPDATE_OBJECT`.
`GuardStandPostgresTest` und `RelationStandPostgresTest` enthalten P1 und P5 aus slice-563,
`ArchivwiederanwendungPostgresTest` F2 und F8 aus slice-738.

Die [Paarversuche](../../adr/belege/0239/README.md) gelten für `legion7i16` mit 20 logischen CPUs und
rund 31 GiB RAM. Der Runner hielt 2 GiB frei und reservierte einschließlich der Dienste 6 bzw. 6,5 GiB
nach [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
Je Scope galten 300 % CPU, 3 GiB RAM, kein Swap und 3600 s Zeitlimit. PostgreSQL erhielt 200 % und
1 GiB, jedes Archiv 100 % und 512 MiB. Embedded hatte vier Archivplätze, Keycloak zwei und zusätzlich
200 % und 1,5 GiB für den Dienst. Die CPU-Zeit im Scope betrug 643,72 bzw. 141,58 s, die Drosselung
4,65 bzw. 5,28 s.

Während Embedded liefen zeitweise auch folgende Prüfungen, teils als Gegenproben in eigenen Arbeitsbäumen.

- slice-738 mit `make e2e-embedded`, `make keycloak-e2e-embedded`, `make spec-abdeckung docs-check-host`
- slice-740 mit `make e2e-embedded`, `make test`, `make contract-test`, `make integration-test`,
  `make spec-abdeckung`, `make process-proof-check`, `make stempel-check`, `make solid-check` und `make gates`
- slice-788 mit der Messung P9, `make e2e-embedded`, `make test`, `make contract-test`,
  `make spec-abdeckung`, `make stempel-check`, `make solid-check` und `make gates`

Mit Keycloak überschnitten sich bei slice-740 zwei Läufe von `make e2e-embedded`
und `make test spec-abdeckung gates`.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-rules`,
`blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start am 2026-12-29 im
[Register](../observations/README.md) geprüft: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (der Anschluss war
einem Slice zugewiesen, der ihn nicht baut).

Alle berührten Sub-Areas GF.
