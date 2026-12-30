# Review-Report: slice-303 und slice-787 — Nachverifikation der Zusammenführung — 2026-12-30

**Review-Art:** Verifikation der Lieferpunkte und der gemeinsamen Prüfung aus §4 beider Pläne.

**Gegenstand:** Der gemeinsame Stand auf Basis von `170e47c9a` auf main mit den Änderungen beider
Slices aus §3, dem gemeinsamen Fall in `ProcessOriginalPseudonymTest` und `ProcessPseudonymKernelWorld`,
den Sensorbeschreibungen, Sollformen, Signaturen, Stempeln und der Matrix. Geprüfter Git-Baum
`37d5743d4a7225bd95ce92fb0cc10e8d38748309` in einer eigenen Archivkopie.

**Rolle:** Verifier · `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Beide Pläne §§1 bis 6, Einzelverifikationen und Nachverifikationen, Übergaben zur Zusammenführung,
  gemeinsames Review und Nachschau. Die Git-Historie enthält beide geprüften Einzelstände und die Basis.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler). ARC-004 und ARC-061.
  Maßgeblich sind SPEC-043, SPEC-123, SPEC-238, SPEC-340, SPEC-401, SPEC-457, SPEC-461 und SPEC-462.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md), [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) und
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
  im geltenden Umfang. `AGENTS.md` §§3 bis 6 und `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Protokolle der gemeinsamen Läufe, Ausgaben der beiden JVM-Prüfungen vor Übernahme, Patches und
  JUnit-Berichte der Gegenproben sowie die Belege der Nacharbeit beider Einzelstände.

## Findings

Keine neuen Befunde. **Alle vier Lieferpunkte sind am gemeinsamen Stand bestätigt.**

### Lieferpunkte und Abgrenzung

| Lieferpunkt | Plan gegen Code und Fälle |
|---|---|
| Wirkung, R1 bis R3b | Der Katalog prüft die Aktionsform und die Bedingung, `RuleChecker` Wirkung und Typ. Die vier Eingänge von R3 ergeben wahr, falsch, falsch und wahr. Die Auswertung schreibt keine Fachdaten. Bei unmittelbar gelesener ruhender Beziehung verlangt `conditions` für die Aktion beide Treffer. |
| Audit, D1 bis D4 | `commandContext` erhält die Resultate des durchlaufenen Wegs oder des gewählten Kandidaten. `ProcessCommandChecks` und `AssignmentGate` übernehmen sie auch bei Abweisung. Der Regelschritt ohne Entscheidung liefert weder Kennung noch Treffer. D4 prüft den Paketwechsel nach abgeschlossener Auswertung. |
| Vergleich auf O, O2, O6, O14 und O19 bis O23 | Die Herkunft erreicht den direkten Operanden über `CandidateSubject` und `RecordedFieldInputs`. Pfadziele bleiben gespeichert. Der Vergleich verwendet lesbare Formen. Gespeicherter Klartext ergibt am geschützten Feld einen Fehler. Die Suche nach einem Token erzeugt keinen Eintrag. |
| Ausfall, O4 | `ruleForms` begrenzt den Abruf von `keys`. Ausfall, verspätete Rückgabe und fehlgeschlagene Tresorsuche lassen den Schritt ohne Wahl und gezählten Versuch warten. Die Wiederholung kann anschließend einmal wirken. |

Die beiden Sichten verwenden denselben Lesestand. Jede bekommt bei der Regel ein eigenes Budget. Bei R3b
benötigen sie drei und zwei Schritte bei Grenze drei, siebzehn und neun Eingabebytes bei Grenze
siebzehn sowie vier und drei Millisekunden bei Grenze vier. Die Gegenproben am Objekt und Kandidaten
treffen die drei Grenzen. Die Befehlsfelder teilen das Budget weiterhin. Bei getrennten Budgets je Feld
scheitert der Test zur gemeinsamen Eingabegrenze.

Die Einzelproben zu R1 bis R3a und D1 bis D2 treffen die Prüfung von Namen und Typen, die Zulassung
der Wirkung, den fehlenden Wert, die Schreibfreiheit, die zweite Sicht und fehlende Audit-Einträge.
Bei O19 sind `exists` und `isNull` durch zwei getrennte Fehlversuche belegt. O20 prüft die Urheber
und den gemeinsamen lesbaren Schlüssel. O20 b prüft einen fremden Typ mit offener Kennung.
Die Schreibung wirkt. Der Eintrag am Auslöser bleibt unverändert.
O21 wertet ein weiteres Feld mit der gespeicherten Herkunft erneut aus. O22 erfasst auch die allein
ermittelte Form nach dem Wechsel. O23 erhält die Ereignisversion nach Löschen des Partners. Die
Einzelproben zu D3 und D4 treffen die alte Kennung im Kontext, im Eintrag und den falschen Stand beim Lesen.

Die Abgrenzungen aus §§1 und 3 und den Vorgängern bleiben gewahrt. Der Vergleich aus slice-635 und die
offenen Positionen aus slice-641 umfassen jetzt die ausgerechneten Werte. Die Wiederholung folgt
slice-633. Mittelbare Pfade über berechnete Attribute, Prozessausdrücke mit `result`, der Entzug im
Zweifel, weitere Handler und die Vorschau bleiben bei ihren Trägern. A15 greift nicht, da slice-780
und slice-699 offen sind. Auch die Bindung der Activities aus slice-297 ist noch offen.

### Gemeinsamer Fall R3/O6

Der Partner liegt vor dem Schlüsselwechsel vor. Die eigene Schreibung hält die Eingaben fest.
Der neu ermittelte Wert auf O ist in der ersten Variante trotz zweier Unicode-Schreibweisen gleich,
in der zweiten verschieden. N liefert die Gegenwerte. Der Fall ordnet den Treffer je Variante so zu,
dass N bei aktiver Beziehung den Vorteil und O die Notiz erreicht. Beim Ausfall bleibt der Versuchszähler
null. Beim anschließenden Wegwechsel steht allein `PROCESS_STEP_SELECTION` im Audit. Der Objektbefehl
trägt die neue Entscheidung von O und allein bei Treffer die Regel. Bei ruhender Beziehung fehlt das
Ziel in der zweiten Sicht. Beide Kandidaten führen dann ohne Treffer zur Notiz.

Die beiden regulären JUnit-Berichte enthalten je elf erfolgreiche Fälle auf JDK 21 und 25.
Die vier Patches passen einzeln auf die Archivkopie. Der gemeinsame Fall scheitert unter jedem
Eingriff an der erwarteten Stelle von `ProcessOriginalPseudonymTest.kt`.

| Eingriff | JUnit-Befund |
|---|---|
| N-Wert erst im Vergleich | Zeile 346, `FAILED` in `behalten` anstelle des Wegwechsels zu `beenden` |
| N-Resultat im Befehl | Zeile 358, falsche `decisionId` am Ereignis |
| Nur erste Pfadsicht | Zeile 353, N anstelle von O |
| Ausfall als Ungleichheit | Zeile 344, `FAILED` mit einem Versuch anstelle der Zurückstellung |

Der zusätzliche Eingriff bereits bei der Formenbildung scheitert an Zeile 334 bei der Eigenschreibung.
Er zählt allein für diesen früheren Schritt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Komposition | Die Auswertung erhält `ruleForms` und die Ruhenssicht, die Auswahl erhält `forms`. `samePseudonym` erreicht die Standwahl. Tresorbindung, Schreibpfad und Weitergabe der Unterbrechung aus slice-740 bleiben erhalten. |
| Signaturen und JVM | Die Zeilen samt Häufigkeiten im Signaturstand ergeben sich genau aus beiden Zweigen. Allein der Hauptkonstruktor der Basiskomposition benötigte eine gemeinsame JVM-Form. Beide vorab erzeugten Tabellen stimmen byteweise mit dem übernommenen Soll überein. |
| Sensoren und Matrix | Die Sensoren nennen beide Fallgruppen. Gegen die Summe der Änderungen seit der gemeinsamen Basis steht genau ein weiterer Unit-Fall je SPEC-123, SPEC-238, SPEC-340 und SPEC-401. Das entspricht den Tags von R3/O6. |
| Stempel | Die Eingangsprüfsummen der 47 im gemeinsamen Lauf geänderten Stempel stehen in beiden Protokollen. Die zugehörigen Messdateien stimmen mit ihren Prüfsummen überein. `make stempel-check` bestätigt Selbstprobe und Stempel ohne Hinweis auf eine fehlende Integration oder einen Generator. |

Die getrennten Vorläufe von `make e2e-embedded` endeten vor dem jeweiligen Review mit Exit 0.
Sie decken die gemeinsame Closure nicht ab.

Der erste gemeinsame Lauf endete mit Exit 2 wegen der Konstruktorform und der Länge einer Sensorzelle.
Der Kontrolllauf mit `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung`,
`make port-signaturen-check` und `make gates` endete mit Exit 0. Die Belege zeigen 626 bestandene
Vertragsfälle, fünf gültige Integrationseinheiten einschließlich der Generatoren und 3957 geprüfte
Formen je JDK ohne Befund. Die Matrix enthält 4779 gekennzeichnete Fälle und 576 Festlegungen ohne
Nachweis im Gesamtbestand. Zum Lieferstand änderten sich allein drei Integrationszeilen der Matrix.
`make docs-check-host` endete dort mit Exit 0.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** Kein offener Lieferbefund aus der Nachverifikation. Die Closure steht noch aus.

**Übergabe:** Bei Prüfung lief `make e2e-embedded` auf dem gemeinsamen Stand. Für
`make keycloak-e2e-embedded` lag noch kein Startprotokoll vor. Der Verifier hat keine E2E-Läufe
gestartet. Die Closure hält beide Ausgänge mit ihrem Stand in §7 fest und prüft die Gates auf main.
Sie übernimmt die Berichte, den Lerneintrag und den Registerausgang und bewertet das Wachstum der
Auditereignisse und die Dauer der Standwahl aus §6. Die Wellen-Closure prüft die drei Paarungen.
