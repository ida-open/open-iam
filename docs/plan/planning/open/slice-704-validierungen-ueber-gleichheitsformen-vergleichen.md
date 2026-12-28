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
Nr. 7 b) · `SPEC-237` Nr. 4 · `SPEC-340` Nr. 3 d) · `SPEC-388` Nr. 1 b) · `SPEC-401` Nr. 4 a) (2) — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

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

**Ist nach [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md):**

- Eine Validierung, die ein pseudonymisiertes Attribut über einen Relationspfad liest, weist die Übergabe des Pakets mit
  `RULE_PACKAGE_REJECTED` ab. `SPEC-238` Nr. 1 lässt sie zu.
- Ohne Pfad vergleicht eine Validierung einen Wert allein mit sich selbst. Das Ergebnis stimmt, solange eine Form unter
  einem lesbaren Schlüssel vorliegt. Danach, bei nicht lesbarem `keys` und bei beschädigter Form gilt `eq(a, a)`
  weiter als wahr und `ne(a, a)` als falsch, statt mit einem Fehler zu enden. `REJECT` mit `ne(a, a)` lässt die Änderung
  dann zu, obwohl `SPEC-238` Nr. 1 e) und f) sie ohne Mutation enden lassen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein neuer Vergleich — er steht seit
  [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) an
  einer Stelle;
  dieser Slice bindet ihn an die Validierungen und gibt ihm die Formen gesetzter Werte.
- Keine Auswertung an sich, am Objektbefehl oder am Prozessbefehl —
  [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) bauen sie.
- Kein `validate` und `evaluate` mit vorgegebenen Werten —
  [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) benutzt die Bindung aus diesem Slice.
- Kein `when` von `DECIDE` und keine Prozessfelder —
  [slice-635](../in-progress/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
- Keine ungezählte Wiederholung bei einem Ausfall im Prozess —
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übergabe:** Im `when` von `REJECT` sind `exists`, `isNull` und `eq`/`ne` desselben pseudonymisierten Attributs
      auch über Relationspfade zulässig; jede andere Verwendung bleibt abgewiesen (T1, T2).
- [ ] **Objektbefehle:** Validierungen vergleichen über Gleichheitsformen, für einen gesetzten Wert mit den Formen der
      Änderung. Ein nicht entscheidbarer Vergleich ist `EVALUATION_ERROR`, ein Ausfall `PSEUDONYMIZATION_UNAVAILABLE`,
      beides ohne Mutation (R1 bis R8, C1, C2).
- [ ] **Prozessbefehle:** Dasselbe gilt für beide Kandidaten eines Prozessbefehls (B1 bis B3).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Sperre des Pfads im `when` von `REJECT` durch die Prüfung aus [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) ersetzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectValidations.kt`, `ValidationReads.kt`, `ValidationRules.kt` | update | Vergleich aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) binden; Formen der gesetzten Werte; eine Sicht für beide Lesesichten |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` und die Handler der Prozessbefehle | update | Formen der Änderung (`afterEqualityForms`) an die Validierung |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Quelle im Dekorator an die Validierungen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelComposition.kt` | prüfen | Kein Typ mit pseudonymisiertem Attribut; bleibt voraussichtlich unverändert. |
| `PseudonymizedAttributeUseTest.kt` (`blf-rules`) | update | T1, T2; Zelle C4 aus [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und der Teil `REJECT` von U5 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) wechseln |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/` (neue Klasse), `ObjectValidationFixture.kt` | neu / update | R1 bis R8, B1 bis B3 |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` (Klasse aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)) | update | C1, C2 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ValidierungDurchstichTest.kt` | update | R1 bis R3 und B1 mit PostgreSQL |
| `tools/repo/process-proof/` | update | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/regelpakete.md` | update | Vergleiche in Validierungen, Fehler nach der Vernichtung eines Schlüssels |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 12 Kotlin-Dateien, davon 8 im Hauptcode. **Gemeinsame Dateien:** `RuleChecker.kt` und
`Basiskomposition.kt` mit
  [slice-635](../in-progress/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md); beide dürfen
nebeneinander laufen: Jeder gibt in `RuleChecker.kt` eine eigene Art von Ausdruck frei und reicht in
`Basiskomposition.kt` dieselbe Quelle an eine andere Klasse. Wer als Zweiter auf `main` geht, gleicht beide Stellen ab
und erzeugt die Sollform neu.

**Zustandsraum:** Herkunft jedes verglichenen Werts (gespeichert, gesetzt, fehlt) × Art (`DETERMINISTIC`, `TOKENIZED`) ×
Formen (gemeinsamer lesbarer Schlüssel, keiner, `keys` fällt aus) × Lage (dasselbe Objekt, über Pfad) × Befehl (Anlage,
Änderung, Beziehung anlegen oder entfernen, Prozessbefehl, Entzug ohne Validierung). Rangfolge: fehlender Wert vor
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
| R6 | Entzug mit `validations = NONE` bei ausgefallenem `keys` und bei nicht entscheidbarem Vergleich | der Entzug wirkt, keine Lesung der Formen | Unit | Validierung wird trotzdem ausgewertet |
| R7 | Pfad mit ruhender Beziehung, zwei Lesesichten; mehrere Validierungen in einem `work`; aufzeichnende Quelle | jede Sicht vergleicht ihr Objekt; höchstens eine Sicht der Quelle, allein `valueEqualityForms`, Mandant und Transaktion der Änderung | Unit | zweite Lesesicht vergleicht die Form; Sicht je Validierung |
| R8 | Audit, Fehler und Log bei Abweisung, R3 und R4 | weder Form noch `keyId` noch Klartext | Unit | Form in der Meldung |
| C1 | gebaute Basiskomposition, ohne und mit `blf-policy`: Schlüssel vernichtet, Formen gespeichert, `REJECT` mit `eq` über einen Pfad; Gegenprobe im selben Aufbau mit lesbarem Schlüssel | `EVALUATION_ERROR`; Gegenprobe: `VALIDATION_RULE_REJECTED` bei gleichem, geschrieben bei verschiedenem Klartext | Unit (`make test`) | Quelle ohne Dekorator oder gar nicht gebunden |
| C2 | gebaute Basiskomposition ohne `blf-policy`, Typen allein mit `TOKENIZED`, ohne Quelle: `REJECT` mit `eq` über einen Pfad | abgewiesen bei gleicher, geschrieben bei verschiedener Form | Unit (`make test`) | Validierung verlangt die Quelle bei jedem Vergleich |
| B1 | `CREATE_OBJECT`, `UPDATE_OBJECT` und `CREATE_RELATION` eines Prozesses mit R1 und R2 (a), (b) | wie am Objektbefehl; Verletzung ist `CommandRejected` ohne Teilzustand | Unit; E2E für `UPDATE_OBJECT` | Prozessweg vergleicht die Form; Formen des gespeicherten Werts |
| B2 | Rückgriff auf O, dessen Wert aus gespeicherten Eingaben entsteht; N und O setzen verschiedene Werte | O wird mit den Formen seines Werts ausgewertet | Unit | O mit den Formen von N |
| B3 | N endet mit R3 bzw. mit R4 | `EVALUATION_ERROR` bzw. `PSEUDONYMIZATION_UNAVAILABLE` wie bei jeder anderen Ursache dieses Codes (Zellen W4 und W5 aus [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md)) | Unit | der Code geht auf dem Weg verloren; ein Ausfall führt zu O |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-238` Nr. 1 Satz 1: zulässige Formen über Pfade; jede andere abgewiesen | T1; T2 |
| Satz 2: gleich, ungleich, nicht entscheidbar | R1, R3 |
| „Zwei Formen `T1` sind genau bei gleicher Form gleich“ | R2 (c), R4 (c) |
| a) Leseweg, eine Sicht, Mandant, Transaktion | R7, C1, C2 |
| b) nur genannte Werte, nichts in der Ausgabe | R7, R8; fremder Mandant: gemeinsamer Vergleich, Pfade bleiben im Mandanten |
| b) Leserechte und `pseudonym.query` des Aufrufs | Ausnahme: gilt für `validate` und `evaluate` — [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) Satz 1: gesetzter Wert mit den Formen der Mutation | R2, B1, B2 |
| c) Satz 2: Wert aus `validate` oder `change` | Ausnahme: [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) Satz 3: Wert auf der Ereignisgrundlage aus gespeicherten Eingaben | Ausnahme: [slice-787](slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) (O6, O14) |
| d) Formen des gelesenen Werts | R1; frühere Version mit [slice-635](../in-progress/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| e) nicht entscheidbar, auch an derselben Position; fehlender Wert geht vor | R3, R5 |
| f) Ausfall ohne Schreibung; erst beim Vergleich; Fehler der Datenhaltung und Grenzen | R4; V8 und S2 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| `SPEC-461` Nr. 3 a) und b): Anlage, Änderung, Beziehung; weist ab bei wahr und fehlend; ruhende Beziehung | R1, R2, R5; R7 |
| `SPEC-461` Nr. 3 d): Entzug ohne Validierung | R6 |
| `SPEC-461` Nr. 3 f): kein berechnetes Attribut | T2 |
| `SPEC-388` Nr. 1 b): Wert mit gleicher Form gilt nicht als gesetzt | R2 (e) |
| `SPEC-235` Nr. 4: Validierung nach Pseudonymisierung und Eindeutigkeit | bestehender Fall aus [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md); R2 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile „Engine-Tests, Werte“: gesetzter Wert | R2; rote Mutation dort: gespeicherte Formen für den gesetzten Wert |
| `PSEUDO-E2E-005`, `PSEUDO-E2E-011` | [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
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
`main`; er ändert `ObjectComponent.kt` und die Fixtures der Validierungen. Kein Slice in `in-progress/` nennt in §3
`ObjectValidations.kt` oder `ObjectComponent.kt` (Ort: die Pläne in `in-progress/`).
**[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)**
  ändert `read` in `ObjectValidations.kt`; die
beiden laufen nicht nebeneinander. Liegt
  [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  vorher in
`done/`, meldet der Befehl in B3 `PSEUDONYMIZATION_UNAVAILABLE` nach den Wächtern; sonst zieht
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) B3 nach.

Das [Planreview](../../../reviews/2026-12-25-slice-704-plan-review.md) ist eingearbeitet.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) und
[slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) beginnen und bevor `wave-004-kern` schließt,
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

- Bis zu diesem Slice endet eine Validierung mit `ne(a, a)` nach der Vernichtung eines Schlüssels nicht mit einem Fehler
  und lässt die Änderung zu (§1). Die Regel hat keinen fachlichen Zweck, und es gibt kein Release — **Ausgang:** bei der
  Closure.
- Eine zusätzliche Lesung der Formen je verglichenem Objekt kann das Schreiben verlangsamen — **Ausgang:** bei der
  Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-rules`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (der Anschluss war
einem Slice zugewiesen, der ihn nicht baut).

Alle berührten Sub-Areas GF.
