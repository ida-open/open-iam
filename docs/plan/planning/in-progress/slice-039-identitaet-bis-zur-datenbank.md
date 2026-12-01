# Slice slice-039: Identität anlegen und ändern bis zur Datenbank

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md)

**Berührte Spec-Stellen:** `SPEC-107` · `SPEC-110` · `SPEC-279` · `SPEC-283` · `SPEC-440` · `SPEC-441`

**Verantwortlich:** Claude Code auf open-iam-w1 (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Referenzanwendung legt eine Identität über die Driving Ports an und ändert sie; PostgreSQL speichert
Objekt, Glied der Audit-Kette und Outbox-Eintrag in einer Transaktion.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Regelauswertung und Rollenzuweisung — `slice-040`.
- Keycloak — `slice-041`.
- Zustellung der Outbox an einen Broker — der Eintrag wird geschrieben; die Messaging-Adapter folgen in
  `wave-006-adapter`.
- Weitere Kompositionen — `wave-007-kompositionen`.
- Vollständige Ports — nur was der Weg aufruft; `wave-002-ports` vervollständigt sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Modulzuschnitt: `blf-api` und `open-iam-api` sind die Port-Module (Ordner `ports/`); `IdentitySource`,
      `ProvisioningTarget` und `TargetReferences` liegen in `open-iam-api`; neues `open-iam-domain` als Domain-Modell
      (innen: höchstens `blf-model` und `blf-api`); Spezifikation und Sicht sind im selben Slice nachgezogen.
- [ ] Eine Identität anlegen und ändern gegen PostgreSQL: Objekt, Kettenglied und Outbox-Eintrag entstehen in einer
      Transaktion mit Policy-Entscheidung, ein Fehler hinterlässt nichts davon; Nachweis über ein `make`-Target
      ([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)).
- [ ] Ein zweiter Mandant kann die Identität weder lesen noch ändern, durch einen Test belegt
      ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `settings.gradle.kts` und Modulverzeichnisse | update | Modulzuschnitt |
| `spec/specification.md`, `spec/architecture.md` | update | Port-Zuordnung, Matrizen, Domain-Modul |
| Kern-Module, `blf-persistence-postgresql`, `open-iam-domain`, `open-iam-identity` | neu | Der Weg, so dünn wie möglich |
| Referenzanwendung (eigenes Verzeichnis) | neu | Komposition (`SPEC-283`), kein veröffentlichtes Artefakt |
| Compose-Datei für PostgreSQL mit Digest-Pin und Gate für die Pins | neu | Folgepflicht aus [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md): Gate, sobald die erste Testumgebung entsteht |
| `repo.mk`, `harness/README.md` | update | Targets mit ihrer Zeile |
| Tests | neu | Gut-, Fehler- und Mandantenfall nach [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |

Ansatz:

- Die Basispakete je Modul werden mit dem ersten Code festgelegt.
- Zuerst steht hier, welche Ports und Operationen der Weg aufruft; mehr entsteht nicht.
- Am Code zu klären: wie die Fachregeln in `open-iam-domain` auf den von Anwendern erweiterbaren Typ `identity` treffen,
  ohne ein zweites, starres Modell anzulegen. Vorschlag: Sie arbeiten auf den Kernfeldern und reichen ergänzte Felder
  unverändert durch. Das Ergebnis kommt in die Spezifikation.
- Der Weg erprobt die vorgeschlagenen [ADR-0002](../../adr/0002-code-first-objektmodell.md),
  [ADR-0006](../../adr/0006-transaktionale-outbox.md),
  [ADR-0022](../../adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) und
  [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md); sie sind keine Vorbedingung und werden danach
  bestätigt oder geändert.

Plan des Laufs (Schritt 4), in zwei Blöcken; der erste geht vorab auf `main`, damit `slice-004` und `slice-005` auf dem
Zuschnitt aufsetzen können:

1. **Zuschnitt.** `blf-api` nach `blf/ports/`, `open-iam-api` nach `iam/ports/` (reiner Move), neues Modul
   `iam/domain/open-iam-domain` (Abhängigkeit allein `blf-model` und `blf-api`). Die Spezifikation führt
   `IdentitySource`, `ProvisioningTarget` und `TargetReferences` in `open-iam-api` (`SPEC-093`, `SPEC-110`, `SPEC-279`,
   `SPEC-358`, `SPEC-501` und die Stellen, die den Ort nennen) und `open-iam-domain` als Domain der IAM-Module
   (`SPEC-110`, `SPEC-279`, `SPEC-061`/`SPEC-076`, soweit sie Modulmengen nennen); die Sicht zieht nach. Code der drei
   Ports entsteht nicht: Ihre Signaturen bringt `wave-002-ports`.
2. **Weg.** Was der Weg aufruft, und nichts darüber hinaus:
   - `blf-api`: `ObjectCommandPort` (`create`, `update`), `ObjectQueryPort` (`get`), `SecurityContext`, `TenantId`;
     Driven Ports `UnitOfWork`, `TenantRegistry` (`find`; `insert` legt die Mandanten des Durchstich-Tests an),
     `ObjectStore` (`find`, `insert`, `update`), `OutboxStore` (`append`), `AuditLog` (`append`), `RecordStore`
     (`insert`), `PolicyPort` (`decide`), `Clock`; Verträge `AuthorizationStep`, `AuditWriter`, `CatalogView`
     (`snapshot`) und `MutationParticipant` (`apply`).
   - `blf-engine`: Object-Komponente nach `SPEC-440` Nr. 5 in der Teilmenge des Wegs, Wiederholung bei `CONFLICT`
     (`SPEC-441` Nr. 2 e)); eine Schreibanfrage, die an einer unbekannten Typ- oder Attributkennung oder mit
     `OBJECT_NOT_FOUND` scheitert, erfasst ein Ereignis `REJECTED` in eigener Transaktion (`SPEC-123` e), `SPEC-442`).
     `blf-security`: Autorisierungsschritt (`HIDE` allein bei `attribute.read`) und `AuditWriter` mit Kette nach
     `SPEC-249`.
     `blf-policy`: Entscheidung aus einer festen Zuteilung von Berechtigungen zu Aktion und Typ. `blf-catalog`:
     `CatalogView` aus den registrierten Typen der Komposition.
   - `open-iam-domain`: Datensatz des Lebenszyklus mit seinem Anfangszustand bei der Anlage über die Objektports
     (`SPEC-338` Nr. 2: `PERSON`, `ACTIVE`). `open-iam-identity` besitzt und schreibt ihn als `MutationParticipant` in
     der Transaktion der Anlage; die Attribute der Identität reicht er unverändert durch.
   - `blf-persistence-postgresql`: JDBC-Umsetzung der Driven Ports; Mandant in jeder Abfrage (`SPEC-300` Nr. 5).
     Schema als Datei der Referenzanwendung (`obj_identity` mit Historie, Outbox, Kette, Mandantensatz, Datensätze).
   - `referenzanwendung/`: Komposition und der Durchstich-Test; `make durchstich` startet PostgreSQL mit Docker Compose
     (Digest-Pin, Projektname und Port je Lauf) und fährt ihn. Gate `make compose-pin-check` für die Digest-Pins.
   - Tests ohne Datenbank in `make test` (Object-Komponente gegen Testdoubles); Gut-, Fehler- und Mandantenfall gegen
     PostgreSQL in `make durchstich`.
   - Nicht auf dem Weg und deshalb benannt statt gebaut: `CommandLedger` (`SPEC-443`), Rechtezähler und Sperren nach
     `SPEC-386` Nr. 6, auch in der Transaktion einer Abweisung (`SPEC-442` Nr. 1 c)), Relationen, Regeln,
     Pseudonymisierung, Eindeutigkeit, Ableitung der Schemadatei (`SPEC-256`), Migrationsschritt (`SPEC-282`), Modelle
     der Policy (`SPEC-384`), Typdeklaration per Annotation (`SPEC-253`), Zuordnung der Identität (`SPEC-346`) und
     Systemrollen (`SPEC-382` Nr. 3), das Log der Ablehnungen ohne Audit-Ereignis (`SPEC-123` e), `SPEC-128`), die Form
     der Korrelationskennung nach `CORRELATION_ID_TOKEN_MAX_LENGTH` (`SPEC-494`; geprüft wird die UUID-Form);
     `CauseSet` führt allein den Principal als freie Art, nicht `origins` aus
     `CauseOrigin` mit `actors` (`SPEC-402` Nr. 1 und 2).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-003` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Modulzuschnitt und Transaktionsweg passen nicht in einen Lauf; der Zuschnitt wird dann ein
  eigener Slice davor.
- Zurück nach `open` (aus `in-progress`): Der Weg widerspricht dem Lastenheft.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Slice ist zu groß (Zuschnitt, Persistenz, Audit, Policy) — **Ausgang:** bei Closure.
- Die Spezifikation verlangt auf dem Weg mehr (Command-Ledger, Sperren, Zähler), als ein dünner Weg trägt; was fehlt,
  muss benannt sein — **Ausgang:** bei Closure.
- Neue Bibliotheken erhalten ihre Prüfsummen beim ersten Laden, ohne Herkunftsprüfung — **Ausgang:** bei Closure.
- Eine zugesagte Handlung hat keinen Port (`BEO-ALL/zugesagte-handlung-ohne-port`) — **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-handlung-ohne-port` (2×), als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
