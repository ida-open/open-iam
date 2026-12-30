# Validierung von slice-788 — Mandantensperre während eines Provisionierungsauftrags

**Gegenstand:** Hauptzweig ab `41cce2bb7` mit den Änderungen des Zweigs `slice-788` bis einschließlich
„Prüfstempel für den zweiten Entzug festhalten“.

**Rolle:** Validator · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

## Verdikt

**Der belegte IAM-Ablauf erfüllt den Bedarf der Mandantenverwaltung.** Kein zusätzlicher Befund für den Planner.
Der Betreiber kann laufende Aufträge unterbrechen und nach der Freigabe weiterarbeiten lassen. Er muss weder
ein bereits angelegtes Konto von Hand zuordnen noch den durch die Sperre unterbrochenen Entzug neu beauftragen.

## Bedarf und Befund

Maßstab sind [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und c), insbesondere „Sperre während
eines Auftrags“, und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und k).
Die Betriebsanleitungen „Einen Mandanten sperren“ und „Aufträge und Warteschlangen“, Abschnitt
„Provisionierung“, beschreiben die Folgen für den Betreiber.

| Entscheidung im Betrieb | Belegtes Ergebnis |
|---|---|
| Während einer Kontoanlage und nach dem ersten von zwei Entzügen den Mandanten sperren oder zur Löschung vormerken | Der Worker gibt keinen weiteren Zielaufruf frei. Beide Aufträge bleiben unverändert. Die zweite Zuordnung bleibt bestehen. Eine bereits freigegebene Anlage kann noch wirken. Die gelieferte Kennung und bei Active Directory die ausstehende Aktivierung bleiben erhalten. |
| Sperre aufheben oder Vormerkung zurücknehmen | Nach Ablauf der Lease gleicht der Worker den Istzustand ab. Er erkennt das eine Konto als eigenes und holt den fehlenden Entzug nach. Am Ende sind beide Zuordnungen entzogen. |
| Am Versuchszähler entscheiden, ob ein Eingriff nötig ist | Waren beide Entzüge im achten Versuch wirksam, genügt die Bestätigung und der Zähler bleibt bei acht. Fehlt der zweite Entzug, darf der Worker ihn im neunten Versuch nachholen. Ein vorübergehender Lesefehler erhält diese Möglichkeit. Bei erschöpften lesenden Wiederholungen bleibt die Quarantäne wirksam. |

**Wichtig für den Betrieb.** Wer einen dringenden Zugriff entziehen muss, sollte den Entzug vor dem Sperren
abschließen und den Erfolg prüfen. Die Anleitung warnt an der Stelle der Sperrentscheidung vor fortbestehenden
Zugriffen und der möglichen Wirkung bereits freigegebener Aufrufe. Damit kann der Betreiber die Reihenfolge wählen.

## Belege und Reichweite

- Verifikation, Review und Nachschau, Architekturklärung und Design-Review zu slice-788. Der korrigierte
  Zähler und die Trennung von der Fachrückfrage außerhalb von IAM sind dort nachvollzogen.
- Die XML-Ergebnisse von `AuftragsunterbrechungTest` zeigen auf JDK 21 und 25 jeweils 24 Fälle ohne Fehler
  oder Auslassung. Die Gegenprobe `drop` in `788-f2unit2-test.xml` zeigt den betrieblichen Schaden bei Verlust
  der weiteren Schreibmöglichkeit. Nur eine der beiden Zuordnungen wird entzogen.
- `788-e2efinal.xml` und `788-e2emut2.xml` belegen den früheren Durchstich und seine Gegenproben mit
  PostgreSQL und einem Ziel im Speicher. Die spätere Korrektur der Zählung ist durch die Unit-Ergebnisse
  und die Nachschau belegt. Der Durchstich ersetzt keinen E2E-Abschlusslauf auf dem Lieferstand.
- Diese Validierung nutzt vorhandene Ergebnisse. Es gab weder einen eigenen Testlauf noch eine Befragung
  von Betreibern oder eine Abnahme an einem produktiven Verzeichnisdienst. Die gesonderte Fachrückfrage
  außerhalb von IAM bleibt bei slice-802 W2 und slice-541 ZL-13. Die E2E-Nachweise am Lieferstand
  verbleiben bei der Closure.

**Finding-Klassen dieses Laufs:** keine.
