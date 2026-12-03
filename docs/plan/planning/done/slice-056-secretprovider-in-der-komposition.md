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

Löst
[CO-007](../../carveouts/done/CO-007-secretprovider-ohne-arten-und-anbindung.md) auf. Befunde: Review von `slice-041`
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

- [x] `SecretValue` führt `PASSWORD`, `BEARER_TOKEN`, `CLIENT_CREDENTIALS` und `KEY_AND_CERTIFICATE_CHAIN`; keine
      Textform nennt einen Wert (`SPEC-095` f) (3)); Fall je Art.
- [x] Die Basiskomposition nimmt den `SecretProvider` an und reicht ihn an die Connectoren; nennt die Konfiguration eine
      Referenz und ist kein Provider angebunden, endet die Initialisierung mit `PORT_NOT_CONFIGURED`; Fall rot unter
      Mutation. Der Provider der Referenzanwendung liest nach [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)
      Nr. 9 aus Dateien des Betriebs.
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
| `open-iam-provisioning` (`OrderProcessor.kt`) | update | Log (Stufe `WARNING`) mit Klasse der Ausnahme, nie ihrer Meldung, wo der Aufrufer eine Ausnahme des Ziels fängt (Review F-1) |
| `spec/specification.md` | update | `SPEC-095` f) nennt die Signatur der Art `KEY_AND_CERTIFICATE_CHAIN`, `SPEC-187` Nr. 13 a) die ungeprüfte Paarung von Schlüssel und Zertifikat, je mit Historie-Zeile |
| `blf-api` (`Secrets.kt`) | update | vier Arten von `SecretValue` (`SPEC-095` f)); Textform ohne Wert (`SPEC-095` f) (3)); KDoc des Ports nennt nicht mehr „einzige Art“ |
| `blf-api` (`Errors.kt`) | update | `ErrorCode.PORT_NOT_CONFIGURED` (`SPEC-120`); die Menge nennt, was die Umsetzung liefert |
| Referenzanwendung (`DateiSecretProvider.kt`) | neu | Provider aus Dateien des Betriebs (`SPEC-187` Nr. 13 a) bis d)): ein JSON-Objekt je Art, nur ein vollständiger Wert (Größe vor dem Lesen, dazu begrenztes Lesen), Meldung ohne Inhalt, Log mit Referenz und Pfad, Lesen bei jedem `resolve` |
| Referenzanwendung (`ZielKonfiguration.kt`) | neu | Zielkonfiguration nennt ihre Referenzen und baut die Bindung samt Connector aus dem Provider der Komposition |
| Basiskomposition der Referenzanwendung (`Basiskomposition.kt`) | update | Parameter `secrets`; `targets` ist eine Liste von `ZielKonfiguration`; ohne Provider und mit einer Referenz endet der Bau mit `PORT_NOT_CONFIGURED` vor dem ersten Zugriff auf die Datenhaltung; `keycloak(...)` liefert eine `ZielKonfiguration` und baut `KeycloakTarget` mit dem Provider der Komposition; `targetBindings` führt die gebundenen Ziele |
| `open-iam-connector-keycloak` | unverändert | Er nimmt den Provider im Konstruktor an; die Komposition baut ihn, kein Diff am Modul |
| Durchstich-Tests (`KeycloakDurchstichTest`, `GanzerWegTest`, `ProzessTest`) | update | Provider aus der Komposition: die Tests bauen weder `SecretProvider` noch `KeycloakTarget`; der Wert erreicht den Provider als Datei des Laufs |
| `tools/repo/durchstich-keycloak.sh`, `tools/repo/gradle.sh`, `referenzanwendung/build.gradle.kts` | update | das Skript legt je Lauf die Datei mit `clientId` und `clientSecret` im Verzeichnis des Laufs ab (`SPEC-187` Nr. 13 e)), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 d)); der Pfad erreicht den Test als Eigenschaft `openiam.keycloak.secretFile` |
| Tests (`SecretValueTest`, `DateiSecretProviderTest`, `TestZertifikate`, `BasiskompositionTest`, `ProviderAusfallTest`, Double `RecordingLogger`) | neu / update | Fälle je Zusage, siehe unten; `TestZertifikate` erzeugt Schlüssel und Zertifikate je Lauf mit `keytool` der JDK |
| `stempel/` | update | allein aus dem Lauf der Einheiten (`AGENTS.md` §3.8), eigener Commit |
| `harness/README.md` §Sensors | update | die Zeilen von `make durchstich-keycloak` und `make durchstich-ganzer-weg` tragen die Bindung an [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) |
| `docs/developer/bauen-und-testen.md` | update | Quelle der Zugangsdaten der Durchstiche: Datei des Laufs; `PORT_NOT_CONFIGURED` ohne Provider |

Gelesen wurden (kein Diff): `SPEC-120` (Zeile `PORT_NOT_CONFIGURED`, auch „in der Referenzanwendung eine `SecretRef`
ohne Pfad“), `SPEC-141` Nr. 1, `SPEC-293` (Voreinstellung `REQUIRE` des Rückrufs; der Default von `RevocationCheck` und
`KeycloakTarget` ist `REQUIRE`), [ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md),
[CO-007](../../carveouts/done/CO-007-secretprovider-ohne-arten-und-anbindung.md),
`KeycloakTarget.kt` (nimmt den Provider im
Konstruktor; `resolve` ruft allein `fetchToken`), `JsonReader` in `blf-model` (liest die Datei; doppelter Schlüssel und
Text nach dem Wert sind Fehler).

Ansatz:

- Vor dem ersten Code hält der Plan die DoD gegen „benannt statt gebaut“ (§1: Verwahrung, Rotation hinter dem Port,
  Verbindungen nach `SPEC-267` Nr. 1, gegenseitige Authentisierung) und die Negative-Kriterien des Bezugs
  ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung)): kein Wert in Konfiguration, Log, Meldung oder
  Textform. Dafür gibt es je einen Fall unten; was dort keinen Träger hat, steht in „Benannt statt gebaut“.
- `SecretValue`: `Password(password)`, `BearerToken(token)`, `ClientCredentials(clientId, clientSecret)`,
  `KeyAndCertificateChain(privateKey: PrivateKey, certificateChain: List<X509Certificate>)`; keine ist eine
  `data class`, jede `toString` nennt die Art und nie einen Wert, auch keine `clientId` (Entscheid: sie gehört zu den
  Zugangsdaten eines Clients).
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
| Datei je Art, Negativfälle je Art (Review F-4) | `DateiSecretProviderTest`: `BEARER_TOKEN` mit Negativfällen, „Feld kein Text“ allein mit dem falschen Typ, ein RSA-Schlüssel neben EC | Verfahren der Schlüsselliste |
| Datei einer Referenz nie für eine andere (F-3) | `DateiSecretProviderTest`: zwei Referenzen mit zwei Dateien, eine dritte ohne Pfad liefert nichts | `files[ref]` |
| Größe der Datei (F-9) | `DateiSecretProviderTest`: genau `MAX_BYTES` gelesen, ein Byte mehr nicht; ein Pfad auf `/dev/zero` endet ohne Wert | begrenztes Lesen |
| Log ohne Inhalt | `DateiSecretProviderTest`: das Log nennt Referenz und Pfad, keinen Inhalt; `ProviderAusfallTest`: das Log des Aufrufers nennt die Klasse der Ausnahme, nie ihre Meldung | — |
| Provider scheitert: `RETRYABLE` bzw. `OUTCOME_UNKNOWN` (F-1, `SPEC-095` f) (2)) | `ProviderAusfallTest`: Ausnahme in `readState`, in `apply` vor dem ersten schreibenden Aufruf und nach einem gesendeten: `RETRYABLE` ohne Schreiben, bzw. `RECONCILING` mit unbekanntem Ausgang | Fang in `OrderProcessor.read` und `execute` |
| Rückruf des Ziels (F-2, `SPEC-293`) | `BasiskompositionTest`: ohne Angabe `REQUIRE`, mit `OFF` am Aufruf `OFF` am Connector | `revocation` bis `KeycloakTarget` |
| Weitergaben der Zielkonfiguration (F-5) | `BasiskompositionTest`: `mit` trägt `secretRefs`; `keycloak(secret = …)` nennt die Referenz in Konfiguration und Bindung | `secretRefs`, `access` |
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
| M3b | `ClientCredentials.toString` nennt die `clientId` | Textform ohne Wert, auch keine `clientId` | 1: `SecretValueTest` (CLIENT_CREDENTIALS) |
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
| M14 | `Basiskomposition.binden`: Referenz ohne Provider durchgelassen | `PORT_NOT_CONFIGURED` ohne Provider | 2: `BasiskompositionTest` (ohne Provider; abgeleitete Konfiguration) |
| M15 | `targetBindings` nach dem Vorrat der Verbindungen gebunden | vor dem Zugriff auf die Datenhaltung | 2: `BasiskompositionTest` (ohne Provider; ohne Pfad) |
| M16 | `binden` reicht einen anderen Provider als den der Komposition | Weitergabe an den Connector | 1: `BasiskompositionTest` (reicht ihren Provider) |
| M17 | Prüfung der Pfade des `DateiSecretProvider` entfernt | Referenz ohne Pfad | 2: `BasiskompositionTest` (ohne Pfad; Referenz in Konfiguration und Bindung) |
| M20 | anderer Fehlercode statt `PORT_NOT_CONFIGURED` | Fehlercode | 3: `BasiskompositionTest` (ohne Provider; ohne Pfad; abgeleitete Konfiguration) |
| P1 | `OrderProcessor.read`: Fang von `Exception` auf `IOException` verengt | Provider scheitert: `RETRYABLE` | 1: `ProviderAusfallTest` (Lesen) |
| P2 | `OrderProcessor.execute`: Fang verengt | Provider scheitert: `RETRYABLE` | 2: `ProviderAusfallTest` (vor dem Schreiben; nach dem Schreiben) |
| P3 | `execute`: nach gesendetem Schreiben `RETRYABLE` statt `OUTCOME_UNKNOWN` | unbekannter Ausgang | 1: `ProviderAusfallTest` (nach dem Schreiben) |
| P4 | `targetThrew` nennt die Meldung der Ausnahme | Log ohne Inhalt | 3: `ProviderAusfallTest` (alle drei Fälle, Log) |
| N17 | `keycloak(...)`: Default `revocation = OFF` | Voreinstellung `REQUIRE` | 1: `BasiskompositionTest` (Rückruf) |
| N19 | `revocation` nicht an `KeycloakTarget` gereicht | Weitergabe des Rückrufs | 1: `BasiskompositionTest` (Rückruf) |
| N21 | `files[ref] ?: files.values.firstOrNull()` | Datei einer Referenz nie für eine andere | 1: `DateiSecretProviderTest` (zwei Referenzen) |
| N8 | `ZielKonfiguration.mit` verliert `secretRefs` | Weitergabe der Referenzen | 1: `BasiskompositionTest` (abgeleitete Konfiguration) |
| N26 | `keycloak(secret = …)` bindet fest `KEYCLOAK_SECRET` | Weitergabe der Referenz | 1: `BasiskompositionTest` (Referenz des Ziels) |
| N2 | Feldtyp: `value?.toString()` statt `as? String` | Wert ist Text | 1: `DateiSecretProviderTest` (Abweichungen je Art) |
| N4 | Verfahren der Schlüssel nur `EC` | RSA-Schlüssel | 1: `DateiSecretProviderTest` (RSA-Schlüssel) |
| F9a | `bytes.size >= MAX_BYTES` | Rand der Größe | 1: `DateiSecretProviderTest` (MAX_BYTES) |
| F9b | `readAllBytes` statt begrenztem Lesen | begrenztes Lesen | Executor-Absturz: `OutOfMemoryError` des Test-Executors am Pfad `/dev/zero` (`DateiSecretProviderTest`, Gerät), keine Zusicherung |
| L1 | Log in `unavailable` entfernt | Log mit Referenz und Pfad | 1: `DateiSecretProviderTest` (Log) |
| D1 | `keycloak(...)` baut den Connector mit einem Provider, der nichts liefert, statt mit dem der Komposition | Durchstiche nehmen den Provider aus der Komposition | 10 von 13: `KeycloakDurchstichTest` (`make durchstich-keycloak`) |

### Benannt statt gebaut

- Ein Connector, der ein scheiterndes `resolve` selbst als `RETRYABLE` meldet: Der Aufrufer fängt jede Ausnahme des
  Ziels (`OrderProcessor.read` und `execute`, [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 a)); ein
  Fang im Connector ändert nichts über ihn hinaus, denn nur der Aufrufer kennt, ob ein schreibender Aufruf gesendet ist.
- Die Port-Contract-Fixtures (`SPEC-078`) und `E2E-009` gehören den Adaptern der Wellen (`wave-006-adapter`).
- Prüfung, dass Schlüssel und erstes Zertifikat zusammengehören: `SPEC-187` Nr. 13 a) nennt sie als nicht geprüft.
- Weitergabe von `trustAnchors` an den Connector: kein Fall beobachtet sie, der Connector hält sie privat.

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
  Komposition keinen Provider annimmt — **Ausgang:** entfallen; die ADR steht auf `Accepted` mit Nr. 9, und die
  Komposition nimmt den Provider an (`Basiskomposition.binden`).
- **Ausnahme des Providers:** `SecretUnavailable` verlässt `KeycloakTarget` unklassifiziert; `RETRYABLE` bzw.
  `OUTCOME_UNKNOWN` entsteht im Fang des Aufrufers (`OrderProcessor.read` und `execute`,
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 a)). Das ist keine Lücke der Spezifikation:
  `SPEC-095` f) (2) ist damit erfüllt, und es entsteht weder ein Fehlertyp am Port noch eine Abbildung im Connector.
  **Ausgang:** entfallen als Lücke; der Pflichtfall steht (`ProviderAusfallTest`: Lesen, vor und nach dem
  schreibenden Aufruf, Log mit der Klasse der Ausnahme), P1 bis P4 sind rot.
- **Referenz ohne Pfad bei anderen Providern:** Der Port kennt nur `resolve`; die Komposition prüft die Pfade allein
  beim `DateiSecretProvider`. **Ausgang:** weiter offen; Trigger: ein zweiter Provider-Typ wird gebaut; Träger:
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9, die den Provider der Referenzanwendung festlegt.
- **Schlüssel gehört zum ersten Zertifikat und Signatur von `KEY_AND_CERTIFICATE_CHAIN`:** in der Spezifikation
  festgeschrieben (`SPEC-187` Nr. 13 a), `SPEC-095` f)). **Ausgang:** entfallen.
- **Ein `HttpClient` je Zielkonfiguration:** Jede `ZielKonfiguration` baut einen eigenen `KeycloakTarget` mit eigenem
  `HttpClient` (26 im Durchstich), wo vorher ein Connector alle Mandanten bediente. **Ausgang:** weiter offen;
  Trigger: die Laufzeit der Durchstiche steigt spürbar; Träger:
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), die keine Grenze nennt — die
  Messgröße ist offen (§7).
- **Belegung der Zugangsdaten je Mandant** (`SPEC-357` Nr. 2 a); Review von `slice-048` F-1): Der Slice berührt sie
  nicht; `binden` und `DateiSecretProvider` führen `SecretRef` ohne Mandanten, der Durchstich bindet 26 Ziele an
  dieselbe Referenz. **Ausgang:** weiter offen; Träger: Roadmap, Zeile `wave-003-persistenz` („die Belegung der
  Zugangsdaten je Mandant“).
- **Datei der Durchstiche im gemounteten Verzeichnis:** Die Datei liegt im Laufverzeichnis, das in `keytool` und
  Keycloak eingebunden ist (Rechte 0600, je Lauf neu, vom `trap` des Skripts entfernt). **Ausgang:** akzeptiert;
  Trigger: die Datei bleibt nach dem Lauf liegen.
- **Textform von `ClientCredentials`:** Sie nennt allein die Art, keine `clientId`: Das Lastenheft nennt die
  Zugangsdaten ohne Ausnahme, und die `clientId` gehört zu ihnen. **Ausgang:** entfallen (Entscheid des Architects,
  Spezifikation und DoD wieder „kein Wert“); `M3b` ist rot.
- Der Lauf wählte für `KEY_AND_CERTIFICATE_CHAIN` die Typen `PrivateKey` und `X509Certificate` im Port `blf-api`; die
  Spezifikation nennt sie jetzt (`SPEC-095` f)). **Ausgang:** entfallen.
- **Rückruf `OFF` am Aufruf von `keycloak(...)`:** Der Parameter `revocation` ist ohne Begründung und Audit-Ereignis
  setzbar, obwohl `SPEC-293` `OFF` als Lockerung mit beidem nennt; ein Fall hält allein Voreinstellung `REQUIRE` und
  Weitergabe. **Ausgang:** weiter offen; Träger: Roadmap, Zeile `wave-006-adapter` („die Sichtbarkeit des
  abgeschalteten Rückrufs“), Trigger wie dort.
- **Negativfälle je Art:** Der Pfad bis `JsonReader` ist für alle Arten derselbe (`load`); jede Art trägt leere,
  abgeschnittene und ungültige Dateien, eine art-spezifische Mutation fuhr der Lauf nicht. **Ausgang:** hingenommen.
- **Fall `/dev/zero`:** Er hält das begrenzte Lesen als Absturz des Test-Executors, nicht als Zusicherung
  (Mutation F9b); ein Fall mit einer wachsenden Datei ist nicht prüfbar. **Ausgang:** hingenommen.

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

- **Was hat funktioniert:** `SecretValue` führt die vier Arten, die Basiskomposition nimmt den `SecretProvider` an, und
  eine Referenz ohne Provider oder ohne Pfad endet vor dem ersten Zugriff auf die Datenhaltung mit
  `PORT_NOT_CONFIGURED`; der `DateiSecretProvider` der Referenzanwendung liest nach
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 aus Dateien des Betriebs. Review
  (`docs/reviews/2026-12-03-slice-056.md`, `7112ee0b`: 0 HIGH, 3 MEDIUM, 2 LOW, 5 INFO) und Verifikation
  (`docs/reviews/2026-12-03-slice-056-verifikation.md`, `27d67aa0`: 0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO) fuhren die
  Mutationen in Wegwerfkopien nach, statt der Tabelle des Bauers zu glauben: Das fand Stellen, die hielten, ohne dass
  ein Fall rot wurde (N2, N4, N8, N17, N19, N21, N26, P1, P2). Alle haben jetzt einen Fall und sind je rot.
- **Was ging anders als geplant:** (1) Der Plan nannte den Ausfall des Providers eine Lücke der Spezifikation (Fehlertyp
  am Port); der Review (F-1) zeigte, dass es ein fehlender Fall war: Der Fang des Aufrufers erfüllt `SPEC-095` f) (2),
  `ProviderAusfallTest` und ein Log mit der Klasse der Ausnahme schließen es. Die Entscheidung „kein Connector-Mapping“
  steht: Nur der Aufrufer weiß, ob ein schreibender Aufruf gesendet ist; w1 zog die Gegenentscheidung zurück.
  (2) Voreinstellung `REQUIRE` für den Rückruf, `OFF` nur ausdrücklich (F-2). (3) Begrenztes Lesen der Datei, Rechte
  0600 für die Datei der Durchstiche (F-9, F-10). (4) **F-8, die Textform von `ClientCredentials`, wurde zweimal
  entschieden.** Erst nannte der Architect die `clientId` die öffentliche Kennung des Clients und kein Geheimnis: DoD
  Zeile 1 sagte „geheimen Wert“ (Präzisierung vor der Closure), und `8f27d768` nahm die `clientId` aus `SPEC-095` f) (3)
  aus. Dann nahm w1 es zurück, fail-closed und „Lastenheft sticht“:
  [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) und die Zusagen der übrigen
  Ziele nennen Zugangsdaten ohne Ausnahme, und die `clientId` gehört zu den Zugangsdaten eines Clients. Jetzt nennt die
  Textform allein die Art (`4e5bddbd`, `M3b` rot), `SPEC-095` f) (3) steht wieder bei „Kein Wert erscheint …“ mit
  der Historie-Zeile „auch keine clientId“ (`9459082f`; die Zeile von `8f27d768` bleibt als Protokoll), und DoD Zeile 1
  sagt wieder „keine Textform nennt einen Wert“ (`41dc38b5`). (5) Verifikation V-1 (Mutationstabelle: acht Zeilen mit
  zerstörtem Ende, drei Zählungen unter dem Lauf) berichtigte der Bauer vor der Closure; ich las die Tabelle gegen die
  Läufe der Verifikation (P1 bis P4, N17, N19, N21, M14 bis M17, M20, M3, M4, M11, N2, N4, N8, N26, F9a, F9b, L1):
  stimmig.
  V-2 (Negativfälle je Art) trägt die Nacharbeit, V-3 (121 Zeichen) ebenso. (6) Die Grenze von 200 Zeichen je Zelle in
  `harness/README.md` §Sensors (d-check `cell-max-chars`) kostete in den zwei Zeilen der Durchstiche eine
  Fall-Aufzählung: „Realm ohne Attribut“ steht in der Beschreibung nicht mehr, die Prüfung bleibt.
- **Belege der Closure:** Die Durchstiche `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  liefen auf dem Hauptzweig-Commit `c67fb01f` je mit Exit 0, Docker davor leer (Meldung des Architects; ich habe sie
  nicht neu gefahren, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b)). Der
  Beleg des Bauers (`f10747b6`, Vorgänger von `39ca097a`) gilt nicht mehr: Seit `39ca097a` änderten sich außer
  Markdown allein `blf/ports/blf-api/src/main/kotlin/.../Secrets.kt` (`toString`),
  `blf/ports/blf-api/src/test/kotlin/.../SecretValueTest.kt`,
  `referenzanwendung/src/test/kotlin/.../DateiSecretProviderTest.kt` und die Stempel unter `stempel/`; nach `c67fb01f`
  keine Nicht-Markdown-Datei (`git diff --name-only c67fb01f HEAD`). `make gates`: im Closure-Arbeitsbaum auf `5b6ca55c`
  mit dem Inhalt dieser Closure Exit 0 (35 s; die Stempel unter `stempel/` wurden übernommen, keiner änderte sich).
- **Vorbehalte:** Review und Verifikation sind „gleiche Maschine, anderer Kontext“ (Modul 8): Bauer, Reviewer und
  Verifier sind Subagenten derselben Maschine, ein blinder Fleck aus derselben Quelle ist nicht ausgeschlossen. Die
  Closure-Notiz liest kein Reviewer der eigenen Notiz (der Planner schrieb sie). **Nacharbeit nach der Verifikation hat
  niemand nachgelesen:** `8f27d768` (zurückgenommen), `deadfdbe` (Fälle, Plan, Sensors-Zeilen), `4e5bddbd` (Code und
  Test der Textform; `M3b` fuhr nur der Bauer), `41dc38b5` (Plan). Der Review las `5da73d7a`, die Verifikation
  `39ca097a`.
- **Zweitleser der Spec-Commits** (`implement-slice.md` Schritt 21): `66becb33` (Signatur der vierten Art, Paarung nicht
  geprüft; zwei Sätze): von der Verifikation gelesen und von w1 zweitgelesen (Angabe des Auftrags der Closure; im Repo
  steht dazu kein Report, `git log` ohne Eintrag). `9459082f` (Spec-Revert: „Kein Wert erscheint …“): von w1
  zweitgelesen, kein Befund, deckt die Zusagen des Lastenhefts (Quelle: Kanalmeldung des Zweitlesers, kein Report).
  `8f27d768` (`clientId` ausgenommen) hatte keinen Zweitleser; `9459082f` nimmt ihn zurück.
- **Doku-Update:** ja. `docs/developer/bauen-und-testen.md` nennt die Quelle der Zugangsdaten der Durchstiche (Datei des
  Laufs, Eigenschaft `openiam.keycloak.secretFile`) und `PORT_NOT_CONFIGURED`; `harness/README.md` §Sensors trägt in den
  Zeilen von `make durchstich-keycloak` und `make durchstich-ganzer-weg` die Bindung an
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md). Die Nutzerdoku nennt die vier Arten schon.
- **Benannt statt gebaut (`dod-sagt-ungebautes-zu`):** Ich las jede DoD-Zeile gegen „Benannt statt gebaut“ und §1:
  keine sagt zu, was dort steht. Nicht gebaut und nicht zugesagt: die Weitergabe von `trustAnchors` an den Connector
  (kein Fall beobachtet sie), die Weitergabe an andere Provider-Typen (§6, weiter offen), der Executor-Absturz bei F9b
  statt einer Zusicherung (§6, hingenommen), ein Connector, der `RETRYABLE` selbst meldet, die Port-Contract-Fixtures
  (`wave-006-adapter`), die Prüfung der Paarung von Schlüssel und Zertifikat (`SPEC-187` Nr. 13 a)). Die Klasse trifft
  nicht zu.
- **CO-007:** aufgelöst. Der Trigger ist eingetreten (`slice-056` in `done/`, vier Arten, Anbindung,
  `PORT_NOT_CONFIGURED`); Status, Verifikationskästchen, Geschichte und die Register der Carveouts im README sind
  nachgezogen, die Datei geht per reinem `git mv` nach `docs/plan/carveouts/done/`. `CO-008` nennt weder `CO-007` noch
  `slice-056` (grep: 0 Treffer).
- **Steering-Loop-Eintrag:** Keine neue Regel, kein neuer Sensor, eine benannte Spec-Lücke offen (Messgröße unten).
  Sieben Fälle tragen vorhandene, verkörperte Klassen; die Zahl der Belege steht dahinter:
  `BEO-ALL/tragende-stelle-ohne-fall` (F-3 bis F-5; nun 37 Belege: die Regel trug, der Review fuhr die Mutationen),
  `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` (F-2; 6), `BEO-ALL/zusage-ohne-prueffall` (F-1, V-2; 16),
  `BEO-ALL/plan-tabelle-neben-dem-code` (V-1; 18), `BEO-ALL/uebergebener-befund-ohne-traeger` (F-6, F-7; 27),
  `BEO-ALL/spec-commit-nach-dem-review` (drei Spec-Commits; 17), `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-5; 7).
  **Über der Schwelle und nicht verkörpert:** `BEO-ALL/randwert-ohne-fall` erreicht mit diesem Slice **3** Belege
  (`slice-066`, `slice-108`, `slice-056`: Größengrenze `MAX_BYTES`, F-9), Stand offen. Ich verkörpere sie nicht: Der
  Lese-Schritt (Modul 6, `/close-welle` Schritt 3; ohne laufende Welle löst ihn nach `implement-slice.md` Schritt 25 die
  Slice-Closure selbst aus, Herkunfts-Anker dann `seit slice-056`) gehört dem Operator zur Entscheidung; Träger bis
  dahin: die Closure der nächsten Welle (Roadmap, `wave-002-ports`). Zuordnung nach der Definition der Klasse: Der
  Review nannte F-4 und F-5 `randwert-ohne-fall`; sie zählen hier unter `tragende-stelle-ohne-fall`, weil nur F-9 eine
  Grenze betrifft.
- **Nachtrag 2026-12-03 (Architect w1, nach der Closure):** (1) Messgröße für den Trigger des `HttpClient` je
  Zielkonfiguration: Die Gesamtlaufzeit der drei Durchstich-Targets steigt über 10 Minuten (heute etwa 2 bis 3);
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) bleibt unverändert. (2) Die unten
  genannte Beobachtung gehört zur Klasse `spezifikation-ueber-das-lastenheft-gebaut` (verkörpert seit `slice-091`);
  die Evidence liegt dort als `evidence/slice-056.md`, das Verzeichnis `spec-satz-lockert-zusage-des-lastenhefts`
  ist entfernt. (3) Den Lese-Schritt zu `randwert-ohne-fall` übernimmt der Architect.
- **Neue Beobachtung:** `BEO-ALL/spec-satz-lockert-zusage-des-lastenhefts` (F-8: Ein Satz der Spezifikation nahm die
  `clientId` von der Zusage aus, die das Lastenheft für Zugangsdaten ohne Ausnahme nennt; erst w1 las gegen das
  Lastenheft und nahm ihn zurück). Die nächste vorhandene Klasse, `spezifikation-ueber-das-lastenheft-gebaut`, hat
  ein Gate zum Gegenstand; ich habe sie nicht ausgedehnt. Ein Beleg, Stand offen.
- **Beobachtungs-Register (`../observations/`):** neun Belege `evidence/slice-056.md`, je einer in den acht genannten
  Klassen und der neuen. Keine weitere Beobachtung.
- **Die drei Paarungen:** (a) *Anker*: kein Eintrag trägt `liegt in`, nichts ist verkörpert, die Prüfung ist leer;
  (b) *Folge-Slice*: keiner genannt; die Träger der „weiter offen“-Ausgänge sind Roadmap-Zeilen von
  `wave-003-persistenz` und `wave-006-adapter` (beide vorhanden, Wortlaut geprüft),
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md);
  (c) *Register*: alle genannten `BEO-ALL/…` existieren als Verzeichnis, jedes trägt ein nicht leeres `evidence/`.
  Das Kästchen steht nach [ADR-0075](../../adr/0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md) Nr. 5
  gesetzt; die Welle-Closure prüft die Paarungen in der Sache.
- **Folge-Slices:** keiner angelegt; kein „weiter offen“ ohne Träger. Zu klären (Operator): die Messgröße für den
  Trigger des `HttpClient` je Zielkonfiguration
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) nennt keine Zahl)
  und der Lese-Schritt zu `randwert-ohne-fall`.
- **Risiken aus §6:** siehe dort, Ausgang gesetzt (fünf entfallen, vier weiter offen mit Träger, eines
  akzeptiert mit Trigger, zwei hingenommen).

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
