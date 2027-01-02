# Reviewer-Skill — open-iam

* Status: Accepted
* Version: 19
* Bezug: AGENTS.md §3 „Harte Regeln", `harness/conventions.md` (MR-000)
* Gilt für: die Reviewer-Rolle (`.claude/agents/reviewer.md`); ein eigenes Make-Target dafür gibt es nicht

## Kontext-Eingang (Pflicht)

Was der Reviewer *immer* mitbringt, bevor er den Diff liest:

- Diff des Slice bzw. der Commits
- `spec/lastenheft.md` (für referenzierte `LH-*`-IDs)
- `spec/architecture.md` (Vertrauensgrenzen, `ARC-*`)
- ADRs, deren ID im Slice-Plan oder in der Commit-Message vorkommt, und aktive ADRs,
  deren `Schärft:` eine berührte `ARC-*` nennt
- Slices in `open/`, die eine berührte `ARC-*` nennen
- `AGENTS.md` §"Hard Rules"
- vorherige Findings am gleichen Modul (letzte ~5 Reviews)

Ohne diesen Block sieht der Reviewer den Code, aber nicht *die Verträge, gegen
die er prüft*.

## Klassifikation

Jeder Anker HIGH/MEDIUM/LOW hat eine *konkrete* Liste — nicht generisch. INFO ist
bewusst kurz (Ergänzungs-Kanal, nicht Hauptkanal).

**HIGH** — eines der folgenden:
- ADR-Verstoß (Layer, Tool, Hard Rule)
- Sicherheits-Anti-Pattern (Injection, fehlende Auth-Prüfung) — es sei denn, eine
  aktive ADR akzeptiert genau diese Bedrohung an der berührten `ARC-*` und nennt
  sie im Kontext (Baseline-Regelwerk `modul-10-review-harness.md`
  §Finding-Kategorien)
- Korrektheitsfehler im *kritischen* Pfad (Schreibpfad über den autoritativen
  Writer, Autorisierung über die Policy-Ports, Audit, Provisionierungsauftrag)
- Suppression eines Gates (`@Suppress`, `@SuppressWarnings`) ohne ADR
- **Norm nur im Template-Kommentar** — eine Regel steht im `<!-- -->`-Block
  eines `.template.md` und nirgends sonst. Sie ist beim Adopter weg, sobald er
  die Kommentare entfernt. Kein Gate fängt das (siehe Baseline-Regelwerk
  `grundlagen-harness-dateien.md` §Template-Schichtung)
- **Kommentar trägt keine der Kommentar-Klassen** — ein Kommentar in Code, Config
  oder Skript beschreibt die verworfene Alternative („Ohne X wäre …"), einen
  abwesenden Text („früher stand hier …") oder bricht mitten im Satz ab, weil
  eine Teilersetzung den Rest stehen ließ. Kein Gate fängt das (siehe
  Baseline-Regelwerk `grundlagen-harness-dateien.md` §Was ein Kommentar trägt)
- **Zustandsfeld trägt Chronik** — eine `Stand`-/`Status`-Zelle (Roadmap,
  Beobachtungs-Register, Meilenstein) erzählt, wie der Zustand entstand, statt
  Zustand und Beleg als Anker zu nennen; oder ein Drift-Log protokolliert
  Schließungen und erreichte Meilensteine. Kein Gate fängt das (siehe
  Baseline-Regelwerk `grundlagen-harness-dateien.md` §Was ein Kommentar trägt,
  *Dieselbe Regel für Zustandsfelder*)
- **Decken-Regel verletzt** — ein Spec-Stratum nennt etwas außerhalb der
  Straten: das Lastenheft eine `SPEC-*`/`ARC-*`-Kennung, Spezifikation oder
  Sicht eine ADR, einen Slice, eine Welle oder einen Commit-Hash (auch in der
  Historie), das Lastenheft eine Datei außerhalb von `spec/`. Die Dateien eines
  Harness-Werkzeugs in der Spezifikation und Pfade zu Code-Modulen in der Sicht
  verletzen sie nicht (`modul-03-spec.md` §Ziel-Form: Spezifikation und
  §Ziel-Form: Architektur-Sicht) · seit slice-320. Das Doku-Gate fängt nur die
  Kennungsformen, nicht die umschriebene Nennung (AGENTS.md §3.4)
- **Anforderung am falschen Ort** — unter einer `SPEC-*` oder `ARC-*` steht
  eine neue Zusage („muss", „darf nicht"), die das Lastenheft nicht trägt: die
  Spezifikation erweitert statt zu präzisieren, die Sicht führt eigene
  Anforderungen (`modul-03-spec.md`)
- **Gate ohne ADR gelockert** — eine Schwelle, Linter-Regel oder
  Architekturregel wird gesenkt oder ausgenommen (AGENTS.md §3.6), oder eine
  `Accepted`-ADR wird inhaltlich überschrieben statt per Folge-ADR abgelöst
  (§3.5)
- **Eintrag in `allowed_imports` ohne Grundlage** — der Diff nimmt in `.a-check.yml` einen Eintrag auf, der weder zu
  einem Typ nach `SPEC-254` gehört, den ein Import voraussetzt, noch zu `blf-api` noch zu den Typmodulen. Er ändert die
  Regel `SPEC-076` d)
  ([ADR-0074](../../docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 b)). · seit slice-604 —
  Durchsetzung: Review; permanent
- **Einzelschreiberzone verletzt** — die Prüfung nach SPEC-082 läuft in einem stets ausgeführten,
  ungestempelten Test und hält die tatsächlichen Hauptquellsätze samt Dateimenge. Das Review prüft zusätzlich
  zusammengesetzte Tabellennamen, ausschließlich private Tabellennamenkonstanten, Quellsatz- und Schemaortgrenzen
  sowie die vollständige Eingabe und neutrale Befundmenge (ADR-0155).
- **Host-Toolchain** — der Diff oder sein Bericht setzt einen lokalen JDK-,
  Gradle- oder Maven-Lauf voraus statt eines `make`-Targets (AGENTS.md §3.1)
- **`git mv` und Inhaltsänderung im selben Commit** (AGENTS.md §3.3)

**MEDIUM** — eines der folgenden:
- unklare Fehlerbehandlung am Rand des Spec-Bereichs
- fehlende Negativtests bei neuem öffentlichem Vertrag
- Wiederholung eines Musters, das schon zweimal LOW war
- im Plan- oder Design-Review: Schnitt berührt eine Vertrauensgrenze (`ARC-*`),
  und eine Bedrohung dort hat keinen Ausgang — `LH-*` mit Prüfung, ADR, Slice in
  `open/` oder Eintrag im Bedrohungsregister der Spezifikation (`harness/conventions/MR-004-bedrohungsregister.md`)
- **Tragende Stelle ohne Fall** — §3 oder eine Korrektur erklärt eine Stelle zur Sicherung („X hält Y“), und kein
  Fall wird unter ihrem Bruch rot; §3 führt sie auch nicht als ungeprüft. Die Probe ist eine Mutation der Stelle auf
  committetem Stand. · seit wave-010-durchstich
- **Testklasse ohne geplanten Stempel** — Plan oder Diff hat eine neue oder geänderte Testklasse der Integration oder
  E2E, und in „Stempel je Testklasse“ (§3) fehlt ihre Zeile, eine Angabe oder der Beleg
  ([Inhalt](../../.claude/agents/planner.md)). Durchsetzung: Planreview und Review; permanent. · seit slice-843
- **DoD-Zeile sagt zu, was der Plan als benannt statt gebaut führt** — ein Punkt der DoD verspricht eine Eigenschaft,
  die §3 des Plans, „Benannt statt gebaut“ oder „Ausdrücklich NICHT“ ausschließen oder ein Vorgänger-Slice als
  Grenze führt. Der Reviewer vergleicht jede DoD-Zeile mit diesen Listen; ein Treffer ist ein Befund an der DoD-Zeile.
  Durchsetzung: Review; Auflösungs-Trigger: permanent. · seit slice-113
- **Kommentar sagt mehr als der Code** — ein Kommentar, ein KDoc oder ein Test-KDoc nennt eine Prüfung, einen
  Gegenstand oder eine Folge, die die Stelle darunter nicht hat; eine Kopplung nennt eine andere Folge als die, die beim
  Bruch eintritt (AGENTS.md §3.7). Der Reviewer liest die Behauptung gegen die Stelle; bei einem Test fragt er, ob der
  Fall das belegt, was sein KDoc sagt. Durchsetzung: Review; Auflösungs-Trigger: permanent. · seit slice-113
- **Handlung ohne Port** — der Weg führt eine Handlung aus, für die die Spezifikation keinen Port mit Operation und
  Signatur festlegt; der Code erfindet den Vertrag. Als Spec-Lücke benennen, nicht als Code-Befund schließen.
  · seit wave-010-durchstich
- **Zugesagte Grenze als Default** — eine Grenze, die Lastenheft oder Spezifikation zusagen („nicht abschaltbar“,
  Höchstwert, Kopplung zweier Zeiten), steht in Code oder Spezifikation als Parameter mit Default, und keine Prüfung
  hält die Grenze gegen einen abweichenden Wert. · seit wave-010-durchstich
- **Wächter-Rand** — ein Gate, eine Sperre oder ein Abschluss sagt eine Prüfung allgemein zu und erkennt den
  Gegenstand an einer engeren Form (Name, Muster, Quoting, Feld); die zulässigen Randformen fehlen als Fall oder als
  benannte Grenze. · seit wave-010-durchstich. Erkennt ein Prüfer von Quelltext eine erlaubte Form am Namen, listet das
  Review alle solchen Namen je Sprache auf einmal; jeder braucht einen roten Fall mit fremder Herkunft (umbenennender
  Import, gleichnamiger Typ). · seit slice-075 — Durchsetzung: Review; permanent. Gilt eine Zusage für mehrere Regeln
  gleicher Bauart, braucht jede Regel jede Randform als eigenen Fall. Ein Prüfer von Quelltext wird mit `/*` und `//` in
  ein- und mehrzeiligen Zeichenketten geprobt. · seit slice-078 — Durchsetzung: Review; permanent
- **Werkzeug ohne Inventar** — ein Skript, ein Hook oder eine Probe ruft ein Werkzeug oder eine Option, die weder
  gepinnt ist noch in einem Inventar steht (`mapfile -d`, `readlink`, `tail`); `make environment-check-repo` bleibt
  grün, das Skript scheitert auf einem eingerichteten Rechner (AGENTS.md §3.1). · seit slice-082
- **Regel, die kein Gate hält** — `architecture-check` weist sie nicht ab, das Review hält sie: eine
  kundenspezifische Entscheidung in einem Connector (`SPEC-035`), ein Schreiben von Zuweisungen und Ausnahmen
  außerhalb von `open-iam-access` (`SPEC-076` e)), ein Anhängen an `OutboxStore` im Hexagon
  (Kern, Anwendungsschicht, ihre Driving Adapter; nicht Persistenz-Adapter, Testkit und Komposition, `SPEC-441` Nr. 5)
  außerhalb von `EventWriter` (`SPEC-440` Nr. 6 h)), ein Zugriff auf `PseudonymKeyProvider` oder `PseudonymVault` aus
  einem Lesepfad außerhalb von `ARC-061` innerhalb von `blf-engine` und `blf-security` (`ARCH-NEG-11`), ein Zugriff auf
  diese beiden Ports oder auf `ProcessStepPort` (`ARCH-NEG-20`) ohne ihren Namen (inferierter Typ, weitergereichtes
  Objekt, Typalias oder Unterschnittstelle aus einer Zone) oder in einem gespiegelten Zonenpfad, ein Import eines
  Driving Ports in einem Modul einer registrierten Activity (`ARCH-NEG-19`), ein Import in einer Java-Datei, der allein
  gegen die Rolle hinter einer erlaubten Modulkante verstößt (`HEX-03`), ein ausgeschriebener Name, den ein
  Textmuster oder die Worker-Bindung verbietet, nach einem `/*` oder in der Zeile nach einem `//` in einer mehrzeiligen
  Zeichenkette (`"""`, Kotlin und Java) oder in einer Zeichenkette innerhalb einer Kotlin-Vorlage
  ([Sensor-Beschreibung](../../harness/sensors/architecture-check.md) §Grenze Nr. 13). Der Reviewer sucht diese Regeln
  im Diff. Bei den Audit-Persistenzports hält
  `architecture-check` die expliziten Namen nach Rollenpfad (`ARCH-NEG-29`, `ARCH-NEG-30`). Das Review prüft
  inferierte oder weitergereichte Empfänger, gespiegelte
  Rollenpfade und die erlaubten Methoden. Der zentrale Append-Schreiber nutzt `AuditLog`. Die Aufbewahrung
  nutzt `archive` und `remove`. `removeCheckpoints` gehört allein zum Löschen einer ganzen Mandantenkette.
  Prüfpunkt und Restore nutzen `saveCheckpoint` im spezifizierten Ablauf. Leser halten ihre Lesemethoden,
  die Verdrahtung bindet die Ports (`SPEC-222`, `SPEC-441` Nr. 7, `SPEC-481`, `SPEC-482`). Ein übersehener Verstoß
  löst die erneute Bewertung aus ([ADR-0073](../../docs/plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b)).
- **Beispiel zur verbietenden Zeile** — Für neue oder geänderte Verbote in `tech`, `constructs`, `allowed_imports`,
  `implements`, `forbidden_constructs` und der Allowlist unter `shapes` prüft das Review die Zuordnung nach [ADR-0073](../../docs/plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1.
  Für einen bisher unbelegten, jetzt prüfbaren Fall gehören Spec-Fall, Beispiel für genau diese Zeile und erwarteter
  Befund in denselben Slice. Ein fehlendes Beispiel ist MEDIUM.

**LOW** — *mit Konventions-Anker* (ADR, Hard Rule, Linter-Regel, Eintrag im
Reviewer-Skill): stilistisch unschön ohne semantische Auswirkung, einmalige
Tippfehler, unbenutzte Imports.

- **Commit löst auf `main` nicht auf** — ein Plan, eine Notiz oder ein Report nennt einen Commit, den der Rebase
  ersetzte oder der nur lokal lag (`git merge-base --is-ancestor <hash> origin/main` scheitert); genannt wird ein Hash
  auf `main` oder ein Pfad (AGENTS.md §3.7, „ein auflösbares Feld“). · seit slice-082

- **Kotlin-Zeile über 120 Zeichen** — eine neue oder geänderte Zeile in `src/main` unter `blf/` oder `iam/` ist länger
  als 120 Zeichen (Zeichen, nicht Bytes; Importe zählen). Kein Gate hält die Grenze, bis die Regel `MaxLineLength` nach
  der Annahme von ADR-0076 eingeschaltet ist; bis dahin hält sie das Review. Durchsetzung: Review; Auflösungs-Trigger:
  ADR-0076 `Accepted`. · seit slice-111
  Außerhalb dieses Bereichs (`src/test`, `build-logic`, Skripte, Konfiguration) gilt keine Grenze der Zeilenlänge:
  Eine längere Zeile dort ist kein Befund, auch nicht INFO, und eine Sensor-Beschreibung nennt dafür keine
  Review-Regel. Durchsetzung: Review; Auflösungs-Trigger: eine ADR legt eine Grenze über `src/main` hinaus fest.
  · seit slice-320

- **Worker-Regel ohne Wächter an ihren Rändern** — `forbidden_constructs` (`HEX-03`, `SPEC-279` Nr. 4) prüft einen
  Teilstring und sieht nicht: einen Sternimport des Port-Pakets, einen Port ohne Namen (inferierter Typ), einen
  Port-Namen in einem Unterpaket und einen weiteren Driving Port im Worker; und er trifft fälschlich einen Typ des
  Port-Pakets, dessen Name mit einem Driven-Port-Namen beginnt. Der Reviewer sucht diese Formen im Diff der Pakete
  `adapter.driving` und liest die Listen unter `forbidden_constructs` gegen `SPEC-279` Nr. 1; der Bestand ist
  gelesen und ohne Fund. Durchsetzung: Review; Auflösungs-Trigger: ADR-0073 `Accepted` und ein Träger für `SPEC-279`
  Nr. 4 e) und f) benannt. · seit slice-146

**INFO** — Hinweis ohne erwartete Aktion (z. B. „diese Stelle hat ein passendes
ArchUnit-Pendant, das du nicht kennst").

> **Pflicht beim Ausfüllen (Modul 10 §Übungen):** Die HIGH-Liste muss mindestens
> *zwei* repo-spezifische Regeln nennen, die ein generischer Skill nicht abdeckt.
> Ist der Skill ohne sie, ist er noch nicht scharf genug — dann kommt bei einem
> Lauf auf einem realen Diff keines deiner Repo-HIGHs zur Anwendung.

## Prüfungen im Plan- und Code-Review

- Geschlossene Soll-Mengen stammen aus der führenden Festlegung. Das Review prüft Einträge und Verweise in beiden
  Differenzrichtungen. Ein Fall leitet das Orakel aus der Festlegung oder einem durchgerechneten Zustand ab, bevor
  er den Laufbericht liest. · seit wave-002-ports
- Das Plan-Review ordnet jedem beobachtbaren Teilsatz aus §1 einen Lieferpunkt in §2 zu. Quantoren, Grenzen,
  Ausnahmen und übernommene Befunde gelten in beiden Abschnitten im selben Umfang. · seit wave-002-ports
- Ein nebenläufiger Fall wartet mit begrenzter Frist auf eine beobachtbare Zustandsänderung oder ein Ereignis. Die
  Nachschau zu einem Lastbefund nennt den Aufbau und belegt das Ergebnis unter der beobachteten Last. · seit
  wave-002-ports
- Stellt ein Fall die Uhr und läuft zugleich Code in echter Zeit, bestimmt die verbleibende echte Frist den Ausgang
  nicht: Budget und Schritte der Uhr sind so groß, dass eine verzögerte Antwort den Fall nicht rot färbt. Ausgenommen
  ist der Fall, der den Ablauf erwartet. · seit slice-571 — Durchsetzung: Review; permanent
- Eine gezielte unabhängige Nachschau prüft die fachliche Korrektur eines MEDIUM- oder HIGH-Befunds am korrigierten
  Diff vor der Verifier-Übergabe. Ihr Bericht nennt den Ausgang je Finding. · seit wave-002-ports
- Ändert ein Diff eine Regel dazu, wer eine Verarbeitung ausgelöst hat oder wem sie zugutekommt (Urheber, eigene
  Gunsten), liest das Review jeden Weg, der die Regel nutzt — Antrag, Angebot, Entzug, Relation, später zugestelltes
  Ereignis —, auf Umgehung und auf Aussperrung eines gewöhnlichen Ablaufs; ein Weg ohne Fall oder benannte Grenze ist
  ein Befund. · seit wave-012-teststufen
- Ändert ein Diff einen Satz der Spezifikation oder stützt sich Code auf einen, durchsucht das Review die ganze
  Spezifikation nach jeder Stelle, die dieselbe Festlegung trifft: Kennung (`SPEC-<NNN>` mit Nummer, Fallkennung,
  Fehlercode, Aktion) und Gegenstand (Port, Speicher, Befehl, Attribut, Feld), auch außerhalb des Diffs. Sagen zwei
  Stellen Verschiedenes, ist das ein Befund mit der Klasse „zwei Stellen derselben Festlegung ohne Abgleich“. Der
  Bericht nennt die Suchausdrücke und die gelesenen Stellen. · seit slice-365
- Legt ein Diff in der Spezifikation etwas fest, wozu sie bisher schwieg, liest das Review die Herleitung gegen die
  Stellen, die der Plan nennt (Lastenheft, übrige Spezifikation, angenommene ADR). Fehlt sie, oder begründet sie die
  Festlegung mit dem Stand des Codes oder dem Umbauaufwand, ist das ein Befund mit der Klasse „Festlegung aus dem Code
  hergeleitet“. · seit slice-315 — Durchsetzung: Review; permanent.
- Ruft ein Diff einen Driven Port auf oder ändert er den Fang um einen solchen Aufruf, sucht das Review die
  Aufrufstellen selbst im Code und hält je Stelle und Art der Ausnahme den zugesagten Ausgang gegen Code, Fall und die
  Zuordnung in §3 (`implement-slice` Schritt 18). Eine Lücke zeigt sich an einem von vier Zeichen:
  (1) Der Aufruf oder seine Vorbereitung liegt außerhalb des Fangs, der abbildet.
  (2) Der Fang erfasst eine Art nicht; `RuntimeException` lässt eine `IOException` durch.
  (3) Der Fang erfasst zu viel: Er übernimmt Code oder Stand aus einem anderen Vertrag im selben Block, oder er bildet
  ab, was unverändert weitergehen soll, etwa den Ausfall der Transaktion.
  (4) Fall oder Double zählt jede Ausnahme als die erwartete oder löst sie an einer anderen Stelle aus.
  Der Bericht nennt je Stelle Satz, Ausgang und Fall. Weicht der Code ab oder fehlt ein geschuldeter Fall, ist das ein
  Befund mit der Klasse „Ausnahme des Adapters außerhalb der Abbildung“ (Register
  `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`); legt kein Satz die Folge einer Art fest, ist es eine
  Spec-Lücke. · seit slice-574 — Durchsetzung: Review; permanent.

## Was dieser Skill NICHT macht

- Keine Lösungsvorschläge („schreib das so") — Reviewer kategorisiert,
  Implementer entscheidet.
- Kein Refactoring-Vorschlag, der über den Diff hinausgeht.
- Keine Verifikation gegen DoD — das ist Verifier-Aufgabe (Modul 11).
- Keine Validation gegen reale Bedürfnisse — das ist Validator-Aufgabe.
- **Kein Stil-Polizist:** Formatierung oder Benennung ohne Konventions-Anker ist
  kein Finding.
- **Kein HIGH- oder MEDIUM-Finding ohne Failure-Szenario:** was sich nicht als
  konkretes Versagen erzählen lässt, wird nicht als HIGH oder MEDIUM gemeldet.

Wenn etwas auffällt, das in diese Kategorien gehört: ein INFO-Finding mit Verweis
auf die zuständige Rolle.

## Output-Schema

Jedes Finding:

- `kategorie`: HIGH | MEDIUM | LOW | INFO
- `quelle`: ADR-ID, `LH-*`-ID, Hard-Rule-Name oder „Maintainability"
- `pfad`: Datei · wörtliches, in der Datei eindeutig auffindbares Kurzzitat
  der Stelle als Anker; die Zeile darf als Lesehilfe dazu, ist aber nicht der Anker
- `befund`: 1–2 Sätze, beobachtbar, ohne Lösungsvorschlag
- `verifizierbar`: ja/nein — gibt es einen Gate-Lauf, der es bestätigen würde?
- `klasse`: stabile Kurz-Bezeichnung des Fehlermusters, z. B. „Tie-Break in
  sortierender Operation nicht dokumentiert" — speist den
  Steering-Loop-Zähler (siehe §Pflege)

Zusätzlich am Ende: eine Zeile „geprüft, ohne Befund" pro betrachtetem
Verzeichnis (Negativbefund-Zeile — sonst ist „keine Findings" nicht von „nicht
geprüft" unterscheidbar). Report-Gerüst für den ganzen Lauf:
`.harness/baseline/v7.0.0/templates/docs/reviews/review-report.template.md`, ein Report pro Lauf, Folgeläufe als
neue Datei statt Überschreibung.

## Spec-Review: Prüfung bestehender Spec-Dokumente

· seit wave-009-spec-review. Gilt, sobald ein Review-Slice ein Spec-Review verlangt; es läuft nicht von selbst.

Das Baseline-Regelwerk kennt Plan-, Design- und Code-Review (`modul-10-review-harness.md` §Drei Review-Arten). Ein
Spec-Review prüft dagegen bestehende Dokumente ohne Diff. Die übrigen Abschnitte dieses Leitfadens gelten, soweit dieser
nichts anderes sagt; wo sie „Diff“ sagen, steht hier „Gebiet“, und „vorherige Findings“ sind die Berichte
früherer Gebiete.

**Eingang** statt Diff:
- das Gebiet: die Kennungen aus §Bezug des Review-Slice, je Kennung ihr Text im Lastenheft samt Akzeptanzkriterien;
- die Abschnitte der Spezifikation, die `SPEC-280` diesen Kennungen zuordnet;
- die Stellen der Sicht, die eine dieser Kennungen nennen oder die diese Abschnitte nennen;
- ADRs und Belege (`docs/plan/adr/belege/`) zu diesen Stellen;
- Slices in `open/`, die eine der Kennungen nennen.
Weitere Stellen, auf die diese verweisen, liest der Lauf, soweit eine Prüffrage es verlangt; geprüft werden sie nicht.
Das Gebiet der Qualitätsanforderungen und Randbedingungen umfasst zusätzlich Lastenheft §1, §2, §5 und §6, die
Abschnitte der Spezifikation, die `SPEC-280` keiner Kennung zuordnet, und die Stellen der Sicht, die in kein Gebiet
fallen.

**Fünf Prüffragen** — jede Kennung des Gebiets wird gegen alle fünf gelesen:
1. **Widerspruch:** Sagen Lastenheft, Spezifikation und Sicht, oder zwei Stellen desselben Dokuments, Verschiedenes?
2. **Mehr versprochen als belegt:** Verspricht ein Satz ein Verhalten eines Fremdsystems oder eine Schutzwirkung, die
   ein Beleg widerlegt oder weder Beleg noch Entscheidung trägt?
3. **Keine Zusage im Lastenheft:** Steht dort eine Begründung, ein Szenario, ein Erprobungsstand oder technisches Wie,
   oder steht in einem Spec-Dokument ein Stand statt des Zielbilds?
4. **Prüfbar:** Hat jede Zusage des Lastenhefts und jede kritische Festlegung der Spezifikation ein Akzeptanzkriterium
   oder einen Pflichtfall, der ihr Eintreten und ihr Verbot prüft? Kritisch ist eine Festlegung, deren stiller Ausfall
   ein Recht bestehen lässt, etwas Unerlaubtes erlaubt, Daten preisgibt oder das Audit lückenhaft macht. Der Bericht
   führt die Stellen ohne Prüfung einzeln auf. Ein fehlender Fall wird als Pflichtfall ergänzt; fehlt ein Beleg oder
   eine Entscheidung, nennt ein Slice in `open/` Beleg oder ADR. Die kritischen Festlegungen prüft das Spec-Review ab
   `slice-013`. · seit wave-009-spec-review
5. **Eigener Weg:** Nimmt eine Festlegung der Anwendung den eigenen Weg, ohne dass eine zugesagte Eigenschaft
   (Sicherheit, Audit, Mandantentrennung) das verlangt? Sonst braucht sie einen sicheren Default mit ausdrücklicher
   Abweichung oder einen Port. Das Spec-Review stellt diese Frage ab `slice-013`.

**Vollständige Zuordnung** · seit wave-009-spec-review: Bestimmt eine Regel ihren Gegenstand über eine Liste, eine
Zuordnung, eine Kennungsreihe oder einen Verweis, prüft der Lauf, dass dort jeder Teil steht und der Verweis ankommt.

**Klassifikation** — zusätzlich zu den Ankern oben, soweit sie auf Dokumente passen:
- **HIGH:** zwei Umsetzungen nach verschiedenen Stellen verhielten sich verschieden und eine bräche eine Zusage; ein
  Beleg widerlegt eine Zusage; eine Schutzwirkung fehlt still, etwa ein Entzug gilt als ausgeführt und wirkt nicht, oder
  ist ohne Beleg und Entscheidung zugesagt; Decken-Regel verletzt.
- **MEDIUM:** zwei Lesarten ohne Schutzwirkung; ein sonstiges Verhalten ohne Beleg und Entscheidung zugesagt; eine
  Zusage, die kein Akzeptanzkriterium und kein Pflichtfall prüft; ein Satz im Lastenheft, der keine Zusage ist und die
  Reichweite einer Zusage verunklart; ein Stand statt des Zielbilds in `spec/`.
- **LOW:** Wortlaut ohne Wirkung auf das Verhalten.

**Nicht als HIGH, MEDIUM oder LOW** zählen eine ausdrücklich benannte Grenze und eine Bedrohung, die eine aktive ADR
beim Namen annimmt. Die benannte Grenze steht hinter den HIGH-Kriterien zurück: Hebt sie eine Zusage auf oder lässt sie
eine Schutzwirkung still ausfallen, bleibt es HIGH.

**Schon geführt:** Führt ein Slice in `open/` außerhalb von `wave-009-spec-review` den Gegenstand konkret, behält das
Finding seine Kategorie, nennt den Slice und blockiert den laufenden Review-Slice nicht.

**Budget und Ende** — ein Spec-Review läuft einmal je Gebiet, mit festem Aufwand:
1. Vor dem Start nennt der Review-Slice Größe des Gebiets in Zeilen (Lastenheft-Abschnitte und zugeordnete
   Spec-Abschnitte), Aufwand (8 Agentenminuten je 1.000 Zeilen) und erwarteten Ertrag (1,3 HIGH je 1.000 Zeilen). Ein
   Gebiet über 3.000 Zeilen wird vor dem Start auf mehrere Review-Slices geteilt. · seit wave-009-spec-review
2. Ein Lauf in frischem Kontext, Bericht unter `docs/reviews/<Datum>-slice-<NNN>.md`, je Kennung des Gebiets ein Finding
   oder eine Negativbefund-Zeile. Ungeprüftes nennt der Bericht; einen Folgelauf gibt es nicht.
3. Die Review-Slices einer Welle ändern keine Spec; sie dürfen gleichzeitig laufen, jeder in eigenem Arbeitsbaum,
   solange nichts anderes geändert wird. Ein Korrektur-Slice behebt danach allein die HIGH aller Berichte.
4. Eine **Nachschau** mit eigenem Bericht prüft allein die behobenen Findings. Danach wird nichts mehr korrigiert; was
   offen ist oder neu auffällt, steht im Bericht, ein offenes HIGH führt ein Slice in `open/`. · seit wave-009-spec-review
5. MEDIUM, LOW und INFO bleiben in den Berichten; die Welle-Closure entscheidet, was davon ein Slice wird.
6. Befunde außerhalb des Gebiets behalten ihre Kategorie und stehen im Bericht gesondert mit dem zuständigen Gebiet.
7. Die Closure jedes Slice hält Aufwand und Ertrag gegen die Schätzung fest.

**ADR mit Spec-Entwurf:** Eine ADR geht erst zur Annahme an den Operator, wenn ADR und Spec-Entwurf gemeinsam reviewt
sind. Der Entwurf ist ohne Historie-Zeile committet; die Zeile kommt mit der Annahme. Parallele ADRs desselben Slice
liest das Review gegeneinander, das `Schärft:`-Feld gegen den Diff des Entwurfs. Danach gibt es eine Nachschau.
· seit slice-558 — Durchsetzung: Review; permanent.

## Pflege (Steering-Loop)

Bei dreimaligem Auftreten desselben Findings:

- ist die Kategorie noch richtig? → Klassifikation schärfen
- gibt es einen ADR/`AGENTS.md`-Eintrag, der das verhindert hätte?
  → Folge-ADR oder `AGENTS.md`-Update
- gibt es eine Fitness Function, die das prüfen würde? → Modul 13, Gate hinzufügen

Diese Skill-Datei wird **nicht** überschrieben, sondern versioniert
(ADR-Hard-Rule, Modul 4).
