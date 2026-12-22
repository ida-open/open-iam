# Slice slice-615: Pseudonymisierte Attribute in Regeln über Gleichheitsformen vergleichen, auch über Relationspfade

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md)

**Berührte Spec-Stellen:** `SPEC-238` Nr. 1 · `SPEC-235` Nr. 7 · `SPEC-237` Nr. 4 · `SPEC-240` Nr. 3 · `SPEC-460` Nr. 3
und Nr. 10 b) · `SPEC-120` · `PSEUDO-E2E-005` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Regeln und Prozessausdrücke vergleichen Werte eines pseudonymisierten Attributs über ihre Gleichheitsformen,
auch zwischen verschiedenen Objekten. `exists`, `isNull` und `eq`/`ne` desselben Attributs sind über Relationspfade
zulässig.

**Herkunft:** Befund des Architects aus
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md), am Code bestätigt auf
`8e8e14c2b`: `RuleChecker.attrType` weist seit
[slice-281](../done/slice-281-skalare-relationspfade-in-regeln-auswerten.md) jedes pseudonymisierte Attribut über einen
Pfad ab, und `Evaluator` vergleicht `eq`/`ne` allein über die Form im Objektzustand. Nach einem Schlüsselwechsel wären
gleiche Klartexte ungleich, und nach der Vernichtung eines Schlüssels käme kein `EVALUATION_ERROR`. Es gibt noch kein
Release.

**Warum beides zusammen:** Der Pfad vergleicht zwei Objekte, deren Formen unter verschiedenen Schlüsseln stehen können.
Die Sperre ohne den neuen Vergleich zu entfernen, ergäbe falsche Ergebnisse. Auch ohne Pfad gilt der neue Vergleich:
`eq(a, a)` und `ne(a, a)` sind ohne Gleichheitsform unter einem lesbaren Schlüssel nicht entscheidbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Abweisung unzulässiger Formen ohne Pfad —
  [slice-614](slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md); über Pfade wendet
  dieser Slice dieselbe Prüfung an.
- Kein Schreiben der Gleichheitsformen —
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
- Kein eigener Vergleich für `REJECT` —
  [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) schuldet ihn vor seinem Anschluss
  an den Schreibpfad (dort §3) und baut den gemeinsamen Vergleich; dieser Slice benutzt ihn an den übrigen Wegen.
- Keine Gleichheitsauswahl und kein `validate` mit neuem Wert (`SPEC-238` Nr. 3) —
  [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
- Keine Änderung am Vergleich der Policy (`SPEC-385` Nr. 4 a)) — gebaut; sein Ausgang „unbekannt“ gilt in Regeln nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übergabe:** `exists`, `isNull` und `eq`/`ne` desselben Attributs sind über Relationspfade zulässig, auch mit
      einem Wert ohne Pfad auf der anderen Seite. Jede andere Verwendung über einen Pfad bleibt abgewiesen.
- [ ] **Auswertung:** Neuberechnung, Vorschau und Prozessschritt vergleichen zwei `DETERMINISTIC`-Werte über die
      Gleichheitsformen unter lesbaren Schlüsseln und zwei `TOKENIZED`-Werte über ihre Form. Ohne gemeinsamen lesbaren
      Schlüssel entsteht `EVALUATION_ERROR` ohne Mutation.
- [ ] **Nachweis:** Der Regelteil von `PSEUDO-E2E-005` läuft in `make e2e-embedded` mit Schlüsselwechsel und
      Vernichtung.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Pfadsperre durch die Prüfung aus slice-614 ersetzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | update | Vergleich geschützter Werte mit Objekt und Attribut statt allein mit dem Wert |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RelationExpressionReads.kt` | update | Gleichheitsformen der über Pfade gelesenen Objekte bereitstellen |
| Aufrufer: `RecalculationPreparation.kt`, `RuleGraphCalculationPreview.kt`, `ProcessStepEvaluation.kt` | update | Leseweg je Auswertung |
| Leseweg der Gleichheitsformen: Lesesicht und Dekorator `ReadableEqualityForms` in `blf-security`, je nach ADR `blf-api`, `blf-persistence-postgresql`, Doubles, Vertragsfälle und `tools/repo/ports/signaturstand.txt` | nach der Leseweg-ADR | Die Engine vergleicht, `ARC-061` filtert nach lesbaren Schlüsseln. Der Dekorator meldet einen Ausfall von `keys` heute als `POLICY_UNAVAILABLE`; Regeln brauchen den Code aus V8 |
| `referenzanwendung/` (Komposition und `src/durchstich/`) | update / neu | Bindung des Lesewegs; Regelteil von `PSEUDO-E2E-005` |
| `tools/repo/process-proof/` | update | Sollform der geänderten Dateien, soweit `make process-proof-check` sie nennt |
| `docs/user/regelpakete.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Zulässige Vergleiche über Relationen; Pflicht des Speichers, falls der Port wächst |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Mindestumfang; die Leseweg-ADR ergänzt die Vertragsfälle):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 | `exists`, `isNull` über einfachen und mehrfachen Pfad | angenommen | Unit | Sperre bleibt |
| U2 | `eq`/`ne`: ohne Pfad gegen Pfad, zwei Pfade zum selben Attribut | angenommen | Unit | nur gleiche Pfade gelten als gleich |
| U3 | Pfad zu gleichnamigem Attribut eines anderen Typs; Literal; Funktion; Ergebnis von `SET_CALCULATED`; Prozessfeld | abgewiesen mit Ausdruckspfad: Regel `RULE_PACKAGE_REJECTED`, Prozessfeld `PROCESS_DEFINITION_INVALID` | Unit | Vergleich allein über `attributeId`; Pfadlesung ungeprüft |
| U4 | `eq` mit Mehrfachpfad (Sammlung) | abgewiesen | Unit | Sammlung gilt als Einzelwert |
| V1 | Gleicher Klartext unter gleichem Schlüssel; unter verschiedenen aktiven Schlüsseln mit gemeinsamem lesbarem | gleich | Unit und Integration | Vergleich der Form im Objektzustand |
| V2 | Verschiedener Klartext mit gemeinsamem lesbarem Schlüssel | ungleich | Unit | fehlende gleiche Form gilt als Fehler |
| V3 | Kein gemeinsamer lesbarer Schlüssel; gleiche Form nur unter vernichtetem Schlüssel; Formen fehlen | `EVALUATION_ERROR` ohne Mutation | Unit und Integration | ergibt „ungleich“; unlesbarer Schlüssel zählt |
| V4 | Eine oder beide Seiten ohne Wert | wie bei gewöhnlichen Attributen, keine Lesung der Formen nötig | Unit | fehlender Wert ergibt den Fehler aus V3 |
| V5 | `TOKENIZED` gegen `TOKENIZED` | gleich genau bei gleicher Form | Unit | Weg über Gleichheitsformen |
| V6 | `eq(a, a)` und `ne(a, a)` am selben Objekt, `DETERMINISTIC`: mit und ohne Form unter einem lesbaren Schlüssel | mit Form „wahr“ bzw. „falsch“; ohne `EVALUATION_ERROR` ohne Mutation | Unit | gleiches Objekt und Attribut gilt ohne Formen als gleich |
| V7 | V3 im nicht gewählten Zweig von `if` und neben `false` in `and` | `EVALUATION_ERROR` | Unit | Kurzschluss |
| V8 | Ausfall von `keys`; Ausfall beim Lesen der Formen | `keys`: `PSEUDONYMIZATION_UNAVAILABLE`, vorbehaltlich der Leseweg-ADR; Formen: Fehler der Lesung. Beides ohne Mutation, nie „ungleich“ | Unit und Contract | Ausfall gilt als leere Menge; `POLICY_UNAVAILABLE` wird durchgereicht |
| W1 | V1 und V3 je Weg: Neuberechnung, Vorschau, Prozessschritt | gleiches Ergebnis auf jedem Weg | Unit | ein Weg vergleicht noch die Form |
| E1 | Paket mit `exists` und `eq` über einen Pfad; Schlüsselwechsel; Vernichtung; unzulässige Pakete | wie `PSEUDO-E2E-005`, Regelteil | E2E | Bindung des Lesewegs fehlt |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, nach der Annahme der Leseweg-ADR.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md),
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md),
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[slice-614](slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md) liegen in `done/`, und
die ADR zum Leseweg der Gleichheitsformen für Regeln (Leseweg-ADR, im Entwurf) ist angenommen.
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) braucht denselben Leseweg für
`REJECT`: Auch sein Anschluss an den Schreibpfad setzt die Annahme voraus.

**Bindung nach außen:** [slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) und
[slice-312](slice-312-produktive-prozessausdruecke-anbinden.md) ändern dieselben Auswertungsdateien; dieser Slice liegt
vor 303.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Port mit Umsetzung und Vertragsfällen geht in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Der entschiedene Leseweg ist in einem der drei Auswertungswege nicht in derselben
  Transaktion bindbar.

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

- Die Leseweg-ADR ist noch nicht angenommen. Weicht sie von der Empfehlung ab (vorhandene Lesesicht
  `PolicyReadView.equalityForms` mit Dekorator auch für Regeln), ändern sich Datei-Tabelle, V8 und die Vertragsfälle —
  **Ausgang:** bei der Closure.
- Eine zusätzliche Lesung je verglichenem Objekt kann die Neuberechnung großer Mengen verlangsamen; sie zählt nicht als
  Ausdrucksschritt, solange die Spezifikation das nicht sagt — **Ausgang:** bei der Closure.
- [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) baut den Vergleich zuerst für
  `REJECT`; weicht er von diesem ab, gibt es zwei Regeln für dieselbe Frage — **Ausgang:** bei der Closure.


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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-rules`,
`blf-engine`, voraussichtlich `blf-api` und die Persistenz sowie die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (der Vergleich
über die Form im Objektzustand) und `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (`PSEUDO-E2E-005`).

Alle berührten Sub-Areas GF.
