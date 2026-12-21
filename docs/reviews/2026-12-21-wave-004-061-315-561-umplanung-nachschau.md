# Review-Report: W4-Umplanung 061, 315, 561 — 2026-12-21 — Nachschau

**Review-Art:** Gezielte Nachschau des gemeinsamen Norm-/Planreviews gegen Spec, ADR und Hard Rules.

**Gegenstand:** R2-Planschnitt auf `d91a0a5db`, Patch-SHA-256
`341bb7516a7864ed70bd583e9bc79220ae0e4d96142fb7591c60982c2764a046`.

**Skill:** `.harness/skills/reviewer.md` · **Modell:** Codex · **Datum:** 2026-12-21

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

- [Erstbericht der gemeinsamen Umplanung](2026-12-21-wave-004-061-315-561-umplanung-review.md).
- Vergleich der festen R1- und R2-Fassungen der Pläne mit den geltenden Spec-/ADR-Stellen.
- SPEC-078/081/082/299/304, SPEC-125 g), SPEC-341 Nr. 1 c), SPEC-362 Nr. 4–6, SPEC-402 Nr. 7,
  SPEC-411 Nr. 2, SPEC-424 Nr. 1 g), SPEC-441 Nr. 4 g)/9 und SPEC-542 Anm. 10.
- [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

## Findings aus der ersten Runde

| ID | Kategorie | Ausgang | Nachgeprüfter Beleg |
|---|---|---|---|
| F-1 | MEDIUM | geschlossen | 061 §2/§3 nennt den tatsächlichen öffentlichen Vertragsaufbau, die gemeinsame Testkit- und PG-/Memory-Bindung, anwendbare Isolationsfälle, Objekt-/Mandantenträgerentfernung und die gezählte Erasure-Operation. Der Teil-Vermerk erfolgt über vorhandenen ContractCase.partial in den tatsächlichen Berichten. 315/561/563 benennen jeweils ihre Ergänzung und den zu diesem Stand offenen Rest. 562 entfernt den Teil-Vermerk erst nach tatsächlich beobachteter vollständiger Fallmenge beider Adapter. |
| F-2 | MEDIUM | geschlossen | 315 §2 Nr. 2 unterscheidet den regulären tatsächlich bestehenden Zugriff mit Beziehung und den vorgemerkten Zugriff ohne Beziehung gemäß F77(j). Die vorhandenen Fach-, Ereignis-, Audit-, Herkunfts- und Bestandsbelege sind konkret zugeordnet. 561 übernimmt die bereits nachgewiesenen Fälle und behält seine eigenen übrigen Wege. |
| F-3 | MEDIUM | geschlossen | 315 §2 Nr. 2 übernimmt ausdrücklich die ursprünglichen besonderen Kausalbelege jedes tatsächlich vorgezogenen Access-/Link-Wegs einschließlich der F77-Belege. Sie sind vor der Closure von 315 einzeln nachzuweisen. 561 prüft ihren Erhalt am erweiterten tatsächlichen Produktstand und belegt alle verbleibenden eigenen Wege. Keine neue Nachweisform festgelegt. |
| F-4 | MEDIUM | geschlossen | 315 §2 Nr. 3 und §3 nennen die tatsächlichen produktiven Transportträger, ihre Lebenszyklusbindung und den regulären Nachweis mit separater Archivdatenbank: bestätigte Ausbuchung, Rückstand, Wiederaufnahme und der vollständige bereits geschuldete Transport- und Betriebsbeobachtungsvertrag. 460/510 verwenden diesen Träger an ihren neuen fachlichen Aufrufstellen. Der vollständige Initialisierungsbericht bleibt bei 522. |
| F-5 | MEDIUM | geschlossen | 315 §3 nennt die echte Regelkonfiguration `.a-check.yml`, den vollständigen neutralen normierten Beispielsatz, erwarteten Bericht, tatsächliche Hauptquellenprüfung, reguläre Fixture-Prüfung sowie die zugehörigen Sensor- und Reviewgrenzen. Die Fachschreiber erscheinen gemeinsam mit ihrem vollständigen ersten Architektur-Nachweis. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R2 gegen R1 und geltende Normen | Ausschließlich F-1 bis F-5 konkretisiert. Alle ursprünglichen Lieferwerte, F77/READY, Transaktions-, Modul-, Sicherheits-, E2E-, Gate- und W4/W5-Abgrenzungen bleiben bindend. Kein neuer fachlicher Entscheid, keine Abnahmelockerung oder vorweggenommene Closure. Geprüft, ohne weiteren Fachbefund. |
| Reale vorhandene Aufbau-/Berichtspfade | ContractCase.partial existiert im tatsächlichen Testkit; `MemoryPersistence.kt`, `MemoryContracts.kt`, `PersistenzVertragsfaelleTest.kt`, `ContractReport.kt` und der bestehende geschlossene Portkatalog sind konkret zugeordnet. Die tatsächliche Architekturprüfung hat ihre Regelkonfiguration und ihre Beispiel-/Berichtsträger ausdrücklich gebunden. Geprüft, ohne weiteren Fachbefund. |
| Startfolge und Schreibpfade | 061 → 315 → 566 → 561 → 563 → 562 und die separat vorgesehenen W5-Aufrufstellen sind unverändert. Kein neuer Zyklus, keine zusätzliche Vorziehung der W5-Entstehungsarbeit. Je Slice weiterhin höchstens drei Lieferpunkte. Geprüft, ohne weiteren Fachbefund. |
| Form | Redaktioneller Hinweis an den Hauptagenten: Zwei nackte ADR-Referenzen in der 315-Dateitabelle und im §3-Architekturabsatz werden beim Übernehmen als bestehende Definitionslinks geführt. Die fachlich geprüfte Fassung bleibt unverändert. |

## Summary

| Kategorie | Anzahl neu |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Verdikt:** Die fünf MEDIUM-Befunde sind geschlossen. Die gemeinsame Umplanung ist
freigabefähig. Erst nach tatsächlicher Operatorentscheidung folgt der Anspruch für die
vorgesehene Baufolge. Alle bisherigen fachlichen und besonderen Nachweispflichten bleiben bindend.

Tatsächliches `git apply --check --whitespace=error-all` auf aktuellem main (`d91a0a5db`) Exit 0.
Reiner statischer Planreview, keine Repository-Änderung und kein Build-/Testlauf.
