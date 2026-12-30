# Review-Report: slice-303 und slice-787 — Nachschau der Zusammenführung — 2026-12-30

**Review-Art:** Code, Nachschau der gemeinsamen JVM-Form, Sensorzeile, Matrix und Stempel.

**Gegenstand:** Der gemeinsame Stand von slice-303 und slice-787 auf Basis von `170e47c9a` auf main.
Gegenüber dem ersten gemeinsamen Review betreffen die Änderungen allein `tools/repo/process-proof/soll.tsv`,
`harness/README.md`, `docs/developer/spec-abdeckung.md` und `stempel/`.
Produktcode, Tests und Prüfprogramme stimmen mit dem geprüften Quellstand überein.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Beide Pläne §§3 und 4, gemeinsamer Review vom 30.12.2026, Bericht zur Zusammenführung mit den
  Protokollen des ersten Laufs und des Kontrolllaufs sowie den getrennt ausgegebenen JVM-Formen und
  Konstruktorabschnitten für JDK 21 und 25.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler). ARC-004 und ARC-061.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) und
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) im geltenden
  Umfang.
- `AGENTS.md` §§3.6 bis 3.9 und 4 bis 6. `.claude/commands/implement-slice.md` Schritte 18 bis 21.

## Findings

Keine neuen Befunde. Der erste gemeinsame Prüflauf endete mit Exit 2. Die Nachschau hat beide Ursachen
einzeln geprüft.

| Stelle | Ausgang |
|---|---|
| Hauptkonstruktor der `Basiskomposition` | Behoben. Die gemeinsamen Tabellen beider JDKs vor der Sollübernahme stimmen byteweise mit der jetzigen `soll.tsv` überein. |
| Vertragszelle von `make process-proof-check` | Behoben. Die Beschriftung nennt `REQUEST_ACTION` und den Befehlskontext. Der Sensorverweis bleibt erhalten. Die Dokuprüfung meldet null Befunde. |

### JVM-Formen

Für jedes JDK war der Hauptkonstruktor die einzige Abweichung. Die Instruktionsausschnitte beider JDKs
sind bytegleich. Die Auswertung erhält die Quelle der Vergleichsformen und die Ruhenssicht gemeinsam.
Der Aufruf von `validations` verwendet die bereits an `ProcessStepEvaluation` gebundene Ruhenssicht.
Der Diff der gemeinsamen Solltabelle betrifft genau diese Konstruktorzeile. Die Wirkungskanten und
die JDK-spezifischen Vergleichsdateien blieben unverändert.
Der Kontrolllauf prüfte auf JDK 21 und 25 je 3957 Quell- und JVM-Formen ohne Befund.

### Matrix und Stempel

Für jede Kennung und jede Teststufe wurde zur Matrix des Zweigs von slice-787 die Änderung der Matrix
von slice-303 gegenüber der gemeinsamen Basis `5a043f04a` addiert. Der Abgleich in beiden Richtungen
ergibt genau einen weiteren Unit-Fall je SPEC-123, SPEC-238, SPEC-340 und SPEC-401.
Das entspricht den vier Tags des gemeinsamen Falls R3/O6. Der Kontrolllauf von `make spec-abdeckung`
meldet 4779 gekennzeichnete Fälle, 576 Festlegungen ohne Nachweis und keinen Befund.

Die Eingangsprüfsummen aller geänderten Test- und Integrationsstempel entsprechen den beiden Protokollen.
Die Prüfsummen der zugehörigen Messdateien stimmen mit den Stempeln überein. Die Integration für Archiv,
PostgreSQL-Persistenz und Keycloak lief im ersten Aufruf neu. Im Kontrolllauf wurden alle fünf
Integrationseinheiten einschließlich der Generatoren sowie alle 53 stempelbaren Testeinheiten übernommen.
`make contract-test` meldet 626 bestandene Fälle.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/process-proof` | Sollform und Bindung beider JDKs geprüft, ohne Befund |
| `harness` | Sensorzeile gegen Sensorbeschreibung und Dokuprüfung geprüft, ohne Befund |
| `docs/developer` | Beiträge beider Zweige und der gemeinsamen Probe geprüft, ohne Befund |
| `stempel` | Geänderte Stempel und zugehörige Messdateien geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die Nachschau bestätigt beide Korrekturen. Der gemeinsame Kontrolllauf mit
`make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung`,
`make port-signaturen-check` und `make gates` endete am 30.12.2026 um 06:30:57 MEZ mit Exit 0.
Die Stempelprüfung bestand einschließlich ihrer Selbstprobe.

**Übergabe:** Aus dem Review bleibt kein fachliches Hindernis für den Start der Abschlussläufe.
Der Nachweis der gemeinsamen E2E-Läufe einschließlich `make e2e-embedded` steht noch aus.
Die Verifikation prüft die Lieferpunkte separat. Die Closure hält die Abschlussläufe in §7 fest.
