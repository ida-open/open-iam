# Verifikation · slice-049 · 2026-12-08

**Rolle** Verifier · **Mess- und Gate-Stand** `3cb76851d3a09796959bdbd6c755f7273ccefb67` · **Veröffentlichter
Stempel-Nachfolger** `5a81daf2a2607a8004ac7b365003faa7394ec6e4`

**Verdikt** Vollmessung, Entscheidungskonformität und technische Gate-Belege unabhängig bestätigt. A verfehlt das
Skalierungsziel. Der Betreiber behält beide ADRs bei und lässt die Leistungslücke weiter untersuchen.

Geprüft gegen [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) /13, SPEC-190/203
Nr. 2, SPEC-386, [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) /0045, die drei
Lieferpunkte des Slice-Plans und den unabhängigen R4-Review. Der R4-Prüfstand `fe46684a` und der gemessene Commit
unterscheiden sich durch die mitgenommenen Planungs-/Closure-Dokumente und die wiederhergestellte
Hilfekommentarzeile in `repo.mk` . Der Diff ändert die ausgeführte Mess- und Programmierlogik nicht. Der
veröffentlichte Folgestand enthält ausschließlich zwei Teststempel der Referenzanwendung für JDK 21 und 25.

## Vollmessung und geprüfte Eingangsdaten

Der Lauf endete am 8. Dezember 2026 um 18:35:31 UTC. Das veröffentlichte Eingabemanifest umfasst neun Dateien. Eine
unabhängige SHA-256-Prüfung aller neun Dateien bestätigte die vom Implementer erfassten Werte. Der Vergleich mit den
auf `dc5c9032` veröffentlichten Daten ergab ebenfalls neun gleiche SHA-256-Werte. Die beiden komprimierten CSV
wurden dafür gestreamt entpackt. Die unveränderten Rohdaten lagen unter
`/tmp/open-iam-slice-049-evidence/voll-3cb76851.t5fbAX` . Das Nur-Lese-Orakel
`/tmp/open-iam-verify-049-oracle.tIH07U/check.py` lief erst nach Messende auf CPU 19 und schrieb die Neuberechnung
nach `full.json` . Ergebnis der Manifestprüfung `full-manifest-verification.txt` . Die separat vorliegende
Betreiberentscheidung und der Nachweis der B-Fremdlast sind in `full-supplement-sha256.txt` zusätzlich verankert.

Das Raster enthält 20 Laufzeilen, 425.060 Ausleihzeilen und 200.030 Paket-Ladeproben. Es umfasst je Profil fünf
Paare mit einem und zwei Replikaten sowie je 10.000 Aufträgen. Der aus den Rohzeiten rekonstruierte Endstand enthält
200.000 erfolgreiche Schreib-Commits, keine Schreibrollbacks, keine Mehrfachübernahmen und keine offenen Aufträge.
Jedes Datenbankorakel meldet PASS. Die Ergebnisdigests stimmen innerhalb jedes Profils überein. A belegt je Lauf
20.003 Kettenglieder und eine unveränderte Rights-Revision. B belegt 20.007 Kettenglieder und je 10.000 genau den
relevanten Worker-Schreibvorgängen zugeordnete Erhöhungen. Die Gegenproben melden A 30/30 und B 19/19,
einschließlich fremder Ursachen bei weiter gültigem CauseSet, Ketten- und Audit-Kopfeingriffen sowie fehlerhaften
Auftragszuständen.

Die unabhängige Prüfung zählt und vergleicht die Rohmarker und rekonstruiert Laufzeiten, Medianwerte,
Paketladezeiten und Warteanteile. Das SQL-Endorakel prüft Livewert, Versionen, Outbox, den Jobbezug in den
Audit-Ereignissen und den Kettenkopf einschließlich nachgerechneter Hashes. Die veröffentlichten Rohdateien tragen
das aggregierte Prüfergebnis. Die Aktualisierungsereignisse und Audit-Drafts sind darin nicht einzeln erneut
gespeichert.

## Ergebnisse und Bezug zu Slice 043

| Bestand | Median Dauer 1 / 2 Replikate | Median Aufträge/s 1 / 2 | Befund |
|---|---:|---:|---|
| A, parallelisierbar | 63,206 s / 41,224 s | 158,21 / 242,58 | Quote 1,533224 bei Mindestwert 1,600 |
| B, rechterelevant | 144,432 s / 117,919 s | 69,24 / 84,80 | Getrennter Ausweis ohne Zielwert |
| 043, Vorrat und späterer Prozesspfad | 35,44 s / 18,37 s | 282,2 / 544,4 | Historische Quote 1,93 auf `b5c7d7b` |

Die Quote ist der Median der fünf Dauern bei einem Replikat geteilt durch den Median bei zwei Replikaten. Durchsatz
ist 10.000 geteilt durch die jeweilige Laufdauer. Die rekonstruierte Paketladezeit ist der Median der fünf Lauf-p50
aus den echten Regelpaketprüfungen. A ergibt 1,476 / 1,620 ms, B 1,381 / 1,440 ms. Die Mediane der Laufmittel
innerhalb / außerhalb der schreibenden Transaktion liegen in A bei 3,434 / 2,887 ms und 4,660 / 3,575 ms, in B bei
10,012 / 4,429 ms und 17,448 / 6,119 ms. Die Mess-Ausstattung führt je Replikat einen Faden, Abholgröße 16, Vorrat
10, Anwendung/Datenbank auf CPUs 2, 4 und 6 und Steuerung auf CPU 8. Der ältere 043-Stand lief im damaligen Aufbau
und dient als beschreibende Referenz. Die Differenz belegt keine einzelne Ursache.

Der protokollierte README-Nebenlauf lag in A3-r1 von 18:01:43 bis 18:01:57 UTC, auf CPUs 12–19. Ohne A3-r1 beträgt
die Sensitivitätsquote 1,5144, ohne das ganze Paar 1,5089. Selbst das günstigste Verhältnis aus den fünf Ein- und
fünf Zwei-Replikat-Läufen bleibt mit 1,5958 unter 1,6. Die B-Zellen zeigen veränderliche Fremdlast. B2-r1 lief mit
zusätzlichem Container und weiterer Host-Last, mit 98 % Auslastung auf den zugeteilten Kernen. B2-r2 begann bei
einer Ein-Minuten-Last von 78,16. Die protokollierten B-Werte sind beobachtete Durchsätze dieser Reihe, ohne
Leistungsziel oder kausale Zuordnung zur Nebenlast.

## Trigger und technische Nachweise

A weist 100.000 festgeschriebene SHARED-Schreibvorgänge nach. Bei zwei Replikaten beträgt das mediane beobachtete
Warteintervall am Rechtezähler 1,94 % und am Audit-Kettenkopf 3,08 % der Schreibtransaktionszeit. Zum Vergleich
umfassen das Intervall zwischen Erwerb der Rights-Sperre und Anforderung des Kettenkopfs rund 41,73 % und das
Commit-Intervall rund 43,67 %. Haltezeit und Warten sind getrennt. Die Kettenkopf-Haltezeit beträgt bei zwei
Replikaten in A 56,96 % der Laufdauer. B verwendet ADVANCE; der serielle Rights-Halteanteil beträgt 68,12 % bzw.
94,49 % der Laufdauer und das beobachtete Rights-Warten bei zwei Replikaten 35,46 % der Schreibtransaktionszeit. B
unterliegt dem Skalierungsziel nicht.

Die A-Messung belegt die Zielverfehlung, aber keinen kausalen Auslöser aus
[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) oder
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) . Der Rechtezähler ist nicht als
Ursache belegt. Die Wartezeit am Audit-Kettenkopf ist nicht der größte Anteil der Schreibzeit. Der Betreiber hat am
8. Dezember die Empfehlung bestätigt, beide ADRs bestehen zu lassen und die Leistungslücke weiter zu untersuchen.
Quelle `betreiberentscheidung.md` im Rohverzeichnis.

- Sensorstatus 1 dokumentiert die Zielverfehlung in A. GNU Make meldet dafür Exit 2. Die unabhängigen
  Koordinatorproben auf `fe46684a` zeigen fachliche Fälle ohne Wirkung bzw. mit einem gestrandeten Auftrag je Exit 1
  und einen Workerfehler mit Exit 2. Die Quellen der Messlogik blieben bis zum Vollstand gleich.
- `make gates` endete auf `3cb76851` mit Exit 0. Architektur und SOLID melden 0 Befunde, der Vertragssensor 556 PASS
  und 0 FAIL, die Stempel-Selbstprobe 254 erwartete Ergebnisse. 40 von 44 Einheiten wurden übernommen. Rohlog und
  Exitdatei `/tmp/open-iam-slice-049-evidence/gates-3cb76851.log` und `gate-3cb76851.exit` .
- Auf demselben exakten Mess- und Gate-Stand endeten `make durchstich` , `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0. Die unabhängige XML-Zählung ergibt 197 PostgreSQL-Fälle, 13
  Keycloak-Fälle und einen Ganzer-Weg-Fall. Es gab keine Fehlschläge, Fehler oder Skips. Rohlogs, Exitdateien und
  XML `/tmp/open-iam-wave003-049-smokes.tmOLc6` .
- Der nachgezogene Dokumentationsstand `dc5c9032` erhielt einen weiteren vollständigen Gate-Lauf mit 42/44
  übernommenen Einheiten, Vertrag 556/0 und 254 erwarteten Stempel-Selbstproben. Gate-Log
  `/tmp/open-iam-slice-049-evidence/gates-dc5c9032.log` .

Die vollständigen Messreihen und der historische Vergleich liegen im Primärbericht
`docs/plan/adr/belege/0023/messbericht-slice-049.md` samt veröffentlichtem Rohdatenverzeichnis. Zur Closure bleiben
die Ablage dieses Verifikationsberichts, Steering-Loop-Eintrag, Registersichtung und Risikoausgänge. Die gemessene
Zielverfehlung und der beibehaltene Schwellenwert bleiben sichtbar.
