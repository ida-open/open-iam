# Slice slice-522: Lesende Kern-Ports, Archivseiten und Herunterfahren bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [SPEC-434](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-435](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-481](../../../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse) ·
[SPEC-489](../../../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1 und 7 · `SPEC-411` Nr. 5 und 8 — gelesen, nicht geändert; eine Änderung ist
ein eigener Schritt des Architects.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Drei Driving Ports aus `blf-api`, die heute nur in `testFixtures` von `blf-testing` umgesetzt sind, bekommen
eine Umsetzung in `src/main`: `AuditQueryPort` in `blf-security`, `RecalculationJobPort` in `blf-engine` und
`FrameworkLifecycle` mit der Frist `FRAMEWORK_SHUTDOWN_TIMEOUT` in `blf-engine`. Das Lesen der Ablage begrenzt die
Seite auf `ARCHIVE_PAGE_SIZE` und weist einen kleineren Wert als `ARCHIVE_CONFIGURATION_INVALID` ab. Die
Basiskomposition der Referenzanwendung bindet die drei Umsetzungen.

**Herkunft:**
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund mit dem gelesenen Pfad.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein REST-Zugang zu diesen Ports — einen REST-Driving-Adapter baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine Änderung der Port-Signaturen — die Verträge stehen in `blf-api`; eine Änderung wäre ein Vertragsbruch und ein
  eigener Schritt des Architects.
- Keine Erfassung eines Restore — `AuditRecovery`, Prüfpunkt mit Lücke, `applyRestore` der Teilnehmer und die Prüfung
  je Kette baut [slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md)
  vorher, weil Slices anderer Wellen sie brauchen. `initialize` ruft diesen Schritt an der Stelle nach `SPEC-428`
  Nr. 3 d) und übernimmt `restoreId` und `auditVerification` in den Bericht.
- Keine Fehlercodes erschöpfter Neuberechnungsaufträge — sie trägt
  [slice-519](slice-519-fehlercodes-erschoepfter-und-voruebergehender-auftraege-setzen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] `AuditQueryPort` und `RecalculationJobPort` haben je eine Umsetzung in `src/main`, die die bestehenden
      Vertragsfälle des Testkits bestehen und die die Basiskomposition bindet. Beim regulären Verwerfen eines
      Auftrags bindet die Umsetzung die nach SPEC-004 l) und SPEC-386 Nr. 9 a) (4) geschuldeten Attributpositionen
      samt Urhebermenge an den in
      [slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) vorgesehenen
      gemeinsamen Speichervertrag (SPEC-441 Nr. 4 g) (2)); die regulären Fach- und PostgreSQL-Fälle beobachten diese
      Wirkung
      auch bei gleichem unbestimmtem Wert zusammen mit Vermerk, dem `DISCARDED`-Compare-and-Set und Audit. Die
      jeweils gültige Festlegung zum überholten Wert und die unveränderten Standmengen der übrigen Positionen sind
      Teil desselben Nachweises.
- [ ] `FrameworkLifecycle` hat eine Umsetzung in `src/main` mit der Frist nach `SPEC-434` (Default, Wert 0, eigene Frist
      des Aufrufs geht vor); das Lesen der Ablage hält `SPEC-435` mit Default, Grenzwert 1 und abgewiesenem Wert 0.
- [ ] Jede Position aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren
      Wortlaut prüft; die neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von
      ihnen mehr unter „Ohne Nachweis“. Gemeint sind die vier `SPEC-*` in **Bezug**; die `LH-*` und ADRs in **Bezug**
      bindet dieser Slice nur mit den Positionen, die er nach den Zuordnungstabellen von slice-490 und slice-492 trägt.

### Abnahme- und Closure-Pflichten

- [ ] **Abschalten aller Worker**, übernommen aus
      [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md): `shutdown` hält
      alle Worker der Komposition an (Prozesse, Neuberechnung, Provisionierung, Schlüsselabgleich), auch laufende
      Aufrufe zwischen zwei Mandanten, mit einer gemeinsamen Frist, und nennt die Zahl der noch laufenden Aufrufe.
      `RecalculationRunner` weist direkt gerufene Arbeit außerhalb von `READY` ab. Die Frist begrenzt auch das Ende von
      Archivtransport und Brokerrollen; heute wartet `Basiskomposition.close` darauf ohne Grenze. §3 führt je Worker und
      für beide Teile eine Zelle mit roter Mutation, bevor der Slice nach `in-progress/` geht.
- [ ] **Startfehler bleibt sichtbar**, übernommen aus
      [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md): Scheitert die
      Initialisierung und danach auch das Schließen der Komposition, wirft sie den Fehler der Initialisierung mit seinem
      Code; der Fehler des Schließens hängt an ihm als `suppressed`. Fall: Der Start scheitert nach der Anmeldung der
      Momentmetrik, und ihr Abmelden wirft. Rote Mutation: Der Fehler des Schließens verlässt den Start.
- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` je Position aus **Bezug** den Zustandsraum aus dem
      Wortlaut und jeden Satz mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `E2E-017`, `E2E-038`, `E2E-043` laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht. Zu `E2E-017` baut dieser Slice auch die Abweisung: Ohne `UnitOfWork`
      scheitert die Initialisierung mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` (`SPEC-120`), bevor eine Anfrage angenommen
      wird, und die Testdatenbank sieht keine Anweisung. Rot, wenn der Start ohne `UnitOfWork` gelingt oder einen
      anderen Code meldet. `E2E-043` läuft auf den Persistenz-Ports im Speicher aus dem Testkit, mit der Abschaltung aus
      [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md) und gesperrten Netzverbindungen.
- [ ] **Security-Fälle:** `SEC-94` und aus `SEC-70` der Teil „vor und während der Initialisierung zugreifen“
      (`SPEC-057`) laufen vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts
      hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/` (Umsetzung von `AuditQueryPort`) | neu | `SPEC-481` |
| `blf/core/blf-engine/src/main/` (Umsetzung von `RecalculationJobPort`) | neu | `SPEC-489`; liest über die Hülle `RecalculationStore.checked()` aus [slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md) |
| `blf/core/blf-engine/src/main/` (Umsetzung von `FrameworkLifecycle` auf `LifecycleWorkAdmission`) | neu | `SPEC-434`, `SPEC-428` Nr. 7 |
| `blf/adapters/driven/blf-archive-postgresql/src/main/` (`ArchiveDatabaseConfiguration`, `PostgresArchive`) | update | `SPEC-435` |
| `Basiskomposition` (`referenzanwendung`) | update | Bindung der drei Umsetzungen |
| Testquellen der genannten Module und Vertragsfall-Läufe gegen die neuen Umsetzungen | update | Fälle mit Tag |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` neu erzeugt |

**Zustandsraum und Satztabelle.** Vor dem Start trägt §3 je Position aus **Bezug** die Matrix des Zustandsraums, den
der Wortlaut aufspannt, und die Satztabelle mit dem Ausgang jedes Satzes.

- **Berichtbindung der Archiv- und Mandantenbestände:** `FrameworkLifecycle.initialize` übernimmt den vollständigen
  gespeicherten `Long`-Rückstandsbestand aus 315 in `InitializationReport.pendingArchiveEntries` (SPEC-411 Nr. 2 und Nr.
  10 d)). Der reguläre Berichtfall verwendet tatsächliche ausstehende Lösch- und weitere gebundene Archiveinträge und
  deren bestätigte Nachholung. `archive` übernimmt er aus
  [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md).
  Er prüft die vollständige Zahl, auch bei
  abgeschalteter Ablage, und deren aktualisierten Stand nach regulärem Wiederanlauf. Die von 510 gelieferte eigene
  Wiederanwendung eines Mandanteneintrags bindet der Lifecycle vor `READY` nach SPEC-301 Nr. 7 und trägt die tatsächlich
  noch ausstehenden Mandantenlöschungen in `pendingTenantDeletions`. Der reguläre Startbericht beobachtet den
  festgeschriebenen Mandantenstand und die Freigabe der übrigen Mandanten nach Anwendung.
- **Restore-Angabe über den Port:** `initialize` mit `RestoreNotice` führt den Schritt aus slice-578 genau einmal vor
  jedem anderen Schreiben aus; der Bericht trägt `restoreId` und je Kette eine Prüfung, ohne Angabe fehlen beide. Ein
  zweiter Aufruf nach `READY` mit anderer Angabe ist `INITIALIZATION_STATE_INVALID` ohne Wirkung. Rot, wenn `initialize`
  die Angabe nicht weiterreicht oder den Bericht ohne Prüfung liefert (Unit).
- **Wiederaufnahme und `lastCode`**, übernommen aus
  [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md): Die Wiederaufnahme eines Auftrags
  entfernt `lastCode` (`SPEC-004`): Ein Auftrag mit `lastCode`, der in `QUARANTINED` steht, trägt nach
  `ResumeRecalculationJob` keines. Rote Mutation: Das Feld bleibt stehen. (Unit)

**Übergabe aus** [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)
(`SPEC-428` Nr. 4, 5, 7 und 8
a)):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| L-1 | Initialisierung scheitert nach der Bindung; danach ein neuer Versuch derselben Komposition | `CREATED`, keine Sperre bleibt; der neue Versuch erwirbt eine neue Bindung und gelingt | alte Bindung wiederverwendet | Unit |
| L-2 | Bindung geht in `READY` verloren | `UNAVAILABLE`, keine neue Übernahme, nach dem Abschaltweg `CLOSED` | Instanz bleibt in `READY` | Unit, E2E |
| L-3 | Abschalten mit offener Schreibarbeit, innerhalb der Frist und darüber | die Bindung endet erst nach der Arbeit bzw. nach Ablauf der Frist | Freigabe vor dem Ende der Arbeit | Unit |

**Übergabe aus**
[slice-805](../done/slice-805-weitere-beispiele-und-schaubilder-in-der-anleitung-zur-komposition.md)
§6: `Initialisierung.kt` und `Behaelter.kt` unter `beispiele/` der Referenzanwendung laufen am Double. Der Slice führt
ihre Fälle auch gegen seine Umsetzung aus und zieht Beispiel und Ausschnitt in `docs/user/komposition.md` nach, wenn sie
abweicht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) liegt in
`done/`, ebenso [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md).
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) liegt in `done/`.
Kein Slice in `in-progress/`
ändert eine der Dateien aus §3, und §3 trägt Matrix und Satztabelle je Position.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine der drei Port-Umsetzungen braucht eine neue Tabelle oder
  eine Schemaänderung der Persistenz; der Planner schneidet sie dann als eigenen Slice ab.
- `in-progress` → `open` (blockiert — Carveout?): Der Wortlaut einer Position lässt zwei Lesarten zu; §6 nennt sie, und
  der Slice wartet auf die Entscheidung des Architects.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine `SPEC-*` aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Umsetzung in `testFixtures` weicht vom Wortlaut ab, und die Vertragsfälle bestehen nur mit ihr. — **Ausgang:** bei
  der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Hauptcode in
`blf/core/`, im Archiv-Adapter und in der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: kein Eintrag betrifft diese Ports.

Alle berührten Sub-Areas GF.
