# Slice slice-724: SSH-Gegenstelle prüfen und Zugangsdaten mit SSH-Schlüssel

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b),
e), Negative (SSH) · [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f),
i) · [LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) Nr. 3 bis Nr. 8

**Berührte Spec-Stellen:** `SPEC-1005` Nr. 1 bis Nr. 6 · `SPEC-1006` · `SPEC-1007` · `SPEC-095` f) · `SPEC-141` Nr. 3
· `SPEC-187` Nr. 13 · `SPEC-107` · `SPEC-251` Nr. 36 bis Nr. 43 · `SPEC-500` (`SPV-CT-01`) · `SPEC-682` (`PRV-CT-207`,
Teil „Prüfung“ ohne die zweite Bindung; `PRV-CT-208`, Angebot mit Abweichung)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die Bibliothek entscheidet, ob der Schlüssel oder das Zertifikat eines Geräts zu dem gehört, was der
Betreiber hinterlegt hat, und welche Verfahren zulässig sind, ohne eine SSH-Bibliothek zu kennen. Ein `SecretProvider`
kann dazu einen Benutzernamen mit SSH-Schlüssel liefern.

**Herkunft:** am 2026-12-24 mit [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) angelegt, erster von zwei Slices.
Die Baufreigabe gibt allein der Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schlüssel und Stellen in der Zuordnung des Betreibers, `BindingTransport.ssh`, `TargetSession.ssh`, Bericht, Audit
  und Connector-Vertrag — [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md). Bis dahin ruft
  allein der Test `createSsh`.
- TLS — [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) und
  [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md).
- SSH für `iam` — nach [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) gibt es dort keinen Weg.
- Zertifikate nach X.509 über SSH und eine Rückrufprüfung — nach [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md)
  Nr. 7 nicht vorgesehen, bis ein Ziel sie verlangt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Prüfung und Angebot:** `SshSecurity`, `SshPolicy`, `SshEndpoint`, `SshOffer` und
      `TransportSecurityFactory.createSsh` in `blf-api`, umgesetzt in `blf-security`; SA-1 bis SA-3, SA-5 und SA-6 sind
      grün, ihre Mutationen rot.
- [ ] **Zugangsdaten:** `SSH_KEY` als fünfte Art in `SecretValue`, im Vertragslauf des Testkits und im
      `SecretProvider` der Referenzanwendung; SA-4 ist grün, ihre Mutation rot.
      `docs/user/eigenen-adapter-schreiben.md` nennt die Art.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle zu den vier bisherigen Arten (`SecretValueTest`, `DateiSecretProviderTest`, `SPV-CT`)
      und alle Fälle aus slice-717 bleiben grün.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert (`make port-signaturen-check`).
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/TransportSecurity.kt` <!-- d-check:ignore (geplante Datei) --> | update | `createSsh` mit den vier Typen nach `SPEC-1005` Nr. 2; die Datei legt slice-717 an |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Secrets.kt` | update | `SecretValue.SshKey`; KDoc nennt fünf Arten |
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/transport/` <!-- d-check:ignore (geplante Datei) --> | update | Lesen von Schlüssel und OpenSSH-Zertifikat, Vergleich je Gegenstelle, Angebot, allein mit dem JDK |
| `blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/transport/` <!-- d-check:ignore (geplante Datei) --> | neu, update | SA-1 bis SA-3, SA-5 und SA-6 |
| `blf/core/blf-security/src/test/resources/ssh/` <!-- d-check:ignore (geplante Datei) --> | neu | mit OpenSSH erzeugte öffentliche Schlüssel und Zertifikate, daneben Version und Aufruf; kein privater Schlüssel |
| `blf/ports/blf-api/src/test/kotlin/io/github/pt9912/openiam/blf/api/SecretValueTest.kt`, `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/SecretProviderContract.kt` | update | SA-4, Textform und `SPV-CT-01` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/DateiSecretProvider.kt`, `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/DateiSecretProviderTest.kt` | update | SA-4 am Dateiformat nach `SPEC-187` Nr. 13 a) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/eigenen-adapter-schreiben.md` | update | zweiter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Träger U ist der Unit-Test in `blf-security` gegen Dateien aus OpenSSH mit steuerbarer Uhr, Z der Test der
Zugangsdaten, beide in `make test`; `SPV-CT-01` läuft auch in `make contract-test`. U führt die Beispiele von
`PRV-CT-207` „Prüfung“; an der Session der Bibliothek und in `make contract-test` laufen sie mit slice-725 (SB-6).
Zuerst entstehen SA-4 und die Beispiele zu SA-1 und SA-2, danach der Bau.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| SA-1 Schlüssel | U, `PRV-CT-207`, Prüfung | Zwei Gegenstellen: angenommen allein die hinterlegten Schlüssel dieser Gegenstelle, auch zwei nebeneinander. Schlüssel der anderen, Gegenstelle ohne Eintrag, RSA 3072 ohne Abweichung und nicht lesbare Bytes: falsch | Erster Schlüssel angenommen; Vergleich ohne Gegenstelle |
| SA-2 Zertifikat | U, `PRV-CT-207`, Prüfung | Allein das gültige wird angenommen. Abgelaufen, noch nicht gültig, anderer Name, ohne Namen, Benutzerzertifikat, fremde Stelle, verändertes Byte und kritische Option: falsch | je einzeln entfernt: Signatur, Name, Zeit, Art, kritische Option |
| SA-3 Angebot | U, `PRV-CT-207`, `PRV-CT-208` | Allein die Verfahren nach `SPEC-1005` Nr. 1 in dieser Reihenfolge, danach die der Abweichung; `hostKey` allein Arten mit hinterlegtem Schlüssel oder Stelle, sonst leer; `rekeyAfter` und `rekeyBytes` nach Nr. 5 | RSA immer genannt; Arten nicht gefiltert |
| SA-4 Zugangsdaten | Z, `SPV-CT-01` | `SSH_KEY` gelesen, je Referenz genau ihr Wert; Textform ohne Wert und Namen. Fehlender Schlüssel der Datei: `resolve` scheitert, die Meldung nennt keinen Inhalt | Benutzername in der Textform |
| SA-5 Eigener Schlüssel | U, Zusatz nach `SPEC-1005` Nr. 6 | ECDSA und Ed25519 zulässig; RSA 3072 allein mit `RSA_SHA2`; RSA 1024 nie | RSA ohne Abweichung zulässig; Länge nicht geprüft |
| SA-6 Stand je Frage | U, Zusatz nach `SPEC-1005` Nr. 2 | `endpoints` liefert zwischen zwei Fragen einen anderen Stand: Die zweite Antwort folgt ihm. Kein Stand: ohne Eintrag. `endpoints` scheitert: `offer` und `acceptsHostKey` scheitern | Stand beim Bau festgehalten; Fehler gilt als falsch |

SA-5 und SA-6 kommen zu den Zellen aus der Entscheidung hinzu, weil diese Sätze sonst keinen Träger hätten.

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-1005` Nr. 1 a) bis e), Nr. 5 | SA-3 |
| Nr. 2 Vertrag; Stand je Aufruf; Ausnahme | SA-6 |
| Nr. 3 Form der Einträge, `host` ohne Groß- und Kleinschreibung, `port`; `ssh-rsa` allein mit `RSA_SHA2` | SA-1; Abweisen bei der Übergabe: slice-725 (SB-1) |
| Nr. 4 a) und b), letzter Absatz | SA-1, SA-2; kein Weg hinterlegt den Schlüssel: slice-725 (SB-2) |
| Nr. 6 | SA-5 |
| Nr. 7, `SPEC-1006`, `SPEC-1007` | Wirkung auf das Angebot: SA-3; Prüfung, Bericht, Audit: slice-725 (SB-3, SB-4) |
| `SPEC-095` f), `SPEC-141` Nr. 3, `SPEC-187` Nr. 13 | SA-4 |
| `SPEC-251` Nr. 36 bis Nr. 43 | Ausnahme: Abgleich mit der Richtlinie, prüft das Review; die Mengen prüft SA-3 |
| Fitness Function [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md): unbekannter Schlüssel; Name, Gültigkeit, Art, Signatur; andere Gegenstelle | SA-1, SA-2 in `make test`; in `make contract-test` mit slice-725 (SB-6) |
| Fitness Function: Modul bindet eine SSH-Bibliothek ein (`make architecture-check`) | `ARCH-NEG-10`, bestehende Regel; Probe in der Wegwerfkopie: SSH-Koordinate in der Build-Datei von `blf-security` |
| übrige Zeilen der Fitness Function | [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Hinterlegt | nichts · ein Schlüssel · zwei · Stelle · Schlüssel und Stelle; an dieser · an der anderen Gegenstelle |
| Angeboten | ECDSA 256, 384, 521 · Ed25519 · RSA 1024, 2048, 3072 · Zertifikat · nicht lesbar |
| Zertifikat | je Fall aus SA-2 · gültig |
| Abweichung | keine · je einzeln · alle |
| Stand | unverändert · geändert · fehlt · Lesen scheitert |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat SA-1 bis SA-6 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [wave-004-kern](../wave-004-kern.md) und
[slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) liegen in `done/`. Kein Slice in
`in-progress/` nennt in §3 `blf-security`, `Secrets.kt` oder `DateiSecretProvider.kt`, und der Nutzer hat den Bau
freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md)
beginnt, und vor dem ersten Release der Bibliothek.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Prüfung und Schlüsselart gehen nicht in einem Review durch;
  die Naht liegt zwischen den beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.
- `in-progress` → `open` (blockiert): Das JDK 21 oder 25 liest eine Schlüsselart nach `SPEC-1005` Nr. 1 b) nicht;
  dann entscheidet der Architect.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Gemessen ist das Lesen von Zertifikaten allein mit JDK 21 und OpenSSH 9.6p1, Stelle ECDSA P-256. JDK 25, andere
  Stellen und andere Hersteller sind offen; SA-2 deckt beide JDK-Stände ab. — **Ausgang:** bei der Closure.
- Bis slice-725 hat die Prüfung keinen produktiven Aufruf. — **Ausgang:** bei der Closure.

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
