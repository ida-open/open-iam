# Slice slice-292: Ursachen von Neuberechnungsaufträgen typengetreu speichern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) ·
[ADR-0097](../../adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md)

**Berührte Spec-Stellen:** [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 und 4 ·
`SPEC-004` · `SPEC-441` Nr. 6 · `SPEC-463` Nr. 1 a) · `SPEC-470`

**Verantwortlich:** Codex (Zweig `slice-292`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der produktive Neuberechnungsspeicher hält UUID-Änderungsursachen und exakte Text-Paketkennungen getrennt,
und das neutrale Schema übernimmt vorhandene UUID-Aufträge verlustfrei.

**Abgrenzung**

- Aktivierungsworker, historischer Katalog-Lookup nach Aktivierungsfolge und Urheberbindung bleiben in
  [slice-283](../in-progress/slice-283-regelaktivierung-in-gruppen-abarbeiten.md).
  Dieser Slice stellt den benutzbaren Speicher bereit.
- `OpenInputCause` behält UUID-Kennungen. Sein Vertrag führt Objekt-, Relations- und Ruheeintragsursachen.
- Die Registry-Textmigration hat ihr eigenes Baseline-Paar. Ihre zugelassenen Planoperationen und die
  Laufzeitabbildung gewöhnlicher Objekttexte folgen weiter
  [ADR-0097](../../adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der produktive Store liest, beansprucht und ändert bestehende UUID-Aufträge über den bisherigen UUID-Einstieg.
      Neue Aufträge lesen eine nicht UUID-förmige Paketkennung unverändert. Eine Paketkennung in UUID-Schreibweise und
      dieselbe UUID als Änderungsursache ergeben getrennte Aufträge. Wiederholte und gleichzeitige Einfügungen ergeben
      je Ursachentupel genau eine Zeile. Gleiche Werte in einem anderen Mandanten bleiben unabhängig. Eine Zeile
      mit beiden oder ohne Ursache scheitert beim Lesen. Eine belegte Jobkennung mit einer anderen Ursache bleibt
      ein Fehler.
- [x] d-migrate erzeugt den Übergang vom belegten Basisschema der geschlossenen Persistenzwelle und das frische Ziel
      aus neutralem YAML. Beide Zielkataloge stimmen überein. Vor dem Übergang angelegte UUID-Aufträge behalten
      Kennung, Ursachen, Zustand und Fälligkeit. Die transaktionale Rücknahme bewahrt den Ausgangsstand vor der ersten
      Text-Ursache und lässt nach deren Anlage die Zusatzspalte und alle Aufträge bestehen, wenn NOT NULL scheitert.
- [x] Der eigenständige Registry-Text-Durchstich verwendet die echten historischen Quell- und Zielstände. Er prüft
      weiter werttreues Upgrade, exakte Gleichheit und Rollback. Die aktuelle Ableitung stimmt für die geprüften
      Registry-Objekt- und Historientabellen mit diesem Ziel überein. Neue Änderungen des Auftragsschemas erfahren
      ihren eigenen Upgrade-Nachweis.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Port-Signaturstand und Anwenderhinweis zum neutralen Upgrade fortgeschrieben.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, `RecalculationJob` und `RecalculationStore` | update | Ursachentypen trennen, UUID-Einstieg erhalten |
| `PostgresRecalculationStore` und neutrales Basis-YAML | update | Verbindliche Spalten und Eindeutigkeit je Ursachentyp |
| `PostgresRecalculationDurchstichTest` und Referenz-Schemaprofile | update | PERS-CT-12, Altzeile und exakter Schemaübergang |
| `RegistryTextUpgradeDurchstichTest` und historisches Ziel-YAML | update | Eigenständige Objekttext-Fixture |
| `InitialCalculationProof` und Engine-Doppel | update | UUID-Urheber nur aus der Änderungsvariante bestimmen |
| `RecalculationStoreContract` und Speicherdoppel | update | Wiederholung und belegte Jobkennung am öffentlichen Port prüfen |
| Referenzhandbuch, Sensors und generierter Signaturstand | update | Neutrales Auftrags-Upgrade und Portzugang belegen |

- Die Ursache unterscheidet die Änderungs-UUID und die Text-Paketkennung. Der UUID-Konstruktor und die
  UUID-Suchsignatur bleiben für Änderungsaufträge nutzbar. Bestehende UUID-Aufrufer lesen ihren Wert weiterhin als
  UUID. Neue Aufrufer lesen die Ursachenausprägung explizit. Kotlin `copy` und Java-Nutzung am Portbestand prüfen.
  Signaturen mit `make port-signaturen-schreiben` ableiten. Die Aktivierungsvariante verwendet Paketkennung und
  Aktivierungsfolge nach [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4.
- Die bestehende UUID-Spalte `cause_id` nimmt bei Aktivierung NULL an. Die getrennte optionale Textspalte
  `activation_cause_package_id` hat `max_length: 64`. Lese- und Schreibabbildung akzeptieren genau eine Form.
  Die Text-Paketkennung stimmt mit `ruleVersion.packageId` überein. Je Form führt das neutrale Schema einen
  eindeutigen Index mit Mandant, Objekt, `ruleVersion`, `causeId` und `causeVersion`. `SPEC-470` Nr. 6 nimmt NULL aus
  der jeweiligen Gleichheitsregel aus. Insert bindet den Konflikt an den Index der gewählten Form.
- Das bestehende UUID-Schema der Referenz ist der Ausgang für den Upgrade-Beleg. Für das Legacy-Durchstichprofil
  löst die von d-migrate erzeugte Tabelle dessen handgeführte Anlage des Auftragsspeichers ab. Die Altzeilenprobe
  startet mit ihrem vorhandenen Bestand und erhält die fehlende Präzisionserweiterung im bisherigen Übergang,
  bevor das neue Ursachen-Upgrade gegen sein passendes Quellschema läuft. Der Registry-Aufbau generiert das
  aktuelle vollständige Schema aus denselben neutralen Quellen.
- Das Element `target.yaml` der Registry-Textmigration stammt aus einem separaten Wegwerfklon von
  `752c1dfb33064bfc2a2cf6fc8332f1f83093e599`. Dort lässt der historische `RegistryTextUpgradeDurchstichTest`
  das bereits erzeugte `target.yaml` im Testverzeichnis für die Ablage stehen. Der Entwurf für diese reine
  Belegablage ändert nur die Aufbewahrung des temporären Testverzeichnisses. Die abgeleitete Eingabe und das
  vorhandene `registry-text-v1.yaml` bilden das feste Paar. Die Prüfsumme des erzeugten Zielstands und seine
  Git-Herkunft stehen beim Fixture. `RegistryTextUpgradePlan` behält die Beschränkung auf den Objekttextübergang.

**Implementer-Abgleich.** Der Store benutzt bisher dieselbe UUID-Spalte für Suche und Eindeutigkeit. Die bestehende
UUID-Konstruktor- und Kopierform sowie die Suche bleiben erhalten. Die Engine prüft bei ihrem Erstberechnungsbeleg
die Änderungsvariante, bevor sie eine UUID liest. Die Registry-Fixture und der eigenständige Auftragsübergang werden
gegen erzeugte Kataloge geprüft. Die Fälle unterscheiden getrennte Ursachentupel, die Konfliktgrenze der Jobkennung,
eine fehlerhafte gespeicherte Ausprägung und transaktionalen Rollback. Die Fälle zu Graphzyklen und zur fachlichen
Ausführung der Aktivierungsjobs bleiben beim jeweiligen Laufzeitpfad. Die generierte sechste Destrukturierungsposition
liefert jetzt die typisierte Ursache. Im Bestand verwenden die Kotlin-Aufrufer Konstruktor, Getter, UUID-Suche und
benanntes `copy(causeId = …)`. Die Suche nach Java-Aufrufen, `component6()` und Destrukturierungen von Aufträgen
ergab keine Aufrufer dieser Position. Der Port-Signaturstand zeigt die Quelländerung gemäß
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

Die Vorprüfung des Port-Doppels hat zwei Lücken gezeigt: eine Wiederholung mit neuer Jobkennung erzeugt eine zweite
Zeile, eine belegte Kennung überschreibt einen Auftrag. Beide Speicherdoppel übernehmen dieselbe Schlüsselregel.
`PERS-CT-12` prüft die getrennten Ursachentypen sowie Wiederholung und Kennungskonflikt. Die Testkit-Negativproben
spielen die beiden Abweichungen einzeln ein. Die API-Tests weisen leere und anders ungültige Paketkennungen sowie
Aufträge mit einer vom Regelstand abweichenden Paketkennung direkt beim Erzeugen ab.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Kernwelle ist offen. Der veröffentlichte Persistenzstand ist im Git-Verlauf
feststellbar. Der gepinnte d-migrate-Plan übernimmt aus derselben UUID-Basis die neue Spalte und den neuen Index.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Portwechsel betrifft weitere öffentliche Datentypen,
  oder das Legacy-Profil braucht außer dem Auftragsschema weitere eigenständige Schemaübergänge.
- `in-progress` → `open` (blockiert): Der nachweisbare Ausgangskatalog oder der neutrale Übergang für vorhandene
  UUID-Zeilen lässt sich mit dem gepinnten Werkzeug nicht reproduzieren.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Lieferpunkte sind auf demselben geprüften Produktstand belegt. `make gates` und der PostgreSQL-Durchstich
bestehen und der unabhängige Review ist in der Closure-Notiz verankert.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Paketkennung kann im selben Mandanten wie ein UUID-Änderungsschlüssel aussehen. Die Varianten und die
  Dimensionsprüfung des Schlüssels tragen den Gegenfall, einschließlich verschiedener Stände und Ursachenfolgen.
  **Ausgang:** Entfallen, der Gegenfall ist belegt.
- Die Rücknahme kann neu entstandene Text-Ursachen nicht als UUID ausdrücken. Sie scheitert am Wiederherstellen der
  Pflichtspalte zuerst. Die Probe verifiziert die Transaktionsgrenze, einschließlich Widerruf des Index-Drops.
  **Ausgang:** Entfallen, atomare Rücknahme ist belegt.
- Die Registry-Fixture würde bei einem Ziel aus dem aktuellen Vollschema auch die spätere Auftragstabelle in
  ihren historischen Auftrag einbeziehen. Der Vergleich der beiden Registry-Tabellen hält die aktuelle Ableitung
  an den eingefrorenen Zielstand gebunden.
  **Ausgang:** Entfallen, Katalogvergleich und Altstand sind belegt.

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

- **Was hat funktioniert:** UUID- und Paketursachen haben getrennte gespeicherte Identitäten. PostgreSQL
  belegt Altbestand, parallele Deduplizierung, Mandantentrennung und die transaktionale Rücknahme.
  d-migrate erzeugt Vorwärts- und Rückweg aus neutralen Schemaständen.
- **Prüfstand:** `776d55fcc` bestand `make gates` und die drei Durchstiche mit 211 PostgreSQL-Fällen,
  13 Keycloak-Fällen und einem Ende-zu-Ende-Fall. Der Lauf erneuerte die Prüfstempel
  in `2658bc4d6`.
- **Was ging anders als geplant:** Das Review ergänzte Gegenfälle für ungültige Paketkennungen und für die
  Abweichung zwischen Paketursache und Regelstand. Beide Prüfungen sind durch rote Gegenproben belegt.
  Die Registry-Fixture verwendet ihr historisches Zielartefakt.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-292-code.md) und
  [Nachschau](../../../reviews/2026-12-09-slice-292-code-r2.md). Die Nachschau hält den ABI-Hinweis
  für vorab kompilierte Adapter fest.
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-292-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Variantenprüfung belegt die gemeinsame Textdarstellung und die
  verschiedenen Ursachenformen. Der Adapterfall lässt Parallelität an der Datenbank über die Identität entscheiden.
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-292.md).
- **Folge-Slice:** [Slice 283](../in-progress/slice-283-regelaktivierung-in-gruppen-abarbeiten.md)
  bindet die Textursache
  an die gruppenweise Aktivierung.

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

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Auftragsspeicher verbindet einen bestehenden Portvertrag mit der
Schemaerzeugung und ihren produktiven Persistenzprüfungen. Der Repo-Default `*` gilt in beiden Bereichen.

**Vorgelagert — offene Beobachtungen sichten.**

- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` (1×, offen) trägt den Gegenfall mit zwei Ausprägungen und
  gleicher Kennung. Der Store prüft außerdem Mandant, Regelstand und Ursachenfolge.
- `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (1×, offen) trägt die Ausführung beider Formen am
  Persistenzport und den fortgeführten UUID-Aufruf.
- `BEO-ALL/geprueftes-und-veroeffentlichtes-nicht-gebunden` (1×, offen) betrifft die Herkunft des historischen
  Zielschemas. Commit und Prüfsumme stehen bei den Fixture-Eingängen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF nach den Repo-Konventionen. Der bestehende
Datenbestand bildet eine Upgrade-Fixture im Produktvertrag.
