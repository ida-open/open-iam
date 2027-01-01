# Slice slice-626: Attribute und Stand am Aktivierungsauftrag führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) ·
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 ·
`SPEC-441` Nr. 6 (`activationsOf`, `updateActivation`) und Nr. 10 · `SPEC-386` Nr. 9 a) (1) (letzter Satz zur Regel)
· `PERS-CT-12` — gelesen, nicht geändert.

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

**Ziel:** Ein Aktivierungsauftrag nennt die Attribute, deren Regel der Stand neu einführt oder ändert, und den
Rechtezähler der Aktivierung. Er bleibt nach seinem Abschluss lesbar.

**Herkunft:** [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) und
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) lassen spätere Berechnungen fragen, welche
Aktivierung die Regel eines Attributs zuletzt geändert hat. Heute führt `ActivationJob` weder die Attribute noch den
Zähler, und der Port liefert allein offene Aufträge.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Verwendung in der Prüfung — die Regel als Beitrag im Auftrag der Aktivierung trägt
  [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md), in jedem anderen Auftrag
  [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md).
- Keine Felder am Vermerk — [slice-625](slice-625-beitraege-eines-vermerks-speichern.md).
- Kein geänderter Ablauf der Aktivierung und keine geänderte Reihenfolge der Aufträge —
  [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) Nr. 3 schließt ein Warten aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Schreiben:** Die Aktivierung schreibt `attributeIds` und `revision` in derselben Transaktion wie den Auftrag.
      `attributeIds` nennt genau die neuen und geänderten Regeln des Typs.
- [ ] **Lesen:** `activationsOf` liefert alle Aufträge eines Typs, auch abgeschlossene, aufsteigend nach `revision`,
      in beiden Speichern (`PERS-CT-12`).
- [ ] **Bestand:** Ein Auftrag ohne die neuen Felder ist nach dem Upgrade lesbar; er gilt für jedes berechnete
      Attribut des Typs mit `revision` 0.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Diff ändert Schema oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt` | update | `ActivationJob`, `activationsOf`; Signaturstand |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalog.kt` | update | geänderte Regeln gegen den Vorgänger bestimmen, Rechtezähler mitgeben |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RuleActivationWork.kt` | update | Fortschreiben erhält die neuen Felder |
| `CheckedRecalculationStore.kt` in `blf-engine`, dazu `CheckedRecalculationStoreTest.kt` | update | `activationsOf` in der Hülle gegen fremde Zeilen aus [slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md); ohne eigene Umsetzung reicht sie die Antwort ungeprüft durch (H1) |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryRecalculationStoreInputs.kt`), `blf/testing/blf-testing/src/main/` (`RecalculationStoreInputCases.kt`) | update | Speicher des Testkits, Vertragsfall |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresRecalculationInputs.kt`, `META-INF/open-iam/postgresql-base.yaml`) | update | Abbildung, Schema, Upgrade |
| `blf/core/blf-catalog/src/test/`, `blf/testing/blf-testing/src/test/` (`RuleActivationWorkTest.kt`), `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Zellen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| P1 | `PERS-CT-12` als Ganzes | wie dort | je eine: abgeschlossene fehlen; Reihenfolge nach Anlage statt `revision`; anderer Typ; anderer Mandant; Feld geht verloren | U, I |
| H1 | `activationsOf` liefert der Engine einen Auftrag eines anderen Mandanten, allein und neben eigenen | der fremde fehlt, die eigenen bleiben in ihrer Folge; ein Logeintrag ohne Wert und Kennung | Antwort ungeprüft durchgereicht | U |
| A1 | Neuer Stand gegen den aktiven: Regel neu; Ausdruck geändert; unverändert; entfernt | genannt; genannt; nicht genannt; nicht genannt | alle Attribute des Typs; allein neue | U |
| A2 | Erster Stand eines Pakets; Regeln an zwei Typen; anderes Paket mit eigener Regel | alle Attribute; je Typ allein seine; anderes Paket unberührt | Attribute aller Typen im selben Auftrag | U |
| A3 | Gleicher Ausdruck in anderer Schreibweise derselben Datei (Reihenfolge der Felder, Leerraum) | nicht genannt | Vergleich der Bytes statt des Inhalts | U |
| A4 | `revision` bei einer Aktivierung, die den Rechtezähler erhöht | Zähler dieser Transaktion | Zähler vor der Erhöhung | U |
| A5 | Fortschreiben des Lesezeigers und Abschluss durch den Worker | `attributeIds`, `revision`, `causes` samt `onlyBy` unverändert | Worker schreibt den Auftrag ohne die Felder | U |
| A7 | Der abgelöste Stand lädt nicht, der neue ändert eine von zwei Regeln des Typs | beide genannt | allein die geänderte | U |
| A6 | Aktivierung scheitert nach dem Auftrag | kein Auftrag, Zähler unverändert | Auftrag in eigener Transaktion | U |
| B1 | Bestand ohne die Felder, offen und abgeschlossen; Upgrade zweimal | lesbar ohne `attributeIds` und mit 0; zweiter Lauf ohne Änderung | fehlend wird zu leerer Liste | I |
| D1 | Aktivierung in der Basiskomposition mit geänderter und unveränderter Regel | Auftrag nennt allein die geänderte | wie A1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4: `attributeIds` nennt die Attribute, deren Regel der Stand neu einführt oder ändert | A1 bis A3 |
| Nr. 4: `revision` ist der Rechtezähler in dieser Transaktion | A4, A6 |
| Nr. 4: Der Auftrag bleibt nach seinem Abschluss bestehen | P1, A5 |
| `SPEC-441` Nr. 6: `activationsOf` alle dieses Typs jedes Pakets, nach `revision` | P1 |
| Nr. 6: `updateActivation` ändert allein diesen Typ, per Compare-and-Set | P1 |
| Nr. 10: 32 Operationen in fünf Teilen | `make port-signaturen-check`, nach [slice-625](slice-625-beitraege-eines-vermerks-speichern.md) und [slice-637](slice-637-portablen-zugang-zu-vermerken-verlangen.md) |
| `SPEC-386` Nr. 9 a) (1): Fehlen dem Auftrag die Felder, gelten jedes berechnete Attribut des Typs und 0 | B1 für das Lesen; die Wirkung: [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) |
| `SPEC-300` Nr. 5: fremde Zeile verworfen, bevor etwas entsteht | H1 |
| [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md), Fitness Function | Ausnahme: prüft die Berechnung — [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) |
| `SPEC-041` f) (4): Lädt der abgelöste Stand nicht, gilt jede Regel als geändert | A7 |
| DoD Schreiben / Lesen / Bestand | A1 bis A7, D1 / P1 / B1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md),
[slice-625](slice-625-beitraege-eines-vermerks-speichern.md) und
[slice-637](slice-637-portablen-zugang-zu-vermerken-verlangen.md) liegen in `done/`, die angenommenen
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) und
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) liegen auf `main`,
[slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md)
(erfüllt) und
[slice-834](slice-834-freigabenachweis-im-audit-jedes-regelpakets-fuehren.md) liegen in `done/`; beide ändern
`RulePackageCatalog.kt`. Kein Slice in `in-progress/` nennt in §3 `RulePackageCatalog.kt`
oder ändert den Port `RecalculationStore`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Vergleich zweier Stände verlangt eine eigene Normalform der Ausdrücke; dann
  geht das Schreiben (A1 bis A3) in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Vorgänger eines Stands lässt sich in der Transaktion der Aktivierung nicht
  laden.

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

- Lädt der Vorgänger nicht, gelten nach `SPEC-041` f) (4) alle Attribute als geändert; den Ablauf baut
  [slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md),
  A7 prüft `attributeIds`. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`,
`blf-catalog`, `blf-engine`, das Testkit und `blf-persistence-postgresql`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle A5).

Alle berührten Sub-Areas GF.
