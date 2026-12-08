# Diagnosemarken der Neuberechnung

**Datum:** 2026-12-08. **Bezug:**
[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
SPEC-203 Nr. 2, SPEC-441 Nr. 2 h), SPEC-455, SPEC-463 und SPEC-510.

**Messstand:** `d8016a7aadeaa78a67151ae51d7c8ee51f6221d9`.

Die Referenzanwendung erfasst in der Diagnose zwei lokale JFR-Ereignistypen für Engine und
PostgreSQL-Adapter. Die Standardkomposition behält ihren fachlichen Ablauf ohne JFR. Die
[JFR- und PostgreSQL-Rohbelege](skalierung-slice-275/README.md) halten Messgrenzen, fachliche
Gleichheit, Integritätsproben und die CPU-Zuteilung für die kurze Reihe fest.

## Aufbau und Messgrenze

Jeder A-Arm startet mit derselben Kopie von 1.000 über die Driving Ports erzeugten Aufträgen.
Zwei Worker-Replikate nutzen die Legacy-Basiskomposition und den produktiven Verbindungsvorrat.
Die Reihenfolge der drei Paare ist Aus/An, An/Aus und Aus/An. B verwendet das d-migrate-Schema
der neutralen BLF-Komposition, den aktivierten Folgemodellstand und zwei Replikate.

PostgreSQL und Worker teilen sich K6, K8 und K10. Die Steuerung läuft auf K0, die
außerhalb der JVMs erhobenen Host-Stichproben auf K19. Die SMT-Geschwister sind K7, K9, K11
und K1. Zwei vorab geprüfte Fenstervorschläge blieben ungefahren. Ihre Stichproben zeigen
86,6–100 % CPU-Belegung auf K5 beziehungsweise 74,4–98,5 % auf K2 und 91 % auf K3.
Eine ergänzende Host-Stichprobe zeigte `Suricata-Main` mit rund einem ausgelasteten Kern und
Desktopaktivität. Die zugeteilten Kerne des tatsächlichen Starts lagen in der kurzen
Leerlaufprobe bei höchstens 18,2 %. Das Protokoll und die Host-Sampler enthalten die Auslastung
während des Laufs. Die Armprotokolle zeigen auf den Worker-Kernen 67–76 % und auf ihren
SMT-Geschwistern 5–14 %. Als fremder Container war in allen Armen nur die laufende
`k3d-viper-registry` sichtbar. Die Hostbelegung ist eine Kontextmessung pro Arm und enthält
auch dessen eigene Arbeit.

Der Koordinator erfasst auf seiner eigenen monotonen Uhr `koordinator_ns` ab Freigabe und bis
zur ersten Abfrage mit terminalem Zustand. Die Aus- und An-Arme nutzen dieselbe Seed-Prüfung,
Terminalbedingung und eine Pause von 100 ms zwischen Abfragen. Die Aufnahme startet vor der Freigabe. Die
Fachmarker entstehen während der Verarbeitung. Stopp, Dump, Export und Prüfung liegen nach dem
Zeitfenster. `dauer_ns` im bisherigen Lauf-TSV behält die Definition des früheren Skalierungslaufs.

## Aus/An und fachliche Ergebnisse

Die Zeiten stammen aus `koordinator_ns` der archivierten `zeit.tsv` jedes Arms. Abgeleitet sind
An minus Aus und 100 × (An minus Aus) / Aus. Werte in der Tabelle sind gerundet.

| Paar | Reihenfolge | Aus (ms) | An (ms) | An minus Aus (ms) | Differenz |
|---|---|---:|---:|---:|---:|
| 1 | Aus → An | 6.191,73 | 6.400,87 | +209,14 | +3,38 % |
| 2 | An → Aus | 6.192,32 | 6.294,61 | +102,29 | +1,65 % |
| 3 | Aus → An | 6.081,70 | 6.101,48 | +19,79 | +0,33 % |

Der Median der drei absoluten Differenzen beträgt 102,29 ms. Die Spannweite
zwischen kleinstem und größtem Wert beträgt 189,35 ms. An lag in allen drei
Paaren über Aus. Die Streuung ist größer als der Median, und die Terminalabfrage pausiert 100 ms
zwischen Zugriffen. Die isolierte Mehrzeit der Aufzeichnung bleibt für dieses Setup unbestimmt.
Die kleinen Paare tragen keinen neuen Skalierungs- oder Schwellenentscheid für Slice 049.

Alle sieben Läufe bestätigten 1.000 Aufträge und 1.000 erfolgreiche Schreib-Commits bei null
Restbestand und null mehrfach übernommenen Aufträgen. A hatte unverändert Rechtezähler 1,
2.003 Kettenglieder und in allen Armen denselben Ergebnis-Digest:

`a2709365895ba96759f8b6d026dbafac0a13b1d78c10c05f23a74559b849678d`

Die drei A-Aufnahmen zeigen `SHARED` in den erfolgreichen Schreibtransaktionen und keine
`RIGHTS_WRITE`-Marke. B ergab 1.000 `RIGHTS_WRITE`-Marken für `ADVANCE`, Rechtezähler 3 → 1.003,
2.007 Kettenglieder und 10.854,03 ms auf der Koordinatoruhr. B-Ergebnis-Digest:

`f67e35e161f984c04ce3cc36d161ae61083234e513ce96dcd465df562b114b8b`

## Zwei nachrechenbare Intervalle

Im ersten A-An-Arm auf Replikat 1 übernahm `Engine/1` 16 Aufträge.
Das Fenster dauert 57.360.259 ns. Die direkt enthaltene TX `Postgres/9` dauert
56.570.010 ns. Ihre Differenz ergibt 790.249 ns Rest für den Claim.

B auf Replikat 1 ordnet `RIGHTS_WRITE` in `Postgres/17` der Schreib-TX
`Postgres/23` zu. Diese dauert 77.267.409 ns. Die Vereinigung ihrer
direkten Teilintervalle ergibt 19.402.297 ns, die Differenz 57.865.112 ns.
Die Kennungen gelten nur innerhalb der jeweiligen Aufnahme.

## Kontrollierte PostgreSQL-Sperren

Die Gegenprobe benutzt den gepinnten PostgreSQL-19-/JDK-21-Stand außerhalb der Lastfenster.
Eine separate Verbindung beobachtet jeweils `Lock`, die exakte Worker-PID und die durch
`pg_blocking_pids` gemeldete bekannte Halter-PID. `pg_locks` liefert die offene Anforderung:

| Fixture | Produktive Marke | `wait_event` | Sperrtyp | Modus |
|---|---|---|---|---|
| Rechtezähler des Fixture-Mandanten | `RIGHTS_LOCK` | advisory | advisory | `ShareLock` |
| Tabellensperre auf der Auftragstabelle | `QUEUE_CLAIM` | relation | relation | `RowShareLock` |
| Zeilensperre des vorhandenen Audit-Kopfs | `AUDIT_HEAD_LOCK` | transactionid | transactionid | `ShareLock` |

Die kontrollierte Zeilenhalteoperation, der tatsächliche Blockierer und das gleichzeitige
JFR-Intervall tragen die letzte Zuordnung. Eine falsche Halter-PID und eine vor der Beobachtung
freigegebene Sperre wurden jeweils abgewiesen. Die Zuordnung gilt für die Fixture. Häufigkeiten
oder Dauern der drei Server-Wartearten im Lastlauf lassen sich daraus nicht ableiten.

## Aufnahme- und Intervallprüfung

Der Aus-Pfad lief mit ausgeschlossenem `jdk.jfr` gegen PostgreSQL und bestand die fachliche
Prüfung. An wurde vor Freigabe sowohl ohne das JFR-Modul als auch bei einem unbenutzbaren
Aufnahmeziel abgewiesen. Ein nach der Freigabe blockierter Dump führte zu technischem Exit 2,
während der Worker mit Exit 0 endete und das fachliche Ergebnis den Aus-Digest reproduzierte.

Die Poolprobe trennt Wartezeit, Validierung und Ersatzöffnung. Sie deckt Timeout, Unterbrechung,
`isValid=false` sowie eine Ersatzöffnung innerhalb einer echten produktiven Auftragsvorbereitung
ab. Eine fehlende Ersatzmarke, eine einzelne fehlende Regelmarke neben einem vollständigen
Auftrag, eine leere Aufnahme mit behaupteter Arbeit, ein falscher Laufbezug und ein verschobenes
Kindfenster brechen die jeweilige Prüfung. Das getrennte Manifest weist eine einzelne fehlende
Marke und einen fehlenden vollständigen JFR-Chunk auch bei weiterhin lesbaren Dateien nach.
Ein gültig leerer Claim bleibt von einem übersprungenen Claim unterscheidbar. Die Vorprobe
enthält einen rückgerollten JDBC-Aufruf.

Aus dem geprüften JFR-TSV ergibt sich die exklusive Restzeit eines Elternfensters durch
Abzug der Vereinigung seiner direkten Teilintervalle. Die geschachtelten Teilzeiten lassen sich
anhand von Quelle, Folgenummer und Faden derselben Replikat-JVM erneut zuordnen. Deren Summe über
JVMs bezeichnet Kapazitätszeit. Kritischer Pfad, CPU-Zeit und isolierte Server-/WAL-Anteile wurden
in dieser Reihe nicht gemessen.
