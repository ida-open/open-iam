# ADR-0152: Gebundener Tresoreintrag bei Mutationen

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0027](0027-pseudonymisierung-im-framework.md), [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md).

**Schärft:** [SPEC-236](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 1,
Nr. 7 c), Nr. 8 j), [SPEC-237](../../../spec/specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym)
Nr. 4, [SPEC-241](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 b),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6,
[SPEC-500](../../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports),
[ARC-061](../../../spec/architecture.md#arc-061).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der gemeinsame Objekt-Writer und der Lauf `REKEY_VAULT` müssen den vollständigen gespeicherten Suchschlüsselbestand
bei regulärer Fortschreibung erhalten. SPEC-241 Nr. 2 b) schreibt die Vereinigung der vorhandenen und der
neu lesbaren Suchschlüssel vor, einschließlich Einträgen, deren Schlüssel die ausführende Instanz nicht sieht;
allein ein als vernichtet bekannter Schlüssel entfällt. SPEC-236 Nr. 7 bindet den erfassten Siegelschlüssel geteilt
bis zum Commit und den Wechsel ausschließlich. SPEC-441 Nr. 2 c) verlangt einen aktuellen Stand nach Sperrerwerb.
Der bestehende Tresorport kennt die reine Eintragslesung und die Ersetzung aller Suchschlüssel durch `reseal`.
Er braucht für die vollständige Mutation einen verbindlichen gemeinsamen Bestandsbezug. Die PostgreSQL-Bindung
und der Memory-Adapter müssen denselben transaktionalen Vertrag erfüllen.

## Entscheidung

Wir wählen **eine ausdrückliche gebundene Lesung des aktuellen Tresoreintrags im bestehenden Driven Port**.
Bei `getForUpdate(tx, tenantId, context, token)` umfasst die Eintragsbindung den vollständigen aktuellen Stand und
reicht bis zum Transaktionsende. Die vorhandenen reinen Lesungen bleiben für die Gleichheitsprüfung und Rückführung
verfügbar. Die Referenz- und Siegelungsoperationen sowie die Entfernung nutzen dieselbe Eintragsbindung. Der
Writer und `REKEY_VAULT` bestimmen die vollständige Suchschlüsselmenge anhand des gebundenen Stands. Die gemeinsame
Sperrreihenfolge steht in SPEC-386 Nr. 6. Die tatsächliche Form, die versionsbezogene Referenz, die Siegelung und
alle Folgen der Objektmutation werden im selben Commit festgeschrieben. Geltende Abweisungs-, Rollback- und
Wiederholungsregeln, der Schutz vor Offenlegung, die Regeln des erfassten Schlüssels und sämtliche vorhandenen
Adapterzusagen gelten fort. Der Lauf behält seine eigenen Gruppen-, Fencing- und Fortschrittsregeln.

## Verglichene Alternativen

Regeln dieser Sektion: Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

| Option | Pro | Contra |
|---|---|---|
| A — Bestehende reine Lese- und Ersetzungsschnittstellen beibehalten | Keine zusätzliche Portspezifikation | Der verbindliche Standbezug für die gesamte fachliche Fortschreibung bleibt offen. |
| B — Zusätzliche persistierte Eintragsrevision mit bedingter Ersetzung | Ein ausdrücklich versionierter Änderungsvertrag wäre prüfbar | Neue persistierte Revisionsdaten und zusätzliche Konkurrenzverträge für die bestehenden Referenzoperationen wären erforderlich. |
| **C — Gebundene aktuelle Eintragslesung im bestehenden Tresorport (gewählt)** | Eine gemeinsame transaktionale Bindung für Writer, Lauf und beide Adapter; reine Lesungen und gespeicherte Datenform bleiben erhalten | Die Portsignatur, Adapterbindungen, Sperrfolge und die Vertragsfälle benötigen eine Ergänzung. |

## Konsequenzen

- Der gemeinsame reguläre Writer bindet den tatsächlich wiederverwendeten Eintrag und erhält dessen vollständigen
  gültigen Suchschlüsselbestand einschließlich der Referenzzahl. Der Lauf nutzt dieselbe Eintragslesung für seine
  fachliche Entscheidung; die Rückführung nutzt den bestehenden Leseweg.
- Alle Adapter halten die bisherige Geltungsraumprüfung und dieselbe transaktionale Eintragssperre. Der Tresor
  bleibt im vorgesehenen Schema unter eigener Rolle. Die D1-/T1-Formen und die Siegelungsdaten bleiben im vorhandenen
  Format; eine zusätzliche persistierte Revisionsspalte ist für die gewählte Bindung entbehrlich.
- Die öffentliche Signatur ergänzt der gemeinsame Vertrag mit regulären Nachweisen. Die gesamte Abnahme der
  Objektmutation, die vorherige Berechtigungsprüfung, Herkunft und Standwahl, Gleichheitsformen, Eindeutigkeit,
  Audit/Outbox und die vollständige PostgreSQL- und E2E-Abnahme gehören zum Produktpfad.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| `PseudonymVaultContract` auf Memory und PostgreSQL | VLT-CT-07 beobachtet in tatsächlich nebenläufigen regulären Transaktionen die Eintragsbindung bis Commit und bis Abbruch. Die nachfolgende gebundene Lesung liefert innerhalb endlicher Wartefrist den vollständigen jeweils festgeschriebenen Stand einschließlich Suchschlüsseln, Siegelung und Referenzzahl. VLT-CT-01–06 bleiben verbindlich. | `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Produkt-Durchstich, reguläre Unit- und Integrationsfälle | Gültige geschriebene Objektversion und vollständige Suchschlüssel, versionsbezogene Referenzen und gemeinsame Commit-/Rollback-Folgen, Wiedererfassung und Wiederholung; im Lauf auch der erhaltene Objektzustand und der verbindliche Gruppenfortschritt. | `make test`, `make integration-test` |
| Portsignaturen, Spec-Matrix und Gates | Öffentliche Signatur und gebundene Vertrags-/Integrationseinheiten entsprechen der Festlegung. | `make gates`, `make spec-abdeckung` |

## Re-Evaluierungs-Trigger

Wird ein neuer Tresoradapter ohne dauerhafte transaktionale Eintragsbindung eingeführt oder ändert sich der
persistierte Tresoreintragsvertrag, wird die Bindung der vollständigen Fortschreibung, der Referenzzahl und der
beobachteten Commit-Folgen gegen die tatsächliche Datenhaltung erneut geprüft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | slice-317 |
| 2026-12-22 | Accepted. Operatorfreigabe der gemeinsam nachgeprüften R2-Fassung. | [Nachschau](../../reviews/2026-12-22-slice-317-adr-0152-spec-plan-nachschau.md) |
