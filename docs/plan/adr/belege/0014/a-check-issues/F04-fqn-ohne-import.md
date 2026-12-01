# Voll qualifizierte Namen ohne Import als Kante erkennen (JVM-Sprachen)

## Anwendungsfall

In Kotlin und Java lässt sich jeder Typ ohne `import` voll qualifiziert verwenden: in Typangaben, Supertypen,
Ausdrücken. a-check liest nur Importzeilen. Ein Verstoß, der den Namen ausschreibt, bleibt unsichtbar, auch für `tech`.
Mit `constructs` lässt sich ein Präfix als Rohtext verbieten, das kennt aber keine Schichten, trifft auch Strings und
sieht keinen umbrochenen Namen.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `domain/.../Fqn.kt` enthält `val repo: dev.example.adapters.persistence.JdbcOrderRepository? = null`, ohne
`import`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) gesamt: 0 Befund(e)          Exit 0
```

Mit einem Import derselben Klasse meldet a-check `core-impurity`.

## Wunsch

- Eine Option je Sprache, etwa `extract: {qualified_names: true}`: Tokenfolgen `a.b.C` außerhalb von Kommentaren und
  Strings, die unter `package_base` auflösen oder ein `tech`-Muster treffen, zählen als Kante wie ein Import.
- Was die Heuristik dabei nicht greift (Umbruch, Alias), erscheint im Grenz-Hinweis.
