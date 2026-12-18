# Slice slice-551: Selbsttest des Keycloak-Connectors bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — wie
[slice-549](../done/slice-549-form-des-keycloak-realms-festlegen.md), dessen benannte Grenze (Verifikation,
Nachschau V-7) dieser Slice als Folge-Slice trägt.

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) (Selbsttest der
technischen Identität) und Negative „Verwaltungs-Realm“.

**Berührte Spec-Stellen:** `SPEC-220` Nr. 1 c) (Satz „so adressiert jeder Aufruf allein diesen Realm“, V-10) ·
`SPEC-220` Nr. 2 (geschlossene Menge der Operationen) · `SPEC-220` Nr. 9 a) und neu f) bis h) (Teil A) · `SPEC-135`
Zeile „Selbsttest nicht bestanden“ · Historie.
Gelesen: `SPEC-220` Nr. 1 a), Nr. 1 c) (2), Nr. 8 f) und g), Nr. 10 · `SPEC-135` · `SPEC-450` Nr. 2 g) ·
`SPEC-156` Zeile `THR-020` · `SPEC-117` `KC-E2E-007` (g) · [ARC-050](../../../../spec/architecture.md#arc-050)
(Keycloak-Connector, Grenze zum Zielsystem).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-551`

**Autor:** Claude (Planner, Closure von slice-549). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Keycloak-Connector führt in jedem Aufruf von `readState` und `apply` den Selbsttest nach `SPEC-220`
Nr. 9: Er liest die effektiven Rollen seines eigenen Service-Accounts am Client `realm-management`, bevor er im Ziel
etwas anderes liest oder schreibt, und endet bei jeder Abweichung von genau `query-clients`, `query-groups`,
`query-users` und `view-users` dauerhaft mit `INSUFFICIENT_RIGHTS`, ohne weiteren Aufruf.

**Bedrohung** an der Grenze zum Zielsystem ([ARC-050](../../../../spec/architecture.md#arc-050), `THR-020`): Liest
die Kollation der Datenbank von Keycloak `master` aus einem Namen, dessen Vergleichsform sich nach `SPEC-220` Nr. 1 c)
(1) nicht als `master` lesen lässt, erreicht ein Aufruf den Verwaltungs-Realm. `SPEC-220` Nr. 1 c) (2) und `THR-020`
stützen die Begrenzung der Wirkung auf den Selbsttest nach Nr. 9 a); der Connector führt ihn nicht (Grenze im KDoc
von `KeycloakTarget`). Der Schutz hängt heute allein daran, dass die Zugangsdaten des Connectors im Verwaltungs-Realm
nicht gelten. Ebenso legt eine weitere Rolle aus `realm-management` den Connector heute nicht still, was
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) zusagt. Ausgang der
Bedrohung: offen, Träger dieser Slice.

Anlass: slice-549, Verifikation, Nachschau V-7 (Selbsttest nicht gebaut, kein Träger in `open/` oder `next/`) und
V-10 (Satz in Nr. 1 c) zu eng). Die Betreiber-Doku nennt den Selbsttest seit der Closure von slice-549 als nicht
geführt (V-8); dieser Slice nimmt die Einschränkung zurück.

**Teil A — Prüfung durch den Architect, Vorbedingung vor dem Code.** Der Architect liest Nr. 9 gegen den Bau und
schreibt, wo nötig, in die Spezifikation, ohne ADR und Slice im Text:

1. V-10: Nr. 1 c) sagt „so adressiert jeder Aufruf allein diesen Realm“. Unter einer Kollation nach (1) adressiert
   das Segment `Kunden` auch den Realm `kunden`; gemeint ist, dass kein Aufruf das Segment verlässt. Der Satz wird
   auf das gefasst, was die Kodierung trägt.
2. Ob Nr. 9 für den Bau reicht: wie der Connector den eigenen Service-Account und den Client `realm-management` findet
   (Aufrufe, Rechte, die dafür nach Nr. 9 genügen), wo der Selbsttest gegenüber Token, der Suche nach den genannten
   Clients (Nr. 10 b)) und den Entzügen in `apply` steht, und welcher Ausgang gilt, wenn das Lesen des Service-Accounts
   oder des Clients selbst scheitert (Nr. 9 a) letzter Satz, `SPEC-135`).

**Teil B — Bau (Implementer).** Selbsttest in `readState` und `apply` nach Nr. 9 und Teil A; Fälle über den
Connector-Weg; ein Integrationsfall gegen die Testinstanz; Betreiber-Doku und KDoc ohne die Einschränkung „führt der
Connector nicht“. Dazu liest der Lauf die übrigen Teile der Grenze im KDoc gegen die Betreiber-Doku (Klasse
„Betreiber-Doku beschreibt Verhalten eines offenen Trägers“, V-5 und V-8): `checkMapping` trägt slice-247, die Seiten
der Suche slice-517; für Attribute der Abbildung, Löschen und Konten von Programmen nennt die Closure von slice-549
keinen Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `listAccounts` — der Connector führt die Operation nicht; Träger ist
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), dessen Plan den
  Selbsttest
  vor dem Lesen nennt (Bestandsaufnahme `FAILED` mit `INVENTORY_FAILED`, kein Konto gilt als verschwunden).
- Kein `administrativeRights` nach Nr. 8 g) — Feld der Bestandsaufnahme (`Inventory`), Träger slice-510.
- Kein Szenario `KC-E2E-007` (g) — kein E2E-Lauf führt die `KC-E2E`-Szenarien heute aus; den Zuschnitt der
  Keycloak-Nachweise trägt [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md),
  in
  dessen Tabelle `KC-E2E-007` (g) steht.
- Keine Prüfung der Berechtigungen nach `SPEC-212`, der Rollen außerhalb von `realm-management` und der geschützten
  Gruppe — Nr. 9 e) nimmt sie aus.
- Keine Änderung der Vergleichsform nach Nr. 1 c) (1) — mit slice-549 festgelegt, Abweisung echter Realms wie
  `mas-ter` vom Operator am 2026-12-18 gebilligt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung (Teil A): Nr. 1 c) nach V-10 gefasst; Nr. 9 lässt für Nr. 2 aus §1 nichts zu raten, sonst ist sie
      ergänzt — ohne ADR und Slice im Text, mit Zeile in der Historie. Ein Spec-Review unter `docs/reviews/` liegt
      vor, bevor der erste Fall entsteht.
- [ ] Fall und Code (Teil B): Zustandsraum und Satztabelle (jeder Satz von Nr. 9 und Nr. 9 a) bis e) mit Ausgang:
      Zelle mit Fall, Probe mit Träger oder Ausnahme mit Grund) stehen in §3 vor dem ersten Fall. Zustandsraum aus dem
      Wortlaut von Nr. 9: Client `realm-management` (gefunden · nicht gefunden) · eigener Service-Account (gefunden ·
      nicht gefunden) · Menge der Rollennamen (genau die vier · leer · je eine der vier fehlt · eine weitere, darunter
      `view-realm` mit leerer Antwort nach b) und `manage-users` · `query-users` und `query-groups` allein über
      `view-users` nach e)) · lesender Aufruf des Selbsttests scheitert (je Klasse nach `SPEC-135`) gegen Ort
      (`readState` · `apply` mit Entzug, mit Deaktivieren und mit Anlage) und gegen zwei Aufrufe nacheinander mit
      geänderter Menge (kein Ergebnis aus einem früheren Aufruf). Abweisung heißt: dauerhaft `INSUFFICIENT_RIGHTS`,
      nach dem Selbsttest kein weiterer Aufruf am Ziel. Ein Integrationsfall in
      `make integration-test-open-iam-connector-keycloak` belegt an der Testinstanz den Ausgang für einen
      Service-Account mit zusätzlichem `view-realm` und für einen mit einer weiteren Rolle aus einer Gruppe, ohne
      Schreiben im Ziel, und das Bestehen mit der Pflichteinrichtung. Jeder neue Fall trägt das Tag der Stelle und wird
      unter einer je Fall benannten Mutation rot; `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit
      vor.
- [ ] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` und das KDoc von
      `KeycloakTarget` nennen den Selbsttest als geführt; die Sätze „führt der Keycloak-Connector noch nicht“ entfallen.
      Die übrigen Teile der Grenze im KDoc der Klasse (Attribute der Abbildung, Löschen, Konten von Programmen über das
      Verbot der Anlage hinaus) sind gegen beide Dokumente gelesen: Jede Aussage über sie nennt die Grenze oder einen
      Träger in `open/` oder `next/` (slice-549, Verifikation, Nachschau „Wiederkehrende Klassen“).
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
| `spec/specification.md` (`SPEC-220` Nr. 1 c), Nr. 9, Historie) | update | Teil A: V-10 und, wo nötig, Aufrufe und Reihenfolge des Selbsttests |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`KeycloakTarget`, KDoc) | update | Teil B: Selbsttest vor jedem anderen Lesen oder Schreiben in `readState` und `apply`; die Grenze „Selbsttest … führt er nicht“ im KDoc der Klasse und an `readsAsMaster` entfällt |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetSelbsttestTest` neu, `TargetTestBase`) | update | Fälle je Zelle des Zustandsraums nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e); die Basis beantwortet den Selbsttest in den bestehenden Fällen mit der Pflichtmenge |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` (`KeycloakIntegrationTest`, `KeycloakTestumgebung`, Realm-Import) | update | Integrationsfall: Service-Account mit `view-realm` und mit Rolle aus einer Gruppe, Bestehen mit der Pflichteinrichtung |
| `harness/README.md` (Zeile `make integration-test-open-iam-connector-keycloak`), `harness/sensors/integration-test.md` | update | Die Einheit fährt einen neuen Fall (`AGENTS.md` §4) |
| `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` | update | Selbsttest als geführt; Fehlerbild `INSUFFICIENT_RIGHTS` und Grenze nach Nr. 9 e) |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel aus `make gates` und `make integration-test-open-iam-connector-keycloak` (`AGENTS.md` §3.8) |

**Teil A — Ergebnis (Architect, 2026-12-18).** `SPEC-220` Nr. 9 f) bis h) legen Aufrufe, Ausgänge und Stellung des
Selbsttests fest; Nr. 2 nennt die Suche nach dem eigenen Service-Account, `SPEC-135` den 404 im Selbsttest; Nr. 1 c)
sagt nach V-10, dass kein Aufruf das Segment verlässt. Die Rechte gibt die Pflichteinrichtung (`SPEC-212` c), die
Sicht auf `realm-management` nach d)); die Rückführung nach `open/` aus §4 tritt nicht ein. Lesarten, an denen der
Bau hängt:

- Die Token-Anforderung ist kein Arbeiten im Ziel
  ([LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) „Bevor der Connector im
  Ziel arbeitet“); sie geht dem Selbsttest voraus, wie Nr. 1 c) (2) es schon voraussetzt.
- „Nichts wird geschrieben“ und „Solange der Selbsttest scheitert, wirken auch Sicherheitssperre und Austritt im Ziel
  nicht“ (dieselbe Anforderung, e)) gehen den Sätzen über Deaktivieren und Entzüge trotz fehlender Rechte vor:
  Nr. 5 a) und b) und Nr. 10 b) gelten erst nach bestandenem Selbsttest.
- „Findet er den Client oder seinen Benutzer nicht“ (Nr. 9 a)) umfasst einen 404 und eine unlesbare 2xx-Antwort auf
  einen der drei Aufrufe; beides endet mit `INSUFFICIENT_RIGHTS`, nicht mit `TARGET_DEFINITION_MISSING`. Einen
  unbekannten Realm meldet schon der Token-Endpunkt (Nr. 1 c)).
- Was „vor dem Aufruf“ ohne Aufruf am Ziel endet (`MAPPING_VIOLATION` nach Nr. 1, Nr. 5, Nr. 8 e)), bleibt vor Token
  und Selbsttest; der Selbsttest wird damit der erste Aufruf am Ziel, nicht der erste Schritt von `readState`/`apply`.

**Zustandsraum-Vorgaben für Teil B** (zusätzlich zur DoD; die Satztabelle umfasst Nr. 9 f) bis h) Satz für Satz):

- Reihenfolge: (1) Client vor (2) Service-Account vor (3) Rollen; nach „nicht gefunden“ in (1) kein Aufruf (2) und
  (3), nach „nicht gefunden“ in (2) kein Aufruf (3). Ort: `readState` · `apply` mit Entzug, mit Deaktivieren, mit
  Anlage (ohne `externalId`).
- Treffer in (1): keiner · genau einer · nur `Realm-Management` (andere Schreibweise, nicht gefunden) · zwei mit
  `realm-management`. Treffer in (2): keiner · `username` in Großschreibung der `clientId` (gefunden) · nur ein
  Teiltreffer mit anderem `username` · zwei gleiche.
- Menge in (3) zusätzlich zur DoD: `Query-Users` statt `query-users` (abweichend) · ein Name doppelt (besteht).
- Antwort je Aufruf (1) bis (3) und je Klasse: 404 und 2xx ohne Liste bzw. Eintrag ohne
  `clientId`/`username`/`id`/`name` → `INSUFFICIENT_RIGHTS`; 429, 5xx, Zeitüberschreitung → `RETRYABLE`; 401 einmal
  → Erneuerung, zweimal → `CREDENTIALS_INVALID`; 403 → `INSUFFICIENT_RIGHTS`; 400 → `OPERATION_REJECTED`; je ohne
  Folgeaufruf am Ziel.
- Je Ausgang von Nr. 9 g) mindestens eine Zelle: nicht gefunden in (1) und in (2), abweichende Menge, 404, 2xx ohne
  Liste, Eintrag ohne Feld, zu große Antwort (über der Grenze des Connectors, unlesbar → `INSUFFICIENT_RIGHTS`), 3xx
  nach `SPEC-141` Nr. 5 (anderer Server `SCOPE_VIOLATION`, ohne `https` `TRANSPORT_NOT_SECURED`, sonst
  `OPERATION_REJECTED`), TLS-Fehler `TRANSPORT_NOT_SECURED`, 429, 5xx, Zeitüberschreitung, 401 zweimal, 403, 400,
  andere `clientId` nach Erneuerung.
- Token: Erneuerung nach 401 mit derselben `clientId` wiederholt den Selbsttest nicht; mit anderer `clientId` endet
  der Aufruf mit `INSUFFICIENT_RIGHTS`, ohne Aufruf mit dem neuen Token.
- Vorrang ohne Aufruf: `master`, Anlage mit `ownershipMarker` `NONE`, Anlage mit `service-account-` →
  `MAPPING_VIOLATION`; `apply` auf den eigenen Service-Account (Abgleichswert `service-account-` und `clientId` der
  Zugangsdaten, auch in anderer Schreibweise) → `PRIVILEGE_EXCEEDED`; je ohne Token und ohne Selbsttest (die übrigen
  Fälle aus Nr. 5 und Nr. 8 e) trägt der Bau des Löschens, nicht dieser Slice).
- Scheitern in `apply`: kein Deaktivieren, kein Entzug, kein `recordCreation`, kein `beforeWrite`, `FAILED` ohne
  `rejectedRevocations`; in `readState`: keine Treffer, `failure` gesetzt, keine Suche nach Nr. 10 b).
- Pfad: Kennungen aus (1) und (2) als prozentkodiertes Segment (Kennung mit `/` bleibt ein Segment, `SEC-16`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-549 liegt in `done/` und gemergt auf `main`. Teil B startet erst, wenn die
Festlegung aus Teil A und das Spec-Review dazu auf `main` liegen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Testinstanz lässt einen Service-Account mit einer weiteren Rolle aus einer
  Gruppe nicht neben der Pflichteinrichtung in einem Realm-Import zu, und der Integrationsfall braucht einen eigenen
  Aufbau; dann teilt der Planner Unit-Fälle und Integrationsfall.
- `in-progress` → `open` (blockiert): Der Architect findet in Teil A, dass die Pflichteinrichtung die Rechte, mit
  denen der Connector seinen Service-Account oder den Client `realm-management` findet, nicht gewährt; dann
  entscheidet der Operator über einen Change Request zum Lastenheft.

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

- Der Service-Account im Realm der Referenzanwendung trägt nicht genau die vier Rollen; dann endet nach dem Bau jeder
  Auftrag der E2E-Läufe mit `INSUFFICIENT_RIGHTS`. Der Kopplungsfall `RealmRechteKopplungTest` hält die Rollen beider
  Realm-Dateien gleich, nicht ihre Menge — **Ausgang:** bei Closure.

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
`BEO-ALL/benannt-statt-gebaut-ohne-traeger` — der Anlass dieses Slice;
`BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` — die Kollation der Datenbank von Keycloak, gegen deren
Rest der Selbsttest die Wirkung begrenzt.

Alle berührten Sub-Areas GF.
