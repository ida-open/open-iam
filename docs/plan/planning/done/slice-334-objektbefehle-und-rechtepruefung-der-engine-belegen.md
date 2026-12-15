# Slice slice-334: Objektbefehle und Rechteprüfung der Engine belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** [LH-FA-02.a](../../../../spec/specification.md#lh-fa-02a--objektänderung) · `SPEC-440`
(Objekt- und Relationsports) · `SPEC-126` · `SPEC-386` · `SPEC-388` Nr. 1 d) · `SPEC-172` ·
`SPEC-539` (Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-334`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lesesicht einer Mutation, das Schreiben und Rückschreiben von Objekten, das Aufräumen nach dem Löschen und
die Rechteprüfung der Neuberechnung in `blf-engine` sind mit Unit-Tests zu
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) belegt.

**Ist und Ziel:** `blf-engine` 2278 von 3178 Zeilen (71,68 %, Untergrenze 70) im Bericht von `make coverage-check` auf
dem Closure-Stand von slice-326 am 2026-12-11; die Zahlen von 2026-12-10 (2020 von 3146, Untergrenze 60) sind mit den
Fällen der Vorschau überholt (Nachschau N-1 und Verifikation H-4 von slice-326). Ungedeckt im Gegenstand waren beim
Neuschnitt rund 182 Zeilen; der Lauf misst beim Start neu. Ziel: `blf-engine` hebt seine Untergrenze nach der
Sperrklinke; 80 % erreicht es mit
[slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md). Gemessen wird allein
`make test`; die Läufe mit Testumgebung zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Keine Fälle zur Vorschau berechneter Werte (`RuleGraphCalculationPreview`, `PreviewTargets`, `PreviewEffort`) außer
  den beiden aus slice-326 §7 (Verifikation V-2 und V-3, Liefer-Punkt „Vorschau“) — `slice-326` aus `wave-004-kern`
  hat ihren Vertrag festgelegt und ihre übrigen Fälle gebracht (Welle §6).
- Keine Fälle zu `EngineJfr` und `EngineMessmarken` — sie tragen die Messung, `make skalierungsmessung` prüft sie (Welle
  §6).
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Lesesicht und Schreiben: `MutationReadView`, `EngineObjectWriter`, `ObjectComponent`, `ObjectWriteBack` und
      `Evaluator` haben Fälle zu [LH-FA-02.a](../../../../spec/specification.md#lh-fa-02a--objektänderung) und
      `SPEC-440`.
- [x] Löschen: `ObjectDeletionCleanup` hat Fälle zu
      [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Löschumfang).
- [x] Rechte: `RecalculationRightCheck` hat Fälle zu `SPEC-386`, `SPEC-388` und `SPEC-402`.
- [x] Vorschau (aus slice-326 §7): Fälle in `RuleGraphCalculationPreviewTest` zu `SPEC-388` Nr. 1 d). Das Objekt
      eines Werts mit den Ständen vorhanden und fehlend in der Vorher- und in der Nachhersicht, je Paar ein Fall:
      beide vorhanden ergibt Werte, nur nachher (geplante Anlage) `before = null`, nur vorher (Löschung)
      `after = null`, keines `MissingInput`; die Probe V1 der Verifikation von slice-326 (`&&` zu `||`) ist rot. Der
      Aufwand ist aus `SPEC-388` Nr. 1 d) (jede geprüfte Beziehung) und `SPEC-172` (jeder ausgewertete
      Ausdrucksknoten) gerechnet (ohne und mit erreichter ruhender Beziehung, die die zweite Auswertung mitzählt),
      nicht aus einem Lauf übernommen; die
      Probe V2 (Ausdrucksknoten zählen nicht) ist rot.
- [x] Untergrenze: Die Zeilen von `blf-engine` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Tags (Planänderung des Nutzers): Die Fälle dieses Slice tragen ihre Festlegung als `@spec` nach
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft;
      `make spec-abdeckung` ist gelaufen, die Matrix `docs/developer/spec-abdeckung.md` ist committet, §7 nennt die
      Zahlen der Fälle je Festlegung.
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein
      die Testnähte aus §3.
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
| `blf/core/blf-engine/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` (Planänderung des Nutzers: Tags) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `MutationReadView` (55), `EngineObjectWriter` (36), `RecalculationRightCheck` (26), `ObjectComponent` (25),
  `Evaluator` (18), `ObjectWriteBack` (11), `ObjectDeletionCleanup` (11). Die Liste ist der Ausgang, nicht die Grenze:
  §1 hält die Abgrenzung, die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Läufe mit Testumgebung über
  `make test` hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung
  der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Rückschreiben ohne Versionsprüfung; Löschen
  lässt eine Relation stehen; Rechteprüfung ohne Mandant; in jeder Bedingung der Rechteprüfung jedes Glied einzeln.

### Plan des Laufs

**Gelesen:** `harness/README.md`, `AGENTS.md`, `SPEC-440`, `SPEC-441` Nr. 2 bis 4 und 6, `SPEC-125` d), `SPEC-126`,
`SPEC-172`, `SPEC-235` bis `SPEC-240`, `SPEC-340` Nr. 7, `SPEC-385` Nr. 7, `SPEC-386` Nr. 9, `SPEC-388` Nr. 1,
`SPEC-460`, `SPEC-545` und
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) mit Kriterien.

**Ist beim Start:** `blf-engine` 2694 von 3201 Zeilen (84,16 %), Zweige 1708 von 2584; Untergrenze 80.

**Doubles:** `InMemory.kt`, `UnusedStores.kt`, `StubCatalog`, `RecordingParticipant` und eigene Doubles der Testklassen.
Gebundene Doubles nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
gibt es in `blf-engine` nicht: das Modul hängt nicht an `blf-testing`. Ein Double, das ein Verhalten des Speichers
festlegt (verlorenes Compare-and-Set, Verletzung beim Löschen), ist ohne Vertragslauf und nennt im KDoc die
Spezifikationsstelle des Falls.

**Stufe:** Unit (`make test`); kein Fall braucht eine Testumgebung. **Tags:** jeder Fall trägt `@spec` nach
`SPEC-545` Anm. 12, am Fall oder an der Klasse, mit dem Kriterium nur nach `LH-FA-<NN>` und nur wo der Fall es prüft.

**Planänderung (Nutzer):** Die Fälle dieses Slice tragen ihre Tags nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, damit
`docs/developer/spec-abdeckung.md` sie zeigt; dazu fährt die Closure `make spec-abdeckung` einmal und committet die
Matrix. Eine Kommentaränderung ändert die Eingangs-Hashes der Stempel; `make gates` schreibt sie neu.

**Träger der Stellen ohne Festlegung:**
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md).
Kein Fall schreibt dort das Ist fest.

### Matrix der Stände

Je Klasse die Achsen der Eingabe; Art je Zelle: **F** neuer Fall, **V** vorhanden (Fall aus einem früheren Slice),
**K** keine Festlegung (Träger slice-434), **A** nicht erreichbar oder gleichwertig. Spalte Fall: Name des Falls ohne
den Rest des Namens.

**`MutationReadView`** (`SPEC-388` Nr. 1 b), `SPEC-441` Nr. 4 e), `PDS-CT-01` bis `PDS-CT-03`):

| Stand | Erwartung | Stelle | Art, Fall |
|---|---|---|---|
| Objekt Anlage, vorher / nachher | fehlt / steht | `SPEC-388` Nr. 1 b) | F, `find liefert vorher` |
| Objekt Änderung, vorher / nachher | Vorherstand / Nachherstand | `SPEC-388` Nr. 1 b) | F, `find liefert vorher` |
| Objekt Löschung, vorher / nachher | steht / fehlt | `SPEC-388` Nr. 1 b) | F, `find liefert vorher` |
| Objekt unberührt, andere Art | Lesestand, `null` bei fremder Art | `SPEC-388` Nr. 1 b) | F, `find liefert vorher` |
| `page`: Anlage, Änderung, Löschung | eingefügt, ersetzt, weggelassen | `SPEC-388` Nr. 1 b) | F, `page nachher fuegt` |
| `page`: limit, Quelle füllt mehrere Seiten | höchstens `limit`, aufsteigend | `SPEC-441` Nr. 4 e) | F, `page nachher liefert` |
| `page`: Kennung mit Vorzeichenbit | vorzeichenlos geordnet, jedes einmal | `SPEC-441` Nr. 4 e) | F, `page ordnet` |
| `relations`: 100 / 101 bei Größe 100 | zwei Seiten ohne Lücke | `PDS-CT-02` | F, `relations nachher liefert` |
| `relations`: Ruhen geändert, Löschung, Art, Ende | ersetzt, entfernt, getrennt | `PDS-CT-03` | F, `relations nachher ersetzt` |
| `relations` hinter Cursor | neue Beziehungen hinter ihm | `PDS-CT-02` | F, `relations hinter` |
| `count`: Anlage, Löschung, Ruhen | +1, -1, 0 | `PDS-CT-02` | F, `count nachher` |
| Geltungsraum anderer Mandant / Installation | `ScopeViolation` | `SPEC-388` Nr. 4 | F, `eine Sicht eines`, `ein Objekt eines` |
| Delta mit wechselnder oder doppelter Kennung | Reaktion nicht festgelegt | `SPEC-388` Nr. 1 | K, slice-434 Nr. 3 |
| Quelle mit zu langer oder unaufsteigender Seite | Reaktion nicht festgelegt | `SPEC-441` Nr. 4 e) | K, slice-434 Nr. 3 |

**`ObjectDeletionCleanup`** (`SPEC-240` Nr. 1, `SPEC-125` d),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary):

| Stand | Erwartung | Stelle | Art, Fall |
|---|---|---|---|
| Token in zwei Versionen | je Version ein `release`, doppelt gezählt | `SPEC-240` Nr. 1 | F, `die Loeschung gibt` |
| Form `D1.` oder kein Token, ohne Tresor | kein `release`, offene Urheber geräumt | `SPEC-235` Nr. 3 | F, `eine deterministische Form` |
| Token ohne Tresor | `PSEUDONYMIZATION_UNAVAILABLE`, nichts geräumt | `SPEC-235` Nr. 4 | F, `ein Verweis ohne Tresor` |
| Tresor fällt aus / Konflikt / fremder Raum | Code / unverändert | `SPEC-236` Nr. 8 | F, `der Ausfall` |
| Mandant fremd (Transaktion, Objekt, Version) | `ScopeViolation` | `SPEC-441` Nr. 3 f) | F, `eine fremde Mandantenkennung` |
| Neuberechnung am Objekt | Vermerke und offene Urheber entfernt | `SPEC-125` d) | F, `die Loeschung raeumt` |
| Ungültige Form, Version fremder Kennung | Reaktion nicht festgelegt | `SPEC-235` Nr. 3 | K, slice-434 Nr. 2, 3 |

**`ObjectWriteBack`** (`SPEC-440` Nr. 5, `SPEC-042` e), `SPEC-123`, `SPEC-041` i)):

| Stand | Erwartung | Stelle | Art, Fall |
|---|---|---|---|
| Erfolg | Objekt, Ereignis, Mitschreibende, Aufruferschritt, Audit zuletzt | `SPEC-440` Nr. 5 l) bis n) | F, `das Rueckschreiben schreibt` |
| Version mit Token | Zählung im Tresor | `SPEC-236` Nr. 2 | F, `eine zurueckgeschriebene Version` |
| rechterelevant leer / gefüllt | Feld fehlt / sortiert ohne Werte | `SPEC-123` | F, `rechterelevante Attribute` |
| Abweisung | Version geschrieben, Audit `REJECTED` mit Code | `SPEC-386` Nr. 9 a) | F, `eine Abweisung schreibt` |
| Version inzwischen geändert | weder Ereignis noch Audit | `SPEC-441` Nr. 4 b) | F, `ein Rueckschreiben an` |
| Abweisung ohne Fachschreiben, Regelstand | nur Audit mit Code und Auftrag | `SPEC-041` i) | F, `die abgewiesene`, `die Abweisung` |

**`RecalculationRightCheck`** (`SPEC-386` Nr. 9 a), `SPEC-388` Nr. 1 a), `SPEC-402`, `SPEC-441` Nr. 6, `SPEC-126`):

| Stand | Erwartung | Stelle | Art, Fall |
|---|---|---|---|
| Vermerk: keiner | Prüfung, geprüfte Urheber markiert | `SPEC-388` Nr. 1 a) | V und F, `ein bestandenes`, `Erstbestimmung` |
| Ergebnis gleich Stand | keine Änderung | `SPEC-440` Nr. 6 a) | F, `ein Ergebnis gleich` |
| Vermerk anderes Attribut | unberührt | `SPEC-386` Nr. 9 a) | F, `ein Vermerk eines nicht` |
| Vermerk, Ergebnis weicht ab, Eingabe nicht neu | `UndeterminedValue`, Vermerk bleibt | `SPEC-386` Nr. 9 a) (2) | F, `ein bestehender Vermerk` |
| Eingaben: eine von mehreren nicht neu | zurückgehalten | `SPEC-386` Nr. 9 a) (2) | F, `ein Vermerk mit einer` |
| Eingaben: alle neu, Ergebnis besteht | Vermerk endet | `SPEC-386` Nr. 9 a) (2) | F, `ein Vermerk, dessen` |
| Ergebnis gleich `baseline` | Vermerk endet | `SPEC-386` Nr. 9 a) (2) | F, `ein Vermerk endet` |
| Eingabe doppelt gelesen | im Vermerk einmal | `SPEC-386` Nr. 9 a) | F, `ein fortgefuehrter` |
| Vermerk gleichzeitig entfernt / geschrieben | Berechnung bricht ab, kein Vermerk | `SPEC-441` Nr. 6 d) | F (Ausnahme, nicht ihr Typ), `ein verlorenes` |
| Prüfung weist ab: Vorteil, Grenze / Ausfall | Vermerk / schreibt nichts, wirft | `SPEC-386` Nr. 9 a) (3) | F, `eine Abweisung schreibt` |
| Prüfung weist mit anderem Code ab | Reaktion nicht festgelegt | `SPEC-386` Nr. 9 a) (3) | K, slice-434 Nr. 6 |
| Pfadbeziehung gelesen / nicht, Pfadobjekt | zählt / zählt nicht | `SPEC-386` Nr. 8 | F, `offene Urheber`, `die offene Anlage` |
| Urheber mehrerer Zeilen | Vereinigung, unbekannt wirkt fort | `SPEC-402` Nr. 3 | F, `die Urheber vereinigen` |
| Urheber behaltener Vermerke in der Prüfung | Reaktion nicht festgelegt | `SPEC-386` Nr. 9 a) (2) | K, slice-434 Nr. 8 |

**`EngineObjectWriter`, `Evaluator`, `ObjectComponent`** (`SPEC-440` Nr. 3 bis 6, `SPEC-441` Nr. 3, 4, `SPEC-235`,
`SPEC-236`, `SPEC-356`, `SPEC-385` Nr. 7, `SPEC-460`,
[LH-FA-02.a](../../../../spec/specification.md#lh-fa-02a--objektänderung)):

| Stand | Erwartung | Stelle | Art, Fall |
|---|---|---|---|
| Transaktion eines anderen Mandanten, jeder Einstieg | `ScopeViolation` vor jeder Wirkung | `SPEC-441` Nr. 3 f) | F, `jeder Einstieg` |
| Befehlswert als Form | `SCHEMA_VALIDATION_FAILED` | `SPEC-235` Nr. 3 | F, `eine Form als` |
| Version gleich / ungleich gespeichert, Ergebnis | `OBJECT_VERSION_CONFLICT` / geschrieben | `SPEC-441` Nr. 4 b) | F, `eine Aktualisierung`, `ein unveraendertes`, `ein verlorenes` |
| Eindeutigkeit verletzt | `UNIQUENESS_VIOLATED` mit Attribut | `SPEC-441` Nr. 4 c) | F, `eine Verletzung der Eindeutigkeit` |
| Token je Attribut, ohne Tresor, Ausfall | gezählt, sortiert / Code | `SPEC-236` Nr. 2, 8 | F, `eine geschriebene Version zaehlt`, `ein Token`, `ein Fehler` |
| Quellschutz gleich / ungleich | behalten / abgewiesen | `SPEC-356` Nr. 7 | F, `der Quellschutz` |
| Unbekannter Typ, berechnetes Attribut | `SCHEMA_VALIDATION_FAILED` | `SPEC-440` Nr. 3 | F, `ein unbekannter Typ` |
| Version trägt Herkunft | Urheber, Ereignis | `SPEC-441` Nr. 4 f) | F, `eine geschriebene Version haelt` |
| `attribute.write` `NEW`, `HIDE` | gefragt, weggelassen | `SPEC-385` Nr. 7 | F, `ObjectAttributeChecksTest` |
| Ausdruck: fehlend, unbestimmt, Sammlung, Pfad | nach `SPEC-460` Nr. 10, `SPEC-340` Nr. 7 | F, `EvaluatorTest` |
| `trim` je `White_Space`-Zeichen und Nachbar | entfernt / bleibt | `SPEC-460` Nr. 8 | F, `trim entfernt` |
| Löschen der Objektzeile: verloren / referenziert | `OBJECT_VERSION_CONFLICT` / `OBJECT_REFERENCED` | `SPEC-441` Nr. 4 b), c) | F, `ObjectMutationCommandRightsTest` |
| Vorbedingungen, Sperre, andere Verletzungen | Reaktion nicht festgelegt | `SPEC-440` Nr. 5 g) | K, slice-434 Nr. 5, 7, 11 |

**`RuleGraphCalculationPreview`** (`SPEC-388` Nr. 1 d), `SPEC-172`):

| Stand vorher / nachher | Erwartung | Stelle | Art, Fall |
|---|---|---|---|
| vorhanden / vorhanden | Werte beider Stände | `SPEC-388` Nr. 1 d) | V, `ein berechneter Listenwert` |
| fehlt / vorhanden (Anlage) | `before` abwesend | `SPEC-388` Nr. 1 d) | F, `eine geplante Anlage` |
| vorhanden / fehlt (Löschung) | `after` abwesend | `SPEC-388` Nr. 1 d) | F, `eine geplante Loeschung` |
| fehlt / fehlt | `MissingInput` | `SPEC-388` Nr. 1 d) | V und F, `eine fehlende Referenz`, `ein Objekt, das in keiner` |
| Anlage ohne Beziehung | Aufwand 1, Grenze 0 ergibt `LimitExceeded` | `SPEC-172` | F, `eine Anlage ohne Beziehung` |
| ruhende Beziehung erreicht, vorher und nachher | Paare getrennt, zweite Auswertung zählt | `SPEC-388` Nr. 1 d) | F, `eine erreichte ruhende` |
| Ruhen erst nachher | allein das Nachherpaar getrennt | `SPEC-388` Nr. 1 d) | F, `ein Ruhen erst` |
| Aufwand je gelesenem Ziel | Zählung nicht festgelegt | `SPEC-172` | K, slice-434 Nr. 1 |

### Mutationstabelle

Die Läufe liefen in Wegwerf-Arbeitsbäumen des committeten Stands (`AGENTS.md` §6), je Mutation ein Lauf der Testklassen
der Klasse; Sensor: `./gradlew :blf-engine:test` mit den Klassen der Stelle. Jede Bedingung ist je Teil mutiert, jede
Grenze um eins, jede Auflistung und jede Rückgabe. Eine rote Mutation nennt den ersten roten Fall; eine grüne ist **A**
(nicht erreichbar oder gleichwertig) oder **K** (Spec schweigt, Träger slice-434), die nicht übersetzbaren haben eine
Ersatzmutation mit rotem Fall. Die Probe V1 der Verifikation von slice-326 (`&&` zu `||` in
`RuleGraphCalculationPreview` Zeile 97) und V2 (`input.budget.step` in `Evaluator` Zeile 52 entfernt)
stehen in der Tabelle unter V und E und sind rot.

**MutationReadView** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- R1 `MutationReadView.kt:24` `ence.tenantId != tenantId` zu `ence.tenantId == tenantId`: rot: find liefert vorher den
  Vorherstand und nach
- R2 `MutationReadView.kt:24` `it.tenantId != tenantId` zu `it.tenantId == tenantId`: rot: find liefert vorher den
  Vorherstand und nach
- R3 `MutationReadView.kt:24` `== true` zu `== false`: rot: find liefert vorher den Vorherstand und nach
- R4 `MutationReadView.kt:27` `erence.typeId && it.id` zu `erence.typeId || it.id`: K: Reaktion auf wechselnde Kennung
  nicht festgelegt (slice-434 Nr. 3)
- R4b `MutationReadView.kt:27` `it.typeId == referenc` zu `it.typeId != referenc`: rot: find liefert vorher den
  Vorherstand und nach
- R4c `MutationReadView.kt:27` `it.id == referenc` zu `it.id != referenc`: rot: find liefert vorher den Vorherstand
  und nach
- R4d `MutationReadView.kt:27` `!= false` zu `!= true`: rot: find liefert vorher den Vorherstand und nach
- R5 `MutationReadView.kt:28` `if (after) ent` zu `if (!after) ent`: rot: find liefert vorher den Vorherstand und nach
- R6 `MutationReadView.kt:32` `if (after) ent` zu `if (!after) ent`: rot: relations hinter einem Cursor liefert auch d
- R7 `MutationReadView.kt:38` `it.dormant` zu `false`: rot: relations nachher ersetzt eine Aenderung des
- R8 `MutationReadView.kt:42` `if (!after) 0L` zu `if (after) 0L`: rot: count nachher addiert Anlagen, zieht Loeschu
- R9 `MutationReadView.kt:43` `-> 1L` zu `-> -1L`: rot: count nachher addiert Anlagen, zieht Loeschu
- R10 `MutationReadView.kt:44` `-> -1L` zu `-> 1L`: rot: count nachher addiert Anlagen, zieht Loeschu
- R11 `MutationReadView.kt:50` `source.scope !=` zu `source.scope ==`: rot: relations hinter einem Cursor liefert auch
  d
- R12 `MutationReadView.kt:51` `.objects.size && replaced.` zu `.objects.size || replaced.`: K: Reaktion auf doppelte
  Kennung nicht festgelegt (slice-434 Nr. 3)
- R13 `MutationReadView.kt:56` `key in objects` zu `key !in objects`: rot: find liefert vorher den Vorherstand und
  nach
- R14 `MutationReadView.kt:60` `it.typeId == typeId` zu `it.typeId != typeId`: rot: page nachher fuegt Anlagen ein,
  ersetzt Aend
- R15 `MutationReadView.kt:61` `greater(it.id, after)` zu `true`: rot: page nachher fuegt Anlagen ein, ersetzt Aend
- R16 `MutationReadView.kt:63` `!in objects` zu `in objects`: rot: page nachher fuegt Anlagen ein, ersetzt Aend
- R17 `MutationReadView.kt:64` `tedBy { it.id.toString() }` zu `tedBy { it.id.mostSignificantBits }`: rot: page
  nachher fuegt Anlagen ein, ersetzt Aend
- R18 `MutationReadView.kt:64` `.take(limit)` zu `.take(limit - 1)`: rot: page nachher fuegt Anlagen ein, ersetzt Aend
- R19 `MutationReadView.kt:64` `.take(limit)` zu `.take(limit + 1)`: rot: page nachher fuegt Anlagen ein, ersetzt Aend
- R20 `MutationReadView.kt:68` `nodeId, end) +` zu `nodeId, end) -`: rot: count nachher addiert Anlagen, zieht Loeschu
- R21 `MutationReadView.kt:69` `elationTypeId == relation` zu `elationTypeId != relation`: rot: count nachher addiert
  Anlagen, zieht Loeschu
- R22 `MutationReadView.kt:69` `t.key.at(end) == nodeId` zu `t.key.at(end) != nodeId`: rot: count nachher addiert
  Anlagen, zieht Loeschu
- R23 `MutationReadView.kt:75` `value != null &&` zu `value == null &&`: A: nicht übersetzbar; Ersatz R23a nicht
  übersetzbar, die Löschung einer Beziehung bricht ohne den Teil jeden Fall mit `checkNotNull`
- R23a `MutationReadView.kt:75` `value != null &&` zu `·`: A: nicht übersetzbar; Teil `value != null` ist durch
  `checkNotNull` danach nicht beobachtbar
- R24 `MutationReadView.kt:75` `elationTypeId == relation` zu `elationTypeId != relation`: rot: relations hinter einem
  Cursor liefert auch d
- R25 `MutationReadView.kt:75` `ref.at(end) == nodeId &` zu `ref.at(end) != nodeId &`: rot: relations hinter einem
  Cursor liefert auch d
- R26 `MutationReadView.kt:76` `greater(value.relation.relationId, after)` zu `true`: rot: relations hinter einem
  Cursor liefert auch d
- R27 `MutationReadView.kt:79` `!in replace` zu `in replace`: rot: relations nachher ersetzt eine Aenderung des
- R28 `MutationReadView.kt:80` `on.relationId.toString() }` zu `on.relationId.leastSignificantBits }`: rot: relations
  nachher liefert bei 101 Eintraegen
- R29 `MutationReadView.kt:80` `.take(limit)` zu `.take(limit - 1)`: rot: relations nachher liefert bei 101 Eintraegen
- R30 `MutationReadView.kt:84` `end == Relation` zu `end != Relation`: rot: relations hinter einem Cursor liefert auch
  d
- R31 `MutationReadView.kt:86` `other == null ||` zu `other != null ||`: rot: relations hinter einem Cursor liefert
  auch d
- R32 `MutationReadView.kt:86` `d.toString() > other.toS` zu `d.toString() >= other.toS`: rot: relations hinter einem
  Cursor liefert auch d
- R33 `MutationReadView.kt:91` `limit > 0` zu `limit >= 0`: A: Vorbedingung `limit > 0`, kein Aufrufer übergibt 0
- R34 `MutationReadView.kt:96` `rows.size <= limit` zu `rows.size < limit`: rot: page nachher fuegt Anlagen ein,
  ersetzt Aend
- R35 `MutationReadView.kt:96` `rows.all {` zu `rows.any {`: rot: relations hinter einem Cursor liefert auch d
- R36 `MutationReadView.kt:98` `rows.size < limit` zu `rows.size <= limit`: rot: page ordnet Kennungen vorzeichenlos
  und lief
- R37 `MutationReadView.kt:100` `didates.size < limit` zu `didates.size <= limit`: A: liest eine Seite mehr, das
  Ergebnis schneidet `page` danach auf `limit`
- R38 `MutationReadView.kt:101` `candidates.take(limit)` zu `candidates`: A: `page` schneidet danach noch einmal auf
  `limit`
- R39 `MutationReadView.kt:56` `if (key in objects) objects[key] else source.fin` zu `source.fin`: rot: find liefert
  vorher den Vorherstand und nach
- R40 `MutationReadView.kt:34` `"\u0000"` zu `""`: A: Kennungen haben feste Länge, das Trennzeichen ändert keine
  Abbildung

**ObjectDeletionCleanup** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- C1 `ObjectDeletionCleanup.kt:22` `tx.scope != Transact` zu `tx.scope == Transact`: rot: ein Verweis ohne Tresor
  weist die Loeschung
- C2 `ObjectDeletionCleanup.kt:22` `ored.tenantId != tenantId` zu `ored.tenantId == tenantId`: rot: ein Verweis ohne
  Tresor weist die Loeschung
- C3 `ObjectDeletionCleanup.kt:25` `sion.tenantId != tenantId` zu `sion.tenantId == tenantId`: rot: ein Verweis ohne
  Tresor weist die Loeschung
- C4 `ObjectDeletionCleanup.kt:26` `ersion.typeId == stored.t` zu `ersion.typeId != stored.t`: rot: ein Verweis ohne
  Tresor weist die Loeschung
- C5 `ObjectDeletionCleanup.kt:26` `version.id == stored.i` zu `version.id != stored.i`: rot: ein Verweis ohne Tresor
  weist die Loeschung
- C6 `ObjectDeletionCleanup.kt:26` `stored.typeId && version.i` zu `stored.typeId || version.i`: K: Version fremder
  Kennung (slice-434 Nr. 3)
- C7 `ObjectDeletionCleanup.kt:33` `references.isNotEmpty()` zu `references.isEmpty()`: rot: ein Verweis ohne Tresor
  weist die Loeschung
- C8 `ObjectDeletionCleanup.kt:35` `e::attributeId, Reference::token)` zu `e::attributeId)`: K: Reihenfolge der
  Freigabe (slice-434 Nr. 12)
- C9 `ObjectDeletionCleanup.kt:35` `By(Reference::attributeId, Reference::token)` zu `By(Reference::token)`: rot: die
  Loeschung gibt je Version jedes Token fr
- C10 `ObjectDeletionCleanup.kt:39` `recalculation?.removeDeletedObjectData(tx, stored)` zu `Unit`: rot: eine
  deterministische Form traegt keinen Ver
- C11 `ObjectDeletionCleanup.kt:46` `failure is ScopeViolation` zu `false`: rot: der Ausfall des Tresors ist
  PSEUDONYMIZATION
- C12 `ObjectDeletionCleanup.kt:47` `sactionFailed &&` zu `sactionFailed ||`: A: nicht übersetzbar; Ersatz C12a, C12b
  rot
- C12a `ObjectDeletionCleanup.kt:47` `failure is TransactionFailed && failure.kind != Tr` zu `false`: rot: der Ausfall
  des Tresors ist PSEUDONYMIZATION
- C12b `ObjectDeletionCleanup.kt:47` `failure.kind != Transact` zu `failure.kind == Transact`: rot: der Ausfall des
  Tresors ist PSEUDONYMIZATION
- C13 `ObjectDeletionCleanup.kt:47` `failure.kind != Transact` zu `failure.kind == Transact`: rot: der Ausfall des
  Tresors ist PSEUDONYMIZATION
- C14 `ObjectDeletionCleanup.kt:57` `form.startsWith("D1.")` zu `null -> form.startsWith("D2.") -> null`: rot: eine
  deterministische Form traegt keinen Ver
- C15 `ObjectDeletionCleanup.kt:57` `.startsWith("D1.")` zu `.startsWith("D")`: K: ungültige Form (slice-434 Nr. 2)
- C16 `ObjectDeletionCleanup.kt:58` `.startsWith("T1.")` zu `.startsWith("T")`: K: ungültige Form (slice-434 Nr. 2)

**RecalculationRightCheck** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- K1 `RecalculationRightCheck.kt:47` `y.attributeId in prepare` zu `y.attributeId !in prepare`: rot: ein Vermerk,
  dessen Eingaben alle neu geschr
- K2 `RecalculationRightCheck.kt:49` `.attributeId] != block.ba` zu `.attributeId] == block.ba`: rot: ein verlorenes
  Entfernen eines Vermerks bric
- K3 `RecalculationRightCheck.kt:50` `lock.inputs.isEmpty() ||` zu `lock.inputs.isNotEmpty() ||`: rot: ein Vermerk,
  dessen Eingaben alle neu geschr
- K4 `RecalculationRightCheck.kt:50` `.inputs.any { !it.rewritt` zu `.inputs.any { it.rewritt`: rot: ein Vermerk,
  dessen Eingaben alle neu geschr
- K5 `RecalculationRightCheck.kt:50` `block.inputs.any { !it.rew` zu `block.inputs.all { !it.rew`: rot: ein Vermerk
  mit einer nicht neu geschriebene
- K6 `RecalculationRightCheck.kt:52` `f (retained.isEmpty()) a` zu `f (retained.isNotEmpty()) a`: rot: ein bestehender
  Vermerk mit abweichendem Aus
- K7 `RecalculationRightCheck.kt:54` `f (retained.isEmpty()) c` zu `f (retained.isNotEmpty()) c`: K: Urheber
  behaltener Vermerke (slice-434 Nr. 8)
- K8 `RecalculationRightCheck.kt:56` `before.takeUnless` zu `before.takeIf`: rot: jede andere Berechnung prüft das
  Objekt als
- K9 `RecalculationRightCheck.kt:62` `(blocks - retained.toSet())` zu `blocks`: rot: ein bestehender Vermerk mit
  abweichendem Aus
- K10 `RecalculationRightCheck.kt:64` `it.properties != before.p` zu `it.properties == before.p`: rot: ein Ergebnis
  gleich dem gespeicherten Stand
- K11 `RecalculationRightCheck.kt:65` `retained.isNotEmpty()` zu `retained.isEmpty()`: rot: ein Vermerk, dessen
  Eingaben alle neu geschr
- K12 `RecalculationRightCheck.kt:68` `verdict.code !in setOf` zu `verdict.code in setOf`: rot: ein Speicher ohne
  portablen Zugang schreibt
- K13 `RecalculationRightCheck.kt:68` `NTAGE_REJECTED, ErrorCode.POLICY_LIMIT_EXCEEDED` zu `NTAGE_REJECTED`: rot: eine
  Abweisung schreibt den Vermerk nur bei
- K14 `RecalculationRightCheck.kt:68` `ErrorCode.OWN_ADVANTAGE_REJECTED, ErrorCode.POLICY` zu `ErrorCode.POLICY_LIM`:
  rot: ein Speicher ohne portablen Zugang schreibt
- K15 `RecalculationRightCheck.kt:74` `it.properties != before.p` zu `it.properties == before.p`: rot: eine Abweisung
  schreibt den Vermerk nur bei
- K16 `RecalculationRightCheck.kt:82` `+ job.objectId` zu `·`: rot: ein Speicher ohne portablen Zugang schreibt
- K17 `RecalculationRightCheck.kt:88` `in prepare` zu `!in prepare`: rot: jede andere Berechnung prüft das Objekt als
- K18 `RecalculationRightCheck.kt:89` `ation != null && target !=` zu `ation != null || target !=`: A: nicht
  übersetzbar; Ersatz K18a, K18b rot
- K18a `RecalculationRightCheck.kt:90` `in prepared.pathRelations` zu `in emptySet<RelationRef>()`: rot: offene
  Urheber einer gelesenen Pfadbeziehung
- K18b `RecalculationRightCheck.kt:91` `else` zu `cause.objectId == job.objectId -> else -> true`: rot: die offene
  Anlage eines anderen Pfadobjekts
- K19 `RecalculationRightCheck.kt:90` `in prepare` zu `!in prepare`: rot: offene Urheber einer gelesenen Pfadbeziehung
- K20 `RecalculationRightCheck.kt:91` `ause.objectId == job.obje` zu `ause.objectId != job.obje`: rot: ein Speicher
  ohne portablen Zugang schreibt
- K21 `RecalculationRightCheck.kt:105` `it.objectId == job.obje` zu `it.objectId != job.obje`: rot: Erstbestimmung
  allein aus der Anlage prüft d
- K22 `RecalculationRightCheck.kt:105` `t.attributeId == null &&` zu `t.attributeId != null &&`: rot: jede andere
  Berechnung prüft das Objekt als
- K23 `RecalculationRightCheck.kt:105` `elationTypeId == null &&` zu `elationTypeId != null &&`: rot: Erstbestimmung
  allein aus der Anlage prüft d
- K24 `RecalculationRightCheck.kt:105` `it.targetId == null` zu `it.targetId != null`: rot: Erstbestimmung allein aus
  der Anlage prüft d
- K25 `RecalculationRightCheck.kt:107` `== Undeterm` zu `!= Undeterm`: rot: jede andere Berechnung prüft das Objekt
  als
- K26 `RecalculationRightCheck.kt:107` `?: UndeterminedValue` zu `?: TypedValue.Text("")`: A: nicht übersetzbar;
  Ersatz K26a rot
- K26a `RecalculationRightCheck.kt:107` `(before.properties[it] ?: UndeterminedValue) == Un` zu `before.properties[it]
  == Undete`: rot: Erstbestimmung allein aus der Anlage prüft d
- K27 `RecalculationRightCheck.kt:108` `first && before.ve` zu `first || before.ve`: rot: jede andere Berechnung prüft
  das Objekt als
- K28 `RecalculationRightCheck.kt:108` `efore.version == creation` zu `efore.version != creation`: rot: jede andere
  Berechnung prüft das Objekt als
- K29 `RecalculationRightCheck.kt:108` `causes == creation` zu `causes != creation`: rot: jede andere Berechnung prüft
  das Objekt als
- K30 `RecalculationRightCheck.kt:113` `ginal.unknown ||` zu `ginal.unknown &&`: rot: die Urheber vereinigen Herkunft,
  Handelnde u
- K31 `RecalculationRightCheck.kt:113` `extra.any { it.unkn` zu `extra.all { it.unkn`: rot: ein Speicher ohne
  portablen Zugang schreibt
- K32 `RecalculationRightCheck.kt:112` `original.actors + extra` zu `extra`: A: nicht übersetzbar; Ersatz K32a bis
  K32c rot
- K32a `RecalculationRightCheck.kt:112` `riginal.actors + extra.flatMap { it.actors }` zu `riginal.actors`: rot: jede
  andere Berechnung prüft das Objekt als
- K32b `RecalculationRightCheck.kt:112` `iginal.origins + extra.flatMap { it.origins }` zu `iginal.origins`: rot: jede
  andere Berechnung prüft das Objekt als
- K32c `RecalculationRightCheck.kt:113` `iginal.unknown || extra.any { it.unknown }` zu `iginal.unknown`: rot: die
  Urheber vereinigen Herkunft, Handelnde u
- K33 `RecalculationRightCheck.kt:118` `index in indexes` zu `index !in indexes`: rot: ein bestandenes Rueckschreiben
  markiert gena
- K34 `RecalculationRightCheck.kt:131` `previous.takeUnless` zu `previous.takeIf`: rot: ein Speicher ohne portablen
  Zugang schreibt
- K35 `RecalculationRightCheck.kt:131` `if (old != null) old.baseline` zu `if (old == null) null`: rot: ein Speicher
  ohne portablen Zugang schreibt
- K36 `RecalculationRightCheck.kt:133` `istinctBy { it.copy(rewritten = false) }` zu `istinctBy { it }`: rot: ein
  fortgefuehrter Vermerk fuehrt dieselbe E
- K37 `RecalculationRightCheck.kt:134` `rsion ?: 0) + 1` zu `rsion ?: 0) + 2`: rot: ein Speicher ohne portablen Zugang
  schreibt
- K38 `RecalculationRightCheck.kt:135` `if (!blockAcces` zu `if (blockAcces`: rot: ein Speicher ohne portablen Zugang
  schreibt
- K39 `RecalculationRightCheck.kt:134` `old?.since ?: clock.now(` zu `clock.now(`: rot: ein Speicher ohne portablen
  Zugang führt ein
- K40 `RecalculationRightCheck.kt:140` `if (!jobs.remov` zu `if (jobs.remov`: rot: ein Vermerk, dessen Eingaben alle
  neu geschr

**ObjectWriteBack** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- W1 `ObjectWriteBack.kt:45` `stored.version))` zu `stored.version + 1))`: rot: das Rueckschreiben schreibt Objekt,
  Ereignis
- W2 `ObjectWriteBack.kt:45` `check(objects.up` zu `check(true || objects.up`: rot: ein Rueckschreiben an eine
  inzwischen geaend
- W3 `ObjectWriteBack.kt:46` `writer.addTokenReferences(tx, changed)` zu `Unit`: rot: eine zurueckgeschriebene Version
  zaehlt ihr
- W4 `ObjectWriteBack.kt:50` `vant.takeIf { it.isNotEmpty() }` zu `vant.takeIf { true }`: rot: rechterelevante
  Attribute stehen sortiert im
- W5 `ObjectWriteBack.kt:50` `it.sorted()` zu `it`: A: nicht übersetzbar; Ersatz W5b rot
- W5a `ObjectWriteBack.kt:50` `it.sorted()` zu `it.toList().reversed()`: A: ergibt hier die sortierte Folge; Ersatz
  W5b rot
- W5b `ObjectWriteBack.kt:50` `it.sorted()` zu `it.toList()`: rot: rechterelevante Attribute stehen sortiert im
- W6 `ObjectWriteBack.kt:51` `evaluations.takeIf { it.isNotEmpty() }` zu `evaluations`: rot: das Rueckschreiben
  schreibt Objekt, Ereignis
- W7 `ObjectWriteBack.kt:53` `mutations.applied(tx, job.tenantId, MutationChange` zu `Unit`: rot: das Rueckschreiben
  schreibt Objekt, Ereignis
- W8 `ObjectWriteBack.kt:54` `finish()` zu `Unit`: rot: das Rueckschreiben schreibt Objekt, Ereignis
- W9 `ObjectWriteBack.kt:55` `rejection == null` zu `rejection != null`: A: nicht übersetzbar; Ersatz W9a rot
- W9a `ObjectWriteBack.kt:55` `reasonCode = rejection.name` zu `reasonCode = null`: rot: eine Abweisung schreibt die
  Version und meld
- W10 `ObjectWriteBack.kt:55` `reasonCode = rejection.name` zu `reasonCode = null`: rot: eine Abweisung schreibt die
  Version und meld
- W11 `ObjectWriteBack.kt:68` `relevant.sorted()` zu `relevant.toList()`: rot: die abgewiesene Rueckschreibung
  schreibt all
- W12 `ObjectWriteBack.kt:67` `clock.now()` zu `java.time.Instant.EPOCH`: rot: die abgewiesene Rueckschreibung
  schreibt all
- W13 `ObjectWriteBack.kt:64` `effectIds()` zu `ids()`: rot: die abgewiesene Rueckschreibung schreibt all
- W14 `ObjectWriteBack.kt:74` `ids()` zu `effectIds()`: rot: die Abweisung eines Regelstandes steht mit A
- W15 `ObjectWriteBack.kt:48` `job.jobId.toStrin` zu `job.objectId.toStrin`: rot: das Rueckschreiben schreibt Objekt,
  Ereignis

**RuleGraphCalculationPreview** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- V1 `RuleGraphCalculationPreview.kt:97` `== null && afterView` zu `== null || afterView`: rot: eine Anlage ohne
  Beziehung kostet genau eine
- V1b `RuleGraphCalculationPreview.kt:97` `ref.objectId) == null` zu `ref.objectId) != null`: rot: eine geplante
  Loeschung hat den Vorherwert u
- V1c `RuleGraphCalculationPreview.kt:97` `ref.objectId) == null` zu `ref.objectId) != null`: rot: eine Anlage ohne
  Beziehung kostet genau eine
- V2 `Evaluator.kt:52` `input.budget.step(depth + ((expr as? Expr.Attr)?.p` zu `Unit`: rot: eine Anlage ohne Beziehung
  kostet genau eine
- V3 `RuleGraphCalculationPreview.kt:151` `budget.step()` zu `Unit`: K: Aufwand je Beziehung gegen Lesen des Ziels
  (slice-434 Nr. 1)
- V4 `RuleGraphCalculationPreview.kt:152` `dormantReads++` zu `Unit`: rot: eine erreichte ruhende Beziehung trennt die
- V5 `RuleGraphCalculationPreview.kt:153` `includeDormant || !edge.dormant` zu `true`: rot: eine erreichte ruhende
  Beziehung trennt die
- V6 `RuleGraphCalculationPreview.kt:104` `== dormantR` zu `!= dormantR`: rot: eine erreichte ruhende Beziehung trennt
  die
- V7 `RuleGraphCalculationPreview.kt:102` `!affected && !pending` zu `!affected || !pending`: rot: eine erreichte
  ruhende Beziehung trennt die
- V8 `RuleGraphCalculationPreview.kt:270` `consumed >= max` zu `consumed > max`: rot: eine erreichte ruhende Beziehung
  trennt die
- V9 `RuleGraphCalculationPreview.kt:271` `consumed++` zu `consumed += 0`: rot: eine erreichte ruhende Beziehung
  trennt die
- V10 `RuleGraphCalculationPreview.kt:98` `throw PreviewMissing()` zu `Unit`: rot: ein Objekt, das in keiner Sicht
  steht, ist M
- V11 `RuleGraphCalculationPreview.kt:104` `e.dormantReads + after.dormantReads` zu `e.dormantReads`: rot: ein Ruhen
  erst im Nachherstand trennt allein

**Evaluator** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- E1 `Evaluator.kt:56` `Evaluated(expr.value)` zu `Evaluated(null)`: rot: ein Zeitpunktliteral wertet zu seinem Wert a
- E3 `Evaluator.kt:71` `input.budget.inputBytes(path.inputBytes)` zu `Unit`: rot: das vorbereitete Pfadbild trägt
  Ergebnis und
- E4 `Evaluator.kt:72` `path.failure?.let { throw it }` zu `Unit`: K: Pfadfehler beim Lesen (slice-434 Nr. 10)
- E5 `Evaluator.kt:75` `path.targets.singleOrNull() ?: return Evaluated(nu` zu `path.targets.first()`: rot: ein Pfad
  ohne Sammlung liefert den Wert sein
- E6 `Evaluator.kt:81` `UndeterminedValue in elements` zu `false`: rot: eine Sammlung mit unbestimmtem Element ist u
- E7 `Evaluator.kt:89` `Arrays.compareUnsigned(left.second, right.second)` zu `left.first.compareTo(right.first)`:
  rot: eine Textsammlung ordnet nach den Bytes der
- E8 `Evaluator.kt:110` `UndeterminedValue in values` zu `false`: rot: ein unbestimmter Wert bleibt in jedem Aufruf
- E9 `Evaluator.kt:112` `it.value != null` zu `it.value == null`: rot: coalesce liefert das erste vorhandene Argume
- E10 `Evaluator.kt:114` `null` zu `Evaluated(null) -> null -> Evaluated(UndeterminedV`: rot: if waehlt den Zweig der
  Bedingung und liefer
- E11 `Evaluator.kt:115` `values.any { it == n` zu `values.all { it == n`: rot: if waehlt den Zweig der Bedingung und
  liefer
- E12 `Evaluator.kt:115` `l(condition)) 1 else 2` zu `l(condition)) 2 else 1`: rot: if waehlt den Zweig der Bedingung
  und liefer
- E13 `Evaluator.kt:123` `hasValue(args.single())` zu `args.single() != null`: rot: isNull und exists unterscheiden
  fehlende Wer
- E14 `Evaluator.kt:130` `.lowercase(Locale.ROOT)` zu `.lowercase()`: A: `lowercase()` in Kotlin bildet ohne
  Gebietsschema ab
- E15 `Evaluator.kt:145` `value.values.isNotEmpty()` zu `true`: rot: isNull und exists unterscheiden fehlende Wer
- E16 `Evaluator.kt:146` `value.values.isNotEmpty()` zu `true`: rot: isNull und exists unterscheiden fehlende Wer
- E17 `Evaluator.kt:147` `value.values.isNotEmpty()` zu `true`: rot: ein Pfad mit Mehrfachschritt liefert auch oh
- E18 `Evaluator.kt:158` `start < end &&` zu `start <= end &&`: rot: trim, lower und upper arbeiten ohne Gebietss
- E19 `Evaluator.kt:160` `end > start &&` zu `end >= start &&`: rot: trim, lower und upper arbeiten ohne Gebietss
- E20 `Evaluator.kt:167` `dePoint in 0x09..0x0D` zu `dePoint in 0x0A..0x0D`: rot: trim, lower und upper arbeiten ohne
  Gebietss
- E21 `Evaluator.kt:167` `dePoint == 0x20` zu `dePoint == 0x21`: rot: trim, lower und upper arbeiten ohne Gebietss
- E22 `Evaluator.kt:167` `dePoint == 0x85` zu `dePoint == 0x86`: rot: trim, lower und upper arbeiten ohne Gebietss
- E23 `Evaluator.kt:167` `dePoint == 0xA0` zu `dePoint == 0xA1`: rot: trim, lower und upper arbeiten ohne Gebietss
- E24 `Evaluator.kt:167` `Point == 0x1680` zu `Point == 0x1681`: rot: trim entfernt jedes White_Space-Zeichen und
- E25 `Evaluator.kt:168` `Point in 0x2000..0x200A` zu `Point in 0x2001..0x200A`: rot: trim entfernt jedes
  White_Space-Zeichen und
- E26 `Evaluator.kt:168` `Point == 0x2028` zu `Point == 0x2029`: rot: trim entfernt jedes White_Space-Zeichen und
- E27 `Evaluator.kt:169` `ePoint == 0x205F` zu `ePoint == 0x2060`: rot: trim entfernt jedes White_Space-Zeichen und
- E28 `Evaluator.kt:169` `Point == 0x3000` zu `Point == 0x3001`: rot: trim, lower und upper arbeiten ohne Gebietss
- E29 `Evaluator.kt:168` `ePoint == 0x202F` zu `ePoint == 0x2030`: rot: trim entfernt jedes White_Space-Zeichen und

**EngineObjectWriter** — Mutation, Stelle, Ergebnis (rot mit erstem rotem Fall; sonst A oder K):

- G1 `EngineObjectWriter.kt:75` `tx.scope != Transact` zu `tx.scope == Transact`: rot: jeder Einstieg weist eine
  Transaktion eines
- G2 `EngineObjectWriter.kt:76` `changes.size == 1` zu `changes.size <= 1`: K: Vorbedingung (slice-434 Nr. 11)
- G3 `EngineObjectWriter.kt:82` `tx.scope != Transact` zu `tx.scope == Transact`: rot: jeder Einstieg weist eine
  Transaktion eines
- G4 `EngineObjectWriter.kt:92` `tx.scope != Transact` zu `tx.scope == Transact`: rot: jeder Einstieg weist eine
  Transaktion eines
- G5 `EngineObjectWriter.kt:97` `tx.scope != Transact` zu `tx.scope == Transact`: rot: eine Aktualisierung gegen eine
  andere Versio
- G6 `EngineObjectWriter.kt:98` `e.validations == WriteVal` zu `e.validations != WriteVal`: rot: eine Aktualisierung
  gegen eine andere Versio
- G7 `EngineObjectWriter.kt:99` `e.actors.size == 1` zu `e.actors.size >= 1`: K: Vorbedingung (slice-434 Nr. 11)
- G8 `EngineObjectWriter.kt:149` `udonymization != Pseudony` zu `udonymization == Pseudony`: rot: eine geschriebene
  Version haelt ihre Herkunf
- G9 `EngineObjectWriter.kt:149` `t.attributeId in bound.c` zu `t.attributeId !in bound.c`: rot: eine geschriebene
  Version haelt ihre Herkunf
- G10 `EngineObjectWriter.kt:150` `t.attributeId !in unchang` zu `t.attributeId in unchang`: rot: der Quellschutz
  behaelt den gespeicherten We
- G11 `EngineObjectWriter.kt:154` `efore != null && before.pr` zu `efore != null || before.pr`: A: nicht übersetzbar;
  Ersatz G11a rot
- G11a `EngineObjectWriter.kt:154` `before.properties == values` zu `true`: rot: ein verlorenes Compare-and-Set beim
  Schreibe
- G12 `EngineObjectWriter.kt:156` `sted?.version != before.v` zu `sted?.version == before.v`: rot: ein unveraendertes
  Objekt schreibt nichts un
- G13 `EngineObjectWriter.kt:185` `shot.version, 1, values` zu `shot.version, 2, values`: rot: eine geschriebene
  Version haelt ihre Herkunf
- G14 `EngineObjectWriter.kt:187` `ore.version + 1` zu `ore.version + 2`: rot: Aenderung erhoeht die Version, null
  entfernt
- G15 `EngineObjectWriter.kt:207` `ality == null || before ==` zu `ality == null && before ==`: A: nicht übersetzbar
  (Null-Prüfung des Typs)
- G16 `EngineObjectWriter.kt:220` `mization.NONE || id !in` zu `mization.NONE && id !in`: A: die Schemaprüfung danach
  liefert für die Form denselben Code
- G17 `EngineObjectWriter.kt:220` `id !in handle.` zu `id in handle.`: rot: der Quellschutz behaelt den gespeicherten
  We
- G18 `EngineObjectWriter.kt:227` `if (same)` zu `if (!same)`: rot: der Quellschutz behaelt den gespeicherten We
- G19 `EngineObjectWriter.kt:245` `tored.version != change.e` zu `tored.version == change.e`: rot: eine Aktualisierung
  gegen eine andere Versio
- G20 `EngineObjectWriter.kt:262` `filterNot { it.calc` zu `filter { it.calc`: rot: der Quellschutz vergleicht nur
  genannte Attr
- G21 `EngineObjectWriter.kt:263` `!writable.c` zu `writable.c`: rot: der Quellschutz vergleicht nur genannte Attr
- G22 `EngineObjectWriter.kt:267` `ested != null && requested` zu `ested != null || requested`: rot: der Quellschutz
  vergleicht nur genannte Attr
- G23 `EngineObjectWriter.kt:273` `onymizedValue || it is Und` zu `onymizedValue && it is Und`: A: die Schemaprüfung
  danach liefert für die Form denselben Code
- G24 `EngineObjectWriter.kt:280` `tx.scope != Transact` zu `tx.scope == Transact`: rot: ein Fehler des Tresors beim
  Zaehlen bricht d
- G25 `EngineObjectWriter.kt:286` `references.sortedBy { it.first }` zu `references`: rot: eine geschriebene Version
  zaehlt jedes Token
- G26 `EngineObjectWriter.kt:292` `failure is ScopeViolation` zu `false`: rot: ein Fehler des Tresors beim Zaehlen
  bricht d
- G27 `EngineObjectWriter.kt:293` `sactionFailed &&` zu `sactionFailed ||`: A: nicht übersetzbar; Ersatz G27a, G27b
  rot
- G27a `EngineObjectWriter.kt:293` `failure is TransactionFailed && failure.kind != Tr` zu `false`: rot: ein Fehler
  des Tresors beim Zaehlen bricht d
- G27b `EngineObjectWriter.kt:293` `failure.kind != Transact` zu `failure.kind == Transact`: rot: ein Fehler des
  Tresors beim Zaehlen bricht d
- G28 `EngineObjectWriter.kt:293` `failure.kind != Transact` zu `failure.kind == Transact`: rot: ein Fehler des
  Tresors beim Zaehlen bricht d
- G29 `EngineObjectWriter.kt:302` `!objects.up` zu `objects.up`: rot: ein verlorenes Compare-and-Set beim Schreibe
- G30 `EngineObjectWriter.kt:306` `failure.code != StoreVio` zu `failure.code == StoreVio`: rot: eine Verletzung der
  Eindeutigkeit nennt das
- G31 `EngineObjectWriter.kt:163` `!rightsChec` zu `rightsChec`: K: Änderung ohne Rechteprüfung (slice-434 Nr. 9)
- G32 `EngineObjectWriter.kt:110` `forUpdate = true` zu `forUpdate = false`: K: Sperre beim Aktualisieren (slice-434
  Nr. 7)


**Nachschau nach dem Review** (Mutationen N1 bis N13 zu `ObjectComponent` und zu den Zeilen A9, A10 und A6):

- N1 `RecalculationRightCheck.kt:134` `merge(causes, old?.causes)` zu `causes`: rot: ein erneuter Vorteil ergaenzt die
  Urheber (A9 des Reviews)
- N2 `RecalculationRightCheck.kt:135` `putBlock mit old?.version` zu `putBlock mit null`: rot: ein verlorenes
  Schreiben eines Vermerks
- N3 `EngineObjectWriter.kt:294` `throw bei Ausfall des Tresors` zu `Unit`: rot: ein gescheitertes Zaehlen im Tresor
- N4 `ObjectDeletionCleanup.kt:48` `throw bei Ausfall der Freigabe` zu `Unit`: rot: eine gescheiterte Freigabe
- N5 `ObjectComponent.kt:460` `if (modelAttributeChecks)` zu `if (false)`: rot: create fragt je gesetztem Attribut
- N6 `ObjectComponent.kt:465` `!modelAttributeChecks` zu `false`: rot: get ohne Attributpruefung
- N7 `ObjectComponent.kt:470` `Outcome.HIDE` zu `Outcome.ALLOW`: rot: get laesst ein Attribut mit HIDE weg
- N8 `ObjectComponent.kt:472` `properties - hidden` zu `properties`: rot: get laesst ein Attribut mit HIDE weg
- N9 `ObjectComponent.kt:528` `!objects.delete` zu `objects.delete`: rot: Löschen prüft das Objekt und alle entfernten
  Relationen
- N10 `ObjectComponent.kt:532` `code != OBJECT_REFERENCED` zu `code == OBJECT_REFERENCED`: rot: eine Verletzung
  OBJECT_REFERENCED beim Loeschen
- N11 `ObjectComponent.kt:665` `catch RejectedModelLoad` zu `catch IllegalMonitorStateException`: A: nicht
  übersetzbar; Ersatz N11a rot
- N11a `ObjectComponent.kt:667` `POLICY_UNAVAILABLE` zu `EVALUATION_ERROR`: rot: ein abgewiesenes Laden des Modells
- N12 `ObjectComponent.kt:158` `moduleCreations` zu `leere Liste`: rot: ein gebundener Eingang eines Moduls
- N13 `ObjectComponent.kt:192` `ResourceKind.NEW` zu `ResourceKind.ALL_OF_TYPE`: rot: create fragt je gesetztem
  Attribut
- G23c `EngineObjectWriter.kt:273` `|| it is UndeterminedValue` zu `entfernt`: A: die Schemaprüfung danach liefert für
  den Wert denselben Code
- G23d `EngineObjectWriter.kt:273` `it is PseudonymizedValue ||` zu `entfernt`: A: die Schemaprüfung danach liefert
  für die Form denselben Code
- A10a bis A10c `ObjectWriteBack.kt:56`, `:70`, `:75` Geltungsraum `Tenant(job.tenantId)` zu `Installation`: rot: das
  Audit des Rueckschreibens geht in den Geltungsraum des Mandanten des Auftrags (`InMemoryAudit` hält die
  Geltungsräume fest; `SPEC-441` Nr. 2 g)).
- N-3 `ObjectComponent.kt:668` `failure.code` zu `POLICY_UNAVAILABLE` (M1): rot: ein abgewiesenes Laden des Modells;
  der Fall prüft `reasonCode`, `ruleApproval`, `actor` und Korrelationskennung (`SPEC-041` i)).
- N-4 `ObjectComponent.kt:316` verglichene Pseudonyme zu `emptySet()` (M2), `:318` Schlüssel des Objekts zu einer
  fremden Kennung (M3), `:317` Zweig der leeren Menge entfernt (M4): je rot: eine Aktualisierung mit Relationen gibt
  die verglichenen Pseudonyme an den Guard (`SPEC-356` Nr. 7).
- Z745 `ObjectComponent.kt:745` `INTEGER` zu `DECIMAL` bei einem berechneten Attribut: nicht übersetzbar; K, slice-434
  Nr. 15.
- A9 aus dem Review: Die Mutation `merge(causes, old?.causes)` zu `causes` bleibt grün, wenn die Urheber des Vermerks
  in `comparisonCauses` stehen; der Fall `ein erneuter Vorteil ergaenzt` setzt einen Vermerk mit allen Eingaben neu
  geschrieben, dessen Urheber dort fehlen, und macht N1 rot.

### Zeilen und Zweige ohne Fall

Messung nach dem Lauf von `make test` auf dem Stand dieses Slice: `blf-engine` 2787 von 3201 Zeilen (87,07 %), Zweige
1860 von 2584; vorher 2694 und 1708. Je Klasse des Gegenstands die Zeilen (Z) und Zweige (B, in Klammern erreicht von
möglich) ohne Fall:

```text
MutationReadView.kt lines 55/55 branches 73/88: B23(1/4) B27(5/12) B51(3/6) B77(1/2) B91(2/4) B96(3/6)
RecalculationRightCheck.kt lines 71/71 branches 79/84: B50(1/6) B89(1/4) B105(1/8) B135(1/4) B140(1/2)
ObjectWriteBack.kt lines 36/36 branches 14/14:
ObjectComponent.kt lines 449/455 branches 246/286: Z118 Z119 B139(1/2) B141(1/2) B159(3/6) B171(1/2) B198(1/2)
  B199(1/2) B203(3/4) B207(1/4) B283(1/2) B287(1/2) Z300 Z301 B305(1/2) B315(1/2) B324(2/4) B332(1/2) Z374 B378(1/4)
  B397(1/4) B492(1/2) B493(1/2) B532(1/2) B551(2/6) B590(2/4) B591(1/2) B596(1/2) B602(1/2) B603(1/2) B651(2/4)
  B678(2/4) B720(1/2) B737(1/2) B739(1/2) B744(1/4) Z745
Evaluator.kt lines 128/132 branches 175/186: B69(1/2) Z70 B72(1/2) B78(2/4) Z79 B85(1/4) Z94 B123(1/4) B134(1/4)
  B137(1/2) B139(1/2) Z140 B147(1/2) B215(1/2)
ObjectDeletionCleanup.kt lines 33/35 branches 34/40: B26(3/6) Z29 B58(3/6) Z59
EngineObjectWriter.kt lines 261/263 branches 170/200: B70(2/4) B76(2/4) B83(2/4) B84(2/4) B86(1/2) B93(1/2) B98(2/4)
  B99(2/4) B102(1/2) B112(1/2) B156(1/6) B163(2/8) Z164 B192(3/6) B222(2/4) B273(1/6) B306(1/2) B309(2/4) B332(2/4)
  Z417
```

Grund je Zeile (A nicht erreichbar oder ohne Verhalten, K keine Festlegung mit Träger slice-434, F Fall fehlt):

- `ObjectComponent` Z118, Z119, Z300, Z301, Z374: A, Standardwerte von Parametern (vom Compiler erzeugter Zweig des
  Aufrufs ohne das Argument).
- `ObjectComponent` Z745: K, slice-434 Nr. 15 — `INTEGER`-Ergebnis für ein berechnetes `DECIMAL`-Attribut.
- `Evaluator` Z70: K, slice-434 Nr. 10 — fehlender vorbereiteter Relationspfad.
- `Evaluator` Z79 und Z94: K, slice-434 Nr. 16 — unbekanntes Attribut des Zieltyps und Sammlung mit anderem Elementtyp.
- `Evaluator` Z140: A, Invarianten-Zweig `error(...)` für eine Operation ohne Typprüfung.
- `ObjectDeletionCleanup` Z29 und Z59: K, slice-434 Nr. 2 — ungültige Form im Tresorverweis.
- `EngineObjectWriter` Z164: K, slice-434 Nr. 9 — Änderung ohne Rechteprüfung.
- `EngineObjectWriter` Z417: A, Standardwert eines Parameters.
- Zweige (B) der Klassen: Zweige von Null-Prüfungen des Typsystems, Standardwerten und Vorbedingungen sind A; die
  Zweige zu den Stellen oben tragen deren Grund. `MutationReadView` B91 (`limit > 0`) ist A (Vorbedingung),
  `RecalculationRightCheck` B50 ist K, slice-434 Nr. 8.
- Die Zeilen der Modul-Bindung (`moduleCreations`) tragen jetzt den Fall `ein gebundener Eingang eines Moduls`, die der
  Abweisung beim Laden des Modells (`RejectedModelLoad`) den Fall `ein abgewiesenes Laden des Modells`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-333](../done/slice-333-identitaeten-und-zugriffssicht-belegen.md)
liegt in `done/`; kein anderer Slice dieser Welle hält
`in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-302, slice-303, slice-304, slice-305,
slice-321), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen. Ausgang: entfallen — `blf-engine` erreicht 87,07 %
  (2787 von 3201 Zeilen); die Untergrenze steigt auf 85.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. Ausgang: eingetreten — sechzehn Stellen haben keinen Fall, Träger ist
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md).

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

- **Was hat funktioniert:** Fälle aus dem Wortlaut der Spezifikation statt aus dem Ist, Matrix der Stände und
  Mutationstabelle vor dem Review: 80 neue Fälle (128 auf 208 in den Testquellen von `blf-engine`), kein Wegfall
  (`make umzugsbilanz`: 2193 gegen 2273 Fälle, bilanzpflichtig 0). `blf-engine` 87,07 % der Zeilen (2787 von 3201) und
  1860 von 2584 Zweigen, vorher 84,16 % (2694) und 1708; die Untergrenze steigt von 80 auf 85, in `SPEC-539` und
  `tools/repo/coverage/untergrenzen.txt` gleich, ohne Hinweis von `make coverage-check`; `open-iam-access` 94,2 %
  (Untergrenze 90) und `open-iam-identity` 98,4 % (95) bleiben. Sechzehn Stellen ohne Festlegung hat kein Fall
  festgeschrieben: Träger
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md).
- **Was ging anders als geplant:** (1) Der Plan sagte „Rechteprüfung ohne Mandant“ als Mutationsprobe zu, die Tabelle
  führte sie nicht: Die Verifikation fand sieben Mandanten-Aufrufe und fünf `checkManaged`-Stellen ohne roten Fall in
  `:blf-engine:test` (V-2). (2) Review mit zwei Runden und Nachschau (F-1 bis F-6, N-1 bis N-4, alle MEDIUM
  nachgearbeitet), danach fand die Verifikation dieselben Klassen in Varianten (V-1, V-2); nach der Vorgabe „höchstens
  eine Nachschau, der Rest in Folge-Slices“ gibt die Closure sie ab. (3) DoD Zeile 2 und 3 sagten zu, was die Klassen
  nicht tragen (V-5): Die Closure fasst sie enger (unten, Planänderung), der Rest geht an slice-439.
- **Planänderungen der Closure** (Wortlaut vor der Änderung, Grund, Träger): (a) Zeile 2 lautete
  „`ObjectDeletionCleanup`
  hat Fälle zu [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary und
  Negative (Relationen des gelöschten Objekts)“; sie nennt jetzt Boundary
  (Löschumfang). Grund: Die Klasse räumt Tresorverweise und Daten der Neuberechnung und prüft keine Referenzen; die
  Negative (Löschen) hat in dieser Klasse keinen Gegenstand. Träger: slice-439 Nr. 1. (b) Zeile 3 lautete
  „`RecalculationRightCheck` hat Fälle zu SPEC-126 und
  [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)“; sie nennt jetzt `SPEC-386`, `SPEC-388`,
  `SPEC-402`, die ihre 19 Fälle tragen. Grund: kein Fall der Klasse prüft `SPEC-126` oder
  [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation). Träger: slice-439
  Nr. 2 und slice-438 (Mandantenkennung). (c) Die Zeile zu `make gates` verlangte die E2E-Targets ohne Bedingung; sie
  folgt jetzt `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7. Grund: Die Spezifikation steht über dem Plan; der Diff ändert
  keinen Auslöser (unten). Alle drei Fassungen sind schwächer als die geprüfte; Review und Verifikation haben gegen
  die ältere geprüft, die Verifikation nannte (a) und (b) als V-5.
- **Zahlen:** `git diff --stat d5071dac2 6ef552c44` (ohne `stempel/`): 17 Dateien, 3412 Einfügungen, 40 Löschungen;
  außerhalb von Plänen und Reviews allein zehn Testdateien unter `blf/core/blf-engine/src/test/` (2217 Einfügungen,
  3 Löschungen; `InMemory.kt` vier Zeilen), `spec/specification.md` (`SPEC-539`, eine Historienzeile),
  `tools/repo/coverage/untergrenzen.txt` und die Matrix. Kein Produktionscode, keine Testnaht. Dazu kommen nach dem
  Merge von `main` (`dc6854531`) die Zusammenführung der Historie, die zwölf neu geschriebenen Stempel und die neu
  erzeugte Matrix. **Fälle mit Tag:** vorher 0 von 128; nachher 82 verschiedene Fälle in `blf-engine` mit 21
  verschiedenen Kennungen (`make spec-abdeckung`: 452 Fälle mit Kennung im Bestand, 0 Befunde). Je Festlegung die
  größten: `SPEC-440` 26, `SPEC-388` 17, `SPEC-441` 16, `SPEC-460` 14, `SPEC-386` 13, `SPEC-042` 8, `SPEC-125` 6,
  `SPEC-240` 6; `[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)` 4,
  `[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)` 4, `SPEC-126` 1
  (Zeilen der Fallliste, ein Fall mit zwei Tags zählt zweimal).
- **Mutationen:** Die Tabelle in §3 führt 221 Einträge (gezählt in der Verifikation); die Verifikation fuhr 22 eigene
  Mutationen in einem Wegwerfbaum, 12 davon blieben in `:blf-engine:test` grün (siehe V-2) — Träger slice-438.
- **Ausnahmen (Zeilen und Zweige ohne Fall, Grund je Stelle in §3):** 16 Stellen mit Grund K (keine Festlegung, Träger
  slice-434 Nr. 1 bis 16), darunter `ObjectComponent` Z745, `Evaluator` Z70, Z79, Z94, `ObjectDeletionCleanup` Z29 und
  Z59, `EngineObjectWriter` Z164, `RecalculationRightCheck` B50; mit Grund A (nicht erreichbar oder ohne Verhalten)
  die Standardwerte von Parametern (`ObjectComponent` Z118, Z119, Z300, Z301, Z374, `EngineObjectWriter` Z417), der
  Invarianten-Zweig `error(...)` (`Evaluator` Z140), Zweige von Null-Prüfungen des Typsystems und die Vorbedingung
  `MutationReadView` B91. Zeilen, die zwar ausgeführt werden, aber deren Ergebnis kein Fall prüfte, stehen in keiner
  dieser Listen: das war die Lücke von V-2.
- **E2E:** Kein Lauf. Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: nichts unter `referenzanwendung/`,
  kein Skript eines E2E-Targets, nicht den Rahmen nach `SPEC-513` Anm. 6 Satz 3 (`build-logic/`,
  `settings.gradle.kts`, `build.gradle.kts` …) — gegen den Merge-Diff gelesen: Die Dateien des Slice liegen unter
  `blf/core/blf-engine/src/test/`, `docs/`, `spec/`, `stempel/` und `tools/repo/coverage/untergrenzen.txt`.
- **Läufe der Closure** (nach dem Merge von `main`): `make test` Exit 0 (Stempel: 38 von 48 Einheiten übernommen),
  `make spec-abdeckung` Exit 0, 0 Befunde, `make stempel-check` Exit 0; `make gates` fährt die Closure nach dem
  Lifecycle-Übergang, sein Nachweis ist der Stempel `gates-passed`, nicht diese Notiz.
- **Befunde der Verifikation und ihr Ausgang:** V-1 →
  [slice-437](../in-progress/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md);
  V-2 →
  [slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md); V-3, V-4 behoben im Slice
  (Name und Schleife, Stellennummer der Tags); V-5 und V-6 →
  [slice-439](../open/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md) (DoD
  enger gefasst, N-4 an den Architect); V-7 behoben (slice-434 nennt Nr. 7 und Nr. 13 mit vollem Wortlaut); V-8 durch
  diese Notiz; V-9 behoben (Zitat `SPEC-388` Nr. 1 d)). Review F-11 (Klassen-Tag an `RecalculationRightCheckTest`, drei
  Fälle ohne `@spec`) bleibt offen und steht in slice-439 (Satztabelle `SPEC-126`).
- **Steering-Loop-Eintrag:** Regeln für die Test-Slices von `wave-011-testabdeckung` geschärft: Die Liste tragender
  Stellen entsteht aus dem Code des Gegenstands, nicht aus den Fällen und nicht aus der Liste „Zeilen ohne Fall“ (eine
  laufende Zeile steht dort nicht); Ordnung, Schrittfolge und „nichts geschrieben“ stehen im Fall nur, wo die
  Spezifikation sie nennt; die Stellennummer jedes Tags ist gegen den Wortlaut gelesen, weil das Werkzeug nur Form und
  Existenz der Kennung prüft; ersetzt ein Lauf eine KDoc, liest er die Datei auf die alte; die Mutationsläufe sind ein
  Plan-Posten. — liegt in `docs/plan/planning/wave-011-testabdeckung.md` §5 · seit slice-334 — Durchsetzung: Review und
  Verifikation; Auflösungs-Trigger: Closure der Welle. Auslöser: `BEO-ALL/tragende-stelle-ohne-fall` (132×, dazu
  slice-334), `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (9×),
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`
  (4×). Wirkung für den nächsten Nachtag-Slice: Er liest die Stellennummer jedes Tags gegen die Spezifikation und
  setzt einen Klassen-Tag nur, wenn jeder Fall den Gegenstand prüft; die Nachtag-Slices schreiben keine Fälle und
  haben diese Pflicht allein am Kommentar.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-334.md` ergänzt in
  `BEO-ALL/tragende-stelle-ohne-fall` (Zähler folgt aus den Dateien), `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`,
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (4×, die Wellen-Closure liest sie),
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (2×, offen; die Tag-Nummer innerhalb der Stelle prüft allein das
  Review, V-4), `BEO-ALL/kommentar-beschreibt-nicht-den-code` (teilweise ersetzte KDoc, F-1 und N-1),
  `BEO-ALL/dod-verlangt-mehr-als-die-spezifikation` (3×, offen; Ausgang bei der Wellen-Closure: die E2E-Zeile der
  DoD) und neu `BEO-ALL/dod-zeile-bindet-fall-an-klasse-die-ihn-nicht-traegt` (1×, Beleg V-5).
- **Folge-Slices:**
  [slice-437](../in-progress/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md),
  [slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md),
  [slice-439](../open/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md) (alle
  `wave-011-testabdeckung`) und der Träger
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
  (`wave-004-kern`, mit Nr. 7 und Nr. 13 im vollen Wortlaut).
- **Risiken aus §6:** beide mit Ausgang (siehe §6): 80 % „entfallen“ (87,07 %), Fall gegen die Spezifikation
  „eingetreten“ (sechzehn Stellen, Träger slice-434).
- **Drei Paarungen:** von der Wellen-Closure von `wave-011-testabdeckung` zu prüfen (Anker: `wave-011-testabdeckung` §5;
  Folge-Slices: 434, 437 bis 439; Register: sieben Beobachtungen).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
