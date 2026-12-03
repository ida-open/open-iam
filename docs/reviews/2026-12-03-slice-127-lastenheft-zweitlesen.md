# Zweitlesen Lastenheft 0.96.0 (Zweig slice-127, a8d0bbcf)

**Rolle:** Zweitleser w3, gleiche Maschine, anderer Kontext. **Zählung:** 0 HIGH, 4 MEDIUM, 4 LOW, 2 INFO.

# Zweitlesen Lastenheft 0.96.0 (origin/slice-127, a8d0bbcf, Slice-Stand 54ef0022)

Gebiet: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i), j),
neues Negativ-Kriterium, Kopf, Historie; Slice-Datei. Zählung: HIGH 0 · MEDIUM 4 · LOW 4 · INFO 2.
Zeilenangaben beziehen sich auf den Stand origin/slice-127.

## MEDIUM

### M-1 Glossar Sperrvermerk nicht nachgezogen: zwei Lesarten der Reichweite
- Quelle: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i)
- Pfad: spec/lastenheft.md:6431 · „verhindert, dass ein Lauf sie neu anlegt oder verknüpft“
- Befund: Das Glossar sagt unbegrenzt, der Vermerk verhindere Neuanlage und Verknüpfung der Identität. i) (Z. 4165) sagt
  nach A3 nur noch: über einen Datensatz, dessen Korrelationsmerkmal der Vermerk trifft. Die Änderung lässt das Glossar
  stehen; die Historie nennt es nicht. [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
(Z. 233) und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Z. 6183) verweisen auf
i) und sind unberührt.
- Fehlerszenario: Ein Prüfer liest das Glossar („Identität nie neu angelegt“) und weist die Neuanlage nach einem Wechsel
  des Korrelationsmerkmals als Verstoß aus; die Umsetzung nach i) legt an. Zwei Abnahme-Lesarten derselben Zusage.
- klasse: Glossar-Definition nicht mit geänderter Zusage nachgezogen · verifizierbar: nein

### M-2 A3 hat kein Akzeptanzkriterium für die neue Begrenzung
- Quelle: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i)
- Pfad: spec/lastenheft.md:4270 · „**Negative (Sperrvermerk):**“
- Befund: Das Kriterium prüft nur den Treffer („deren Datensatz weiter geliefert wird“, Datensatz gesperrt). Die neue
  Aussage – ein Datensatz, dessen Merkmal der Vermerk nicht trifft, wird nicht als gesperrt abgewiesen – hat weder
  Boundary noch Negative. Der Diff ergänzt zu i) kein Kriterium.
- Fehlerszenario: Eine Umsetzung sperrt weiter pauschal alles, was zur gelöschten Identität „passen könnte“ (etwa jeden
  Datensatz der Quelle); das Lastenheft-Akzeptanzkriterium bleibt grün.
- klasse: Zusage ohne Kriterium (Begrenzung ohne Gegenprobe) · verifizierbar: nein

### M-3 Negativ-Kriterium zu j) prüft nur den unmittelbaren Principal
- Quelle: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j)
- Pfad: spec/lastenheft.md:4277 · „Ein Principal mit der Erlaubnis der Policy zum Entknüpfen und eine mit einer Quelle
  verknüpfte Identität seiner eigenen Person“
- Befund: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) verlangt den Vergleich
  über Identitäten und „dieselbe Person“ (zweiter Principal, Dienstidentität
  der Verantwortlichen). Der Fall nennt weder einen zweiten Principal derselben Person noch den Gegenfall (eine andere
  Person entknüpft dieselbe Identität: gelingt). Die Selbstbenennung (Z. 1075) führt beides.
- Fehlerszenario: Eine Umsetzung vergleicht die Principal-Kennung; eine Person mit zwei Principals entknüpft über den
  zweiten ihre eigene Identität und hält Austritt und Austrittsdatum fern; der Fall bleibt grün. Umgekehrt: eine
  Umsetzung weist jedes Entknüpfen ab, und kein Fall bemerkt es.
- klasse: Selbstausschluss-Kriterium ohne Personenvergleich und Gegenfall · verifizierbar: nein

### M-4 Entfernen der Quelle umgeht das Verbot, ohne dass das Lastenheft es benennt
- Quelle: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j)
- Pfad: spec/lastenheft.md:4178 · „Beim Entfernen einer Quelle enden alle ihre Verknüpfungen ohne Lauf“
- Befund: Derselbe Satz-Absatz nennt das Entknüpfen der eigenen Identität als abgewiesen, das Entfernen einer Quelle,
  das alle Verknüpfungen einschließlich der eigenen beendet, aber als berechtigt ohne Selbstausschluss. Weder
  Ausnahme noch ausdrücklich benannte Grenze steht im Text oder in einem Kriterium.
- Fehlerszenario: Eine Person mit der Erlaubnis zum Entfernen und eigener Verknüpfung entfernt die Quelle; ihre
  Verknüpfung endet, Austritt und Austrittsdatum erreichen sie nicht mehr: derselbe Erfolg wie beim abgewiesenen
  Entknüpfen. (Die Entscheidung des Operators betraf B1; ob die Lücke gewollt ist, nennt der Wortlaut nicht.)
- klasse: Selbstausschluss mit Nebenweg ohne benannte Grenze · verifizierbar: nein

## LOW

### L-1 „trifft“ und „Korrelationsmerkmal“ in i) bestimmen den Treffer nicht
- Pfad: spec/lastenheft.md:4166 · „dessen Korrelationsmerkmal der Vermerk trifft“
- Befund: Glossar (Z. 6378) definiert das Korrelationsmerkmal als Merkmal der Abbildung (Attribut); der Vermerk hält
  einen nicht rückrechenbaren Suchwert (Z. 4177 „hält das Korrelationsmerkmal“: Wert). „Trifft“ nennt weder Gleichheit
  des Werts allein noch von Attribut und Wert, noch die Schreibweise.
- Fehlerszenario: Zwei Quellen mit verschiedenem Merkmal und gleichem Wert (Personalnummer 1234 gegen Kostenstelle
  1234): eine Umsetzung sperrt, die andere nicht; beide lesen „trifft“ zu Recht.
- klasse: Wert/Merkmal-Verwechslung bei Treffer · verifizierbar: nein

### L-2 Boundary (Entknüpfen und Entfernen) verträgt sich nur durch Annahme mit j)
- Pfad: spec/lastenheft.md:4265 · „Gegeben: Zwei verknüpfte Identitäten. Wenn: die erste entknüpft“
- Befund: Das Kriterium nennt nicht, wessen Person die erste Identität ist; „ist die Änderung zulässig“ steht neben dem
  neuen Verbot für die eigene Person.
- Fehlerszenario: Ein Testaufbau, in dem der Handelnde selbst in der Quelle steht, erwartet laut Boundary Zulässigkeit
  und bekommt nach j) die Abweisung.
- klasse: Altkriterium nicht gegen neues Verbot abgegrenzt · verifizierbar: nein

### L-3 Slice §1 und §2 lassen A1 ohne Träger
- Quelle: Maintainability (Slice-Plan)
- Pfad: slice-127 · „A1 folgt in einem Spezifikations-Commit **nach** ihm“ gegen „Ausdrücklich NICHT“ und DoD
  „Folge-Slice oder „keine““
- Befund: §1 führt A1 als Commit nach dem Lastenheft (im Slice), die NICHT-Liste verlegt Spezifikations-Folgen in einen
  Folge-Slice, die DoD lässt „keine“ zu. Der freigegebene A1 hat damit keine verbindliche DoD-Zeile. Seit 0.96.0 ist die
  Neuanlage nach Wechsel des Merkmals nach Lastenheft zulässig; allein A1 sperrt sie.
- Fehlerszenario: Die Closure schreibt „keine“; die Operator-Entscheidung A1 geht verloren, die Spezifikation hält den
  Wechsel bei Sperrvermerken weiter nicht.
- klasse: Freigegebene Teilentscheidung ohne DoD-Zeile · verifizierbar: nein

### L-4 Slice §3 und Start-Trigger
- Pfad: slice-127 · „A3: Begrenzung auf den Korrelationswert, den der Vermerk trifft“ und „**Start**“ (§4)
- Befund: §3 sagt „Korrelationswert“, das Lastenheft und §1 „Korrelationsmerkmal“. Der Start-Trigger verlangt die
  Entscheidung beobachtbar in §4; sie steht erst im Commit 54ef0022 nach dem Anspruch (Move nach `in-progress/`
  46342a35) und nach der Lastenheft-Änderung a8d0bbcf.
- Fehlerszenario: Ein Auditor des Lifecycle findet den Start ohne beobachtbare Entscheidung zum Startzeitpunkt.
- klasse: Plan-Wortlaut und Trigger-Beleg nachgetragen · verifizierbar: ja (Git-Historie)

## INFO

- I-1 Fehlerkennung: j) und das neue Kriterium nennen „eine eindeutige Fehlerkennung“, das Kriterium davor (Z. 4274)
  „Zugriffsverweigerungs-Fehlerkennung“. Fehlt der Principal zugleich die Erlaubnis und betrifft es die eigene
  Identität, nennt das Lastenheft nicht, welche gilt. Die Spezifikation kann es festlegen.
- I-2 DoD-Zeile „`make docs-check` und `make gates` grün“ ist abgehakt; dieser Lauf hat kein Target gefahren und
  bestätigt es nicht (Aufgabe des Verifiers).

## geprüft, ohne Befund
- Wortlaut gegen Slice §1: A3 („deren Korrelationsmerkmal der Vermerk trifft“) und B1 („Entknüpfen einer Identität der
  eigenen Person wird abgewiesen“) stehen; nichts Fehlendes, nichts Zusätzliches außer der Verweis
„([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k))“ und
  das Negativ-Kriterium (beides von B1 vorgesehen). A1 nicht im Lastenheft, wie freigegeben.
- Decken-Regel: im Diff keine ADR, Slice, Welle, SPEC, ARC, Hash; Historie 0.96.0 nennt nur
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen).
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) ist
  eine LH-Verweisung.
- Kopf 0.96.0, Datum 2026-12-03, Historie vierzellig wie 0.93.0 bis 0.95.0 (Verweis „—“); Reihenfolge fortlaufend.
- Zeilenlänge: keine geänderte Zeile außerhalb der Tabellenzeilen über 120 (Historiezeile ist Tabellenzeile wie ihre
  Vorgänger).
- Kurzfassung §1, [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Z. 233),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Z. 6183), j)
  Sperre/Sperrvermerk-Kette (Z. 4177):
  kein Widerspruch.
- Der Diff gegen den Merge-Base enthält nur Lastenheft und Slice-Datei.

