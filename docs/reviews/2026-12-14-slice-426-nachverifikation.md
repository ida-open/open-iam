# Nachverifikation von slice-426 am 2026-12-14

**Gegenstand** · V-1 und Regressionen im Diff `787eefaf2..884a0aa0d`, geprüft auf
`verify-nachrunde-slice-426` am Stand `884a0aa0d0f0422a0f00dc111fc65d62312d5a7f`.

**Rolle** · Codex, Verifier gemäß `.claude/agents/verifier.md` und Baseline `v7.0.0` ·
`regelwerk/modul-11-verification.md`.

**Eingang** · Erstverifikation `b49d85ee4`, Review `7fa7f1d20`, Nachschau `ea0569711`,
`slice-426` §§1–7, `wave-011-testabdeckung` §5 Regel 11, `SPEC-545` Anm. 12 und
`SPEC-542` Anm. 10. Belege aus `.harness/state/runs/slice-426/verifikationskorrektur/`
im Implementer-Arbeitsbaum.
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)

## V-1 und Regressionen

**V-1 geschlossen.** Der externe Vektortest in `AuditCheckpointSignaturenIntegrationTest.kt` trägt
seit `619a2c6da` zwei Tags unmittelbar am Fall. Beide Aussagen sind durch eigene Prüfungen im Rumpf gedeckt.

| Tag | Geprüftes Orakel |
|---|---|
| `SPEC-441` Nr. 7 | `saveAndRead` speichert den Eingabepunkt und vergleicht ihn direkt mit dem Ergebnis von `checkpoints` und mit `Readable(checkpoint)` aus `verificationCheckpoints`. Das gilt jeweils für den Originalvektor und den um eine Nanosekunde geänderten Prüfpunkt. Die Fallmenge umfasst Mandanten- und Installationskette. Ein abweichendes gespeichertes Feld würde bereits an der Gleichheitsprüfung scheitern. |
| `SPEC-222` Nr. 2 c) | Die festen Signaturen kommen als Fixture in den Test. Er prüft die Kombinationen aus Ed25519/ECDSA, Mandanten-/Installationskette und mit/ohne Gap. Das Original muss verifizieren, der ausschließlich in `signedAt` geänderte gespeicherte Punkt muss bei derselben Signatur scheitern. |

Die Nachprüfung der Klasse „Bestandsfall ohne Kennung bleibt ohne Nachweis“ umfasst beide Prüfpunkt-Testdateien.
Der Vektortest hat genau einen Fall und keinen Klassen-Tag. Im `AuditPruefLesebildIntegrationTest` gilt ebenfalls
kein Klassen-Tag. Dessen sechs Fall-KDocs decken die beobachteten Einzelteile des Speichervertrags ab. Beim
Governance-Fall stehen Speicherinhalt und Hashprojektion in zwei Tags. Der Rundlauf mit großen Sequenzen
behält ausschließlich seinen Speicher-Tag. Für die numerische Ordnung bleibt das unterscheidende Orakel
von `PERS-CT-16` im Vertragsbericht maßgeblich. F-1 bis F-8 und N-2 liegen außerhalb des Korrekturdiffs.

`4feec6bb6` zieht die Entscheidung in §3 des Plans nach. Der Diff enthält neben Plan und Fall-KDoc die erzeugte
Matrix und sieben Stempel- bzw. Messdateien. In der Kotlin-Datei besteht der gesamte Diff aus dem KDoc. Fall,
Annotation, Assertions und Fixture sind identisch. `git diff --check 787eefaf2..884a0aa0d` ist grün.
Die Ausschlüsse aus §1 halten. Der Diff enthält keinen E2E-Auslöser.

## Fallliste und Laufbelege

Die archivierten Falllisten vor und nach der Korrektur unterscheiden sich genau um eine Zeile. Sie ordnet dem
Vektortest zusätzlich `SPEC-441` mit `nicht bewertet` zu. Der Abgleich nach Datei und Fall mit `zuordnung.tsv`
ergibt 151 Fälle, davon 126 getaggt mit 144 Zeilen, 25 ohne Tag. Das Inventar der Ausnahmen in §3 ist unverändert.
In der Matrix steigt allein der Integrationswert von `SPEC-441` von 79 auf 80. `PERS-CT-14` bleibt als Integration
mit `nicht bewertet` und als Contract mit PASS erfasst. `PERS-CT-16` erscheint allein als Contract mit PASS.

| Beleg | Ausgang |
|---|---|
| Matrix und Fallliste | `spec-abdeckung-vertrag.exit` ist 0. Das Protokoll meldet 1433 Fälle mit Kennung, 537 Festlegungen ohne Nachweis und 0 Formbefunde. Ausgangs-HEAD `619a2c6da`. Der Folgecommit enthält nur Matrix und Laufbelege unter `stempel/`. Der eigene Erzeugerlauf reproduziert Matrix und Fallliste bytegenau mit den archivierten Herkünften und den Vertragsberichten, deren Inhalt mit den committeten Berichtsdateien übereinstimmt. |
| Gates | `gates.exit` ist 0. `gates-stand.txt`, `belege-stand.txt` und `gates-passed.head` nennen den vollen Prüfstand. Der selbst berechnete Arbeitsbaumhash stimmt mit `gates-passed.diffsha` überein (unten). |
| Integration | `integration-test.exit` ist 0, fünf Einheiten PASS. Die Persistenz-Integration lief auf `619a2c6da` mit ausgeführtem Gradle-Task `:integrationTest` und erfolgreichem Build. Das Protokoll und die JUnit-Summe belegen 139 frisch gelaufene Fälle ohne Auslassung, Fehler oder Fehlschlag. Das archivierte JUnit-XML führt den Vektortest als ausgeführt und bestanden. |
| Gültigkeit | Der Prüf-Arbeitsbaum meldet mit dem Rezept von `make stempel-check` keine fehlenden, ungültigen oder nicht stempelbaren Einheiten. Separat berechneter Hash des Persistenz-Integrationsstempels ist `cc8eba7cdf333e4e04537759de225790eb7ee8940912331460116f79f2b0fff6`. Er entspricht dem im Protokoll beobachteten PASS und dem Stempel in `884a0aa0d`. |
| Doku und Umzugsbilanz | Implementer-Belege Exit 0. Die Umzugsbilanz meldet auf Basis `33e02aa77` beidseitig 2379 Fälle, keine bilanzpflichtigen Fälle und 0 Befunde. |

Im aktuellen Aggregat war die Persistenz-DDL die Stichprobe und wurde mit PASS beobachtet. Archiv-DDL,
Archiv-Integration und Keycloak-Integration wurden mit ihren jeweils gültigen Stempeln übernommen. Die
Verifikation hat die Laufbelege ausgewertet und die Hashes ohne Docker nachgerechnet.

Arbeitsbaumhash des Gate-Belegs am Prüfstand:

```text
6aaeb1e6c339bf4f5fecbeed6771ea4dfaf7801c3f1a06518a557d142eff44e4
```

## Verdikt

V-1 ist am Stand `884a0aa0d` geschlossen. Die Nachprüfung hat keinen neuen Befund in der Korrektur festgestellt.
A-1 und A-2 aus der Erstverifikation bleiben Auflagen an die Closure durch den Planner. §7 muss die
25 fallgenauen Ausnahmen verankern. Der Träger für die Laufzeitreaktion von `apply` ist in `slice-440`
Nr. 4 zu ergänzen, die Doppelanlage in der Altform in `slice-448` mit eigener Nummer zu erfassen.
Der Gate-Beleg gilt für den geprüften Baum. Die Closure verankert die Matrix und Laufbelege auf ihrem Stand.
