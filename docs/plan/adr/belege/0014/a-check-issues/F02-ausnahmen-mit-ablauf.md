# Ausnahmen als Vertrag: ID, Owner, Begründung, Ablaufdatum

## Anwendungsfall

Ein Team nimmt einen Verstoß bewusst und befristet hin, etwa einen Import, der bis zu einem Umbau bleiben darf. Heute
geht das mit `edges` (Sonderkante), `markers.ignore_symbols` oder `exclude`. Keiner dieser Wege hat ein Ablaufdatum,
einen Owner oder eine Begründung, und der gedeckte Befund verschwindet aus der Ausgabe. Eine vergessene Ausnahme gilt
für immer und still.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: ein Block `exceptions:` mit `{id: EX-1, rule: app-impurity, scope: "app/**", expires: 2027-01-31}`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) a-check: /src/.a-check.yml: yaml: unmarshal errors:
  line 24: field exceptions not found in type config.yamlConfig          Exit 2
```

## Wunsch

- Ein Block `exceptions:` mit je Eintrag `id`, `rule`, `scope` (Glob, optional `symbol`), `owner`, `reason`,
  `approved_by`, `expires` (Datum), optional `ref`.
- Ein gedeckter Befund bleibt sichtbar, als „gedeckt durch EX-1“, und zählt nicht für den Exit-Code.
- Eine abgelaufene Ausnahme ist ein Befund (`exception-expired`), eine ohne Treffer ebenso (`exception-unused`, oder
  wie `shape-unused` mit `unused: fail`). Eine unvollständige ist Exit 2.
- Optional: verbotene Kombinationen (`exceptions_forbidden: [{rule, layer}]`), etwa keine Ausnahme vom Tech-Verbot im
  Kern.
- Für reproduzierbare Läufe ein `--today YYYY-MM-DD`, das das Datum für den Vergleich mit `expires` festlegt.
