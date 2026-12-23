# Review-Report: slice-302 — 2026-12-22

**Review-Art:** Design und Code, konkrete Fortschreibung des bestehenden Prozessformsensors im Teilabschnitt.

**Gegenstand:** R7-Entwurf auf dem festen Produktstand `da480d025`, Arbeitszweig `f2cdb8e83`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- slice-302 §3, der disjunkte Produktbau und dessen unabhängiger Teilreview samt Nachschau.
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  insbesondere Konsequenzen zur Aufnahme neuer Quellbrücken und unverändertem Wirkungs- und Vertragskreis.
- [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), Nr. 2 bis 4,
  Konsequenzen, Fitness Function und Re-Evaluierungs-Trigger.
- [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md),
  [ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md).
- SPEC-460 Nr. 12, SPEC-461 Nr. 3, SPEC-082, AGENTS.md §§3.6 und 4, Sensorvertrag `make process-proof-check`.
- Feste unveränderte Prüfeingänge unter `/tmp/302-form-r7/`. `draft.patch` hat SHA-256
  `3dfe0d62e02b2a914a1ed1d4a9521e74ca788cec7a74e4865b13d67384665394`, das Manifest hat SHA-256
  `7f2b98618cfee9ae2567ae0ed9284863a7a7be0bb6dfdc66470a472f197d29e7`. Alle 26 Manifestdateien stimmen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Prüfung sagt die vollständige konkrete Projektion der geprüften Lesewege im selben Körperkreis zu. Im R7-Formkreis stehen Erzeugungsaufruf und `CheckedPackage`, die tatsächlich zurückgelieferte dreiteilige Wertklasse `AttributeRead` fehlt als Klassen- und Memberform und die reguläre Checkerprobe bildet ihre erwarteten Werte über dieselbe Wertklasse. | SPEC-460 Nr. 12, [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 2, AGENTS.md §3.7 | R7 `ExpressionProofPolicy.java` / `actual.tsv` beider JDKs; `Runtime.kt` / `AttributeRead`; `RuleChecker.kt` / `attrType`; `RejectRuleCheckerTest.kt` | ja, konkreter Form- und regulärer Ergebnisfeldbeleg an der tatsächlichen gebauten Form | Unvollständige konkrete Datenprojektion |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Entwurf und Prüfbasis | Geprüft. `draft.patch` und Manifest stimmen mit der Übergabe überein. Alle 26 Manifestdateien stimmen. Die drei Sollformdateien sind bytegleich zum festen Commit. |
| Selector- und Prüfungserhalt | Geprüft. Die einzige Änderung der Prüfpolicy erweitert die bereits ausgewählte Klassen- und Methodenmenge um die konkreten neuen Reader-/Checker-Brücken und Wertträger. Alte Selektoren, der Vergleich, die Ortsregeln, die Neutralbeispiele, Werkzeuge und Schwellen bleiben erhalten. |
| Tatsächliches R6/R7-Delta | Geprüft. Bei beiden JDKs sind alle 3.522 tatsächlichen R6-Formzeilen bytegleich in R7 enthalten; R7 liest 72 zusätzliche Formzeilen. Die vollständigen Quellformen sind gleich. Das ist eine konkret erweiterte Auswahl auf demselben Produktstand. |
| Delta gegen die bisherige Sollform | Geprüft. Je JDK 3.521 bisherige Sollformen und 3.594 tatsächliche R7-Formen; 3.506 alte Sollzeilen bleiben bytegleich. 82 zusätzliche, 6 geänderte und 9 entfallene Schlüssel betreffen die Reader-/Checker-Familien. Alle Unterschiede liegen in den tatsächlich neu eingeführten Produktformen oder der geänderten Brückenform. Die Befundlisten beider JDKs sind bytegleich. |
| Inhaltliche Einordnung der geänderten Formen | Geprüft. `RulePackageReader` übernimmt geprüfte Namen und bestehende Wirkungs-/Bedingungsformen. Die neue dokumentierte Bedingungsbrücke führt die bisherige `DECIDE`-Bedingung und den neuen `REJECT`-Zweig jeweils über dieselbe gelesene Form mit ihrer geltenden Grenze. `RuleChecker` behält den vorhandenen berechneten Wirkungs- und Enum-Typbezug bei und sammelt neue REJECT-Lesewege gesondert. Die wegfallenden Methoden-/Klassenschlüssel betreffen die ersetzte Checker-Signatur und zugehörige Kotlin-Brücke. Die neuen Schlüssel erfassen deren wirkliche aktualisierte Formen. |
| Erhalt Prozess- und Schutzformkreis | Geprüft. Die übrigen bestehenden Prozess-, Policy- und Namens-/Wertformen sind bytegleich zu den alten Sollformen. Alle früheren Ortsbeobachtungen bleiben erhalten. Die vollständigen bisherigen 12 und 4 neutralen Befund- und Formdateien sind je JDK bytegleich zu R6. Je JDK sind in R7 null Ortsbefunde beobachtet. |
| Tatsächliche neue fachliche Nachweise | Geprüft als Teilabschnitt. Der unabhängige Code-Teilreview samt Nachschau bestätigt die regulären Reader-, Checker-, signierten Katalog- und lokalen Auswertungsergebnisse (14 Fälle je JDK). Die produktive `LoadedStand`-/Reader-/Writer-/Auditbindung sowie PG-, E2E- und entsprechende vollständige Formprüfung sind weiterhin Gegenstand des späteren Anschlusses. |
| Dokumentsensoren | Geprüft. Target-Index, Sensorbeschreibung und Plan nennen die konkret erweiterte Formrelation. F-1 begrenzt die gegenwärtige Zusage noch. |
| Ausgeführte Arbeit dieses Reviews | Ausschließlich feste Lesekopie, Hash-/Manifestprüfung, Vergleich der aufgezeichneten Formzeilen, Quell- und tatsächliche Körperprüfung sowie geltender Normabgleich. Keine eigene Sensor-, Mutations- oder Gegenproben-Ausführung. Keine Repository-, Soll- oder Prüfpolicyänderung. |

## Konkreter Umfang der erforderlichen Präzisierung

Die geprüfte Wertprojektion beschränkt sich in diesem Teilabschnitt auf die Erzeugung und Rückgabe der tatsächlich
geprüften Lesewege. Der eng begrenzte korrigierte Entwurf muss für diese Aussage die konkrete Klassen-/Memberform
von `AttributeRead`, die Erzeugung und die Wertprojektion ihrer drei Felder im selben beobachteten Kreis halten.
Der reguläre Checkerfall beobachtet Endtyp, Attributkennung und Pfad aus den tatsächlich zurückgegebenen
Wertfeldern und hält sie an unmittelbar vorgegebenen Erwartungen. Die vollständige spätere fachliche Lesungs- und
Wirkungsbindung am Produktpfad steht weiterhin in §3 des Slice und benötigt am integrierten Stand ihre Prüfung.
Dieser Abschnitt trifft eine Anforderung an den Prüfgegenstand, keine Freigabe und keine Sollformfestlegung.

## Freigabeanker

AGENTS.md §3.6 erfordert für Lockern des Gates eine ADR. Der vorliegende Selector-Diff ist eine Erweiterung
der Erfassung. Die bestehende Entscheidung
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)
verlangt die Aufnahme neuer Quellbrücken in die geschlossene Form.
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md)
Nr. 2, Konsequenzen und Re-Evaluierungs-Trigger verlangen den konkreten, unabhängig bestätigten fachlichen
Sollabgleich der tatsächlich gebauten vollständigen Form beider JDKs. Der fachlich ausreichende Umfang der
Fortschreibung ergibt sich damit aus den bestehenden normativen Entscheidungen.

Die automatische Freigabeprüfung hat den konkreten Commit wegen der geänderten Prüfpolicy abgelehnt.
Die Ablehnung bleibt verbindlich. Nach Korrektur von F-1 und unabhängiger Nachschau ist dem Operator der konkrete
geprüfte additive Entwurf ausdrücklich zur Annahme vorzulegen. Die Entscheidung über diese Formfortschreibung
ist eine eigene, genau bezeichnete Entscheidung und kann mit weiteren nachgeprüften Wellenentscheidungen
in einer gemeinsamen Freigabe vorgelegt werden. Falls die automatische Prüfung eine zusätzliche ADR verlangt,
trägt ein eng begrenzter eigener ergänzender Entscheid die konkrete geprüfte Formaufnahme.
Die bisherigen Soll- und Gate-Pflichten bleiben bis dahin verbindlich.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Unvollständige konkrete Datenprojektion

## Verdikt

Die vorliegende Erweiterung der konkreten Formauswahl ist fachlich begründet und erhält die bisherigen
Form-, Wirkungs- und Prüfregeln. F-1 erfordert die konkrete ergänzende Form- und reguläre Datenprojektion
vor dem Sollfortschrieb. Die vollständige neue Form und die nachfolgende tatsächliche reguläre Gate-Prüfung
bedürfen unabhängiger Bestätigung. Der R7-Entwurf bleibt unfreigegeben. Die konkrete Formfortschreibung
bedarf der ausdrücklich erteilten Operatorentscheidung. Die reguläre PG-/E2E-Abnahme des Slice steht weiter aus.
