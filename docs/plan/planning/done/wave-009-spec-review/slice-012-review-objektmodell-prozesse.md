# Slice slice-012-review-objektmodell-prozesse: Review: Objektmodell, Regeln und Prozesse

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-009-spec-review.

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

**Berührte Spec-Stellen:** die Abschnitte von `spec/specification.md` und `spec/architecture.md`, die die
Rückverfolgbarkeit der
Spezifikation den Anforderungen aus §Bezug zuordnet.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Anforderungen aus §Bezug samt ihren Stellen in Spezifikation und Sicht sind einmal geprüft, und kein
HIGH ist offen,
das nicht ein Slice in `open/` führt. Zusagen, Ports und Funktionen, die aus den Befunden der Berichte oder aus
Entscheidungen des Nutzers dazu folgen, gehören zum Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anforderungen anderer Gebiete — eigene Slices der Welle.
- Neue Messungen an Zielsystemen oder Werkzeugen — sie gehören in den Slice, der das Teil baut.
- Zusagen und Funktionen, die aus keinem Befund und keiner Entscheidung dazu folgen — ein Review prüft den Bestand.
- Die Gegenstände von `slice-006` bis `slice-010` — sie bleiben in `open/`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein Bericht unter `docs/reviews/` führt zu jeder Anforderung aus §Bezug einen Befund oder Negativbefund.
- [x] Jedes HIGH ist behoben oder wird von einem Slice in `open/` außerhalb der Welle geführt;
      jedes MEDIUM ist behoben oder in der Closure-Notiz
      begründet verschoben, mit Slice in `open/`.
- [x] Der Bericht der Nachschau allein der behobenen Stellen liegt unter `docs/reviews/`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Für diesen
      Slice ist es der Bericht aus dem ersten Punkt; ein zweites volles Review gibt es nicht.
- [x] Doku-Update in `docs/user/`, falls eine Korrektur ein dort beschriebenes Verhalten berührt.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/reviews/<Datum>-slice-012.md` | neu | Bericht nach der Vorlage des Review-Berichts |
| `spec/` | update | allein Stellen mit HIGH oder MEDIUM |
| `docs/plan/adr/`, `docs/user/` | update | allein, soweit eine Korrektur in `spec/` sie berührt |
| `docs/plan/planning/open/` | neu / update | verschobene Befunde |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

Weitere Dateien dieses Slice:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.harness/skills/reviewer.md` | update | vierte Prüffrage (prüfbar), Grundlage des Folgelaufs |
| `docs/plan/planning/done/wave-009-spec-review.md` | update | Ziel der Welle um die vierte Prüffrage; Ausschluss in §6 |
| `docs/plan/planning/open/slice-018-bedrohungsmodell-zustellung-ports.md` | neu | Bedrohungsmodell zu den neuen Wegen und Ports |
| `docs/plan/planning/open/slice-019-rueckweg-zustellung-im-prozess.md` | neu | Rückweg zur Zustellung im Prozess (zu `N-2`) |
| `docs/plan/planning/open/slice-020-eigener-weg-verbraucher-neuberechnung.md` | neu | zwei Verbote ohne Ausweg |
| `docs/plan/planning/open/slice-021-grenzen-der-korrelationskennung.md` | neu | `T-2` und `T-3` |

**Nachschau** (`2026-11-30-slice-012-nachschau.md`, vom Nutzer entschieden): `N-1` bis `N-7` und die Ordnung
gesammelter Zahlen. `N-1` Voraussetzung gleicher Verbraucher; `N-2` keine Zustellung im Prozess in einer Installation
mit Broker; `N-3` ein Verbraucher hält keine Prozessinstanz auf, mit Metrik und Log; `N-4` Auslöser des Aufräumens;
`N-5` Platz der neuen Sperren in der Sperrreihenfolge; `N-6` Grenze allein bei abweichenden Uhren und
Aufbewahrungsfrist; `N-7` bestätigt, ohne Änderung. Zahlen werden numerisch geordnet. LOW bleiben. Das
Bedrohungsmodell wird nur als Slice angelegt.

**Nach der Nachschau** (vom Nutzer entschieden): Das Lastenheft sagt auch die Voraussetzung zum Prozesskern ohne
Messaging-Broker zu; der Rückweg zur Zustellung im Prozess ist als `slice-019` angelegt.

**Verifikation** (`2026-11-30-slice-012-review-objektmodell-prozesse-verifikation.md`):

- **Grundsatz** (Nutzerentscheidung): Open IAM ist ein Framework; ohne Ausweg wird nur verboten, was eine zugesagte
  Eigenschaft (Sicherheit, Audit, Mandantentrennung) schützt.
- **Korrelationskennung:** UUID ist der Default. `CORRELATION_ID_TOKEN_MAX_LENGTH` (36 bis 128) legt bei der
  Initialisierung ausdrücklich die andere Form fest: Zeichen aus `[A-Za-z0-9._:-]`. Dass eine solche Kennung keine
  Personendaten trägt, ist nicht zugesagt. Pflichtfall für Default, Abweichung und Abweisung; `docs/user/`.
- **`V-1`:** Anwenderdoku zum Warten auf ein Ereignis, zu den Fehlern von `validate` und `evaluate`, zu
  `process.read` und `recalculation.resume`. **`V-5`:**
  [`LH-FA-09.a`](../../../../spec/specification.md#lh-fa-09a--framework-als-eingebundene-bibliothek)
  Schritt 4 nach `M-10`. **`V-3`:** §1 und §3.
- **`slice-020`** wird angelegt, nicht umgesetzt.

**Gezielte Prüfung** (`2026-11-30-slice-012-nachschau-2.md`), nach Ende-Regel 7 des Leitfadens:

- **`T-1`** wird behoben: Das Merkmal des Brokers entsteht als letzter Schritt der Initialisierung, der scheitern kann;
  mit seinem Commit ist sie erfolgreich abgeschlossen. Eine gescheiterte oder zurückgerollte hinterlässt keines.
  Pflichtfall `E2E-047`; Lastenheft, Spezifikation,
  [`ADR-0055`](../../adr/0055-messaging-port-ohne-produktvorgabe.md) und `docs/user/` folgen.
- **`T-2`, `T-3`** werden nicht behoben; `slice-021` in `open/` führt sie. LOW und INFO bleiben.
- **Welle §6** schließt neue Zusagen und Funktionen aus, soweit sie nicht aus Befunden oder Entscheidungen des Nutzers
  folgen.

**Korrekturen** zu den Berichten `2026-11-30-slice-012.md` (`H-`, `M-`, `I-`) und `…-folgelauf.md` (`F2-`): alle HIGH
und MEDIUM und `I-1`. LOW und übrige INFO bleiben. Kein MEDIUM wird verschoben. Out-of-Scope wie §1; die Berichte
bleiben unverändert.

- **Entschieden vom Nutzer:** `H-1` Vormerken eines erwarteten Ereignisses vor der Instanz; `H-4` abgelaufener
  Schlüssel wird bei der Aktivierung abgewiesen; `M-9` Zustellung im Prozess ohne Messaging-Adapter; `M-10` „ohne
  Netzwerk“ gilt für den Kern; `M-11` die Stufe „Prüfung“ entfällt; `I-1` die Aufbewahrungsfrist wirkt nie auf die
  Neuberechnung; `F2-H-1` Pflichtfeld in einer Erweiterung wird abgewiesen, das Lastenheft folgt.
- **Lastenheft** (0.85.0): aus den Berichten `H-1`, `M-6`, `M-9`, `M-10`, `M-11`, `I-1`, `F2-H-1`; aus der Nachschau
  `N-1`, `N-2`, `N-3`, `N-6`; danach die Voraussetzung zum Prozesskern und die festlegbare Form der
  Korrelationskennung; nach der gezielten Prüfung `T-1`. Sonst keine geänderte Zusage.
- **Ports und Signaturen** in der Spezifikation: `H-3` (Neuberechnungsaufträge lesen und wiederaufnehmen), `M-3`
  (Introspection, Snapshot-Vergleich), `M-4` (Abhängigkeitsanalyse), `M-7` (Status der Prozessinstanzen), `M-8`
  (fällige Prozessarbeit über `BackgroundWorkPort`), `M-9` (Verbraucher im Prozess).
- **Festlegungen:** `H-2` Elementtyp im Snapshot; `H-5` Audit der gescheiterten Prüfung beim Laden; `M-1` vollständige
  Klassifikation; `M-2` primitive Java-Typen; `M-5` Ordnung der Sammlung nach Werten; `M-6` Form der
  Korrelationskennung.
- **`I-1`:** Die vorhandene Spezifikation trägt es nicht (mit Messaging-Adapter entsteht der Auftrag allein aus dem
  Ereignis). Kleinste Ergänzung: die offenen Urheber, die jede Mutation schon festhält, führen Ursache und Ereignis; ein
  Worker legt daraus die Aufträge an, deren Ereignis nicht mehr wirken kann.
- **Pflichtfälle** in der Spezifikation, je nach Prüfung des Bestands neu oder an eine vorhandene Zeile angefügt:
  `F2-H-1`, `F2-M-1` bis `F2-M-16` und je Korrektur oben. Prüffrage vier allein für Zusagen des Lastenhefts.
- **Sicht:** `F2-M-17`, `F2-M-18` und die Stellen, die die Korrekturen berühren.
- **Nachzug:** `docs/plan/adr/` (Status `Proposed`) und `docs/user/`, soweit beschriebenes Verhalten sich ändert.
- **Sensor:** `make docs-check` je Etappe, am Ende `make gates` und `make doc-trace`. Wächter werden nicht geändert.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-011-review-leitfaden-spec` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Auch ein Folgelauf deckt die ungeprüften Teile des Gebiets
  nicht.
- `in-progress` → `open` (blockiert — Carveout?): Ein HIGH verlangt eine Entscheidung des Nutzers, die nicht vorliegt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt. — **Ausgang:** weiter offen:
  → `BEO-ALL/zusage-ohne-prueffall`; die kritischen Festlegungen der Spezifikation dieses Gebiets sind nicht gegen
  Pflichtfälle gehalten.
- Die Korrekturen erzeugen Fehler, die die Nachschau der behobenen Stellen nicht sieht. — **Ausgang:**
  eingetreten: slice-021, slice-022 (die behobenen HIGH und MEDIUM stehen in den Berichten).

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

- **Was hat funktioniert:** Review und Folgelauf fanden 7 HIGH und 29 MEDIUM; die gezielten Prüfungen nach der
  Nachschau fanden mit T-1 ein weiteres HIGH, das sonst im Stand geblieben wäre. Alle HIGH sind behoben.
- **Was ging anders als geplant:** Der erste Lauf nannte keinen Folgelauf, obwohl Teile der Sicht offen waren, und
  führte eine Stelle ohne Befund, an der der Folgelauf ein HIGH fand. Nach der Nachschau kamen Änderungen am
  Lastenheft hinzu; sie sind in zwei gezielten Läufen geprüft. N-7 ist durch Bestätigung ohne Änderung erledigt.
- **Freigaben des Nutzers:** 2026-11-30: I-1 als HIGH; die Entscheidungen zu H-1, H-4, M-9, M-10, M-11, F2-H-1, N-1
  bis N-7, Sortierung, Satz zum Prozesskern, Form der Korrelationskennung, gezielte Prüfung nach der Nachschau, die
  Festlegungen des Bearbeiters; vierte und fünfte Prüffrage des Leitfadens ab slice-013.
- **Steering-Loop-Eintrag:** Reviewer-Leitfaden geschärft: Prüfbarkeit von Zusagen und kritischen Festlegungen,
  eigener Weg der Anwendung, gezielte Prüfung nach Änderungen am Lastenheft nach der Nachschau.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/zugesagte-handlung-ohne-port`,
  `BEO-ALL/zusage-ohne-prueffall` und `BEO-ALL/korrektur-erzeugt-neue-luecke` neu angelegt, je mit
  `evidence/slice-012.md` (je 1×); `evidence/slice-012.md` in `BEO-ALL/regel-verweist-auf-fehlende-zuordnung` ergänzt
  (2×).
- **Folge-Slices:** slice-018 (Bedrohungsmodell), slice-019 (Rückweg zur Zustellung im Prozess), slice-020 (eigener
  Weg), slice-021 (Grenzen der Korrelationskennung), slice-022 (Restore ohne Broker-Merkmal).
- **Risiken aus §6:** eines weiter offen, eines eingetreten.
- **Offen:** LOW und INFO der Berichte. Der Grundsatz, dass allein zugesagte Eigenschaften ein Verbot ohne Ausweg
  tragen, steht im Leitfaden als Prüffrage, in keiner ADR und in keiner Konvention.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
