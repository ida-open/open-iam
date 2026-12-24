# ADR-0217: SSH zu Zielsystemen — der Betreiber hinterlegt die Schlüssel, die Bibliothek prüft sie

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0062](0062-zugangsdaten-ueber-secretprovider.md), allein Nr. 3 und die Zeile
„Port-Contract-Fixtures je Adapter“ der Fitness Function, je in der Zahl der Arten: Zu den vier Arten von Zugangsdaten
kommt `SSH_KEY`. Alles Übrige gilt fort. Ihr Re-Evaluierungs-Trigger („eine Art von Zugangsdaten, die keine der vier
ausdrückt“) ist damit eingetreten.

**Bezug:** [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
a), b) und e), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) c) und i),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und i),
[LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) — ergänzt: Die Zuordnung nennt je Gegenstelle
auch deren SSH-Schlüssel,
[ADR-0216](0216-tls-je-zielbindung-durch-die-bibliothek.md) — ergänzt: `TransportSecurityFactory` erhält eine zweite
Methode, `BindingTransport` ein Feld; an TLS ändert sich nichts

**Voraussetzung:** `ConnectorBinding` und die Zuordnung `DOMAIN_TARGET` stehen in der Spezifikation, sind aber noch
nicht gebaut.

**Schärft:** [SPEC-095](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen) f),
[SPEC-107](../../../spec/specification.md#spec-107--blf-modulmatrix),
[SPEC-120](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)
(`TRANSPORT_CONFIGURATION_INVALID`), [SPEC-123](../../../spec/specification.md#spec-123--audit-ereignis),
[SPEC-141](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction) Nr. 3,
[SPEC-187](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 13,
[SPEC-202](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 10,
[SPEC-251](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[SPEC-357](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 1 und Nr. 2,
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und Nr. 3,
[SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek); neu das SSH-Profil
[SPEC-1005](../../../spec/specification.md#spec-1005--ssh-profil-der-transportabsicherung) und die Einstellungen
[SPEC-1006](../../../spec/specification.md#3-defaults-und-konstanten) und
[SPEC-1007](../../../spec/specification.md#3-defaults-und-konstanten);
[THR-022](../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele) im Bedrohungsregister
und die Vertragstabelle der [Sicht](../../../spec/architecture.md) mit `SshSecurity`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine SSH-Verbindung zu einem Zielsystem ist nur dann eine Transportabsicherung, wenn sich die Gegenstelle vor der
Anmeldung mit einem Schlüssel ausweist, den der Betreiber vorab hinterlegt hat, oder mit einem Zertifikat einer dafür
hinterlegten Stelle. Die Prüfung ist nicht abschaltbar. Die Verfahren folgen BSI TR-02102-4; Abweichungen gibt es nur je
Zielsystem, mit Begründung, Bericht und Audit
([LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) e)).

Zwei Dinge sind anders als bei TLS:

- **Das JDK kennt kein SSH.** Es gibt nichts wie den `SSLContext`, das die Bibliothek fertig eingestellt übergeben
  könnte. Jeder Connector bringt seine SSH-Bibliothek mit, und `blf-provisioning` darf keine erzwingen.
- **Schlüssel gehören zum einzelnen Gerät.** Eine TLS-Zertifizierungsstelle gilt für viele Geräte und ändert sich
  selten. Ein SSH-Schlüssel kommt mit jedem neuen Gerät dazu und wechselt beim Tausch.

Die Bibliotheken bieten bequeme Wege, die das Lastenheft verbietet: den Schlüssel beim ersten Verbinden übernehmen, eine
`known_hosts` des Benutzers lesen, jeden Schlüssel annehmen.

**Festgestellt am 2026-12-24:** Mit Temurin 21.0.13.1 und ohne weitere Bibliothek ließen sich zwei von OpenSSH 9.6p1
ausgestellte Host-Zertifikate (ECDSA P-256 als Stelle, Host-Schlüssel Ed25519 und ECDSA P-384) lesen und ihre Signatur
prüfen; ein verändertes Byte wurde erkannt. In der Voreinstellung bietet dieser OpenSSH-Server je Gruppe mindestens ein
Verfahren aus Tabelle 2 bis 5 der Richtlinie an, beim Host-Schlüssel, wenn einer mit ECDSA vorhanden ist. Andere
SSH-Server und Netzgeräte sind nicht geprüft.

## Entscheidung

Wir wählen: **Der Betreiber hinterlegt die Schlüssel je Gegenstelle in der Zuordnung der Zugangsdaten. Die Bibliothek
entscheidet über Schlüssel, Zertifikat und zulässige Verfahren, ohne eine SSH-Bibliothek zu kennen. Der Connector stellt
seine SSH-Bibliothek danach ein und fragt vor jeder Anmeldung.**

1. **Schlüssel und Stellen** stehen je Gegenstelle in der Zuordnung `DOMAIN_TARGET`. Sie wird zur Laufzeit übergeben,
   allein vom Betreiber, und ist auditiert. Ein neues Gerät oder ein Schlüsselwechsel braucht so keinen Neustart. Sie
   sind keine Abweichung; ihr Fehlen lässt deshalb nicht den Start scheitern, sondern die Verbindung.
2. **Abweichungen** stehen je Zielbindung an der Einbindung, wie bei TLS, weil eine ungültige den Start scheitern lassen
   muss. Eine für alle Ziele gibt es nicht.
3. **`SshSecurity` in jeder Session** sagt, welche Verfahren der Connector anbieten darf, und beantwortet zwei Fragen:
   Ist dieser Schlüssel der Gegenstelle zulässig? Ist mein eigener Schlüssel zulässig? Sie arbeitet mit Namen und Bytes
   der Protokollnormen und braucht nur das JDK. Die Umsetzung liegt in `blf-security`. Jede Frage liest den gerade
   übernommenen Stand: Ein entfernter Schlüssel gilt für keine neue Verbindung mehr, auch nicht in einer laufenden
   Session.
4. **Was die SSH-Bibliothek leistet:** Protokoll, Verschlüsselung und den Nachweis, dass die Gegenstelle den privaten
   Schlüssel besitzt. **Was der Connector leistet:** Er bietet allein die genannten Verfahren an, fragt `SshSecurity`
   für jede neue Verbindung vor der Anmeldung und nutzt keine andere Quelle für Schlüssel.
5. **Voreinstellung:** SSH-2 mit den Verfahren der Richtlinie. Der Schlüsselaustausch mit einer vom Server gewählten
   Gruppe entfällt, weil deren Güte dann nicht feststeht. Ed25519 und Zertifikate im Format von OpenSSH nennt die
   Richtlinie nicht; beide gehören zur Voreinstellung und sind als „nicht geregelt“ ausgewiesen.
6. **Einstellbare Abweichungen** sind eine geschlossene Liste: RSA ab 2048 Bit mit SHA-2, `curve25519-sha256`,
   `diffie-hellman-group14-sha256` und die Anmeldung mit Passwort. Alles darunter bleibt ausgeschlossen, etwa SHA-1,
   CBC, DSA und SSH-1. `curve25519-sha256` ist nicht geregelt und bleibt Ausnahme, weil die Richtlinie genügend andere
   Verfahren zum Schlüsselaustausch nennt und das TLS-Profil diese Kurve ebenso wenig anbietet. Bei Ed25519 ist das
   anders: Welche Schlüsselart ein Gerät hat, bestimmt das Gerät.
7. **Zertifikate** allein im Format von OpenSSH. Es bindet Gerätename und Gültigkeit in einem Schritt. Zertifikate nach
   X.509 (RFC 6187) brauchten zusätzlich Zwischenstellen und eine Rückrufprüfung; sie bleiben außen vor, bis ein Ziel
   sie verlangt.
8. **Anmeldung:** mit `SSH_KEY`, das Benutzername und Schlüsselpaar trägt. Ein Passwort kommt als `CLIENT_CREDENTIALS`
   mit dem Benutzernamen als `clientId`, allein mit der Abweichung.
9. **Scheitern** ist `TRANSPORT_NOT_SECURED`. Der Auftrag wartet und wird gemeldet. Hat der Betreiber den Schlüssel
   hinterlegt, läuft er mit dem nächsten Versuch weiter, spätestens nach der Höchstwartezeit; das gilt schon für jede
   Transportabsicherung. Ist die Zuordnung nicht lesbar, ist das ein vorübergehender Fehler.
10. **Grenze.** Fremden Code im selben Prozess kann die Bibliothek nicht zwingen. Dass ein Connector fragt und sich an
    die Antwort hält, belegt `PTC-CT-30` mit seiner eigenen SSH-Bibliothek. Das Testkit bringt keine mit.

| Ablauf | Ausgang | Fall |
|---|---|---|
| Kein Schlüssel hinterlegt, falscher Schlüssel | keine Anmeldung, `TRANSPORT_NOT_SECURED` | `PRV-CT-207`, `PTC-CT-30` |
| Zwei Schlüssel hinterlegt, danach einer entfernt | beide gelten; der entfernte für keine neue Verbindung, auch in laufender Session | `PRV-CT-207`, `PTC-CT-30` |
| Zertifikat abgelaufen oder für ein anderes Gerät | wie falscher Schlüssel | `PRV-CT-207`, `PTC-CT-30` |
| Abweichung ohne Begründung oder außerhalb der Liste | Start scheitert | `PRV-CT-208` |
| Abweichung an einer von zwei Zielbindungen | gilt allein dort, mit Bericht und Audit | `PRV-CT-208` |
| Passwort ohne Abweichung | wird nicht gesendet, `TRANSPORT_NOT_SECURED` | `PTC-CT-30` |
| Zuordnung nicht lesbar | keine Anmeldung, vorübergehender Fehler, kein `TRANSPORT_NOT_SECURED` | `PRV-CT-207`, `PTC-CT-30` |
| Schlüssel nachträglich hinterlegt | Auftrag läuft ohne Neustart und ohne Entscheidung weiter | `PRV-CT-207` |

## Zur Annahme durch den Operator

Netzgeräte werden oft über SSH verwaltet. Damit niemand sich als Gerät ausgeben kann, hinterlegt der Betreiber vorher
den Schlüssel jedes Geräts. Unsere Bibliothek prüft ihn, bevor der Connector Benutzername, Schlüssel oder Passwort
sendet.

**Vorschlag:** Die Schlüssel stehen dort, wo der Betreiber schon Adresse und Zugangsdaten eines Geräts einträgt. Neue
Geräte brauchen keinen Neustart. Ausnahmen bei den Verfahren gelten nur je Gerät, mit Begründung, Bericht und Audit;
sie brauchen einen Neustart.

**Zu entscheiden sind drei Fragen.** Mindestens ein Verfahren muss als Ausnahme einstellbar bleiben, weil das
Lastenheft das zusagt.

1. **Ed25519-Schlüssel:** Manche Geräte weisen sich mit dieser modernen Schlüsselart aus. Die BSI-Richtlinie nennt sie
   nicht, rät aber auch nicht ab. Dürfen wir sie ohne Ausnahme zulassen? Empfehlung: ja, wie schon bei Tokens. Bei Nein
   braucht jedes Gerät, das nur Ed25519 kann, eine Ausnahme mit Begründung und Neustart.
2. **Zertifikate für Geräte:** Statt den Schlüssel jedes Geräts einzutragen, kann der Betreiber eine Stelle eintragen,
   die den Geräten Ausweise ausstellt. Einen gestohlenen Ausweis können wir nicht automatisch als gesperrt erkennen. Er
   gilt, bis er abläuft oder der Betreiber die Stelle bei diesem Gerät entfernt. Bei TLS ist das nur als Ausnahme
   erlaubt. Dürfen wir solche Zertifikate trotzdem ohne Ausnahme zulassen? Empfehlung: ja, weil der Betreiber sie je
   Gerät ausdrücklich einrichtet; die Anleitung rät zu kurzen Laufzeiten. Bei Nein braucht jedes Gerät mit Zertifikat
   eine Ausnahme mit Begründung und Neustart.
3. **Ausnahmen für ältere Geräte:** Darf der Betreiber je Gerät, mit Begründung, Bericht und Audit, diese drei Dinge
   erlauben: RSA-Schlüssel ab 2048 Bit und zwei weitere Verfahren zum Schlüsselaustausch (`curve25519` und Gruppe 14)?
   Empfehlung: ja. Bei Nein lassen sich Geräte, die nur das können, nicht anbinden. Lehnst du alle drei ab und sagst bei
   1 und 2 Ja, müssten wir auch das Lastenheft ändern. Die Anmeldung mit Passwort hast du dort schon als Ausnahme je
   Gerät freigegeben.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Schlüssel in der Zuordnung, Prüfung ohne SSH-Bibliothek (gewählt)** | Kein Neustart je Gerät; Prüfung einmal gebaut; freie Wahl der SSH-Bibliothek | Der Connector muss fragen; nur der Vertragsfall belegt es |
| B — Schlüssel an der Einbindung wie die TLS-Anker | Ein Ort für alles | Neustart je neuem Gerät und je Schlüsselwechsel; Entzüge stünden so lange still |
| C — Bibliothek liefert eine fertige SSH-Verbindung | Stärkste Durchsetzung | Erzwingt eine SSH-Bibliothek in jeder Anwendung; `blf-provisioning` darf keine Netzwerk-Bibliothek enthalten |
| D — nur die Werte übergeben, jeder Connector prüft selbst | Kleinster Vertrag | Zertifikat, Name und Gültigkeit prüft jeder neu; ein Fehler öffnet den Zugang für ein falsches Gerät |
| E — Schlüsselpaar als `KEY_AND_CERTIFICATE_CHAIN` ohne Zertifikat | [ADR-0062](0062-zugangsdaten-ueber-secretprovider.md) bliebe ganz | Der Benutzername fehlt; die Art sagt etwas anderes, als sie trägt |

## Konsequenz

- Positiv: NETCONF und andere Protokolle über SSH werden möglich, ohne dass die Bibliothek eine Abhängigkeit erhält.
- Positiv: Ein Schlüssel, der auf keinem hinterlegten beruht, wird an einer Stelle abgewiesen.
- Negativ, akzeptiert: Der Betreiber muss den Schlüssel jedes Geräts über einen vertrauenswürdigen Weg lesen, bevor er
  es anbindet. Das verlangt das Lastenheft.
- Negativ, akzeptiert: Für OpenSSH-Zertifikate gibt es keine Rückrufprüfung. Ein verlorenes Gerät sperrt der Betreiber,
  indem er die Stelle entfernt; kurze Laufzeiten begrenzen den Schaden. Die Betreiberanleitung nennt das.
- Negativ, akzeptiert: Für `iam` gibt es keinen SSH-Weg. Kein ausgelieferter Connector braucht ihn; eine
  SSH-Verbindung eines eigenen IAM-Connectors gilt nicht als Transportabsicherung.
- Negativ, akzeptiert: Das Audit nennt bei einem Schlüsselwechsel die geänderte Zuordnung, nicht, dass sich ein
  SSH-Schlüssel geändert hat. Das Lastenheft verlangt es nicht; die Übergabe des Betreibers zeigt es.
- Negativ, akzeptiert: Jede neue SSH-Verbindung liest die Zuordnung erneut aus der Datenhaltung.
- Folgepflicht: Kein Release der Bibliothek ohne diese Felder, sonst baut die erste Umsetzung einen eigenen Weg.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Unbekannter Schlüssel angenommen oder hinterlegt | `PRV-CT-207`, `PTC-CT-30` | `make contract-test` |
| Name, Gültigkeit, Art oder Signatur des Zertifikats nicht geprüft | `PRV-CT-207` | `make contract-test` |
| Schlüssel einer anderen Gegenstelle oder Zielbindung gilt | `PRV-CT-207` | `make contract-test` |
| Schlüssel je Session festgehalten statt je Frage gelesen | `PRV-CT-207`, Wechsel | `make contract-test` |
| Connector behält eine frühere Antwort oder prüft beim Erneuern der Sitzungsschlüssel nicht | `PTC-CT-30` | `make contract-test` |
| Verfahren oder Kompression außerhalb des Angebots | `PTC-CT-30`, aufgezeichnete Listen | `make contract-test` |
| Anmeldung vor der Prüfung gesendet | `PTC-CT-30`, Zähler der Gegenstelle | `make contract-test` |
| Begründung nicht geprüft, Verfahren außerhalb der Liste angenommen | `PRV-CT-208`, Start | `make contract-test` |
| Bericht oder Audit der Abweichung fehlt | `PRV-CT-208`, Bericht | `make contract-test` |
| Passwort ohne Abweichung gesendet | `PTC-CT-30` | `make contract-test` |
| Ein Modul des Frameworks bindet eine SSH-Bibliothek ein | `ARCH-NEG-10` | `make architecture-check` |

## Re-Evaluierungs-Trigger

- Ein Zielsystem weist sich allein mit einem X.509-Zertifikat über SSH aus. Ort: Nachweis von `PTC-CT-30` mit
  `notApplicable`.
- BSI TR-02102-4 nennt in einer neuen Version Ed25519, OpenSSH-Zertifikate oder hybride quantensichere Verfahren. Ort:
  Abgleich
  [SPEC-251](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
  wenn das Lastenheft die neue Version zugrunde legt.
- Eine Abweichung muss ohne Neustart gelten. Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | — |
| 2026-12-24 | Nach Review und Nachschau überarbeitet: entfernte Schlüssel wirken sofort, Vertragsfall ergänzt, drei getrennte Fragen | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator, alle drei Fragen mit Ja: Ed25519 und Zertifikate ohne Ausnahme, drei Ausnahmen je Gerät; Index führt ADR-0062 als teils abgelöst | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0217`.
