# Slice slice-720: TLS je Zielbindung für andere Fachdomänen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b),
e), Boundary (TLS-Abweichung), Negative (TLS-Abweichung) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), i), j) ·
[ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md)

**Berührte Spec-Stellen:** `SPEC-678` Nr. 1 (TLS je Ziel, Nachweis der Transportabsicherung) · `SPEC-677` Nr. 2 a) ·
`SPEC-675` Nr. 5 (`peerTrust.tls`) · `SPEC-267` Nr. 1 a) und Nr. 11 b), c), f), i) · `SPEC-428` Nr. 1 und Nr. 3 a) ·
`SPEC-682` (`PRV-CT-205` ohne Session (d), `PRV-CT-212` ohne `PTC-CT-30`, `tls` aus `PRV-CT-87`, `PTC-CT-29`) ·
`SPEC-082` (`ARCH-NEG-38`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Betreiber legt je Ziel fest, welchen Zertifizierungsstellen ein Connector traut und welche Abweichung
gilt. Die Bibliothek prüft das beim Start und gibt dem Connector eine fertige Einstellung; er sendet keine
Zugangsdaten an eine Gegenstelle, die sie nicht erfüllt. Einen Connector, der das nicht nachgewiesen hat, ruft die
Bibliothek nicht auf.

**Herkunft:** am 2026-12-24 mit [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) angelegt. Er ist
kein Teil des bisherigen [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der
Operator hat den Bau nicht freigegeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Profil, Prüfung, Bericht und Audit für `global` und `iam` — geliefert mit
  [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) und
  [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (ZG-11).
- SSH: `BindingTransport.ssh`, `TargetSession.ssh` und `ssh` an der Gegenstelle —
  [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md), direkt danach. Dort kommt auch
  `PeerTrust.ssh` hinzu. Bis dahin haben `BindingTransport` und `PeerTrust` allein die Angaben für TLS.
- Einstellung nach einer Ablösung (TB-6, `PRV-CT-205` Session (d)) —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md); erst dort gibt es eine Ablösung. Ebenso der leere
  Prüfwert in `RETIRED`.
- Folge eines fehlenden Falls `PTC-CT-30` und die Regel für beide Fälle zusammen —
  [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md); erst dort gibt es den Fall.
- Warten nach gescheiterter Prüfung — geliefert mit [slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md).
- Umsetzung in Connectoren externer Fachdomänen — sie liegen außerhalb dieses Repositories; hier entsteht der
  Vertragsfall, gegen den sie laufen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Einbindung und Session:** `trustAnchors` und `bindingTransport` an `ConnectorBinding`,
      `TargetSession.transport`, Prüfung beim Start, `BindingView.peerTrust` mit `tls`; TB-1, TB-2, TB-8, TB-9 und
      TB-15 sind grün, ihre Mutationen rot.
- [ ] **Bericht und Audit:** Bereich `binding:<bindingId>`; TB-3 ist grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag, fehlender Nachweis und Dokumentation:** TB-4, TB-5, TB-7 und TB-10 bis TB-14 sind
      grün, ihre Mutationen rot. Die Connector-Dokumentation sagt, wie ein Connector `clientContext` je Gegenstelle
      verwendet und was gilt, wenn sein Client keinen `SSLContext` annimmt. Sie sagt auch: Eine Zeile ist nur dann
      nicht anwendbar, wenn es ihren Gegenstand am Ziel nicht gibt, nicht weil der Client sie nicht erfüllen kann. Die
      Betreiberanleitung sagt: Ohne den Nachweis liest und schreibt die Bibliothek im Ziel nicht, und ein geschuldeter
      Entzug bleibt dort offen, bis eine Umsetzung mit Nachweis eingebunden ist.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile der Bibliothek und aus slice-717 und slice-718 bleiben grün, auch G-1 bis
      G-3 und G-4 mit der Ausnahme aus slice-667. Der Fake-Connector führt dafür `PTC-CT-29` als bestanden (`SPEC-682`,
      Einleitung). Aus „Übrige Nachweise bis zu ihrem Slice“ (slice-839) entfällt der Teil zu `PTC-CT-29`; von NW-4
      (slice-839) ersetzt TB-11 den Ausgang `QUARANTINED`, und WE-7 (slice-840) gilt danach allein für einen Nachweis,
      dem nicht dieser Fall fehlt.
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
| `blf/ports/blf-provisioning-api/` <!-- d-check:ignore (geplante Datei) --> | update | `ConnectorBinding.trustAnchors`, `bindingTransport`, `BindingTransport`, `TargetSession.transport`, `BindingView.peerTrust` mit `PeerTrust.tls` |
| `blf/core/blf-provisioning/src/main/` <!-- d-check:ignore (geplante Datei) --> | update | Startschritt, geltender Wert je Zielbindung, Einstellung in jeder Session; Prüfwert über die geltenden Anker in der Lesesicht; `TransportSecurityFactory` als Vertrag; Prüfung des Nachweises vor Freigabe und Session, Befund in `findings` und Bericht |
| `blf/core/blf-security/src/main/`, `blf/core/blf-engine/src/main/` | update | Bereich `binding:<bindingId>` in Bericht und Audit |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-205`, `PRV-CT-212`, Lesesicht aus `PRV-CT-87`; Nachweis zu `PTC-CT-29` am Fake-Connector |
| Connector-Vertrag des Testkits der Bibliothek mit `TestPki`, Beispiel-Connector mit `HttpClient` | update | `PTC-CT-29`; der Beispiel-Connector trägt je Mutation den Fehler |
| `tools/repo/architecture/beispiele/` | update | `ARCH-NEG-38` mit der Kante von `blf-provisioning` zu `blf-security` |
| `referenzanwendung/src/` | update | Bindung der `TransportSecurityFactory` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/betrieb-transportabsicherung.md` | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Der Slice löst NW-4 (slice-839) ab: Der Auftrag einer freigegebenen Bindung ohne Nachweis steht in `RETRYABLE` statt
`QUARANTINED` (`PRV-CT-212`).

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne in `make test`, C der Connector-Vertrag am
Beispiel-Connector in `make contract-test`. Der Wortlaut der Fälle steht in `SPEC-682`.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| TB-1 Start | B, `PRV-CT-205`, Start | Jeder ungültige Wert, jede fehlende Begründung, globales `OFF`, leere Ankerliste am Eintrag und an der Einbindung und zwei verschiedene Einträge derselben Zielbindung: `TRANSPORT_CONFIGURATION_INVALID`, auch ohne bestehende Zielbindung; zwei gleiche Einträge: gelingt | Einträge ohne bestehende Zielbindung nicht geprüft; letzter Eintrag gilt still |
| TB-2 Session | B, `PRV-CT-205`, Session (a) bis (c) und ohne jede Angabe | Je Parameter Eintrag, sonst global, sonst Voreinstellung; Anker des Eintrags, sonst der Einbindung, sonst fehlt das Feld; gleiche `bindingId` in einem zweiten Mandanten ohne den Eintrag | Eintrag ohne Mandant gesucht; globaler Wert geht vor; Eintrag ersetzt alle Parameter |
| TB-3 Bericht | B, `PRV-CT-205`, Bericht | `OFF` an einer Zielbindung: genau ein Ereignis in der Kette ihres Mandanten und ein Eintrag mit `tenantId`, auch für einen erst nach dem Start angelegten Mandanten; ein Eintrag allein mit Ankern: weder noch | Ereignis erst mit der Zielbindung; `tenantId` fehlt; Anker gelten als Abweichung |
| TB-4 Durchsetzung | C, `PTC-CT-29` | Jede dort genannte Gegenstelle in `read`, `list` und `apply`: aufgebaut allein in den dort genannten Fällen, sonst das Ergebnis mit `TRANSPORT_NOT_SECURED`, und die Gegenstelle hat keine Zugangsdaten erhalten. Nicht anwendbare Zeilen stehen mit Grund im Nachweis | `SSLContext` der Plattform; Name nicht geprüft; Zugangsdaten vor der Prüfung gesendet |
| TB-5 Trennung | C, `PTC-CT-29`, zwei Sessions | Allein die erste mit `OFF`: zweite Session abgewiesen | Gemeinsamer Client |
| TB-7 Client-Zertifikat | C, `PTC-CT-29`, gegenseitige Authentisierung | RSA 2048 abgewiesen, 3072 aufgebaut | Länge nicht geprüft |
| TB-8 Port | B, `PRV-CT-205`, Start; `ARCH-NEG-38` in `make architecture-check` | Ohne `TransportSecurityFactory`: `PORT_NOT_CONFIGURED`; keine Kante von `blf-provisioning` zu `blf-security` | Ausfall erst in der Session; Kante zugelassen |
| TB-9 Prüfwert der Anker | B, `PRV-CT-205`, Lesesicht; fester Wert, doppelter Anker und fehlende Umsetzung als Zusatz nach `SPEC-675` Nr. 5 f) | `peerTrust.tls` ist für (a) ein anderer Wert als für (b), und (b) ein anderer als (c). Ein Neustart mit anderen Ankern am Eintrag ändert allein (a), mit anderen Ankern an der Einbindung allein (b) und (c), mit derselben Liste in anderer Reihenfolge oder mit einem doppelten Anker nichts. An einem Beispiel gleicht der Wert dem vorab nach der Festlegung berechneten. Ohne jede Angabe und ohne eingebundene Umsetzung leer | Anker der Einbindung statt des Eintrags; Anker der Einbindung fehlen im Prüfwert; Plattform-Trust-Store als Wert gemeldet; Reihenfolge oder Wiederholung geht ein; `tenantId` oder `domainId` fehlt |
| TB-10 Freigabe ohne Nachweis | B, `PRV-CT-212`, Freigabe; `PTC-CT-29` mit Grund `notApplicable` als Zusatz nach `SPEC-678` Nr. 1 | Je eigener Lauf, die Angabe der Komposition je aus dem `ConnectorEvidence` gebildet, ohne `PTC-CT-29`, mit einer nicht bestandenen Zeile und mit `notApplicable` ohne Grund: `CAPABILITY_MISSING`, die geltende Fassung läuft mit ihrem Wert weiter. Mit Grund `notApplicable`: Die Freigabe gelingt | Fehlender Fall wirkt nicht; nicht bestandene Zeile oder `notApplicable` ohne Grund zählt; `notApplicable` mit Grund zählt nicht; abgewiesene Freigabe sperrt oder ersetzt die geltende Fassung |
| TB-11 Nachweis entfällt | B, `PRV-CT-212`, Entfallener Nachweis | Freigegebene Bindung, die Läufe ohne Nachweis aus TB-10, je ein Entzug, eine Erweiterung, eine Schutzmaßnahme und ein ungeklärter Aufruf: Fake-Connector und `SecretProvider` zeichnen nichts auf, auch kein `read`. Jeder Auftrag steht in `RETRYABLE` mit `CAPABILITY_MISSING`, `attempts` gleich, nie `QUARANTINED`, je einmal gemeldet, die Schutzmaßnahme als `PROTECTIVE_MEASURE_BLOCKED`. Kein Bestandslauf; `findings` und `bindingFindings` nennen den Code | Abgleich liest vorher; Entzug oder Schutzmaßnahme läuft trotzdem; ungeklärter Aufruf wird durch Lesen geklärt; Auftrag geht nach `QUARANTINED`; Versuch zählt; Meldung je Runde; Bestandslauf beginnt; Befund fehlt, je in `findings` und im Bericht |
| TB-12 Nachweis liegt wieder vor | B, `PRV-CT-212`, Entfallener Nachweis und Instanzen | Nach einer Initialisierung mit Nachweis wird der Entzug ohne Entscheidung und ohne neue Freigabe `VERIFIED`. Hat allein eine von zwei Instanzen den Nachweis, führt sie aus | Fehlender Nachweis sperrt die Bindung oder verlangt eine Freigabe; Instanz ohne Nachweis hält auch die andere an |
| TB-13 Nachweis je Konfiguration | B, `PRV-CT-212`, Je Konfiguration | Zwei Bindungen einer Umsetzung mit verschiedenen `configurationDigest`, allein eine mit bestandenem Fall: Allein sie wird gelesen und beschrieben | Nachweis allein nach `connectorVersion` geprüft |
| TB-14 `iam` ohne Nachweis | I, `PRV-CT-212`, Fachdomäne `iam` | Connector eines Ziels von `iam` ohne beide Fälle: Anlage, Änderung und Entzug laufen wie bisher | Regel gilt auch für `iam` |
| TB-15 Anker vor der Übergabe | B, `PRV-CT-87`, Lesesicht | Je nach Neustart, Restore mit und ohne Angabe: Vor der Übergabe ist `peerTrust.tls` unverändert, während `accessId` leer ist | `tls` mit `accessId` geleert |

**Satztabelle zu `SPEC-678` Nr. 1, „TLS je Ziel“:**

| Stelle | Ausgang |
|---|---|
| Rangfolge je Parameter; Anker; `trustAnchors` fehlt beim Trust Store der Plattform | TB-2 |
| Prüfung beim Start; `TRANSPORT_CONFIGURATION_INVALID` | TB-1 |
| Eintrag der Vorgängerin gilt nicht für die Nachfolgerin | [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), „TLS nach der Ablösung“ |
| `clientContext` je Gegenstelle mit deren `host`; Client-Zertifikat | TB-4, TB-7 |
| Client ohne `SSLContext`; er lockert nie | TB-4 am betroffenen Connector; hier dokumentiert |
| keine Verbindung für eine andere Zielbindung | TB-5 |
| Zugangsdaten nach bestandener Prüfung; Ergebnis je Operation | TB-4 |
| `iam` | [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (ZG-11) |
| Fitness Function [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) | TB-1 bis TB-5, TB-7, TB-8 je am dort genannten Target; `SEC-17`: slice-717 |
| `SPEC-675` Nr. 5 f), `peerTrust.tls`: Bildung, geltende Anker der lesenden Instanz, leer ohne Anker oder Umsetzung, Reihenfolge und Wiederholung | TB-9 |
| „Nachweis der Transportabsicherung“: ohne `PTC-CT-29` keine Freigabe, keine Session, kein Aufruf, kein Bestandslauf; je `configurationDigest`; bestanden je Zeile; `iam` ausgenommen | TB-10 bis TB-14 |
| ebenda: `PTC-CT-30`; beide Fälle zusammen | [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) (SB-10, SB-11) |
| ebenda: wann ein Grund zutrifft; eigener Connector für `iam` | Ausnahme: Das prüft, wer den Nachweis führt, nicht die Bibliothek; steht in der Dokumentation |
| `SPEC-675` Nr. 5 f), Lesesicht vor der Übergabe: `tls` | TB-15; `accessId` und `findings`: [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); `ssh`: [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) (SB-12) |
| `SPEC-675` Nr. 5 f), `peerTrust.ssh`; leer in `RETIRED`; `tls` der Nachfolgerin | [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) (SB-8, SB-9); [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), „Prüfwert nach der Stilllegung“ und „TLS nach der Ablösung“ |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Eintrag | keiner · allein Anker · allein Abweichung · beides · doppelt gleich · doppelt verschieden; Zielbindung besteht · entsteht später |
| Rangfolge | Eintrag · global · Voreinstellung, je Paar; Anker am Eintrag · an der Einbindung · keine |
| Prüfwert der Anker | leer ohne Anker · ohne Umsetzung; aus dem Eintrag · aus der Einbindung; Neustart mit anderen · umgeordneten · doppelten Ankern |
| Nachweis zu `PTC-CT-29` | bestanden · fehlt · Zeile nicht bestanden · `notApplicable` mit · ohne Grund; bei der Freigabe · danach entfallen · wieder da; eine · zwei Instanzen; je Konfiguration |
| Mandant | derselbe · zweiter mit gleicher `bindingId` · später angelegt |
| Gegenstelle | nach `PTC-CT-29`; `read` · `list` · `apply` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat TB-1 bis TB-5 und TB-7 bis TB-15 gegen die Spezifikation gelesen;
der Bericht liegt nach der Vorlage unter `docs/reviews/`. TB-10 bis TB-15 sind noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) und
[slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md) liegen in `done/`. Kein Slice in
`in-progress/` nennt in §3 `blf-provisioning` oder `blf-security`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md)
beginnt, damit vor [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md), vor
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) und vor jedem Connector, der
unmittelbar gegen `TargetConnector` gebaut wird. Kein Release der Bibliothek ohne diese Felder
([ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md)) und keines vor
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

- Der Vertragsfall belegt die Durchsetzung nur an Connectoren, die ihn fahren. Fremden Code im Prozess kann die
  Bibliothek nicht zwingen. — **Ausgang:** bei der Closure.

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
