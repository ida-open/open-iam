# Allowlist und Blacklist für Importe an jeder Schicht, nicht nur an Ports

## Anwendungsfall

Eine Schicht soll nur eine geschlossene Menge fremder Typen nutzen (etwa ein Modul reiner Datentypen: Standardtypen,
keine Infrastruktur). Oder eine einzelne Schicht soll ein Muster verbieten. `forbidden_constructs` wirkt nur an Rolle
`port`; das Handbuch nennt die Blacklist außerhalb `port` eine bekannte Lücke (§4). `constructs` ist ein Monopol und
müsste alle übrigen Zonen aufzählen.

## Beispiel

Beispielbaum (Kotlin, Gradle-Module): `domain/` (Rolle `domain`), `ports/` (`port`), `app/` (`app`),
`adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, `resolution.kotlin` mit `fixed-root` und je
Modul einem Eintrag in `roots`. Kanten: `ports → domain`, `app → domain`, `app → ports`, `persistence → ports`,
`persistence → domain`. Ohne die gezeigte Änderung meldet a-check `gesamt: 0 Befund(e)`.

Änderung: `forbidden_constructs: {app: ["java.sql."]}`.

## Ist (`ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0))

```text
(stderr) a-check: /src/.a-check.yml: forbidden_constructs["app"]: Schicht hat die Rolle "app", ausgewertet wird nur
"port" (Port-Disziplin) — der Eintrag wuerde nie melden; ...          Exit 2
```

## Wunsch

- `forbidden_constructs` für jede Rolle.
- Eine Allowlist je Schicht: `allowed_imports: {<schicht>: [muster…]}`; jeder andere Import ist ein Befund
  `import-unlisted`. Zusammen mit F04 auch für voll qualifizierte Namen.
