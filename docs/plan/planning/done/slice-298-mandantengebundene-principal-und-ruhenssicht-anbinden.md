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

**Berührte Spec-Stellen:** SPEC-224 · SPEC-339 · SPEC-340 · SPEC-341 · SPEC-346 · SPEC-348 · SPEC-349 · SPEC-440.

**Verantwortlich:** Codex (Zweig `slice-298`).

**Autor:** Codex (Planner, Entwurf). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die produktive Principal- und Ruhenssicht stellt intern die im Mandanten gespeicherten Zuordnungen bereit.
Slice 299 kann daraus Rollenverantwortung und ruhende Stellungen im Lesestand des Aufrufers bestimmen.

**Abgrenzung**

- [Slice 301](../in-progress/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md) bindet
  die fachlichen Wächter, Mitschreiber und Startprüfung der vollständigen Identity-Installation.
- Antrags- und Freigabewege zur Principal-Zuordnung und übrige IAM-Lebenszyklen sind in Welle 005 eingeplant.

## 2. Definition of Done

- [x] `PrincipalIdentity` löst die Principal-Zuordnung im tatsächlichen Mandantenbestand auf und liefert
      `ActorRecord` und die Bedingung für entscheidende Handlungen. PostgreSQL belegt direkte und
      anonymisierte Zuordnungen, abweichende Identitätsangabe vor Objektprüfung, fehlendes oder gelöschtes
      Ziel, fehlenden Suchschlüssel, inaktive Identität, fälligen Austritt und Mandantengrenze.
- [x] Personenvergleich und `identitiesOfActors` belegen Vergangenheit, aktuellen Stand und Projektion
      nach SPEC-348. PostgreSQL beobachtet die konkurrierende Transaktion an `iam_principal_state.revision`
      und die zur Person gehörige Dienstidentität über `identity_responsible`.
- [x] `RestrictedRelationSource` und die Stellungssicht für Slice 299 lesen `iam_dormant_link` in derselben
      Transaktion. PostgreSQL belegt Ergebnisreihenfolge, ruhende Stellung nach einer Änderung der Zuordnung
      und die Trennung von leerem Bestand und Lesefehler.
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
  **Ausgang:** entfallen. Der konkurrierende Schreiber wartet in PostgreSQL an der Revisionszeile.
- Die Ruhenssicht könnte eine fehlende Schlüsselbindung als leeren fachlichen Bestand weitergeben.
  **Ausgang:** entfallen. Die PostgreSQL-Lesefälle unterscheiden den leeren Bestand vom fehlenden Suchschlüssel.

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

- **Was hat funktioniert:** Die Principal- und Ruhenssicht verwendet die persistierte Mandantenzone
  und den Suchschlüsselanbieter des Betreibers. Personenprojektion und Ruhenssicht lesen im selben Mandanten.
- **Was ging anders als geplant:** Der Austritt verwendet den absoluten Beginn des Folgetags als Frist.
  Bei einer Rückstellung über Mitternacht bleibt die Identität ab diesem Zeitpunkt inaktiv.
  Die Referenz-Lesesicht verlangt ihre Typregistratur vor der Portbindung.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-298-code.md),
  [Nachschau R4](../../../reviews/2026-12-09-slice-298-code-r2.md) und
  [Nachschau R5](../../../reviews/2026-12-09-slice-298-code-r3.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-298-verifikation.md).
  Prüfstand `417560c3`, integriert in `df8e846fd` mit identischem Produktbaum.
- **Steering-Loop-Eintrag:** Die gleiche Frist unmittelbar vor, genau an und nach einer Rückstellung prüfen.
  Im PostgreSQL-Schema zwei getrennte lange Principal-Paare und die alternative Kodierung desselben Paars prüfen.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-298.md).
- **Folge-Slices:** [Slice 299](../in-progress/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md) und
  [Slice 301](../in-progress/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md).
- **Risiken aus §6:** Die PostgreSQL-Warteprobe belegt den getrennten Zustandswechsel am Zuordnungszähler.
  Die Lesefälle unterscheiden fachlich leeren Bestand von fehlender Schlüssel- oder Zeitzonenbindung.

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
