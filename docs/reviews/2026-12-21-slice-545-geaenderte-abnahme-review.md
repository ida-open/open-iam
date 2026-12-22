# Review-Report: slice-545 – geänderte Entwicklungsabnahme – 2026-12-21

**Review-Art:** Design- und Plan-Review.

**Gegenstand:** `/tmp/545-abnahme-beschluss-nichtinvasiv.md`, Basis `2e044c0fa`.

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

- `slice-545` §2, §3 und §7 sowie [ursprüngliche Verifikation](2026-12-20-slice-545-verifikation.md).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
  [LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung).
- SPEC-401 Nr. 4, SPEC-402, SPEC-056, SPEC-057, THR-046, SEC-53, POL-E2E-038.
- `AGENTS.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-11-verification.md`.

---

## Findings

Die Entscheidungsvorlage ändert bewusst die vertragliche Reichweite der Entwicklungsabnahme. Sie weist die fehlende
Gleichwertigkeit korrekt aus. Der Operator hat diese Option inzwischen abgelehnt. Die bestehende Verifikation und
sämtliche Sicherheitsnachweispflichten behalten ihre Geltung.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Release-Sperre besitzt keinen Laufbeleg. | [LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) | Vorlage §4 | nein | Fehlender Sensor |

Die geplante konkrete Release-Sperre gegen die fehlende ursprüngliche Pflichtprüfung ist als künftige Aufgabe
beschrieben. Die Release- und Security-Nachweis-Gates stehen erst in `slice-513` und `slice-518` aus.
Die Vorlage enthält
keine geprüfte konkrete Umsetzung der zusätzlichen Release-Bindung. Eine abgeschlossene Entwicklung unter diesem
Vertragswechsel würde daher erst eine entsprechende tatsächliche normative und technische Absicherung voraussetzen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Archivierte Laufbelege | geprüft, ohne Befund |
| Zuordnung und Aussagegrenzen der regulären Fälle | geprüft, ohne Befund |
| Fachliche Sicherheits- und Release-Anforderungen | Fortgeltung sachgerecht ausgewiesen |

Alle drei angeführten SHA-256-Werte des PostgreSQL-Archivs auf `2e1f4b794` stimmen. Der zusätzlich herangezogene
reguläre Genehmigungspflicht-Fall in `ProzessTest` ist PASS. Seine Assertions prüfen tatsächlich fehlende Zuweisung,
Relation, Wirkungsereignisse und Aufträge sowie Fehlerabschluss und das Abweisungs-Audit. Die Ablehnung beruht auf der
Genehmigungspflicht. Eine Aussage über vollständige historische Herkunft und deren Verwendung in der speziellen
Selbstausschlussentscheidung trägt dieser Beleg nicht. Die beiden anderen PostgreSQL-Fälle und der tatsächlich
korrelierte zulässige Speicherprozess von Stufe 3 bestätigen weiterhin ihre jeweiligen konkreten Fachwirkungen.

Die produktiven Auswertungs- und Standwahldateien haben sich seit `2e1f4b794` geändert. Beide vollständigen E2E-Läufe
auf dem endgültigen integrierten Stand bleiben erforderlich. Die ursprüngliche F-1-Belegpflicht lässt sich aus den
zusätzlichen Beobachtungen allein nicht ableiten. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) und
[LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung), die geprüfte Gegenmaßnahme
zu THR-046 und ihre Pflichtprüfungen sind maßgeblich. Eine Risikoakzeptanz nach SPEC-056 kann fehlende Pflichtprüfungen
nicht ersetzen. Das gilt auch bei einer geänderten Harness-Konvention.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlender Sensor.

## Verdikt

**Merge-blockierend:** ja. Unter dem weiterhin gültigen vollständigen Abnahmevertrag ist F-1 offen. Die vorgeschlagene
reduzierte Abnahme ist nicht angenommen worden. Die zusätzliche reguläre PostgreSQL-Beobachtung ist ein bestätigter
Teilbeleg der bestehenden Sicherung. Eine vollständige F-1-Bestätigung ergibt sich daraus noch nicht.

**Übergabe:** Architect und Operator erhalten die belegte Reichweite der regulären Produktionsfälle. Der Review hat
keine Tests ausgeführt und das Produkt nicht geändert. Die weitere fachliche Klärung folgt dem vollständigen Vertrag.
