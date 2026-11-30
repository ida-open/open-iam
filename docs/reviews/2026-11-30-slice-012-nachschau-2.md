# Review-Report: slice-012-review-objektmodell-prozesse — 2026-11-30, gezielte Prüfung

**Review-Art:** Spec-Review, gezielte Prüfung nach Ende-Regel 7 des Leitfadens: allein die Änderungen nach der
Nachschau (`2026-11-30-slice-012-nachschau.md`). Kein volles Review.

**Gegenstand:** der nicht festgeschriebene Arbeitsbaum über `a6f6175` auf `main`: Behebung von `N-1` bis `N-6`,
numerische Ordnung, Satz zum Prozesskern, Form der Korrelationskennung mit `SPEC-494`, Korrekturen zu `V-1` und `V-5`.

**Skill:** `.harness/skills/reviewer.md` Version 4 (Arbeitsbaum über `a6f6175`)
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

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

**Eingangs-Kontext:** Slice-Plan, Nachschau, Verifikationsbericht, die geänderten Stellen in `spec/`, die Diffs von
[`ADR-0046`](../plan/adr/0046-urheber-und-prozessbefehle.md) und
[`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) (beide `Proposed`), `docs/user/`, `slice-018`,
`slice-019`, `slice-020`, `AGENTS.md`. Die Richtungen hat der Nutzer entschieden; geprüft ist die Umsetzung.

Pfad-Kürzel: S = `spec/specification.md`, L = `spec/lastenheft.md`. Das Zitat ist der Anker. „Gate: nein“ heißt: kein
vorhandener Lauf bestätigt den Befund.

## Findings

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| T-1 | HIGH | Das Merkmal des Brokers entsteht in Schritt e) der Initialisierung, bevor diese noch scheitern kann; festgeschriebene Schritte bleiben, keine Operation entfernt es. Das Lastenheft bindet die Nutzung an eine erfolgte Initialisierung. **Szenario:** Eine Installation ohne Broker startet erstmals einen Prozess mit Messaging-Adapter; die Initialisierung scheitert in Schritt f) (Ablage anwenden) oder wird dort abgebrochen, der Betreiber stellt die alte Konfiguration wieder her. Nach dem Lastenheft hat kein Prozess mit Adapter initialisiert, die Zustellung im Prozess läuft weiter; nach der Spezifikation erhalten Verbraucher und wartende Instanzen der ganzen Installation nichts mehr, dauerhaft, mit allein einem `WARN`. `slice-019` führt den Rückweg, `slice-018` den versehentlich gebundenen Adapter; die gescheiterte Initialisierung nennt keiner. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | S · „dass die Installation einen Broker nutzt (SPEC-492 Nr. 7)“; L · „Als nutzend gilt sie, sobald ein Prozess“ | Gate: nein; `E2E-045` prüft allein die gelungene Initialisierung | Dauerhafte Wirkung vor Abschluss der Initialisierung |

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| T-2 | MEDIUM | Die neue Grenze zur festgelegten Form der Korrelationskennung steht allein bei [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung). Unbedingt bleiben „Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten“ ([`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) und [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)) und „Kein Ereignis … trägt … Namen“ ([`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)). Dass die Kennung beim Löschen stehen bleibt, sagt die Anwenderdoku, nicht das Lastenheft. **Szenario:** Mit festgelegter Form sendet ein Aufrufer `max.mustermann:42`; der Wert steht byte-gleich in Ereignis und Audit und bleibt nach dem Löschen. Die Abnahme nach [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) verneint, die nach [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) bejaht. Nicht HIGH: Die Grenze ist ausdrücklich entschieden, wirkt nur nach ausdrücklicher Festlegung, und beide Stellen führen zum selben Verhalten der Umsetzung. `slice-018` führt die Bedrohung, nicht den Widerspruch der Sätze. | [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung), [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | L · „Personendaten trägt, auch in Ereignissen, Audit und Protokoll“; L · „- e) Audit-Ereignisse tragen nur Kennungen“ | Gate: nein | Benannte Grenze nicht an der eingeschränkten Zusage |
| T-3 | MEDIUM | Das Lastenheft nimmt ohne Festlegung „eine UUID“ an, die Spezifikation allein die Textform in Kleinschreibung; kein Pflichtfall prüft eine UUID in Großschreibung. **Szenario:** Ein Aufrufer, dessen Plattform UUIDs groß schreibt, erhält bei jedem Aufruf `SCHEMA_VALIDATION_FAILED`; eine Umsetzung nach dem Lastenheft nähme ihn an. Die Anwenderdoku nennt die Kleinschreibung. | [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | S · „ist `correlationId` eine UUID in der“; L · „Die Korrelationskennung, die ein Aufrufer mitgibt, ist eine UUID“ | Gate: nein | Spezifikation weist ab, was das Lastenheft zulässt |

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| T-4 | LOW | `E2E-046` verlangt nach der Neuinitialisierung ohne Festlegung „ein erwartetes Ereignis“ mit der alten Kennung und `COMPLETED`, weist aber neue Commands mit ihr ab; woher das Ereignis im Lauf `embedded` kommt, sagt der Fall nicht. | [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | S · „danach Neuinitialisierung ohne Angabe und ein erwartetes Ereignis“ | Gate: nein | Prüffall ohne Auslöser |
| T-5 | LOW | Die Anwenderdoku nennt als Orte der Kennung Ereignisse, Audit und Protokoll; sie geht auch in Spans, in `ProvisioningCommand` zum Zielsystem und an die Workflow-Engine. | [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | `docs/user/komposition.md` · „Die Kennung steht in Ereignissen, im unveränderlichen Audit“ | Gate: nein | Aufzählung unvollständig |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| T-6 | INFO | Die andere Form wird weder im `InitializationReport` noch im Audit der Installation erfasst, anders als die übrigen Abweichungen; entschieden ist „ausdrücklich“, eine Erfassung nicht. | [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | S · „Alle Instanzen einer Installation führen denselben Wert; das Framework vergleicht ihn nicht“ | nein | Abweichung ohne Nachweis |
| T-7 | INFO | Nimmt ein Verbraucher dauerhaft nicht an, wächst die Outbox ohne Grenze, und die übrigen Verbraucher können in jedem Durchlauf den ganzen offenen Bestand erneut erhalten. Beides ist benannt; `slice-018` führt das Wachstum. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | S · „nichts wird verworfen. Eine dauerhaft“ | nein | Benannte Folge |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Gleiche Verbraucher als Voraussetzung (`N-1`), Satz zum Prozesskern | geprüft: Lastenheft, `SPEC-492` Nr. 3 g), `docs/user/komposition.md` sagen dasselbe; ohne Befund |
| Merkmal des Brokers (`N-2`): Sperre gegen laufende Prozesse | geprüft: Abschluss und Anlegen schließen sich aus; über T-1 hinaus ohne Befund |
| Scheiternde Verbraucher (`N-3`) | geprüft: wartende Instanzen hängen an `handledAt`, nicht an Verbrauchern; Metrik, Log, `E2E-044`; über T-7 hinaus ohne Befund |
| `PROCESS_CLEANUP` (`N-4`) | geprüft: Auslöser, Abstand, Gruppe, gesperrter Mandant, `SPEC-428`, `SPEC-486`, `REG-E2E-015`; erwartete Ereignisse wachsen nicht über die Frist hinaus; ohne Befund |
| Sperrreihenfolge (`N-5`) | geprüft: Korrelationskennung nach Objektzeilen und vor Instanzen; Merkmal nach dem Mandantensatz, sein Anlegen hält keine weitere Sperre; kein Verklemmungspfad gefunden |
| Grenze beim Warten (`N-6`) | geprüft: Festhalten jedes verarbeiteten Ereignisses, `expiresAt` ab Verarbeitung und die Sperre je Korrelationskennung tragen die Zusage mit den zwei genannten Grenzen; ohne Befund |
| Numerische Ordnung | geprüft: kanonische Textform für Datum und Zeitpunkt ordnet zeitlich, Zahlen numerisch, `REG-E2E-016`; ohne Befund |
| Korrelationskennung gegen Pseudonymisierung | geprüft: Das Framework bildet keine Kennung aus Attributwerten und vergibt selbst allein UUIDs; Löschen und Audit-Inhalt siehe T-2 |
| `V-1`, `V-5` | geprüft: Warten, `UNSUPPORTED_CONTRACT_VERSION`, `process.read`, `recalculation.resume` in `docs/user/`; Schritt 4 von [`LH-FA-09.a`](../../spec/specification.md#lh-fa-09a--framework-als-eingebundene-bibliothek) nach „ohne Netzwerk gilt für den Kern“; ohne Befund |
| `spec/lastenheft.md`, geänderte Stellen | geprüft: Decken-Regel ohne Befund; über T-1 bis T-3 hinaus nur Zusagen, Grenzen und Voraussetzungen |
| `spec/architecture.md` | geprüft: Zeile zur Zustellung der Ereignisse, ohne Befund |
| `docs/plan/adr/`, geänderte Stellen | geprüft, ohne Befund |
| `docs/user/`, geänderte Stellen | geprüft, über T-1 und T-5 hinaus ohne Befund |
| `docs/plan/planning/open/` (`slice-018` bis `slice-020`) | als Kontext gelesen, nicht eigens geprüft |

## Grenzen des Laufs

- Der Stand der Nachschau ist nicht festgeschrieben; die Änderungen danach sind über die genannten Gegenstände
  bestimmt, nicht über einen Diff zwischen beiden Ständen.
- Kein Verhalten eines Fremdsystems ist nachgemessen; kein Netz, keine Container; die Pflichtfälle sind ohne Code nicht
  ausführbar.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Dauerhafte Wirkung vor Abschluss der Initialisierung · Benannte Grenze nicht an der
eingeschränkten Zusage · Spezifikation weist ab, was das Lastenheft zulässt · Prüffall ohne Auslöser · Aufzählung
unvollständig · Abweichung ohne Nachweis · Benannte Folge

## Verdikt

**Merge-blockierend:** ja, wegen T-1. Nach Ende-Regel 7 wird allein das HIGH behoben, danach gilt Ende-Regel 5. T-2 und
T-3 gehen in einen Slice in `open/`.

**Übergabe:** Findings gehen an den Autor der Korrekturen; die Finding-Klassen in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.
