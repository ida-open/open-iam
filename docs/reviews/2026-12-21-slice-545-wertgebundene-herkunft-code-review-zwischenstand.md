# Review-Report: slice-545 – wertgebundene Herkunft, Produktstand – 2026-12-21

**Review-Art:** Code-Review des stabilen ersten Produktstands.

**Gegenstand:** `9dc596054..95055e7b1` (Produktimplementierung und JVM-Strukturfitness). Die danach begonnenen
Änderungen an der PostgreSQL-Referenzprobe und weiteren historischen Fällen sind Gegenstand der Folgeprüfung.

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

- `slice-545`, [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- SPEC-401 Nr. 3 und 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5, SPEC-460.
- R2-Entwurf einschließlich H3-Nachtrag und gezielte Design-Nachschau. `AGENTS.md` und Harness-Konventionen.

---

## Findings

### F-1 · HIGH · Unveränderliche Herkunftsgrundlage nicht vollständig abgelöst

- **Quelle:** [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md) Nr. 4, SPEC-401 Nr. 4 i).
- **Pfad:** `CheckedProcessCandidate.kt` · `val causes: CauseSet`, `HistoryOriginProof.kt` ·
  `val contributions: List<CauseSet>`, `Causes.kt` · `return CauseSet(origins, actors, unknown)`.
- **Befund:** Der geprüfte Kandidat und seine geprüften historischen Beiträge übernehmen `CauseSet`-Objekte, deren
  Mengen der ursprüngliche Konstruktor unverändert hält. Unveränderliche äußere Listen und Kandidatenfelder lösen
  die Urhebermengen daher nicht zuverlässig von ihren Eingabebeständen ab. Die neue zugesagte abgelöste und intern
  unveränderliche Herkunftsgrundlage ist an dieser Stelle noch nicht vollständig erfüllt.
- **Verifizierbar:** ja, neutraler Unveränderlichkeitsvertrag innerhalb `make test`.
- **Klasse:** Geprüfter Kontext mit veränderlicher Eingabe.

### F-2 · MEDIUM · Aktuelle Bindungsfehler mit falschem Fehlerabschluss

- **Quelle:** SPEC-401 Nr. 4 i), SPEC-401 Nr. 4 g).
- **Pfad:** `CheckedProcessCandidate.kt` · `checkBinding` und `requireBinding`, `ProcessCommandStep.kt` ·
  `provenanceMissing`, `ProcessKernel.kt` · `finishFinal`.
- **Befund:** `checkBinding` meldet auch aktuelle Transaktions- und Kandidatenbindungsverletzungen als
  `ProvenanceMissing`. Diese laufen über den endgültigen historischen Fehlerabschluss. `requireBinding` verwendet
  eine untypisierte `check`-Ausnahme. Die Spec verlangt für aktuelle Bindungsfehler `EVALUATION_ERROR` mit der
  geltenden Auswertungsfehler- und Wiederholungssemantik.
- **Verifizierbar:** ja, neutraler Vertragstest der aktuellen Bindungsprüfung ohne Fachwirkung.
- **Klasse:** Fehlerausgang der neuen Bindung nicht vertragsgemäß.

### F-3 · MEDIUM · Konstruktionskreis nur teilweise durch die Strukturfitness gehalten

- **Quelle:** [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md), R2-H3-Nachtrag §6,
  `v7.0.0` · `regelwerk/modul-13-quality-gates.md`.
- **Pfad:** `CandidateOriginStructureTest.kt` · `assertPrivateConstruction`, `boundaryFindings`.
- **Befund:** Für die beiden geprüften Herkunfts-/Kandidatentypen blendet die Strukturprüfung synthetische
  Konstruktoren aus. Ihre tatsächlichen Konstruktoraufrufer werden im Gegensatz zu `Evaluated` nicht geprüft.
  Die neutrale Selbstprobe belegt die Feld-, Konstruktor- und Signaturbefunde. Für die tragenden `OWNER`- und
  `COUNT`-Befunde ist keine entsprechende technische Selbstprobe vorhanden.
- **Verifizierbar:** ja, `make test` über den vorhandenen JVM-Strukturprüfer und neutrale technische Fälle.
- **Klasse:** Tragende Stelle ohne passende Strukturgegenprobe.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-engine` wertgebundene direkte Auswertung | geprüft, ohne Befund |
| `blf-process` reguläre Feld-/Weg-Bedeutung | geprüft, ohne Befund |
| Lokaler vollständiger Graphabschluss gegen die historischen Fakten | geprüft, ohne Befund am Algorithmus |
| Tatsächlicher Prozess-/Handlerübergang | geprüft, abgesehen von F-1/F-2 ohne Befund |
| JVM-Struktur-Fitness | geprüft, F-3 |

Die direkte Wert-/Herkunftsbindung ist vollständig über tatsächliche Leseoperation, Literale, fehlende und
unbestimmte Werte, die zentrale eager Argumentauswertung, zurückgegebene Argumentwerte und Dezimalumformung
geführt. Die bisherigen regulären Auswertungsergebnisse behalten ihre Bedeutung. Die neutralen Tests bestimmen
für die tatsächlich vorhandene Operatorenmenge die erwarteten Positionsbezüge und Werte unabhängig und prüfen
auch die bestehenden Aufwands- und Fehlerausgänge. Die regulären Ergebnis- und Abhängigkeitsfelder werden aus
derselben tatsächlichen Kandidatenauswertung erzeugt. Die fakultative Diagnose behält ihren Vertrag.

`CheckedHistoryOrigin.verify` kontrolliert die Wurzeln, die lokalen normativen Nachfolger, den fallenden
Versionsbezug und den exakten Abschluss unabhängig von der vorgelagerten Graphdarstellung. Die Verifikation nutzt
wie deren Erzeuger den fachlichen `historicalFact`-Klassifikator. Dessen tatsächliche semantische Korrektheit bleibt
gesondert am tatsächlichen Quelltext und den unabhängig bestimmten historischen Quelldaten zu prüfen. Die vorhandene
private Feldbelegmappe wird allein nach der erforderlichen tatsächlichen historischen Reauswertungsprüfung
gefüllt. Die aktuell vorhandenen neuen `HistoryOriginProofTest`-Fälle prüfen technische bereits klassifizierte
Fakten. Der noch angekündigte erweiterte Historienvertrag am tatsächlichen Auflöser ist deshalb Gegenstand der
Folgeprüfung, insbesondere für Bestands-, Berührungs- und Nichtberührungsformen und die vollständige Ursache.

Die einzige tatsächliche frische Handler-Vorbereitung erhält den geprüften Kandidatentyp. Der Aufruf verlangt
denselben Transaktions- und Instanzbezug. Die bestehende Handlerstruktur `PreparedAssign` bindet Vorbereitung und
Anwendung an dieselbe Handler- und Transaktionsinstanz. Wegwechsel, Folgeanlage und Rückgriff behalten ihren
bisherigen regulären Pfad. Die endgültige wiederholte fachliche Verifikation bleibt einschließlich der tatsächlichen
regulären PostgreSQL-Korrelation erforderlich.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Geprüfter Kontext mit veränderlicher Eingabe · Fehlerausgang der neuen Bindung
nicht vertragsgemäß · Tragende Stelle ohne passende Strukturgegenprobe.

## Verdikt

**Merge-blockierend:** ja. Der stabile Produktstand trägt die neue wertgebundene Engine-Herkunft und die lokale
Herkunftsgraphprüfung. Die drei konkreten Befunde sind vor vollständiger unabhängiger Abnahme zu beheben.
Der ursprüngliche F-1 aus der Slice-Verifikation bleibt bis zum vollständigen Nachweis offen.

**Übergabe:** Implementer erhält die Befunde. Die zusätzlichen historischen und realen PostgreSQL-Belege werden
nach Commit ihres stabilen Stands unabhängig geprüft. Der Review hat keine Tests ausgeführt und das Produkt
nicht geändert.
