# Review-Report: slice-289 — Gezielte Nachschau — 2026-12-21

**Review-Art:** Gezielte Code-Nachschau des konstruktiven Produkt- und Struktur-Reviews.

**Gegenstand:** `debfc25b3d0276ee23a3992f255dc8a7cc888b9e`, Korrekturen am Produktzwischenstand
`e09d3d123` und am ergänzten Strukturstand `a95a8755b` samt eingefrorenen Quell-/JVM-Berichten beider JDKs.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §3, [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  SPEC-005 Nr. 7, SPEC-440 Nr. 6 g), SPEC-441 Nr. 3 a) (2), SPEC-082, SPEC-282 Nr. 4, SPEC-446 Nr. 3 i),
  SPEC-301 Nr. 5 b), SPEC-401 Nr. 4 f) und SPEC-386 Nr. 6.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), AGENTS.md §§3–6.
- [Produktzwischenreview](2026-12-21-slice-289-adr-0145-code-review-zwischenstand.md) und
  [ergänzendes Strukturreview](2026-12-21-slice-289-adr-0145-struktur-code-review.md).
- Nachschau auf den stabilen Commits mittels `git show`, `git diff` und den eingefrorenen Berichten der wirklichen
  gebauten Hauptartefakte. Die regulären Tests sind laut Implementer-Handoff erfolgreich auf beiden JDKs.
  Der Formabgleich dieser Nachschau liest die tatsächlichen Ausgaben. Keine eigenen Testläufe.

---

## Findings

Die konkret beanstandeten Fach- und Formorakel der vorangegangenen Prüfung sind behoben.
Keine neuen fachlichen oder korrektheitsrelevanten Findings im Gegenstand dieser gezielten Nachschau.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Sperrzustandsorakel | Die tatsächliche neutrale Reentry-Vormerkung erhält den Zählerwert und den gehaltenen Modus, geprüft mit zweiter regulärer Transaktion und bestehendem LockSubject. Der Abgleich aus `a95a8755b` bleibt gültig. |
| F-2 · Endliche Wertorakel | Die unabhängigen Listenbelegungen und die tatsächliche vollständige Marker-Menge einschließlich mehrerer neuer Kennungen, Duplikat und Altfestlegung sind in `a95a8755b` beobachtbar. |
| F-3 · Erasure-Wirkung | Die konkrete `Basiskomposition.moduleRecords`-Konstruktion und `recordStores`-Bindung, die Ressourcenableitung und der tatsächliche PostgresRecordStore- und RecordErasure-/TableErasure-Pfad stehen im Körperinventar. Die getrennten expliziten Ortsregeln prüfen diese realen Kanten. Die legitime Löschwirkung und Scope-Bindung bleiben erhalten. |
| F-4 · Vollständiger Körper | Die tatsächlich gelesene Switch-Zuordnung einschließlich Default wird vollständig gehalten. Die jeweilige dynamische Aufrufstelle trägt das symbolische Bootstrap-Ziel und die geordnete tatsächliche Argumentliste. Die neuen neutralen Mehrzweig- und Lambdaformen werden wirklich kompiliert und beobachtet. |
| F-5 · Quellen- und Tx-Klammern | Die tatsächlichen Körper der Reader-Quellbrücke `RulePackageReader.content`, der `RulePackageCatalog.transaction`-/`attempts`-Routinen, `ProcessKernel.retrying`, `held` und `readLeasedDefinition` samt konkreten zugehörigen Brücken liegen im Formbericht. Ihre Referenzen, Tx-/Instanzwerte und geschlossenen Abläufe sind gegen den bereits geprüften Produktcode gelesen. |
| Neutrale Formen und tatsächliche Bindung | Beide JDKs weisen zwölf konkret erwartete neutrale Formbefunde aus, einschließlich Mehrzweig-, Bootstrap-, Mehrwertprojektions- und wiederhergestellter Quellenform. Die zusätzlichen Projektionsbeispiele beobachten dieselbe Signatur bei anderer mehrteiliger Projektionsform. Die direkten Regelberichte sind leer. |
| Gemeinsame Sollform | Je JDK stimmen 2602 tatsächliche Formen mit der gemeinsamen und der jeweils JDK-spezifischen Sollform vollständig überein. Je JDK wurden gegenüber dem vorausgegangenen Bericht 71 Einträge ergänzt, 125 JVM-Einträge geändert und keiner entfernt. Die Java-Quellformberichte sind gegenüber dem vorigen Stand unverändert, die JVM-Körperberichte beider JDKs bytegleich. Die konkreten Formänderungen gehören zu F-3 bis F-5. |
| Tatsächlicher Abort-Auditzeitpunkt | Der reguläre PG-Träger liest je tatsächlich abgebrochener Instanz den späteren Abort-Zeitwert, verwendet eine von der Aktivierung verschiedene Uhr mit Submillisanteil und vergleicht den vollständig gespeicherten Zeitpunkt. Der direkte SQL-Leseweg entspricht der gespeicherten Milliszeit samt Submillisrest in `PostgresAuditRows.readTime` und dem Schreibformat von `AuditJson.timestamp`. Die tatsächliche PG-Ausführung ist Teil der separaten Abnahme. |
| Fachlicher Produktstand | Das Korrekturdelta enthält keinen neuen fachlichen Produktcode. Der bisherige unabhängige Produktabgleich bleibt gültig. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein aus der gezielten statischen Code-Nachschau. Alle fünf konkreten Prüfungsbefunde
sind behoben. Die unabhängige DoD-Verifikation einschließlich der tatsächlichen weiteren Adapter-, PG- und
E2E-Läufe und der bestätigten Gleich- oder Höherwertigkeit des vollständigen konstruktiven Nachweises bleibt fällig.

**Übergabe:** Der Bericht geht an Implementer, Planner und Verifier. Die gezielte Nachschau hat keine
Produkttests, Änderungen an fachlichen Schutzregeln oder Lifecycle-Entscheidung ausgelöst.
