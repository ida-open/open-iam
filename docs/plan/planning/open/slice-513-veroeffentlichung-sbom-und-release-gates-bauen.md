# Slice slice-513: Veröffentlichung, SBOM und Release-Gates bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-008-release](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) Boundary, Negative ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
Boundary ·
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) Boundary ·
[LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) Negative ·
[LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) Happy, Boundary, Negative ·
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) Happy,
Boundary, Negative ·
[LH-FA-18](../../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) Happy,
Boundary, Negative ·
[LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft)
Happy, Boundary, Negative ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Happy, Boundary, Negative ·
[LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) Happy, Boundary,
Negative ·
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) Boundary,
Negative ·
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) ·
[LH-QA-16](../../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) ·
[LH-QA-17](../../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) ·
[LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) ·
[LH-QA-25](../../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) ·
[LH-QA-26](../../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-039` · `SPEC-040` · `SPEC-048` · `SPEC-049` · `SPEC-054` · `SPEC-056` · `SPEC-058` ·
`SPEC-059` · `SPEC-060` · `SPEC-061` · `SPEC-062` · `SPEC-063` · `SPEC-064` · `SPEC-065` · `SPEC-066` · `SPEC-067` ·
`SPEC-068` · `SPEC-069` · `SPEC-070` · `SPEC-071` · `SPEC-072` · `SPEC-073` · `SPEC-074` · `SPEC-079` · `SPEC-082` ·
`SPEC-088` · `SPEC-090` · `SPEC-099` · `SPEC-100` · `SPEC-101` · `SPEC-103` · `SPEC-105` · `SPEC-106` · `SPEC-107` ·
`SPEC-108` · `SPEC-109` · `SPEC-110` · `SPEC-111` · `SPEC-112` · `SPEC-113` · `SPEC-114` · `SPEC-115` · `SPEC-116` ·
`SPEC-118` · `SPEC-121` · `SPEC-122` · `SPEC-127` · `SPEC-150` · `SPEC-156` · `SPEC-167` · `SPEC-168` · `SPEC-169` ·
`SPEC-188` · `SPEC-189` · `SPEC-190` · `SPEC-194` · `SPEC-195` · `SPEC-196` · `SPEC-197` · `SPEC-198` — gelesen, nicht
geändert; Träger dieser Stellen nach slice-491 (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine Änderung ist ein eigener
Schritt des Architects.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-200`
· `SPEC-201` · `SPEC-202` · `SPEC-203` ohne Nr. 4 · `SPEC-204` · `SPEC-284` · `SPEC-285` · `SPEC-399` · `SPEC-400` ·
`SPEC-498` · `SPEC-499` · `SPEC-502` — gelesen, nicht geändert.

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

**Ziel:** Die Release-Kette veröffentlicht die Artefakte mit BOM, SBOM und Herkunftsnachweisen, fährt Consumer-Läufe,
API-Diff, Security-Review- und Supply-Chain-Gates und weist im Release-Nachweis je Gate den Laufnachweis aus.

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Weitere Kompositionen und ihre Suiten — sie trägt slice-512; die Release-Gates lesen deren Läufe.
- Der Restore-Test mit gemessenem RPO und RTO (`SPEC-203` Nr. 4, `SPEC-211`) — ihn trägt
  [slice-580](slice-580-wiederherstellung-der-datenhaltung-messen.md); der Start erlaubt hier höchstens ein
  neues Target. Das Release-Gate liest seinen Laufnachweis.
- Die Neubewertung von THR-031 — sie trägt slice-074.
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

- [ ] Veröffentlichung in ein isoliertes Test-Repository mit BOM, POM-Metadaten, SBOM je JAR und aggregierter SBOM;
      Maven- und Gradle-Consumer-Läufe für Kern und IAM-Module. `make library-first-e2e` fährt `LIB-E2E-001` bis
      `LIB-E2E-011` vollständig, je mit ihrer Kennung im `@spec`-Tag.
- [ ] Release-Gate mit API-/ABI-Diff (`make api-compatibility-check` nach `SPEC-081`), Security-Review (`SPEC-049`),
      Supply-Chain-Prüfung, Lastmessung, Fehlercode-Register mit Gegenprobe (`make usability-check` nach `SPEC-204`
      Nr. 2), Protokollen der Quickstart-Läufe nach `SPEC-204` Nr. 1 und Laufnachweisen.
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **Attributfragen in der Lastmessung** (`SPEC-203` Nr. 1): Der Bericht nennt je Operationsart die Zahl der Fragen
      `attribute.read` und `attribute.write` je Aufruf, die Dauer aller Entscheidungen der Policy und gesondert die der
      Attributfragen. `PERF-GATE-03` ist rot, wenn eine Angabe fehlt oder Fragen fehlen. Dazu misst der Lauf beim Modell
      der Installation `update` mit 50 Attributen: Zeit je Aufruf und wie lange Rechtezähler und Objektzeile gesperrt
      bleiben. Einen Zielwert gibt es dafür nicht; Vergleichswerte ohne Lastprofil nennt
      [slice-820](../in-progress/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md) §7. Die
      Messung ist in [`skalierungsmessung.md`](../../../../harness/sensors/skalierungsmessung.md) beschrieben, nicht in
      einer eigenen Datei: An dieser Beschreibung hängt der Re-Evaluierungs-Trigger von
      [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md).
- [ ] **Security-Fall:** `SEC-10` (`SPEC-057`): Eine nicht zugelassene Abhängigkeit im gemeinsamen JVM-Prozess lässt die
      Supply-Chain-Prüfung des Release-Gates fehlschlagen; die Dokumentation behauptet keine Sandbox der JVM.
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
| `build-logic/`, `blf/bom/`, `iam/bom/` | update | Publikation, BOM und SBOM |
| `tools/repo/`, `repo.mk` | neu | Release-Gates und ihre Targets, darunter `api-compatibility-check` und `usability-check` |
| `harness/README.md` §Sensors, `harness/sensors/` | update | Zeilen und Beschreibungen der Targets; die Leistungsmessung in `skalierungsmessung.md` |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-008-release](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und §3
nennt höchstens ein neues Target; sonst zerlegt der Planner vorher, die Teile übernehmen die Positionen aus **Bezug**,
und die Zuordnungstabelle in slice-490 §3 zieht ihren Träger nach.

**Eingang aus dem nativen Lauf:** Den Release-Gate `make native-e2e` (`SPEC-995` Nr. 6) und seinen Bericht nimmt dieser
Slice in die Release-Kette auf; gebaut hat ihn
[slice-601](slice-601-nativen-lauf-fuer-alle-artefakte-und-release-gate-bauen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 wächst im Lauf um ein zweites neues
  Target.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.
[slice-580](slice-580-wiederherstellung-der-datenhaltung-messen.md) liegt in `done/`, und der Release-Nachweis nennt
seinen Lauf mit RPO und RTO.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Release-Kette braucht Netz und Zugangsdaten außerhalb von `make gates`. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und Werkzeuge.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
