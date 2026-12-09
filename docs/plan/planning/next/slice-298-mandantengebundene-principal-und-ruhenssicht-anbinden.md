# Slice slice-298: Principal und Schutz der Identitätsobjekte anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) ·
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-224` · `SPEC-340` · `SPEC-341` Nr. 1 und 9 · `SPEC-346` Nr. 1–3 und 10 ·
`SPEC-348` Nr. 4–7 · `SPEC-366` Nr. 1 · `SPEC-440` Nr. 5.

**Verantwortlich:** Codex (Zweig `slice-298`).

**Autor:** Codex (Planner, Entwurf). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der produktive Identitätsobjektpfad löst einen wirklich zugeordneten Principal auf und bindet seinen
fachlichen Schutz samt Mitschreiben an dieselbe Transaktion.

**Abgrenzung**

- Der Pfad verwendet `identity` und die kundenregistrierten Relationen des Rollenwegs. Schreibwege für
  `account` und seine Zielprüfung bleiben bei der Provisionierung.
- Die für den Rollenweg erforderliche Principal-Auflösung und Zuordnungsbasis folgen SPEC-346. Die
  Antrags-/Freigabeverwaltung von Principal-Zuordnungen und der übrige IAM-Lebenszyklus folgen in W5.
- Produktive Access-Leser für Rollen, Vormerkungen und Verantwortung trägt
  [Slice 299](../open/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md).
  Den dynamischen Vorher-/Nachher-Vergleich trägt
  [Slice 291](../open/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `PrincipalIdentity` löst die persistent gebundene Identität im Mandanten auf, prüft Zustand und
      fälligen Austritt und bildet `ActorRecord` sowie aktuelle und projizierte Identitäten der Person.
      Derselbe Mandantenstand trägt die Zuordnung für Rolle und Ruhenssicht. PostgreSQL belegt Fremdmandant,
      falsche Identitätsangabe, fehlendes Ziel, nicht aktive Identität und fehlenden Suchschlüssel.
- [ ] Am produktiven Objektpfad sind `MutationGuard`, `MutationParticipant`, `AssignmentRevision` und
      `RestrictedRelationSource` für `identity` gebunden. Ausgeführte Anlage und Relationsmutation halten
      initialen Lifecycle, erforderliche Zähler, Ruhen und Audit in ihrer jeweiligen Transaktion.
      Abweisung eines geschützten Felds lässt die Objekt- und Teilnehmerdaten unverändert.
- [ ] Die Komposition meldet fehlende Identity-Pflichtbindungen als `PORT_NOT_CONFIGURED`. Ein Fall mit
      neu gelesener Principal-Zuordnung, Dienstidentität und Ruheeintrag nach Zuordnungswechsel belegt
      die Lesesicht. Eine erzwungene konkurrierende Zuordnungsänderung beobachtet den Zuordnungszähler.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. Neues Verzeichnis
      `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Bei Abschluss steht der Ausgang in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, `open-iam-api`, `open-iam-identity` | Neu / Update | Principal-, Ruhend- und Schutzverträge. |
| Neutrale Identity-Schemaressource und Schlüsselbindung | Update | Zuordnung, Zähler und Ruhen. |
| `ObjectComponent`, Referenzkomposition | Update | Auflösung, Sperrfolge und verbindlicher Teilnehmerschutz. |
| PostgreSQL-Durchstich, Port- und Negativfälle | Update | Principal-Auflösung, Mandantengrenze und Guard-Rollback. |

`RecordIdentityDirectory` und `IdentityLifecycleRecorder` bleiben fachliche Einstiegspunkte. Ihr Datensatz
wird um die benötigten Zustands- und Personendaten ergänzt. Die Lesefälle verwenden echte, transaktional
gespeicherte Principal-Zuordnungen und `LookupKeyProvider` mit Mandantenschlüsseln, keine Identitätsbehauptung
des Aufrufers. Sollen neue Zuordnungen über die Referenzanwendung selbst entstehen, ist dafür der zulässige
direkte `LINK` im Startzustand nach SPEC-346 maßgeblich. Bei aktiver Ablage wird der vorhandene archivierende
Adapter gebunden. Ein `identity`-Pflichtport bleibt auch bei leerem fachlichem Bestand erforderlich.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Welle 004 ist eröffnet. Slice 287 und die Persistenzwelle sind abgeschlossen.
Der Referenztyp `identity` und `RecordStore` tragen Anlage und lesbaren Lifecycle. Der für den
Nachweis gewählte Typ und seine beteiligten Relationen sind im Referenzregister auflösbar.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine zusätzlich erforderliche Principal-Verwaltungsoperation braucht
  einen eigenen Lieferwert.
- `in-progress` → `open` (blockiert — Carveout?): Produktives Typregister, Schemaweg oder Basiswriter fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Principal-Auflösung und Objektpfad sind auf `main` gebunden. Die Pflichtfälle laufen auf PostgreSQL,
`make gates` besteht, und §7 verankert unabhängigen Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bei einem Zuordnungswechsel könnte eine Entscheidung Personendaten zweier Stände zusammenführen.
  **Ausgang:** bei Closure.
- Ein Mitschreiber könnte eine Änderung nach einer Guard-Abweisung festschreiben. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** [Slice 299](../open/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md) und
  [Slice 291](../open/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
(ein Beleg). Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
