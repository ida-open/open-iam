# ADR-0045: Änderungen zu eigenen Gunsten: Vergleich vorher und nachher, Serialisierung über den Rechtezähler

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0047](0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)

**Schärft:** [`ARC-085`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-088`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-389`](../../../spec/specification.md#spec-389--fehlercodes-der-autorisierung),
[`SPEC-392`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-403`](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte),
[`SPEC-404`](../../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen),
[`SPEC-405`](../../../spec/specification.md#6-externe-verträge)

## Kontext

Rechte entstehen aus Beziehungen und Attributen, die Menschen pflegen, und Konten und Zuordnungen in Zielen aus Regeln
und Abbildungen über denselben Daten. [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)
verlangt, dass niemand eine solche Beziehung oder ein solches Attribut zu eigenen Gunsten ändert, auch nicht über ein
berechnetes Attribut, eine neue Identität der eigenen Person, eine Rollenänderung oder den Entzug einer eigenen
Zuweisung. Die Erlaubnis zum Ändern allein genügt also nicht. Eine abgewiesene Neuberechnung lässt den Wert unbestimmt,
den eine unbeteiligte Person bestätigen kann (l)). Änderungen der Abbildung und der Erstübernahme eines Ziels prüft
diese Regel nicht ([ADR-0047](0047-zielaenderungen-mit-zweiter-person.md)).

Entscheidungsdruck: Ob eine Änderung begünstigt, hängt vom Zusammenspiel von Modell, Daten, Rollen und Abbildungen ab
und nicht vom geänderten Feld. Zwei Änderungen, jede für sich harmlos, können zusammen ein Recht geben.

## Entscheidung

Wir wählen **den Vergleich der Rechte, Konten und Zuordnungen der Handelnden vor und nach der Änderung in ihrer
Transaktion, serialisiert über einen Rechtezähler je Mandant**.

1. **Vergleich.** Welche Personen die Handelnden sind, folgt der Zuordnung der Principals
   ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)). Das Framework wertet für die
   Identitäten dieser Personen aus, ob nachher eine Erlaubnis möglich ist, die vorher nicht sicher war, ob ein Verbot
   nicht mehr sicher zutrifft und ob der Sollzustand neu ein Konto oder eine Zuordnung verlangt. Offene Teile (Aufruf,
   fehlende Werte) wertet es dreiwertig. Berechnete Werte bestimmt es vorab im Speicher, ohne sie zu schreiben.
2. **Ergebnis.** Wirkt die Änderung zu Gunsten, wird sie als Ganzes abgewiesen und auditiert. Überschreitet die Prüfung
   ihre Grenze oder ist das Modell nicht auswertbar, wird ebenso abgewiesen.
3. **Wege.** Die Prüfung liegt an jedem Weg, der rechtegebende Werte ändert, auch an Befehlen von Prozessen, Läufen
   führender Quellen und der Neuberechnung. Welche Handelnden zählen, folgt den Urhebern
   ([ADR-0046](0046-urheber-und-prozessbefehle.md)). Zuweisungen und Zugriffsanfragen auf Rollen, die allein den Regeln
   der Zuweisung folgen, das Aktivieren eines Regelpakets, Zieländerungen und zeitgesteuerte Übergänge weist die Prüfung
   nicht ab; die direkte Zuweisung an die eigene Person schließt die Zuweisungsschranke aus. Bei Zugriffen auf einzelne
   Objekte prüft sie Antrag, Zustimmung und Ausführung, mit der Ausnahme für Zustimmende nach
   [ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md).
4. **Verträge.** Die Rechte prüft die ausgelieferte Policy (`RightsChangeGuard`), die Konten und Zuordnungen die
   Provisionierung (`DerivedEffectGuard`). Mit einer eigenen Policy entfällt die Prüfung der Rechte, und die der Konten
   und Zuordnungen gilt allein für die Verarbeitung; Rechtezähler, Urheber und, soweit diese Prüfung abweist, der
   Vermerk gelten bei jeder. Fehlt ein Pflichtvertrag, endet der Start.
5. **Serialisierung.** Jede Transaktion, die Rechtegebendes oder Eingaben von Konten und Zuordnungen ändert, sowie jede
   Aktivierung, jede freigegebene Abbildung und jede Übergabe, die ein Ziel entfernt
   ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md)), erhöht als erste Anweisung den Rechtezähler des
   Mandanten; jede andere ändernde Transaktion sperrt ihn geteilt. Alle Sperren folgen einer festen Reihenfolge. So
   werden zwei Änderungen, die nur zusammen einen Vorteil bilden, nie beide bestätigt.
6. **Unbestimmte Werte.** Wirkt erst das Zurückschreiben eines berechneten Werts zu Gunsten, bleibt er unbestimmt: Aus
   ihm folgt keine Erlaubnis, und Verbote treffen zu. Den Wert übernimmt eine Bestätigung durch eine berechtigte,
   unbeteiligte Person nach einer Vorschau, oder die Eingaben werden neu geschrieben.

## Verglichene Alternativen

Zur Prüfung:

| Option | Pro | Contra |
|---|---|---|
| A — Vergleich vorher und nachher in der Transaktion der Änderung (**gewählt**) | Trifft auch Umwege über Gruppen, berechnete Attribute und neue Objekte; erlaubt eigene Änderungen ohne Vorteil; keine Zeit, in der der Vorteil gilt | Eigener, aufwendiger Auswertungscode; Kosten in jedem betroffenen Command; die Grenze kann auch Unbeteiligte abweisen |
| B — Jede Änderung an Daten der eigenen Person verbieten | Einfach und billig | Verbietet harmlose Pflege und verfehlt Umwege, die nicht an der eigenen Identität liegen, etwa eine Gruppe an einer Einheit |
| C — Zweite Person für jede Änderung rechtegebender Daten | Kein Auswerten nötig | Jede Pflege braucht zwei Personen und ein Verfahren je Datum; eine zweite Person sähe die Wirkung nicht ohne dieselbe Auswertung |
| D — Prüfen nach dem Commit und zurücknehmen | Kein Aufwand im Command | Der Vorteil gilt bis zur Rücknahme, auch in Zielsystemen; die Rücknahme kann scheitern |
| E — Nur auditieren | Kein Aufwand | [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) verlangt Abweisung |

Zur Gleichzeitigkeit:

| Option | Pro | Contra |
|---|---|---|
| A — Ein Zähler je Mandant, vor dem ersten Lesen erhöht bzw. geteilt gesperrt (**gewählt**) | Unabhängig davon, welche Daten die Auswertung liest; auch Aktivierung und Abbildung sind erfasst | Rechtegebende Änderungen eines Mandanten laufen nacheinander; eine wartende Erhöhung hält neue geteilte Sperren an |
| B — Sperren je geändertem Objekt oder je Identität | Mehr Nebenläufigkeit | Die gelesenen Daten stehen erst nach der Auswertung fest; zwei Änderungen an verschiedenen Zeilen bilden zusammen den Vorteil |
| C — Allein auf die Isolationsstufe der Datenhaltung vertrauen | Kein eigener Zähler | Die Zusage hinge an Eigenschaften jedes Persistenzadapters und seiner Konfiguration |
| D — Keine Serialisierung, nachträglicher Abgleich | Kein Durchsatzverlust | Zwei gleichzeitige Änderungen umgehen die Prüfung |

## Konsequenzen

- Positiv: Mit der ausgelieferten Policy gilt die Regel für jeden geprüften Weg und in jeder Komposition gleich.
- Negativ: Der Rechtezähler begrenzt den Durchsatz rechtegebender Änderungen je Mandant; eine Aktivierung wartet auf
  laufende Transaktionen.
- Negativ: Ein Command, dessen Prüfung die Aufwandsgrenze überschreitet, wird auch bei Unbeteiligten abgewiesen.
- Negativ: Bis zur Bestätigung oder zum Neuschreiben der Eingaben fehlen auch Unbeteiligten die Rechte, die an einem
  unbestimmten Wert hängen, und aus ihm entsteht weder Konto noch Zuordnung.
- Negativ: Ein Principal ohne zugeordnete Identität hat keine eigene Person; zwei Principals, die das Framework nicht
  als dieselbe Person erkennt, umgehen die Regel. Rechte, die ein Zielsystem selbst aus Attributen ableitet, erkennt es
  nicht.
- Negativ: Wer ein Regelpaket oder eine Zieländerung mit einer zweiten Person freigibt, kann sich darin begünstigen;
  beide stehen dafür ein.
- Folgepflicht: Ein neuer Weg, der rechtegebende Werte ändert, führt die Prüfung und erhöht den Rechtezähler.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Ohne eingebundene Identitätsverwaltung bestätigt niemand einen unbestimmten berechneten Wert; der Rückweg führt allein über die Eingaben | `ARC-085` | Ohne Identitäten ist keine unbeteiligte Person bestimmbar, die bestätigen dürfte | Anwender ohne Identitätsverwaltung unbestimmte Werte nicht über die Eingaben auflösen können (Messgröße: ein Fall) |
| Zwei Principals, die das Framework nicht als dieselbe Person erkennt, umgehen die Regel; ein Principal ohne zugeordnete Identität hat keine eigene Person | `ARC-085` | Als dieselbe Person erkennt das Framework, was es einer Identität zugeordnet hat, auch über mehrere Konten ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 5); die Zuordnung ist Sache der Anwendung | eine Person über zwei Principals, die das Framework nicht als dieselbe erkennt, sich ein Recht verschafft (Messgröße: ein Fall) |
| Rechte, die ein Zielsystem selbst aus Attributen ableitet, erkennt die Prüfung der Konten und Zuordnungen nicht | `ARC-085` | Das Framework prüft, was es im Ziel vorgibt; die Ableitungsregeln des Ziels kennt es nicht und liest sie nicht | ein Ziel aus einem vom Framework gesetzten Attribut ein Recht ableitet, das sich ein Principal damit selbst verschafft (Messgröße: ein Fall), oder ein Connector die Ableitung seines Ziels beschreiben kann |
| Wer ein Regelpaket oder eine Zieländerung mit einer zweiten Person freigibt, kann sich darin begünstigen; beide stehen dafür ein | `ARC-085` | Die zweite Person ist die verlangte Schranke; die Freigabe steht mit beiden Beteiligten im Audit | ein Freigebender sich mit einer Freigabe ein Recht verschafft, das die zweite Person nicht erkennen konnte (Messgröße: ein Fall), oder das Lastenheft die Prüfung auf eigene Vorteile auch für Freigebende verlangt |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Autorisierungs-E2E | `POL-E2E-014`, `POL-E2E-015`, `POL-E2E-032`, `POL-E2E-035`, `POL-E2E-037`, `POL-E2E-039`, `POL-E2E-043` bis `POL-E2E-046` ([`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates)) | `make authz-e2e-embedded`, `make authz-e2e-distributed` |
| Security-Negativtests | `SEC-46`, `SEC-55` und `SEC-56` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- zwei gleichzeitige Änderungen, die nur zusammen einen Vorteil bilden, beide bestätigt werden (Messgröße: ein Fall);
- die Serialisierung je Mandant die Zielwerte nach
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) oder
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verfehlen lässt
  (Messgröße: ein Messlauf nach
  [`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung), dessen
  Bericht den Rechtezähler als Ursache des verfehlten Zielwerts nennt; bei der Skalierung gilt das für die
  parallelisierbaren Aufträge (`SPEC-203` Nr. 2 a)), die mit zwei Workern unter dem 1,6-Fachen bleiben); dann prüft
  diese ADR die Sperren je Identität (Option B der Gleichzeitigkeit) erneut;
- Abweisungen mit überschrittener Grenze Unbeteiligte im Betrieb an üblichen Änderungen hindern;
- das Lastenheft eine Zustimmung statt der Abweisung oder Rechtewege außerhalb der Auswertung zulässt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Tabellenzeilen mit Trigger zu den drei hingenommenen Folgen (zwei Principals einer Person, vom Ziel abgeleitete Rechte, Freigebende begünstigen sich selbst); Trigger zur Serialisierung nach [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) auf eine Messgröße gefasst | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Trigger zur Serialisierung nach [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) an die Messung nach der Spezifikation und an den Rechtezähler als Ursache gebunden, beide Zielwerte | Review-Report [`2026-12-02-adr-paket-governance.md`](../../reviews/2026-12-02-adr-paket-governance.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
