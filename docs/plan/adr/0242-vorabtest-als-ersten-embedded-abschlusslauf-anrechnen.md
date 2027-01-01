# ADR-0242: Vorabtest als ersten Embedded-Abschlusslauf anrechnen

**Status:** Accepted

**Datum:** 2026-12-31

**Autor:** OpenAI Codex (Architect)

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-22](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
[ADR-0240](0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
[ADR-0241](0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md)

**Supersedes:** Bei Annahme allein für die Anrechnung nach Nr. 1 bis 5 das Stempelverbot in
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3,
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1,
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 4 und
[ADR-0102](0102-teststufen-unit-integration-e2e.md) Entscheidung und Nr. 4 b) sowie die erneute Ausführung
durch die Closure in [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 und 3.
Die Closure verantwortet weiterhin Prüfung, Reihenfolge und Beleg.

**Schärft:** [SPEC-513](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 1 und 7,
[SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 6 b)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ändert ein Slice Start oder Verdrahtung der Komposition, fährt der Implementer vor dem Review
`make e2e-embedded`. Liegt auch ein Auslöser nach SPEC-542 Anm. 10 Nr. 7 vor, fährt die Closure das Target
erneut. Bei gleichem Eingang lässt sich der erste Lauf für beide Pflichten belegen. Die Auslöser allein
belegen die Gleichheit nicht. Auch eine Änderung außerhalb dieser Pfade kann die Komposition ändern.

Der Bericht prüft den Commit jedes Laufs gegen `HEAD`. Der Gesamt-Digest umfasst auch Dokumente und
eingecheckte Stempel. Ein neuer Commit nur mit Review-Dokumenten kann daher den Bericht unbrauchbar machen.
Die Ausnahme für Dateien an der Slice-Closure eignet sich nicht als Filter für den Stempel.

## Entscheidung

Wir wählen **einen lokalen, einmal verwendbaren Stempel des vollständigen Embedded-Vorabtests**.

1. **Zweck.** Allein der reguläre Pflichtlauf vor dem Review darf einen Stempel liefern. Nur die erste
   Closure desselben Slice mit Auslöser nach Nr. 7 darf ihn für ihr erstes Target `make e2e-embedded`
   einlösen. Der Planner prüft ihn nach Review und Verifikation über den Runner. Der Lauf liegt nach dem
   letzten Einbeziehen von `main` und vor der Übernahme in `main`. Die aktuelle Spitze von `main` muss
   bereits im geprüften Commit enthalten sein. Ohne Auslöser entsteht keine E2E-Abschlusspflicht.
   Die übrigen Targets folgen wie bisher nacheinander, darunter `make keycloak-e2e-embedded` mit beiden
   Tasks. Die Verifikation übernimmt keine E2E-Prüfung.
2. **Identität.** Der Runner prüft vor und nach dem Vorabtest und beim Einlösen denselben sauberen
   Arbeitsbaum desselben Zweigs, Slice und Rechners, denselben Commit und den gesamten `artifactDigest`
   aus `tools/harness/working-tree-hash.sh`. Das schließt Änderungen unter `stempel/` ein. Er sichert den
   Prüfstand während der Ausführung und der Prüfung gegen Änderungen. Andere Arbeitsbäume und `main`
   bleiben frei. Zwischen Vorabtest und Closure braucht es keine durchgehende Sperre.
   Zusätzlich bindet der Stempel Format, Target, Komposition,
   Task, Dateitypen, Modi und Linkziele, tatsächliche Build- und Testeingänge einschließlich generierter
   und ignorierter Eingaben, Werkzeugversionen, aufgelöste Abhängigkeiten und Image-Digests, Konfiguration,
   wirksame Umgebungsoptionen, Filter, Klassenauswahl und Methodensoll sowie Rechnerprofil, Limits,
   Betriebsart und deren gültige Freigabe. Der Runner ermittelt diese Eingänge erneut. Ein unbekannter oder
   unbelegter Eingang schließt die Anrechnung aus. Zur Konfiguration gehören die Regeln für die Isolation.
   Erst im Lauf zugewiesene Werte wie zufällige Ports, Container-Kennungen und temporäre Pfade prüft er
   am ursprünglichen Isolations- und Abbaunachweis. Geheimnisse stehen in keinem Beleg.
3. **Aussteller.** Nur der überwachende Runner veröffentlicht den Stempel atomar außerhalb von Git und
   `stempel/`, gebunden an den aktuellen Vorabtest des Slice. Voraussetzung sind Exit 0, frische
   Laufnachweise und JUnit-Berichte mit vollständigem Abgleich nach ADR-0241, bestandenem Abbau und
   abgeschlossener Restprüfung. Das gilt seriell und für beide Gruppen zusammen. Die Prüfsummen binden
   die vollständige Menge der Originalbelege einschließlich Auswahl, registrierter Instanzen, Häufigkeiten,
   Ergebnisse und Ressourcenbeleg. Der Runner gleicht diese beim Einlösen erneut mit dem Soll ab.
   Ein Vermerk im Plan, eine Kopie des Stempels oder allein die Zahl bestandener Fälle genügt nicht.
4. **Verbrauch.** Ausgabe, Entwertung und Einlösung sind gegen konkurrierende Zugriffe gesperrt. Jeder
   neue reguläre Embedded-Versuch im Arbeitsbaum entwertet den Vorgänger vor dem Start. Der erste
   Abschlussversuch verbraucht die Berechtigung vor der Anrechnung dauerhaft, auch bei Abbruch. Eine
   ältere oder wieder eingespielte Datei kann sie nicht erneuern. Fehlt vor der Wahl der Stempel oder
   passt der Eingang nicht, dokumentiert der Runner den Grund und die Closure fährt den echten Lauf.
   Ein widersprüchlicher, beschädigter oder unvollständiger angebotener Beleg oder ein Prüffehler
   blockiert die Anrechnung und den Abschlussversuch. Ein Fehler oder Abbruch wird nie durch einen
   früheren Erfolg oder einen stillen Neustart verdeckt. Für den nächsten Versuch ist ein echter Lauf
   nötig. Wechselt der Stand innerhalb der Folge einschließlich einer zugehörigen Berichtsprüfung, läuft die
   gesamte Folge neu. Danach gilt bis zum Merge die Ausnahme nach SPEC-542 Anm. 10 Nr. 6 b) unverändert.
   Reine Review-Dokumente unter `docs/` dürfen dann folgen. Eine Änderung außerhalb der Ausnahme oder
   unter `referenzanwendung/` oder `referenzanwendung-typen/` verlangt alle E2E-Targets erneut.
5. **Herkunft und Nutzen.** Für jede mögliche Anrechnung protokolliert der Runner Treffer oder Grund
   der Nichtanrechnung, etwa eine spätere Änderung von Dokumenten oder Stempeln. Die Closure-Notiz
   nennt das Ergebnis je Versuch und die gemessenen Warte- und Laufzeiten des Vorabtests und etwaiger
   neuer Läufe getrennt. Bei einem Treffer nennen Implementerbericht und Closure-Notiz den Ursprung mit
   Datum, `runId`, Commit, Gesamt-Digest, Exit, Profil, Limits, gleichzeitig laufenden Targets, Wartezeit
   und Laufzeit. Die Closure vermerkt zusätzlich die Anrechnung mit Zeitpunkt, Stempelkennung,
   Eingangshash und Belegverweis. Sie zählt genau ein `PASS` mit Herkunft. Der Runner startet bei einem
   Treffer weder Tests noch Dienste und erzeugt keinen neuen Laufnachweis. Die echten Nachweise bleiben
   unverändert für `make e2e-report` am selben `HEAD` verfügbar. Bericht, Abdeckungsmatrix, Status und
   Exit-Codes nach SPEC-283 Nr. 4, SPEC-088, SPEC-089 und SPEC-121 Nr. 4 gelten unverändert. Ein grüner
   Vorabtest sagt nichts über das Ergebnis der Berichtsprüfung aus.

Die Ausnahme gilt weder für einen weiteren Vorabtest noch für andere Slices, Targets oder Wiederholungen.
Direkter Aufruf, Mutation, Profilfreigabe, Kontroll-, Abbruch- und Messprobe, Abdeckung, Welle,
Release-Kandidat und Release fahren ohne Anrechnung und liefern keinen solchen Stempel. Für jeden echten
Lauf gelten die Regeln zu Isolation, Paarfreigabe, RAM, CPU, Vorrang, Laufzeit und Abbau. Die Anrechnung
ändert weder die Priorität des Vorabtests noch belegt sie einen neuen Parallelbetrieb.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Beide Läufe beibehalten | Zweite Chance, einen sporadischen Fehler zu finden | Doppelter Aufwand am selben Stand |
| B — Nur vor dem Review stempeln | Spart einen wiederholten Vorabtest | Bei einem Vorabtest und einer Closure bleibt der doppelte Lauf |
| **C — Einmalige Anrechnung am selben Stand** | Ein vollständiger Lauf belegt beide Pflichten, der Bericht behält seine Quelle | Zusätzliche Herkunftsprüfung, bei neuem Commit kein Treffer |
| D — Dokumente aus dem Hash ausnehmen | Mehr Treffer nach dem Review | Abweichender Gesamt-Digest und Commit, auch ausführbare Eingänge unter Dokumentationspfaden |

## Konsequenzen

Der Planner kann den gemeinsamen Prüfstand bis zum Ende der Berichtsprüfung unverändert halten und reine
Review-Dokumente im Rahmen der bestehenden Ausnahme danach einbringen. Bei geänderten Eingängen gelten
die Wiederholungspflichten vor dem Merge fort. Die Closure verzichtet bei einem Treffer auf eine zweite
Beobachtung sporadischer Fehler. Der Stempel setzt wie die übrigen lokalen Nachweise eine vertrauenswürdige
Arbeitsumgebung voraus. Er berechtigt weder zum Push noch zur Freigabe.

Bei Annahme sind Runner, Rollenbeschreibungen, Workflow, Sensoren und Bedienanleitung abzugleichen.
Bis die Prüfung samt Gegenproben verfügbar ist, fährt die Closure beide Targets selbst. Nachträglich
aus vorhandenen Berichten erzeugte Stempel sind unzulässig.

## Fitness Function

| Prüfung | Erwartung | Make-Target |
|---|---|---|
| Regulärer Vorabtest und erster Abschluss am selben Stand, seriell und mit zwei Gruppen | Zusammen ein echter Embedded-Lauf, ursprüngliche Kennung und Zeiten, dann beide Keycloak-Tasks frisch | `make e2e-embedded`, `make keycloak-e2e-embedded` |
| Anderer Slice, neuer Commit bei gleichem Inhalt, neues `main`, geänderter Modus, Stempel, Image, Filter, Profil oder Werkzeug | Keine Anrechnung, gültigen Stand herstellen und echt ausführen | `make e2e-embedded` |
| Zufällig vergebene Ports und Container-Kennungen, danach geänderte Isolationsregel | Originalbelege ohne neuen Dienst prüfen, Regeländerung sperrt Anrechnung | `make e2e-embedded` |
| Review-Dokument vor Einlösung, zwischen Targets oder erst nach der Berichtsprüfung | Grund und neuer Lauf, ganze Folge neu bzw. keine Wiederholung nach Nr. 6 b) | `make e2e-embedded`, `make e2e-report` |
| Vertauschte, doppelte oder fehlende Instanz, fehlende XML-Datei, falscher Digest im Beleg oder fehlender Abbau | Angebot abweisen, kein Erfolg | `make e2e-embedded` |
| Rennen zweier Einlösungen, Abbruch, späterer roter Versuch, wiederhergestellte alte Datei | Höchstens eine Anrechnung, kein Wiederaufleben | `make e2e-embedded` |
| Mutationsprobe, Profileignung, Abdeckung, Welle, Release | Kein Einlösen und kein Ausstellen | `make e2e-embedded`, `make durchstich-abdeckung` |
| Originalbelege und Fallliste am selben Stand, Gegenprobe mit anderem Commit | Gleiche Berichte und Befunde wie mit dem Original, fremder Commit blockiert | `make spec-abdeckung`, `make e2e-report`, `make e2e-report-selbsttest` |

## Re-Evaluierungs-Trigger

Neu bewerten, sobald ein echter Kontrolllauf bei nachweislich gleichen Eingängen ein anderes Ergebnis
liefert oder eine Berichtsprüfung eine falsche Anrechnung aufdeckt. Den Vorfall mit den Laufkennungen in
der Closure-Notiz festhalten und die Anrechnung für den betroffenen Eingang bis zur Klärung aussetzen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-31 | Proposed | Wunsch des Auftraggebers, doppelte Embedded-Läufe zu vermeiden |
| 2026-12-31 | Accepted | Entscheidung des Auftraggebers nach [Design-Review](../../reviews/2026-12-31-adr-0242-design-review.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
