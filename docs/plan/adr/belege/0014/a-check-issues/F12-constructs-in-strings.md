# `constructs` trifft auch String-Literale (Opt-in zum Ausnehmen)

## Anwendungsfall

Ein `constructs`-Muster verbietet einen Rohtext außerhalb einer Zone, etwa voll qualifizierte Namen einer
Infrastruktur-Bibliothek. Kommentare nimmt a-check dabei aus, String-Literale nicht. Eine Fehlermeldung oder ein
Dokumentationstext, der den Namen nennt, wird so zum Befund. Wer das umgeht, schwächt das Muster.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `constructs: [{pattern: 'java\.sql\.[A-Za-z]+', match: regex, adapter: persistence}]`, und
`domain/.../Hinweis.kt` enthält einen Kommentar `// java.sql.Connection im Kommentar` und die Zeile
`val text = "Bitte nicht java.sql.Connection verwenden"`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
domain/src/main/kotlin/dev/example/domain/Hinweis.kt:5: construct-leak: Konstrukt java\.sql\.[A-Za-z]+ außerhalb persistence          Exit 1
```

Zeile 4 (Kommentar) meldet nicht, Zeile 5 (String) meldet.

## Wunsch

Je `constructs`-Eintrag ein Schalter, etwa `strings: ignore`, der Treffer innerhalb von String-Literalen ausnimmt, wie
heute Kommentare. Ohne den Schalter bleibt das Verhalten wie heute. Was die Heuristik dabei nicht sicher erkennt
(Rohstrings, Templates), erscheint im Grenz-Hinweis.
