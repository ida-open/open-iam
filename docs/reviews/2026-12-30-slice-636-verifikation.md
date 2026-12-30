# Verifikation von slice-636 am 30.12.2026

**Review-Art:** Unabhängige Verifikation der DoD, der Entscheidungen und der Abweichungen zwischen Plan und Code.

**Gegenstand:** Fester Archivabzug des Baums `403ceac65f8696f4055284111ae029b7da681f99` ab
`75016b1aa` auf main. Integration mit slice-303 und slice-795 ab `6dc23eadc` auf main, geprüft am Baum
`fc877a79ba119b2eedccce18faf148bfdadf8ea4`. Die Kennungen der Bäume bezeichnen den Inhalt der Abzüge.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Plan von slice-636, besonders §§1 bis 3 und §6, Übergaben, Code-Review, Nacharbeit und unabhängige Nachschau.
  Abgrenzungen aus slice-317, slice-615, slice-635, slice-650, slice-704, slice-739, slice-740 und slice-787.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), ARC-061 und ARC-062,
  SPEC-242 mit den Orakeln zu PSEUDO-E2E-005, -011, -014, -015,
  -023 und -024, SPEC-007, SPEC-124, SPEC-166, SPEC-238 Nr. 1, SPEC-401, SPEC-542 und SPEC-684.
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) zur Lesesicht, zu früheren Werten und
  zum Ausfall sowie [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) zu den
  Nachweisen. AGENTS.md §§3 bis 6, `harness/README.md` und `.claude/commands/implement-slice.md`.
- Protokolle der Gates und der gefilterten Kontrollläufe, acht Mutationspatches mit JUnit-Berichten.

## Abgleich der Lieferpunkte

**Regeln bestätigt.** In E1 veröffentlicht die Anwendung eine Regel für Existenz und Gleichheit desselben
Attributs. Der Test unterscheidet gleiche und verschiedene Werte. Nach jeder der vier unzulässigen Varianten
prüft er Fehlercode, Pfad, unveränderten Paketstand und die Wirkung des gültigen Pakets. In E2 liegen die Formen
für O1 unter S1, für O3 unter S1 und S2. Im Objektzustand unterscheiden sie sich. Der Vergleich führt zunächst
zur Abweisung durch die Regel. Ab der Meldung der Vernichtung fehlt der gemeinsame lesbare Schlüssel. Dieselbe
Änderung endet vor und nach dem abgeschlossenen Löschlauf mit `EVALUATION_ERROR`. In beiden Formtabellen fehlen
danach die Zeilen unter S1. E11 trennt davon Widerruf und Kompromittierung. In beiden Fällen bleibt S1 lesbar.

E3 prüft Ausfall und Überschreitung der Frist von `keys` bei derselben Relation. Vor der Wiederholung sind
die Mandantentabellen außer Audit unverändert. Damit fehlen auch Relation und zusätzliches Ereignis. Nach
Wiederherstellung gelingt der identische Befehl. Die Frist der Komposition läuft an der monotonen Uhr,
der Testanbieter wartet auf die Freigabe. Die fachliche Zeit der Prozessfälle ist gestellt.

**Prozess bestätigt.** In E4 ändert X den Wert von L auf K. Ändert danach der Inhaber P den Wert zurück,
gilt für den Entzug der Ereignisstand mit K. Das Audit nennt `ADDED_IDENTITY O`. Bei der Gegenprobe mit X
gilt `FOREIGN_CHANGE N` und die Rolle bleibt aktiv. E5 trennt den Code am Auswertungsport vom Ergebnis des
Workers. Vor und nach der Bereinigung ergibt die Auswertung der Ereignisversion `EVALUATION_ERROR`.
Am Worker sind `RETRY`, ein Versuch und die unveränderte Rolle belegt.

E6 und E7 prüfen jeweils zehn fällige Durchläufe, zwei mehr als das Maximum der Versuche. Die Instanz bleibt
`RUNNING` mit null Versuchen. Die Zahl der Rückstellungen, der Zähler mit dem Fehlercode und die Fälligkeit
folgen jedem Durchlauf. Die erlaubten Zeitfenster reichen von zwei Sekunden mit Jitter bis zur Obergrenze
von 300 Sekunden. Die Uhr springt auf den aus PostgreSQL gelesenen Termin. Nach Wiederherstellung ist die
Rolle einmal beendet oder die Relation einmal gelöscht. E7 prüft zusätzlich Objekt und Attribut im Log.
E8 belegt nach dem Löschen von O das Fehlen der Objekt-, Historien- und Formzeilen einschließlich der Formen
je Wert. Das Risiko der realen Wartezeiten aus §6 ist damit für E6 entfallen.

In E9 liefern die ersten beiden Ziehungen die vorhandenen, verschiedenen Token von Partner und Ziel.
Die dritte Form gehört zum Vorschlag, die vierte zur zweiten Transaktion. Diese schreibt beim Siegeln
des Vorschlags die neue Version des Partners fest. Die erneute Prüfung mit gleichem Wert weist den Befehl ab.
Vier Abfragen des aktiven Siegelschlüssels im Schritt-Thread belegen die zwei Vorbereitungen bei belegter
Siegelzeile. Das Ziel bleibt unverändert. Die historische und die neue Partnerfassung sowie das Ziel
erklären die drei Einträge mit je einem Verweis. E10 prüft bei fehlendem Siegelschlüssel auch das Ausbleiben
der zweiten Auswahl und jedes Tresoreintrags. Danach wirkt N einmal, belegt durch Audit, Versionszuwachs,
Referenzzahl, vorgegebene Form und Vergleich mit einer neuen Identität mit K.

**Umfang und Entscheidungen.** Die acht Kotlin-Dateien im Ausgangsdiff gehören zum Durchstich.
Beide Aufbauten prüfen Portsignale vor dem Puffern und exportierte Signale. Der Scanner erfasst außerdem
Mandantentabellen, dekodierte Ereignisse, Archiv und Fehlertexte. Die Testanbieter modellieren die Vernichtung
über `destroyedAt`. Die Zuständigkeiten für Typdeklaration und Policy, den übrigen Schreibweg, die Auswahl
und den Löschlauf stimmen mit den Abgrenzungen der Vorgänger überein. Die Lieferpunkte betreffen die
Basiskomposition. Der Nachweis je Release und weiterer Komposition bleibt außerhalb dieses Slice.

## Kontrollläufe und Gegenproben

Beide gefilterten Kontrollen melden je 20 bestandene Fälle ohne Auslassung. Der Vergleich von
`referenzanwendung/` zwischen letzter Kontrolle und nachgeprüftem Stand ist leer. Alle Patches bestehen
`git apply --check` am separaten Archivabzug. Die Protokolle melden je Mutation Exit 2 ohne Timeout.
Die Fehlerstellen in den JUnit-Berichten entsprechen folgenden Eingriffen.

| Zelle | Eingriff und beobachtete Folge |
|---|---|
| E1 | Gruppen a und f lassen unzulässige Ausdrücke zu. Die erwartete Ausnahme bleibt aus. |
| E2, E3 | Gruppe d vergleicht gespeicherte D1-Formen direkt. Die Abweisung bei gleicher Eingabe fällt aus. In a führt der vernichtete Schlüssel zur Abweisung statt zum Auswertungsfehler. Die leere Liste bei Ausfall führt in E3 zum falschen Fehlercode. |
| E4, E5 | Mit den heutigen Formen in b bleibt die Rolle aktiv. Der mitgezählte vernichtete Schlüssel in a und „ungleich“ bei fehlendem Schlüssel in e lassen den erwarteten Fehler ausbleiben. |
| E6, E7 | In e steigt die Versuchszahl. In d liegt die zweite Wartezeit beider Entzüge unter der Untergrenze und die beschädigte Form wird als Auswertungsfehler behandelt. In c fehlt der richtige Attributname im Log. |
| E8 | Die unterlassene Löschung in b scheitert am Fremdschlüssel. Ohne ihn findet f verbliebene Zeilen in der Tabelle je Wert. |
| E9 | Die Übernahme des fremden Tokens in a ergibt zwei statt vier Schlüsselabfragen. Ein ungebundener Strom in rma verändert die Partnerform. Beim Gleichsetzen verschiedener Token in rmb bleibt V in Version 1. |
| E10 | Der Rückgriff auf O in f führt zur zweiten Schlüsselabfrage. Das Zählen des Ausfalls in e verletzt den erwarteten Instanzstand. |
| E11 | Ausschluss des widerrufenen Schlüssels in b und des kompromittierten in c erzeugt je einen Auswertungsfehler. |
| Scanner | Die Form im Fehlertext in c erreicht den Scanner bei E2 und E5. Späte Spanattribute und Ergebnisse bei vollem Puffer in rma erzeugen neun Scannerbefunde. |

Die vier Befunde der ersten Review-Runde sind am Code und an den Gegenproben nachvollzogen.
Das KDoc zu `deferred` nennt die Prüfung nach dem Durchlauf.

## Sensoren und Integration

Der protokollierte Lauf von `make -k test spec-abdeckung gates` und der anschließende Lauf von
`make gates` auf dem Stempelstand endeten jeweils mit Exit 0. Die Eingangskennungen der Referenzanwendung
auf JDK 21 und 25 stimmen mit den Stempeln überein, ebenso die nachgerechnete Prüfsumme der Messdatei.
`make stempel-check` nennt keine Integrations- oder Generatoreinheit ohne gültigen Stempel.
Der Ausgangsdiff enthält die neuen `@spec`-Fälle und ihre Matrixzeilen. Beide Sensorbeschreibungen
sind nachgezogen. `git diff --check` blieb ohne Befund.

Im gemeinsamen Stand bleibt die Signalaufzeichnung aus slice-795 erhalten. Gegenüber dessen integriertem
Stand ergänzt die gemeinsame Regel-Fixture allein den Import und das berechnete Feld für E1. Die übrigen
Kotlin-Dateien aus slice-636 stimmen mit dem nachgeprüften Stand überein. Die von slice-303 ergänzte
zweite Lesesicht für `REQUEST_ACTION` betrifft die Entscheidung `DECIDE` in E5 nicht.

Auf dem gemeinsamen Stand endete
`make -k test contract-test spec-abdeckung integration-test stempel-check gates` mit Exit 0.
Die Protokolle zeigen 637 bestandene Vertragsfälle und 4794 Fälle mit Kennung bei null Matrixbefunden.
Die drei Integrationen liefen frisch. Die beiden DDL-Einheiten wurden übernommen. Der Stempelcheck
nennt keine fehlende oder ungültige Einheit. Am Folgebaum `c40210001141a93ab940bb62edededf1e8cd7070`
habe ich die Eingangskennungen der Test-, Integrations- und DDL-Einheiten gegen das Protokoll und die
Prüfsummen der Messdateien gegen die Stempel geprüft. Die sechs Szenariozeilen in der gemeinsamen Matrix
tragen die E2E-Fallzahlen des geprüften Ausgangsdiffs. Außer der Matrix und den Stempeln unterscheidet
den Folgebaum allein die nachgeprüfte Korrektur von V-1.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die E2-Zeile im Ausgangsdiff nennt das Weglassen des Dekorators. Gruppe a entfernte dessen Filter für vernichtete MAC-Schlüssel und ließ den Dekorator eingebunden. | slice-636 §§2 und 3, Abgleich von Plan und Mutationsbeleg | slice-636 §3 E2 · „Quelle ohne Dekorator“ | Nein, direkter Vergleich der Mutationsspalte mit dem Patch von Gruppe a | Mutationsspalte weicht von der ausgeführten Probe ab |

**V-1 behoben.** Die Zeile E2 nennt nun das Mitzählen vernichteter MAC-Schlüssel im Dekorator.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/durchstich/` | E1 bis E11 und gemeinsame Testhilfen geprüft, ohne Befund |
| `referenzanwendung/src/main/`, `blf/` | Lesesicht, Auswertungsport, Schlüsselanbieter und Prozessanbindung als Kontext geprüft, ohne Befund |
| `docs/developer/`, `harness/` | Matrix, Sensorindex und Beschreibung der Fälle geprüft, ohne Befund |
| `stempel/` | Test-, Integrations- und Generatorbelege geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Mutationsspalte weicht von der ausgeführten Probe ab.

## Verdikt

**Merge-blockierend:** Kein offener Verifikationsbefund. Beide Lieferpunkte sind im vereinbarten Umfang bestätigt.

**Übergabe:** Wegen der Änderungen an `referenzanwendung/` stehen die vollständigen Läufe von
`make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Stand für main aus.
Die Closure hält je Target Exit und Commit sowie das Rechnerprofil und die Laufdaten fest.
Ich habe gemäß [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) die vorhandenen
Ausgaben geprüft und keinen eigenen E2E-Lauf gestartet.
Die Closure übernimmt die Berichte, bestätigt die Gates auf dem Hauptzweig und ergänzt §6 und §7,
Lerneintrag und Beobachtungsregister. Die Wellen-Closure prüft die drei Paarungen.
