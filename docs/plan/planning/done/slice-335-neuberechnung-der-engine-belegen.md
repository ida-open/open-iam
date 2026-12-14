# Slice slice-335: Neuberechnung der Engine belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) ·
`SPEC-004` · `SPEC-026` · `SPEC-386` · `SPEC-402` · `SPEC-441` · `SPEC-486` · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Codex (Zweig `slice-335`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Planung, Nachholen und Erstberechnung der Neuberechnung in `blf-engine` sind mit Unit-Tests zu
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) und `SPEC-386` Nr. 4 e) belegt, darunter
das Nachholen nach Wiederanlauf ([LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)).

**Ist und Ziel:** `make coverage-check` am Ausgangsstand `76f20ea9a` misst für `blf-engine` 87,1 % der
Zeilen (2790 von 3201, Untergrenze 85). Der Slice sichert die Zusagen der drei Liefer-Punkte und setzt die Untergrenze
nach der Messung am Closure-Stand nach
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
Nr. 7. Gemessen wird allein `make test` nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Übernahme und Leerlauf (`SPEC-004` j), `SPEC-510` und `SPEC-512`) gehören zur Ausführung in
  [slice-346](../in-progress/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md).
- `SPEC-489` führt den Driving Port zum Auflisten, Wiederaufnehmen und Verwerfen. Dessen Verhalten tragen die
  Vertragsfälle des Testkits. Die hier geprüfte Planung legt Aufträge aus Änderungen an.
- Die Zyklenprüfung bei Veröffentlichung nach
  [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) bleibt beim
  Regelpaket. Die geplanten Fälle arbeiten mit bereits aktiven Ständen.
- Keine Messung der Dauer oder des Durchsatzes — sie trägt `make skalierungsmessung` nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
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

- [x] Planung: `RecalculationScheduler` hält Auftragsursachen und Stände auseinander, plant je betroffenen Regelstand
      und erfasst bei Brokerbetrieb die gelesenen geänderten Eingaben
      ([LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 bis Nr. 3, `SPEC-386` Nr. 8 e)).
- [x] Nachholen: `RecalculationCatchup` bindet bei Wiederanlauf jede fällige Änderung einmal. Der Nachweis erfasst
      fehlende, abgelaufene und noch wirksame Outbox-Zeilen, Gruppengrenze und Mandantengrenze
      ([LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), `SPEC-486` Nr. 1).
- [x] Erstbestimmung: `InitialCalculationProof` erkennt die erstmalige Bestimmung mit den Urhebern der Anlage.
      Einträge mit fremden oder fehlenden Urhebern, ein bestimmter Vorwert oder ein Vermerk tragen den Nachweis nicht
      (`SPEC-386` Nr. 4 e), Nr. 8 b) und e), Nr. 9 a)).
- [x] Untergrenze: Die aktuelle Messung bestätigt die Untergrenze für `blf-engine` in der Gate-Konfiguration und in
      `SPEC-539` nach der Sperrklinke. `make coverage-check` meldet für das Modul keinen Hinweis auf eine höhere
      Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Einzelproben zu den tragenden Bedingungen laufen in einem eigenen Arbeitsbaum des
      committeten Stands (`AGENTS.md` §6). §3 belegt Stelle, Mutation und roten Fall. Bei äquivalenten
      Einzelmutanten belegt §3 die verbleibenden Bedingungen und die Vertragsinvarianten. Eine fehlende Zusage
      bekommt einen Träger in §7 (Lehre aus slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt`,
      die beiden Sensor-Dokumente aus §3, `docs/developer/spec-abdeckung.md` und `stempel/`.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün. Der Testdiff fällt unter `SPEC-542` Anm. 10 Nr. 6 a). E2E-Läufe an der Closure folgen
      den Auslösern in Nr. 7 und [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Sensor- und Entwickler-Dokumentation führen die neuen Testbelege.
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
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Testfälle zu Planung, Nachholen und Erstbestimmung bei `make test` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Die vereinigten Messdateien aus `make test` belegen am Ausgangsstand `76f20ea9a` für die drei Klassen samt
  ihren inneren Klassen 140 von 158, 65 von 77 beziehungsweise 41 von 43 Zeilen. Der einzelne Test-Task von
  `blf-engine` belegt im selben Stand 106 von 158 Zeilen des Schedulers. Die anderen beiden Klassen erreichen
  die Unit-Tests anderer Module.
- Mit den neuen Fällen misst `make coverage-check` 87,5 % für `blf-engine` (2801 von 3201 Zeilen, 1903 von 2584
  Zweigen). Die Sperrklinke bestätigt die Untergrenze von 85 %. Der Nachholworker gewinnt elf abgedeckte Zeilen.
  Die drei Klassen gewinnen zusammen 33 abgedeckte Zweige.
- `make durchstich-abdeckung` misst am Ausgangsstand für `blf-engine` 87,5 % mit Testumgebung und 94,5 % vereinigt.
  Als Untergrenze zählt die Messung der Unit-Tests.
- Der Nachholworker wählt fällige Zeilen aus den Seiten von `unattachedCauses` (`SPEC-441` Nr. 6 e)). Fälligkeit
  folgt aus der Frist nach `SPEC-402` Nr. 3 c). Der Nachweis prüft die Menge und die einmalige Bindung über die
  Seiten anhand der Ordnung des Speicher-Ports.
- Die Testklassen nutzen `RecalculationFixture` mit dessen bestehenden Speicher- und Katalog-Doubles.
  Lokale Rückgaben stellen die offenen Einträge, Outbox-Zeilen und Vermerke für den jeweiligen Testfall bereit.
  Zeit, Auftrags- und Ereigniseingaben verwenden vorhandene Konstruktor-Parameter. Testnähte im Hauptcode entfallen.
- Jede Festlegung dient als Orakel. Eine Abweichung im Hauptcode oder eine fehlende Festlegung bekommt in §7 einen
  Beleg mit Träger. Die Entscheidung über die erste Bestimmung folgt `SPEC-386` Nr. 4 e) am Ort des Nachweises.
- Im Ausgangsstand erfasst die bestehende Konfigurationsprobe in `RecalculationTest` eine ungültige Gruppengröße
  und unzulässige Wartezeiten des Workers. Die Zuordnung beider Grenzen zur Ausführung steht in §1.

### Beobachtete Mutationsproben

Die Gegenproben liefen einzeln in Arbeitsbäumen der angegebenen Teststände.
37 Mutationen färbten den genannten Test rot.
Die drei einzeln entfernten Vergleiche der Erstversion, Ursachenversion und Ursachenkennung ließen die Tests grün.
Eine gültige Anlagezeile bindet Version 1 und die Objektkennung an die Änderung. `sameChange` verbindet sie mit dem
Auftrag. Gemeinsam erzwingen die übrigen Prüfungen jeweils dieselbe Abweisung
(`SPEC-386` Nr. 8 e), `SPEC-440` Nr. 2 a)). Der gemeinsame Mutant mit einer zweiten konsistenten Änderung färbte
den Herkunftsfall rot.

| Stelle und Mutation | Geprüfter Fall | Beobachtung |
|---|---|---|
| `RecalculationScheduler.schedule`: Vergleich des Mandanten entfernt | „Planung weist eine fremde Ursache zurück“ | Rot, `13b57ff7a` |
| `RecalculationScheduler.scheduleRoot`: Ursachenversion um eins erhöht | „Auftragsschlüssel unterscheiden Ursache, Version und Regelstand“ | Rot, `13b57ff7a` |
| `RecalculationScheduler.schedule`: Brokerplanung legt sofort Aufträge an | „Brokerplanung hält nur geänderte gelesene Eingaben offen“ | Rot, `ecb43633f` |
| `RecalculationScheduler.objectInputs`: Schnitt mit geänderten Attributen entfällt | „Brokerplanung hält nur geänderte gelesene Eingaben offen“ | Rot, `ecb43633f` |
| `RecalculationScheduler.objectInputs`: Eintrag der Anlage entfällt | „Anlage hält die gelesenen Eingaben und den Eintrag der Anlage offen“ | Rot, `ecb43633f` |
| `RecalculationScheduler.affected`: geänderte Attribute filtern die betroffenen Stände nicht mehr | „Auftragsschlüssel unterscheiden Ursache, Version und Regelstand“ | Rot, `13b57ff7a` |
| `RecalculationScheduler.affected`: Vergleich des Endtyps entfällt | „Gleichnamiges Attribut eines anderen Typs plant keinen Auftrag“ | Rot, `13b57ff7a` |
| `RecalculationScheduler.affected`: bei nachgeholter Anlage entfallen die Pfade | „Nachgeholte Anlage plant den Auftrag für die erreichte Wurzel“ | Rot, `1d522f46f` |
| `RecalculationScheduler.objectInputs`: Prüfung auf schreibende Regeln entfällt aus der Alternative | „Berechnetes Attribut aus Literal wird bei der Anlage eingeplant“ | Rot, `302004baa` |
| `RecalculationScheduler.scheduleObjects`: eigene Wurzel der Anlage entfällt | „Berechnetes Attribut aus Literal wird bei der Anlage eingeplant“ | Rot, `302004baa` |
| `RecalculationCatchup.expired`: fehlende Outbox-Zeile bleibt wirksam | „Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen“ | Rot, `ecb43633f` |
| `RecalculationCatchup.expired`: Ablauf erst nach dem Fristende | „Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen“ | Rot, `ecb43633f` |
| `RecalculationCatchup.expired`: ungesendete Zeile gilt als abgelaufen | „Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen“ | Rot, `ecb43633f` |
| `RecalculationCatchup.runTenant`: Gruppe wird um eins größer | „Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen“ | Rot, `ecb43633f` |
| `RecalculationCatchup.runTenant`: volle Gruppe meldet bereits einen Rest | „Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen“ | Rot, `ecb43633f` |
| `RecalculationCatchup.select`: wiederholte Änderungskennung zählt erneut | „Mehrere Eingaben derselben Änderung zählen auch über eine Seitengrenze als eine Einheit“ | Rot, `ecb43633f` |
| `RecalculationCatchup.allTenants`: ersten Speicherausfall sofort weitergeben | „Ausfall eines Mandanten lässt den nächsten Mandanten nachholen“ | Rot, `ecb43633f` |
| `RecalculationCatchup.allTenants`: Rest des vorigen Mandanten geht verloren | „Ein fälliger Rest im ersten Mandanten bleibt im Gesamtaufruf sichtbar“ | Rot, `13b57ff7a` |
| `RecalculationCatchup.select`: volle Seite führt zum Abbruch | „Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen“ | Rot, `302004baa` |
| `RecalculationCatchup.runDue`: Prüfung der Initialisierung entfällt | „Nachholen setzt Initialisierung und passenden Geltungsraum voraus“ | Rot, `13b57ff7a` |
| `RecalculationCatchup.runTenant`: Prüfung auf aktiven Mandanten entfällt | „Nachholen ruht für gesperrte Mandanten und weist unbekannte Mandanten ab“ | Rot, `13b57ff7a` |
| `RecalculationCatchup.runTenant`: fehlender Mandant gilt als ruhend | „Nachholen ruht für gesperrte Mandanten und weist unbekannte Mandanten ab“ | Rot, `13b57ff7a` |
| `RecalculationCatchup.runTenant`: gelöschter Mandant gilt als ruhend | „Nachholen ruht für gesperrte Mandanten und weist unbekannte Mandanten ab“ | Rot, `13b57ff7a` |
| `RecalculationCatchup.execute`: letzten zulässigen Versuch auslassen | „Fällige Änderung wird im letzten zulässigen Transaktionsversuch nachgeholt“ | Rot, `ecb43633f` |
| `ObjectComponent.TRANSACTION_MAX_ATTEMPTS`: Default vier statt fünf | „Fällige Änderung wird im letzten zulässigen Transaktionsversuch nachgeholt“ | Rot, `13b57ff7a` |
| `ObjectComponent.TRANSACTION_MAX_ATTEMPTS`: Default sechs statt fünf | „Erschöpfte Transaktionsversuche lassen die Änderung offen“ | Rot, `13b57ff7a` |
| `InitialCalculationProof.reject`: `EVALUATION_ERROR` anstelle von `POLICY_UNAVAILABLE` | „Eingabezeilen allein belegen keine Anlage“ | Rot, `13b57ff7a` |
| `InitialCalculationProof.checkFirstWrite`: fehlender Vorwert wird abgewiesen | „Die Anlage belegt die erste Bestimmung eines fehlenden oder unbestimmten Werts“ | Rot, `13b57ff7a` |
| `InitialCalculationProof.checkFirstWrite`: unbestimmter Vorwert wird abgewiesen | „Die Anlage belegt die erste Bestimmung eines fehlenden oder unbestimmten Werts“ | Rot, `13b57ff7a` |
| `InitialCalculationProof.checkFirstWrite`: fehlendes Ergebnis wird akzeptiert | „Ein fehlendes oder unbestimmtes Ergebnis ist keine erste Bestimmung“ | Rot, `13b57ff7a` |
| `InitialCalculationProof.checkFirstWrite`: unbestimmtes Ergebnis wird akzeptiert | „Ein fehlendes oder unbestimmtes Ergebnis ist keine erste Bestimmung“ | Rot, `13b57ff7a` |
| `InitialCalculationProof.checkFirstWrite`: Vergleich mit Objektversion eins entfällt | „Spätere Version und bereits bestimmter Wert sind keine Erstbestimmung“ | Grün, äquivalent bei gültigem Nachweis, `302004baa` |
| `InitialCalculationProof.checkFirstWrite`: Vergleich der Version des Auftrags entfällt | „Spätere Version und bereits bestimmter Wert sind keine Erstbestimmung“ | Grün, äquivalent bei gültigem Nachweis, `302004baa` |
| `InitialCalculationProof.checkFirstWrite`: Vergleich der Ursachenkennung des Auftrags entfällt | „Spätere Version und bereits bestimmter Wert sind keine Erstbestimmung“ | Grün, äquivalent bei gültigem Nachweis, `302004baa` |
| `InitialCalculationProof.sameChange`: die Gleichheit der Urheber allein genügt | „Alle gelesenen Eingaben und das Ereignis müssen die Urheber der Anlage belegen“ | Rot, `302004baa` |
| `InitialCalculationProof.sameChange`: Vergleich der Urheber entfällt | „Alle gelesenen Eingaben und das Ereignis müssen die Urheber der Anlage belegen“ | Rot, `302004baa` |
| `InitialCalculationProof.checkOrigins`: Prüfung der gebundenen Auftragskennung entfällt | „Alle gelesenen Eingaben und das Ereignis müssen die Urheber der Anlage belegen“ | Rot, `302004baa` |
| `InitialCalculationProof.checkOrigins`: Prüfung der Urheber an der Outbox-Zeile entfällt | „Alle gelesenen Eingaben und das Ereignis müssen die Urheber der Anlage belegen“ | Rot, `302004baa` |
| `InitialCalculationProof.check`: Vermerke gelesener Eingaben werden übergangen | „Ein Vermerk an Eingabe oder Ergebnis schließt den Nachweis der Anlage aus“ | Rot, `302004baa` |
| `InitialCalculationProof.check`: Vermerke berechneter Attribute werden übergangen | „Ein Vermerk an Eingabe oder Ergebnis schließt den Nachweis der Anlage aus“ | Rot, `302004baa` |

- Das Review zu `ecb43633f` schärft die Testorakel. Die Konfiguration für das Nachholen übernimmt den Grenzwert
  fünf aus `SPEC-445`. Die Gegenfälle der Erstbestimmung prüfen `POLICY_UNAVAILABLE`, den Fehlercode für die
  Wiederholung nach `SPEC-386` Nr. 9 a) (3).
- Die Nachholprobe über mehrere Mandanten setzt unterschiedliche Objekt- und Ereigniskennungen. Die Planung prüft
  zwei aktive Regelstände bei der Anlage. Ändert sich eine Eingabe des ersten Stands, bleibt der zweite
  ohne Auftrag. Die Tags der betroffenen Tests nennen ihre technischen Festlegungen.
- Die Prüfung der Erstversion ist unter dem Vertrag für offene Anlagezeilen redundant, wenn die übrigen
  Versionsvergleiche gelten. Die Anlage trägt Version 1 (`SPEC-440` Nr. 2 a)), `sameChange` bindet diese Version an
  den Auftrag und die Erstbestimmung vergleicht die Auftragsversion mit der geladenen Objektversion.
- Die Nacharbeit ergänzt Fälle für den anderen Endtyp, das Nachholen der Anlage am Pfadende, unbestimmte oder fehlende
  Ergebnisse der Erstbestimmung und den fälligen Rest über mehrere Mandanten.
  Eine literale Regel ohne Lesepfad belegt den Auftrag bei lokaler Anlage und den Anlagemarker im Brokerbetrieb.
- Für jede Änderungskennung bestimmt `SPEC-386` Nr. 8 e) eine Ursache und höchstens eine Ereigniskennung.
  Die Gegenprobe ersetzt die Bindung an die konkrete Änderung durch den Vergleich der Urheber allein.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
liegt in `done/`; kein anderer Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der
dieselbe Komponente ändert (slice-289, slice-290, slice-304), liegt in `in-progress/`. slice-342 ist keine Bedingung.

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

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze folgt der Sperrklinke, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die fachliche Abdeckung bleibt an einer Stelle offen, wenn ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.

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

- **Was hat funktioniert:** 22 neue Unit-Fälle belegen Planung, Nachholen und Erstbestimmung der Neuberechnung.
  Planung und Nachholen prüfen die Auftragsbindung an Ursache, Version und Regelstand. Die Erstbestimmung prüft die
  Herkunft der Anlage und weist unzureichende Belege mit `POLICY_UNAVAILABLE` ab. Der Lauf von
  `make umzugsbilanz` auf dem Arbeitszweig meldet 2357 Fälle in der Basis und 2379 im Arbeitsbaum.
  Davon waren 0 Fälle bilanzpflichtig.
- **Was ging anders als geplant:** Drei entfernte Einzelvergleiche der Erstbestimmung erwiesen sich unter dem
  Vertrag für Anlagezeilen als äquivalent (V-1). Die gemessene Zeilenabdeckung stieg, die Sperrklinke bestätigt
  die bisherige Untergrenze von 85 %.
- **Messung:** `make coverage-check` misst für `blf-engine` 87,5 % der Zeilen (2801 von 3201) und 73,6 % der Zweige
  (1903 von 2584). Die Ausgangsmessung auf `76f20ea9a` ergab 87,1 % der Zeilen (2790 von 3201). Die Sperrklinke
  bestätigt 85 % als Untergrenze in `SPEC-539` und `tools/repo/coverage/untergrenzen.txt`.
- **Diff:** `git diff --stat 10d2f7b33 1321d5fe0` umfasst 24 Dateien mit 1195 Einfügungen und 79 Löschungen.
  Vier Testdateien verwenden vorhandene Testnähte. Dazu kommen Plan- und Review-Dokumente, die Matrix,
  Sensor-Dokumentation und die vom Lauf geschriebenen Stempel samt Messdaten. Die Closure ergänzt Plan und
  Beobachtungs-Register.
- **Review und Verifikation:** Die Nachschau schließt F-1 bis F-6. Die Verifikation bestätigt den Implementer-Stand
  `1d522f46f` einschließlich des abschließend korrigierten Nachholfalls. N-1 ordnet die synthetischen Vorwerte
  im direkten Helper-Fall ein. V-1 belegt die Äquivalenz der drei einzeln entfernten Vergleiche bei gültigen
  Anlagezeilen. [Review](../../../reviews/2026-12-14-slice-335-review.md) ·
  [Nachschau](../../../reviews/2026-12-14-slice-335-review-nachschau.md) ·
  [Verifikation](../../../reviews/2026-12-14-slice-335-verifikation.md)
- **Mutationsproben:** §3 nennt 37 rote Gegenproben mit dem jeweiligen Fall und Laufstand sowie drei grüne
  Einzelmutanten. Bei den grünen Mutanten erzwingen Anlagezeile, Auftrag und geladenes Objekt die jeweilige
  Versions- oder Ursachenbindung über die übrigen Vergleiche. Eine zweite, konsistente Änderung mit denselben
  Urhebern macht das gelockerte `sameChange` rot. Nach der letzten Korrektur der Anlage-Fixture wurde die
  Pfadprobe auf `1d522f46f` wiederholt und war im vorgesehenen Nachholfall rot.
- **Sensoren:** `make -j2 gates spec-abdeckung` endet auf dem Fixture-Inhalt von `1d522f46f` mit Exit 0. Die
  `blf-engine`-Einheiten auf JDK 21 und 25 meldeten nach eigenem Lauf PASS. `make spec-abdeckung` meldet 1311 Fälle
  mit Kennung und 0 Befunde. Die erzeugte Matrix blieb bytegleich. `make stempel-check` bestätigt die Stempel aller
  Integrations- und Generator-Einheiten. Der Testdiff hat keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.
  `make -j3 gates` auf `main` am Stand `1321d5fe0` endete mit Exit 0.
- **Risiken aus §6:**
  - Fachliche Abdeckung — **entfallen.** Die drei Lieferpunkte sind durch Fälle und Gegenproben belegt. Bei
    den drei grünen Einzelmutanten sichern die übrigen Vergleiche dieselbe fachliche Aussage (V-1).
  - Verhalten gegen die Spezifikation — **entfallen.** Review und Verifikation fanden Abweichungen in Testorakeln,
    Testdaten und Tags. Die Nacharbeit schloss diese Befunde. Für die drei Lieferpunkte erfordert kein beobachtetes
    Verhalten des Hauptcodes eine Korrektur oder Festlegung.
- **Steering-Loop-Eintrag (geschärfte Regel):** Ein Grenzfall leitet seine Testdaten aus der Vertragsgrenze ab. Bei
  einer Auswahl prüft die Soll-Menge auch den Ausschluss eines zulässigen Kandidaten, der die Auswahlbedingung
  verfehlt. So werden die Mutationen von fünf auf vier oder sechs Transaktionsversuche (F-2) und die Planung eines
  Auftrags für einen unbeteiligten aktiven Regelstand (F-6) rot. Die Beobachtungen stärken die bestehenden Regeln
  für Testorakel und Mutationsproben. `wave-011-testabdeckung` liest die Belege bei der Wellen-Closure.
- **Beobachtungs-Register:** F-2 belegt `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, F-6 belegt
  `BEO-ALL/tragende-stelle-ohne-fall`.
  [F-2](../observations/BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet/evidence/slice-335.md) ·
  [F-6](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-335.md)
- **Folge-Slices:** Die bereits abgegrenzte Ausführung mit Übernahme und Leerlauf (`SPEC-004` j), `SPEC-510` und
  `SPEC-512`) trägt slice-346 in §2. Die Review-Befunde wurden im Slice geschlossen.
  [slice-346](../in-progress/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md)
- **Drei Paarungen:** Die Wellen-Closure von `wave-011-testabdeckung` prüft Anker, Folge-Slice und Register.
  Der Lerneintrag zählt über die beiden Registerbelege. Der Ausführungsgegenstand steht in slice-346 §2.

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
Folge-ADR aus slice-328 vor den Fällen; `BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — ein Double mit
Faden endet im Fall; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
