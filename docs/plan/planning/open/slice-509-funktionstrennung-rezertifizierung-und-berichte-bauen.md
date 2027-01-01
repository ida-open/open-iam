# Slice slice-509: Funktionstrennung, Rezertifizierung und Berechtigungsberichte bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
Boundary ·
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) Happy, Boundary, Negative ·
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) Happy, Boundary, Negative ·
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) Happy, Boundary, Negative ·
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) ·
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-311` · `SPEC-312` · `SPEC-313` · `SPEC-316` · `SPEC-318` · `SPEC-324` · `SPEC-325` ·
`SPEC-326` · `SPEC-333` · `SPEC-340` Nr. 1 c) (`REVIEWER`) — gelesen, nicht geändert; Träger dieser Stellen nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine
Änderung ist ein eigener Schritt des Architects.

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

**Ziel:** `open-iam-governance` setzt Funktionstrennung mit Ausnahmen, Rezertifizierungskampagnen und
Berechtigungsberichte produktiv um; die Governance-E2E laufen in der Basiskomposition.
Die E2E-Fälle der produktiven Schreiber prüfen den Prozessbeginn im selben Commit bei
`SodConflictDetected.v1` an `identityId`, bei `RecertificationCampaignChanged.v1` und
`RecertificationEscalated.v1` jeweils ohne Objekt (`SPEC-465` Nr. 4, slice-738).

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die einzelnen Szenarien zu Funktionstrennung, Kampagnen und Berichten — sie laufen in
  [slice-757](slice-757-funktionstrennung-rezertifizierung-und-berichte-im-e2e-belegen.md); hier steht der Lauf der
  Pflichtfälle als Rahmen.
- Anfragen, Angebote und befristete Zuweisungen — sie trägt slice-508.
- Die Governance-E2E in weiteren Kompositionen — sie trägt slice-512.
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

- [ ] `RecertificationPort` und die Prüfung der Funktionstrennung haben eine Umsetzung; die Vertragsfälle laufen gegen
      sie. Weist ein Prozess eine Rolle zu, umfassen die Urheber der Wirkung auch die Zuweisungslagen, die diese
      Prüfung liest (`SPEC-402` Nr. 7 f)). Zelle W-5 in §3 belegt es in `make e2e-embedded`.
      Prüfende einer nicht geschlossenen Kampagne erhalten Ruheeinträge (§3, Zellen P). Der automatische Entzug entfällt
      nach einem Restore allein bei Kampagnen aus der Sicherung (§3, Zellen A). Der Entzug eines Zugriffs aus
      einer Kampagne gelingt auch bei verletzter Validierung (§3, Zelle V1). Der Weg schreibt über den Einzelschreiber
      von `iam_access_grant` mit `CauseSet`; ein Fall ist rot unter „Weg vereinigt nicht“.
- [ ] Die Pflichtfälle nach [LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) laufen
      in der Basiskomposition mit steuerbarer Uhr.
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
- [ ] **E2E-Szenarien:** `POL-E2E-029`, `POL-E2E-041` laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht.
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
| `iam/application/open-iam-governance/src/` | update | Funktionstrennung, Kampagnen, Berichte |
| `referenzanwendung/src/` | update | Bindung und Governance-E2E |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Zelle W-5** (`SEC-53`, „beendete eigene Rolle in Funktionstrennung“;
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Fitness Function), übernommen
aus [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md), Stufe E2E. Rolle A
steht mit Rolle B in Funktionstrennung:

| Fall | Erwartung | Rote Mutation |
|---|---|---|
| U beendet die eigene Rolle A; ein Prozess aus Vs Ereignis weist U die Rolle B zu | `OWN_ADVANTAGE_REJECTED`, keine Rolle | „Prüfung der Funktionstrennung bringt keine Menge“; „Zuweisungsschranke vereinigt die Zuweisungslage nicht“ |
| wie oben, U hielt A an einer anderen Identität derselben Person | wie oben | Lagen allein an der genannten Identität gelesen |
| Gegenprobe: X statt U beendet A | U erhält B | Urheber X zählt als Begünstigter |

**Entzug trotz Validierung** (`SPEC-461` Nr. 3 d)). Die Wege entfernen Beziehungen über den `ObjectWriter` mit
`validations = NONE` aus [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md).

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| V1 | Validierung der Quelle trifft nach dem Entzug eines Zugriffs zu; je ein Lauf: Entscheidung `REVOKE`, `autoRevoke` | die Beziehung ist entfernt; kein `VALIDATION_RULE_REJECTED`, `evaluations` nennt keine Validierung | je Weg `APPLY` statt `NONE` | U, D |

**Automatischer Entzug nach einem Restore** (`SPEC-312` Nr. 8 b), `SPEC-428` Nr. 6). Die Initialisierung übergibt dem
Teilnehmer die wiederhergestellten Mandanten, je `restoreId` einmal wirksam; beides baut
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md). Stufe U.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| A1 | Mandant C nach dem Restore angelegt, Kampagne mit `autoRevoke` in C; danach Start mit derselben Angabe | der automatische Entzug bleibt; die offene Kampagne eines wiederhergestellten Mandanten verliert ihn beim ersten Start | Schritt wirkt auf jede offene Kampagne | U |
| A2 | Kampagne mit `autoRevoke` in einem wiederhergestellten Mandanten nach dem ersten Start angelegt; danach Start mit derselben Angabe | der automatische Entzug bleibt | Schritt wirkt bei jedem Start | U |

**Ruheeinträge** (`SPEC-340` Nr. 1, Art `REVIEWER`). Den Austritt baut
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md);
dieser Slice meldet ihm die Stellungen und schreibt den Eintrag, wenn sie später entstehen. Stufe U ist `make test`, D
`make e2e-embedded`.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| P1 | Austritt mit `LEFT` einer Person mit zwei Principals, beide als Prüfende einer offenen Kampagne genannt | je Principal und Kampagne ein Eintrag im Commit des Austritts | allein der erste Principal; Meldung fehlt | U, D |
| P2 | Kampagne wird angelegt oder geändert und nennt eine schon ausgetretene bzw. gelöschte Person | Eintrag im Commit der Kampagne | Eintrag allein beim Austritt | U |
| P3 | Gegenproben: Kampagne geschlossen; Übergang nach `DISABLED` ohne `LEFT`; Kampagne eines anderen Mandanten | kein Eintrag | je Bedingung eine Auslassung | U |
| P4 | Schreiben des Eintrags scheitert | Kampagne bzw. Austritt wird nicht festgeschrieben | Eintrag in eigener Transaktion | U |

**`POL-E2E-047`** (`SPEC-399`) läuft hier als Ganzes, mit Kampagne, Austrittsdatum und Ausnehmung ohne bekannte
Urheber; [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md)
hat die Zellen
B bis F zur Berechnung vorher belegt, F dabei mit einem vorgemerkten Zugriff. F mit einer offenen Anfrage als letzter
Beziehung des Wegs läuft am ganzen Weg erst hier.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-507 und slice-508 liegen in `done/`, ebenso
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Zellen A) und
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md): Ohne slice-628 werden die Werte in
`POL-E2E-047` nach dem Neuschreiben nicht wieder bestimmt.
[slice-831](slice-831-beziehungen-trotz-beschaedigtem-regelpaket-entfernen.md) liegt in `done/`:
Der Entzug gelingt auch, wenn ein aktives Regelpaket nicht lädt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 nennt im Lauf mehr als zwei Ports mit
  neuer Umsetzung; der Planner teilt dann je Port.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  Boundary verlangt neben der Rezertifizierung Fristende und Widerruf aus slice-508. — **Ausgang:** bei der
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-governance` und
die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
