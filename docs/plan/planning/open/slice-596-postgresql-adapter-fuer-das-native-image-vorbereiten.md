# Slice slice-596: PostgreSQL-Adapter für das native Image vorbereiten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-44](../../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a), b), d) und e)
· [LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) ·
[ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 3, Nr. 5,
Nr. 6 und Nr. 8

**Berührte Spec-Stellen:** `SPEC-995` Nr. 2 a) bis c) und e), Nr. 3 und Nr. 4 · `SPEC-446` Nr. 3 g) · `SPEC-996` ·
`SPEC-076` i) (Unterpaket `imagelaufzeit`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Persistenz und Ablage bringen mit, was ein natives Image für Datenbankverbindung, Ressourcen und Treiber
braucht. Der Name einer Verletzung kommt ohne Reflection aus dem Treiber, und eine fehlende Ressource hat einen eigenen
Fehlercode.

**Herkunft:** [ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
§Folge-Slices; einen Träger gab es bis 2026-12-22 nicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Beide Adapter teilen Treiber, Form der Angaben und Prüfung. Er hängt nicht an den
Typmodulen und kann neben ihnen laufen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Lauf im Image — [slice-599](slice-599-nativen-lauf-der-basiskomposition-bauen.md); bis dahin belegt `make test`
  allein, dass die Angaben vollständig sind.
- Keine Wrapper statt der Proxies — die ADR verwirft sie.
- Keine Angaben für andere Treiberversionen — nach `SPEC-995` Nr. 4 nicht zugesagt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Name der Verletzung:** `blf-persistence-postgresql` liest das Serverfeld über
      `PSQLException.serverErrorMessage`; `getMethod` und das verschluckte Scheitern entfallen. Das Verhalten bei
      anderen Ausnahmen bleibt.
- [ ] **Angaben:** Beide Adapter tragen `reachability-metadata.json` zu Proxies, Ressourcen, Treiber und Socket-Fabrik.
      `make test` hält sie gegen das Treiber-Jar der gepinnten Version und gegen die gelesenen Ressourcen; keine Klasse
      wird beim Bau initialisiert.
- [ ] **Ressourcen und Zone:** Eine fehlende Ressource des Frameworks endet mit `FRAMEWORK_RESOURCE_MISSING` und ihrem
      Pfad. Alle Stellen nach `SPEC-076` i) liegen im Unterpaket `imagelaufzeit`.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/` (`build.gradle.kts`, `PostgresUnitOfWork.kt`, `PostgresConnectionPool.kt`, `PostgresPolicyBudget.kt`, `PostgresSchema.kt`, `PostgresVaultSetup.kt`, `resources/META-INF/native-image/`) | update, neu | Treiber als `implementation`, typisiertes Feld, Umzug in die Zone, Angaben |
| `blf/adapters/driven/blf-archive-postgresql/` (`PostgresArchive.kt`, `JdbcArchiveSessions.kt`, `ArchiveSession.kt`, `resources/META-INF/native-image/`) | update, neu | Umzug in die Zone, Angaben samt Socket-Fabrik |
| `blf/ports/blf-api/src/main/` (Fehlercodes) | update | `FRAMEWORK_RESOURCE_MISSING` |
| weitere Leser eigener Ressourcen im Hauptcode unter `blf/` und `iam/` | update | Suche beim Start; heute allein die beiden Adapter |
| `compose` und Target zum Erzeugen der Angaben, `.a-check.yml` | neu, update | Agent des Werkzeugs im gepinnten Container; Treiber als erlaubte Kante |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Verletzungsname (Integration) | eindeutiges Merkmal, Textmerkmal, zweite Relation, andere Ausnahme | die Ausnahme ohne Serverfeld liefert einen Namen; ein Scheitern wird verschluckt |
| Proxymengen (Unit) | feste Mengen und jede Klasse des Treiber-Jars | eine Menge fehlt; eine andere Treiberversion bleibt unbemerkt |
| Ressourcen (Unit) | jede gelesene Ressource; Klassenpfad ohne sie | ein Eintrag fehlt; `checkNotNull` statt Code; der Pfad fehlt in der Meldung |
| Initialisierung | jede Datei mit Angaben | `--initialize-at-build-time` steht darin |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Das Image von GraalVM Community Edition ist je JDK-Version per Digest gepinnt oder
als fehlend belegt (W1 der ADR; Träger ist dieser Slice, `slice-599` nutzt den Pin), und kein Slice in `in-progress/`
ändert `PostgresUnitOfWork.kt` oder `PostgresPolicyBudget.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Persistenz und Ablage gehen nicht in einem Review durch; dann
  bekommt die Ablage einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Treiber bringt eigene Angaben mit oder verlangt eine Klasse außerhalb der
  Zone.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Angaben zum Treiber sind bis `slice-599` allein gegen das Jar geprüft; eine Lücke zeigt erst der native Lauf. —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die beiden
PostgreSQL-Adapter und `blf-api`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (Proxymengen und
Ressourcen).

Alle berührten Sub-Areas GF.
