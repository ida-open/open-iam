# Verifikation von Slice 736 · erste Runde am 29.12.2026

**Ergebnis offen.** Geprüft ist der Lieferstand auf dem Zweig slice-736 nach dem
[Review](2026-12-29-slice-736-review.md). Die drei Lieferpunkte betreffen
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
[ADR-0021](../plan/adr/0021-workflow-engine.md).
Der Abgleich mit §2 und §3 ergibt Lücken im Nachweis für Beginn und Kreisprüfung.

## Plan und Lieferung

- T1 bis T3. Modell, Reader und Regelprüfung decken kanonische Form, Feldfehler und die Typbindung ab.
  Die Strukturprüfung liegt in RulePackage.kt. PackageContentReader.kt nutzt den bestehenden Aufruf.
- T4 bis T10. ProcessStateFacts, EventTrigger, ProcessExecutionAuthority und ProcessKernel tragen Filter,
  Objektbezug und Beginn. ProcessEmitEventTest prüft Wirkbeginn am gemeinsamen Einstieg mit ObjectChanged,
  erneute Zustellung, Urheber und Kette. Die Durchstichfälle prüfen Commit, Wiederholung und Sperrfolge.
  Die Testdaten entstehen lokal in den Fällen. ProcessWorld bleibt dafür ausreichend.
- K1 bis K10. RuleChecker verfolgt den festen Typ über offene Filter. RulePackageCatalog prüft die aktiven
  Pakete des Mandanten unter Ausschluss des ersetzten Stands. Die Tests erfassen Selbstkante, Weg hinter BRANCH,
  Warteereignis, konkurrierende Aktivierungen, Mandanten, drei Pakete, Objektbefehle und Ablösung.
- Die drei Lieferpunkte respektieren die Grenze von Slice 296. Weitere Frameworktypen, verteilte Komposition
  und Kreise über Datenänderungen, Activities und Verbraucher liegen außerhalb. Die Anwenderdokumentation
  beschreibt deklarierte Auslöser und diese Grenze. Der Diff enthält keine Portänderung.

## Befunde zur Abnahme

- T4. In ProcessEmitEventTest.chain und im Durchstich fehlt der Gegenfall mit abweichendem festen Typ
  neben passenden Auslösern beim selben typisierten Ereignis. Beide Stufen müssen dessen Ausschluss zeigen.
- T8. Der Fall ohne Objekt und der Leser des Umschlags belegen die Unterscheidung der Kennungen.
  Für ein gelöschtes Objekt fehlen der Beginn mit anschließender EVALUATION_ERROR beim Lesen und der
  Beginn mit erhaltenem Objektbezug bei fehlendem Typ der sendenden Definition.
- T9. EventTriggerTest belegt die Ausnahme des Lesers. Offen sind die Folgen der fehlerhaften Zeilen für
  den Schreiber, die Instanzzahl und die Brokerzustellung.
- K2. DeclaredEventCyclesTest akzeptiert verschiedene Typen. Der Durchstich prüft die Ablehnung für
  identity und den offenen Filter. Die erfolgreiche Gegenrichtung mit anderem Typ fehlt in E2E.
  Bei K1 prüft er leere Instanzlisten vor einer Auslösung, bei K5 allein die Ausnahme bei Übergabe.
  Für beide fehlt die direkte Kontrolle des wirksamen beziehungsweise gespeicherten Stands.
- §2 verlangt jede rote Mutation aus §3. Die Protokolle 736Mut1 bis 736Mut3 zeigen mehrere rote Methoden.
  Dieselbe Methode prüft etwa K1, K2 und K8 nacheinander. Ein Abbruch an der ersten Zusicherung lässt die
  weiteren Mutationen offen. Die Eingriffe je Feld in T2 und je Variante in K8 brauchen eindeutige Belege.
  736mut-k3-source.log trifft den Wartefall, 736mut-k6-final.log die gleichzeitige Aktivierung und T10.
  736mut-unit-final.log trifft die Methoden für T9, K7 und K9 vor dem Abbruch des Laufs.

## Sensoren und Übergabe

Die Matrix liegt im Commit der Ergänzungen nach der Vereinigung. Das Protokoll 736units.log nennt 4538 Fälle
und null Befunde. 736final-gates.log belegt zweimal 3955 Formen ohne Befund, die Untergrenze aller 23 Module
und gültige Stempel. Der Signaturvergleich ist in repo.mk an das Gate gebunden. Die eigene Stempelprüfung
steht wegen der laufenden Durchstiche aus. Das unabhängige Review ist bestanden.

Der Implementer erhält die offenen Zellen zur Nacharbeit. Die Closure trägt die E2E-Ergebnisse nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
Gates und Stempel auf dem Lieferstand, Lerneintrag, Register und Risikoausgänge nach. Die drei Paarungen
prüft die Wellen-Closure.
