# Slice slice-517: Drift-Prüfung und seitenweises Lesen des Zielbestands bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[SPEC-140](../../../../spec/specification.md#spec-140--paginierung-des-zielbestands) ·
[SPEC-160](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-182](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-183](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** — (gelesen, nicht geändert; eine Änderung ist ein eigener Schritt des Architects).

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

**Ziel:** Der Keycloak-Connector liest die vollständige Treffermenge seitenweise bis zum Ende, mit konfigurierbarer
Seitengröße `TARGET_READ_PAGE_SIZE`; eine gescheiterte Seite lässt das ganze Lesen scheitern. Die Provisionierung
führt die Drift-Prüfung je Ziel und Abbildung im Abstand `DRIFT_CHECK_INTERVAL` aus: Sie liest das Vollinventar,
auditiert eine Abweichung verwalteter Zielobjekte als `DRIFT_DETECTED` und führt sie nach `DRIFT_POLICY` über einen
neuen Auftrag zurück; Konten und Zuordnungen außerhalb der Abbildung bleiben unverändert.

**Herkunft:**
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Lesen weiterer Familien — SCIM, LDAP, Cloud und JDBC bauen slice-501 bis slice-504 mit ihrem Ende-Verfahren
  nach `SPEC-140` b).
- Keine Bestandsaufnahme (`listAccounts`) — sie trägt slice-510; die Drift-Prüfung liest das Vollinventar über
  diese Operation und startet deshalb erst nach slice-510 (§4).
- Keine Änderung der Spezifikation — ein Satz, den der Bau nicht trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Der Keycloak-Connector liest jede Treffermenge seitenweise bis zum Ende mit konfigurierbarer Seitengröße; ein
      Fall mit mehr als einer Seite, ein Fall mit gescheiterter Seite und ein Fall mit einem zwischen zwei Seiten
      verschobenen Objekt belegen `SPEC-140` a) bis d) und `SPEC-160`.
- [ ] Die Drift-Prüfung läuft als Hintergrundarbeit `DRIFT_CHECK` je Ziel und Abbildung im Abstand nach `SPEC-183`,
      auditiert `DRIFT_DETECTED` und führt verwaltete Zielobjekte über einen neuen Auftrag zurück; ein Fall belegt,
      dass ein Objekt außerhalb der Abbildung unverändert bleibt (`SPEC-182`).
- [ ] Jede Position aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis)
      führt keine von ihnen mehr unter „Ohne Nachweis“. Gemeint sind die Stellen, die dieser Slice nach der Zuordnung
      in slice-491 trägt; die Anforderungen in **Bezug** nennen den Rahmen, ihre Positionen tragen nach slice-490
      andere Slices.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `PROV-E2E-006`, `PROV-E2E-007` laufen vollständig in `make keycloak-e2e-embedded`. Jeder
      Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je
      Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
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
| `KeycloakTarget` (`open-iam-connector-keycloak`) | update | Lesen bis zum Ende, Seitengröße konfigurierbar |
| `iam/application/open-iam-provisioning/src/main/` | update | Drift-Prüfung, Audit und Rückführung |
| Test- und Integrationsquellen der beiden Module | update | Fälle mit Tag je Position |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Kontosuchwert in Drift-Ereignissen** (Lastenheft 0.115.0,
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)):

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| D-1 | `PROV-E2E-018`, erster Fall: verwaltetes Konto fehlt im Ziel, auch nach dem Löschen der Identität | `DRIFT_REPORTED` mit `accountRef` gleich dem mit dem Schlüssel gebildeten Suchwert der externen Kennung, `found` falsch; kein Klartext, kein Hash ohne Schlüssel, kein Suchwert des Abgleichswerts | `accountRef` als SHA-256 der Kennung |
| D-2 | zweiter Fall: neues Konto mit demselben Abgleichsmerkmal | dazu `found` wahr und `foundAccountRef` | `foundAccountRef` fehlt |

`Drift.accountRef` und `foundAccountRef` sind im Code heute Text ohne geprüfte Form; dieser Slice bindet sie an die
Form des Suchwerts. Der Scanner stammt aus
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).

**Sperre des Mandanten während der Drift-Prüfung** (`SPEC-301` Nr. 6 a) (1)), soweit
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) die Prüfung nicht vorher auf die Bibliothek
hebt; dann trägt sie [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-36):

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| D-3 | `make test`: Sperre je (a) zwischen zwei Seiten, (b) nach der letzten Seite, vor Bericht, Ereignissen und Aufträgen; je `SUSPENDED` und `DELETION_PENDING`; danach Aufheben | kein weiteres Lesen; kein Bericht, kein Ereignis, kein Auftrag; nach dem Aufheben beginnt der Lauf von vorn und endet mit genau einem Bericht | Prüfung allein vor dem Lesen; Lauf setzt an der alten Seite fort |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-510 liegt in `done/` — das Vollinventar der Drift-Prüfung liest die Operation
der Bestandsaufnahme, die slice-510 in `ProvisioningTarget` aufnimmt —, und kein Slice in `in-progress/` ändert
`KeycloakTarget` oder den Auftragsfluss von `open-iam-provisioning`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Drift-Prüfung braucht einen Port, den
  `ProvisioningTarget` nicht führt; der Planner teilt dann in Lesen und Drift-Prüfung.
- `in-progress` → `open` (blockiert — Carveout?): Ein Satz aus `SPEC-140`, `SPEC-182` oder `SPEC-183` lässt sich mit
  dem Vertrag des Ports nicht umsetzen; §6 nennt ihn, und der Slice wartet auf den Architect.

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

- Die Testinstanz von Keycloak liefert für die Fälle über mehrere Seiten zu wenige Objekte, und die Seitengröße wird
  nur im Unit-Fall geprüft. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Produkt- und
Testquellen von Connector und Provisionierung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17, ohne Treffer für Connector oder Provisionierung.

Alle berührten Sub-Areas GF.
