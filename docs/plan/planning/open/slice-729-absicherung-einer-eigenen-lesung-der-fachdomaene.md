# Slice slice-729: Absicherung für eine eigene Lesung der Fachdomäne

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b),
e), Negative (SSH) · [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) ·
[ADR-0222](../../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 5 g) · `SPEC-674` Nr. 1 a) · `SPEC-267` Nr. 1 und Nr. 1 a) · `SPEC-1005`
(Einleitung) · `SPEC-678` Nr. 1 (TLS je Ziel, SSH je Ziel) · `ARC-223` · `SPEC-682` (`PRV-CT-213` ohne Stilllegung und
Nachfolgerin)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne, die ein Ziel selbst liest, bekommt dafür von der Bibliothek dieselbe Absicherung, die auch
der Connector dieser Zielbindung verwendet, schon vor deren Freigabe. Der Betreiber hinterlegt Schlüssel,
Vertrauensanker und Abweichungen damit nur einmal.

**Herkunft:** am 2026-12-24 mit [ADR-0222](../../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md)
angelegt. Er ist kein Teil des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Die Baufreigabe gibt allein der
Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Aus `PRV-CT-213` die Stilllegung, `RETIRED` und die Nachfolgerin —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md); erst dort gibt es beides.
- Bildung und Prüfung der Einstellungen — geliefert mit
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TLS) und
  [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) (SSH); hier entsteht allein ein zweiter Weg
  zu ihnen.
- Zugangsdaten für die eigene Lesung — sie bleiben Sache der Fachdomäne; das Ergebnis nennt keine.
- Durchsetzung bei der Fachdomäne — die Bibliothek kann nicht erzwingen, dass sie die Absicherung verwendet; die
  Pflichten stehen in der Dokumentation.
- Lesen vor der ersten Vorlage einer Bindung — nach
  [ADR-0222](../../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) Anlass für eine erneute Entscheidung,
  kein Bestandteil.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Operation:** `peerSecurity` am `DomainProvisioningPort` mit `PeerSecurity`; PS-1 bis PS-10 sind grün,
      ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die Pflichten beim Verbinden: `clientContext` für jede
      neue Verbindung erneut aufrufen; ohne `SSLContext` im Client Profil und `settings` selbst durchsetzen und sich
      nur verbinden, wenn `clientContext` für diese Gegenstelle unmittelbar davor gelungen ist; bei SSH dieselben
      Pflichten wie ein Connector; eigene Zugangsdaten. Sie sagt, wann das Ergebnis leer ist und dass die Bibliothek
      die Verwendung nicht erzwingt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile der Bibliothek bleiben grün, auch `PRV-CT-205`, `PRV-CT-207` und
      `PRV-CT-208`.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert (`make port-signaturen-check`); `JAV-01`
      deckt die neue Operation.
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
| `blf/ports/blf-provisioning-api/` <!-- d-check:ignore (geplante Datei) --> | update | `peerSecurity` am `DomainProvisioningPort`, `PeerSecurity` |
| `blf/core/blf-provisioning/src/main/` <!-- d-check:ignore (geplante Datei) --> | update | Berechtigung, leeres Ergebnis, Absicherung aus denselben Angaben wie eine Session, Stand je Frage |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-213` mit Gegenstellen aus `TestPki` und den Beispielen aus slice-724 |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | zweiter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne in `make test` und `make contract-test`, V eine
Prüfung an Quelltext oder Build. Der Wortlaut des Falls steht in `SPEC-682`. Die Zuordnung nennt zwei Gegenstellen;
der Eintrag der Bindung nennt Anker, `rsaMinBits`, `revocationCheck` und `RSA_SHA2`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| PS-1 Gleicher Stand | B, `PRV-CT-213`, Gleicher Stand, `ACTIVE` | `settings`, `offer` und jede Antwort gleichen denen einer Session derselben Bindung; die Verbindung gelingt und scheitert an denselben Gegenstellen | Voreinstellung oder globaler Wert statt des Eintrags; Anker der Einbindung statt des Eintrags |
| PS-2 Vor der Freigabe | B, `PRV-CT-213`, Gleicher Stand, `PROPOSED` | Wie PS-1, verglichen mit der ersten Session nach der Freigabe | In `PROPOSED` kein Ergebnis; dort die Voreinstellung |
| PS-3 Gesperrt | B, `PRV-CT-213`, Gleicher Stand, `BLOCKED` | Wie PS-1, verglichen mit der letzten Session vor der Sperre | In `BLOCKED` kein Ergebnis |
| PS-4 Wechsel | B, `PRV-CT-213`, Wechsel | Eine Übergabe entfernt einen Schlüssel, danach die zweite Gegenstelle, danach die Zuordnung: Dasselbe Objekt antwortet je mit dem neuen Stand, zuletzt gilt keine Gegenstelle | Stand beim Aufruf von `peerSecurity` festgehalten, je für `clientContext`, `offer` und `acceptsHostKey` |
| PS-5 Was fest bleibt | B, Zusatz nach `SPEC-675` Nr. 5 g) | Nach dem Entfernen der Zuordnung sind `settings` und ein vorher gelieferter `SSLContext` unverändert, ein neuer Aufruf von `clientContext` scheitert mit `TRANSPORT_NOT_SECURED`. Ebenso scheitert er, wenn der Mandant danach gesperrt wird. Wird allein `READ` entzogen, antwortet das Objekt weiter | Leeres Ergebnis wird allein beim Aufruf von `peerSecurity` geprüft; `READ` je Frage geprüft |
| PS-6 Stand nicht lesbar | B, `PRV-CT-213`, Wechsel | Lesen des Stands gestört: `clientContext`, `offer` und `acceptsHostKey` scheitern je mit einer Ausnahme | Fehler gilt als Zusage; letzter Stand wird verwendet |
| PS-7 Leer | B, `PRV-CT-213`, Leer | Leer ohne Zuordnung, mit unpassendem Port, ohne eingebundene Umsetzung, vor der ersten gelungenen Übergabe der Instanz, auch wenn eine zweite sie schon hat, bei gesperrtem Mandanten, für eine unbekannte Bindung und für die eines anderen Mandanten und einer anderen Fachdomäne | Ohne Zuordnung Objekte mit dem Trust Store der Plattform; Port nicht verglichen; gespeicherte Zuordnung vor der Übergabe verwendet; Mandant oder Fachdomäne nicht geprüft |
| PS-8 Berechtigung | B, `PRV-CT-213`, Leer | Ohne `READ` und mit `domainId` `iam`: `ACCESS_DENIED` | `READ` nicht geprüft; `iam` liefert ein leeres oder gefülltes Ergebnis |
| PS-9 Fremde Gegenstelle | B, `PRV-CT-213`, Grenze | Andere Schreibweise von `host`: gilt. Eine Gegenstelle außerhalb der Zuordnung mit einem Zertifikat der hinterlegten CA: `TRANSPORT_NOT_SECURED`; eine mit dem hinterlegten Schlüssel: `acceptsHostKey` falsch, `offer.hostKey` leer | Gegenstelle nicht gegen die Zuordnung geprüft, je für TLS und SSH; Vergleich mit Groß- und Kleinschreibung |
| PS-10 Ohne Wirkung | B, `PRV-CT-213`, letzter Satz | `peerSecurity` und die Fragen an das Ergebnis lösen keinen Aufruf von `SecretProvider` und Fake-Connector aus; Bindung, Aufträge und `peerTrust` bleiben unverändert. Das Ergebnis nennt weder Zugangsdaten noch Referenz noch Adresse | Session gebildet und Zugangsdaten geholt; Referenz oder Adresse im Ergebnis |

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-675` Nr. 5 g): dieselben Angaben wie die Session, auch in `PROPOSED` und `BLOCKED` | PS-1 bis PS-3 |
| ebenda: leeres Ergebnis; Berechtigung, unbekannte und fremde Bindung wie bei `binding` | PS-7, PS-8 |
| ebenda: leer in `RETIRED`; Nachfolgerin | [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), „Prüfobjekte nach der Stilllegung“ und „Prüfobjekte der Nachfolgerin“ |
| ebenda: allein Gegenstellen der Zuordnung; Prüfung bei jedem Aufruf; was fest bleibt; Ausnahme | PS-4, PS-5, PS-6, PS-9 |
| ebenda: keine Session, keine Zugangsdaten, erlaubt nichts im Ziel | PS-10 |
| ebenda: Pflichten der Fachdomäne; `SPEC-267` Nr. 1 und `SPEC-1005` für ihre Verbindung; `SPEC-674` Nr. 1 a) | Ausnahme: Verhalten der Fachdomäne, die Bibliothek erzwingt es nicht; steht in der Dokumentation |
| `SPEC-267` Nr. 1 a): keine Kante zu `blf-security`, Umsetzung des Ports fehlt | `ARCH-NEG-38` in `make architecture-check` und `PORT_NOT_CONFIGURED`, beides aus slice-720 (TB-8), bleibt grün |
| Fitness Function [ADR-0222](../../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) (`make contract-test`) | Eintrag der Bindung: PS-1; `PROPOSED`: PS-2; Stand je Frage: PS-4; Gegenstelle: PS-9; Trust Store der Plattform, Mandant, Fachdomäne: PS-7; `READ`: PS-8; Vorgängerin: slice-659 |
| Fitness Function: `ARCH-NEG-38`; Operation fehlt im Signaturstand | V: `make architecture-check`; `make port-signaturen-check` |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`; unbekannt · anderer Mandant · andere Fachdomäne · `iam` |
| Zuordnung | noch nicht übergeben · fehlt · passt nicht · passt; danach Schlüssel · Gegenstelle · Zuordnung entfernt; Lesen scheitert |
| Umsetzung | eingebunden · nicht eingebunden |
| Berechtigung und Mandant | `READ` · ohne · danach entzogen; Mandant aktiv · gesperrt · danach gesperrt |
| Gegenstelle | in der Zuordnung · andere Schreibweise · außerhalb; TLS · SSH |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat PS-1 bis PS-10 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. Sie sind noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Nutzer hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md) beginnt;
kein Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Bildung der Einstellungen aus slice-720 und slice-725
  lässt sich nicht ohne Session aufrufen und verlangt dort einen Umbau; dann trägt ihn ein eigener Slice davor.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Eine Fachdomäne kann die Absicherung holen und nicht verwenden; kein Lauf hier sieht das. — **Ausgang:** bei der
  Closure.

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
