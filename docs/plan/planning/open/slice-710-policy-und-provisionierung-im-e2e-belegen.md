# Slice slice-710: Policy und Provisionierung im E2E belegen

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
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md)
(Fitness Function, Zeile „Autorisierungs-E2E“) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md)
(Fitness Function, Zeile „Port-Contract-Fixtures und Integrations-E2E“)

**Berührte Spec-Stellen:** `SPEC-399` (`POL-E2E-002`, `POL-E2E-007`, `POL-E2E-008`, `POL-E2E-010`) · die Szenarien
`PROV-E2E-001` und `PROV-E2E-020` · `SPEC-385` Nr. 2 und Nr. 4 · `SPEC-137` Nr. 12 · `SPEC-119` — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Vier Szenarien der Policy laufen vollständig mit PostgreSQL, zwei der Provisionierung mit PostgreSQL und
Keycloak, je in der Basiskomposition.

**Warum in dieser Welle:** Die Provisionierung läuft nach
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) über die gemeinsame Bibliothek. Ein Nachweis
davor belegte die Zustandsmaschine, die [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
entfernt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Übergänge der Identität selbst — sie baut
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md); hier stellt ein Fixture die
  Zustände her.
- Das Modell der Installation (`POL-E2E-012`, `POL-E2E-013`) — es baut
  [slice-712](slice-712-berechtigungsmodell-der-installation-bauen.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entscheidung:** `POL-E2E-002`, `POL-E2E-007` und `POL-E2E-010` laufen vollständig (E1 bis E7).
- [ ] **Modellstand:** `POL-E2E-008` läuft vollständig (E8, E9).
- [ ] **Provisionierung:** `PROV-E2E-001` und `PROV-E2E-020` laufen vollständig (V1 bis V5).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (zwei neue Testklassen für `make e2e-embedded`, eine für `make keycloak-e2e-embedded`) | neu | E; V |
| `TenantModelPostgresTest.kt`, `PrincipalIdentityDurchstichTest.kt`, `DurchstichTest.kt` ebenda | update | allein Tags der schon belegten Teilfälle |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 3 neue Kotlin-Dateien, keine im Hauptcode.

**Schon belegt:** Diese Fälle bleiben, wo sie sind, und bekommen allein das Tag ihres Szenarios; der Slice schreibt sie
nicht neu. Es sind: fehlender Wert einer Erlaubnis an der Auswertung, scheiternder und fehlender Prüffall
(`TenantModelPostgresTest`), `DISABLED` und fälliger Austritt (`PrincipalIdentityDurchstichTest`).

**Zustandsraum:** E: Regel (Erlaubnis, Verbot) × Wert (bestimmt, fehlend, unbestimmt); Identität (`PLANNED`, `DISABLED`
je Grund, `DELETED`, fälliger Austritt, nicht vorhanden); Modellstand (Prüffall scheitert, fehlt, ohne Freigabe, mit
Skript). V: Versuch (letzter gelingt, letzter scheitert); zwei Konten × (Entzug, Zuordnung).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| E1 | `POL-E2E-002`: Erlaubnis neben Verbot | `ACCESS_DENIED` am Befehl | E2E, `make e2e-embedded` | erste zutreffende Regel entscheidet |
| E2 | `POL-E2E-002`: Verbot mit fehlendem und mit unbestimmtem Wert, daneben eine Erlaubnis | je `ACCESS_DENIED` | E2E, `make e2e-embedded` | Verbot mit unbekannter Bedingung trifft nicht zu |
| E3 | `POL-E2E-002`: Erlaubnis allein, mit fehlendem und mit unbestimmtem Wert | je `ACCESS_DENIED` | E2E, `make e2e-embedded` | unbekannte Bedingung erlaubt |
| E4 | `POL-E2E-007`: beliebige `permissions`, an die nichts knüpft | jede Anfrage `ACCESS_DENIED` ohne Änderung | E2E, `make e2e-embedded` | `permissions` erlauben unmittelbar |
| E5 | `POL-E2E-007`: Identität `PLANNED`, `DISABLED` je Grund, `DELETED`, mit fälligem Austritt, je mit Rollen, Beziehungen und `permissions` | wie E4 | E2E, `make e2e-embedded` | je Zustand: gilt als aktiv |
| E6 | `POL-E2E-007`: Zuordnung auf eine nicht vorhandene Identität | wie E4 | E2E, `make e2e-embedded` | fehlende Identität gilt als „ohne Identität“ |
| E7 | `POL-E2E-010`: rechterelevante Beziehung eines lesbaren Objekts ohne Erlaubnis ändern, für sich und für andere | je `ACCESS_DENIED`, auditiert; Beziehung und Recht unverändert | E2E, `make e2e-embedded` | Prüfung allein am Objekt, nicht an der Beziehung |
| E8 | `POL-E2E-008`: Modell ohne Freigabe | `RULE_PACKAGE_NOT_APPROVED`, auditiert; der bisherige Stand entscheidet | E2E, `make e2e-embedded` | Aktivierung ohne Freigabe |
| E9 | `POL-E2E-008`: Modell mit Skript | `RULE_PACKAGE_REJECTED`, auditiert; der bisherige Stand entscheidet | E2E, `make e2e-embedded` | Text wird als Ausdruck angenommen |
| V1 | `PROV-E2E-001`: Versuch Nr. `PROVISIONING_MAX_ATTEMPTS` gelingt | `VERIFIED` ohne Quarantäne | E2E, `make keycloak-e2e-embedded` | Quarantäne vor dem letzten Versuch |
| V2 | `PROV-E2E-001`: derselbe Versuch scheitert | `QUARANTINED` mit `RETRIES_EXHAUSTED`; kein weiterer Zielaufruf nach Ablauf jeder Wartezeit | E2E, `make keycloak-e2e-embedded` | ein Versuch mehr |
| V3 | `PROV-E2E-020`: zwei Konten in einer Gruppe, zwei Worker, gleichzeitig Entzug und Entzug, Latenz am Lesen | beide Entzüge im Ziel wirksam, keiner kehrt zurück | E2E, `make keycloak-e2e-embedded` | Zuordnungen des Kontos aus einem alten Lesestand geschrieben |
| V4 | `PROV-E2E-020`: gleichzeitig Entzug beim ersten und Zuordnung beim zweiten | beide wirksam, kein Eintrag verloren | E2E, `make keycloak-e2e-embedded` | wie V3 |
| V5 | V3 und V4 an einem Testziel, das die Mitgliederliste ersetzt | beide wirksam; im Aufrufjournal liest der zweite Auftrag erst nach dem Schreiben des ersten | E2E, `make e2e-embedded` | Sperre am gemeinsamen Zielobjekt entfällt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `POL-E2E-002`: vier Fälle | E1; E2; E3 |
| `POL-E2E-007`: `permissions`; Zustände; nicht vorhanden | E4; E5; E6 |
| `POL-E2E-008`: scheiternder und fehlender Prüffall; ohne Freigabe; mit Skript | schon belegt; E8; E9 |
| `POL-E2E-010` | E7 |
| `PROV-E2E-001`: beide Läufe | V1; V2 |
| `PROV-E2E-020`: gleichzeitige Änderungen | V3; V4 |
| `PROV-E2E-020`: Ziel, das Listen ersetzt | V5; echte Ziele dieser Art tragen die Connectoren in [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md), [slice-502](slice-502-ldap-connector-als-provisionierungsziel-bauen.md) und [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) |
| `PROV-E2E-020`: Identität als Gruppe; Ziel ohne gemeinsames Zielobjekt | an Keycloak `notApplicable`, so im Bericht des Falls geführt; die übrigen Ziele tragen ihre Connectoren |
| [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), Fitness Function, Zeile „Autorisierungs-E2E“: `POL-E2E-002`, `-007`, `-008` | E1 bis E6, E8, E9; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), Fitness Function: `PROV-E2E-020` | V3 bis V5; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Entscheidung / Modellstand / Provisionierung | E1 bis E7 / E8, E9 / V1 bis V5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) und
[slice-680](../done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md) liegen in `done/` (V1 bis
V5).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das die Fälle in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): V1 bis V5 gehen in einen eigenen Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice,
  auf den dieser wartet.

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

- V3 bis V5 brauchen eine Latenz am lesenden Aufruf zwischen Worker und Ziel; der Aufbau setzt sie an der Grenze zum
  Ziel, nicht im Connector — **Ausgang:** bei der Closure.
- Liegt [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) beim Start schon in
  `done/`, stellt der Port die Zustände aus E5 her statt des Fixtures — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (die Szenarien
standen in der Spezifikation und in keinem Plan) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
(vorhandene Teilfälle tragen die Kennung nicht).

Alle berührten Sub-Areas GF.
