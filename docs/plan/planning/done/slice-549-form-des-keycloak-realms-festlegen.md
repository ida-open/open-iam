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

**Berührte Spec-Stellen:** `SPEC-220` Nr. 1 a) (Verweis auf die Vergleichsform), Nr. 1 c) mit (1) bis (4) ·
`SPEC-220` Nr. 6 a) (Wortlaut der Klammern), Nr. 6 b) (Verweis auf die Vergleichsform) ·
`SPEC-057` Zeile `SEC-16` (Name des Realms als Pfadsegment) · `SPEC-156` Zeile `THR-020` (Verwaltungs-Realm über die
Kollation) · Historie (Festlegung durch den Architect, Teil A).
Gelesen: `SPEC-220` Nr. 1 a), Nr. 6 a) mit (1) und (2) · `SPEC-452` Nr. 2 · `SPEC-450` Nr. 3 · `SPEC-156` Zeile
`THR-021`.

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

- [x] Festlegung (Teil A): Die Spezifikation nennt Nr. 1 bis 4 aus §1, ohne ADR und Slice im Text, mit Zeile in der
      Historie; ein Spec-Review unter `docs/reviews/` liegt vor, bevor der erste Fall entsteht.
- [x] Fall und Code (Teil B): Zustandsraum und Satztabelle stehen in §3 vor dem ersten Fall. Zustandsraum aus dem
      Wortlaut von `SPEC-220` Nr. 1 c) (§3 „Zustandsraum“): Name des Realms (leer · nur Leerraum der JVM · Leerraum
      allein außerhalb der JVM-Grenze · Leerraum allein am Anfang, allein am Ende · einzelnes hohes und tiefes
      Surrogat · je reserviertes Zeichen · `.` · `..` · 255 und 256 Codepunkte, auch außerhalb der BMP · `master` in
      jeder Schreibweise, auch `maſter` · Vergleichsform nach (1) über NFKD, Filter, Kleinschreibung, Länge und
      lateinischen Platzhalter (`maßter`, Gegenproben `Мастер`, `maßer`) ·
      `%` im Namen · `Müller` · `İzmir` · litauischer Sonderfall · Zeichen, die unkodiert bleiben · kein oder mehr als
      ein Name) gegen Ort (`readState` · `apply`, je Admin API und Token-Endpunkt). Ein Integrationsfall in
      `make integration-test-open-iam-connector-keycloak` belegt das vorausgesetzte Verhalten nach (3): an einem Realm,
      dessen Name kodiert werden muss, das einmalige Dekodieren über Admin API und Token-Endpunkt, und an einem nicht
      geführten Namen aus 255 Codepunkten außerhalb der BMP den Ausgang `TARGET_DEFINITION_MISSING`.
      Jeder neue Fall trägt das Tag der festgelegten Stelle und wird unter einer je Fall benannten Mutation rot;
      `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit vor.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: `docs/user/ziele-und-quellen.md` und `docs/user/betrieb-rechte-im-ziel.md` nennen die Form des
      Realms und die Reaktion nach Teil A Nr. 3.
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
| `spec/specification.md` (`SPEC-220` Nr. 1 a), Nr. 1 c) mit (1) bis (4), Nr. 6 a) und b); `SPEC-057` Zeile `SEC-16`; `SPEC-156` Zeile `THR-020`; Historie) | update | Teil A: Form des Realms, Vergleich mit `master`, Grenze, vorausgesetztes und gelesenes Verhalten, Reaktion je Ort, Nennung für den Betreiber; Klammern in Nr. 6 a) als Beispiele; Nr. 1 a) und Nr. 6 b) verweisen auf die Vergleichsform |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`KeycloakTarget`: `Call.realm`, `REALM`, KDoc) | update | Teil B: Annahme des Realms nach Teil A Nr. 1; die Grenze im KDoc wird Zusage oder entfällt |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetRealmTest` neu, `TargetTestBase`, `KeycloakTargetVerbotTest`) | update | Fälle je Zelle des Zustandsraums nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), Tag der Stelle aus Teil A, für die Injection-Payloads `SEC-16`; die Basis zeichnet die Pfade des Token-Endpunkts auf; im KDoc des Falls zur Menge der Namen entfällt der Satz über die Form |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` (`KeycloakIntegrationTest`, `KeycloakTestumgebung`, `compose.yaml`, neuer Realm-Import) | update | Spec-Review F-2: zweiter Realm, dessen Name kodiert werden muss, über Admin API und Token-Endpunkt (Z18); nicht geführter Name aus 255 Codepunkten außerhalb der BMP (Z23, Nr. 1 c) (3)) |
| `harness/README.md` (Zeile `make integration-test-open-iam-connector-keycloak`), `harness/sensors/integration-test.md` | update | Die Einheit fährt einen neuen Fall (`AGENTS.md` §4) |
| `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-rechte-im-ziel.md` | update | Form und Reaktion für den Betreiber |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel aus `make gates` und `make integration-test-open-iam-connector-keycloak` (`AGENTS.md` §3.8) |
| `docs/plan/planning/open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md` | update | Reaktion von `checkMapping` nach Teil A Nr. 2 im Träger nachziehen |

### Zustandsraum (Teil B, vor dem ersten Fall)

Stelle aller Zeilen: `SPEC-220` Nr. 1 c), für `master` mit Nr. 1 a), für die Namen der Standard-Rolle Nr. 6 a).
„Abgewiesen“ heißt: `readState` liefert `failure` = dauerhaft `MAPPING_VIOLATION`, `apply` endet `FAILED` mit
demselben, beide ohne Aufruf am Ziel und ohne Token. „Angenommen“ heißt: Der Aufruf von `readState` und von `apply`
geht an `/admin/realms/<Segment>/…`, das Token an `/realms/<Segment>/protocol/openid-connect/token`, beide mit dem
Segment der Spalte.

| Zelle | Name des Realms | Erwartung | Segment |
|---|---|---|---|
| Z1 | `""` | abgewiesen (leer) | — |
| Z2 | `" "`, `"\t\n"`, `U+2003` | abgewiesen (beginnt mit Leerraum nach `Character.isWhitespace`) | — |
| Z3 | `U+00A0` allein | angenommen: kein Leerraum nach `Character.isWhitespace`, auch wenn Kotlin `isBlank()` ihn so nennt; Vergleichsform leer | `%C2%A0` |
| Z4 | je eines der 18 Zeichen `: / ? # @ ! $ & ( ) * + , ; = [ ] \` in `a<Zeichen>b` (die ganze Klasse) | abgewiesen | — |
| Z5 | `.`, `..` | abgewiesen | — |
| Z6 | `...`, `.a` | angenommen (allein `.` und `..` sind ausgeschlossen) | `...`, `.a` |
| Z7 | 255 × `a`; 255 × `U+1D538` (510 UTF-16-Einheiten); 254 × `a` + `U+1D538` | angenommen (genau die Grenze, in Codepunkten) | UTF-8 je Codepunkt |
| Z8 | 256 × `a`; 256 × `U+1D538` | abgewiesen (eins darüber) | — |
| Z9 | `master`, `Master`, `MASTER`, `maſter`, `MAſTER` | abgewiesen (Nr. 1 a), Vergleichsform `master` nach Nr. 1 c) (1)) | — |
| Z10 | `masters`, `xmaster` | angenommen (allein `master`) | unverändert |
| Z11 | `a%2Fb` | angenommen, `%` kodiert | `a%252Fb` |
| Z12 | `Müller` | angenommen | `M%C3%BCller` |
| Z13 | `İzmir` | angenommen; Standard-Rolle unter `default-roles-i̇zmir` und `default-roles-izmir` über `readState` und `apply` nie geliefert, nie zugeordnet, nie entzogen (Nr. 6 a)) | `%C4%B0zmir` |
| Z14 | `KÌ` (Litauisch allein: `ki̇̀`) | angenommen; die Rolle unter dem Namen nach Litauisch wie Z13 | `K%C3%8C` |
| Z15 | `Az09-._~` | angenommen, unkodiert | `Az09-._~` |
| Z16 | `a b`, `a'b` | angenommen, Leerzeichen als `%20` (nicht `+`), `'` als `%27` | `a%20b`, `a%27b` |
| Z17 | kein Eintrag `realm`, leere Liste, `["a", "b"]` | abgewiesen (kein oder mehr als ein Name) | — |
| Z18 | Integrationsfall: Realm `İzmir Ì 100%2F` in Keycloak | `readState` und `apply` über Admin API und Token-Endpunkt gelingen; Keycloak dekodiert das Segment genau einmal (zweimal dekodiert wäre `%2F` ein `/`) | `%C4%B0zmir%20%C3%8C%20100%252F` |
| Z19 | `master ` (Ende), ` kunden` (Anfang), `kunden\t` (Ende) | abgewiesen (Leerraum am Anfang oder Ende nach `Character.isWhitespace`; `master ` hat zudem die Vergleichsform `master`) | — |
| Z20 | `a\uD800b` (hohes), `a\uDC00b` (tiefes Surrogat allein) | abgewiesen (einzelnes Surrogat); ein Paar wie `U+1D538` in Z7 bleibt angenommen | — |
| Z21 | `mästér`, `ｍａｓｔｅｒ` (Vollbreite), `mas` `U+00AD` `ter`, `mas-ter`, `MÄSTER`, `ma` `U+FB06` `er` (Ligatur `st`), `master` in mathematischer Fettschrift (`U+1D426` …) | abgewiesen (Vergleichsform nach (1): NFKD, ohne jedes Zeichen außer `A`–`Z`, `a`–`z`, `0`–`9` und lateinischen Buchstaben, `A`–`Z` klein; lässt sich als `master` lesen) | — |
| Z25 | `maßter`, `masŧer`, `mæster`, `ᴍaster` (`U+1D0D`) | abgewiesen (sechs Zeichen, lateinischer Buchstabe außerhalb von ASCII als Platzhalter an der Stelle) | — |
| Z22 | `Müller` (Vergleichsform `muller`), `masters`, `xmaster`, `Мастер` (kyrillisch, Vergleichsform leer), `maßer` (fünf Zeichen), `ma5ter` (Ziffer an der Stelle) | angenommen (Vergleichsform lässt sich nicht als `master` lesen) | `M%C3%BCller`, unverändert, UTF-8 |
| Z23 | Integrationsfall: nicht geführter Realm aus 255 × `U+1D538` | `readState` endet mit `TARGET_DEFINITION_MISSING`: Keycloak antwortet am Token-Endpunkt mit 404 auf eine Anfragezeile mit 3060 Zeichen im Segment (Nr. 1 c) (3)); 400 ergäbe `CREDENTIALS_INVALID`, 414 `OPERATION_REJECTED` | 255 × `%F0%9D%94%B8` |
| Z24 | Injection-Payloads `a%2Fb`, `%2e%2e`, `a'b"--`; `x/../master`, `a?b#c` | die ersten drei angenommen, allein prozentkodiert im Segment, die Aufrufe allein Suche und Anlage darunter; die letzten zwei abgewiesen ohne Aufruf (`SEC-16` für den Namen des Realms) | `a%252Fb`, `%252e%252e`, `a%27b%22--` |

Nicht im Zustandsraum: `checkMapping` (Träger slice-247) und `listAccounts` (der Connector führt die Operation nicht).
Nicht im Zustandsraum: die Grenze (2) — eine Gleichsetzung durch die Kollation über die Vergleichsform hinaus erkennt
der Connector nicht, kein Fall kann sie belegen —, und der gelesene Stand (4), den kein Fall belegt.
Die Kleinschreibung in (1) betrifft allein `A`–`Z`; ein Buchstabe außerhalb von ASCII ist an jeder Stelle Platzhalter,
seine Kleinschreibung ändert das Ergebnis nicht. Ihre Mutation (auch die mit Sprache) ist für die Lesung als `master`
äquivalent, außer der, die `A`–`Z` nicht kleinschreibt.

Fälle: `KeycloakTargetRealmTest` (Z1 bis Z17, Z19 bis Z22, Z24, Z25), `KeycloakIntegrationTest` „ein Realm, dessen Name
kodiert werden muss, wird ueber Admin API und Token-Endpunkt erreicht“ (Z18) und „ein nicht gefuehrter Realm aus 255
Codepunkten ausserhalb der BMP endet mit TARGET_DEFINITION_MISSING“ (Z23).

### Mutationen (je Teil der Bedingung, Wegwerfkopie des Commits `5fe009bba`)

Getragen in `KeycloakTarget.realmName` und `KeycloakTarget.pathSegment`, die Namen der Standard-Rolle in
`UserGrants.standardRoleNames`. Rot heißt: der genannte Fall von `KeycloakTargetRealmTest` scheitert.

| Mutation | Roter Fall |
|---|---|
| Leerraum-Prüfung entfällt | „ein leerer Name und einer allein aus Leerraum …“ |
| Leerraum nach Kotlin `isBlank()` statt `Character.isWhitespace` | „ein Name allein aus einem Zeichen, das die JVM nicht als Leerraum führt …“ |
| Grenze `>` → `>=` | „die Grenze des Namens liegt bei 255 Codepunkten …“ |
| Codepunkte → `length` (UTF-16-Einheiten) | „die Grenze des Namens liegt bei 255 Codepunkten …“ |
| Prüfung der reservierten Zeichen entfällt; ohne `\`; ohne `:` | „ein Name mit einem reservierten Zeichen …, je Zeichen“ (je) |
| Vergleich mit `.` entfällt; mit `..` entfällt | „die Namen Punkt und zwei Punkte …“ (je) |
| Vergleich mit `master` entfällt; mit Groß-/Kleinschreibung; über `lowercase()` (`maſter`) | „master wird Zeichen fuer Zeichen …“ (je) |
| `singleOrNull` → `firstOrNull` | „eine Abbildung ohne oder mit mehr als einem Namen …“ |
| Kodierung durch `URLEncoder`; ohne `~` unkodiert; `%` unkodiert | „der Name steht in Admin API und Token-Endpunkt …“ (je) |
| Hex-Ziffern klein | „der Name steht …“, „… 255 Codepunkten …“, „… JVM nicht als Leerraum …“, beide Fälle der Standard-Rolle |
| Token-Endpunkt mit unkodiertem Namen; Admin API mit unkodiertem Namen | „der Name steht …“, „… JVM nicht als Leerraum …“ (je) |
| `standardRoleNames` ohne Türkisch | „fuer einen Realm mit grossem I mit Punkt …“ |
| `standardRoleNames` ohne Litauisch | „fuer einen Realm mit litauischem Sonderfall …“ |
| Integration: Kodierung durch `URLEncoder` (Leerzeichen als `+`) | Z18 rot: Anlage endet mit `TARGET_DEFINITION_MISSING` |

### Mutationen der Nacharbeit (Nr. 1 c) neu, Wegwerfkopie des Commits `4b21265fd`)

Getragen in `KeycloakTarget.realmName`, `KeycloakTarget.comparisonForm` und `KeycloakTarget.readsAsMaster`, die
Standard-Rolle in `UserGrants`. Je Mutation allein
`:open-iam-connector-keycloak:test --tests '*KeycloakTargetRealmTest*'`; die Gegenprobe ohne Mutation ist
grün (16 von 16). „Gesehen“ nennt die Fälle, die rot wurden.

| Mutation | Gesehen rot |
|---|---|
| Prüfung auf Leerraum am Anfang und Ende entfällt (allein leer bleibt) | „ein Name mit Leerraum am Anfang oder Ende …“, „ein leerer Name und einer, der mit Leerraum beginnt …“ |
| allein der Anfang geprüft | „ein Name mit Leerraum am Anfang oder Ende …“ (`kunden\t`) |
| allein das Ende geprüft | „ein Name mit Leerraum am Anfang oder Ende …“ (` kunden`) |
| Prüfung auf ein einzelnes Surrogat entfällt; allein hohe; allein tiefe | „ein Name mit einem einzelnen Surrogat …“ (je) |
| Prüfung über `chars()` statt Codepunkte (jedes Surrogat) | „die Grenze des Namens liegt bei 255 Codepunkten …“ |
| NFKD entfällt; NFD statt NFKD | „ein Name mit der Vergleichsform master …“ (Ligatur `st`, Fettschrift) (je) |
| Filter entfällt (alles bleibt) | „ein Name mit der Vergleichsform master …“, „Gegenproben zur Vergleichsform …“ |
| Filter ohne lateinische Buchstaben außerhalb von ASCII | „lateinische Buchstaben ausserhalb von ASCII stehen fuer einen Buchstaben von master“ |
| Filter behält jeden Buchstaben (ohne Bedingung LATIN) | „Gegenproben zur Vergleichsform …“ (`Мастер`) |
| Filter vor NFKD | „ein Name mit der Vergleichsform master …“ |
| Kleinschreibung von `A`–`Z` entfällt | „ein Name mit der Vergleichsform master …“, „master wird ueber die Vergleichsform …“ |
| Platzhalter entfällt (jede Stelle allein der Buchstabe von `master`) | „lateinische Buchstaben ausserhalb von ASCII …“ |
| Platzhalter auch für ASCII (jeder Buchstabe) | „Gegenproben …“, „ein Name mit Leerraum am Anfang oder Ende …“ (`kun den`), „der Name steht in Admin API …“ |
| Längenprüfung entfällt (Vergleich über `zip`) | „Gegenproben …“, „master wird …“, „… JVM nicht als Leerraum …“, „die Namen Punkt und zwei Punkte …“ |
| Länge `>= 6` statt `== 6` | „Gegenproben …“, „master wird …“ (`masters`) |
| Vergleich mit `master` entfällt | „ein Name mit der Vergleichsform master …“, „lateinische Buchstaben …“, „master wird …“ |
| Kleinschreibung mit Sprache | nicht gefahren: Der Code schreibt allein `A`–`Z` klein, ohne Sprache; äquivalent nach dem Zustandsraum |
| Codepunkte → `length` (UTF-16-Einheiten) | „die Grenze des Namens liegt bei 255 Codepunkten …“; im Integrationsfall Z23 benannt, nicht gefahren: der Name aus 255 × `U+1D538` hat 510 Einheiten, der Connector weist ihn mit `MAPPING_VIOLATION` vor jeder Anfrage ab |
| Verlangte Standard-Rolle allein nach Türkisch erkannt (V-4) | „fuer einen Realm mit grossem I mit Punkt …“, „fuer einen Realm mit litauischem Sonderfall …“ |
| `pathSegment` lässt `%` unkodiert | „der Name steht in Admin API …“, „Injection-Payloads im Namen des Realms …“ |
| Prüfung der reservierten Zeichen entfällt | „ein Name mit einem reservierten Zeichen …“, „Injection-Payloads im Namen des Realms …“ |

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
  `integration-open-iam-connector-keycloak-jdk21`; dann fährt die Closure `make integration-test` — **Ausgang:**
  entfallen als offenes Risiko. Die Bedingung trat ein: Teil A nimmt weitere Realms an, und die Einheit hat die Fälle
  Z18 und Z23 neu. Die Folge ist im Slice erledigt: `make integration-test-open-iam-connector-keycloak` mit `PASS`
  (8 von 8), Stempel in `e3512c4d6`; `make stempel-check` nennt laut Verifikation (Nachschau) keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel, also übernimmt `make integration-test` den Stempel der Einheit.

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

**Belege.** Teil A: Festlegung in `699776e75` und `c543b1e23`,
[Spec-Review](../../../reviews/2026-12-18-slice-549-spec.md) in `d05cf4d69` (F-1 bis F-3 MEDIUM, F-4 und F-5 INFO;
nicht blockierend) mit Nachschau in `dc3e238c4`, gemergt auf `main` in `6a611c1e1` vor dem ersten Fall
(`5fe009bba`). Teil B: Plan mit Zustandsraum in `01630e943`, Fälle, Code, Integration und Doku in `5fe009bba`,
Stempel und Matrix in `e70cf59e7`.
[Code-Review](../../../reviews/2026-12-18-slice-549-code.md) in `35f2fc8a7` (F-1, F-2 LOW, I-1 bis I-3 INFO; nicht
blockierend). [Verifikation](../../../reviews/2026-12-18-slice-549-verifikation.md) in `704c9a67a` (V-1, V-2, V-4 LOW,
V-3, V-5, V-6 INFO). Nacharbeit: Festlegungen des Architects in `598539c81` und `f09fa33b6` (Vergleichsform nach
`SPEC-220` Nr. 1 c) (1) mit lateinischen Platzhaltern, Grenze (2), belegtes Verhalten (3), gelesener Stand (4),
`THR-020`) mit Spec-Nachschau in `9a13c57e0` (N-1 MEDIUM, N-2 LOW, N-3 INFO); Plan, Code und Fälle in `dd83e3c07`,
`0c1898ae8`, `836eca3fc`, `4b21265fd`; Stempel, Matrix und gesehene Mutationen in `e3512c4d6`. Nachschau der
Verifikation in `4238f55e0`: alle Befunde der Vorrunden geschlossen, Festlegung `f09fa33b6` richtig, merge-bereit;
neu V-7, V-8 LOW, V-9, V-10 INFO.

**Operator-Entscheidung vom 2026-12-18.** Die Abweisung echter Realms, deren Vergleichsform sich als `master` lesen
lässt, etwa `mas-ter` oder `mæster`, ist gebilligt; `SPEC-220` Nr. 1 c) (1) nennt sie ausdrücklich, und
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) sagt keinen solchen Namen zu
(Spec-Review, Nachschau des Spec-Commits `598539c81`).

**Gates und Stempel.** `make gates` ist auf `e3512c4d6` grün; die Verifikation bestätigt den Gate-Nachweis an diesem
Commit in einer Wegwerfkopie (`working-tree-hash.sh` gleich `gates-passed.diffsha`). `4238f55e0` und diese Notiz
ändern allein Dokumente. `make integration-test-open-iam-connector-keycloak` mit `PASS` (8 von 8), Stempel in
`e3512c4d6`. `make stempel-check` nennt laut Verifikation keine Integrations- oder Generator-Einheit ohne gültigen
Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `make spec-abdeckung` ohne Befund,
Matrix bytegleich mit der eingecheckten. Den Stand nach dieser Notiz hält `make gates` vor dem Merge.

**E2E.** Ausgang der Pflicht nach `SPEC-542` Anm. 10 Nr. 7: kein Auslöser. `git diff --name-only dc3e238c4..e3512c4d6`
nennt keine Datei unter `referenzanwendung/`, nicht den Rahmen nach `SPEC-513` Anm. 6 Satz 3 und kein Skript eines
E2E-Targets; `stempel/test-referenzanwendung-*` liegt unter `stempel/` (Code-Review I-2, Verifikation und Nachschau).
Diese Notiz fügt keinen hinzu. Kein E2E-Target läuft an dieser Closure
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), solange der Zweig bis zum Merge
keinen Auslöser aufnimmt.

**Im Slice geschlossen.** V-8: `docs/user/betrieb-rechte-im-ziel.md` (Schritt 3, Absatz zum Selbsttest, Fehlerbild
`INSUFFICIENT_RIGHTS`, Grenze „Selbsttest“) und `docs/user/ziele-und-quellen.md` (Fehlerbild `INSUFFICIENT_RIGHTS`,
„bei gescheitertem Selbsttest“) nennen den Selbsttest als vorgesehen und vom Keycloak-Connector noch nicht geführt;
der Betreiber prüft die vier Rollen bis dahin selbst. Die Doku nennt keine Kennung eines Slice. V-9: Zeile
`spec/specification.md` der Datei-Tabelle in §3 nennt die berührten Stellen.

**Benannte Grenzen mit Träger.**

- V-7: Den Selbsttest nach `SPEC-220` Nr. 9 führt der Keycloak-Connector nicht; die Grenze (2) und `THR-020` stützen
  die Begrenzung der Wirkung auf ihn, am Code trägt heute allein, dass die Zugangsdaten des Connectors im
  Verwaltungs-Realm nicht gelten. Träger
  [slice-551](../in-progress/slice-551-selbsttest-des-keycloak-connectors-bauen.md) (Bedrohung in §1, Fälle je Zelle,
  Integrationsfall). Für `listAccounts` nennt
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) den Selbsttest, für
  `KC-E2E-007` (g) [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
- V-10 (an den Architect): Der Satz „so adressiert jeder Aufruf allein diesen Realm“ in Nr. 1 c) ist unter einer
  Kollation nach (1) zu eng. Träger [slice-551](../in-progress/slice-551-selbsttest-des-keycloak-connectors-bauen.md)
  Teil A
  Nr. 1.
- Klasse „Betreiber-Doku beschreibt Verhalten eines offenen Trägers“ (V-5, V-8): `checkMapping` (Vorlegen und
  Freigeben mit `CONNECTOR_CONFIGURATION_INVALID`, auch für Vergleichsform, Surrogat und Leerraum) trägt
  [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md), dessen DoD die Regel nennt; die Seiten
  der Suche über die erste hinaus trägt
  [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md). Für Attribute der
  Abbildung, Löschen und Konten von Programmen über das Verbot der Anlage hinaus fand diese Closure keinen Träger in
  `open/` oder `next/`; das Lesen beider Dokumente gegen diese Teile der Grenze trägt
  [slice-551](../in-progress/slice-551-selbsttest-des-keycloak-connectors-bauen.md) (DoD, Doku-Update).

**Ohne Handlung.** Spec-Review F-4 und F-5 (INFO): Frage (1) ohne Weg aus dem Segment, Lesarten L1 bis L3 getragen.
Code-Review I-2 (INFO): E2E-Auslöser, oben. V-6 (INFO): `SEC-16` trägt seit der Nacharbeit ein Fall
(„Injection-Payloads im Namen des Realms …“), die Matrix führt ihn.

- **Was hat funktioniert:** Die Reihenfolge „Teil A mit Spec-Review auf `main`, dann Zustandsraum, dann Code“ hielt
  auch in der Nacharbeit: Jede neue Abweisung (Leerraum am Rand, einzelnes Surrogat, Vergleichsform, Platzhalter) kam
  als Festlegung mit Nachschau vor dem Code, und Z19 bis Z25 standen vor ihren Fällen. Das Orakel der Verifikation,
  unabhängig vom Code nach dem Wortlaut gerechnet, stimmte mit jeder Zelle.
- **Was ging anders als geplant:** Die Form `[A-Za-z0-9._-]{1,255}` aus §1 wurde nicht Vertrag; Teil A nahm jeden
  Namen außerhalb einer Ausschlussliste an, und die Frage nach `master` wurde zur Frage nach der Kollation der
  Datenbank von Keycloak. Das brauchte zwei weitere Festlegungen, eine Spec-Nachschau und eine Nachschau der
  Verifikation. Die Begrenzung der Wirkung in (2) stützt sich auf den Selbsttest, den der Connector nicht führt; das
  fiel erst in der Nachschau der Verifikation auf, nicht im Spec-Review der Festlegung.
- **Steering-Loop-Eintrag:**
  - *Benannte Lücke mit Träger:* Der Selbsttest nach `SPEC-220` Nr. 9, den
    [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) zusagt und auf den
    `SPEC-220` Nr. 1 c) (2) und `THR-020` die Begrenzung einer Wirkung im Verwaltungs-Realm stützen, ist nicht gebaut,
    und die Betreiber-Doku beschrieb ihn als vorhanden. Träger
    [slice-551](../in-progress/slice-551-selbsttest-des-keycloak-connectors-bauen.md); Register
    `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.
  - *Gezählt, an die Wellen-Closure:* `BEO-ALL/folgestelle-der-zusage-nicht-benannt` erreicht mit diesem Slice 3×
    (slice-129, slice-328, slice-549): Eine Festlegung erweitert eine Regel, und Nachbarstellen, die dasselbe sagen,
    bleiben in alter Form. Der Lese-Schritt gehört in die Closure von [wave-004-kern](../wave-004-kern.md).
  - *Gezählt, keine neue Regel:* `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` steht bei 2×.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-549.md` angelegt in
  `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` (Spec-Review F-2, N-1, V-2; 2×),
  `BEO-ALL/folgestelle-der-zusage-nicht-benannt` (N-2; 3×), `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (V-5, V-7, V-8;
  9×), `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (Spec-Review F-3; 8×),
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (I-1/N-1, V-5/V-8, V-3/V-9; 22×),
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (Spec-Review F-1, I-1; 24×),
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-3, V-9; 38×), `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (V-4;
  39×) und `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Code-Review F-1, F-2, V-1; 43×). Kein neues Verzeichnis:
  Jede Klasse dieses Slice hat eine vorhandene Kennung. Mit diesem Slice genau 3×:
  `BEO-ALL/folgestelle-der-zusage-nicht-benannt`. Ohne Eintrag: Spec-Review F-4, F-5, Code-Review I-2, V-6, V-10.
- **Folge-Slices:** [slice-551](../in-progress/slice-551-selbsttest-des-keycloak-connectors-bauen.md) (Selbsttest des
  Keycloak-Connectors bauen) — ist eine Datei in `open/`, eingetragen in [wave-004-kern](../wave-004-kern.md) mit
  Abhängigkeit. Getragen von bestehenden Slices, je mit dem Satz im Plan:
  [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md) (`checkMapping`),
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (`listAccounts` mit
  Selbsttest), [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) (Seiten
  der Suche) und [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)
  (`KC-E2E-007` (g)).
- **Risiken aus §6:** Das eine Risiko ist entfallen mit Grund — in §6.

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
