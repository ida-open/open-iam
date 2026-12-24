# Slice slice-608: Rollen und Zugriffsangebote in der Basiskomposition registrieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-018-aufteilung-der-referenzanwendung](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[ADR-0002](../../adr/0002-code-first-objektmodell.md) · [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 6 d) · `SPEC-253` Nr. 10 und Nr. 11 · `SPEC-341` Nr. 1 i) · `SPEC-428` Nr. 8 —
gelesen, nicht geändert.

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

**Ziel:** Die Basiskomposition führt `open-iam-access-types` im Betrieb und registriert `role` und `access_offer`. Test
und Betrieb haben für diese Typen denselben Bestand.

**Herkunft:** `SPEC-283` Nr. 6 d) und Nr. 7 mit dem Review dazu vom 2026-12-22 (Nachtrag 2), Befund F-10; Start und
Bindungen sind am selben Tag im Code geprüft. Es gibt noch kein Release.

**Warum ein eigener Slice:** Das Typartefakt steht heute allein unter `testImplementation`, obwohl `open-iam-access` im
Betrieb eingebunden ist. Diese Typen verlangen keinen fehlenden Port und gehen deshalb vor `account`, das
[slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) trägt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `account` — sein Start verlangt `DerivedEffectGuard`;
  [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md).
- Kein Ende der Speicherung ohne Typregister —
  [slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md). Rollen bleiben dort bis dahin
  in ihren bisherigen Tabellen.
- Kein Rollenkatalog und kein Antragsweg — `slice-507` und `slice-508` bauen sie auf diesem Bestand.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Registrierung:** `Basiskomposition.registry()` enthält `role` und `access_offer`; die Abhängigkeit steht unter
      `implementation`. Das abgeleitete Schema und das Modulverzeichnis führen beide Typen unter
      `open-iam-access-types`.
- [ ] **Folgen:** Jeder Weg, der an der Registrierung der Rolle hängt, ist gegen den bisherigen Stand geprüft: Lesen der
      Zuordnungen für den Sollzustand, Schutz verwalteter Typen am Objekt-Port, Bindung von `UnapprovedAssignments`.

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
| `referenzanwendung/build.gradle.kts` mit Sollform | update | `open-iam-access-types` von `testImplementation` nach `implementation` |
| `Basiskomposition.kt` | update | `registry()`; `readsRoleAssignments` ist mit Registry künftig immer wahr; `UnapprovedAssignments` gibt es als Bindung, der Start prüft sie noch nicht |
| `ReferenceModuleRegistry.kt` | update | Provider über seine Klasse statt über den Namen als Text |
| `BasiskompositionTest.kt`, `ProzessHerkunftSpeicherTest.kt`, `ModuleRegistryPostgresTest.kt` und die Fixtures der E2E | update | Wer `AccessTypeModule` zusätzlich übergibt, registriert es sonst doppelt; Fälle ohne Rolle brauchen eine eigene Registry |
| `docs/user/komposition.md` | update | Typartefakte der eingebundenen Module |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Bestand | Typmodule des Classpath im Betrieb und Typen des Snapshots | Artefakt wieder unter `testImplementation`; ein Typ fehlt |
| Zuordnungen | Sollzustand mit Rolle, mit beendeter Zuordnung, ohne Zuordnung; mit und ohne übergebene Registry | `assignsRoles` bleibt falsch |
| Schutz | `role` und `access_offer` über den Objekt-Port anlegen, ändern, löschen, soweit der Typ verwaltet ist | Markierung nicht gelesen |
| Start | `UnapprovedAssignments` gebunden und nicht gebunden | fehlende Bindung bleibt still |
| Schema | abgeleitetes Schema mit beiden Typen; Start gegen eine Datenbank ohne sie | Tabelle fehlt, Start läuft durch |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) liegt in `done/`, und
kein Slice in `in-progress/` nennt in §3 `Basiskomposition.kt`.

**Bindung nach außen:** [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) startet erst, wenn dieser
Slice in `done/` liegt. `slice-562`, `slice-563` und `slice-603` hängen nicht davon ab; `slice-562` und `slice-603`
ändern aber dieselbe Datei und laufen nicht gleichzeitig.
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) und
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) brauchen beide Typen im Betrieb.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine der Folgen braucht neuen Hauptcode in `open-iam-access`; er geht in einen
  eigenen Slice davor.
- `in-progress` → `open` (blockiert): Ein bestehender E2E-Fall verlangt den Bestand ohne Rolle, und die Spezifikation
  nennt keinen Grund dafür; der Architect entscheidet.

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

- Die Speicherung ohne Typregister hat Tabellen für `role`, aber keine für `access_offer`. Bis `slice-610` weist der
  Start oder ein Fall nach, dass dort kein Angebot geschrieben wird — **Ausgang:** bei der Closure.
- Entwicklungsdatenbanken brauchen eine Neueinrichtung — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung und
ihre E2E.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Projekte und Typen der Referenzanwendung aufgezählt sind).

Alle berührten Sub-Areas GF.
