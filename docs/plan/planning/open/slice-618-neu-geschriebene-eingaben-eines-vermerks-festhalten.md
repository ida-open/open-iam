# Slice slice-618: Beiträge jeder Berechnung am Vermerk führen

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
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 e), Nr. 9 a) Grundsatz und Grenze, (1) „Beiträge“ und „Führen“ (Satz 1) ·
`SPEC-402` Nr. 7 c) (2) · `SPEC-004` j) · `POL-E2E-058` (c), (j), `POL-E2E-059` (a) — gelesen, nicht geändert.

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

**Ziel:** Jede Berechnung nennt je Attribut, welche geänderten Stellen in seinen Wert eingehen und wer sie geändert
hat, und trägt das am Vermerk ein, auch wenn sie das Ergebnis allein zurückhält.

**Stand 2026-12-23, neu gefasst:** Dieser Plan setzte früher eine Angabe `rewritten`;
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) ersetzt sie durch Beiträge. Der frühere
Umfang liegt jetzt in fünf Slices: Speicherform [slice-625](slice-625-beitraege-eines-vermerks-speichern.md) und
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md), dieser,
[slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) und
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md). Den Dateinamen behält der Plan, weil andere ihn
verlinken.

**Sicherer Zwischenstand:** Hier wird nichts abgelöst und nichts beendet. Ein Vermerk endet wie bisher allein mit
`baseline`. Es bleiben eher mehr Werte unbestimmt, und niemand gewinnt.

**Herkunft:**
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), Zelle
E5: Ein Vermerk endet heute allein, wenn die Berechnung wieder den letzten bestimmten Wert ergibt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Beiträge aus Transaktionen außerhalb einer Berechnung —
  [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md).
- Kein Ablösen, kein `rejected`, kein neues Ende — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md).
  Beiträge über berechnete Eingaben werden hier weitergegeben, aber erst mit
  [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) abgelöst.
- Keine Regel als Beitrag in einem Auftrag, der nicht aus ihrer Aktivierung stammt —
  [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md).
- Keine engeren Urheber am Ereignis —
  [slice-619](slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md); bis dahin trägt es die
  vereinigte Menge wie heute.
- Kein Beitrag von Wiederaufnehmenden —
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Bilden:** Zu jedem berechneten Attribut entstehen seine Beiträge nach `SPEC-386` Nr. 9 a) (1), über
      berechnete Eingaben mit deren nicht berechneten Stellen.
- [ ] **Eintragen:** Jede Berechnung, die einen Vermerk anlegt oder vorfindet und nicht beendet, trägt sie ein; ein
      hinzugekommener Beitrag schreibt auch die Urhebermenge der Position.
- [ ] **Weitergeben:** Der offene Eintrag eines berechneten Attributs, das sich geändert hat, trägt dessen Beiträge.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationInputs.kt` | update | aus offenen Einträgen Beiträge je Attribut bilden |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationPreparation.kt` | update | je Attribut die gelesenen Eingaben statt der Eingaben des ganzen Auftrags |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockNotes.kt`, `RecalculationRightCheck.kt`, `RecalculationRunner.kt` | update | eintragen in jedem Ausgang, Urhebermenge ergänzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectWriteBack.kt`, `RecalculationScheduler.kt` | update | `contributions` am offenen Eintrag |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest.kt`, `RecalculationRightCheckUnknownTest.kt`), `blf/testing/blf-testing/src/test/` (`RecalculationBlockJobsTest.kt`, `RecalculationAuthorsTest.kt`, `BlockBaselineWorld.kt`) | update | Zellen B, F und E |
| `referenzanwendung/src/durchstich/` (`ModelRecalculationPostgresTest.kt`) | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| B1 | offener Eintrag eines Attributs; einer Relation; beide am eigenen und an einem anderen Objekt | Stelle mit `revision` und Urhebern des Eintrags | je Art eine Auslassung; `revision` des Auftrags statt des Eintrags | U |
| B2 | Eintrag der Anlage: A liest zwei Attribute, eines nicht gesetzt; mit und ohne `$id` | je gelesenes Attribut ein Beitrag; das Bestehen allein mit `$id` | allein gesetzte Attribute; Bestehen immer | U |
| B3 | Eingabe ist berechnet, ihr Eintrag nennt zwei Beiträge (`POL-E2E-059` (a), Eintragen) | beide Stellen am Vermerk, U genannt | berechnete Eingabe selbst als Stelle mit ihrem jüngsten Schreiber | U |
| B4 | Ein Auftrag rechnet X und danach A, das X liest; X ändert sich; X bleibt gleich | Beiträge von X auch bei A; keine von X | allein offene Einträge zählen; auch bei gleichem X | U |
| B5 | Eine Sicht berechnet eine Eingabe selbst (ruhende Beziehung) | deren Beiträge bei A | selbst berechnete Eingabe übergangen | U |
| B6 | Auftrag mit Urhebern, die kein Eintrag nennt, der ihn führt; kein sonstiger Beitrag | zu jedem Beitrag; sonst an der Stelle der Regel mit der `revision` ihres jüngsten Aktivierungsauftrags | Urheber gehen verloren; Stelle ohne `packageId` | U |
| B7 | Auftrag aus einer Aktivierung: Regel neu, geändert, unverändert (`POL-E2E-058` (j), Eintragen) | Regel ist Beitrag mit Urhebern der Aktivierung; bei unveränderter nicht | Aktivierung ist kein Beitrag; jedes Attribut des Typs | U |
| B8 | Zwei Attribute eines Auftrags mit getrennten Eingaben, beide erhalten einen Vermerk | jedes allein seine Beiträge | Beiträge des ganzen Auftrags an beiden | U |
| F1 | Vermerk entsteht aus Vorteil; aus überschrittener Grenze | Beiträge der Berechnung am Vermerk | allein bei Vorteil | U |
| F2 | Vermerk besteht, die Berechnung hält ihr Ergebnis zurück und wäre für sich ohne Vorteil (`POL-E2E-058` (c), Eintragen) | Beitrag an E3 kommt hinzu | zurückgehaltenes Ergebnis trägt nichts ein | U |
| F3 | Ergebnis nach dem Vorrang aus `SPEC-004` j) ausgelassen, Vermerk besteht | Beitrag kommt hinzu, Wert und Berechnungsstand unverändert | ausgelassenes Ergebnis trägt nichts ein | U |
| F4 | Beitrag derselben Stelle: gleiche `revision`; höhere; niedrigere | Urheber vereinigt; beide nebeneinander; beide nebeneinander | die jüngere ersetzt die ältere schon hier | U |
| F5 | Wiederholung desselben Auftrags; Auftrag ohne neuen Beitrag | weder Vermerk noch Urhebermenge geschrieben; der Berechnungsstand ist festgehalten | jede Berechnung erhöht `version`; ohne neuen Beitrag kein Berechnungsstand | U |
| F6 | `unknown` und gebundener Urheber (`onlyBy`) im Eintrag | unverändert am Beitrag und in der Urhebermenge | `unknown` allein am Vermerk | U |
| F7 | Ergänzung scheitert an der `version`; Abschluss scheitert an der Lease | keine Teilwirkung; der Eintrag nennt den Auftrag weiter | Auftrag wird vor dem Eintragen entfernt | U |
| F8 | Die Berechnung ergibt `baseline`, während andere Beiträge stehen | Vermerk beendet, wie bisher | Eintragen verhindert das Ende | U |
| E1 | Zurückschreiben ändert X, lässt Z gleich | Eintrag zu X mit seinen Beiträgen, keiner zu Z; Eintrag eines nicht berechneten Attributs ohne `contributions` | Eintrag mit den Urhebern des Auftrags allein | U |
| D1 | B3 und F2 gegen PostgreSQL | Vermerk nennt U an der nicht berechneten Stelle, U ohne Recht | wie B3 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Nr. 9 a) Grundsatz: Jede Änderung, mit der eine Berechnung seit `baseline` rechnet, steht am Vermerk | F1 bis F4; spätere Änderungen einer geführten Stelle: [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) |
| Grundsatz: gilt gleich, ob geschrieben, abgewiesen, über der Grenze, zurückgehalten, unbestimmt oder verworfen | F1, F2, F3; unbestimmt: [slice-622](slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md); verworfen: [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) |
| Grenze: Kein Beitrag ist eine Änderung, mit der keine Berechnung rechnet | B4 (X bleibt gleich), B8 |
| Ein Beitrag, den eine Berechnung neu hinzufügt, schreibt das Attribut nach `SPEC-402` Nr. 7 c) (2), auch ohne neue Version | F5, F6 |
| (1) offene Einträge der gelesenen Eingaben; Eintrag der Anlage | B1, B2, B3 |
| (1) Beiträge jedes berechneten Attributs desselben Auftrags | B4 |
| (1) Regel im Auftrag ihrer Aktivierung | B7; in jedem anderen Auftrag: Ausnahme, [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) |
| (1) von einer Sicht selbst berechnetes Attribut | B5 |
| (1) Urheber eines Auftrags ohne Eintrag; Attribut ohne sonstigen Beitrag | B6; Wiederaufnehmende: Ausnahme, [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) |
| (1) Nach dem Bestätigen trägt der Eintrag die Bestätigenden zusätzlich | Ausnahme: [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) |
| (1) Führen, Satz 1: eintragen auch bei zurückgehaltenem und ausgelassenem Ergebnis | F2, F3 |
| Bei gleicher Stelle und `revision` werden die Urheber vereinigt | F4 |
| Nr. 8 e): `contributions` allein am Eintrag eines berechneten Attributs | E1 |
| `SPEC-004` j): zurückgehaltenes Ergebnis ohne neuen Beitrag vereinigt keine Urhebermenge, hält aber den Berechnungsstand fest | F5 |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), `POL-E2E-058` und `POL-E2E-059` | B3, B7, F2 für das Eintragen; die Fälle als Ganzes: [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) und [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| DoD Bilden / Eintragen / Weitergeben | B1 bis B8 / F1 bis F8, D1 / E1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md),
[slice-625](slice-625-beitraege-eines-vermerks-speichern.md) und
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) liegen in `done/`, und kein Slice in
`in-progress/` nennt in §3 `RecalculationRunner.kt`, `RecalculationRightCheck.kt` oder `ObjectWriteBack.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Eingaben je Attribut lassen sich nicht ohne Umbau der Vorbereitung bestimmen;
  dieser Umbau geht dann als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Eine Eingabe tritt auf, die keine der vier Arten einer Stelle ist.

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

- Vermerke wachsen bis [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md), weil nichts abgelöst wird —
  **Ausgang:** bei der Closure.
- Der Code sammelt die Eingaben heute je Auftrag; je Attribut kommen mehr Lesungen der Vorbereitung hinzu —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dessen
Tests, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle F3).

Alle berührten Sub-Areas GF.
