# Abdeckung als Befund (Opt-in), auch für Dateien ohne Importe

## Anwendungsfall

a-check nennt Dateien außerhalb jeder Schicht im Abdeckungs-Hinweis, ohne Wirkung auf den Exit-Code. Für ein Gate, das
„jeder Code liegt in einer Schicht“ zusagen will, reicht ein Hinweis nicht. Außerdem fehlt im Hinweis eine Datei, die
keine Importe hat: Sie gilt offenbar nicht als gescannt.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `tools/gen/src/main/kotlin/dev/example/tools/Gen.kt` mit `package dev.example.tools` und `object Gen`, ohne
Importe, außerhalb aller Schichten.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) gesamt: 0 Befund(e)          Exit 0
```

Kein Abdeckungs-Hinweis. Hat dieselbe Datei einen Import (etwa `dev.example.domain.Order`), meldet a-check
`wrong-direction: (ohne Schicht) -> domain` und den Hinweis. Eine schichtlose Datei ohne Importe bleibt also ganz
unsichtbar.

## Wunsch

- `coverage: fail` (Opt-in): Eine Datei der `languages`-Globs außerhalb jeder Schicht, nicht in `exclude` und nicht
  `composition_root`, ist ein Befund `layer-unassigned`, auch ohne Importe.
- Optional `resolution.<sprache>.strict: true`: ein Eintrag in `roots` ohne Treffer ist ein Befund.
- Optional für Mehrmodulprojekte: `modules: {marker: "build.gradle.kts"}`, und ein Verzeichnis mit Markerdatei, das in
  keiner Schicht liegt, ist ein Befund `module-undeclared`.
