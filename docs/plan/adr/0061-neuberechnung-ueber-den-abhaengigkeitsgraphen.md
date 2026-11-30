# ADR-0061: Neuberechnung über den Abhängigkeitsgraphen der Regeln

**Status:** Proposed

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

1. **Graph.** Das Framework leitet aus den Regeln ab, welche Attribute eine Regel über welche Pfade liest
   ([`SPEC-027`](../../../spec/specification.md#spec-027--regelpaket)). Nach einer Änderung folgt es jedem passenden
   Pfad rückwärts und legt je erreichtem Objekt eine Aufgabe an.
2. **Ursache.** Eine Aufgabe ist durch Objekt, Regelstand, Kennung der Ursache und deren Version bestimmt. Gleiche
   Versionsnummern verschiedener Objekte sind verschiedene Ursachen; eine erneut zugestellte Ursache ist dieselbe.
3. **Beide Wege.** Ohne Messaging-Adapter bestimmt das Framework die Objekte im Commit der Änderung, mit ihm bei der
   Verarbeitung des Ereignisses; nach allen Aufgaben ist das Ergebnis gleich. Berechnete Werte werden als versionierte
   Commands zurückgeschrieben.
4. **Aktivierung.** Eine Aktivierung mit neuen oder geänderten Regeln legt in ihrer Transaktion einen Auftrag an, aus
   dem ein Worker die Aufgaben in Gruppen erzeugt
   ([`LH-FA-03.a`](../../../spec/specification.md#lh-fa-03a--recalculation)).
5. **Nachholen ohne Ereignis.** Die offenen Urheber, die jede Mutation je geänderter Eingabe festhält, führen Ursache
   und Ereignis. Kann das Ereignis nicht mehr wirken, weil seine Aufbewahrungsfrist abgelaufen ist oder seine Zeile
   fehlt, legt ein Worker daraus dieselben Aufgaben an
   ([`LH-FA-03.a`](../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 5).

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

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-042` (Nachholen nach Ablauf der Frist, [`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |
| E2E | `E2E-002` (Neuberechnung, auch über Relationen) und `E2E-005` (Wiederanlauf ohne doppelte Wirkung) ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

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
