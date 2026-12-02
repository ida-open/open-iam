# Nachschau-Report: slice-066 Verifikation — 2026-12-02

**Review-Art:** Nachschau zur [Verifikation slice-066](2026-12-02-slice-066-verifikation.md): prüft allein die
Befunde V-1 bis V-7. Keine neue Runde.

**Vorbehalt:** Verifier ist die Maschine w3, wie in der ersten Verifikation; gebaut hat w2. Jede Aussage unten trägt
einen eigenen Lauf.

**Gegenstand:** `8ebfa6d` (zwei Fälle) und `59d9be8` (Plan); Stand `59d9be8`, Arbeitsbaum detached.
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

## Ausgang je Befund

| V | Ausgang | Beleg (eigener Lauf) |
|---|---|---|
| V-1 | geschlossen | Die Fälle `der Nachweis nennt eine andere packageId als die Datei …` und `… eine andere version …` laufen grün (`FreigabenachweisTest` 22 Fälle, JDK 21 und 25, 0 Fehler). Der Nachweis ist für sich gültig unterschrieben (das Tupel trägt die ersetzte `packageId` bzw. `version`), der Digest ist der der Datei; erwartet `RULE_PACKAGE_INTEGRITY_FAILED`, `stored()` 0. Das deckt `SPEC-463` Nr. 7 (Abweichung von `packageId`, `version` oder `digest` ist dieser Fehler). Mutation Y1 (Vergleich der `packageId` in `PackageApprovals.receive` entfernt): rot, 1 von 22, allein der `packageId`-Fall. Mutation X4 (Vergleich der `version` entfernt): rot, 1 von 22, allein der `version`-Fall. Der Digest-Fall bleibt in beiden grün, der Digest trägt die zwei Fälle also nicht |
| V-2 | geschlossen | §3 „Referenzanwendung im Diff“ stimmt mit `git show --stat`: `a668ba4` ändert dort Code, `0661f4f` nur Stempel; Dateien und Ergebnis der drei Durchstiche auf `4095987` wie in der Verifikation |
| V-3 | geschlossen | §3 „Benannt statt gebaut“ sagt, dass die DoD von `SEC-52` nur „eine Unterschrift“ und „nach der Freigabe geändert“ hält, „dieselbe Person“, `THR-006` und `THR-051` offen bleiben; das passt zu DoD 2 und zur Fallliste |
| V-4 | geschlossen | §6: Die Lücke zu `revokedAt` trägt `slice-108` (Datei in `open/`, führt `SPEC-185` Anm. 2 und `SPEC-041` e) unter den berührten Spec-Stellen und im Liefer-Punkt (2) die Festlegung der Gleichheit; Plan und Slice-108 verweisen aufeinander). Die anderen zwei Risiken bleiben bei `wave-004-kern`: `grep` über `open/` nach `SPEC-463`, `SPEC-336`, `ALLOWLIST_`, `Auffüllzeichen`, `signedAt` findet nichts außer `slice-108` (nur `SPEC-185`); `slice-062` schließt Unterschriften und Allowlist ausdrücklich aus (Zeile 46) |
| V-5, V-6 | unverändert, INFO | Der Diff seit der Verifikation berührt `PackageApprovals` nicht; zur Doppelprüfung bei Aktivierung und Laden ändert sich nichts. V-6: der Lauf unten fuhr die Tests selbst |
| V-7 | unverändert, INFO | Die zehn Kästchen von §2 stehen offen; Closure-Zeilen 7 bis 10 stehen aus |

## Diff seit der Verifikation (`4095987..59d9be8`)

Außerhalb von `docs/` und `stempel/` ändern allein `CatalogFixture.kt` (zwei Parameter `packageId`, `version` des
Helfers `approval`) und `FreigabenachweisTest.kt` (zwei Fälle) Dateien, beide unter `src/test` von `blf-catalog`. Code
der Referenzanwendung ändert sich nicht, kein Hauptcode, keine Konfiguration. Die Durchstiche sind nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nicht neu fällig, ihr Beleg
auf `4095987` gilt weiter; ich habe sie nicht neu gefahren.
Weitere Änderungen im Bereich sind Dokumente (eine ADR samt Index, Verifikations-Report, Slice-108) und Stempel.

## Läufe

| Befehl | Exit | Maßgebliche Zeilen |
|---|---|---|
| `:blf-catalog:test :blf-catalog:testJdk25 --tests '*FreigabenachweisTest'` | 0 | 22 Fälle je JDK, 0 übersprungen, 0 Fehler |
| Wegwerfkopie (`git archive`), Mutation Y1, X4 je einzeln, danach zurückgesetzt (`cmp` ohne Unterschied) | je 1 | `22 tests completed, 1 failed`, je der eigene Fall |
| `make gates` | 0 | 40 s; `solid-check: 8 Befund(e), davon 0 FAIL`; `stempel-check: Selbstprobe und Stempel gueltig`; `git status` danach leer |
| `make docs-check-host` mit diesem Bericht | 0 | siehe Commit |

## Urteil

Alle Befunde V-1 bis V-4 sind geschlossen, V-5 bis V-7 unverändert INFO. Aus Sicht der Verifikation ist slice-066
verifiziert, bis auf die Closure-Zeilen der DoD (Kästchen 7 bis 10 sowie das Haken der Liefer-Kästchen), die der
Implementer bzw. Planner schreibt. Nicht gefahren: die drei Durchstiche auf `59d9be8` (nicht fällig, siehe oben).
