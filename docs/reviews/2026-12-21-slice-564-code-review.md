# Code-Review für slice-564 vom 21. Dezember 2026

**Review-Art:** Code. **Gegenstand:** slice-564, Diff ab `81b849f88` bis `57e10a5c0`.
**Skill:** Reviewer v12. **Modell:** GPT-6 (Codex). **Datum:** 2026-12-21.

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

- slice-564 §§1–4, [Lastenheft][lh]
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene).
- [Sicht][arc] ARC-073/097,
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  Nr. 3, 6 und 7 sowie
  [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).
- [Spezifikation][spec], Suche nach `requiredPorts`, `blf_installation_module`, `lockReplaySubject`,
  `replaySubjectCatalog`, `ClosedMark`, `iam_mark_pending`, `DeletionLogArchive` und `PERS-CT-22`.
  Abgleich mit SPEC-125 g), 256, 301 Nr. 5, 309 Nr. 8, 341 Nr. 1, 362 Nr. 5, 411 Nr. 1, 428 Nr. 8, 441 und 446.
- AGENTS.md §§3–6, Harness-Sensoren, Nachschauen zum Bindungsnachweis und zum Messprofil von slice-564.
- slice-315 trägt die Anwendung bis READY, slice-510 den produktiven Löschworker und seine Signale,
  slice-565 das Einschränkungsprotokoll. Die folgenden Befunde betreffen die in 564 gelieferten Entscheidungen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Ein zusätzlicher Typprovider aus einem eigenen Artefakt erhält ohne expliziten Eintrag in `typeArtifacts` den gemeinsamen Namen der Referenzanwendung. Nach einem Neustart ohne diesen Provider meldet der Modulentscheid vollständige Bindung, obwohl weiterhin Daten seines Moduls bestehen können. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, SPEC-428 Nr. 8 a) | [Zuordnung][modules] Z. 29 · `else -> requireNotNull(registry.defaultArtifact)`, [Factory][b] Z. 702 · `ReferenceIdentityTypes) + additionalTypes` | Ja, am öffentlichen Aufbau mit externem Provider und anschließend kleinerer Komposition. | Fremdartefakt unter dem Namen der Komposition registriert |
| F-2 | HIGH | Bei einer kleineren Typregistrierung ohne `identity` und fehlenden Archivargumenten überspringt der Start die Löschprüfung. Ein anzuwendender Eintrag bei fehlendem Modul hindert die Freigabe nicht, obwohl keine ausdrückliche Ablageabschaltung vorliegt. | SPEC-125 g) (8), SPEC-411 Nr. 1, [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 | [Basis][b] Z. 534 · `if (identityRegistered \|\| identityDeletionArchive != null \|\| identityMarkArchive != null)` | Ja, über den Start auf bestehender Datenhaltung mit einer kleineren Registrierung. | Fehlende Archivbindung überspringt Modulprüfung |
| F-3 | HIGH | Ein eingebundenes Fremdmodul mit eigenem Mutationsteilnehmer gilt allein wegen seines fehlenden Schlüssels in `moduleParticipants` als vollständig gebunden. Ein Neustart mit demselben Artefakt und ausgelassenem Teilnehmer lässt die Bindungsentscheidung bei anzuwendendem Eintrag passieren. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, SPEC-125 g) (8) | [Zuordnung][modules] Z. 40 · `artifact !in participants`, [Basis][b] Z. 228 · `moduleParticipants: Map<String, MutationParticipant?> = emptyMap()` | Ja, am Modulentscheid mit vorhandenem Fremdartefakt und ausgelassener Teilnehmerbindung. | Fehlende Teilnehmerdeklaration gilt als erfüllte Bindung |
| F-4 | LOW | Sechs neue oder geänderte Kotlin-Zeilen in den BLF- und IAM-Hauptquellen überschreiten 120 Zeichen. | Reviewer v12, [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) Proposed | [Katalogmigration][setup] · `fun migrate(connection:`, `inventory().manifest != previous.manifest` und `UPDATE blf_installation_replay_catalog SET`, [Speicher][stores] · `Das Schema des Durchstichs führt keine Formtabellen`, [Typregister][types] · `java.util.Map.copyOf(declarations.mapValues`, [Zuweisungen][r] · `override fun exists(` | Nein, statischer Diffabgleich. | Kotlin-Zeile über 120 Zeichen |

F-2 betrifft die Basiskomposition mit kleinerer Registrierung auf derselben Datenhaltung.
`Referenzschema.module` enthält dort weiterhin die Identity-Ressource.
Die Messung verwendet in B den eigenen, im Plan ausdrücklich archivfreien Modellaufbau.
Bei F-3 erlaubt das allgemeine `ArchiveRestore` bis slice-315 weiterhin keinen Replay.
Der geforderte Fehler für den fehlenden Teilnehmer bleibt bereits im Bindungsentscheid aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine`, Verzeichnis | Geprüft, ohne weiteren Befund. Seitencursor, Vergleich, exklusive Zeile und Tabellenprüfung beim Austragen. |
| `blf/adapters/driven/blf-persistence-postgresql`, Replay | Geprüft, ohne fachlichen Befund. Getrennte Übernahmeunterlagen, vollständiger Vergleich, Sperre und Rollback. |
| `blf/ports` und `blf/testing` | Geprüft, ohne Befund. PERS-CT-22 öffnet eingeschränkte Leser auf zuvor festgeschriebenem Objekt- und Relationsbestand. |
| `iam/application`, Provider | Geprüft, ohne weiteren Befund. CLEAR und Rückstand teilen die Transaktion. Access schränkt nach Mandant, Herkunft, Ende, Rolle und optionaler Identitätsmenge ein. |
| `referenzanwendung`, Sperrplanung | Geprüft, ohne weiteren Befund. Die Vorablesung plant die Teilnehmersperren. Gesperrte Lesung und zurückgerollte Probe behandeln Typwechsel und Verschwinden. |
| `tools/repo`, Messung und Belege | Geprüft, ohne Befund im statischen Vergleich der Aufrufpfade A/B. Die dokumentierte Vollmessung gehört zum Messstand auf Basis von `98d91439a`. |

A verwendet über `MessIdentity.app` die Betreiberbindungen und `GrantPolicy`.
B verwendet `TenantModelPolicy`. Das Messmodell liefert keine Relationspfade.
`ModelEvaluation.path` kehrt bei leerer Schrittliste vor dem in slice-377 geänderten Kantenpfad zurück.
Der [Messbericht][mess] nennt Messstand, Laufdaten und Hostbelegung.
Die übergebenen Ausgaben belegen Gates, fünf Integrationseinheiten, Matrix und Stempelprüfung.
Dieser statische Lauf führte keine eigenen Tests oder Messungen aus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fremdartefakt unter dem Namen der Komposition registriert ·
Fehlende Archivbindung überspringt Modulprüfung · Fehlende Teilnehmerdeklaration gilt als erfüllte Bindung ·
Kotlin-Zeile über 120 Zeichen.

## Verdikt

**Merge-blockierend:** Ja. F-1 bis F-3 betreffen die Freigabe eines unvollständig gebundenen Prozesses.

**Übergabe:** Implementer, danach unabhängige Nachschau zu F-1 bis F-3. Die DoD prüft der Verifier.

[lh]: ../../spec/lastenheft.md
[arc]: ../../spec/architecture.md
[spec]: ../../spec/specification.md
[mess]: ../plan/adr/belege/0023/messbericht-slice-564.md
[b]: ../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt
[modules]: ../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ReferenceModuleRegistry.kt
[setup]: ../../blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresReplayCatalogSetup.kt
[stores]: ../../blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStores.kt
[types]: ../../blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/types/TypeRegistry.kt
[r]: ../../iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/RecordEffectiveRoles.kt
