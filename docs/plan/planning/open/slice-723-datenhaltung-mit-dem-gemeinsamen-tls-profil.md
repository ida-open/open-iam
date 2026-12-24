# Slice slice-723: Datenhaltung verwendet das gemeinsame TLS-Profil

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b),
Negative · [LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) Nr. 4

**Berührte Spec-Stellen:** `SPEC-267` Nr. 1 (c) und a), Nr. 2 bis Nr. 7, Nr. 11 c) und f) · `SPEC-298` Nr. 2 ·
`SPEC-441` Nr. 2 h) · `SPEC-057` (`SEC-17` (a) bis (f), (m) bis (q), (x), (s) ohne Broker und (w) für `persistence`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die Verbindung zur Datenhaltung ist immer verschlüsselt und geprüft. Eine Datenbank ohne TLS oder mit einem
ungültigen Zertifikat bekommt weder Zugangsdaten noch Daten.

**Herkunft:** am 2026-12-24 aus [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
herausgelöst. Heute nimmt die Komposition jede Verbindung, die ihr der Aufrufer öffnet; das Profil setzt niemand
durch. Die Baufreigabe gibt allein der Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Profil und Umsetzung — geliefert mit
  [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md); Einstellungen, Prüfung, Bericht und
  Audit — [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md).
- Ablage — [slice-719](slice-719-ablage-mit-dem-gemeinsamen-tls-profil.md).
- Broker, Workflow-Engine, OTLP und eingehendes REST, auch der Broker in `SEC-17` (s) —
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Verbindung des Migrationsschritts (`SPEC-282`) — sie öffnet das Verfahren des Betreibers, nicht der
  Persistenzadapter; die Dokumentation nennt seine Pflicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Datenhaltung:** `blf-persistence-postgresql` öffnet seine Verbindungen mit `TransportSecurity`; DP-1 bis
      DP-4 sind grün, ihre Mutationen rot.
- [ ] **Komposition und Dokumentation:** Die Referenzanwendung und ihre Werkzeuge verwenden diesen Weg; DP-5 und
      DP-6 sind grün, ihre Mutationen rot. `docs/user/betrieb-transportabsicherung.md` nennt die Pflicht zu TLS an der
      Datenbank.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle zum Vorrat der Verbindungen (`PostgresConnectionPoolTest`) und zu `ToolConnection`
      (`ToolConnectionTest`) bleiben mit ihrer Aussage grün.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresTransport.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Socket-Fabrik über `TransportSecurity`, Prüfung von Kette und Name erzwungen, kein Rückfall auf Klartext |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresConnectionPool.kt` | bleibt | öffnet über die übergebene Quelle; DP-4 prüft es |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/`, `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | DP-1 bis DP-4; PostgreSQL mit TLS und Test-PKI |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, `BlfModelComposition.kt` | update | Verbindungsquelle des Adapters mit Umsetzung und Einstellung für `persistence` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/ToolConnection.kt` | update | derselbe Weg für die Werkzeuge |
| `referenzanwendung/compose.yaml`, `compose-keycloak.yaml`, `compose-messung.yaml`, Fixtures der E2E-Läufe | update | Datenbank mit TLS und Test-PKI |
| `docs/user/betrieb-transportabsicherung.md`, `docs/referenzanwendung/schema-werkzeuge.md` | update | zweiter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

DP-1 bis DP-3 laufen in `make test` am Socket und in `make integration-test-blf-persistence-postgresql` an PostgreSQL,
DP-4 in `make test`, DP-5 und DP-6 in `make e2e-embedded`.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| DP-1 Kein Klartext | `SEC-17` (a), (c) | Datenbank ohne TLS und mit höchstens TLS 1.1: `TRANSPORT_NOT_SECURED`, kein Kennwort gesendet, auch wenn die Adresse eine schwächere Einstellung des Treibers nennt | Treiber fällt auf Klartext zurück; Einstellung aus der Adresse gewinnt |
| DP-2 Zertifikat | `SEC-17` (e), (f), (m) bis (p) | RSA 2048, SHA-1, fremde Kette, falscher Name, Rückruf an End- und Zwischenzertifikat, Stand nicht ermittelbar, ohne `serverAuth`: je abgewiesen. PKCS#1 mit SHA-256 und Platzhalter im äußersten linken Label: aufgebaut | je Prüfung: ausgelassen |
| DP-3 Angebot | `SEC-17` (b), (d), (q), (x) | Gegenstelle allein mit Suite, Gruppe oder Verfahren außerhalb des Profils: abgewiesen; PKCS#1 im Handshake wie in slice-717 (TA-4). (b) entfällt: Das Protokoll kennt keine Weiterleitung | Socket ohne Profil |
| DP-4 Vorrat | Zusatz nach `SPEC-441` Nr. 2 h) | Auch die Verbindung, die der Vorrat nach Ablauf der Lebensdauer oder nach einem Fehler neu öffnet, erfüllt DP-1 | Ersatzverbindung geht am Profil vorbei |
| DP-5 Abweichung | `SEC-17` (s) ohne Broker, (w) für `persistence` | `OFF` allein für `persistence`, Rückrufstand nicht erreichbar: Datenhaltung aufgebaut, Ziel A mit `TRANSPORT_NOT_SECURED` abgewiesen; Bericht mit einem Eintrag, je Kette ein Ereignis mit `connection:persistence`, Begründung und Akteur `bootstrap` | `OFF` gilt auch für Ziel A; Ereignis fehlt |
| DP-6 Komposition und Werkzeuge | Zusatz nach `SPEC-267` Nr. 1 (c) | Referenzanwendung und jedes Werkzeug mit `ToolConnection` weisen eine Datenbank ohne TLS ab; an der Datenbank mit TLS starten sie | Werkzeug oder Komposition öffnet selbst über den Treiber |

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-267` Nr. 1 (c) und a): Socket-Fabrik, erzwungene Prüfung | DP-1, DP-2, DP-6 |
| Nr. 2 bis Nr. 5, `SPEC-277` | DP-1, DP-2, DP-3 |
| Nr. 6, Nr. 7 | DP-2 |
| Nr. 11 c) und f) für `persistence` | DP-5; Prüfung der Angabe: slice-718 (TA-8) |
| Fitness Function [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) | keine Zeile betrifft die Datenhaltung |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Datenbank | ohne TLS · TLS 1.1 · 1.2 · 1.3; Angebot im Profil · außerhalb |
| Zertifikat | je Fall aus DP-2 · gültig |
| Einstellung | keine · `OFF` für `persistence` · schwächere Angabe in der Adresse |
| Verbindung | erste · Ersatz nach Lebensdauer · Ersatz nach Fehler; Komposition · Werkzeug |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat DP-1 bis DP-6 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. §3 legt fest, ob die Komposition daneben noch eine frei übergebene
Verbindungsquelle für Tests annimmt.

**Start** (`next` → `in-progress`): [wave-004-kern](../wave-004-kern.md),
[slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) und
[slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md) liegen in `done/`. Kein Slice in
`in-progress/` nennt in §3 `blf-persistence-postgresql`, `Basiskomposition.kt` oder die Compose-Dateien der
Referenzanwendung, und der Nutzer hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor der erste Teil von
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, und vor dem ersten
Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Adapter und Umstellung der Testumgebungen gehen nicht in
  einem Review durch; die Naht liegt zwischen den beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Alle E2E-Läufe brauchen danach eine Datenbank mit TLS. Dauer und Umfang der Umstellung sind nicht gemessen. —
  **Ausgang:** bei der Closure.
- Der Treiber baut seinen Socket selbst um; ob die Umhüllung wirkt, zeigt erst DP-3 an PostgreSQL (wie in slice-719).
  — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
