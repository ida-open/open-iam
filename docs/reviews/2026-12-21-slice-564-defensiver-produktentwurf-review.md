# Review-Report: slice-564, typisierter Produktvertrag und Abnahmeweg — 2026-12-21

**Review-Art:** Design und Plan, Machbarkeitsprüfung.

**Gegenstand:** `564-defensiver-produktentwurf-84d58336f.md` am erhaltenen Lieferstand `84d58336f`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- slice-564 §§2 und 5 im erhaltenen Zweig, V-1 des Berichts `2026-12-21-slice-564-verifikation.md`,
  spätere Testkanten-Verifikation, unabhängiger Abnahmeweg-Review.
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  Nr. 3, 6 und 7 samt Fitness Function,
  [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md),
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) und die angenommene Entscheidung zur
  Bindung eines Moduls bis zum letzten Schreiben auf Zweig `adr-0137` (`367d32777`) für den späteren Lieferstand.
- [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates).
- SPEC-125, SPEC-256, SPEC-301, SPEC-341, SPEC-428, SPEC-446, SPEC-470 und SPEC-542 Anm. 10.
- AGENTS.md §§3.1, 3.5 und 3.6, `harness/conventions.md` §Kritikalität,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen,
  `v7.0.0` · `regelwerk/modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz.
- Der Operator hat die ausdrücklich geänderte Abnahmeform abgelehnt. Maßgeblich ist der unveränderte Vertrag.

---

## Findings

Die Architect-Entscheidung weist keinen vollständigen Abnahmeweg aus. Zustimmung zum negativen
Machbarkeitsverdikt. Keine neue normative Festlegung und keine neuen Befunde gegen das gelieferte Produkt.

## Tragweite der Strukturverbesserung

| Gegenstand | Stärkere mögliche Strukturaussage |
|---|---|
| 1 — Modulbindung | Verwendung eines echten Verzeichnis- und Kompositionsnachweises. |
| 2 — Registrierung | Pflicht zur registrierten Komposition an produktiven Schreibgrenzen. |
| 3 — Bestandsentscheid | Pflicht zur vollständig geprüften Bindung am Löschlauf-Empfänger. |
| 4 — Leseausgang | Eindeutige Erfolgssorte als Voraussetzung der nachfolgenden Wirkung. |
| 5 — Austragen | Transaktions- und artefaktgebundener Leerheitsnachweis am Austragungseinstieg. |
| 6 — Ports | Pflichtfelder der konkreten Teilnehmerform und geprüfte Startbindung. |

Die verbleibende dynamische Semantik umfasst bei Nr. 1 und 3 die tatsächliche, vollständige Lese- und
Mengenentscheidung, bei Nr. 2 die tatsächliche Persistierung sämtlicher Module vor den realen Schreibgrenzen,
bei Nr. 4 die zuverlässige Abbildung der tatsächlichen Leseausgänge, bei Nr. 5 die vollständige physische
Bestandsprüfung und transaktionale Bindung sowie bei Nr. 6 die Auswahl der richtigen bedingten Teilnehmerform
und tatsächlichen Ports. Die Typform allein trägt diese Eigenschaften nicht. Eine passende negative
Architekturprüfung belegt die genau formulierte strukturelle Zusage. Sie lässt die ursprünglichen semantischen
Testbehauptungen bestehen, solange deren Fehlerklassen in den Nachweiserzeugern noch möglich sind.

## Zusätzliche persistenzseitige Invariante

Eine kanonische vollständige Eigentümerdeklaration und referenzielle Integrität könnten für deren tatsächlich
erfassten Datensätze die Registrierung erzwingen und eine Austragung bei vorhandenen Referenzen verhindern.
Die vorgeschlagene Generator-Fitness ist eine zusätzliche maschinell abweisbare Strukturaussage. Das reicht
weiter als eine bloße typisierte Übergabepflicht.

- **Toolchain.** SPEC-470, der Schema-Reader und die Schemaableitung unterstützen Fremdschlüssel mit `restrict`.
  Die vorhandenen Generator- und Integrationsfälle bilden einen realen Ausgangspunkt. Die Deklaration der
  Memory-Referenzimplementierung (`RecordDeclarations.kt`) weist FK-Ziele im installationsweiten Geltungsraum
  ausdrücklich ab. Das Registry-Ziel liegt gerade in diesem Raum. Die gemeinsame Port-/Double-Semantik
  und deren Vertragsfälle sind deshalb zu erweitern.
- **Vollständigkeit.** Aktuelle `PostgresSchema`-Ableitung und `SnapshotSchemaTables` tragen keine durchgängige
  Artefaktzuordnung der aus Typen abgeleiteten Tabellen. Die bestehende Spaltenform trägt keinen gebundenen
  konstanten Eigentümerwert. Eine vollständige neue Eigentümerregel berührt das Format beziehungsweise die
  Ableitung, reale Record-, Objekt- und Relationsspeicher, beide Adapter, Testkit und Schema-/Bestandsmigration.
  Eigenständige Persistenzadapter müssen den gemeinsamen Vertrag tragen. Der spätere Herkunfts-, Altbestands-
  und Bindungsvertrag auf Zweig `adr-0137` (`367d32777`) bleibt verbindlich.
- **Nr. 2.** Die referenzielle Zusicherung trägt physisch referenzierte Bestände. Die vollständige Registrierung
  sämtlicher gebundener Module schon bei Initialisierung, einschließlich leerer Module, und deren tatsächliche
  Speicherreihenfolge bleiben separate Zusagen.
- **Nr. 5.** Referenzielle Integrität kann eine Austragung mit vorhandenen zugeordneten Daten verhindern. Ein
  unvollständiger Lesbarkeits-/Leerheitsnachweis, unbekannte Herkunft, vollständiger Mandanten-/Tabellenumfang
  und das spezifizierte transaktionale fachliche Ergebnis brauchen darüber hinaus ihre tatsächliche Prüfung.
- **Nr. 1, 3, 4 und 6.** Die vollständige Bindungsentscheidung bei Wiederanwendung und Löschlauf, der konkrete
  fehlgeschlagene Leseausgang und die richtige bedingte Initialisierungsportmenge werden durch referenzielle
  Datenbankintegrität nicht nachgewiesen.

Die zusätzliche Invariante hat fachlich einen eigenen Sicherungswert. Die realen Generator- und Port-Belege
können ihre exakte neue Pflicht prüfen, sobald deren vollständige Deklarations-, Speicher- und Adaptersemantik
gebaut ist. Sie ersetzen nicht sämtliche sechs ursprünglichen Kausalbehauptungen. Eine isolierte Umsetzung
als Abschlussweg wäre daher trotz des möglichen strukturellen Sicherheitsgewinns nicht gerechtfertigt.

## Negativbefunde

- **Struktur.** Der Entwurf konzentriert die Verantwortung der Nachweiserzeugung und stärkt verpflichtende
  produktive Empfänger. Die fachlichen Vertragssätze, Fehlerausgänge und tatsächlichen Wirkungen bleiben bestehen.
  Die zusätzliche Herkunfts- und Bindungsentscheidung für den Folgestand ist ausdrücklich berücksichtigt.
- **Prüfträger.** `make architecture-check` und `make architecture-fixtures` sind vorhanden. Ihre dokumentierte
  Grenze sind symbolische Konstrukte, Kanten und Sollformen. Ein dedizierter Compiler-Negativtestträger für
  neue Nachweistypen ist im betrachteten gepinnten Bestand nicht ausgewiesen. Weder die vorhandenen statischen
  Sensoren noch Kotlin/JVM sichern die semantische Vollständigkeit dynamischer Mengen oder Transaktionen.
- **Reguläre funktionale Belege.** Die einschlägigen Unit-, Adaptervertrags- und E2E-Träger existieren. Insbesondere
  ist `InstallationModulesIntegrationTest` der physische Bestandsadaptertest, `ModuleRegistryPostgresTest` der
  Zusammenschaltungsdurchstich. Der unabhängige Verifier bestätigte die regulären Funktionen bereits.
  Die beiden E2Es für die Closure und die konkrete V-1-Nachweisforderung sind noch offen.
- **Historie.** Die Registry- und Portprüfverträge und vier einschlägigen Teilnehmerdeklarationen wurden in
  `4a427971a` eingeführt und blieben bis zum betrachteten Lieferstand unverändert. Der davor liegende Stand
  besitzt die neue API und Registry-Tabelle noch nicht. Die konkrete Artefakt-/Teilnehmerdeklaration und
  Komposition änderten sich in `77f5d8242` und später. Ein gewöhnlicher positiver Bestandsvergleich mit einem
  älteren Stand könnte eine eigenständige Zuordnungs- oder Anschlussaussage tragen. Eine geeignete beobachtete
  konkrete kausale Rot-/Grün-Paarung für die ausstehenden sechs V-1-Aussagen ist darin nicht identifiziert.
- **Regelwerk.** Eine echte neue strukturelle Fitness kann die stärkere, tatsächlich durchsetzbare Zusage prüfen.
  Eine Änderung der bisherigen fachlichen Fitness-Aussage bedürfte eines gemeinsam geprüften, ausdrücklich
  angenommenen stärkeren Produktvertrags. Diese Vorlage beweist keinen vollständigen solchen Weg. Der
  bestehende Vertrag bleibt maßgeblich; die verworfene alternative Belegform wird nicht weiterverfolgt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen

## Verdikt

Die unabhängige Prüfung bestätigt die mögliche defensive Verbesserung einschließlich der zusätzlich erwogenen
persistenzseitigen Invariante und deren begrenzte Tragweite. Für den
vollständigen Abschluss von slice-564 ist derzeit weiterhin kein konkreter, ausführbarer Abnahmeweg unter dem
unveränderten kausalen Prüfvertrag nachgewiesen. Der Entwurf erhält keine Freigabe zur Umsetzung als
Closure-Lösung. Eine spätere Wiederaufnahme setzt einen vollständigen, unabhängig bestätigten Weg voraus.
Die bestehende Produktverifikation wird weder wiederholt noch umgedeutet. V-1 bleibt offen.

**Übergabe:** Architect und Operator. Ausschließlich Quellen, Berichte, Toolverträge und Historie gelesen.
Keine Tests, Produktänderungen, neuen Slices oder Änderungen am Repository.
