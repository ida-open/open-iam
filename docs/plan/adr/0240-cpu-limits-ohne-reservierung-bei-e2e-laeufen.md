# ADR-0240: CPU-Limits ohne Reservierung bei E2E-Läufen

**Status:** Accepted

**Datum:** 2026-12-29

**Autor:** OpenAI Codex (Architect)

**Supersedes:** [ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md) teilweise. Die Ablösung betrifft allein
die gemeinsame CPU-Reservierung in der Entscheidung und der Startprüfung (Nr. 1 bis 3 und 5), das daraus
abgeleitete Beispiel, die CPU-Probe, den Spec-Entwurf und den Re-Evaluierungs-Trigger, soweit er diese Summe betrifft.

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)

**Schärft:** [SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 6 b)

## Kontext

Ein CPU-Limit gibt an, wie viel Rechenzeit ein Scope oder Dienst höchstens nutzen darf. Wartet etwa Gradle auf
PostgreSQL, kann ein anderer Lauf die freie Rechenzeit nutzen. Wer alle Obergrenzen als gleichzeitigen Bedarf
ansetzt, lässt ihn unter Umständen warten, obwohl der Rechner freie CPU-Zeit hat. Treffen Lastspitzen zusammen,
teilen sich die Läufe die verfügbare Rechenzeit. Dadurch können sie länger dauern. Belegter RAM bleibt dagegen
auch während einer Wartezeit gebunden. Fehlt Speicher, kann ein Prozess abbrechen.

Für [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) zählen die Ergebnisse
und die Einhaltung der Zeitgrenzen auf dem jeweiligen Rechner. Die bisherigen
[Paarversuche](belege/0239/README.md) belegen die dort geprüften Kombinationen. Sie erlauben keine Aussage
darüber, wie schnell ein überbuchter Rechner dieselben Läufe abschließt.

## Entscheidung

**CPU-Überbuchung ist zulässig.** Der Runner setzt und prüft weiterhin `CPUQuota` je Scope und `cpus` je Dienst.
Er addiert CPU-Limits weder innerhalb eines Laufs noch über Läufe hinweg für eine Reservierung oder Startbedingung.
Die nutzbare CPU-Kapazität samt übergeordneten Grenzen und Hostreserve bleibt Teil des Rechnerprofils.

Unter der gemeinsamen Startsperre reserviert der Runner ausschließlich RAM. Die Speicherlimits der laufenden
Arbeiten und des neuen Laufs einschließlich der Dienste müssen zusammen ins RAM-Budget passen. Auch der aktuell
verfügbare RAM nach Reserve muss für den neuen Lauf reichen, einschließlich der betroffenen Kontrollgruppen.
Alle weiteren Schutzmaßnahmen aus [ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md) gelten fort,
insbesondere der Isolations- und Parallelitätsnachweis je Target-Paar auf dem jeweiligen Rechner, die Zeitgrenzen
und die Reservierung bis zum geprüften Abbau.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — CPU-Limits weiter gemeinsam reservieren | Auch gleichzeitige Spitzen passen rechnerisch ins Budget. | Ungenutzte Quoten können einen weiteren Start verhindern. |
| B — Start an die momentane CPU-Last binden | Berücksichtigt die Auslastung zum Start. | Eine Momentaufnahme sagt wenig über spätere Spitzen aus. |
| **C — Einzelgrenzen setzen und Überbuchung zulassen** | Läufe können freie Rechenzeit anderer Teilnehmer nutzen. | Bei gleichzeitiger Last können Laufzeiten steigen. |

## Konsequenzen

Im Beispiel aus [ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md) benötigen zwei Läufe je 5 GiB RAM.
Auf dem kleineren Rechner mit 10 GiB RAM-Budget passen beide Reservierungen genau. Ob sie zusammen starten
dürfen, hängt weiter vom verfügbaren Speicher und den übrigen Prüfungen ab. Aus den CPU-Limits ergibt sich
keine Höchstzahl paralleler Läufe.

Der Runner beobachtet die tatsächliche CPU-Nutzung und Drosselung je Scope und Dienst. Der Paarversuch hält
beides zusammen mit den Laufzeiten im Messbericht fest. Bei Engpässen passt der Betreiber die Einzelgrenzen
oder die Parallelität anhand dieser Werte an. Die Zeitgrenzen bleiben bestehen. Der Laufbeleg trennt die
Wartezeit ab der ersten Startanfrage bis zum Start von der Laufzeit. Überlappende Wartezeiten verschiedener
Läufe zählen bei der Ermittlung der verstrichenen Wartezeit nur einmal.

## Fitness Function

Bei sonst erfüllten Voraussetzungen gelingt der Start auch dann, wenn allein die CPU-Limits die verfügbare
Kapazität übersteigen. Die Startprobe prüft das für einen einzelnen Lauf, einen weiteren Lauf neben einem
bereits laufenden und einen zusätzlichen Dienst. Fehlende CPU-Limits sperren den Parallelstart weiterhin.
Übersteigt der gemeinsame RAM-Bedarf das Budget, auch allein durch einen weiteren Dienst, wartet der Lauf.
Dasselbe gilt, wenn der aktuell verfügbare RAM nicht reicht. Reicht der RAM nur noch für einen von zwei
gleichzeitigen Startversuchen, lässt der Runner genau einen zu.

## Re-Evaluierungs-Trigger

Zeigt der Messbericht des Paarversuchs bei gleichzeitiger CPU-Last oder Drosselung einen Zeitfehler, der in
der seriellen Kontrolle ausbleibt, bewertet der Betreiber die Überbuchung für dieses Paar neu. Bis zum
erneuten erfolgreichen Nachweis läuft es seriell. Die Auslöser aus
[ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md)
gelten für Rechner, Dienste, wirksame Grenzen, Ressourcenverteilung, gegenseitige Beeinflussung,
Speicherabbrüche und parallele Zeitfehler fort. Eine rechnerische Überbuchung allein löst keine Neuprüfung aus.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-29 | Proposed | Teilweise Ablösung von [ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md) |
| 2026-12-29 | Accepted | Entscheidung des Betreibers für CPU-Einzelgrenzen und gemeinsame RAM-Reservierung |
