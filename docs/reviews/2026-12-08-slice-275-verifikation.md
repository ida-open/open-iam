# Verifikation von Slice 275

**Rolle** Verifier · **Datum** 2026-12-08 · **Prüfgegenstand**
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) , SPEC-203 Nr. 2, SPEC-441 Nr.
2 h), SPEC-455/463/510 sowie [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ,
[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) ,
[ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) und
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) .

Mess- und Produktstand `d8016a7aadeaa78a67151ae51d7c8ee51f6221d9` . Der kontrollierte PostgreSQL-Sperrbeleg stammt
aus `aa35cb33654f310e5cd27d815005d6989a619e69` . Die Sperrfixture, die Beobachterabfragen und die zugeordneten
Engine-/JDBC-Messstellen sind bis zum Messstand unverändert. `616d01e9` aktualisiert acht durch die Tests
geschriebene Stempel. `cbcad908925e38d0d944a80ed20748cd892b3f5f` ergänzt danach Belegarchiv, Review und Markdown zur
Sensorgrenze. Ich habe das Delta im separaten, sauberen Leseklon geprüft.

## Klare Messgrenzen

Der Koordinator erfasst die Zeit von der Freigabe der wartenden Replikate bis zur ersten terminalen
Statusbeobachtung. Die JFR-Aufnahme ist vorher bereit und zeichnet während des Fensters auf. Stopp, Dump, Export und
Prüfung folgen danach. Damit ist der LOW-Dokumentationsbefund des abschließenden unabhängigen Reviews im Belegstand
erledigt. Das übernommene `dauer_ns` der regulären Messung behält seine bisherige Zeitgrenze.

Die genaue Zeitsumme direkter Teilintervalle ergibt sich innerhalb eines Replikats und Fadens aus ihrer Vereinigung.
Zwischen JVMs oder Fäden ist daraus weder eine kritische Pfadlänge noch eine Server-, CPU- oder WAL-Zeit ableitbar.
Das dreifache A-Raster zeigt dieselbe Richtung bei erheblicher Streuung. Die Koordinatoruhr beobachtet das Ende
durch wiederholte Statusabfragen mit 100 ms Pause. Mit diesem Raster bleibt der isolierte Aufzeichnungsaufwand
unbestimmt. Das B-Fenster ist eine gezielte Funktionsprobe für die ADVANCE-Marken. Skalierungsziel,
Trigger-Auswertung und Betreiberentscheid aus Slice 049 gelten weiter.

## Sieben Arme und fachliche Orakel

| A-Paar | Folge | Aus (ns) | An (ns) | An minus Aus (ms) | Relativ |
|---:|---|---:|---:|---:|---:|
| 1 | Aus → An | 6.191.725.004 | 6.400.865.855 | +209,140851 | +3,377748 % |
| 2 | An → Aus | 6.192.317.635 | 6.294.609.209 | +102,291574 | +1,651911 % |
| 3 | Aus → An | 6.081.696.579 | 6.101.483.845 | +19,787266 | +0,325358 % |

Aus den sieben einzelnen `zeit.tsv` unabhängig berechnet. Median +102,291574 ms, Spannweite 189,353585 ms. B-An
endet nach 10.854.031.545 ns (10.854,03 ms) laut Koordinatorzeit. `status.txt` weist den tatsächlichen Mess-Exit 0
aus. Lauf-TSV, Protokoll und CSV weisen in allen Armen je 1.000 Aufträge und Schreib-Commits, null Restbestand und
null Mehrfachübernahmen aus.

A meldet über alle sechs Arme denselben Ergebnis-Digest
`a2709365895ba96759f8b6d026dbafac0a13b1d78c10c05f23a74559b849678d` , Revision 1 ohne Zählerdelta und 2.003
Kettenglieder. B meldet `f67e35e161f984c04ce3cc36d161ae61083234e513ce96dcd465df562b114b8b` , Rechtezähler 3 → 1.003
und 2.007 Kettenglieder. Ich habe publizierte Digests zwischen Laufzeilen und Protokoll abgeglichen. Der Rohbeleg
enthält keine kanonischen SQL-Objektzeilen, aus denen sich die Digest-Bytes erneut erzeugen ließen. Das
Produktorakel bildet den Digest nach stabiler Sortierung aus Objekt-ID, berechneter Anzeige und Version.

Das getrennte Ausleihe-/Rechtejournal enthält 14.896 Zeilen. Die 6.000 A-Schreibtransaktionen verwenden SHARED, die
1.000 B-Schreibtransaktionen ADVANCE. Die 384 A- und 64 B-Claims verwenden SHARED. Das Katalogjournal enthält 7.014
erfolgreiche Ladungen, davon 1.002 je Arm. Protokoll, Journal und Aufnahme tragen je ihren eigenen Laufbezug. Die
Bestandskopien starten vor jedem Arm mit der Sollrevision des jeweiligen Profils. Keiner der drei Aus-Arme trägt
eine JFR-Datei, ein Manifest oder eine Marker-TSV.

## Marker, PostgreSQL-Beobachtung und Falschfälle

Ein separater Nur-Lese-Abgleich mit JDK 21 hat alle acht Aufnahmen verarbeitet. 71.568 Originalereignisse
entsprechen feldweise den Exporten. Die aus den Exporten neu berechneten Eltern-/Kindintervalle und Restzeiten
stimmen. Sequenzen und Operationszählungen sind je Engine/Postgres und Replikat durch das unabhängige Manifest
gebunden. Je 1.000 JOB-Marken pro An-Arm. Die drei A-Arme haben keinerlei RIGHTS_WRITE. Bei B liegen alle 1.000
ADVANCE-Locks zusammen mit jeweils genau einem RIGHTS_WRITE im selben lokalen TX-Fenster. Dazu kommen 64
SHARED-Claim-TX ohne RIGHTS_WRITE.

A, erstes Paar An, Replikat 1. Claim Engine/1 enthält 16 Übernahmen. Vom 57.360.259 ns langen Fenster liegen
56.570.010 ns im direkt enthaltenen Postgres/9. Der verbleibende Rest beträgt 790.249 ns. B, Replikat 1.
RIGHTS_WRITE Postgres/17 ist Kind der Schreib-TX Postgres/23 von 77.267.409 ns. Die Vereinigung aller direkt
enthaltenen Marker dauert 19.402.297 ns. Es bleiben 57.865.112 ns Rest.

Die getrennte PostgreSQL-Probe beendet sich mit Exit 0. Die wartende Worker-PID ist in jedem Rohsatz von der
dokumentierten Halter-PID verschieden. Bestätigt wurden Advisory-Konflikt am Rechtezähler (Warteereignis `advisory`
, offener `ShareLock` ), Relationskonflikt im produktiven Queue-Claim (`relation`, `RowShareLock` ) und Konflikt am
vorhandenen Audit-Kopf (`transactionid`, `ShareLock` ). Die Gegenproben mit fremder Halter-PID und vor der
Beobachtung freigegebener Sperre wurden verworfen. Die Fixture belegt die Zuordnung unter kontrollierter Konkurrenz.
Sie ermittelt keine Wartehäufigkeit im früheren Lastlauf.

Die kurze Vorprobe endete mit `MARKENVORPROBE_EXIT 0` . Fehlende Pflichtmarke, Ersatzverbindungsmarke, leere
Aufnahme mit bestätigter Arbeit, falsche Fenster sowie falsche Laufbindung werden als technische Fehler beobachtet.
Aus einem echten Original mit 70 JFR-Marken habe ich beide lesbaren Falschfälle unabhängig gelesen. Die 69er-Datei
verliert genau Engine-Folge 1. Die 60er-Datei verliert genau die PostgreSQL-Folgen 1–10 aus dem fehlenden Chunk.
Alle drei Endmanifeste sind bytegleich und erwarten 70 Marken.

Der Aus-Zweig läuft mit ausgeblendetem `jdk.jfr` und Steuerung/Worker 0/0. JFR-Ausfall und unbrauchbares Dateiziel
zeigen beide 2/1 vor der Arbeitsfreigabe. Der gestörte Dump zeigt Steuerung/Worker 2/0 nach zwei abgeschlossenen
Commits, fachlich PASS und gleichem Digest wie die Aus-Probe. Sein Endmanifest hat Status FEHLER. Damit kann eine
ungültige Aufnahme bei unverändertem fachlichem Resultat nicht als gültiger Diagnosebeleg übernommen werden.

Die Ereignisse verwenden fest definierte Operationen und Ergebnisse, lokale Kennungen und Zeitwerte. Die eigene
Rohlesung beobachtet keine Stacktraces in den Fachmarken. Der Port- und Schema-Umfang bleibt innerhalb der Zusage.
Das Archiv enthält die Probe mit unveränderten drei Manifesten, vorhandene Ausleihe-/Katalogjournale und technische
Marker. Die getrennte Prüfsummenrechnung ergibt außen 7/7 und innen 63/63 bei genau 64 regulären Dateien
einschließlich des inneren Manifests. Vollständige Worker-Signalordner und Compose-Ausgaben sind nicht enthalten.

## Laufnachweise und Übergabe

- [Fachbelege und Roharchive](../plan/adr/belege/0023/messbericht-slice-275.md) mittels
  `skalierung-slice-275/sha256.txt` .
- [Unabhängiger Review](2026-12-08-slice-275.md) auf d8016a7a mit erledigtem LOW-Dokumentationsbefund.
- Vollgate auf d8016a7a Exit 0, SOLID und Architektur ohne Befund, 556 Vertragsfälle PASS/0 FAIL,
  Stempel-Selbstprobe 254 erwartete Ergebnisse, 34/44 stempelbare Einheiten übernommen. Rohlog
  `/tmp/open-iam-slice-275-evidence/gate/gates-d8016a7a.log` .
- Veröffentlichter Hauptstand `cbcad908925e38d0d944a80ed20748cd892b3f5f` auf `origin/main` . Vollgate Exit 0, SOLID
  und Architektur ohne Befund, 556 Vertragsfälle PASS/0 FAIL, Stempel-Selbstprobe 254 erwartete Ergebnisse, 42/44
  Einheiten übernommen, keine weitere Stempeländerung. Rohlog
  `/tmp/open-iam-slice-275-evidence/gate/gates-cbcad908.log` und SHA im Gatenachweis.
- Die drei Durchstiche liefen auf d8016a7a. `make durchstich` meldet Exit 0 und 197 Tests in 32 Suites,
  `make durchstich-keycloak` Exit 0 und 13 Tests, `make durchstich-ganzer-weg` Exit 0 und einen Test. Alle
  XML-Summen enthalten null Fehler, Fehlschläge und übersprungene Tests. Belegverzeichnis mit Commit, drei Exits und
  XML ist `/tmp/open-iam-slice-275-smokes.p0Qeee` . Produkt-, Test- und Messquellen sind zwischen den Durchstichen
  und dem veröffentlichten Hauptstand bytegleich. Die beiden temporären Klone sind entfernt.

**Verdikt.** Die technische DoD und die geforderten Laufnachweise sind erfüllt. Kein Abschlussbefund.

Der Planer trägt nach dem Verifikationsnachweis die Closure-Notiz, den Steering-Loop-Eintrag, die Entscheidung zum
Beobachtungs-Register, die Ausgänge beider Risiken und den Wellen-Trigger für die erneute Sichtung der drei
Paarungen ein.
