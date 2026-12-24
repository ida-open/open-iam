# ADR-0222: Eine Fachdomäne erhält für eigene Lesungen die Absicherung ihrer Zielbindung

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:**
[LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b), e),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i),
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md) (eigene, nur lesende Abfrage der Fachdomäne),
[ADR-0216](0216-tls-je-zielbindung-durch-die-bibliothek.md) und [ADR-0217](0217-ssh-zu-zielsystemen.md)
(Absicherung je Zielbindung) — alle drei werden ergänzt, keine wird abgelöst

**Schärft:** [SPEC-267](../../../spec/specification.md#spec-267--tls-profil-der-transportabsicherung) Nr. 1,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 1,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[SPEC-1005](../../../spec/specification.md#spec-1005--ssh-profil-der-transportabsicherung) (Geltung),
[ARC-223](../../../spec/architecture.md#arc-223)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne darf ihr Ziel mit eigenem Code und eigenen Zugangsdaten nur lesend abfragen, auch vor der Freigabe einer
Zielbindung, etwa um Modell und Version eines Geräts zu prüfen. Womit sich das Gerät ausweisen darf, hinterlegt der
Betreiber aber allein bei der Bibliothek, und nur der Connector erhält es. Für die eigene Abfrage muss der Betreiber
dieselben Schlüssel, Vertrauensanker und Abweichungen ein zweites Mal an anderer Stelle eintragen.

Die Lesesicht zeigt mit `peerTrust`, dass sich ein Schlüssel oder Anker geändert hat. Eine andere Mindestlänge des
Schlüssels oder eine abgeschaltete Rückrufprüfung zeigt sie nicht. Beide Stände können auseinanderlaufen, ohne dass es
jemand bemerkt.

## Entscheidung

Wir wählen: **`DomainProvisioningPort` erhält die Leseoperation `peerSecurity`. Sie gibt der Fachdomäne für ihre eigene
Zielbindung dieselben Prüfobjekte `TransportSecurity` und `SshSecurity`, die der Connector in seiner Session erhält.**

1. **Ab der Vorlage.** Es gibt sie in `PROPOSED`, `ACTIVE` und `BLOCKED`. Die Zuordnung des Betreibers verlangt keine
   bestehende Zielbindung und kann deshalb schon vor der Freigabe vorliegen.
2. **Ohne Zuordnung nichts.** Fehlt sie, passt sie nicht oder hat die Instanz noch keine gelungene Übergabe, ist das
   Ergebnis leer. Ebenso nach der Stilllegung.
3. **Geltender Stand.** Jede Frage nach einer Gegenstelle prüft den Stand neu. Ein entfernter Schlüssel, eine entfernte
   Gegenstelle und eine Stilllegung wirken damit auch an einem Objekt, das die Fachdomäne schon hat.
4. **Allein die Gegenstellen der Zuordnung.** Für jede andere scheitert die Prüfung. Die Operation taugt nicht dazu,
   beliebige Gegenstellen im Namen des Betreibers zu prüfen.
5. **Keine Zugangsdaten und keine Session.** Die Fachdomäne meldet sich mit ihren eigenen an. Den Connector erreicht sie
   darüber nicht.
6. **Berechtigung `READ`,** wie für die übrigen Lesesichten. Mandant und Fachdomäne grenzen wie dort ab. Für `iam` ist
   sie verweigert.
7. **Schichtung.** Die Typen stehen in `blf-api`, die Operation in `blf-provisioning-api`. `blf-provisioning` erzeugt
   die Objekte über `TransportSecurityFactory` wie für eine Session und hängt weiter nicht von `blf-security` ab.
8. **Grenze.** Dass die Fachdomäne die Objekte verwendet, erzwingt die Bibliothek nicht. Eine schon bestehende
   Verbindung beendet sie nicht. Auch ein schon gelieferter `SSLContext` und gelesene `settings` wirken weiter; deshalb
   fragt die Fachdomäne vor jeder Verbindung erneut.

`peerTrust` bleibt, wie es ist. Es sagt weiter, dass sich ein Schlüssel oder Anker geändert hat. Abweichungen nennt der
Bericht der Initialisierung und das Audit-Ereignis `SECURITY_POLICY_RELAXED`.

## Zur Annahme durch den Operator

**Zu entscheiden:** Darf eine Fachanwendung wie Open NET von unserer Bibliothek geprüft bekommen, ob sie mit dem
richtigen Gerät spricht, statt dass der Betreiber die Schlüssel zweimal einträgt?

- **Ja (Empfehlung):** Eine Eingabe gilt für beide, auch schon vor der Freigabe der Bindung. Die Anwendung erhält keine
  Zugangsdaten und kann nur Geräte dieser Bindung prüfen. Sie sieht dabei, welchen Zertifizierungsstellen der Betreiber
  vertraut und welche Ausnahmen gelten; geheim ist das nicht. Ob sie die Prüfung wirklich verwendet, können wir nicht
  erzwingen. Der öffentliche Vertrag bekommt eine Operation mehr, und es braucht einen neuen kleinen Slice.
- **Nein:** Es bleibt bei zwei Eingaben. Vergisst der Betreiber eine, liest die Anwendung nicht mehr oder mit einer
  anderen Einstellung.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Prüfobjekte über den Driving Port (gewählt)** | Eine Quelle; Wechsel wirkt sofort; keine Zugangsdaten | Eine Operation mehr im öffentlichen Vertrag |
| B — doppelte Übergabe durch den Betreiber | Nichts zu bauen | Zwei Stände, die auseinanderlaufen; ein Unterschied bei Mindestlänge oder Rückruf bleibt unbemerkt |
| C — B und zusätzlich ein Prüfwert über die Abweichungen | Unterschied wird sichtbar | Der Betreiber pflegt weiter doppelt; die Fachdomäne baut die Prüfung ein zweites Mal |
| D — der Connector liest die Zielumgebung über die Bibliothek | Die Fachdomäne braucht keine eigene Verbindung | Eine Session vor der Freigabe: Die Zugangsdaten zum Schreiben würden benutzt, bevor eine zweite Person zustimmt; neuer Vertrag für jeden Connector |
| E — Schlüssel und Anker selbst herausgeben | Freie Wahl des Clients | Kopien veralten; jede Fachdomäne prüft Zertifikat und Namen selbst |

## Konsequenz

- Positiv: Connector und Fachdomäne prüfen eine Gegenstelle nach demselben Stand.
- Positiv: Ein Schlüsselwechsel braucht eine Übergabe statt zwei Eingaben.
- Negativ, akzeptiert: Vor der Vorlage der Bindung gibt es keine Prüfobjekte. Wer vorher lesen will, richtet das selbst
  ein.
- Negativ, akzeptiert: Ohne eingebundenen Connector gibt es keine, weil Anker und Abweichungen an seiner Einbindung
  stehen.
- Negativ, akzeptiert: Die Fachdomäne kann über `settings` die Vertrauensanker und Abweichungen ihrer Bindung lesen. Das
  sind keine Geheimnisse, und ihr eigener Connector sieht sie schon.
- Folgepflicht: Die Anwenderdokumentation nennt die Pflichten beim Verbinden und rät, `clientContext` je Verbindung neu
  zu rufen.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Objekte mit Voreinstellung statt mit dem Eintrag der Bindung gebildet | `PRV-CT-213`, gleicher Stand | `make contract-test` |
| In `PROPOSED` kein Ergebnis | `PRV-CT-213`, gleicher Stand | `make contract-test` |
| Stand beim Aufruf festgehalten statt je Frage gelesen | `PRV-CT-213`, Wechsel | `make contract-test` |
| Gegenstelle außerhalb der Zuordnung nicht abgewiesen | `PRV-CT-213`, Grenze | `make contract-test` |
| Ohne Zuordnung Objekte mit dem Trust Store der Plattform | `PRV-CT-213`, leer | `make contract-test` |
| Mandant, Fachdomäne oder `READ` nicht geprüft | `PRV-CT-213`, leer | `make contract-test` |
| Eintrag der Vorgängerin für die Nachfolgerin verwendet | `PRV-CT-213`, Grenze | `make contract-test` |
| `blf-provisioning` hängt von `blf-security` ab | `ARCH-NEG-38` | `make architecture-check` |
| Operation fehlt im Signaturstand | Vergleich mit dem Textstand | `make port-signaturen-check` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne muss ein Ziel lesen, bevor sie die Bindung vorlegt. Ort: Beobachtungs-Register unter
  `docs/plan/planning/observations/`.
- Eine Fachdomäne läuft in einem anderen Prozess als die Bibliothek und kann deshalb keine Objekte erhalten.
  Ort: ebenda.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | — |
| 2026-12-24 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0222`.
