# ADR-0041: Samba 4 AD DC als Testinstanz für Active Directory

**Status:** Proposed

**Datum:** 2026-11-26

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
[`LH-RB-16`](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff),
[`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0024](0024-testumgebungen-der-cloud-ziele.md),
[ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md)

**Schärft:** [`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-320`](../../../spec/spezifikation.md#spec-320--active-directory-fehlerklassen),
[`SPEC-321`](../../../spec/spezifikation.md#spec-321--active-directory-testinstanz-der-integrations-e2e),
[`SPEC-322`](../../../spec/spezifikation.md#spec-322--active-directory-integrations-e2e-szenarien)

## Kontext

[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) verlangt für den
Active-Directory-Connector Integrations-E2E gegen eine reproduzierbare Testinstanz eines AD-kompatiblen
Domänencontrollers, die das Aktivieren ohne Passwort ablehnt;
[`LH-RB-16`](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff) bindet den Zugriff an LDAP mit
Transportabsicherung und schreibt für die Testinstanz kein Produkt vor. Die Gates laufen ohne Netz und ohne produktive
Zugangsdaten oder Zielsysteme
([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)), und Images werden per Digest
gepinnt ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3).
Die Operationen und Fehlerklassen, an denen sich die Instanz messen lassen muss, legen
[`SPEC-319`](../../../spec/spezifikation.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung)
und [`SPEC-320`](../../../spec/spezifikation.md#spec-320--active-directory-fehlerklassen) fest.

**Belege.** Für diese Entscheidung gibt es keinen Lauf und keine Sichtung von Quelltext, Dokumentation oder
Lizenztexten eines der genannten Produkte. Alle Aussagen über Eigenschaften und Lizenzen der Produkte sind nicht
erprobte und nicht geprüfte Annahmen; die Folgepflicht Erprobung (Konsequenzen) holt das für das gewählte Produkt nach.

Entscheidungsdruck: Ohne benanntes Produkt hat der Pflichtfall von
[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) keinen Gegenstand.
Ein Produkt, das sich an den Stellen anders verhält, die der Connector braucht (Aktivierungszustand,
Kennwortrichtlinie, Fehlercodes), ließe ihn gegen ein falsches Orakel bestehen.

## Entscheidung

Wir wählen **Samba 4 als Active-Directory-Domänencontroller (Samba 4 AD DC) im Container, per Digest gepinnt, als
Testinstanz der Integrations-E2E des Active-Directory-Connectors**
([`SPEC-321`](../../../spec/spezifikation.md#spec-321--active-directory-testinstanz-der-integrations-e2e)).

1. **Produkt und Pinning.** Die Image-Referenz steht mit Digest in der Harness-Konfiguration; die Produktversion folgt
   der Versionsregel aus
   [`SPEC-321`](../../../spec/spezifikation.md#spec-321--active-directory-testinstanz-der-integrations-e2e) Nr. 1.
   Welches Image verwendet wird, ob ein fremdes oder ein im Projekt gebautes, und welcher Digest gilt, ist nicht
   festgelegt und ergibt die Erprobung.
2. **Eigenschaften je Lauf.** Vor den Szenarien belegt ein Prüflauf LDAPS und StartTLS mit einem Zertifikat der
   Test-PKI, die Abweisung eines Binds mit Passwort ohne Transportabsicherung und die Ablehnung des Aktivierens ohne
   Passwort; ein Mangel ist `ERROR` (Exit 2).
3. **Aufbau.** Je Lauf eine frisch bereitgestellte Domäne mit deterministischen Fixtures; die Fehlerinjektion liegt auf
   TCP-Ebene im Fault-Proxy vor der Instanz, nicht im Produkt.
4. **Aussagekraft.** Der Nachweis gilt für diese Testinstanz (`testEnvironment = COMPATIBLE_INSTANCE`). Er belegt nicht
   das Verhalten eines Microsoft Active Directory, und Bericht und Release-Nachweis weisen das aus.
5. **Lizenz.** Samba steht nach
   [`SPEC-321`](../../../spec/spezifikation.md#spec-321--active-directory-testinstanz-der-integrations-e2e) unter
   GPL-3.0 (am Image nicht geprüft). Es ist Testmittel: Es läuft nur im Testlauf als eigener Prozess, wird über LDAP
   angesprochen, ist Bestandteil keines ausgelieferten Artefakts oder Images und wird nicht veröffentlicht oder
   mitgeliefert; kein Artefakt hängt von einer Bibliothek aus Samba ab. Auf dieser Grundlage ordnet diese ADR die
   Testinstanz außerhalb des Geltungsbereichs der Lizenzpolitik ein.

**Einordnung gegen die Lizenzpolitik.**
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) verbietet GPL ohne Classpath-Ausnahme. Ihr
Geltungsbereich nennt die Bestandteile ausgelieferter Artefakte und Images; für ein Werkzeug, das der Build nur aufruft
und das in keinem ausgelieferten Artefakt liegt, zählt dessen eigene Lizenz. Testinstanzen nennt er nicht. Die
Einordnung in Nr. 5 ist deshalb eine Auslegung, die der Wortlaut nicht ausdrücklich trägt:

- a) Gilt die Testinstanz als Werkzeug, das der Build nur aufruft, ist GPL-3.0 verboten. Eine verbotene Lizenz kann
  keine Ausnahme legitimieren
  ([`SPEC-071`](../../../spec/spezifikation.md#spec-071--ausnahme--und-risikoakzeptanzvertrag),
  [`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin)); das Produkt entfiele.
- b) Die Entscheidungen zu anderen Testinstanzen lassen deren Images im Lizenz-Gate prüfen
  ([ADR-0024](0024-testumgebungen-der-cloud-ziele.md),
  [ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md)). Die Einordnung in Nr. 5 weicht davon für diese
  Testinstanz ab.
- c) Die Einordnung wirkt erst, wenn die Lizenzpolitik sie ausdrücklich trägt (Folgepflicht).

## Verglichene Alternativen

Die Aussagen über die Produkte sind nicht erprobt und nicht an Quellen geprüft.

| Option | Pro | Contra |
|---|---|---|
| A — Windows Server mit Active Directory Domain Services, als VM oder Cloud-Instanz | Das echte Microsoft Active Directory; als einzige Option belegt sie dessen Verhalten | Proprietäre Lizenz, die [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) nicht nennt und die manuell zu klären wäre, mit Lizenzkosten; kein per Digest gepinnter Linux-Container; eine VM braucht Virtualisierung auf dem Prüfrechner, eine Cloud-Instanz Netz und Zugangsdaten im Gate ([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)); als optionale Zusatzprüfung zulässig, nicht als Pflichtlauf |
| B — OpenLDAP oder 389 Directory Server | LDAP-v3-Server als Container; OpenLDAP ist bereits Testinstanz des LDAP-Ziels | Kein AD-kompatibler Domänencontroller: `userAccountControl`, `objectGUID`, die Ablehnung des Aktivierens ohne Passwort, Bereichsabfragen und die Fehlercodes eines Active Directory wären nicht vorhanden oder nachzubauen; der Pflichtfall von [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) wäre nicht erfüllt |
| C — FreeIPA | Quelloffene Identitätsverwaltung unter Linux mit LDAP und Kerberos | Eigenes Domänen- und Schemamodell und kein Active-Directory-Domänencontroller; mit Active Directory arbeitet es nach Annahme über eine Vertrauensstellung zusammen, statt es zu ersetzen; ein schwererer Aufbau ohne Gewinn für das Orakel |
| D — Eigener AD-Fake im Target-Fake-Rahmen | Volle Kontrolle über Fehlerinjektion, Fehlercodes und Digest; keine fremde Lizenz | Ein eigener Nachbau des Verhaltens: Lesen Fake und Connector es gleich falsch, besteht der Lauf; keine reale Testinstanz eines Domänencontrollers; eigener Code mit Pflegeaufwand |
| E — Nichts festlegen, Produkt nach Eigenschaften in der Harness-Konfiguration | Kein Festlegungsaufwand | Läufe sind nicht reproduzierbar, das Orakel hängt vom gewählten Produkt, Lizenz und Eigenschaften bleiben ungeprüft |
| **F — Samba 4 AD DC im Container, per Digest (gewählt)** | Nach Annahme ein AD-kompatibler Domänencontroller, der ohne Netz und ohne Anbieter-Zugangsdaten als Linux-Container läuft; Fehlerinjektion produktunabhängig über den Proxy | Eigenschaften nicht erprobt; GPL-3.0 mit offener Einordnung gegen die Lizenzpolitik; belegt nicht Microsoft Active Directory; Image und Einrichtung der Domäne sind offen |

## Konsequenzen

- Positiv: Der Pflichtfall hat ein benanntes Produkt; der Bericht trägt `targetVersion`, `targetImageDigest` und
  `testEnvironment`
  ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4).
- Positiv: Ein Mangel der drei Eigenschaften aus Nr. 2 fällt vor den Szenarien auf, nicht als scheinbarer Fehler des
  Connectors.
- Negativ: Der Nachweis belegt Samba, nicht Microsoft Active Directory. Abweichungen bei Fehlercodes,
  Kennwortrichtlinie, `userAccountControl`, Bereichsabfragen oder Referrals bleiben unentdeckt; wer den Connector gegen
  ein Microsoft Active Directory einsetzt, erprobt ihn dort.
- Negativ: Zeigt die Erprobung eine fehlende Eigenschaft, ist das Produkt ungeeignet, und bis zu einer Folge-ADR hat
  das Gate des Ziels keine Testinstanz; ein fehlender Lauf blockiert jedes Release.
- Negativ: Die Lizenzeinordnung ist offen; wird sie verworfen, ist die Produktwahl neu zu treffen.
- Negativ: Die Images der Testinstanz und ihre Bestandteile sind nach der Einordnung in Nr. 5 nicht von der
  Lizenzprüfung erfasst.
- Folgepflicht **Erprobung vor der ersten Welle**, mit Image, Version und Digest, deren Ergebnis unter `belege/`
  neben den ADRs abgelegt wird, wie die Läufe in [ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md):
  1. LDAPS und StartTLS mit einem Zertifikat der Test-PKI;
  2. Abweisung eines Binds mit Passwort ohne Transportabsicherung;
  3. Ablehnung des Aktivierens eines Kontos ohne Passwort (Kennwortrichtlinie der Domäne);
  4. Anlegen eines Benutzers mit deaktiviertem Konto, ohne Passwort und ohne `PASSWD_NOTREQD`;
  5. Fehlercodes bei Mitgliedschaften: Hinzufügen eines vorhandenen und Entfernen eines fehlenden Mitglieds, im
     Abgleich mit
     [`SPEC-320`](../../../spec/spezifikation.md#spec-320--active-directory-fehlerklassen).
- Folgepflicht: Vor dem ersten Lauf des Gates trägt eine reviewte Änderung der Lizenzpolitik
  ([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) die Einordnung der Testinstanz
  ausdrücklich, oder sie wird verworfen und diese ADR abgelöst. Dieselbe Änderung legt fest, ob das Advisory-Gate
  das Image prüft.
- Folgepflicht: Die Image-Referenz wird per Digest gepinnt; Version und Digest ändern sich nur durch eine reviewte
  Änderung mit eigenen Läufen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Prüflauf und Integrations-E2E | Vor `AD-E2E-001` belegt der Prüflauf die Eigenschaften aus Nr. 2, ein Mangel ist `ERROR` (Exit 2) und kein Szenario läuft; danach `AD-E2E-001` bis `AD-E2E-013` in beiden Kompositionen des Nachweises ([`SPEC-322`](../../../spec/spezifikation.md#spec-322--active-directory-integrations-e2e-szenarien)) | `make ad-e2e-embedded`, `make ad-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `testEnvironment = COMPATIBLE_INSTANCE`, `compatibilityNotice`, `targetVersion` und `targetImageDigest`; ein fehlendes Feld, ein Tag ohne Digest oder ein abweichender Digest bricht den Lauf ([`SPEC-321`](../../../spec/spezifikation.md#spec-321--active-directory-testinstanz-der-integrations-e2e) Nr. 4, [`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Erprobung oder der Prüflauf für die gepinnte Version eine der Eigenschaften nicht zeigt und keine neuere Version
  desselben Produkts den Befund behebt;
- die Lizenzpolitik die Testinstanz ihrem Geltungsbereich zurechnet oder die Lizenz von Samba wechselt;
- ein Pflichtfall aus
  [`SPEC-322`](../../../spec/spezifikation.md#spec-322--active-directory-integrations-e2e-szenarien) nur mit einem
  Zustand bestehbar ist, den weder die Testinstanz noch der Fault-Proxy erzeugt;
- aus Betrieb oder Zusatzprüfung eine Abweichung zu einem Microsoft Active Directory bekannt wird (Messgröße: ein
  Pflichtfall, der gegen Samba besteht und gegen Microsoft Active Directory scheitert);
- Samba für die gepinnte Hauptversion keine Sicherheitskorrekturen mehr bereitstellt;
- eine Testumgebung eines Microsoft Active Directory verfügbar wird, die ohne Netz und ohne Zugangsdaten im Gate läuft
  und deren Lizenz die Lizenzpolitik trägt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-26 | Proposed | — |
