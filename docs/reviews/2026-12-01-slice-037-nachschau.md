# Nachschau slice-037, Commit edf460c (ein Lauf, geprüft allein H1 bis H4 und neue Lücken daraus)

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
wortgleich bis auf verlinkte Kennungen und umbrochene Zeilen abgelegt.

Verdikt
H1, H2 und H4 sind behoben. H3 ist im gemeldeten Fall behoben, die Korrektur öffnet aber eine neue Lücke:
1 neues HIGH (N1), dazu 2 MEDIUM und 1 LOW. Mit offenem N1 nicht abnahmefähig.

Stand der Findings

| Finding | Stand | Beleg und Rest |
|---|---|---|
| H1 OAuth-Bindung | behoben | [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e), 54 h), SPEC-505 Nr. 2 c), SPEC-067, THR-061/062 |
| H1 Forts. | | Deckt sich mit S. 19/20; allein Betreiberpflicht, so benannt |
| H2 Bewerber | behoben | SPEC-506 Nr. 3, SPEC-507 Nr. 4; leer oder unlesbar ist Fehler |
| H2 Forts. | | LH-Kriterium, SF-E2E-002 und 008; Annahmen in SPEC-505 Nr. 8 |
| H3 Austritt | behoben, neu N1 | `SourceRequest.exitDateColumn`, SPEC-506 Nr. 5, SF-E2E-002 |
| H4 changeOnly | behoben, Rest N2 | Flag entfernt; Ausnahmen an `TargetPair.targetType`; SF-E2E-014 |
| M1 Employee Central | Widerspruch: N3 | Als Festlegung der Session im Plan §1 geführt |
| M8 Entscheidung | kein Widerspruch | Plan §1 nennt Abschwächungen als widerrufbar, nicht vom Nutzer |
| M9 inaktive Benutzer | kein Widerspruch | [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a)/f), SPEC-507 Nr. 4 und 7 a), SF-E2E-015; Rest N4 |

Zu den benannten Punkten
- Leere Grundmenge als Fehler: stimmig in
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) d), SPEC-506 Nr. 3/8, SPEC-507
  Nr. 10 und SRC-CT-02.
  Folge, kein Finding: Anders als beim angehaltenen Lauf
  ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e)) wird nichts an den
  Security Officer
  eskaliert; der Lauf steht als FAILED im Bericht.
- hiringNotCompleted leer als Fehler: fällt geschlossen aus. Ein einziger leerer Altsatz legt die Quelle ohne
  Abweichung still; SPEC-505 Nr. 8 nennt die Annahme. Das Beispiel eines EmpEmployment-Satzes auf S. 498/499
  führt die Eigenschaft gar nicht. Ob echte Mandanten sie leer liefern, ist offen (Test-Mandant).
- targetType statt Flag: `changeOnly` kommt in spec/, docs/user/ und docs/plan/adr/ nicht mehr vor.
- OAuth-Bindung: keine neue Lücke außer der Reihenfolge der Buchstaben (N4).

Neue Findings

N1  HIGH  Austritt bleibt nach früherem Beschäftigungsverhältnis still aus
- quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) h); Korrektheitsfehler
  im Entzugspfad
- pfad: spec/specification.md · "ein Beschäftigungsverhältnis der Person aus der Grundmenge darin keinen Wert"
  (SPEC-506 Nr. 5); spec/lastenheft.md · "gleich welches"
- befund: Jedes Verhältnis der Grundmenge zählt, auch ein vor Jahren beendetes. Hat ein solches im gewählten
  Feld keinen Wert (lastDateWorked kann leer sein, S. 499/739; ein später eingeführtes eigenes Feld ist es
  regelmäßig), entsteht für die Person nie mehr ein Austrittsdatum. Vor der Korrektur hielt bei
  lastDateWorked allein ein Verhältnis ohne endDate den Austritt zurück.
- Szenario: Wiedereingestellte Person, altes Verhältnis ohne Wert, neues jetzt mit Austrittsdatum beendet.
  Die Spalte ist leer, die Identität bleibt aktiv und behält ihre Rechte. Die Person verschwindet nicht, und
  der Bericht meldet nichts.
- Prüfung: Weder Akzeptanzkriterium noch SF-E2E hat den Fall "altes beendetes ohne Wert, neues mit Wert".
- verifizierbar: nein · klasse: Regel über alle Verhältnisse unterscheidet beendet und laufend nicht

N2  MEDIUM  "kein eigener Connector kann sie beanspruchen" ist mehr zugesagt als gehalten
- quelle: [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a), SPEC-453 Nr. 2
- pfad: spec/lastenheft.md · "gelten allein für den ausgelieferten Connector; kein eigener Connector";
  spec/specification.md · "Wert erkennt das Framework nicht"
- befund: Der Wert `successfactors` ist nur reserviert und wird nicht abgewiesen. Eine eigene
  Implementierung darunter erhält alle Ausnahmen. SPEC und ADR benennen das, das Lastenheft sagt das
  Gegenteil.
- Szenario: Ein Anwender ersetzt oder umhüllt den Connector, behält den targetType und ergänzt Zuordnungen.
  Beim Austritt wird nichts entzogen.
- verifizierbar: nein · klasse: Zusage ohne die in der SPEC benannte Grenze

N3  MEDIUM  Mandant ohne Employee Central: "jeder Auftrag im Fehler" trägt nicht
- quelle: [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f), SPEC-507 Nr.
  4/5, SPEC-225 Nr. 8, belege/0066/README.md
- pfad: spec/lastenheft.md · "An einem Mandanten ohne Employee Central endet jeder Auftrag im Fehler"
- befund: Aufträge mit DISABLED oder DELETED enden nach SPEC ohne Lesen VERIFIED. Außerdem erkennt der Adapter
  den Fall allein an fehlendem oder leerem EmpEmployment; der Beleg sagt selbst, dass die gelesenen Stellen
  das nicht zeigen, und SPEC-505 Nr. 8 führt diese Annahme nicht.
- Szenario: An einem solchen Mandanten meldet ein Sperrauftrag Erfolg, oder gefüllte EmpEmployment-Sätze
  lassen Läufe und Aufträge normal arbeiten.
- verifizierbar: nein · klasse: Verhalten ohne Beleg unbedingt zugesagt

N4  LOW  Kleinigkeiten der Korrektur
- quelle: Maintainability
- spec/specification.md, SPEC-505 Nr. 2: Die Unterpunkte stehen in der Folge a), c), b).
- SPEC-507 Nr. 7 a) "Geschrieben wird allein ein Benutzer mit `status` `t`": Die Prüfung steht nicht bei den
  Prüfungen vor dem ersten Schreiben (Nr. 6). Bei E-Mail-Satz plus Benutzername ist offen, ob "ohne Schreiben"
  den ganzen Auftrag meint.
- docs/user/ziele-und-quellen.md, Zeile `SOURCE_UNAVAILABLE`: nennt "nicht lesbares `hiringNotCompleted`",
  nicht das leere.

Geprüft, ohne Befund
- docs/plan/adr/: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) weiter Proposed, deckt sich zu H1
  bis H4 mit der SPEC.
- docs/plan/adr/belege/0066/: auszug.py (python -I) ergibt auszug.out byte-gleich; S. 19/20, 505/506 passen.
- docs/user/: OAuth-Bindung und eigener Connector stimmen mit der SPEC überein (bis auf N4).
- Gates: make docs-check-host 0 Befunde; make doc-trace 110 Anforderungen, 0 Waisen. git status ist leer.

Ungeprüft
- make gates als Ganzes; die übrigen MEDIUM und LOW des ersten Laufs (M2 bis M7, L1 bis L6).
- Unveränderte Spec-Abschnitte und der Review-Bericht aus ff870f6.

Keine Datei geschrieben, kein Commit. Weitere Läufe sind laut Auftrag nicht vorgesehen; N1 braucht beim
Aufrufer einen Ausgang.
