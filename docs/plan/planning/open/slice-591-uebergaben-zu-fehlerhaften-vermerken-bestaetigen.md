# Slice slice-591: Übergaben zu fehlerhaften Vermerken bestätigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-64](../../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) f), „Boundary
(Restore)“, „Negative (Bestätigung)“ ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) bis l) ·
[ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) Nr. 6

**Berührte Spec-Stellen:** `SPEC-979` Nr. 1 bis Nr. 8 (`AMC-SC-01` bis `AMC-SC-04`) · `SPEC-978` Nr. 8 a) und Nr. 9 c) ·
`SPEC-348` Nr. 1, Nr. 2 und Nr. 5 bis Nr. 8 · `SPEC-383` · `SPEC-202` Nr. 8 und Nr. 12 · `SPEC-382` Nr. 2 d) ·
`SPEC-987` · `SPEC-443` · `SPEC-057` (`SEC-531` (a)) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Security Officer sieht jede unbestätigte Übergabe seines Mandanten und bestätigt sie, nie eine zur eigenen
Person. Ist die betroffene Person nicht feststellbar, braucht es zwei Personen. Erst die wirksame Bestätigung beendet
den Vorbehalt.

**Herkunft:** [ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) und Lastenheft 0.116.0; Review
unter `docs/reviews/` (2026-12-22, `adr-0159-spec-0116`). Es gibt noch kein Release.

**Warum ein eigener Slice:** Er ist der einzige Teil mit Sicherheitskontext und Policy und braucht die Regeln zur selben
Person.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein REST-Adapter — die Referenzanwendung hat noch keinen; den Zugang nach `SPEC-981` baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) zusammen mit den übrigen
  REST-Positionen.
- Kein Beleg, dass Läufe und Übernahmen danach weitergehen —
  [slice-592](slice-592-quellenlaeufe-bis-zur-bestaetigung-anhalten.md) und
  [slice-593](slice-593-uebernahme-von-konten-bis-zur-bestaetigung-anhalten.md). Hier endet der Nachweis bei
  `confirmationPending`.
- Keine Bestätigung von Ständen mit unbekannten Urhebern — ein anderer Gegenstand, ihn tragen
  [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und
  [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ansicht und Bestätigung:** `ArchiveMarkConfirmationPort` hat eine Umsetzung in `open-iam-identity`. `pending`
      und `confirm` folgen `SPEC-979` Nr. 2 und Nr. 3 in der festgelegten Reihenfolge; eine Bestätigung wirkt auch auf
      die ersetzten Übergaben. Jede Abweisung steht im Audit.
- [ ] **Betroffene Person:** Sperre, Zurückhaltung und Ausnehmung bestimmen die Person nach `SPEC-979` Nr. 4. Nicht
      feststellbar verlangt zwei Personen, ein Ausfall ist `MARK_SUBJECT_UNVERIFIABLE`. Eine erste Bestätigung verfällt
      nach Frist und nach einem Start mit `RestoreNotice`.
- [ ] **Berechtigungen und Nachweis:** `archive.mark.read` und `archive.mark.confirm` stehen im Katalog, die zweite
      allein bei `security-officer` und in der Menge der vorbehaltenen Aktionen. Die Referenzanwendung bindet einen
      `SystemRoleProvider` mit zwei Personen je Mandant. Die zweite, die Vertretung, bestätigt in einem Fall allein
      ([LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)). `AMC-SC-01` bis
      `AMC-SC-04` bestehen gegen Double und Umsetzung; `BES-E2E-060`, `BES-E2E-064` und die Teile mit Bestätigung aus
      `QUE-E2E-057` und `QUE-E2E-058` laufen. Die Anleitung beschreibt die Bestätigung, dass die Vertretung ein zweiter
      Principal mit derselben Systemrolle ist, und `SPEC-978` Nr. 9 c).

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `POL-E2E-003` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht. Das gilt allein, wenn dieser Slice den `SystemRoleProvider` als erster von
      [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md),
      [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) und
      [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) in die Basiskomposition einbindet;
      sonst entfällt die Zeile mit Verweis auf den ersten.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/ports/open-iam-api/src/main/` | neu | `ArchiveMarkConfirmationPort` mit Ansicht und Ergebnis; Signaturstand |
| `iam/application/open-iam-identity/src/main/`, `iam/application/open-iam-provisioning/src/main/` | neu, update | Umsetzung; Vergleich der Ausnehmung mit den Konten der Person |
| Aktionskatalog in `blf-api` und `open-iam-api`, Policy der Referenzanwendung | update | Zwei Aktionen und ihre Zuteilung |
| `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep.kt`) | update | `archive.mark.confirm` in `RESERVED`; dort stehen heute vier andere Aktionen |
| `referenzanwendung/src/main/` (`Basiskomposition.kt`) | update | `SystemRoleProvider` an `DefaultAuthorizationStep`; heute übergibt die Komposition keinen. Er entsteht im ersten der Slices 793, 535 und 591, die folgenden nutzen ihn |
| `iam/testing/open-iam-testing/`, `tools/repo/ports/driving.tsv` | neu, update | `AMC-SC-01` bis `AMC-SC-04`, Double, Katalog |
| `referenzanwendung/` (`komposition/`, `src/durchstich/`) | update, neu | Bindung des Ports, E2E-Fälle |
| `docs/user/betrieb-restore.md` | update | Bestätigen, zwei Personen, Vertretung, Folgen bei nur einem Security Officer |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| `AMC-SC-01` | A und B mit je einer Übergabe, eine ersetzte, eine bestätigte | Übergabe eines anderen Mandanten sichtbar; ersetzte oder bestätigte weiter gelistet; `lostProtection` fehlt |
| `AMC-SC-02` | feststellbare fremde Person; Übergabe mit `supersedes` | Bestätigung ohne Wirkung auf die ersetzten; `subjects` bleibt; `CONFIRMED` fehlt im Audit |
| `AMC-SC-03` | nicht feststellbare Person; Frist genau, davor, danach; `RestoreNotice` | die erste wirkt allein; nicht feststellbar gilt als fremd; Frist nicht geprüft; erste übersteht den Restore |
| `AMC-SC-04` | jede Abweisung nach Nr. 3 a) bis e) und Nr. 4 d), einzeln und in Reihenfolge | je Prüfung entfernt; Vergleich allein der Principals; Ausfall gilt als nicht feststellbar; `OBJECT_NOT_FOUND` allein im Log |
| Vorbehalt und Vertretung | beide Personen mit der Rolle, je allein; ohne Rolle mit Erlaubnis der Policy; Rolle entzogen | `archive.mark.confirm` fehlt in `RESERVED`; Provider nicht gebunden; allein die erste Person zugeteilt |
| `SEC-531` (a) mit `BES-E2E-064` | ganz | die Gegenproben von `BES-E2E-064`; Betreiber bestätigt ohne Sicherheitskontext |
| `BES-E2E-060`, `QUE-E2E-057`, `QUE-E2E-058` | ohne die Läufe danach (slice-592) | die Gegenproben der Spezifikation |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein. Die E2E-Fälle laufen in
`make e2e-embedded`, solange es das Target der Identitätsszenarien nicht gibt; dieses baut
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md)
und [slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe)
liegen in
`done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-592](slice-592-quellenlaeufe-bis-zur-bestaetigung-anhalten.md) und
[slice-593](slice-593-uebernahme-von-konten-bis-zur-bestaetigung-anhalten.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Person bei Ausnehmungen (`SPEC-979` Nr. 4 c)) braucht
  einen eigenen Review; bis dahin gilt sie als nicht feststellbar, und zwei bestätigen.
- `in-progress` → `open` (blockiert): Die Bedingungen aus `SPEC-348` sind am Hauptcode nicht prüfbar.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Mandant mit einem einzigen Security Officer kann Vermerke zu gelöschten Personen nicht bestätigen; das ist
  zugesagt und steht in der Anleitung. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-api`,
`open-iam-identity`, `open-iam-provisioning` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/zugesagte-handlung-ohne-port` und
`BEO-ALL/eingabepruefung-vor-berechtigung`.

Alle berührten Sub-Areas GF.
