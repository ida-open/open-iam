# Welle wave-012-teststufen: Teststufen Unit, Integration, E2E

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein Meilenstein-Bezug.

**Verantwortlich:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Tests sind nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) in drei Stufen geschnitten, und die
Umstellung ist vollständig: Logik prüft `make test` gegen Fakes, jeder Adapter mit Fällen gegen sein System hat eine
gestempelte Integrationseinheit ohne Komposition, und der Quellsatz `durchstich` enthält allein E2E-Fälle hinter den
E2E-Targets der Spezifikation. Ein Slice, der allein Core oder umgestellte Adapter ändert, fährt an seiner Closure
keinen Lauf mit Docker außer den Integrationseinheiten, deren Stempel er ungültig macht; ein roter Lauf nennt seine
Stufe.

Auslöser ist die Vorgabe des Operators vom 2026-12-11, Integrationstests des Frameworks und E2E zu trennen; ein
Durchgang der drei Durchstich-Targets dauert nach seiner Angabe rund 15 Minuten und läuft an jeder Slice-Closure mit
Code ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5). Die Integrationsstufe ersetzt keinen E2E-Lauf,
den das Lastenheft je Komposition und Release verlangt; sie zieht die Prüfung eines Adapters an den Ort vor, an dem ein
Fehler ihn nennt.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) steht auf `Accepted` (erfüllt am 2026-12-11). Die Welle
  hat keine Vorgänger-Welle.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`, dazu jeder Folge-Slice, den `slice-383` für einen weiteren Adapter oder
  `slice-385` je Modul anlegt.
- Die vollständige Umstellung nach §Übergang der ADR ist erreicht: Der Quellsatz `durchstich` (oder sein Nachfolger)
  enthält allein E2E-Fälle, abgeglichen mit der Zuordnung aus `slice-383`; die Liste der umgestellten Adapter in der
  Spezifikation nennt jeden Adapter, dem die Inventur Integrationsfälle zuordnet.
- Die Welle-Closure fährt die Läufe nach Nr. 4 c) von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), als
  erste Closure nach der neuen Regel: alle E2E-Targets auf einem frischen Klon des Closure-Stands, dazu das Aggregat der
  Integration mit Stempeln und Stichprobe; `make e2e-report` erzeugt dort die Matrix.
- `make gates` ist auf `main` grün.
- Architect-Durchgang: `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 11 sagen, die Verifikation halte die Pflichtläufe auf ihrem
  Stand; gelebt wird, dass die Closure sie auf dem Stand fährt, der nach `main` geht, und der Verifier sie nicht fährt
  (`.claude/agents/verifier.md`). Der Durchgang präzisiert Nr. 6 b) und Nr. 11 auf die Closure, im Rahmen von Nr. 4 b)
  der [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) oder mit Folge-ADR (V-2 der Verifikation von
  `slice-389`). Erledigt mit der Folge-ADR
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); Nr. 6 b) und Nr. 11 tragen ihren
  Wortlaut.
- Offen aus [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 4: Vor einer Annahme
  der [ADR-0103](../../adr/0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) (Proposed) ist ihr Wortlaut „auf
  dem Stand der Verifikation“ in Nr. 2 an Nr. 1 der 0112 anzugleichen.
- Trigger-Audit mit gemessenen Werten: [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Brüche durch
  Slices ohne E2E-Lauf, Messgröße zwei je Welle; Stichprobe nicht `PASS` bei passendem Stempel; Aggregat mit lauter
  ungültigen Stempeln gegen alle E2E-Targets zusammen; Anteil der Slice-Closures mit Code ohne E2E-Lauf),
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) und
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Trigger „Ergebnisse der E2E
  lesbar“, eingetreten mit `make e2e-report` aus `slice-390`; offen, ob die Berichte „ohne Testumgebung lesbar“ sind,
  da sie erst nach einem Lauf mit Docker unter `build/` entstehen); Messort sind die Dauern, die die Closures der
  Slices nennen.
- Closure-Notiz in `wave-012-teststufen-results.md`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung ist ein **Link auf die Slice-Datei**; `<lifecycle>` ist das
Verzeichnis, in dem sie gerade liegt (`open`, `next`, `in-progress` oder `done`).
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Größe | Bezug |
|---|---|---|---|
| [slice-382](slice-382-teststufen-in-der-spezifikation-festlegen.md) | Teststufen in der Spezifikation festlegen | M |
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-383](slice-383-durchstich-faelle-nach-teststufe-inventarisieren.md) | Durchstich-Fälle nach Teststufe
inventarisieren | M | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-384](slice-384-rahmen-der-integrationsstufe-mit-dem-archiv-bauen.md) | Rahmen der Integrationsstufe mit dem
Archiv bauen | L | [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-385](slice-385-logik-aus-dem-durchstich-nach-make-test-ziehen.md) | Logik aus dem Durchstich nach make test
ziehen | L | [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-386](slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md) | DDL der PostgreSQL-Persistenz als
Fixture prüfen | M | [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-387](slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md) | PostgreSQL-Persistenz auf die
Integrationsstufe umstellen | L |
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-388](slice-388-keycloak-connector-auf-die-integrationsstufe-umstellen.md) | Keycloak-Connector auf die
Integrationsstufe umstellen | M |
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-397](slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md) | Systemfälle der
PostgreSQL-Persistenz auf die Integrationsstufe umstellen | L |
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-398](slice-398-erase-tenant-des-satzspeichers-umsetzen.md) | eraseTenant des Satzspeichers umsetzen | S |
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-399](slice-399-systemfaelle-der-persistenz-umstellen.md) | Systemfälle der Persistenz umstellen | L |
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-401](slice-401-steuerbare-uhr-im-testkit.md) | Steuerbare Uhr im Testkit | L |
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md), [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-405](slice-405-umzugsbilanz-als-gate.md) | Umzugsbilanz als Gate | M |
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [slice-389](slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md) | Durchstich in die E2E-Targets überführen | L |
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-390](slice-390-e2e-bericht-und-abdeckungsmatrix-erzeugen.md) | E2E-Bericht und Abdeckungsmatrix erzeugen | M |
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-392](slice-392-logik-von-engine-und-prozess-aus-dem-durchstich-ziehen.md) | Logik von Engine und Prozess aus
dem Durchstich ziehen | M |
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-393](slice-393-logik-von-security-und-katalog-aus-dem-durchstich-ziehen.md) | Logik von Security und Katalog
aus dem Durchstich ziehen | M |
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-394](slice-394-logik-von-identity-und-access-aus-dem-durchstich-ziehen.md) | Logik von Identity und Access aus
dem Durchstich ziehen | M |
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-395](slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) | Logik der Referenzanwendung aus dem
Durchstich ziehen | M | [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-402](slice-402-logik-von-betreiberbindung-siegel-und-katalog-aus-dem-durchstich-ziehen.md) | Logik von
Betreiberbindung, Siegel und Katalog aus dem Durchstich ziehen | M |
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-404](slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md) | Gebundene Doubles für die
IAM-Anwendungsmodule | M | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-396](slice-396-gradle-daemon-je-klon-in-den-gates.md) | Gradle-Daemon je Klon in den Gates | M |
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); die beiden ADRs zum Gradle-Daemon sind `Deprecated`
(Links in §Geschichte des Slice) |
| [slice-403](slice-403-uebrige-engine-faelle-aus-dem-durchstich-ziehen.md) | Übrige Engine- und Prozessfälle aus dem
Durchstich ziehen | M | [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-406](slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md) | Einzelsatz-Tabellen im
Satzspeicher und Fälle von Identity | M |
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) |

Die Schnitte folgen §Übergang der ADR. Abweichend von ihrer Folge sind zwei Schritte geteilt: Schritt 5 in das
DDL-Fixture mit Generator-Einheit (`slice-386`) und die Umstellung der Persistenz (`slice-387`), weil die
Generator-Einheit eine eigene gestempelte Einheit mit eigenem Eingang ist und die Persistenz den größten Bestand im
Durchstich hat; `slice-387` ist danach in die Vertragsfälle und die Systemfälle mit den Migrations-DDL (`slice-397`)
geteilt (Rückführung „zu groß“); `slice-397` ebenso, in seinen gelieferten Teil, `eraseTenant` des Satzspeichers
(`slice-398`) und die übrigen Systemfälle (`slice-399`); Schritt 7 in die Überführung in die E2E-Targets mit der
vollständigen Umstellung (`slice-389`) und Bericht und Matrix (`slice-390`), weil die Matrix an der Kennzeichnung der
Fälle aus `slice-342` hängt und die vollständige Umstellung nicht aufhalten soll. Die Spezifikation (`slice-382`) bleibt
ein eigener Slice: Sie ist die Bedingung jedes Stempels, und ihr Text gehört dem Architect. `slice-385` hat `slice-383`
nach der Inventur je Modul geschnitten: `slice-385` behält `blf-policy`, `slice-392` bis `slice-395` tragen die übrigen
Module; `slice-403` trägt die Engine- und Prozessfälle, die nicht in den Lauf von `slice-392` passten. `slice-393` hat
im Lauf Betreiberbindung, Siegel und Katalog an `slice-402` abgegeben; `slice-394` startet nach
`slice-404`, der Ort und Satzspeicher-Double der IAM-Anwendungsmodule liefert; die Fälle von `open-iam-identity`
trägt `slice-406`, weil das Double dessen Schemaressource noch nicht lädt, und die Fälle, die neben dem Modul die
Komposition oder die Engine binden, haben `slice-395` und `slice-389` übernommen. `slice-396` steht außerhalb der Folge
der ADR; er betraf allein die Laufzeit von `make gates`.
`slice-401` startet vorn, vor `slice-389`. Er nimmt der Unit-Stufe die Wartezeit, die jeder folgende Slice sonst
bezahlt.
`slice-405` startet vor `slice-389` und den übrigen Umzügen (`slice-394` mit `slice-404`, `slice-395` und die Slices
auf den Zweigen `slice-392` und `slice-393`): Ein Fall, der beim Umzug wegfällt oder den Quellsatz wechselt, braucht
danach eine Zeile „Fall → Ziel“, die das Gate prüft. Anlass ist
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (4×). Sein Start wartet auf eine eigene ADR.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Vorn: `slice-401` vor `slice-389` und den übrigen offenen Slices; an
  `open-iam-connector-keycloak` nicht neben `slice-388`.
- Vorn: `slice-405` vor `slice-389`, `slice-394`, `slice-395` und `slice-404`. Er darf neben laufenden Umzug-Slices
  entstehen, weil er allein `tools/repo/`, `repo.mk`, `stempel/`, Spezifikation und Doku berührt und keine Testquelle;
  über den Bestand der Zweige, die bei seiner Closure in `in-progress/` liegen, entscheidet der Mensch vor seinem
  Start (§4 des Slice).
- Reihenfolge: `slice-382` und `slice-383` zuerst, nebeneinander (beide ohne Code). Dann `slice-384`; nach ihm
  `slice-386` mit `slice-387` und `slice-388` nebeneinander, `slice-385` ab der Closure von `slice-383` neben ihnen,
  soweit die Module verschieden sind. `slice-397` nach `slice-387`, `slice-398` nach `slice-397`, `slice-399` nach
  `slice-398`. `slice-403` nach `slice-392` und `slice-385`. `slice-389` nach `slice-385` samt Folge-Slices,
  `slice-387`, `slice-388`, `slice-399` und jedem Folge-Slice weiterer Adapter; `slice-390` nach `slice-389` und
  `slice-342`.
- Je Zeitpunkt hält höchstens ein Slice dieser Welle eine Komponente in `in-progress/`. Alle Integrations-Slices
  schreiben das Aggregat, die Liste der umgestellten Adapter und `harness/README.md` §Sensors; zwei parallele Läufe
  führen `main` vor der Closure zusammen und fahren das Aggregat auf dem zusammengeführten Stand.
- Vorrang vor `wave-004-kern` und `wave-011-testabdeckung`: Bis `slice-389` in `done/` liegt, startet aus ihnen nur ein
  Slice mit Sicherheitsbezug.
- Läuft neben `wave-011-testabdeckung` und `wave-004-kern`. Ein Slice dieser Welle startet nicht, solange ein Slice
  dieser Wellen an derselben Komponente in `in-progress/` liegt, und umgekehrt: `slice-384` nicht neben `slice-341`;
  `slice-386`, `slice-387`, `slice-397` bis `slice-399` nicht neben `slice-338` bis `slice-340` und `slice-347` bis
  `slice-350`; `slice-385` nicht neben dem Modul-Slice desselben Moduls. Ab der Closure von `slice-387` trägt die
  Integrationseinheit die JDBC-Klassen der zehn Ports aus §3 von `slice-387`, die
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und Nr. 8 ausnimmt; die Persistenz-Slices der
  Testabdeckung, die danach starten, nennen sie für diese Klassen statt der Durchstiche. Die Klassen von `unit-of-work`
  und `policy-data-source` trägt bis zur Closure von `slice-397`, die von `record-store` bis zur Closure von `slice-398`
  weiter der Durchstich.
- Ab der Closure von `slice-384` gilt für Slices aller Wellen die Regel je Adapter nach §Übergang von
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), ab der Closure von `slice-389` Nr. 4 ohne Übergang mit
  den bestehenden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1. Maßgeblich ist die ADR in der Fassung der Träger
  (`.claude/commands/implement-slice.md`, `.claude/agents/verifier.md`, `.claude/agents/planner.md`); die Pläne in
  `open/` nennen die E2E-Targets.
- Blockiert: `wave-007-kompositionen` — sie baut E2E beider Kompositionen auf den E2E-Targets aus `slice-389` auf. Wird
  blockiert von: keiner Welle; der Trigger in §2 ist eine ADR.
- Register-Sichtung (2026-12-11): `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (offen, 2×) und
  `BEO-ALL/durchstich-nach-zusammenfuehrung-unbemerkt-rot` (offen, 1×) sind der Anlass dieser Welle;
  `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) trifft jeden Umzug-Slice (`slice-384`, `slice-385`,
  `slice-387`, `slice-388`); `BEO-ALL/waechter-vor-dem-bestand` (offen, 2×) trägt den Schnitt Rahmen mit Archiv;
  `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) und `BEO-ALL/pflichtgate-ohne-stufe` (offen, 1×) betreffen die
  Zuordnung. Keine Beobachtung erreicht mit dieser Welle 3×; keine braucht einen eigenen Slice. Nachtrag (2026-12-12):
  `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` erreicht mit `slice-385`, `slice-388` und `slice-399` die Schwelle
  und bekommt `slice-405`.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Keine Änderung am Lastenheft — der Change Request nach §Folgen für das Lastenheft von
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ist ein eigener Vorgang des Menschen. Ohne ihn läuft
  jeder Pflichtfall, den das Lastenheft je Komposition verlangt, weiter als E2E; der Begriff „Integrations-E2E“ (etwa
  [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)) bleibt E2E, die
  Schemaprüfung nach [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) bleibt in
  jeder Komposition.
- Keine weitere Komposition, kein `make e2e-distributed`, kein `make e2e-conformance` und keine Parität —
  `wave-007-kompositionen`.
- Kein Release-Gate und kein Lauf der Integrationseinheiten ohne Stempel im Release — `wave-008-release`; Nr. 4 d) der
  ADR steht mit `slice-382` in der Spezifikation.
- Keine Integration für Adapter und Connectoren, die noch nicht gebaut sind — sie bekommen ihre Einheit mit dem Slice,
  der sie baut (Nr. 7 der ADR, `wave-006-adapter`).
- Keine Untergrenze und kein Zeilenziel — `wave-011-testabdeckung`; verlagerte Fälle heben Ist-Werte, die Sperrklinke
  schreibt dort.
- Kein Smoke-Subset der E2E an jeder Slice-Closure — Alternative F der ADR, vorbereitet für ihren Trigger.
- Kein CI-Runner und kein Docker in `make gates` — Nr. 5 der ADR.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: `wave-012-teststufen-results.md`, neben dieser Datei in `done/`.

Zähler: ../observations/README.md (Ruheort-Pfad).
