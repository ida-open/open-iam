# Messbericht slice-049: Neuberechnung mit Rechtezähler

Am 2026-12-08 liefen beide Bestände mit je 10.000 Aufträgen, einem und zwei Worker-Replikaten und je fünf
Wiederholungen. Profil A verfehlt die Schwelle 1,6 mit der gemessenen Beschleunigung 1,533.
Profil B erreichte 69,24 beziehungsweise 84,80 Aufträge je Sekunde. Alle 20 Laufprüfungen meldeten
PASS. Der Sensor meldete Exit 1.

**Stand:** `3cb76851d3a09796959bdbd6c755f7273ccefb67`.
**Bezug:** [Slice 049](../../../planning/in-progress/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md),
[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0063](../../0063-gepinnte-werkzeuge-und-testumgebungen.md), SPEC-190, SPEC-203 Nr. 2, SPEC-386 Nr. 6 und
SPEC-463.

## Messaufbau und Betriebszustand

- A nutzt die Basiskomposition und `anzeigename/1.0.0`. B nutzt den neutral registrierten Typ
  `blf_messperson`, `anzeigename-blf-messung/1.0.0` und das signierte
  `messung-folgemodell/1.0.0`. Die Regel berechnet in beiden Fällen den Anzeigenamen aus Vor- und Familienname.
- Seed und Freigabe entstanden über die produktiven Ports. Jeder Lauf erhielt eine neue Kopie seines Bestands.
  Der Modellwechsel von B liegt vor der Starterkennung. Je Profil alternierten ein und zwei Replikate.
- Der Lauf nutzte PostgreSQL 19.0 und Temurin 21.0.13.1 auf dem i9-13900H. DB und Replikate liefen auf
  CPU 2, 4 und 6, die Steuerung auf CPU 8. Die SMT-Geschwister sind 3, 5, 7 und 9. Die Docker-Protokollzeilen
  `ZUTEILUNG` halten Image-Digest, Speicherlimit und tatsächlichen CPU-Satz je Container.
- Pro Replikat: ein Worker-Thread, Übernahme von bis zu 16 Aufträgen, 10 Pool-Verbindungen,
  Wartegrenze 30 Sekunden, Höchstalter 30 Minuten. `GRUNDEINSTELLUNG` nennt die ausgelieferten Werte.
- Der Aufbau ist die Messung der Persistenzwelle. Die Umgebung des Release-Gates nach SPEC-188 war ein
  anderer Messgegenstand.

[Protokoll](skalierung-slice-049/protokoll/hauptlauf.txt) ·
[Ergebnistabelle](skalierung-slice-049/protokoll/hauptlauf.txt.laeufe.tsv) ·
[Host-Snapshots](skalierung-slice-049/protokoll/host.txt) ·
[CPU-Stichproben](skalierung-slice-049/protokoll/host-samples.txt)

## Messergebnisse

| Profil | Replikate | Median Laufzeit (s) | Median Aufträge/s | Innen (ms/Auftrag) | Außen (ms/Auftrag) | Laden (ms) |
|---|---:|---:|---:|---:|---:|---:|
| A | 1 | 63,206 | 158,21 | 3,434 | 2,887 | 1,476 |
| A | 2 | 41,224 | 242,58 | 4,660 | 3,575 | 1,620 |
| B | 1 | 144,432 | 69,24 | 10,012 | 4,429 | 1,381 |
| B | 2 | 117,919 | 84,80 | 17,448 | 6,119 | 1,440 |

### Konkurrierende Arbeit im Messfenster

Das Protokoll beobachtete bis zu 2 fremde laufende Container. Namen im Messfenster: k3d-viper-registry,
suspicious_meninsky k3d-viper-registry.
Die Protokollzeilen `AUSLASTUNG` umschließen je Lauf die Steuerung einschließlich Endeprüfung.
Die SMT-Geschwister sind der Messung nicht direkt zugewiesen. Ihre Auslastung über die Läufe ist ein Hinweis auf
zugleich laufende Hostarbeit.

| SMT-Geschwister | Min. | Median | Max. |
|---|---:|---:|---:|
| CPU 3 | 14 % | 22 % | 97 % |
| CPU 5 | 15 % | 25 % | 97 % |
| CPU 7 | 11 % | 15 % | 97 % |
| CPU 9 | 10 % | 12 % | 97 % |

Der getrennte Sampler hielt /proc/loadavg und /proc/stat im Abstand von 30 Sekunden fest. Die Host-Datei nennt
Container, CPU-Auslastung und Prozessnamen vor und nach dem Aufruf.
Die protokollierte Ein-Minuten-Last über Aufbau, Messung und Abschluss lag zwischen 6,19 und 82,46.

Der separate README-Push lief von 18:01:43 bis 18:01:57 UTC, mit CPU-Affinität K12–K19. Er überlappt das Messfenster
von A3-r1 (18:01:30,385 bis 18:02:33,591 UTC).
Eine ergänzende Rechnung über die vier übrigen Paare ergibt 1,509. Der ausgewiesene Schwellenbefund gilt für das
vollständige Raster.

In B2-r1 lagen 96–99 % CPU-Auslastung über alle logischen CPUs an. Der Lauf erzielte 39,68 Aufträge/s, B3-r1 danach
70,25 Aufträge/s. Beide Läufe bestätigten alle 10.000 Commits und denselben Ergebnisdigest.
Profil B belegt den fachlichen Lauf unter der dokumentierten Nebenlast. Der Durchsatz gilt für das beobachtete
Messfenster.


## Rechenweg


Die Laufzeit ist der Zeitraum vom ersten Anfordern einer Verbindung bis zur letzten Commit-Antwort eines
wirksamen Zurückschreibens. Der Durchsatz je Lauf ist 10.000 geteilt durch diese Laufzeit in Sekunden. Innen ist
der Median der Laufmittel aus `commit_ende − erhalten`, geteilt je Lauf durch 10.000. Außen verwendet die Summe
der Fenster vom ersten Anfordern bis zur letzten Commit-Antwort je Replikat, abzüglich der Summe der Innenzeiten
und geteilt je Lauf durch 10.000. Die Tabelle nennt für Laden den Median der Lauf-p50 der beobachteten
`standContent`-Aufrufe. Je Intervall ist es `ende − beginn` aus der Katalog-CSV. In dieser Spanne liegen
der tatsächliche Katalogzugriff, Digest-, Bindungs- und Signaturprüfung. Die Menge schließt auch produktive
Leseaufrufe der aktiven Regel zu Beginn der Verarbeitung ein.

### Sperren und Rollbacks

| Profil | Replikate | Rechte seriell | Kette seriell | Rechte warten p50 (ms) | Kette warten p50 (ms) | Commit p50 (ms) |
|---|---:|---:|---:|---:|---:|---:|
| A | 1 | 0,0 % | 33,5 % | 0,050 | 0,039 | 1,851 |
| A | 2 | 0,0 % | 57,0 % | 0,055 | 0,054 | 1,847 |
| B | 1 | 68,1 % | 15,0 % | 0,047 | 0,038 | 1,880 |
| B | 2 | 94,5 % | 19,2 % | 5,864 | 0,040 | 1,901 |


Die seriellen Anteile sind Mediane der Laufquotienten. Zähler sind `rechte_seriell_ns` beziehungsweise
`kette_seriell_ns` der Lauf-TSV, Nenner ist `dauer_ns` desselben Laufs. Als Rechteanteil zählen erfolgreiche
exklusive ADVANCE-Commits. Die Kette zählt vom Erhalt des Kettenkopfs bis zur Commit-Antwort. Die Kettensperre
liegt bei B zeitlich innerhalb des Rechteintervalls. Die beiden Anteile werden einzeln ausgewiesen.
Die Wartezeit ist je TX `erhalten − angefragt` der jeweiligen Sperre. Die Commit-Zeit ist
`commit_ende − commit_beginn`. In der Tabelle stehen jeweils die Mediane der Lauf-p50. Die CSV behält
auch alle Rollbacks und sämtliche Marker, die beim Abbruch erreicht wurden.

| Profil | Replikate | Rollbacks | SHARED erworben | ADVANCE/EXCLUSIVE erworben | Kettenkopf erworben |
|---|---:|---:|---:|---:|---:|
| A | 1 | 0 | 0 / 0,000 ms | 0 / 0,000 ms | 0 / 0,000 ms |
| A | 2 | 0 | 0 / 0,000 ms | 0 / 0,000 ms | 0 / 0,000 ms |
| B | 1 | 0 | 0 / 0,000 ms | 0 / 0,000 ms | 0 / 0,000 ms |
| B | 2 | 0 | 0 / 0,000 ms | 0 / 0,000 ms | 0 / 0,000 ms |


Die Rollback-Spalten enthalten die Anzahl und Haltezeit-Summe aller fünf Läufe je Konfiguration, mit
`rollback_ende − erhalten` pro erworbener Sperre, getrennt von Commit-Intervallen.

### Ergebnisgleichheit und Dauerhaftigkeit

Das Datenbankorakel prüfte je Auftrag einen erzeugenden Command-Urheber, die Anlage in der Outbox, die
Objektversionen 1 und 2, genau ein wirksames Zurückschreib-Audit pro Auftrag und die ganze Hashkette bis zum
Kopf. Die B-Läufe prüften vor Start zusätzlich die offenen Anlage- und Eingabeursachen und nach Abschluss deren
Entfernung. In jedem Lauf blieb Restbestand 0. Die Ergebnisdigests sind je Profil über alle Läufe gleich.
- A · mehrfach übernommene Aufträge 0. Commit-Aufteilung bei zwei Replikaten je Paar
  4992/5008, 4992/5008, 4976/5024, 5040/4960, 5008/4992.
- B · mehrfach übernommene Aufträge 0. Commit-Aufteilung bei zwei Replikaten je Paar
  4992/5008, 5008/4992, 5008/4992, 5008/4992, 4992/5008.


Das Laufprotokoll nennt je Lauf den Rechtezähler vor und nach dem Messfenster, seine Differenz, Restbestand,
Audit-Glieder sowie den Ergebnisdigest. ΔA = 0, ΔB = 10.000. Der Probeaufbau mit je 1000 Aufträgen zeigte
denselben Fachbefund unter beobachteter Fremdlast. Seine Laufzeiten dienen dem Funktionsnachweis.
Die Koordinator-Gegenproben belegen Exit 1 bei COMPLETED ohne Änderung und bei Quarantäne während der
Übernahme. Eine Worker-Fehlermeldung im Endsignal ergibt Exit 2.

## Vergleich und Betreiberentscheidung

Der [Messbericht 043](messbericht-slice-043.md) nennt mit dem Verbindungsvorrat 34,73 und 18,21 Sekunden
(Quote 1,91), in der Nachmessung 35,44 und 18,37 Sekunden (Quote 1,93). Die damalige Komposition hatte den
Rechtezähler nicht im Schreibpfad. Laufzeitunterschiede zum aktuellen Stand beschreiben den gesamten Aufbau
einschließlich Katalog, Audit, Datenbankzustand und Umgebung.


In A mit zwei Replikaten beansprucht die beobachtete Rechtewartezeit 1,94 %, die Wartezeit am Kettenkopf 3,08 % der
Schreibzeit.
Grundlage je Lauf ist die Summe der jeweiligen Warteintervalle geteilt durch die Summe von `commit_ende − erhalten`,
verglichen als Median der fünf Laufquotienten.

Die Phase `commit` ist bei A mit zwei Replikaten die größte beobachtete Phase der
Schreibtransaktionen. Grundlage ist je Phase der Median der fünf Laufmittel, aus der Summe
der zugehörigen Rohintervalle geteilt durch 10.000 Schreib-Commits.

| Phase A, zwei Replikate | Median der Laufmittel (ms) |
|---|---:|
| `bis_rechte` | 0,127 |
| `rechte_warten` | 0,090 |
| `nach_rechte_vor_kette` | 1,945 |
| `kette_warten` | 0,144 |
| `kette_bis_commit` | 0,313 |
| `commit` | 2,044 |

Der gemessene Schwellenbefund für A allein weist den Rechtezähler als Ursache nicht nach.
A erwarb seine Sperre geteilt. Bei B serialisiert ADVANCE erwartungsgemäß und hat keinen Zielwert.
Die Wartezeit am Kettenkopf war nicht die größte Phase. Der Schwellenbefund allein erfüllt den Audit-Trigger nicht.

Der Betreiber bestätigte am 8. Dezember 2026, beide ADRs beizubehalten und die Leistungslücke weiter zu untersuchen.
Der Zielwert 1,600 gilt weiter. Die gemessenen Warteanteile stützen diese Entscheidung.
[Betreiberentscheidung](skalierung-slice-049/protokoll/betreiberentscheidung.md)

Für die Offline-Zerlegung steht die Ausleihspanne als `erhalten − angefordert` in der Rechte-CSV zur Verfügung.
Sie enthält die gesamte Rückkehr aus dem Verbindungsvorrat einschließlich möglicher Wartezeit und Validierung.
In Profil A beträgt der Median der Lauf-p95 für diese Spanne je Schreib-Transaktion mit einem bzw. zwei Replikaten
0,106 bzw. 0,174 ms.
Die übrige Schreibzeit nach Abzug der zwei Sperrwarteintervalle und des JDBC-Commits hat Mediane der Laufmittel von
1,416 bzw. 2,385 ms.
Diese Abschnitte erfassen zusammengesetzte Arbeit.
[Slice 274](../../../planning/open/slice-274-skalierungsluecke-im-schreibpfad-eingrenzen.md) zerlegt die Rohdaten.
