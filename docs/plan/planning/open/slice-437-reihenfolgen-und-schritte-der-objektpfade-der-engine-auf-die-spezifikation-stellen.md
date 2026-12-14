# Slice slice-437: Reihenfolgen und Schritte der Objektpfade der Engine auf die Spezifikation stellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Test-Slice ohne eigene Untergrenze; der Slice
schließt die Klasse, die slice-334 hinterlässt.

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** `SPEC-004` j) · `SPEC-123` a) · `SPEC-240` Nr. 1 · `SPEC-386` Nr. 4 und Nr. 9 a) ·
`SPEC-388` Nr. 3 · `SPEC-440` Nr. 2 e) und Nr. 5 l) bis n) · `SPEC-441` Nr. 2 a) und Nr. 4 b).

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von slice-334). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle aus slice-334 und der nachstehende Bestandsfall aus slice-321 prüfen eine Reihenfolge,
eine Schrittfolge oder ein „nichts geschrieben“ dort, wo die Spezifikation es zusagt. Für weitere Beobachtungen
tragen die Fälle Mengen und Ergebnisse, oder die Stelle steht als Reaktion in
[slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md).

Herkunft: Verifikation von [slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md), V-1.
Die Klasse „Fall hält das Ist fest, wo die Spezifikation schweigt“ kehrte nach F-2 bis F-4 in Varianten der
Reihenfolge wieder; der Review fand die Stellen, an denen die Klasse zuerst auftrat, nicht die Klasse. Drei Stellen
nannte die Verifikation:

(a) **Ordnung von `rightsChange.attributeIds`.** Zwei Fälle in `ObjectWriteBackTest` vergleichen die Liste mit
`["owner", "summary"]` für die übergebenen Kennungen `summary` und `owner`. Die Festlegungen tragen den Inhalt
des Audits. Die Entscheidung für den Vergleich steht in §3.

(b) **Schrittfolge beim Rückschreiben.** `ObjectWriteBackTest` verlangt die Folge Objekt, Ereignis, Mitschreibende,
Aufruferschritt, Audit. §3 bindet das letzte Audit an die Auditentscheidung und prüft den Abschluss der
Neuberechnung gegen seinen eigenen Vertrag.

(c) **Rückrollwirkung nach Freigabefehler oder verlorenem Update.** Beide Fälle prüfen derzeit die leere Spur
eines Doubles. §3 ordnet den Abbruch und den gebliebenen Fachstand der Transaktionsgrenze zu.

(d) **Erneut angeforderte bestehende Relation.** Der Bestandsfall „eine bestehende Relation anzulegen prüft nicht“
in `ObjectMutationCommandRightsTest` steht seit `a82599f2e` (slice-321) und war auf `d5071dac2` bereits vorhanden.
Der Fall prüft die unveränderte Relations-ID, das Ausbleiben der fachlichen Rechteprüfung und eine genaue Phasenliste.
Die [Nachschau zu Slice 416](../../../reviews/2026-12-14-slice-416-nachreview.md) N-2 und die
[Verifikation](../../../reviews/2026-12-14-slice-416-verifikation.md) V-1 belegen, dass die Phasen-Assertion bei
Weitergabe eines leeren Deltas anschlägt. Die Entscheidung nach `SPEC-440` Nr. 2 e) betrifft allein diese zusätzliche
Festlegung über den Mitschreibaufruf. Die beiden fachlichen Orakel bleiben erhalten.

Der Slice liest die in slice-334 hinzugefügten oder geänderten Fälle der zehn Testdateien und den Bestandsfall aus
(d) nach der Klasse. Der Diff von `d5071dac2` bis `6ef552c44` trägt die Abgrenzung. Je Fall werden die Assertions
auf Folge, Ordnung oder den Zustand nach einer Ausnahme gegen den zugehörigen Vertrag gelesen. §3 enthält die
Entscheidungen zu den benannten Ankern. Weitere Zeilen erhalten vor der Umsetzung einen Ausgang vom Architect.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Reaktion der Engine in der Spezifikation festlegen — das ist die Arbeit von slice-434; dieser Slice ordnet die
  Fälle der Klasse, er schreibt keine Festlegung.
- Keine Änderung von `src/main` — ein Fall, der nur mit einer geänderten Reihenfolge im Code grün wird, ist ein Befund
  für slice-434, nicht ein Anlass, den Code zu ändern.
- Keine Fälle der Mandantenkennung
  ([slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md)) und
  keine Fälle zu den DoD-Zeilen 2 und 3 von slice-334
  ([slice-439](slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md)) — andere Klassen
  mit eigenem Zustandsraum.
- Die Testquellen in `blf-engine` tragen den Diff von slice-334 und den Bestandsfall aus (d).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Klasse gelesen, Satztabelle: §3 trägt vor dem ersten Eingriff die Tabelle aller Fälle mit Assertion auf Ordnung,
      Schrittfolge oder „nichts geschrieben“ nach einer Ausnahme (Spalten: Fall, Stelle der Assertion, Art, Wortlaut der
      Spezifikation mit Stelle, Lesart, Ausgang `trägt` · `umgestellt` · `slice-434 Nr. <n>`), vollständig über die
      in slice-334 hinzugefügten oder geänderten Fälle und den Bestandsfall aus (d). Jeder einschlägige Satz der
      in §3 zitierten Stellen erhält eine Zelle mit Fall, eine Probe mit Träger oder eine Ausnahme mit Grund.
- [ ] Fälle: Bei `umgestellt` bleibt eine zulässige Folge mit gleichem Ergebnis grün. Eine fehlende oder doppelte
      zugesagte Wirkung macht den Fall rot. Bei `trägt` macht eine Verletzung der zugesagten Teilfolge den Fall
      rot. Ein Ausgang `slice-434` nennt dort die konkrete Reaktion und den Wortlaut ihrer Quellen. Die Stellen
      (a) bis (d) sind in §3 erfasst. In (d) bleiben die stabile Relations-ID und der übersprungene Vorteilscheck
      eigene Orakel.
- [ ] Tags: Jeder geänderte Fall trägt `@spec` mit der Stelle, die er prüft; die Stellennummer jedes Tags ist gegen den
      Wortlaut der Spezifikation gelesen (das Werkzeug prüft die Form und die Existenz der Kennung, nicht die Stelle,
      also weder Nummer noch Buchstabe); `make spec-abdeckung` ist gelaufen, die Matrix ist committet.
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/` und
      `stempel/`, dazu die Matrix `docs/developer/spec-abdeckung.md`; `src/main` bleibt unberührt.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/test/` (`ObjectWriteBackTest`, `ObjectDeletionCleanupTest` und die Testdateien mit Treffer aus der Tabelle unten) | update | Assertions auf Ordnung, Schrittfolge und „nichts geschrieben“ auf das Getragene einstellen |
| `spec/specification.md` | nur wenn der Architect eine Stelle in slice-434 einträgt: dort, nicht hier | Der Slice schreibt keine Festlegung |
| `docs/plan/planning/open/slice-434-*.md` | update, falls ein Ausgang `slice-434` | neue Nummer mit Wortlaut aller Stellen (nicht nur der ersten) |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über die zehn
Testdateien aus dem Diff von slice-334 (`git diff --name-only d5071dac2 6ef552c44 -- blf/core/blf-engine/src/test/`).
Die Zahlen erfassen den ganzen Dateibestand (`.kt` und `.java`). Die Fallzählung liest `@Test`, `@TestFactory`,
`@ParameterizedTest` und `@RepeatedTest` am Zeilenanfang,
Kennungen die `LH-`, `SPEC-` und Katalog-Kennungen im Text der Datei. Summe: 9 Dateien mit Fall (105 Fälle), davon 9 mit
`@spec` (105 Fälle), 0 mit Kennung im Kommentar (0) und 0 ohne Kennung (0); eine Hilfsdatei ohne Fall. Der Lauf misst am
Start neu (Schritt 12 von `implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben
Commit nach.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `EngineObjectWriterTest.kt` | 13 | 22 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-235 SPEC-236 SPEC-356 SPEC-440 SPEC-441 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `EvaluatorTest.kt` | 14 | 20 | SPEC-340 SPEC-460 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `InMemory.kt` | 0 | — | SPEC-441 | kein Fall, kein Tag-Ziel |
| `MutationReadViewTest.kt` | 10 | 13 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-388 SPEC-441 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `ObjectAttributeChecksTest.kt` | 4 | 6 | SPEC-126 SPEC-385 SPEC-440 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `ObjectDeletionCleanupTest.kt` | 6 | 12 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-125 SPEC-235 SPEC-240 SPEC-441 | `SPEC-388` Nr. 3, `SPEC-123`, `SPEC-440` Nr. 5 l), `SPEC-441` Nr. 2 a) (aus §Bezug); Zeilen am Start zu messen |
| `ObjectMutationCommandRightsTest.kt` | 22 | 5 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) SPEC-041 SPEC-356 SPEC-366 SPEC-386 SPEC-440 SPEC-441 SPEC-442 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `ObjectWriteBackTest.kt` | 8 | 13 | SPEC-041 SPEC-042 SPEC-123 SPEC-236 SPEC-386 SPEC-440 SPEC-441 | `SPEC-388` Nr. 3, `SPEC-123`, `SPEC-440` Nr. 5 l), `SPEC-441` Nr. 2 a) (aus §Bezug); Zeilen am Start zu messen |
| `RecalculationRightCheckTest.kt` | 19 | 18 | SPEC-386 SPEC-388 SPEC-402 SPEC-440 SPEC-441 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `RuleGraphCalculationPreviewTest.kt` | 9 | 7 | SPEC-172 SPEC-388 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |

### Entscheidungsbezug des Architects

Geprüfter Stand `1cc204347`. Die Ausgänge gelten für die genannten Assertionen und ihre Vertragsgrenzen.

- **(a) Audit-Kennungen — umgestellt.** In den beiden Fällen in `ObjectWriteBackTest` tragen `SPEC-123` a) und
  `SPEC-388` Nr. 3 den Inhalt von `rightsChange`. Beide permutierten Listen mit genau `owner` und `summary`
  erfüllen das Orakel. Menge und Anzahl machen eine fehlende, fremde oder doppelte Kennung sichtbar. Das leere
  Relationsfeld und der Fall ohne `rightsChange` bleiben eigene Beobachtungen.
- **(b) Audit als letzter Schritt — trägt.** Das Rückschreib-Audit bleibt nach der Fachwirkung und nach dem
  Aufruferschritt der letzte beobachtete Schreibschritt. Das trägt
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Nr. 1. Der Fall in
  `ObjectWriteBackTest` prüft das einmalige Audit und seine vorhandenen Inhaltsorakel.
- **(b) Genaue Vorsequenz — umgestellt.** `SPEC-440` Nr. 5 l) bis n) führt das Skript des ändernden Portaufrufs.
  `SPEC-004` j) bindet das Rückschreiben und den Abschluss des Auftrags an dieselbe Transaktion. `finish` im
  Rückschreibfall beobachtet den Aufruferschritt. Die Probe hält Objektzustand, Outbox, Mitschreibende und die
  Ausführung des Aufruferschritts mit ihrer jeweiligen Anzahl. Die genaue Position von `finish` unter den
  anderen Schritten vor dem Audit bleibt frei, soweit der zugesagte Ablauf und das Ergebnis gleich bleiben.
- **(c) Abbruch und Rückrollwirkung — umgestellt.** `ObjectDeletionCleanupTest` prüft beim Freigabefehler den
  Abbruch und den nach Rollback erhaltenen Stand der offenen Neuberechnungsdaten. `ObjectWriteBackTest` prüft
  die erhaltene Objektversion nach dem verlorenen Compare-and-Set und den unveränderten Ereignis- und Auditbestand.
  `SPEC-240` Nr. 1 bindet die Freigabe an die Löschtransaktion. `SPEC-441` Nr. 2 a) und Nr. 4 b) tragen
  Rücknahme und bedingtes Schreiben. Die Beobachtung an der `UnitOfWork`-Grenze braucht einen transaktionalen
  Testaufbau. Der Zähler eines direkt aufgerufenen Doubles belegt dessen Aufrufspur. Die Fehlerabbildung des
  Tresors bleibt bei
  [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
  Nr. 13. Die beobachtete fremde Mandantenkennung folgt weiterhin ihrer eigenen `ScopeViolation`-Festlegung.
- **(d) Stabile ID und Vorteilscheck — trägt.** `ObjectMutationCommandRightsTest` erhält die wiedergegebene
  Relations-ID nach `SPEC-440` Nr. 2 e) und den ausbleibenden `RightsChangeGuard.check` für das unveränderte
  Delta. Der Check nach `SPEC-386` Nr. 4 gilt der Änderung. Die Probe prüft den unveränderten Fachstand.
- **(d) Genaue Phasenliste — umgestellt.** `SPEC-440` Nr. 2 e) trägt das Ergebnis ohne neue Relation oder andere
  Wirkung. Ein Mitschreibaufruf mit leerem Delta und unverändertem Fachstand erfüllt dieses Orakel. Der Fall
  lässt diesen Aufruf zu und bleibt rot, wenn die Operation die Relation neu schreibt oder den Vorteilscheck
  für eine angebliche Änderung ausführt. Autorisierung und die getrennten Sperrgrenzen behalten ihre Träger.
- **Tokenfreigaben beim Löschen — umgestellt.** In `ObjectDeletionCleanupTest` vergleichen sowohl der Fall zum
  Löschen aller Versionen als auch der Fall zum Mandanten die Liste der Freigaben. `SPEC-240` Nr. 1 verlangt
  genau eine Freigabe je Token je gespeicherter Version. Eine Häufigkeitsprobe je Attribut und Token bewahrt auch
  zwei erforderliche Freigaben für denselben Token. Die genaue Reihenfolge bleibt bei
  [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) Nr. 12 zur Klärung.
  Die Scope-Prüfung beim fremden Zugriff trägt `SPEC-441` Nr. 2 g).

Vergleichsfälle mit ausdrücklicher Ordnungszusage bleiben erhalten. Die Kennungsordnung der Seiten in
`MutationReadViewTest` ist etwa durch `SPEC-388` Nr. 7 und `SPEC-441` Nr. 4 e) getragen. Die Prüfung
auf den unveränderten Zustand beim verlorenen Löschen in `ObjectMutationCommandRightsTest` läuft über
eine Transaktionsklammer und trägt bereits die Rückrollwirkung.

**Vor dem ersten Eingriff:** Der Implementer liest die Falländerungen im festen Diff aus §1 und den Bestandsfall
aus (d) am Startstand. Er hält in der Tabelle je Assertion den Fall, die Fundstelle, die Art, den Wortlaut, die
Lesart und den Ausgang fest. Der Architect entscheidet weitere Zeilen vor der Umsetzung. Der Zähltrigger in §4
nutzt die vollständige Tabelle.

**Zustandsraum der Probe je geänderter Stelle:** Eine zulässige Permutation oder wirkungslose interne Zusatzphase
bleibt grün. Fehlende, doppelte oder bleibende unerlaubte Wirkungen werden getrennt rot. Eine Umkehr einer
vertraglich zugesagten Teilfolge wird rot. Bei Rücknahme zählt der nach der Transaktion beobachtete Zustand.

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Jede Mutation einzeln, in einem Wegwerfbaum des
committeten Stands neben dem Repo (`AGENTS.md` §6), Sensor `:blf-engine:test` über `make test`-Wege des Moduls; bleibt
sie dort grün, läuft zusätzlich `:blf-testing:test`, und der Fall gehört dann in `blf-engine`, nicht dorthin
verschoben. Jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`, nach `free -g` und
`pgrep -ax make`, nie neben einem fremden `make`. Die Tabelle aus Stelle, Mutation und rotem Fall steht in §3; eine
Mutation, die grün bleibt, bekommt einen Fall oder steht in §7 als benannte Grenze mit Träger.

Erste Einzelproben für die Tabelle: permutierte und fehlende Audit-Kennung, Mitschreibende nach dem Audit,
leeres Delta beim erneuten Relationsaufruf sowie eine bleibende Outbox- oder Auditwirkung trotz verlorenem
Update. Die Farbe folgt dem Vertrag der jeweiligen Assertion. Ein nur versuchter und zurückgerollter
Schreibzugriff ergibt eine andere Beobachtung als eine bleibende Wirkung.


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
liegt in `done/` und ist auf `main` gemergt.
Die [Engine-Folge in Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten)
startet nach der Closure von Slice 337. Die Testdateien von `blf-engine` sind frei von laufenden Änderungen
in großem Umfang. Bei Konflikt mit
[slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) läuft zuerst die
Zusammenführung der Nummern, weil beide `ObjectWriteBackTest` berühren.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Tabelle der Fälle mit Assertion auf Ordnung oder Folge hat mehr als rund 30
  Zeilen mit Ausgang `umgestellt`; dann teilt der Planner nach Testdatei.
- `in-progress` → `open` (blockiert): Der Architect kann eine Zeile nicht entscheiden, ohne dass die Spezifikation
  die Reaktion nennt; dann entscheidet das slice-434 und die Zeile wartet dort.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Klasse hat weitere Varianten, die die Lesart „Ordnung, Folge, nichts geschrieben“ nicht fängt (etwa Zahlen von
  Aufrufen eines Doubles, Voreinstellungen). — **Ausgang:** weiter offen, bis der Lauf es zeigt; jede gefundene Variante
  wird in der Tabelle aus §3 zur Zeile und steht in §7 mit ihrer Art.
- Die Umstellung auf Mengenvergleich macht einen Fall schwächer, als es die Spezifikation zulässt. — **Ausgang:**
  die Mutationen „Element fehlt“ und „doppelt“ je Zeile belegen die Stärke; bleibt eine grün, bekommt die Zeile einen
  Fall.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen von
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (Klasse dieses Slice),
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert) — Befund an der ganzen Klasse schließen.

Alle berührten Sub-Areas GF.
