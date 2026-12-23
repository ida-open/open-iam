# Slice slice-417: Vermerk nach Verwerfen und Wiederaufnehmen eines Auftrags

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
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 a) (1) (Wiederaufnehmende) und (4) · `SPEC-004` f) und l) · `SPEC-441`
Nr. 6 i) · `POL-E2E-058` (k), (p), `POL-E2E-059` (b), (c), (i) im zweiten Aufbau, `POL-E2E-061` (a), (b), (d), (e),
`POL-E2E-063` (e) — gelesen, nicht geändert.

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

**Ziel:** Wer einen gescheiterten Auftrag verwirft oder wiederaufnimmt, löscht damit keine Urheber: Die Beiträge des
Auftrags stehen danach am Vermerk, und der Wert wird mit der nächsten Berechnung bestimmt, die besteht.

**Stand 2026-12-23, neu gefasst** nach [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md). Dass
ein Vermerk ohne `rejected` mit der nächsten bestandenen Berechnung endet, baut jetzt
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md). Hier bleiben die Fälle, die einen echten Erzeuger
brauchen: Den Vermerk des Verwerfens schreibt bis
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) allein das Testdouble von
`RecalculationJobPort`.

**Herkunft:** Review von
[slice-379](../done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md), F-1 und F-5.

**Zweiter Gegenstand, eine Entscheidung:** Ein Speicher ohne `PortableRecalculationBlocks` führt allein `TypedValue`;
bei einem Listenwert endet die Engine dort mit `POLICY_UNAVAILABLE` (`SPEC-441` Nr. 6 i)). Vor dem Start entscheidet
der Architect, ob das als benannte Grenze bleibt oder der portable Zugang für jeden Speicher der Komposition Pflicht
wird. Beide Speicher der Komposition führen ihn.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Port zum Verwerfen und Wiederaufnehmen —
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- Kein Ende des Vermerks und kein Ablösen — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) und
  [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md).
- Kein Bestätigen — [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md); hier wird es in
  `POL-E2E-058` (p) nur benutzt.
- Kein neuer Adapter ohne `PortableRecalculationBlocks` — die Entscheidung betrifft die Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Verwerfen:** Es setzt den Vermerk mit den Beiträgen des Auftrags, keinen davon `rejected`, oder ergänzt den
      bestehenden, in derselben Transaktion wie Wert, Urhebermenge, Zustand und Audit.
- [ ] **Wiederaufnehmen:** Der Auftrag nennt in `resumedBy` die Wiederaufnehmenden; bei der Aufgabe eines Vermerks
      kommen allein sie zu seinen Beiträgen.
- [ ] **Nachweis:** Die in „Berührte Spec-Stellen“ genannten Teilfälle bestehen mit dem Verwerfen des Hauptcodes.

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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt` | update | `resumedBy` am Auftrag; Signaturstand |
| `blf/core/blf-engine/src/main/` | update | Verwerfen und Wiederaufnehmen aus slice-522: Beiträge bilden und eintragen |
| `blf/testing/blf-testing/src/testFixtures/`, `blf/testing/blf-testing/src/main/`, `blf/adapters/driven/blf-persistence-postgresql/src/main/` | update | Feld in beiden Speichern, Schema, Vertragsfall |
| `blf/testing/blf-testing/src/test/` (`RecalculationBlockBaselineTest.kt`, `RecalculationBlockJobsTest.kt`, `BlockBaselineWorld.kt`), `blf/adapters/driven/blf-persistence-postgresql/src/integration/`, `referenzanwendung/src/durchstich/` | update | Zellen |
| `spec/specification.md` (`SPEC-441` Nr. 6 i)) | keine Änderung hier | die Entscheidung zum zweiten Gegenstand trägt der Architect vorher ein |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| V1 | Verwerfen ohne Vermerk; neben einem Vermerk mit `rejected`; neben einem ohne | Vermerk mit `baseline` gleich dem letzten bestimmten Wert und den Beiträgen; `baseline` und Beiträge bleiben, neue kommen hinzu; ebenso | je eine: Verwerfen entfernt die Beiträge (k); `rejected` gesetzt; `baseline` überschrieben | U |
| V2 | Auftrag mit zwei Attributen, der Wert des einen schon überholt | Vermerk allein am anderen | jedes Attribut des Auftrags | U |
| V3 | Auftrag aus offenen Einträgen: Verwerfen nimmt ihn heraus | Beiträge stehen am Vermerk, bevor der Eintrag entfällt; Folge der Schritte in einem Commit | Eintrag wird zuerst entfernt | U |
| V4 | Scheitern je Schritt: Vermerk, Wert, Urhebermenge, Zustand, Audit | Auftrag bleibt `QUARANTINED`, keine Teilwirkung, Wiederholung mit derselben `commandId` ohne Schaden | je Schritt eigene Transaktion | U, I |
| V5 | Listenwert als `baseline` | Vermerk entsteht | `POLICY_UNAVAILABLE` bei einem Speicher mit portablem Zugang | U |
| R1 | Wiederaufnehmen einmal, zweimal durch verschiedene Personen; nie | `resumedBy` vereinigt; fehlt | letzter ersetzt; leere Menge statt fehlend | U, I |
| R2 | Aufgabe eines Vermerks wiederaufgenommen; gewöhnlicher Auftrag wiederaufgenommen | allein die Wiederaufnehmenden kommen zu jedem Beitrag; dazu die Urheber ohne Eintrag | `resumedBy` ist kein Beitrag; Urheber der Aufgabe kommen zu den Beiträgen zurück (p) | U |
| Z1 | Die Teilfälle aus „Berührte Spec-Stellen“, je mit ihrer genannten roten Mutation | wie dort | wie dort, je Teilfall | U |
| D1 | `POL-E2E-058` (k) und `POL-E2E-061` (a) über den Port gegen PostgreSQL | wie dort | wie Z1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Nr. 9 a) (4): `baseline`, Beiträge nach (1), keiner `rejected`; bestehender Vermerk bleibt | V1 |
| (4): endet mit der nächsten Berechnung, die besteht | Z1; gebaut mit [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) |
| (1): Wiederaufnehmende bei der Aufgabe eines Vermerks | R2 |
| `SPEC-004` f): `resumedBy`, vereinigt mit früheren | R1 |
| `SPEC-004` l): Vermerk für jedes Attribut, dessen Wert noch aus dem verworfenen Stand stammt | V2 |
| l): Auftrag aus den Einträgen entfernt, nachdem die Beiträge in den Vermerken stehen | V3 |
| l): Alles gelingt oder nichts | V4 |
| `SPEC-441` Nr. 6 i): Ausgangswert in jeder Form | V5 |
| [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md), Fitness Function zum Vermerk | V1, Z1; der Port: [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function, Teilfälle mit Verwerfen und Wiederaufnehmen | Z1 |
| DoD Verwerfen / Wiederaufnehmen / Nachweis | V1 bis V5 / R1, R2 / Z1, D1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md),
[slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md),
[slice-622](slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md) und
[slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) liegen in `done/`, die Entscheidung zum
zweiten Gegenstand (§1) steht fest, und kein Slice in `in-progress/` nennt in §3 `RecalculationRunner.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) beginnt; dort endet nach einer Löschung
ein solcher Vermerk mit der gelungenen Neuberechnung (`SPEC-998` Nr. 4 b)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `resumedBy` mit Speicher und Schema geht als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Das Verwerfen aus
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) läuft nicht in einer Transaktion
  mit dem Wert.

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

- Das Verwerfen aus [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) setzt den
  Vermerk zunächst ohne die Beiträge einzelner Stellen; bis zu diesem Slice gilt die Form des Bestands — **Ausgang:**
  bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
das Testkit, `blf-persistence-postgresql` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle V3).

Alle berührten Sub-Areas GF.
