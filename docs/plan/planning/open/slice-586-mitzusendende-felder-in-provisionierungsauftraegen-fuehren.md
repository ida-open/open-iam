# Slice slice-586: Mitzusendende Felder in Provisionierungsaufträgen führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („jeder Entzug bleibt
ausführbar“) · [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 4 ·
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md)

**Berührte Spec-Stellen:** `SPEC-450` Nr. 2 d), Nr. 3 und Nr. 10 (`TGT-CT-18`) · `SPEC-451` · `SPEC-999` Nr. 1, Nr. 4
und Nr. 7 · `SPEC-137` Nr. 11 e) bis g) · `SPEC-239` Nr. 2 a) · `SPEC-125` e) · `SPEC-155` (`PROV-E2E-011`) — gelesen,
nicht geändert.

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

**Ziel:** Eine Sperre oder ein Entzug gelingt auch an einem Ziel, das ein Konto nur als Ganzes ersetzt und ein
Pflichtfeld beim Lesen nicht liefert: Der Auftrag weiß, welche Felder er mitsenden muss, und sendet den zuletzt
bestätigten Wert.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; die Angabe `carriedFields` gibt es im Code nicht. Ohne sie ließe die Tilgung aus
[slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md) Entzüge scheitern.

**Warum ein eigener Slice:** Er ist ohne Tilgung nutzbar, weil Entzüge an solchen Zielen heute nicht sicher gelingen,
und ändert den Vertrag aller Connectoren. Mit
[slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md) zusammen wären es mehr
als drei Liefer-Punkte.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Tilgen, kein `heldFields` und keine geänderte Lease — sie trägt
  [slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md).
- Kein weiterer Connector — SCIM, LDAP, Cloud, JDBC, Active Directory und SuccessFactors erbringen `TGT-CT-18` in
  [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
  [slice-506](slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md). Hier laufen Double und Keycloak.
- Keine Zuordnungen als Stellen — sie trägt
  [slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md); beide ändern die Form
  des Auftrags und laufen nacheinander.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Angabe des Connectors:** `checkMapping` nennt `carriedFields`; die Angabe ist Pflicht. `TGT-CT-18` läuft am
      Double in `make contract-test` und gegen Keycloak in `make integration-test-open-iam-connector-keycloak`, mit
      der roten Mutation eines verschwiegenen Pflichtfelds.
- [ ] **Auftrag:** Jeder Auftrag führt `subjectVersion` und `carriedFields` ab dem Entstehen und `carried` ab
      `VERIFIED`. Fehlen sie in einem vorhandenen Auftrag, gilt `SPEC-999` Nr. 7. Mit dem Löschen des Quellobjekts
      entfällt `carried`; `PROV-E2E-011` prüft das zusätzlich.
- [ ] **Mitsenden:** Ein Entzug sendet für diese Felder den zuletzt bestätigten Wert und nie den neuen; ein
      Pflichtfeld wird erst nach den übrigen Entzügen ersetzt. Fälle mit einem Ziel, das nur ersetzt, und einem mit
      Teiländerungen, auch wenn das Ziel den neuen Wert ablehnt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich
      vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| Vertrag des Connectors nach [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) (`MappingCheck`) | update | `carriedFields`; Signaturstand |
| `iam/application/open-iam-provisioning/src/main/` (`ProvisioningOrder.kt`, `DesiredStateRecorder.kt`, `OrderProcessor.kt`, `Revocations.kt`) | update | Felder am Auftrag, Mitsenden; Pfade nach [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) neu lesen |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/` | update | Angabe |
| `iam/testing/open-iam-testing/` | update | `TGT-CT-18`, Ziele nach `SPEC-205` |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ziele-und-quellen.md` | update | Pflichtangabe; je Ziel, ob ein nicht geliefertes Feld geleert wird |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) und
[slice-247](slice-247-connector-mapping-und-sichtbarkeitsfenster.md) liegen in `done/`, und kein Slice in
`in-progress/` ändert die Form des Auftrags; das betrifft vor allem
[slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md) beginnt. Ein Connector
aus [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
[slice-506](slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md), der vorher schließt, zieht `TGT-CT-18` hier
nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vorhandene Aufträge brauchen ein eigenes Werkzeug für die
  Umstellung; dann trägt es ein Folge-Slice.
- `in-progress` → `open` (blockiert): Die Abbildung der `mappingVersion` eines Auftrags ist beim Mitsenden nicht
  lesbar.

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

- Freigeschaltete Felder (`SPEC-452` Nr. 2 l)) hat heute kein Slice im Plan ausdrücklich. Ohne sie ist der Teil von
  `SPEC-137` Nr. 11 f) und g) zu zurückgenommenen Pflichtfeldern nicht belegbar; der Planner klärt den Träger vor
  `next/`. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`,
den Vertrag der Connectoren, Keycloak und das Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` und
`BEO-ALL/verhalten-erst-im-ganzen-weg`.

Alle berührten Sub-Areas GF.
