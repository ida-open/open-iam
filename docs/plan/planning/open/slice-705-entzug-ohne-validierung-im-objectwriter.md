# Slice slice-705: Entzug ohne Validierung im internen Schreibvertrag zulassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
(Entzug trotz Validierung) · [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
· [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md)

**Berührte Spec-Stellen:** `SPEC-440` Nr. 6 a) und b) · `SPEC-461` Nr. 3 a), b) und d) · `SPEC-238` Nr. 1 e) und f) ·
`SPEC-123` („Ausgewertete Regeln“) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein IAM-Modul kann eine Beziehung über den `ObjectWriter` entfernen, ohne dass eine Validierung den Entzug
aufhält. Schreibt es etwas anderes, gelten die Validierungen wie am Objektport.

**Ist nach [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md):**

- `ObjectWriter` nimmt allein Anlage und Änderung eines Objekts an, kein Entfernen einer Beziehung.
- `EngineObjectWriter.open` weist `validations = NONE` immer ab.
- Die Validierungen wertet `ObjectComponent` aus. Ein Aufruf des `ObjectWriter` mit `APPLY` durch ein anderes Modul
  schriebe ungeprüft. Im Produkt gibt es noch keinen solchen Aufruf.

**Wer es zuerst braucht:** Austritt, Fristende und Widerruf in
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md); sie entfernen Beziehungen aus
Zugriffsdatensätzen, die erst er anlegt. Der Entzug einer Rezertifizierung folgt in
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md). Der Austritt in
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) entfernt keine Beziehung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entzugswege selbst —
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) bauen sie und belegen dort den
  Entzug trotz verletzter Validierung.
- Kein Zurückschreiben berechneter Werte — die Engine schreibt sie auf eigenem Weg ohne Validierung, gebaut und belegt.
- Keine anderen Vorbedingungen des Schreibpfads und keine mehreren Handelnden —
  [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md);
  mehrere Änderungen je Aufruf —
  [slice-770](slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md).
- Keine Prüfung, ob der Aufrufer wirklich einen der Wege nach `SPEC-461` Nr. 3 d) geht: Der `ObjectWriter` sieht allein
  Inhalt und `path` der Änderung; den Weg hält der Aufrufer ein.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entfernen:** `ObjectWriter` nimmt `RelationRemoval` nach `SPEC-440` Nr. 6 a) an und entfernt die Beziehung mit
      Audit, Ereignis und Urhebern wie der Objektport (V1 bis V4).
- [ ] **Entzug ohne Validierung:** Mit `validations = NONE` wertet er keine Validierung aus, wenn die Änderung
      ausschließlich Beziehungen entfernt; jede andere Änderung mit `NONE` endet vor jedem Datenzugriff mit
      `IllegalArgumentException` (N1 bis N4).
- [ ] **Sonst geprüft:** Mit `APPLY` gelten die Validierungen bei jedem Aufruf des `ObjectWriter`, auch durch ein
      anderes Modul, je Änderung genau einmal ausgewertet (A1 bis A3).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Ändert der Bau Start oder Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal zusätzlich
      vor dem Review; die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ObjectWriter.kt` | update | `RelationRemoval` als Änderung; KDoc zu `validations` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt`, `ObjectRelationWriter.kt` | update | Entfernen, Vorbedingung zu `NONE` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt`, `ObjectValidations.kt` | update | Auswertung hinter dem `ObjectWriter`, ohne zweite Auswertung am Objektport |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriterTest.kt` und eine neue Klasse | update / neu | V1 bis V4, N1 bis N4, A1 bis A3 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ValidierungDurchstichTest.kt` | update | N1 mit PostgreSQL |
| `tools/repo/ports/signaturstand.txt`, `tools/repo/process-proof/` | update | geänderter Port; Sollform, das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 8 Kotlin-Dateien, davon 5 im Hauptcode.

**Zustandsraum:** `validations` (`APPLY`, `NONE`) × `path` (`OBJECT_COMMAND`, `LEADING_MODULE`) × Inhalt (allein
Entfernen, Objekt anlegen, Objekt ändern, beides gemischt) × Validierung (trifft nicht zu, trifft zu, trifft allein in
einer Sicht zu, scheitert, keine).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | `RelationRemoval` nach Quelle und Ziel, Beziehung besteht | entfernt; Audit, Ereignis und Urheber wie bei `deleteRelation`; `changed` wahr | Unit | Urheber der Kante fehlen; kein Ereignis |
| V2 | die Beziehung besteht nicht | `changed` falsch, nichts geschrieben | Unit | Fehler statt Ergebnis |
| V3 | zwei `RelationRemoval` nach derselben Art, Quelle und demselben Ziel in einem Aufruf; Gegenprobe: dieselbe Quelle, zwei Ziele | `IllegalArgumentException` vor jedem Datenzugriff, ohne Kennung, Code und Audit; Gegenprobe entfernt beide | Unit | zweite Nennung ohne Wirkung übergangen; allein die Quelle verglichen |
| V4 | dieselbe Relation entfernt und angelegt, als `REPLACE_RELATION` auf dasselbe Ziel und in einem `update` | sie bleibt mit Kennung, Version und Ruhen, kein Ereignis | Unit | als doppelte Nennung abgewiesen |
| N1 | `NONE`, `LEADING_MODULE`, allein Entfernen; Validierung der Quelle (a) trifft danach zu, (b) trifft allein in der Sicht ohne ruhende Beziehung zu, (c) scheitert, darunter `ne(a, a)` am verbleibenden Objekt einmal ohne lesbare Form und einmal bei ausgefallenem `keys`, je mit Gegenprobe unter `APPLY` | unter `APPLY` bei diesen Vergleichen `EVALUATION_ERROR` bzw. `PSEUDONYMIZATION_UNAVAILABLE`, Beziehung bleibt. Unter `NONE` entfernt, kein Aufruf der Formenquelle, kein `VALIDATION_RULE_REJECTED`, kein Fehler der Auswertung, `evaluations` nennt keine Validierung | Unit; E2E für (a) | `NONE` wird wie `APPLY` behandelt; Auswertung läuft und wird allein ignoriert |
| N2 | `NONE` mit Anlage, mit Änderung eines Objekts, mit beidem neben einem Entfernen | `IllegalArgumentException`, kein Datenzugriff, kein Audit | Unit | allein die erste Änderung wird geprüft; Prüfung nach dem Lesen |
| N3 | `NONE` mit `path = OBJECT_COMMAND` | wie N2 | Unit | `path` ungeprüft |
| N4 | nach N1 (a) eine geprüfte Änderung am selben Objekt | `VALIDATION_RULE_REJECTED` | Unit | `NONE` wirkt über den Aufruf hinaus |
| A1 | `APPLY` durch einen Aufrufer außerhalb von `ObjectComponent`: Anlage, Änderung, Entfernen, je zutreffend und nicht | abgewiesen ohne Teilzustand; geschrieben, `evaluations` nennt jede Auswertung | Unit | Auswertung allein in `ObjectComponent` |
| A2 | `createObject`, `updateObject` und `deleteRelation` am Objektport | je Validierung ein Eintrag in `evaluations` | Unit | zweite Auswertung im `ObjectWriter` |
| A3 | `APPLY` ohne gebundene Validierungen bei aktiven Regelständen | `PORT_NOT_CONFIGURED`, nichts geschrieben | Unit | still ohne Auswertung |

V4 läuft über den Weg, den der Befehl bzw. `update` am Stand dieses Slice nimmt. Vor dem Bau prüft der Implementer
den Bestand; ein Fall, der die Zelle schon trägt, bekommt nur den Tag.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-440` Nr. 6 a): `RelationRemoval` nach Quelle und Ziel; `changed` falsch, wenn sie nicht besteht | V1; V2 |
| `SPEC-440` Nr. 6 b): doppelte Nennung beim Entfernen; Entfernen und Anlegen derselben Relation (`SPEC-440` Nr. 2 e), `SPEC-401` Nr. 1 d)) | V3; V4 |
| b): `NONE` allein für eine Änderungsmenge, die ausschließlich Beziehungen auf einem Weg nach `SPEC-461` Nr. 3 d) entfernt | N1, N2, N3; den Weg selbst: [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md), [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) |
| b): `NONE` für berechnete Werte | Ausnahme: eigener Schreibweg der Engine (§1) |
| b): `ObjectWriter` wertet bei `NONE` keine Validierung aus | N1 |
| b): verletzte Vorbedingung endet vor jedem Datenzugriff | N2, N3; übrige Vorbedingungen [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) |
| `SPEC-461` Nr. 3 a) und b): jede Änderung geprüft, gleich wer schreibt | A1 bis A3 |
| `SPEC-238` Nr. 1 e) und f) bei der Ausnahme aus `SPEC-461` Nr. 3 d) | N1 (c) mit Aufzeichnung der Abrufe von `valueEqualityForms` und Gegenprobe unter `APPLY` |
| `SPEC-461` Nr. 3 d): kein `VALIDATION_RULE_REJECTED`, kein Fehler der Auswertung, kein Eintrag; nächste geprüfte Änderung wird abgewiesen | N1; N4 |
| `SPEC-123`: ein Eintrag je Auswertung | A1, A2 |
| `REG-E2E-014` ([ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function) | Ausnahme: braucht alle Entzugswege und den Quellenlauf; Träger [slice-706](slice-706-entzugswege-unter-validierungen-im-e2e-belegen.md) |
| DoD Entfernen / Entzug ohne Validierung / Sonst geprüft | V1 bis V4 / N1 bis N4 / A1 bis A3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet; damit liegen
[slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md),
[slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (erfüllt) und
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) in `done/`,
die dieselben Dateien ändern.
[slice-770](slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md) liegt ebenfalls in `done/`; er geht
unmittelbar voraus. Der Planner liest §3 dann gegen den Stand auf `main`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
[slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md) und der Teil von
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit dem Quellenlauf beginnen, ebenso
vor [slice-831](slice-831-beziehungen-trotz-beschaedigtem-regelpaket-entfernen.md), der dieselben Stellen für ein nicht
ladbares Regelpaket ändert: Der
erste entzieht mit `NONE`, die beiden anderen schreiben Identitäten, für die Validierungen gelten.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): A1 bis A3 gehen in einen eigenen Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Die Auswertung lässt sich nicht hinter den `ObjectWriter` legen, ohne dass der
  Objektport zweimal auswertet; der Architect entscheidet.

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

- Ein Aufrufer könnte `NONE` für ein Entfernen setzen, das `SPEC-461` Nr. 3 d) nicht ausnimmt; der `ObjectWriter`
  erkennt das nicht (§1). Die Slices der Wege belegen ihre Verwendung — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api` und
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (die Ausnahme
war einer DoD zugewiesen, die sie nicht baut).

Alle berührten Sub-Areas GF.
