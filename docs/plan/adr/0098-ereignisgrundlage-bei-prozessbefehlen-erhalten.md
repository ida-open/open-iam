# ADR-0098: Ereignisgrundlage bei Prozessbefehlen erhalten

**Status:** Proposed

**Datum:** 2026-12-09

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0072](0072-entscheiden-und-wirken-in-einer-transaktion.md).

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0021](0021-workflow-engine.md), [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md).

**Schärft:**
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses),
[`SPEC-462`](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities),
[`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-443`](../../../spec/specification.md#spec-443--idempotenz-über-commandid),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein `APPLY_COMMAND` nach `ObjectChanged.v2` kann auf einer neueren Objektversion wirken. Die Ausführung muss die
Urheber jener Änderungen berücksichtigen, aus denen sie die Wirkung ableitet. Der fachliche Review zu
ADR-0072 benennt zwei offene Fälle. Bei K-1 ersetzt ein früher Befehl auf dem neueren Stand die
Ereignisgrundlage. Ein späterer Befehl kann dann die Wirkung des ursprünglichen Ereignisses nicht mehr
ermitteln, obwohl er erstmals eine hinzugekommene Identität betrifft. Bei K-2 verschiebt eine eigene Mutation
die Grundversion über eine fremde Zwischenversion, ohne deren Urheber weiterzuführen. Damit kann eine
Wirkung von der Reihenfolge der Instanzen abhängen oder eine fremde Änderung ohne ihre Urheber wirksam werden
(`THR-046`, `SEC-53`).

Die Entscheidung betrifft `APPLY_COMMAND` und die am auslösenden Objekt direkt gelesenen Werte. Andere Auslöser,
über Relationen gelesene Objekte und die eigene Befehlsausführung von Activities behalten ihre getrennten Regeln.

## Entscheidung

Wir wählen **eine dauerhafte Ereignisgrundlage mit belegten Eigenänderungen und den neuen Stand je fälligem
Befehl**. Ein zuvor festgeschriebener N-Schritt bleibt Teil des ausgeführten Wegs. Seine Werte ersetzen die
Ereignisgrundlage nicht.

1. **Grundlage und Versionen.** Die Instanz bindet `aggregateVersion`, Ereigniskennung und ursprüngliche Urheber
   ihres Auslösers. Je Objektversion hält die Historie die Urheber der Mutation und den zugehörigen Ereignisbezug.
   Bei Prozessschreibungen ist für jede geänderte Attributposition außerdem belegbar, welcher Schritt sie schrieb
   und von welchen gelesenen Positionen, Regelresultaten und Ausführungsbedingungen ihre Wirkung abhing.
   Der Herkunftsbeleg bindet diese Angaben an Instanz, Belegversionen und festgeschriebenen Befehl. Er entsteht
   im Commit der Version, bleibt nach dem Bereinigen der Outbox lesbar und folgt der Löschung und Pseudonymisierung
   der Historie. Gleiche Principals, dieselbe Definition oder dieselbe Korrelationskennung belegen keine
   Eigenänderung derselben Instanz.
2. **Kandidaten.** Der fällige `APPLY_COMMAND` bildet O und N in derselben Transaktion nach Sperren des
   auslösenden Objekts (SPEC-386 Nr. 6). O wertet Weg und Befehlsfelder auf der Ereignisversion aus, ergänzt in
   Commit-Reihenfolge um die bereits wirksamen Eigenänderungen, deren Teilwirkung derselben Attributposition
   auch für O belegt ist. Dafür müssen die für diese Position maßgeblichen Ausführungsbedingungen in O gelten
   und die Feldberechnung in O muss dieselbe typisierte Wirkung ergeben, einschließlich einer Entfernung.
   Der Nachweis umfasst gelesene Attribute, übernommene Regelresultate und die Verzweigungen, von denen Erreichen
   und Wirkung des Schreibens abhängen. Er verwendet die beim eigenen Schritt bekannten Eingaben und Ergebnisse.
   Eine fremde Feldkopie kann so in N stehen und in O fehlen. Auch ein Literal ist keine O-Eigenwirkung, wenn
   eine nur in N erfüllte Bedingung das Schreiben ermöglicht hat. Die Prüfung legt keine zweite Fachmutation an
   und speichert keine Kopie der Attributwerte in der Instanz.

   N wertet Weg und Befehlsfelder am gesperrten Objekt aus. Seine Urheber sind die des Ereignisses und die
   belegten Urheber der relevanten fremden Änderungen. Zu einer später gelesenen Position zählen auch fremde
   Ursprünge, die über vorherige Prozessschreibungen aus gelesenen Werten oder über deren Ausführungsbedingungen
   in diese Position gelangten. Eine belegte eigene Schreiboperation unterbricht diese Herkunft nicht.
   Urheber konsumierter Ereignisse gelten nach SPEC-386 Nr. 8 c) für die ausgeführte Wirkung. Ein Lesefortschritt
   ersetzt die ursprüngliche Herkunft nicht und muss die für spätere Vergleiche nötige Provenienz erhalten.
   Fehlende erforderliche Provenienz vor der Kandidatenwahl folgt Nr. 7; die Gleichheit der Ergebnisse ersetzt
   den Herkunftsbeleg nicht.
3. **Wahl.** Gleichen sich die Kandidaten in Weg und Befehlsfeldern, wirkt O mit seiner Herkunft. Andernfalls
   wirkt N, außer der jetzt auswertbare Befehl von O oder N betrifft eine gegenüber dem Auslöseereignis
   hinzugekommene Identität als `identityId` oder als Befehlsobjekt. Dann wirkt O. Eine Identität aus der
   fremden, für N relevanten Versionsherkunft bleibt hinzugekommen, auch wenn bereits ein N-Schritt wirkte.
   Die Prüfung gilt auch, wenn nur einer der Kandidaten den Befehl enthält. Die Wahl verwendet die
   Identitäts- und Urheberregeln nach SPEC-348 und SPEC-402 und braucht kein aktives Berechtigungsmodell.
4. **WAIT und Activity.** Die Vorschau liest allein fällige, tatsächlich verfügbare Auswertungsergebnisse.
   Künftige Warteereignisse, Activities und weitere schreibende Befehle werden zur Auswahl weder simuliert
   noch ausgeführt. Weist die gewählte bekannte Verzweigung auf einen noch nicht erreichten Warte- oder
   Activity-Schritt, setzt der Commit die Instanz an dessen regulärer Ausführung fort. Noch nicht beobachtete
   Ergebnisse bilden keine Grundlage dafür, N bis zum Ende eines künftigen Wegs vorzubinden.
5. **Fallback und `NO_EFFECT`.** Eine frische Befehlsausführung prüft eigene Vorteile mit den Urhebern des
   gewählten Kandidaten vor `NO_EFFECT`. Weist diese Prüfung N mit `OWN_ADVANTAGE_REJECTED` ab, prüft und
   verwendet der Schritt O. Kein Zustand, Command-Eintrag, Auftrag, Outbox-Ereignis oder Wirkungs-Audit von N
   bleibt dabei bestehen. Ein anderer Fehler verwendet den regulären Fehlerweg. Die endgültige Abweisung von O
   folgt SPEC-401 Nr. 3 e). Ein bereits festgeschriebenes Command-Replay liefert das gespeicherte Ergebnis.
6. **Wegwechsel, Wiederholung und Folgeinstanz.** Ein festgeschriebener Wegwechsel setzt am Ziel des zuerst
   abweichenden `BRANCH` fort und übernimmt die passenden Regelresultate und `decisionId`. Der Aufruf führt
   dabei keinen Zielbefehl aus. Bereits festgeschriebene Schritte bleiben wirksam. Die Kennung eines Befehls
   bindet Instanz, Schritt und die festgeschriebene Wegwechselzahl. Derselbe erreichte Schritt behält seinen
   Replay-Schlüssel. Ein nach einem Commit erneut erreichter Schritt erhält den Schlüssel seiner neuen
   Wegwechselzahl. Ein zurückgerollter Wechsel verbraucht keine Zahl. Die Wegwechselzahl, der gewählte Weg
   und die Herkunft werden allein vom Kern geschrieben, unter derselben Lease und in derselben Transaktion
   wie Command-Ergebnis, Folgeanlage und Auswahl-Audit. Ein Wiederanlauf liest diese Felder aus der Instanz.
   Ein Prozessadapter kann sie weder liefern noch zurücksetzen. Für die Zählung 0 bleibt der bisherige
   Schlüssel maßgeblich; die technische Spec gleicht Bestands-Replays ausdrücklich ab.

   Wählt der Schritt O wegen einer betroffenen hinzugekommenen Identität, legt derselbe Commit die Folgeinstanz
   derselben Definition an. Das gilt auch beim reinen Wegwechsel zu O, wenn der N-Befehl entfällt und selbst
   am Ende des O-Wegs kein Befehl steht. Die Folgeinstanz beginnt mit dem Ereignis der gesperrten Version und den
   Urhebern der Versionen nach dem Auslöser. Sie ist je Mandant, Ursprunginstanz und Schritt eindeutig, mit
   eigener Instanzkennung. Der gewöhnliche Schlüssel je Mandant, Definition und Triggerereignis gilt daneben.
   Das bereits verarbeitete gewöhnliche Ereignis schließt die Folgeinstanz nicht aus. Der erfolglose Commit
   hinterlässt keine Folgeinstanz. Weitere aus Befehlsfeldern bekannte Objektsperren folgen nach
   der Auswahl. Ein dadurch entstandener Deadlock rollt als `CONFLICT` zurück und wird wiederholt.
7. **Fehlende Provenienz und Bestand.** Ist die benötigte Ereignisversion, die relevante Herkunft einer
   Zwischenversion, die positions- oder wegbezogene Herkunft einer benötigten Wirkung oder der Auslöser einer
   erforderlichen Folgeinstanz unbelegt, hat der Schritt keine Befehlswirkung, kein `NO_EFFECT` als Erfolg und
   keine Folgeanlage.
   Eine noch lesbare Altversion bleibt als Altversion lesbar, ohne aus der Abwesenheit ihrer Herkunft auf leere
   Urheber zu schließen. Eine Installation stellt den neuen Pfad für Altinstanzen erst bereit, wenn entweder
   kein solcher aktiver Altbestand mehr vorhanden ist oder die benötigte Herkunft vollständig nachgewiesen
   werden kann. Falls beides nicht gelingt, bleiben diese Instanzen vom Wirkpfad ausgeschlossen. Herkunft wird
   nicht anhand aktueller Objektwerte oder benachbarter Principals ergänzt. Eine fehlende Ausgangsversion
   folgt dem vorhandenen `EVALUATION_ERROR`-Pfad. Der genaue Fehler- und Wiederaufnahmeweg für vorhandene ältere
   Versionen ohne Beleg steht vor Akzeptanz noch zur Festlegung. Er darf keine Wirkung freigeben.
8. **Nachweis.** Die Auswahl einer von O abweichenden N-Wirkung, die Auswahl von O gegen das abweichende N,
   die Folgeanlage und der Wegwechsel werden mit Ausgangsversion, gesperrtem Stand, Kandidat und Grund im Audit
   nachgewiesen. Pro festgeschriebenem Schritt entsteht ein Auswahlereignis für diese Anlässe. Das Ereignis
   enthält keine Attributwerte. Die Spezifikation schließt die Feldform einschließlich der optionalen
   Folgeinstanz- und Branch-Kennungen. `DecisionTrace` unterscheidet den tatsächlichen Kandidateneingang vom
   gesperrten Stand, auch bei einer um Eigenänderungen ergänzten Ereignisgrundlage. Bestehende Audit-Ereignisse
   behalten ihren kanonischen Inhalt und ihre Hashes.

### Noch zu bestätigende Detailvorschläge

- **Rückwechsel:** Eine bestätigte Rückkehr N→O je Instanz, `BRANCH` und belegter relevanter fremder Grundlage
  lässt den K-1-Fall zu, auch wenn auf derselben Grundlage schon ein Wechsel zu N erfolgt ist. Danach bleibt
  die Wiederwahl desselben N-Zweigs für diesen Branch gesperrt. Erst eine zusätzlich festgeschriebene und für
  diesen Branch relevante Fremdänderung öffnet ihn wieder. Eigenmutation, neue Auswertung und Replay erneuern
  die Grundlage nicht. Der Review prüft den erneuten Aufruf desselben Branchs sowie getrennte Fälle eines
  anderen Branchs und einer neuen relevanten Grundlage.
- **Altbestand:** Vorgeschlagen ist `FAILED` mit einem auditierten terminalen Fehler bei dauerhaft fehlender
  erforderlicher Provenienz. Der Abschluss schreibt kein Command-Ergebnis. Eine vorübergehend nicht lesbare
  Quelle folgt dem vorhandenen Wiederholungsweg. Die regulär gelöschte Ausgangsversion behält ihren
  `EVALUATION_ERROR`-Pfad. Wiederaufnahme eines wegen Herkunftsmangels beendeten Altprozesses erfordert einen
  separat freigegebenen Pfad mit nachgewiesener ursprünglicher Herkunft. Fehlercode und Vertragsform folgen in
  der Spec. Für den Review sind vollständig belegte, teilweise belegte und gelöschte Historien getrennte Fälle.
- **Erneut erreichbares `CREATE_OBJECT`:** Empfohlen ist eine Zulassungsregel für das vom Wegwechsel betroffene
  Prozessprofil. Aus den erlaubten Rückkehrzielen aller erreichbaren `BRANCH`-Schritte bildet der Prüfer die
  über `next`, `then` und `otherwise` erreichbaren Schritte, einschließlich des jeweiligen Zielschritts.
  Ein `CREATE_OBJECT` in dieser Menge wäre bei der Paketübergabe abzuweisen, vorgeschlagen mit
  `PROCESS_DEFINITION_INVALID`. Ein `CREATE_OBJECT` außerhalb der Menge bleibt zulässig. Die Regel schließt
  verschachtelte Branches ein und begrenzt bisher zulässige Definitionen. Bereits aktive betroffene Stände
  benötigen vor Freigabe des neuen Pfads entweder eine zulässige Nachfolgefassung oder eine betreiberbestätigte
  Behandlung offener Instanzen. Alternativ kann ein erneut erreichbarer Schritt bei nachgewiesener fachlicher
  Idempotenz zugelassen werden. Dafür muss ein stabiler Wirkungsschlüssel je Mandant, Instanz und Schritt die
  tatsächliche Anlage über Wegwechsel hinweg genau einmal binden. Eine Änderung der Anlagefelder darf nicht
  stillschweigend mit der alten Anlage gleichgesetzt werden. Der normale Replay-Schlüssel mit Wegwechselzahl
  liefert diesen Nachweis allein nicht. Der Review soll Zulassungsregel oder Idempotenzvertrag ausdrücklich
  zur Bestätigung vorlegen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Fortschreibung aus ADR-0072 beibehalten | Eine Ausgangsversion und kurze Versionsabfrage | K-1 verliert die Ereigniswirkung, K-2 kann fremde Änderungen ohne ihre Herkunft übernehmen |
| B — Umstellung erst nach Prüfung des gesamten weiteren Wegs | Frühe Vermeidung mancher Rückkehrfälle | Künftige Wait- und Activity-Ergebnisse sowie Eigenmutationen sind beim fälligen Befehl nicht verfügbar. Eine Sperre kann legitime aktuelle Wirkungen dauerhaft verhindern. |
| C — Nur die Ereignisversion verwenden | Stabile, einfache Herkunft | Eine frühere Instanz kann eine bereits überholte Wirkung festschreiben. Eigene fortgeschrittene Werte würden fehlen. |
| **D — Ereignisgrundlage mit Eigen-Deltas und N je fälligem Befehl** | Erhält die Ereigniswirkung für spätere Entscheidungen und bewertet bekannte neue Wirkungen ohne Zukunftsschau | Benötigt zugehörige Herkunft je Version, eine nachvollziehbare Überlagerung und Fencing der Wege und Folgeinstanzen |

## Konsequenzen

- Positiv: Ein bereits ausgeführter N-Schritt entfernt keinen später nötigen Ereignisweg. Eigenänderungen bleiben
  sichtbar, ohne die Herkunft fremder Änderungen zu übergehen.
- Negativ: Historienlesung und Kandidatenauswertung sind aufwendiger. Fehlende Herkunft hält alte Instanzen vom
  Wirkpfad fern und kann einen gesonderten bestätigten Wiederanlauf erfordern.
- Grenze: Bereits festgeschriebene Schritte werden bei einem Wegwechsel nicht zurückgenommen. Die Behandlung
  erneut erreichbarer fachlich einmaliger Befehle ist als Zulassungs- oder Idempotenzregel zur Bestätigung offen.
- Folgepflicht: Spec-Nachzug in den Stellen aus `Schärft`. Der historische Herkunftsnachweis wird unabhängig vom
  Prozessschritt über einen vorgelagerten Persistenz-Port geliefert. Die Spec bestimmt Spalten und Portsignaturen,
  präzisiert die Abweisung für Altprovenienz sowie den Ausweis der überlagerten Grundlage im Decision Trace.
  Der Prozessschritt wird danach am produktiven `advance` und auf PostgreSQL nachgewiesen.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| PostgreSQL-Durchstich, K-1 / F-2 | Früherer N-Schritt bleibt wirksam. Nach tatsächlich konsumiertem Warteereignis enthält nur N den betroffenen Befehl, O endet ohne ihn. Der O-Wechsel legt die Folgeinstanz im selben Commit genau einmal an. In beiden Aufrufreihenfolgen entfällt das zunächst bestehende Recht. | `make durchstich` |
| PostgreSQL-Durchstich, K-2 / F-1 | Eine Eigenmutation kopiert einen fremd geänderten Wert in eine später gelesene Position. O behält den belegten Ereigniswert, N enthält die bis zur Fremdversion belegte Herkunft, die betroffene Person erhält keine Rolle. Ohne erforderlichen Positionsbeleg bleiben auch Folgeinstanz und Erfolgsaufzeichnung aus. | `make durchstich` |
| PostgreSQL-Durchstich, Eigenwirkung | Ein belegtes eigenes Literal-Update auf dem für O gültigen Weg bleibt im nächsten O-Schritt sichtbar. Dasselbe Literal aus einem nur fremd gesteuerten N-Zweig bleibt aus O ausgeschlossen. | `make durchstich` |
| Prozess-Durchstich | N würde `NO_EFFECT` ergeben, scheitert aber zuvor auf eigene Vorteile. Ein wirksames O hinterlässt keine N-Teilwirkung. Ein endgültig abgewiesenes O folgt dem bestehenden Fehlerpfad. | `make durchstich` |
| Test der Instanz | Replay vor und nach bestätigtem Wegwechsel, zusätzlich Rollback und unbekannter Commit. Gleicher erreichter Schritt behält die Kennung; eine neue bestätigte Wegwechselzahl trennt die neue Ausführung. | `make test` |
| Festlegung vor Acceptance, F-3 | Nach Bestätigung der Zulassungsregel weist der Compiler `CREATE_OBJECT` nach einem Rückkehrziel auch über verschachtelte Branches ab. Der Kontrollfall davor wirkt einmal. Bei bestätigter Idempotenz-Alternative belegt derselbe Rückkehrfall genau eine Anlage. | `make test`, `make durchstich` |
| PostgreSQL-Durchstich | Dieselbe Triggerkennung gehört einer gewöhnlichen und den nötigen Folgeinstanzen; die Wiederholung der Elternwirkung erzeugt keine weitere Folgeinstanz. Audit enthält allein technische Angaben zum erfolgreichen Schritt. | `make durchstich` |
| PostgreSQL-Durchstich | Aufgeräumte Outbox mit belegter Historie bleibt verarbeitbar. Unbelegte erforderliche Herkunft und gelöschtes Ausgangsobjekt führen zu keiner Wirkung. Nach einem zurückgerollten Versionscommit gibt es auch keine Herkunft dazu. | `make durchstich` |
| Gemeinsamer Durchstich | Nachberechnung und wiederholte Ausführung in unterschiedlicher Reihenfolge enden auf dem fachlich wirksamen jüngsten Stand. Eine simulierte Activity-Ausführung ist dafür unzulässig. | `make durchstich-ganzer-weg` |

## Re-Evaluierungs-Trigger

Ein nachgewiesener Ablauf verliert nach Wait, Eigenmutation oder Wegwechsel die belegte Ereigniswirkung oder schreibt
bei gleichem Herkunftsstand wiederholt denselben Branch um. Eine notwendige Wiederaufnahme von Altinstanzen ist ohne
belegbare Herkunft nicht möglich. Die Speicherung und Auswertung der Versionsherkunft wird zum gemessenen Engpass.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-09 | Proposed nach Bestätigung der empfohlenen getrennten Ereignisgrundlage durch den Betreiber | [Fachreview zu ADR-0072](../../reviews/2026-12-02-adr-0072-nachschau-4.md) |
| 2026-12-09 | Provenienz je Schreibposition und Folgeanlage beim Wegwechsel präzisiert. Die Detailvorschläge bleiben zur Bestätigung offen. | [Unabhängiger Planreview](../../reviews/2026-12-09-adr-0098-plan.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
