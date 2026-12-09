# Welle wave-003-persistenz — Persistenz, Audit und Mandantentrennung — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-003-persistenz
**Abschluss:** 2026-12-09
**Verantwortlich:** Codex

## Was wurde geliefert?

- Der PostgreSQL-Adapter trägt Transaktionen, Registry-Objekt- und Relationsspeicherung, Aufträge,
  Rechtezähler und Mandantentrennung.
- Die Audit-Ketten schreiben und lesen die Feldgruppen online und im Archiv. Die Architekturprüfung bindet
  die Audit-Persistenzports an die vorgesehenen Rollen. Der produktive AuditVerifier ist Slice 273 zugeordnet.
- Der produktive Modellpfad aktiviert signierte Mandantenstände. Slice 049 misst die Neuberechnung mit beiden
  Modellständen und belegt Rechtewirkung, Restbestand und Ergebnisgleichheit.
- Gewöhnlicher Registry-Objekttext wird verlustfrei gespeichert. Der gepinnte d-migrate 1.18.0 erzeugt die
  DDL für Neuaufbau und gebundenes Upgrade. PostgreSQL belegt Gleichheit vor Pagination, Mandantentrennung,
  Eindeutigkeit bei Hashkollision und Konkurrenz sowie den vollständigen Ausgangsstand nach Abbruch.

## Was hat funktioniert?

- Der [Pin-Beleg](../../adr/belege/0034/versionswechsel-1.18.0/README.md) trennt Werkzeugherkunft,
  Wiederholungsproben und die neuen neutralen Eingaben. Die produktive Vorstart-Anwendung prüft den Katalog
  unter Sperre bis zum Commit. Die DDL stammt aus dem Zieltreiber.
- Der [Messbericht](../../adr/belege/0023/messbericht-slice-049.md) trennt die Skalierungsquote des A-Bestands
  vom Durchsatz des B-Bestands und bindet beide an ihren Prüfstand.

## Was ging anders als geplant?

- Der A-Bestand erreichte 1,533 gegenüber dem Ziel 1,600. Die Betreiberentscheidung behält die Richtungs-Auditkette,
  den Rechtezähler und den Zielwert bei. Die Diagnose-Slices 274–276 liefern Messgrenzen, zusätzliche Messpunkte
  und einen beobachteten Abbau doppelter Abfragen beim Laden.
- Der erste produktive Schreiber der Gültigkeit einer Zuweisung lag außerhalb dieser Welle. Die Roadmap trägt
  `RoleAssignmentChanged.v1.validTo?` an diesem Schreibpfad in Wave 005.
- Die neuen Gleichheitsregeln benötigten Format 1.1. Die Referenz verwendet Format 1.0 für Ausgaben ohne
  Gleichheitsregel und übernimmt den gebundenen Typwechsel mit dem neuen Pin.

## Steering-Loop-Einträge

- **Sensor-Vertrag geschärft** — liegt in `harness/sensors/skalierungsmessung.md §Ausgänge`.
  Der direkte Sensorstatus und der Schlussdatensatz tragen Befund und technischen Abbruch. GNU Make zeigt den
  Erfolg oder Fehler des Rezepts. Auslöser: `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht`
  (slice-005, slice-043, slice-049).

- **Review-Regel ergänzt** — liegt in `AGENTS.md §3.9`.
  Der Vergleich verwendet die vertragliche Wertsemantik; bei kanonischen Eingaben prüft der Fall die Abweisung
  vor Gleichheitsprüfung und Replay. Auslöser: `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert`
  (slice-066, slice-110, slice-270). Der ECDSA-Rest aus slice-110 bleibt beim Freigabenachweis in Wave 004.

## Beobachtungs-Register (Zeiger)

Das [Beobachtungs-Register](../observations/README.md) führt die Einträge und ihre Belegdateien.

## Folge-Slices

- Slice 250 bindet die Gegenstelle einschließlich Tokenabruf im Zielpfad.
- Slice 273 bindet AuditVerifier und die kanonische Governance-Hashform.
- Slice 181 belegt die Objekt- und Relationsanwendungsfälle. Slice 073 trägt die ausgelieferte Policy im
  Referenzweg.
- Wave 007 trägt die vollständige Migration und die Paritätsnachweise der Kompositionen. Wave 008 trägt die
  releasebindende Lastmessung.

## Offene Slice-Pläne aus der Port-Welle

Am Stand `4de9eb8b8` lagen die folgenden Pläne gegenüber `71d59432f` bytegleich am selben Lifecycle-Pfad.
Die Vorbedingungen und der Zielumfang tragen ihre jeweilige Priorität weiter. Slice 199 ist die gemeinsame Herkunft
von slice-229 bis slice-234. Ihre Starttrigger trennen Katalog, zweite Person, Vertretung, Hintergrundarbeit,
Audit-/Outbox-Szenarien und die vorgelagerte Spec-Reihenfolge.

| Gruppe | Ausgang | Verbleibender Grund |
|---|---|---|
| `slice-061`, `slice-062`, `slice-153`, `slice-244` | bestätigt | Die Fälle benötigen produktive Regeln, Prozess- oder Messaging-Ports der Kernwelle. |
| `slice-190`, `slice-229` bis `slice-234`, `slice-246`, `slice-248`, `slice-250` | bestätigt | Die Ziele betreffen die IAM-Anwendungsfälle, deren Vertragsfälle und die Gegenstellenbindung. |
| `slice-132` | bestätigt | Die LDAP-Grenze wird am konkreten Adapterpfad belegt. |
| `slice-057` | bestätigt | Der Entscheidungsstand des Ereignisses bleibt an die Spec-Reconciliation gebunden. |
| `slice-006`, `slice-063`, `slice-074` | bestätigt | Zielrechte, abgelehnte Aktionen und die Neubewertung des Sicherheitsbefunds brauchen verschiedene Nachweise. |
| `slice-075`, `slice-078`, `slice-097`, `slice-174` | bestätigt | Typmodul-Architektur, Quellzonen, Lastfehlergrenze und veraltete Werte haben je einen eigenen Prüfauslöser. |

## Verifikation

- Gemeinsamer Hauptstand `4de9eb8b89876bb20e4b072a53d0e5c8342e762d`.
- `make gates` endete mit Exit 0 nach 364 s. 42 von 44 Prüfeinheiten wurden übernommen.
- Im frischen Klon dieses Stands bestanden `make durchstich` (203 Fälle), `make durchstich-keycloak`
  (13 Fälle) und `make durchstich-ganzer-weg` (ein Fall) jeweils mit Exit 0. Die XML-Berichte weisen
  keine Fehler, Fehlschläge oder übersprungene Fälle aus.
- [Unabhängige Verifikation des gemeinsamen Stands](../../../reviews/2026-12-09-slice-272-verifikation.md).
- Slice 270 belegt die gekoppelten Neuaufbau-, Upgrade-, Rollback- und Laufzeitpfade.
- Die vorhandenen unabhängigen Sammelberichte benennen die einzelnen geprüften Slices und ihre Hauptstände.

## Carveout-Audit

Alle aktiven Carveouts wurden am 2026-12-09 gegen `4de9eb8b8` geprüft.

| Carveout | Ausgang | Verbleibender Nachweis |
|---|---|---|
| [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Weiter aktiv. Slice 249 belegt die Belegung je Mandant. | Slice 250 bindet die Gegenstelle einschließlich Tokenabruf. |
| [CO-004](../../carveouts/done/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) | Weiter aktiv für Teil 4b. Die Feldgruppen sind online und im Archiv speicher- und lesbar. | Slice 273 bindet den AuditVerifier und die Governance-Hashform. |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Weiter aktiv für die offenen Einzelpunkte. R-2, R-7 und R-17 sind über Slice 059 aufgelöst. | R-44 folgt der Snapshot-Bindung im Kern und dem ersten produktiven Schreiber der Gültigkeit, erwartet in Wave 005. Beginnt der Prozesskern in Wave 004 mit dem Schreiben, gehört der Nachweis zu diesem Slice. Die übrigen Träger stehen in der Akte. |

**Einzelbelege.** Die [Verifikation von Slice 249](../../../reviews/2026-12-08-slice-249-verifikation.md)
belegt Belegung und Rest V-3. Die
[Verifikation von Slice 265](../../../reviews/2026-12-08-slice-265-verifikation.md)
belegt die vollständigen Feldgruppen. R-2, R-7 und R-17 sind über die
[Verifikation von Slice 059](../../../reviews/2026-12-08-slice-059-verifikation.md) belegt.
Am Hauptstand `4de9eb8b8` schreibt `AssignmentGate.changed`
`validFrom` ohne `validTo`. `OutboxEventWriter` setzt `schemaVersion` weiterhin nicht.
[AssignmentGate](../../../../iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt)
·
[OutboxEventWriter](../../../../blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/OutboxEventWriter.kt)

## Audit der weiteren Trigger-Klassen

- **Bootstrap-aware Gates.** Die `reviews`-Bindung in `.d-check.yml` führt die nach SPEC-504 fällige Prüfung
  auf dem Hauptstand. Der Trigger aus [ADR-0065](../../adr/0065-pruefung-der-review-zusagen.md) ist erfüllt.
  Die Produktparität von M4 und die releasebindende Lastprüfung folgen in den vorgesehenen Wellen.
- **ADR-Trigger.** [ADR-0034](../../adr/0034-migrationsschritt-generator-d-migrate.md) ist nach Pinwechsel und
  Formatwechsel erneut geprüft. P1, P3, P5 und P7–P12 bleiben grün. Der Kandidat liest Format 1.1 und erzeugt
  transaktionale PostgreSQL-DDL. Die Rolle des Generators bleibt bestehen. Die zusätzlichen Regeln bindet
  [ADR-0097](../../adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md).
- **Audit und Skalierung.** Der Rollenbeleg aus Slice 271 erfüllt den Architekturtrigger von
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md). Für den Lasttrigger belegt die
  Messung keinen dominierenden Kettenkopf-Warteanteil. Die Rechtezähler-Wartezeit belegt den kombinierten
  Trigger aus [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) nicht. Die Betreiberentscheidung
  bestätigt
  beide ADRs und behält 1,600 als Zielwert.
- **Gates und Stempel.** Warmlauf auf `5cc8d3b1b` mit 37 von 44 übernommenen Einheiten: 92 s.
  Der gemeinsame Hauptstand `4de9eb8b8` lief mit 42 von 44 übernommenen Einheiten in 364 s.
  Eine vergleichbare Reihe über die Welle fehlt. Die Einzelwerte tragen keine Aussage über den Wellenmittel-Trigger.
  Die bestehende Prüffolge bleibt verbindlich. Der erste vergleichbar protokollierte
  Warmlauf der Kernwelle führt den Vergleich fort. Einzelstempel stammen aus ihren Prüfeinheiten.
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
  [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)
- **Hard Rules.** Die Prüfungen des gepinnten Images ersetzen die Signaturprüfung beim Schreiben von
  Abhängigkeitsprüfsummen noch nicht. Die Herkunfts- und Stempelregeln bleiben in Kraft.
