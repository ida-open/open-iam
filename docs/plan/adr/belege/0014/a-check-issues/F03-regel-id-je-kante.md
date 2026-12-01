# Konfigurierbare Regel-ID je Kante und Quell-/Zielschicht in jeder Meldung

## Anwendungsfall

Ein Projekt führt eigene Architekturregeln mit eigenen Kennungen (etwa „R-03: Adapter greifen nicht auf Adapter zu“) und
will jeden Befund einer dieser Regeln zuordnen. a-check meldet feste Regelnamen. `wrong-direction` steht dabei für
mehrere fachliche Regeln, je nachdem, zwischen welchen Schichten die Kante liegt. Die Meldung nennt Quell- und
Zielschicht bei `wrong-direction`, bei `app-impurity` aber nicht. Wer zuordnen will, braucht eine eigene Tabelle von
Paket auf Modul auf Schicht.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung A: `app/.../Leak.kt` importiert den Adapter. Änderung B: eine Schicht `app-internal` (Rolle `domain`), die der
Adapter importiert.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
app/src/main/kotlin/dev/example/app/Leak.kt:3: app-impurity: Application importiert dev.example.adapters.persistence.JdbcOrderRepository
adapters/persistence/src/main/kotlin/dev/example/adapters/persistence/Peek.kt:3: wrong-direction: persistence -> app-internal (dev.example.app.internal.Secret)
```

## Wunsch

- `rule_ids: [{from: <schicht|rolle>, to: <schicht|rolle>, id: "R-03"}]`, dazu ein Feld `id:` an `tech`, `constructs`
  und `shapes`-Einträgen.
- Jede Befundzeile nennt `id`, Quellschicht und Zielschicht, bei allen Regeln gleich (in Klartext und in F01).
- Ohne Konfiguration bleibt alles wie heute.
