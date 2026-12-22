# Slice slice-301: Geschützte Identitätsmutation und Pflichtbindung anbinden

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
`SPEC-348` Nr. 4–7 · `SPEC-366` Nr. 1 · `SPEC-411` Nr. 10 · `SPEC-440` Nr. 5.

**Verantwortlich:** Codex (Zweig `slice-301`).

**Autor:** Codex (Planner, Entwurf). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der produktive Objektpfad führt Änderungen des registrierten Identity-Typs mit seinen Wächtern,
Mitschreibern und der vollständigen Pflichtbindung der Referenzinstallation aus.

**Abgrenzung**

- Die Principal- und Ruhenssicht liefert
  [Slice 298](../done/slice-298-mandantengebundene-principal-und-ruhenssicht-anbinden.md).
  Slice 291 trägt die dynamische Sperrwahl und Prüfung der Rechteänderung.
- Die W4-Referenzinstallation verwendet den Identity-Objektpfad ohne Governance. Schreibwege für `account`
  und seine Zielprüfung bleiben bei der Provisionierung. Bei seiner Registrierung gelten seine Pflichtwächter.
- [Slice 314](../done/slice-314-gleichheitsformen-fuer-gefuehrte-identitaetswerte-anbinden.md) liefert die
  gemeinsamen Gleichheitsformen für den Schutz pseudonymisierter geführter Werte.
- Dieser Slice bindet und prüft die aktiven Archivports. Die Wiederanwendung mit vorhandenem Archivbestand
  trägt [Slice 315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) nach Slice 300.
  [Slice 316](../open/slice-316-explizite-archivabschaltung-anbinden.md) trägt die ausdrückliche Betriebsoption.
  Die Referenz verwendet grundsätzlich den aktiven Weg.

## 2. Definition of Done

- [x] `MutationParticipant.lock` steht vor der ersten Objekt-/Relationsabfrage. `MutationGuard` prüft nach
      Berechtigung und Version. Die Mitschreibphase bleibt im Commit. PostgreSQL belegt geschützte Merkmale,
      die erlaubte fachliche Anlage einer Person des Typs `identity` nach SPEC-338 Nr. 2
      und das Abweisungs-Audit bei unverändertem Fachbestand. Der Guard nutzt die Gleichheitsbindung aus Slice 314.
- [x] Der fachliche Teilnehmer führt initialen Lifecycle, Organisationszähler, Zuordnungsrevision und
      `AssignmentRevision` bei den betroffenen Operationen. PostgreSQL beobachtet Zähler, Ruhen, gespeicherte
      Änderung und Audit. Eine zweite Transaktion belegt die notwendige Wartekante vor dem Commit.
- [x] Die Produktionskomposition prüft die für den registrierten Typ geltenden Bindungen nach SPEC-341 Nr. 1,
      bei aktiver Ablage `DeletionLogArchive` und `DurableMarkArchive`. Mit vollständig gebundenen Ports und
      leerem Archiv startet die Komposition. Fehlende Bindung führt vor der ersten Anfrage zu
      `PORT_NOT_CONFIGURED`. Ein vorhandenes Archiv bestimmt seine Startfreigabe nach Slice 315.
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
| `blf-api`, Objektkomponente und Referenzkomposition | Update | Generische Wächter, Sperr- und Mitschreibphasen. |
| `open-iam-identity` und neutrale Schemaressource | Update | Lifecycle, Revisionen und ruhende Stellungen. |
| PostgreSQL-Durchstich | Update | Erlaubte Wirkung, Guard-Abweisung, Sperrprobe und Startprüfung. |

Die Objektkomponente kennt die generischen Verträge. Das zuständige IAM-Modul liefert die fachlichen Regeln und
die Teilnehmer. Öffentliche generische Aufrufe auf geführte Merkmale behalten den vorgesehenen Abweisungsweg.
Die fachliche Anlage bindet die Operation `IdentityPort.create` für eine Person ohne Datierung und
Organisationsbezüge an denselben Objekt-Writer. Der Teilnehmer schreibt den initialen Lifecycle zusammen
mit Objekt, Ereignis, Ledger und Audit. Die beiden aktiven Archivbindungen werden getrennt verlangt und vor
der Freigabe mit dem konfigurierten PostgreSQL-Adapter geprüft. Der Start mit ausstehender Wirkung benötigt
die Wiederanwendungsbindung aus Slice 315.
Die Anlage einer wurzelständigen Organisationseinheit verwendet als gebundener Anwendungsfall des führenden
Moduls denselben Transaktionsträger. Ihr Port nimmt Kennung und Namen an. Die Komposition bindet Typ und
`organisation.manage`; der Ledger erfasst den Aufruf unter `OrganisationPort.createUnit`. Der Organisationszähler
steigt vor der ersten Objektlesung. Das Audit führt `CREATE_UNIT` einschließlich Abweisung bei fehlender Berechtigung.
Die vollständigen Organisations- und Quellenports fallen unter die IAM-Anwendungsfälle, darunter
[Slice 190](../open/slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md).

**Startabgleich.** Der Ledger entscheidet Wiederholungen vor der zusätzlichen Sperrphase.
Danach erhalten Teilnehmer nur Typ- und Relationskennungen, bevor Objekte und Relationen
gelesen werden. Die Wächter erhalten den geprüften Vorher- und Klartext-Nachherstand vor
dem Schreiben. Die Mitschreibphase verwendet die ausgeführten Änderungen. Ein früherer
Objekt-Mitschreiber erhält weiter seine bisherigen Anlage- und Änderungsfälle.

Die Referenz prüft den teilnehmerpflichtigen Identity-Typ aus der ausdrücklich gebundenen
Typregistratur. Der Legacy-Durchstich führt einen eigenen vorregistrierten Beispieldatensatz.
Durchstiche zu anderen Typen registrieren die tatsächlich verwendeten Typen. Der
Identity-Durchstich bindet die real geprüfte PostgreSQL-Ablage mit betreiberseitigen
Zugangsdaten aus dem SecretProvider und die Schlüsselverwahrung aus der Principal-Probe.
Die geschützte Referenz bündelt die lesende und schreibende Identity-Anbindung beim Start.

Der Review-Nachlauf bindet den fachlichen Aufruf vor der Initialisierung mit festen Typ-, Aktions-
und Auditkennungen. Der Aufrufer erhält das Objektinterface und den gebundenen Organisationsaufruf.
Die gespeicherten Ursachen führen den ActorRecord aus der gehaltenen Principal-Zuordnung.
Der Writer übernimmt aus einer bestätigten Gleichheit die gespeicherte Pseudonymform. Der Ledger
bildet den MAC aus der ursprünglichen Eingabe. Eine erforderliche neue Objektversion mit bestehendem
Tresortoken setzt dessen Zählbindung voraus. Die produktive Gleichheitsbindung und der PostgreSQL-Beleg
folgen mit Slice 314.
Die Führung gewöhnlicher Identity-Werte liest die wirksame Quellverknüpfung und ihre Spalten unter
dem Quellenzähler. Die Prüffälle beobachten Gleichheit, Änderung und Abweisung mit Audit.
Die aktive Archivbindung liest den Zustand über den konfigurierten Adapter. Ein nicht erreichbares Archiv
oder eine vorhandene Archivwirkung ohne Restore-Anbindung hält den Start geschlossen.
Pseudonymisierte Gleichheitsformen und vollständig angewandte Archivbestände bleiben Teil der
noch ausstehenden Belege für diesen Slice.

Die Prüfungen unterscheiden Replay, einen unzulässigen Objekt- oder Relationsschreibversuch,
den freigegebenen Pfad des führenden Moduls und den ersten Aufruf mit vollständiger Bindung.
Die Datenbankprobe hält eine Sperre in einer Transaktion und beobachtet den wartenden
Aufruf bis zur Freigabe. Der Datenbestand und die Audit-Gruppen werden getrennt gelesen.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice 298 liegt in `done/`. Principal- und Ruhenssicht sind mit
gebundener Schlüsselverwahrung aufrufbar. Typregistratur, Teilnehmer- und Archivgrenze für den gewählten
Typ `identity` und die benutzten Relationen sind auflösbar.

**Rückführungen**

- `in-progress` → `next`: Eine weitere fachliche Mutation mit eigenem Pflicht-Nachweis braucht einen Träger.
- `in-progress` → `open`: Die Principal-Sicht oder der kanonische Speicher- und Writer-Weg fehlt.

## 5. Closure-Trigger

Die vollständige Identity-Pflichtbindung und der geschützte Objektpfad liegen auf `main`.
PostgreSQL-Durchstich und `make gates` bestehen, unabhängiger Review und Verifikation sind verankert,
und §7 enthält den Lerneintrag. Der nachgewiesene Schreibpfad steht Slice 291 zur Verfügung.

## 6. Risiken und offene Punkte

- Ein Mitschreiber könnte eine Änderung nach einer Guard-Abweisung festschreiben.
  **Ausgang:** entfallen. PostgreSQL belegt Abweisungs-Audit und erhaltenen Fachbestand ohne Mitschreibwirkung.
- Eine Teilbindung könnte den ersten echten Aufruf erreichen.
  **Ausgang:** entfallen. Die getestete Pflichtbindung prüft beide Archivports vor dem ersten Fachaufruf.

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

- **Was hat funktioniert:** Die Referenzkomposition bindet beide Archivports beim Start. Die reguläre
  Personenanlage hält Urheber, Lifecycle und Audit in der vorgesehenen Transaktion. Der Objektpfad
  schützt führende Attribute und die teilnehmenden Operationen ordnen ihre Sperren vor den Objektzugriff.
- **Was ging anders als geplant:** Der gemeinsame PostgreSQL-Lauf zeigte einen direkten Cast in der
  älteren Urhebersperrprobe. Die Probe bezieht beide beteiligten Aufrufe nun aus regulären Kompositionen
  am selben Datenbestand und beobachtet die vorherigen Wartekanten.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-09-slice-301-slice-314-code.md) ·
  [Nachschau](../../../reviews/2026-12-09-slice-301-slice-314-code-r2.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-301-verifikation.md).
- **Steering-Loop-Eintrag:** Wenn ein öffentlicher Port intern anders gebunden wird, prüft dieselbe
  Integrationsprobe weiterhin die Wirkungen über seine regulären Aufrufe.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-301.md).
- **Folge-Slices:** [Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md)
  bindet die rechtswirksame Sperrwahl.
  [Slice 315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
  trägt die Wiederanwendung bei vorhandenem Archiv.
- **Vorgängerberichte:** [Erstprüfung](../../../reviews/2026-12-09-slice-301-code.md) ·
  [Erste Nachschau](../../../reviews/2026-12-09-slice-301-code-r2.md).
- **Risiken aus §6:** Die Zustands- und Fehlerproben sind im Verifikationsbericht erfasst.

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
Die Durchstichfälle prüfen Pflichtbindung, Guard-Abweisung, Sperren und die Mitschreibphase.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
