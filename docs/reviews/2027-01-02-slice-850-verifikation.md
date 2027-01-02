# Verifikation: slice-850 — 2027-01-02

**Review-Art:** Verifikation — Umsetzung gegen DoD, Plan und Spezifikation.

**Gegenstand:** slice-850, `971c27a15..395201f30`, einschließlich des übernommenen Stands von slice-842 (`fb54a60e9`).

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — die Slice-Kennung statt des
> Lifecycle-Pfads, der Name eines Targets statt eines Links auf die
> Sensor-Datei, eine Baseline-Stelle als Tag und Pfad in Inline-Code statt als
> Link.

**Eingangs-Kontext:** Plan und Code-Review zu slice-850, Verifikation zu slice-848,
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), `SPEC-542` Anm. 10,
Protokolle des Implementers.

**Selbst gefahren** in einem eigenen Klon von `395201f30` mit JDK 21: 109 Fälle aus neun Kompositionsklassen, ohne
Änderung grün, danach sieben Läufe mit Mutationen; der Prozessnachweis; die Prüfung der Stempel; die Auszählung der
vorhandenen Klassenladeprotokolle. **Nicht gefahren:** E2E und `make gates`. Deren Ergebnisse sind aus Protokollen und
JUnit-Berichten gelesen.

## Verdikt

**Am Code bestanden; die Closure ist noch nicht frei.** Die Liefer-Punkte A und B sind bestätigt. Bei C fehlt allein
die Messung M1 für sieben Klassen. Kein Befund verlangt eine Änderung am Code oder einen neuen vollen E2E-Lauf.
Zu erledigen sind V-1 bis V-5.

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| A. Baustein Objekte | bestätigt | Argumente je Teil mit dem alten Konstruktor verglichen, gleich; U1, U2, O2 rot |
| B. Ausschnitt | bestätigt | `KatalogAusschnitt` entfallen; Fixtures nehmen den Aufbau und bauen ohne Angabe die volle Anwendung; U3, O1, O3, O4, O7 |
| C. Umstellung | teilweise | zwölf Klassen ohne `Basiskomposition`, kein Fall und keine Prüfung weniger, je Klasse ein roter Fall; M1 unvollständig, V-1 |
| `make gates`, Mutationen mit Meldung | teilweise | Exit 0 auf dem Inhalt von `395201f30`, Hash des Arbeitsbaums nachgerechnet; §7 ohne E2E-Mutationen, V-2 |
| Zusatzläufe vor dem Review | nicht erfüllt | V-3 |
| Kein Eingang der Freigabe für zwei Gruppen | bestätigt | keine Datei aus `BOUND` und keine mit einem Merkmal aus `MARKS` geändert |
| `make stempel-check` | bestätigt | selbst gerechnet: grün, nennt keine Einheit ohne passenden Stempel |
| E2E an der Closure | bestätigt | beide Targets Exit 0 auf `395201f30`; Angaben fehlen noch in §7, V-2 |
| Eingang der drei Klassen aus slice-848 | offen | Weitergabe zulässig, im Plan von slice-851 noch nicht eingetragen, V-4 |
| Matrix | bestätigt | Änderungen passen zu den neuen Tags; nicht selbst neu erzeugt |
| Review und Verifikation | erfüllt, sobald dieser Bericht im Repo liegt | Code-Review ohne blockierenden Befund |
| §7, Register, Risiken | offen | V-2 |

Keine DoD-Zeile sagt zu, was unter „Ausdrücklich NICHT“ steht. Der Diff baut nichts davon: `BlfModelComposition` ändert
allein den Aufruf der Bindung, kein Konstruktorparameter der Basiskomposition ist anders.

## Befunde

| ID | Schwere | Befund | Auflage |
|---|---|---|---|
| V-1 | vor `done/` | M1 liegt vorher für zwölf, nachher für fünf Klassen vor. Der Einzellauf von `ObjectDeletionCleanupDurchstichTest` auf dem **alten** Stand endete rot, siehe unten. | Messung abschließen; den roten Lauf in §7 nennen, mit Träger für die Ursache |
| V-2 | vor `done/` | §7 nennt weder die E2E-Mutationen noch Fallzahlen, Läufe, Lerneintrag und Register; die drei Risiken in §6 haben keinen Ausgang. | nachtragen |
| V-3 | vor `done/` | Der zusätzliche Lauf je Target vor dem Review fand nicht statt. Das ist nach slice-829 und slice-848 der dritte Slice. | Zeile offen lassen mit „Nicht erfüllt“ und Grund; Register, siehe unten |
| V-4 | vor `done/` | Die Aufzeichnung aus slice-845 liegt nicht auf `main`. Die Weitergabe gilt erst, wenn der Plan des nächsten Slice sie aufnimmt. | Eintrag in §2 von slice-851 im selben Zug |
| V-5 | vor dem Push | Der Gate-Nachweis gilt für `395201f30`. Ein Lerneintrag in `.claude/commands/` gehört nicht zur Menge des Doku-Wegs nach `SPEC-054`. | dann `make gates` erneut; kein neuer E2E-Lauf |

`main` ist seit `395201f30` allein um Dateien unter `docs/` weiter. Ihr Merge in den Zweig verlangt nach `SPEC-542`
Anm. 10 Nr. 6 keinen neuen E2E-Lauf. Eine Datei außerhalb der Ausnahme dort oder unter `referenzanwendung/` verlangt
ihn.

## Fallzahlen des vollen Laufs

| | slice-848 | slice-850 | Erklärung |
|---|---|---|---|
| Embedded, Klassen | 99 | 100 | `HintergrundarbeitDurchstichTest` kommt hinzu |
| Embedded, Methoden | 509 | 509 | ein Fall wechselt die Klasse |
| Embedded, Fälle | 518 | 518 | ebenso |
| Keycloak, Fälle | 16 | 16 | 14 und 2, unverändert |

Kein Fall ist rot oder übersprungen. Der übernommene Stand von slice-842 ändert keine E2E-Klasse. Der Bericht je Klasse
aus dem Lauf von slice-848 ist nicht mehr vorhanden. Der Vergleich je Klasse stützt sich deshalb auf den Quelltext
beider Stände: Außer `NeuberechnungTest` behält jede geänderte Datei ihre Zahl der Fälle, und keine hat weniger
Prüfungen.

Die Betriebsart ist eine Gruppe im Modus `auto --closure`. Der Runner nennt als Grund „keine Freigabe: kein
Freigabelauf“. Wartezeit 0,001 s, Laufzeit 2754 s. Zeitgleich liefen `make gates` zu slice-843 und slice-845.

**Verschobener Fall.** `NeuberechnungTest` geht von 14 auf 13 Fälle und von 91 auf 84 Prüfungen;
`HintergrundarbeitDurchstichTest` hat einen Fall mit 7 Prüfungen. Name, Ablauf und Prüfungen sind gleich; zwei Hilfen
der alten Klasse stehen ausgeschrieben im Fall. Das Code-Review nennt 15 auf 14 Fälle und 86 auf 80 Prüfungen;
maßgeblich sind die JUnit-Berichte mit 14 und 13. Am Ergebnis ändert das nichts.

## Roter Fall je umgestellter Klasse

Aus den Protokollen des Implementers gelesen; Mutation und Meldung am Code abgeglichen.

| Testklasse | Lauf | Meldung | trifft die Prüfung |
|---|---|---|---|
| `NeuberechnungTest` | p1 | leere Liste der Aufträge, `1` gegen `0` | ja, 10 von 13 |
| `EngineLimitsDurchstichTest` | p4 | `COMPLETED` statt `RETRY` | ja |
| `RecalculationPriorityPostgresTest` | p5 | `{}` statt `{preferred=2}` | ja; unter p1 grün |
| `RecalculationStandUpgradePostgresTest` | p5 | `{}` statt `{preferred=1}` | ja; unter p1 grün |
| `ObjectDeletionCauseLockDurchstichTest` | p2 | `Die Löschung hält den früheren Urheber` | ja |
| `ObjectMutationLockDurchstichTest` | p5 | `update nicht wartend auf delete`; `1` gegen `2` | ja; unter p2 grün |
| `ObjectDeletionCleanupDurchstichTest` (U4) | p6 | `PSEUDONYMIZATION_UNAVAILABLE` an `release_ref` | ja; unter p3 nur der Aufbau |
| `ObjectVersionProvenancePostgresTest` | p7 | falsche Ereigniskennung | ja, 2 von 4 |
| `RegistryObjectPortDurchstichTest` | p8 | `UNIQUENESS_VIOLATED` statt `properties.code` | ja; unter p6 und p7 grün |
| `RuleActivationPostgresTest` | p5 | `SCHEMA_VALIDATION_FAILED` statt `NOT_INITIALIZED` | ja; unter p4 grün |
| `RuleActivationProcessTest` | p4 | dritte statt zweite Gruppe | ja |
| `RuntimeContractPostgresTest` | p4 | `TENANT_CONTEXT_MISSING` statt `NOT_INITIALIZED` | ja |
| `ReadStandPostgresTest` (O6) | p6 | `[direkt]` statt `ACCESS_DENIED` | ja |

**Zu `RegistryObjectPortDurchstichTest`:** p5 bis p7 reichten nicht; erst p8 trifft sie. p6 und p7 blieben grün, weil
der Objektport die Eindeutigkeit vor dem Schreiben selbst prüft (`requireUnique`) und mit derselben Meldung abweist. Die
geänderten Zweige des Speichers für `23505` und `23P01` erreicht der Fall nicht. §7 und der Registereintrag müssen
diesen Grund nennen, nicht die Ausschlussbedingung mit `23P01`.

## Eigene Mutationen

Im Klon, je Lauf mehrere Änderungen an verschiedenen Stellen. Jede Zeile hat ihren eigenen roten Fall.

| Zelle | Mutation | Ergebnis |
|---|---|---|
| U1 | Grenzen; Aufbewahrung der Befehle; Lease; Aufbewahrung der Ereignisse; Schlüsselport | je rot, `COMPLETED` statt `RETRY`; Kennung noch gebunden; 12:07 statt 12:05; `PT24H` statt `PT720H`; `PSEUDONYMIZATION_UNAVAILABLE` |
| U2 | Aktivierungsport nicht an den Worker gebunden | rot, `Nicht neu berechnet` |
| U3 | Beitrag erhält eine zweite Instanz | rot, andere Instanz in `ProcessStepEvaluation` |
| O2 | Ruhenssicht; Auslöser der Prozesse; Modulanlagen; Wächter; Planung durch den Broker | je rot |
| eigene | Rechtevergleich allein an der Objektkomponente weggelassen | rot, `GeschuetzteBerechnungTest` |
| eigene | Ruhenssicht allein an der Laufzeit weggelassen | rot |
| O6 | Laufzeit liest mit der Arbeitstransaktion | rot, ein Befund im Prozessnachweis am Konstruktor von `Objekte` |
| eigene | Abfrageformen an der Auswahl weggelassen | in den neun Klassen grün; rot im Prozessnachweis an derselben Stelle |

Ohne eigenen Unit-Fall bleiben damit Auftragsspeicher, Zielrechte und die Abfrageformen der Auswahl. Der Prozessnachweis
hält alle drei über den Prüfwert der Konstruktoren. Das genügt; §7 sollte die Abfrageformen mitnennen.

## Vorablauf und Abschlusslauf

**Der eine Lauf zählt allein als Abschlusslauf, nicht zugleich als Vorablauf.** `SPEC-542` Anm. 10 Nr. 6 b) kennt nur
die andere Richtung: Ein Lauf vor dem Review kann den ersten Abschlusslauf ersetzen. Das verlangt einen Stempel, den
allein der Runner ausstellt, und der Runner hat diese Anrechnung nicht. Der Lauf hier begann nach dem Review.

Der Zweck ist erreicht: Hauptquellen, Fixtures und E2E-Klassen sind seit dem reviewten Stand `994fd5be0` unverändert,
geändert sind dort allein Beschreibungen und ein Fallname in `ObjektbeitraegeTest`. Damit ist auch der Vorbehalt des
Code-Reviews zu den ausstehenden E2E-Belegen erledigt. Ein Nachholen brächte keinen weiteren Beleg.

Die Klasse ist im Register als `zusaetzlicher-e2e-lauf-nach-dem-review` geführt, dort steht erst slice-829. Die Belege
zu slice-848 und slice-850 fehlen. Mit dreien gehört eine Regel dazu. slice-851 bis slice-856 tragen dieselbe DoD-Zeile.
Zwei Wege sind möglich: den Lauf fest vor den Auftrag zum Review setzen oder die Anforderung in der Spezifikation
ändern.

## Findings des Code-Reviews

| Finding | Stand |
|---|---|
| F-1 a) bis d) | eingearbeitet; drei Beschreibungen in `ObjektbeitraegeTest`, ein Satz in der Sensor-Beschreibung zu `make test` |
| F-2 | eingearbeitet |
| F-3 | eingearbeitet, Satz in §3 |
| F-4 | genannt in §3 und im Plan von slice-857 |

## Messung M1, Stand bei Abgabe

Aus den Klassenladeprotokollen selbst gezählt: Hauptklassen gesamt, in Klammern die fremder Teile bei der Ausführung.

| Testklasse | vorher | nachher |
|---|---|---|
| `EngineLimitsDurchstichTest` | 1308 (189) | 989 (3) |
| `NeuberechnungTest` | 1414 (228) | 1024 (3) |
| `RecalculationPriorityPostgresTest` | 1243 (189) | 921 (3) |
| `RecalculationStandUpgradePostgresTest` | 1223 (181) | 917 (3) |
| `ObjectDeletionCauseLockDurchstichTest` | 1317 (191) | 977 (3) |
| übrige sieben | vorhanden | fehlt |

Die drei verbliebenen Klassen sind `Identity`, `OrgUnit` und `IdentityTypeModule` aus dem Artefakt der Typen. Das ist
kein Teil der Anwendung und steht so in der Beschreibung von `Ausschnitt`; §7 sollte sie nennen.

**Roter Einzellauf auf dem alten Stand.** `ObjectDeletionCleanupDurchstichTest` scheiterte auf `971c27a15` im
Vergleich der Tabellen nach der Arbeit des Workers. Auf dem Stand des Slice war derselbe Fall im vollen Lauf und in der
Auswahl von 17 Klassen davor grün; sein Ablauf ist gleich. Der Slice hat
den Fehler also nicht verursacht. Der Implementer wiederholt den Fall auf beiden Ständen; bei Abgabe waren viermal der
alte und dreimal der neue grün. Der Fall scheitert demnach unregelmäßig. Die Ursache ist offen, und der Unterschied aus
dem roten Lauf ist nicht erhalten. Die Beobachtung braucht einen Träger: einen eigenen Slice oder einen Eintrag im
Register.

## Einstufung

| Punkt | Stufe | Geschützte Eigenschaft und Folge einer Verletzung |
|---|---|---|
| A | sicherheitskritisch | Ein vergessener Beitrag ließe Wächter, Rechtevergleich oder Ruhenssicht still wegfallen |
| A, Neuberechnung | korrektheitskritisch | Eine falsche Bindung ließe berechnete Werte veralten |
| B, C, Matrix, Sensortexte | unkritisch | Umfang der Tests und Darstellung, ohne Wirkung auf eine Entscheidung |

## Nachtrag vom 2027-01-02: Stand `aaf919485`

**Verdikt: bestanden. Die Closure ist frei, sobald N-1 berichtigt ist.** N-1 ist eine Textkorrektur im Register. Sie
verlangt weder `make gates` noch einen E2E-Lauf. V-1 und V-3 bis V-5 sind erledigt, V-2 bis auf N-1.

**Code unverändert.** Zwischen `395201f30` und `aaf919485` ändern sich allein Dateien unter `docs/`, `spec/` und
`.claude/`. Keine davon löst nach `SPEC-542` Anm. 10 Nr. 6 und Nr. 7 einen neuen E2E-Lauf aus. `main` ist bis
`d541f5c47` enthalten.

| Befund | Stand | Beleg |
|---|---|---|
| V-1 | erledigt | M1 liegt für alle zwölf Klassen vor und nach der Umstellung vor; roter Einzellauf in §7 mit Ursache, Regel und Registereintrag |
| V-2 | bis auf N-1 erledigt | §7 nennt Mutationen, Fallzahlen, Läufe, Lerneintrag, die Abfrageformen und `requireUnique`; jedes Risiko in §6 hat einen Ausgang |
| V-3 | erledigt | Zeile offen mit „Nicht erfüllt“; Register um slice-848 und slice-850 ergänzt; Regel in Schritt 18: Das Review beginnt erst nach dem grünen Lauf |
| V-4 | erledigt | §2 von slice-851 führt die Aufgabe |
| V-5 | erledigt | `make gates` Exit 0 auf `b8424af25`, Tree des Nachweises gleich dem des Commits; danach allein der Slice-Plan geändert |

**Stichprobe M1.** Aus den Klassenladeprotokollen neu gezählt, nachher, gesamt und beim Ausführen:
`RegistryObjectPortDurchstichTest` 842 und 537, `RuleActivationProcessTest` 850 und 545, `RuntimeContractPostgresTest`
1018 und 713. Fremd sind je drei Klassen: `Identity`, `OrgUnit` und `IdentityTypeModule`. Alle Werte stimmen mit §7
überein. Die JUnit-Berichte der sechs nachgeholten Läufe nennen keinen Fehler. Exit 1 der Einzelläufe ist in §7
zutreffend erklärt.

**Roter Lauf auf dem alten Stand.** Von den sieben Protokollen des alten Stands lädt allein das rote
`ArchiveDeletionWrite`. Das stützt die Erklärung über den Faden `archive-delivery`. Bewiesen ist sie nicht, weil die
abweichende Zeile fehlt; §7 und das Register sagen das. Fünf Wiederholungen je Stand sind grün.

**Offene Kästchen.** Alle drei sind ehrlich beschrieben und halten die Closure nicht auf.

| Kästchen | Bewertung |
|---|---|
| Zusatzlauf vor dem Review | zutreffend als nicht erfüllt geführt; die Läufe danach sind nicht als Ersatz ausgegeben |
| Eingang der drei Klassen | zulässige Weitergabe nach dem Wortlaut der Zeile; slice-851 hat sie aufgenommen |
| Drei Paarungen | Aufgabe der Welle-Closure, vorher nicht erfüllbar |

**slice-859.** Der Plan nimmt den Fall aus `HintergrundarbeitDurchstichTest` mit Ziel, Zelle X13 und Mutationen auf.
Die Zahl von 102 E2E-Testklassen in der Welle 020 stimmt mit dem Bestand überein.

| ID | Schwere | Befund | Auflage |
|---|---|---|---|
| N-1 | vor `done/` | `evidence/slice-850.md` zu `mutationslauf-ohne-treffer-zaehlt-nicht-als-beleg` nennt als Grund weiter die Ausschlussbedingung mit `23P01`. §7 nennt richtig `requireUnique`; auch der geänderte Zweig für `23P01` blieb ohne Wirkung. | Fund an §7 angleichen |
| N-2 | Hinweis | §7 sagt zu E2E, danach habe der Zweig allein Markdown-Dateien geändert. Mit dem Merge kam auch `mutationen.tsv` unter `docs/plan/adr/belege/0070/`. Am Ergebnis ändert das nichts. | im selben Zug „allein Dateien unter `docs/`, `spec/` und `.claude/`“ schreiben |

**Nicht gefahren:** `make gates` und E2E; gelesen aus Protokollen und Gate-Nachweis.
