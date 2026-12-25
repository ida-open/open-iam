# Review-Report: SPEC-043 und SPEC-388 — Grenzen der Auswertung

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-290-grenzen.patch` (SHA-256 `261ea582…`) auf `c37425f98`; Bau in slice-290
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Planreview zu slice-290; SPEC-004, SPEC-006, SPEC-124, SPEC-127, SPEC-128, SPEC-384 Nr. 3, SPEC-386, SPEC-388,
  SPEC-401 Nr. 4, SPEC-404, SPEC-428 Nr. 3 a), SPEC-460, SPEC-648; `Evaluator.kt`,
  `RecalculationPreparation.kt`, `ModelRightsChangeGuard.kt`.
- [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g);
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md).

**Nicht gefahren:** Tests, `make gates`, d-check. `git apply --check` gegen `main` gelingt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Satz „Bis der Wert wieder erhöht … ist, scheitert damit …“ sagt dem Betreiber, danach laufe alles weiter. Das stimmt für Mutationen, nicht für Hintergrundarbeit. Aufträge der Neuberechnung stehen nach den Versuchen in `QUARANTINED` und warten auf eine Wiederaufnahme; bis dahin bleibt der alte Wert. Eine Prozessinstanz endet in `FAILED`, und das ist endgültig: Ein Entzug, den sie bewirken sollte, kann dauerhaft ausbleiben. | SPEC-004 e) und f); SPEC-124; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | SPEC-043 e) (1) | ja, Unit | Folge verschwiegen |
| F-2 | MEDIUM | (3) nimmt allein das Berechtigungsmodell aus. Das Entscheidungsmodell (`decisionModel`) benutzt dieselben Ausdrücke, seine `Rule` heißt ebenso „Regel“, und seine Grenzen sind die der Policy. Nach dem Text gälte für seine Übergabe der eingestellte Wert, und offen bliebe, ob ein gesenkter Wert seine Auswertung abbricht und mit welchem Code. | SPEC-648 Nr. 1 a) und Nr. 3 | SPEC-043 e) (3); SPEC-460 Nr. 11 | ja, Unit | Fall fehlt |
| F-3 | LOW | Die `WARN`-Zeile ist nicht eindeutig prüfbar. „Einen Logeintrag“ und das Feld `rule_id` bzw. `step_id` passen nicht zusammen, wenn ein Stand mehrere zu tiefe Ausdrücke hat. „Instanz“ heißt in der Spezifikation auch Prozessinstanz. | SPEC-128 | SPEC-043 e) (2) | ja, Stand mit zwei tiefen Regeln | Mehrdeutig |
| F-4 | LOW | SPEC-648 Nr. 7 sagt zur selben Vorschau zweierlei: Nach e) gilt ein nicht bestimmbarer Wert als offen, nach d) ist eine überschrittene Grenze `POLICY_LIMIT_EXCEEDED`. SPEC-388 verlangt jetzt `POLICY_UNAVAILABLE`. Wer allein SPEC-648 liest, baut es anders. | SPEC-388 Nr. 1 d) | SPEC-648 Nr. 7 e) | ja, Unit | Zwei Stellen |

**Wortlaut zu F-1**, am Ende von SPEC-043 e) (1) anfügen:

> Danach läuft Hintergrundarbeit nicht von selbst weiter: Ein Auftrag in `QUARANTINED` braucht die Wiederaufnahme
> (SPEC-004 f)), bis dahin bleibt der bisherige Wert, und die Neuberechnung steht aus. Eine Prozessinstanz in `FAILED`
> bleibt beendet; ein Entzug, den sie bewirken sollte, kann ausbleiben (SPEC-124, SPEC-401 Nr. 4). Die
> Betriebsdokumentation nennt beides beim Senken.

**Wortlaut zu F-2**, SPEC-043 e) (3) ersetzen:

> - (3) Für die Ausdrücke eines Berechtigungsmodells und eines Entscheidungsmodells gilt bei Übergabe, Laden und
>   Auswertung allein `MAX_EXPRESSION_DEPTH` (SPEC-384 Nr. 3, SPEC-648 Nr. 1 a)).

In SPEC-460 Nr. 11 „bei einem Berechtigungsmodell eine über“ ersetzen:

> bei einem Berechtigungs- oder Entscheidungsmodell eine über

**Wortlaut zu F-3**, SPEC-043 e) (2) ersetzen:

> - (2) Lädt ein Replikat einen solchen Stand zum ersten Mal seit seinem Start, schreibt es je Regel und je Schritt mit
>   einem Ausdruck über dem eingestellten Wert einen Logeintrag der Stufe `WARN` mit den Feldern nach SPEC-128; `depth`
>   nennt den tiefsten. Er nennt keinen Ausdruck und keinen Wert.

**Wortlaut zu F-4**, in SPEC-648 Nr. 7 e) nach „gilt nach der Änderung als offen“ einfügen:

> ; endet die Vorschau mit `TimedOut`, ist das Ergebnis `POLICY_UNAVAILABLE` (SPEC-388 Nr. 1 d))

## Antworten auf die Schwerpunkte

- **Senken von `maxDepth`:** sicher. Eine nicht auswertbare Validierung weist die Mutation ab. In der Vorschau zählt der
  bisherige Wert. Den neuen schreibt erst eine gelungene Berechnung, und sie prüft die Vorteile erneut mit allen
  Urhebern.
- **`TimedOut`:** richtig und besser als mein Vorschlag, weil die Variante den Aufrufer zur Behandlung zwingt und die
  bis dahin ausgewerteten Stände für das Audit erhält. Beim Zurückschreiben wiederholt die Neuberechnung ohne gezählten
  Versuch; sichtbar über `blf.recalculation.deferred` und Logeintrag (SPEC-004 h)).
- **Suche nach betroffenen Objekten:** richtig. Mit dem eingestellten Wert entstünden zu einem längeren Pfad keine
  Aufträge, und der Wert veraltete still. Mit dem festen Höchstwert entsteht der Auftrag und scheitert sichtbar.
- **`INSTALLATION_CONFIGURATION_INVALID`:** passt zu SPEC-428 Nr. 3 a) und zu den übrigen Einstellungen.
- **`WARN`-Zeile:** Sie nennt den eigenen Mandanten und Kennungen, weder Ausdruck noch Wert. Kein Befund zur
  Vertraulichkeit.
- **SEC-05 (b):** herstellbar. Jeder Auftrag schreibt eine Ebene mehr; der Auftrag, der die elfte rechnet, scheitert
  ganz, und die Ebenen 1 bis 10 stehen schon. Mit 4 MiB liegt die Eingabe von 2047 KiB unter der Grenze.
- **Kein Kurzschluss:** Weil jedes Argument ausgewertet wird (SPEC-460 Nr. 10 b)), bricht ein zu tiefer Ausdruck auch
  dann ab, wenn die Tiefe im nicht gewählten Zweig liegt.
- **Lastenheft und [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md):** kein Widerspruch.

## Nachtrag an slice-290

Die Dateitabelle nennt wegen `TimedOut` zusätzlich `CalculatedValuePreview.kt` und `signaturstand.txt` (`blf-api`),
`ModelRightsChangeGuard.kt` und `MutationModelComparison.kt` (`blf-policy`), `CalculatedValuePreviewContract.kt` und
`MemoryPreview.kt` (Testkit und Double). Die Sicht bleibt unverändert, sie nennt die Ergebnisformen nicht.

## Summary

HIGH 0 · MEDIUM 2 · LOW 2 · INFO 0

## Verdikt

**Frei: nein, erst mit F-1 und F-2.** Mit den Wortlauten oben frei, ohne weitere Nachschau.
