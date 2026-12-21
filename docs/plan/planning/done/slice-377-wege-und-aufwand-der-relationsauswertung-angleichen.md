# Slice slice-377: Wege, Aufwand und Ansatz eines Schritts der Relationsauswertung angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-385` Nr. 6, Nr. 8 c) und Nr. 9 · `SPEC-387` Nr. 9 b) (4).

**Verantwortlich:** Codex (Implementer), Zweig slice-377.

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Bei `NEW` beginnt die Kette nach `SPEC-385` Nr. 8 c) mit jeder vorgeschlagenen Beziehung, die einen Anfang
der Kette bildet. Ist der erste Schritt `ZERO_OR_MORE`, ist das auch eine Beziehung der Art des nächsten Schritts.
Den Aufwand legt `SPEC-385` Nr. 6 fest (slice-558 §3, F36 und F37): Er zählt jede Beziehung, die die Auswertung
liest und gegen einen Schritt hält, im Durchlauf ohne die ruhenden (Nr. 9) auch die übersprungene ruhende. Der
isolierte Graphfall zu V05 ist in §3 belegt.
Bei `NEW` zählt je Verbot mit `path` jede vorgeschlagene Beziehung der Anfrage einmal, auch eine, mit der die
Kette nicht beginnen kann. Dazu liest der Ansatz eines Schritts
(`path[i].relation` einer Regel) im Modellbericht nach `SPEC-387` Nr. 9 b) (4) den Typ am Beginn, die Schritte davor und
`direction` des eigenen Schritts, nicht `repeat` und kein anderes Feld (slice-558 §3, F42; Abweichung und Festlegung
in [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) §1). Der Slice gleicht Code und
Fälle in `blf-policy` an.

**Übernimmt:** [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) — Zusammenlegung vom
2026-12-19 bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)): Beide ändern `ModelRelations`, den
Weg einer Regel. Die geänderten Dateien stehen in §3.

Herkunft: [slice-330](../done/wave-011-testabdeckung/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md)
§6 (Verifikation r6, Auflage A-2). Die dort genannten Gegenproben betreffen den Anfang nach einem optionalen Schritt,
den Aufwand ruhender Beziehungen und die Buchung der vorgeschlagenen Beziehungen.

**Zustandsraum:** Der erste Schritt mit `ONCE`, `ONE_OR_MORE` und `ZERO_OR_MORE`, je mit einer vorgeschlagenen
Beziehung der Art des ersten Schritts, der Art des nächsten Schritts und einer anderen Art. Für den Aufwand die
Beziehung aktiv oder ruhend im Durchlauf mit und ohne die ruhenden, und die vorgeschlagene Beziehung als Anfang oder
nicht. Je Zelle der Aufwand an der Grenze um eins.

**Bündelung:** Abweichung und Lücken liegen in `ModelPath` und `ModelRelations` unter `SPEC-385` Nr. 6 und Nr. 8 c).
Die Angleichung des Anfangs ändert genau die Menge, die V06 zählt; deshalb gehen beide in einen Diff.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Tiefe auf dem kürzesten Weg und ihrer Schranke — slice-330 belegt sie (`SPEC-385` Nr. 5).
- Keine Änderung an der Bedeutung ruhender Beziehungen (Nr. 9) — allein ihr Aufwand nach Nr. 6 ist Gegenstand.
- Keine Änderung an Lastenheft und Spezifikation — `SPEC-385` Nr. 6 und Nr. 8 c) sind festgelegt.
- Keine Relationsfrage ohne Ziel —
  [slice-375](../done/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md),
  der den Gegenstand von
  [slice-378](../done/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) übernommen hat.
- Keine Fälle für Nachbarfelder anderer Einträge oder Felder — die belegt
  [slice-433](../done/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md); der Schritt selbst ist
  dort Ausnahme 2, die Schritte dahinter sind dort Nachbarn und bleiben es.
- Keine Änderung der Reihenfolge der Prüfungen nach `SPEC-387` Nr. 10 c) — sie hängt nicht am Ansatz.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Anfang der Kette: Fälle in `ModelPathDecisionTest` je Zelle der Matrix zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
      nach `SPEC-385` Nr. 8 c), mit `ALLOW` und `DENY`; die Probe aus slice-330 §6 entscheidet nach Nr. 8 c). Der Code
      folgt.
- [x] Aufwand nach `SPEC-385` Nr. 6 und 9: Für jede Zelle der Aufwandsmatrix in §3 ist das Grenzpaar
      mit den dort festgelegten Ergebnissen geprüft. Die unabhängige Verifikation bestätigt am Lieferartefakt die
      Buchungsinvariante aus §3 für jede einzeln geprüfte gespeicherte Beziehung und je
      ausgewertetem Verbotsweg für jedes Vorschlagsvorkommen. Die Zuordnung gilt für den jeweiligen Durchlauf bis
      einschließlich des grenzüberschreitenden Schritts. Die Belege zu beiden Port-Grenzpaaren und den beiden
      isolierten Graphfällen sind nach §3 getrennt zugeordnet. Jede der beiden benannten Graphprüfungen läuft in
      einem eigenen,
      kontrollierten Arbeitsbaum des bezeichneten Stands nach `AGENTS.md` §6. Belegt sind der Diff der jeweiligen
      Testkopie und die beobachtete Abweichung im zugeordneten Fall auf JDK 21 und 25.
- [x] Ansatz eines Schritts: Hauptcode (`ModelRelations`) und Fälle stimmen mit `SPEC-387` Nr. 9 b) (4) überein; je
      Feld des eigenen Schritts (`direction`, `repeat`, unbekanntes Feld) belegt ein Fall, ob der Ansatz es liest: ein
      Fall mit Wert am Ansatz und Verstoß am Feld; jede Mutation „der Ansatz hängt vom Feld ab“ bzw. „der Ansatz hängt
      nicht vom Feld ab“ wird in einem eigenen Arbeitsbaum rot gesehen. Die Fälle gehören in die Zellen R16 und R19 der
      Matrix von slice-433.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-385` Nr. 6 und Nr. 8 c)) | read | Constraint; festgelegt in slice-558 (F36, F37) |
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4)) | read | Constraint; festgelegt in slice-558 (F42) |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPath.kt` | update | Anfang der Kette und Aufwand |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelRelations.kt` | update | Anfang der Kette, Aufwand; der Ansatz liest `direction`, nicht den ganzen Schritt |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelPathDecisionTest.kt` | update | Fälle je Zelle der Matrix zu Anfang und Aufwand |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelRuleReadingTest.kt` | update | R16 und R19 für Richtung, Wiederholung und unbekanntes Feld desselben Schritts |
| `harness/README.md`, `harness/sensors/test.md` | update | Vertrag der Unit-Fälle für Relationswege und Modellprüfung |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

### Startabgleich und Orakel

Starttrigger auf `main` (`8e5bc0f8a`) erfüllt: slice-375 liegt in `done/` und unter `in-progress/` liegt kein
Slice mit Änderungen an `blf-policy`.
`ModelPath.matchesProposed` bucht jeden Vorschlag und ermittelt seine möglichen Anfangspositionen.
Die bidirektionale Suche verfolgt die verbleibenden Schritte gemeinsam. `neighbors` bucht jede gelesene Beziehung.
`ModelRelations` prüft den Ansatz mit den getrennt gelesenen Werten der Relation und Richtung. Die vorhandene
Feldprüfung in `ModelPackageReader` stellt die Werte bereit, die Berichts-Fixtures die erwarteten Fehlerlisten.

**Anfang bei NEW (SPEC-385 Nr. 8 c)).** Aufbau in `DecisionFixture`: Dokument als neue Ressource, eine Erlaubnis
`object.create` ohne Weg, ein Verbot mit Weg. Der Weg besteht aus `document_parent` (Dokument → Dokument, Wiederholung
der Tabellenzeile) und `document_editor` (Dokument → Identität, einmal), beide vorwärts. In der Sicht ist das
Elterndokument über `document_editor` mit der anfragenden Identität verbunden. Je Spalte genau ein Vorschlag.

| Erster Schritt | parent zum Elterndokument | editor direkt zur Identität | document_unit zur Einheit |
|---|---|---|---|
| ONCE | DENY | ALLOW | ALLOW |
| ONE_OR_MORE | DENY | ALLOW | ALLOW |
| ZERO_OR_MORE | DENY | DENY | ALLOW |

Die letzte Zeile prüft beide zulässigen Anfänge. Ein Weg ohne erreichbare Identität trifft auch mit passender Art
nicht. Eine Erlaubnis mit demselben Weg als einzige Regel ergibt bei NEW für alle drei Arten der Wiederholung DENY.
Bei mehreren aufeinanderfolgenden optionalen Schritten muss auch der erste konsumierende Schritt hinter dem
überspringbaren Präfix beginnen können. Ein rückwärts gerichteter optionaler Schritt lässt null Kanten zu;
eine ausgehende vorgeschlagene Beziehung kann einen rückwärts gerichteten Pflichtschritt nicht erfüllen.
Gegenproben: nur ersten Anfang zulassen, einen Pflichtschritt überspringen, Treffer allein aus der Art ableiten.

**Aufwand (SPEC-385 Nr. 6 und 9).** Grenze 10000 einschließlich. Eine zutreffende Erlaubnis mit
`containsItem(call.permissions, "p0")` kostet drei Knoten plus die Zahl der Einträge. Für die Zählprobe zu NEW
nutzt der Test eine leere Relationsmenge in der Sicht. `DecisionFixture.state()` führt die aktive Identität als Objekt
vom Typ `identity`, wie `ModelRules.inputs` es verlangt. Der restliche Weg liest keine gespeicherte Beziehung.
Jede der neun Zellen oben bekommt bei einem Vorschlag und einem Verbotsweg 9996 und 9997 Einträge: 10000 liefert
die fachliche Entscheidung für diesen Zählaufbau, 10001 liefert `FAILED/POLICY_LIMIT_EXCEEDED`.
Bei leerer Sicht trifft nur der direkt zur Identität führende editor nach dem übersprungenen Schritt.
Die Rechnung je Durchlauf lautet `3 + Zahl der Einträge + Zahl der Vorschläge × Zahl der geprüften Verbotswege`.
Im Zählaufbau kommen keine weiteren Ausdrucksknoten oder gelesenen Beziehungen hinzu.
Zusatzkontrollen:

| Eingabe | Genaue Erwartung und Gegenprobe |
|---|---|
| Ein nicht passender Vorschlag, zwei Verbote mit Weg | Je Verbot eine Buchung: 9995 Einträge ergeben 10000 und ALLOW, 9996 ergeben 10001 und den Grenzfehler. Der Portfall prüft das Grenzpaar für zwei Verbotswege. |
| Zwei Vorschläge, ein Verbotsweg mit überspringbarem Präfix | Je Vorschlag genau eine Buchung, auch bei mehreren möglichen Anfangspositionen. Die leere Sicht lässt zusätzliche gespeicherte Kantenkosten entfallen. 9995 und 9996 Einträge trennen 10000 von 10001. |
| Rückwärts gerichteter Pflichtanfang mit typgültigem Weg, ausgehender Vorschlag | Kein Treffer, eine Buchung. Der Portfall prüft das Grenzpaar auch für diesen Anfang. |
| Ein gespeicherter `document_editor` direkt zur Identität | Je eine gelesene Beziehung im einzelnen Durchlauf. Aktiv: Treffer mit und ohne die ruhenden. Ruhend: Treffer mit den ruhenden, ohne sie kein Treffer. In allen vier Zellen zählt die Kante eins, auch die übersprungene (V05). |

Die letzte Zeile prüft zusätzlich isoliert den Durchlauf: `ModelPath` mit der jeweiligen Einstellung und einer
zählenden `effort`-Funktion erhält das Budget vor dem Lesen auf 9999 bzw. 10000. Genau eine Buchung beendet den
ersten Fall am Limit, den zweiten über dem Limit. Der isolierte Graphfall zeigte für V05 die unten belegte
Zähldifferenz.
Bei Grenzfehler im ersten Durchlauf entfällt der zweite. Die bestehenden Portfälle „ruhende Beziehung im Verbot
verweigert“,
„ruhende Beziehung allein erlaubt nicht“ und „ruhende Beziehung ohne Wirkung laesst ALLOW und Grenzen gelten je
Durchlauf“ prüfen die gemeinsame Entscheidung und die erwarteten Grenzausgänge. Der Portfall „Aufwand bis 10000
erlaubt und darueber Grenze“ prüft den Ausgang an der produktiven Schranke. Für vorgeschlagene Beziehungen ist F37
maßgeblich: „alle buchen“
ist der Sollzustand. Die Gegenprobe an der Graphkopie für mögliche Anfänge ist unten mit ihrem Istwert belegt.

**Ansatz im Bericht (SPEC-387 Nr. 9 b) (4)).** Für R19 ab dem Ressourcentyp und R16 ab dem Zieltyp jeweils eine
registrierte, im Profil zulässige Relation mit zum Starttyp unpassendem Ende wählen; als Positivkontrolle den
richtigen Ansatz mit passendem Endtyp bzw. passendem Folgeweg verwenden. Jeweils die ganze sortierte Liste der
Feldverstöße vergleichen. In der Tabelle bezeichnen die Namen die Felder des eigenen Schritts. Die Fälle isolieren
den Ansatz von der eigenständigen Prüfung, ob eine Relation bekannt und zulässig ist.

| Eingabe am eigenen Schritt | Erwartung bei sonst falschem Ansatz | Gegenprobe |
|---|---|---|
| Gültige Richtung bei gültigem Rest | Verstoß an `relation`; die Gegenrichtung einer asymmetrischen Relation ändert das Anfangsende | Richtung ignorieren oder beide Enden vertauschen |
| Ungültige Richtung | Verstoß an `direction`; für die bekannte Relation entfällt der Ansatz | fehlende Richtung durch FORWARD ersetzen |
| Ungültiges `repeat`, gültige Richtung | Verstöße an `relation` und `repeat` | Ansatz verlangt gültiges `repeat` |
| Zusätzliches unbekanntes Feld, gültige Richtung | Verstöße an `relation` und am unbekannten Feld | Ansatz verlangt einen vollständig gültigen Schritt |
| Ungültiges `repeat` und unbekanntes Feld | Drei Verstöße insgesamt (`relation`, `repeat`, Zusatzfeld) | Einer der Nachbarn unterdrückt die Ansatzprüfung |
| Unbekannte Relation und ungültige Richtung | Beide Feldverstöße; die Prüfung auf bekannte Relation liest `direction` nicht | Relationsprüfung erst nach gültiger Richtung |

Ist der Starttyp unbestimmt oder ein voriger Schritt fehlerhaft, entfällt die von ihm abhängige Ansatzprüfung.
Am Ende eines fehlerhaften Schritts entfällt auch die von allen Schritten abhängige Endprüfung. R16/R19, „Schritt
liest die Schritte davor“ und „Ende bei identity liest alle Schritte“ tragen diese Gegenkontrollen.

**Satztabelle.**

| Festlegung | Fall oder Abgrenzung |
|---|---|
| SPEC-385 Nr. 6: je Entscheidung und Regel, jede gelesene Beziehung auch ohne Folgen; Vorschläge einmal je Verbot | Aufwandsmatrix, Grenzpaar je Zeile, zwei Verbote; gespeicherte Kante in jedem Durchlauf |
| Nr. 6: Ausdrucksknoten, Sammlungsaufwand, Wertgröße, Fehler der Auswertung, ungültiger Stand, Datenhaltung und Frist | Bestehende Grenzen und Fehlerwege bleiben; der Slice ändert allein die Beziehungsbuchung. `ModelPathDecisionTest` prüft Knoten, Elemente, Wertgröße und fehlerhafte Auskunft der Sicht, `TenantModelPolicyTest` den Stand. |
| Nr. 8 c): Erlaubnis und Verbot mit Weg | Anfangsmatrix mit Gegenprobe alleiniger Erlaubnis; vorgeschlagene Werte und geschützte Eingaben bleiben durch „NEW mit geschuetztem Vorschlag kennt das Dasein und nicht den Wert“ in `ModelDecisionTest` getrennt belegt. |
| Nr. 9: getrennte Durchläufe und deren gemeinsame Entscheidung | Matrix aktiver/ruhender Kante, getrenntes Budget und die drei genannten Portfälle. Die Stellung über Rolleninhaber und Reviewer ist eine bestehende Anwendung der Regel, außerhalb der Änderung am Beziehungsweg. |
| SPEC-387 Nr. 9 b) (4): Relation bekannt, richtiger Ansatz, Ende bei Identität | Berichtsmatrix und Gegenkontrollen zu R16/R19; Reihenfolge aus Nr. 10 c) bleibt das Orakel von `assertReadings`. |

- Umfang der Zusammenlegung (2026-12-19): sieben Dateien, 38 Fälle im Bestand; gemessen mit

  ```bash
  git ls-files blf/core/blf-policy | grep -cE '/(ModelPackageReader|ModelPath|ModelRelations)\.kt$|/(ModelNeighbors|ModelPathDecisionTest|ModelReadings|ModelRuleReadingTest)\.kt$'
  ```
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Gegenstand, Liefer-Punkte und Abgrenzung
  entsprechen dem Zuschnitt in §1.
- **Planänderung 2026-12-19** (Planner): Die Festlegung aus slice-558 (F36, F37) ist eingearbeitet; der Liefer-Punkt
  „Festlegung“ entfällt. V06 bucht jede vorgeschlagene Beziehung und ist damit das Soll; rot wird die Mutation, die
  allein die Art eines möglichen Anfangs bucht.

### Prüfbelege der Implementierung

Auf dem Lieferstand `b5b1b9b1b` bestanden die JVM-Tests unter JDK 21 und 25. `make contract-test` meldete
589 bestandene Ausführungen. `make integration-test` bestätigte fünf Einheiten, `make gates` endete mit Exit 0.
`make spec-abdeckung` meldete 2822 Fälle mit Kennung und null Formbefunde. Die gerenderte Matrix unterscheidet den
Unit-Nachweis vom Vertragslauf und von den Integrationsstempeln.

Die Gegenproben liefen je Änderung in einer getrennten Kopie dieses Stands. Jede Zeile nennt den beobachteten
Unterschied zum Soll. Die beiden Zählproben benutzen eine Kopie der Graphklasse im Testquellsatz, die ausschließlich
der jeweilige Graph-Test aufruft. Die Vergleiche an den Modellberichten ändern jeweils die Fehlerliste des Modelllesers.

| Gegenprobe | Fall und beobachtetes Ergebnis |
|---|---|
| Ein unzulässiges `repeat` beendet die Ansatzprüfung. | „Ansatz eines Schritts liest die Richtung auch neben anderen Feldverstoessen“ meldet am Regelpfad nur `repeat`. Erwartet sind `relation` und `repeat`. |
| Ein unbekanntes Feld beendet die Ansatzprüfung. | Derselbe Fall meldet nur `x`. Erwartet sind `relation` und `x`. |
| Die ungültige Richtung erzeugt zusätzlich einen Ansatzverstoß. | Derselbe Fall meldet `direction` und `relation`. Erwartet ist `direction`. |
| Eine gelesene ruhende Kante wird im Durchlauf ohne ruhende Kanten nicht gezählt (V05). | „eine gelesene Beziehung kostet auch beim Ueberspringen einen Schritt“ misst 9999 statt 10000. |
| Nur Vorschläge einer möglichen Anfangsart werden gezählt. | „Aufwand je Vorschlag beim Beginn einer Kette“ misst einen Schritt statt drei. |

Jede der fünf Änderungen ließ die genannte Assertion auf beiden JDKs fehlschlagen. Auf dem unmodifizierten Stand
bestanden dieselben Fälle. Der erste Graphfall „Vorschlag erreicht die Identitaet hinter einem optionalen ersten
Schritt“ war vor der Korrektur ebenfalls auf beiden JDKs rot. Das Budgetpaar am Policy-Port ermittelt den Ausgang
bei genau 10000 und 10001 Schritten.

**Nacharbeit aus dem Review.** „spaeterer Anfang erreicht das Ziel bei Erweiterung von links“ trennt drei Fälle:
Der frühe Anfang bleibt ohne Anschluss. Der spätere endet direkt am Ziel, benötigt eine gespeicherte Folgekante
oder hat keinen Anschluss. Die aufgezeichnete Leseseite und der gelesene Startknoten belegen bei jedem
Wiederholungsmaß, ob die Vorwärtssuche den späteren Knoten erneut erweitert. Der Portfall „eine einzelne Erlaubnis
mit Weg gilt bei NEW fuer kein Wiederholungsmass“ prüft den verbundenen Weg mit allen drei Wiederholungsmaßen.

**Nacharbeit aus der Verifikation.** „erreichbare Schrittpositionen als Anfang des neuen Wegs“ prüft mit
gespeicherter Editorverbindung jede der neun Zellen der Anfangsmatrix auch am Policy-Port. Im Lieferstand auf
Basis von `ff91ed37f` mit der erweiterten `ModelPathDecisionTest.kt` bestehen auf JDK 21 und 25 jeweils alle
29 Fälle der Klasse. Beide JDKs führen auch alle 18 Fälle von `ModelRuleReadingTest` erfolgreich aus.
Der Vertragslauf meldet 589 erfolgreiche Ausführungen, der Integrationslauf fünf bestandene Einheiten und
die Matrix 2835 Fälle mit Kennung bei null Formbefunden.

In einer getrennten Kopie desselben Hauptcodes verlangte der Modellleser für `REVERSE` zusätzlich, dass der
Starttyp zum anderen Ende der Relation passt. Im Fall „Ansatz eines Schritts liest die Richtung auch neben
anderen Feldverstoessen“ melden beide JDKs für einen gültigen Zielpfad über `identity_unit` einen zusätzlichen
Verstoß an `target.path[0].relation`. Erwartet ist eine leere Fehlerliste. Die Vergleichsprobe betrifft den
gemeinsamen Leser von Regel- und Zielpfaden. Der protokollierte Fehler liegt am Zielpfad.

Der Einzelnachweis zu den Aufwandsbedingungen ist in
[Verifikationsbefund V-2](../../../reviews/2026-12-20-slice-377-verifikation.md#lieferpunkte-und-findings) beschrieben.

Die [Nachverifikation](../../../reviews/2026-12-20-slice-377-nachverifikation.md) bestätigt V-1.
Der [Richtungsnachweis](../../../reviews/2026-12-20-slice-377-richtungsnachweis.md) bestätigt V-3.
Der Test sammelt die Ergebnisse für Regel- und Zielpfad einzeln. Bei richtungsunabhängiger Prüfung beider
Relationsenden melden beide JDKs für beide gültigen Pfade je einen unerwarteten Relationsverstoß.
Der Einzelnachweis zur Aufwandszählung (V-2) bleibt offen. Nach Übernahme des Hauptzweigs `98d91439a`
bestanden `make test`, die 589 Vertragsausführungen, fünf Integrationseinheiten und `make gates`.
`make spec-abdeckung` meldete 2837 Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null Formbefunde.

**Aufwandsbuchung im übersetzten Policy-Modul.** Geprüft wurde die JAR des Lieferstands
`182f7f091` auf Basis des Hauptzweigs `98d91439a`. Die fünf gelesenen Klassendateien stimmen byteweise
mit dem Kotlin-Kompilat unter `blf/core/blf-policy/build/classes/kotlin/main` überein. Das Abnahmelog führt
Kompilierung und JAR als `UP-TO-DATE`. Die Kontrolle lässt sich im Buildverzeichnis des Moduls mit
`javap` aus JDK 21.0.13.1 wiederholen:

```bash
pkg=io.github.pt9912.openiam.blf.policy
sha256sum libs/blf-policy.jar
for cls in TenantModelPolicy ModelRules ModelEvaluation ModelPath 'ModelPath$neighbors$1'; do
    javap -p -c -classpath libs/blf-policy.jar "$pkg.$cls"
done
javap -p -v -classpath libs/blf-policy.jar "$pkg.ModelEvaluation"
```

Die geprüfte JAR hat SHA-256 `30b9b668dc4a1bf0ec62788481c577216e464fd06304ff6cf35a49670b4402a3`.
`TenantModelPolicy.decide` erreicht über `decideForAuthorization`, `decideFromActive` und `evaluate` den
Einstieg `ModelRules.decide`. Dieser erzeugt je Durchlauf eine eigene `ModelEvaluation`. Deren Konstruktor
bindet bei Bytecode-Offset 82 die Instanz an den Callback des Graphen. Bootstrap 0 benennt
`graph$lambda$0`, der über `step$default` das Instanzfeld `effort` um eins erhöht.
`step` lässt 10000 zu und wirft darüber `PolicyLimitExceeded`.

- Für eine gespeicherte Beziehung ruft `ModelPath$neighbors$1.invokeSuspend` nach `Iterator.next` (107)
  den Callback auf (124). Erst danach liest die Schleife `dormant` (132) und prüft `includeDormant` (150).
- Für einen Vorschlag ruft `ModelPath.matchesProposed` nach `Iterator.next` (67) den Callback auf (88).
  Die Relationsart (96) und die Eignung als Anfang (Gruppenzugriff bei 251, Richtung ab 263) folgen.
  Auch der Rücksprung zum Aufrufer bei leerer Anfangsmenge (437) liegt hinter der Buchung.

Die vorhandenen XML-Berichte von `ModelPathDecisionTest` auf JDK 21 und 25 führen die gemischte aktive/ruhende
Beziehung und die Vorschlagsmatrix am Port jeweils als bestanden. Der Abnahmelauf übernahm beide PASS-Stempel.
Die statische Prüfung belegt die Aufrufreihenfolge. Eine Zuordnung von Element, Regel, Durchlauf und Budgetstand
zu einzelnen Laufereignissen fehlt. Die Verifikation nach der ursprünglichen Fassung von §2 führt die Rotläufe je
geändertem
Bedingungsglied im Lieferpfad unter V-2 als offen.
Die [Verifikation des Lieferbelegs](../../../reviews/2026-12-20-slice-377-lieferbeleg-verifikation.md)
ordnet die beiden Portmethoden den JDK-Läufen zu. Im archivierten Bericht zu slice-330 (Verifikation r6,
Tabellenzeile „Mutationsproben“) sind V05 und V06 ebenfalls als grün verzeichnet.

**Entscheidung über die Abnahme des Lieferpunkts Aufwand am 21.12.2026.** Der Operator hat R2 nach dem
[Planreview](../../../reviews/2026-12-20-slice-377-planreview-abnahmeform.md) und der
[Nachschau](../../../reviews/2026-12-20-slice-377-planreview-abnahmeform-nachschau.md) ausdrücklich freigegeben.
Der rote Einzelnachweis für jedes geänderte Bedingungsglied der Aufwandsbuchung im Lieferpfad entfällt. Der
Anspruch an die Testempfindlichkeit umfasst die beiden benannten Fälle an jeweils einer kontrollierten Testkopie.
Für die ausgelieferten Buchungen verlangt §2 die unabhängige Prüfung der Invariante. Die Empfindlichkeit des
vollständigen Portpfads gegen jedes einzelne Glied ist unbelegt. Die Grenzmatrix, alle weiteren Liefer- und
Prüfpunkte in §2 und die geltenden Gate-Schwellen gelten fort. Für jede fortgeltende kritische DoD-Testbehauptung
gilt Modul 11 §Bewusstes Brechen. Das bisherige Verifikationsurteil gehört zur ursprünglichen Fassung von §2.
Über V-2 nach R2 entscheidet der unabhängige Verifier.

| Träger | Behauptung und Grenze des Belegs |
|---|---|
| Port mit aktiver und ruhender Beziehung | Die bezeichnete Methode bestand auf JDK 21 und 25. Bei 9994 Berechtigungseinträgen erwartet sie `ALLOW` (10000 je abgeschlossenem Durchlauf), bei 9995 den Grenzfehler (10001 im ersten Durchlauf). |
| Port mit Vorschlägen | Die bezeichnete Methode bestand auf beiden JDKs. Bei einem Vorschlag und einem Verbotsweg erwartet die Neunzellenmatrix bei 9996 Einträgen die fachliche Entscheidung, bei 9997 den Grenzfehler. Für zwei Buchungen lautet das Paar 9995/9996. |
| Isolierter Graph, gelesene Beziehung | Auf der Testkopie beobachtete „eine gelesene Beziehung kostet auch beim Ueberspringen einen Schritt“ 9999 bei erwartetem 10000. Der benannte Fall war auf beiden JDKs rot. |
| Isolierter Graph, Vorschläge | Auf der Testkopie beobachtete „Aufwand je Vorschlag beim Beginn einer Kette“ einen Schritt bei erwarteten drei. Der benannte Fall war auf beiden JDKs rot. |

Die [Erstverifikation](../../../reviews/2026-12-20-slice-377-verifikation.md) ordnet beide roten Assertions den
getrennten Kopien von `b5b1b9b1b` zu.
Die [Lieferbelegprüfung](../../../reviews/2026-12-20-slice-377-lieferbeleg-verifikation.md)
ordnet die grünen Portmethoden den XML-Suiten zu. Diese erfassen Methodenläufe; sie enthalten weder den Hash der
damals geladenen Klassen noch eine Spur der einzelnen Buchungen. Die Portpaare dokumentieren beobachtetes Verhalten
der benannten Fixtures. Für diese Paare wird keine neue Aussage über Fehlererkennung abgenommen.

**Gegenstand der unabhängigen Beweisprüfung.** Architekturbeurteilung „Slice 377 · Buchungsinvariante im
Lieferartefakt“, SHA-256 `ee4cc0ae16e257b3167dabd714cbbd0d0b6479d475758955667c1145b5b464f2`, zur oben
identifizierten JAR. Der [Originalbeleg](../../../reviews/2026-12-20-slice-377-buchungsinvariante-original.txt) ist
bytegleich mit der begutachteten Fassung. Der Ausgang der unabhängigen Prüfung gehört zum Abnahmebeleg.
Der Prüfer zeichnet Gegenstand, Voraussetzungen und Reichweite am tatsächlichen Lieferstand auf.

- Gespeicherte Beziehung: Für jeden erreichten Durchlauf zählt R die bei der Schrittprüfung entnommenen Vorkommen.
  Die Zuordnung zu genau einer Buchung auf dessen Evaluation umfasst übersprungene und weiterverfolgte Kanten,
  Seitenübergang und Wiederaufnahme der Sequenz.
- Vorschlag: P zählt je tatsächlich ausgewertetem Verbotsweg die entnommenen Vorschlagsvorkommen. Die Zuordnung
  zu genau einer Buchung auf derselben Evaluation gilt auch bei fehlendem geeignetem Anfang.
- Am Schleifenkopf und nach abgeschlossener Buchung gilt `effort = A + R + P`. A bezeichnet die übrigen gebuchten
  Beträge. Die Aussage umfasst den jeweils erreichten Präfix, den eigenen Zähler eines weiteren Durchlaufs und den
  Übergang von 10000 zum Grenzfehler. Die sonstigen Aufwandsarten sind damit nicht allgemein verifiziert.
  Die beiden Fixture-Rechnungen verwenden zusätzlich Quellen und beobachtete Ergebnisse. Die Architekturbeurteilung
  benennt die Voraussetzungen für Eingaben, Iteratoren, Fortsetzung, Zahlenbereich und übriges Portbudget.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-375](../done/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md)
liegt in `done/`; der
Strang in `blf-policy` läuft nacheinander. Kein Slice,
der `blf-policy` ändert, liegt in `in-progress/` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Aufwand braucht eine Änderung am Durchlauf mit und ohne
  die ruhenden, die über `ModelPath` und `ModelRelations` hinausgeht; dann teilt der Planner nach Stelle im Code.
- `in-progress` → `open` (blockiert): [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md) hält
  `in-progress/` und ändert die Struktur von `path`; dieser Slice wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Mehr Anfänge der Kette erweitern, was eine Erlaubnis trifft; ein Fehler dort gewährt ein Recht. Jede Zelle, deren
  Ergebnis sich ändert, braucht deshalb einen `DENY`-Fall.
- `SPEC-387` Nr. 9 b) (4) ändert den Code von `ModelRelations`; dann ändern sich die Stempel der Einheit `blf-policy`
  und jeder Einheit, die sie im Klassenpfad nennt (aus
  [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) §6).
- Die Angleichung des Ansatzes berührt die Reihenfolge der Verstöße eines Schritts nach `SPEC-387` Nr. 10 c); dann
  prüft der Slice die Erwartung der Fälle von slice-433 an R16 und R19 gegen die neue Ordnung (aus
  [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) §6).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Ergebnis.** Bei NEW prüft die Relationsauswertung alle zulässigen Anfänge des Verbotswegs. Die
[Nachverifikation](../../../reviews/2026-12-20-slice-377-nachverifikation.md) bestätigt die neun
Portentscheidungen bei verbundener Sicht (V-1). Für den Ansatz des eigenen Schritts belegen die Fälle zu
R16 und R19 die vollständigen Feldlisten an Regel- und Zielpfad. Die
[Richtungsprobe](../../../reviews/2026-12-20-slice-377-richtungsnachweis.md) schließt V-3.
Der öffentliche Vertrag folgt SPEC-385 und SPEC-387. Die Sensorbeschreibung von
[`make test`](../../../../harness/sensors/test.md) führt die erweiterten Fälle.

**Review und Verifikation.** Die [Nachschau](../../../reviews/2026-12-20-slice-377-nachschau.md) schließt
F-1 am späteren Anfang der linken Suchseite und F-2 an der alleinigen Erlaubnis mit Weg.
Nach der [Plan-Nachschau](../../../reviews/2026-12-20-slice-377-planreview-abnahmeform-nachschau.md)
gab der Operator am 21.12.2026 die Abnahmeform R2 für den Aufwand frei. §3 ordnet die Port-Grenzpaare, die
roten Einzelbefunde der beiden Graphkopien und die Invariante im Lieferartefakt getrennt zu.
Die Empfindlichkeit des vollständigen Portpfads gegen jedes einzelne Bedingungsglied bleibt unbelegt.
Die [Schlussverifikation](../../../reviews/2026-12-21-slice-377-schlussverifikation-r2.md) bestätigt V-2
nach R2 am Planstand `fbb3eb8ab`. Die JAR aus `182f7f091` bucht im erreichten Durchlauf jede geprüfte
gespeicherte Beziehung und je ausgewertetem Verbotsweg jedes Vorschlagsvorkommen genau einmal. Auch die
Buchung von 10000 auf 10001 zählt zum geprüften Präfix. Damit sind alle drei Lieferpunkte bestätigt.

**Laufbelege.** Auf `5d7dcc4a5` nach Übernahme von `81b849f88` lief `make spec-abdeckung` mit
2837 Fällen mit Kennung und null Formbefunden. `make gates` endete erfolgreich. Der enthaltene Lauf
von `make stempel-check` meldete gültige Stempel und keine fehlende Integrations- oder Generatoreinheit.
Auf `main` bestand `make gates` an `8a91c12fd` mit Exit 0. Der Gate-Stempel nennt diesen Commit.
Der Stempelcheck meldete gültige Stempel ohne fehlende Integrations- oder Generatoreinheit.
Der Slice-Diff berührt im Code das Modul `blf-policy`. Die geänderten Stempel der Referenzanwendung
liegen unter `stempel/`. Der Diff ändert weder eine Datei unter `referenzanwendung/` noch den
Build-Rahmen oder ein E2E-Skript aus SPEC-542 Anm. 10 Nr. 7. Damit ist nach
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) kein E2E-Lauf fällig.

**Ausgänge der Risiken aus §6.**

- Unbeabsichtigte Erlaubnis bei NEW · entfallen. Die Portmatrix mit verbundener Sicht fordert DENY bei
  passendem Verbotsweg. Die alleinige Erlaubnis mit Weg ergibt bei jedem Wiederholungsmaß DENY.
- Änderung der Stempel durch `ModelRelations` · eingetreten und in slice-377 erledigt. Der Lauf erneuerte die Stempel
  für `blf-policy`, `blf-testing` und die Referenzanwendung. Der Stempelcheck bestätigte den Bestand.
- Geänderte Reihenfolge der Feldverstöße · entfallen. R16 und R19 vergleichen die vollständigen sortierten
  Fehlerlisten für Regel- und Zielpfad mit der Erwartung nach SPEC-387 Nr. 10 c).

**Lerneintrag · neuer Prüffall im vorhandenen Sensor.** In `ModelPathDecisionTest` führt beim Erweitern
der linken Suchseite allein der spätere Vorschlag zum Ziel. Ein direktes Ziel, eine weitere nötige Kante
und ein unverbundener Knoten unterscheiden in diesem Fall die Wirkungen der drei Wiederholungsmaße.
Die [Nachschau](../../../reviews/2026-12-20-slice-377-nachschau.md) ordnet die beobachteten Lesezugriffe
den Anfangsknoten zu.

**Beobachtungsregister.** F-1 ergänzt die
[tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-377.md).
Der Einzelnachweis zu V-2 ergänzt die
[Messung auf einem anderen Weg](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/evidence/slice-377.md).
Mit slice-377 erreicht diese Beobachtung den dritten Beleg. Die Closure von wave-004-kern liest den Eintrag und
prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy` und
`spec/specification.md`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (offen, 1×; Regel in `.claude/agents/` schon verkörpert) — die
Matrix steht vor dem ersten Fall.

Alle berührten Sub-Areas GF.
