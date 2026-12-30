# Slice 795 zur Nachschau

Der Zweig slice-795 liegt in /Development/ida-open/open-iam-795. Auf den im Erstbericht geprüften Stand
b08e865d7 folgt a0708b7df mit den Korrekturen. Der Plan bleibt in-progress. Der Bericht ergänzt
/tmp/795-handoff.md. Abgleich mit dem Arbeitsstand von slice-636 ergab die Erweiterung von ProtectedProbe um
das berechnete label. Die Korrekturen auf a0708b7df ändern keine Zeile in ProtectedValuesFixture.kt. Die gemeinsame
Fixture bietet keys.tokenBytes bereits auf dem Vorgänger 99eba2592 an.

## F-1

Nach dem Ende beider Läufe liest die zweite Instanz den alten Siegelschlüssel als vernichtet.
In TresorumstellungDurchstichTest folgt für jedes der 501 Objekte zuerst die Gleichheitsabfrage
über selectByText mit dieser Instanz, dann die Rückführung über den Port derselben Instanz.
Erwartet werden genau die zugehörige Kennung und der ursprüngliche Klartext. Die drei Stichproben
vor der Vernichtung und der Abgleich des Objektstands samt Historie bleiben bestehen.

## F-2

Der stabile Wechsel in ProtectedValuesDurchstichTest nutzt synthetische, unterscheidbare Klartexte,
die Uhr der Fixture und einen eigenen Tokenstrom aus Random(242). ReidentificationScanner erfasst
vor und nach dem Wechsel die gespeicherten D1- und T1-Formen und die Token, öffnet die Siegel und
prüft die Klartexte. Der stabile Fall hat absichtlich zwei Objekte mit demselben Token. In den
Rückführungsfällen bleibt die Prüfung auf verschiedene Formen und die erwartete Eintragszahl bestehen.
Der Scanner verlangt für den stabilen Fall ein erfolgreiches Suchereignis, durchsucht die Zeilen des
Mandanten, die Ausgaben von recordOutputs, die Anwenderlogs und Signale sowie die beiden Arten von
Eindeutigkeitsfehlern. Er prüft auf Text und auf Hexdarstellung. Die Suche nach Formen in gespeicherten
Zeilen gilt für Audit, Decision und Trace. Das SQL-Anweisungsprotokoll des Treibers bleibt wie zuvor aus.

## F-3

Am Wechselfall entfällt die Zuordnung PSEUDO-E2E-001. Der gesonderte Fall mit gleichen und
verschiedenen Klartexten ist unverändert. /tmp/795-evidence/check-F3.py prüft die Tags am
Wechselfall auf beiden Ständen. In F3.log ist auf b08e865d7 die Zusatzzuordnung rot, auf
a0708b7df bleibt dort allein PSEUDO-E2E-009 grün.

## Prüfumgebung

Das Gate-Profil nutzt einen Scope mit 300 % CPU und 3 GiB sowie 1,5 GiB für Dienste.
Für die Gegenprobe im getrennten Arbeitsbaum open-iam-795-mut waren neben dem eigenen 3-GiB-Scope
mit 300 % CPU weitere 3 GiB für Dienste gebucht. Eigene Gradle-Ablage je Arbeitsbaum. Die erste
Budgetabfrage aus dem Terminal fand die CPU-Datei seines Scopes nicht und endete vor einer Buchung.
Der Beobachter in einem eigenen systemd-Scope erfasste die Kapazität und startete die Gates.
Die Mutationsprobe nutzt make e2e-embedded mit einem Testfilter für vier Klassen in der Wegwerfkopie.
Der SHA-256 des dortigen Patches 795-mut4.patch ist
29f4e3524f062e2139a8594e794b3af996d2651c3b155486d670384c2b489e59.

## Erster Korrekturstand und Gate-Beleg

make -k solid-check spec-abdeckung gates auf a0708b7df mit Exit 0 nach 0,03 s Wartezeit und
265,43 s Laufzeit. 795-gates6.log belegt solid-check ohne Befund, frische PASS der Referenzanwendung
auf JDK 21 und 25, die gültigen Stempel und spec-abdeckung ohne Befund. Die Matrix zählt in
beiden Ansichten einen Fall für PSEUDO-E2E-001. F3.tsv ist der Auszug aus der erzeugten Fallliste.
Die Änderungen an Matrix und Stempeln stehen allein in 46c2447a6. Sein Git-Baum
dce8c92d131c50345b0372109c08d7537f773ff0 entspricht .harness/state/gates-passed.tree.
git status und git diff --check sind sauber. Der Diff zur Erstprüfung liegt in
/tmp/795-evidence/review.diff.

## Erste Gegenprobe

Auf a0708b7df mit 795-mut4.patch waren von 39 Fällen 26 grün. Nur die 13 geplanten Varianten
wurden rot. F1destroy nimmt die Treffer allein dann weg, wenn die Schlüsselsicht vault-1 als vernichtet
meldet. Die Portabfrage liefert die leere Menge und der neue Sollvergleich schlägt an.
F2audit schreibt die im Aufruf gebildete alte D1-Form, F2clear den Canary in das Suchereignis.
Beide Male meldet der Scanner public.blf_audit. F2log gibt die neue D1-Form aus und der Scanner
meldet Ausgaben. Die übrigen neun Fälle zeigen die bereits in der Übergabe genannten Befunde.
Die Gegenprobe lief nach 0,11 s Wartezeit 398 s und ergab erwartungsgemäß Exit 2. Belege in
/tmp/795-evidence/red4 und red4-summary.log.

## Nachschau zur Puffergrenze

Die Nachschau hat einen weiteren Fall der Klasse F-2 ergeben. Der vorschriftsmäßig begrenzte Adapter
MemoryObservability(null) kann Signale nach dem zwanzigsten Eingang oder bei einer größeren Menge
von Momentwerten beim Export verwerfen. Ein Export zwischen den Aufrufen schließt diese Lücke innerhalb
eines Aufrufs nicht. Auf 07c883cdf beobachtet PseudonymSignals die Eingaben vor der Pufferung.
Der gebundene Testadapter führt die Operationen weiterhin aus und bestimmt selbst, wann ein
Momentwert abgerufen wird. Die Beobachtung kopiert die Namen, die einzelnen Messwerte inklusive
Attributen, die Spaneingaben einschließlich des Parent, das Ergebnis bei end, Zähler, Verteilungen und
Logeinträge. Der Scanner wertet die Eingaben über capturedSignals aus. signals bleibt für typisierte
Prüfungen der tatsächlichen Auslieferung erhalten. Die gemeinsame Fixture bietet die Erfassung auch für
slice-636. Die Klasse ProtectedProbe und das dort ergänzte label bleiben getrennt.

Die erste erweiterte Wegwerfprobe erzeugte versehentlich mehrfache Deklarationen von red795_F2log.
Der korrigierte Aufbau zählt vor dem Start die erzeugten Methoden. Die sieben weiteren Mutationen
setzen bei der stabilen Portabfrage die tatsächliche D1-Form unter mac-2 als Markierung. Noch während
dieses Aufrufs werden vor der Preisgabe zwanzig harmlose Spans beendet. Die Varianten betreffen
Spanattribute, das Ergebnis von end, Zähler, Verteilung, Logeintrag, den 21. Messwert eines Abrufs
und den Namen eines Momentwerts ohne Messwerte. In allen Varianten wird nach dem Export zuerst geprüft,
dass die Form den Empfänger des gebundenen Adapters nicht erreicht hat.

## Lieferstand

Auf 07c883cdf lief make -k solid-check spec-abdeckung gates nach 0,03 s Wartezeit
303,68 s und endete mit Exit 0. Die Referenzanwendung lief auf JDK 21 und 25 frisch.
Die Matrix ist unverändert. stempel-check ist grün. a8a781805 enthält ausschließlich die
erzeugten Stempel. Sein Baum 0947dc97ade32779daf124d3388a2e8b4d66d454 stimmt mit
.harness/state/gates-passed.tree überein. git diff --check und der Arbeitsbaum sind sauber.
Der Diff zur Erstprüfung liegt in /tmp/795-evidence/review-final.diff und das Protokoll
in /tmp/795-evidence/795-gates7.log.

Die erweiterte Gegenprobe verwendet 07c883cdf mit dem Patch 795-mut6.patch
(SHA-256 005c11a5b9fa4691a6720fb5c7118d0d067829a59518e24571b1bacbda6d2e15)
im eigenen Wegwerfarbeitsbaum. Die vollständigen E2E-Läufe bleiben der Closure auf dem
Integrationsstand vorbehalten. Gegenüber 97db41d7e sind Matrix, Sensoren und Stempel bei der
Integration beider Zweige abzugleichen. Die Proben betreffen den Stand vor der Integration.

Die letzte Gegenprobe dauerte 433 s nach 0,177 s Wartezeit und lieferte erwartungsgemäß Exit 2.
Die Auswertung von 46 JUnit-Fällen ergibt 26 bestandene Kontrollen und genau die 20 erwarteten
Fehlschläge, keine Fehler und keine übersprungenen Tests. Alle sieben späten Signale wurden mit
„Geschützter Wert in Ausgaben“ erkannt. Auch alle 13 Mutationen der ersten Gegenprobe schlugen
mit den erwarteten Befunden an. Die Positivkontrollen liefen in 4,062 s für den stabilen Fall,
28,465 s für L2, 1,872 s für L3, 11,536 s für L4 und 3,245 s für C11. Messung und XML stehen in
/tmp/795-evidence/795-e2ered6.log und /tmp/795-evidence/red6. Die Auswertung liegt daneben in
red6-summary.log, die ausführbaren Prüfungen in check-red6.py. Die Buchungen sind beendet.
