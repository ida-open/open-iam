# Maschinenlesbarer Bericht: JSON und JUnit XML je Befund

## Anwendungsfall

a-check läuft als Gate in CI. Dort werden Befunde ausgewertet und angezeigt: als Testbericht (JUnit XML), in einem
Dashboard oder als Artefakt für ein Release. Heute gibt es nur Klartext `pfad:zeile: regel: meldung` auf stdout und eine
Zusammenfassung auf stderr. Wer mehr braucht, parst die Meldung, und deren Wortlaut ist kein Vertrag.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `app/.../Leak.kt` importiert `dev.example.adapters.persistence.JdbcOrderRepository`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
$ a-check /src
app/src/main/kotlin/dev/example/app/Leak.kt:3: app-impurity: Application importiert dev.example.adapters.persistence.JdbcOrderRepository
(stderr) app-impurity: 1 / gesamt: 1 Befund(e)          Exit 1

$ a-check --format json /src
(stderr) flag provided but not defined: -format          Exit 2
```

## Wunsch

- Eine Option `--format text|json|junit` (Ausgabe auf stdout, das Repo bleibt read-only).
- Je Befund stabile Felder: Regel, Datei, Zeile, Quellschicht, Zielschicht, Symbol bzw. Muster, Meldung.
- Dazu die Prüfmenge des Laufs: Zahl der gescannten Dateien, Kanten und Schichten sowie die Hinweise (Abdeckung,
  Heuristik-Grenze, Port-Scope) als eigene Einträge.
- JUnit: je Regel ein Testfall bzw. je Befund ein `failure`, damit CI-Systeme die Befunde ohne Wrapper anzeigen.

Der Exit-Code bliebe wie heute (0/1/2).
