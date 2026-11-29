# ADR-0041: Samba 4 AD DC als Testinstanz für Active Directory

**Status:** Proposed

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
[`LH-RB-16`](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff),
[`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0024](0024-testumgebungen-der-cloud-ziele.md),
[ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md)

**Schärft:** [`ARC-074`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy),
[`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel),
[`SPEC-320`](../../../spec/specification.md#spec-320--active-directory-fehlerklassen),
[`SPEC-321`](../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e),
[`SPEC-322`](../../../spec/specification.md#spec-322--active-directory-integrations-e2e-szenarien)

## Kontext

[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) verlangt für den
Active-Directory-Connector Integrations-E2E gegen eine reproduzierbare Testinstanz eines AD-kompatiblen
Domänencontrollers, an der auch die Reaktivierung mit und ohne Passwort nachgewiesen wird;
[`LH-RB-16`](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff) bindet den Zugriff an LDAP mit
Transportabsicherung und schreibt für die Testinstanz kein Produkt vor. Die Gates laufen ohne Netz und ohne produktive
Zugangsdaten oder Zielsysteme
([`SPEC-052`](../../../spec/specification.md#spec-052--security-test-harness-und-orakel)), und Images werden per Digest
gepinnt ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3).
Die Operationen und Fehlerklassen, an denen sich die Instanz messen lassen muss, legen
[`SPEC-319`](../../../spec/specification.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung)
und [`SPEC-320`](../../../spec/specification.md#spec-320--active-directory-fehlerklassen) fest.

**Belege.** Eine Probe gegen Samba 4.25.1 in einem Image eines Dritten liegt unter
[`belege/0018/ad-rechte-samba-4.25.1/`](belege/0018/README.md): LDAPS und StartTLS gelingen, ein Bind ohne
Transportabsicherung wird abgewiesen, ein ohne Passwort angelegtes Konto führt `pwdLastSet` 0, und die Instanz
aktiviert es. Nicht erprobt sind der Wert von `pwdLastSet` nach dem Setzen eines Passworts, ein Image des Projekts und
die Lizenz; Aussagen zur Lizenz und zu den anderen Produkten sind nicht geprüfte Annahmen.

Entscheidungsdruck: Ohne benanntes Produkt hat der Pflichtfall von
[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) keinen Gegenstand.
Ein Produkt, das sich an den Stellen anders verhält, die der Connector braucht (Aktivierungszustand,
Kennwortrichtlinie, Fehlercodes), ließe ihn gegen ein falsches Orakel bestehen.

## Entscheidung

Wir wählen **Samba 4 als Active-Directory-Domänencontroller (Samba 4 AD DC) im Container, per Digest gepinnt, als
Testinstanz der Integrations-E2E des Active-Directory-Connectors**
([`SPEC-321`](../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e)).

1. **Produkt und Pinning.** Die Image-Referenz steht mit Digest in der Harness-Konfiguration; die Produktversion folgt
   der Versionsregel aus
   [`SPEC-321`](../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e) Nr. 1.
   Welches Image verwendet wird, ob ein fremdes oder ein im Projekt gebautes, und welcher Digest gilt, ist nicht
   festgelegt und ergibt die Erprobung.
2. **Eigenschaften je Lauf.** Vor den Szenarien belegt ein Prüflauf LDAPS und StartTLS mit einem Zertifikat der
   Test-PKI, die Abweisung eines Binds mit Passwort ohne Transportabsicherung und `pwdLastSet` 0 ohne gesetztes bzw.
   ungleich 0 nach dem Setzen eines Passworts durch die Fixture; ein Mangel ist `ERROR` (Exit 2). Dass die Instanz das
   Aktivieren ohne Passwort ablehnt, wird nicht verlangt: Sie tut es nicht, und der Connector hängt nicht daran, siehe
 [`SPEC-319`](../../../spec/specification.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung)
   Nr. 6 d).
3. **Aufbau.** Je Lauf eine frisch bereitgestellte Domäne mit deterministischen Fixtures; die Fehlerinjektion liegt auf
   TCP-Ebene im Fault-Proxy vor der Instanz, nicht im Produkt.
4. **Aussagekraft.** Der Nachweis gilt für diese Testinstanz (`testEnvironment = COMPATIBLE_INSTANCE`). Er belegt nicht
   das Verhalten eines Microsoft Active Directory, und Bericht und Release-Nachweis weisen das aus.
5. **Lizenz.** Samba steht nach
   [`SPEC-321`](../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e) unter
   GPL-3.0 (am Image nicht geprüft). Die Lizenzpolitik blockiert die Lizenz einer Testinstanz nicht, die nur im Testlauf
   als eigener Prozess läuft, nur über ihr Netzprotokoll angesprochen wird, in keinem veröffentlichten Artefakt und
   keinem Image des Builds liegt, nicht als Bibliothek eingebunden und vom Projekt nicht weitergegeben wird
   ([`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin)). Der Lizenzbericht
   weist sie mit ihrer Lizenz aus. Das ist eine Lockerung eines Gates und gilt für jede Testinstanz, die diese
   Bedingungen erfüllt, nicht nur für Samba.

**Begründung der Lockerung.** Die Pflichten der GPL knüpfen nach Annahme an das Weitergeben an, nicht an das Benutzen
(nicht rechtlich geprüft). Ein Testlauf gibt nichts weiter. Die Bedingungen halten genau diesen Fall fest: Alles, was in
ein Artefakt oder ein Image des Builds gelangt, bleibt unter der Politik.

## Verglichene Alternativen

Die Aussagen über die Produkte sind, außer wo der Kontext eine Probe nennt, nicht erprobt und nicht an Quellen
geprüft.

| Option | Pro | Contra |
|---|---|---|
| A — Windows Server mit Active Directory Domain Services, als VM oder Cloud-Instanz | Das echte Microsoft Active Directory; als einzige Option belegt sie dessen Verhalten | Proprietäre Lizenz, die [`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten) nicht nennt und die manuell zu klären wäre, mit Lizenzkosten; kein per Digest gepinnter Linux-Container; eine VM braucht Virtualisierung auf dem Prüfrechner, eine Cloud-Instanz Netz und Zugangsdaten im Gate ([`SPEC-052`](../../../spec/specification.md#spec-052--security-test-harness-und-orakel)); als optionale Zusatzprüfung zulässig, nicht als Pflichtlauf |
| B — OpenLDAP oder 389 Directory Server | LDAP-v3-Server als Container; OpenLDAP ist bereits Testinstanz des LDAP-Ziels | Kein AD-kompatibler Domänencontroller: `userAccountControl`, `objectGUID`, `pwdLastSet`, Bereichsabfragen und die Fehlercodes eines Active Directory wären nicht vorhanden oder nachzubauen; der Pflichtfall von [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) wäre nicht erfüllt |
| C — FreeIPA | Quelloffene Identitätsverwaltung unter Linux mit LDAP und Kerberos | Eigenes Domänen- und Schemamodell und kein Active-Directory-Domänencontroller; mit Active Directory arbeitet es nach Annahme über eine Vertrauensstellung zusammen, statt es zu ersetzen; ein schwererer Aufbau ohne Gewinn für das Orakel |
| D — Eigener AD-Fake im Target-Fake-Rahmen | Volle Kontrolle über Fehlerinjektion, Fehlercodes und Digest; keine fremde Lizenz | Ein eigener Nachbau des Verhaltens: Lesen Fake und Connector es gleich falsch, besteht der Lauf; keine reale Testinstanz eines Domänencontrollers; eigener Code mit Pflegeaufwand |
| E — Nichts festlegen, Produkt nach Eigenschaften in der Harness-Konfiguration | Kein Festlegungsaufwand | Läufe sind nicht reproduzierbar, das Orakel hängt vom gewählten Produkt, Lizenz und Eigenschaften bleiben ungeprüft |
| **F — Samba 4 AD DC im Container, per Digest (gewählt)** | Ein AD-kompatibler Domänencontroller, der ohne Netz und ohne Anbieter-Zugangsdaten als Linux-Container läuft; Fehlerinjektion produktunabhängig über den Proxy | Aktiviert Konten ohne Passwort; nur teilweise erprobt; GPL-3.0, tragbar nur als Testinstanz ohne Weitergabe; belegt nicht Microsoft Active Directory; Image und Einrichtung der Domäne sind offen |

Für die Behandlung der Lizenzen von Testinstanzen wurden zusätzlich verglichen:

| Option | Pro | Contra |
|---|---|---|
| **A — Testinstanzen ohne Weitergabe blockieren nicht, ihre Lizenz wird ausgewiesen (gewählt)** | Folgt dem Anlass der Lizenzpflichten; eine Regel für alle Testinstanzen; die Lizenzen bleiben sichtbar | Gilt auch für AGPL und SSPL; die Einhaltung der Bedingungen muss das Gate aus Angaben ableiten |
| B — Befristete Ausnahme je Testinstanz | Jede Abweichung einzeln genehmigt | Eine verbotene Lizenz kann keine Ausnahme legitimieren ([`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag)); der Weg müsste dafür selbst geöffnet werden, und befristet wäre er für einen dauerhaften Bedarf |
| C — GPL für alles zulassen | Kein Sonderfall | Ausgelieferte Artefakte stünden nicht mehr verlässlich unter den zugesagten Bedingungen; widerspricht [`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) |
| D — Nur Testinstanzen mit erlaubter Lizenz | Politik bleibt unverändert | Für Active Directory ist keine solche Testinstanz bekannt (Optionen oben), und der Pflichtfall hätte keinen Gegenstand |

## Konsequenzen

- Positiv: Der Pflichtfall hat ein benanntes Produkt; der Bericht trägt `targetVersion`, `targetImageDigest` und
  `testEnvironment`
  ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4).
- Positiv: Ein Mangel der drei Eigenschaften aus Nr. 2 fällt vor den Szenarien auf, nicht als scheinbarer Fehler des
  Connectors.
- Negativ: Der Nachweis belegt Samba, nicht Microsoft Active Directory. Abweichungen bei Fehlercodes,
  Kennwortrichtlinie, `pwdLastSet`, `userAccountControl`, Bereichsabfragen oder Referrals bleiben unentdeckt; wer den
  Connector gegen ein Microsoft Active Directory einsetzt, erprobt ihn dort.
- Negativ: Zeigt die Erprobung eine fehlende Eigenschaft, ist das Produkt ungeeignet, und bis zu einer Folge-ADR hat
  das Gate des Ziels keine Testinstanz; ein fehlender Lauf blockiert jedes Release.
- Positiv: Die Lizenz der Testinstanz steht dem Gate des Ziels nicht entgegen.
- Negativ: Die Lockerung deckt jede Lizenz einer solchen Testinstanz, auch AGPL und SSPL. Wer eine Testinstanz später
  als eigenes Image veröffentlicht, fällt unter die Politik zurück.
- Folgepflicht **Erprobung vor der ersten Welle**, mit Image, Version und Digest, deren Ergebnis unter `belege/`
  neben den ADRs abgelegt wird, wie die Läufe in [ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md):
  1. LDAPS und StartTLS mit einem Zertifikat der Test-PKI;
  2. Abweisung eines Binds mit Passwort ohne Transportabsicherung;
  3. `pwdLastSet` 0 ohne gesetztes und ungleich 0 nach dem Setzen eines Passworts;
  4. Anlegen eines Benutzers mit deaktiviertem Konto, ohne Passwort und ohne `PASSWD_NOTREQD`;
  5. Fehlercodes bei Mitgliedschaften: Hinzufügen eines vorhandenen und Entfernen eines fehlenden Mitglieds, im
     Abgleich mit
     [`SPEC-320`](../../../spec/specification.md#spec-320--active-directory-fehlerklassen).
- Folgepflicht: Die Lizenzprüfung erhält je Testinstanz die Angaben, aus denen die Bedingungen folgen. Das
  Advisory-Gate bleibt unberührt und prüft das Image wie das anderer Testinstanzen.
- Folgepflicht: Die Image-Referenz wird per Digest gepinnt; Version und Digest ändern sich nur durch eine reviewte
  Änderung mit eigenen Läufen.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Die Testinstanz belegt weder die delegierten Rechte noch das Verhalten eines Microsoft Active Directory (`THR-037`) | `ARC-074` | Der Nachweis läuft gegen Samba; wer den Connector gegen ein Microsoft Active Directory einsetzt, erprobt ihn dort | eine Abweichung zu einem Microsoft Active Directory bekannt wird oder eine Testumgebung dafür verfügbar wird, die im Gate laufen kann |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Prüflauf und Integrations-E2E | Vor `AD-E2E-001` belegt der Prüflauf die Eigenschaften aus Nr. 2, ein Mangel ist `ERROR` (Exit 2) und kein Szenario läuft; danach `AD-E2E-001` bis `AD-E2E-013` in beiden Kompositionen des Nachweises ([`SPEC-322`](../../../spec/specification.md#spec-322--active-directory-integrations-e2e-szenarien)) | `make ad-e2e-embedded`, `make ad-e2e-distributed` |
| Lizenzprüfung | `SC-11`: eine Testinstanz unter GPL nach den Bedingungen ergibt `PASS` mit Ausweis, dieselbe Lizenz als Bibliothek in einem Image des Builds `FAIL` | `make supply-chain-check` |
| Berichtsprüfung | Der Bericht trägt `testEnvironment = COMPATIBLE_INSTANCE`, `compatibilityNotice`, `targetVersion` und `targetImageDigest`; ein fehlendes Feld, ein Tag ohne Digest oder ein abweichender Digest bricht den Lauf ([`SPEC-321`](../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e) Nr. 4, [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Erprobung oder der Prüflauf für die gepinnte Version eine der Eigenschaften nicht zeigt und keine neuere Version
  desselben Produkts den Befund behebt;
- das Projekt eine Testinstanz weitergibt, die Lizenzpolitik Testinstanzen wieder einbezieht oder die Lizenz von Samba
  wechselt;
- ein Pflichtfall aus
  [`SPEC-322`](../../../spec/specification.md#spec-322--active-directory-integrations-e2e-szenarien) nur mit einem
  Zustand bestehbar ist, den weder die Testinstanz noch der Fault-Proxy erzeugt;
- aus Betrieb oder Zusatzprüfung eine Abweichung zu einem Microsoft Active Directory bekannt wird (Messgröße: ein
  Pflichtfall, der gegen Samba besteht und gegen Microsoft Active Directory scheitert);
- Samba für die gepinnte Hauptversion keine Sicherheitskorrekturen mehr bereitstellt;
- eine Testumgebung eines Microsoft Active Directory verfügbar wird, die ohne Netz und ohne Zugangsdaten im Gate läuft
  und deren Lizenz die Lizenzpolitik trägt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-26 | Proposed | — |
