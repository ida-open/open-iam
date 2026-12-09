# ADR-0061: Neuberechnung über den Abhängigkeitsgraphen der Regeln

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md), [ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)

**Schärft:** [`LH-FA-03.a`](../../../spec/specification.md#lh-fa-03a--recalculation),
[`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job),
[`SPEC-027`](../../../spec/specification.md#spec-027--regelpaket)

## Kontext

[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) verlangt, dass
Änderungen an Objekten und Relationen dauerhafte, deduplizierbare Neuberechnungen anstoßen und eine doppelte Zustellung
wie eine einmalige wirkt. Eine Regel liest entlang deklarierter Relationen auch Attribute verbundener Objekte
([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)),
sodass eine Änderung andere Objekte betrifft als das geänderte.

Entscheidungsdruck: Wird ein betroffenes Objekt nicht erkannt, bleibt sein Wert falsch, ohne dass ein Fehler entsteht.
Wird eine Ursache zu grob unterschieden, verschluckt die Deduplizierung eine Änderung.

## Entscheidung

Wir wählen **Aufgaben je betroffenem Objekt, bestimmt aus dem Abhängigkeitsgraphen der Regeln und rückwärts über die
Relationen**.

1. **Graph.** Der Graph führt das gelesene Attribut und den gerichteten Relationspfad einschließlich der Position
   jedes Schritts ([`SPEC-027`](../../../spec/specification.md#spec-027--regelpaket)). Bei einer Objektanlage zählen
   alle Pfade, die ein Objekt dieses Typs lesen. Bei einer Attributänderung zählen die Pfade zum betroffenen Attribut.
   Das Framework folgt ihnen vom Pfadende rückwärts. Bei einer Relationsänderung beginnt es am betroffenen Schritt.
   Es legt pro erreichtem Objekt, Regelstand und Ursache eine Aufgabe an.
2. **Ursache.** Die Kombination aus Kennung und Version unterscheidet zwei Ursachen auch bei gleicher Versionsnummer.
   Wiederholungen derselben Ursache erzeugen keine weitere Aufgabe. Die Änderung ruhender Relationen verwendet
   Kennung und Zähler des Ruheeintrags und erzeugt Aufgaben auf beiden Wegen im Commit der Änderung.
3. **Beide Wege.** Ohne Messaging-Adapter bestimmt das Framework die Objekte im Commit der Änderung und verwendet beim
   Löschen den vorigen Relationsstand. Mit Messaging-Adapter verwendet es beim verarbeiteten Ereignis die Endpunkte
   der gelöschten Relation und für die übrigen Schritte die aktuellen Relationen. Beide Wege konvergieren nach
   Abarbeitung aller Aufgaben. Berechnete Werte werden als versionierte Commands zurückgeschrieben.
4. **Aktivierung.** Bei neuen oder geänderten Regeln für berechnete Attribute legt die Aktivierung in ihrer Transaktion
   je betroffenem Typ einen Auftrag mit dem Schlüssel `(packageId, sequence, typeId)` an. Der Worker setzt die
   Materialisierung in Gruppen nach einem Neustart fort, einschließlich der Aufträge inzwischen abgelöster Stände.
5. **Nachholen ohne Ereignis.** Der Worker verarbeitet offene Einträge ohne angehängte `jobs`, wenn die Outbox-Zeile
   fehlt oder ihre Aufbewahrungsfrist abgelaufen ist. Eine vorhandene Zeile ohne `sentAt` bleibt außerhalb der Auswahl.
   Der Worker bestimmt die betroffenen Objekte wie der Calculation-Consumer, legt die Aufgaben mit den vereinigten
   Urhebern an und bindet `jobs` in derselben Transaktion an die offenen Einträge.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Rückwärts über die Pfade des Graphen, eine Aufgabe je Objekt (gewählt)** | Nur betroffene Objekte werden gerechnet; Werte liegen gespeichert vor und sind abfragbar | Der Weg der Änderung liest Relationen; mit Messaging-Adapter kann die Zwischenmenge abweichen, bis weitere Aufgaben verarbeitet sind |
| B — Nach jeder Änderung alle Objekte der betroffenen Typen neu rechnen | Keine Pfadverfolgung, nichts kann fehlen | Der Aufwand wächst mit dem Bestand statt mit der Änderung |
| C — Erst beim Lesen rechnen | Keine Aufträge | Filtern, Eindeutigkeit, Provisionierung und Ereignisse bräuchten die Werte ohne Leser |
| D — Synchron in der Transaktion der Mutation | Sofort konsistent | Dauer und Sperren der Mutation wüchsen mit der Zahl der betroffenen Objekte |

Zur Aufbewahrungsfrist der Ereignisse:

| Option | Pro | Contra |
|---|---|---|
| **A — Aufgaben aus den offenen Urhebern nachholen (gewählt)** | Unabhängig davon, ob der Broker die Nachricht noch führt; der Bestand besteht schon | Drei Felder mehr je Eintrag, eine Speicheroperation und eine Hintergrundarbeit |
| B — Aufgaben auch mit Messaging-Adapter im Commit anlegen | Kein zweiter Weg | Widerspricht der Anlage aus den Ereignissen nach [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) |
| C — Die Frist für den Calculation-Consumer aussetzen | Ein Weg über das Ereignis | Hilft nicht, wenn der Broker die Nachricht entfernt hat; Zeilen mit Urhebern blieben ohne Grenze |

## Konsequenzen

- Positiv: Ein Stillstand der Zustellung über die Aufbewahrungsfrist lässt keinen berechneten Wert stehen.
- Positiv: Wiederholung und Wiederanlauf wirken wie eine einmalige Verarbeitung.
- Negativ: Berechnete Werte sind erst nach Abarbeitung der Aufgaben aktuell.
- Negativ: Pfade sind in ihrer Länge begrenzt ([`SPEC-043`](../../../spec/specification.md#spec-043--engine-limits));
  ein Objekt mit vielen Nachbarn erzeugt viele Aufgaben.
- Negativ: Früher bestehende Relationen führt keine Datenstruktur; allein die Aufgaben der Relationsänderung gleichen
  das aus.

## Rückschreiben abgelöster Regelstände

`E2E-053` verlangt die vollständige Anlage der Aufgaben beider Aktivierungsstände. Der Auftrag rechnet mit seinem
gepinnten Stand. Beim Abschluss hat je Attribut der neuere festgeschriebene Berechnungsstand desselben Pakets Vorrang,
auch bei gleichem Ergebniswert. Solange die neuere Berechnung aussteht und das aktive Paket das Attribut weiter führt,
gilt der normale Schreibpfad. Für ein entfallenes Attribut unterbleibt das Rückschreiben aus dem alten Stand.
Ausgelassene Schreibvorgänge erlauben den regulären Abschluss des Auftrags. Die Transaktionsgrenzen und Fehlerpfade
führt [`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job).

## Fitness Function

Prüfplan für [`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog).

| Fall | Aufbau und erwartetes Ergebnis |
|---|---|
| `E2E-002`, beide Kompositionen | X liest über Y von Z. Zwei passende Pfade, eine irrelevante Kante und ein zweiter Mandant trennen Treffer von Gegenfällen. Änderungen an Z1 und Z2 mit gleicher Version erzeugen getrennte Aufgaben. Die Wiederholung derselben Ursache und mehrere Routen erzeugen je Regelstand nur eine Aufgabe. Ein unabhängiger Vollscan der Fixture liefert die Sollmenge. |
| Objektanlage, beide Kompositionen | Ein neues X ohne gesetzte optionale Eingaben erhält eine Aufgabe für eine Regel mit Null-Schritt-Pfad und Defaultwert. Nach der Verarbeitung steht der berechnete Defaultwert im Objekt. |
| `E2E-002`, Relationsänderung | Y → Z entfernen und neu anlegen. In einer eigenen Fixture das Ziel einer `identity_manager`-Relation löschen, deren Deklaration das Entfernen zulässt ([`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen)). Den Consumer zusätzlich anhalten und einen anderen Pfadschritt ändern. Die Wege liefern auf stabilen Pfaden die gleiche Menge und nach allen Ereignissen den gleichen Wert. Die Änderung einer ruhenden Relation erzeugt Aufgaben direkt. |
| `E2E-005`, beide Kompositionen | Nach Übernahme der Aufgabe und vor dem Rückschreiben abbrechen. Nach Lease-Ablauf schreibt die nächste Übernahme einmal wirksam. Separat nach erfolgreichem Rückschreiben und vor Empfangsbestätigung abbrechen. Das Replay lässt genau die bereits persistierte Fachmutation, ihr Audit-Ergebnis und ihren Outbox-Eintrag bestehen. |
| `E2E-053`, Aktivierung | Zwei betroffene Typen über mehrere Seiten mit einem unbeteiligten Typ laden. Nach der ersten Seite abbrechen, neu starten und eine weitere Version für einen der Typen aktivieren. Aufgaben beider Stände bleiben vollständig und eindeutig. Den neueren Auftrag vor dem alten ausführen und Wert, Regelstand und Status gegen die Spec-Festlegung prüfen. |
| `E2E-042`, Komposition mit Messaging | Offene Eingaben mit fehlender, abgelaufener und ungesendeter Outbox-Zeile sowie bereits gebundene Eingaben anlegen. Nur fällige Einträge erhalten Aufgaben. Die Neuberechnung entzieht das betroffene Recht. Späte Ereignisse werden mit `CAUSES_MISSING` abgewiesen. |

Die bisherige Skalierungsmessung verwendet bereits angelegte Aufgaben. Sie belegt den gemessenen Ausführungspfad mit
Rechtezähler und aktivem Modell. Rückwärtssuche, Aktivierungsworker und Nachholen brauchen die obigen Nachweise.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Lauf nach Abarbeitung aller Aufgaben einen berechneten Wert zeigt, der vom Neurechnen abweicht (Messgröße: ein
  Fall);
- die Skalierungsmessung nach [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
  das Bestimmen der betroffenen Objekte als Engpass ausweist;
- eine Anforderung Regeln verlangt, deren Eingaben sich nicht über deklarierte Pfade beschreiben lassen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-09 | Accepted durch Betreiberentscheidung | [Rückschreiben](#rückschreiben-abgelöster-regelstände) |
