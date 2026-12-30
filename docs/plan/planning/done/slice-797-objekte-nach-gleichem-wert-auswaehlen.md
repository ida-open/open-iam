# Slice slice-797: Objekte nach gleichem Wert auswählen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-025` · `SPEC-238` Nr. 2 und Nr. 3 · `SPEC-288` · `SPEC-292` · `SPEC-042` h) ·
`SPEC-242` (`PSEUDO-E2E-004`, `-016`) · `SPEC-057` (`SEC-29`, `SEC-73`) · `SPEC-085` (`E2E-010`, `E2E-039`) — im Slice
nicht geändert; der Text zu `SPEC-025` geht vorher auf `main` (§4).

**Verantwortlich:** Codex (slice-797)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein berechtigter Aufrufer findet in der Basiskomposition mit PostgreSQL die Objekte eines Typs, deren Attribut
einem Wert gleicht, auch wenn das Attribut pseudonymisiert ist. Das ist die Operation `findByAttribute`.

**Bindung:** `BusinessLogicRuntime` ist nach diesem Slice noch nicht gebunden. Die Komponente ist über die
Basiskomposition erreichbar; den Port bindet
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), wenn
alle vier Operationen gebaut sind.

**Übernimmt** aus [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) den Gegenstand von
[slice-305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md) mit allen Abnahmepflichten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Bindung von `BusinessLogicRuntime`, nicht `validate` und `evaluate` samt ihrem Teil von `E2E-039` —
  [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
- Nicht `analyzeDependencies` — [slice-796](../done/slice-796-regelabhaengigkeiten-abfragen.md).
- Nicht der REST-Teil von `PSEUDO-E2E-004` und nicht die Abfragearten Teiltext, Bereich, Muster und Sortierung:
  `AttributeQuery` hat dafür kein Feld, sie entstehen erst an der Schnittstelle —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Aus `SEC-29` nur (f) und (g) zur Gleichheitsauswahl: (a) bis (e) prüfen den Objektport —
  [slice-798](../open/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md);
  der Teil von (f) über die Schnittstelle
  — [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Nicht die übrigen Teile von `E2E-010` —
  [slice-798](../open/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Auswahl:** Jeder Datentyp mit Index oder Eindeutigkeit ist suchbar, und Seiten zählen allein lesbare Treffer (Q1
      bis Q6, Q17 bis Q21).
- [x] **Pseudonymisierte Werte:** Die Auswahl verlangt `pseudonym.query`, sucht unter jedem lesbaren Schlüssel und
      schreibt ihr Audit vor der Antwort fest (Q7 bis Q11, Q13 bis Q16).
- [x] **Nachweis:** Die Zellen der Stufe E2E laufen in `make e2e-embedded`; `BLR-SC-11` und `BLR-SC-12` laufen gegen die
      Komponente.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
);
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Der Diff ändert `referenzanwendung/`: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`;
      §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [x] **Gleichheitsauswahl nach einem Schlüsselwechsel:** Liegt
      [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) bzw.
      [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md)
      schon in `done/`, fährt dieser Slice die
      Auswahl nach K aus `PSEUDO-E2E-015` bzw. aus `PSEUDO-E2E-014` und der Zelle M1 dort, je mit roter
      Mutation. Sonst fährt sie der andere Slice, sobald `findByAttribute` in `done/` liegt.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (neue Komponente) | neu | Prüfreihenfolge, Seiten, Audit |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Runtime.kt`, `tools/repo/ports/signaturstand.txt` | update | `AttributeQuery.value` als `ObjectValue`; `ProposedChange` mit `properties`, `addRelations` und `removeRelations` |
| `blf/testing/blf-testing`: `RuntimeScenarios.kt`, `RuntimeReadScenarios.kt`, `MemoryRuntime.kt` | update | neue Wertform in Testkit und Double |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`: `BlfModelComposition.kt`, `Basiskomposition.kt` | update | Komponente erreichbar |
| `tools/repo/process-proof/soll.tsv` | update | Konstruktor der Basiskomposition: Die Auswahl erhält die Katalog- und Rechtesicht, dazu die Gleichheitsformen bei gebundenem Schlüsselport. Die Prozessübergänge behalten ihre Bindungen. |
| neue Klasse in `blf-engine`, `src/test/` | neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (Durchstich) | update | Zellen der Stufe E2E |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |
| `blf-engine`, `ObjectListings.kt`, `ObjectSnapshotValidation.kt` | update | Gemeinsame Seitenbildung und Typprüfung für Auswahl und Objektport |
| `blf-testing`, `RuntimeSupport.kt` und Testaufbau im Verbraucher | update | Wertträger der Anfrage und Simulation |
| Referenzanwendung, Gleichheit und Läufe der Pseudonymisierung im Durchstich | update | Auswahl nach Widerruf und Kompromittierung bei lesbarem Vorgängerschlüssel nach `PSEUDO-E2E-015` |
| `blf-testing`, RuntimeScenarios und AttributeContractTest | update | Der Vertragsaufbau ruft die Auswahl über die bestehende Testabhängigkeit zur Engine auf |
| Vertragsverbraucher von `blf-testing` | update | Simulation über alle Objektwerte |
| `ProtectedValuesFixture.kt` und `PseudonymSchluesselabgleichDurchstichTest.kt` | update | Rollen und Auswahl im PostgreSQL-Stand nach K |
| Neutrale Komposition, `BlfModelMeasurement.kt` und `ModelRecalculationPostgresTest.kt` | update | Index und signiertes Modell der fünf Leser mit zwei Mandanten |
| `docs/user/pseudonymisierung.md` | update | Lokaler Zugang und Seiten |

**Korrelation:** Für Q1 wird jede Form einzeln vor der Datenhaltung geprüft, auch wenn sich die Kennungen
unterscheiden. `SPEC-042` h) nennt die Form und die beiden Eingänge. Zwei formal gültige unterschiedliche Kennungen
sind zulässig.

**Größe:** etwa neun Kotlin-Dateien (Schätzung), 21 Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q1 | Korrelation im Kontext oder in der Anfrage fehlerhaft, auch bei verschiedenen Werten | Fehler vor jedem Datenzugriff | Unit, E2E | Prüfung nach der Policy |
| Q2 | je zwei Fehler zugleich: (a) fehlendes Leserecht am Typ, am Attribut oder fehlendes `pseudonym.query`, je mit `addressUse` `OTHER` und je mit falschem Typ des Werts; (b) `OTHER` mit einem Attribut ohne Index; (c) Attribut ohne Index mit falschem Typ des Werts; (d) nicht deklarierte `attributeId` mit falschem Typ des Werts; (e) abweichende `schemaVersion` mit fehlendem Recht und, eigener Lauf, mit `addressUse` `OTHER` | (a) `ACCESS_DENIED`; (b) `SCHEMA_VALIDATION_FAILED`; (c) `QUERY_ATTRIBUTE_NOT_INDEXED`; (d) `ACCESS_DENIED`; (e) mit fehlendem Recht `ACCESS_DENIED`, mit `OTHER` `UNSUPPORTED_CONTRACT_VERSION` | Unit | je Paar die beiden Schritte vertauscht, darunter Typprüfung vor den Rechten |
| Q3 | Suchwert je Datentyp; je falscher Typ, auch eine Liste, ein `PseudonymizedValue` und ein `UndeterminedValue`, je am Klartext- und am pseudonymisierten Attribut; Attribut vom Typ Liste | Treffer; `SCHEMA_VALIDATION_FAILED`; `QUERY_ATTRIBUTE_NOT_INDEXED` | Unit, E2E | Datum oder Dezimalwert nicht suchbar; falscher Typ ergibt eine leere Seite; Listenattribut wird durchsucht; die gespeicherte Form gilt als Suchwert |
| Q4 | Dezimalwert `1.0` und `1.00`; Zeitpunkt mit und ohne Bruchteil einer Sekunde | derselbe Treffer für beide Dezimalwerte; je Zeitpunkt allein das Objekt mit genau diesem Wert | E2E | Vergleich der Schreibweise des Dezimalwerts; Bruchteil geht verloren |
| Q5 | Attribut ohne Index und ohne Eindeutigkeit | `QUERY_ATTRIBUTE_NOT_INDEXED`, kein Durchsuchen | Unit | Tabelle wird durchsucht |
| Q6 | drei Treffer, der mittlere nicht lesbar; letzter Treffer nicht lesbar | lesbare in Kennungsreihenfolge; Cursor nach dem letzten lesbaren, allein bei einem weiteren lesbaren | E2E | Cursor verrät den nicht lesbaren |
| Q7 | pseudonymisiert, mit und ohne `pseudonym.query` | Treffer; `ACCESS_DENIED` ohne Lesung | E2E | Recht nicht geprüft |
| Q8 | pseudonymisiert, Schlüssel aktiv und noch lesbar | Treffer unter beiden; kein neuer Eintrag im Tresor | E2E | allein der aktive Schlüssel; Suche legt einen Eintrag an |
| Q9 | Audit `PSEUDONYM_QUERY`; Audit fällt aus | festgeschrieben vor der Antwort; bei Ausfall Fehler ohne Treffer | E2E | Antwort vor dem Audit |
| Q10 | Antwort, Audit und Log nach der Suche | weder Suchwert noch Gleichheitsform | E2E | Suchwert im Audit |
| Q11 | `addressUse` `NONE`, `VALUE` und `OTHER`, je am pseudonymisierten und am anderen Attribut, je mit und ohne Berechtigung | nach `SPEC-238` Nr. 3 a) und c) (3): pseudonymisiert `PSEUDONYM_QUERY_UNSUPPORTED` ohne Treffer mit genau einem `PSEUDONYM_QUERY` `REJECTED`; sonst `VALUE` zulässig, `OTHER` `SCHEMA_VALIDATION_FAILED` | Unit, E2E | Verwendung nicht geprüft |
| Q12 | `E2E-039`: Kennung aus 32 Hexziffern ohne Striche, UUID in geschweiften Klammern, UUID mit der Ziffer `g`; je im Kontext und in der Eingabe | `SCHEMA_VALIDATION_FAILED` ohne Audit, der Wert steht in keinem Log | E2E | Kennung allein im Kontext geprüft; Prüfung über `UUID.fromString` |
| Q13 | `PSEUDO-E2E-004`, je `DETERMINISTIC` und `TOKENIZED`: O1 und O2 gleich, O3 anders; dieselbe Auswahl an einem Klartextattribut mit `@Indexed` | O1 und O2, nicht O3; weder Klartext noch Form in der Antwort; kein Tresoreintrag | E2E | O3 erscheint; eine Art sucht nicht |
| Q14 | `PSEUDO-E2E-016`, je Art: ohne `pseudonym.query` mit vorhandenem und mit nicht vorhandenem Klartext, in Serie und über Folgeseiten (`SEC-73`) | je `ACCESS_DENIED`, ohne Unterschied; je Aufruf ein `PSEUDONYM_QUERY` `REJECTED` | E2E | Abweisung allein bei einem Treffer; Folgeseite ohne Audit |
| Q15 | `PSEUDO-E2E-016`: mit Berechtigung zwei Seiten | Treffer; je Seite ein `PSEUDONYM_QUERY` `EXECUTED` | E2E | ein Audit für beide Seiten |
| Q16 | `PSEUDO-E2E-016`, mit Berechtigung, je eigener Aufruf: `limit` über dem Höchstwert, Wert falschen Typs, nicht auswertbare Policy, nicht verfügbarer Schlüssel | je ohne Treffer mit genau einem `PSEUDONYM_QUERY` `REJECTED` und dem Code in `reasonCode` | E2E | allein `ACCESS_DENIED` wird auditiert |
| Q17 | `SEC-29` (f), fünf Principals nach Anm. 7: Auswahl mit drei Treffern und `limit` 1, über A und über B nach v und nach w | nach Anm. 8 (f); der Canary fehlt überall | E2E | Attributregel allein auf Typebene gefragt; A ergibt `QUERY_ATTRIBUTE_NOT_INDEXED` |
| Q18 | `E2E-010`, Gleichheitsauswahl aus Mandant A nach einem Wert, den nur ein Objekt in B trägt, und nach dem gemeinsamen `@Unique`-Wert | leere Seite; allein das Objekt aus A; kein Audit in B | E2E | Mandant fehlt in der Auswahl |
| Q19 | `limit` 0, 1, 1000, 1001 und ohne Angabe | 0 und 1001 `SCHEMA_VALIDATION_FAILED`; ohne Angabe höchstens 100 | Unit | Grenze um eins verschoben; Vorgabe fehlt |
| Q20 | ohne Mandanten; Kontext und Eingabe nennen verschiedene Mandanten; unbekannter und gesperrter Mandant; je am pseudonymisierten Attribut | `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`, `TENANT_UNKNOWN`, `TENANT_SUSPENDED`; ohne Treffer und ohne `PSEUDONYM_QUERY` | Unit | Mandant der Eingabe gilt; Abweisung wird auditiert |
| Q21 | `REG-E2E-012`, abweichende `schemaVersion` an `findByAttribute`: ohne Leserecht; mit allen Rechten am Klartextattribut; mit `pseudonym.query` am pseudonymisierten Attribut | `ACCESS_DENIED`; `UNSUPPORTED_CONTRACT_VERSION`; ebenso, mit genau einem `PSEUDONYM_QUERY` `REJECTED` und diesem Code | Unit, E2E | Version vor dem Recht geprüft; Ereignis fehlt; Version nicht geprüft |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-025`: Wertform des Suchwerts und von `change` | Q3; `change`: [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), E5 |
| `SPEC-456` Nr. 1: Kontext, `tenantId`; schreibt nichts | Q1, Q12, Q20; Q8 |
| `SPEC-456` Nr. 1, `SPEC-238` Nr. 3 c), `REG-E2E-012`: abweichende `schemaVersion` | Q2 (e), Q21; `validate` und `evaluate`: [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), V4 |
| `SPEC-238` Nr. 3, erster Absatz: Kennung und `version`; Zusage je Attribut | Q3, Q13; Q5 |
| a) Formen aller lesbaren Schlüssel; kein Tresoreintrag; kein Klartext | Q8; Q8, Q13; Q10 |
| a) `addressUse` | Q11; Adresse einer Anfrage am Adapter: Ausnahme, [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| b) allein die Gleichheit | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), `AttributeQuery` hat kein Feld dafür |
| c) (1) bis (5): Reihenfolge und Codes | Q2; Q17 |
| c) nicht deklarierte `attributeId` | Q2 |
| c) Reihenfolge, Seiten, `nextCursor` | Q6, Q17 |
| d) Eindeutigkeit ist keine Auswahl | Ausnahme: grenzt ab, ändert nichts |
| e) `pseudonym.query`; Audit je Aufruf und Folgeseite | Q7, Q14; Q9, Q15, Q16 |
| e) Ausnahmen vom Audit: Kennung, Kontext, Ausfall der Datenhaltung | Q1, Q12, Q20; Q9; `NOT_INITIALIZED`: [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), L1 |
| e) Ereignis ohne Wert, Form und Treffer; festgeschrieben vor der Antwort | Q10; Q9 |
| `SPEC-288`: 1000, ohne Angabe 100, unter 1 | Q19, Q16 |
| `SPEC-042` h), `E2E-039` | Q1, Q12; `evaluate`: [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), N1; Command: gebaut |
| `PSEUDO-E2E-004` / `PSEUDO-E2E-016` | Q5, Q11, Q13 / Q9, Q14 bis Q16 |
| `PSEUDO-E2E-016`: Teiltextabfrage | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), siehe b) |
| `SEC-73` / `SEC-29` (f), (g) / `E2E-010` | Q9, Q10, Q14 / Q17; Rest: Ausnahme, [slice-798](../open/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) und [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) / Q18 |
| DoD Auswahl / Pseudonymisierte Werte / Nachweis | Q1 bis Q6, Q17 bis Q21 / Q7 bis Q11, Q13 bis Q16 / Q12 und die E2E-Zellen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): alle:

1. [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
   `main`: Er ändert die Objektpfade, die diese Auswahl liest.
2. Der Text zu `SPEC-025` und `SPEC-456` Nr. 3, nach dem `AttributeQuery.value` und `ProposedChange` dieselbe
   Wertform tragen wie das Objekt (`ObjectValue`), liegt auf `main`; der Nutzer hat ihn am 2026-12-25 angenommen.
3. Der Satz zur abweichenden `schemaVersion` in `SPEC-456` Nr. 1 und `SPEC-238` Nr. 3 c) liegt auf `main`; der
   Nutzer hat ihn am 2026-12-25 angenommen.
4. Kein Zweig eines Slice in `in-progress/` ändert gegenüber `main` `BlfModelComposition.kt` oder
   `Basiskomposition.kt` (`git diff --name-only main...<zweig>`), und kein Plan dort nennt sie in §3.

Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben.

**Aufbau zu `SEC-29`:** Die fünf Principals mit ihrem Modell baut dieser Slice oder
[slice-798](../open/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md)
, wer zuerst baut; der andere nutzt
den Aufbau.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die pseudonymisierte Auswahl (Q7 bis Q11, Q13 bis Q16) geht als eigener Slice direkt
  danach.
- `in-progress` → `open` (blockiert): Eine Startbedingung erweist sich als nicht erfüllt.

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

- Eine nicht lesbare Zeile könnte in Seitengröße oder Cursor einfließen (Q6, Q17) — **Ausgang:** entfallen.
  Q6 und Q17 prüfen auch verdeckte Treffer am Ende der Seite und verlangen dann einen leeren Folgecursor.
- Ein abgewiesener Aufruf könnte sein Audit verlieren (Q14, Q16) — **Ausgang:** entfallen.
  Q14 und Q16 zählen die Ablehnungen auch auf Folgeseiten und bei ausgefallener Policy.
- Der Attributschritt (2) fragt die Policy je lesbarem Objekt des Typs; die Dauer an einem großen Bestand ist nicht
  gemessen — **Ausgang:** entfallen. §7 belegt die Laufzeit bei 1.001 Objekten unter paralleler Last.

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

**2026-12-28** · Berechtigte Aufrufer finden in der Basiskomposition die sichtbaren Kennungen und Versionen zu
einem Attributwert. Auch bei eigener Policy prüft die Suche pro lesbarem Objekt das Attributrecht. Erst danach
bestimmt sie die Seitengrenze. Eine pseudonymisierte Suche belegt jeden Aufruf im Audit, auch auf Folgeseiten.

Das [Review](../../../reviews/2026-12-28-slice-797.md) fand eine ausgelassene Rechteprüfung und fünf Lücken im Nachweis.
Die [Nachschau](../../../reviews/2026-12-28-slice-797-nachschau.md) schließt F-1 bis F-6.
Die [Verifikation](../../../reviews/2026-12-28-slice-797-verifikation.md) bestätigt Q1 bis Q21.
32 Unit- und 39 PostgreSQL-Gegenproben erkannten den jeweiligen Fehler. 27 Kontrollläufe blieben grün.
Q18 erkennt die Umleitung in einen fremden Mandanten vor der Transaktion. Ohne das einzelne SQL-Prädikat
blieb die Mandantensicht wirksam. Die [Validierung](../../../reviews/2026-12-28-slice-797-validierung.md)
bestätigt den Nutzen in der Basiskomposition. Die persönliche Abnahme steht aus.

**Übergaben** · Q8 findet die Treffer vor und nach dem Schlüsselwechsel aus
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md).
[slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md)
prüft die Auswahl bei der Umstellung des Tresors. Die fünf Principals aus Q17 stehen bereit für
[slice-798](../open/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md).
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) bindet den öffentlichen Port.
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
trägt die REST-Prüfung.

**Laufzeit** · In der Wegwerfkopie `979ff7816` liefen unter JDK 21 mit lokalem Compose-PostgreSQL
und 5 GiB Speichergrenze drei Abfragen nach der Rechtematrix des `ModelRecalculationPostgresTest`.
Parallel lief `make -k gates` in einer zweiten Kopie mit 6 GiB. Mandant A enthielt acht vorhandene und
993 ergänzte Objekte desselben Typs mit `x_given_name=extra` im Zusatzbestand. Das weitere Objekt in B
liegt außerhalb der 1.001. Der Principal `query-1` suchte mit aktiver Modell-Policy nach `x_given_name=v`
ohne Limit und Cursor. `System.nanoTime` um `page(1, v).items` ergab 10.060,075 / 9.964,134 / 9.513,955 ms,
Median 9.964,134 ms. Aufbau und Prüfung der drei Kennungen lagen außerhalb des Zeitfensters.
Die Zeiten gelten für die gesamte Auswahl unter dieser Last. Die Policy prüft weiterhin jedes lesbare Objekt.
Die Wellen-Closure von [wave-004-kern](../wave-004-kern.md) berücksichtigt die Bestandsgröße und Fremdlast
beim Vergleich dieser Messung mit späteren Läufen.

**Läufe** · `make stempel-check` auf `3899ddc86` bestätigte alle Integrations- und Generatoreinheiten.
`make gates` auf `main` war auf demselben Stand grün.

| E2E-Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded` | `3899ddc86` | 0 |
| `make keycloak-e2e-embedded` | `3899ddc86` | 0 |

**Lerneintrag** · Für eine eigene Policy braucht der Test einen Aufrufer, der das Objekt lesen darf und
das Suchattribut nicht. Mit und ohne Treffer muss dieselbe Ablehnung folgen. Eine verdeckte letzte Zeile
deckt zusätzlich einen Cursor auf, der die Existenz eines weiteren Treffers verrät.

**Register** · Belege zur
[Portzusage](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-797.md),
zur [Aussage der Tests](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-797.md)
und zur [Messung unter Fremdlast](../observations/BEO-ALL/messung-unter-fremdlast/evidence/slice-797.md).
Die Wellen-Closure prüft die drei Paarungen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, gegen das
[Register](../observations/README.md) auf `0f8f94feb` geprüft: `BEO-ALL/eingabepruefung-vor-berechtigung`,
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
