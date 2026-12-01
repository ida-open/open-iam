# Kanten aus Build-Dateien (Gradle `project(...)`, Koordinaten) als Schichtkanten prüfen

## Anwendungsfall

In einem Gradle-Mehrmodulprojekt ist die verbotene Kante oft zuerst eine Zeile in `build.gradle.kts`
(`implementation(project(":adapters:persistence"))` im Domänenmodul). Der Import folgt später oder nie (Reflexion,
Dienstsuche, Laufzeit-Klassenpfad). `shapes` prüft die Build-Datei gegen eine Sollform, das trifft die Kante als
`shape-unlisted`. Die Meldung nennt dann aber den ganzen `dependencies`-Block, die Erlaubnis muss je Modul als Regex
wiederholt werden, und `edges` bzw. `tech` gelten dafür nicht.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `domain/build.gradle.kts` bekommt `dependencies { implementation(project(":adapters:persistence")) }`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) gesamt: 0 Befund(e)          Exit 0
```

Ohne `shapes`. Mit `shapes` (`allow-statements`) meldet a-check `shape-unlisted` für den ganzen `dependencies`-Block.

## Wunsch

- Ein Block `build_edges: {dialect: gradle-kotlin, files: [...], modules: {":adapters:persistence":
  "adapters/persistence"}}`: jede erkannte Projektkante läuft durch dieselben `edges` und Rollenregeln wie ein Import,
  Maven-Koordinaten durch `tech`.
- Die Meldung nennt die einzelne Kante, nicht den Block.
- Was in der Datei nicht als Kante erkannt wird, bleibt mit `shapes` prüfbar (Kombination statt Ersatz). Die Grenze
  „was ein Plugin selbst einträgt, sieht a-check nicht“ bleibt bestehen und sollte im Hinweis stehen.
