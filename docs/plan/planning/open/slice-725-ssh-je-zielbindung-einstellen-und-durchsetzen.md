# Slice slice-725: SSH je Zielbindung einstellen und durchsetzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b),
e), Boundary (SSH-Abweichung), Boundary (SSH, Wechsel des Schlüssels), Negative (SSH) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), i), j) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) c), i) ·
[ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md)

**Berührte Spec-Stellen:** `SPEC-357` Nr. 1 und Nr. 2 b) · `SPEC-675` Nr. 5 (`peerTrust.ssh`) · `SPEC-440` Nr. 6 ·
`SPEC-678` Nr. 1 (SSH je Ziel, Nachweis der Transportabsicherung) · `SPEC-1005` Nr. 3 und Nr. 7 · `SPEC-1006` ·
`SPEC-1007` · `SPEC-267` Nr. 11 b), f), h) und i) · `SPEC-428` Nr. 1 und Nr. 3 a), e) · `SPEC-120` · `SPEC-123` ·
`SPEC-202` Nr. 10 · `SPEC-682` (`PRV-CT-207` ohne die Stilllegung, `PRV-CT-208` ohne die Nachfolgerin, fehlender Fall
`PTC-CT-30` aus `PRV-CT-212`, `ssh` aus `PRV-CT-87`, `PTC-CT-30`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Betreiber hinterlegt je Gerät, an welchem Schlüssel oder welcher ausstellenden Stelle es zu erkennen
ist, ohne Neustart. Ein Connector sendet weder Benutzernamen noch Anmeldung an ein Gerät, das sich nicht so ausweist.

**Herkunft:** am 2026-12-24 mit [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) angelegt, zweiter von zwei Slices.
Er ist kein Teil des bisherigen [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
Die Baufreigabe gibt allein der Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Prüfung von Schlüssel und Zertifikat, Angebot und `SSH_KEY` — geliefert mit
  [slice-724](slice-724-ssh-gegenstelle-pruefen-und-schluesselart-ssh-key.md).
- Einstellung nach einer Ablösung (Nachfolgerin aus `PRV-CT-208`) —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md); erst dort gibt es eine Ablösung. Ebenso der leere
  Prüfwert in `RETIRED`.
- Warten nach gescheiterter Prüfung — geliefert mit [slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md);
  hier prüft SB-2 allein, dass ein wartender Entzug nach der Übergabe weiterläuft.
- TLS je Zielbindung — mit `BindingView.peerTrust` und `PeerTrust.tls` geliefert mit
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md).
- Absicherung für eine eigene Lesung der Fachdomäne (`peerSecurity`) —
  [slice-729](slice-729-absicherung-einer-eigenen-lesung-der-fachdomaene.md), direkt danach.
- Folge eines fehlenden Falls `PTC-CT-29` und Ablauf der wartenden Aufträge — geliefert mit
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-10 bis TB-14); hier kommt der zweite Fall
  hinzu.
- SSH für `iam` — nach [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) gibt es dort keinen Weg.
- Beweis mit einer echten SSH-Bibliothek — ihn liefert der erste Connector, der `PTC-CT-30` fährt. Eine
  SSH-Bibliothek allein für den Test wäre eine neue Abhängigkeit.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Zuordnung und Session:** `ssh` je Gegenstelle in der Zuordnung, `TargetSession.endpoints[].ssh` und
      `TargetSession.ssh`, `PeerTrust.ssh`; SB-1, SB-2, SB-6, SB-8, SB-9 und SB-12 sind grün, ihre Mutationen rot.
- [ ] **Abweichung:** `BindingTransport.ssh` mit Prüfung beim Start, Bericht `sshDeviations` und Audit; SB-3,
      SB-4 und SB-7 sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag und Dokumentation:** SB-5, SB-10 und SB-11 sind grün, ihre Mutationen rot. Die
      Betreiberanleitung sagt: Den Schlüssel eines Geräts über einen vertrauenswürdigen Weg lesen, nie beim ersten
      Verbinden übernehmen; Zertifikate mit kurzer Laufzeit ausstellen, weil kein Rückruf geprüft wird, und ein
      verlorenes Gerät durch Entfernen der Stelle sperren; ein Schlüsselwechsel braucht keinen Neustart, eine
      Abweichung schon. Die Anwenderdokumentation sagt zu `peerTrust`: Er zeigt Änderungen, keine Lockerungen; gelesen
      wird nach jeder Übergabe und nach jedem Start, sobald die erste Übergabe gelungen ist; ein leeres `accessId` ist
      keine Änderung; `tls` wird erst verglichen, wenn alle Instanzen neu gestartet sind. Die Connector-Dokumentation
      nennt die Pflichten aus „SSH je Ziel“.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile der Bibliothek und aus slice-720 und slice-724 bleiben grün, auch G-1 bis
      G-3 und G-4 mit der Ausnahme aus slice-667. Der Fake-Connector führt dafür `PTC-CT-29` und `PTC-CT-30` als
      bestanden (`SPEC-682`, Einleitung). Aus „Übrige Nachweise bis zu ihrem Slice“ (slice-839) entfällt der Teil zu
      `PTC-CT-30`.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/OperatorBindings.kt`, Bericht der Initialisierung in `blf-api` | update | `ssh` an der Gegenstelle einer Bindung mit `DOMAIN_TARGET` und in `DomainTargetAccess`; `sshDeviations` |
| `blf/ports/blf-provisioning-api/` <!-- d-check:ignore (geplante Datei) --> | update | `BindingTransport.ssh`, `TargetSession.ssh`, `ssh` in `TargetSession.endpoints`, `PeerTrust.ssh` |
| `blf/core/blf-security/`: `OperatorBindingValidation.kt`, `OperatorBindingCodec.kt`, `OperatorBindingChanges.kt` | update | Prüfung nach `SPEC-357` Nr. 2 b), Speichern, Audit ohne den Eintrag |
| `blf/core/blf-security/src/main/`, `blf/core/blf-engine/src/main/` | update | Startschritt, Ereignis und Bericht der Abweichung mit dem Bereich `binding:<bindingId>` |
| `blf/core/blf-provisioning/src/main/` <!-- d-check:ignore (geplante Datei) --> | update | `SshSecurity` je Session, Lesen des übernommenen Stands bei jeder Frage; Prüfwert über alle Gegenstellen in der Lesesicht; Nachweis zu `PTC-CT-30` vor Freigabe und Session |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-207`, `PRV-CT-208`, `PTC-CT-30` aus `PRV-CT-212`, `ssh` aus `PRV-CT-87` |
| Connector-Vertrag des Testkits der Bibliothek, Beispiel-Connector mit nachgestellter SSH-Verbindung | update | `PTC-CT-30`; der Beispiel-Connector trägt je Mutation den Fehler |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/betrieb-transportabsicherung.md`, `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne, C der Connector-Vertrag am Beispiel-Connector.
Beide laufen in `make contract-test`, B auch in `make test`. Der Wortlaut der Fälle steht in `SPEC-682`.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| SB-1 Übergabe | B, `PRV-CT-207`, Übergabe | Jeder dort genannte Eintrag ist `OPERATOR_BINDING_INVALID` ohne Inhalt im Fehler, der Stand bleibt; eine Gegenstelle ohne `ssh` macht die Übergabe nicht ungültig | Privater Schlüssel im Fehlertext |
| SB-2 Wechsel | B, `PRV-CT-207`, Wechsel | Eine Übergabe wirkt ab der nächsten Verbindung, auch in laufender Session, über eine zweite Instanz und beim Entfernen der ganzen Zuordnung. Scheitert das Lesen, scheitern beide Fragen. Wird der fehlende Schlüssel ergänzt, läuft der wartende Entzug ohne Neustart, Entscheidung und Freigabe bis `VERIFIED`; `accessId` gleich, ein `OPERATOR_BINDING_CHANGE`; kein erhaltener Schlüssel im Stand | Schlüssel beim Start oder je Session festgehalten; Fehler beim Lesen gilt als Zusage oder als fehlender Schlüssel |
| SB-3 Start | B, `PRV-CT-208`, Start | Jede Abweichung ohne und mit ungültiger Begründung und zwei verschiedene Einträge derselben Zielbindung: Die Initialisierung scheitert mit `TRANSPORT_CONFIGURATION_INVALID`, auch ohne bestehende Zielbindung | Begründung nicht geprüft |
| SB-4 Bericht | B, `PRV-CT-208`, Bericht | Je Einstellung ein `SECURITY_POLICY_RELAXED` in der Kette ihres Mandanten und ein Eintrag in `sshDeviations`, auch für einen erst nach dem Start angelegten Mandanten; keiner für die anderen Bindungen; ohne Ereignis kein `READY` | Ereignis oder `tenantId` fehlt |
| SB-5 Durchsetzung | C, `PTC-CT-30` | Jede dort genannte Gegenstelle in `read`, `list` und `apply` mit dem dortigen Ergebnis; jede eingespielte Verletzung wird rot. Nicht anwendbare Zeilen stehen mit Grund im Nachweis | Connector fragt nicht; fragt nach der Anmeldung; behält die erste Antwort; bietet `ssh-rsa`, eine weitere MAC oder Kompression an; prüft beim Erneuern nicht; teilt die Verbindung zwischen Zielbindungen; sendet Passwort trotz `DENY` |
| SB-6 Prüfung an der Session | B, `PRV-CT-207`, Prüfung | Die Beispiele aus slice-724 über `session.ssh`; der Schlüssel der zweiten Zielbindung gilt an der ersten nicht | Stand ohne Zielbindung gelesen; `session.ssh` nimmt jeden Schlüssel an |
| SB-7 Abweichung je Zielbindung | B, `PRV-CT-208`, Bericht | Allein die erste Session nennt RSA und `passwordLogin`; RSA 2048 gilt dort, RSA 1024 nicht; die zweite trägt die Voreinstellung | Eintrag gilt für alle Zielbindungen |
| SB-8 Prüfwert ändert sich | B, `PRV-CT-207`, Lesesicht; fester Wert als Zusatz nach `SPEC-675` Nr. 5 f) | `peerTrust.ssh` ändert sich, wenn ein Schlüssel oder eine Stelle hinzukommt, entfällt oder zwischen zwei Gegenstellen wechselt, auch an einer, die `target.endpoint` nicht nennt; `accessId` und `version` bleiben. Gleiche Gegenstellen und Schlüssel in einem zweiten Mandanten und in einer zweiten Fachdomäne: je ein anderer Wert. An einem Beispiel gleicht der Wert dem vorab nach der Festlegung berechneten | Allein die Gegenstelle aus `target.endpoint` geht ein; Zuordnung zur Gegenstelle fehlt; `authorities` fehlen; `tenantId` oder `domainId` fehlt; `accessId` wechselt mit dem Schlüssel |
| SB-9 Prüfwert bleibt gleich | B, `PRV-CT-207`, Lesesicht | Gleich bei anderer Reihenfolge, doppeltem Eintrag, anderem Kommentar, anderem Leerraum zwischen Verfahren und Base64, soweit die Übergabe ihn annimmt, anderer Schreibweise von `host`, neuer `SecretRef` und über eine zweite Instanz mit gelungener Übergabe; nach einer Rückkehr der frühere Wert. Ohne `ssh` und ohne Zuordnung leer. Weder Schlüssel noch weitere Adresse stehen in der Sicht; ohne `READ` `ACCESS_DENIED` | Reihenfolge, Kommentar, Wiederholung oder Schreibweise von `host` geht ein; Zeichenfolge statt des Schlüssels geht ein; Zufallswert je Lesen oder Instanz; Sicht nennt einen Schlüssel oder eine weitere Adresse |
| SB-10 Nachweis fehlt für SSH | B, `PRV-CT-212`, Freigabe, Entfallener Nachweis und Je Konfiguration | `PTC-CT-29` bestanden, die Angabe der Komposition je aus dem `ConnectorEvidence` gebildet, je eigener Lauf ohne `PTC-CT-30`, mit einer nicht bestandenen Zeile und mit `notApplicable` ohne Grund: Freigabe und entfallener Nachweis verlaufen wie TB-10 und TB-11 (slice-720). Ein Connector, der nur TLS verwendet und `PTC-CT-30` weder bestanden noch mit Grund als nicht anwendbar führt, gilt ebenso als ohne Nachweis. Hat von zwei Konfigurationen allein eine beide Fälle, wird allein ihre Bindung gelesen und beschrieben | `PTC-CT-30` wirkt nicht, je bei der Freigabe und vor der Session; einer der zwei Fälle genügt |
| SB-11 Nicht anwendbar mit Grund | B, `PRV-CT-212`, Zählt als bestanden | `PTC-CT-30` mit Grund `notApplicable`, eigener Lauf beide Fälle mit Grund: Freigabe gelingt, Aufträge laufen | `notApplicable` mit Grund zählt nicht; mindestens ein Fall muss ausgeführt sein |
| SB-12 Schlüssel vor der Übergabe | B, `PRV-CT-87`, Lesesicht | Je nach Neustart, Restore mit und ohne Angabe: Vor ihrer Übergabe zeigt die Instanz `peerTrust.ssh` leer, während eine zweite mit gelungener Übergabe den Wert zeigt; nach der eigenen zeigen beide denselben | Sicht bildet den Wert aus der gespeicherten Zuordnung |

SB-6 und SB-7 kommen zu den Zellen aus der Entscheidung hinzu, weil diese Teilfälle sonst keinen Träger hätten.

**Satztabelle zu `SPEC-678` Nr. 1, „SSH je Ziel“, und den übrigen Stellen:**

| Stelle | Ausgang |
|---|---|
| Stand der Zuordnung bei jeder Frage; Abweichung aus dem Eintrag, sonst Voreinstellung | SB-2, SB-6, SB-7 |
| Prüfung beim Start | SB-3 |
| Eintrag der Vorgängerin gilt nicht für die Nachfolgerin | [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), „SSH nach der Ablösung“ |
| Pflichten des Connectors: Angebot, erneute Frage, Schlüsselaustausch, keine andere Quelle, Erneuern, Wiederverwendung, Anmeldung, Ergebnis | SB-5 |
| `SPEC-357` Nr. 2 b), `SPEC-1005` Nr. 3 | SB-1, SB-2 |
| `SPEC-1005` Nr. 7, `SPEC-267` Nr. 11 b), f), h), `SPEC-428` Nr. 1 und Nr. 3 e) | SB-3, SB-4, SB-7 |
| `SPEC-267` Nr. 11 i), keine Änderung zur Laufzeit | Ausnahme: `bindingTransport` hat keinen Weg nach dem Start; prüft das Review |
| `SPEC-202` Nr. 10 | Ausnahme: Zuständigkeit im Betrieb, steht in der Betreiberanleitung |
| `SPEC-675` Nr. 5 f), `peerTrust.ssh`: Bildung über alle Gegenstellen; leer ohne `accessId` oder `ssh`; Reihenfolge, Wiederholung, Kommentar und Schreibweise | SB-8; SB-9 |
| `SPEC-675` Nr. 5 f), `peerTrust.tls`; leer in `RETIRED` | [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-9); [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), „Prüfwert nach der Stilllegung“ |
| `SPEC-675` Nr. 5 f), Lesesicht vor der Übergabe: `ssh` | SB-12 |
| `SPEC-678` Nr. 1, „Nachweis der Transportabsicherung“: `PTC-CT-30`, beide Fälle zusammen; übrige Sätze | SB-10, SB-11; [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-10 bis TB-14) |
| Fitness Function [ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) (`make contract-test`) | `PRV-CT-207`: SB-1, SB-2, SB-6; `PRV-CT-208`: SB-3, SB-4; `PTC-CT-30`: SB-5 |
| Fitness Function: SSH-Bibliothek in einem Modul | [slice-724](slice-724-ssh-gegenstelle-pruefen-und-schluesselart-ssh-key.md) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| `ssh` der Gegenstelle | fehlt · leer · ein Schlüssel · mehrere · Stelle · ungültig; gleiche Gegenstelle zweimal, gleich · verschieden · einmal genannt |
| Stand | unverändert · Schlüssel ergänzt · entfernt · Zuordnung entfernt · Lesen scheitert; eine · zwei Instanzen; vor · während der Session |
| Abweichung | keine · je Verfahren · Passwort; mit · ohne Begründung; Zielbindung besteht · entsteht später |
| Prüfwert | leer ohne Zuordnung · ohne `ssh`; Eintrag hinzu · entfernt · gewechselt · nur anders geschrieben; Schlüssel · Stelle; Gegenstelle in · außerhalb von `target.endpoint` |
| Nachweis | `PTC-CT-29` · `PTC-CT-30`, je bestanden · fehlt · `notApplicable` mit · ohne Grund, je Paar |
| Mandant | derselbe · anderer · später angelegt |
| Gegenstelle | nach `PTC-CT-30`; `read` · `list` · `apply` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat SB-1 bis SB-12 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. SB-10 bis SB-12 sind noch ungeprüft.

**Start** (`next` → `in-progress`): [wave-004-kern](../wave-004-kern.md),
[slice-724](slice-724-ssh-gegenstelle-pruefen-und-schluesselart-ssh-key.md),
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) und
[slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) liegen in `done/`. Kein Slice in `in-progress/`
nennt in §3 `blf-provisioning` oder `blf-security`, und der Nutzer hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-729](slice-729-absicherung-einer-eigenen-lesung-der-fachdomaene.md)
beginnt, damit vor [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md), vor
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) und vor jedem Connector, der
unmittelbar gegen `TargetConnector` gebaut wird. Kein Release der Bibliothek ohne diese Felder
([ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md)) und keines vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bibliothek und Connector-Vertrag gehen nicht in einem
  Review durch; die Naht liegt vor dem dritten Liefer-Punkt.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Im Repository prüft SB-5 allein einen Beispiel-Connector mit nachgestellter Verbindung. Wie sich eine echte
  SSH-Bibliothek und ein Netzgerät verhalten, zeigt erst der erste Connector mit `PTC-CT-30`. — **Ausgang:** bei der
  Closure.
- Fremden Code im Prozess kann die Bibliothek nicht zwingen; der Vertragsfall belegt die Durchsetzung nur an
  Connectoren, die ihn fahren. — **Ausgang:** bei der Closure.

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
