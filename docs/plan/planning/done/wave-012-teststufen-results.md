# Welle wave-012-teststufen — Teststufen Unit, Integration, E2E — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-012-teststufen
**Abschluss:** 2026-12-13
**Verantwortlich:** Claude (Planner), Entscheidungen beim Menschen

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- Die Tests sind nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) in drei Stufen geschnitten, und die
  Umstellung ist vollständig (`slice-389`): Logik prüft `make test` gegen Fakes und gebundene Doubles (`slice-385`,
  `slice-392` bis `slice-395`, `slice-402` bis `slice-404`, `slice-406`); Archiv, PostgreSQL-Persistenz und
  Keycloak-Connector haben je eine gestempelte Integrationseinheit unter `make integration-test`, das DDL der
  Persistenz ist ein Fixture mit Generator-Einheit (`slice-384`, `slice-386` bis `slice-388`, `slice-397` bis
  `slice-399`); der Quellsatz `durchstich` trägt allein E2E-Fälle hinter `make e2e-embedded` und
  `make keycloak-e2e-embedded`.
- Ein Slice allein in Core oder umgestellten Adaptern fährt an seiner Closure keine E2E. Stand und Träger des E2E-Laufs
  einer Slice-Closure entscheidet
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) (Architect-Durchgang aus §3 der
  Welle).
- `make umzugsbilanz` steht in `make gates` und hält jeden Fall, der wegfällt oder umzieht
  ([ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md), `slice-405`); `make e2e-report` schreibt Bericht je Lauf und die
  Matrix Anforderung → Szenario je Komposition (`slice-390`). Die steuerbare Uhr im Testkit nimmt der Unit-Stufe die
  Wartezeit ([ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md), `slice-401`).

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Erst die Inventur je Fall (`slice-383`), dann der Rahmen an einem Adapter mit wenig Bestand (`slice-384`), dann die
  großen Umzüge: Der Rahmen stand, bevor der erste große Bestand umzog.
- Die Umzugsbilanz als Gate nach dem vierten Verlust eines Falls beim Umzug: Danach ging kein Fall mehr still verloren;
  was das Gate nicht sieht (was ein Rest-Halter prüft), hielt die Mutation der Komposition.
- Beide E2E-Targets laufen auf dem Closure-Stand zusammen in 8 min 30 s, das Aggregat der Integration mit lauter
  gelaufenen Einheiten in weniger als 4 min (Verifikation).

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- Geplant waren neun Slices, geschlossen sind 23: `slice-387` und `slice-397` waren je zu groß und wurden geteilt;
  `slice-385` wurde nach der Inventur je Modul geschnitten (`slice-392` bis `slice-395`, `slice-403`); `slice-394`
  wartete auf die gebundenen Doubles (`slice-404`, `slice-406`); `slice-401`, `slice-405` und `slice-396` kamen als
  Voraussetzung dazu (§4 der Welle).
- Der Verlust von Fällen beim Umzug erreichte während der Welle die Schwelle; `slice-405` kam vor `slice-389` dazu.
- Die Spezifikation sagte, die Verifikation fahre die Pflichtläufe; gelebt war die Closure. Entschieden mit
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Die Messdatei von `blf-testing` kippt mit dem Timing und machte an der Closure von `slice-390` den Arbeitsbaum vor den
  E2E-Läufen unsauber; jene Closure committete sie. Die Regel aus dem Lese-Schritt unten stellt die committete Messung
  stattdessen wieder her.
- Die Matrix von `make e2e-report` endet auf dem Bestand mit Exit 1: Die E2E-Fälle tragen noch keine Tags. Träger
  `slice-410`.
- `slice-390` ging nach `main`, nachdem `slice-345` dort Tags und Testquellen geändert hatte: Die Matrix der
  Festlegungen auf `main` war veraltet (`make e2e-report` brach auf dem ersten Klon mit Exit 2 ab), und die E2E-Läufe
  der Closure von `slice-390` lagen vor diesem Stand. Die Closure schreibt die Matrix neu und fährt die Läufe auf ihrem
  eigenen Stand; neuer Eintrag `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (1×), Beleg `slice-390` zu
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt`.

## Trigger-Audit

- **Carveouts:** `CO-002` und `CO-008` weiter aktiv, Prüfdatum 2026-12-13 in beiden Dateien und im Index. Die Welle
  ändert an ihren Code-Stellen allein ein KDoc in `KeycloakTarget.kt` (Name des E2E-Targets, `slice-389`). Kein
  Folge-Slice eines offenen Punkts liegt neu in `done/`: `slice-057`, `slice-073`, `slice-246`, `slice-247` und
  `slice-250` liegen in `open/`; R-45 und R-46 aus `slice-408` nennen den Start ihrer Welle als Trigger, keiner ist
  eingetreten. Keiner der beiden nimmt ein Gate aus. Ein eigener Carveout-Audit-Slice ist nicht angelegt; dieser
  Abschnitt ist der Audit-Block.
- **Gates mit Reifestufen:** keine fällig. Alle Module von `d-check` sind aktiv; die Untergrenzen von
  `make coverage-check` setzt die Sperrklinke in `wave-011-testabdeckung`, kein Eintrag nimmt eine JDBC-Klasse aus.
  Neu in `make gates` sind `make umzugsbilanz` und `make e2e-report-selbsttest`, beide ohne Stufe.
- **ADRs:**
  - [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) bestätigt, kein Trigger eingetreten. Bruch der E2E
    durch einen Slice ohne Lauf: keiner, die Läufe auf dem Closure-Stand sind grün (Verifikation). Stichprobe nicht
    `PASS` bei passendem Stempel: keine Closure der Welle nennt einen Fall, die Stichprobe des Closure-Laufs ist `PASS`.
    Anteil der Slice-Closures mit Code ohne E2E-Lauf nach der vollständigen Umstellung: in der Welle allein
    `slice-390`, mit Lauf (Auslöser); über alle Wellen seit `slice-389` vier von acht ohne Lauf (`slice-345`,
    `slice-361`, `slice-408`, `slice-409`), genau die Hälfte, also nicht weniger. Aggregat mit lauter gelaufenen
    Einheiten 3 min 28 s bis 3 min 49 s (`slice-389`, `slice-395`, `slice-405`), beide E2E-Targets zusammen 8 min 30 s.
  - [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): **Trigger eingetreten** — `make gates` mit
    gültigen Stempeln braucht im Mittel der Welle mehr als 60 s. Die Closures nennen Läufe ohne neuen Stempel von
    132 s bis 147 s (`slice-387`, `slice-388`, `slice-393`, `slice-395`). Der Mechanismus trägt: Die Einheiten werden
    übernommen; die Zeit liegt im Übersetzen aller Quellsätze
    ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 5), in `solid-check` und in den Selbsttests.
    Die Entscheidung gilt bis zur Antwort des Menschen weiter; vorgeschlagen ist eine Folge-ADR, die die Schwelle von
    60 s neu setzt oder durch eine andere Messgröße ersetzt.
  - [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): kein Trigger eingetreten. Keine
    Closure ging ohne Beleg ihres Pflichtlaufs nach `done/`, und kein Bruch kam aus einem fremden Zwischenstand; die
    Durchstich-Targets sind durch die E2E-Targets abgelöst
    ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang).
  - [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md): kein Trigger eingetreten. Die E2E-Targets laufen
    zusammen 8 min 30 s statt über 20 min; keine JDBC-Klasse ist ausgenommen; kein Slice verlangt den Bericht des
    Messlaufs als Beleg.
  - [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) bestätigt. Der Trigger
    „Ergebnisse von Integration oder E2E ohne Testumgebung lesbar“ ist mit `make e2e-report` berührt, nicht
    eingetreten: Die Berichte nach `SPEC-089` entstehen erst nach einem Lauf mit Docker unter `build/`, das ignoriert
    ist; ein frischer Klon und `make gates` haben sie nicht. `make spec-abdeckung` läuft zudem vor `make e2e-report`
    (dessen Voraussetzung) und kann sie nicht lesen. Die Spalte der E2E-Fälle bleibt „getaggt“; „bestanden“ je
    Szenario trägt die Matrix von `make e2e-report`. Eintreten würde der Trigger mit Berichten, die ohne Lauf vorliegen,
    etwa eingecheckt oder mit Build-Kennung archiviert (`wave-008-release`). Liest der Mensch ihn als eingetreten,
    braucht die andere Spalte eine Folge-ADR. Die übrigen Trigger der ADR sind nicht eingetreten; `slice-410` liegt in
    `open/`.
  - [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md): kein Trigger eingetreten. Die
    Closure von `slice-390` nennt einen Lauf vor dem Stand, der nach `main` ging (oben); die Läufe dieser Closure sind
    grün, ein Bruch fand sich nicht, und der erste Trigger verlangt einen.
  - [ADR-0103](../../adr/0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) (Proposed): Nr. 2 ist an Nr. 1 der
    [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) angeglichen (Stand, der nach
    `main` geht, Beleg nach deren Nr. 2); die Annahme bleibt beim Menschen.
- **Hard Rules:** Die Regel aus `slice-383` zur Stufe neuer Durchstich-Fälle in `.claude/commands/implement-slice.md`
  Schritt 12 trug den Auflösungs-Trigger „vollständige Umstellung“; `slice-389` hat ihn erfüllt und die Regel im selben
  Commit entfernt (`132ac52b0`). Die übrigen Regeln mit Auflösungs-Trigger in `AGENTS.md`, `.claude/` und
  `.harness/skills/reviewer.md` warten auf die Annahme einer ADR im Status `Proposed`, auf die Ablösung einer
  angenommenen ADR, auf eine Signaturprüfung beim Schreiben der Prüfsummen oder auf einen Stand von `make slice-mv`,
  dessen Move-Nachricht eine Kennung trägt; keiner ist eingetreten. 0 fällig.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

Gelesen ist jeder Eintrag mit drei oder mehr Belegen und dem Stand `offen`, dazu zwei verkörperte, die nach der
Verkörperung wiederkehrten. Jede Regel trägt `· seit wave-012-teststufen`, Durchsetzung Review (wo genannt auch
Verifikation) und „permanent“, außer wo ein Auflösungs-Trigger steht.

- **Implementer-Ablauf** geschärft: Zu einem Befund „Tragende Stelle ohne Fall“ wird jeder Teil der Bedingung mutiert,
  samt Schlüssel des Zustands und Wahl des Verfahrens.
  — liegt in `.claude/commands/implement-slice.md Schritt 19`.
  Auslöser: `BEO-ALL/tragende-stelle-ohne-fall` (zweiter Zielort, der Closure von `wave-004-kern` zugewiesen und
  vorgezogen). Die Prosa-Form ist ausgeschöpft: Die Klasse kehrt nach der Verkörperung in fast jedem Slice wieder. Der
  Sensor, der sie fängt, ist eine Mutationsprobe als Werkzeug über die Klassen des Diffs; kein Werkzeug dafür ist
  gepinnt, und ein Gate braucht eine ADR (Entscheidung des Menschen).
- **Architect-Typ** ergänzt: Eine Änderung der Spezifikation, die eine geschlossene Menge festlegt, hält sie in §3 vor
  dem Text gegen den Bestand; ein Befund wird an der ganzen Menge geschlossen.
  — liegt in `.claude/agents/architect.md In diesem Repo`.
  Auslöser: `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (7×; vor der Schwelle verkörpert für Test-Slices
  seit `slice-330`, Beleg `slice-382` an einer Spezifikation). Kein Sensor: Welcher Zustandsraum aus einem Wortlaut
  folgt, ist ein Urteil.
- **Implementer-Ablauf** ergänzt: Eine Messdatei, die ein Lauf bei gleichem Stempel neu schreibt, wird
  wiederhergestellt, nicht committet; Auflösungs-Trigger: Eine Einheit misst bei gleichem Eingang gleich, oder
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) wird abgelöst.
  — liegt in `.claude/commands/implement-slice.md Schritt 18`.
  Auslöser: `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` (`slice-330`, `slice-389`, `slice-390`, `slice-405`,
  `slice-409` — 5×).
- **Implementer-Ablauf** ergänzt: Code, der von einer `Accepted`-ADR abweicht oder an einer `Proposed`-ADR hängt,
  entsteht nach ihrer Annahme oder mit Zulassung des Menschen in §6.
  — liegt in `.claude/commands/implement-slice.md Schritt 13`.
  Auslöser: `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (`slice-320`, `slice-327`, `slice-328`, `slice-342` — 4×).
- **Architect-Typ** ergänzt: Ein Satz der Spezifikation, der sich auf eine Stelle stützt oder einem anderen Träger ein
  Verhalten beilegt, gilt für jedes Ziel derselben Form oder nennt die Bedingung.
  — liegt in `.claude/agents/architect.md In diesem Repo`.
  Auslöser: `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle` (`slice-115`, `slice-197`, `slice-342` — 3×) und
  `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` (`slice-361`, `slice-408`, `slice-409` — 3×).
- **Implementer-Ablauf** ergänzt: Ein Fall verlangt als Zusage nur, was die zitierte Stelle festlegt; sonst steht die
  Folge als Lesart mit Träger.
  — liegt in `.claude/commands/implement-slice.md Schritt 18`.
  Auslöser: `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (`slice-332`, `slice-345`, `slice-361` —
  3×).
- **Implementer-Ablauf** ergänzt: Eine Umsetzung eines Ports hält jede Zusage, die die Spezifikation von jeder
  Umsetzung verlangt, mit einem Vertragsfall, oder nennt sie als Grenze mit Träger.
  — liegt in `.claude/commands/implement-slice.md Schritt 18`.
  Auslöser: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (9×, zuletzt `slice-406`).
- **Implementer-Ablauf** ergänzt: Ein Fall gegen einen Port mit Vertragsfällen nutzt das gebundene Double; ein eigener
  Fake fährt die Vertragsfälle; Auflösungs-Trigger: Ein Gate weist einen eigenen Fake ab.
  — liegt in `.claude/commands/implement-slice.md Schritt 18`.
  Auslöser: `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (`slice-344`, `slice-392`, `slice-394` — 3×).
- **Implementer-Ablauf** ergänzt: Ein Rang-Zeiger in einem Kommentar wird gegen den Wortlaut seiner Stelle gelesen.
  — liegt in `.claude/commands/implement-slice.md Schritt 20`.
  Auslöser: `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (8×, zuletzt `slice-403`).
- **Implementer-Ablauf** ergänzt: Ändert eine Entscheidung eine Ausgangsmenge des Plans, zieht derselbe Commit jede
  Stelle nach, die die alte Menge nennt; eine Nacharbeit steht in §3 mit dem Code oder davor.
  — liegt in `.claude/commands/implement-slice.md Schritt 17`.
  Auslöser: `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (`slice-094`, `slice-146`, `slice-300`,
  `slice-328`, `slice-397` — 5×) und `BEO-ALL/plan-nach-code` (`slice-170`, `slice-328`, `slice-394` — 3×).
- **Planner-Typ** ergänzt: §3 trägt die Datei-Tabelle vor `next → in-progress`; ein Trigger wird gegen die Vorlage und
  den Bestand gelesen und nennt den Ort seiner Messgröße.
  — liegt in `.claude/agents/planner.md In diesem Repo`.
  Auslöser: `BEO-ALL/plan-nach-code` (3×) und `BEO-ALL/trigger-nicht-beobachtbar` (`slice-095`, `slice-098`,
  `slice-328` — 3×); der Teil zum Re-Evaluierungs-Trigger einer ADR steht im Architect-Typ.
- **Reviewer-Leitfaden** ergänzt (Version 12): Eine Änderung an den Regeln zu Urheber und eigenen Gunsten wird auf
  jedem Weg auf Umgehung und Aussperrung gelesen.
  — liegt in `.harness/skills/reviewer.md §Prüfungen im Plan- und Code-Review`.
  Auslöser: `BEO-ALL/urheberregeln-oeffnen-ketten` (`slice-002`, `slice-013`, `slice-288` — 3×).

`BEO-ALL/flackernder-fall-unter-last` bleibt verkörpert (seit `wave-002-ports`); nach der Verkörperung kamen zwei
Belege am selben Fall (`slice-401`, `slice-361`), den `slice-414` trägt.

**Grenze des Lese-Schritts:** Ob eine verkörperte Regel nach ihrer Verkörperung erneut drei Belege sammelte, ist hier
nur für die zwei genannten Einträge gelesen. Das Register führt kein Feld für den Zeitpunkt der Verkörperung, und eine
Auszählung aus der Historie von `state.md` ist ohne Werkzeug nicht verlässlich.

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*. Danach führt kein Eintrag mit drei oder mehr Belegen den Stand `offen`.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- `slice-410` (Bestand der Testkommentare in Tag-Form) in `wave-011-testabdeckung`: macht die Matrix von
  `make e2e-report` aussagekräftig und schließt den ersten Trigger von
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `slice-414` (Fall zum vollen Puffer unter Last stabil machen), wellenlos.
- Die Anforderungen ohne Szenario in der Matrix tragen die Roadmap-Zeilen von `wave-005-iam`, `wave-006-adapter` und
  `wave-007-kompositionen` (Liste in §7 von `slice-390`).

**Bestand:** Die elf wellenlosen Slices in `open/` haben diese Closure unverändert überstanden. Keiner teilt Auslöser
oder Regel-Klasse mit einem Slice dieser Welle, es gibt keine Gruppe; alle bestätigt, ihre Priorität steht unverändert
in der Roadmap. Die übrigen Slices in `open/` gehören zu offenen Wellen, deren Closure sie liest.

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- Die 23 Slices aus §4 der Welle liegen in `done/`. Je ein Bericht der Rolle Verifier liegt unter `docs/reviews/` für
  22 davon; `slice-396` trägt die Zeile `Gegenstand:`.
- Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 c) auf einem frischen Klon von
  `1c63a09ad` (`main`), nacheinander, mit Speicherdeckel 8G: `make e2e-embedded` Exit 0, 171 Fälle, 0 rot, 335 s;
  `make keycloak-e2e-embedded` Exit 0, 12 + 1 Fälle, 0 rot, 175 s. Jeder Laufnachweis nennt `commit 1c63a09ad…` und
  `sauber ja`. Danach `make contract-test` Exit 0
  (556 Fälle `PASS`, 46 von 48 Einheiten übernommen, Stichprobe `PASS`), `make integration-test` Exit 0 (5 Einheiten
  `PASS`, davon eine als Stichprobe gelaufen). `make e2e-report` brach mit Exit 2 ab, weil `make spec-abdeckung` die
  veraltete Matrix der Festlegungen neu schrieb (oben); `tools/repo/e2e-report.sh` auf dem wiederhergestellten
  `1c63a09ad` mit derselben Fallliste endet mit Exit 1, wie erwartet: 53 Anforderungen, 41 ohne bestandenes Szenario,
  224 Befunde (fehlende Tags, Träger `slice-410`); Kopf der Matrix: Commit `1c63a09ad`, Stand
  `sha256:3080e07512bc…`. Der Klon ist entfernt; die neu geschriebene Matrix ist in dieser Closure übernommen.
- Die drei Paarungen: (a) Anker — jedes Feld `liegt in` oben löst auf eine Datei mit `seit wave-012-teststufen` auf;
  in den Slices der Welle lösen die Felder aus `slice-382` und `slice-384` auf ihre Regel auf (bei `slice-384` war das
  Feld doppelt geschrieben, berichtigt), die Regel aus `slice-383` ist mit ihrem Auflösungs-Trigger entfernt (oben).
  (b) Folge-Slice — `slice-410` und `slice-414` liegen in `open/`, jede in den Slices der Welle genannte Kennung löst
  im Planning-Lifecycle auf. (c) Register — jede in den Slices der Welle und hier genannte `BEO-ALL/<slug>` ist ein
  Verzeichnis mit nicht leerem `evidence/`. Das Kästchen ist in den 19 liefernden Slices gesetzt, die es führen.
- Archiv: `make archive-welle` nahm die 23 Slices der Welle, den wellenlosen `slice-320`, den Plan und 50
  Review-Reports nach `done/wave-012-teststufen/archive.zip` (`bb63ffeb7`, `4cd430421`). Danach von Hand: die
  Umzugs-Stubs für `slice-390`, `slice-396`, `slice-404` und `slice-406` entfernt, die Verweise in der Historie von
  `docs/plan/adr/0105-trennung-der-gradle-daemons-je-klon.md` (Deprecated),
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) und
  [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) zeigen auf die Stubs im Archivverzeichnis
  (Pfad-Nachzug); `Hervorgegangen:` der Stubs gegen das Register abgeglichen und um die fehlenden Einträge ergänzt;
  lange Zeilen umgebrochen.
