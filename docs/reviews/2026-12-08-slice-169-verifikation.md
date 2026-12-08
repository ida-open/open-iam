# Verifikation von slice-169 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `3b4c6ea732b30c9044bba88053af745798844f92`. Die gemeinsame Prüfung trägt die Änderungen
aus `slice-169` und `slice-173`. Gegenstand dieses Berichts sind die Tresor-, Schlüssel- und Objektfälle aus
`slice-169`. Die Quell- und Laufbelege lagen in getrennten Arbeitsbäumen.

## Eingangs-Kontext

- `slice-169` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. Die Festlegungen aus `b7109159` und `3bfe7ca2`
  liegen vor dem Arbeitsbeginn. Maßstab sind `SPEC-236` Nr. 3, 5 und 8, `SPEC-244`, `SPEC-441` Nr. 2 g)
  und die Reihenfolge aus `SPEC-440` Nr. 5 und `SPEC-443` Nr. 3 und 4.
- [Erstbericht](2026-12-08-slice-169-code-review.md) und die Nachschauen zur
  [Schlüssellänge](2026-12-08-slice-169-code-review-r4.md) und zur
  [Mutantenmatrix](2026-12-08-slice-169-code-review-r5.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | `GATES_EXIT=0`, Gate-Marker exakt auf `3b4c6ea7`. Das Dokumentations-Gate meldete 1.859 geprüfte Dateien und 0 Befunde. Architektur und SOLID meldeten je 0 Befunde. Die Stempelprobe meldete 254 Fälle ohne Abweichung. 0 von 44 stempelbaren Einheiten wurden übernommen. Log `open-iam-next-integration-3b4c6ea7-gates.log`. |
| Vertragsberichte | 542 `PASS`, davon 397 BLF und 145 IAM. Beide Testkit-Berichte stammen aus gefahrenen Einheiten und stimmen bytegleich mit ihren Beleggruppen überein. JSON und Vertrags-JUnit-XML stimmen für Fallkennung, Adapter, Port und Teil-Markierung überein. Gegenüber `ff79e815` kommt `OBP-SC-11` hinzu. |
| JDK 21 und 25 | Je 4.052 BLF-Testkit-, 1.519 IAM-Testkit-, 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. 23 in diesem Slice geänderte Katalogtests bestanden auf beiden JDKs. Die Gegenprobe `ACTIVE_KEY_IGNORES_SIZE` prüft genau `PKP-CT-05: FAIL`. Die vier nachgezogenen Objekt-Gegenproben erwarten zusätzlich `OCP-SC-17`. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `90e7fc3c` je mit Exit 0. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Bis `3b4c6ea7` ändert sich ausschließlich die Erwartungsmenge von vier Mutanten in `ObjectPortViolationTest.kt`. Logs `open-iam-next-integration-90e7fc3c-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check ff79e815 3b4c6ea7` endete mit Exit 0. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Portsignaturen und KDoc | Die bestehenden Aufrufsignaturen in `PseudonymVault` und `PseudonymKeyProvider` tragen die geschärften Fälle. Die KDoc nennt positive Grenzen, die Ausnahme bei widersprüchlichem Kontext, neutrale Fehler und die Zusage für aktive Schlüssel. |
| Tresor · Grenzen und Zustand | `VLT-CT-06` unterscheidet 0 und −1 von 1 für beide Grenzen. Die fachliche Ausnahme ist `IllegalArgumentException` außerhalb `ScopeViolation`; Eintrag, Token und Lookup bestätigen die Abweisung ohne Wirkung. Bei passendem Mandanten sind fehlende Einträge und unerlaubte Aufrufe getrennt. |
| Tresor · Isolation | `ISO-01`, `ISO-02` und `ISO-06` prüfen passende Suchen, fehlenden Treffer und fremden Kontext. `ISO-03` vergleicht Kontext und Aufrufmandant in `TENANT` und `INSTALLATION`, einschließlich `addRef`, `release` und `reseal`. Der bestehende Eintrag bleibt erhalten und die neutrale Ausnahme verrät keine Eingabewerte. |
| Provider · aktiver Stand | `PKP-CT-05` prüft den lesbaren ruhenden Schlüssel sowie die aktive Auswahl nach dem Ruhestand. Der vorbereitete Mandant B hat bei 127 Bit keine aktive MAC-Kennung und liefert danach die für 128 Bit eingerichtete Kennung. Infrastrukturfehler verlassen den Fall. Der gebrochene Längenwächter trifft gezielt `PKP-CT-05`. |
| Objektbefehle · Verfügbarkeit und Rangfolge | `OCP-SC-17` prüft je benötigtem Schlüsselzweck die aktive Angabe, einschließlich Ruhestand, und den Vorrang früherer Prüfungen beim neuen Befehl. Die Fortführung und Entfernung ohne neuen Klarwert prüfen Objektzustand und Version. `OCP-SC-18` beobachtet die Siegelungsgrenze. `OCP-SC-19` unterscheidet fehlenden früheren VAULT-Schlüssel vom benötigten aktiven Schlüssel. |
| Gegenproben und Doku | Die dynamischen Katalogtests prüfen die abweichenden Fälle samt Urteil. Bei vier alten Objektmutanten kommt `OCP-SC-17` wegen der Beobachtung der übernommenen Formen, Null-Löschung und Version hinzu. Die Dokumentation führt die Form der Ausnahmen, das sichtbare Vertragsverhalten und die Teil-Vermerke. [Anwenderdoku](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die widersprüchliche lokale Festlegung mehrerer aktiver Schlüssel liegt hinter dem bestehenden Fixture-Setup.
Die frühere Aufzeichnung bei Wiederholung und die gesonderte VAULT-Probe mit Siegelzeile, ausgefallener Verwahrung
oder Token-Wiederverwendung trägt `slice-225`. Der echte Tresor und die produktive Verwahrung gehören zu
`wave-003-persistenz`. Beobachtungen des vollständigen Dienstes folgen an den produktiven Laufzeitpfaden.

## Verdikt

Die fachlichen Lieferpunkte, Dokumentation, der unabhängige Review und die Pflichtläufe sind belegt.
Der Planner hält in der Closure die Risikoausgänge, den Lerneintrag und die Behandlung des Beobachtungs-Registers
fest. Die Wellen-Closure prüft die drei Paarungen.
