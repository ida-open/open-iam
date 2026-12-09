# Slice slice-298: Mandantengebundene Principal- und Ruhenssicht anbinden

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

**Berührte Spec-Stellen:** SPEC-224 · SPEC-340 · SPEC-341 · SPEC-346 · SPEC-348 · SPEC-349.

**Verantwortlich:** Codex (Zweig `slice-298`).

**Autor:** Codex (Planner, Entwurf). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der produktive Identitätsobjektpfad löst einen wirklich zugeordneten Principal auf und bindet seinen
fachlichen Schutz samt Mitschreiben an dieselbe Transaktion.

**Ziel:** Die produktive Principal- und Ruhenssicht stellt intern die im Mandanten gespeicherten Zuordnungen bereit.
Slice 299 kann daraus Rollenverantwortung und ruhende Stellungen im Lesestand des Aufrufers bestimmen.

**Abgrenzung**

- [Slice 301](../open/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md) bindet
  die fachlichen Wächter, Mitschreiber und Startprüfung der vollständigen Identity-Installation.
- Antrags- und Freigabewege zur Principal-Zuordnung und übrige IAM-Lebenszyklen sind in Welle 005 eingeplant.

## 2. Definition of Done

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

- [ ] `PrincipalIdentity` löst die Principal-Zuordnung im tatsächlichen Mandantenbestand auf und liefert
      `ActorRecord` und die Bedingung für entscheidende Handlungen. PostgreSQL belegt direkte und
      anonymisierte Zuordnungen, abweichende Identitätsangabe vor Objektprüfung, fehlendes oder gelöschtes
      Ziel, fehlenden Suchschlüssel, inaktive Identität, fälligen Austritt und Mandantengrenze.
- [ ] Personenvergleich und `identitiesOfActors` belegen Vergangenheit, aktuellen Stand und Projektion
      nach SPEC-348. PostgreSQL beobachtet die konkurrierende Transaktion an `iam_principal_state.revision`
      und die zur Person gehörige Dienstidentität über `identity_responsible`.
- [ ] `RestrictedRelationSource` und die Stellungssicht für Slice 299 lesen `iam_dormant_link` in derselben
      Transaktion. PostgreSQL belegt Ergebnisreihenfolge, ruhende Stellung nach einer Änderung der Zuordnung
      und die Trennung von leerem Bestand und Lesefehler.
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, `open-iam-api`, `open-iam-identity` | Neu / Update | Principal-, Ruhend- und Schutzverträge. |
| Neutrale Identity-Schemaressource und Schlüsselbindung | Update | Zuordnung, Zähler und Ruhen. |
| `ObjectComponent`, Referenzkomposition | Update | Auflösung, Sperrfolge und verbindlicher Teilnehmerschutz. |
| PostgreSQL-Durchstich, Port- und Negativfälle | Update | Principal-Auflösung, Mandantengrenze und Guard-Rollback. |

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` und `open-iam-identity` | Neu / Update | Principal-Vertrag, Personenvergleich und Mandantenleser. |
| Neutrale Identity-Schemaressource und Schlüsselbindung | Update | Principal-Zuordnung, Revisionszeile und Ruhen. |
| Autorisierungs-Anschluss und PostgreSQL-Fälle | Update | Ein mandantenbezogener realer Aufruf und Nachweise am internen Dienst. |

Der Leser verwendet `RecordIdentityDirectory`, die Transaktion des Aufrufers und den mandantengebundenen
`LookupKeyProvider`. Direkter Paar-Lookup und anonymisierte Altzeilen folgen SPEC-346 Nr. 3 a).
Der Zuordnungszähler liegt in `iam_principal_state.revision`. Testzeilen verwenden echte Datensätze
und dieselbe Revisionssperre. Slice 301 prüft die Pflichtbindungen der vollständigen Installation vor ihrem Start.

## 4. Trigger

**Start** (`next` → `in-progress`): Welle 004 ist eröffnet. Slice 287 und die Persistenzwelle sind abgeschlossen.
`RecordIdentityDirectory` und der registrierte Beziehungstyp `identity_responsible` sind auf PostgreSQL lesbar.
Die Schlüsselbindung ist über den vorhandenen Vertrag `LookupKeyProvider` am Leseaufbau möglich.

**Rückführungen**

- `in-progress` → `next`: Die Umsetzung erfordert einen eigenständigen Lieferwert zur Schlüsselverwahrung.
- `in-progress` → `open`: Eine benötigte Schema- oder Typbindung fehlt.

## 5. Closure-Trigger

Principal- und Ruhenssicht sind auf `main` gebunden. Gezielte PostgreSQL-Fälle, `make gates`, unabhängiger Review
und Verifikation belegen die Zusagen. §7 verankert Lerneintrag und die Folge-Slices.

## 6. Risiken und offene Punkte

- Die Personenprüfung könnte nach einem parallelen Zuordnungswechsel Kennungen aus zwei Ständen verwenden.
  **Ausgang:** bei Closure.
- Die Ruhenssicht könnte eine fehlende Schlüsselbindung als leeren fachlichen Bestand weitergeben.
  **Ausgang:** bei Closure.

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
  [Slice 301](../open/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md).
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
