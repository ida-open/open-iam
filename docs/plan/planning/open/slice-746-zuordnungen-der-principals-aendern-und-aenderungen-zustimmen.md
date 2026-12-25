# Slice slice-746: Zuordnungen der Principals ändern und Änderungen zustimmen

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
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis h) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und k) ·
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Berührte Spec-Stellen:** `SPEC-346` Nr. 4 bis Nr. 6, Nr. 8 (offene Anforderungen), Nr. 9 und Nr. 10 · `SPEC-428`
Nr. 3 d) · `SPEC-349` Nr. 2 bis Nr. 7 · `SPEC-348` · `SPEC-350` · `SPEC-353` · `SPEC-382` Nr. 4 · `SEC-40` — gelesen,
nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `PrincipalLinkPort` hat eine Umsetzung der schreibenden Operationen: `LINK`, `RELINK`, `UNLINK`, Anforderung,
Zustimmung, Ablehnung und Rücknahme.

**Herkunft:** [Review](../../../reviews/2026-12-24-spec-382-aussteller-review.md): Die Spezifikation legt das Verhalten
fest, aber kein Slice baut es. Geprüft am 2026-12-24 in `open/`, `next/`, `in-progress/` und `done/`:
[slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md) baut allein die Abfrage und schließt das
Schreiben aus; kein anderer Plan nennt die Operationen als Gegenstand.

**Ist, geprüft am Code von `main` am 2026-12-24:** Port, Typen und die Audit-Form stehen in `open-iam-api` und
`blf-api`. `open-iam-identity` hat die Tabellen `iam_principal_link` und `iam_principal_state`, liest Zuordnungen und
löst sie beim Löschen aus der Ablage. Die Tabellen der Anforderungen und jeder Schreibweg über den Port fehlen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien `GOV-E2E-016`, `-017` und `-019` —
  [slice-758](slice-758-personenregeln-ueber-alle-handlungen-im-e2e-belegen.md); sie brauchen auch Rollenpflege,
  Quellenlauf, Löschen und das Wiederöffnen.
- Keine Abfrage (`get`, `list`, `findByPrincipal`) —
  [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md); er wird nicht ausgeweitet, weil er das
  Schreiben als anderen Gegenstand ausschließt.
- Kein Wiederöffnen des Startzustands durch den Betreiber (`PrincipalBootstrapPort`, `SPEC-347`) — ein eigener Port ohne
  Sicherheitskontext mit eigener Tabelle; [slice-749](slice-749-startzustand-durch-den-betreiber-wieder-oeffnen.md) baut
  ihn danach. Bis dahin ist eine direkte Änderung nur im Startzustand zulässig.
- Kein Anwenden des Einschränkungsprotokolls nach einem Restore —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md).
- Kein Benennen einer Verantwortlichen — [slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md); hier
  zählt allein die Person, die `LINK` und `RELINK` ergeben.
- Keine Transportabbildung über HTTP (`SPEC-351`) — sie kommt mit `wave-007-kompositionen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Direkte Änderung:** `change` führt `LINK`, `RELINK` und `UNLINK` im Startzustand aus und beendet ihn mit der
      zweiten Person; danach verlangt sie eine Zustimmung.
- [ ] **Anforderung mit Zustimmung:** `requestChange`, `approveChange`, `rejectChange` und `withdrawChange` samt Verfall
      und Entfall, auch nach einem Restore mit Angabe, je mit genau einem Endzustand.
- [ ] **Vertrag im Testkit:** Vertragsfälle zu beiden laufen gegen Double und Umsetzung, die Fälle der Gleichzeitigkeit
      nach `SPEC-349` Nr. 5 an PostgreSQL.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `iam/application/open-iam-identity/src/main/` (`PrincipalRecords.kt`, Umsetzung von `PrincipalLinkPort`) | update / neu | Schreibende Operationen, Startzustand, Audit |
| `iam/application/open-iam-identity/src/main/` (Paket `adapter.driving`) | neu | Worker für den Verfall |
| `iam/application/open-iam-identity/src/main/resources/META-INF/open-iam/schema/open-iam-identity.yaml` | update | Tabellen `iam_principal_request` und `iam_principal_request_entry` |
| `iam/application/open-iam-identity/src/main/` (`IdentityMutationParticipant.kt`, `IdentityLifecycleRecorder.kt`) | update | Entfall offener Anforderungen beim Löschen, bei der Sicherheitssperre und nach einem Restore (`applyRestore`); Ruheeinträge bei `LINK` und `RELINK` |
| `iam/testing/open-iam-testing/src/main/` | neu | Vertrag der Änderung und Double |
| `iam/application/open-iam-identity/src/test/` | update | Einheitsfälle, Vertragslauf |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Schema, Fälle der Gleichzeitigkeit |
| `docs/user/identitaeten-verwalten.md` | update | Erste Zuordnungen, Zustimmung, Ausgänge einer Anforderung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix zu ausgeschlossenen Zeichen** (`SPEC-382` Nr. 4), am 2026-12-24 festgelegt; die Zellen zu den übrigen Sätzen
ergänzt der Planner vor `next` (§4):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z1 | `LINK` mit `issuer` je mit Surrogat, U+FFFF, U+FDD0, U+0000 bzw. `principalId` je mit Surrogat, U+FFFF, U+FDD0; direkt und in einer Anforderung | `PRINCIPAL_LINK_INVALID`, ein Ereignis `REJECTED` ohne `issuer` und `principalId`, keine Zeile, keine Anforderung | Unit | Prüfung entfällt; Ereignis nennt den Wert (`PERSISTENCE_UNAVAILABLE`) |
| Z2 | derselbe `LINK` ohne `principal.link.manage` | `ACCESS_DENIED`, Ereignis ebenso ohne die Werte | Unit | Weglassen allein bei `PRINCIPAL_LINK_INVALID` |
| Z3 | `LINK` mit U+0000 in `principalId` | nicht deshalb abgewiesen | Unit | U+0000 auch dort abgewiesen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt Zustandsraum, Matrix und Satztabelle zu allen Stellen aus dem Kopf, samt den
Kriterien von [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) zu Zuordnung,
zweiter Person, offener Anforderung, Liste und Startzustand. Zeigt die Tabelle mehr, als ein Review trägt, wird der
Slice vorher geteilt: direkte Änderung mit Startzustand zuerst, Anforderung mit Zustimmung danach.

**Start** (`next` → `in-progress`): `wave-004-kern`,
[slice-579](slice-579-textform-des-suchschluessels-der-principals-angleichen.md) (Textform des Suchschlüssels vor dem
ersten Schreiber einer Zuordnung) und
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) (Sicherheitssperre und
Ruheeinträge der Identität) liegen in `done/`. Das Planreview liegt unter `docs/reviews/` und ist eingearbeitet, und der
Nutzer gibt den Bau eigens frei.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Direkte Änderung und Anforderung gehen nicht in einem Review
  durch; die Anforderung wird ein eigener Slice.
- `in-progress` → `open` (blockiert): Der Personenvergleich nach `SPEC-348` braucht eine Festlegung, die fehlt; der
  Architect entscheidet.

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

- **Zwischenstand ohne Wiederöffnen:** Bis [slice-749](slice-749-startzustand-durch-den-betreiber-wieder-oeffnen.md) in
  `done/` liegt, kann der Betreiber den Startzustand nicht öffnen. — **Ausgang:** bei der Closure.
- Die Bedingung entscheidender Handlungen hängt an der Policy;
  [slice-161](slice-161-pol-ct-06-entscheidende-handlung-ueber-den-autorisierungsschritt.md) belegt sie am
  Autorisierungsschritt und kann Abweichungen zeigen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-identity`, das
Testkit der IAM-Ports, die Fälle der Persistenz und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-24, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (festgelegtes
Verhalten ohne Slice).

Alle berührten Sub-Areas GF.
