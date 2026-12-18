# Slice slice-549: Form des Keycloak-Realms festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — wie
[slice-548](../done/slice-548-standard-rolle-des-keycloak-ziels-unter-anderer-sprachumgebung-abweisen.md),
dessen benannte Grenze (Code-Review F-1, Verifikation V-2) dieser Slice als Folge-Slice trägt.

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Keycloak als
Provisionierungsziel; Gegenstand ist der Realm, den die Abbildung nennt).

**Berührte Spec-Stellen:** `SPEC-220` Nr. 1 oder `SPEC-452` Nr. 2 · `SPEC-220` Nr. 6 a) (Wortlaut der Klammern) ·
Historie (Festlegung durch den Architect, Teil A).
Gelesen: `SPEC-220` Nr. 1 a), Nr. 6 a) mit (1) und (2) · `SPEC-450` Nr. 3.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-549`

**Autor:** Claude (Planner, Closure von slice-548). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Form des Realms, die der Keycloak-Connector annimmt, steht in der Spezifikation, und Code, Fälle und
Betreiber-Doku folgen ihr.

Anlass (slice-548, Code-Review F-1, Verifikation V-2): `Call.realm` im Keycloak-Connector nimmt allein einen Realm der
Form `[A-Za-z0-9._-]{1,255}` an; jeden anderen weisen `readState` und `apply` mit `MAPPING_VIOLATION` ab. Keine Stelle
der Spezifikation legt diese Form fest (`SPEC-220` Nr. 1, `SPEC-452` Nr. 2 und Tabelle). Ein Betreiber mit einem
Realm wie `Müller` erhält dauerhaft `MAPPING_VIOLATION`, ohne dass Spezifikation oder `docs/user/` es nennen. Die Form
bestimmt zugleich, dass ein Realm mit `İ` oder mit einem Zeichen, das allein unter Litauisch anders kleingeschrieben
wird, den Vergleich mit den Namen der Standard-Rolle nach `SPEC-220` Nr. 6 a) am Connector nie erreicht; slice-548
prüft diese Namen deshalb allein an der Menge (`UserGrants.standardRoleNames`).

**Teil A — Festlegung durch den Architect, Vorbedingung vor dem Code.** Der Architect entscheidet und schreibt in die
Spezifikation, ohne ADR und Slice im Text:

1. ob die Form `[A-Za-z0-9._-]{1,255}` Vertrag wird — als Satz in `SPEC-220` Nr. 1 oder als Regel des Feldes
   `scope.realm` in `SPEC-452` Nr. 2 —, oder welche weiteren Realms der Connector annimmt (etwa jeden Namen, den
   Keycloak am gepinnten Stand als Realm zulässt);
2. die Reaktion auf einen Realm außerhalb der Form je Ort: `readState`, `apply` und `checkMapping` (`SPEC-450` Nr. 3);
3. was der Betreiber erfährt (Fehlercode, Stelle in `docs/user/`);
4. die Klammern zu Türkisch und Litauisch in `SPEC-220` Nr. 6 a) als Beispiele kenntlich, mit `SpecialCasing.txt` als
   maßgeblicher Regel (Spec-Review F-2 zu slice-548: Die Klammer zu Türkisch lässt „`I` vor `U+0307` → `i`“ aus, die
   zu Litauisch nennt den eingefügten Punkt `U+0307` „behalten“). Die Menge der Namen ändert sich dadurch nicht.

**Teil B — Bau (Implementer).** Code nach Teil A. Nimmt Teil A weitere Realms an, belegen Fälle über den Connector-Weg
(`readState`, `apply`) die Namen der Standard-Rolle nach `SPEC-220` Nr. 6 a) für einen Realm mit `İ` und für einen
Realm mit einem Zeichen, das allein unter Litauisch anders kleingeschrieben wird. Bleibt es bei der Form, belegt ein
Fall die Abweisung je Ort aus Teil A Nr. 2 an einem Realm mit `İ`. Die Betreiber-Doku nennt Form und Reaktion.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `checkMapping` — der Port führt die Operation nicht; Träger ist
  [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md). Teil A legt die Reaktion dort fest, Teil
  B
  baut sie nicht; der Planner zieht den Satz in slice-247 nach, sobald Teil A auf `main` liegt.
- Keine Änderung der Menge der Namen der Standard-Rolle — `SPEC-220` Nr. 6 a) ist mit slice-548 festgelegt und belegt.
- Kein Realm `master` — `SPEC-220` Nr. 1 a) schließt ihn in jeder Schreibweise aus, unabhängig von der Form.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung (Teil A): Die Spezifikation nennt Nr. 1 bis 4 aus §1, ohne ADR und Slice im Text, mit Zeile in der
      Historie; ein Spec-Review unter `docs/reviews/` liegt vor, bevor der erste Fall entsteht.
- [ ] Fall und Code (Teil B): Zustandsraum und Satztabelle stehen in §3 vor dem ersten Fall. Zustandsraum aus dem
      Wortlaut von Teil A: Realm (in der Form ohne `I` · in der Form mit `I` · mit `İ` · mit litauischem Sonderfall ·
      außerhalb der Form sonst, etwa `Müller` · `master` in anderer Schreibweise) gegen Ort (`readState` · `apply`).
      Jeder neue Fall trägt das Tag der festgelegten Stelle und wird unter einer je Fall benannten Mutation rot;
      `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit vor.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: `docs/user/ziele-und-quellen.md` und `docs/user/betrieb-rechte-im-ziel.md` nennen die Form des
      Realms und die Reaktion nach Teil A Nr. 3.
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
| `spec/specification.md` (`SPEC-220` Nr. 1 oder `SPEC-452` Nr. 2, `SPEC-220` Nr. 6 a), Historie) | update | Teil A: Form des Realms, Reaktion je Ort, Nennung für den Betreiber; Klammern in Nr. 6 a) als Beispiele |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`KeycloakTarget`: `Call.realm`, `REALM`, KDoc) | update | Teil B: Annahme des Realms nach Teil A Nr. 1; die Grenze im KDoc wird Zusage oder entfällt |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetVerbotTest`) | update | Fälle je Zelle des Zustandsraums nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), Tag der Stelle aus Teil A |
| `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-rechte-im-ziel.md` | update | Form und Reaktion für den Betreiber |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel aus `make gates` und `make integration-test-open-iam-connector-keycloak` (`AGENTS.md` §3.8) |
| `docs/plan/planning/open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md` | update | Reaktion von `checkMapping` nach Teil A Nr. 2 im Träger nachziehen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-548 liegt in `done/` und gemergt auf `main`. Teil B startet erst, wenn die
Festlegung aus Teil A und das Spec-Review dazu auf `main` liegen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Teil A nimmt weitere Realms an, und die Admin-API von Keycloak verlangt für sie
  eine eigene Kodierung im Pfad; dann teilt der Planner Festlegung mit Abweisung und Annahme weiterer Realms.
- `in-progress` → `open` (blockiert): Der Architect findet, dass
  [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) eine Einschränkung der Realms
  nicht trägt; dann entscheidet der Operator über einen Change Request zum Lastenheft.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Spec-Review, Review und
Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Nimmt Teil A weitere Realms an, ändert sich womöglich ein Fall der Integrationseinheit
  `integration-open-iam-connector-keycloak-jdk21`; dann fährt die Closure `make integration-test` — **Ausgang:** bei
  Closure.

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

Offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-18 gesichtet. Treffer:
`BEO-ALL/spec-luecke-ohne-traeger` — der Anlass dieses Slice; `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` — die Form
des Realms ist der Rand, an dem die Erkennung der Standard-Rolle am Connector endet.

Alle berührten Sub-Areas GF.
