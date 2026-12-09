# Welle wave-003-persistenz: Persistenz, Audit und Mandantentrennung

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein eigener Meilenstein-Bezug.

**Verantwortlich:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Welle-Ziel

Der PostgreSQL-Adapter belegt Transaktionen, Objekt- und Relationsspeicherung, Mandantentrennung und die
reproduzierbare Schemaableitung an einer echten Datenbank. Die Welle liefert außerdem die Audit-Kette,
den Autorisierungsschritt und die produktive Ablage. Die Skalierungsmessung verwendet den echten Adapter
mit Rechtezähler. Der Umfang stammt aus der bisherigen Vorschau der [Roadmap](in-progress/roadmap.md).

## 2. Trigger (Welle startet)

- [Wave 002](done/wave-002-ports-results.md) liegt in `done/`.
- [ADR-0020](../adr/0020-persistenz-und-messagingprodukt.md),
  [ADR-0028](../adr/0028-persistenzschema-ableitung-der-schemadatei.md) und
  [ADR-0038](../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) stehen auf `Accepted`.

## 3. Closure-Trigger (Welle schließt)

- Alle zugeordneten Slices liegen in `done/`. Für die Lieferpunkte aus §4 liegen die produktiven Nachweise vor.
- `make gates` und `make durchstich-ganzer-weg` sind auf dem gemeinsamen Stand auf `main` grün. Der Durchstich
  belegt das Zusammenspiel der Persistenz mit den Aufrufern über Anlage, Regel, Rolle, Provisionierung und Entzug.
- Die Messung aus `slice-049` verwendet den produktiven Rechtezähler und hält Aufbau und Ergebnis fest.
- Die Closure-Notiz hält den gemeinsamen Prüfstand, die vier Trigger-Klassen und das Carveout-Audit fest.

## 4. Slices in dieser Welle

| Slice | Titel | Bezug |
|---|---|---|
| [slice-049](done/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md) | Skalierungsmessung mit rechterelevanten Werten | SPEC-203 Nr. 2, SPEC-386 Nr. 6 |
| [slice-053](done/slice-053-commandledger-verletzungen-und-schemaressource.md) | CommandLedger, RecordViolation und Schemaressourcen | SPEC-443, SPEC-446 |
| [slice-059](done/slice-059-werte-und-typen-der-datenhaltung.md) | Werte und Typen der Datenhaltung | SPEC-042, SPEC-446, SPEC-454, SPEC-470 |
| [slice-160](done/slice-160-autorisierungsschritt-identitaet-systemrollen-und-vorbehaltene-aktionen.md) | Autorisierungsschritt | SPEC-382, SPEC-383 |
| [slice-249](done/slice-249-belegung-von-zugangsdaten-und-orten-je-mandant.md) | Belegung von Zugangsdaten und Orten je Mandant | SPEC-357 Nr. 2 a) |
| [slice-251](done/slice-251-schemadatei-aus-registrierten-typen-ableiten.md) | Schemadatei aus registrierten Typen | SPEC-256, SPEC-470 |
| [slice-252](done/slice-252-audit-ketten-in-postgresql-schreiben.md) | Audit-Ketten in PostgreSQL schreiben | `SPEC-123` · `SPEC-222` · `SPEC-352` · `SPEC-441` |
| [slice-253](done/slice-253-auditkette-und-ausstellerschluessel-lesen.md) | Auditkette und Ausstellerschlüssel lesen | `SPEC-222` · `SPEC-441` · `SPEC-480` |
| [slice-254](done/slice-254-recordstore-fuer-die-installation.md) | RecordStore für die Installation | SPEC-446, SPEC-532 |
| [slice-255](done/slice-255-rechte-und-paketzaehler-in-postgresql.md) | Rechte- und Paketzähler in PostgreSQL | SPEC-386, SPEC-441 |
| [slice-256](done/slice-256-commandstore-in-postgresql.md) | CommandStore in PostgreSQL | SPEC-441, SPEC-443 |
| [slice-257](done/slice-257-objekt-und-relationsspeicher-am-abgeleiteten-schema.md) | Objekt- und Relationsspeicher am abgeleiteten Schema | SPEC-253 Nr. 10 d) · SPEC-256 · SPEC-441 Nr. 4 und Nr. 9 |
| [slice-258](done/slice-258-outbox-in-postgresql-vollstaendig.md) | Outbox im produktiven PostgreSQL-Adapter vervollständigen | SPEC-402 Nr. 3 · SPEC-441 Nr. 5 und Nr. 9 |
| [slice-259](done/slice-259-aktivierungsauftraege-und-offene-urheber-in-postgresql.md) | Aktivierungsaufträge, offene Urheber und Vermerke in PostgreSQL | SPEC-386 Nr. 8 und Nr. 9 · SPEC-441 Nr. 6 · SPEC-489 |
| [slice-260](done/slice-260-loeschprotokoll-und-vermerke-in-der-postgresql-ablage.md) | Löschprotokoll und Vermerke in der PostgreSQL-Ablage | SPEC-411 |
| [slice-261](done/slice-261-pseudonymtresor-in-postgresql.md) | Pseudonymtresor in PostgreSQL | SPEC-236 · SPEC-256 Nr. 7 · SPEC-441 |
| [slice-262](done/slice-262-mandantensatz-und-sperrhistorie-in-postgresql.md) | Mandantensatz und Sperrhistorie in PostgreSQL | SPEC-301 · SPEC-441 Nr. 3 |
| [slice-263](done/slice-263-rechtezaehler-im-neuberechnungslauf.md) | Rechtezähler im Neuberechnungslauf | SPEC-386 Nr. 1 und Nr. 6 · SPEC-203 Nr. 2 |
| [slice-264](done/slice-264-check-spalten-im-postgresql-schema-pruefen.md) | CHECK-Ausdrücke im PostgreSQL-Adapter erzeugen | SPEC-470 Nr. 3 c), Nr. 5 a) und Nr. 9 |
| [slice-265](done/slice-265-alle-audit-feldgruppen-in-postgresql-fortschreiben.md) | Alle Audit-Feldgruppen in PostgreSQL fortschreiben | SPEC-123 · SPEC-441 Nr. 7 |
| [slice-266](done/slice-266-portable-objektwerte.md) | Portable Objektwerte nach registriertem Datentyp | SPEC-001 · SPEC-254 · SPEC-440 |
| [slice-267](done/slice-267-signierten-mandantenmodellstand-aktivieren.md) | Signierten Mandantenmodellstand aktivieren | SPEC-041 · SPEC-384 · SPEC-385 |
| [slice-268](done/slice-268-aktives-modell-in-neuberechnungs-messkomposition-binden.md) | Aktives Modell in Neuberechnungs-Messkomposition binden | SPEC-203 Nr. 2 · SPEC-386 |
| [slice-269](done/slice-269-uebernommene-freigabeschluessel-fuer-modellaktivierung.md) | Übernommene Freigabeschlüssel für die Modellaktivierung | SPEC-185 · SPEC-336 |
| [slice-270](done/slice-270-skalarer-objekttext-verlustfrei-in-postgresql.md) | Skalarer Objekttext verlustfrei in PostgreSQL | SPEC-254 · SPEC-256 · SPEC-470 |
| [slice-271](done/slice-271-audit-persistenzports-auf-rollen-begrenzen.md) | Explizite Audit-Persistenzports auf ihre Rollen begrenzen | SPEC-082 · SPEC-441 |
| [slice-272](in-progress/slice-272-carveout-audit-wave-003-persistenz.md) | Carveout-Audit vor Abschluss der Persistenzwelle | Wellen-Closure |

### Lieferpunkte und Zuordnung beim Schnitt der weiteren Slices

- **PostgreSQL und Mandanten.** `blf-persistence-postgresql` trägt Transaktionen, Speicher, Schemadatei und
  Mandantentrennung. `slice-255`, `slice-256` und `slice-253` tragen
  `CounterStore`, `CommandStore` und `AuditChainStore`. `slice-262` trägt `Tenant.locks` im Mandantenspeicher.
  Dessen Spalte `blf_tenant.locks` speichert `from|until;…`, einschließlich des ALTER in `durchstich.sql`.
  Vertragsfall `PERS-CT-09` prüft Vorrang der
  wartenden ausschließlichen Sperre, Zeilensperren je Schlüssel und Wiedereintritt des Halters (SPEC-446 Nr. 3 d)).
  [ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) belegt den Vorrang für die Zählersperre
  als Advisory-Lock. Den Vorrang der Zeilensperren prüft der Adapter. Den zugehörigen Architekturtrigger tragen
  [`slice-271`](done/slice-271-audit-persistenzports-auf-rollen-begrenzen.md) und die
  [Audit-Rollenbeispiele](../../../harness/sensors/architecture-check.md#beispiele). Quellen
  [slice-135](done/wave-002-ports/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md) und
  [slice-242](done/wave-002-ports/slice-242-unbekannte-cursor-am-auditchainstore-abweisen.md) mit
  `PERS-CT-16` zur neutralen Abweisung unbekannter Cursor.
- **Objekte, Relationen und Hintergrundarbeit.** `blf-engine` schützt die bestehenden Objektbefehle `create` und
  `update` mit `MANAGED_TYPE_WRITE_REJECTED` (SPEC-253 Nr. 10 d), THR-085, SEC-103 (a) im Modul).
  [Slice 181](open/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md)
  übernimmt die Abweisungen bei Löschung sowie direkten und eingebetteten Relationsänderungen. Der Speicheradapter
  übernimmt `typeOf`, `pageByValue`, `removeForms`, Gleichheitsformen, Löschprotokoll, `eraseTenant`,
  `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED` bei jedem Fremdschlüssel. `byTarget` bekommt `after?`, sobald
  ein Aufrufer blättert. Der Speicheradapter übernimmt auch die übrigen Operationen von `OutboxStore` und
  `RecalculationStore`, das Schema für Aufträge, Aktivierungen, offene Urheber und Vermerke und deren
  Vertragsfälle gegen den Adapter. Quellen
  [slice-149](done/wave-002-ports/slice-149-objekt-und-relationsspeicher-rest-der-signaturen-und-faelle.md) und
  [slice-150](done/wave-002-ports/slice-150-outbox-und-neuberechnungsspeicher-rest-der-signaturen-und-faelle.md).
- **Schema und Nachweis.** `slice-251` liest beim Start
  [slice-016](done/wave-009-spec-review/slice-016-review-lieferung-nachweis.md) M-6 und
  [slice-017](done/wave-009-spec-review/slice-017-review-qualitaet-randbedingungen.md) M-11.
  Der Datenbanknachweis verwendet die abgeleitete Datei auf einer leeren Datenbank und prüft Datenbankabweisung,
  wirksamen Index und zwei Mandanten. `slice-264` belegt dialektfreie Schemaressourcen und die im PostgreSQL-Adapter
  erzeugten CHECKs der kanonischen Ausgabe.
  [LH-QA-34](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung)
- **Audit und Autorisierung.** `blf-security` trägt die Audit-Kette und `IssuerKeyRecordPort`, der sie liest
  (SPEC-480 Nr. 6 f)). Der Audit-Schreiber kodiert die Feldgruppen aus `slice-186` und `slice-236` bis
  `slice-238` kanonisch ab dem ersten Slice, der das jeweilige Feld schreibt (SPEC-123). Der erste Schreiber
  eines Installationsereignisses leitet die Kettenwurzel aus `installationId` ab und schreibt über
  `ChainedAuditWriter`. Sobald die PostgreSQL-Testumgebung unter `make test` startet, prüft der Adapter das
  Lesen von `governance`, `drift` und `occurred_at` aus `blf_audit`. Die Regel für das Wachstum der Kette durch
  Abweisungen und die Ausnahmeliste aus
  [slice-129](done/wave-002-ports/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md)
  sind entschieden. [ADR-0093](../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) und
  SPEC-352 tragen Zähler und Sammelereignis. Ihre produktive Anbindung übernehmen Wave 004 und Wave 005.
  `slice-252` und `slice-253` tragen Schreiben und Lesen der Kette in Wave 003.
  `slice-265` trägt die verbleibenden gespeicherten Feldgruppen aus CO-004 Teil 4b. Weitere Quellen
  [slice-055](done/wave-002-ports/slice-055-audit-ereignis-nach-der-spezifikation.md) und
  [Archiv der Port-Slices](done/wave-002-ports/archive.zip).
- **Ablage und Tresor.** `blf-archive-postgresql` übernimmt beim Schnitt des Ablageadapters die Byteordnung über
  Seitengrenzen und den Commit-Nachweis beider Ablageports auf der separaten PostgreSQL-Instanz
  ([SPEC-411][ablage-ports]).
  Den physischen Status `EXPIRED` von `ReidentificationGrant` in der primären PostgreSQL-Datenhaltung belegt
  [slice-168](open/slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md) mit `PSEUDO-E2E-006.24`
  ([SPEC-239 Nr. 3 g) und 4](../../../spec/specification.md#spec-239--rückführung),
  [SPEC-441 Nr. 6](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)).
  Beim Schnitt des Tresoradapters prüft der Durchstich die Scope- und Zahlengrenzen von `PseudonymVault`.
  Quellen [slice-176](done/wave-002-ports/archive.zip) und
  [slice-169](done/wave-002-ports/slice-169-luecken-von-tresor-und-schluesselsatz-architect-entscheid-danach-faelle.md).

- **Rechtezähler und Skalierung.** `slice-255` liefert den Rechtezähler nach SPEC-386 Nr. 6.
  `slice-263` bindet den Zähler im produktiven Neuberechnungslauf. `slice-269` übernimmt die
  Freigeberliste des Mandanten, `slice-267` aktiviert das signierte Modell. `slice-268` bindet das
  aktive Modell an Policy und Worker, einschließlich der belegten Erstbestimmung nach SPEC-386.
  Beim Schnitt sind `slice-049`, `slice-053` und
  [slice-057](open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) zu lesen. Für den Digest der
  `commandId` gilt `slice-017` M-13. Die Messung übernimmt aus `slice-043` die Zeile `ZUTEILUNG`, die Fäden je
  Replikat, getrennte Exit-Codes für Befund und Abbruch, den Kopplungskommentar in `Verbindungen.kt`, die
  Feldnamen der Lauf-p50 und den Fall „Fehler eines Workers“. Die Quellen stehen in `slice-049` §3.
- **Befristete Zuweisung.** Der Nachweis von `RoleAssignmentChanged.v1.validTo?` nach SPEC-465 Nr. 4 folgt dem
  ersten produktiven Schreiber der Gültigkeit in Wave 005. Die [Roadmap](in-progress/roadmap.md) hält den Trigger.

### Sichtung des Beobachtungs-Registers bei Eröffnung

Die folgenden Einträge aus dem [Beobachtungs-Register](observations/README.md) betreffen die Welle.

- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` hat einen Beleg. Die Pläne für Schema und Speicher
  prüfen Mandant und Schlüssel gemeinsam, einschließlich der Fremdschlüssel.
- `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht` hat zwei Belege,
  `BEO-ALL/vorrat-ohne-bindung-an-fadenzahl` hat einen. Die Messplanung prüft Exit-Codes,
  Fäden und Verbindungsvorrat im Produktionsaufbau.
- `BEO-ALL/szenario-der-nachweisliste-ohne-fall` hat einen Beleg. Der Schnitt der Adapter-Slices gleicht die
  Vertragslisten mit den Fällen gegen die produktiven Adapter ab. Für diese Treffer ist die Schwelle für
  einen eigenen Beobachtungs-Slice noch nicht erreicht.

## 5. Abhängigkeiten

- `wave-002-ports` liefert Ports, Vertragstests und Signaturstand. Die Adapter dieser Welle liefern die
  Datenhaltung und den Autorisierungsschritt für `wave-004-kern`.
- `wave-006-adapter` kann seit Abschluss von Wave 002 parallel laufen.
- `slice-269` geht `slice-267` voraus. Der produktive Modellnachweis aus `slice-267` bindet den
  Registry-Objektspeicher aus `slice-257`. `slice-268` folgt auf `slice-267` und `slice-263`.
  `slice-049` startet nach dem produktiven Nachweis der beiden Modellstände in `slice-268`.
- [slice-270](done/slice-270-skalarer-objekttext-verlustfrei-in-postgresql.md)
  startet mit einem gepinnten d-migrate-Release für neutrale Gleichheitsregeln und werttreue Typmigration.

## 6. Out-of-Scope für diese Welle

- Die allgemeine Modell- und Sprachabdeckung und die Umstellung des vollständigen Referenzwegs trägt
  [slice-073](open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) in `wave-004-kern`.
  Die IAM-Anwendungsfälle gehören zu `wave-005-iam`.
- Der Migrationsschritt der Referenzanwendung mit Generator-Pin, Flyway und E2E-Parität gehört zu
  `wave-007-kompositionen`. Diese Welle liefert dafür die abgeleitete Datei und ihren PostgreSQL-Nachweis.
- Die Skalierungsmessung dieser Welle liefert den Adapter-Befund. Das releasebindende Last-Gate liegt
  in `wave-008-release`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.
Die Zeiger lösen vom Ruheort `done/` auf.

Ergebnis: `wave-003-persistenz-results.md`, Geschwisterdatei im Ruheort.
Die Gates und drei Pflichtdurchstiche sind auf `4de9eb8b8` belegt.
Zähler: ../observations/README.md (Ruheort-Pfad, aktueller Link in §4).

[ablage-ports]: ../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter
