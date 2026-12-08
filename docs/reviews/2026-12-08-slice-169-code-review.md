# Review-Report: slice-169 — 2026-12-08

**Review-Art:** Code.
**Gegenstand:** `slice-169`, Diff `caef3ef8..6bd4da75` auf der Basis `6f972287`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v7.0.0` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v7.0.0` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-169` §§1 und 3, Festlegungen `b7109159` und `3bfe7ca2` sowie frühere Reviews
  zu Tresor, Schlüsselbestand und Objekt-Port in `slice-165`, `slice-216` und `slice-218`.
- `SPEC-236` Nr. 3 bis 8, `SPEC-244`, `SPEC-440` Nr. 5, `SPEC-441` Nr. 2,
  `SPEC-443` Nr. 3 und 4, `SPEC-500` sowie die Grenzen `ARC-061` und `ARC-062`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und `AGENTS.md` §§3–6.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die lokale Verwahrung meldet einen einzelnen Schlüssel mit 127 Bit als aktiv. Das Testdouble filtert bei `activeKeyId` mehrere Zustandsmerkmale und wählt dann nach `validFrom`; die Länge bleibt dabei unberücksichtigt und `PKP-CT-05` sieht diesen Aufruf derzeit nicht. | `SPEC-236` Nr. 3 und 8 h), `SPEC-244` | `MemoryKeyProviders.kt` · „.maxByOrNull { it.validFrom }?.keyId“ in `MemoryPseudonymKeys.activeKeyId` | ja, `make contract-test` mit einem einzigen eingeführten zu kurzen Schlüssel des angefragten Zwecks | Wächter-Rand |
| F-2 | INFO | Beim Fortführen und Entfernen fehlen im Aufbau beide aktiven Schlüssel. Die Gegenadapter treffen dabei zuerst die MAC-Prüfung. Dieser Nachweis färbt die kombinierte Anforderung rot, sagt aber nichts über eine allein beim VAULT-Schlüssel eingeführte Zusatzanforderung, solange MAC weiter verfügbar ist. | `SPEC-236` Nr. 5 c) | `ObjectPseudonymScenarios.kt` · „book.deactivate(KeyPurpose.MAC)“ in `checksThePurposeForExistingValues`, `MemoryObjectPseudonyms.kt` · „if (values.isNotEmpty()) requireMac“ | ja, Gegenadapter verlangt bei fortgeführtem oder entferntem Token nur VAULT | Prüfumfang kleiner als die Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` · Port-Typen und Dokumentation | Signaturen bleiben bestehen. Die KDoc unterscheidet den unpassenden Aufrufmandanten, unpassenden Mandanten im Argument und fachlich unbekannten Eintrag. Der Konfigurationswiderspruch mehrerer ausdrücklich aktiver Schlüssel liegt hinter dem Provider-Port. |
| `blf-testing` · `VLT-CT-06` | Die fachlichen Grenzproben laufen mit passendem Geltungsraum. Das Orakel unterscheidet `ScopeViolation` trotz gemeinsamer Oberklasse und prüft Bestand, Token sowie Suchschlüssel anschließend. Die Aufrufe verwenden jeweils einen unverwechselbaren Aufbau. |
| `blf-testing` · Tresor-Isolation | Die Tests trennen fremden Transaktionsmandanten von fremdem Argumentmandanten, einschließlich eines eingebetteten Kontexts und der Prüfung in INSTALLATION. Der passende INSTALLATION-Aufruf ist beobachtete Gegenkontrolle. Im Double gehen beide Wächter dem Speicherzugriff voraus. |
| `blf-testing` · `PKP-CT-05` | Die Ruhestellung lässt `activeKeyId` scheitern und erlaubt den MAC-Vergleich bzw. das Öffnen einer früheren Siegelung. Fehlende, fremde und vernichtete Zustände bleiben getrennt. |
| `blf-testing` · Objektbefehle | Frische Kennungen und einzeln hergestellte Konflikte halten bei fehlendem MAC die fachlichen Fehler vor der Prüfstelle. Der frühe MAC-Gegenadapter ruft nur die Schlüsselprüfung auf. Bei früherem fehlendem VAULT bleiben der neu aktive Schlüssel und die MAC-Sicht verfügbar. |
| `docs/user` und `harness` | Die Anleitung nennt die Ausnahmeformen und Schlüsselzwecke. `slice-225` hat eigene Zuständigkeiten für Siegelzeile, Wiederverwendung und die Wiederholung mit vernichtetem Schlüssel der Aufzeichnung. |

Die öffentliche Tresor-Fixture beobachtet Rückgabe, Ausnahme und Bestand. Zugriffszeitpunkt, Produkt-Audit und
Ereignisse sind über die vorhandenen Eingänge allein nicht messbar. Der Produktträger für den Tresor ist
`wave-003-persistenz`. Diese Prüfung startete keine Build- oder Testläufe. `git diff --check caef3ef8 6bd4da75`
endete ohne Befund.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Wächter-Rand · Prüfumfang kleiner als die Zusage.

## Verdikt

**Merge-blockierend:** ja, F-1.

**Übergabe:** F-1 ist ein eigener Fehler am Provider-Port. Die JVM-Matrix mit den exakten Gegenproben und die
Entscheidung zum Slice-Abschluss liegen beim separaten Verifier.
