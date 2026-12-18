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

- [x] Festlegung (Teil A): Nr. 1 c) nach V-10 gefasst; Nr. 9 lässt für Nr. 2 aus §1 nichts zu raten, sonst ist sie
      ergänzt — ohne ADR und Slice im Text, mit Zeile in der Historie. Ein Spec-Review unter `docs/reviews/` liegt
      vor, bevor der erste Fall entsteht.
- [x] Fall und Code (Teil B): Zustandsraum und Satztabelle (jeder Satz von Nr. 9 und Nr. 9 a) bis e) mit Ausgang:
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
- [x] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` und das KDoc von
      `KeycloakTarget` nennen den Selbsttest als geführt; die Sätze „führt der Keycloak-Connector noch nicht“ entfallen.
      Die übrigen Teile der Grenze im KDoc der Klasse (Attribute der Abbildung, Löschen, Konten von Programmen über das
      Verbot der Anlage hinaus) sind gegen beide Dokumente gelesen: Jede Aussage über sie nennt die Grenze oder einen
      Träger in `open/` oder `next/` (slice-549, Verifikation, Nachschau „Wiederkehrende Klassen“).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetSelbsttestTest` neu, `TargetTestBase`, `KeycloakTargetTest`) | update | Fälle je Zelle des Zustandsraums nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e); die Basis beantwortet den Selbsttest in den bestehenden Fällen mit der Pflichtmenge; der langsame Server in `KeycloakTargetTest` beantwortet ihn sofort und hält allein die übrigen Aufrufe |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` (`KeycloakIntegrationTest`, `KeycloakZiel`, `realm-openiam-ziel.json`, `realm-kodiert.json`) | update | Integrationsfall: Service-Account mit `view-realm` und mit Rolle aus einer Gruppe, Bestehen mit der Pflichteinrichtung; der Proxy führt die Anfragen in Reihenfolge; der kodierte Realm trägt die Pflichteinrichtung |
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

### Teil B — Weg (Implementer, 2026-12-18)

Gelesen wurden: `KeycloakTarget` (`readState`, `apply`, `create`, `Call` mit `raw`, `check`, `fetchToken`,
`transmit`), `Grants.kt` (`UserGrants.clientUuid`, `segment`), alle Fälle unter `src/test/` des Connectors,
`TargetTestBase`, die Integrationseinheit (`KeycloakIntegrationTest`, `KeycloakTestumgebung`, `KeycloakZiel`, beide
Realm-Dateien), `RealmRechteKopplungTest`, die Realm-Dateien unter `referenzanwendung/keycloak/` (beide tragen am
Service-Account von `openiam-provisioning` genau die vier Rollen), `SPEC-542` Anm. 10 Nr. 6 und Nr. 7, `SPEC-513`
Anm. 6 Nr. 3.

- **Stellung:** `readState` und `apply` bauen den Aufruf (`Call`, Nr. 1 c)), dann entscheidet `apply` ohne Aufruf:
  eigener Service-Account nach Nr. 8 f) und h) (`PRIVILEGE_EXCEEDED`), dann bei Anlage (ohne `externalId`) Abgleichswert
  ohne Text, `service-account-` und `ownershipMarker` (`MAPPING_VIOLATION`, Nr. 1 b), Nr. 8 c)). Danach läuft der
  Selbsttest (`Call.selfTest`), dessen erster Aufruf das Token holt. Erst danach folgen Suche, Lesen, `recordCreation`,
  `beforeWrite` und jedes Schreiben. Jeder andere Aufruf über `Call` setzt den bestandenen Selbsttest voraus.
- **`readState` vor dem Token:** Ohne `externalId` und mit einem Abgleichswert, der kein Text ist (oder ohne Wert),
  endet `readState` mit `MAPPING_VIOLATION` vor dem Token (Nr. 9 h), Review F-6). Mit `externalId` entscheidet erst
  die Suche über die Kennung. Weitere Abbrüche allein aus Auftrag, Abbildung und Zugangsdaten: `master`, Name des
  Realms, Zugangsdaten ohne genau eine Referenz (Bau von `Call`), Anlage nach `planCreation`, eigener Service-Account;
  die Ablehnung einer unbekannten Art und der Standard-Rolle folgt nach den Entzügen (Nr. 6 a)) und bleibt danach.
- **Eigener Service-Account vor dem Token:** Die Zugangsdaten löst `apply` allein auf, wenn der Abgleichswert ohne
  Groß-/Kleinschreibung mit `service-account-` beginnt; das erste Token nimmt die so aufgelösten Zugangsdaten, damit
  Prüfung und Selbsttest dieselbe `clientId` sehen. Lösen sie sich nicht als Client-Zugangsdaten auf, ist das Konto
  nicht als eigenes erkannt, und der Aufruf endet beim Token mit `CREDENTIALS_INVALID`.
- **Bindung der `clientId`:** Das Token des Aufrufs bindet die `clientId` der Zugangsdaten, mit denen es geholt wurde.
  Liefert eine Erneuerung im selben Aufruf eine andere (genauer Vergleich), endet er mit `INSUFFICIENT_RIGHTS`, bevor
  ein neues Token angefordert ist.
- **Ausgänge im Selbsttest:** 404 und jede 2xx, deren Rumpf über der Grenze `MAX_BODY` liegt, kein JSON ist, keine
  Liste ist, deren Einträge keine Objekte sind, oder in der ein Eintrag das Vergleichsfeld (`clientId`, `username`,
  `name`) oder der gefundene Eintrag `id` nicht als Text führt → `INSUFFICIENT_RIGHTS`; jede andere Antwort nach
  `Call.check` wie ein lesender Aufruf (3xx nach `SPEC-141` Nr. 5, 429, 5xx, 401 nach Erneuerung, 403, übrige 4xx).
- **Lesart (Träger: dieser Slice, Satztabelle Zeile f) Pfad):** Eine Kennung aus (1) oder (2), die leer, `.` oder
  `..` ist, setzt der Connector nicht als Segment (`URI.resolve` löste `.` und `..` auf und verließe das Segment); der
  Selbsttest endet mit `INSUFFICIENT_RIGHTS` wie bei einer Kennung, die er nicht liest. Jede andere Kennung steht
  prozentkodiert nach Nr. 1 c) im Pfad; die `clientId` der Zugangsdaten steht so kodiert im Parameter `username`.
- **Testbasis:** `TargetTestBase` beantwortet die drei Aufrufe des Selbsttests in jedem Realm mit der Pflichtmenge,
  solange der Fall sie nicht selbst beantwortet, und führt sie in `trace` (alle Aufrufe in Reihenfolge), nicht in
  `calls`. Die exakten Aufruflisten der bestehenden Fälle nennen damit weiter die Aufrufe nach dem Selbsttest; dass
  kein Aufruf am Ziel stattfand, belegen sie mit `tokens == 0`. Kein bestehender Fall entfällt oder zieht um.
- **Integration:** Die Realm-Datei der Einheit erhält zwei Clients mit Service-Account, deren Geheimnis derselbe
  Platzhalter wie bei `openiam-provisioning` ist (je Lauf gesetzt): `openiam-provisioning-view-realm` mit den vier
  Rollen und `view-realm`, `openiam-provisioning-gruppe` mit den vier Rollen und Mitglied der Gruppe
  `realm-zusatz`, die `view-events` aus `realm-management` trägt. Beide nennt die Benutzer-Policy der Berechtigungen
  wie `openiam-provisioning`, damit (1) und (2) finden und allein (3) abweicht. Der Service-Account von
  `openiam-provisioning` bleibt unverändert (`RealmRechteKopplungTest`). Der Realm `İzmir Ì 100%2F` erhält die
  Pflichteinrichtung (vier Rollen, Berechtigungen auf Benutzer und auf `realm-management`) statt `manage-users`, denn
  sein Fall legt über den Connector an. `KeycloakZiel` führt die Anfragen in Reihenfolge (`log`).
- **Auslöser nach `SPEC-542` Anm. 10 Nr. 7:** Der Diff berührt nichts unter `referenzanwendung/`, keine Datei des
  Rahmens nach `SPEC-513` Anm. 6 Satz 3 und kein Skript eines E2E-Targets; er ist kein Auslöser.

### Zustandsraum (Zelle → Fall)

Fälle in `KeycloakTargetSelbsttestTest` (Unit) und `KeycloakIntegrationTest` (Integration). „Ort“ heißt: dieselbe
Zelle läuft in `readState`, in `apply` mit Entzug (`editor` gehalten, nicht verlangt), mit Deaktivieren (Vorgabe
`DISABLED`, Benutzer aktiv) und mit Anlage (ohne `externalId`); geprüft sind je Ort Ausgang, kein Aufruf nach dem
Selbsttest, kein `beforeWrite`, kein `recordCreation`, in `apply` `FAILED` ohne `rejectedRevocations`, in `readState`
keine Treffer.

| Zelle | Erwartung | Spec-Stelle | Fall |
|---|---|---|---|
| Pflichtmenge, `readState` | Token, (1), (2), (3), dann Suche | Nr. 9 Satz 1, f), h) | „die Pflichtmenge besteht, und der Selbsttest geht in readState der Suche voraus“ |
| Pflichtmenge, `apply` (Entzug, Deaktivieren, Anlage) | (1) bis (3) vor Lesen, Schreiben und `recordCreation` | h) | „in apply geht der Selbsttest dem Lesen, Deaktivieren, Entzug, der Anlage und recordCreation voraus“ |
| (1) keiner · nur `Realm-Management` · zwei | `INSUFFICIENT_RIGHTS` je Ort, kein (2) | a), f) (1), Nr. 6 b) | „ohne genau einen Client realm-management endet jeder Ort ohne weiteren Aufruf“ |
| (2) keiner · Teiltreffer · zwei gleiche | `INSUFFICIENT_RIGHTS` je Ort, kein (3) | a), f) (2) | „ohne genau den eigenen Service-Account endet jeder Ort ohne Rollenabfrage“ |
| (2) `username` in Großschreibung | besteht | f) (2), Nr. 8 a) | „der eigene Service-Account wird ohne Groß-, Kleinschreibung gefunden“ |
| (3) leer · je eine der vier fehlt · `view-realm` · `manage-users` · `Query-Users` statt `query-users` | `INSUFFICIENT_RIGHTS` je Ort | a), b), f) (3) | „jede Menge außer genau den vier endet in jedem Ort mit INSUFFICIENT_RIGHTS“ |
| (3) doppelter Name, andere Reihenfolge | besteht | f) (3) | „ein doppelter Name und die Reihenfolge ändern die Menge nicht“ |
| 404 auf (1), (2), (3) | `INSUFFICIENT_RIGHTS`, nicht `TARGET_DEFINITION_MISSING` | g), `SPEC-135` | „ein 404 auf einen der drei Aufrufe ist INSUFFICIENT_RIGHTS“ |
| 2xx: Objekt statt Liste · kein JSON · leer · Eintrag ohne `clientId`/`username`/`name` · Eintrag kein Objekt · Fund ohne `id` · `id` als Zahl · über `MAX_BODY` | `INSUFFICIENT_RIGHTS`; ein unbrauchbarer Fund in (1) ohne Aufruf (2), in (2) ohne Aufruf (3) | g) | „eine 2xx-Antwort, die er nicht liest, ist INSUFFICIENT_RIGHTS, auch über der Grenze“ |
| 3xx auf (1): anderer Server · `http` am selben Host · selber Server | `SCOPE_VIOLATION` · `TRANSPORT_NOT_SECURED` · `OPERATION_REJECTED` | g), `SPEC-141` Nr. 5 | „eine Weiterleitung im Selbsttest folgt SPEC-141 Nr 5“ |
| 429 · 503 · Zeitüberschreitung · 403 · 400 auf (1) bis (3) | `RETRYABLE` · `RETRYABLE` · `RETRYABLE` · `INSUFFICIENT_RIGHTS` · `OPERATION_REJECTED`, ohne Folgeaufruf | g), `SPEC-135` | „übrige Antworten im Selbsttest gelten wie bei einem lesenden Aufruf“ |
| Verbindungsabbruch auf (1), (2), (3) | `RETRYABLE`, ohne Folgeaufruf | g) | „ein Verbindungsabbruch im Selbsttest ist RETRYABLE“ |
| 401 einmal auf (2) · zweimal | Erneuerung mit derselben `clientId`, (2) erneut, kein zweiter Selbsttest · `CREDENTIALS_INVALID` | g), `SPEC-135` | „401 im Selbsttest erneuert das Token einmal, danach CREDENTIALS_INVALID“ |
| Erneuerung nach dem Selbsttest, gleiche `clientId` | Suche erneut, Selbsttest nicht wiederholt | h) „genau einmal“ | „eine Erneuerung des Tokens wiederholt den Selbsttest nicht“ |
| Erneuerung mit anderer `clientId` (in `readState` und `apply`) | `INSUFFICIENT_RIGHTS`, kein neues Token, kein weiterer Aufruf | g) letzter Satz | „liefern die Zugangsdaten bei der Erneuerung eine andere clientId, endet der Aufruf ohne das neue Token“ |
| zwei Aufrufe nacheinander, Menge dazwischen geändert | zweiter scheitert; je Aufruf (1) bis (3) | Nr. 9 Satz 1, h) | „ein Ergebnis aus einem früheren Aufruf gilt nicht“ |
| Kennungen `rm/1`, `sa 1`, `clientId` `c d@x` | Segmente `rm%2F1`, `sa%201`, Parameter `service-account-c%20d%40x` | f) Absatz Kennungen, `SEC-16` | „Kennungen und clientId stehen prozentkodiert im Aufruf“ |
| Kennung leer · `.` · `..` | `INSUFFICIENT_RIGHTS`; in (1) kein (2), in (2) kein (3) | Lesart oben | „eine Kennung, die kein Segment ist, endet mit INSUFFICIENT_RIGHTS“ |
| `apply` auf `service-account-c`, `Service-Account-C`, mit und ohne `externalId` | `PRIVILEGE_EXCEEDED`, kein Token, kein Aufruf | Nr. 8 f), h) | „apply auf den eigenen Service-Account endet ohne Token mit PRIVILEGE_EXCEEDED“ |
| `apply` auf `service-account-cx` mit `externalId` | kein eigener: Selbsttest läuft | h) | derselbe Fall |
| `readState` ohne `externalId`, Abgleichswert Zahl · Wahrheitswert · ohne Wert | `MAPPING_VIOLATION` ohne Token und ohne Aufruf; mit `externalId` beginnt der Auftrag mit dem Selbsttest | h) | „readState ohne Kennung und ohne Text als Abgleichswert endet ohne Token“ |
| `master`, `NONE`, `service-account-` bei Anlage | `MAPPING_VIOLATION` ohne Token | h), Nr. 1 a) bis c), Nr. 8 c) | bestehende Fälle (`KeycloakTargetTest` „Realm master ist kein Ziel“, `KeycloakTargetOwnershipTest`, `KeycloakTargetVerbotTest`, `KeycloakTargetRealmTest`) mit `tokens == 0` |
| Testinstanz: Pflichteinrichtung | besteht; Proxy sieht Token, (1), (2), (3), dann die Suche | f) Absatz „Vorausgesetztes Verhalten“ | Integration „mit der Pflichteinrichtung besteht der Selbsttest an der Testinstanz“ |
| Testinstanz: zusätzlich `view-realm` · Rolle aus einer Gruppe | `INSUFFICIENT_RIGHTS` in `readState` und `apply`; Proxy sieht allein Token und (1) bis (3), Journal leer | a), b), f) | Integration „eine weitere Rolle, auch aus einer Gruppe, legt den Connector an der Testinstanz still“ |
| TLS-Fehler an einem Aufruf des Selbsttests | `TRANSPORT_NOT_SECURED` | g) | Ausnahme: Der Handshake liegt vor dem Token; einen TLS-Fehler erst an einem späteren Aufruf derselben Verbindung stellt der HTTPS-Server der JDK nicht. Der Selbsttest sendet über denselben `transmit` wie das Token (Fälle `KeycloakTargetTest` zum Transport). |

### Satztabelle `SPEC-220` Nr. 9

| Satz | Ausgang |
|---|---|
| Satz 1 (je Aufruf von `readState`, `apply`; vor jedem anderen Lesen oder Schreiben; effektive Rollen am Client `realm-management`; kein früheres Ergebnis) | Zellen „Pflichtmenge“, „zwei Aufrufe nacheinander“; `listAccounts`: Ausnahme, der Connector führt die Operation nicht (Träger [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)) |
| Satz 2 (genau die vier) | Zellen (3) |
| a) nicht gefunden, abweichende Menge, `INSUFFICIENT_RIGHTS` ohne weiteren Aufruf; Auftrag `QUARANTINED` | Zellen (1), (2), (3); `QUARANTINED` bildet das Framework aus `PERMANENT` (`SPEC-135`), kein Fall des Connectors |
| a) Bestandsaufnahme `FAILED` mit `INVENTORY_FAILED`, kein Konto verschwunden | Ausnahme: Träger slice-510 |
| a) letzter Satz (Scheitern eines Aufrufs nach g)) | Zellen 404, 2xx, 3xx, übrige Antworten, 401 |
| b) `view-realm` zählt als Abweichung | Zelle (3) `view-realm`; Integration `view-realm` |
| c) `master` kein Ziel | bestehender Fall „Realm master ist kein Ziel“ (Vorrang ohne Token) |
| d) legt still, auch Sicherheitssperre, Austritt, Prüfung auf Abweichungen | Ort `apply` mit Deaktivieren und Entzug, Ort `readState`; Bestandsaufnahme: slice-510 |
| e) Grenze | Ausnahme mit Grund: Grenze, kein Verhalten; das KDoc nennt sie |
| f) drei Aufrufe in Reihenfolge, jeder allein nach Fund | Zellen (1), (2) („kein (2)“, „kein (3)“), Pflichtmenge |
| f) Rechte aus der Pflichteinrichtung | Integration „Pflichteinrichtung“ |
| f) (1) genau ein Eintrag mit genau dieser `clientId` | Zelle (1) |
| f) (2) exakte Suche, ohne Groß-/Kleinschreibung, Kennung aus dem Eintrag | Zellen (2), Großschreibung; Pfad (3) aus der Kennung |
| f) (3) Abruf `composite`, Menge der `name`, doppelt einmal | Zellen (3), doppelter Name |
| f) Kennungen prozentkodiert, `clientId` als Parameter | Zelle Kennungen; Lesart leer, `.`, `..` |
| f) Vorausgesetztes Verhalten an der Testinstanz | Integration (beide Fälle) |
| g) Ausgänge | Zellen 404, 2xx, 3xx, 429, 5xx, Zeit, Verbindungsabbruch, 401, 403, 400; TLS als Ausnahme |
| g) „Allein das Bestehen lässt einen weiteren Aufruf zu“ | jede Scheitern-Zelle prüft das Ende der Aufrufe |
| g) andere `clientId` bei Erneuerung | Zelle Erneuerung mit anderer `clientId` |
| h) Vorrang vor dem Token | Zellen eigener Service-Account, `master`, `NONE`, `service-account-`, `readState` ohne Text als Abgleichswert; Löschauftrag ohne `allowDelete` und Nr. 8 e): Ausnahme, der Connector führt das Löschen nicht (Grenze im KDoc) |
| h) Token vor dem Selbsttest, Selbsttest vor jedem anderen Aufruf | Zellen Pflichtmenge (`readState`, `apply`) |
| h) genau einmal je Aufruf, kein Halten | Zellen Erneuerung gleicher `clientId`, zwei Aufrufe |
| h) Scheitern: kein Deaktivieren, kein Entzug, kein `recordCreation`, `FAILED` ohne `rejectedRevocations`; `readState` ohne Treffer | jede Scheitern-Zelle in allen Orten |

### Mutationen (Implementer, 2026-12-18)

Je Glied der Kette eine Mutation an `KeycloakTarget.kt` in einer Wegwerfkopie des Stands `37c8456f6` (`git archive`,
eigener Build-Ordner, `MemoryMax=6G`), danach `:open-iam-connector-keycloak:test`; die mit „I“ zusätzlich
`:open-iam-connector-keycloak:integrationTest` gegen die Testinstanz. Jede Mutation war rot; genannt ist der Fall,
der die Zusage trägt (weitere rote Fälle derselben Mutation nicht aufgezählt).

| Glied | Mutation | Rot in |
|---|---|---|
| Reihenfolge (1) vor (2) | (2) vor (1), `clientId` aus den Zugangsdaten | „ohne genau einen Client realm-management endet jeder Ort ohne weiteren Aufruf“, „die Pflichtmenge besteht, und der Selbsttest geht in readState der Suche voraus“ und 16 weitere des Selbsttests; I: beide Integrationsfälle |
| Abbruch nach „nicht gefunden“ | Fehlfund in (1)/(2) liefert einen Ersatzeintrag statt `INSUFFICIENT_RIGHTS` | „ohne genau einen Client realm-management …“, „ohne genau den eigenen Service-Account endet jeder Ort ohne Rollenabfrage“ |
| (1) genau | `clientId` ohne Groß-/Kleinschreibung | „ohne genau einen Client realm-management …“ |
| (2) ohne Groß-/Kleinschreibung | `username` genau verglichen | „der eigene Service-Account wird ohne Groß-, Kleinschreibung gefunden“ |
| genaue Menge | `containsAll` statt Gleichheit | „jede Menge außer genau den vier endet in jedem Ort mit INSUFFICIENT_RIGHTS“, „ein Ergebnis aus einem früheren Aufruf gilt nicht“; I: „eine weitere Rolle, auch aus einer Gruppe, legt den Connector an der Testinstanz still“ |
| 404 | 404 über `check` (`TARGET_DEFINITION_MISSING`) | „ein 404 auf einen der drei Aufrufe ist INSUFFICIENT_RIGHTS“ |
| unlesbare 2xx über der Grenze | Übergröße im Selbsttest `OPERATION_REJECTED` | „eine 2xx-Antwort, die er nicht liest, ist INSUFFICIENT_RIGHTS, auch über der Grenze“ |
| Ausgang je Statusklasse | jede Nicht-2xx `INSUFFICIENT_RIGHTS` statt `check` | „übrige Antworten im Selbsttest gelten wie bei einem lesenden Aufruf“, „eine Weiterleitung im Selbsttest folgt SPEC-141 Nr 5“, „401 im Selbsttest erneuert das Token einmal, danach CREDENTIALS_INVALID“ |
| kein Halten | `passed` auf Dateiebene statt je `Call` | „ein Ergebnis aus einem früheren Aufruf gilt nicht“ und 17 weitere |
| genau einmal je Aufruf | `if (passed) return` entfernt | „eine Erneuerung des Tokens wiederholt den Selbsttest nicht“ und 9 weitere |
| Bindung der `clientId` | Vergleich bei der Erneuerung entfernt | „liefern die Zugangsdaten bei der Erneuerung eine andere clientId, endet der Aufruf ohne das neue Token“ |
| eigener Service-Account | Prüfung in `apply` entfernt · genau statt ohne Groß-/Kleinschreibung | „apply auf den eigenen Service-Account endet ohne Token mit PRIVILEGE_EXCEEDED“ (beide) |
| Kennung als Segment | Prüfung auf leer, `.`, `..` entfernt · Kennung roh im Pfad · `clientId` roh im Parameter | „eine Kennung, die kein Segment ist, endet mit INSUFFICIENT_RIGHTS“ · „Kennungen und clientId stehen prozentkodiert im Aufruf“ (beide) |
| Stellung in `apply` | `call.selfTest()` vor der Anlage entfernt | „in apply geht der Selbsttest dem Lesen, Deaktivieren, Entzug, der Anlage und recordCreation voraus“ und 9 weitere |
| Stellung in `readState` und `raw` | beide Aufrufe von `selfTest()` entfernt | „die Pflichtmenge besteht, und der Selbsttest geht in readState der Suche voraus“ und 15 weitere |
| Kennung des Funds an der Antwort (Nachschau, Stand `61b01d653`) | `idSegment(client)` erst beim Pfad für (3) | „eine 2xx-Antwort, die er nicht liest, ist INSUFFICIENT_RIGHTS, auch über der Grenze“, „eine Kennung, die kein Segment ist, endet mit INSUFFICIENT_RIGHTS“ |
| `readState` vor dem Token (Nachschau) | Prüfung des Abgleichswerts in `readState` entfernt | „readState ohne Kennung und ohne Text als Abgleichswert endet ohne Token“ |
| Menge statt Liste (Nachschau, V-2) | Namen als Liste in Antwortreihenfolge gegen die Liste der vier | „ein doppelter Name und die Reihenfolge ändern die Menge nicht“ |
| Verbindungsabbruch (Nachschau, V-3) | `IOException` außer Zeitüberschreitung dauerhaft `OPERATION_REJECTED` | „ein Verbindungsabbruch im Selbsttest ist RETRYABLE“ |
| Löschauftrag entzieht allein (Nachverifikation, V-6, Stand `9a7ab2cd1`) | Deaktivieren auch bei `DELETED` in `change()` | „ein Auftrag zum Löschen entzieht allein, der Benutzer bleibt bestehen und aktiv“ (allein dieser von 162) |

Der Aufruf von `selfTest()` in `raw` allein ist bei den heutigen Aufrufern gleichwertig: `readState` und `apply` rufen
ihn vorher selbst, `raw` hält die Zusage für jeden weiteren Weg über `Call`. Die erste Fassung der
Reihenfolge-Mutation ((2) vor (1) ohne Ersatz der `clientId`) war rot, weil die `clientId` vor dem Token fehlte,
nicht wegen der Reihenfolge; die Tabelle nennt die zweite.

### Sensoren (Implementer, 2026-12-18)

- `:open-iam-connector-keycloak:test` (engster Sensor) grün; `KeycloakTargetSelbsttestTest` 18 Fälle.
- `make test` grün; `make contract-test` `PASS`.
- `make integration-test-open-iam-connector-keycloak` `PASS`, 10 Fälle, darunter die beiden des Selbsttests; Stempel
  committet.
- `make spec-abdeckung` ohne Befund, Matrix committet.
- Nachschau: Sensoren und `make gates` nennt der Bericht an den Koordinator.

### Lesung der Betreiber-Doku gegen die Grenze (Implementer, Nachschau 2026-12-18)

Review F-2 und Verifikation V-1: die Aussagen beider Dokumente über Attribute der Abbildung, Löschen und Konten von
Programmen gegen den Code von `KeycloakTarget` gelesen. „Hält“ heißt: der Connector tut, was der Satz sagt, mit dem
genannten Fall. Träger in `open/` oder `next/` nennt die letzte Spalte; die Betreiber-Doku nennt keine Slices, sie
nennt die Grenze.

| Dokument · Stelle | Aussage | Code | Ergebnis |
|---|---|---|---|
| `betrieb-rechte-im-ziel.md` · Fehlerbild `TARGET_DEFINITION_MISSING` | „Bestandsaufnahmen scheitern“ | `listAccounts` nicht gebaut | gestrichen; Träger [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| `betrieb-rechte-im-ziel.md` · Vor dem produktiven Betrieb | Attribute der Abbildung schreiben und lesen | Anlage sendet allein Benutzername, `enabled`, Kennzeichen | auf das Kennzeichen beschränkt, Grenze genannt |
| `betrieb-rechte-im-ziel.md` · Vor dem produktiven Betrieb, Test-Service-Account | finden, zuordnen, entziehen, deaktivieren | Prüfung der Rechte am Ziel, keine Aussage über den Connector | unverändert |
| `betrieb-rechte-im-ziel.md` · Schadensradius | ändern, deaktivieren, löschen | Rechte der Identität im Ziel, nicht Verhalten des Connectors | unverändert |
| `betrieb-rechte-im-ziel.md` · neu „Was der Keycloak-Connector noch nicht führt“ | Attribute, Löschen, Konten von Programmen | Anlage-Rumpf genau `username`, `enabled`, `attributes` mit allein dem Kennzeichen („die Anlage meldet ein Kennzeichen mit 128 Bit vor dem Senden und schreibt es als Benutzerattribut“, im Nachschau-Commit verschärft; `TargetObject` führt keine Attribute); gelöschte Person: das Framework stellt `DISABLED` ohne Zuordnungen (`DesiredStateRecorder`), der Connector deaktiviert und entzieht; ausdrücklicher Löschauftrag entzieht allein („ein Auftrag zum Löschen entzieht allein, der Benutzer bleibt bestehen und aktiv“, Mutation in der Tabelle oben); Verbot der Anlage (`KeycloakTargetVerbotTest`), eigener Service-Account („apply auf den eigenen Service-Account …“) | Grenze; Bestandsaufnahme und Verwaltungsrechte: slice-510; übrige ohne Träger (unten) |
| `ziele-und-quellen.md` · Vorhandene Konten übernehmen | Service-Accounts allein über die Bestandsaufnahme zugeordnet | `listAccounts` nicht gebaut | Grenze ergänzt; Träger slice-510 |
| `ziele-und-quellen.md` · Grenzen der Bestandsaufnahme | Mitgliedschaften im Bericht bei Keycloak | dito | Grenze ergänzt; Träger slice-510 |
| `ziele-und-quellen.md` · Einem Programm Rechte in Keycloak geben, Schritte 3 bis 5, Erfolg, Fehlerbilder zum Bericht und `ADOPTION_NOT_ALLOWED`, Grenze „Bestandsaufnahme zeigt allein …“ | Bestandsaufnahme, `ASSIGNABLE`, `MANAGED`, Verwaltungsrechte | `listAccounts`, `administrativeRights` nicht gebaut | Grenze am Anfang des Abschnitts; Träger slice-510 |
| dito · Fehlerbild `MAPPING_VIOLATION` | legt ihn nie an | hält (`KeycloakTargetVerbotTest`) | unverändert |
| dito · Fehlerbild `PRIVILEGE_EXCEEDED` | Verwaltungsrechte oder Rolle aus `realm-management` | allein der eigene Service-Account | umgeschrieben mit Grenze; Erkennen: slice-510; Abweisung einer Rolle aus `realm-management` in `apply` (`SPEC-220` Nr. 8 g)): ohne Träger |
| dito · Grenze „Erhält ein zugeordneter Service-Account … Verwaltungsrechte“ | ordnet nichts mehr zu, aktiviert nicht | `apply` prüft keine Verwaltungsrechte | an das Erkennen gebunden, Grenze; Erkennen beim Lesen: slice-510; Zurückhalten in `apply`: ohne Träger |
| dito · Sperren und beenden, „Ablauf der Löschfrist“ | nichts wird gelöscht | hält: der Connector löscht nie | unverändert |
| dito · „Löschen Sie den Service-Account nicht in Keycloak“ | Rat an den Betreiber | — | unverändert |
| `ziele-und-quellen.md` · Abbildung, neuer Punkt Keycloak | `attributes` nicht gesetzt, kein Löschen auch mit `allowDelete`; gelöschte Person deaktiviert, Löschauftrag entzieht allein | wie oben | Grenze; ohne Träger |
| `ziele-und-quellen.md` · Eigentumsnachweis je Ziel | Benutzerattribut | hält (`KeycloakTargetOwnershipTest`) | unverändert |
| `ziele-und-quellen.md` · Gesperrte Felder je Ziel | gesperrte und freischaltbare Felder für `keycloak` | Prüfung der Abbildung beim Freigeben, nicht das Schreiben im Connector | nicht Teil dieser Lesung; der Connector schreibt keines dieser Felder (neuer Punkt oben) |

**Ohne Träger in `open/` oder `next/`:** Attribute der Abbildung schreiben und vergleichen, Löschen eines Benutzers
(`SPEC-220` Nr. 5, Nr. 8 e)), Abweisung einer Rolle aus `realm-management` und Zurückhalten bei Verwaltungsrechten in
`apply` (Nr. 8 g)). Die Betreiber-Doku nennt sie als Grenze; Träger seit der Closure:
[slice-554](../open/slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md).

### Benannt statt gebaut

- Selbsttest in `listAccounts` und `administrativeRights`: Träger
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- `KC-E2E-007` (g): Träger [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
- Vorrang des Löschauftrags ohne `allowDelete` und Nr. 8 e) vor dem Token: der Connector führt das Löschen nicht
  (Grenze im KDoc der Klasse).
- TLS-Fehler an einem späteren Aufruf: Ausnahme oben.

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
  Realm-Dateien gleich, nicht ihre Menge — **Ausgang:** entfallen: Beide Realm-Dateien unter
  `referenzanwendung/keycloak/` tragen am Service-Account von `openiam-provisioning` genau die vier Rollen, ohne Gruppe
  und ohne zusammengesetzte Rolle aus `realm-management`, und die Berechtigung auf `Clients` nennt `realm-management`
  (Verifikation, mit `jq` gelesen). Weicht eine Datei später ab, ist das eine Änderung unter `referenzanwendung/` und
  damit ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7; der E2E-Lauf jener Closure endet dann rot.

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

**Belege.** Teil A: Festlegung in `cda0b1ae8`, [Spec-Review](../../../reviews/2026-12-18-slice-551-spec.md) in
`50711922c` (F-1 MEDIUM, F-2 LOW, F-3 bis F-6 INFO; nicht blockierend), Nachzug in `f6fb5c0f1`, gemergt auf `main` in
`256db0a1c` vor dem ersten Fall (`37c8456f6`). Teil B: Zustandsraum und Satztabelle in `2c453d7ec`, Code und Fälle in
`37c8456f6`, Doku und Sensoren in `d3a002b94`, Stempel und Matrix in `9681360b6` und `7f01fec28`, Mutationen in
`b32845141`. [Code-Review](../../../reviews/2026-12-18-slice-551-code.md) in `f444e0df4` (F-1, F-2 MEDIUM,
merge-blockierend; F-3 LOW; F-4 bis F-6 INFO). [Verifikation](../../../reviews/2026-12-18-slice-551-verifikation.md) in
`f77194993` (V-1 MEDIUM, V-2, V-3 LOW, V-4, V-5 INFO). Nacharbeit in `61b01d653`, `55fa8e06b`, `1ea139441`, `2c6f3f09f`,
`982c5cf6b`. [Nachschau](../../../reviews/2026-12-18-slice-551-code-nachschau.md) in `a92c7d9bc` (N-1 LOW, N-2 INFO;
nicht blockierend). [Nachverifikation](../../../reviews/2026-12-18-slice-551-verifikation-2.md) in `9a7ab2cd1` (V-6,
V-7 LOW; nicht blockierend). N-1 geschlossen in `f66898cf8`, V-6 in `4757f6b44`.

**Gates und Stempel.** `main` in den Zweig gemergt in `b180ccb22` (Konflikt allein in der erzeugten Matrix). Danach
`make test` mit Exit 0, `make spec-abdeckung` ohne Befund (Matrix neu geschrieben), `make stempel-check` nannte
`integration-open-iam-connector-keycloak-jdk21` mit neuem Eingang; `make contract-test` `PASS` und
`make integration-test-open-iam-connector-keycloak` `PASS`, Stempel und Matrix in `c5da2edeb`. Danach nennt
`make stempel-check` keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `make gates` grün auf dem Stand dieser Notiz.

**E2E.** Kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7: `git diff --name-only main...HEAD` nach dem Merge nennt keine
Datei unter `referenzanwendung/`, nicht den Rahmen nach `SPEC-513` Anm. 6 Satz 3 und kein Skript eines E2E-Targets
(Code-Review F-4, Verifikation, Nachverifikation). Kein E2E-Target läuft an dieser Closure
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), solange der Zweig bis zum Merge
keinen Auslöser aufnimmt.

**Ausgang je Befund.**

- Spec-Review: F-1 (Rangfolge von Nr. 8 f) vor dem Token), F-2 (Beispielliste in h)) und F-5 (Unternummer im Plan)
  geschlossen in `f6fb5c0f1`; F-4 (Zustandsraum ohne 404, zu große Antwort, 3xx) geschlossen in `2c453d7ec`; F-3
  (Bindung an die eigene Identität über die Benennung durch Keycloak) und F-6 (Kollation) ohne Handlung, INFO ohne
  erwartete Aktion, gezählt im Register.
- Code-Review: F-1 (Abbruch erst beim Gebrauch der Kennung) und F-6 (`readState` vor dem Token) geschlossen in
  `61b01d653`; F-2 (Betreiber-Doku) geschlossen in `1ea139441` und `2c6f3f09f`, Rest unter V-7; F-3 (Satz 3 statt
  Nr. 3) geschlossen in `2c6f3f09f`; F-4 (E2E) ohne Handlung, oben; F-5 (Testbasis beantwortet die Suche nach
  `realm-management` für zwei Zwecke) ohne Handlung hier, als Risiko in §6 von
  [slice-554](../open/slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md), der Nr. 8 g)
  baut.
- Verifikation: V-1 geschlossen in `1ea139441` und `2c6f3f09f` (Lesetabelle in §3); V-2 und V-3 geschlossen in
  `61b01d653` (Fall zum Verbindungsabbruch) und `2c6f3f09f`, rot nachgefahren in der Nachverifikation; V-4 und V-5
  ohne Handlung (INFO).
- Nachschau: N-1 geschlossen in `f66898cf8`; N-2 ist V-7.
- Nachverifikation: V-6 geschlossen in `4757f6b44`; die Zeile stand dort in der Tabelle des Zustandsraums und steht seit
  dieser Notiz in der Tabelle der Mutationen. V-7 (Attribute der Abbildung, Löschen nach Nr. 5 und Nr. 8 e), Nr. 8 g)
  in `apply`): Träger
  [slice-554](../open/slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md) in `open/`,
  Welle `wave-006-adapter`, Start nach slice-541 und diesem Slice in `done/`; Ziel und DoD nennen die drei Teile, der
  Lösch-Fall dieses Slice steht dort unter „Fall → Ziel“. Die Betreiber-Doku nennt die Teile als Grenze und keinen
  Slice; sie bleibt unverändert.

- **Was hat funktioniert:** Teil A mit Spec-Review lag auf `main`, bevor der erste Fall entstand, und die Satztabelle
  vor dem Code fing die Ausgänge, die `Call.check` anders abbildet (404, zu große Antwort, 3xx). Jede Zusage des
  Selbsttests ist mit einer benannten, gesehenen Mutation belegt, auch an der Testinstanz.
- **Was ging anders als geplant:** Das Lesen der übrigen Grenzen gegen die Betreiber-Doku, das die DoD verlangte, kam
  erst nach dem Code-Review (F-2) und der Verifikation (V-1) zustande; zwei Nachrunden fanden je eine Klasse wieder
  (V-2 → V-6, F-2 → V-1). Die DoD ließ „Grenze **oder** Träger“ zu; drei Teile blieben so ohne Träger, bis diese
  Closure slice-554 anlegte.
- **Steering-Loop-Eintrag:**
  - *Benannte Lücke mit Träger:* Attribute der Abbildung, Löschen nach `SPEC-220` Nr. 5 und Nr. 8 e) und Nr. 8 g) in
    `apply` führt der Keycloak-Connector nicht, und kein Slice trug sie; der Port führt die Felder aus `SPEC-450` Nr. 2
    dafür nicht. Träger
    [slice-554](../open/slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md); Register
    `BEO-ALL/benannt-statt-gebaut-ohne-traeger`. Das ist die dritte Wiederholung der Klasse „Betreiber-Doku beschreibt
    Verhalten eines offenen Trägers“ (slice-549 V-5 und V-8, hier F-2/V-1), die slice-549 unter dieser Kennung führt.
    Die Regel, die sie fängt, ist schon verkörpert (`.claude/commands/implement-slice.md` Schritt 24: fehlt ein Träger,
    legt die Closure ihn in `open/` an); slice-549 hatte das Lesen an diesen Slice übergeben, statt für die drei Teile
    einen Träger anzulegen. Keine neue Regel.
  - *Gezählt, an die Wellen-Closure:* `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` (slice-440,
    slice-549, slice-551) und `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (slice-322, slice-548, slice-551)
    erreichen mit diesem Slice 3×. Der Lese-Schritt gehört in die Closure von [wave-004-kern](../wave-004-kern.md).
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-551.md` angelegt in
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (F-2, V-1, N-2, V-7; 10×),
  `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` (Spec-Review F-3, F-6; 3×),
  `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (V-2, V-6; 3×), `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`
  (V-2/V-6, F-2/V-1; 23×), `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (Spec-Review F-4; 11×),
  `BEO-ALL/pflichtfall-widerspricht-der-zusage` (Code-Review F-1; 21×), `BEO-ALL/kommentar-beschreibt-nicht-den-code`
  (Code-Review F-1; 46×), `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle` (N-1; 10×) und
  `BEO-ALL/zusage-ohne-prueffall` (V-3; 27×). Kein neues Verzeichnis: Jede Klasse hat eine vorhandene Kennung. Mit
  diesem Slice genau 3×: `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` und
  `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt`. Ohne Eintrag: Spec-Review F-1, F-2, F-5, Code-Review F-3 bis F-6,
  V-4, V-5.
- **Folge-Slices:**
  [slice-554](../open/slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md)
  (Attribute, Löschen und Verwaltungsrollen im Keycloak-Connector bauen) — ist eine Datei in `open/`, eingetragen in
  der Zeile `wave-006-adapter` der Roadmap mit Kante W16 → W6. Getragen von bestehenden Slices, je mit dem Satz im
  Plan: [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (Selbsttest in
  `listAccounts`), [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)
  (`KC-E2E-007` (g)).
- **Risiken aus §6:** eines, entfallen (siehe §6).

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
