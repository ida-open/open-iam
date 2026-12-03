# Slice slice-056: SecretProvider: alle Arten und Anbindung in der Komposition

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Scope);
[ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md),
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md).

**Berührte Spec-Stellen:** `SPEC-095` · `SPEC-141` · `SPEC-187`

**Verantwortlich:** w3 (Zweig slice-056)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SecretValue` führt die vier Arten nach `SPEC-095` f), und die Basiskomposition nimmt einen `SecretProvider`
an, sodass eine Referenz ohne angebundenen Port die Initialisierung mit `PORT_NOT_CONFIGURED` abbricht (`SPEC-095` f)
(2)).

Löst [CO-007](../../carveouts/CO-007-secretprovider-ohne-arten-und-anbindung.md) auf. Befunde: Review von `slice-041`
F-6 (`SecretValue`) und F-8 (`SecretProvider`), Closure von `slice-041` Liste Nr. 5.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Verwahrung und Rotation der Secrets — `SPEC-095` f) legt sie nicht fest; woher der Provider im Betrieb kommt,
  entscheidet [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 (Dateien des Betriebs), dieser Slice
  folgt ihr.
- Verbindungen der Installation nach `SPEC-267` Nr. 1 und gegenseitige Authentisierung mit `KEY_AND_CERTIFICATE_CHAIN` —
  ihre Adapter bauen `wave-003-persistenz` und `wave-006-adapter`; hier entsteht allein die Art.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `SecretValue` führt `PASSWORD`, `BEARER_TOKEN`, `CLIENT_CREDENTIALS` und `KEY_AND_CERTIFICATE_CHAIN`; keine
      Textform nennt einen Wert (`SPEC-095` f) (3)); Fall je Art.
- [ ] Die Basiskomposition nimmt den `SecretProvider` an und reicht ihn an die Connectoren; nennt die Konfiguration eine
      Referenz und ist kein Provider angebunden, endet die Initialisierung mit `PORT_NOT_CONFIGURED`; Fall rot unter
      Mutation. Der Provider der Referenzanwendung liest nach [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)
      Nr. 9 aus Dateien des Betriebs.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` (`Secrets.kt`) | update | vier Arten von `SecretValue` (`SPEC-095` f)); Textform ohne Wert (`SPEC-095` f) (3)); KDoc des Ports nennt nicht mehr „einzige Art“ |
| `blf-api` (`Errors.kt`) | update | `ErrorCode.PORT_NOT_CONFIGURED` (`SPEC-120`); die Menge nennt, was die Umsetzung liefert |
| Referenzanwendung (`DateiSecretProvider.kt`) | neu | Provider aus Dateien des Betriebs (`SPEC-187` Nr. 13 a) bis d)): ein JSON-Objekt je Art, nur ein vollständiger Wert, Meldung ohne Inhalt, Lesen bei jedem `resolve` |
| Referenzanwendung (`ZielKonfiguration.kt`) | neu | Zielkonfiguration nennt ihre Referenzen und baut die Bindung samt Connector aus dem Provider der Komposition |
| Basiskomposition der Referenzanwendung (`Basiskomposition.kt`) | update | Parameter `secrets`; `targets` ist eine Liste von `ZielKonfiguration`; ohne Provider und mit einer Referenz endet der Bau mit `PORT_NOT_CONFIGURED` vor dem ersten Zugriff auf die Datenhaltung; `keycloak(...)` liefert eine `ZielKonfiguration` und baut `KeycloakTarget` mit dem Provider der Komposition; `targetBindings` führt die gebundenen Ziele |
| `open-iam-connector-keycloak` | unverändert | Er nimmt den Provider im Konstruktor an; die Komposition baut ihn, kein Diff am Modul |
| Durchstich-Tests (`KeycloakDurchstichTest`, `GanzerWegTest`, `ProzessTest`) | update | Provider aus der Komposition: die Tests bauen weder `SecretProvider` noch `KeycloakTarget`; der Wert erreicht den Provider als Datei des Laufs |
| `tools/repo/durchstich-keycloak.sh`, `tools/repo/gradle.sh`, `referenzanwendung/build.gradle.kts` | update | das Skript legt je Lauf die Datei mit `clientId` und `clientSecret` im Verzeichnis des Laufs ab (`SPEC-187` Nr. 13 e)), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 d)); der Pfad erreicht den Test als Eigenschaft `openiam.keycloak.secretFile` |
| Tests (`SecretValueTest`, `DateiSecretProviderTest`, `TestZertifikate`, `BasiskompositionTest`) | neu / update | Fälle je Zusage, siehe unten; `TestZertifikate` erzeugt Schlüssel und Zertifikate je Lauf mit `keytool` der JDK |
| `stempel/` | update | allein aus dem Lauf der Einheiten (`AGENTS.md` §3.8), eigener Commit |
| `harness/README.md` §Sensors | update | die Zeilen von `make durchstich-keycloak` und `make durchstich-ganzer-weg` tragen die Bindung an [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) |
| `docs/developer/bauen-und-testen.md` | update | Quelle der Zugangsdaten der Durchstiche: Datei des Laufs; `PORT_NOT_CONFIGURED` ohne Provider |

Gelesen wurden (kein Diff): `SPEC-120` (Zeile `PORT_NOT_CONFIGURED`, auch „in der Referenzanwendung eine `SecretRef`
ohne Pfad“), `SPEC-141` Nr. 1, [ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md),
[CO-007](../../carveouts/CO-007-secretprovider-ohne-arten-und-anbindung.md), `KeycloakTarget.kt` (nimmt den Provider im
Konstruktor; `resolve` ruft allein `fetchToken`), `JsonReader` in `blf-model` (liest die Datei; doppelter Schlüssel und
Text nach dem Wert sind Fehler).

Ansatz:

- Vor dem ersten Code hält der Plan die DoD gegen „benannt statt gebaut“ (§1: Verwahrung, Rotation hinter dem Port,
  Verbindungen nach `SPEC-267` Nr. 1, gegenseitige Authentisierung) und die Negative-Kriterien des Bezugs
  ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung)): kein Wert in Konfiguration, Log, Meldung oder
  Textform. Dafür gibt es je einen Fall unten; was dort keinen Träger hat, steht in „Benannt statt gebaut“.
- `SecretValue`: `Password(password)`, `BearerToken(token)`, `ClientCredentials(clientId, clientSecret)`,
  `KeyAndCertificateChain(privateKey: PrivateKey, certificateChain: List<X509Certificate>)`; keine ist eine
  `data class`, jede `toString` nennt die Art und nie einen Wert (bei `ClientCredentials` die `clientId`, wie bisher).
- `DateiSecretProvider(files: Map<SecretRef, SecretFile>)` mit `SecretFile(path, kind)`: Der Betrieb nennt Pfad und Art
  je Referenz. `resolve` liest die Datei bei jedem Aufruf als UTF-8 (strikt) mit `JsonReader` und verlangt genau die
  Schlüssel der Art, jeder Wert eine nicht leere Zeichenkette, und bei `KEY_AND_CERTIFICATE_CHAIN` PEM: ein Block
  `PRIVATE KEY` (PKCS #8), mindestens ein Block `CERTIFICATE`, kein Text außerhalb der Blöcke. Jede Abweichung ist eine
  `SecretUnavailable` mit Referenz und Pfad, ohne Ursache.
- `Basiskomposition.binden(targets, secrets)` (Companion, ohne Datenbank prüfbar): Nennt eine Konfiguration eine
  Referenz und ist `secrets` null, oder kennt ein `DateiSecretProvider` die Referenz nicht (kein Pfad), wirft sie
  `BlfException(PORT_NOT_CONFIGURED)` mit Referenz in der Meldung; sonst reicht sie den Provider an
  `ZielKonfiguration.bind`.
  Der Aufruf steht vor dem Vorrat der Verbindungen.

### Fälle je Zusage (jeder wird unter dem Bruch rot)

| Zusage | Fall | Weitergabe, die er beobachtet |
|---|---|---|
| vier Arten, Textform ohne Wert (`SPEC-095` f) (3)) | `SecretValueTest`: je Art ein Wert mit eindeutigem Testwert; `toString` nennt die Art und keinen Teil des Werts (bei dem Schlüssel weder Encoding noch `PrivateKey.toString()`) | — |
| Datei je Art (`SPEC-187` Nr. 13 a)) | `DateiSecretProviderTest`: je Art eine gültige Datei ergibt den Wert mit allen Feldern (Schlüssel und Kette aus einem Lauf von `keytool`, Kette mit zwei Zertifikaten, das eigene zuerst); Leerraum und `\r\n` um das Objekt zählen nicht zum Wert | Art aus `SecretFile.kind` bis zur Auswahl der Schlüssel |
| nur ein vollständiger Wert (b)) | `DateiSecretProviderTest`: leere, abgeschnittene, nicht lesbare (fehlende) Datei, Nicht-UTF-8, Text nach dem Objekt, Feld fehlt, Feld leer, Feld kein Text, zusätzlicher Schlüssel, doppelter Schlüssel, falsche Art der Schlüssel, PEM ohne Block, Text außerhalb der Blöcke, Schlüssel kein PKCS #8, Kette ohne Zertifikat: je `SecretUnavailable` | — |
| Meldung ohne Inhalt (c)) | `DateiSecretProviderTest`: Meldung und Ursachenkette jedes obigen Falls nennen Referenz und Pfad, enthalten keinen Teil des Dateiinhalts; keine Ursache | — |
| Rotation (d)) | `DateiSecretProviderTest`: Datei zwischen zwei `resolve` per Umbenennen getauscht, der zweite Aufruf liefert den neuen Wert | — |
| Referenz ohne Pfad (`SPEC-187` Nr. 13) | `BasiskompositionTest`: Provider ohne Pfad zu `KEYCLOAK_SECRET`, Bau endet mit `PORT_NOT_CONFIGURED`, `connections` nie aufgerufen | — |
| kein Provider, Referenz genannt (`SPEC-095` f) (2)) | `BasiskompositionTest`: `Basiskomposition(connections, targets = keycloak(...))` ohne `secrets` endet mit `BlfException(PORT_NOT_CONFIGURED)`; die Quelle der Verbindungen wird nie aufgerufen (kein Zugriff auf die Datenhaltung); Gegenprobe: Konfiguration ohne Referenz und ohne Provider baut | `secretRefs` der Konfiguration |
| Komposition reicht den Provider an den Connector | `BasiskompositionTest`: eine `ZielKonfiguration`, die den erhaltenen Provider festhält; `binden` übergibt genau die Instanz der Komposition | Provider der Komposition bis `ZielKonfiguration.bind` |
| Durchstiche nehmen den Provider aus der Komposition | `KeycloakDurchstichTest`, `GanzerWegTest`: `Basiskomposition(secrets = DateiSecretProvider(Datei des Laufs))`, Token in Keycloak mit den Werten aus der Datei | Wert aus der Datei des Skripts bis `fetchToken` |

### Mutationen (je Zusage mindestens eine; Lauf in einer Wegwerfkopie des committeten Stands)

Jede Mutation lief allein in einer Wegwerfkopie des committeten Stands (eigener Arbeitsbaum, `make test`), eine je Lauf,
danach verworfen. „Rot“ zählt die verschiedenen roten Fälle.

| Nr. | Mutation (Stelle) | Zusage | Rot |
|---|---|---|---|
| M0 | keine (Kontrolle der Kopie) | — | 0; `make test` grün in der Wegwerfkopie |
| M1 | `Password.toString` nennt das Passwort | Textform ohne Wert | 1: `SecretValueTest` (PASSWORD) |
| M2 | `BearerToken.toString` nennt das Token | Textform ohne Wert | 1: `SecretValueTest` (BEARER_TOKEN) |
| M3 | `ClientCredentials.toString` nennt `clientSecret` | Textform ohne Wert | 1: `SecretValueTest` (CLIENT_CREDENTIALS) |
| M4 | `KeyAndCertificateChain.toString` nennt den Schlüssel | Textform ohne Wert | 1: `SecretValueTest` (KEY_AND_CERTIFICATE_CHAIN) |
| M5 | `resolve` merkt sich den ersten Wert | Rotation ab dem nächsten `resolve` | 1: `DateiSecretProviderTest` (Tausch) |
| M6 | Feld mit leerer Zeichenkette angenommen | nur ein vollständiger Wert | 1: `DateiSecretProviderTest` (Abweichungen je Art) |
| M7 | zusätzlicher Schlüssel angenommen | genau die Schlüssel der Art | 1: `DateiSecretProviderTest` (Abweichungen je Art) |
| M8 | Grenze `MAX_BYTES` entfernt | Grenze der Dateigröße | 1: `DateiSecretProviderTest` (Abweichungen je Art, zu groß) |
| M9 | Meldung hängt den Dateiinhalt an | Meldung ohne Inhalt | 2: `DateiSecretProviderTest` (Abweichungen je Art; Art KEY_AND_CERTIFICATE_CHAIN) |
| M10 | Datei lenient als UTF-8 gelesen | strikt UTF-8 | 1: `DateiSecretProviderTest` (nicht UTF-8) |
| M11 | Text außerhalb der PEM-Blöcke angenommen | kein Text außerhalb der Blöcke | 1: `DateiSecretProviderTest` (Art KEY_AND_CERTIFICATE_CHAIN, Mängel) |
| M12 | Kette umgekehrt | das eigene Zertifikat zuerst | 1: `DateiSecretProviderTest` (Art KEY_AND_CERTIFICATE_CHAIN) |
| M13 | Kette ohne Zertifikat angenommen | mindestens ein Zertifikat | 1: `DateiSecretProviderTest` (Art KEY_AND_CERTIFICATE_CHAIN, Mängel; „Kette nur Leerraum“) |
| M22 | Verfahren `EC` aus der Liste der Schlüssel gestrichen | Schlüssel nach PKCS #8 | 1: `DateiSecretProviderTest` (Art KEY_AND_CERTIFICATE_CHAIN) |
| M23 | `privateKey` und `certificateChain` vertauscht | Zuordnung der Felder | 1: `DateiSecretProviderTest` (Art KEY_AND_CERTIFICATE_CHAIN) |
| M24 | `clientId` und `clientSecret` vertauscht | Zuordnung der Felder | 1: `DateiSecretProviderTest` (Art CLIENT_CREDENTIALS) |
| M14 | `Basiskomposition.binden`: Referenz ohne Provider durchgelassen | `PORT_NOT_CONFIGURED` ohne Provider | 1: `BasiskompositionTest` (ohne Provider) |
| M15 | `targetBindings` nach dem Vorrat der Verbindungen gebunden | vor dem Zugriff auf die Datenhaltung | 2: `BasiskompositionTest` (ohne Provider; ohne Pfad) |
| M16 | `binden` reicht einen anderen Provider als den der Komposition | Weitergabe an den Connector | 1: `BasiskompositionTest` (reicht ihren Provider) |
| M17 | Prüfung der Pfade des `DateiSecretProvider` entfernt | Referenz ohne Pfad | 1: `BasiskompositionTest` (ohne Pfad) |
| M20 | anderer Fehlercode statt `PORT_NOT_CONFIGURED` | Fehlercode | 2: `BasiskompositionTest` (ohne Provider; ohne Pfad) |
| D1 | `keycloak(...)` baut den Connector mit einem Provider, der nichts liefert, statt mit dem der Komposition | Durchstiche nehmen den Provider aus der Komposition | 10 von 13: `KeycloakDurchstichTest` (`make durchstich-keycloak`) |

### Benannt statt gebaut

- Ein Connector, der ein scheiterndes `resolve` als `RETRYABLE` meldet (`SPEC-095` f) (2)): `KeycloakTarget` fängt die
  Ausnahme des Providers nicht; der Port nennt keinen Fehlertyp. Lücke der Spezifikation, siehe §6.
- Die Port-Contract-Fixtures (`SPEC-078`) und `E2E-009` gehören den Adaptern der Wellen (`wave-006-adapter`).
- Prüfung, dass Schlüssel und erstes Zertifikat zusammengehören: `SPEC-187` Nr. 13 a) nennt sie nicht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md` in
`done/`), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) steht mit Nr. 9 auf `Accepted`, die Spezifikation
legt das Format der Datei je Art fest, und `slice-048` liegt in `done/` (beide ändern `KeycloakTarget.kt` und die
Basiskomposition).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Quelle nach
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 verlangt einen eigenen Adapter; der gehört dann in
  einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt den Signaturstand von `SecretValue` anders fest.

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

- [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) wird anders angenommen als mit Nr. 9, sodass die
  Komposition keinen Provider annimmt — **Ausgang:** bei Closure; dann ist DoD Punkt 2 neu zu schneiden.

- **Lücke der Spezifikation (für den Architect):** `SPEC-095` f) (2) verlangt, dass ein scheiterndes `resolve` einen
  Auftrag als `RETRYABLE` enden lässt (nie `TRANSPORT_NOT_SECURED`); der Port nennt keinen Fehlertyp für „`resolve`
  scheitert“, und `KeycloakTarget` fängt die Ausnahme des Providers nicht (`SecretUnavailable` verlässt `readState`
  und `apply` unverändert, nach dem Lesen des Codes; kein Fall hält es). **Ausgang:** bei Closure; Träger offen
  (Spezifikation: Fehlertyp des Ports, danach ein Slice für den Connector).
- **Lücke der Spezifikation (für den Architect):** `SPEC-187` Nr. 13 lässt eine Referenz ohne Pfad die Initialisierung
  mit `PORT_NOT_CONFIGURED` beenden; der Port `SecretProvider` kennt nur `resolve` und keine Frage „kennst du die
  Referenz“. Die Komposition prüft die Pfade allein beim `DateiSecretProvider`; ein anderer Provider wird nicht
  befragt. **Ausgang:** bei Closure; Träger offen.
- **Lücke der Spezifikation:** `SPEC-187` Nr. 13 a) nennt nicht, ob der Schlüssel zum ersten Zertifikat der Kette
  gehört; der Provider prüft es nicht (Grenze im KDoc). **Ausgang:** bei Closure.
- Der Lauf wählte für `KEY_AND_CERTIFICATE_CHAIN` die Typen `PrivateKey` und `X509Certificate` im Port `blf-api`
  (JDK-Typen, kein Fremdbestand); `SPEC-095` f) legt die Signatur nicht fest. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer für den berührten Port.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
