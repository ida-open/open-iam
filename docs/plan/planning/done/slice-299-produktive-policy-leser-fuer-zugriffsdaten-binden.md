# Slice slice-299: Produktive Policy-Leser für Zugriffsdaten binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-308` Nr. 1 · `SPEC-314` Nr. 1 · `SPEC-315` Nr. 1 · `SPEC-316` · `SPEC-340` Nr. 2–3 ·
`SPEC-382` Nr. 1 c) · `SPEC-386` Nr. 4 c) · `SPEC-388` Nr. 1 e) · `SPEC-424` Nr. 1 · `SPEC-446` Nr. 1–2.

**Verantwortlich:** Codex (Zweig `slice-299`).

**Autor:** Codex (Planner, Entwurf). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `open-iam-access` liefert der Policy tatsächliche Zuweisungen, vorgemerkte Zugriffe und
Rollenverantwortung aus einer Mandanten-Lesesicht.

**Abgrenzung**

- Die Referenzinstallation bindet für diesen Weg kein `open-iam-governance`. In diesem Profil gibt es nach
  SPEC-314 Nr. 1 keine Anträge. Die vier Policy-Datensatzpfade und die Governance-Antragsbeiträge folgen
  in W5. Die gebundenen Access-Pflichtquellen lesen den vollen tatsächlichen Access-Bestand.
- Der erste produktive Schreiber des Gültigkeitsendes und sein atomarer Ereignisnachweis bleiben nach
  CO-008 R-44 in W5. Dieser Slice übernimmt die nullable Lesespalte und ältere unbefristete Zeilen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `EffectiveRoleSource` liefert Rollenberechtigungen im selben Lesestand. `effective` prüft das
      halboffene Intervall unabhängig vom Worker. `unended` enthält auch noch nicht begonnene und
      unbefristete Zuweisungen. Beendete, fremde und unbekannte Zeilen tragen keine Rolle.
- [x] `PlannedRelationSource` liest die tatsächlichen vorgemerkten Sätze aus `iam_access_grant`
      und vereinigt gleiche Tripel. PostgreSQL belegt ein vorhandenes geplantes Tripel und einen
      leeren Bestand. Die Abwesenheit des Antragsbeitrags gilt im Governance-freien Profil. Eine
      Pflichtquelle, die in einem anderen Profil fehlt, weist die Initialisierung ab.
- [x] `ResponsibilitySource` löst `role.owners` über Principal-Zuordnung und Ruhenssicht nach Slice 298
      auf. Beide Richtungen und `count` bilden Rolle/Identität einmal ab, auch nach `RELINK` und bei
      mehreren Owner-Principals. Gleiche Kennungen in A/B und ein echter Lesefehler belegen die Grenzen.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. Neues Verzeichnis
      `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Bei Abschluss steht der Ausgang in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-access`, Schemaressource | Neu / Update | Access-eigene Rollen- und Zugriffsdaten. |
| `open-iam-identity`-Lesebindung | Update | Mandantenbindung von Owner-Principal und Ruhenssicht aus 298. |
| `open-iam-domain` | Neu | Dekodierung der kanonischen Owner-Paare. |
| Referenzkomposition und PostgreSQL-Durchstich | Update | Bindung, Isolation, Zeitgrenzen und neutrales Upgrade. |
| BLF-Testkit | Update | Rollenkennungen der ISO-01-Fixtures passen zum registrierten Typ. |
| Referenzdokumentation zum Schema-Upgrade | Update | Anlegen der nullable Endzeit für den bestehenden Bestand. |

Der Reader nutzt `iam_role_assignment`, die freigegebene Rolle und die Access-eigene, neutrale
Ressource `iam_access_grant` aus SPEC-316. `RoleGrant` folgt `Subject.roles`. `role_assignment` ist
nach SPEC-382 Nr. 1 c) kein Ersatz für die Zuweisungsquelle. Bekannte Rolle liest `owners` in der
kanonischen Form nach SPEC-308. Eine Ausfallantwort wird nach SPEC-441 weitergegeben. Der spätere
Governance-Antragsbeitrag wird über einen Vertrag in der Komposition gebunden. Der Governance-eigene
RecordStore-Bestand bleibt dort. Die spätere Projektion schließt bei `planned` die bezeichnete
Anfrage vor der Deduplikation aus.

**Ist-Abgleich und Prüfplan**

- Die Access-Ressource ergänzt `valid_to` und `iam_access_grant` in neutraler Form. Ein vorhandener
  Zuweisungssatz ohne Endzeit bleibt unbefristet. Der Leser nutzt weder die Zuweisungsrelation noch den
  Ausführungszeitpunkt des Arbeiters. PostgreSQL prüft Beginn und Ende mit einem noch vorgemerkten Satz.
  Eine vor dem generierten Upgrade angelegte Zuweisung behält Beginndatum, Version und fehlendes Ende.
- Die Zuordnungssicht übernimmt aus der Identity-Komposition aktuelle Principal-Zuordnungen und
  Ruheeinträge. Mehrere Zuordnungen zu derselben Identität ergeben ein Paar. Der PostgreSQL-Aufbau
  prüft einen Wechsel der Zuordnung, einen ruhenden und einen wirksamen Beitrag sowie den Lesefehler.
- Die Scope-Prüfung läuft vor dem Lesen. PostgreSQL belegt gleiche Kennungen mit unterschiedlichen
  Daten, in einem Mandanten unbekannte Kennungen und die Herkunft der ausstehenden Tripel.
  Die Initialisierungsprüfung unterscheidet das Governance-freie Profil vom Profil mit Antragsquelle.
  Die drei benannten ISO-01-Kataloge arbeiten mit PostgreSQL für Access- und Identity-Sätze. Am
  Antragsvertrag liefert die Fixture offene Anträge beider Mandanten. Der JDBC-Zähler beobachtet jeden
  Statement-Einstieg der geprüften Transaktion und damit den Scope-Wächter vor Datenzugriff.

**Benannt statt gebaut:** Antragsdaten und die vier zugehörigen Datensatzpfade, Ablaufbearbeitung der Zugriffe,
Schreibpfad für das Gültigkeitsende und produktiver Einsatz der ausgelieferten Policy.
Letzteren übernimmt [Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Welle 004 ist eröffnet.
[Slice 298](../done/slice-298-mandantengebundene-principal-und-ruhenssicht-anbinden.md) liegt in `done/`.
Principal- und Ruhend-Leser sind in derselben Mandantentransaktion ansprechbar.
Das Referenzprofil hat keinen Governance-Antragsweg.
Bestehende Zuweisungssätze und die registrierte Rolle sind über den PostgreSQL-Aufbau lesbar.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der produktive Leser verlangt einen weiteren Dateneigentümer
  außerhalb des Referenzprofils.
- `in-progress` → `open` (blockiert — Carveout?): Principal-Leser, Ruhenssicht oder Access-Speicher fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle drei Reader sind in der Referenzkomposition auf `main` bindbar. PostgreSQL-Fälle, `make gates`,
unabhängiger Review und Verifikation sind belegt. §7 hält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Rolle könnte aus einem anderen Mandanten oder einem anderen Lesestand gelesen werden.
  **Ausgang:** entfallen. Die drei PostgreSQL-Kataloge beobachten die Mandantenprüfung am echten Anschluss.
- Ein Lesefehler könnte als fachlich leerer Bestand erscheinen.
  **Ausgang:** entfallen. Die Access-Lesefälle unterscheiden Quellenfehler und leeren Bestand.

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

- **Was hat funktioniert:** Die Access-Leser verwenden den Mandanten-Lesestand des Aufrufers.
  PostgreSQL belegt Zuweisungen, vorgemerkte Zugriffe und ruhende Rollenverantwortung. Die Zugriffs- und
  Principal-Daten stammen aus den jeweiligen Modulquellen.
- **Was ging anders als geplant:** Die Access-Lesesicht vergleicht das exklusive Gültigkeitsende gegen
  einen pro Aufruf bestimmten Zeitpunkt. Die Domänenprüfung liest Owner-Paare in kanonischer Form.
  Die neutral erzeugte Migration erhält vorhandene unbefristete Zuweisungen.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-299-code.md) und
  [Nachschau](../../../reviews/2026-12-09-slice-299-code-r2.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-299-verifikation.md).
- **Steering-Loop-Eintrag:** Die Gültigkeitsgrenze in Abfragen vor, an und nach dem Ende bis zur Wirkung
  auf die Ergebnisrelation prüfen. Isolationskataloge zusätzlich am tatsächlichen Anschluss für
  Datenzugriffe ausführen.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-299.md).
- **Folge-Slices:**
  [Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
  [Slice 300](../in-progress/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md).
- **Risiken aus §6:** Die PostgreSQL-Fälle belegen die getrennte Gültigkeitsprüfung von Rolle und
  Vormerkung sowie die erkennbare Störung einer Datenquelle.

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
