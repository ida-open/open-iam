# Slice slice-548: Standard-Rolle des Keycloak-Ziels unter anderer Sprachumgebung abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — wie
[slice-440](../done/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md),
dessen Restrisiko N-2 dieser Slice als Folge-Slice trägt.

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) (Absatz „Sicht“:
„Die Standard-Rolle des Realms meldet und ändert es nicht, und die Positivliste darf sie nicht nennen“).

**Berührte Spec-Stellen:** `SPEC-220` Nr. 6 a) (Festlegung durch den Architect, Teil A) · Historie. Gelesen:
`SPEC-220` Nr. 1, Nr. 5 b), Nr. 6 b), Nr. 10 c) · `SPEC-452` Nr. 2 e) · `SPEC-450` Nr. 3.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-548`

**Autor:** Claude (Planner, Closure von slice-440). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Prüfung der Positivliste des Keycloak-Ziels weist zusätzlich jeden Rollennamen ab, der nur unter einer
anderen Sprachumgebung, etwa der türkischen, dem Namen der Standard-Rolle `default-roles-<realm>` gleicht; ein Fall
belegt es, und eine Mutation macht ihn rot.

Anlass (slice-440 §6, Restrisiko N-2; Nachschau zum Code-Review N-1; Verifikation V-1): Keycloak bildet den Namen der
Standard-Rolle mit `toLowerCase()` in der Sprachumgebung seines Servers, der Connector nach `SPEC-220` Nr. 6 a) mit
`lowercase()` ohne Sprachumgebung (`Grants.standardRole`). Unter türkischer Sprachumgebung und einem Realm mit `I`
weichen beide ab (`KUNDEI`: Keycloak `default-roles-kundeı`, Connector `default-roles-kundei`). Übernimmt der Betreiber
den Namen, den Keycloak gebildet hat, in die Positivliste, erkennt der Connector die Standard-Rolle nicht und kann sie
zuordnen und entziehen — entgegen
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e). Der Connector kennt die
Sprachumgebung des Servers nicht; deshalb weist er jeden Namen ab, der unter irgendeiner Sprachumgebung dem Namen der
Standard-Rolle gleicht.

**Teil A — Festlegung durch den Architect, Vorbedingung vor dem Code.** `SPEC-220` Nr. 6 a) sagt heute: Die
Standard-Rolle ist allein der genaue Name `default-roles-` und der Realm in Kleinschreibung, „so bildet Keycloak ihn“,
und eine Realm-Rolle, die sich allein in der Schreibweise unterscheidet, ist keine Standard-Rolle. Der Satz über die
Bildung durch Keycloak gilt unter einer Sprachumgebung wie der türkischen nicht, und keine Stelle nennt die Abweisung.
Die Spezifikation ist Zielbild vor Code: Teil A steht mit Spec-Review auf `main`, bevor Teil B beginnt. Der Architect
legt fest:

1. die Menge der Namen, die als Name der Standard-Rolle unter einer anderen Sprachumgebung gelten (etwa: jede
   Kleinschreibung des Realms, die die Sprachumgebungen der JVM ergeben, darunter die türkische mit `I` → `ı` und
   `İ` → `i`);
2. die Reaktion je Ort: Positivliste und Zielvorgabe (`assignments`) — `MAPPING_VIOLATION` wie die Standard-Rolle nach
   Nr. 6 a), `checkMapping` mit `CONNECTOR_CONFIGURATION_INVALID` (`SPEC-450` Nr. 3);
3. das Verhältnis zum letzten Satz von Nr. 6 a) (andere Schreibweise ist Fremdbestand) und zur Sicht in `readState`
   und `listAccounts`: Liefert der Connector eine gehaltene Realm-Rolle mit einem solchen Namen weiter als
   Fremdbestand, oder gilt sie dort wie die Standard-Rolle;
4. das vorausgesetzte Verhalten des Ziels: Keycloak bildet den Namen in der Sprachumgebung seines Servers.

**Teil B — Fall und Code (Implementer).** `Grants` erkennt die Namen aus Teil A Nr. 1 an den Orten aus Nr. 2; ein Fall
in `KeycloakTargetVerbotTest` belegt die Abweisung, eine Mutation (Erkennung allein mit `lowercase()` ohne
Sprachumgebung, wie heute) macht ihn rot.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Operation `checkMapping` und keine Fälle für Vorlegen und Freigeben — der Port führt `checkMapping` nicht;
  Träger ist
  [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md), der `SPEC-220` Nr. 6 a) für diese Pfade
  schon
  führt. Teil A legt die Reaktion dort fest, Teil B baut sie nicht.
- Kein `listAccounts` — der Port führt die Operation nicht; Träger
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md). Was Teil A Nr. 3 für
  `listAccounts` festlegt, trägt slice-510 mit; der Planner zieht den Satz dort nach, sobald Teil A auf `main` liegt.
- Keine Ermittlung der Sprachumgebung des Servers — der Connector kennt sie nicht, und die Abweisung über alle
  Sprachumgebungen braucht sie nicht.
- Kein anderer Vergleich von Rollennamen, `clientId` oder Gruppenpfad — `SPEC-220` Nr. 6 b) gilt genau und ist mit
  slice-440 belegt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung (Teil A): `SPEC-220` Nr. 6 a) nennt Nr. 1 bis 4 aus §1, ohne ADR und Slice im Text, mit Zeile in der
      Historie; ein Spec-Review unter `docs/reviews/` liegt vor, bevor der erste Fall entsteht.
- [ ] Fall und Code (Teil B): Zustandsraum und Satztabelle stehen in §3 vor dem ersten Fall. Zustandsraum aus dem
      Wortlaut: Rollenname (genau `default-roles-` + Realm nach `lowercase()` · gleich nur unter einer anderen
      Sprachumgebung · allein in der Schreibweise verschieden · fremd) gegen Ort (Positivliste · Zielvorgabe
      `assignments` · gehalten in `readState`) gegen Realm (mit `I` · mit `İ` · ohne beide). Jeder Satz der neuen
      Festlegung steht in der Satztabelle mit Zelle und Fall, Probe mit Träger oder Ausnahme mit Grund (`checkMapping`
      → slice-247, `listAccounts` → slice-510). Jeder neue Fall trägt `@spec SPEC-220 Nr. 6 a)` und wird unter der
      Mutation aus §1 rot; `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit vor.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: `docs/user/ziele-und-quellen.md` nennt die Abweisung, wenn Teil A eine für den Betreiber sichtbare
      Reaktion festlegt.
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
| `spec/specification.md` (`SPEC-220` Nr. 6 a), Historie) | update | Teil A: Namen unter anderer Sprachumgebung, Reaktion je Ort, Verhältnis zur Sicht, vorausgesetztes Verhalten |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`Grants`) | update | Teil B: Erkennung der Namen aus Teil A Nr. 1 in `plan` (Zielvorgabe, Positivliste) und, nach Teil A Nr. 3, in `readState` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetVerbotTest`) | update | Fälle je Zelle des Zustandsraums nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e), Tag `SPEC-220` Nr. 6 a) |
| `docs/user/ziele-und-quellen.md` | update | Abweisung für den Betreiber, falls Teil A sie sichtbar macht |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `docs/plan/planning/open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md` | update | Satz aus Teil A Nr. 3 für `listAccounts` im Träger nachziehen |

**Mutation (geplant):** `Grants.standardRole` zurück auf den Vergleich allein mit
`"default-roles-" + realm.lowercase()`; der Fall mit einem Realm mit `I` und dem Namen unter türkischer
Sprachumgebung wird rot. Lauf im Wegwerfbaum des committeten Stands (`AGENTS.md` §6).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-440 liegt in `done/` und gemergt auf `main`. Teil B startet erst, wenn
`SPEC-220` Nr. 6 a) mit Teil A Nr. 1 bis 4 und das Spec-Review dazu auf `main` liegen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Teil A legt für `readState` eine andere Sicht fest (Teil A Nr. 3), und die Fälle
  von `KeycloakTargetTest` oder `KeycloakIntegrationTest` ändern sich mit; dann teilt der Planner Sicht und Abweisung.
- `in-progress` → `open` (blockiert): Der Architect findet, dass
  [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) die Abweisung nicht
  trägt; dann entscheidet der Operator über einen Change Request zum Lastenheft.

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

- Die Abweisung über alle Sprachumgebungen trifft eine fremde Realm-Rolle, deren Name zufällig der Form unter einer
  anderen Sprachumgebung gleicht (Realm ohne Standard-Rolle unter diesem Namen); sie wäre dann nicht zuordenbar —
  **Ausgang:** bei Closure.
- Teil A ändert die Sicht in `readState` (Teil A Nr. 3); dann ändert sich ein Fall der Integrationseinheit
  `integration-open-iam-connector-keycloak-jdk21`, und die Closure fährt `make integration-test` — **Ausgang:** bei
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-17 gesichtet. Treffer:
`BEO-ALL/risiko-mit-ausgang-einer-bedrohung` (1×) — der Anlass dieses Slice;
`BEO-ALL/waechter-zusage-gilt-am-rand-nicht` — die Erkennung der Standard-Rolle ist ein Wächter, dessen Rand die
Sprachumgebung ist.

Alle berührten Sub-Areas GF.
