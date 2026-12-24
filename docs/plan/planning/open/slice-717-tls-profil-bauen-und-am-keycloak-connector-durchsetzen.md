# Slice slice-717: TLS-Profil einmal bauen und am Keycloak-Connector durchsetzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b)
· [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) c), Negative (Transport) ·
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) Nr. 3, 4 und 6

**Berührte Spec-Stellen:** `SPEC-267` Nr. 1 a) und Nr. 2 bis Nr. 7 · `SPEC-141` Nr. 3 · `SPEC-277` · `SPEC-251` Nr. 21
· `SPEC-107` · `SPEC-057` (`SEC-17` (a) bis (f), (m) bis (q) und (x) am Keycloak-Connector)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Keycloak-Connector spricht nur mit einer Gegenstelle, die das TLS-Profil der Spezifikation erfüllt. Das
Profil ist einmal gebaut, und jeder weitere Connector verwendet dieselbe Umsetzung.

**Herkunft:** am 2026-12-24 mit [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) angelegt. Heute
nimmt der Connector RSA mit 1024 Bit, SHA-1 bei eigener CA, CBC, DHE und `ffdhe2048` an
([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-49). Die Baufreigabe gibt allein der
Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Abweichungen vom Profil einstellen, begründen, berichten und auditieren —
  [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md), direkt danach. Bis dahin weist der
  Connector jede ab (TA-12).
- Ablage — [slice-719](slice-719-ablage-mit-dem-gemeinsamen-tls-profil.md).
- Connectoren anderer Fachdomänen — [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md).
- SSH: `createSsh` an `TransportSecurityFactory` und seine Typen —
  [slice-724](slice-724-ssh-gegenstelle-pruefen-und-schluesselart-ssh-key.md); hier entsteht allein der Teil für TLS.
- Einstellung je `targetId` und eigener `HttpClient` je Ziel —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (ZG-11); bis dahin gibt es je Ziel eine
  Instanz.
- Übrige Verbindungen nach `SPEC-267` Nr. 1 b) und c) — sie verwenden die Umsetzung in dem Slice, der sie baut:
  [slice-723](slice-723-datenhaltung-mit-dem-gemeinsamen-tls-profil.md),
  [slice-511](slice-511-providerneutrale-authentisierung-bauen.md) und
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Umsetzung:** `TransportSecurity`, `TransportSecurityFactory` und `TransportSettings` in `blf-api`,
      umgesetzt in `blf-security`; TA-1 bis TA-7, TA-11 und TA-13 sind an der Umsetzung grün, ihre Mutationen rot.
- [ ] **Keycloak-Connector:** `KeycloakTarget` nimmt `TransportSecurity` statt Anker und `RevocationCheck`; TA-1
      bis TA-7 und TA-11 bis TA-13 sind am Connector grün, ihre Mutationen rot.
      [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt R-34b und R-49 als aufgelöst.
- [ ] **Dokumentation:** Die Betreiberanleitung nennt die Sperre von PKCS#1 im Handshake für den ganzen Prozess
      und wann sie gesetzt sein muss.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle zu Rückruf, Name, Anker und Zeitgrenze am Keycloak-Connector bleiben grün, auch die aus
      slice-714. Entfallende Fälle nennt §3 mit Ziel und Rest (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert (`make port-signaturen-check`).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/TransportSecurity.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `TransportSecurity`, `TransportSecurityFactory`, `TransportSettings` und die beiden Aufzählungen; `TransportSecurityPolicy` folgt mit slice-718 |
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/transport/` <!-- d-check:ignore (geplante Datei) --> | neu | Profil, umhüllter `SSLContext` für Engine und Socket, Trust-Manager mit Länge, Signaturverfahren, Zweck, Name und Rückruf |
| `blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/transport/` <!-- d-check:ignore (geplante Datei) --> | neu | TA-1 bis TA-7 und TA-11 an Engine und Socket; Mitschnitt des ClientHello |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/pki/TestPki.kt` | update | Schlüssellängen, SHA-1, PKCS#1, Zertifikat ohne `serverAuth`, Client-Zertifikat |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | `TransportSecurity` statt Anker und `RevocationCheck` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/RevocationCheck.kt` | entfällt | Rückruf liegt in `blf-security` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetRevocationTest.kt`, Testbasis des Connectors | update | Umstellung; Fälle mit `OFF` siehe unten |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, `BasiskompositionTest.kt`, `BlfModelComposition.kt`, Fixtures der E2E-Läufe | update | Bindung der Umsetzung, Anker je Ziel als `TransportSettings` |
| `.a-check.yml`, `tools/repo/architecture/beispiele/` | update | nur wenn der neue Ort in `blf-security` eine Regel braucht |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/betrieb-transportabsicherung.md`, `docs/user/ziele-und-quellen.md` | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

**Bauhinweis, gemessen auf JDK 21.0.13.1 und 25.0.5.1:** Der `HttpClient` verwirft `namedGroups` und
`signatureSchemes` aus `SSLParameters` ohne Fehler; Suites übernimmt er. Eine umhüllende `SSLEngine`, die beide in
`setSSLParameters` ergänzt, wirkt. Der umhüllte Socket ist nicht gemessen. Eine Sperre in
`jdk.tls.disabledAlgorithms` wirkt nur, wenn sie vor der ersten TLS-Nutzung des Prozesses steht; TA-4 und TA-11 laufen
deshalb je in einem eigenen Prozess.

Alle Zellen laufen in `make test`, je Zelle an der Umsetzung (U) und am `HttpClient` des Connectors (K).

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| TA-1 Mindestlänge | U, K; `SEC-17` (e) | RSA 2048 und 1024 abgewiesen mit `TRANSPORT_NOT_SECURED`, 3072 aufgebaut; keine Zugangsdaten gesendet | Länge nicht geprüft |
| TA-2 SHA-1 | U, K; `SEC-17` (f) | SHA-1 im Pfad einer eigenen CA abgewiesen; PKCS#1 mit SHA-256 aufgebaut | Signaturverfahren nur über `SSLParameters` des `HttpClient` gesetzt |
| TA-3 Angebot | U je Engine und Socket, K; `SEC-17` (a) bis (d), (q) | ClientHello nennt allein Versionen, Suites, Gruppen und Verfahren des Profils, auch wenn der Client eigene `SSLParameters` setzt; eine engere Auswahl bleibt. Gegenstelle ohne TLS, mit Weiterleitung auf Klartext, mit TLS 1.1 oder allein mit CBC, DHE oder `ffdhe2048`: abgewiesen | Gruppen nicht gesetzt; Engine ohne `setSSLParameters`; Socket nicht umhüllt; engere Auswahl überschrieben |
| TA-4 PKCS#1 im Handshake | U, K ohne `DENY`; `SEC-17` (x) | TLS 1.2, Gegenstelle bietet allein PKCS#1 mit SHA-256 an. Ohne Sperre: aufgebaut, und PKCS#1 steht im Angebot zuletzt. Mit Sperre im Prozess und, eigener Lauf, mit `DENY`: weder angeboten noch aufgebaut. Mit Sperre bleibt die Kette aus TA-2 mit SHA-256 zugelassen | PKCS#1 nicht zuletzt; trotz `DENY` angeboten; Sperre nimmt auch die Kette aus |
| TA-5 Name | U, K; `SPEC-267` Nr. 1 a), `SEC-17` (p) | Falscher Name abgewiesen, auch wenn der Client keine Namensprüfung setzt; Platzhalter allein im äußersten linken Label zugelassen | Name nur über den Client geprüft; Platzhalter an anderer Stelle angenommen |
| TA-6 Rückruf und Zweck | U, K; `SEC-17` (m) bis (o) | Endzertifikat oder Zwischenzertifikat zurückgerufen, Stand nicht ermittelbar, ohne `serverAuth`: je abgewiesen | Rückruf nur am Endzertifikat; `serverAuth` nicht geprüft |
| TA-7 Client-Zertifikat | U; `SPEC-267` Nr. 1 a) und Nr. 6 | RSA 2048: `clientContext` scheitert mit `TRANSPORT_NOT_SECURED`, keine Verbindung; RSA 3072: aufgebaut | Länge nicht geprüft |
| TA-11 Trust Store | U, K; `SPEC-267` Nr. 1 a) | Ohne Anker, Test-CA allein über `javax.net.ssl.trustStore`: aufgebaut; ohne diese Einstellung: abgewiesen | Fehlende Anker gelten als leere Liste oder als jede CA |
| TA-12 Abweichung bis slice-718 | K, Übergangsfall ohne Kennung | `OFF`, `DENY` und jede Länge ungleich 3000 weist der Bau des Connectors mit `TRANSPORT_CONFIGURATION_INVALID` ab; keine Verbindung. slice-718 ersetzt den Fall | `OFF` wird ohne Bericht und Audit angenommen |
| TA-13 Verpackter Aufbaufehler | U an der Engine, K mit gestelltem `HttpClient`; `SPEC-141` Nr. 3 b), `SPEC-135` | Die umhüllende `SSLEngine` kennzeichnet einen Fehler vor dem Ende des Handshakes. Ein Alert `internal_error` im Aufbau, vom `HttpClient` in eine `IOException` verpackt: lesend und schreibend `TRANSPORT_NOT_SECURED`. Derselbe Alert nach dem Handshake: lesend `RETRYABLE`, schreibend `OUTCOME_UNKNOWN` | Kein Kennzeichen vor dem Ende des Handshakes; Kennzeichen auch danach |

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-267` Nr. 1 a): eine Umsetzung, Anker, Name, `clientKey`; Vorrang vor Einstellungen des Clients | TA-3, TA-5, TA-7, TA-11 |
| Nr. 1 a): Einbindung in `blf-provisioning`, `PORT_NOT_CONFIGURED` | [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-8) |
| Nr. 1 b), c) | Ausnahme: §1, letzter Punkt |
| Nr. 2 bis Nr. 4 | TA-3 |
| `SPEC-141` Nr. 3 b): Absicherung nicht herstellbar, auch bei verpacktem Fehler | TA-3, TA-13 |
| Nr. 5, `SPEC-277`, `SPEC-251` Nr. 21 | TA-2, TA-4 |
| Nr. 6, Nr. 7 | TA-1, TA-7; TA-5, TA-6 |
| Nr. 11 | [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md) |
| Fitness Function [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md): Connector von `iam` baut seinen `SSLContext` selbst (`make test`) | TA-1 bis TA-3 an K |
| Fitness Function: PKCS#1 im Handshake (`make test`) | TA-4 |
| übrige Zeilen der Fitness Function | [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) |

**Entfallende Fälle mit `OFF`** (die Bilanz nach `make umzugsbilanz` schreibt der Implementer mit den Zielen im Code):

| Fall heute | Ziel in diesem Slice | Rest |
|---|---|---|
| `KeycloakTargetRevocationTest`, vier Fälle „mit OFF …“ | dieselbe Erwartung an der Umsetzung in `blf-security` mit `TransportSettings` | am Connector: slice-718 (TA-9) |
| `KeycloakTargetRevocationTest`, „ein Anker-Speicher ohne Zertifikat …“ | Teil `REQUIRE`: leere Anker scheitern an der Umsetzung | Teil `OFF` am Connector: slice-718 (TA-9) |
| `BasiskompositionTest`, „der Rueckruf des Ziels keycloak …“ | Teil ohne Angabe: `REQUIRE` | Teil mit Angabe: slice-718 (TA-9) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Endzertifikat | RSA 1024 · 2048 · 3072 · EC; Zweck da · fehlt; Name richtig · falsch · Platzhalter |
| Kette | eigene CA · Trust Store der Plattform · fremd; SHA-1 · PKCS#1 mit SHA-256 · PSS/ECDSA |
| Rückruf | gültig · Endzertifikat · Zwischenzertifikat zurückgerufen · nicht ermittelbar |
| Handshake | TLS 1.3 · 1.2 · 1.1 · keiner; PKCS#1 im Prozess gesperrt · nicht gesperrt · `DENY` |
| Client | setzt nichts · eigene `SSLParameters` · engere Auswahl; Engine · Socket; ohne · mit Client-Zertifikat |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat TA-1 bis TA-7 und TA-11 bis TA-13 gegen die Spezifikation gelesen;
der Bericht liegt nach der Vorlage unter `docs/reviews/`. §3 nennt je JDK, ob Engine und Socket gemessen sind.

**Start** (`next` → `in-progress`):
[slice-714](../done/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md) und
[slice-732](../in-progress/slice-732-verbindung-nach-einer-antwort-ohne-text-behalten.md) liegen in `done/`.
Kein Slice in `in-progress/` nennt in §3 `KeycloakTarget.kt`, `Basiskomposition.kt` oder `blf-security`, und der
Nutzer hat den Bau freigegeben. Die Freigabe gibt allein er; sie steht aus. Er wartet nicht auf die Closure von
`wave-004-kern`, weil er nichts aus ihr voraussetzt.

**Bindung nach außen:** in `done/`, bevor
[slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md),
[slice-719](slice-719-ablage-mit-dem-gemeinsamen-tls-profil.md),
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) und
[slice-724](slice-724-ssh-gegenstelle-pruefen-und-schluesselart-ssh-key.md) beginnen, und vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Umsetzung und Connector gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.
- `in-progress` → `open` (blockiert): Der umhüllte Socket setzt Gruppen oder Verfahren auf einem der beiden JDKs
  nicht durch; dann entscheidet der Architect.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Eine Gegenstelle mit RSA unter 3000 Bit ist bis slice-718 nicht erreichbar, weil es noch keine Abweichung gibt. Es
  gibt kein Release; die Testinstanz der E2E-Läufe hat einen EC-Schlüssel. — **Ausgang:** bei der Closure.
- CCM-Suiten und Brainpool kennt das JDK nicht; es gilt die Schnittmenge nach `SPEC-251` Nr. 28. — **Ausgang:** bei
  der Closure.
- Aus slice-714 übernommen: Die Hülle um den TLS-Fehler in `NeededText.onError` (`Transport.kt` des Connectors) hat über
  HTTP/1.1 keine Wirkung; ohne sie bleibt jeder Fall grün. Dieser Slice entscheidet, ob sie entfällt; dann gehört
  `Transport.kt` in die Tabelle in §3. — **Ausgang:** bei der Closure.
- Aus [slice-732](../in-progress/slice-732-verbindung-nach-einer-antwort-ohne-text-behalten.md) übernommen: Verpackt der
  `HttpClient` einen Fehler des TLS-Aufbaus, erkennt `Transport` allein eine Gegenstelle, die in HTTP ohne TLS
  antwortet, und zwar am Meldungstext der Plattform. Jeder andere verpackte Aufbaufehler, etwa ein Alert
  `internal_error`, endet als Verbindungsabbruch. Die umhüllende `SSLEngine` kennzeichnet Fehler vor dem Ende des
  Handshakes, und `Transport` wertet das Kennzeichen statt des Textes aus (TA-13); `Transport.kt` und `TransportTest.kt`
  gehören dann in die Tabelle in §3. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
