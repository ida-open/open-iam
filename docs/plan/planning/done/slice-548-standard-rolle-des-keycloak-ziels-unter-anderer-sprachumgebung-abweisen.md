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

- [x] Festlegung (Teil A): `SPEC-220` Nr. 6 a) nennt Nr. 1 bis 4 aus §1, ohne ADR und Slice im Text, mit Zeile in der
      Historie; ein Spec-Review unter `docs/reviews/` liegt vor, bevor der erste Fall entsteht.
- [x] Fall und Code (Teil B): Zustandsraum und Satztabelle stehen in §3 vor dem ersten Fall. Zustandsraum aus dem
      Wortlaut: Rollenname (genau `default-roles-` + Realm nach `lowercase()` · gleich nur unter einer anderen
      Sprachumgebung · allein in der Schreibweise verschieden · fremd) gegen Ort (Positivliste · Zielvorgabe
      `assignments` · gehalten in `readState`) gegen Realm (mit `I` · mit `İ` · ohne beide). Jeder Satz der neuen
      Festlegung steht in der Satztabelle mit Zelle und Fall, Probe mit Träger oder Ausnahme mit Grund (`checkMapping`
      → slice-247, `listAccounts` → slice-510). Jeder neue Fall trägt `@spec SPEC-220 Nr. 6 a)` und wird unter der
      Mutation aus §1 rot; `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit vor.
      Abgehakt mit Verifikation V-1: Unter der Mutation aus §1 (M1) werden zwei der vier neuen Fälle rot; jeder neue
      Fall wird unter wenigstens einer der Mutationen M1 bis M4 aus §3 rot, der Mengen-Fall unter M2 und M3, der Fall
      „allein in der Schreibweise“ unter M4 ([Verifikation](../../../reviews/2026-12-18-slice-548-verifikation.md)).
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: `docs/user/ziele-und-quellen.md` nennt die Abweisung, wenn Teil A eine für den Betreiber sichtbare
      Reaktion festlegt.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
      Offen, bis der Operator der Lesart in §7 zugestimmt hat: Der Ausgang von Risiko 1 gilt erst mit dieser
      Zustimmung.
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
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`KeycloakTarget`) | update | KDoc der Klasse nennt die Namen der Standard-Rolle nach Teil A Nr. 1 statt allein `default-roles-<realm>` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetVerbotTest`) | update | Fälle je Zelle des Zustandsraums nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e), Tag `SPEC-220` Nr. 6 a) |
| `docs/user/ziele-und-quellen.md` | update | Abweisung für den Betreiber: Teil A legt sichtbare Reaktionen fest (`MAPPING_VIOLATION`, `PRIVILEGE_EXCEEDED`, nicht gemeldet) |
| `docs/user/betrieb-rechte-im-ziel.md` | update | Abschnitt Keycloak nennt `default-roles-<Realm>` als einzigen Namen; gegen den Spec-Satz nachziehen (Hinweis aus dem Spec-Review) |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` und `make integration-test-open-iam-connector-keycloak` schreiben (`AGENTS.md` §3.8) |
| `docs/plan/planning/open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md` | update | Satz aus Teil A Nr. 3 für `listAccounts` im Träger nachziehen |
| `docs/plan/planning/open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md` | update | `checkMapping` weist jeden Namen der Standard-Rolle ab (Teil A Nr. 2); den Satz im Träger nachziehen |

### Messung vor dem Code (Teil B)

Gelesen wurden: `Grants.kt` (`UserGrants.read`, `UserGrants.plan`, `standardRole`), `KeycloakTarget.kt` (`Call.realm`,
KDoc der Klasse), `KeycloakTargetVerbotTest`, `TargetTestBase`, `StandardRolleAusserhalbPositivlisteTest`
(`open-iam-provisioning`), `SPEC-220` Nr. 1, Nr. 5 b), Nr. 6 a) mit (1) und (2), Nr. 6 b), Nr. 10 c), `SPEC-452`
Nr. 2 und die Zeile `keycloak` der Tabelle, das Spec-Review `docs/reviews/2026-12-18-slice-548-spec.md` (F-1 bis F-3).

- `standardRole` vergleicht heute allein mit `"default-roles-" + realm.lowercase()`. Es wirkt an zwei Stellen: in
  `read` (gehaltene Realm-Rollen werden nicht geliefert und nie entzogen) und in `plan` (eine verlangte Zuordnung mit
  dem Namen sperrt den Aufruf mit `MAPPING_VIOLATION`, gleich ob die Positivliste sie nennt).
- `Call.realm` nimmt allein einen Realm der Form `[A-Za-z0-9._-]{1,255}` an; jeden anderen weisen `readState` und
  `apply` mit `MAPPING_VIOLATION` ab, bevor `standardRole` läuft. Ein Realm mit `İ` oder mit einem Zeichen, das allein
  unter Litauisch anders kleingeschrieben wird (`Ì`, `I` vor einem Akzent darüber), erreicht den Vergleich am
  Connector also nicht; unter dieser Form weicht allein Türkisch (`I` → `ı`) ab. Die Spezifikation legt die Form des
  Realms nicht fest (gesucht: `SPEC-220` Nr. 1, `SPEC-452` Nr. 2 und Tabelle, „scope.realm“, „`realm`“): eine
  Abweichung des Codes ohne Träger, gemeldet im Bericht an die Closure. Die Zellen „Realm mit `İ`“ und „Litauisch“ prüft
  deshalb ein Fall an der Menge der Namen (`UserGrants.standardRoleNames`), nicht am Connector.
- `PRIVILEGE_EXCEEDED` bildet das Framework vor dem Aufruf aus der Positivliste, ohne Namen der Standard-Rolle zu
  kennen; der Connector antwortet in beiden Lagen der Positivliste mit `MAPPING_VIOLATION`.

### Zustandsraum und Erwartung je Zelle

Namen bilden `toLowerCase(Locale.ROOT)`, `toLowerCase(Locale.forLanguageTag("tr"))` (gleich `az`) und
`toLowerCase(Locale.forLanguageTag("lt"))` nach `SpecialCasing.txt`; keine Ersetzung von Hand. Spec-Stelle aller
Zeilen: `SPEC-220` Nr. 6 a).

| Realm | Rollenname | Ort | Erwartung | Fall |
|---|---|---|---|---|
| mit `I` (`KUNDEI`) | Namen: `default-roles-kundei`, `default-roles-kundeı` | Menge | genau diese zwei | `die Namen der Standard-Rolle sind die Kleinschreibungen des Realms ohne Sprache, unter Türkisch und unter Litauisch` |
| mit `İ` (`KUNDEİ`) | Namen: `default-roles-kundei̇` (ohne Sprache = Litauisch), `default-roles-kundei` | Menge | genau diese zwei | wie oben |
| Litauisch: `KI` + `U+0301` | drei Namen | Menge | `ki`+`U+0301` · `kı`+`U+0301` · `ki`+`U+0307 U+0301` | wie oben |
| Litauisch: `KÌ` | zwei Namen | Menge | `kì` (ohne Sprache = Türkisch) · `ki`+`U+0307 U+0300` | wie oben |
| `I` vor `U+0307`: `KI` + `U+0307` | drei Namen | Menge | `ki`+`U+0307` · `ki` (Türkisch) · `ki`+`U+0307 U+0307` | wie oben |
| ohne beide (`ziel`) | `default-roles-ziel` | Menge | genau ein Name | wie oben |
| mit `I` | genau `lowercase()` | gehalten in `readState` | nicht geliefert, nie entzogen | `eine gehaltene Realm-Rolle unter dem Namen nach Türkisch wird nicht geliefert und nie entzogen` |
| mit `I` | gleich nur unter Türkisch (`default-roles-kundeı`) | gehalten, Positivliste nennt sie | nicht geliefert, keine Differenz `REVOKE` | wie oben |
| mit `I` | allein Schreibweise (`default-roles-KUNDEI`) | gehalten | geliefert als Fremdbestand, ohne Differenz | wie oben |
| mit `I` | fremd (`editor`) und Standard-Rolle unter anderem Namen (`default-roles-kundei-1`, (2)) | gehalten | geliefert; `editor` aus der Positivliste ohne Vorgabe → `REVOKE` | wie oben |
| mit `I` | gleich nur unter Türkisch | Zielvorgabe, Positivliste nennt sie | Lesen `MAPPING_VIOLATION`, `apply` ohne schreibenden Aufruf | `der Name nach Türkisch wird nie zugeordnet, ob die Positivliste ihn nennt oder nicht` |
| mit `I` | gleich nur unter Türkisch | Zielvorgabe, Positivliste nennt sie nicht | Connector wie oben; Auftrag `PRIVILEGE_EXCEEDED` aus dem Framework | wie oben; `PRIVILEGE_EXCEEDED`: Probe `StandardRolleAusserhalbPositivlisteTest` (namensunabhängig) |
| mit `I` | genau `lowercase()` | Zielvorgabe | `MAPPING_VIOLATION`, kein Schreiben | wie oben |
| mit `I` | allein Schreibweise | Zielvorgabe, Positivliste nennt sie | keine Standard-Rolle: Differenz `ASSIGN`, kein Fehler | `eine Rolle, die sich von jedem Namen allein in der Schreibweise unterscheidet, wird zugeordnet` |
| ohne beide | alle vier Rollennamen-Klassen | alle Orte | bestehende Fälle (`die Standard-Rolle des Realms wird nie zugeordnet …`, `die Standard-Rolle gilt allein mit dem genauen Namen …`) | bestehend |

### Satztabelle `SPEC-220` Nr. 6 a) (neue Sätze)

| Satz | Zelle / Fall, Probe oder Ausnahme |
|---|---|
| Kleinschreibungen ohne Sprache, Türkisch (= Aserbaidschanisch), Litauisch; höchstens drei | Mengen-Fall |
| Vergleich mit jedem Namen unterscheidet die Schreibweise | Fälle „allein Schreibweise“ gehalten und Zielvorgabe |
| Jeder Name gilt als Standard-Rolle in Positivliste, `assignments`, gehaltenen Zuordnungen | Fälle gehalten und Zielvorgabe (Realm mit `I`) |
| nicht in `readState` geliefert, nie zugeordnet, nie entzogen | Fall gehalten (auch mit Positivliste) und Zielvorgabe |
| nicht in `listAccounts` | Ausnahme: Port führt die Operation nicht, Träger slice-510 |
| `checkMapping` → `CONNECTOR_CONFIGURATION_INVALID` | Ausnahme: Port führt die Operation nicht, Träger slice-247 |
| Positivliste nennt sie nicht → `PRIVILEGE_EXCEEDED` | Probe `StandardRolleAusserhalbPositivlisteTest` (Framework, namensunabhängig); Connector-Seite im Fall Zielvorgabe |
| Positivliste nennt sie → Nr. 5 b), `MAPPING_VIOLATION` | Fall Zielvorgabe |
| (1) Keycloak bildet den Namen in der Sprachumgebung des Servers | vorausgesetztes Verhalten, kein Fall; `KC-E2E-007` (a) unter der Sprachumgebung der Testinstanz |
| (2) fremde Rolle unter einem der Namen gilt als Standard-Rolle | Fall gehalten (`default-roles-kundeı` ist für den Connector von einer fremden Rolle nicht unterscheidbar) |
| (2) Standard-Rolle unter anderem Namen ist Realm-Rolle nach Nr. 10 c) | Fall gehalten (`default-roles-kundei-1`) |

### Benannt statt gebaut

- `checkMapping` (slice-247), `listAccounts` (slice-510) — wie §1.
- Realm außerhalb der Form `[A-Za-z0-9._-]{1,255}`: Der Connector weist ihn ab; die Namen für `İ` und Litauisch prüft
  der Mengen-Fall, nicht der Weg über den Connector. Träger:
  [slice-549](../in-progress/slice-549-form-des-keycloak-realms-festlegen.md), angelegt an der Closure.

**Mutation (geplant):** `Grants.standardRole` zurück auf den Vergleich allein mit
`"default-roles-" + realm.lowercase()`; der Fall mit einem Realm mit `I` und dem Namen unter türkischer
Sprachumgebung wird rot. Dazu je Teil der Bedingung: Türkisch durch `Locale.ROOT` ersetzt; Litauisch weggelassen;
Vergleich ohne Schreibweise (`equals(…, ignoreCase = true)`). Lauf im Wegwerfbaum des committeten Stands (`AGENTS.md`
§6).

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
  **Ausgang:** entfallen als Risiko der Lieferung, weil Teil A den Fall ausdrücklich festlegt: Nach `SPEC-220` Nr. 6 a)
  (2) gilt eine fremde Realm-Rolle unter einem der Namen als Standard-Rolle, wird nie zugeordnet, nie entzogen und
  nicht geliefert; der Fall „eine gehaltene Realm-Rolle unter dem Namen nach Türkisch …“ belegt es. Der Ausgang gilt
  erst mit der Zustimmung des Operators zur Lesart in §7; liest der Operator
  [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) anders, ist das Risiko
  eingetreten, und die Closure legt einen Change Request unter `docs/plan/cr/` und einen Folge-Slice an.
- Teil A ändert die Sicht in `readState` (Teil A Nr. 3); dann ändert sich ein Fall der Integrationseinheit
  `integration-open-iam-connector-keycloak-jdk21`, und die Closure fährt `make integration-test` — **Ausgang:**
  entfallen. Teil A Nr. 3 verbirgt zusätzlich allein die Namen unter Türkisch und Litauisch; kein Fall der
  Integrationseinheit nennt einen solchen Namen, und keiner änderte sich im Diff. Die Einheit lief trotzdem, weil der
  Hauptquelltext des Connectors sich änderte: `make integration-test-open-iam-connector-keycloak` mit `PASS`, Stempel
  in `e579678fa`, gültig laut `make stempel-check` der Verifikation.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

**Belege.** Teil A: Festlegung in `056a6ddaf`, [Spec-Review](../../../reviews/2026-12-18-slice-548-spec.md) in
`4ff2e017c` (F-1 MEDIUM, F-2 LOW, F-3 INFO; nicht blockierend), beide auf `main` vor dem ersten Fall (`140b25c82`).
Teil B: Plan in `ea6d376e7`, Fälle und Code in `140b25c82`, Stempel und Matrix in `e579678fa`.
[Code-Review](../../../reviews/2026-12-18-slice-548-code.md) in `42fc2267f` (F-1 LOW, F-2 INFO; nicht blockierend).
[Verifikation](../../../reviews/2026-12-18-slice-548-verifikation.md) in `a110770d8` an `e579678fa`: DoD bestätigt,
Mutationen M1 bis M4 selbst gefahren, je neuer Fall rot unter wenigstens einer; V-1 LOW, V-2 und V-3 INFO.

**Gates und Stempel.** `make gates` ist auf `e579678fa` grün; die Verifikation bestätigt den Gate-Nachweis an diesem
Commit in einer Wegwerfkopie. `make integration-test-open-iam-connector-keycloak` mit `PASS`, Stempel in `e579678fa`.
`make stempel-check` nennt laut Verifikation keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `make spec-abdeckung` ohne Befund, Matrix
bytegleich mit der eingecheckten. Den Stand nach dieser Notiz hält `make gates` vor dem Merge.

**E2E.** Ausgang der Pflicht nach `SPEC-542` Anm. 10 Nr. 7: kein Auslöser. Der Diff gegen `main` berührt keine Datei
unter `referenzanwendung/`, nicht den Rahmen nach `SPEC-513` Anm. 6 Satz 3 und kein Skript eines E2E-Targets;
`stempel/test-referenzanwendung-*` liegt unter `stempel/` (Verifikation, DoD-Zeile `make gates`). Kein E2E-Target
läuft an dieser Closure ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), solange
der Zweig bis zum Merge keinen Auslöser aufnimmt; `main` (`8bb9b7efd`) ist Vorfahr des Zweigs.

**Lesart zur Sicht (Spec-Review F-1, Verifikation V-3) — Frage an den Operator.** `SPEC-220` Nr. 6 a) (2) liest
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e), Absatz „Sicht“ („Die
Standard-Rolle des Realms meldet und ändert es nicht, und die Positivliste darf sie nicht nennen“), so: Alle bis zu
drei Namen der Standard-Rolle werden verborgen, auch eine fremde Realm-Rolle unter einem dieser Namen; sie wird nie
zugeordnet, nie entzogen und weder in `readState` noch in `listAccounts` geliefert. Maßgeblich ist
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e); das Lastenheft nimmt
wörtlich allein „die Standard-Rolle des Realms“ aus. Das Spec-Review hält die Lesart für tragbar: Die Gegen-Lesart
(allein der Name nach `lowercase()`) bräche auf einem Server unter Türkisch, Aserbaidschanisch oder Litauisch zwei
Sätze desselben Absatzes, und anlegen kann eine solche Rolle nur, wer Rollen des Realms definieren darf. Die Frage an
den Operator: *Trägt
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) diese Lesart?* Ja:
Risiko 1 aus §6 ist entfallen, und die DoD-Zeile zu den Risiken wird gesetzt. Nein: Change Request zum Lastenheft unter
`docs/plan/cr/` und Folge-Slice; erst dann gilt ein Ausgang. Bis zur Antwort bleibt die DoD-Zeile zu den Risiken offen.

**Benannte Grenze mit Träger.** Realm-Form `[A-Za-z0-9._-]{1,255}` in `Call.realm` ohne Spec-Stelle (Code-Review F-1,
Verifikation V-2): Träger [slice-549](../in-progress/slice-549-form-des-keycloak-realms-festlegen.md) — Architect
entscheidet,
ob die Form Vertrag wird (`SPEC-220` Nr. 1 oder `SPEC-452` Nr. 2) oder weitere Realms angenommen werden; dann Bau,
Fälle für `İ` und Litauisch über den Connector-Weg, Betreiber-Doku. Ebenda Teil A Nr. 4: der Wortlaut der Klammern
nach Spec-Review F-2.

**Ohne Handlung.** Spec-Review F-3 (INFO): bestätigt Keycloak 26.8.2 und JDK 21 am gepinnten Stand, kein Befund.
Code-Review F-2 (INFO): Die Betreiber-Doku nennt die Abweisung durch `checkMapping` als Zielbild neben dem Ausgang,
der heute eintritt; `checkMapping` trägt
[slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md), dessen Plan die Standard-Rolle unter
jedem ihrer Namen nennt.

- **Was hat funktioniert:** Die Reihenfolge „Teil A mit Spec-Review auf `main`, dann Plan mit Zustandsraum, dann
  Code“ hielt: Teil B musste nichts raten (Spec-Review, Negativbefund „Raten in Teil B“), und die Messung vor dem
  Code fand die Realm-Form als Grenze, bevor ein Fall sie stillschweigend festschrieb. Die Menge der Namen kommt aus
  `Locale` statt aus Ersetzung von Hand; das Orakel der Verifikation bestätigt sie über alle Sprachumgebungen der JVM.
- **Was ging anders als geplant:** Die DoD band jeden neuen Fall an die eine Mutation aus §1, während §3 vier
  Mutationen je Teil der Bedingung plante; zwei Fälle konnten unter der Mutation aus §1 nicht rot werden (V-1).
  Die Grenze der Realm-Form stand bis zur Closure mit „Träger offen“ im Plan.
- **Steering-Loop-Eintrag:**
  - *Benannte Spec-Lücke mit Träger:* Die Form des Realms, die der Keycloak-Connector annimmt, steht in keiner
    Spec-Stelle; ein Betreiber mit einem Realm außerhalb von `[A-Za-z0-9._-]{1,255}` erhält dauerhaft
    `MAPPING_VIOLATION`, ohne dass Spezifikation oder Betreiber-Doku es nennen. Träger
    [slice-549](../in-progress/slice-549-form-des-keycloak-realms-festlegen.md); Register
    `BEO-ALL/spec-luecke-ohne-traeger`.
  - *Gezählt, keine neue Regel:* `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (V-1) steht mit diesem Slice bei
    2×; die Regel aus [`.claude/agents/planner.md`](../../../../.claude/agents/planner.md) zur DoD eines Test-Slice
    (Zustandsraum und Satztabelle) nennt die Rot-Bedingung je Fall nicht. Keine Regel unter 3×.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-548.md` angelegt in
  `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` (Spec-Review F-1, V-3; dieselbe Klasse wie Spec-Review
  F-2 zu slice-440; 7×), `BEO-ALL/abschliessende-liste-unvollstaendig` (Spec-Review F-2; 14×),
  `BEO-ALL/spec-luecke-ohne-traeger` (Code-Review F-1, V-2; 17×) und
  `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (V-1; 2×). Kein neues Verzeichnis: Jede Klasse dieses Slice hat
  eine vorhandene Kennung. Keine Klasse erreicht mit diesem Slice genau drei Evidence-Dateien; die drei über der
  Schwelle sind schon verkörpert. Ohne Eintrag: Spec-Review F-3 und Code-Review F-2 (INFO, oben).
- **Folge-Slices:** [slice-549](../in-progress/slice-549-form-des-keycloak-realms-festlegen.md) (Form des
  Keycloak-Realms
  festlegen) — ist eine Datei in `open/`, eingetragen in [wave-004-kern](../wave-004-kern.md). Getragen von bestehenden
  Slices, je mit dem Satz im Plan: [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md)
  (`checkMapping`) und
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (`listAccounts`).
- **Risiken aus §6:** Risiko 1 entfallen, gilt mit der Zustimmung des Operators zur Lesart oben (sonst eingetreten:
  Change Request und Folge-Slice); Risiko 2 entfallen mit Grund — je in §6.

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
