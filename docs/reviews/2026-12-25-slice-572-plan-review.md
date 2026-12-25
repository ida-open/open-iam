# Review-Report: Planreview slice-572 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, Entscheidungen und den Code, auf dem der Slice aufsetzt.

**Gegenstand:** `slice-572-schreibbindung-und-austragung-von-modulen-bauen`, Plan auf `main` `9ad47a77f`; Code auf dem
Zweig slice-296, `a58d6f805`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- SPEC-256 Nr. 1, SPEC-386 Nr. 6, SPEC-428 Nr. 3 bis 8, SPEC-441 Nr. 2 i) und Nr. 9 (`PERS-CT-30`), SPEC-203
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- Pläne slice-073, 280, 316, 522, 564, 606, 607, 615; `AGENTS.md` (Hard Rules)

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Slice bündelt drei eigenständige Lieferungen: den Herkunftsnachweis der Tabellen im Installationsstand samt Migration und Restore, den Port mit zwei Umsetzungen und die Bindung beider Kompositionen mit Werkzeug und Messung. Das ist kein einzeln prüfbarer Diff; `provenEmpty` und damit `PERS-CT-30` hängen am ersten Teil. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice; [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 6 | Plan §2, §3 · „Schemafreigabe und Migrationsartefakte“ | nein — Review | Slice zu groß |
| F-2 | HIGH | §3 verlangt Rückkehr nach `CREATED`, einen neuen Versuch derselben Komposition und nach Verlust in `READY` den Übergang nach `CLOSED`. `FrameworkLifecycle` hat keine Umsetzung in `src/main`; die `Basiskomposition` initialisiert im Konstruktor und ist nach einem Fehler nicht wiederverwendbar. Den Lebenszyklus baut slice-522 in Welle 014, die erst nach Welle 004 öffnet. | SPEC-428 Nr. 4, 5, 7 und 8 a) | Plan §3 · „ein neuer Versuch an derselben Komposition“, „führt nach Ablauf des Abschaltwegs zu `CLOSED`“; `Basiskomposition.kt` · „private val initialized = AtomicBoolean()“ | ja — kein solcher Fall möglich | Lieferpunkt hängt an einer späteren Welle |
| F-3 | HIGH | Bis zum Bau prüft `deregister` allein das aktuelle Layout. Daten in einer früheren oder nur historischen Tabelle desselben Moduls sieht es nicht und meldet `DEREGISTERED`. Danach verlangt der Löschlauf das Modul nicht mehr, und personenbezogene Daten eines gelöschten Mandanten bleiben stehen. Der Plan nennt diesen heutigen Zustand nicht, und die Anleitung warnt nicht davor. | SPEC-256 Nr. 1; [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Kontext und Nr. 4; [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `PostgresInstallationModules.kt` · „private val tables =“; `ModuleRegistry.kt` · „fun deregister“; `betrieb-restore.md` · „Stillgelegtes Modul austragen“ | ja — Zelle H3 | Datenverlust der Löschpflicht im Bestand |
| F-4 | MEDIUM | „Alle schreibfähigen Einstiege“ ist nicht aufgezählt. Neben `unitOfWork` gibt es `rightsSnapshot`, das ohne `READ ONLY` läuft und den Rechtezähler schon vor der Transaktion auf Sitzungsebene sperrt; der Modulschutz müsste davor stehen. Dazu schreiben die Upgrade-Werkzeuge an der Komposition vorbei. | SPEC-428 Nr. 8 a); SPEC-386 Nr. 6; SPEC-256 Nr. 1 | `PostgresUnitOfWork.kt` · „RIGHTS("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ")“ und „withSharedRights“; `StandCauseUpgrade.kt`; `PostgresValueFormUpgrade.kt` | ja — Zellen K3, K4, K9 | Schreibwege nicht aufgezählt |
| F-5 | MEDIUM | §3 beschreibt Ausgänge je Träger in Sammelsätzen, aber keine Zellen, keine Satztabelle und nur drei Gegenproben. Das Rennen „Bindung verloren, Arbeitsverbindung lebt“ und die Reihenfolge „erst Schutz, dann Bestätigung“ haben keine rote Mutation. | Reviewer-Skill, „Tragende Stelle ohne Fall“ | Plan §3 · Tabelle „Träger“, Zeile „Gegenproben“ | nein — Review | Tragende Stelle ohne Fall |
| F-6 | LOW | Die Haken „Tags“ und Abdeckungsmatrix, der zusätzliche E2E-Lauf vor dem Review und die Berührungen fehlen: slice-073, 280, 316 und 615 ändern `Basiskomposition.kt`, slice-606 `BlfModelComposition.kt`, slice-607 `ReferenceModuleRegistry.kt`. `Verantwortlich` und Startbedingung sind sonst stimmig. | Plan §2, §4 | Plan §2 und §4 | nein — Review | Gemeinsame Dateien nicht benannt |

### Szenario zu F-3

Ein Modul wechselt seine Tabelle; die alte führt noch Zeilen von Mandant A. Der Betreiber beendet alle Prozesse und
trägt das Modul aus. Die aktuelle Tabelle ist leer: `DEREGISTERED`. Später wird A gelöscht. Der Löschlauf
fragt nur eingetragene Module, das Modul fehlt, und die alten Zeilen bleiben. Es gibt noch kein Release, und einen
Aufrufer des Werkzeugs außerhalb der Tests gibt es nicht; deshalb genügt eine Warnung in der Anleitung bis zum Bau.

## Schnittvorschlag

| Teil | Inhalt | Ort und Reihenfolge |
|---|---|---|
| A, neu: „Herkunft der Modultabellen im Installationsstand nachweisen“ | Nachweis nach SPEC-256 Nr. 1 im Adaptergrundschema; Bereitstellung, Migration und Restore; `deregister` prüft gegen ihn | Welle 004; kann sofort nach slice-296 beginnen, ändert `Basiskomposition.kt` nicht |
| B, neu: „`ModuleUseStore` mit Vertragsfall und PostgreSQL-Adapter bauen“ | Port, Speicherdouble, Adapter mit eigener Sitzung, `PERS-CT-30`, Signaturstand | Welle 004, nach A; ändert `Basiskomposition.kt` nicht |
| C = slice-572 | Bindung beider Kompositionen, alle Schreibwege, Werkzeuglauf unter Ausschluss, Messung, Anleitung | Welle 004, nach B und slice-316 |
| an slice-522 | Rückkehr nach `CREATED` mit neuer Bindung, Verlust in `READY` bis `CLOSED`, Abschalten mit Frist vor der Freigabe | Welle 014, nach C |

Reihenfolge an `Basiskomposition.kt`: slice-280 (letzter Schritt), slice-073, slice-615, slice-316, C. C kommt zuletzt,
weil es jede Transaktion und den ganzen Startweg umhüllt; jeder spätere Umbau dort müsste sonst die Bindung mitziehen.

## Wortlaute

### Sofort, `docs/user/betrieb-restore.md`, „Stillgelegtes Modul austragen“ (F-3)

> **Grenze:** Der Lauf prüft allein die Tabellen, die das Modul in der eingesetzten Version anlegt. Tragen Sie ein Modul
> nicht aus, dessen Tabellen sich seit der Einrichtung geändert haben und noch bestehen: Der Lauf sieht Daten in älteren
> Tabellen nicht, und das Löschen eines Mandanten erreicht sie danach nicht mehr.

### Slice A

> **Ziel:** Der Installationsstand nennt je Artefakt alle physischen Tabellen, auch Historie und frühere Layouts. Das
> Austragen entfernt einen Eintrag nur, wenn dieser Nachweis vollständig ist und jede zugeordnete Tabelle leer.
>
> - [ ] **Nachweis:** Die Bereitstellung schreibt Schema und Nachweis in einer Transaktion; der Start ändert ihn nicht.
> - [ ] **Bestand:** Migration und Restore übernehmen fortgeführte Tabellen gegen das Inventar des Ausgangsstands. Ohne
>       vollständige Zuordnung gibt es keinen Nachweis.
> - [ ] **Austragen:** `deregister` liefert `DEREGISTERED` nur bei ganzem Nachweis und Leere, sonst `IN_USE` mit
>       unverändertem Verzeichnis.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| H1 | Ersteinrichtung, Modul leer | `DEREGISTERED`, Nachweis bleibt | Nachweis beim Austragen entfernt | Integration |
| H2 | Zeile in der aktuellen Tabelle, allein im zweiten Mandanten | `IN_USE` | allein ein Mandant gelesen | Integration |
| H3 | Zeile allein in einem früheren Layout bzw. allein in der Historie | `IN_USE` | allein aktuelle Deklaration gelesen | Integration |
| H4 | Nachweis fehlt, nennt das Artefakt nicht, ist widersprüchlich oder von einem anderen Stand; Tabellen leer | je `IN_USE` | fehlende Zuordnung zählt als leer | Integration |
| H5 | Artefakt nachweislich ohne Tabellen | `DEREGISTERED` | wie unbekannt behandelt | Integration |
| H6 | Tabelle von zwei Artefakten getragen, belegt | beide `IN_USE` | allein dem ersten zugeordnet | Integration |
| H7 | Migration mit unvollständigem Ausgangsinventar; Schemaänderung scheitert | kein neuer Nachweis; Schema und Nachweis unverändert | Nachweis in eigener Transaktion | Integration |
| H8 | Sicherung ohne Nachweis zurückgespielt | `IN_USE`, bis die Übernahme mit dem Inventar des Sicherungsstands gelingt | Katalog der aktuellen Anwendung genügt | Integration |

### Slice B

> **Ziel:** `ModuleUseStore` nach `SPEC-441` Nr. 2 i) steht in `blf-api`, mit Umsetzungen im Speicher und in PostgreSQL.
> Keine Komposition bindet ihn schon.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| U1 | `PERS-CT-30` in ganzer Breite | wie `SPEC-441` Nr. 9 | je Teilsatz eine | Vertrag, beide Adapter |
| U2 | Geschützte Transaktion offen, Bindung geschlossen, Werkzeug versucht den Ausschluss | `false` bis Commit bzw. Rollback, danach `true` | Schutz hängt nur an der Sitzung | Integration |
| U3 | Bindungssitzung vom Server beendet, Arbeitsverbindung lebt | nächstes `protect` ist `UNAVAILABLE`, bevor `work` läuft; keine Zeile geschrieben | Bestätigung ausgelassen | Integration |
| U4 | Haltepunkt zwischen Schutz und Bestätigung, dazwischen Verlust und Ausschlussversuch | Ausschluss `false`; `protect` `UNAVAILABLE` | Bestätigung vor dem Schutz | Integration |
| U5 | Neue Bindung gleichen Namens, alte Bindung versucht zu schreiben | `UNAVAILABLE` | Bestätigung prüft den Namen statt der Sitzung | Integration |
| U6 | Verbindung der Bindung bricht, eigene Quelle liefert sofort eine neue | alte Bindung bleibt ungültig | stilles Wiederverbinden | Integration |
| U7 | Arbeitsvorrat der Größe eins | Arbeit gelingt; die Bindung belegt keinen Platz | Bindung aus dem Vorrat | Integration |
| U8 | `bind` mit mehreren Namen, einer ist ausgeschlossen | kein Name bleibt gesperrt | Teilsperren bleiben | Vertrag, beide Adapter |

### Slice C (slice-572), §2

> - [ ] **Bindung:** Beide Kompositionen binden ihre Module vor dem Eintragen und schützen jede schreibende Transaktion
>       vor der Facharbeit. Nach dem Verlust schreibt die Instanz nichts; jede weitere Transaktion ist `UNAVAILABLE`,
>       und Driving Ports melden `NOT_INITIALIZED`. Den Übergang nach `CLOSED` und den neuen Versuch derselben
>       Komposition baut slice-522.
> - [ ] **Austragen:** Der Werkzeuglauf erwirbt zuerst den Ausschluss und prüft darunter den Nachweis aus Slice A. Die
>       Anleitung nennt Verbindungsbudget, Stilllegung alter Schreiber vor dem ersten Einsatz, `IN_USE` und technische
>       Fehler.
> - [ ] **Aufwand:** `make skalierungsmessung` nennt im selben Profil Durchsatz und Sitzungen vor und nach dem Schutz.

### Slice C, §3, Schreibwege (F-4)

| Weg | Behandlung |
|---|---|
| `unitOfWork` beider Kompositionen, auch Worker, Hintergrundarbeit, Broker-Eingang und Start | geschützt, an einer Stelle umhüllt |
| `PostgresUnitOfWork.rightsSnapshot` | bleibt ohne Modulschutz, wird dafür nachweislich nicht schreibfähig: Der Adapter weist in dieser Betriebsart jede schreibende Operation vor der Anweisung als Programmfehler ab. `READ ONLY` scheidet aus, weil der Leseweg den Mandantensatz mit `FOR SHARE` sperrt |
| `PostgresUnitOfWork.readOnlySnapshot` | nur lesend, unverändert |
| Upgrade-Targets und Schemabereitstellung | erwerben den Ausschluss der betroffenen Artefakte, ohne zu warten, und enden bei Belegung ohne Änderung |

Schreibt heute ein Weg über `rightsSnapshot`, stellt der Implementer ihn auf `unitOfWork` um und nennt ihn in §3.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| K1 | leere Modulmenge ohne Port; nichtleere ohne Port | Start ohne Sitzung; `PORT_NOT_CONFIGURED` mit `ModuleUseStore` | Port immer bzw. nie verlangt | Unit |
| K2 | Binden scheitert; Bestätigen beim Eintragen scheitert | `PORT_UNAVAILABLE`, kein Eintrag, keine Sperre bleibt | Eintragen vor der Bindung | Unit |
| K3 | je Schreibweg der Tabelle eine Transaktion nach dem Verlust | `UNAVAILABLE` ohne Fachwirkung | ein Weg ohne Hülle | Unit, dazu E2E für Objektbefehl und Worker |
| K4 | Upgrade-Target bei laufender Komposition | endet ohne Änderung | Ausschluss nicht verlangt | Integration |
| K5 | zwei Instanzen, eine beendet; Werkzeug; danach die zweite beendet | `IN_USE`, dann bei Leere `DEREGISTERED` | eine Bindung genügt nicht zum Halten | E2E |
| K6 | Werkzeug prüft, während eine Instanz startet | Start wartet oder scheitert, schreibt aber nicht vor dem Ende des Werkzeugs und trägt danach neu ein | Ausschluss nur auf der Verzeichniszeile | E2E |
| K7 | Modul mit Daten, alle Instanzen beendet | `IN_USE`, Eintrag und Merkmal unverändert | Leerheit nicht geprüft | E2E |
| K8 | Austragen, danach Mandanten löschen bzw. Löschprotokoll anwenden ohne das Modul | gelingt ohne das Modul; mit Daten wäre das Austragen abgewiesen (K7) | Eintrag bleibt nach `DEREGISTERED` | E2E, Löschprotokoll; Löschlauf Ausnahme: slice-510 |
| K9 | schreibende Operation in einer Transaktion aus `rightsSnapshot` | Programmfehler vor der Anweisung; Lesen samt Sperre des Mandantensatzes gelingt | Prüfung der Betriebsart entfernt | Integration |

### Slice C, §3, Satztabelle

| Satz | Zelle oder Ausnahme |
|---|---|
| SPEC-428 Nr. 3 c): Portpflicht, Ausfall beim Binden | K1, K2 |
| SPEC-428 Nr. 8 a): Bindung vor dem Eintragen, Schutz jeder Transaktion | K2, K3 |
| SPEC-428 Nr. 8 a): Verlust vor bzw. in `READY`, `CLOSED`, neuer Versuch | K3 für das Schreiben; Ausnahme: übrige Teile slice-522 |
| SPEC-428 Nr. 8 b): Ausschluss, Leerheit, `IN_USE`, Meldung nach Commit | K5, K6, K7; unbekannter Ausgang des Commits: Unit am Werkzeug |
| SPEC-256 Nr. 1: Ausschluss während einer Schemaänderung | K4; Nachweis Ausnahme: Slice A |
| SPEC-441 Nr. 2 i): Port und Sitzung | Ausnahme: Slice B |
| SPEC-386 Nr. 6: Schutz vor dem Rechtezähler | K3; `rightsSnapshot` schreibt nicht, K9 |

### §4, Start

> **A:** slice-296 liegt auf `main`. **B:** A liegt in `done/`. **C:** B und slice-316 liegen in `done/`, und kein
> Slice in `in-progress/` ändert `Basiskomposition.kt`.

In slice-522, §4, ergänzen: „slice-572 liegt in `done/`“, und in §3 die drei übergebenen Teile als eigene Zellen.

## Rennen und mehrere Instanzen

| Frage | Ergebnis |
|---|---|
| Austragen gegen laufendes Schreiben | Die Entscheidung trägt: Schutz bis Commit, Bestätigung danach, Ausschluss ohne Warten. Offen waren nur die Fälle (U2 bis U5, K6) |
| Verlust der Sitzung bei lebender Arbeitsverbindung | durch die Bestätigung auf der ursprünglichen Sitzung gedeckt; U3 und U4 halten sie |
| Mehrere Instanzen | geteilte Bindungen; K5 |
| Verklemmung | Der Ausschluss wartet nicht, geteilte Sperren vertragen sich. Übrig bleibt die Stellung zum Rechtezähler aus F-4 |
| Alte Instanz ohne Bindung neben dem neuen Werkzeug | nicht erkennbar; die Anleitung verlangt die Stilllegung vor dem ersten Einsatz |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Vorgänger 560, 564 und 578 | liegen in `done/`; [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) ist angenommen und passt zu SPEC-428 und SPEC-441 |
| Ist-Angaben zum Modulverzeichnis | stimmen; `ModuleUseStore` gibt es im Code noch nicht |
| Austragen eines nicht leeren Moduls im aktuellen Layout | heute schon abgewiesen und belegt, auch im zweiten Mandanten |
| Spezifikation | kein Widerspruch gefunden; eine Änderung ist nicht nötig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Slice zu groß · Lieferpunkt hängt an einer späteren Welle · Datenverlust der
Löschpflicht im Bestand · Schreibwege nicht aufgezählt · Tragende Stelle ohne Fall · Gemeinsame Dateien nicht benannt

## Verdikt

**Baubar:** nein, in der vorliegenden Fassung. Mit dem Schnitt ist Slice A nach slice-296 baubar, B nach A und C nach B
und slice-316. Eine Nachschau genügt je neuem Plan auf §1 bis §4.

**Übergabe:** an den Planner. Er zieht `wave-004-kern`, Roadmap, slice-522, slice-606 und slice-607 nach. Die Warnung
in der Anleitung (F-3) kann sofort als Doku-Änderung auf `main`.

## Nachtrag: Nachschau

**Review-Art:** Plan · **Gegenstand:** slice-572, §1 bis §4 auf `plan-start` `9df6f07e6`; Code auf slice-296 `a58d6f805`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

Nur gelesen: kein Gate, kein Testlauf. Grundlage ist der Bericht `2026-12-25-slice-572-plan-review.md`.

| Befund | Ausgang |
|---|---|
| F-1 (zu groß) | behoben; slice-771 und slice-772 gehen voraus |
| F-2 (`CREATED`, neuer Versuch, `CLOSED`) | behoben; slice-522 trägt L-1 bis L-3 und startet danach |
| F-3 (ältere Tabellen) | behoben; Warnung in der Anleitung, Bau in slice-771 |
| F-4 (Schreibwege) | behoben |
| F-5 (Zellen, Satztabelle, Mutationen) | behoben |
| F-6 (Haken, Berührungen) | behoben |

**Neu, LOW, zwei Angleichungen:**

- **K6** lässt „wartet oder scheitert“ offen. Mit der Festlegung aus slice-772, dass `bind` nicht wartet, lautet die
  Erwartung: „Der Start scheitert mit `PORT_UNAVAILABLE` und schreibt nichts; nach dem Ende des Werkzeugs gelingt ein
  neuer Start und trägt das Modul neu ein.“
- **`ModuleRegistry.kt`** steht unter der Strukturprüfung in `ManifestStructureTest` und `ManifestWiringTest`. Die Zeile
  der Tests in §3 ergänzen: „… `ManifestStructureTest.kt`, `ManifestWiringTest.kt`: erlaubte Form mit Ausschluss vor dem
  Lesen; ein Gegenbeispiel ohne Ausschluss wird abgewiesen“.

In §4 entfällt der Satz „eine kurze Nachschau auf §1 bis §4 steht aus“.

**Verdikt:** baubar mit den zwei Angleichungen, sobald slice-772 und slice-316 in `done/` liegen und kein anderer Slice
`Basiskomposition.kt` ändert. Eine weitere Nachschau ist nicht nötig.
