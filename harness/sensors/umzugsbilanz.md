# `make umzugsbilanz` — weist einen Testfall ab, der gegenüber der Basis ohne Bilanz wegfällt oder umzieht

## Vertrag

Rot heißt: Ein Testfall steht in der Basis an einem Ort `<projekt>/src/<satz>` und fehlt dort im Arbeitsbaum, und
kein Slice-Plan, der sich zwischen Basis und Arbeitsbaum ändert, führt ihn in §3 in einer Tabelle unter
`### Fall → Ziel` mit auflösendem Ziel und auflösendem Rest (Exit 1). Ein Fall ist eine Methode mit `@Test`,
`@TestFactory` oder `@ParameterizedTest` in Kotlin oder Java, seine Kennung der einfache Name der umgebenden Klasse und
der Methodenname. Basis ist auf einem Zweig der gemeinsame Vorfahr mit `main` (ohne lokalen `main` mit `origin/main`),
auf `main` selbst der Vorgänger von `HEAD`. Exit 2 heißt ungültiger Prüfaufbau oder Werkzeugfehler, nie grün: keine
Referenz, kein gemeinsamer Vorfahr, ein flacher Klon ohne Basis, eine Fall-Annotation ohne erkennbare Methode oder
ohne umgebende Klasse, eine Klasse unter `@Nested`, eine abweichende Selbstprobe der Erkennung oder ein `git`, das
scheitert, ein Objekt nicht lesen kann oder auf `--is-shallow-repository` nicht mit `true` oder `false` antwortet.
Basis, Fall und Ort, Form der Tabelle, Hinweise, Exit und Bericht legt
[`SPEC-544`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 11 fest; Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; Entscheidung
[ADR-0109](../../docs/plan/adr/0109-umzugsbilanz-als-gate.md).

`make umzugsbilanz` steht in `make gates` und fährt keinen Test; es liest Quelltext und git, ohne Netz.

## Die Tabelle im Plan

Ein Slice, der einen Fall entfernt oder in einen anderen Quellsatz verlegt, schreibt in §3 seines Plans:

```markdown
### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `AlterTest` „prüft den Entzug“ | `NeuerTest` „prüft den Entzug“ | `NeuerTest` „schreibt das Audit“ · [slice-<n>](../open/slice-<n>-<titel>.md) |
| `AlterTest` „prüft die Abweisung“ | `NeuerTest` „prüft die Abweisung“ | Ziel hält alles |
| `AlterTest` „prüft den Altpfad“ | Gegenstand entfällt: [ADR-<nnnn>](../../adr/<nnnn>-<titel>.md) | — |
```

Das Ziel ist genau eine Angabe: eine Testmethode im Arbeitsbaum, ein Link auf einen Plan in `open/`, `next/` oder
`in-progress/`, dessen §3 die Zelle `Fall` wortgleich nennt, oder ein Link auf die Entscheidung, die den Gegenstand
aufhebt. Der Plan der Zeile selbst ist kein Träger, weder im Ziel noch im Rest (`traeger-selbst`). Der Rest nennt, was
der alte Fall außer dem Ziel prüfte, in denselben zwei ersten Formen, durch `·` getrennt. Leer, „hält keiner“ und
„kein Fall“ sind Befunde. Die Gründe gibt `bash tools/repo/umzugsbilanz.sh --gruende` aus.

## Grenze — was das Grün nicht abdeckt

1. **Bedeutung der Bilanz** — Ob der Rest den Inhalt des alten Falls hält, ob `Ziel hält alles` und *Gegenstand
   entfällt* stimmen und ob ein Träger den Fall nach seiner Abgrenzung aufnehmen kann, hält das Review. Jede Zeile mit
   einer der beiden festen Aussagen steht als Hinweis im Bericht, auch bei Exit 0. Ob der Träger den Fall später hält,
   prüft die Verifikation des Trägers. Permanent: eine Bedeutungsfrage.
2. **Ein Fall verliert seine Prüfung, ohne wegzufallen** (geleerter Rumpf, gelockerte Assertion) — unsichtbar; die
   Mutationsprobe je Umzug nach dessen DoD hält das. Permanent.
3. **Erkennung über Text** — Andere Annotationen (`@RepeatedTest`, `@TestTemplate`), andere Sprachen und dynamisch
   erzeugte Fälle erkennt das Gate nicht. Zwei Klassen gleichen einfachen Namens am selben Ort zählen als eine: Fällt
   die Methode in einer weg und bleibt sie in der anderen, sieht das Gate keinen Wegfall. Eine Methode ohne
   Fall-Annotation kennt es allein aus Dateien mit einer Fall-Annotation; ein Ziel, das auf eine Methode in einer
   anderen Datei zeigt, heißt `testmethode-fehlt`, nicht `testmethode-ohne-annotation`, beides rot. Heilbar mit einer
   Folge-Entscheidung.
4. **Basis** — Ein Umzug in mehreren direkten Commits auf `main` prüft je Commit allein dessen Vorgänger. Liegt der
   lokale `main` hinter dem Stand, von dem der Zweig abging, ist der gemeinsame Vorfahr älter: Der Diff trägt fremde
   Umzüge mit und kann deshalb rot werden, und ein Fall, der nach dem alten `main` hinzukam und auf dem Zweig wieder
   wegfällt, steht nicht in der Basis und bleibt unbemerkt. Ein aktueller `main` behebt beides.
5. **Zeilen ohne Bilanzpflicht** — Eine Zeile wird allein geprüft, wenn ihre Zelle `Fall` eine Kennung nennt, die
   gegenüber der Basis fehlt; jede andere Zeile trägt höchstens ihren Hinweis.
6. **Beispielbäume anderer Gates** — Gelesen werden alle Dateien `*.kt` und `*.java` unter einem Verzeichnis `src/`,
   auch die Beispiele anderer Gates wie `tools/repo/solid/fixtures/beispiel/src/`: Trägt ein solches Beispiel eine
   Fall-Annotation, ist sein Wegfall bilanzpflichtig, und eine Klasse unter `@Nested` oder eine Annotation ohne
   Methode dort endet mit Exit 2.

**Wie groß der Ausschnitt ist, sagt der Lauf:** Die letzte Zeile nennt die Zahl der Fälle in Basis und Arbeitsbaum, der
bilanzpflichtigen Paare, der Befunde und der Hinweise. Sie macht eine Aussage über die erkannten Fälle, nicht über alle
Tests des Repos.

## Ausgabe und Ausgänge

Je Befund eine Zeile `pfad: fall: grund` auf stdout, darunter eingerückt die Erläuterung; `pfad` ist bei einer
fehlenden Zeile die Datei der Basis, bei einer Zeile des Plans der Plan, bei einem Befund des Aufbaus die Datei oder
`-`. Hinweise und die Summe beginnen mit `umzugsbilanz:`. Bericht unter `build/reports/umzugsbilanz/`
([`SPEC-081`](../../spec/specification.md#spec-081--ci-gates-und-reports)): `umzugsbilanz.json` mit `gate`, `status`,
`referenz`, `basis`, `befunde[]`, `hinweise[]` und `bilanz[]` je bilanzpflichtigem Paar, und `umzugsbilanz.xml`
(JUnit, je Paar ein Fall, je Befund des Aufbaus ein Fehler).

| Exit | Bedeutung |
|---|---|
| 0 | Jedes bilanzpflichtige Paar hat eine Zeile ohne Befund, oder es gibt keines; Hinweise möglich |
| 1 | Mindestens ein Befund (`grund` mit Exit 1 in `--gruende`) |
| 2 | Ungültiger Aufbau oder Werkzeugfehler; eine unlesbare Stelle im Quelltext steht neben den Befunden der Bilanz, ohne Basis oder mit abweichender Selbstprobe endet der Lauf vor ihr |

## Beispiele

`make umzugsbilanz-fixtures` ist der Fixture-Satz `fixtures-umzugsbilanz`
([`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6): Je Beispiel aus
`tools/repo/umzugsbilanz/fixtures/beispiele.sh` baut `tools/repo/umzugsbilanz-fixtures.sh` ein gestelltes
git-Repository in einem Wegwerfverzeichnis und fährt das Gate darin. Verglichen werden Exit, die genaue Menge der
Befundzeilen, genannte Zeilen der Ausgabe sowie JSON und XML; jeder Grund aus `--gruende` hat ein rotes Beispiel, das
ihn erwartet, sonst ist der Satz rot. Die Beispiele decken den Zustandsraum von Basis, Fall, Tabelle, Ziel und Rest,
den Lauf aus einem Unterverzeichnis, ein `git`, das ein Objekt der Basis nicht lesen kann, und ein `git` ohne
`--is-shallow-repository`. Ein passender Stempel wird
übernommen.

## Bindung

[ADR-0109](../../docs/plan/adr/0109-umzugsbilanz-als-gate.md), für den Stempel
[ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md);
[`SPEC-544`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 11,
[`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6.
