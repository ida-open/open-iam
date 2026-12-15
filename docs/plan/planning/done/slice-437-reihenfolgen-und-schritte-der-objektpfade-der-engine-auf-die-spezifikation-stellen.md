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

**Verantwortlich:** Codex (Implementer, Zweig `slice-437-umsetzung`).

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
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md).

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
  ([slice-439](../in-progress/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md)) —
  andere Klassen mit eigenem Zustandsraum.
- Die Testquellen in `blf-engine` tragen den Diff von slice-334 und den Bestandsfall aus (d).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Klasse gelesen, Satztabelle: §3 trägt vor dem ersten Eingriff die Tabelle aller Fälle mit Assertion auf Ordnung,
      Schrittfolge oder „nichts geschrieben“ nach einer Ausnahme (Spalten: Fall, Stelle der Assertion, Art, Wortlaut der
      Spezifikation mit Stelle, Lesart, Ausgang `trägt` · `umgestellt` · `slice-434 Nr. <n>`), vollständig über die
      in slice-334 hinzugefügten oder geänderten Fälle und den Bestandsfall aus (d). Jeder einschlägige Satz der
      in §3 zitierten Stellen erhält eine Zelle mit Fall, eine Probe mit Träger oder eine Ausnahme mit Grund.
- [x] Fälle: Bei `umgestellt` bleibt eine zulässige Folge mit gleichem Ergebnis grün. Eine fehlende oder doppelte
      zugesagte Wirkung macht den Fall rot. Bei `trägt` macht eine Verletzung der zugesagten Teilfolge den Fall
      rot. Ein Ausgang `slice-434` nennt dort die konkrete Reaktion und den Wortlaut ihrer Quellen. Die Stellen
      (a) bis (d) sind in §3 erfasst. In (d) bleiben die stabile Relations-ID und der übersprungene Vorteilscheck
      eigene Orakel.
- [x] Tags: Jeder geänderte Fall trägt `@spec` mit der Stelle, die er prüft; die Stellennummer jedes Tags ist gegen den
      Wortlaut der Spezifikation gelesen (das Werkzeug prüft die Form und die Existenz der Kennung, nicht die Stelle,
      also weder Nummer noch Buchstabe); `make spec-abdeckung` ist gelaufen, die Matrix ist committet.
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/` und
      `stempel/`, dazu die Matrix `docs/developer/spec-abdeckung.md`; `src/main` bleibt unberührt.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

**Dateien des Gegenstands** — gemessen auf dem registrierten Stand `fdeb9b8a7`. Die zehn Dateien stammen aus
`git diff --name-only d5071dac2 6ef552c44 -- blf/core/blf-engine/src/test/`. Die Zahlen erfassen den ganzen
Dateibestand am Start, einschließlich der übrigen Fälle in diesen Dateien. Die Fallzählung liest `@Test`,
`@TestFactory`, `@ParameterizedTest` und `@RepeatedTest` am Zeilenanfang; die Tagzählung liest `@spec`-Zeilen
auf Klassen- und Methodenebene. Summe: neun Dateien mit insgesamt 118 Fällen und 136 Tagzeilen und eine Hilfsdatei.
Für die Satztabelle zählen die 83 ausgewählten Fälle der Abgrenzung aus §1.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `EngineObjectWriterTest.kt` | 13 | 22 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-235 SPEC-236 SPEC-356 SPEC-440 SPEC-441 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `EvaluatorTest.kt` | 14 | 20 | SPEC-340 SPEC-460 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `InMemory.kt` | 0 | — | SPEC-441 | kein Fall, kein Tag-Ziel |
| `MutationReadViewTest.kt` | 10 | 13 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-388 SPEC-441 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `ObjectAttributeChecksTest.kt` | 4 | 6 | SPEC-126 SPEC-385 SPEC-440 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `ObjectDeletionCleanupTest.kt` | 7 | 13 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-125 SPEC-235 SPEC-240 SPEC-441 | SPEC-235 Nr. 4, SPEC-240 Nr. 1, SPEC-441 Nr. 2 a), g) |
| `ObjectMutationCommandRightsTest.kt` | 30 | 18 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) SPEC-041 SPEC-356 SPEC-366 SPEC-386 SPEC-440 SPEC-441 SPEC-442 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `ObjectWriteBackTest.kt` | 9 | 15 | SPEC-041 SPEC-042 SPEC-123 SPEC-236 SPEC-386 SPEC-440 SPEC-441 | SPEC-004 j), SPEC-123 a), SPEC-388 Nr. 3, SPEC-440 Nr. 5 l), n), SPEC-441 Nr. 2 a), Nr. 4 b) |
| `RecalculationRightCheckTest.kt` | 19 | 18 | SPEC-386 SPEC-388 SPEC-402 SPEC-440 SPEC-441 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |
| `RuleGraphCalculationPreviewTest.kt` | 12 | 11 | SPEC-172 SPEC-388 | Fälle mit Ordnung, Schrittfolge oder „nichts geschrieben“ am Start zu messen |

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
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
  Nr. 13. Die beobachtete fremde Mandantenkennung folgt weiterhin ihrer eigenen `ScopeViolation`-Festlegung.
- **(d) Stabile ID und Vorteilscheck — trägt.** `ObjectMutationCommandRightsTest` erhält die wiedergegebene
  Relations-ID nach `SPEC-440` Nr. 2 e) und den ausbleibenden `RightsChangeGuard.check` für das unveränderte
  Delta. Der Check nach `SPEC-386` Nr. 4 gilt der Änderung. Die Probe prüft den unveränderten Fachstand.
- **(d) Genaue Phasenliste — umgestellt.** `SPEC-440` Nr. 2 e) trägt das Ergebnis ohne neue Relation oder andere
  Wirkung. Ein Mitschreibaufruf mit leerem Delta und unverändertem Fachstand erfüllt dieses Orakel. Der Fall
  lässt diesen Aufruf zu und bleibt rot, wenn die Operation die Relation neu schreibt oder den Vorteilscheck
  für eine angebliche Änderung ausführt. Die Teilfolge der Autorisierung und Sperrgrenzen ist in derselben
  Operation mit dem bereits bestehenden Ziel `p` beobachtbar.
- **Tokenfreigaben beim Löschen — umgestellt.** Der Fall zum Löschen aller Versionen in
  `ObjectDeletionCleanupTest` vergleicht die Liste der Freigaben. `SPEC-240` Nr. 1 verlangt genau eine Freigabe je
  Token je gespeicherter Version. Eine Häufigkeitsprobe je Attribut und Token bewahrt auch zwei erforderliche
  Freigaben für denselben Token. Die genaue Reihenfolge bleibt bei
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
  Nr. 12 zur Klärung.

### Statische Satztabelle am Stand `f7fe22ce1`

Der Vergleich der annotierten Methoden samt zugehöriger KDoc im festen Diff aus §1 ergibt 80 neue und zwei
geänderte Tests. Dazu kommt der Altfall (d). Der Dateibestand oben umfasst auch die übrigen Methoden. Die Tabelle
führt aus diesen 83 Fällen die Orakel auf Reihenfolge, Phasen oder Wirkung nach einem Abbruch. Mehrere Bedingungen
in einer Assertion werden getrennt geführt, wenn für sie ein anderer Ausgang gilt. Für den Trigger in §4 zählen
allein die 16 Zeilen mit `umgestellt`. Die Zeilenangaben bezeichnen den gelesenen Stand. Testläufe stehen hier aus.

| Fall | Stelle der Assertion | Art | Tragender Wortlaut mit Stelle | Lesart | Ausgang |
|---|---|---|---|---|---|
| `EngineObjectWriterTest` · jeder Einstieg weist eine Transaktion eines anderen Mandanten ab | Z. 148–153 · `ScopeViolation`, leere Schreibspur | Scope vor Zugriff | `SPEC-441` Nr. 2 g) (2): Prüfung vor Zugriff, liest und schreibt nichts. | Die leere Schreibspur an der fehlerhaften Scope-Grenze ist Teil der Zusage. | `trägt` |
| `EngineObjectWriterTest` · eine Form als Befehlswert ist SCHEMA_VALIDATION_FAILED | Z. 166–171 · beide Fehlercodes, leere Objekt-/Outbox-Spur | Abweisung | `SPEC-235` Nr. 3 und 4, `SPEC-440` Nr. 5 j), l): Prüfung vor den Fachschreibschritten. | Anlage und Update mit ungültigem Befehlswert erreichen das Schreiben nicht. | `trägt` |
| `EngineObjectWriterTest` · ein unveraendertes Objekt schreibt nichts und prueft den gespeicherten Stand | Z. 202–208 · keine Fachwirkung, Versionskonflikt im zweiten Versuch | No-op und Versionsprüfung | `SPEC-440` Nr. 2 d): keine Version, kein Ereignis, kein Audit. `SPEC-441` Nr. 4 b): erwartete Version. | Die Objekt-/Ereignisspur und die Auditliste prüfen diese Wirkungen, keine Reihenfolge. | `trägt` |
| `EngineObjectWriterTest` · eine geschriebene Version zaehlt jedes Token ihrer Attribute | Z. 274 · Vergleich nach Sortierung der erfassten Paare | Token-Häufigkeit | `SPEC-236` Nr. 2: jede geschriebene Version zählt jedes Token ihrer Attribute. | Der Test vergleicht normalisiert und erhält die Häufigkeit; die interne Reihenfolge trägt slice-434 Nr. 14. | `trägt` |
| `EngineObjectWriterTest` · ein gescheitertes Zaehlen im Tresor bricht die Version ab | Z. 311–312 · Ausnahme und leere `tokens.added`-Spur | Rückrollwirkung | `SPEC-236` Nr. 2 und Nr. 5 c): atomic mit der Mutation; `SPEC-441` Nr. 2 a): Ausnahme rollt zurück. | Den Abort beibehalten, die dauerhafte Version und Tokenwirkung an der Transaktionsgrenze prüfen. Die leere Liste des sofort werfenden Doubles belegt keine Rücknahme. Den Fehlercode klärt slice-434 Nr. 13. | `umgestellt` |
| `EvaluatorTest` · `coalesce` und die Text-/Zahlensammlungen | Z. 96–98, 255, 268–276 · erste vorhandene Eingabe und erwartete Wertlisten | Ergebnisordnung | `SPEC-460` Nr. 10 c): erstes nicht fehlendes Argument. Nr. 3 c): Text nach UTF-8-Kanonform, Zahlen nach Wert, je Weg ein Element. | Die Ergebnisfolge und die Vielfachheit bleiben prüfbar. | `trägt` |
| `MutationReadViewTest` · `page nachher fuegt Anlagen ein, ersetzt Aenderungen und laesst Loeschungen weg` | Z. 178–183 · jeweiliger sichtbarer Stand und exklusiver `after` | Ergebnis und Seitenfolge | `SPEC-388` Nr. 1 b), Nr. 7 und `SPEC-441` Nr. 4 e) (1): Vorher/Nachher, aufsteigend, höchstens `limit`, jedes Objekt genau einmal. | Geänderte, angelegte und gelöschte Objekte bleiben im Vergleich über die Seiten prüfbar. | `trägt` |
| `MutationReadViewTest` · `page nachher fuegt Anlagen ein, ersetzt Aenderungen und laesst Loeschungen weg` | Z. 180–181 · feste Aufteilung 2 + 1 | Füllgrad | `SPEC-441` Nr. 4 e) (1): höchstens `limit`. | Das Fortschreiten mit dem letzten Element und die vollständige Folge prüfen, die erwartete volle erste Seite entfällt. | `umgestellt` |
| `MutationReadViewTest` · `page nachher liefert hoechstens limit Objekte …` | Z. 197 · exakt 100 Objektkennungen im ersten Aufruf | Füllgrad | `SPEC-441` Nr. 4 e) (1): höchstens `limit`, jedes Objekt erscheint über die Seiten genau einmal. | Das Limit je Seite, die gesamte aufsteigende Folge und die ausgelassenen gelöschten Objekte prüfen; kürzere Seiten dürfen fortsetzen. | `umgestellt` |
| `MutationReadViewTest` · `page ordnet Kennungen vorzeichenlos …` | Z. 214–216 · UUID-Grenze, genau einmal, Seiten 3 + 1 | Ergebnisordnung und Füllgrad | `SPEC-441` Nr. 4 e) und e) (1): vorzeichenlose 16-Byte-Ordnung, höchstens `limit`, Cursor exklusiv. | Die UUID-Grenze und jedes nicht gelöschte Objekt genau einmal erhalten; die Aufteilung 3 + 1 ist frei. | `umgestellt` |
| `MutationReadViewTest` · `page ordnet Kennungen vorzeichenlos …` | Z. 217 · `src.objectPages >= 3` | Interne Aufrufanzahl | `SPEC-388` Nr. 7 und `SPEC-441` Nr. 4 e) (1): Orakel am Ergebnis der Seite. | Die vollständige Ergebnisfolge zeigt fehlende Treffer unabhängig von der Anzahl interner Leseaufrufe. | `umgestellt` |
| `MutationReadViewTest` · `relations nachher liefert bei 101 Eintraegen …` | Z. 234–241 · feste Aufteilung 100 + 1 und 100 im Vorherstand | Ergebnisordnung und Füllgrad | `SPEC-388` Nr. 1 b), Nr. 7 und `SPEC-441` Nr. 4 e): Relations-ID aufsteigend, Beginn strikt nach `after`; `limit` begrenzt die Sicht. | Vorher 100 und nachher 101 eindeutige Treffer über alle Seiten, geordnete Kennungen und die neue Relation erhalten. Die Füllung der Einzelseiten ist frei. | `umgestellt` |
| `MutationReadViewTest` · `relations hinter einem Cursor …` | Z. 289–292 · Kennung nach `after`, leere letzte Seite | Cursorordnung | `SPEC-388` Nr. 7 und `SPEC-441` Nr. 4 e): aufsteigend, erste passende Kennung strikt nach `after`. | Das Orakel bindet die neu angelegte Beziehung an die exklusive Grenze. | `trägt` |
| `ObjectAttributeChecksTest` · `create fragt je gesetztem Attribut …`, `get laesst …`, `get ohne Attributpruefung …` | Z. 82–86, 101–109, 122–123 · Mengen, `HIDE`, keine Attributfrage ohne Attributprüfung | Bereits entkoppelte Reihenfolge | `SPEC-385` Nr. 7: Objektfrage zuerst, dann je Attribut. `SPEC-126`: `HIDE` lässt das Attribut weg. | Attributmengen und fachliche Antwort tragen. Kein Vergleich fixiert die Folge mehrerer Attributfragen. | `trägt` |
| `ObjectDeletionCleanupTest` · die Loeschung gibt je Version jedes Token frei … | Z. 110–113 · genaue Freigabeliste | Mehrfachfreigaben | `SPEC-240` Nr. 1: ein `release` für jedes Token jeder gespeicherten Version. | Die Häufigkeit je Attribut/Token hält auch ein Token zweier Versionen zweimal fest. Eine Festlegung zur Reihenfolge bleibt bei slice-434 Nr. 12. | `umgestellt` |
| `ObjectDeletionCleanupTest` · eine deterministische Form traegt keinen Verweis … | Z. 128–129 · leere Freigaben, offene Urheber entfernt | Wirkung beim Löschen | `SPEC-235` Nr. 3: deterministische Form ohne Token. `SPEC-125` d), `SPEC-240` Nr. 1: zugehörige Neuberechnungsdaten entfernen. | Die Anzahl null gilt für Tokenfreigaben. Die Neuberechnungsdaten gehören zur Löschung. | `trägt` |
| `ObjectDeletionCleanupTest` · ein Verweis ohne Tresor weist die Loeschung ab | Z. 141–142 · Fehlercode und Aufrufzähler | Rückrollwirkung | `SPEC-235` Nr. 4: Pseudonymisierungsfehler weist ab. `SPEC-441` Nr. 2 a), `SPEC-240` Nr. 1: keine bleibende Löschwirkung. | Den vorhandenen Abweisungscode und den Fachstand nach Abbruch prüfen statt einer festen Phase der Aufräumoperation. | `umgestellt` |
| `ObjectDeletionCleanupTest` · eine gescheiterte Freigabe bricht die Loeschung ab … | Z. 163–168 · Ausnahme, `openCausesRemoved`, Scope-Ausnahme | Rückrollwirkung | `SPEC-240` Nr. 1: Freigabe in Löschtransaktion. `SPEC-441` Nr. 2 a), g): Rücknahme und eigener Scope-Fehler. | Für Tresorfehler den erhaltenen Fachstand in `UnitOfWork` prüfen; der genaue Code bleibt bei slice-434 Nr. 13. `ScopeViolation` bleibt separat. | `umgestellt` |
| `ObjectDeletionCleanupTest` · eine fremde Mandantenkennung … | Z. 181–187 · Scope-Abweisungen am Eingang und an zurückgegebener Version | Scope vor Zugriff | `SPEC-441` Nr. 2 g) (2) und (3): Argument und Aufrufmandant passen vor Zugriff. | Die Nullzahl der Versionslesungen gehört den ersten beiden Eingangsfehlern. Die dritte Beobachtung liegt nach dem Leseschritt; ihr Ist-Abbruch und keine Freigabewirkung bleiben separate Beobachtungen aus 438. | `trägt` für den Eingang |
| `ObjectMutationCommandRightsTest` · verlorenes Löschen und `OBJECT_REFERENCED` | Z. 570–573, 586–587 · Zustand und bestätigte Wirkung | Rückrollwirkung und Konflikt | `SPEC-441` Nr. 2 a), Nr. 4 b) und c): bei Konflikt oder Referenz keine Löschwirkung. | Der transaktionale Aufbau vergleicht Objekt-, Outbox- und Befehlszustand nach der Ausnahme. | `trägt` |
| `ObjectMutationCommandRightsTest` · ein abgewiesenes Laden des Modells … | Z. 640–651 · Bestand und Abweisungsereignis | Rückrollwirkung | `SPEC-041` i), `SPEC-442` Nr. 1: Abweisung zurückrollen, Folgeaudit in neuer Transaktion. | Objektzustand und vorgesehenes Audit sind bereits eigene Ergebnisorakel. | `trägt` |
| `ObjectMutationCommandRightsTest` · eine bestehende Relation anzulegen prüft nicht (d) | Z. 804, 806 · bestehende ID, kein Vorteilscheck | No-op | `SPEC-440` Nr. 2 e): bestehende Relation ohne Wirkung; `SPEC-386` Nr. 4 gilt der Änderung. | Das bestehende Ergebnis und der übersprungene fachliche Check bleiben erhalten. | `trägt` |
| `ObjectMutationCommandRightsTest` · eine bestehende Relation anzulegen prüft nicht (d) | Z. 805 · Ausschnitt der `phases`-Liste | Zugesagte Teilfolge | `SPEC-440` Nr. 5 a), d), e), h), i), k), `SPEC-388` Nr. 1 a): Rechteöffnung und Prüfung der Änderung. | Vorbereiteter Zähler vor Mandant und Sperre, Sperre und Öffnung vor Lesen, konkrete Relation und autorisierte Fragen vor `MutationGuard`; der Vorteilscheck bleibt beim leeren Delta aus. | `trägt` |
| `ObjectMutationCommandRightsTest` · eine bestehende Relation anzulegen prüft nicht (d) | Z. 805 · genaue `phases`-Liste | Interne Schrittfolge | `SPEC-440` Nr. 2 e): kein neuer Datensatz und keine Wirkung. | Ein leeres Mitschreibdelta ist mit gleichem Fachstand zulässig. | `umgestellt` |
| `ObjectWriteBackTest` · das Rueckschreiben schreibt Objekt, Ereignis und Mitschreibende vor dem Audit | Z. 83 · Audit am Ende, Z. 85–98 · Inhalt | Zugesagte Teilfolge | [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Nr. 1 und `SPEC-440` Nr. 5 n): Audit zuletzt. | Genau ein Audit zum Schluss und sein Inhalt werden weiterhin geprüft. | `trägt` |
| `ObjectWriteBackTest` · das Rueckschreiben schreibt Objekt, Ereignis und Mitschreibende vor dem Audit | Z. 83 · genaue Reihenfolge vor Audit samt `finish` | Interne Schrittfolge | `SPEC-440` Nr. 5 l)–n) und `SPEC-004` j): Schreibschritte und Abschluss in derselben Transaktion. | Fachwirkungen und `finish` je einmal prüfen; seine Position in der Vorsequenz ergibt sich daraus nicht. | `umgestellt` |
| `ObjectWriteBackTest` · rechterelevante Attribute stehen sortiert im Audit … | Z. 172 · `rightsChange.attributeIds` | Kennungsordnung | `SPEC-123` a) und `SPEC-388` Nr. 3: rechterelevante Kennungen im Audit. | Menge und Anzahl vergleichen, leeres Relationsfeld und Fall ohne `rightsChange` erhalten. | `umgestellt` |
| `ObjectWriteBackTest` · ein Rueckschreiben an eine inzwischen geaenderte Version … | Z. 201–203 · Ausnahme und leere Schreib-/Auditspur | Rückrollwirkung | `SPEC-441` Nr. 2 a), Nr. 4 b): abgebrochene Transaktion behält den bestätigten Stand, CAS schreibt nur gegen aktuelle erwartete Version. | Objektversion, Outbox und Audit nach Rücknahme beobachten; beibehalten, dass der Konflikt die Änderung verhindert. | `umgestellt` |
| `ObjectWriteBackTest` · die abgewiesene Rueckschreibung schreibt allein das Audit der Abweisung | Z. 217–224, 228 · einziges Audit, gespeicherter Stand | Abweisungswirkung | `SPEC-386` Nr. 9 a), `SPEC-442` Nr. 1 und Nr. 5: die jeweilige Abweisungsfolge und das Audit. | In der Audit-Operation wird nur ein Schritt beobachtet, keine Ordnung zwischen mehreren Schritten. Der Fachstand bleibt bestehen. | `trägt` |
| `ObjectWriteBackTest` · die abgewiesene Rueckschreibung schreibt allein das Audit der Abweisung | Z. 225 · `rightsChange.attributeIds` | Kennungsordnung | `SPEC-123` a) und `SPEC-388` Nr. 3: rechterelevante Kennungen im Audit. | Menge und Anzahl bei unverändertem Audit- und Zustandsorakel. | `umgestellt` |
| `RecalculationRightCheckTest` · ein Speicher ohne portablen Zugang schreibt allein Vermerke mit einem Einzelwert | Z. 159–164 · `inputs` beim Anlegen | Vermerkeingaben | `SPEC-386` Nr. 9 a): gelesene Eingaben und Änderungen der Auftragsursachen. `SPEC-441` Nr. 6 d), i): Felder vollständig und Wertform. | Eingaben als Inhalt mit Häufigkeit prüfen. Ausgangswert, Urheber, übrige Felder und die erwartete Version getrennt erhalten. | `umgestellt` |
| `RecalculationRightCheckTest` · ein Speicher ohne portablen Zugang führt einen bestehenden Vermerk mit allen Feldern fort | Z. 190–195 · `inputs` beim Fortschreiben | Vermerkeingaben | `SPEC-386` Nr. 9 a) (2) und `SPEC-441` Nr. 6 d), i): Vermerk fortschreiben, Felder und gelesene Version erhalten. | Reihenfolge der Eingaben frei; bekannte Ausgangsversion und neue Version, `since`, Urheber und Eingangshäufigkeit bleiben geprüft. | `umgestellt` |
| `RecalculationRightCheckTest` · ein Speicher ohne portablen Zugang schreibt allein Vermerke mit einem Einzelwert | Z. 168–170 · Fehlercode und kein Vermerk | Abweisung | `SPEC-441` Nr. 6 i): ohne portablen Zugang kein Schreiben eines Vermerks mit einem anderen Ausgangswert, `POLICY_UNAVAILABLE`. | Die Fehlerfolge nennt gerade die beim Double beobachtete Abwesenheit des Vermerks. | `trägt` |
| `RecalculationRightCheckTest` · unverändertes Ergebnis, irrelevanter Vermerk, geänderter Ausgang und Ende des Vermerks | Z. 257, 270, 287, 326, 341, 354–355 · keine Änderung, Entfernen oder Fortschreiben | Fachstand und Einmaligkeit | `SPEC-004` j), `SPEC-386` Nr. 9 a) (1), (2) und `SPEC-441` Nr. 6 d), i): keine Objektänderung bei gleichem Wert, Vermerk unter seiner Version behandeln. | Es zählen Ausbleiben, Inhalt und Einmaligkeit des jeweils betroffenen Vermerks. Vergleichslisten mit einem Treffer erzwingen keine Reihenfolge. | `trägt` |
| `RecalculationRightCheckTest` · ein verlorenes Schreiben eines Vermerks … | Z. 370–372 · `runCatching`, erwartete Version, kein geschriebener Vermerk | CAS und Abbruchform | `SPEC-441` Nr. 6 d): bei anderer Version `false` ohne Wirkung. | Die Version am CAS bleibt geprüft. Der KDoc lässt die Abbruchform bereits offen; deren fachlicher Ausgang gehört slice-434 Nr. 4. | `slice-434 Nr. 4` für die Abbruchform |
| `RecalculationRightCheckTest` · eine Abweisung schreibt den Vermerk nur bei Vorteil und Grenze … | Z. 388–397 · Vermerk bei den beprobten Codes, keine Schreibwirkung bei `POLICY_UNAVAILABLE` | Abweisungswirkung | `SPEC-386` Nr. 9 a) und (3): bei `POLICY_UNAVAILABLE` schreibt der Auftrag nichts. | Der negative Zweig ist für diesen Code belegt; aus ihm folgt kein allgemeines Ausnahmeorakel für weitere Codes. | `trägt` |
| `RecalculationRightCheckTest` · offene Urheber von Pfadbeziehungen und Pfadobjekten … | Z. 411–415, 429–433, 447 · normalisierte Listen oder genau ein Urheber | Urheberzuordnung | `SPEC-386` Nr. 8 b), e) und `SPEC-402`: offene Urheber der gelesenen Eingaben. | Mehrere Urheber werden bereits sortiert verglichen, Einzelwerte prüfen Teilnahme und Anzahl. | `trägt` |
| `RuleGraphCalculationPreviewTest` · eine erreichte ruhende Beziehung trennt die Paare …, ein Ruhen erst im Nachherstand … | Z. 194–206, 310–313 · Vorher-/Nachherwerte, Listen, Aufwandsgrenze | Wertordnung und Ende der Auswertung | `SPEC-388` Nr. 1 d): beide Sichten, zweiter Aufwand und Abbruch über der Grenze. `SPEC-460` Nr. 3 c): numerische Listenordnung. | Zahlenlisten behalten ihre Ordnung. Der Test zählt den zweiten Durchlauf relativ; die ungeklärte absolute Berechnung pro Pfad liegt bei slice-434 Nr. 1. | `trägt` |

Die übrigen gelesenen Methoden prüfen Werte, Typen, Fehlercodes, Inhalte oder Geltungsräume ohne ein weiteres
Reihenfolge-, Schritt- oder Rückrollorakel. Der Fall „die Loeschung nennt Speicher und Tresor den Mandanten des
Objekts“ mit zweitem Token-Listenvergleich entstand in slice-438 (`09b7c6234`). Er gehört zum dortigen
Mandantenbeleg und geht in diese Zählung nicht ein. Der Guard-Feldtest in `ObjectMutationCommandRightsTest` und
die allgemeinen Fehlerreaktionen der Rechteprüfung behalten ihre fachlichen Träger in slice-439 bzw. slice-434.

**Startabgleich.** Auf dem registrierten Stand `fdeb9b8a7` haben die Engine-Testquellen gegenüber `f7fe22ce1`
keinen Diff. Der feste Diff aus §1 trifft dieselben zehn Dateien. Es bleiben 80 neue und zwei geänderte Fälle
sowie der Altfall (d), davon 16 Zeilen mit Ausgang `umgestellt`.

Die Orakel in den ausgewählten Dateien greifen an folgenden Stellen an:

- `EngineObjectWriterTest` führt eine Änderung eines Objekts mit beibehaltenem Token durch `UnitOfWork`.
  Der Tresorfehler fällt innerhalb der Transaktion. Erhalten bleiben aktuelle und historische Versionen,
  Referenzzahl und Outbox. `SPEC-236` Nr. 2 und Nr. 5 c) trägt die Kopplung; `SPEC-441` Nr. 2 a) trägt die Rücknahme.
- `ObjectDeletionCleanupTest` prüft die Häufigkeit je Typ, Attribut und Token. Die beiden Abbruchfälle verwenden
  dauerhaft gehaltene offene Urheber und Referenzzahlen in der Speicher-Fixture. Die Fallgrenze ist die Bereinigung
  in der Löschtransaktion (`SPEC-240` Nr. 1), einschließlich Rücknahme (`SPEC-441` Nr. 2 a)).
- `MutationReadViewTest` folgt jeweils der letzten gelieferten Kennung, prüft das Limit und vergleicht die
  lückenlose Gesamtfolge samt geänderter Inhalte. Objekt- und Relationsseiten tragen `SPEC-388` Nr. 1 b), Nr. 7
  und `SPEC-441` Nr. 4 e). Eine Seite kürzer als das Limit erlaubt das Weiterblättern.
- `ObjectMutationCommandRightsTest` prüft die wiedergegebene Kennung, den unveränderten Stand von Relationen,
  Objekten, Aufträgen, Outbox und Audit und das Ausbleiben des Vorteilschecks nach `SPEC-440` Nr. 2 e).
  Ein Aufruf der Mitschreibenden mit leerem Delta hat dieselbe Wirkung.
- `ObjectWriteBackTest` prüft Wirkungen und Anzahl von Objekt, Outbox, Mitschreiben und Aufruferschritt und das
  letzte Audit nach [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Nr. 1.
  `SPEC-123` a) und `SPEC-388` Nr. 3 tragen die Audit-Kennungen samt Anzahl.
  Nach verlorenem CAS bleiben bestätigte Version, Historie, Outbox, Audit und Mitschreibstand erhalten
  (`SPEC-441` Nr. 2 a), Nr. 4 b)).
- `RecalculationRightCheckTest` vergleicht die Eingaben mit ihrer Häufigkeit und prüft den übrigen Vermerk
  als vollständigen Datensatz einschließlich der erwarteten Version, nach `SPEC-386` Nr. 9 a) und
  `SPEC-441` Nr. 6 d), i).

Der Vertragsausschnitt von [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
(Boundary Versionskonflikt und Löschumfang) behält die Fallträger aus
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md); hier werden der bleibende
Versionsstand und die rückgenommenen Tresorwirkungen beobachtet. Kardinalität, fehlendes Relationsziel,
Löschvoraussetzungen, Zugang zum autoritativen Writer, Restore, Ablage und Ziel-/Bestandslauf bleiben außerhalb
dieser Überarbeitung. Die Boundary- und Negative-Kriterien von
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
zu doppelter Zustellung und Veröffentlichung einer zyklischen Regel sind eigene Wege. In diesem Slice gehört dazu
der Rückschreib- und Vermerkpfad.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `MutationReadViewTest` „relations nachher liefert bei 101 Eintraegen und Seitengroesse 100 zwei Seiten ohne Luecke“ | `MutationReadViewTest` „relations nachher liefert bei 101 Eintraegen lueckenlos mit exklusivem Cursor“ | Ziel hält alles |
| `ObjectWriteBackTest` „rechterelevante Attribute stehen sortiert im Audit ohne Werte und ohne sie fehlt rightsChange“ | `ObjectWriteBackTest` „rechterelevante Attribute stehen im Audit ohne Werte und ohne sie fehlt rightsChange“ | Ziel hält alles |

**Zustandsraum der Probe je geänderter Stelle:** Eine zulässige Permutation oder wirkungslose interne Zusatzphase
bleibt grün. Fehlende, doppelte oder bleibende unerlaubte Wirkungen werden getrennt rot. Eine Umkehr einer
vertraglich zugesagten Teilfolge wird rot. Bei Rücknahme zählt der nach der Transaktion beobachtete Zustand.

### Einzelproben am Vertragsorakel

Die Einzelproben liefen mit `make test` im getrennten Arbeitsbaum auf Teststand `e7c50cdd2`.
Alle 26 Varianten wurden einzeln nach Ressourcenprüfung unter einem 6-GiB-Scope mit `timeout` ausgeführt.
Acht Varianten blieben grün, 18 machten die erwarteten Fälle rot. Diff, Exit und frisches JUnit-Ergebnis
beider Engine-Tasks (JDK 21 und 25) liegen in der dauerhaften Laufablage
von Slice 437. Bis zum Review-Stand `e4bd1286d` beschränkt sich der Folge-Diff der Testquellen
seit `e7c50cdd2` auf KDoc-Tags. Die Varianten für
Seitenausgaben, eine bleibende Relationsversion und bleibende Transaktionswirkungen verändern die jeweilige
Beobachtung am Testaufbau. Die übrigen Varianten greifen an der jeweils beprobten Engine-Stelle oder am
Rücknehmen der Speicher-Fixture an.

| Zusage und Fall | Grün auf beiden JDKs | Rot auf beiden JDKs |
|---|---|---|
| `MutationReadViewTest` · Objekt- und Relationsseiten bleiben vollständig und höchstens am Limit | Kürzere Seiten setzen mit dem letzten Eintrag fort | Fehlender oder doppelter Treffer und Seite über Limit, jeweils in allen vier betroffenen Fällen |
| `MutationReadViewTest` · Vorzeichenlose Kennungsordnung | Kürzere Seiten bei gleicher Ordnung | Vorzeichenbehaftete UUID-Ordnung beim Wechsel des höchstwertigen Bits |
| `ObjectDeletionCleanupTest` · Freigabe je Attribut, Token und Version | Freigaben anderer Attribute vertauscht | Eine Freigabe für zwei Versionen fehlt, eine zusätzliche Freigabe verdoppelt die Häufigkeit |
| `ObjectDeletionCleanupTest` · Offene Urheber und Referenzzahl beim Abbruch | Versuch der Urheberbereinigung vor dem Tresorfehler wird zurückgenommen | Bleibende Urheberentfernung nach Abbruch mit fehlendem oder werfendem Tresor, bleibende Referenzminderung beim Freigabefehler |
| `EngineObjectWriterTest` · Version und Tresorzählung in einer Transaktion | Die drei ausgelösten Tresorfehler erhalten im Basislauf Version, Historie, Outbox und Referenzzahl | Bleibende Referenzerhöhung beim Zählfehler |
| `ObjectMutationCommandRightsTest` · Bestehende Relation ohne weitere Fachwirkung | Mitschreibaufruf mit leerem Delta | Bleibend geänderte Relationsversion |
| `ObjectWriteBackTest` · Audit-Kennungen samt Anzahl in beiden Fällen | Umgekehrte Attributkennungen | Fehlende oder doppelte Attributkennung |
| `ObjectWriteBackTest` · Aufruferschritt hat Wirkung, Audit steht am Ende | Aufruferschritt vor dem Mitschreiben | Aufruferschritt fehlt oder läuft doppelt, Audit vor Aufruferschritt |
| `ObjectWriteBackTest` · Fachstand nach verlorenem Compare-and-Set | Outbox- und Auditversuch innerhalb der abgebrochenen Transaktion | Bleibender Outbox- oder Auditeintrag nach dem Konflikt |
| `RecalculationRightCheckTest` · Eingaben mit Häufigkeit beim Anlegen und Fortschreiben | Umgekehrte Vermerkeingaben | Fehlende oder doppelte Vermerkeingabe |

### Korrektur aus der Erstprüfung

Der Erstbericht auf `d1902f1f4` benennt für den Freigabefall F-1 und für die bestehende Relation F-2.
Der Freigabefall trägt den Aufruf von `release` je Attribut, Token und Version
nach `SPEC-240` Nr. 1. Das unqualifizierte Boundary-Kriterium von
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) beschreibt den
Versionskonflikt zweier Clients. Die Zuordnung des Freigabefalls folgt der beobachteten Spec-Stelle.

Der bereits bestehende Relationspfad trägt die Teilfolge nach `SPEC-440` Nr. 5 d), e), i) und k) sowie
`SPEC-388` Nr. 1 a). Der Test beobachtet Zähler, Öffnung und den ersten Lesezugriff in dieser Folge.
`MutationGuard` sieht nach dem Lesen die autorisierten Fragen für das Lesen des Ziels und die Anlage
der Relation. Kennung, Version, Fachstand und ausbleibende Vorteilsprüfung tragen weiter das Ergebnis
nach `SPEC-440` Nr. 2 e).

| Einzelprobe am korrigierten Stand | Ergebnis auf beiden JDKs |
|---|---|
| Rechteöffnung vor dem Rechtezähler oder erst nach dem ersten Lesen, je eine Variante | Rot an der zugesagten Teilfolge |
| `MutationGuard` fehlt oder erscheint vor dem Lesen, je eine Variante | Rot an der Präsenz oder Teilfolge |
| Die Ziel-Lesefrage oder die Relationsfrage liegt am `MutationGuard` noch aus, je eine Variante | Rot an der betroffenen autorisierten Frage |
| Die Fragen nach Relationsanlage und Ziel-Leserecht stehen am Guard in umgekehrter Reihenfolge | Rot an der Folge der beiden Fragen für diese Relation |
| Mitschreiben mit leerem Delta | Grün bei stabilem Fachstand |

Die acht getrennten `make test`-Läufe auf `78ed3e588` zeigen die Teilfolge auf JDK 21 und 25. Die roten Varianten
ändern je eine Aufzeichnung im Testaufbau. Der JUnit-Beleg hält pro JDK die zugehörige Assertion fest. Die grüne
Variante lässt den leeren Mitschreibaufruf in der Engine zu. Ergebnisdatei, Einzelpatches und frische
JUnit-Ausgaben liegen in der dauerhaften Nacharbeitsablage von Slice 437.

Die Nachschau hält für die rechterelevante Relationsart `LINK` den vorbereiteten Zählermodus `ADVANCE` vor
Mandantensatz und Teilnehmersperre fest (`SPEC-440` Nr. 5 a), d), `SPEC-386` Nr. 6). Die Teilnehmersperre folgt
dem Mandantensatz und geht dem ersten Lesen voraus (`SPEC-341` Nr. 1 c)). Die Rechteöffnung hat ebenfalls ihre
Grenze vor dem ersten Lesen. Die Reihenfolge zwischen Teilnehmersperre und Rechteöffnung bleibt frei.
Am `MutationGuard` liegen die autorisierten Fragen zum Ziel und zur Relationsanlage sowie der konkret gelesene
Relationssatz vor (`SPEC-440` Nr. 5 e), h), i)). Das Mitschreibdelta bleibt leer und der Vorteilscheck nach k)
erhält keine Änderung.

Der Vollgate-Lauf auf `5fa6e2489` meldete `MAX_LINES_PER_CLASS` am Relations-Test. Die Assertion der Teilfolge
liegt in derselben Datei außerhalb der großen Klasse. Der erste Guard-Mitschnitt trägt die autorisierten
Fragen und die gelesene Relation. Die vier vorhandenen Assertions für Öffnung, Guard-Präsenz sowie Ziel-
und Relationsfrage behalten Ausdruck und Meldung. Kennung und Version werden im `RelationWriteResult`
gemeinsam verglichen. Die einzelnen Fachzustandsvergleiche stehen in einer dateilokalen Funktion.
Der engere Lauf `make -j2 solid-check test` auf `59b229b6b` meldete 0 FAIL und Engine-PASS auf beiden JDKs.

| Ergänzende Einzelprobe | Ergebnis auf beiden JDKs |
|---|---|
| Teilnehmersperre fehlt, folgt dem Lesen oder geht dem Mandantensatz voraus, je eine Variante | Rot an der Sperrgrenze |
| Geteilter statt erhöhender Zählermodus | Rot am vorbereiteten Modus |
| Erhöhender Zähler folgt erst auf den Mandantensatz | Rot an deren Teilfolge |
| Der konkrete Relationssatz liegt beim `MutationGuard` noch aus | Rot an der gelesenen Grundlage des Plans |
| Mitschreiben mit leerem Delta | Grün mit gültigen Teilfolgen |

Die sieben getrennten `make test`-Läufe auf `95dc77e44` belegen sechs gezielt rote Varianten und die
grüne Variante auf JDK 21 und 25. Die roten Varianten verändern je eine Beobachtung in der Fixture.
Die grüne Variante lässt den leeren Mitschreibaufruf in der Engine zu. Ergebnisdatei, Einzelpatches,
JUnit-Ausgaben und der Vergleich der erhaltenen Assertionen liegen in der Nacharbeitsablage.

### Emittierte Klauseln in der Fallliste

Die Fallliste führt je Fall und Kennung eine Zeile. Ein gemeinsamer Tag trägt die zusammen beobachteten
Klauseln im Freitext. In beiden Läufen meldete der Sensor für die zugehörigen Fälle `PASS`.

| Fall | Kennung | Erste Fallliste | Fallliste mit einer Tagzeile je Kennung |
|---|---|---|---|
| `EngineObjectWriterTest` · ein gescheitertes Zaehlen … | `SPEC-236` | Nr. 2 | Nr. 2 und Nr. 5 c) Satz 2 |
| `EngineObjectWriterTest` · ein gescheitertes Zaehlen … | `SPEC-441` | Nr. 2 a) | Nr. 2 a) und g) |
| `MutationReadViewTest` · relations nachher liefert bei 101 … | `SPEC-388` | Nr. 1 b) | Nr. 1 b) und Nr. 7 |
| `ObjectDeletionCleanupTest` · eine gescheiterte Freigabe … | `SPEC-441` | Nr. 2 a) | Nr. 2 a) und g) |
| `ObjectWriteBackTest` · das Rueckschreiben schreibt Objekt … | `SPEC-440` | Nr. 5 l) | Nr. 5 l) und n) |
| `ObjectWriteBackTest` · ein Rueckschreiben an eine inzwischen … | `SPEC-441` | Nr. 2 a) | Nr. 2 a) und Nr. 4 b) |
| `RecalculationRightCheckTest` · ein Speicher ohne portablen Zugang schreibt allein … | `SPEC-441` | Nr. 6 d) | Nr. 6 d) und i) |
| `RecalculationRightCheckTest` · ein Speicher ohne portablen Zugang führt einen … | `SPEC-441` | Nr. 6 d) | Nr. 6 d) und i) |

Die Fallliste der Nacharbeit führt für den Freigabeaufruf `SPEC-240` Nr. 1. Für den Aufruf mit bestehender
Relation führt sie `SPEC-341` Nr. 1 c), `SPEC-386` Nr. 6, `SPEC-388` Nr. 1 a) und `SPEC-440` Nr. 2 e)
sowie Nr. 5 a), d), e), h), i) und k).
Das Versionskonflikt-Kriterium von
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ist in der
emittierten Fallliste den Fällen zum Versionskonflikt zugeordnet.

### Methodengenaue Tags nach der Verifikation

Die Fallliste auf `757ec790a` zeigt geerbte Klassentags auch bei Fällen, deren Rumpf die bezeichnete Wirkung
oder Teilfolge nicht beobachtet. Die Zuordnung wird in `ObjectDeletionCleanupTest`, `EngineObjectWriterTest`
und `ObjectWriteBackTest` für den ganzen Fallbestand gegen die Assertions gelesen. Eine Regel für eine
beobachtete Teilwirkung steht unmittelbar am Fall. Die Zuordnung in `MutationReadViewTest` folgt den
beobachteten Vorher- und Nachherständen. Die Scope-Methoden tragen ihren präziseren eigenen Tag.

| Fälle | Zu prüfende Ausgabe der Fallliste |
|---|---|
| `ObjectDeletionCleanupTest` · Freigabe und Mandant | `SPEC-240` Nr. 1 an den bezeugten Aufrufen je Token und Version |
| `ObjectDeletionCleanupTest` · deterministische Form und Aufräumen ohne Tresor | Aufruf zum Entfernen offener Urheber nach `SPEC-388` Nr. 5. Die deterministische Form bezeugt außerdem das Ausbleiben von `release`. |
| `ObjectDeletionCleanupTest` · fehlender Tresor, gescheiterte Freigabe, fremder Scope | Je Abbruch der beobachtete Fehler, die Rücknahme oder die Scope-Grenze. `SPEC-240` Nr. 1 gehört zur transaktionalen Freigabe im Fall mit werfendem Tresor. |
| `EngineObjectWriterTest` · direkter Tresoraufruf und fremde Transaktion | Die konkreten Tresor- und Scope-Stellen erscheinen bei den betroffenen Fällen. |
| `EngineObjectWriterTest` · Schreibpfad | Fehlercodes, unveränderte Objektwerte oder Rücknahme sind je Fall an der beobachteten Stelle zugeordnet. |
| `ObjectWriteBackTest` · Audit-Kennungen und verlorenes Compare-and-Set | Die Fallliste nennt die Audit-Kennungen bzw. Rücknahme und bedingtes Schreiben. |
| `ObjectWriteBackTest` · tatsächlich beobachteter Systemhandelnder oder Auftragsmandant | `SPEC-042` e) ist dem jeweiligen beobachteten Audit- oder Mandantenmerkmal zugeordnet. |

Die beiden emittierten Falllisten stimmen in den 29 Fallnamen dieser Klassen überein. Die Zuordnungen
verschwinden bei unbeobachteten Stellen. Aufruf je Token und Version, Rücknahme, Systemhandelnder und die
fachlichen Schritte vor dem Audit bleiben mit ihrem jeweiligen Stellenwortlaut in der Fallliste belegt.

| Fallbestand | Kennung | Vorher | Nachher |
|---|---|---:|---:|
| `ObjectDeletionCleanupTest` | `SPEC-125` | 7 | 0 |
| `ObjectDeletionCleanupTest` | `SPEC-240` | 7 | 4 |
| `ObjectDeletionCleanupTest` | `SPEC-388` | 0 | 3 |
| `EngineObjectWriterTest` | `SPEC-440` | 13 | 8 |
| `ObjectWriteBackTest` | `SPEC-042` | 9 | 5 |
| `ObjectWriteBackTest` | `SPEC-440` | 9 | 2 |

Der archivierte Quelldiff von der Gegenprobenbasis `95dc77e44` bis `fb98753c0` zeigt ausschließlich KDoc
in den drei bearbeiteten Testdateien. Der Bytevergleich nach Entfernen der KDoc-Blöcke bestätigt für alle
sieben Dateien des Testdiffs dieselben Testkörper und Assertions. Die früheren Einzelproben tragen diese
Orakel. Beide Falllisten, ihr Fall-für-Fall-Vergleich und der Quelldiff liegen in der Tagkorrektur-Laufablage.

### Direkte Tags nach der Nachverifikation

Der Abgleich der direkten Tags liest die emittierte Fallliste auf `84927aa21` gegen die Beobachtungen
der drei Klassen. Die Nacharbeit präzisiert die folgende Zuordnung im KDoc.

| Fall | Bezeugte Stelle |
|---|---|
| Writer · Quellwertgleichheit in der deterministischen Form | `SPEC-356` Nr. 7 trägt den Vergleich am Quellwert. |
| Writer · unverändertes Objekt und inzwischen andere Version | `SPEC-440` Nr. 6 a) und Nr. 3 tragen das unveränderte Ergebnis und den Fehlercode bei Wiederprüfung. |
| Writer · Versionskonflikt und Eindeutigkeitsverletzung | `SPEC-440` Nr. 3 trägt die Abbildung der Testrückgabe bzw. der Ausnahme des Speicherdoubles auf den Fehlercode. |
| Writer und Cleanup · fremde Mandantenkennung | `SPEC-441` Nr. 2 g) (1) trägt die Abweisung mit `ScopeViolation`. |
| WriteBack · vorbereitete Version bei eigenem Vorteil | `SPEC-386` Nr. 9 a) (3) trägt den Auditausgang `REJECTED` mit `OWN_ADVANTAGE_REJECTED`. |
| WriteBack · Audit bei überschrittener Policy-Grenze | `SPEC-388` Nr. 3 trägt den Auditausgang `REJECTED` mit `POLICY_LIMIT_EXCEEDED`. |

Die Falllisten auf `84927aa21` und `65e97c43a` enthalten dieselben 29 Fälle der drei Klassen. Elf
Zuordnungen entfallen, sechs Stellenangaben ändern sich und 42 Zuordnungen bleiben bytegleich. Die
Laufablage `tagkorrektur/direkte-tags` enthält beide Falllisten und die Auswertung je Fall und Kennung.
Der Vergleich von `95dc77e44` mit `65e97c43a` belegt für alle sieben Testdateien identische ausführbare
Inhalte nach Entfernen der KDoc-Blöcke. Die Unterschiede liegen in drei Dateien.

`make -j2 stempel-check spec-abdeckung` bestätigt beide Engine-Unitläufe und alle Integrations- und
Generatorstempel. Die neu erzeugte Matrix enthält 1997 Fälle mit Kennung und meldet null Befunde.

**Auslöserprüfung.** Die Testquelländerungen liegen in `blf/core/blf-engine/src/test/`. Plan, Matrix und
Stempel gehören zu den Dateiausnahmen nach `SPEC-542` Anm. 10 Nr. 6. Die geschlossene Pfadliste aus Nr. 7 enthält
null Treffer im Slice-Diff.


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
liegt in `done/` und ist auf `main` gemergt.
Die [Engine-Folge in Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten)
startet nach der Closure von Slice 337. Die Testdateien von `blf-engine` sind frei von laufenden Änderungen
in großem Umfang. Bei Konflikt mit
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) läuft zuerst die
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

- Die Klasse umfasst zusätzliche, bereits beobachtete Varianten. **Ausgang: entfallen.** §3 führt die zwingende
  Teilfolge für Sperren und Guard, Wirkungsanzahlen sowie die Beobachtungen an der Transaktionsgrenze. Die
  Fehlerabbildung des Tresorausfalls trägt Slice 434 Nr. 13.
- Der Mengenvergleich könnte fehlende oder doppelte Wirkungen übersehen. **Ausgang: entfallen.** Die getrennten
  Gegenproben in §3 belegen fehlende und doppelte Kennungen, Seitentreffer, Freigaben und Vermerkeingaben
  sowie zulässige Permutationen auf beiden JDKs.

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

### Gelieferte Nachweise

- **Satztabelle:** §3 ordnet die 82 Fälle aus dem Diff von Slice 334 und den Bestandsfall zum erneuten
  Anlegen einer bestehenden Relation zu. Die ursprüngliche Zuordnung umfasst 16 umgestellte Orakel.
- **Teilfolgen und Rücknahme:** `ObjectWriteBackTest` prüft das letzte Audit, die Wirkungsanzahl und den Zustand
  nach verlorenem Vergleichsschreiben. `MutationReadViewTest` prüft Obergrenze, exklusiven Cursor, vollständige
  Treffer und vorzeichenlose UUID-Ordnung. `ObjectDeletionCleanupTest` und `EngineObjectWriterTest` beobachten
  den erhaltenen Fachstand nach einer fehlgeschlagenen Tresorwirkung. Beim erneuten Anlegen einer bestehenden
  Relation bleiben ID und Version erhalten. Der Fall prüft außerdem Sperren, Rechteöffnung und die am Guard
  beobachteten Ziel- und Relationsfragen samt gelesener Relation. Das leere Mitschreibdelta ist zulässig.
- **Gegenproben:** §3 belegt auf JDK 21 und 25 die 26 ersten Varianten (18 rot, acht grün), die acht Varianten der
  ersten Nacharbeit (sieben rot, eine grün) und die sieben Zusatzvarianten (sechs rot, eine grün). Die letzten
  Quellenänderungen betreffen KDoc in drei Testdateien. Der Vergleich der ausführbaren Rümpfe zur letzten
  Probenbasis steht in §3.
- **Matrix und Stempel:** `make spec-abdeckung` meldet 1.997 Fälle mit Kennung und 0 Formbefunde. V-1
  korrigiert die wirksamen Tags in 29 Fällen, deren Alt- und Neuzuordnung in §3 belegt ist. Der eigene
  `make stempel-check` der Nachverifikation bestätigt drei gültige Integrations- und zwei Generatorstempel.
- **Rollenbelege:** [Review](../../../reviews/2026-12-15-slice-437-review.md) auf `d1902f1f4`,
  [Nachreview](../../../reviews/2026-12-15-slice-437-nachreview.md) auf `bde845926`,
  [Verifikation](../../../reviews/2026-12-15-slice-437-verifikation.md) auf `99eab8806` und
  [Nachverifikation](../../../reviews/2026-12-15-slice-437-nachverifikation.md) auf `bf6f49a14`. F-1, F-2, N-1
  und V-1 sind geschlossen. Für den internen Test-Slice entfällt die Validierung auf End-Nutzer-Wert.
- **Gates:** Vollgate des Implementers auf `1b7834778` Exit 0, Hauptzweig-Vollgate auf `d2a654178`
  Exit 0 nach 319 s. Die beiden Stichproben waren `test-blf-engine-jdk21` und `test-referenzanwendung-jdk21`.
  Der Lieferdiff `587dd63f0..d2a654178` umfasst sieben Dateien unter
  `blf/core/blf-engine/src/test/`, die erzeugte Matrix, zwölf Unit-Stempel/Messdateien und Planungs- und
  Prüfdokumente. Der Lieferdiff belegt den internen Testschnitt. Im Diff liegt kein Auslöser
  nach `SPEC-542` Anm. 10 Nr. 7. Die Wellen-Closure trägt ihre E2E-Pflichtläufe.

### Steering Loop und verbleibende Träger

- **Steering-Loop-Eintrag:** Beim Ersatz einer vollständigen Aufrufspur führt die Satzmatrix jede bisher
  beobachtete vertragliche Teilfolge zu einem eigenen Orakel. Der Bestandsfall zur Relation prüft deshalb die
  Sperr- und Guard-Teilfolgen neben dem unveränderten Ergebnis. Die Gegenproben trennen jede Verletzung vom
  zulässigen leeren Mitschreibdelta. Der Tagsabgleich liest den wirksamen Klassen- und Fallbezug aus der
  erzeugten Fallliste und vergleicht ihn mit der konkreten Assertion.
- **Beobachtungs-Register:**
  [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-437.md),
  [`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-437.md)
  und
  [`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-437.md).
- **Fachliche Anschlüsse:**
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
  Nr. 13 trägt die Fehlerabbildung des Tresorausfalls.
  [slice-439](../in-progress/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md)
  trägt den Zustandsbeleg beim referenzierten Löschen und die weiteren Zusagen der Rechteprüfung am Objektpfad.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slices und Register.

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
