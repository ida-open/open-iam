# Slice slice-503: Connectoren der Cloud- und Infrastruktur-Ziele bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele)
Happy, Boundary, Negative ·
[LH-QA-29](../../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-146` · `SPEC-147` · `SPEC-153` — gelesen, nicht geändert; Träger dieser Stellen nach
slice-491 (Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).
Eine Änderung ist ein eigener Schritt des Architects.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-205`
· `SPEC-206` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die sechs Connectoren `open-iam-connector-aws-iam`, `open-iam-connector-aws-identity-center`,
`open-iam-connector-azure`, `open-iam-connector-google`, `open-iam-connector-kubernetes` und `open-iam-connector-vault`
sind gebaut und erfüllen die Kriterien in **Bezug**; ihre Integrations-E2E laufen gegen die Testumgebung oder
Emulation je Ziel.

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Rechtebegrenzung je Ziel — sie trägt slice-006.
- Positionen anderer Träger — die Zuordnung in
  [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) §3
  nennt sie; ein hier mitgebauter Fall einer fremden Position ändert ihren Träger nicht.
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Jedes der sechs Module aus dem Ziel hat Hauptcode, der den Connector-Vertrag
      ([ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md)) erfüllt; die Vertragsfälle des Testkits
      laufen gegen jedes in `make test`, und `make contract-test` führt ihre Berichte.
      `TGT-CT-18` belegt die mitzusendenden Felder (`carriedFields`, SPEC-450 Nr. 3); Vertrag und Fall liefert
      [slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md).
      Nach SPEC-450 Nr. 10 gehören `TGT-CT-16` und `TGT-CT-17` dazu, mit der wirklich gebundenen Vergleichsregel:
      je Cloud-/Infrastruktur-Connector das belegte Vergleichsmaß seines tatsächlich abgebildeten Merkmals.
      Gleiche und verschiedene zulässige Werte, die technische Vergleichskennung und ihre Bindung, aufruffreie
      Formermittlung sowie tatsächliche readState- und listAccounts-Lesefakten samt Fehlerfolge werden belegt.
- [ ] Die Integrations-E2E nach
      [LH-QA-29](../../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e)
      laufen reproduzierbar gegen die Testumgebung oder Emulation je Ziel; ein eigenes Target steht in
      `harness/README.md` §Sensors mit Sensor-Beschreibung. `CLOUD-E2E-001` bis `CLOUD-E2E-020` laufen vollständig, je
      mit ihrer Kennung im `@spec`-Tag. Dazu laufen die Szenarien des Lebenszyklus, die der Katalog
      je Ziel verlangt (`LC-E2E-001` bis `LC-E2E-004`, `-006`, `-008`, `-009`, `-013`, `-014`, `IDN-E2E-006`), mit
      diesem Ziel. Sie setzen slice-623 in `done/` voraus; vorher schließt der Slice nicht.
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.

**Wiederholbare Aufrufe** (Teil des ersten Liefer-Punkts;
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)): `PTC-CT-15` läuft gegen
den Ziel-Connector, jede Operation zweimal; der Connector nennt danach `CONVERGENT_SET` oder `NONE` und ob ein Entzug
andere Werte mitschreibt. Die Betreiberdokumentation nennt mit Fundstelle beim Hersteller, woraus der Betreiber
`lateEffectBound` für dieses Ziel berechnet, nie einen Standardwert.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **Security-Fälle:** `SEC-14`, `SEC-15` (`SPEC-057`) laufen vollständig in den E2E-Läufen dieses Slice gegen seine
      Testinstanz. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung.
      §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-{aws-iam,aws-identity-center,azure,google,kubernetes,vault}/src/main/` | neu | Je Modul der Connector nach dem Vertrag der Provisionierungsziele |
| Dieselben sechs Module, `src/test/` und `src/integration/` | neu | Vertrags- und Integrationsfälle mit Tag je Position aus **Bezug** |
| `repo.mk`, `harness/README.md` §Sensors, `harness/sensors/` | update | Target der Integrations-E2E mit Zeile und Beschreibung |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Gelöschtes Quellobjekt, das im Ziel eine Gruppe ist**
([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang, Auftrag
zu einem anderen Objekt)“): je in den Modulen `aws-iam`, `aws-identity-center`, `google` und `vault`; `kubernetes` und
`azure` führen keine Gruppenklasse, dort steht der Fall als `notApplicable` mit Begründung im Bericht. Voraussetzung
ist [slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md) in `done/`; er führt
Zuordnungen als Stellen und erweitert `PROV-E2E-011` um den zweiten Fall. Hier läuft dieser Fall mit einer echten
Gruppe, je regulär und nach einem Restore.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| J | offener Auftrag, der J aus der Gruppe nimmt und eine andere Zuordnung belässt; danach wird das Quellobjekt der Gruppe gelöscht | J ist im Ziel nicht mehr Mitglied und behält die andere Zuordnung | Löschen verwirft den Auftrag |
| K | offener Auftrag, der die Gruppe weiter verlangt; nach dem Löschen eine Freigabe, die die Berechtigung nicht mehr auf die Gruppe abbildet, sie in der Positivliste belässt und deren Einträge umstellt | K bleibt bis zur Freigabe Mitglied, danach nicht mehr; für J und L entsteht kein Auftrag | Vergleich der Stellen statt der Einträge |
| L | ohne offenen Auftrag; L verliert die Rolle erst nach dem Löschen | ein neuer Auftrag nimmt L aus der Gruppe | Connector entzieht allein, was der letzte Auftrag nennt |
| Alle | Aufträge von J, K und L vor und nach dem Löschen; Gruppe im Ziel | kein Auftrag trägt die externe Kennung der Gruppe; die Gruppe besteht weiter | Name bzw. Kennung im Auftrag gespeichert |

Den Lauf „verworfen und neu gestellt“ trägt
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), weil erst dort der Port dafür
entsteht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) ist eröffnet (die
Welle-Datei liegt flach unter `docs/plan/planning/`), und §3 nennt höchstens eines der sechs Module; sonst zerlegt der
Planner vorher je Modul, die Teile übernehmen die Positionen aus **Bezug**, und die Zuordnungstabelle in slice-490 §3
zieht ihren Träger nach. Die Module `kubernetes` und `azure` starten zusätzlich erst, wenn
[slice-575](slice-575-gemeinsames-zielsubjekt-zweier-paare-bei-kubernetes-und-azure-festlegen.md) in `done/` liegt: Er
legt fest, was gilt, wenn zwei Paare dasselbe Zielsubjekt betreffen, und trägt die Pflichtfälle dazu in §3 ein.

Voraussetzung ist zusätzlich
[slice-730](slice-730-verschwiegenes-beim-lesen-von-iam-zielen-festlegen.md) in `done/`: Er legt fest, wie der
Connector sein Leserecht am Ziel belegt, und trägt den Pflichtfall dazu in §3 ein. Dasselbe gilt für
[slice-779](slice-779-dauerhafte-speicherung-in-iam-zielen-festlegen.md): Er legt fest, wann eine gelesene Änderung
einen Absturz des Ziels übersteht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 braucht im Lauf ein zweites der sechs
  Module; der Planner teilt dann je Modul, und die Teile übernehmen die Positionen wie beim Start.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag. Ein Teil mit einem der Module
`aws-iam`, `aws-identity-center`, `google` oder `vault` geht erst nach `done/`, wenn
[slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md)
dort liegt und die Zellen aus §3 an diesem Ziel belegt sind.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Sechs Zielmodule sind mehr, als ein Lauf trägt; der Start verlangt die Zerlegung je Modul (§4). — **Ausgang:** bei der
  Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice baut ein Connector-Modul.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
