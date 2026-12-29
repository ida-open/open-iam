# Review-Report: slice-745 — integrierte JVM-Sollformen — 2026-12-29

**Review-Art:** Code, unabhängige Nachschau vor dem Fortschreiben der drei Methodenformen aus R21.

**Gegenstand:** slice-745 nach Einbindung von `main` auf `a274dda2d` und der Rückführung aus slice-168.
Geprüft ist der festgehaltene Stand mit den Änderungen an `Basiskomposition.kt` und `JvmProofPolicy.java`.
Die SHA-256 der geprüften vollständigen gemeinsamen Soll-Datei ist
`eac70ee40e5f2f620418d5648994007beb4ac75a5993976654673acc7b30bcd7`.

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

- Plan slice-745 §3 R21, erste Nachschau der JVM-Sollformen, Nachverifikation V-1, Zusammenführung mit
  slice-739, slice-563 und slice-168. Hard Rules aus `AGENTS.md`, insbesondere §3.6 und §3.7.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  ARC-010 und ARC-056, SPEC-082, SPEC-352 Nr. 7, SPEC-533 und SPEC-534.
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
  [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md).
- Roter Lauf von `make process-proof-check` mit `p745full.log`, je JDK die Ausgabe von `actual.tsv`,
  `jvm-bodies.txt`, Auswahl und Bindungsbefunde. Die früheren Konstruktoren stammen aus dem Bericht der
  Rückführung. Ihre SHA-256 stimmt mit der Sollform des Hauptzweigs überein.

## Findings

Keine Befunde im geprüften Ausschnitt.

## Abgleich der drei Formen

1. **Start.** Der Hauptkonstruktor ruft bei 334 die Prüfung des Pseudonymisierungsstarts auf. Er übergibt
   Intervall und Losgröße aus den lokalen Variablen 28 und 29. Der unveränderte Helfer prüft beide nach der
   Pflicht des Schlüsselanbieters. Bei 358 folgt `WorkAndRestoreSettings.validate` vor dem Verbindungsaufbau
   bei 589. Daher benötigt diese Methode das Intervall der Pseudonymisierung nicht erneut.
   In Reihenfolge und Quelle bleiben Threadzahl, Gruppengröße, Aufbewahrung, Restore, Audit-Schlüssel und
   Bereinigungsintervall erhalten. Die drei Fehlerwege für die Aufbewahrung, den fehlenden Audit-Schlüssel und
   das Bereinigungsintervall führen unverändert zu denselben Fehlercodes und Parameter- bzw. Portnamen.
2. **Hauptkonstruktor.** Der Konstruktor prüft die Einstellungen aus Slot 44 auf null. Der Aufruf bei 1545 bindet
   `IssuerRejections` an Unit of Work, Sicherheitsspeicher, Audit, Installation, Uhr, Bereitschaft, die Grenzen,
   die Gruppengröße aus Slot 18 und Observability aus Slot 41. Die Standursacheninstanz an der
   Zuweisungsschranke, der Quelltyp am Identitätswächter und der Objektspeicher am Zugriffsteilnehmer bleiben
   gebunden. Nach Zuordnung der verschobenen Instruktionen stimmen die 118 im Konstruktor verbliebenen
   Sprungziele und beide Ausnahmebereiche mit ihren Zielen im Vergleichsstand überein.
3. **Maskenkonstruktor.** In der zweiten Maske in Slot 46 steuert Bit 2048 den neuen Parameter. Bei gesetztem Bit
   ruft die Maske 3 den delegierenden Standardkonstruktor von `RejectionLimits` mit den Vorgaben 100 und einer
   Stunde auf. Dieser erweitert die Zahl zu `Long`. Sonst bleibt der übergebene Wert erhalten. Bei 698 geht der
   Wert aus Slot 44 an den Hauptkonstruktor. Alle 44 bestehenden Maskensprünge bleiben erhalten.
4. **Geschlossene Menge.** Die Auswahl hält beide Konstruktoren und die ausgelagerte Prüfung. Je JDK 21 und 25
   meldet der Lauf genau drei fehlende und drei zusätzliche Formen. Auswahl und Bindungsprüfung sind ohne Befund.
   Die unabhängig aus den Instruktionen berechneten SHA-256 aller drei Körper stimmen auf beiden JDKs mit den
   Berichten überein. Nach Abzug der einen JDK-spezifischen Form ist jede der beiden Ausgaben bytegleich mit
   dem geprüften Vorschlag. Die übrigen 3952 gemeinsamen Formen sind unverändert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/main/` für Konstruktoren, Portbindung und Startprüfung | geprüft, ohne Befund |
| `blf/core/blf-security/src/main/` für den delegierenden Konstruktor und Vorgaben | geprüft, ohne Befund |
| `tools/repo/process-proof/` für Auswahl und Änderung der Sollformen | geprüft, ohne Befund |
| `harness/` für die Beschreibung des Prüfumfangs | geprüft, ohne Befund |
| `docs/plan/` und `spec/` für den Maßstab von R21 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein für die drei geprüften Sollformen.

**Übergabe:** Der Implementer kann den geprüften Vorschlag übernehmen. Die Nachschau wertet die vorhandenen
Berichte aus. Der erneute Prüflauf nach Übernahme der Sollformen und die Abschlussläufe bleiben eigenständige
Nachweise.
