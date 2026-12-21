# Review-Report: slice-564, konstruktive Modulbindung R4 — 2026-12-21

**Review-Art:** Code, Ergänzung des statischen Produktreviews.

**Gegenstand:** `7c65626bf`, Delta seit `f34ffe629` und Abgleich mit
[ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md).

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
> auf den **geprüften Gegenstand** ist davon nicht betroffen — er zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Zwischenreview `f34ffe629`; slice-564 §3,
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, 6
  und 7, [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), ARC-103, AGENTS.md §§3–6,
  Reviewer v12.
- SPEC-125 g) (7)–(9), SPEC-341 Nr. 1 i), SPEC-428 Nr. 8, SPEC-441 Nr. 2, Nr. 4 a) und Nr. 9,
  SPEC-446 Nr. 5. Suchausdrücke `InstallationManifestStore`, `ModuleRegistry`, `RegisteredComposition`,
  `EmptyModuleProof`, `BoundInitializationParticipant`, `activeBinding`, `readComplete`, `requiredPorts`,
  `PERS-CT-31`, `PERS-CT-32`, `PERS-CT-33`.
- Bericht der bisherigen Verifikation mit V-1; die darin genannten sechs konkreten Fitnesszusage-Gegenstände.
  Der Implementer meldet `make test` Exit 0 auf JDK 21 und 25. Dieser statische Review läuft über committete
  Quellen, getrennt vom ändernden Arbeitsbaum, und führt keinen Lauf aus.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 (Zwischenreview) | MEDIUM | Die Bootstrap-Fehlerform bei gescheitertem Registrierungs-/Commitrücklauf bleibt an diesem Stand offen. Die Korrektur ist dem Implementer übergeben. | SPEC-428 Nr. 4, SPEC-441 Nr. 2 e) | `IdentityArchiveStartup.kt` · `return modules.register(participants)`; `BlfModelComposition.kt` · `moduleRegistry.register()` | Ja, regulärer technischer Fehlerrücklauf. | Technischer Registrierungsfehler ohne Bootstrap-Ausgang |
| F-2 | MEDIUM | Die Fitness prüft die tatsächlichen Java-Kernfunktionen und ausgewählte produktive Empfänger. Der reguläre Empfänger der vollständigen Verzeichnislesung und der Mengendifferenz mit der anschließenden Resultatbindung gehört bislang nicht zu der geprüften Empfängerform. | [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) Nr. 6 und Fitness Function | `ManifestWiringTest.kt` · `der tatsächliche Engine-Empfänger verwendet die nachgewiesenen Kernfunktionen`; `ModuleRegistry.kt` · `activeBinding` | Ja, neutrale lokale Strukturprüfung der vollständigen Empfängerform und Reichweite der produktiven Klassenpfade. | Vertrag der konstruktiven Empfängerform unvollständig |

## Abgleich der sechs Gegenstände der bisherigen V-1

| Gegenstand | Statischer Befund zum tatsächlichen R4-Produkt und den Prüforakeln |
|---|---|
| Verzeichnisgebundener Entscheid | `referenceModuleRegistry` benutzt die tatsächlichen Ressourcenspeicher und Providerzuordnungen. `activeBinding` verwendet die tatsächliche Leseantwort und die exakte Mengendifferenz. Die Produktfälle prüfen den registrierten Bestand einschließlich leerer Module; die vollständige Empfänger-Fitness ist F-2. |
| Registrierungs- und Startbindung | Additive Registrierung und vollständiger Rücklauf in derselben aktiven Transaktion. Der private Freigabewert entsteht nach bestätigtem `UnitOfWork.execute`; seine Teilnehmerliste entspricht exakt den in der tatsächlichen Moduldeklaration enthaltenen Teilnehmerinstanzen. Die beiden Kompositionen verbrauchen ihn am tatsächlichen Start. F-1 betrifft dessen technische Fehlerform. |
| Exakte fehlende Menge und Resultat | `ModuleBindingKernel` enthält die geschlossene attribuierte Mengenoperation. `ModuleBindingLawsTest` prüft die elementweise Relation über beide Namen und die vollständige endliche Kombination der Mengen. Der tatsächliche Konsument ist fachlich korrekt, seine strukturelle Prüfung ist F-2. |
| Verzeichnis-Lesefehler | Der dedizierte Store bindet Zählung und Paging an denselben Sperrpunkt, prüft Eindeutigkeit und Kardinalität. `ModuleBinding.Unreadable` erhält die Ursache; der normale Kern- und Portfall belegt den Fehlerausgang und die unveränderte Fachwirkung. Die konkrete Empfängerform gehört zu F-2. |
| Vollständige Tabellenbeobachtung und Austragen | Der tatsächliche Adapter liest alle aus der Ressourcen-/Snapshotquelle abgeleiteten Tabellen beziehungsweise logischen Satzarten. Unabhängig aufgezählte Solltabellen in beiden Vertragsaufbauten schließen Ressourcen-, Objekt-, Historien-, Relations- und Formentabellen ein. Die Wertgesetze prüfen Domänengleichheit, Eindeutigkeit, Ergebnisart und API-Fabrik. Der normale Entfernungsempfänger benötigt den aktiven zugeordneten Befund; die beobachtete Registry-Zeile bleibt Vergleichsgegenstand. |
| Teilnehmerpflichten | Die 15 endlichen Kombinationen aus den vier Modulverträgen folgen der unabhängigen normativen Tabelle. `InitializationPortPlan` hält Grundpflichten und aktive Gruppen unveränderlich. Der Java-Kern und die API-Projektion erfüllen dieselbe Relation. `BoundInitializationParticipant` bindet die nachgewiesenen Verpflichtungen und tatsächlichen Laufzeitinstanzen. Der registrierte Start bindet exakt diese Teilnehmer; der positive Aufruf und der reguläre fehlende Portfall sind vorhanden. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine`, `blf-api` | Geprüft. Tatsächlicher Registrierungsbeleg, immutable Plan- und Bindungswerte, geschlossene Java-Mengenoperationen und API-Leerheitsfabrik stimmen am Produktstand überein. F-2 betrifft die Empfänger-Fitness. |
| PostgreSQL-Adapter und Memory-Adapter | Geprüft. Aktualisierte Memory-Historienlesung konsumiert `ObjectVersionWithProvenance.instance`. Die regulären Vertragsaufbauten und der unabhängige Erwartungsbestand benennen die vollständige Tabellendomäne für die deklarierte Fixture. |
| `referenzanwendung`, Komposition | Geprüft. Registrierung und die späteren Startaufrufe gehören zur selben tatsächlichen Modul- und Instanzdeklaration. F-1 betrifft die technische Fehlerform. |
| `iam/application`, Teilnehmerverpflichtungen | Geprüft, ohne weiteren Produktbefund. Die endlichen Bedingungen und die an den Modulvertrag gebundenen Instanzen sind im aktuellen Umfang tatsächlich vorhanden. |
| Struktur- und Vertragsprüfungen | Die Testbindung liest tatsächliche Java-Hauptquellen, Klassenpfade und JDK-Symbole; `javap` stammt aus der gepinnten Test-JDK-Toolchain. Neutrale Quell-, Wert- und Empfängerfälle sind vorhanden. F-2 beschreibt den noch fehlenden Anschluss der regulären Bindungsentscheidung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen:** Technischer Registrierungsfehler ohne Bootstrap-Ausgang · Vertrag der konstruktiven
Empfängerform unvollständig.

## Verdikt

Die bisher bearbeitete Startbeleg-/Teilnehmerkopplung ist am R4-Produktstand bestätigt. Die verbleibenden
zwei MEDIUM gehen an den Implementer zur konkreten Korrektur. Keine weitere fachliche Produktabweichung
im geprüften Delta. Die endgültige Verifikation des stärkeren Nachweises für die sechs V-1-Gegenstände
und die Laufbelege sind Gegenstand der unabhängigen Verifier-Rolle. Eine Teilablösung der bisherigen
Fitness Function setzt deren vollständigen positiven Nachweis und die ausdrückliche Entscheidung voraus.
