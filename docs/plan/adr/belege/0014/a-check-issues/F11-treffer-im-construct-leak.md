# `construct-leak` nennt den getroffenen Text, nicht nur das Muster

## Anwendungsfall

Ein `constructs`-Muster als Regex trifft verschiedene Texte. Für die Auswertung (welche Klasse, welches Paket) braucht
man den konkreten Treffer. Die Meldung nennt heute nur das Muster.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `constructs: [{pattern: 'java\.sql\.[A-Za-z]+', match: regex, adapter: persistence}]`, und
`domain/.../Row.kt` schreibt `fun read(rs: java.sql.ResultSet)`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
domain/src/main/kotlin/dev/example/domain/Row.kt:4: construct-leak: Konstrukt java\.sql\.[A-Za-z]+ außerhalb persistence          Exit 1
```

## Wunsch

`construct-leak: <muster>: <treffer>` (hier `java.sql.ResultSet`), bzw. ein eigenes Feld im Bericht aus F01.
