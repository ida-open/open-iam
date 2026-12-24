# Slice slice-718: TLS-Abweichungen einstellen, berichten und auditieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) b),
Boundary (TLS-Abweichung), Negative (TLS-Abweichung) ·
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) Nr. 2

**Berührte Spec-Stellen:** `SPEC-267` Nr. 11 · `SPEC-276` · `SPEC-277` · `SPEC-293` · `SPEC-428` Nr. 1 und Nr. 3 e) ·
`SPEC-123` · `SPEC-155` Nr. 4 · `SPEC-251` Nr. 22, Nr. 23 und Nr. 26 · `SPEC-057` (`SEC-17` (g) bis (j), (l), (r),
(v), (w))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Betreiber kann die drei erlaubten Abweichungen vom TLS-Profil je Bereich und mit Begründung einstellen.
Eine ungültige Angabe hält den Start an, und jede wirksame Abweichung steht im Bericht und im Audit.

**Herkunft:** am 2026-12-24 mit [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) angelegt. Er
übernimmt die Prüfung der TLS-Einstellung aus
[slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md). Die Baufreigabe gibt
allein der Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Profil und Umsetzung — geliefert mit
  [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md).
- Bereich `binding:<bindingId>` — [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md); hier gelten
  `global`, `target:<targetId>` und `connection:<Name>`.
- Wirkung an den Verbindungen `broker`, `workflow-engine`, `otlp` und `rest-inbound` und `SEC-17` (k), (t) und (s)
  beim Broker — [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md); Wirkung an
  `persistence` mit dem Rest von (s) und (w) — [slice-723](slice-723-datenhaltung-mit-dem-gemeinsamen-tls-profil.md);
  bis dahin steht eine Einstellung dafür wie die für eine nicht aufgebaute Verbindung weder im Bericht noch im Audit;
  Wirkung an `oidc-issuer` und `SEC-17` (u) — [slice-511](slice-511-providerneutrale-authentisierung-bauen.md). Hier
  entstehen Prüfung, Bericht und Audit für jeden Namen, Wirkung hat `archive`, sobald slice-719 in `done/` liegt.
- Ereignis bei der Anlage eines Mandanten im produktiven Weg —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), der die Mandantenverwaltung
  baut; hier entsteht die Operation, die er ruft.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Einstellung und Start:** Richtlinie aus Konfiguration und Code, eine Prüfung; TA-8 ist grün, ihre
      Mutationen rot.
- [ ] **Wirkung am Keycloak-Connector:** Er nimmt geprüfte Abweichungen an; TA-9 ist grün, ihre Mutationen rot.
- [ ] **Bericht und Audit:** `tlsDeviations` mit `tenantId` und `SECURITY_POLICY_RELAXED` je Kette; TA-10 ist
      grün, ihre Mutationen rot. `docs/user/betrieb-transportabsicherung.md` nennt Schlüssel, Begründung und Neustart.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-717 bleiben grün. Den Übergangsfall TA-12 „Abweichung bis slice-718“ ersetzen
      TA-8 und TA-9; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/TransportSecurity.kt` <!-- d-check:ignore (geplante Datei) --> | update | `TransportSecurityPolicy` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Lifecycle.kt` | update | `TlsDeviation.tenantId` (`SPEC-428` Nr. 1) |
| `blf/core/blf-security/src/main/`, `blf/core/blf-engine/src/main/` | update | Prüfung, Rangfolge der Bereiche, Bericht und Ereignisse bei der Initialisierung |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | Abweichungen angenommen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Schlüssel `transport.tls.*` und Richtlinie je Ziel |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/betrieb-transportabsicherung.md` | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Alle Zellen laufen in `make test`; TA-10 zusätzlich an PostgreSQL in `make e2e-embedded`, weil dort Ketten und Zustand
`READY` in eigenen Transaktionen entstehen.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| TA-8 Start | `SEC-17` (i), (l), (v) | Je eigener Lauf, je über Konfiguration und Richtlinienobjekt, global, je Ziel und je Verbindung: 2047, 4097, unbekannter Wert, unbekannter Name einer Verbindung, 2048 und `OFF` ohne gültige Begründung, globales `OFF` mit Begründung; beide Wege mit verschiedenem Wert oder verschiedener Begründung: `TRANSPORT_CONFIGURATION_INVALID`, keine Verbindung. Beide Wege gleich: Start gelingt | Begründung nicht geprüft; globales `OFF` angenommen; ein Weg gewinnt still |
| TA-9 Wirkung | `SEC-17` (g), (h), (j), (r) | 2048, `DENY` und `OFF` wirken allein im eingestellten Bereich; der engere Bereich geht dem globalen vor, auch wenn er strenger ist. Mit `OFF` bleiben falscher Name, abgelaufenes Zertifikat, fremde Kette und fehlendes `serverAuth` abgewiesen | Abweichung gilt für alle Ziele; globaler Wert geht vor; `OFF` schaltet mehr als den Rückruf ab |
| TA-10 Bericht und Audit | `SEC-17` (g), (j), (r), (w); `SPEC-267` Nr. 11 c) (3), f), g) und i) | Je wirksamer Einstellung ein Eintrag und ein Ereignis je betroffener Kette mit Begründung, auch für gesperrte Mandanten und in der Kette der Installation; ein danach angelegter Mandant erhält es mit seiner Anlage über die hier gebaute Operation. `ALLOW` steht im Bericht ohne Ereignis; ein Name ohne Verbindung hat keines von beiden. Scheitert ein Ereignis oder fehlt `INSTALLATION_ID` bei globaler Abweichung: kein `READY` | Ereignis fehlt; Ereignis in fremder Kette; `READY` trotz Fehler; `ALLOW` erzeugt ein Ereignis; `tenantId` fehlt |

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-267` Nr. 11 a), b), d), `SPEC-276`, `SPEC-277`, `SPEC-293` | TA-8 |
| Nr. 11 c) (1) und (2) | TA-9; Verbindungen: slice-511, slice-512, slice-723; Zielbindung: slice-720 |
| Nr. 11 c) (3) und (4) | TA-8, TA-10 |
| Nr. 11 e), h) | TA-8: kein Schlüssel und kein Feld dafür; `SEC-17` (k): slice-512 |
| Nr. 11 f), g), i), `SPEC-428` Nr. 1 und Nr. 3 e) | TA-10 |
| `SPEC-155` Nr. 4 | TA-10: Bericht des Testlaufs |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Weg | Konfiguration · Code · beide gleich · beide verschieden |
| Bereich | global · Ziel · Verbindung mit · ohne Aufbau · unbekannt; Paare global und enger |
| Wert | Voreinstellung · lockerer · strenger · ungültig; Begründung gültig · ungültig · fehlt |
| Kette | aktiver · gesperrter · gelöschter · später angelegter Mandant · Installation mit · ohne `INSTALLATION_ID` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat TA-8 bis TA-10 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md)
und [slice-578](../in-progress/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) liegen in
`done/`; slice-578
baut die Kette der Installation und den Anhang im Startschritt. Kein Slice in `in-progress/` nennt in §3
`KeycloakTarget.kt`, `Basiskomposition.kt` oder `blf-engine`, und der Nutzer hat den Bau freigegeben. Die Freigabe
gibt allein er; sie steht aus. Er wartet nicht auf die Closure von `wave-004-kern`.

**Bindung nach außen:** in `done/`, bevor [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
(ZG-11 braucht `OFF` je Ziel) und [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) beginnen, und
vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Einstellung und Audit gehen nicht in einem Review durch;
  die Naht liegt vor dem dritten Liefer-Punkt.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis slice-510 ruft kein produktiver Weg die Operation bei der Anlage eines Mandanten. Die Closure prüft, dass sein
  Plan sie nennt. — **Ausgang:** bei der Closure.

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
