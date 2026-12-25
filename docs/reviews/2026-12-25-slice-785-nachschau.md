# Review-Report: slice-785, Nachschau zum Vergleich offener Transaktionen — 2026-12-25

**Review-Art:** Code — Diff gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** allein `bf2c9ce26` auf dem Zweig `slice-785`: `AuftragssperrfolgeDurchstichTest`, der Absatz im Plan und
die Sensor-Beschreibung.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Plan slice-785, Abschnitt zu P7
- [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 2 f)
- `ArchiveTransport`, `Basiskomposition`, `PostgresConnectionPool`, `PostgresUnitOfWork`, `BetreibergebundenesZiel`,
  `Speicherziel`
- Protokoll und Testbericht des roten Laufs von `make e2e-embedded`

**Gefahren:** nichts, wie beauftragt. Alle Aussagen stammen aus dem Lesen von Code und vorhandenem Protokoll.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Die Matrix ist nicht nachgezogen. Der neue Fall trägt ein Tag zu `SPEC-441`; in den Quellen von `durchstich` stehen damit 27 solcher Fälle, die Matrix nennt 26 | `SPEC-545` | `docs/developer/spec-abdeckung.md` · 688 | ja — Tags gezählt; `make spec-abdeckung` | Abgeleitetes Dokument veraltet |
| N-2 | INFO | Nach Ablauf der Frist scheitert der Vergleich, ohne noch einmal zu lesen. Steht der Testprozess zwischen erster Abfrage und Fristprüfung mindestens fünf Sekunden still, wird er nach einer einzigen Beobachtung rot. Das ist sehr unwahrscheinlich | Stabilität des Tests | `AuftragssperrfolgeDurchstichTest.kt` · `noHeldTransaction` | ja — Lesen des Codes | Zufällig roter Test |

## Vorschlag

**N-1:** `make spec-abdeckung` nach dem letzten `make test` fahren und die Matrix mitcommitten.

**N-2,** nur wenn die Datei ohnehin geändert wird. Der Fall liest dann nach Ablauf der Frist immer noch einmal:

```kotlin
var held = openTransactions(name)
while (held.isNotEmpty()) {
    val last = System.nanoTime() >= deadline
    Thread.sleep(POLL)
    held = openTransactions(name).filterKeys(held::containsKey)
    if (last && held.isNotEmpty()) throw AssertionError("$name hält eine Transaktion: ${held.values}")
}
```

## Antworten

**1. Ursache: trägt.**

- `Basiskomposition` baut aus einem Vorrat ein `unitOfWork`; der Archivtransport und die Auftragsbearbeitung nutzen
  dasselbe. Alle Verbindungen tragen deshalb denselben Anwendungsnamen.
- Der Faden `archive-delivery` startet am Ende der Initialisierung. Er liest die Mandanten und führt je Mandant eigene
  Transaktionen. Der Fall baut die Komposition des Workers unmittelbar vor dem Lauf; beides trifft also zusammen.
- Der Faden des Workers scheidet aus. Der rote Lauf erreichte den Haltepunkt über `BetreibergebundenesZiel.readState`.
  Das liest die Bindung kurz davor in eigener Transaktion, und `PostgresUnitOfWork` weist eine zweite im selben Faden
  ab. Hätte der Worker eine gehalten, wäre der Aufruf nie am Haltepunkt angekommen.
- Das Protokoll nennt nur die Zahl 1, weder Prozess noch Abfrage. Der Faden selbst ist also erschlossen, nicht
  beobachtet; ein anderer Faden mit diesem Vorrat ist im Code nicht zu finden.

**2. Der Vergleich: trägt an allen drei Haltepunkten.**

- **Übersehen:** nein. Lesen, Schreiben und Antwort halten den Faden des Workers im Aufruf an. Eine von ihm gehaltene
  Transaktion ist vor der ersten Abfrage offen und behält Prozess und Beginn bis zum Ende des Haltepunkts. Eine neue
  kann der angehaltene Faden nicht beginnen. Eine Transaktion, in der noch keine Anweisung lief, sieht PostgreSQL nicht;
  sie hält dort auch keine Sperre.
- **Lange Transaktion des Archivfadens:** Rot würde es erst, wenn eine einzelne Transaktion fünf Sekunden dauert. Der
  Faden arbeitet je Mandant und höchstens 200 Einträge, das Archiv liegt im Speicher. Viele kurze Transaktionen
  hintereinander stören nicht, denn jede hat einen neuen Beginn.
- **Wiederverwendung der pid:** unschädlich, weil der Beginn mitverglichen wird.
- **Vergleich des Zeitpunkts:** Beide Abfragen liefern den Text der Datenbank mit denselben Einstellungen. Er ist
  über die Dauer der Transaktion fest und auf Mikrosekunden genau.
- **Rest:** N-2.

**3. Gegenprobe und Texte: echt und stimmig.**

- Die Gegenprobe öffnet eine wirkliche Verbindung unter dem Namen des Workers und hält ihre Transaktion. Sie ruft
  dieselbe Prüfung wie die Haltepunkte, verlangt Zustand und Abfrage in der Meldung und nach dem Commit das grüne Ende.
- Sie belegt die Prüfung, nicht den Weg des Workers bis zum Haltepunkt. Das sagt der Plan richtig: „für diesen Vergleich
  allein“. Eine echte Verletzung im Worker fällt schon früher auf, weil die Komposition den Zielaufruf abweist.
- KDoc, `@spec`, Plan und Sensor-Beschreibung stimmen mit dem Code überein.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Suppression, Wanduhr in Testquellen, Kommentare | geprüft, ohne Befund |
| Übrige Fälle der Klasse | durch den Commit nicht geändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Abgeleitetes Dokument veraltet · Zufällig roter Test

## Verdikt

**Merge-blockierend:** nein. N-1 gehört vor die Closure in den Stand, eine weitere Nachschau braucht es nicht. Dass der
Fall grün läuft, belegt erst der Lauf des Implementers.

**Übergabe:** an den Implementer für N-1. Dieser Report ist ein Lauf-Beleg.
