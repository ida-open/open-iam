# ADR-0239: Parallele E2E-Läufe nach Rechnerbudget und Isolation zulassen

**Status:** Accepted

**Datum:** 2026-12-28

**Autor:** OpenAI Codex (Architect)

**Supersedes:** [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 allein im Teilsatz
„nicht zugleich mit dem E2E-Lauf eines anderen Slice“.

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 b)

**Schärft:** [SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 6 b)

## Kontext

Ein Abschlusslauf wartet heute auch dann auf den Vorabtest eines anderen Slice, wenn beide eigene Arbeitsbäume
haben. Die Abwägung in [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Variante B nimmt an,
dass der damalige Rechner zwei schwere Läufe nicht trägt. Die verfügbare CPU-Zeit und der Arbeitsspeicher hängen
vom Host, seinen übergeordneten Ressourcenlimits und den bereits laufenden Prüfungen ab. PostgreSQL und Keycloak
haben eigene Containerlimits. Ein Speicherdeckel am Gradle-Aufruf allein erfasst deren Bedarf nicht zuverlässig.

## Entscheidung

E2E-Läufe verschiedener Slices dürfen denselben Rechner gleichzeitig nutzen, wenn sie voneinander isoliert sind
und gemeinsam in sein CPU- und RAM-Budget passen. Das gilt auch für den Vorabtest neben einem Abschlusslauf.
Innerhalb einer Slice-Closure laufen die Targets weiterhin nacheinander. Der Planner prüft vor der Übernahme,
dass der geprüfte Stand noch gilt. Ändert sich bis zur Übernahme eine Datei außerhalb der Ausnahme, wiederholt
die Closure alle E2E-Targets des Slice
gemäß [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1.

### Startentscheidung je Rechner

1. Der Runner ermittelt vor jedem Start die für ihn nutzbaren logischen CPUs und den physischen RAM.
   Er begrenzt die CPU-Kapazität auf die erlaubte CPU-Menge und die kleinste wirksame Quote der übergeordneten
   Kontrollgruppen. Für RAM gilt die kleinste wirksame Grenze aus physischem RAM und übergeordneten Speicherlimits.
   Ein Rechnerprofil hält die Reserven für Betriebssystem, Docker-Daemon und sonstige Arbeit in CPU-Kernen und
   GiB fest. Die nutzbare Kapazität abzüglich dieser Reserven ist das Budget. Swap zählt nicht als RAM.
2. Jedes Target hat ein geprüftes Profil für CPU-Zeit und RAM. Der Aufrufer setzt mit `systemd-run --user --scope`
   die Werte `CPUQuota` (100 % je Kernäquivalent) und `MemoryMax` sowie eine Laufzeitgrenze über `timeout`.
   Die Limits aller gleichzeitig benötigten Dienste aus Compose (`cpus`, `mem_limit`) zählen zusätzlich,
   soweit sie außerhalb des Scopes laufen. Jede Ressource zählt genau einmal. Hilfsprozesse und Gradle-Daemons
   müssen im Budget enthalten sein. Der Runner prüft die tatsächliche Zuordnung und wirksamen Grenzen.
3. Eine gemeinsame Startsperre je Host schützt Prüfung und Reservierung. Der Runner zählt die reservierten Limits
   aller laufenden Builds, Gates und Testläufe sowie den neuen Bedarf je Ressource zusammen. Beide Summen müssen
   in das jeweilige Budget passen. Zusätzlich muss der neue Speicherbedarf in den aktuell verfügbaren RAM nach
   Reserve passen, auch in den betroffenen Kontrollgruppen. Bereits belegten RAM zieht er dabei nur einmal ab.
   Solange eine Reservierung besteht, beachten auch andere schwere Läufe dieses Budget.
4. Jeder Lauf hat einen eigenen Worktree, ein physisch eigenes Gradle-Verzeichnis, eigene Berichte und einen
   eindeutigen Compose-Projektnamen. Ports, Netzwerke, Datenbanken, Volumes und schreibbare Testverzeichnisse
   sind je Lauf getrennt. Auch ein Abbruch darf nur die eigenen Dienste und Daten entfernen. Die Reservierung
   endet erst nach dem Aufräumen. Bei verwaisten Diensten bleibt sie bis zum geprüften Abbau bestehen.
5. Bei unklarer Isolation oder fehlendem Parallelitätsnachweis läuft höchstens ein E2E-Target zur Zeit.
   Bei belegtem Budget wartet der Lauf und prüft erneut. Ein wartender Abschluss erhält vor neuen Vorabtests
   Vorrang. Passt schon ein einzelner Lauf auf dem freien Rechner nicht ins Budget, meldet der Runner den
   Fehlbedarf. Ein kleineres, geprüftes Profil oder ein geeigneter anderer Rechner ermöglicht den Lauf.

### Beispiel für zwei Rechner

Ein Beispielprofil benötigt im Scope zwei Kernäquivalente und 4 GiB sowie für PostgreSQL zwei Kernäquivalente
und 1 GiB. Damit beansprucht ein Lauf vier Kernäquivalente und 5 GiB. Bei einer Reserve von zwei Kernäquivalenten
und 2 GiB und sonst freiem Host ergibt sich folgende Obergrenze.

| Nutzbare CPU / RAM vor Reserve | Budget nach Reserve | Gleichzeitige Läufe |
|---|---|---|
| 12 Kerne / 24 GiB | 10 Kerne / 22 GiB | 2, CPU begrenzt |
| 6 Kerne / 12 GiB | 4 Kerne / 10 GiB | 1, CPU begrenzt |

Die Zahlen illustrieren die Rechnung. Das tatsächliche Profil erfordert Messungen mit den jeweiligen Diensten.

## Verglichene Alternativen

| Alternative | Vorteil | Nachteil |
|---|---|---|
| Alle Läufe nacheinander | Einfache Koordination | Auch ein freier größerer Rechner muss warten. |
| Feste Zahl paralleler Läufe | Leicht einzurichten | Rechnerwechsel und unterschiedliche Testdienste verändern die tragbare Last. |
| Budget und Isolation je Host | Passt sich an Rechner und laufende Arbeit an | Erfordert gemeinsame Reservierung und nachgewiesene Trennung. |

## Konsequenzen

Unabhängige Slices können gleichzeitig prüfen. Ein geänderter Lieferstand kann eine Wiederholung auslösen.
Der Abschlussbeleg nennt zusätzlich zu Commit und Exitcode das Rechnerprofil, Limits, gleichzeitig laufende
Targets und Laufzeit. Damit lassen sich Wartezeit und Testdauer getrennt auswerten.

## Fitness Function

Vor der ersten parallelen Freigabe je Target-Paar belegt ein isolierter Versuch auf demselben Host die gleichen
Fallmengen und Ergebnisse wie in seriellen Kontrollläufen. Der Abbruch eines Laufs lässt den anderen vollständig
durchlaufen. Zwei gleichzeitige Startversuche um den letzten Platz lassen genau einen zu. Getrennte Proben
überschreiten nur das CPU- bzw. nur das RAM-Budget, auch allein durch einen zusätzlichen Container. Beide warten.
Fehlende Limits, geteilte Volumes und ein verwaister Dienst verhindern einen weiteren parallelen Start.
Der Nachweis erfasst Spitzenverbrauch, CPU-Drosselung, Zeitüberschreitungen und Speicherabbrüche je Scope und Dienst.

## Folgen für die Spezifikation

Entwurf für `SPEC-542` Anm. 10 Nr. 6 b) nach dem ersten Satz:

> Die Reihenfolge gilt je Slice. E2E-Läufe verschiedener Slices dürfen sich bei nachgewiesener Isolation und
> gemeinsam reserviertem CPU- und RAM-Budget des jeweiligen Rechners einschließlich der Testdienste überschneiden.
> Fehlt der Nachweis, laufen sie nacheinander.

Nach Annahme ziehen Implementer-Workflow, Planner, Bauanleitung und Sensorbeschreibung gemeinsam nach.
Bis die Startprüfung und die Nachweise vorliegen, bleiben die Läufe seriell.

## Re-Evaluierungs-Trigger

Bei Wechsel des Rechners, geänderten CPU- oder RAM-Grenzen, neuen Diensten oder geänderter Ressourcenverteilung
das Profil neu prüfen. Bei gegenseitiger Beeinflussung, Speicherabbruch oder nur parallel auftretenden Zeitfehlern
die betroffene Kombination bis zur erneuten erfolgreichen Prüfung seriell ausführen.

## Belege

[Paarversuch Embedded × Embedded](belege/0239/README.md) mit Startkontrollen, Fallabgleich und Abbruchprobe.

## Geschichte

- 2026-12-28: Als Proposed vorgelegt und vom Betreiber angenommen. Die gemeinsame Prüfung mit dem Spec-Entwurf
  präzisiert die vollständige Wiederholung und den Ressourcenbeleg.
