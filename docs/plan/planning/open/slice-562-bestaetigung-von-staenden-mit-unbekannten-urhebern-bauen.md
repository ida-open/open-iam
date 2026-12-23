# Slice slice-562: Bestätigung von Ständen mit unbekannten Urhebern bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 d).

**Berührte Spec-Stellen:** `SPEC-994` Nr. 1 bis 11 (`CNF-01` bis `CNF-08`) · `SPEC-402` Nr. 2 (`CAUSES_CONFIRMATION`),
Nr. 6, Nr. 7 b) und d), Nr. 8 · `SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) · `SPEC-403` Nr. 4 · `SPEC-348` Nr. 1, 8
und 12 · `SPEC-383` · `SPEC-389` · `SPEC-129` · `SPEC-123` · `SPEC-279` · `SPEC-399` (`CAU-E2E-22`, `CAU-E2E-21` e) nach
der Bestätigung) · `ARC-088`.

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
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (Konsequenzen: „danach der Bau“),
festgelegt in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md).

**Ziel:** `unknown` ist ein Zustand mit Ausgang. Zwei Personen bestätigen die Stände eines Gegenstands (Objekt,
Relationsart oder Mitglied) über den Driving Port `UnknownCausesPort` (`list`, `preview`, `propose`, `approve`,
`reject`, `withdraw`). `approve` sperrt die Träger mit `StandCauseStore.lockForConfirm`, bildet den Digest unter der
Sperre neu und ersetzt `unknown` mit `StandCauseStore.confirm(…, expected)` durch Vorlegende und Freigebende; der
Träger führt `confirmedFrom`. Danach sind beide auslösend für jede Wirkung, die den Stand liest. Jede Frage an die
Policy nennt den Gegenstand in der Form nach `SPEC-994` Nr. 4, und `list` nennt allein Gegenstände, an denen
`causes.unknown.read` erlaubt ist (`CNF-08`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Stände selbst und die Ersatzmengen — `slice-061` (Positionen, Kantenmengen, Zuweisungslagen; die Lesungen im
  Schritt `slice-566`), `slice-315` (`Link`), `slice-561` (`Offers`) und `slice-563` (`Protection`);
  dieser Slice bestätigt, was sie schreiben (§4).
- Das Bestätigen des unbestimmten Werts selbst durch eine dritte Person —
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md), der `confirmers` aus diesem Slice liest.
- Eine Oberfläche oder ein Kommandozeilenwerkzeug für die Bestätigung — der Port ist der Vertrag; eine Bedienung gehört
  zur Referenzanwendung und ist nicht Teil von
  [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).
- Eine Bestätigung des Bestands in einem Lauf über viele Gegenstände —
  [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) verlangt je Gegenstand eine Vorlage
  (Konsequenzen, Negativ).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Träger: `StandCauseStore.lockForConfirm` und `confirm` mit `expected` in beiden Persistenzadaptern;
      `PERS-CT-29`: `confirm` ersetzt allein `unknown`, lässt einen bekannten Eintrag W stehen, setzt `confirmedFrom`
      und bleibt im Mandanten; es ergänzt `confirmedBy` um V und F, und `confirmers` nennt genau sie, ohne Bestätigung
      niemanden (`SPEC-441` Nr. 4 g),
      [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6); eine Position
      mit unbestimmtem Wert ist ein Stand, ihre Urhebermenge wird bestätigt, der Wert bleibt unbestimmt (`SPEC-994`
      Nr. 1); `unite` entfernt nichts, auch nicht `unknown`; `lockForConfirm` wartet auf einen offenen
      `unite`, ein `unite` wartet auf die offene Sperre; `confirm` mit veraltetem `expected` ist `CONFLICT` ohne
      Schreiben. Rot, wenn die Sperre nicht exklusiv ist, `confirm` ohne Vergleich schreibt oder W verliert.
- [ ] Port und Use Case: `UnknownCausesPort` in `blf-api`, Umsetzung in `blf-engine`, mit Vorschau und `previewDigest`,
      Rechten, Ausschlüssen, Audit `CAUSES_CONFIRMATION` und Mandantenbindung. Fälle `CNF-01` (Bestätigung eines Objekts
      samt Position ohne Träger, vorgemerktem Zugriff und `Link`), `CNF-02` (Angebots- und Schutzlage, Ausschluss der
      Person mit Beziehung der Art bzw. Wert des Attributs), `CNF-03` (bestätigt ab Version über `confirmedFrom`),
      `CNF-04` (nebenläufiger Übergang und zwei gleichzeitige `approve`), `CNF-05` (Ausschlüsse und Rechte,
      `CAUSES_CONFIRMATION_OPEN`, `reject`, `withdraw`, `CAUSES_CONFIRMATION_INVALID`), `CNF-06` (Mandant) und `CNF-08`
      (Form der Anfrage je Gegenstand, Filter und Zählung von `list`, Gegenstand der Vorlage bei `approve`, `reject` und
      `withdraw`), je mit
      der roten Mutation aus der Fitness Function von
      [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).
- [ ] Durchstich: `CNF-07` (Restore mit angewandtem Löschprotokoll, Bestätigung des betroffenen Objekts, Zuweisung aus
      einem Prozess) und `CAU-E2E-22` (Urheber der Bestätigung: keine Rolle an eine Identität von V,
      `OWN_ADVANTAGE_REJECTED` auditiert, kein Ereignis und kein Auftrag aus der Bestätigung; rot, wenn V nicht
      eingeht), dazu `CAU-E2E-21` e) nach der Bestätigung: V und F, deren Identitäten das Attribut E nicht tragen,
      bestätigen die Schutzlage, danach schreibt ein Prozess E an U und an X; rot, wenn `confirm` `unknown` stehen
      lässt ([ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md); der Teil davor liegt bei
      [slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md)), in `make e2e-embedded`.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] Doku-Update: Die Anwenderdokumentation nennt die Grenze aus
      [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (in einem kleinen Mandanten
      bleibt bei vielen Betroffenen niemand, der bestätigen darf; fail-closed).
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] **E2E-Szenarien:** `POL-E2E-003` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht. Das gilt allein, wenn dieser Slice den `SystemRoleProvider` als erster von
      [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md),
      [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) und
      [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) in die Basiskomposition einbindet;
      sonst entfällt die Zeile mit Verweis auf den ersten.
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
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) stehen in `SPEC-994` |
| `blf/ports/blf-api` | update | `UnknownCausesPort`; `lockForConfirm`, `confirm` und `confirmers` am `StandCauseStore`; Aktionen `causes.*`, Fehlercodes |
| `blf/adapters/driven/blf-persistence-postgresql`, In-Memory-Persistenz in `blf/testing/blf-testing` | update | Sperre und Vergleich in `confirm`, `confirmedBy` und `confirmers`; Fälle in `PERS-CT-29` |
| `blf/core/blf-engine` | update | Use Case der Bestätigung: Vorschau, Digest, Rechte, Ausschlüsse, Vorlage, Audit |
| `referenzanwendung/src/main/` (`Basiskomposition.kt`) | update | `SystemRoleProvider` mit zwei Personen je Mandant für `CNF-07`; heute übergibt die Komposition keinen. Slice 535 und 591 nutzen ihn |
| `blf/core/blf-security` | update | `causes.confirm.approve` in `RESERVED` (`DefaultAuthorizationStep.kt`); Prüfung der Systemrolle und der Ausschlüsse nach `SPEC-348` Nr. 5, 8 und 12 |
| Testquellen von `blf-engine`, Durchstich-Tests | neu | `CNF-01` bis `CNF-07`, `CAU-E2E-22` |
| Anwenderdokumentation unter `docs/user/` | update | Grenze im kleinen Mandanten |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-561](slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md)
und [slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) liegen in `done/`; mit ihnen
stehen alle Arten von Stand nach `SPEC-994` Nr. 1, die `CNF-01` und `CNF-02` bestätigen. Die CNF-Fälle
prüfen diese Kernstände. Die Durchstiche SEC-53 (j), (k) und (m) liegen bei den produktiven Aufrufern in Welle 005.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Port und Use Case (zweiter Liefer-Punkt) gehen nicht in
  einem Review durch; dann zuerst Träger und Port ohne Durchstich, der Durchstich in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Eine Art von Stand kommt hinzu, die `SPEC-994` Nr. 1 keinem Gegenstand zuordnet
  (Re-Evaluierungs-Trigger von [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)); dann
  folgt die Zuordnung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`CNF-01` bis `CNF-07` und `CAU-E2E-22` sind grün und unter ihren Mutationen rot, `PERS-CT-29` belegt Sperre und
Vergleich. Der tatsächliche gemeinsame Port-/Adapter-Vertragsbericht nach SPEC-081 führt die vollständigen
Bestätigungsanteile und den tatsächlich erhaltenen Basis-/Link-/Offers-/Protection-Vertragsbestand. Erst
bei vollständig beobachteter Fallmenge endet der Teil-Vermerk beider Adapter; §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `CNF-04` verlangt eine erzwungene Reihenfolge zweier Transaktionen gegen PostgreSQL; ein Fall, der nur zufällig
  nebenläufig läuft, belegt die Sperre nicht. **Ausgang:** bei Closure.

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
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` (offen) — die Sperre der Freigabe steht im Port (`lockForConfirm`), und
`CNF-04` belegt sie nebenläufig.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
