# Slice slice-336: Nachrichteneingang der Engine belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** [Neuberechnung Nr. 1 bis 3](../../../../spec/specification.md#lh-fa-03a--recalculation) ·
`SPEC-026` · `SPEC-094` · `SPEC-300` Nr. 8 · `SPEC-402` Nr. 3 · `SPEC-421` · `SPEC-428` Nr. 1, 3 und 7 ·
`SPEC-429` Nr. 1, 3 bis 7, 9 c) bis e) und 11 f), i), j) · `SPEC-492` Nr. 1, 2 und 8 · `SPEC-493` ·
`SPEC-539` (Untergrenzen).

**Verantwortlich:** Codex (Implementer, Zweig `slice-336`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Tests belegen am Broker-Eingang von `blf-engine` die Rollenbindung und Aufnahme, die Prüfung der
Nachricht und ihre Signale sowie Quittung, Wiederholung und deduplizierte Auftragsanlage der Neuberechnung.

**Ist und Ziel:** Das Wellenziel von 80 % ist erreicht. Der kombinierte Lauf aus slice-346 §7 auf `84d1fd238`
belegt 2.961 von 3.201 Zeilen (92,5 %) für `blf-engine`. `SPEC-539` und die Gate-Konfiguration führen auf dem
Planstand `a3c328c1c` die Untergrenze 90. Der Implementer misst den Startstand mit `make coverage-check` und hält
dessen Commit und Messwert in §3 fest. Die Messgröße stammt allein aus `make test`
([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Fälle laufen im Quellsatz `test` von `blf-engine` gegen lokale Doubles für die Ports. Brokerbetrieb, reale
  Adapter, Prozesslogik und Provisionierung haben eigene Vertrags- und Durchstichbelege. Der Zustellnachweis aus
  `SPEC-094` betrifft hier allein Wiederholung und fachliche Idempotenz am Broker-Eingang.
- Testnähte im Hauptcode brauchen vor dem Code eine begründete Zeile in §3. Eine Naht über Sichtbarkeit oder
  Konstruktor hinaus führt zurück zur Zerlegung.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Bindung und Aufnahme: Fälle belegen die gebundenen Rollen und Typen samt Fehlern der Konfiguration, die
      Freigabe durch Broker-Prüfung und Lifecycle sowie das Verhalten aufgenommener Arbeit beim Abschalten
      (`SPEC-429` Nr. 5, 6 und 9 c) bis e), `SPEC-428` Nr. 1 und 7, `SPEC-492` Nr. 1 und 8 a)).
- [ ] Nachrichten und Signale: Fälle belegen verarbeitbare, fremde und unlesbare Nachrichten, Frist, Spur und
      Prüfwert einschließlich der Abweisungsreihenfolge sowie die Quittung und Fehler der erklärten Verbraucher
      mit den zugesagten Signalen (`SPEC-429` Nr. 3, 4 und 6, `SPEC-402` Nr. 3, `SPEC-300` Nr. 8, `SPEC-421`,
      `SPEC-492` Nr. 8 c) bis g), `SPEC-493`).
- [ ] Neuberechnung: Fälle belegen das verifizierte Objekt- und Relationsereignis, Wiederholung ohne doppelte
      fachliche Wirkung und Quittung nach dem Commit. Bei gescheiterter Transaktion bleibt die Zustellung offen
      (`SPEC-026`, `SPEC-094`, [Neuberechnung Nr. 1 bis 3](../../../../spec/specification.md#lh-fa-03a--recalculation)
      und [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)).
- [ ] Vor neuen Fällen liegen in §3 Zustandsmatrix und Satztabelle vor. Die Matrix nennt die zulässigen und
      unzulässigen Stände je Eingang und die Paare an jeder festgelegten Rangfolge. Die Satztabelle ordnet jedem
      Satz der zitierten Spec-Stellen einen Fall, eine Probe mit Träger oder eine begründete Ausnahme zu. Der
      Sollausgang folgt aus Spezifikation und Lastenheft.
- [ ] Der Closure-Lauf von `make coverage-check` hält mindestens die geltende Untergrenze 90. Schlägt das Gate
      eine höhere Untergrenze nach der Sperrklinke vor
      ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7), steigen
      `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` gemeinsam mit Zeile in der Spec-Historie. Der letzte
      Lauf meldet für `blf-engine` keinen Hinweis auf eine höhere Untergrenze.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [ ] Der Schnittbeleg in §7 (`git diff --stat` vom Start- bis zum Closure-Commit) hält Änderungen an den
      Testpfaden, der Testbindung, Matrix, Untergrenze und den Laufbelegen aus §3 sowie den Plan- und
      Review-Dokumenten fest. Der Diff der Hauptquellen ist auf begründete Testnähte aus §3 beschränkt.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün. Nennt `make stempel-check` eine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, fährt die Closure `make integration-test` und committet die entstandenen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Die Closure hält in §7 fest, ob der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 berührt. Trifft
      das zu, fährt sie nach dem letzten Merge von `main` in den Zweig die bestehenden E2E-Targets nacheinander
      und hält je Target Exit und Commit fest
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Testdateien in der Tabelle liegen unter
`blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `BrokerIntakeBindingTest.kt` | neu | Rollen, Abonnementnamen, Typen und Konfigurationsgrenzen nach `SPEC-429` Nr. 5 und `SPEC-492` Nr. 1 und 8 a) |
| `BrokerMessageIntakeTest.kt` | neu | Aufnahme einschließlich Broker-Freigabe und Abschalten, Transportfelder, Spur, Frist und Prüfwert, Quittung und Signale der Verbraucher |
| `CalculationBrokerRoleTest.kt` | neu | Mandantengebundene Auftragserzeugung und Wiederholung über den verifizierten Eingang mit Commit-Orakel |
| `InMemory.kt` | update bei Bedarf | `InMemoryUnitOfWork` und `InMemoryOutbox` als lokale Fixture. Der Trace-Lesepfad delegiert im Bestand an `UnusedOutbox` und braucht für die Eingangsfälle eine schmale Testimplementierung am Outbox-Port. |
| `harness/README.md`, `harness/sensors/test.md` | update | Testbindung der neuen Broker-Eingangsfälle im Sensorindex und in der Sensorbeschreibung |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update bei Anhebung | Gekoppelte Untergrenze nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 |
| `docs/developer/spec-abdeckung.md` | neu erzeugt | Matrix aus `make spec-abdeckung` nach dem letzten Merge von `main` in den Zweig |
| `stempel/test-blf-engine-jdk21`, `stempel/test-blf-engine-jdk21.abdeckung`, `stempel/test-blf-engine-jdk25` | neu erzeugt | Beobachtete Ergebnisse der geänderten Unit-Testeinheiten. Weitere Stempel ändern allein die Läufe ihrer Einheiten (`AGENTS.md` §3.8). |

**Gegenstand:** `BrokerMessageIntake`, dessen private `BrokerIntakeAdmission`, `BrokerIntakeBinding`,
`BrokerDelivery`, `BrokerIntakeSignals` und `CalculationBrokerRole`. Testnähte im Hauptcode sind derzeit
keine eingeplant.

**Vorhandene Fixtures und Orakel:**

- Im Engine-Testquellsatz liefern `InMemory.kt` die Transaktion mit Rollback und die Speicher für Objekte und
  Aufträge sowie `RecalculationFixture.kt` den steuerbaren Zeitbezug und den Aufbau des Schedulers. Die bestehenden
  Fälle in `LifecycleWorkAdmissionTest.kt`, `CalculationEventTest.kt` und `OutboxMessageDigestTest.kt` belegen die
  Koordination, die Ableitung aus Ereignissen und die Prüfwert-Vektoren.
- Im Bestand unter `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/` beobachtet
  `BrokerMessageIntakeTest.kt` die Abweisungsreihenfolge, historische Prüfwerte und Broker-Freigabe. Dort beobachtet
  `RecalculationCatchupTest.kt` die Grenze zwischen Broker-Empfang und Nachholen. Das Broker-Double
  `MemoryBroker.kt` liegt dort im Projekt unter
  `src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/`. Diese Quellen dienen als
  Lesevorlagen. Die Engine-Fälle verwenden die lokalen Fixtures und einen kleinen Publisher-Stub.
- Die bestehenden Szenario-Orakel `MSG-E2E-009` und `MSG-E2E-010` aus `SPEC-307` belegen Namensbildung und
  Prüfwert über den Adapter. `SPEC-429` Nr. 11 f), i), j) grenzt diese Belege, den Adaptervertrag und den
  Empfang durch das Framework ab.

**Ansatz für Matrix und Satztabelle:** Aufnahme und Abschluss mit Lifecycle, Freigabe und Broker-Prüfung
kreuzen. Bei Aufnahme die Prüfreihenfolge für Rolle, Typ, Hülle, Mandant, Spur, Frist und Prüfwert mit
Mehrfachfehlern prüfen. Bei Zustellung Commit, Rollback, Wiederholung und Verbraucherreaktionen beobachten.
Für die Neuberechnung Ereignisart, Mandantenstand sowie gleiche und verschiedene Ursachen und Versionen
eintragen. Die Sollausgänge und Grenzen nimmt die Satztabelle aus den im Kopf benannten Stellen.

**Mutationsproben:** Rang der Abweisungen, jedes Glied der Arbeitsaufnahme, Frist am exakten Grenzzeitpunkt,
Quittierung vor Commit und doppelte Auftragsanlage. §3 hält den gebrochenen Ausdruck und den beobachteten roten
Fall fest. Eine Abweichung vom Vertrag oder ein fehlender Vertrag erhält in §7 einen Träger.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
und slice-346 liegen auf `main` in `done/`, und
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`. Nach
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist der Platz für den seriellen Modul-Slice frei und
kein aktiver Slice aus `wave-004-kern` ändert die Komponente (slice-296, slice-297). Maßstab sind die §3-Dateitabellen
der aktiven Pläne auf `main`. Die WIP-Ausnahme gilt für die Nachtag-Slices slice-426 und slice-429. Ihre
Testdateien liegen in den Integrationsquellen von Persistenz, Archiv und Keycloak-Connector beziehungsweise
in den Durchstichquellen der Referenzanwendung. Die gemeinsame Spec-Matrix entsteht für die Closure auf dem
kombinierten Stand.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` bestätigt die für `blf-engine`
geltende Untergrenze gemäß §2 und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Fixture kann einen Pflichtzustand an der Transaktions- oder Lifecycle-Grenze nicht herstellen. Die
  Satztabelle hält Aufbau und Träger der Probe fest.
- Zeigt ein Fall eine Vertragsabweichung, führt §7 den Befund und seinen Folge-Slice auf.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`). Der Slice berührt Testquellen und
ihre Sensorbindung sowie bei Anhebung die Untergrenze in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Im Stand von slice-346 sind für diesen Slice
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`, `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`,
`BEO-ALL/tragende-stelle-ohne-fall` und `BEO-ALL/dod-verlangt-mehr-als-die-spezifikation` einschlägig.
§2 und §3 binden die Fallaufbauten, geprüften Aussagen, Mutationsproben und Bedingungen für E2E-Läufe.
Bei synchronisierten Testabläufen gilt auch `BEO-ALL/testdouble-beendet-seine-faeden-nicht`.

Alle berührten Sub-Areas GF.
