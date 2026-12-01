# Importziel auflösen, wenn der Schicht-Glob `**` in der Mitte hat

## Anwendungsfall

Eine Schicht liegt als Paket innerhalb eines Moduls, an wechselnder Tiefe: `app/**/internal/**`. Als Quelle einer Kante
funktioniert das, als Ziel nicht. Ein Import in diese Schicht wird keiner Schicht zugeordnet und gilt als repo-extern.
Das Handbuch nennt das als Grenze (§3.4). Ein literaler Glob löst das Ziel auf, setzt aber einen festen Paketpfad
voraus.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: Schicht `app-internal: {globs: ["app/**/internal/**"], role: domain}`, Datei
`app/.../internal/Secret.kt`, und `adapters/persistence/.../Peek.kt` importiert `dev.example.app.internal.Secret`. Die
Kante `persistence → app-internal` ist nicht erlaubt.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) gesamt: 0 Befund(e)          Exit 0
```

Mit dem literalen Glob `app/src/main/kotlin/dev/example/app/internal/**`:

```text
adapters/persistence/.../Peek.kt:3: wrong-direction: persistence -> app-internal (dev.example.app.internal.Secret)          Exit 1
```

## Wunsch

Die Zielschicht aus dem real aufgelösten Dateipfad bestimmen, gegen alle Globs, auch solche mit `**` in der Mitte. Die
dateibewusste Auflösung über `roots` gibt es schon (Handbuch §4); sie müsste den gefundenen Pfad nur gegen die Globs
halten.
