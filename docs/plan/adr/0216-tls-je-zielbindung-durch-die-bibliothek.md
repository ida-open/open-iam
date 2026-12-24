# ADR-0216: TLS je Zielbindung gibt die Bibliothek vor, der Connector verwendet sie

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md), allein in der Festlegung „die
Handshake-Signatur bleibt auf PSS und ECDSA beschränkt“: Ohne Sperre im Prozess bietet eine Verbindung mit `ALLOW`
PKCS#1 v1.5 in TLS 1.2 auch für den Handshake an (Nr. 6). Alles Übrige gilt fort.

**Bezug:** [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
a) und b), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) c),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i),
[LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) — bleibt; Zugangsdaten und Gegenstellen ordnet
weiter allein sie zu,
[ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) — teilweise abgelöst, siehe `Supersedes`

**Voraussetzung:** `ConnectorBinding` steht in der Spezifikation (SPEC-678 Nr. 1), ist aber noch nicht gebaut.

**Schärft:** [SPEC-267](../../../spec/specification.md#spec-267--tls-profil-der-transportabsicherung) Nr. 1, Nr. 5
und Nr. 11, [SPEC-277](../../../spec/specification.md#3-defaults-und-konstanten),
[SPEC-251](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
Nr. 21 und Nr. 28,
[SPEC-453](../../../spec/specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors) Nr. 1,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1,
[SPEC-107](../../../spec/specification.md#spec-107--blf-modulmatrix)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Lastenheft verlangt für jede TLS-Verbindung des Systems eine Voreinstellung nach BSI TR-02102-2. Abweichungen sind
je Zielsystem einstellbar, tragen eine Begründung und stehen in Bericht und Audit
([LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a) und b)).
Ein Connector ist ein Teil des Systems, das ihn einbindet, und erzwingt die Transportabsicherung
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i)).

Für Connectoren außerhalb von `iam` fehlt dazu ein Weg. SPEC-267 kennt ein Zielsystem allein als `targetId`. Ein solcher
Connector erhält weder Vertrauensanker noch Einstellungen, und die Bibliothek erführe von einer Abweichung nichts.

Das Profil richtig einzustellen ist nicht trivial. Gemessen mit Temurin 21.0.13.1 und 25.0.5.1: Der `HttpClient` des JDK
verwirft Gruppen und Signaturverfahren aus `SSLParameters` still. In der Voreinstellung nimmt er ein Endzertifikat mit
RSA 1024 Bit an und, bei einer eigenen CA, eines mit SHA-1-Signatur. Jeder Connector, der das selbst baut, müsste diese
Lücken kennen.

## Entscheidung

Wir wählen: **Der Betreiber nennt Vertrauensanker und Abweichungen je Zielbindung an der Einbindung des Connectors. Die
Bibliothek prüft sie beim Start, berichtet und auditiert sie und gibt dem Connector in jeder Session eine fertige,
geprüfte TLS-Einstellung.**

1. **Angabe beim Start.** Sie steht in `ConnectorBinding`, nicht in der Zuordnung `DOMAIN_TARGET`: Diese kommt erst nach
   der Initialisierung,
   [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) verlangt
   aber deren Scheitern.
2. **Geltungsbereich** ist die Zielbindung. Eine Abweichung für alle Ziele eines Connectors gibt es nicht; das
   Lastenheft nennt nur global, je Zielsystem und je Verbindung ohne Zielsystem.
3. **Fertige Einstellung und Werte.** `TransportSecurity` liefert einen `SSLContext` für eine Gegenstelle. Er trägt
   Profil, Anker und Abweichung und prüft auch den Namen und die Schlüssellänge eines eigenen Client-Zertifikats. Ein
   Client, der keinen `SSLContext` annimmt, liest die Werte und setzt sie selbst um.
4. **Eine Umsetzung in `blf-security`.** `blf-provisioning` erhält sie als Vertrag `TransportSecurityFactory`
   (`blf-api`) von der Komposition und hängt nicht von `blf-security` ab. Die Connectoren von `iam` verwenden dieselbe.
5. **Grenze.** Fremden Code im selben Prozess kann die Bibliothek nicht zwingen. Dass ein Connector die Einstellung
   verwendet, belegt der Vertragsfall `PTC-CT-29`.
6. **PKCS#1 im Handshake von TLS 1.2** ist eine ausgewiesene Abweichung; `DENY` oder eine Sperre im Prozess schließen es
   aus.

| Ablauf | Ausgang | Fall |
|---|---|---|
| Unzulässiger Wert, fehlende Begründung, globales `OFF` | Start scheitert mit `TRANSPORT_CONFIGURATION_INVALID` | `PRV-CT-205` |
| Abweichung an einer von zwei Zielbindungen | gilt allein dort; ein Eintrag im Bericht, ein Audit-Ereignis | `PRV-CT-205` |
| Gegenstelle außerhalb der geltenden Einstellung | keine Zugangsdaten gesendet, `TRANSPORT_NOT_SECURED` | `PTC-CT-29` |
| Zielbindung entsteht nach dem Start | erhält ihren Eintrag oder die globale Einstellung, ohne neues Ereignis | `PRV-CT-205` |

## Zur Annahme durch den Operator

Ein Connector für Netzgeräte oder Zugangssysteme muss prüfen, ob er mit dem richtigen Gerät spricht. Bisher weiß er
nicht, welchen Zertifizierungsstellen er trauen darf, und eine gelockerte Prüfung fiele niemandem auf.

**Vorschlag:** Der Betreiber legt das je Ziel fest. Unsere Bibliothek prüft die Angabe beim Start, schreibt jede
Abweichung in Bericht und Audit und gibt dem Connector eine fertige Einstellung.

**Zu entscheiden: PKCS#1 im Handshake von TLS 1.2.** Die Technische Richtlinie empfiehlt dieses Verfahren seit Ende 2025
nicht mehr. Zertifikate mit solchen Signaturen lassen wir bewusst zu, weil viele Gegenstellen sie haben. Java trennt
beides nur für den ganzen Prozess, nicht je Verbindung.

- **A — ausgewiesen (Empfehlung):** Ohne weitere Einstellung bieten wir es in TLS 1.2 zuletzt an und weisen es als
  Abweichung aus. Der Betreiber kann es im ganzen Prozess sperren oder je Ziel mit `DENY` ausschließen. `DENY` weist
  auch Zertifikate mit PKCS#1 ab.
- **B — gesperrt:** Der Start scheitert, solange der Prozess es nicht sperrt. Kein Handshake verwendet es dann. Die
  Sperre trifft aber jede TLS-Verbindung der Anwendung, auch ihre eigenen, und jede Anwendung muss sie setzen.

**Entscheidung des Operators vom 2026-12-24:** A.

**Folge für den Betrieb:** Ein Gerät, dessen Zertifikat keine Rückrufauskunft bietet, braucht einen eigenen Eintrag mit
Begründung. Global abschalten lässt sich die Rückrufprüfung nicht. Eine Änderung verlangt einen Neustart.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Angabe an der Einbindung, fertige Einstellung in der Session (gewählt)** | Start kann scheitern; Bericht und Audit vollständig; das Profil ist einmal gebaut | Eine Schnittstelle mehr, gebunden an JSSE; deshalb zusätzlich die Werte |
| B — nur die Werte in der Session | Kleinerer Vertrag, unabhängig vom Client | Jeder Connector baut Profil und Prüfung selbst; die Messung zeigt, wie leicht dabei etwas still fehlt |
| C — eigene Konfiguration des Connectors | Keine Änderung am Vertrag | Die Bibliothek kennt die Abweichung nicht: kein Bericht, kein Audit, kein Scheitern beim Start |
| D — Feld in der Zuordnung `DOMAIN_TARGET` | Neben Zugangsdaten und Gegenstellen | Wird zur Laufzeit übergeben; der Start kann nicht scheitern |

## Konsequenz

- Positiv: [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
  a) und b) gelten für jeden Connector auf demselben Weg.
- Positiv: Ein Connector braucht keine eigene Zertifikatsprüfung.
- Negativ, akzeptiert: Neue Anker und neue Abweichungen wirken erst nach einem Neustart. Mehrere Anker nebeneinander
  erlauben den Wechsel einer CA ohne Unterbrechung.
- Negativ, akzeptiert: Ein Connector, der die Einstellung nicht verwendet, fällt nur im Vertragsfall auf.
- Nicht Teil dieser Entscheidung: ob der Auftrag nach einer gescheiterten Prüfung wartet oder eine Entscheidung braucht.
  Das regeln [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und für `iam`
  [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) d).
- Folgepflicht: Kein Release der Bibliothek ohne diese Felder; sonst baut die erste Umsetzung einen eigenen Weg.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Begründung oder Grenze je Zielbindung nicht geprüft; globales `OFF` angenommen | `PRV-CT-205`, Start | `make contract-test` |
| Eintrag gilt für die ganze Einbindung oder ohne Mandant | `PRV-CT-205`, Session | `make contract-test` |
| Audit-Ereignis oder Eintrag im Bericht fehlt | `PRV-CT-205`, Bericht | `make contract-test` |
| Connector verwendet den `SSLContext` der Plattform | `PTC-CT-29`, fremde CA und RSA 2048 Bit | `make contract-test` |
| Verbindung des ersten Ziels für das zweite verwendet | `PTC-CT-29`, zwei Sessions | `make contract-test` |
| Client-Zertifikat mit RSA 2048 Bit verwendet | `PTC-CT-29`, gegenseitige Authentisierung | `make contract-test` |
| `blf-provisioning` hängt von `blf-security` ab | `ARCH-NEG-38` | `make architecture-check` |
| Fehlende `TransportSecurityFactory` fällt beim Start nicht auf | `PRV-CT-205`, Start | `make contract-test` |
| Connector von `iam` baut seinen `SSLContext` selbst | `SEC-17` (e), (f), (q) je Connector | `make test` |
| PKCS#1 im Handshake entgegen Nr. 6 | `SEC-17` (x) | `make test` |
| Name der Gegenstelle nicht geprüft | `PTC-CT-29`, falscher Name | `make contract-test` |

## Re-Evaluierungs-Trigger

- Ein Connector bindet einen Client ein, der weder `SSLContext` noch die Werte umsetzen kann. Ort: Nachweis von
  `PTC-CT-29` mit `notApplicable`.
- Ein Betreiber muss Anker oder Abweichung ohne Neustart ändern. Ort: Beobachtungs-Register unter
  `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | — |
| 2026-12-24 | Nach Review und Nachschau überarbeitet: ein eigener Vertrag für die Einstellung, Client-Zertifikat, zwei Wege für PKCS#1 im Handshake | Review vom 2026-12-24 zu TLS je Zielbindung; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator mit PKCS#1 nach Weg A | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0216`.
