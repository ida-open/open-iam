# Welle wave-011-testabdeckung: Testabdeckung

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein Meilenstein-Bezug.

**Verantwortlich:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Welle misst die Tests an zwei Größen und schließt die Lücken, die beide zeigen. **Abdeckung der Festlegungen:** Jede
Festlegung aus Lastenheft und Spezifikation, die ein Test nachweisen kann, hat einen bestandenen Test, der sie nennt;
Form, Erzeuger und Matrix entscheidet und baut
[slice-342](open/slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md). **Zeilenabdeckung:** Jedes Modul mit
Hauptcode außer den Testkits (`blf-testing`, `open-iam-testing`) erreicht das Ziel von 80 % der Zeilen nach `SPEC-538`
an dem Ort, den die Folge-ADR aus [slice-328](in-progress/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) festlegt,
und seine Untergrenze in `make coverage-check` ist nach
[ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 auf den erreichten Stand
angehoben; `make coverage-check` bleibt mit Stempeln in `make gates`. Die Fälle prüfen Zusagen aus Lastenheft und
Spezifikation; ein Modul, dessen ungedeckte Zeilen keine Zusage tragen, bleibt mit benannter Spec-Lücke darunter, statt
Fälle ohne Prüfung zu bekommen.

Der Bericht von [slice-327](in-progress/slice-327-abdeckung-durch-die-durchstiche-messen.md) (Stand `0999b2e7d`, bis zu
dessen Closure allein auf dem Zweig `slice-327`) zeigt: Rechnet man Durchstiche und `make test` zusammen, liegt jedes
Modul mit Hauptcode über 80 % der Zeilen außer `open-iam-api` (71,9 %). Ausgeführt heißt nicht geprüft; deshalb
entscheidet die Welle beide Messgrößen, bevor sie Fälle schreibt.

Stand der Messung allein durch `make test` am 2026-12-10 (`2352b6a44`), Zeilen: `blf-policy` 15,1 %, `blf-security`
29,1 %, `blf-engine` 64,2 %, `blf-process` 67,6 %, `blf-catalog` 77,6 %, `blf-model` 78,2 %, `open-iam-identity` 9,6 %,
`open-iam-access` 59,3 %, `open-iam-api` 71,7 %, `open-iam-domain` 73,6 %, `blf-persistence-postgresql` 23,2 %,
`blf-archive-postgresql` 0 %, `referenzanwendung` 19,0 %; alle übrigen Module liegen über 80 %.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- [slice-320](done/slice-320-testabdeckung-als-gate-festlegen.md) liegt in `done/`: `make coverage-check` steht in
  `make gates`, die Untergrenzen der Einführung stehen in `SPEC-539`.
- [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
  [ADR-0100](../adr/0100-jacoco-artefakte-allein-agent-und-core.md) stehen auf `Accepted`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- Jedes Modul aus §1 erreicht das Zeilenziel nach `SPEC-538` an dem Ort, den die Folge-ADR aus slice-328 festlegt,
  ausgenommen Module mit benannter Spec-Lücke; jede Untergrenze in `SPEC-539` ist nach
  [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 auf dem Closure-Stand
  angehoben.
- Die Matrix der Festlegungen aus slice-342 ist auf dem Closure-Stand erzeugt; jede Festlegung ohne Nachweis hat einen
  bestandenen Test oder ist als Spec-Lücke oder als Festlegung, die ein Gate nachweist, benannt.
- `make gates` ist auf `main` grün; die Durchstiche laufen auf dem Stand grün, der die letzte Untergrenze anhebt.
- Trigger-Audit mit gemessenen Werten: [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (`make gates` im
  Mittel der Welle über 60 s; Einzelwert der Einführung rund 65 s, aus der Closure von `slice-320`),
  [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (`make coverage-check` über 15 s,
  Messdateien über 5 MB) und die ADRs aus slice-328 und slice-342.
- Closure-Notiz in `wave-011-testabdeckung-results.md`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung verweist auf die Slice-Datei in ihrem Lifecycle-Verzeichnis.
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Module | Bezug |
|---|---|---|---|
| [slice-327](in-progress/slice-327-abdeckung-durch-die-durchstiche-messen.md) | Abdeckung durch die Durchstiche messen | Messlauf der Durchstiche (`build-logic`, `tools/repo/`) | [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0100](../adr/0100-jacoco-artefakte-allein-agent-und-core.md), [ADR-0071](../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [slice-328](in-progress/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) | Abdeckungsziel mit Durchstichen entscheiden | Folge-ADR, Spezifikation, Messlauf der Durchstiche (Architect) | [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0071](../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [slice-342](open/slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md) | Abdeckung der Festlegungen durch Tests belegen | ADR, Spezifikation, Erzeuger der Matrix, Tags im Bestand | [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0094](../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) |
| [slice-329](open/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) | Abdeckungslücken in Katalog, Modell und IAM-Ports schließen | `blf-catalog`, `blf-model`, `open-iam-api`, `open-iam-domain` | [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |
| [slice-330](open/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) | Laden und Auswerten des Berechtigungsmodells belegen | `blf-policy` | [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-331](open/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md) | Rechtewächter und Änderungsvergleich der Policy belegen | `blf-policy` | [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-40](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) |
| [slice-332](open/slice-332-betreiberbindung-auditpruefung-und-schluesselbestand-belegen.md) | Betreiberbindung, Auditprüfung und Schlüsselbestand belegen | `blf-security` | [LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) |
| [slice-333](open/slice-333-identitaeten-und-zugriffssicht-belegen.md) | Identitäten und Zugriffssicht belegen | `open-iam-identity`, `open-iam-access` | [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-47](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [LH-FA-49](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten), [LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) |
| [slice-334](open/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md) | Objektbefehle und Rechteprüfung der Engine belegen | `blf-engine` | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) |
| [slice-335](open/slice-335-neuberechnung-der-engine-belegen.md) | Neuberechnung der Engine belegen | `blf-engine` | [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| [slice-336](open/slice-336-nachrichteneingang-der-engine-belegen.md) | Nachrichteneingang der Engine belegen | `blf-engine` | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| [slice-337](open/slice-337-prozesskern-belegen.md) | Prozesskern belegen | `blf-process`, `blf-engine` | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-QA-22](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), [LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| [slice-338](open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md) | Objekt- und Befehlsspeicher der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-QA-34](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-339](open/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md) | Neuberechnung und Zähler der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| [slice-340](open/slice-340-ausgang-audit-und-tresor-der-postgresql-persistenz-abdecken.md) | Ausgang, Audit und Tresor der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-341](open/slice-341-archiv-und-referenzanwendung-abdecken.md) | Archiv und Referenzanwendung abdecken | `blf-archive-postgresql`, `referenzanwendung` | [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-QA-34](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) |

Die Liefer-Punkte stehen in §2 jedes Plans, höchstens drei je Slice. Das Anheben der Untergrenzen und die gezielten
Mutationsproben sind Closure-Pflichten jedes Slice, keine Liefer-Punkte.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Reihenfolge: `slice-327` zuerst, weil er die Folgepflicht aus `slice-320` und die Datengrundlage von `slice-328` ist.
  Dann `slice-328` (Zeilenabdeckung) und `slice-342` (Abdeckung der Festlegungen), nacheinander nach dem WIP-Limit
  unten, in beliebiger Folge. Danach die Fall-Slices `slice-329` bis `slice-341`.
- `slice-329` bis `slice-341` beginnen erst, wenn die ADRs aus `slice-328` und `slice-342` `Accepted` sind. Danach
  schneidet der Planner sie neu: Ausgang sind die Festlegungen ohne Nachweis aus der Matrix von `slice-342`, ergänzt um
  die Module unter dem Zeilenziel nach der Bezugsgröße aus `slice-328`; Grundlage des Schnitts ist der erste Bericht
  beider Messgrößen. Der Neuschnitt steht im Drift-Log der Roadmap. Bis dahin gelten Schnitt und Reihenfolge der
  Fall-Slices als vorläufig.
- Je Zeitpunkt hält höchstens ein Slice dieser Welle `in-progress/`: Jeder schreibt dieselbe Zeile in
  `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`, zwei parallele Läufe kollidierten dort.
- Läuft neben `wave-004-kern`. Ein Slice dieser Welle startet nicht, solange ein Slice aus `wave-004-kern`, der dieselbe
  Komponente ändert, in `in-progress/` liegt; jeder Plan nennt diese Slices in §4. Umgekehrt halten die angehobenen
  Untergrenzen jeden späteren Slice aus `wave-004-kern` und `wave-005-iam`: Wer Code eines Moduls ändert, bringt die
  Fälle mit, die die Untergrenze halten.
- Blockiert: keine Welle. Wird blockiert von: keiner Welle; der Trigger in §2 ist ein Slice.
- Register-Sichtung (2026-12-10): `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — Module mit Tests in
  einem anderen Modul (`blf-model`, `open-iam-access-types`) messen über die Vereinigung aller Einheiten;
  `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Module bekommen ihre Entscheidung vor den
  Fällen (`slice-328`, `slice-342`); `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — kein Plan hat
  mehr als drei Liefer-Punkte, die Matrix der Festlegungen ist darum ein eigener Slice;
  `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 7×; Ausgang steht aus, nicht Gegenstand dieser Welle)
  — wer in einem Slice dieser Welle eine solche Lücke findet, zählt sie dort.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Kein neues Verhalten und kein Umbau des Hauptcodes — die Welle liefert Fälle; eine Naht über Sichtbarkeit oder
  Konstruktor hinaus ist ein eigener Slice.
- Keine Fälle zur Vorschau berechneter Werte in `blf-engine` — `slice-326` aus `wave-004-kern` legt ihren Vertrag fest;
  ihre Fälle bringt der Slice mit, der ihn baut.
- Keine Fälle zu `EngineJfr`, `EngineMessmarken` und den Messklassen der Persistenz und der Referenzanwendung, außer die
  Folge-ADR aus `slice-328` verlangt sie — sie tragen die Messung von `make skalierungsmessung`.
- Kein Ziel für Zweige und kein Mutationslauf als Gate —
  [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und Alternative D; die
  Mutationsproben der Slices sind gezielt und von Hand.
- Keine Senkung eines Ziels und keine weitere Ausnahme neben den Testkits — beides braucht eine ADR (`AGENTS.md` §3.6,
  [ADR-0099](../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 8).
- Keine Module, die erst entstehen — sie bekommen ihre Untergrenze mit dem Slice, der sie anlegt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: `wave-011-testabdeckung-results.md` entsteht bei der Closure in `done/`.

Zähler: ../observations/README.md (Ruheort-Pfad).
