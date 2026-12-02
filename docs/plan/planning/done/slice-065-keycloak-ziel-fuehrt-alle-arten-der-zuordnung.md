# Slice slice-065: Keycloak-Ziel führt alle Arten der Zuordnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-452` · `SPEC-138` · `SPEC-137` · `SPEC-220` · `SPEC-135` · `SPEC-450` (`TGT-CT-14`) ·
`SPEC-155` (`PROV-E2E-019`, `PROV-E2E-022`)

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-065`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

**Vorbehalt der Closure:** Die Closure-Notiz (§7) und die Kästchen der Closure-Pflichten schreibt der Planner. Er ist
kein Reviewer seiner eigenen Notiz; ein anderer Kontext hat sie nicht gelesen.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Keycloak-Ziel führt die drei Arten der Zuordnung nach `SPEC-452` Nr. 3 — `REALM_ROLE`, `CLIENT_ROLE`
(Rollenname; Client) und `GROUP` (Pfad) — beim Lesen, in der Differenz, beim Zuordnen und beim Entzug. Heute rechnet der
Connector allein `REALM_ROLE`; eine Zuordnung oder ein Entzug jeder anderen Art ergibt keine Differenz, und der Auftrag
endet `VERIFIED`, ohne dass das Ziel geändert ist: Ein Recht bleibt in Keycloak, obwohl der Entzug als verifiziert gilt.
Sicherheitsrelevant, deshalb früh in der Reihenfolge (Drift-Log der Roadmap).

Löst R-25 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf. Befund: Review der Closure
von `wave-010-durchstich` F-1 a); `slice-041` §3 Nr. 7. Dazu N-M-1 der Nachschau zu `slice-031`: `SPEC-137` Nr. 11 c)
lässt einen Auftrag mit zwei Teilen den `reasonCode` des anderen Teils tragen, wenn der Entzug nicht dauerhaft
abgewiesen ist; ein ausstehender Entzug ist dann am Code nicht erkennbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Attribute der Abbildung, Löschen, Selbsttest und Seiten der Suche (`SPEC-220` Nr. 5 übrige, Nr. 9, `SPEC-140`) —
  `wave-006-adapter`, deren Zeile die Connectoren führt; sie ändern kein Recht.
- Vergleich nach den Regeln des Ziels in der Rechtegrenze (`SPEC-452` Nr. 2 e)) — `slice-051` (R-9).
- Die Standard-Rolle `default-roles-<realm>` — `slice-048`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Lesen und Differenz führen `CLIENT_ROLE` und `GROUP` nach `SPEC-452` Nr. 3 wie `REALM_ROLE`; die Art wird
      verglichen, nicht allein der Name. Fall je Art für Zuordnung und Entzug, rot unter Mutation.
- [x] Zuordnung und Entzug je Art werden geschrieben und zurückgelesen; `VERIFIED` erst, wenn das Zurücklesen den
      Sollzustand zeigt (`SPEC-138` Nr. 7). Fall: Entzug einer `CLIENT_ROLE`, deren Recht danach im Ziel fehlt.
- [x] Eine Art, die das Ziel nicht kennt, endet nie `VERIFIED`; die Rechtegrenze in `OrderProcessor` vergleicht die Art
      (`SPEC-137` Nr. 8); `SPEC-137` Nr. 11 c) legt fest, welchen `reasonCode` ein Auftrag mit zwei Teilen
      trägt, solange ein Entzug aussteht (N-M-1), und sagt, was bei vorübergehendem oder unbekanntem Ausgang des
      Deaktivierens (5xx, Zeitüberschreitung) mit dem Entzug geschieht — der Connector hört dann auf, der Entzug geht
      erst beim nächsten Versuch raus (Spec-Lücke aus der Closure von `slice-054`); `make durchstich-keycloak` mit einer
      Client-Rolle und einer Gruppe grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-connector-keycloak` · `Grants.kt` | neu | Lesen, Differenz, Zuordnung und Entzug je Art (`UserGrants`), Plan der Differenz (`GrantPlan`) |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | update | `observe`, `differences` und `change` rufen `UserGrants`; die Entzüge laufen über `Collected` |
| `open-iam-provisioning` · `OrderProcessor.kt`, `OrderStateMachine.kt` | update | `verify`: ein dauerhaft gescheitertes Lesen nach dem Entzug endet mit seinem `reasonCode`; KDoc von `readFailed` |
| `open-iam-provisioning` · Tests (`Doubles.kt`, `ProvisioningTest.kt`, `RevocationsTest.kt`) | update | `FakeTarget` führt Zuordnungen je Art und Entzüge, die scheitern; Fälle je Art |
| `open-iam-connector-keycloak` · `KeycloakTargetKindsTest.kt` | neu | Fälle je Art und zum Entzug nach einem Fehler gegen den HTTPS-Testserver |
| `open-iam-connector-keycloak` · `TargetTestBase.kt`, `TestTls.kt`, `KeycloakTargetTest.kt` | neu, update | Testserver und Zertifikate aus `KeycloakTargetTest` herausgelöst, damit beide Klassen unter der Schwelle von `solid-check` bleiben |
| `docs/plan/carveouts/CO-002-*.md` | update | Zeile für `view-clients` der Testinstanz |
| Referenzanwendung · `Basiskomposition.kt`, `realm-openiam-ziel.json`, `KeycloakDurchstichTest.kt` | update | Client-Rolle `reader` von `reports-app` und Gruppe `/berichte` in Positivliste, Realm und Durchstich |
| `spec/specification.md` (`SPEC-137` Nr. 11 c), `SPEC-135`, `SPEC-220` Nr. 5 und Nr. 10, `TGT-CT-14`, `PROV-E2E-019`, `PROV-E2E-022`) | update | eigene Commits; Review von anderer Maschine |
| `harness/README.md` | update | Zeile `make durchstich-keycloak` nennt die drei Arten |

**Plan (Schritt 4), je Liefer-Punkt und je Kriterium der Bezüge.** Reihenfolge der Arbeit: 1. Lesen und Differenz, 2.
Zuordnung und Entzug, 3. Rechtegrenze und Durchstich; die Spec-Festlegung ist der eigene Commit danach.

1. **Lesen und Differenz** (`SPEC-452` Nr. 3, `SPEC-138` Nr. 7, `SPEC-220` Nr. 6 und Nr. 10). Gelesen werden die
   unmittelbaren Zuordnungen: `role-mappings/realm`, je genanntem Client (Positivliste, nach `clientId` gesucht)
   `role-mappings/clients/{id}` und `users/{id}/groups`. Verglichen wird `(Art, Client, Name)`; Rollen ohne
   Groß-/Kleinschreibung (wie bisher), der Gruppenpfad genau. Fall je Art: Zuordnung, Entzug, Art gleichen Namens,
   Client gleichen Rollennamens, Gruppe außerhalb der Positivliste bleibt.
2. **Zuordnung und Entzug je Art** (`SPEC-138` Nr. 7, `SPEC-450` Nr. 6 f)). Zuordnung: zuweisbare Rollen des Benutzers
   (`.../available`), Gruppe über `group-by-path`; Entzug: eine Anfrage je Realm und je Client, eine je Gruppe. Jeder
   schreibende Aufruf geht über `beforeWrite`. Zurücklesen entscheidet `VERIFIED`; Fall: Entzug einer `CLIENT_ROLE`,
   deren Recht danach im Ziel fehlt (`KeycloakTargetTest`, `ProvisioningTest`, Durchstich).
3. **Rechtegrenze und unbekannte Art** (`SPEC-137` Nr. 8 und Nr. 10, `SPEC-135`). `OrderProcessor` vergleicht
   `TargetGrant` nach Gleichheit (Art, Name, Client); Fall: gleicher Name in anderer Art und anderer Client wird nie
   aufgerufen. Eine verlangte Zuordnung der Positivliste in einer Art, die der Connector nicht kennt (oder ohne Client
   bzw. ohne Pfad), und ein genannter Client, den das Ziel nicht führt, enden nie `VERIFIED`: Entzüge gehen vorher raus
   (`SPEC-220` Nr. 5 b), `SPEC-137` Nr. 11), danach scheitert das Lesen mit `MAPPING_VIOLATION` bzw.
   `TARGET_DEFINITION_MISSING`; `OrderProcessor.verify` beendet den Auftrag mit dessen Grund.
4. **Entzug nach einem Fehler und N-M-1** (`SPEC-137` Nr. 11 c)): Entwurf der Spec-Änderung, eigener Commit. Die
   übrigen Entzüge eines `apply` gehen nach einem Deaktivieren oder Entzug mit unbekanntem Ausgang im selben Aufruf
   raus, jeder über `beforeWrite` (Schreibbudget), keine neuen Rechte; Ergebnis des Aufrufs ist der erste Fehler, der
   nicht dauerhaft war, sonst die erste Abweisung; 429 bricht ab. Solange ein Entzug aussteht, trägt der Auftrag nie den
   `reasonCode` eines anderen Teils. Fälle: Wiederholung wirkt nicht doppelt, mit und ohne Wirkung des ersten Aufrufs;
   STOP nach dem Fehler schreibt nichts; Entzug nicht verifiziert endet nie `PRIVILEGE_EXCEEDED`.

**Boundary- und Negative-Kriterien der Bezüge, je ein Fall oder eine Zeile unten.** Entzug neben einer verbotenen
Zuordnung ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p), abgewiesener Entzug): Fälle in
`ProvisioningTest` (Art, Grund des abgewiesenen Entzugs). Rechtegrenze: Fälle 3 oben. Der Connector ruft nie eine
Operation außerhalb der Menge (`SPEC-220` Nr. 2): Fälle zählen die Aufrufe; die Gesamtansicht `role-mappings` ruft er
nie (kein Fall nennt sie).

**Benannt statt gebaut:**

- Seiten der Suche: Die Gruppen eines Benutzers liest er in einem Aufruf ohne `first` und `max`, die Clients in einer
  Seite zu 100 (`SPEC-140`; `wave-006-adapter`).
- Gruppenpfade mit `/` im Namen oder Sonderzeichen jenseits der Kodierung je Segment; die Rechtegrenze vergleicht
  weiter nach Gleichheit, nicht nach den Regeln des Ziels (`slice-051`).
- `Difference` nennt allein `name`, nicht die Art und den Client der Zuordnung (`SPEC-450` Nr. 2 führt `kind`, `name`,
  `old`, `new`); der Connector rechnet seine Entzüge selbst, der Aufrufer nutzt allein `kind`. Offen für den Architect.
- Die Testinstanz gibt der technischen Identität `view-clients`, `query-clients` und `query-groups` zusätzlich zu
  `manage-users`. `query-clients` allein genügt nicht: Die Suche nach `clientId` liefert dann keinen Client (gemessen
  an der Testinstanz). `view-clients` steht gegen `SPEC-212` („nie“) und ist eine Zeile in
  [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md); aufgelöst
  durch `slice-058`, das die Realm-Datei auf die Berechtigung am Client umstellt. Dass der Connector unter der
  Pflichteinrichtung Clients findet, ist damit nicht belegt. Der Selbsttest (`SPEC-220` Nr. 9) ist nicht gebaut.
- Der Framework-Wächter gegen einen Connector, der eine Art auslässt (Zusage `VERIFIED` ohne alle verlangten Zuordnungen
  der Positivliste), ist nicht gebaut: Die Prüfung liegt je Connector (`SPEC-450` Nr. 10, `TGT-CT-03`).
- Ein dauerhaft gescheitertes Lesen nach `ACCEPTED` endet jetzt für jedes Ziel mit seinem `reasonCode` (`SPEC-139`);
  vorher wiederholte der Auftrag bis `RETRIES_EXHAUSTED`.
- Ein schreibender Aufruf mit 2xx und nicht lesbarer oder über 4 MiB großer Antwort endet als `OPERATION_REJECTED` und
  zählt bei den Entzügen als Abweisung, obwohl er gewirkt haben kann (der `DELETE` trägt keinen Rumpf).
- 404 auf den `DELETE` einer Zuordnung endet `TARGET_DEFINITION_MISSING` und damit in der Quarantäne, statt den Zustand
  zu lesen (`SPEC-135`, erste Zeile); das Ergebnis schlägt nie nach `VERIFIED` um.
- Die Gruppen des Benutzers liest der Connector ohne `first` und `max`; dass Keycloak dann alle liefert, belegt kein
  Fall im Repo (`SPEC-140`).
- `Difference` ohne Art ist eine Spec-Lücke für den Architect, kein Fall gegen den Code.
- Der Befund R-25 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) wird gelöst, nicht R-26.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-054` liegt in `done/`; beide ändern `KeycloakTarget.kt` und
`OrderProcessor.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Gruppen brauchen eine eigene Suche nach Pfad mit Seiten; die Gruppe geht in einen
  eigenen Slice, `CLIENT_ROLE` bleibt.
- `in-progress` → `open` (blockiert): Die Testinstanz erlaubt der technischen Identität das Lesen der Clients nicht,
  ohne `slice-058` vorzuziehen.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Die Testinstanz führt `view-clients` über der Pflichteinrichtung (Zeile in
  [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md)) —
  **Ausgang:** bei Closure; weiter offen, Träger `slice-058`.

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

- **Was hat funktioniert:** Die Mutationsproben der Verifikation (28 von 29 rot auf `e1cc3cb`, die übrige war V-1 und
  hat jetzt ihren Fall) belegen jede Zusage der drei Liefer-Punkte mit einem Fall; die Spec-Festlegung zu Nr. 11 c) ist
  Punkt für Punkt gegen den Code gelesen und trägt (Verifikation „Spec gegen Code“). Das Review auf einer anderen
  Maschine als dem Bau (w2 gegen w3) fand F-1, das der Bau nicht sah; die Nachschau schloss es unter zwei Umkehrungen
  der Fehlerwahl. Die drei Durchstich-Targets und `make gates` laufen grün.
- **Was ging anders als geplant:**
  - F-1 (HIGH): Es gab einen Weg, auf dem der Entzug nach einer Wiederholung fehlte. Wies Keycloak das Deaktivieren
    dauerhaft ab und scheiterte das Lesen danach vorübergehend, warf `change` die gesammelte Abweisung statt des
    Lesefehlers; der Auftrag endete dauerhaft, vor dem Entzug. Korrektur: der erste nicht dauerhafte Fehler gewinnt
    (`Collected.outcome(read)`), Fall und Mutation M-19.
  - Die Einordnung „äquivalenter Mutant“ bei M1 (Art aus dem Schlüssel) war falsch (F-3): Eine Realm-Rolle `/team/a`
    und eine Gruppe `/team/a` kollidieren. Ein Reviewer widerlegte sie mit einer Probe; der Fall steht jetzt unter M-01.
  - Die 429-Regel (Halt des Connectors) war eine Ergänzung des Autors ohne Anker und engte
    [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ein (F-5);
    korrigiert: 429 zählt als vorübergehend und hält nicht an. Die Korrektur öffnete N-1 der Nachschau (`Retry-After`
    wird nirgends gelesen, schon vor diesem Slice; `slice-106`).
  - Ein Spec-Commit änderte Verhalten (Nr. 11 c), `SPEC-135`, `SPEC-220`), ohne dass Code und Spec im selben Review
    standen; F-7 und F-8 (zwei Lesarten, Pflichtfälle ohne Träger) fielen deshalb erst im zweiten Durchgang auf.
  - V-1 (Verifikation): Der Gruppenpfad „genau“ hatte keinen Fall; behoben mit `a099ca6`. V-2 (Plan §3 und berührte
    Stellen hinter dem Code) ist mit demselben Commit nachgezogen. Die Wirkung des Falls aus `a099ca6` unter M-03 hat
    kein Verifier erneut gemessen; sie ist hier nicht belegt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine Mutation, die
  der Autor als äquivalent einordnet, belegt der Autor mit einer Probe oder lässt sie vom Reviewer widerlegen; „der
  Fall wäre ohnehin grün“ ist eine Behauptung, kein Beleg (F-3). Dazu: Ein Spec-Commit, der Verhalten ändert, geht mit
  dem Code in dasselbe Review, sonst prüft keiner die beiden gegeneinander (F-7, F-8). **Benannte Spec-Lücken:**
  `Difference` ohne Art und Client (`SPEC-450` Nr. 2, F-12) und der unlesbare Halbsatz in `SPEC-137` Nr. 11 c) (2)
  (N-2), beide beim Architect (Träger `slice-108`, siehe Folge-Slices).
  Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-065.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-3, V-1; alle geschlossen)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (Korrektur der 429-Regel öffnete N-1, `Retry-After`)
  - `BEO-ALL/zusage-ohne-prueffall` (F-8, N-3: Pflichtfälle von `TGT-CT-14`, `PROV-E2E-022` ohne Kennung im Code)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (V-3: vier Übergaben ohne Kennung, jetzt zwei Slices)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-2)
  - `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` trifft nicht: Fehlerwahl und Reihenfolge sind kein Parameter.
  - Keine Klasse trifft: F-1 (Fehlerwahl bei Lesefehler nach Abweisung) und der Spec-Commit ohne Code im Review (F-7).
- **Folge-Slices:** [`slice-106`](../open/slice-106-retryafter-der-zielantwort-wird-gelesen.md) (`retryAfter` wird
  gelesen, N-1) und
  [`slice-107`](../in-progress/slice-107-pflichtfaelle-von-tgt-ct-14-und-prov-e2e-022-als-code.md)
  (Pflichtfälle als Code, N-3).
  Bei [`slice-058`](../in-progress/slice-058-keycloak-testinstanz-mit-pflichteinrichtung.md) bleibt `view-clients`. Beim
  Architect: N-2 (Halbsatz in `SPEC-137` Nr. 11 c) (2); „Ihr Entzug fehlt nicht“ in `SPEC-220` Nr. 5 b)) und F-12
  (`Difference` ohne Art, `SPEC-450` Nr. 2); Träger ist
  [`slice-108`](../open/slice-108-spec-luecken-aus-dem-review-von-slice-065.md).
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist R-25 aufgelöst; R-26
  (Freigabenachweis, `slice-066`) und R-34 bleiben. In
  [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) bleibt die Zeile `view-clients`.
- **Risiken aus §6:** beide mit Ausgang (siehe §6): `tragende-stelle-ohne-fall` eingetreten und geschlossen;
  `view-clients`
  weiter offen, Träger CO-002 und `slice-058`.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-106` und `slice-107` liegen
  als Dateien in `open/`, N-2 und F-12 haben `slice-108` als Träger.
  Register: die Dateien
  oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/verhalten-erst-im-ganzen-weg` (1×) — der Fall gegen die
Testinstanz läuft im Durchstich-Target, nicht allein am Double.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
