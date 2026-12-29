# Verifikation von slice-745 am 29.12.2026

**Ergebnis.** Ein offener Befund V-1 zur Zahl der Einzelereignisse. Die Sammelarbeit und ihre Bindung sind
für die geprüften Werte belegt. Vor der Closure muss der Implementer die Erfassung bei großer Zahl nachweisen.

**Prüfstand.** Gemeinsamer Vorgänger mit `main` ist `ba0d7988e`. Geprüft sind die Änderungen des Zweigs
`slice-745` bis einschließlich der [Nachschau](2026-12-29-slice-745-nachschau.md). Der geprüfte Baum des
Gate-Laufs ist `3ca2e6d192275480a67069f34e80f0b51212c66f`. Danach kam allein dieser Nachschaubericht hinzu.
Der [Erstbericht](2026-12-29-slice-745.md) und die Nachschau behandeln F-1 bis F-5.

## Abweichung vom Wertebereich

**V-1 · MEDIUM · Fachlich zulässige Zahl durch engere Typgrenze ausgeschlossen.**
SPEC-533 und SPEC-352 Nr. 7 b) und k) legen ganze Zahlen ab 1 ohne Obergrenze fest.
[ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)
überlässt die Wahl der Zahl dem Betreiber. Die Anleitung zur Komposition nennt dieselbe Untergrenze.
In `IssuerRejections.kt` nimmt `RejectionLimits.limit` nur `Int` an. In `RejectionCounters.kt` verlangt
`decode` ausdrücklich `limit in 1L..Int.MAX_VALUE.toLong()`. Die Spalte `window_limit` im Schema
von `blf-security` und der Zähler selbst tragen 64 Bit.

Gegenbeispiel aus dem Code für R15 und R26. In einem laufenden Fenster mit `window_limit = 2147483648`,
`total = 1`, `over_count = 0` und leeren Überhangfeldern wäre die zweite Abweisung einzeln zu erfassen.
Die Zahl liegt im Wertebereich der Spalte. Die Komposition kann sie nicht einstellen. Beim Lesen einer solchen
Zeile scheitert die Bedingung in `decode` nach der Sperre und `execute` meldet `PERSISTENCE_UNAVAILABLE`.
Hierfür liegt kein Laufbeleg vor. Die Grenzfälle von R15 prüfen die Untergrenze und die Voreinstellungen,
R26 den Wechsel kleiner Zahlen. Die Signatur von `IssuerRejectionFixture.configure` mit `Int` begrenzt
den Testaufbau. Sie ist keine Vorgabe für den produktiven Konfigurationswert.

Die Nachverifikation benötigt den Beleg für die Wahl dieser Zahl, den Erhalt im Speicher und die nächste
Abweisung nach erneutem Öffnen mit anderer Einstellung. Die Gegenprobe muss eine Verengung beim Schreiben
oder Lesen erkennen. Diese Abweichung betrifft die typisierte Erfassung aus §2, unabhängig vom späteren
Einlesen von Text.

## Abgleich von Plan und Lieferung

- **Erfassung, R1 bis R6 und R11 bis R16.** Für
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) prüft
  `IssuerRejections.record` die Bereitschaft und die Installationskennung über `capture`. Der exklusive
  Zugriff geht dem Uhrabruf voraus. Die Zeile und die Ereignisse werden in derselben Installationstransaktion
  geschrieben. Die Metrik folgt dem Commit. Nur Konflikte werden wiederholt, höchstens fünf Versuche.
  `IssuerRejectionTest` führt IRP-SC-01 bis IRP-SC-03 am Kern aus. Bei Zahl 3 und fünf Abweisungen
  stehen drei Einzelereignisse in der Installationskette, die Zeile zählt fünf, der Überhang zwei.
  Für den konfigurierbaren Bereich bleibt V-1.
- **Sammelereignis, R6 bis R10, R12, R19 und R22 bis R26.** Die nächste Abweisung stellt die Zusammenfassung
  dem neuen Einzelereignis voran. `runDue` prüft die Seite vorab und die Fälligkeit je Aussteller nach dem
  Sperren erneut. `collect` entfernt den Überhang und fügt das Ereignis in derselben Transaktion an.
  Der Abschluss bleibt bei rückläufiger Uhr erhalten. Die Messfolge 2, 1, 4, 3 ergibt von 1 bis 4.
  BGW-SC-05 und BGW-SC-08 vergleichen am Kern alle Zählerspalten nach jeder Abweisung. Der Teilvermerk
  zur fehlenden Mandantenarbeit trifft BGW-SC-03, 04, 06, 07 und 09.
- **Komposition, R14 bis R18 und R20 bis R21.** `Basiskomposition` übergibt den Speicher, das Audit, die Uhr,
  die Bereitschaft, die Einstellungen und die Telemetrie an `IssuerRejections`. Die Anleitung beschreibt
  den Start und das Schließen von `IssuerRejectionWorker`. Die drei Fälle von `IssuerRejectionPostgresTest`
  prüfen zwei Instanzen bei Erstanlage, Uhrenversatz und Neustart nach Nachrüstung. Zehn parallele Abweisungen
  ergeben drei einzelne und eine Zusammenfassung mit sieben. Die Prüfung der Installationskette ergibt `OK`
  nach [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) f).
  Die [Prüfung der Sollformen](2026-12-29-slice-745-nachschau-jvm-sollformen.md) deckt beide Konstruktoren
  und `WorkAndRestoreSettings.validate` ab.

Die Dateien zu Schema, Nachrüstung, Testkit, Portbeschreibung, Sensoren und Benutzeranleitung entsprechen §3.
Die [Präzisierung](2026-12-29-slice-745-spezifikation.md) betrifft Fenster und Uhrenversatz.
Die Lieferpunkte wahren die Grenzen der Vorarbeiten aus slice-179 und slice-280. Der Verwaltungsweg
bleibt bei slice-510, der Aufruf durch OIDC bei slice-511, die weitere Komposition bei slice-512.
Der Umgang mit `Error`, Texte von außen und der Lebenszyklus bleiben bei slice-567, slice-747 und slice-522.

## Geprüfte Belege und Übergabe

- Beide JDKs führen die 21 Fälle der drei Testklassen zur Erfassung, Persistenz und Fensterzuordnung grün.
  In den ersten Gegenproben schlagen je JDK 142 Fälle bei 54 Mutationen an. Die weitere Probe zeigt je JDK
  17 Fehler zu den 17 gezielten Änderungen. Darunter sind die vorgezogene Anforderung des Kettenkopfs,
  die falsche Ausstellerkennung, ein zu früher Neubeginn und das Ersetzen von Ende oder Zahl im laufenden Fenster.
- Ohne Sperre scheitert die parallele Erstanlage. Beim falschen Geltungsraum des Workers fehlt die Zusammenfassung.
  Das entfernte Migrationspaar meldeten H10 und `NeutralesUpgradeIntegrationTest` jeweils ausdrücklich.
  Die alte Sollform erkannte die geänderten Konstruktoren und die zusätzliche Startprüfung auf beiden JDKs.
- `make contract-test` meldet 602 bestandene Fälle. `make integration-test` bestätigt fünf Einheiten.
  Die fünf Eingabehashes stimmen mit den PASS-Stempeln überein. Der letzte Abgleich bestätigt außerdem
  alle 20 neu geschriebenen Stempel und acht zugehörige Messdateien. `make spec-abdeckung` meldet 4565 Fälle
  mit Kennung und keine Formbefunde. `make gates` endete mit Exit 0 einschließlich `make stempel-check`
  und 3956 geprüften Formen je JDK.
- Der Vorreviewlauf von `make e2e-embedded` ist mit Exit 0 und 395 Fällen belegt. Die Verifikation hat die
  Protokolle und XML-Berichte ausgewertet. Für die Closure bleiben die Prüfungen des integrierten Stands,
  beide E2E-Targets, die Notiz mit Lerneintrag, der Registerausgang und das Risiko des fehlenden Adapters offen.
  Die Wellen-Closure prüft die drei Paarungen.
