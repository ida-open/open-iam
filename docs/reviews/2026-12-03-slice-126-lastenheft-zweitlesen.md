# Zweitlesen Lastenheft 0.95.0 (Zweig slice-126, f5a4db32 und 3a913760)

**Rolle:** Zweitleser w3, gleiche Maschine, anderer Kontext. **Zählung:** 0 HIGH, 4 MEDIUM, 4 LOW, 3 INFO.
**Nicht gefahren:** `make docs-check-host` auf dem Zweig.

# Zweitlesen slice-126: Lastenheft 0.94.0 -> 0.95.0 (origin/slice-126, Stand fbc0068b)

Gelesen: `spec/lastenheft.md` (Zeilen nach dem Zweig), Slice-Plan, Roadmap-Zeile, vier Commits.
Zählung: HIGH 0 · MEDIUM 4 · LOW 4 · INFO 3.

Prüfpunkt (1) Wortlaut: die drei Sätze stimmen wörtlich mit den Vorschlägen aus Slice §1 überein; nichts
Zusätzliches, nichts Fehlendes. Prüfpunkt (3): Version 0.95.0, Historie vierzellig wie die Vorgänger, Datum
unverändert 2026-12-03, geänderte Textzeilen ≤120, Decken-Regel eingehalten (keine ADR, kein Slice, keine Welle,
keine SPEC/ARC, kein Hash im Lastenheft).

## MEDIUM

### M-1 [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): „kein neuer Wert wird geschrieben“
widerspricht dem neuen Satz im selben Absatz
- Fundstelle: `spec/lastenheft.md:4934-4935` (Boundary „Entzug ohne Erlaubnis“) ·
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), Gegenstück
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (Zeilen 686, 730).
- Befund: Der Absatz sagt „kein neuer Wert wird geschrieben“ und gleich danach, das System „ersetzt“ einen Wert, also
  schreibt es einen Nachfolger. Die Zeile 730 in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) trägt
dieselbe Formel („kein neuer Wert ist geschrieben“)
  in einem anderen Fall; dort ist „neuer Wert“ das neue Recht. Die Lesart („kein neues Recht“) steht nur in der
  Slice-Frage LF-126-1, nicht im Lastenheft.
- Fehlerszenario: Eine Umsetzung liest „kein neuer Wert“ wörtlich und ersetzt in einem Ziel ohne Teiländerung nie.
  Der Wert eines Entzugs bleibt im Ziel stehen, obwohl „wirkt jeder Entzug im Ziel“ zugesagt ist; zwei Umsetzungen
  verhalten sich verschieden. Wird die wörtliche Lesart vom Operator bestätigt, ist das HIGH (stiller Ausfall eines
  Entzugs). Kein Abwärtsstufen wegen der offenen Frage: Eine Frage im Slice hebt den Widerspruch im Text nicht auf.
- Verifizierbar: nein (Lesart).

### M-2 [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): neuer Satz hat keinen Fall; die Boundary
prüft die Reihenfolge nicht
- Fundstelle: `spec/lastenheft.md:4930-4935`.
- Befund: „Gegeben“ nennt kein Ziel, das einen Wert nicht ohne Nachfolger entfernt, und „Dann“ nennt weder die
  Reihenfolge („erst, wenn die übrigen Entzüge ausgeführt sind“) noch den Fall eines gescheiterten anderen Entzugs
  (Wert bleibt, nach [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) Zeile 686). „Dann: wirkt jeder
  Entzug im Ziel“ bleibt für diesen Fall unvereinbar mit „bleibt der bisherige Wert bestehen“.
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) hat
  ein Kriterium zum abgewiesenen Entzug (Zeile 733), aber keines zu dieser Reihenfolge.
- Fehlerszenario: Ein Ziel ersetzt den Wert vor einem weiteren Entzug, der danach scheitert; der Wert ist weg, der
  Auftrag gilt als fehlgeschlagen, und kein Kriterium des Lastenhefts wird rot.
- Verifizierbar: nein.

### M-3 [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g): Ausnahme der Fehlerkennung steht
gegen die Kriterien und gegen den Offenlegungs-Satz
- Fundstelle: `spec/lastenheft.md:5017` gegen `5044` („Negative (Offenlegung)“) und `5046` („Negative (Mandant)“) ·
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- Befund: Die beiden Kriterien sagen ohne Ausnahme „verhält sich wie ein nicht vorhandenes Ziel“; g) sagt jetzt
  „ausgenommen die Fehlerkennung nach [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)“. Kein
Kriterium prüft die Ausnahme (nicht lesbares Ziel plus
  überschrittene Grenze). Die Ausnahme ist nicht auf Fälle begrenzt, in denen die Grenze unabhängig vom Ziel greift
  (nicht auswertbare Policy) und lässt auch eine zielabhängige Grenze (Tiefe, Aufwand) zu.
- Fehlerszenario: Ein Aufrufer fragt nach einem fremden Objekt, dessen Beziehungsgraph tief ist: er bekommt die
  Fehlerkennung der Grenze, bei einer nicht vorhandenen Kennung dagegen „nicht gefunden“. Er erkennt Existenz und
  Form eines Objekts, das er nicht lesen darf, und der Mandant-B-Fall (Zeile 5046) wäre davon nicht ausgenommen.
- Verifizierbar: nein.

### M-4 [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h): neue Grenze ohne Kriterium,
„abgewiesen“ und „Zahl“ nicht festgelegt
- Fundstelle: `spec/lastenheft.md:2231` und `2238` ·
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h).
- Befund: (a) Das Lastenheft sagt „höchstens eine festgelegte Zahl“ (2231), nicht, dass ein Aufruf darüber abgewiesen
  wird; die neue Zeile setzt die Abweisung voraus. „Entfernt höchstens“ lässt auch ein Abschneiden zu; dann hat der
  Satz keinen Anwendungsfall. (b) „Mehr als die festgelegte Zahl“ nennt den Gegenstand nicht (Verweise; die
  Historie ergänzt „von Verweisen“, der Text nicht). (c) Kein Kriterium (Happy/Boundary/Negative) prüft die Zahl, die
  Abweisung oder das Audit darüber; „Boundary (Audit des Entfernens)“ (Zeile 2299) kennt den Fall nicht. (d) Der
  Vorrang gegenüber „auch bei einem Aufruf ohne Berechtigung“ (Zeile 2233-2234) ist offen: „seine Einträge“ nimmt
  „auf wessen Verweise“ und „Attribute“ nicht aus.
- Fehlerszenario: Eine Umsetzung schneidet bei der Zahl ab und entfernt; eine zweite weist ab und lässt Einträge weg;
  eine dritte lässt auch „auf wessen Verweise“ weg. Alle drei lesen den Text; kein Kriterium unterscheidet sie.
- Verifizierbar: nein.

## LOW

### L-1 Historie 0.95.0 beschreibt die Änderung an
[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) als neues Verhalten
- Fundstelle: `spec/lastenheft.md:6563` (Zelle „Änderung“).
- Befund: „eine Abfrage zu einem nicht lesbaren Objekt verhält sich wie eine zu einem nicht vorhandenen Ziel“ stand
  schon; neu ist nur die Ausnahme. Das Protokoll liest sich, als wäre der Grundsatz neu.
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).

### L-2 Historie nennt „von Verweisen“, der Text nicht
- Fundstelle: `spec/lastenheft.md:6563` gegen `2238`. Das Protokoll präzisiert, was der Text offenlässt (siehe M-4 b).

### L-3 Slice-§1 nennt als Stand „Draft 0.93.0“
- Fundstelle: Slice-Datei, §1 Ziel, „Änderung des Lastenhefts (Draft 0.93.0)“. Der Stand vor der Änderung war 0.94.0
  (§4 sagt es richtig).

### L-4 Freigabe von Liefer-Punkt 3 kommt vom Koordinator, nicht vom Operator
- Fundstelle: Slice-Datei §4 „Entscheidung“ („durch die Freigabe des Slice abgedeckt (Anweisung des Koordinators“)
  gegen §1 Punkt 3 („Der Operator entscheidet“) und DoD („Wortlaut der Freigabe“).
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen). Die ausdrückliche Freigabe des Operators
  für die Ausnahme fehlt in der Akte; Commit 3a913760 nennt keine (f5a4db32 nennt sie für die anderen zwei).

## INFO

- I-1 Slice-DoD „N-L-2 ... er widerspricht [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) nicht“ ist
  abgehakt, §6 (LF-126-1) hält denselben Absatz weiter
  für widersprüchlich. Die DoD-Zeile sagt mehr zu, als §6 trägt: Zuständig ist der Verifier (DoD), nicht dieser Lauf.
- I-2 `spec/lastenheft.md:2238-2239`: Die Zeile nach dem neuen Satz bricht kurz um (Zeile 2239 hat ~100 Zeichen,
  danach ~118); Absatz nicht neu umbrochen. Kein Verstoß gegen ≤120.
- I-3 Kennungen im Lastenheft stehen im Fließtext ohne Link (wie im Bestand); die Prüfung „verlinkt“ trifft sie
  nicht. Der Slice-Plan verlinkt jede LH-Kennung.

## geprüft, ohne Befund
- `spec/lastenheft.md` Kopf (Version, Datum), Decken-Regel in allen drei geänderten Stellen, Zeilenlänge der drei
  geänderten Textstellen, §1 Kurzfassung (Zeilen 14-60: nennt nur
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)/51 in der Aufzählung, widerspricht nicht),
  Glossar (Berechtigungsabfrage, Policy: kein Satz zu Ersetzen, Audit-Grenze oder Fehlerkennung).
- Roadmap-Drift-Log (Zeile LF-126-1): Umplanung/Frage, keine Schließung; entspricht dem Muster von LF-128-1.
- Slice-Plan §3/§4/§5: konsistent mit der Änderung; Folge-Commits mit LH-Kennung im Commit.

