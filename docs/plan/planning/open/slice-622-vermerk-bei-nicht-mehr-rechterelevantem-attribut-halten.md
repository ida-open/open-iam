# Slice slice-622: Vermerk halten, wenn das Attribut nicht mehr rechterelevant ist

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
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 1 und Nr. 9 a) (2), (3) · `SPEC-004` j). Der Architect ändert `SPEC-386` vor
dem Start (Hinweis in §1).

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

**Stand 2026-12-23, vor dem Start anzupassen:** Der Architect hat die Frage in §6 beantwortet. Ein abgewiesener Wert
bleibt zurückgehalten, gleich welches Modell aktiv ist. Ohne Abweisung endet der Vermerk mit dem nächsten bestimmten
Ergebnis. Wortlaut und Prüffall `POL-E2E-063` stehen im Entwurf auf dem Zweig `spec-vermerk` und sind noch in der
Nachschau. Der Slice startet nach der Annahme; vorher werden die Zellen, vor allem H5, an den Wortlaut angepasst.

**Ziel:** Ein berechneter Wert, der wegen eines Vorteils unbestimmt ist, bleibt unbestimmt, bis sein Vermerk endet. Das
gilt auch, wenn das aktive Berechtigungsmodell das Attribut zwischendurch nicht mehr liest.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`): Eine Person erhält ein Recht aus einem Wert, den die Prüfung abgewiesen
hat, weil ein Modellwechsel hin und zurück ihn ungeprüft ins Objekt bringt.

**Ablauf, der zu belegen ist:**

1. Modell M1 liest X. Eine Berechnung gäbe U einen Vorteil: X wird unbestimmt, ein Vermerk entsteht.
2. Modell M2 wird aktiv und liest X nicht. X ist damit nicht mehr rechterelevant.
3. Eine weitere Berechnung ändert allein Werte, die nicht rechterelevant sind. Dann öffnet
   `RecalculationRunner.completeHeld` keine Prüfung, und `writeWithoutGuard` schreibt X. Der Vermerk bleibt stehen.
4. M1 wird wieder aktiv. X trägt schon den Wert zu Gunsten von U. Jede weitere Berechnung ergibt denselben Wert, ändert
   nichts und prüft deshalb nichts.

Schritt 1 bis 3 belegt die Verifikation mit einer Probe. Schritt 4 ist nur am Code gelesen. Ändert dieselbe Berechnung
auch einen rechterelevanten Wert, läuft die Prüfung, und X bleibt richtig unbestimmt.

**Herkunft:** Verifikation von
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md),
V-4. Der Ablauf bestand schon vor slice-582. `SPEC-386` Nr. 9 a) (2) sagt: Ohne Ende des Vermerks „schreibt keine
Berechnung den Wert“; eine Ausnahme für nicht rechterelevante Attribute nennt sie nicht.

**Warum ein eigener Slice:** [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md)
schließt das Ende des Vermerks aus und hat schon drei Liefer-Punkte. Hier geht es um den Schreibweg ohne Prüfung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Neuschreiben der Eingaben — das trägt
  [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md).
- Keine Prüfung aller Werte beim Aktivieren eines Modells — die Aktivierung hat eigene Regeln (`SPEC-384` Nr. 5). Hier
  geht es allein um Werte mit Vermerk.
- Keine Änderung der Urheber im Ereignis — das trägt
  [slice-619](slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md).
- Keine eigene Änderung der Spezifikation — sie kommt mit dem Entwurf des Architects (Hinweis oben).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ablauf belegt:** Ein Test führt die vier Schritte aus §1 aus und zeigt auf dem Stand vor der Änderung, ob U am
      Ende das Recht hat. §7 nennt das Ergebnis.
- [ ] **Halten:** Besteht ein Vermerk, schreibt keine Berechnung den Wert, gleich ob das aktive Modell das Attribut
      liest und ob eines aktiv ist. Der Vermerk endet allein nach `SPEC-386` Nr. 9 a) (2). Die übrigen Werte derselben
      Berechnung werden geschrieben.
- [ ] **Nachweis am ganzen Weg:** Nach dem Wechsel zu M2 und zurück zu M1 bleibt U das Recht verweigert, in
      `make e2e-embedded`.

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt`, `RecalculationRightCheck.kt` | update | Attribute mit Vermerk auch ohne Prüfung zurückhalten; Ende des Vermerks auf diesem Weg |
| `blf/testing/blf-testing/src/test/` (`RecalculationBlockBaselineTest.kt`, `BlockBaselineWorld.kt`) | update | Zellen A und H, Wechsel des Modells im Aufbau |
| `referenzanwendung/src/durchstich/` | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, D `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| A1 | Ablauf aus §1, Schritt 1 bis 4 | X bleibt unbestimmt, U ohne Recht, Vermerk besteht | X wird ohne Prüfung geschrieben (heutiger Stand) | U |
| H1 | Vermerk an X; Modell liest X nicht; kein Modell aktiv | je: Wert unbestimmt, Vermerk unverändert, Auftrag `COMPLETED` mit Audit `REJECTED` | halten allein bei rechterelevantem Attribut, je Fall eine | U |
| H2 | wie H1, die Berechnung ändert auch Y ohne Vermerk | Y neu, X unbestimmt | ein gehaltenes Attribut verwirft jeden Wert | U |
| H3 | wie H1, die Berechnung ändert zugleich ein rechterelevantes Z | X unbestimmt wie in H1 | X nur auf einem der beiden Wege gehalten | U |
| H4 | wie H1, die Berechnung ergibt `baseline` | Wert bestimmt, Vermerk beendet | Ende allein auf dem Weg mit Prüfung | U |
| H5 | wie H1, jede Eingabe neu geschrieben | nach Antwort auf die Frage in §6 | nach Antwort | U |
| H6 | Vermerk in Mandant B, Modellwechsel und Berechnung in A | A ohne Einfluss des Vermerks | Vermerk ohne Mandant gesucht | U |
| D1 | A1 gegen PostgreSQL mit echter Aktivierung beider Modelle | Lesen bleibt `ACCESS_DENIED` | wie A1 | D |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, aus dem dann geltenden Wortlaut.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) und
[slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) liegen in `done/`, die Antwort auf
die Frage in §6 ist angenommen und steht mit `POL-E2E-063` auf `main`, die Zellen sind danach angepasst,
und kein Slice in `in-progress/` nennt in §3
`RecalculationRunner.kt` oder `RecalculationRightCheck.kt`.
[slice-619](slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md)
und [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) ändern dieselben Klassen; nie
zugleich.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Ende des Vermerks auf dem Weg ohne Prüfung verlangt eine Änderung am Port
  `RightsChangeGuard`; dann zuerst allein das Halten.
- `in-progress` → `open` (blockiert): A1 zeigt einen anderen Weg zum Recht, als §1 beschreibt, und die Festlegung deckt
  ihn nicht.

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

**Fragen an den Architect, vor dem Start zu beantworten:**

1. Liest das aktive Modell das Attribut nicht, kann die Prüfung keinen Vorteil finden. Darf ein Vermerk in dieser Zeit
   enden, weil alle Eingaben neu geschrieben sind (H5)? Dann stünde der Wert nach einer Rückkehr zum früheren Modell
   ungeprüft da. Oder endet er bis dahin allein mit `baseline` und dem Bestätigen?

Risiken:

- Schritt 4 aus §1 bestätigt sich nicht; dann bleibt der Widerspruch zum Wortlaut, aber ohne Folge für Rechte —
  **Ausgang:** bei der Closure.
- Der Entwurf zu slice-618 ändert Form und Ende des Vermerks. Zellen und Dateien sind nach seiner Annahme gegen den
  geltenden Wortlaut zu lesen — **Ausgang:** bei der Closure.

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
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle H3).

Alle berührten Sub-Areas GF.
