# Review-Report: slice-545 – wertgebundene Herkunft R2 – 2026-12-21

**Review-Art:** Gemeinsames Design- und Spec-Review.

**Gegenstand:** R2 des Entwurfs zur wertgebundenen Herkunft auf `2e044c0fa`,
`/tmp/545-wertgebundene-herkunft-r2/proof-of-design.md`, zugehöriger Proposed-ADR-Entwurf und Spec-Patch.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- `slice-545`, [ursprüngliche Verifikation](2026-12-20-slice-545-verifikation.md),
  [Invariantenprüfung](2026-12-21-slice-545-invariantenpruefung.md) und
  [Verifikation der dritten Stufe](2026-12-21-slice-545-stufe3-verifikation.md).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- SPEC-401 Nr. 3 und 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5, SPEC-443, SPEC-454, SPEC-460.
- `AGENTS.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-11-verification.md` und
  `regelwerk/modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz.
- Operatorbedingung: vollständiger bisheriger Schutz- und Abnahmevertrag, bestätigter Weg vor weiterem Produktbau.

---

## Findings

Die konkreten Erzeuger der direkt wertgebundenen Herkunft sind für eine lokale Herleitung auf dem vorgesehenen
Produktstand bestimmbar. Die bestehende ursprüngliche F-1-Abnahme bleibt explizit offen. R2 nennt den vollständigen
historischen Konstruktionssatz als noch zu beweisende Verpflichtung.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Struktur-Fitness offen. | Modul 13 | Entwurf §Kausale Fitness | nein | Prüfform fehlt |

Die geplante strukturelle Regel für den autoritativen Konstruktor- und Aufrufkreis ist noch zu spezifizieren.
Am Basisstand dient `mode: exact` ausschließlich den Sollformen zweier Gradle-Kotlin-Skripte. Die tatsächlich
verwendbare Strukturprüfung für den neuen Typ-/Aufrufkreis ist damit noch nicht gezeigt. Der bekannte Quelltext-
prüfer trägt seine strukturelle Zusage, ergänzt durch Compiler und unabhängiges Review des tatsächlichen Codes.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Beibehaltene Portformen und semantische Zusagen | geprüft, ohne Befund |
| Direkter Wertpfad, Ausdrucks-/Operatorumfang | geprüft, konkreter lokaler Nachweisweg |
| Geltungsbereich der Kernprüfung und Altbestand | geprüft, ohne Befund am Zielbild |
| Autoritative Vorbereitung und Wirkung | geprüft, nachvollziehbarer interner Zuschnitt |
| Fachlich vollständige historische Herausführung zur Schutzentscheidung | geprüft, Beweisobligation bleibt offen |

Die bisherigen Portformen bleiben in R2 bestehen. Die tatsächliche ausgelieferte direkte Auswertung soll Ergebnis
und Abhängigkeiten aus ihrer gemeinsamen internen Wertrepräsentation ableiten. Die fakultative Diagnose bleibt als
zusätzlicher beobachteter Vergleich erhalten. Die Semantik anderer zulässiger Adapter bleibt deren Portvertrag.
Der Spec-Entwurf qualifiziert die zusätzliche ausgelieferte Konstruktionszusage entsprechend. Die interne geprüfte
Befehlsgrundlage gilt für die frische Standwahl nach dem jeweils maßgeblichen Kandidatenvertrag.

Der geschlossene private `Evaluator`-Typ, der tatsächliche direkte Leseweg und die zentrale bereits eager
ausgewertete Argumentliste erlauben eine lokale vollständige Herleitung der wertgebundenen Positionsherkunft.
Die Tabelle der vorhandenen 35 Operatoren, die Sonderzustände und die Typumformung sind konkrete unabhängige
neutrale Prüfansätze. Der Beweis über den tatsächlich gebauten Konstruktor- und Auswertungspfad ist mit der
vorhandenen Toolchain und unabhängiger fachlicher Herleitung ausführbar. Eine neue universelle Verifikationstoolchain
ist dafür nicht erforderlich. Der Entwurf berücksichtigt die abweichenden bereits zulässigen generischen
Relationen-/Collection-Profile und die noch nicht produktiv hinzugekommene Ausdrucksform `result`.

Die vollständigen Feld-, Entscheidungs- und Wegbezüge bei der gespeicherten Feldherkunft haben eine andere Bedeutung
als die Menge der tatsächlich gelesenen Attributkennungen. Die historische Ursachenermittlung verwendet letztere im
Vertrag der Versionsfolge sowie der zugehörigen fachlichen Umstände. Die Vorlage unterscheidet diese Projektionen.
Sie zeigt eine tatsächlich prüfbare Herleitung für den direkten Wertpfad und definiert die benötigte Folgepflicht.
Der konkrete lokale historische Erhaltungs-/Vollständigkeitssatz zur Übernahme der benötigten Ursachen über die
Feld-/Weg- und Versionsbelege bis in die tatsächliche geschützte Entscheidung ist aber noch nicht nachgewiesen.
Die vorhandenen historischen Fälle tragen bestimmte konkrete Zustände. Die vorgesehene gewöhnliche PostgreSQL-
Rollenkomposition kann die tatsächliche neue Kette im legitimen Fall zeigen. Die Verifikation der fachlichen
Vollständigkeit und des Zusammenhangs mit der spezifischen Schutzabnahme bleibt eine eigenständige Pflicht.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfform fehlt.

## Verdikt

**Merge-blockierend:** ja. R2 enthält einen konkret ausführbaren stärkeren lokalen Konstruktions- und Nachweisansatz.
Die neue Produktstruktur verbessert die Grundlage einer fachlichen Kompositionsbegründung. Ein vollständiger
Abschlussweg unter dem unveränderten ursprünglichen F-1-Vertrag ist noch nicht bestätigt. Die tatsächliche
Gleich- oder Höherwertigkeit einer neuen Nachweisform wäre erst am vollständigen tatsächlichen Beweisbestand zu
beurteilen. Die ursprüngliche spezifische PostgreSQL-Abnahme, die kausale Belegpflicht und alle weiteren
Sicherheitsanforderungen bleiben gültig. Der Review hat keine Tests ausgeführt und das Produkt nicht geändert.

**Übergabe:** Architect und Operator erhalten die bestätigte lokale konstruktive Prüfbarkeit, den Struktur-Fitness-
Befund und die verbleibende konkrete fachliche Beweisobligation. Keine Freigabe zur behaupteten vollständigen Closure.
