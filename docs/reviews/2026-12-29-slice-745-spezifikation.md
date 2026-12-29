# Review-Report: slice-745 — 2026-12-29

**Review-Art:** Design, unabhängige Prüfung der Spezifikationsänderung zu F-1 und F-2.

**Gegenstand:** Der Diff in [SPEC-352](../../spec/specification.md#spec-352--audit-der-installation)
Nr. 7 c) bis f), SEC-112 (b), E2E-056 (b) und der Historie samt Herleitung und geplanten Gegenproben.
Die Ausgangsfassung von `spec/specification.md` entspricht `ba0d7988e` auf `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- slice-745 §§1 bis 3, Planreview, JVM-Nachschau und
  [Code-Review](2026-12-29-slice-745.md) F-1 und F-2. Abgrenzung zu slice-510 bis slice-512 und slice-514.
  Vorbefunde zu slice-279, slice-280, slice-743 und slice-777.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) f),
  [ARC-055](../../spec/architecture.md#arc-055), [ARC-056](../../spec/architecture.md#arc-056)
  und [ARC-101](../../spec/architecture.md#arc-101).
- Maßgeblich sind [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)
  und [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md). Für die Abgrenzung der
  Komponenten und Nachweise sind
  [ADR-0016](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0227](../plan/adr/0227-nachrichten-eines-gesperrten-mandanten.md) und
  [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md) berücksichtigt.
  `AGENTS.md` §§3 bis 6 und `harness/README.md`.
- Volltextsuche in der Spezifikation nach `SPEC-352`, `IssuerRejection`, `ISSUER_REJECTION`,
  `blf_installation_issuer_rejection`, `window_(start|end|limit)`, `over_(from|to|count)`, `summary_due_at`,
  `rejectionSummary`, `Zeitbereich`, `Uhren der Instanzen`, `zurückspring`, `Rücksprung`, `CLK-CT`,
  `SEC-11[234]`, `E2E-056` und `THR-09[12]`. Gelesen sind SPEC-123 a), SPEC-226 Nr. 1 und 4,
  SPEC-300 Nr. 2 e), SPEC-301 Nr. 4, SPEC-352 Nr. 7, SPEC-386 Nr. 6, SPEC-440 Nr. 6 n), SPEC-446 Nr. 5,
  SPEC-486 Nr. 1, SPEC-500 CLK-CT-01, SPEC-533 bis SPEC-536, THR-091/092 und die genannten Fälle in
  SPEC-057 und SPEC-085.

## Findings

Keine.

## Abgleich und Prüfform

- **F-1 im Entwurf.** Nach dem Sammeln bei Ende E bleibt für Grenze 3 der Stand `total = 4`,
  `window_limit = 3`, `over_count = 0`. B liest unter der Sperre E minus 1 ms. Der Abschluss gilt weiter.
  Das neue Fenster beginnt bei E mit einem Einzelereignis, `total = 1` und leerer Fälligkeit. Ein weiterer
  Lauf zu E findet keinen Überhang. Gewinnt die Abweisung zu E die Sperre, schreibt sie die Zusammenfassung
  vor dem Einzelereignis. Die Hintergrundarbeit prüft den gesperrten Stand erneut nach Nr. 7 g).
- **F-2 im Entwurf.** Die Messwerte 02, 01, 04, 03 Sekunden derselben Minute ergeben nach zwei Abweisungen
  oberhalb der Zahl den Bereich 01 bis 02, nach vier den Bereich 01 bis 04 mit `count = 4`. Beide Wege
  übernehmen nach f) dieselben Extremwerte. So bleiben auch Messwerte vor dem logischen Fensterbeginn
  im Audit erhalten. Die Zeitquelle kann die tatsächliche Uhrzeit bei einem Versatz nicht belegen.
- **Konfigurationswechsel.** Drei Einzelereignisse bei Grenze 3 und einer Stunde bleiben bei einem Neustart
  mit Grenze 4 und zwei Stunden im alten Fenster. Die vierte Abweisung vor E erzeugt Überhang zu E.
  Auch bei Absenkung auf 2 gilt für den Abschluss weiterhin der Vergleich mit 3. Die neue Grenze und Dauer
  gelten ab dem nächsten Fenster. Je Fenster bleibt es bei höchstens der dort geltenden Zahl plus einem Ereignis.
- **Abdeckung.** SEC-112 (b) und E2E-056 (b) prüfen die Nutzlast mit vorgestellter Uhr. SEC-113 prüft beide
  Erfassungswege, SEC-114 den Ausfall und den Neustart. Die zusätzlichen Gegenproben des Entwurfs unterscheiden
  die Wiederöffnung, das bloße Sortieren der Randwerte und die Neuberechnung mit geänderten Werten.
  Die Umsetzung und die Rotbelege sind Gegenstand der Nachschau am Code. Hier liefen keine Builds oder Gates.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` | Geprüft, ohne Befund. Zeitbereich, einmaliger Abschluss, Sperrfolge, Fehlerfall, Kettenzugehörigkeit und Metrik stimmen überein. |
| `docs/plan/adr/` | Geprüft, ohne Befund. Das feste Fenster, der gemeinsame Zähler und das Sammeln nach Ende bleiben gewahrt. |
| `docs/plan/planning/` | Geprüft, ohne Befund zur Aufteilung der Nachweise zwischen Kern, Adapter und beiden Kompositionen. |
| `docs/reviews/` | Geprüft, ohne Befund zur Herleitung aus den Gegenbeispielen F-1 und F-2. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein für die Spezifikationsänderung. Sie präzisiert die technische Fensterzuordnung
und den gemessenen Zeitbereich. Die fachliche Zusage und die Entscheidung aus
[ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) bleiben unverändert.

**Übergabe:** An den Implementer von slice-745. Die Befunde des Code-Reviews bleiben bis zur unabhängigen
Nachschau am korrigierten Diff offen.

**Zuordnung des geprüften Stands durch den Planner, 29.12.2026.**
Der vorab geprüfte Diff von `spec/specification.md` gehört zu
`faab3e06d7b3b8b90d357a807a00a35faf2f1f70`. Die gesicherten Fassungen vor und nach der Änderung
stimmen bytegenau mit der Datei im Vorgänger und in diesem Commit überein. Nach der Zusammenführung
sind die hinzugefügten und entfernten Zeilen gegenüber `dfba1ee1c` unverändert.
