# Slice 304 – Eingabegröße beim Prüfen und Simulieren

**Befund des Architect.** Das verborgene optionale `blank` darf weder am Ausgangsobjekt noch an
einem lesbaren Pfadziel bestimmen, ob die Auswertung gelingt oder mit einem Budgetfehler endet.
Vorausgesetzt sind dieselben übrigen Eingaben und Rechte, keine weitere Regel, die `blank` liest,
und ausreichend hohe übrige Grenzen. Bei `DECIDE` mit `exists(code)` als Bedingung, einem lesbaren
Text `code` von 128 UTF-8-Bytes als einziger Werteingabe und `maxInputBytes = 128` muss die Regel
mit und ohne `blank` zutreffen. Die Simulation liefert jeweils den Trace mit `persisted = false`.
Die fachliche Aussage ist gleich. Die Kennung der Entscheidung darf je Aufruf wechseln.

## Tragende Stellen

- `spec/lastenheft.md` Z. 7283–7298 ([LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)) erfasst
  Auslesen über API und Fehler.
  Z. 1923–1926, 1950–1952 ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit))
  unterscheiden die Lesbarkeit von Objekt und Attribut.
  Z. 2285–2291
  ([LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)) und
  7376–7382 ([LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz)) verlangen die Simulation
  für Berechtigte.
- `spec/specification.md` Z. 1003–1010, 2911–2933, 2950–2967 (SPEC-025, SPEC-456 Nr. 3, 4 und 6)
  regeln Berechtigungen und Simulation. Nur die dort genannten Informationen dürfen trotz
  Einschränkung erkennbar bleiben. Der Wechsel zwischen Trace und Fehlercode verriete die
  Belegung eines ungelesenen Felds. Nr. 6 d) deckt das nicht. Siehe auch SPEC-126 Z. 5559–5566,
  SEC-79 Z. 15585, THR-048 Z. 19045 sowie [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md) Z. 75–80 und
  127–131.
- [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Z. 2444–2451
  und [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) Z. 7441–7453 in
  `spec/lastenheft.md` verlangen Abschluss
  an der Grenze und sicheren Abbruch darüber. SPEC-043 a)–c), f) Z. 3728–3740, 3760–3762,
  SPEC-047 Z. 9574, SPEC-174 Z. 9347, SPEC-460 Nr. 4, 10 und 11 Z. 10330–10340 und 10406–10421
  sowie SEC-05 Anm. 1–2 Z. 15653–15678 in `spec/specification.md` bestimmen die Größen und Fälle.
  Bei 129 UTF-8-Bytes allein aus `code` gilt in beiden Varianten `EVALUATION_BUDGET_EXCEEDED`
  mit `limit = maxInputBytes`. Ein gelesener Boolean trägt 1 Byte bei. Das Ergebnis von `exists`
  ist ein Ergebniswert mit eigener Wertgrenze. Siehe auch `spec/architecture.md` Z. 2034, 2383
  und [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) Z. 52–65.

## Eingabe je Regel

SPEC-186 Nr. 3 Z. 10258–10267 erfasst jedes gelesene Objekt. SPEC-027 Z. 2811–2814,
SPEC-461 Nr. 2 b) Z. 10488 und SPEC-460 Nr. 3 Z. 10301–10316 bestimmen die Lesungen aus
`attr` und dem Pfad je Regel. Jeder Weg zum selben Ziel trägt seinen Wert bei. Alle Argumente
zählen, auch in nicht gewählten Zweigen. Das Budget gilt je Regel an einem Objekt einschließlich
ihrer Pfade, bei ruhenden Relationen je Durchlauf (SPEC-340 Nr. 3 d) Z. 25805–25824).
Das Lesen von Gleichheitsformen ist ausdrücklich ausgenommen (SPEC-238 Nr. 1 f) Z. 29678–29684).

**Technische Ableitung für die Portbindung.** Der Engine je gelesenem Objekt die Werte zur
Verfügung stellen und anrechnen, welche die jeweilige Regel im betreffenden Stand benötigt.
Die Lesungen auf Pfaden und die Schritte für jedes gelesene Ziel bleiben erfasst (SPEC-172
Z. 9345). Eine Filterung erst am Ende der Auswertung kommt zu spät. Eine Regel über einen
geschützten Wert darf weder wegfallen noch mit einem fehlenden Ersatzwert ausgewertet werden.
Die Ausnahme bei selbst vorgegebenen Werten in Nr. 6 a) betrifft den Leserechtsnachweis.
Ein als Eingabe gelesener selbst vorgegebener Wert unterliegt weiter dem Budget.

Für Slice 304 ist folgende Konkretisierung konsistent. Die direkt gelesenen Namen gehen je
Regelauswertung einmal ein. Auf jedem erreichten Weg zählen am Endobjekt die über diesen Pfad
angeforderten Namen der Regel jeweils einmal. Mehrere Wege zum selben Objekt zählen separat,
jeweils mit den dort angeforderten Namen. Eine reine Zwischenstation ohne Wertlesung trägt
0 Byte bei, die Schritte und die Tiefe zählen weiter. Jede Berechnungsregel hat ihr eigenes
Eingabebudget. Die Folgeregel rechnet den von ihr gelesenen neu berechneten Wert als Eingabe an.

**Grenze des Wortlauts.** Eine allgemeine Formel für die Größe eines gelesenen Objekts,
insbesondere für alle zwar lesbaren, aber regelunabhängigen Nebenfelder und für wiederholte
Lesungen derselben Position, steht in SPEC-043 und SPEC-186 nicht. Die Beschränkung auf die
je Regel benötigten Werte ist die technische Ableitung für diese Bindung. Das Verbot der
Offenlegung bei verborgenen Nebenfeldern steht unabhängig davon fest. Daraus folgt keine
pauschale Änderung der Zählweise anderer Auswertungswege und keine Ablösung von
[ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md).

## Nicht bestimmbare Eingaben

- Lässt sich die Lesemenge einer ausgewerteten Regel nicht bestimmen oder fehlt ein gefordertes
  Leserecht (`HIDE`, `DENY`), endet der ganze Aufruf vor Auswertung mit `ACCESS_DENIED`, ohne
  Teilergebnis, Regelkennung, Abweisung oder Trace. Auch ein fehlender geschützter Wert erfordert
  das Recht, wenn die Regel seine Position liest. Bei neu bestimmten berechneten Attributen sind
  auch die Eingaben nach `dependencyGraph` zu prüfen. `FAILED` behält den jeweiligen Policyfehler,
  ein Ausfall der Datenhaltung seinen eigenen Fehler (SPEC-456 Nr. 4 und 6 a)–c)).
- Bei bekannter zulässiger Lesung ist ein nicht gesetzter Wert ein regulärer fehlender Wert.
  Ein gelesenes berechnetes Attribut mit `UndeterminedValue` führt bei `DECIDE` zu
  `EVALUATION_BASIS_DORMANT` (SPEC-460 Nr. 10, SPEC-340 Nr. 7 a) Z. 25869–25877).
  Bei Vorgabe dieses Markers in `change` gilt SPEC-456 Nr. 3 b). Ein bei der Auswertung
  fehlender vorbereiteter Pfad folgt SPEC-461 Nr. 6 Z. 10540–10546.

**Gegenproben für B1 und E4.** Am Ausgangsobjekt und an einem Pfadziel je die Varianten
`blank` fehlt, `blank = false`, `blank = true` bei 128 und 129 Bytes von `code` prüfen.
Die Mutation, die alle gespeicherten Werte eines Objekts addiert, scheitert an 128 Bytes.
Wer das Zielbudget auslässt, scheitert an 129 Bytes. Liest die Regel zusätzlich `blank`,
muss sie ohne Leserecht in allen Varianten bereits vor dem Budget abgewiesen werden.

Suchausdrücke im Gesamttext waren unter anderem `SPEC-186`, `SPEC-456`, `SPEC-043`,
`maxInputBytes`, `EVALUATION_BUDGET_EXCEEDED`, `EVALUATION_BASIS_DORMANT`, `Datenvolumen`,
`Eingabegröße`, `jedes gelesene Objekt`, `validate`, `evaluate`, `SEC-79` und `THR-048`.
Die angegebenen Zeilen beziehen sich auf die jeweilige Datei. Rein lesende Prüfung am Plan
von Slice 304, keine Änderung am Repository und kein Build- oder Testergebnis.
