# Zyklen zwischen Schichten als eigene Regel

## Anwendungsfall

Zwei Schichten dürfen einander je in eine Richtung nutzen, weil die Konfiguration beide Kanten erlaubt. Ein Zyklus
zwischen ihnen ist trotzdem unerwünscht. Heute verhindert ihn nur eine azyklische Liste von `edges`, die jemand von Hand
pflegt. Ist sie versehentlich zyklisch, sagt a-check nichts.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: eine weitere Schicht `billing` (Rolle `app`), Kanten `app → billing` und `billing → app`. `app/.../Pricing.kt`
importiert `dev.example.billing.Invoice`, `billing/.../Invoice.kt` importiert `dev.example.app.PlaceOrder`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) gesamt: 0 Befund(e)          Exit 0
```

## Wunsch

- Eine Regel `cycle` über die tatsächlich beobachteten Kanten (Importe und, mit F05, Build-Kanten), auch wenn jede
  einzelne Kante erlaubt ist. Die Meldung nennt den Zyklus (`app → billing → app`) mit je einer Fundstelle.
- Optional: `--print-graph` warnt schon bei einer zyklischen `edges`-Liste.
