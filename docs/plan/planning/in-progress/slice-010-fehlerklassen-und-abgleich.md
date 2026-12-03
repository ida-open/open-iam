# Slice slice-010: Fehlerklassen und Abgleich der Connectoren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md).

**Berührte Spec-Stellen:** `SPEC-139`, `SPEC-142`, `SPEC-143`, `SPEC-146`, `SPEC-147`, `SPEC-148`, `SPEC-149`,
`SPEC-151`, `SPEC-153`, `SPEC-154`, `SPEC-156`, `SPEC-205`, `SPEC-206`; `ARC-051`, `ARC-053`, `ARC-054`.

**Verantwortlich:** w3 (Zweig slice-010)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Antwort eines Ziels, die heute keiner oder der falschen Fehlerklasse zugeordnet ist oder ein falsches
Ergebnis ergeben kann, hat eine Festlegung mit Testfall.

Klasse ohne Register-Eintrag an der Grenze zum Zielsystem (`THR-020` ist allein die Rechte-Eskalation des Connectors):
Ein Auftrag gilt als erfolgreich, dauerhaft gescheitert oder wiederholbar, obwohl der Zustand im Ziel ein anderer ist.
Das ist ein Fehler der Zuordnung ohne Angreifer und bekommt keine Kennung im Register; wo ein Angriffsweg besteht
(Eskalationsversuch, ersetzte Definition, erneute Vergabe einer `id`), steht er im Kontext von
[ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md). Die Proben unter
[`belege/0018/`](../../adr/belege/0018/README.md) und [`belege/0024/`](../../adr/belege/0024/README.md) zeigen bzw.
lassen offen:

- PostgreSQL (`SPEC-149`): vorhandene und fehlende Rolle (`42710`, `42704`) fallen unter „übrige Klasse 42“;
  gleichzeitige Änderungen enden mit `23505` und `XX000`; `2BP01` beim Löschen ist nicht genannt.
- SCIM (`SPEC-143`): keine Zeile für eine fehlende Gruppe; Dienste nehmen nicht vorhandene Mitglieder an und führen
  gelöschte weiter; ein Dienst behält beim Ersetzen ein entferntes Attribut.
- AWS (`SPEC-147`, `SPEC-205`): Codes für ungültige Zugangsdaten sind nicht zugeordnet; der Proxy der Testumgebung
  prüft das Token nur bei der Anmeldung am STS; die Emulation führt nach einer Neuanlage die alte Kennung unter dem
  Namen, sodass ein Vergleich nach Namen falsch `VERIFIED` ergäbe; doppelte Zuordnungen und nie angelegte
  Berechtigungssätze nimmt sie an; in der Emulation behalten ersetzte Rollen und Policies ARN bzw. Namen; ob
  Gruppennamen im Identity Store eindeutig sind und Benutzernamen die Groß-/Kleinschreibung unterscheiden, ist nicht
  belegt.
- Cloud (`SPEC-147`): Eskalationsschutz und fehlendes Recht sind bei Vault nicht, bei Kubernetes nur am Meldungstext zu
  unterscheiden (`CLOUD-E2E-006`); ein fehlender Namespace sieht clusterweit wie „keine Bindungen“ aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen die Connectoren.
- Die Rechtebegrenzung der Ziele — sie führt `slice-006-rechtebegrenzung-in-den-zielen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: Festlegung mit Testfall, hingenommen (ADR mit Begründung und
      Re-Evaluierungs-Trigger) oder mit Begründung weiter offen in einem Folge-Slice.
- [x] Fehlerklassen und Testfälle der Spezifikation entsprechen dem Ausgang.
- [x] Für jede neue Erprobung liegt der Beleg unter `docs/plan/adr/belege/`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Fehlerklassen und Testfälle |
| `docs/plan/adr/` | neu / update | Entscheidungen: [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) und der Index |
| `docs/plan/adr/belege/` | unverändert | keine neue Erprobung; die DoD-Zeile zu neuen Belegen ist leer erfüllt |
| `docs/plan/planning/in-progress/roadmap.md` | update | Träger der Erprobungen, die offen bleiben |
| `docs/user/` | update | Ursachencode, AWS IAM und SCIM: die hingenommenen Grenzen |

**Fortschreibung (Lauf):** Ausgang je Punkt aus §1, vor den Änderungen festgelegt. Keine neue Erprobung: Dieser Lauf
wertet die Proben unter `belege/0018/` und `belege/0024/` aus; wo ein Ausgang eine neue brauchte, bleibt der Punkt offen
und nennt die Erprobung als Voraussetzung.

| Punkt (§1) | Ausgang | Stelle |
|---|---|---|
| PostgreSQL: `42710` (Rolle besteht), `42704` (Rolle fehlt) | Festlegung mit Testfall | `SPEC-149`, `JDBC-E2E-017` |
| PostgreSQL: gleichzeitige Änderung (`23505`, `XX000`) | Festlegung mit Testfall | `SPEC-149`, `JDBC-E2E-017` |
| PostgreSQL: `2BP01` beim Löschen und beim Entziehen | Festlegung mit Testfall | `SPEC-149`, `SPEC-148` Nr. 10, `JDBC-E2E-018` |
| SCIM: keine Zeile für eine fehlende Gruppe | Festlegung mit Testfall | `SPEC-143`, `SCIM-E2E-011` |
| SCIM: Dienst nimmt nicht vorhandene Mitglieder an, führt gelöschte weiter | Festlegung mit Testfall; der Rest hingenommen | `SPEC-142` Nr. 2, `SCIM-E2E-011`; [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) |
| SCIM: Dienst behält beim Ersetzen ein entferntes Attribut | Festlegung mit Testfall | `SPEC-143`, `SCIM-E2E-006` |
| AWS IAM: Codes für ungültige Zugangsdaten | Festlegung mit Testfall | `SPEC-146`, `CLOUD-E2E-008` |
| AWS Identity Center: Codes für ungültige Zugangsdaten | weiter offen, Träger Roadmap `wave-006-adapter` | Voraussetzung: Erprobung der Codes |
| AWS: Proxy prüft das Token nur bei der Anmeldung am STS | Festlegung mit Testfall | `SPEC-205`, `CLOUD-E2E-015` |
| AWS: Emulation führt nach Neuanlage die alte Kennung unter dem Namen | Festlegung mit Testfall | `SPEC-206` Nr. 6, `CLOUD-E2E-020` |
| AWS: doppelte Zuordnungen, nie angelegte Berechtigungssätze | Festlegung mit Testfall | `SPEC-206` Nr. 6, `CLOUD-E2E-002`, `CLOUD-E2E-007` |
| AWS: ersetzte Rolle oder Policy behält ARN bzw. Namen | hingenommen | `SPEC-146` Nr. 1; [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) |
| AWS: Eindeutigkeit der Gruppennamen, Groß-/Kleinschreibung der Benutzernamen | akzeptiertes Negativ | s. u. |
| Cloud: Eskalationsschutz und fehlendes Recht | Festlegung mit Testfall; hingenommen | `SPEC-146` Nr. 2, `SPEC-147`, `CLOUD-E2E-006`; [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) |
| Cloud: fehlender Namespace sieht clusterweit wie „keine Bindungen“ aus | weiter offen, Träger Roadmap `wave-006-adapter` | Voraussetzung: Erprobung des Anlegens |

Der Ausgang „hingenommen“ gilt erst mit der Annahme von
[ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) (`Proposed`) durch den Operator; bis
dahin steht die Spezifikation der ADR voraus, und die erste DoD-Zeile ist nicht abgeschlossen.

**Akzeptiertes Negativ (nicht belegt, ohne Folge für die Festlegung):** Ob Gruppennamen im Identity Store eindeutig
sind und Benutzernamen die Groß-/Kleinschreibung unterscheiden, belegt keine Probe unter `belege/0024/`; die
Emulation weist einen zweiten Benutzer und eine zweite Gruppe gleichen Namens ab (`R-ic-user-gegenprobe`,
`R-ic-group-gegenprobe`), AWS ist nicht belegt. `SPEC-206` Nr. 3 a) trägt beide Fälle schon: Das Merkmal gilt
zeichengenau, mehr als ein Treffer ist `MATCH_AMBIGUOUS`, und eine Anlage, die das Ziel als Namenskonflikt abweist,
folgt der 409-Zeile von `SPEC-147`. Die Antwort ändert keine Festlegung; ein Lauf gegen ein echtes Konto, das nicht
bereitsteht, ändert daran nichts.

**Geschrieben:** Die Festlegungen stehen in `spec/specification.md`, die Hinnahmen als
[ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) (`Proposed`), je Änderung ein Commit mit
Historie-Zeile. Der Ausgang „Festlegung“ ändert das Lastenheft nicht; keiner der Punkte verlangte es.

**Weiter offen, Träger:** Die Erprobungen zu den Codes des Identity Store und zum Anlegen einer Bindung in einem
fehlenden Namespace gehören in die Slices der Connectoren `aws-identity-center` und `kubernetes` vor dem Code; ihr
Träger ist der Halbsatz in der Zeile `wave-006-adapter` der Roadmap. Ein eigener Slice entsteht nicht: Beide laufen mit
den Testumgebungen, die diese Slices ohnehin bauen. Die Codes eines echten AWS-Kontos (§6) bleiben offen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Verantwortlicher ist benannt; die Testumgebungen der betroffenen Ziele stehen
mit Docker Compose.

**Rückführungen:**

- `in-progress` → `next`: Die Ziele passen nicht in einen Lauf; je Zielfamilie ein Slice.
- `in-progress` → `open`: Eine Zusage des Lastenhefts ist nicht haltbar und braucht die Entscheidung des Auftraggebers.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Ausgänge in ADR, Anforderung oder Folge-Slice, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Für AWS steht kein Konto bereit, und Aussagen über den Anbieter bleiben offen. Die Codes und Zustände dieses Plans
  stammen aus der Emulation und nicht aus AWS. — **Ausgang:** weiter offen; bei Closure zu bestätigen. Träger: die
  Slices der AWS-Connectoren (Roadmap `wave-006-adapter`); `SPEC-205` sagt über AWS nichts aus der Emulation zu.
- Zwei Erprobungen stehen aus: die Fehlercodes des Identity Store und von SSO-Admin bei ungültigen Zugangsdaten und das
  Anlegen einer Bindung in einem fehlenden Namespace. — **Ausgang:** weiter offen; bei Closure zu bestätigen. Träger:
  der Halbsatz in der Zeile `wave-006-adapter` der Roadmap.
- Die Festlegungen stehen der Annahme von [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md)
  voraus. — **Ausgang:** weiter offen bis zur Annahme durch den Operator; die erste DoD-Zeile bleibt bis dahin offen.
- Klasse XX gilt als wiederholbar (`SPEC-149`); ein dauerhafter Fehler des Servers wird bis zur Erschöpfung der Versuche
  wiederholt. — **Ausgang:** entfallen, wenn die Closure bestätigt, dass `SPEC-165` die Versuche begrenzt und die
  Quarantäne `RETRIES_EXHAUSTED` folgt.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
