# Review-Report: slice-564, konstruktive Modulbindung — 2026-12-21

**Review-Art:** Code, statischer Zwischenstand.

**Gegenstand:** `f34ffe629`, Delta seit der Annahme der
[ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) in `361e4962b` mit integriertem
Hauptzweig.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- slice-564, §§1–3, insbesondere konstruktive Produktverstärkung,
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, 6
  und 7,
  [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) sowie bereits vorliegende
  Code-Reviews und Nachschauen.
-
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und ARC-103.
- SPEC-125 g) (7)–(9), SPEC-341 Nr. 1 i), SPEC-428 Nr. 1–8, SPEC-441 Nr. 2 und Nr. 4 a), SPEC-446 Nr. 5.
  Suchausdrücke `InstallationManifestStore`, `requiredPorts`, `register`, `deregister`, `typeOf`,
  `lockReplaySubject`, `PERSISTENCE_UNAVAILABLE`, `InitializationFailed`.
- AGENTS.md §§3–6, Harness-Sensoren, Konventionen und Reviewer-Skill.
- Gelesen über `git show`, `git grep` und `git diff` am festen Commit. Der Implementer arbeitet unabhängig
  am aktuellen Arbeitsbaum. Seine angekündigte Teilnehmerbindung und Testkorrektur werden am nächsten
  stabilen Commit geprüft.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die regulären Bootstrappfade geben einen technischen Fehler der Manifestregistrierung oder ihres Commits als technische Exception weiter. Der aufrufende Lebenszyklus erhält damit bei einem gescheiterten Registrierungsschritt den geschuldeten Initialisierungsfehler mit Ursache und Gegenstand nicht. | SPEC-428 Nr. 4, SPEC-441 Nr. 2 e), [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityArchiveStartup.kt` · `return modules.register()`; `BlfModelComposition.kt` · `val registration = moduleRegistry.register()`; `Basiskomposition.kt` · `catch (failure: RuntimeException)` | Ja, regulärer technischer Fehlerrücklauf des Startschritts. | Technischer Registrierungsfehler ohne Bootstrap-Ausgang |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine`, Modulregistrierung und Bindungsentscheidung | Geprüft. Tatsächlicher Registry-Rücklauf, Mengeninklusion und Diagnose nach bestätigter Transaktion sind getrennt. Für Wiederanwendung liegt die aktive transaktionsgebundene Schnittstelle vor. Der Implementer bearbeitet bereits die vollständige Bindung der Startempfänger an die registrierte Komposition. |
| `blf/adapters/driven/blf-persistence-postgresql`, Manifestzugang | Geprüft, ohne weiteren Befund im regulären Pfad. Gemeinsamer Sperrschlüssel, unbeschränkte installationsweite Zählung und Cursorlesen, bestätigter Nachzustand, abgeleitete Tabellendomäne und ausgebender Zugang des Austragebefunds sind vorhanden. |
| `blf/testing/blf-testing`, Memory-Adapter | Geprüft. Der vertragliche gemeinsame Schlüssel und der tatsächliche transaktionale Satzbestand sind gebunden. Der bekannte nach Integration von 545 anzupassende Historientyp gehört zur laufenden Implementer-Korrektur. |
| `blf/core/blf-catalog`, `referenzanwendung`, Artefaktquellen | Geprüft, ohne weiteren Befund. Registry-Typanbieter und die tatsächlich aufgebauten Ressourcenspeicher liefern die Layoutdeklarationen. Der getrennte neutrale Modellaufbau trägt den eigenen Artefaktbestand. |
| `referenzanwendung`, archivbezogene Vorprüfung | Geprüft, ohne weiteren Befund im gebauten Umfang. Externe Lesung und vorgelagerte transaktionale Bestandsprobe liegen vor der Registrierungsfreigabe. Die Anwendung selbst trägt 315, den Löschworker 510. |
| `iam/application`, Teilnehmerverpflichtungen | Geprüft. Die bedingten Pflichtgruppen folgen der normativen Tabelle innerhalb des gebauten Umfangs. Die aktuelle typisierte Startbindung ist Gegenstand der noch laufenden Implementer-Korrektur. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klasse:** Technischer Registrierungsfehler ohne Bootstrap-Ausgang.

## Verdikt

Zwischenbericht an den Implementer und den Koordinator übergeben. Die abschließende Prüfung setzt den
stabilen korrigierten Stand voraus und umfasst die noch bearbeitete Startbindung, die vollständigen
Port- und Strukturprüfungen und deren tatsächliche Testträger. Dieser Lauf hat keine Tests ausgeführt
und keine Repositorydateien verändert. Die Verifikation der DoD bleibt eine getrennte Rolle.
