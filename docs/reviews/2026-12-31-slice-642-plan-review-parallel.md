# Review-Report: slice-642 — 2026-12-31

**Review-Art:** Plan, unabhängiger Review des Parallelstarts von A nach slice-699.

**Gegenstand:** slice-642 §§1 bis 4, §4 von slice-799, slice-776 und slice-568 sowie die Folge in
wave-004-kern. Basis auf main ist `a49c6856ba03a388797b777d23da2dd094cb2b5c`.
Der geprüfte Planpatch hat den SHA-256-Wert
`b41a543b2d6a369cc3c25a7bd0a46999b2981ea3b6caef7febbf555f6eb85323`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-31

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-003, ARC-004 und ARC-019,
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) mit dem
  Nachweis der mittelbaren Lesung, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) zur Abnahme.
- SPEC-401 Nr. 4 a) (3), (4) und h), SPEC-461 Nr. 2 a) und b). Suchbegriffe waren
  `dependencyGraph`, `berechnetes Attribut`, `berechnete Attribute` und `in jeder Stufe`.
- Planreview und Nachschau zu slice-642 vom 25.12.2026. Die damalige Aufteilung verschob das
  Warten und die Speicherung des letzten Ausgangs in eigene Slices. A und B dieses Reviews
  bezeichnen die beiden Etappen des verbliebenen Lieferumfangs.
- `AGENTS.md` §§3, 4 und 6, `harness/README.md`, `.claude/agents/reviewer.md`,
  `.claude/commands/implement-slice.md`, `v7.0.0` · `regelwerk/modul-10-review-harness.md`
  §Drei Review-Arten, Parallelpläne §§3 und 4, Zweigdiffs und Arbeitsbaumstatus.
- `RuleStands.kt`, `RecalculationPreparation.kt`, `RuleChecker.kt`, `InMemory.kt`,
  `OriginalStateValues.kt` und die Zuordnung der Prozesslesungen.

## Findings

Keine Befunde zum Parallelstart von A.

### Freigabe und Grenzen

§4 dokumentiert die Bauentscheidung nach Angabe des Koordinators vom 25.12.2026 nach
slice-296 und slice-434. Beide sowie slice-617, slice-651, slice-633, slice-582,
slice-775 und slice-699 liegen auf der geprüften Basis in `done/`. Die Sperre von slice-806
ist ebenfalls erledigt. Der Patch ändert die zeitliche Aufteilung im freigegebenen Umfang.
Die beiden Lieferpunkte bleiben Urheber über alle Stufen und Signale der Neuberechnung.
W8 und W9 tragen die Rechtewirkung und die unveränderte Menge von N, W7 die Signale.

| Lauf | Geprüfte Abgrenzung |
|---|---|
| slice-567 | Die Übergabe der Worker betrifft unter anderem Prozesskern und Neuberechnungsläufer. 642 A ändert beide nicht. Die Kompositionen bleiben der gesonderten Übergabe vorbehalten. |
| slice-572 | B hält die Modulbindung und die Kompositionen. Die Nennung der Basiskomposition in 642 B begründet keinen Zugriff. |
| slice-799 | Die Ergänzung zu Nr. 3 erlaubt die spätere Nennung der Basiskomposition. Objektkomponente, Transaktionen und Testaufbauten bleiben unangetastet. |
| slice-791 | S1 und S2 sowie die späteren Importe, geprüften Speicher und Prozesslesungen sind frei von Änderungen aus 642 A. Die Sperre betrifft Anspruch und Änderung. |
| slice-776 | Die Ausnahme umfasst genau die neue Hauptdatei der Abfrage und die spätere Nennung des Prozesskerns. Die Sperren am Activity-Kontext bleiben wirksam. |
| slice-568 | Der eigene Unit-Fall am Neuberechnungsauftrag und der spätere Objektpfad bleiben getrennt. Die Ausnahme für Hauptcode umfasst allein die neue Abfrage. |
| slice-816 | Ausführung und Gruppierung des Embedded-Laufs bleiben bei 816. Der Neuberechnungsläufer in 642 B ist davon getrennt. Vor den späteren Läufen steht der Abgleich der Testauswahl. |

Die beiden neuen Kotlin-Pfade sind in den geprüften Zweigdiffs und Arbeitsbäumen einschließlich
der Prüfbäume frei. Ich fand keine konkurrierende Änderung an den drei verwendeten Verträgen.
Für die beiden gemeinsam bearbeiteten Sensoren beschränkt sich der Schreibumfang auf die eigenen
Fälle im Fall-Commit. Die geänderten Abgrenzungen auf main sind vor dem Anspruch und bei späteren
Übergaben auch mit bereits abgezweigten Plänen abzugleichen.

### Eigenständige Abfrage und Fallnachweis

A hat ein produktives, im Modul prüfbares Ergebnis. Die Abfrage liest mit der Transaktion des
Aufrufers die aktiven Stände des jeweiligen Mandanten. `LoadedStand.graph` enthält typisierte
Ein- und Ausgänge. `readDependencies` beginnt mit den Lesungen selbst und folgt den Eingängen
jedes erreichbaren Ausgangs bis zur vollständigen Menge. Die Beschränkung auf den Auslösertyp
erfolgt danach. Das ändert weder den Lader noch den Katalog oder die Prozessentscheidung.
Die Abfrage verwendet die vorhandene Vertrauensgrenze zum Katalog. Sie führt keine eigene
Aktivierung, Berechnung, Speicherung oder Rechteentscheidung ein.

| Zelle | Unabhängig abgeleiteter Vergleich |
|---|---|
| A1 | Aus `k` und `d` folgt zusätzlich nur `s`. Aus `d` folgt nichts weiter. Die unabhängige Berechnung darf kein `w` hinzufügen. |
| A2 | Die Kette von `k` über `m` nach `s` ergibt dieselbe Menge in einem Paket und in beiden Reihenfolgen der zwei Pakete. Ein einzelner Suchschritt oder ein einzelnes Paket genügt nicht. |
| A3 | Die typisierte Suche erreicht `T.s` über `F.m`. Nach der Projektion bleiben `k` und `s`. Weder `T.m` noch `T.w` gehören dazu. Der Fall erkennt zu frühes Filtern und Typverwechslungen. |
| A4 | Derselbe Lader muss nach Ablösung des aktiven Stands `w` statt `s` liefern. Im zweiten Mandanten kommt nur `d` zu `k` hinzu. Die Rückkehr zum ersten Mandanten hält den neuen Stand. |

`StubCatalog.activate` fügt Stände hinzu. Die ausdrücklich vorgesehene Ablösung in A4 ist
über die aktive Liste je Mandant möglich. Die eigentliche Typprüfung erfolgt beim Laden.
Die festen Sollmengen sind unabhängig von der Abfrage. Die geplanten Mutationen unterscheiden
fehlende, fremde und veraltete Eingänge. Das Testziel prüft den Fall auf beiden JDKs.

Die Rechtewirkung entsteht erst in B. Dafür bleiben die Zuordnung zum auslösenden Objekt,
Regelergebnisse und Befehlsfelder, die unveränderten Urheber von N sowie die Übergabe an die
Kompositionen zu prüfen. Die Modulgrenze und der Portvertrag bleiben vor der Entscheidung zu B
gesperrt. Die bisherigen Fälle zu W8 und W9 einschließlich der Lesung über einen weiteren
Eintrag und einen anderen Typ bleiben im Plan. W7 berührt in A keinen Worker.

### Nachweisgrenze

Der Planpatch ließ sich in einem separaten Archiv der betroffenen Dateien unverändert anwenden.
Keine eigenen Builds, Tests oder Mutationen. `make test` und die roten Gegenproben auf committetem
Stand stehen für A aus. Die Erzeugnisse bleiben in den Prüfkopien. B wiederholt die Nachweise
auf dem integrierten Stand. Vor Review und Abschluss gelten die zusätzlichen E2E-Läufe aus §2.
Das Planreview ist kein Nachweis der Laufzeiten, der Rechtewirkung oder der bestandenen Gates.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Planung, Welle, Berechtigung und Sperren der parallelen Arbeit | geprüft, ohne Befund |
| Engine, Regelprüfung und eigener Testaufbau für A | geprüft, ohne Befund |
| Abgrenzung des Prozessanschlusses und der gemeinsamen Nachweise | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. Der Plan für 642 A ist im beschriebenen Umfang freigegeben.

**Übergabe:** Vor dem Anspruch gelten die Übernahme der Abgrenzungen auf main und der dokumentierte
erneute Abgleich aus §4. Der Implementer wiederholt ihn im eigenen Zweig und Arbeitsbaum vor dem
ersten Code. Kein Teil von A geht vorab auf main. B wartet auf slice-572, slice-799, slice-567,
slice-791, slice-776 und slice-568 in `done/` auf main sowie die ausdrückliche Übergabe.
