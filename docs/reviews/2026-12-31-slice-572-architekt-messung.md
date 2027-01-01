# Slice 572 · Messurteil zu [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)

**31.12.2026 · Architect · Urteil nach vollständigem Nachlauf**

Der Vorbehalt zur B-Kontrolle und Gesamtauswertung ist ausgeräumt.
**Der Messauslöser ist eingetreten. Ich bestätige
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) unverändert.**
Die Messpflicht aus Slice 572 §§2 und 3 ist nachgewiesen. Die technische Ursache der Zielverfehlung bleibt offen.
Der geprüfte Entwurf von Slice 819 trägt genau diese Folgeaufgabe. Das Urteil betrifft die Messung.
Die übrigen Kriterien der Slice-Closure und die Freigabe eines Release sind gesondert nachzuweisen.

## Messbefund

| Profil | Replikate | Vorlauf Median s | Vorlauf Aufträge/s | Nachlauf Median s | Nachlauf Aufträge/s | Zusätzliche Bindungssitzungen vor → nach |
|---|---:|---:|---:|---:|---:|---:|
| A | 1 | 199,789685138 | 50,05 | 165,820648267 | 60,31 | 0 → 1 |
| A | 2 | 130,190705242 | 76,81 | 123,027169109 | 81,28 | 0 → 2 |
| B | 1 | 278,121480488 | 35,96 | 297,351303125 | 33,63 | 0 → 1 |
| B | 2 | 234,769227412 | 42,60 | 210,547185848 | 47,50 | 0 → 2 |

Je Zeile und Messstand fünf Läufe zu 10.000 Aufträgen. Der Median ist der dritte aufsteigend geordnete
Wert von `LAUF dauer_ns`. Der Durchsatz ergibt sich aus 10.000 × 10⁹ geteilt durch diesen Wert.
Gemäß SPEC-203 Nr. 2 und Messauswertung.kt Zeilen 72–105 zählt für A die Quote der Mediane R1/R2.
Vor Einführung ergeben 199789685138 / 130190705242 den Faktor **1,53459254**.
Danach ergeben 165820648267 / 123027169109 den Faktor **1,34783763**.
Beide verfehlen die Mindestquote 1,6 aus
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und SPEC-190. B schreibt
  rechterelevante Werte
und hat nach SPEC-203 Nr. 2 a) kein Quotenziel.

Beide Messstände liefern je 20 fachlich erfolgreiche Ergebnisprüfungen, einen identischen Digest innerhalb
jedes Profils der jeweiligen Reihe, Restbestand und Mehrfachübernahmen null, A 30/30 und B 19/19 richtige
Gegenproben sowie erfolgreiche Archivprüfung. Die Reihen haben je einen eigenen Ausgangsbestand.
Pruefung.kt Zeile 79 berücksichtigt Objekt-IDs im Digest. Die Aussage zur Ergebnisgleichheit gilt jeweils
für die zehn Kopien je Profil und Stand.

Für den Nachlauf habe ich alle 20 Zellen im Rohprotokoll mit dem Lauf-TSV, der abgeleiteten Statistik
und dem Protokoll im Außenlog abgeglichen. In jeder Zelle stimmen die bestätigten Rückschreibungen mit
Outbox je Replikat mit den Schreib-Commits überein. Je Profil fünfmal ein und fünfmal zwei Replikate
ergeben zusammen 30 Replikatwerte, **200.000 bestätigte Schreibvorgänge insgesamt**, 100.000 je Profil.
Alle Zellen haben Exit 0, null Rollbacks und den erwarteten Rechtevorschub von 0 bei A oder 10.000 bei B.
Je Replikat eine ursprüngliche Bindungssitzung zusätzlich zum Vorrat von zehn Arbeitsverbindungen.
Im Vorlauf ergibt sich null aus der fehlenden Anbindung im Stand. Der frühere Sensor zählt keine Sitzungen.

Der Nachlauf weist im [Protokoll](../plan/adr/belege/0137/nachlauf/protokoll.txt)
Zeilen 452 und 831 beide Gegenprobenergebnisse aus.
Zeilen 834–846 enthalten beide Profilurteile, allein für A `erreicht=false`, `ENDE … status=1`
um 04:52:58 MEZ und `ARCHIV pruefung=ausgaben ergebnis=PASS`. Das Außenlog endet um 04:53:00 MEZ
mit Make-Exit 2 nach Rezeptfehler 1. Auch der Vorlauf endet mit Sensorstatus 1 und Make-Exit 2.
In beiden Fällen erklärt die verfehlte Quote allein den Ausgang. Ein technischer Sensorabbruch liegt nicht vor.

## Begründung und Reichweite

Der Auslöser von [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) greift bei Verfehlung
  nach Einführung der Bestätigung, auch bei vorbestehender
Lücke. Die ursprüngliche Sitzung hält den Schutz einer Komposition zwischen Transaktionen. Nach Erwerb
der geteilten Sperren auf der Arbeitsverbindung bestätigt sie die fortbestehende eigene Berechtigung vor
der Facharbeit. Damit kann eine andere Instanz die alte nach Verbindungsverlust nicht wieder zum Schreiben
berechtigen. Dieses Verhalten schützt das Austragen und die Vollständigkeit des Modulverzeichnisses
für die Mandantenlöschung nach [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), SPEC-428 Nr. 8 und SPEC-441 Nr.
  2 i).
Die Messung begründet keine Änderung dieses Vertrags. Der unabhängige Auslöser für einen ungeschützten
Schreibweg bleibt bestehen. Für die Abdeckung der übrigen Transaktionseinstiege ist K3 maßgeblich.

Bei A stiegen beide absoluten Durchsätze, R1 relativ stärker als R2. Der Rechner und die Zuteilungen
blieben gleich, die Hintergrundlast wechselte. Auf dem Messrechner teilten Anwendung und Datenbank CPUs 1–3,
Steuerung und Archiv nutzten 4 bzw. 5. Die CPU-Paare 2/3 und 4/5 sind SMT-Geschwister. Die Stichproben
auf CPUs 1–3 reichen in A vorher von 67 bis 100 %, nachher von 41 bis 99 %. Ein Faden je Replikat,
Übernahme 16, Wartegrenze 30 s und Höchstalter 30 min blieben gleich. Die Replikate nutzen eigene
Sitzungen. Konkurrenz mehrerer Fäden auf einer gemeinsamen Sitzung wurde nicht isoliert gemessen.

Im Vorlauf überschnitt sich A-lauf3-r1 unter anderem mit der kurzen Architekturprobe von 567.
Im Nachlauf lag die frühere serielle Kontrolle von 816 über A und der Vorbereitung von B.
Der anschließende Gatelauf von 816 überschnitt sich mit B-lauf1-r1. Der Abschlusslauf von 816 begann
laut Buchungsangabe um 04:19:37 MEZ innerhalb von B-lauf1-r2 (04:16:24,034 bis 04:20:20,929 MEZ
aus `start_ns` und `dauer_ns`). Das erste gemeinsame Prozessbild
stammt von 04:19:41, das zum Messende von 04:52:58.
Das erste folgende Containerinventar B-lauf2-r1 nennt das separate Projekt von slice-816.
Diese Überlappung liegt vollständig nach dem A-Messfenster.
Weitere Arbeiten sind in den Lastbelegen sichtbar.
Die wechselnde Fremdlast erlaubt keine kausale Zurechnung der Differenz zur Bestätigung.

Für A mit zwei Replikaten liegt der Median der fünf Warteanteile im Nachlauf bei 0,46 % für den
Rechtezähler und 1,58 % für den Kettenkopf. Je Lauf 100 × `rechte_warten_summe` bzw.
`kette_warten_summe` geteilt durch `schreib_tx_summe` aus COMMIT_ZEITEN_NS.
In jeder A-Zelle ist die Kettenhaltezeit größer als die dortige Wartezeit.
Die dominierende Kettenwartezeit aus [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)
  und der ursächliche Rechtezähler aus [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)
sind nicht belegt. Der höhere B-Warteanteil am Rechtezähler fällt außerhalb der Quotenvorgabe.

## Verantwortung und Übernahme

1. **Architect.** Die Bestätigung der geltenden Entscheidung ist das Verdikt nach Baseline Modul 4 und
   Modul 8, Wellen-Closure Schritt 2. Der Planner belegt den Trigger-Audit von wave-004-kern damit.
   Für die unveränderte ADR ist keine erneute Annahme durch den Operator erforderlich.
   Eine ablösende Architekturentscheidung bedürfte einer neuen ADR mit Supersedes und Annahme durch den
  Operator. Eine Änderung der Zusage von
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verlangt einen menschlich
  entschiedenen Change Request.
   Beides wird hier nicht vorgeschlagen.
2. **Planner von 572.** In §7 Messwerte, Sensorstatus und Make-Exit, Auslöser und dieses Urteil verankern.
   In §6 für den Einfluss der Bestätigung „weiter offen“ mit Träger Slice 819 setzen. Der Trigger ist
   eingetreten, die Ursachenzuordnung bleibt offen. Unter BEO-ALL/aufwand-der-modulschreibbindung-ungemessen
   den dritten Beleg zu 572 aufnehmen und der wave-004-kern zum Lese-Schritt zuordnen. Ebenfalls die
   Fremdlast unter BEO-ALL/messung-unter-fremdlast belegen.
3. **Slice 819.** Den geprüften Entwurf vor der Closure von 572 in open übernehmen, den Planreview mit
   ablegen und die Verweise nach dem Move von 572 nachziehen. SHA-256 des Entwurfs stimmt mit dem
   Planreview überein (`239eb79d41111ff7296fa00f60c7c376acea402b333b5de88ffc64162ee55bfe`).
   §§1–3 tragen die unveränderte Wiederholung und getrennte Zeitmessung der Sperren, Bestätigung und
   übrigen Arbeit bei aktivem Schutz. F-1 grenzt die Zeit vor isValid und die fehlende Konkurrenz auf
   derselben Sitzung zutreffend ab. Bei erneuter Verfehlung sind Architect-Urteil und konkreter
   Folgeträger geschuldet. §4 verlangt zum Start das abgeschlossene 572 und die Zählung auf main.
4. **Slice 513.** Nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4 gehört
  die lokale Messung außerhalb von make gates zum Messauftrag
   von 572. Der Quotenausgang allein erfordert keinen Gate-Carveout. Die Release-Messung mit den
   Pflichtgegenproben verbleibt bei 513. Ein fehlender, fehlerhafter oder zielverfehlender Pflichtlauf
  sperrt die Veröffentlichung gemäß
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), SPEC-121 Nr. 3–4 und
  SPEC-203.

**Archivierte Fassung.** Die Fundstellen zeigen auf die [Messbelege](../plan/adr/belege/0137/README.md).
Die lokalen Ablagehinweise entfallen. Rechner, parallele Projekte und Container sind anonymisiert.
Die [ergänzende Prüfung](2026-12-31-slice-572-architekt-trigger.md) bewertet den zweiten Auslöser
und die Gültigkeit des Nachlaufs nach dem Code-Review.
