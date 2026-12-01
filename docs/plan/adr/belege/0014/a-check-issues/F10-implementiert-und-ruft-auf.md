# Typbezogene Kanten: „ist eine Schnittstelle“, „implementiert“, optional „ruft auf“

## Anwendungsfall

Im Hexagon ist eine Schnittstelle, die ein Adapter implementiert, ein Port und gehört in die Port-Schicht. Liegt sie in
der Anwendungsschicht, ist das ein Verstoß, auch wenn der Import selbst erlaubt ist (der Adapter darf Typen der
Anwendungsschicht referenzieren). a-check sieht nur den Import, nicht die Art der Nutzung.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: zusätzlich erlaubte Kante `persistence → app`. `app/.../Clock.kt` deklariert `interface Clock`,
`adapters/persistence/.../SystemClock.kt` importiert sie und schreibt `class SystemClock : Clock`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) gesamt: 0 Befund(e)          Exit 0
```

## Wunsch

Zwei Teile, getrennt abwägbar:

1. Im Textmodell machbar: den Deklarationsindex (den es für Kotlin schon gibt, Handbuch §4 Split-Package) um die Art
   (`interface`, `class`, `object`) und die Supertypen erweitern. Eine Regel
   `implements: [{iface_layer: app, impl_layer: <adapter-rolle>, id: …}]` meldet „Adapter implementiert Schnittstelle
   der Anwendungsschicht“.
2. „Ruft auf“ und inferierte Typen brauchen Typauflösung. Das widerspricht der Textheuristik aus §7; hier nur genannt,
   damit die Grenze bewusst gezogen wird. Kotlin importiert `java.lang.*` implizit; auch das sieht nur Typauflösung.
