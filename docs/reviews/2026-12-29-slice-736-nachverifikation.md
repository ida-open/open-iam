# Nachverifikation von slice-736 am 29.12.2026

**Ergebnis** — Die Befunde der [ersten Verifikation](2026-12-29-slice-736-verifikation.md) sind geschlossen.
Die drei Lieferpunkte sind fachlich belegt. Für die Closure bleiben die vollständigen E2E-Läufe und §7 offen.

Geprüft ist der Lieferdiff ab `ba0d7988e` von main bis einschließlich der
[fünften Nachschau](2026-12-29-slice-736-review-r5.md). Grundlage sind der feste Quellstand, die Fallliste,
die Stempel, die Sensorprotokolle und die Eingriffe und Ergebnisse der Gegenproben in der Wegwerfkopie.
Die Verifikation hat keine eigenen Builds oder E2E-Läufe gestartet.

## Plan, Entscheidungen und Gegenproben

### Auslöser

- **T1 und T2.** `RulePackageReader` hält den deklarierten Namen und den optionalen Typfilter in der kanonischen
  Form. Ohne Teilnehmer gelingt die Übergabe beider Formen. Die Aktivierung scheitert, der aktive Bestand bleibt
  leer. R5 weist getrennt nach, dass die Abweisung deklarierter Namen und die Gleichsetzung fehlender Deklarationen
  mit einer leeren Menge auffallen. Beim Wegfall der jeweiligen Feldprüfung fehlt die erwartete Ausnahme für
  Fremdtyp, `change`, `relationTypeId`, leeren und musterwidrigen Filter.
- **T3.** `RuleCheckerTest` prüft die Regel und den Zugriff auf `resource` ohne festen Typ, die Definition ohne
  beide Zugriffe sowie Regeln mit passendem und abweichendem Typ. Die drei Eingriffe, die jeweils einen zulässigen
  Typ unterstellen, umgehen die erwartete Abweisung. Das deckt SPEC-462 Nr. 2 b) und Nr. 3 ab.

### Beginn

- **T4 und T5.** `ProcessStateFacts` und `ProcessExecutionAuthority` lassen den offenen Filter zu.
  In Unit und Durchstich beginnen der passende und der offene Prozess am Objekt der Quelle. Die Gegenproben
  zeigen eine zusätzliche fremde Definition, einen fehlenden offenen Beginn und die falsche Objektkennung.
  Der Brokerfall in `ProcessEmitEventTest` zählt vor, am und nach dem Wirkbeginn kumulativ 0, 2 und 4 Instanzen,
  auch bei erneuter Zustellung. Ein strenger Zeitvergleich verliert den Grenzfall. Ein Schlüssel ohne
  `eventId` lässt am Ende nur zwei Instanzen übrig. Ohne Beginn am Brokereingang fehlt im Durchstich bereits
  die erste Instanz. Das entspricht der Trennung der Zustellwege in
  [ADR-0021](../plan/adr/0021-workflow-engine.md).
- **T6.** Nach der Rücknahme bleiben allein die Quelle und eine leere Outbox. Bei Wiederholung entstehen
  die hörenden Instanzen genau einmal. Mit abgetrennter Transaktion findet `ProcessEmitEventTest` in R7
  schon nach der Rücknahme mehrere Instanzen. In R8 führt `T6_inline` unmittelbar nach dem Einfügen von
  `mitte` deren ersten Schritt mit der Transaktion der Quelle aus. In `ProzessEreignisDurchstichTest`
  steht dadurch in Zeile 103 bereits `ziel` neben `quelle`, `mitte` und `offen`. Die Kontrolle sieht
  `ziel` erst nach dem nächsten Schritt und zwei verschiedene Transaktionen der Ereignisse.
- **T7 und T8.** Ohne Übernahme der weiteren Urheber fehlt die zweite Person. In R7 erzeugt der zusätzliche
  Zugriff auf die aktiven Stände des zweiten Mandanten dort trotz der Trennung Instanzen. Bei gelöschtem Objekt
  bleibt die Kennung mit und ohne festen Typ erhalten. Der Testauswerter meldet beim Lesen des fehlenden Objekts
  `EVALUATION_ERROR`, die Instanz scheitert beim einzigen Versuch. Der erzwungene Bestandszugriff beim Senden
  führt schon dort zu `RETRY`. Die beiden übrigen Gegenproben verwechseln das fehlende und das gelöschte Objekt.
- **T9.** `EventTriggerTest` und `ProcessBrokerIntakeTest` prüfen fehlende und ungültige Aggregat- und
  Instanzkennungen sowie einen nicht textförmigen Typ. Bei gelockerter Prüfung bleibt die Ausnahme aus oder
  der Brokerweg verarbeitet die Zeile. Beim Schreiber ist die Aggregatkennung eine zwingend vorhandene UUID.
  Die drei veränderbaren Nutzfeldfälle prüfen Ausnahme, leere Outbox und fehlende Instanzen.
- **T10.** Der Durchstich prüft Sperrfolge, den gemeinsamen Zähler für `40P01`, den einmaligen Beginn,
  die Vormerkung und den Versuchszähler. Die vorgezogene Instanzsperre scheitert an der ersten Sperre
  der sendenden Seite. Dort verlangt der Test die Korrelation.

### Kreisprüfung

- **K1 bis K3.** Die Aktivierung prüft unter der Sperre des Mandanten die weiteren aktiven Pakete.
  Bei gleichem oder offenem Typ belegen Fehlerpfad, Ablehnung im Audit, unveränderter aktiver Bestand
  und leere Instanzliste die Abweisung. Ignorierte aktive Stände und ausgelassene offene Filter lassen
  die Ablehnung entfallen. Der getrennte Typ und das Warten sind wirksam. Ohne Typvergleich scheitern
  der Zweierkreis in Unit und die Aktivierung von `getrennt/anderertyp` im Durchstich. Eine Wartekante
  erzeugt den falschen Kreis am Sendeschritt nach dem Warten.
- **K4 und K5.** Der direkte Selbstkreis und das Paket mit beiden Richtungen scheitern schon bei Übergabe.
  Ohne die jeweilige Prüfung bleiben die erwarteten Ausnahmen aus. Der Durchstich vergleicht bei K5
  die Belege der Übergabe vor und nach dem Versuch. Bei K4 verfolgt R8 am `BRANCH` ausschließlich
  `otherwise` bis `END`. Das übergeht den Sendeschritt im anderen Zweig. In Zeile 160 bleibt die
  erwartete Abweisung des Selbstkreises am Pfad `$.processes[0].steps[2].eventType` aus.
- **K6 und K7.** Die gleichzeitigen Aktivierungen liefern genau einen Erfolg und eine Kreisdiagnose.
  Lesen beide Seiten den Bestand vor der Serialisierung, zählt der Durchstich zwei Erfolge.
  In getrennten Mandanten gelingen beide Aktivierungen. Die zusätzliche Kante des fremden Mandanten
  führt in R7 zur falschen Kreisdiagnose am Sendeschritt von `zwei/zwei`.
- **K8.** Die Suche trägt den festen Typ über offene Filter. R5 trifft den Dreierkreis mit drei festen
  gleichen Typen sowie den vollständig offenen Kreis. Die Beschränkung auf zwei Kanten verfehlt in R7
  den Kreis mit offenem Zwischenfilter. Der erste Nachbarvergleich in R7 erkennt den Typunterschied
  noch über die Schließkante. R7b lässt den Typ der Quelle beim Einstieg weg und reicht nur den letzten
  Filter weiter. Damit scheitert die erlaubte Dreierkette mit verschiedenen festen Typen in
  `DeclaredEventCyclesTest` Zeile 87. Die erlaubte Zweierkette in Zeile 86 bleibt dabei grün.
- **K9 und K10.** Zählt der Objektbefehl als auslösende Kante, meldet die Prüfung einen Kreis bei
  `links`. Bleibt der ersetzte Stand in der Suche, scheitert die erneute Aktivierung des zweiten Pakets.
  Der Lieferstand akzeptiert beide Fälle.

## Abgleich und Übergabe

Die Satztabelle deckt die Zusagen aus
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) im Umfang
von slice-736 ab. `PackageContentReader` nutzt den Reader im Modell. Die Fälle ergänzen die bestehenden
Testklassen und nutzen `ProcessWorld` unverändert. Die Basiskomposition und die Ports bleiben unverändert.
Die [Anwenderdokumentation](../user/regelpakete.md) erklärt Filter, Kreisregel und Grenzen. Die Abgrenzung
zu slice-296 und slice-735 bleibt gewahrt. Weitere Frameworktypen liegen bei slice-738, die verteilte
Komposition bei slice-512. Kreise über Datenänderungen, Activities und Verbraucher liegen außerhalb.

Die fokussierte Kontrolle in der Wegwerfkopie bestand mit zwölf Ereignis- und fünf Brokerfällen, darunter
beide Fälle für REG-E2E-020. Die R8-Änderungen stimmen mit dem Diff der Kopie überein. Das Protokoll
`r8ram736.log` nennt Exit 2. Der XML-Bericht weist für beide ausgewählten Fälle die beschriebenen
Fehler ohne Auslassung oder Aufbaufehler aus. Die betroffenen Quell- und Testdateien sind gegenüber
der Grundlage dieser Probe im Lieferbaum unverändert.

Nach dem Merge fehlte zunächst der Vertragsbericht. Der Folgelauf `int736m.log` belegt bei Exit 0
602 bestandene Vertragsfälle, drei ausgeführte Integrationen und zwei übernommene Generatorprüfungen.
Alle fünf Hashes stimmen mit den eingecheckten Stempeln überein. `make stempel-check` nennt keine
ungültige Einheit gemäß [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).
`make spec-abdeckung` meldet 4561 Fälle mit Kennung und null Befunde. Die Fallliste führt die Tags
der geänderten Fälle und die beiden Durchstiche für REG-E2E-020. Die Matrix liegt nach dem Merge vor.
Der Baumnachweis von `make gates` einschließlich `make port-signaturen-check` entspricht dem eingecheckten
Stand mit Matrix und Stempeln. `make process-proof-check` meldet auf beiden JDKs je 3955 Formen ohne Befund.
Danach kam allein die fünfte Nachschau hinzu.

Die Closure hält je vollständigem E2E-Lauf Exit und Commit auf dem Stand für main fest
([ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
Offen bleiben Lerneintrag, Registerausgang und die drei Risikoausgänge in §7. Die Wellen-Closure prüft
die Paarungen aus Anker, Folge-Slice und Register.
