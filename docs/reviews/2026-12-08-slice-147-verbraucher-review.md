# Review-Report: slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus — 2026-12-08

**Review-Art:** Code und Nutzerdokumentation

**Gegenstand:** Maven-Verbraucher und Nutzerdokumentation · `3cf1247a..c672605acebb309cda58b672ddb60002e2d35533`

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** GPT-6 · **Datum:** 2026-12-08

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Slice-147 §1 und §3, Wave 002 §Entwicklung und Slice-161 §1 bis §4.
- SPEC-078, SPEC-081, SPEC-087, SPEC-155 Nr. 1, SPEC-299 Nr. 2, 4 und 5, SPEC-382 Nr. 8.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).
- `AGENTS.md` (Hard Rules).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die erwartete Fallmenge des Policy-Verbrauchers schließt `POL-CT-06` dauerhaft aus. Sein Evidenzsatz weist den fehlenden Teil von OWN-ADAPTER-04 nicht aus, und der bestehende Folgeplan nennt die Aktualisierung dieses Verbrauchers nicht. | SPEC-299 Nr. 5, SPEC-382 Nr. 8, Wave 002 §Entwicklung, Slice-161 §3 | `blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielPolicy.kt` · `numbered("POL-CT", 19) - "POL-CT-06"`; `Vertragsprobe.kt` · `assertEquals(expected.size, positive.cases.size)` | Ja, Sollvergleich und Folgeplan; sobald die Pflichtprobe in `PolicyContract` hinzukommt, scheitert der Consumer mit abweichender Fallmenge. | Aufgeschobener Pflichtfall fehlt in Evidenz und Folgeauftrag des Verbrauchers |
| F-2 | MEDIUM | Die allgemeine Anleitung für Driven und Driving Adapter nennt die Auswertung von `ContractReport` als Testassertion nicht. Ein Anwender kann den Einstieg wie beschrieben aufrufen, einen Bericht mit roten oder unbeobachtbaren Fällen erhalten und dennoch einen grünen JUnit-Test bekommen. | SPEC-299 Nr. 2 d) und Nr. 4, SPEC-081 | `docs/user/eigenen-adapter-schreiben.md` · „Der Einstieg meldet jedes Ergebnis an Ihren Testlauf.“; `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractCases.kt` · `return ContractReport(results)` | Ja, ein JUnit-Test ruft `SecretProviderContract.run` mit dem fehlerhaften Beispiel auf und gibt `Unit` zurück, ohne den Bericht auszuwerten. `runCases` liefert `FAIL` im Bericht und wirft keinen Testfehler. | Aufrufdokumentation lässt Fehler im Vertragsbericht ohne Testwirkung |

Der bereits geplante `POL-CT-06` prüft die entscheidende Handlung mit der jeweiligen Umsetzung über den
Autorisierungsschritt. Die Identitätszuordnung und das Orakel zur unterbliebenen Wirkung gehören zum Fall. Die
Welle ordnet den produktiven Schritt `slice-160` und den Fall `slice-161` zu. Ein direkter Aufruf von
`PolicyPort.decide` würde die betroffene Zusage nicht prüfen. Für die Verbraucheränderung sind der derzeit
belegte Teil und dessen bestehender Folgeauftrag Gegenstand des Findings.

Bei F-2 steht `assertPassed()` bereits im getrennten Abschnitt „Modulverträge der Rechteprüfung prüfen“.
Die allgemeine Anleitung verweist von den Driven-Zeilen auf Fallfamilien und Verträge. Der konkrete
Testkit-Einstieg für `SecretProvider` ist etwa `SecretProviderContract.run`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Unabhängige JAR- und POM-Auflösung | Der Gradle-Aufbau publiziert echte Maven-POMs und JARs in einen privaten Baum. Der Verbraucher beschränkt die Framework-Gruppe auf diesen Baum und deaktiviert Gradle-Metadatenumleitung. Der Lauf prüft JAR-Dateien, Modulkomponenten, die erwartete Artefaktmenge und ihre Version beim Auflösen des Test-Runtime-Klassenpfads. Die Consumer-Settings enthalten keine Composite- oder Projektabhängigkeit. |
| Linien und JDKs | Der BLF-Verbraucher bindet das BLF-Testkit. Der IAM-Verbraucher bindet beide Testkits. Die Typ-/API-Abhängigkeiten gelangen transitiv über die Maven-POMs hinein. Toolchain und tatsächliches Laufzeit-JDK werden für 21 und 25 geprüft. |
| Positive und negative Orakel | OWN-ADAPTER-01 prüft alle 3 SPV-CT und nur SPV-CT-03 rot. OWN-ADAPTER-02 prüft alle 12 BLR-SC und nur BLR-SC-06 rot. Er verwendet die öffentliche `RuntimeTypeReadFixture`. OWN-ADAPTER-06 prüft alle 5 SRC-CT und nur SRC-CT-03 rot. OWN-ADAPTER-04 prüft POL-CT-05 exakt als einzigen roten Gegenfall für die derzeit erwartete Fallmenge, siehe F-1 für den noch fehlenden Pflichtfall. |
| Stempel und Gate | Beide Testkit-Einheiten hängen vor ihrem eigenen Lauf am jeweiligen Consumer und lesen dessen Evidenzdatei. Bei übernommener Einheit werten die Vorbereitung und der Verbrauch dieselbe Planentscheidung aus. Quellen in `verbraucher/`, der gemeinsame Gradle-Aufbau und die transitiv benötigten Projekte sind in der bestehenden Eingangshülle erfasst. |
| Tabellenstichprobe | Die 29 Driven-Zeilen stimmen nach Name, Testkit und `portId` mit dem Sollregister überein. Alle Spec-Fragmente in den beiden Tabellen passen auf die jeweilige Überschrift. Stichproben zu `BusinessLogicRuntime`, `PolicyPort`, `IdentitySource`, `ProvisioningTarget` und `TargetReferences` bestätigen API-Linie und Vertrag. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Aufgeschobener Pflichtfall fehlt in Evidenz und Folgeauftrag des Verbrauchers
· Aufrufdokumentation lässt Fehler im Vertragsbericht ohne Testwirkung

## Verdikt

**Integrationsblockierend:** ja. Offen sind der sichtbare Umfang des Policy-Nachweises mit seinem Folgeauftrag
und der fail-closed dokumentierte Aufruf des öffentlichen Testkits.

**Übergabe:** Implementer und Planner erhalten die Befunde. Dies ist ein statischer Code- und Dokumentationsreview
auf festem Commit. Den Build- und Laufnachweis führt der Implementer. Der Katalog hat eine getrennte Nachschau.
