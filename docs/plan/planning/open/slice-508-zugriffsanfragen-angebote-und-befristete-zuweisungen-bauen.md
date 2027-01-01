# Slice slice-508: Zugriffsanfragen, Zugriffsangebote und befristete Zuweisungen bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) Happy, Boundary,
Negative ·
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) Happy, Boundary, Negative ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Negative ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) Happy, Boundary,
Negative ·
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0054](../../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-310` · `SPEC-323` · `SPEC-412` · `SPEC-413` · `SPEC-423` · `SPEC-424` · `SPEC-425` ·
`SPEC-433` · `SPEC-436` · `SPEC-437` · `SPEC-315` Nr. 5 e) · `SPEC-531` Nr. 1 und Nr. 4 (`BGW-SC-10`) · `SPEC-340` Nr. 1
b) (`OFFER_APPROVER`) — gelesen, nicht geändert; Träger dieser Stellen nach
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

**Ziel:** `open-iam-governance` setzt Zugriffsanfragen mit Genehmigung, Zugriffsangebote und befristete Zuweisungen
produktiv um, gebunden in der Referenzanwendung.
Die E2E-Fälle der produktiven Schreiber prüfen je Ereignis den Prozessbeginn im selben Commit
(`SPEC-465` Nr. 4, slice-738). Bei `AccessRequestChanged.v1` ist das Objekt `identityId`, bei
`DeputyshipChanged.v1` ist es `representedIdentityId` und bei `AccessOfferChanged.v1` ist es `offerId`.

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien `GOV-E2E` und `IDN-E2E` zu Anfragen, Zuweisungen, Vertretung und Angeboten — sie laufen in
  [slice-755](slice-755-rollen-zuweisungen-und-anfragen-im-e2e-belegen.md) und
  [slice-756](slice-756-zugriffsangebote-im-e2e-belegen.md).
- Funktionstrennung, Rezertifizierung und Berichte — sie trägt slice-509.
- Die Zugriffsschranke, `DIRECT`, `REVOKED` und `AccessGrantPort.revoke` mit `SEC-53` (h) —
  [slice-750](slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) baut sie vorher.
- Der Prozessbefehl `REQUEST_ASSIGNMENT` (`SPEC-401` Nr. 3 b)) — er prüft auch die Funktionstrennung;
  [slice-616](slice-616-prozessbefehl-request-assignment-bauen.md) baut ihn auf dem Antragsweg dieses Slice.
- Die Vertragsfälle der Ports — sie tragen slice-229 bis slice-234; dieser Slice liefert die Umsetzung, gegen die sie
  laufen.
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

- [ ] `AccessRequestPort` und `AccessOffers` haben eine Umsetzung in `open-iam-governance`; die Vertragsfälle laufen
      gegen sie. Der produktive Angebotsweg bindet den Stand `Offers` aus
      [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
      und belegt SEC-53 (j) gemäß [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md):
      Löschen des Angebots und Setzen von `approvalRequired = false`
      führen beim anschließenden Prozessbefehl jeweils zu `OWN_ADVANTAGE_REJECTED`. Die Gegenprobe aus der
      Fitnessfunktion „Suche nach dem Angebot ohne Menge“ wird im Durchstich rot. Benannte Genehmigende eines Angebots
      erhalten Ruheeinträge (§3, Zellen G).
      `APPLIED` vereinigt Vorschlagende und Freigebende in `Offers` jeder Art, die das Angebot vorher oder nachher
      nennt. Vormerken, Beginn, Verlängerung und Ablauf schreiben über den Einzelschreiber von `iam_access_grant` mit
      `CauseSet`, je Weg ein Fall, rot unter „Weg vereinigt nicht“. Die Einrichtung vereinigt `unknown` in `Offers`
      jeder genannten Art (`SEC-53` (g)).
- [ ] Beginn, Ende und Ausfall befristeter Zuweisungen laufen mit steuerbarer Uhr über die Hintergrundarbeit. Austritt,
      Fristende und Widerruf entziehen einen Zugriff auch dann, wenn eine Validierung danach verletzt ist (§3, Zellen
      V).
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
| `iam/application/open-iam-governance/src/` | neu | Anfragen, Angebote, Fristen |
| `referenzanwendung/src/main/` | update | Bindung des Governance-Moduls |
| `referenzanwendung/src/durchstich/` | update | SEC-53 (j) an der produktiven Angebotsänderung mit aktivem Modell, beiden Änderungen und dem Prozessausgang nach [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md). |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Entzug trotz Validierung** (`SPEC-461` Nr. 3 d)). Die Wege entfernen Beziehungen über den `ObjectWriter` mit
`validations = NONE` aus [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md).

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| V1 | Validierung der Quelle trifft nach dem Entzug zu; je ein Lauf: Austritt mit `LEFT` von Hand und fällig, Fristende, `AccessGrantPort.revoke`, Anfrage `REVOKE` | die Beziehung ist entfernt; kein `VALIDATION_RULE_REJECTED`, `evaluations` nennt keine Validierung | je Weg `APPLY` statt `NONE` | U; D für Austritt und Fristende |
| V2 | wie V1, die Auswertung der Validierung würde scheitern | wie V1 | Auswertung läuft vor dem Entzug | U |
| V3 | Gegenproben: Beginn und Anlage eines Zugriffs unter einer zutreffenden Validierung; `deleteRelation` an demselben Zugriff | `VALIDATION_RULE_REJECTED` | `NONE` auf jedem Weg des Moduls | U |

**Ruheeinträge** (`SPEC-340` Nr. 1, Art `OFFER_APPROVER`). Den Austritt baut
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md);
dieser Slice meldet ihm die Stellungen und schreibt den Eintrag, wenn sie später entstehen. Stufe U ist `make test`, D
`make e2e-embedded`.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| G1 | Austritt mit `LEFT` einer Person mit zwei Principals, beide als Genehmigende einer Stufe `NAMED` genannt | je Principal und Angebot ein Eintrag im Commit des Austritts | allein der erste Principal; Meldung fehlt | U, D |
| G2 | Angebot nennt eine schon ausgetretene bzw. gelöschte Person, bei Anlage und bei Änderung der Stufe | Eintrag im Commit des Angebots | Eintrag allein beim Austritt; allein bei der Anlage | U |
| G3 | Gegenproben: Stufe ohne `NAMED`; Übergang nach `DISABLED` ohne `LEFT`; Angebot eines anderen Mandanten | kein Eintrag | je Bedingung eine Auslassung | U |
| G4 | Schreiben des Eintrags scheitert | Angebot bzw. Austritt wird nicht festgeschrieben | Eintrag in eigener Transaktion | U |

**Nicht lesbare Zeile einer fälligen Einheit** (`BGW-SC-10`, `SPEC-315` Nr. 5 e)), Aufbau, Erwartung und rote Mutation
in [slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) §3. Die Zellen
laufen in `make test` gegen die Umsetzungen dieses Slice:

| Zellen | Arbeit | Inhalt |
|---|---|---|
| NP-1 bis NP-4 | `ASSIGNMENT_DUE`, `GOVERNANCE_DUE`, `REQUEST_EXECUTION` | übrige Einheiten laufen, Meldung mit `iam.work.row.unreadable`, Heilung, Ausfall der Datenhaltung; bei `ASSIGNMENT_DUE` ist die nicht lesbare Einheit ein Beginn |
| NP-6 | `ASSIGNMENT_DUE`, Zuweisung und Zugriff | fälliges Ende wirkt trotz nicht lesbarer Urheber; ohne lesbare Spalten für das Ende bleibt es und ist gemeldet |
| NP-16 | `ASSIGNMENT_DUE`, Sicherheitssperre | eine andere, nicht lesbare Zuweisung derselben Identität hält weder Ende noch Sperre auf und verliert kein Recht |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) (Entzug ohne Validierung), slice-234, slice-507
(`RoleCatalogPort` für `SPEC-413`), slice-623 (Austritt mit Ruheeinträgen) und
[slice-750](slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) (Zugriffsschranke) liegen in `done/`.
[slice-831](slice-831-beziehungen-trotz-beschaedigtem-regelpaket-entfernen.md) liegt in `done/`:
Der Entzug gelingt auch, wenn ein aktives Regelpaket nicht lädt.
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md)
liegt in `done/`; seine Vertragsfälle gelten für die fälligen Zuweisungen.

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

- Die Position [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Negative hängt zusätzlich an
  Prozessbefehlen (slice-354 bis slice-356, slice-381). —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice baut `open-iam-governance`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
