# ADR-0003: Deklarative Ausdruckssprache

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling)

**Schärft:** [`ARC-003`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-006`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-011`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-032`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-038`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-043`](../../../spec/specification.md#spec-043--engine-limits),
[`SPEC-047`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-172`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-173`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-174`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-460`](../../../spec/specification.md#spec-460--ausdrücke-form-werte-und-typen),
[`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen)

## Kontext

[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) verlangt
berechnete Attribute aus deklarativen Value Templates auf Basis versionierter Regeln: Das Ergebnis ist deterministisch,
eine doppelte Zustellung desselben Änderungsereignisses wirkt wie eine einmalige Verarbeitung, und ein Template mit
direkter oder transitiver Selbstabhängigkeit wird vor der Veröffentlichung abgelehnt.
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) schließt
Kundenskripte, SQL-Fragmente, Binärplugins und dynamische Klassen aus und verlangt für jeden Ausdruck Positivliste,
Typprüfung und Ressourcenbudget.
[`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ergänzt konfigurierbare Limits
für Auswertungsschritte, Laufzeit, Rekursion und Datenvolumen mit sicherem Abbruch ohne partielle Mutation. Jede
Komposition muss dieselben Ergebnisse liefern
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)); die Ausdruckssprache
gehört deshalb zur gemeinsamen Engine und nicht zu einer Komposition. Welche Funktionen und Operatoren die Positivliste
enthält, legt
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
fest; jede nicht ausdrücklich zugelassene Variante gilt als nicht erlaubt
([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus)).

## Entscheidung

Wir wählen **Typisierte, beschränkte DSL mit Positivliste ohne Kunden-Code**.

Value Templates und Regelausdrücke sind Ausdrücke dieser Sprache; ihre Funktionen und Operatoren bilden eine
geschlossene Positivliste. Ausdrücke enthalten weder Kunden-Code noch I/O und werden von der Engine unter dem
Ressourcenbudget aus [`SPEC-043`](../../../spec/specification.md#spec-043--engine-limits) ausgewertet. Der Publish prüft
Syntax, Typen, Positivliste, Verschachtelungstiefe und Zyklen und lehnt ungültige Ausdrücke ab, bevor sie wirksam
werden.

**Form.** Regeln, Prozessdefinitionen und Bedingungen eines Berechtigungsmodells verwenden denselben Ausdruck: einen
Baum aus typisierten JSON-Knoten, ohne Textsyntax. Typen, Textformen, Signaturen, Rechenregeln und Grenzen legt die
Spezifikation vollständig fest ([`SPEC-460`](../../../spec/specification.md#spec-460--ausdrücke-form-werte-und-typen)).

**Fehlende Werte.** Fehlt ein Argument, fehlt das Ergebnis; ausgewertet wird jedes Argument ohne Kurzschluss. Zahlen
laufen nie still über und werden nie still gerundet.

**Regeln.** Eine Regel hat genau eine Wirkung
([`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen)). Eine Validierung mit fehlendem Ergebnis
weist ab, eine Entscheidungsregel trifft dann nicht zu; je berechnetem Attribut gibt es je Mandant höchstens eine Regel,
und die Zyklenprüfung geht über alle aktiven Stände. Validierungen schützen weder verwaltete Typen noch das Löschen.

**Entzug ohne Validierung.** Beim Entfernen einer nicht verwalteten Relation durch Austritt, Fristende, Widerruf oder
Entzug aus einer Rezertifizierung wertet das Framework keine Validierung aus
([`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 3 d)). Ob eine Regel zuträfe, ihr
Ergebnis fehlte oder ihre Auswertung scheiterte, spielt dabei keine Rolle. Jedes andere Entfernen bleibt geprüft, auch
von Hand und durch die Befehle eines Prozesses.

**Zurückschreiben ohne Validierung.** Beim Zurückschreiben berechneter Werte, auch eines unbestimmten oder bestätigten,
wertet das Framework keine Validierung aus
([`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 3 e)). Sonst bliebe nach einem Entzug
der alte Wert stehen, und aus ihm folgten weiter Rechte, Konten und Zuordnungen.

**Keine berechneten Attribute in Validierungen.** Eine Validierung nennt kein berechnetes Attribut; ein solches Paket
wird bei der Übergabe abgewiesen ([`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 3 f)).
Validierungen laufen vor der Neuberechnung und sähen allein den gespeicherten Wert: Ein zurückgeschriebener Wert, den
eine Regel abweist, sperrte jede weitere Änderung am Objekt, auch die Berichtigung seiner Eingabe.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Keine berechneten Attribute (abgeleitete Werte kommen aus dem Code der Anwendung oder aus dem Connector) | Keine Ausdrucksauswertung und damit keine Zyklen-, Typ- und Ressourcenprüfung in der Engine | Verfehlt [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Neuberechnung bei Änderung eines Quellfeldes) und verlagert die Ableitungsregeln in Adapter oder in den Code der Anwendung, in denen keine kundenspezifische Entscheidung liegen darf ([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)) |
| B — Kundenskripte oder SQL als Ausdrücke | Unbegrenzte Ausdrucksmacht ohne eigene Sprache | Durch [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausgeschlossen; Zyklen, Laufzeit und Speicher lassen sich vor dem Publish nicht begrenzen, und das Ergebnis hinge von der Ausführungsumgebung ab, obwohl jede Komposition identisch rechnen muss |
| C — Ausdruckssprache eines Drittprodukts (etwa CEL, JSONata oder SpEL) hinter einem Port der Engine | Ausgereifte Sprache und Werkzeuge, keine eigene Sprachpflege; CEL ist typisiert, nicht Turing-vollständig und mit beschränkter Funktionsumgebung einsetzbar | Positivliste und Ressourcenbudget ([`SPEC-043`](../../../spec/specification.md#spec-043--engine-limits)) müssen am Produkt durchgesetzt werden: Je Produkt ist zu belegen, dass Schritt-, Tiefen- und Wertgrenzen in jeder Komposition gleich zählen; ein neues Produktrelease kann Funktionen hinzufügen und damit die geschlossene Positivliste ([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 1) aushöhlen; Produkte wie SpEL erlauben Typ- und Methodenzugriff und widersprächen [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ohne Beschneidung; der Preis der eigenen Sprache ist Pflegeaufwand, der Preis des Produkts ist die Kontrolle über Zählung und Umfang |
| **D — Geschlossene, typisierte DSL in der Engine** | Der Publish prüft Typen, erlaubte Operatoren, Tiefe und Zyklen statisch; die Auswertung ist deterministisch und budgetierbar und in jeder Komposition dieselbe | Die Ausdrucksmächtigkeit endet an der Positivliste; Grammatik, Typsystem und Interpreter sind selbst zu entwickeln und zu pflegen |

Zur Form des Ausdrucks:

| Option | Pro | Contra |
|---|---|---|
| **A — Ein Baum aus JSON-Knoten für alle drei Orte (gewählt)** | Kein Parser für eine Sprache; Typprüfung und Fehlerpfad folgen der Struktur | Pakete sind lang und von Hand mühsam zu schreiben |
| B — Eine eigene Textsyntax | Lesbar | Grammatik und Parser sind Teil des Vertrags und der Angriffsfläche |
| C — Je Ort eine eigene Form | Jede passt zu ihrem Zweck | Zwei oder drei Semantiken, die gleich bleiben müssten |

Zu fehlenden Werten:

| Option | Pro | Contra |
|---|---|---|
| **A — Fehlen schlägt durch, ohne Kurzschluss (gewählt)** | Dieselbe Regel wie bei Policy und ruhenden Beziehungen; Fehler hängen nicht an der Reihenfolge | `if` schützt weder vor fehlenden Werten noch vor einer Division durch null |
| B — Dreiwertige Logik mit Kurzschluss | Gewohnte Schutzmuster | Ob ein Fehler auftritt, hinge vom Weg der Auswertung ab |
| C — Fehlende Werte als Vorgabe je Typ (leer, null) | Keine Sonderfälle | Eine Validierung sähe einen nie gesetzten Wert als gesetzt |

Zu Validierungen beim Entzug:

| Option | Pro | Contra |
|---|---|---|
| **A — Auf den Wegen des Entzugs nicht auswerten (gewählt)** | Kein Regelpaket hält Austritt, Fristende, Widerruf oder Rezertifizierungsentzug auf, auch nicht durch einen Fehler der Auswertung | Eine Validierung kann danach am Objekt verletzt sein; die nächste geprüfte Änderung wird dann abgewiesen |
| B — Wie jede Änderung prüfen | Der Bestand erfüllt jede Validierung | Eine fachliche Regel oder ein fehlender Wert ließe Zugriffe bestehen, die enden müssen |
| C — Auswerten und eine Abweisung nur melden | Verletzungen sind sofort sichtbar | Zusätzlicher Meldeweg; Fehler und Grenzen der Auswertung bräuchten eine eigene Behandlung, und der Entzug hinge weiter an ihrer Laufzeit |
| D — Je Regel festlegen, ob sie den Entzug prüft | Fein steuerbar | Ein Regelpaket könnte einen Entzug doch aufhalten; [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) schließt das aus |

Zu Validierungen beim Zurückschreiben berechneter Werte:

| Option | Pro | Contra |
|---|---|---|
| **A — Nie auswerten (gewählt)** | Der gespeicherte Wert folgt immer seinen Eingaben; keine Validierung hält ihn auf, auch nicht durch einen Fehler der Auswertung oder ruhende Beziehungen | Eine Regel auf einen berechneten Wert wird beim Zurückschreiben nicht erzwungen |
| B — Auswerten, eine Abweisung scheitert den Auftrag | Eine Validierung gilt auf jedem Weg des Schreibens | Der alte Wert bleibt stehen und gewährt weiter, was ein Entzug nehmen sollte; der Auftrag endet in der Quarantäne |
| C — Auswerten und bei Abweisung den Wert als unbestimmt führen | Aus dem Wert folgt nichts Gewährendes | Auch Unbeteiligtes hängt an einem unbestimmten Wert, und Konten stehen, bis jemand die Regel oder die Eingaben ändert |
| D — Nur nach einem Entzug nicht auswerten | Die Regel bleibt sonst wirksam | Ob ein Wert aus einem Entzug folgt, ist nach zusammengefassten Aufträgen nicht verlässlich zu trennen |

Zu berechneten Attributen in Validierungen:

| Option | Pro | Contra |
|---|---|---|
| **A — Bei der Übergabe abweisen (gewählt)** | Kein Wert sperrt ein Objekt; die Grenze zeigt sich vor der Aktivierung | Grenzen für berechnete Werte stehen in der Berechnung oder im Berechtigungsmodell |
| B — Zulassen und gegen den gespeicherten Wert prüfen | Alle Attribute sind gleich verwendbar | Ein abgewiesener gespeicherter Wert sperrt auch die Änderung, die ihn berichtigen würde |
| C — Zulassen und bei Commands nicht auswerten | Keine Sperre | Eine Regel wirkte scheinbar und griffe nie verlässlich |
| D — Nur abweisen, was die Verletzung neu herbeiführt | Berichtigungen bleiben möglich | Jede Validierung bräuchte den Vorher-Stand; an verletzten Objekten ginge jede weitere Verletzung durch |

## Konsequenzen

- Positiv: Ein falsch typisierter, unzulässiger oder zyklischer Ausdruck wird beim Publish abgewiesen
  (`RULE_CYCLE_DETECTED`, [`SPEC-011`](../../../spec/specification.md#4-fehler-codes-und-logging-felder);
  `RULE_PACKAGE_REJECTED`, [`SPEC-032`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)); der zuletzt
  gültige Snapshot bleibt aktiv.
- Positiv: Der Determinismus der Auswertung ist die Grundlage dafür, dass wiederholte Neuberechnung dasselbe Ergebnis
  liefert und jede Komposition übereinstimmt.
- Negativ: Was die Positivliste nicht enthält, ist erst nach einer Erweiterung der Engine ausdrückbar; Regeloperationen
  lösen zudem eine Neubewertung im Threat Model aus
  ([`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling)), jede Erweiterung kostet also
  Review-Aufwand.
- Negativ: Nach einem Entzug kann eine Validierung am Objekt verletzt sein; dann wird die nächste geprüfte Änderung
  abgewiesen.
- Negativ: Eine Grenze für einen berechneten Wert ist nicht als Validierung ausdrückbar.
- Negativ: Die Sprache braucht einen eigenen Negativtest-Bestand mit Shell-, SQL- und Reflection-Payloads
  ([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik), Messmethode);
  die Defaults wie `MAX_EXPRESSION_DEPTH` ([`SPEC-006`](../../../spec/specification.md#3-defaults-und-konstanten)) sind
  konfigurierbare Defaults, die gelten, bis Lasttests und Bedrohungsanalyse einen anderen Wert belegen
  ([`SPEC-127`](../../../spec/specification.md#spec-127--bestätigung-der-defaults)).
- Folgepflicht: Die Positivliste nach
  [`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
  und die Budgetwerte ([`SPEC-043`](../../../spec/specification.md#spec-043--engine-limits),
  [`SPEC-172`](../../../spec/specification.md#3-defaults-und-konstanten) bis
  [`SPEC-174`](../../../spec/specification.md#3-defaults-und-konstanten)) sind festgelegt und konfigurierbar; eine
  Erweiterung der Positivliste ist eine Änderung der Spezifikation mit Security-Impact-Record; bei Überschreitung bricht
  die Engine ohne Mutation mit `EVALUATION_BUDGET_EXCEEDED` ab
  ([`SPEC-047`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Regel-E2E | `REG-E2E-003` bis `REG-E2E-007` und `REG-E2E-014` ([`SPEC-466`](../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis)) | `make e2e-embedded`, `make e2e-distributed` |
| Regelpaket-Prüfung | Ungültige oder zyklische Ausdrücke werden vor Publish abgelehnt ([`SPEC-038`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make rule-package-check` |
| Security-Negativtest | Ungültige Regelpakete werden abgelehnt, Ressourcenerschöpfung bricht ohne Mutation ab ([`SPEC-050`](../../../spec/specification.md#spec-050--security-negativtests)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- bei Anwendung der Positivliste nach
  [`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
  ein nach [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
  geforderter Berechnungsfall nur mit Elementen darstellbar ist, die die Liste ohne Verstoß gegen
  [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) nicht aufnehmen
  kann;
- **Form:** das Lastenheft Ausdrücke in einer Textsyntax verlangt, oder Regeln, Prozessdefinitionen und Bedingungen
  eines Berechtigungsmodells für denselben Knoten verschiedene Bedeutung brauchen (Messgröße: ein Fall in
  [`SPEC-460`](../../../spec/specification.md#spec-460--ausdrücke-form-werte-und-typen));
- **Fehlende Werte:** ein nach
  [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
  geforderter Berechnungsfall nur mit Kurzschluss darstellbar ist, weil `coalesce` und `isNull` einen fehlenden Wert
  oder eine Division durch null nicht abfangen (Messgröße: ein Fall);
- **Entzug ohne Validierung:**
  [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  zulässt, dass eine Validierung einen Entzug aufhält, oder ein Weg des Entzugs entsteht, den
  [`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 3 d) nicht nennt (Messgröße: ein
  Fall);
- **Zurückschreiben ohne Validierung:**
  [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  verlangt, dass Validierungen auch das Zurückschreiben berechneter Werte prüfen, oder ein zurückgeschriebener Wert
  etwas gewährt, das weder die Berechnung noch das Berechtigungsmodell begrenzen kann (Messgröße: ein Fall);
- **Keine berechneten Attribute in Validierungen:** eine geforderte Grenze für einen berechneten Wert sich weder in der
  Berechnung noch im Berechtigungsmodell ausdrücken lässt (Messgröße: ein Fall), oder Validierungen nicht mehr vor der
  Neuberechnung laufen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |
| 2026-11-29 | Nachzug, weiter Proposed: Teilentscheidungen Form (Baum aus JSON-Knoten), fehlende Werte, Entzug ohne Validierung, Zurückschreiben ohne Validierung und keine berechneten Attribute in Validierungen | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: je Teilentscheidung ein Re-Evaluierungs-Trigger mit Messgröße; Kopf-Datum und Geschichte angeglichen (Zeile vom 2026-11-29 nachgetragen) | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (kern) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
