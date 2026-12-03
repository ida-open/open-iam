# Slice slice-083: Rückrufprüfung des Keycloak-Ziels

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben).

**Berührte Spec-Stellen:** `SPEC-267` Nr. 7 a), Nr. 10 · `SPEC-293` · `SPEC-141` Nr. 3

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-083.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Trust-Manager des Keycloak-Ziels prüft den Rückrufstatus jedes Zertifikats im Pfad und weist die
Verbindung ab, wenn er ihn nicht ermitteln kann (`SPEC-267` Nr. 7 a), Voreinstellung `REQUIRE` nach `SPEC-293`). Heute
baut `KeycloakTarget` den Trust-Manager `PKIX` ohne `PKIXRevocationChecker`; die JVM prüft dann keinen Rückruf, und der
Connector sendet seine Zugangsdaten an eine Gegenstelle mit zurückgerufenem Zertifikat (Bedrohung `THR-022`: der
Schlüssel des Servers ist kompromittiert, das Zertifikat zurückgerufen). Der Code handelt anders als die Spezifikation,
kein Fehlen ohne Wirkung — deshalb ein Slice mit Kennung und nicht der Name einer Welle.

Löst R-34 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf. Befund: Review von
`slice-054` F-2 ([Report](../../../reviews/2026-12-02-slice-054.md)); `slice-054` §3 Nr. 1.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Cipher-Suites, Gruppen und Signaturverfahren des Profils (`SPEC-267` Nr. 3 bis 6) — `wave-006-adapter`, deren Zeile
  die Connectoren führt; das Profil stellt `SSLParameters` ein, der Rückruf der Trust-Manager, beide ändern sich
  unabhängig voneinander.
- Einstellungen des Anwenders und Abweisungen nach `SPEC-267` Nr. 11 b) bis f) (Schlüssel `transport.tls.*`,
  `TransportSecurityPolicy`, Begründung, Audit-Ereignis, Eintrag in `tlsDeviations`) — `wave-006-adapter`; hier gilt
  allein die Voreinstellung `REQUIRE` und ein Parameter am Konstruktor für `OFF`, wie `timeouts`.
- Rückrufprüfung der übrigen Verbindungen des Systems (Datenhaltung, Issuer, eingehende Verbindungen) — ihre Slices;
  hier allein der Trust-Manager des Keycloak-Ziels.
- Die Betreiberanleitung „Rückrufprüfung“ (`SPEC-267` Nr. 7 a), `make operator-guide-check`) — Release-Dokumentation,
  `wave-008-release`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Trust-Manager schaltet die Rückrufprüfung ein (`PKIXRevocationChecker`: OCSP, sonst Sperrliste); ein
      zurückgerufenes Zertifikat im Pfad und ein nicht ermittelbarer Status enden mit `TRANSPORT_NOT_SECURED`, bevor ein
      Geheimnis gesendet ist. Fall je Ausgang, der unter Mutation (Prüfer abgeschaltet) rot wird. **Eingeschränkt bei
      der Closure:** Die gestapelte OCSP-Antwort wertet die Plattform, zugesagt ist sie nicht und kein Fall hält sie
      (Trigger in §6).
- [x] Test-PKI der Harness mit Rückrufstatus (OCSP und Sperrliste) je Zertifikat der Kette (`SPEC-267` Nr. 10, `SEC-17`
      soweit der Keycloak-Connector betroffen ist); Fall: gültige Kette mit Status wird angenommen. **Eingeschränkt bei
      der Closure:** `SEC-17` ist allein für den Rückruf gebaut (widerrufene End- und Zwischenzertifikate, abschaltbare
      Statusdienste); Schlüssellängen, Signaturen, Extended Key Usage und Platzhalter nach `SPEC-052` Nr. 1 d) fehlen
      (§6).
- [x] `OFF` als Parameter am Konstruktor, Voreinstellung `REQUIRE`; mit `OFF` entfällt allein der Rückruf, Kette, Name
      und Gültigkeit gelten unverändert (Fall: zurückgerufen und falscher Name endet weiter abgewiesen);
      `make durchstich-keycloak` grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Kein Dokument außerhalb von Plänen, Reviews und CO-008
      nennt `KeycloakTarget`; die Grenzen stehen in der KDoc, `harness/README.md` §Sensors hat keine Zeile zu ändern.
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
| `open-iam-connector-keycloak` (`KeycloakTarget`: `tls`, Konstruktor) | update | Rückrufprüfer im Trust-Manager, Parameter für `OFF`, KDoc-Grenze Z. 50 entfällt |
| Test-PKI der Connector-Tests (`TestPki.kt`) | neu | OCSP und Sperrliste je Zertifikat der Kette; Fälle zurückgerufen, Status nicht ermittelbar, gültig |
| Fälle (`KeycloakTargetRevocationTest.kt`) | neu | je Zusage ein Fall, der unter dem Bruch rot wird (Tabelle unten) |
| Testinstanz des Durchstichs (`tools/repo/durchstich-keycloak.sh`) | update | selbstsigniertes Zertifikat ohne Verteilpunkt; Status oder `OFF` der Bindung, Entscheidung vor dem Code |

**Schritt 4 — Plan des Laufs** (Stand vor dem Code; Verfeinerungen 5→4 stehen darunter).

- **Trust-Manager.** `RevocationCheck { REQUIRE, OFF }` (Werte nach `SPEC-293`) und ein vierter Konstruktor-Parameter
  `revocation`, Voreinstellung `REQUIRE`. `REQUIRE`: `PKIXBuilderParameters` über den Ankern (ohne Angabe die
  `acceptedIssuers` der Plattform), `isRevocationEnabled = false`, dazu der `PKIXRevocationChecker` des
  `CertPathBuilder` ohne Option (kein `SOFT_FAIL`, kein `ONLY_END_ENTITY`, kein `NO_FALLBACK`), übergeben als
  `CertPathTrustManagerParameters`. `OFF`: der Trust-Manager von heute. Keine neue Abhängigkeit, kein neues Target.
- **Test-PKI.** Im Prozess des Tests, ohne Netz und ohne Fremdprozess: ein DER-Schreiber für Zertifikate, Sperrlisten
  und OCSP-Antworten (JDK-API, `java.security`), je Lauf frische Schlüssel. Wurzel (Anker), zwei Zwischenzertifikate
  (eines davon zurückgerufen), Blätter mit Verteilpunkten. OCSP-Responder und Sperrlisten-Verteilpunkt je Aussteller als
  `HttpServer` auf `127.0.0.1`; ein Widerruf wirkt in beiden Wegen zugleich, ein Weg lässt sich ausschalten.
- **Fälle.** Gültige Kette: angenommen (OCSP; nur Sperrliste; nur OCSP). Blatt zurückgerufen (OCSP, Sperrliste),
  Zwischenzertifikat zurückgerufen bei gültigem Blatt, Status nicht ermittelbar (kein Verteilpunkt; Verteilpunkt
  unerreichbar; Antwort `unknown`), je `TRANSPORT_NOT_SECURED` und kein Geheimnis gesendet. Voreinstellung `REQUIRE`
  (Konstruktor ohne Angabe), `REQUIRE` ausdrücklich, `OFF` nimmt den Rückruf an, `OFF` mit falschem Namen weist weiter
  ab.
  Anker als Endzertifikat (Testinstanz des Durchstichs): angenommen.
- **Testinstanz.** Das selbstsignierte Zertifikat der Testinstanz ist zugleich der Anker; die JDK prüft ein
  Endzertifikat, das selbst Anker ist, ohne Pfad. Ob das für die Testinstanz gilt, zeigt der Fall „Anker als
  Endzertifikat“ und `make durchstich-keycloak`; ändert sich nichts, bleibt das Skript unberührt.

**Verfeinerung (5→4).** Die Sperrliste als Verteilpunkt braucht keine Eigenschaft der JVM
(`com.sun.security.enableCRLDP`): Der Fall „zurückgerufenes Blatt weist die Sperrliste ab“ läuft mit dem
`PKIXRevocationChecker` allein. Die gestapelte OCSP-Antwort stellt der Test-Server nicht; sie zu nehmen ist Sache der
Plattform, und kein Fall dieses Slice sagt sie zu. Ein Zertifikat, das selbst Anker ist, prüft die JDK ohne Pfad und
ohne Rückruf (Fall „Anker als Endzertifikat“); die Testinstanz des Durchstichs bleibt deshalb unberührt, die Grenze
steht in der KDoc.

**Verfeinerung nach dem Review (Befunde F-1 bis F-5, A-3, A-9).** Gelesen und gebaut ist, was hier steht.

- **Gestapelte OCSP-Antwort (F-4).** Die erste Zeile der DoD nennt sie („gestapelte OCSP-Antwort, sonst OCSP, sonst
  Sperrliste“). Sie wird als „benannt statt gebaut“ geführt: Die Plattform wertet sie, die Probe P-12 des Reviews belegt
  es, aber kein Fall des Repos hält es. KDoc und §6 sagen es mit Trigger. Die Closure schneidet die erste DoD-Zeile
  auf das Gebaute (Verifikation V-1).
- **Antwortprotokoll (F-2).** Die Test-PKI trägt `answered` vor dem Senden ein. Dauerlauf: die drei betroffenen Fälle
  je 100-mal (318 Läufe der Klasse) neben 16 Prozessen mit Dauerlast auf 8 Kernen: 0 rot. Mit der alten Reihenfolge
  (Eintrag nach dem Senden) in derselben Anordnung: 3 von 318 rot.
- **Wartezeit auf einen Statusdienst (F-1).** Die Abfragen laufen im Handshake und zählen zu `connect` und `request`;
  ein Ablauf davor ist `RETRYABLE` (nichts gesendet, Wiederholung nach `SPEC-166`), darüber hinaus wartet die Plattform
  je Abfrage 15 s und endet mit `TRANSPORT_NOT_SECURED`. Drei Fälle (Zeitgrenze `connect` unter, `request` unter, beide
  über der Wartezeit der Plattform); der dritte läuft in eigenem Prozess mit `com.sun.security.ocsp.timeout`,
  `.ocsp.readtimeout`, `.crl.timeout` und `.crl.readtimeout` von je 2 s und braucht 5,4 s (JDK 21) und 5,3 s (JDK 25)
  statt 30 s; die Klasse braucht 14,9 s und 10,6 s. Die KDoc
  nennt es. Eine eigene Frist gibt es nicht.
- **Leerer Anker-Speicher (F-5).** `SPEC-267` Nr. 7 und `SPEC-141` Nr. 3 sagen zum Konstruktor nichts. Heutiges
  Verhalten: `REQUIRE` endet mit `InvalidAlgorithmParameterException`, `OFF` baut (Fall; KDoc nennt es als Grenze).
  Nichts Geratenes gebaut; die JDK-Ausnahme ist zulässig (fail-closed beim Bauen), die Grenze steht in der KDoc.
- **Anker der Plattform (A-3).** Der Prozessfall hat zwei Wurzeln im Anker-Speicher und verlangt je ein Blatt darunter.
- **`isRevocationEnabled = true` (A-9).** Gleichwertige Mutation: Die JDK nimmt den Prüfer aus den `certPathCheckers`;
  kein Fall, die Grenze steht hier.
- **Durchstiche (V-2).** `make durchstich-keycloak` und `make durchstich-ganzer-weg` üben die Rückrufprüfung nicht aus:
  Die Testinstanz ist selbstsigniert und zugleich Anker. Der Fall „Anker als Endzertifikat“ und der grüne Durchstich mit
  `REQUIRE` belegen es; die KDoc sagt es.
- **Schreibender Aufruf (V-3).** Ein Ablauf der Zeitgrenze im Handshake endet lesend als `RETRYABLE`, schreibend als
  `OUTCOME_UNKNOWN` (`transmit`), je ohne gesendetes Geheimnis. Die Fälle prüfen den lesenden Aufruf; ein schreibender
  Aufruf braucht einen neuen Handshake nach dem Token, und der Testserver hält die Verbindung (Grenze, Trigger in §6).
- **Namensprüfung (V-5).** Die Plattform prüft den Servernamen im `HttpClient` unabhängig von `revocation`; die
  Mutation `endpointIdentificationAlgorithm = null` macht allein den Fall der JDK-Eigenschaft in `KeycloakTargetTest`
  rot, nicht den Fall „`OFF` mit falschem Namen“. Grenze, in der KDoc genannt.
- **`OFF` ohne Nr. 11 (F-3).** Grenze in der KDoc; Träger ist die Zeile `wave-006-adapter` der
  [Roadmap](../in-progress/roadmap.md) („Sichtbarkeit des abgeschalteten Rückrufs“). Nichts gebaut.

**Mutationen** (je in einer Wegwerfkopie des committeten Stands, JDK 21; „rot“ zählt die Fälle der Klasse
`KeycloakTargetRevocationTest` von 21, JDK 21):

| Mutation | Erwartung | Gesehen |
|---|---|---|
| Rückrufprüfung entfällt (`REQUIRE` baut den Trust-Manager ohne Prüfer) | Fälle „zurückgerufen“ und „nicht ermittelbar“ rot | 13 rot |
| Unbekannter Status wird angenommen (Option `SOFT_FAIL`) | Fälle „nicht ermittelbar“ rot | 3 rot |
| Nur das Blatt wird geprüft (Option `ONLY_END_ENTITY`) | Fälle „Zwischenzertifikat“ rot | 3 rot |
| `OFF` ist die Voreinstellung | Fälle ohne Angabe des Modus rot | 13 rot |
| Der Modus am Konstruktor wird nicht weitergereicht (immer `REQUIRE`) | Fall „`OFF` nimmt den Rückruf an“ rot | 2 rot |
| Die Anker des Aufrufs werden ignoriert | Fälle gegen die Test-PKI rot | 13 rot |
| Sperrliste ohne Rückfall (Option `NO_FALLBACK`) | Fälle „nur Sperrliste“ rot | 4 rot |
| Nur ein Anker der Plattform (`acceptedIssuers` auf einen gekürzt) | Prozessfall rot | 1 rot |
| Konstruktor fängt die Ausnahme bei leerem Anker-Speicher | Fall „Anker-Speicher ohne Zertifikat“ rot | 1 rot |
| `connect` gilt nicht für den Handshake (fest 100 s) | Fall „Verbindungsaufbau“ rot | 1 rot |
| `request` gilt nicht für den Handshake (fest 100 s) | Fall „Aufruf“ rot | 1 rot |
| Ein Fehler der TLS-Prüfung endet mit `OPERATION_REJECTED` | Fall „länger als die Plattform wartet“ rot | 13 rot |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-054` liegt in `done/` und `slice-065` liegt in `done/`; alle ändern
`KeycloakTarget.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Test-PKI mit OCSP-Responder und Sperrliste trägt mehr als einen Slice; sie geht
  in einen eigenen Slice für alle Connectoren (`SEC-17`), dieser Slice nimmt sie dann als Voraussetzung.
- `in-progress` → `open` (blockiert): Die Testinstanz des Durchstichs verlangt eine CA mit Rückrufstatus, die
  `slice-058` stellt, ohne dass `slice-058` vorgezogen werden kann.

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

Jedes Risiko trägt seinen Ausgang. „Weiter offen“ heißt hier wie in `slice-116`: benannte Grenze mit Trigger oder
Träger, ohne eigene Registerzeile.

- Die Testinstanz des Durchstichs hat ein selbstsigniertes Zertifikat ohne Verteilpunkt: Ob der Prüfer es als Anker
  überspringt oder `REQUIRE` den Durchstich bricht, zeigt erst der Lauf; im zweiten Fall setzt die Bindung `OFF`
  ausdrücklich, und die Lockerung braucht den Nachweis nach `SPEC-267` Nr. 11, den `wave-006-adapter` trägt —
  **Ausgang: entfallen.** Die Plattform prüft ein Endzertifikat, das selbst Anker ist, ohne Pfad (Probe P-7 des Reviews,
  Fall „Anker als Endzertifikat“); die drei Durchstiche laufen mit `REQUIRE` grün (Verifikation), keine Bindung setzt
  `OFF`. Die Folge steht in der KDoc: Die Durchstiche üben die Rückrufprüfung nicht aus (V-2).
- Ein Rückruf prüft die JVM nur mit `PKIXRevocationChecker` und Netzzugriff auf den Verteilpunkt; die Gates laufen
  ohne Netz. Die Fälle laufen gegen die Test-PKI im eigenen Prozess, nie gegen ein fremdes OCSP — **Ausgang:
  entfallen.** Die Test-PKI läuft auf `127.0.0.1` im Prozess des Falls; `make gates` ist grün ohne Netz.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang: eingetreten, behoben.** Review A-3 (Anker der Plattform auf einen gekürzt, grün): der Prozessfall hat zwei
  Wurzeln, Zeile 8 der Mutationstabelle ist rot. A-9 (`isRevocationEnabled = true` neben dem Prüfer) ist gleichwertig,
  weil die JDK den Prüfer aus den `certPathCheckers` nimmt; kein Fall, die Grenze steht in §3.
- Die Namensprüfung führt der `HttpClient` der Plattform aus, unabhängig von `revocation` (V-5): Die Mutation
  `endpointIdentificationAlgorithm = null` macht allein den Fall der JDK-Eigenschaft in `KeycloakTargetTest` rot, nicht
  den Fall „`OFF` mit falschem Namen“ — **Ausgang: weiter offen.** Grenze in der KDoc. Trigger: die Plattform setzt die
  Namensprüfung im `HttpClient` nicht mehr selbst (ein JDK-Wechsel); ein Slice-Träger besteht nicht.
- Eine gestapelte OCSP-Antwort wertet die Plattform, ohne dass ein Fall es hält (gewertet von der Plattform, ohne
  Fall; Probe P-12 des Reviews). Trigger: ein Ziel mit Stapling ist im Einsatz oder der erste Pflichtfall dazu —
  **Ausgang: weiter offen.**
- Ein langsamer Statusdienst endet unter der Zeitgrenze als `RETRYABLE` und darüber als `TRANSPORT_NOT_SECURED`; eine
  eigene Frist für die Statusabfrage gibt es nicht (F-1: drei Fälle, KDoc stimmt). Trigger: ein Betreiber braucht eine
  eigene Frist für die Statusabfrage — **Ausgang: weiter offen.**
- `OFF` am Konstruktor ist ohne Begründung, Audit und `tlsDeviations` setzbar (F-3); Träger ist die Zeile
  `wave-006-adapter` der [Roadmap](../in-progress/roadmap.md) („Sichtbarkeit des abgeschalteten Rückrufs“), in
  [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) als R-34b — **Ausgang: weiter offen,
  Träger `wave-006-adapter`.** R-34 selbst ist aufgelöst.
- Ein schreibender Aufruf mit neuem Handshake gegen einen langsamen Statusdienst endet als `OUTCOME_UNKNOWN`, ohne
  Fall (V-3; die KDoc sagt es). Trigger: ein Testserver, der die Verbindung nach dem Token schließt, ist baubar, oder
  ein Fall im Betrieb — **Ausgang: weiter offen.**
- Ein leerer Anker-Speicher und eine Plattform ohne Anker enden bei `REQUIRE` am Konstruktor mit der Ausnahme der
  JDK (fail-closed beim Bauen, zulässig); die Spezifikation legt keine Meldung fest. Trigger: ein Betreiber braucht eine
  Konfigurationsmeldung statt der JDK-Ausnahme (dann eine Zeile in der Spezifikation) — **Ausgang: weiter offen.**
- Die Test-PKI trägt von `SPEC-052` Nr. 1 d) allein die Rückruf-Abweichungen; Schlüssellängen, Signaturen, Extended
  Key Usage und Platzhalter für `SEC-17` fehlen (Review F-8; DoD-Zeile 2 auf das Gebaute geschnitten). Trigger: der
  Slice für `SEC-17` über alle Connectoren (§4), den noch keine Zeile der Roadmap und keine Datei führt —
  **Ausgang: weiter offen, ohne Träger.**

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Gebaut hat den Slice open-iam-w3, das Review schrieb w2, die Verifikation w1.

- **Ergebnis:** Alle drei Liefer-Punkte sind geliefert, die erste und die zweite Zeile der DoD auf das Gebaute
  eingeschränkt (gestapelte OCSP-Antwort; `SEC-17` allein für den Rückruf). `KeycloakTarget` prüft den Rückruf jedes
  Zertifikats im Pfad (`REQUIRE`), `OFF` entfällt allein der Rückruf, die Test-PKI führt OCSP und Sperrliste je
  Aussteller. Review (w2, 0 HIGH, 4 MEDIUM, 1 LOW, 3 INFO, F-1 bis F-8) und Verifikation (w1 auf `fdfc3a0a`, 0 HIGH,
  1 MEDIUM, 3 LOW, 3 INFO, V-1 bis V-7) liegen unter `docs/reviews/`. Läufe: Verifikation auf `fdfc3a0a` `make gates`
  65 s, `make durchstich` 21 s, `make durchstich-keycloak` 44 s, `make durchstich-ganzer-weg` 43 s, alle Exit 0; die
  Closure fuhr auf `0a278dac` `make gates` im eigenen Arbeitsbaum (Exit 0, 37 s, die Stempel der Einheiten wurden
  übernommen, die Tests liefen nicht erneut) und `make durchstich-keycloak` (Exit 0, 41 s). Seit `fdfc3a0a` änderten
  sich im Connector die KDoc dieses Slice, ein Hilfsaufruf des Falls und der Vergleich zweier Zuordnungen eines
  anderen Laufs; `make durchstich` und `make durchstich-ganzer-weg` fuhr die Closure nicht.
- **Was hat funktioniert:** Die Mutationstabelle trug: Das Review fuhr sieben Zeilen nach, alle Zahlen stimmten, dazu
  neun eigene Mutationen an Stellen ohne Zeile (14 rot, 2 grün); die Verifikation fuhr neun eigene, neun rot, und
  fand die Lücke der DoD (V-1), die das Review (F-4) schon gelesen hatte. Die Test-PKI im Prozess (frische Schlüssel,
  `HttpServer` auf `127.0.0.1`, Antwortprotokoll) belegte die Ursache je Fall, nicht nur das Ergebnis; mit dem Protokoll
  vor dem Senden lief der Dauerlauf (318 Läufe neben 16 Prozessen mit Dauerlast auf 8 Kernen) ohne Rot, mit der alten
  Reihenfolge 3 von 318 rot. Der Fall „über 30 s“ läuft in eigenem Prozess mit den JDK-Timeouts von je 2 s und braucht
  5,4 s (JDK 21) und 5,3 s (JDK 25) statt 30 s.
- **Was ging anders als geplant:**
  - F-1 (MEDIUM): Der KDoc-Satz „[timeouts] gilt nicht für die Abfrage der Statusdienste“ stimmte nicht; der Handshake
    zählt zu `connect` und `request`, ein Ablauf davor ist `RETRYABLE`, darüber hinaus `TRANSPORT_NOT_SECURED` nach
    der Wartezeit der Plattform (30,2 s, Probe P-10). Drei Fälle und die KDoc. V-3 fand danach, dass der Satz für
    schreibende Aufrufe nicht gilt (`OUTCOME_UNKNOWN`); er sagt jetzt beides.
  - F-2 (MEDIUM): Das Antwortprotokoll der Test-PKI wurde nach dem Senden geschrieben, drei Fälle flackerten unter
    Last (6 von 150 bei Dauerlast). Behoben mit dem Eintrag vor dem Senden.
  - F-3 (MEDIUM): `OFF` am Konstruktor hätte nach der Auflösung von R-34 keinen Träger gehabt; jetzt R-34b in CO-008
    mit Träger `wave-006-adapter` und der Roadmap-Zeile „Sichtbarkeit des abgeschalteten Rückrufs“.
  - F-4 und V-1: Die erste DoD-Zeile sagte die gestapelte OCSP-Antwort zu, §3 führte sie „benannt statt gebaut“;
    diese Closure schneidet die Zeile. Gleiche Prüfung der übrigen Zeilen: Zeile 2 sagte `SEC-17` „soweit der Connector
    betroffen ist“ und führte damit Abweichungen von `SPEC-052` Nr. 1 d) mit, die nicht gebaut sind; auch sie ist
    geschnitten, der Rest steht in §6 ohne Träger. Zeilen 3 und 4 halten (Fälle, Verifikation).
  - F-5 (LOW), V-2, V-5: Der leere Anker-Speicher, die Durchstiche (üben den Rückruf nicht aus) und die Namensprüfung
    standen nicht in der KDoc; jetzt dort und in §3/§6.
  - V-4 (LOW): Die „Gesehen“-Zahlen der Mutationstabelle stammten vom Stand mit 17 Fällen, die Klasse hat 21; die
    Zahlen wurden nach der Verifikation auf den Stand von 21 Fällen gebracht (`f9d653e1`).
  - A-3: Der Prozessfall hielt nicht, dass alle Anker der Plattform gelten; er hat jetzt zwei Wurzeln (Zeile 8).
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Die Klassen dieses Slice sind alle
  schon verkörpert (`dod-sagt-ungebautes-zu` seit `slice-113`, `kommentar-beschreibt-nicht-den-code` seit `slice-113`,
  `tragende-stelle-ohne-fall` seit `wave-010-durchstich`) und traten trotzdem auf; gefunden hat sie jedes Mal Review
  oder Verifikation, nicht der Lauf, der baute. Der Sensor dieser Klassen ist das Review, kein Gate. F-4 stand
  schon als „benannt statt gebaut“ im eigenen §3: Der Bauer hatte den Widerspruch zur DoD geschrieben und nicht
  aufgelöst. **Benannte Spec-Lücken** (alle offen mit Trigger, §6): eine eigene Frist
  für die Statusabfrage, die Meldung bei leerem Anker-Speicher, der Ausgang eines schreibenden Aufrufs im Handshake;
  die Spezifikation ist in diesem Slice nicht geändert. Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-083.md`, kein Zähler gesetzt:
  - `BEO-ALL/dod-sagt-ungebautes-zu` (F-4, V-1: gestapelte OCSP-Antwort; Closure: auch `SEC-17`)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-1: Zeitgrenze; V-3: lesender Aufruf)
  - `BEO-ALL/tragende-stelle-ohne-fall` (A-3: Anker der Plattform; V-5: Namensprüfung nur an einem Fall)
  - `BEO-ALL/flackernder-fall-unter-last` (F-2: Protokoll nach dem Senden; zweiter Beleg, Stand weiter `offen`)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-3: `OFF` nach R-34 ohne Träger)
  - `BEO-ALL/auslassung-ohne-benennung` (F-5: leerer Anker-Speicher; V-2: Durchstiche)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-4: Zahlen der Mutationstabelle vom Stand mit 17 Fällen)
  - Keine Klasse trifft: F-7, F-8, V-6 und V-7 (INFO, benannte Grenzen und Beschreibungen).
  - Schwelle 3: Allein `flackernder-fall-unter-last` steht darunter (zwei Belege, `offen`); alle anderen sind
    verkörpert, der Lese-Schritt hat nichts Neues zuzuweisen.
- **Folge-Slices:** keine neuen. Träger der Grenzen: `wave-006-adapter` (Roadmap: Sichtbarkeit des abgeschalteten
  Rückrufs, R-34b); die übrigen Grenzen tragen einen Trigger (§6), `SEC-17` für die weiteren Abweichungen hat keinen
  Träger.
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist R-34 aufgelöst; der
  Rest steht als R-34b (`OFF` ohne den Weg nach `SPEC-267` Nr. 11 b) bis f)), Träger `wave-006-adapter`.
- **Risiken aus §6:** alle mit Ausgang (siehe §6): zwei entfallen, eines eingetreten und behoben (A-3), sechs weiter
  offen mit Trigger oder Träger (Namensprüfung, gestapelte OCSP-Antwort, Statusdienst, schreibender Aufruf, leerer
  Anker-Speicher, `OFF` mit Träger `wave-006-adapter`), eines ohne Träger (`SEC-17`).
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: Träger der Grenzen ist die Zeile
  `wave-006-adapter` der Roadmap (kein Slice, keine Datei); kein Folge-Slice nennt eine Datei in `open/`. Register: die
  sieben Dateien oben, jedes Verzeichnis trägt ein nicht leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` (8×) — der Rückruf hat bisher keinen
Fall; `BEO-ALL/verhalten-erst-im-ganzen-weg` (1×) — der Fall gegen die Testinstanz läuft im Durchstich-Target, nicht
allein am Double.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
