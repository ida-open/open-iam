# Nachverifikation slice-252 — Audit-Schreibpfad — 2026-12-08

**Rolle:** Verifier nach `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Stand:** `d3562c90` auf `main`, geprüft im unveränderten getrennten Klon.
**Modell:** Codex · **Datum:** 2026-12-08.

**Grundlage:** Slice-DoD und Erstverifikation zu `9c8a3a56`, unabhängiger Review samt beiden Nachschauen,
SPEC-123, SPEC-352, SPEC-354, SPEC-441 Nr. 7 und
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

## Geprüfte Korrekturen

Der Diff zu `9c8a3a56` ändert zwei Testdateien. Audit-Schreiber, Datenbankadapter, beide Schemata und die
produktiven Audit-Durchstiche bleiben bytegleich. Die Belege für Transaktion, Kettenreihenfolge, Rohwerte,
Alt-Hash und eingebettetes U+0000 sind in der Erstverifikation dokumentiert und gelten weiter. Die Grenze
für die direkt gespeicherten Kennungen bleibt in `slice-253` verankert.

| Betroffener Fall | Korrektur und erhaltenes Orakel |
|---|---|
| Drift als kanonisches JSON | Das SQL-Orakel führt `policy_change` und `payload` neben `governance` und `drift`. Es prüft weiterhin Drift an Parameterposition 21, Governance an Position 20 sowie SQL-NULL bei jeweils fehlender Gruppe. |
| Fremder Mandantenentwurf | Das Orakel verlangt `IllegalStateException` mit der aktuellen neutralen Meldung und genau zwei SQL-Anweisungen. Es endet vor Ereignis-INSERT und Kopf-Fortschreibung. |
| Kettengeltungsraum in einer Installationstransaktion | Ohne Installation-ID erwartet der Test `INSTALLATION_CONFIGURATION_INVALID` nach SPEC-354. Mit gültiger ID erreicht ein Mandantenentwurf unter Installations-Scope die Entwurfsvalidierung. Beide Wege und das Paket mit gemischtem Mandanten bleiben ohne Append. Der gültige einzelne Entwurf wird in der Mandantenkette versiegelt. |

Die drei zuvor roten Orakel sind auf dem Prüfstand behoben. Die aktuellen JUnit-Protokolle melden je JDK
7 grüne Fälle in `PostgresAuditLogTest` und 28 grüne Fälle in `SecurityTest`, ohne Skips oder Fehler.

## Integrierte Nachweise

- `make gates` auf `d3562c90` mit Exit 0 und passender Gate-Marke. `contract-test` meldete 556 PASS
  (404 BLF, 152 IAM) und 0 FAIL. Architektur- und SOLID-Prüfung meldeten jeweils 0 Befunde.
  `stempel-probe` bestätigte 254 Fälle und `stempel-check` die gültigen Stempel.
- `make durchstich` auf `d3562c90` mit Exit 0. JUnit meldete 93 PASS in 16 Testklassen.
  Darunter bestätigt `AuditSchreibpfadDurchstichTest` alle drei Fälle für getrennte Ketten und Rückrollen,
  den Alt-Hash und den konkurrierenden Installations-Append.
- `make durchstich-keycloak` auf `d3562c90` mit Exit 0 und 13 PASS.
- `make durchstich-ganzer-weg` auf `d3562c90` mit Exit 0 und 1 PASS.
  Alle drei JUnit-Läufe meldeten weder Fehler noch übersprungene Tests.
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

**Ergebnis:** Die fachliche Nachverifikation und die integrierten Sensorbelege für `slice-252` sind bestätigt.
Die gekoppelte Abbildung direkt gespeicherter Fachkennungen mit U+0000 bleibt bei `slice-253`.
Für die Closure folgen die Ablage der Berichte, der Risikoausgang, der Lerneintrag und der Lifecycle-Übergang.
Der getrennte Leseklon wurde entfernt.
