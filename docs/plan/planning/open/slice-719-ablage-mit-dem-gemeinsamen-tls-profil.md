# Slice slice-719: Ablage verwendet das gemeinsame TLS-Profil

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a) ·
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) Nr. 4

**Berührte Spec-Stellen:** `SPEC-267` Nr. 1 (c), Nr. 3 bis Nr. 7 · `SPEC-277` · `SPEC-411` · `SPEC-057` (`SEC-17` (e),
(f), (q) an der Ablage)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die Ablage nimmt eine Datenbank an, deren Zertifikat mit PKCS#1 und SHA-256 signiert ist, wie es die
Spezifikation in der Voreinstellung zulässt. Das Profil steht nur noch an einer Stelle.

**Herkunft:** am 2026-12-24 mit [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) angelegt. Heute
weist die Ablage jede solche Kette ab ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-50);
das ist strenger als die Spezifikation, keine Sicherheitslücke. Die Baufreigabe gibt allein der Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Profil und Umsetzung — geliefert mit
  [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md).
- Abweichungen für die Verbindung `archive` —
  [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md) prüft sie; liegt er vorher in `done/`,
  übergibt die Komposition hier den geltenden Wert, sonst zieht er sie nach.
- Weitere Datenbankverbindungen — [slice-723](slice-723-datenhaltung-mit-dem-gemeinsamen-tls-profil.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ablage:** `blf-archive-postgresql` nimmt `TransportSecurity` von der Komposition; `ArchiveTlsProfile` und
      die Listen in `ArchiveJdbcSocketFactory` entfallen. TC-1 und TC-2 sind grün, ihre Mutationen rot.
      [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt R-50 als aufgelöst.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle in `ArchiveSocketProfileTest`, `ArchiveTrustProfileTest`, `ArchiveConnectionTest` und
      `ArchiveIntegrationTest` bleiben mit ihrer Aussage; zieht einer nach `blf-security`, nennt ihn „Fall → Ziel“
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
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
| `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/archive/postgresql/ArchiveTlsProfile.kt` | entfällt | Nachbau des Profils |
| `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/archive/postgresql/ArchiveJdbcSocketFactory.kt`, `ArchiveSession.kt`, `JdbcArchiveSessions.kt`, `PostgresArchive.kt` | update | `TransportSecurity` statt eigener Listen |
| `blf/adapters/driven/blf-archive-postgresql/src/test/`, `blf/adapters/driven/blf-archive-postgresql/src/integration/` | update | TC-1, TC-2; Umstellung |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, Ablage in den Fixtures der E2E-Läufe und der Messung | update | Übergabe der Umsetzung |
| `docs/user/betrieb-transportabsicherung.md` | update | PKCS#1 in Zertifikaten der Ablage zugelassen |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

TC-1 und TC-2 laufen in `make test` am Socket und in `make integration-test-blf-archive-postgresql` an PostgreSQL.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| TC-1 Zertifikatssignatur | `SEC-17` (f) an der Ablage | Kette mit PKCS#1 und SHA-256 aufgebaut, mit SHA-1 abgewiesen | Verfahren ohne PKCS#1 |
| TC-2 Übriges Profil | `SEC-17` (e), (q) an der Ablage | RSA 2048 und eine Gegenstelle allein mit Suite, Gruppe oder Verfahren außerhalb des Profils: wie bisher abgewiesen | Socket ohne Profil |

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-267` Nr. 1 (c): Profil an der Datenbank der Ablage | TC-2 |
| Nr. 5, `SPEC-277` | TC-1 |
| Nr. 6, Nr. 7 | TC-2; Name, Kette und Rückruf: Bestand in `ArchiveIntegrationTest` |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Kette | SHA-1 · PKCS#1 mit SHA-256 · ECDSA |
| Endzertifikat | RSA 2048 · 3072 · EC |
| Angebot der Gegenstelle | im Profil · je Suite, Gruppe, Verfahren außerhalb |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat TC-1 und TC-2 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 `blf-archive-postgresql` oder `Basiskomposition.kt`, und
der Nutzer hat den Bau freigegeben. Die Freigabe gibt allein er; sie steht aus. Er wartet nicht auf die Closure von
`wave-004-kern`, weil er nichts aus ihr voraussetzt.

**Bindung nach außen:** in `done/` vor dem ersten Release. Er ist unabhängig von slice-718, slice-720 und slice-721.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Umbau verlangt eine Änderung an `SPEC-411` oder am
  Ablage-Port.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Der JDBC-Treiber baut seinen Socket selbst um; ob die Umhüllung aus slice-717 dabei wirkt, zeigt erst TC-2 an
  PostgreSQL. — **Ausgang:** bei der Closure.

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
