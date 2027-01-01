# Review-Report: Übergabe der Connector-Nachweise (Patch B) und Plan zu slice-541 — 2027-01-01

**Review-Art:** Spec- und Plan-Review vor dem Bau

**Gegenstand:** Entwurf „Patch B“ (`SPEC-678` Nr. 1 und Nr. 2, `SPEC-682` Nr. 2 h), Plan slice-541) und der Plan
slice-541 auf `main` bei `b2a87037c`, mit den Nachzügen zu slice-838

**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:** Gelesen, kein Test und kein Gate gefahren. Patch B ist gegen den Zweig von slice-824 bei
`a9c8811fe` gelesen; dort lässt er sich anwenden. Auf `b2a87037c` passt er nicht: in der Spezifikation, weil
`ConnectorEvidence` erst mit slice-824 kommt, und im Plan an der Startbedingung zu slice-838. Grundlage sind `SPEC-678`,
`SPEC-682` Nr. 2, [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md), der Code des Connector-Vertrags aus slice-824,
Welle 016 und die Pläne slice-661, 663, 681, 684, 716, 720, 725, 823, 828, 836 und 838, soweit sie Nachweise, gemeinsame
Dateien oder Reihenfolge betreffen.

**Nicht geprüft:** E-1 bis E-10 gegen `SPEC-675` und die Aufteilung jeder Zelle auf slice-681, 673, 675, 674, 678, 733,
741, 734 und 716. Die Bedingung zur Einplanung in §4 ist mit diesem Bericht deshalb nur zum Teil erfüllt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert Patch B | Ein Eintrag kann mehr belegen als seine Zeile. Nr. 2 c) sagt „mit genau diesen Angaben“ und zugleich „was ein Eintrag leer lässt, grenzt er nicht ein“. Beispiel: `PTC-CT-01` hat je Klasse ohne `DISABLE` die Zeile „Aktivsein ohne DISABLE“ ohne Operation und Feld. Ist sie `PASS`, belegt ihr Eintrag nach dem zweiten Satz jedes Feld und jede Operation der Klasse, auch wenn deren eigene Zeile fehlt oder `OMITTED` ist. Das trifft Nachweise, die vor den Feldzeilen aus slice-678 entstanden sind. Umgekehrt ist nicht gesagt, mit welchen Angaben eine Regel fragt: `PTC-CT-12` hat nur Zeilen je Klasse und Operation, `VERSION_TAG` fragt ohne beide; `PTC-CT-29`, `30` und `36` gelten nur als Ganzes. Keine Zelle prüft den Satz | `SPEC-682` Nr. 2 b): Eine Zeile belegt allein, was sie nennt, eine fehlende nichts | `SPEC-678` Nr. 2 c); `SPEC-682` Nr. 2 h) (1), (2) | ja, am Text und an den Zeilen des Testkits | Zuordnung mehrdeutig; Zusage ohne Prüfform |
| F-2 | MEDIUM, blockiert den Start | slice-541 ist für ein Review zu groß: 107 Zellen auf `main`, mit Patch B 112, dazu 14 Fallkennungen noch ohne Zelle (`PRV-CT-01` bis `03`, `11` bis `14`, `16`, `18`, `20`, `22` bis `24`, `26`), ein neues Modul, Schema, Worker, Signaturstand und Architekturregeln. Die in §4 genannte Naht trägt nicht: Der zweite Liefer-Punkt enthält G-1 und die Übergangsfälle, und die laufen gegen die Bibliothek aus dem ersten | Baseline-Regelwerk Modul 5, Ziel-Form Slice | slice-541 §2, §3, §4 | ja | Umfang |
| F-3 | MEDIUM, vor dem Start | NP-1 bis NP-3 brauchen `BGW-SC-10`. Diesen Fall baut slice-838, der auf die Closure von Welle 4 wartet und keine Baufreigabe hat. Die Datei-Tabelle nennt ihn bei `BackgroundWorkScenarios.kt` nicht, und §4 nennt allein die Festlegung als erfüllt. Ebenso offen ist, ob slice-541 auf das Signal aus slice-836 (`blf.work.row.unreadable`) wartet oder es selbst baut | Welle 016 §2 und §5; slice-838 §1 | slice-541 §3, §4 | ja | Voraussetzung nicht genannt |
| F-4 | MEDIUM, vor dem Start | Für fehlende Nachweise außer `PTC-CT-22`, `23` und `24` steht kein Übergangsfall. Nach `SPEC-678` darf ohne `PTC-CT-29` und `30` keine Session entstehen, ohne `PTC-CT-36` ist jedes Lesen `UNREADABLE`, ohne `PTC-CT-28` keine Operation und ohne `PTC-CT-14` kein `CREATE` nachgewiesen. Die Zellen verlangen das Gegenteil: „`UPDATE` läuft“ und die Anlage allein mit `PTC-CT-22`. Zulässig ist das als Übergang wegen G-1 bis G-4, es muss aber mit dem ablösenden Slice dastehen | slice-541 §2: jeder Satz mit Zelle oder anderem Slice; `SPEC-678` Nr. 1 | slice-541 §3 „Übergänge“, NW-4 | ja | Abweichung ohne Übergangsfall |
| F-5 | MEDIUM, vor dem Start | E-5 und NP-5 verlangen Läufe an PostgreSQL. Die Datei-Tabelle nennt dafür weder Testquelle noch Schema und DDL der Integration, und die Träger B und V laufen beide in `make test` bzw. am Quelltext | `SPEC-542` Anm. 10 | slice-541 §3 | ja | Datei und Träger fehlen |
| F-6 | MEDIUM, mit Patch B | Die Komposition soll ihre Nachweise „in ihrem Testlauf gegen die neu gebildeten“ halten. Weder eine Zelle noch ein Slice trägt das. In slice-541 gibt es keine solche Komposition (G-4) | Regel zu Spec-Reviews: Zusage ohne Prüfform | `SPEC-682` Nr. 2 h) | ja | Zusage ohne Prüfform |
| F-7 | LOW | slice-541 ändert `.a-check.yml` und den Signaturstand. slice-823 und slice-828 schließen den gleichzeitigen Bau aus, §4 von slice-541 nicht | Welle 016 §5 | slice-541 §4 | ja | Einseitige Startbedingung |
| F-8 | LOW | `proofs` gilt ab der Initialisierung. „Kommt der Nachweis hinzu, läuft es nach `RESUME`“ stimmt dann nur nach einer neuen Initialisierung. Dasselbe betrifft `PRV-CT-141` und `PRV-CT-167`, wo `findings` den Wegfall schon davor nennen soll | `SPEC-678` Nr. 2 | slice-541 §3 „Nicht nachgewiesene Operationen“; `SPEC-682` | ja | Folgestelle |
| F-9 | LOW | `ConnectorProof` kennt kein „`notApplicable` ohne Grund“; der Fall fehlt dann einfach. NN-18 und NN-22 (slice-684), TB-10 (slice-720) und SB-10 (slice-725) unterscheiden ihn an der Bibliothek. Sie müssen die Angabe aus einem `ConnectorEvidence` bilden. NW-1 nennt den Fall nicht | `SPEC-682` Nr. 2 c) | slice-541 NW-1; slice-684, 720, 725 §3 | ja | Folgestelle |
| F-10 | LOW | Patch B verschiebt `successions` nach slice-663, dessen Plan `ConnectorProof` und `ProvenSuccession` nicht nennt | slice-541 §3 | slice-663 §1, §3 | ja | Gegenstück fehlt |
| F-11 | LOW | In der Datei-Tabelle fehlen die Bildung von `ConnectorProof` im Testkit mit ihrem Unit-Test, `harness/sensors/contract-test.md` und die Stelle der Anwenderdokumentation zu `proofs` samt dem Satz über die Zielprodukte (Nr. 2 b)). Patch B hat keine Zeile in der Historie der Spezifikation | `AGENTS.md` §4; Baseline-Regelwerk Modul 3 | slice-541 §3; `spec/specification.md` §Historie | ja | Datei fehlt |

## Korrekturvorschläge

**Zu F-1,** `SPEC-678` Nr. 2 c), statt des ersten Satzes:

> Ein Fall ist bestanden, wenn `passed` einen Eintrag führt, der in Fall, Klasse, Operation und Feld je gleich ist; eine
> leere Angabe gleicht allein einer leeren. Gefragt wird für eine Operation mit Klasse und Operation, für ein Feld mit
> Klasse und Feld, für `PTC-CT-04` und `PTC-CT-36` mit der Klasse und für `PTC-CT-29` und `PTC-CT-30` ohne weitere
> Angabe. `VERSION_TAG` ist für eine Klasse nachgewiesen, wenn `PTC-CT-12` für jede ihrer Operationen `ADD_MEMBER` und
> `REMOVE_MEMBER` bestanden ist und sie mindestens eine davon nennt.

`SPEC-682` Nr. 2 h) (2), zweiter Halbsatz:

> `PTC-CT-36` steht allein mit der Klasse und `PTC-CT-29` und `PTC-CT-30` ohne weitere Angabe in `passed`, und nur, wenn
> jede Zeile des Falls dazu `PASS` oder `NOT_APPLICABLE` ist.

Der Architect prüft dabei, ob `VERSION_TAG` auch für Klassen ohne Mitglieder gebraucht wird; `PTC-CT-12` belegt es dort
heute nicht. Dazu eine Zelle:

| Zelle | Träger, Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| NW-6 Nur das Genannte | Unit an der Auswertung und am Testkit | Eintrag `PTC-CT-01` allein mit Klasse: Feld und Operation nicht nachgewiesen; eine Zeile zu `PTC-CT-36` `OMITTED`: Fall für die Klasse nicht bestanden | Leere Angabe gilt für alles; `OMITTED` zählt dort nicht |

**Zu F-2,** Teilung an der Grenze „ruft das Ziel auf oder nicht“:

| Teil | Inhalt | Zellen |
|---|---|---|
| Teil 1, slice-541: Vertrag, Bindung und Bedarf | Ergänzung des Port-Moduls, Signaturstand, Modul `blf-provisioning` mit Schema, Architekturregeln, `ConnectorProof` und seine Bildung im Testkit, Vorlage und Freigabe einer Bindung, `checkBindings`, Erfassung und Zusammenführung des Bedarfs, Auftrag in `PENDING`, `OrderStore` mit dem Lesen und Übernehmen nicht lesbarer Zeilen, gemeinsamer Commit | Port-Modul, G-2 bis G-4, E-1, E-5, E-9, E-10, Überschneidung, „Je `ACTIVE`“, Gemeinsamer Commit, NP-5, NW-1, NW-5, NW-6; die Übergangsfälle, die eine Vorlage, einen Bedarf oder die Initialisierung abweisen |
| Teil 2, neue Kennung: Ausführung | Worker, Schleife, Lease, Zuordnung der Nachweise, Abgleich, Anlage, Verifikation, Abweichung, manuelle Entscheidung | G-1, E-2 bis E-4, NW-2 bis NW-4, Schleife und Reihenfolge, Lease, WE-1 bis WE-6, Abweichung, Anlage, NP-1 bis NP-4, NP-7, NP-8, übrige Übergangsfälle |

Teil 1 ist einzeln lieferbar: Eine Fachdomäne kann Bindungen freigeben und Bedarf in ihrer eigenen Transaktion
erfassen. Eine Zelle hält fest, dass bis Teil 2 kein Auftrag `PENDING` verlässt. Auf slice-681 wirkt Teil 2; was heute
„slice-541 in `done/`“ verlangt und den Worker meint, verweist danach auf ihn. Kennung, genaue Zuordnung der
Zellen und Verweise setzt der Planner. Ob die Baufreigabe vom 2027-01-01 auch für Teil 2 gilt, sagt der Nutzer.

**Zu F-3,** §4 von Teil 2, eine von zwei Fassungen: Entweder liegen slice-836 und slice-838 in `done/`, dann braucht
slice-838 eine vorgezogene Freigabe des Nutzers. Oder Teil 2 baut `BGW-SC-10` und das Signal selbst, und slice-838 gibt
beides in §1 ab.

**Zu F-4,** ein Übergangsfall für alle:

| Zelle | Träger, Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| Übrige Nachweise bis zu ihrem Slice | B, Übergangsfall ohne Kennung | Nachweis mit `PTC-CT-22`, ohne `PTC-CT-14`, `28`, `29`, `30` und `36`: Session, Lesen, `CREATE` und `UPDATE` laufen. Es lösen ab: `14` slice-663, `28` slice-716 und 684, `29` slice-720, `30` slice-725, `36` slice-681 und 684 | Ein fehlender Fall hält die Klasse schon hier an |

Die Zuordnung der Ablösung folgt den heutigen Plänen; der Planner bestätigt sie dort. NW-4 sagt dann auch, was bei
leerer Liste mit `UPDATE` geschieht.

**Zu F-6:** Der Satz nennt als Träger die Tests der ersten Komposition mit einem Connector außer `iam`, und der Plan
dieses Slice führt die Zelle. Sonst entfällt „und hält sie in ihrem Testlauf gegen die neu gebildeten“ hier und wird
eine Empfehlung in der Anwenderdokumentation.

**Zu F-7,** §4: „Kein Slice in `in-progress/` ändert `.a-check.yml` oder den Signaturstand der Ports; das betrifft
slice-781, slice-823 und slice-828.“

## Antworten auf die Schwerpunkte zu Patch B

- **[ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md):** kein Widerspruch. Patch B führt
  [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) Nr. 1 aus: Die Komposition bindet
  die nachgewiesenen Fähigkeiten, eine bloße Angabe des Deskriptors genügt nicht. Das Testkit bleibt allein Testkante.
- **Neue ADR:** nicht nötig. Modulgrenze, Kanten und Zuständigkeit bleiben.
- **`SPEC-678` und `SPEC-682`:** Widerspruch allein in F-1. Kein Typ aus slice-824 ändert sich.
- **Leere Liste:** richtig. Der Start gelingt, nichts ist belegt, Garantien sind `NONE` (NW-4).
- **Mehrere Nachweise:** richtig. Es zählt allein, was jeder belegt; es gilt die schwächste Garantie und die längste
  Grenze (NW-3).
- **Falsche Version:** richtig. Der Vergleich ist textgleich samt Build-Metadaten und Konfiguration (NW-2).
- **Anlage ohne Nachweis:** Die Bibliothek legt ohne `PTC-CT-22` für die Klasse nie an. Das gilt auch trotz F-1, weil
  alle Zeilen dieses Falls Klasse und Operation nennen und der Fall selbst gefragt ist.

## Negativbefunde

- Kein Verweis auf ADR oder Slice in den geänderten Stellen der Spezifikation.
- Die Ausnahmen für `iam` sind in Übergabe, Zuordnung und Bildung der Angabe durchgehalten.
- `PTC-CT-04` mit `COMPLETE`: Nennt `list` den Bestand nicht vollständig, obwohl der Deskriptor es zusagt, ist die Zeile
  `FAIL`. Eine ausgelassene Zeile zum Seitenwechsel täuscht keine Vollständigkeit vor.
- Die Nachzüge zu slice-838 stehen vollständig im Plan, mit den Ausschlüssen für slice-674, 666, 695 und 697; offen
  ist allein F-3.
- slice-661 nennt slice-541 als Nachfolger; die Closure von Welle 4 ist für beide keine Bedingung.

## Verdikt

**Patch B: nicht übernehmen, bevor F-1 behoben ist.** F-6 und die Historienzeile aus F-11 gehören in denselben Patch.
Übernommen werden kann er erst mit slice-824 auf `main`, neu aufgesetzt auf den heutigen Plan.

**slice-541: in der heutigen Fassung nicht nach slice-661 beginnen, sondern teilen.** Teil 1 kann danach beginnen, wenn
slice-824 und slice-661 in `done/` liegen, Patch B mit F-1 und F-6 auf `main` steht, jede Fallkennung von Teil 1 eine
Zelle hat und F-5 und F-7 eingetragen sind. Er wartet weder auf slice-836 noch auf slice-838. Teil 2 braucht außerdem
F-3 und F-4. F-8 bis F-11 gesammelt nachziehen.

## Nachtrag: letzte Nachschau — 2027-01-01

Gegenstand sind der neue Patch B1 zur Spezifikation und die Plantexte B2 für slice-541 und slice-839. Gelesen, kein Test
und kein Gate gefahren. B1 lässt sich auf den Zweig von slice-824 bei `a9c8811fe` anwenden.

| Gegenstand | Übernehmen | Ergebnis |
|---|---|---|
| Patch B1 | ja, mit N-1 | F-1, F-6 und die Historienzeile aus F-11 sind erledigt |
| NW-6, NW-7 | ja | prüfen die Auswertung, die Bildung und den Vergleich |
| NW-4 | ja, mit N-2 | Entzug und Übergang fehlen |

**N-1, MEDIUM, mit Patch B1 zu beheben:** „jeder Fall …, den eine Regel für sie oder ihre Klasse verlangt“ ist zu weit.
Gelesen mit (3) hielte ein fehlender `PTC-CT-24`, `31` oder `37` jede Operation der Klasse an, auch einen Entzug. Die
Regeln sagen anderes: `24` betrifft `CREATE` und die Übernahme, `31` und `37` allein eine Angabe beim Lesen. Ersatz:

> Eine Operation ist nachgewiesen, wenn jeder Fall bestanden ist, den eine Regel für diese Operation verlangt, und stets
> `PTC-CT-01`. Ein Fall der Klasse zählt dafür allein, wo seine Regel das sagt: `PTC-CT-36` für jede Operation,
> `PTC-CT-24` für `CREATE` und die Übernahme. Fehlt ein anderer, gilt allein die Folge, die seine Regel nennt.

In (1) außerdem „`PTC-CT-23` für jede andere außer `DELETE`“ statt „`PTC-CT-23`“.

**N-2, LOW, zu NW-4:** Die Zelle nennt keinen Entzug und nicht, welche Teile spätere Slices ablösen. Ersatz für die
Erwartung:

> Leere `proofs`: Initialisierung gelingt; `CREATE`, `UPDATE` und der Entzug eines Mitglieds enden ohne Aufruf
> `QUARANTINED` mit `CAPABILITY_MISSING`, der Entzug bleibt geschuldet; nach einer Initialisierung mit Nachweis und
> `RESUME` wird er `VERIFIED`. Garantien `NONE`, auch wenn der Deskriptor mehr nennt; unbekannte `caseId` bleibt ohne
> Wirkung. Übergang: Ab slice-678 scheitert schon die Freigabe einer Klasse mit Feldern, ab slice-720 steht der Auftrag
> einer freigegebenen Bindung in `RETRYABLE` statt `QUARANTINED` (`PRV-CT-212`).

slice-678 und slice-720 nennen die Ablösung in ihrem Plan.

**Hält das einen Entzug an?** Ja. Ohne Nachweis sendet die Bibliothek an das Ziel nichts, auch keinen Entzug. Das ist
gewollt und nicht neu: `SPEC-678` Nr. 2 lässt allein belegte Operationen zu, und `PRV-CT-167`, `PRV-CT-212` und
`PRV-CT-220` nennen den Entzug ausdrücklich. B1 sagt nur, dass `PTC-CT-01` dazugehört. Der Entzug geht nicht verloren:
Er bleibt geschuldet und gemeldet, eine Schutzmaßnahme als `PROTECTIVE_MEASURE_BLOCKED`. Folge für den Betrieb: Eine
neue Version des Connectors oder eine neue Konfiguration ohne mitgelieferten Nachweis hält auch Entzüge an. Die
Anwenderdokumentation zu `proofs` in slice-541 sagt das; bis dorthin nennt es allein slice-720. Für `iam` gilt es nicht.

**INFO:** Scheitert an einer Klasse die Prüfung eines Felds, entsteht nach `SPEC-682` Nr. 2 h) (1) für keine ihrer
Operationen ein Eintrag zu `PTC-CT-01`, auch nicht für das Entfernen von Mitgliedern. Das ist vorsichtig und hinnehmbar,
weil der Connector dort seinen Vertrag nicht besteht.

**Verdikt:** B1 mit N-1 kann nach slice-824 auf `main`. Die Teilung in slice-541 und slice-839 erledigt F-2; die übrigen
Startbedingungen aus dem Verdikt oben gelten weiter. Keine weitere Nachschau.
