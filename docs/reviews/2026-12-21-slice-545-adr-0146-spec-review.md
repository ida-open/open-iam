# Review-Report: slice-545 – konstruktiver Nachweis der Schutzwirkung – 2026-12-21

**Review-Art:** Gemeinsames ADR- und Spec-Designreview.

**Gegenstand:** R2 des Entwurfs zur präzisierten Fitness unter `/tmp/545-adr-0146-fitness-r2/` auf `d2e778ef2`,
Stärkematrix, Spec-Patch und tatsächlicher unabhängiger Verifikationsbericht. Alle neun Manifestwerte stimmen.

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

- `slice-545`, `slice-300` und `slice-543`, tatsächliche Verifikation auf `d2e778ef2`.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
  [LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung).
- SPEC-401 Nr. 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5, SPEC-054 bis 057, THR-046, SEC-53,
  POL-E2E-038. `AGENTS.md`, Harness-Konventionen, `v7.0.0` · `regelwerk/modul-11-verification.md` und
  `regelwerk/modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz.

---

## Findings

### F-1 · MEDIUM · Reichweite des Stärkenurteils

- **Quelle:** Tatsächlicher Verifikationsbericht auf `d2e778ef2`, Abschnitt zur technischen Stärkebeurteilung.
- **Pfad:** ADR-Entwurf Entscheidung Nr. 1 · „strengere technische Zusicherung“.
- **Befund:** Der Verifier bestätigt eine mindestens gleich starke, allgemeinere konstruktive Zusicherung.
  Eine davon abweichende strikt stärkere Aussage ist im Verifikationsbericht nicht angegeben.
- **Verifizierbar:** nein, unabhängiger Wortlautabgleich.
- **Klasse:** Belegreichweite im ADR weiter als bestätigt.

### F-2 · HIGH · Nachweisgeltungsbereich uneinheitlich

- **Quelle:** SPEC-401 Nr. 4 h),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md), tatsächliche Verifikation.
- **Pfad:** SPEC-401 Nr. 4 j) · „vom ausgelieferten Engine ... direkte Standwahlprofil“; ADR Entscheidung Nr. 5.
- **Befund:** Der Spec-Entwurf begrenzt auf das direkte Ausdrucksprofil der ausgelieferten Engine. Der ADR-Entwurf
  begrenzt außerdem auf die nachweislich gebundene ausgelieferte Referenzkomposition. Die unterschiedliche
  Reichweite lässt die anzuwendende Abnahmeform in anderen gültigen Kompositionen unklar.
- **Verifizierbar:** nein, gemeinsamer ADR-/Spec-Abgleich.
- **Klasse:** Geltungsbereich der geänderten Abnahme uneindeutig.

## Prüfung der tatsächlichen Stärke und aller ursprünglichen Ausgänge

Die tatsächliche unabhängige Verifikation wurde gegen die im früheren Code-Review gelesene Konstruktion
und die tatsächlichen Quellen des jetzt gebauten Produkts geprüft. H1/H2 binden die geschuldete konkrete
Wert-/Versionsgrundlage und vollständigen direkten Feld-/Wegbezüge. Der lokale H3-Satz ist als vollständige
mechanisch prüfbare abgeschlossene Herkunftsrelation über die benötigten autoritativen Fakten implementiert.
Zusammen mit der tatsächlichen unveränderlichen obligatorischen Kandidatengrundlage B trägt diese Kette
vollständig die für die tatsächliche Wahl und Wirkung benötigte Herkunft im verifizierten Direktprofil.

Die vier ursprünglich geschuldeten Schutzausgänge sind im tatsächlichen gebundenen Produktzuschnitt plausibel
und fachlich vollständig begründet:

- O behält nach H1/H2 und der tatsächlichen normativen Eigenschreibprüfung die gebundene Ereigniswertgrundlage.
- N übernimmt nach H3 die vollständige relevante Fremdherkunft über die tatsächlichen gebundenen Feld-/Wegbezüge.
  Die unabhängig geprüfte Kandidatenbildung und der obligatorische Vorbereitungskreis führen die konkrete
  vollständig geprüfte Herkunft und die zugehörigen Felder zusammen.
- Die bestehende geschuldete Wahl- und Rückgriffsemantik verarbeitet diesen vollständigen Kontext. Der tatsächlich
  gebundene `AssignmentGate` prüft die auslösende Person vor einer erfolgreichen Rollenwirkung. Die tatsächliche
  private vorbereitete Wirkung bindet denselben Kontext und dieselbe Transaktion. Die ausbleibende unzulässige
  Wirkung folgt aus der vollständigen zusammengesetzten fachlichen Implikation und den bestehenden unmittelbar
  geprüften Schutzverträgen. Der reguläre legitime C-Durchstich bestätigt die tatsächliche produktive Bindung.
- Eine erforderliche unbelegte Herkunft beendet den tatsächlichen Kandidatenpfad vor erfolgreicher Auswahl,
  Vorbereitung, Wirkung, Befehlsbuchung und Folgeanlage. Der bestehende endgültige historische Fehlerabschluss,
  seine getrennte Semantik gegenüber einem vorübergehenden Lesefehler und die regulären Fehlerbelege bleiben
  verbindlich.

Die frühere nur bedingt vollständig begründete Übergabe ist durch die tatsächlich geprüfte obligatorische
Konstruktion zusammengeführt. Die frühere eigenständige spezielle E2E-Fallbeobachtung wurde in dieser Prüfung
nicht ausgeführt. Die fachliche Implikation ist für die konkrete gebundene Komposition nachvollziehbar und die
technische Gesamtzusicherung mindestens gleich stark. Die bestehende C-Probe allein würde diese Aussage nicht
tragen. Die tatsächlichen lokalen technischen Gegenbelege und die früher dokumentierten Schutz-/Vertragsbelege
gehören zur Begründung. Die tatsächliche separate Schutz-E2E- und Release-Pflicht bleibt verbindlich.

## Beobachtete Laufbelege

Die tatsächlichen drei Laufträger nennen denselben sauberen Stand `d2e778ef2`, denselben Artifact-Digest und
jeweils Exit 0. Die XML-Summen wurden unabhängig direkt ermittelt. Die tatsächliche C-Klasse ist 9/9 PASS,
der gebundene reguläre C-Fall lief in 3,04 s. Die sechs im Entwurf bezeichneten Lauf-/XML-/Protokollprüfsummen
stimmen. Die beiden abgeschlossenen E2E-Targets melden folgende tatsächlich ausgeführte Suite-Ergebnisse:

| Einheit | Klassen | Tests | Fail / Error / Skip |
|---|---:|---:|---:|
| `durchstichTest` | 44 | 189 | 0 / 0 / 0 |
| `keycloakTest` | 1 | 12 | 0 / 0 / 0 |
| `ganzerWegTest` | 1 | 1 | 0 / 0 / 0 |

Die Suite-Ausführung belegt insgesamt 202/202 PASS. Die gesamte E2E-/Release-Berichts- und Katalogabdeckung
ist davon als separate nach ihrem Vertrag zu prüfende Aussage zu unterscheiden. Die zusätzlichen im Verlauf
festgestellten Katalog-Zuordnungsbefunde gehören in diese getrennte Beurteilung. Die geplante Fitnessänderung
kann keine solche Pflicht aufheben oder eine noch nicht bestätigte Closure vorwegnehmen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Geltungsbereich der geänderten Abnahme uneindeutig ·
Belegreichweite im ADR weiter als bestätigt.

## Verdikt

**Merge-blockierend:** ja bis zur Präzisierung der beiden Normbefunde. Die tatsächliche Stärkebegründung
ist für den konkret gebundenen Direktpfad fachlich tragfähig. Die vorgeschlagene enge Fitnessform wahrt bei
übereinstimmender Scope-Festlegung die ursprünglichen Schutzausgänge und die sonstigen vollständigen Sicherheits-,
Baseline- und Release-Anforderungen. Eine Operatorentscheidung ist erforderlich. Keine Tests ausgeführt und
keine Produktdateien geändert.

**Übergabe:** Architect erhält die zwei konkreten Normpräzisierungen und die getrennte Berichts-/Katalogbindung.
