# Slice slice-565: Bindung beim Einschränkungsprotokoll und Wiederanwenden als `unknown` bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Gegenstand setzt das
Einschränkungsprotokoll aus
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) voraus, das in
dieser Welle liegt.

**Bezug:** [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) ·
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5 und Nr. 6.

**Berührte Spec-Stellen:** `SPEC-984` Nr. 1 a) und Nr. 4 · `SPEC-982` Nr. 1 · `SPEC-983` Nr. 1 · `SPEC-428` Nr. 8 a)
(`keeps_restriction_log`) · `SPEC-446` Nr. 5 · `SPEC-341` Nr. 1 i) (Zeilen zu `RestrictionLogArchive` und
`IamRestrictionLedger`) · `SPEC-402` Nr. 2 (`OPERATION`) und Nr. 7 l) · `SPEC-362` Nr. 5 a) · `SPEC-411` Nr. 1 ·
`SPEC-366` Nr. 1.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Bau-Träger der Folgepflicht von
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5 und 6,
festgelegt in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3,
Zeile F01c.

**Bedrohung, im Wortlaut**
([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5): Entzieht P
im Verlustfenster einen eigenen Zugriff, schriebe das Anwenden von `ACCESS_END` nach einem Restore die Kantenmenge ohne
P, wenn es mit leerem `OPERATION` schreibt, und ein Prozess legte den Zugriff danach für P an. Und ein Prozess ohne das
Modul, das das Einschränkungsprotokoll führt, bediente vor dem Anwenden ausstehender Einträge.

**Ziel:**

- Jede Transaktion, die nach einem Restore einen Eintrag der Ablage wieder anwendet, führt `causes` mit `unknown`, für
  jede Art außer dem Löschprotokoll (das trägt `unknown` schon nach
  [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md)): Einschränkungsprotokoll mit
  `SECURITY_HOLD`, `HOLD_RELEASE`, `LEFT`, `PRINCIPAL_LINK_END`, `ASSIGNMENT_END` und `ACCESS_END`, Vermerke jeder
  Kategorie und Vertrauensstände.
- Steht im Mandanten ein Eintrag des Einschränkungsprotokolls aus, ist jedes Modul des Verzeichnisses Pflicht. Der
  Kern bewertet das ohne IAM-Kennung über `keepsRestrictionLog`, `restrictionLogPending(tenantId)` und das Merkmal
  `keeps_restriction_log` im Verzeichnis.
- Die Zeilen der Tabelle `requiredPorts` zu `RestrictionLogArchive` und `IamRestrictionLedger` gelten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Führen und Anwenden des Einschränkungsprotokolls selbst —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md).
- Modulverzeichnis, Bindung beim Löschprotokoll, übrige Zeilen von `requiredPorts` und Austragen —
  [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md).
- `unknown` beim Anwenden des Löschprotokolls —
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
  nach [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Wiederanwenden: je Art der Ablage (jede `kind` des Einschränkungsprotokolls, jede Kategorie der Vermerke,
      Vertrauensstand) ein Einheitsfall, dass jeder geschriebene Stand und jede Ausgabe `unknown` trägt; `ACCESS_END` im
      Verlustfenster mit Prozess für P endet `CAUSES_MISSING`. Rot unter „Wiederanwenden mit leerem `OPERATION`“.
      Überholt das Einschränkungsprotokoll beim Anwenden den letzten Auftrag, der ein Mitglied noch schützt, führt
      dessen Schutzlage `unknown` (`SPEC-365` Nr. 4 g),
      [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2); rot unter „Überholen
      vereinigt nicht“.
- [ ] Bindung beim Einschränkungsprotokoll: Initialisierungsfall mit ausstehendem `ASSIGNMENT_END`, Komposition ohne
      `open-iam-access`: `PORT_NOT_CONFIGURED` ohne Schreiben, kein Auftrag aufgenommen; ohne `open-iam-identity`
      ebenso; nach dem Anwenden durch eine vollständige Komposition initialisiert sie. Rot unter „Bindung allein beim
      Löschprotokoll“ und „ohne führenden Teilnehmer nichts ausstehend“. Kernfall in `blf-engine` mit einem
      Test-Teilnehmer ohne IAM, der `keepsRestrictionLog` bejaht und einen Eintrag meldet: `PORT_NOT_CONFIGURED` für ein
      fehlendes Modul des Verzeichnisses; Verzeichnis mit `keeps_restriction_log` und ungebundenem Port:
      `PORT_NOT_CONFIGURED`. Rot unter „Kern prüft einen Modul- oder Typnamen“.
- [ ] Verlangte Ports des Einschränkungsprotokolls: `open-iam-identity` mit eingeschalteter Ablage ohne
      `RestrictionLogArchive` und `open-iam-access` mit registriertem `identity` ohne `IamRestrictionLedger`:
      `PORT_NOT_CONFIGURED` mit dem Namen des Ports. Rot unter „Teilnehmer nennt den Ablage-Port nicht in
      `requiredPorts`“.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] Doku-Update: Die Anwenderdokumentation nennt die Voraussetzung aus
      [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (mit
      Einträgen im Einschränkungsprotokoll bindet jeder Prozess das Modul, das das Protokoll führt).
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung ist ebenfalls eine Antwort in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5 und 6 stehen |
| `blf/ports/blf-api` | update | `keepsRestrictionLog`, `restrictionLogPending` am Teilnehmer |
| `blf/core/blf-engine` | update | Bindung beim Einschränkungsprotokoll, Merkmal `keeps_restriction_log` im Verzeichnis |
| `iam/application/open-iam-identity`, `open-iam-access` | update | Teilnehmer, `requiredPorts`, Wiederanwenden mit `unknown` |
| Wiederanwenden der Vermerke und Vertrauensstände | update | `causes` mit `unknown` |
| Testquellen von `blf-engine` und der IAM-Module | neu | Fälle aus §2 |
| Anwenderdokumentation unter `docs/user/` | update | Voraussetzung der Bindung |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md),
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) und
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) liegen in `done/`.
Die Lesungen
des Schritts ([slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)) setzt
dieser Slice nicht
voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Wiederanwenden der Vermerke und Vertrauensstände liegt
  in Wegen außerhalb von slice-534; dann geht der erste Liefer-Punkt in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Das Einschränkungsprotokoll erhält einen Teilnehmer außer `open-iam-identity` und
  `open-iam-access`, oder die Ablage eine weitere Art (Re-Evaluierungs-Trigger von
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fälle aus §2 sind grün und unter ihren Mutationen rot, der Kern nennt keinen Modul- oder Typnamen des IAM, und §7
enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- slice-534 baut das Anwenden der Einträge; schreibt er dabei `OPERATION` ohne `unknown`, ändert dieser Slice dessen
  Code. Die Reihenfolge ist im Start-Trigger festgelegt; der Plan von slice-534 nennt diesen Slice in §1 als Nachfolger.
  **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation` (offen) — der Kernfall ist rot, sobald der
Kern einen Modul- oder Typnamen prüft; `BEO-ALL/urheberregeln-oeffnen-ketten` (verkörpert) — je Art der Ablage ein Fall.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
