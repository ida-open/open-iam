# ADR-0121: Einschränkungsprotokoll in der Ablage, gemeinsames Aufheben und Wiederanlaufsperre nach dem Restore

**Status:** Accepted

**Datum:** 2026-12-17

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Nr. 1 („Zwei
Ports“), Nr. 4 Satz „Löschprotokoll, danach Vermerke“ und Nr. 5, soweit dort die Reihenfolge nach einem Restore ohne
Einschränkungsprotokoll und ohne Wiederanlaufsperre steht;
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 6 Satz „Nach einem Restore gelten die
Zuordnungen und der Startzustand des Sicherungsstands“, soweit eine Zuordnung nach der Sicherung gelöst oder geändert
wurde und ihr Eintrag in der Ablage steht; [ADR-0053](0053-genehmigungsstufen-und-vertretung.md) Konsequenz „Nach einem
Restore wirkt eine im Verlustfenster beendete Vertretung wieder“, soweit die Vertretung durch eine Sicherheitssperre
oder einen Austritt mit Eintrag in der Ablage endete. Alles Übrige dieser drei ADRs gilt unverändert.

**Bezug:** [`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0053](0053-genehmigungsstufen-und-vertretung.md),
[ADR-0026](0026-lebenszyklus-der-identitaet.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[`LH-FA-62`](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)

**Schärft:** [`ARC-523`](../../../spec/architecture.md#arc-523),
[`ARC-524`](../../../spec/architecture.md#arc-524),
[`ARC-097`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-102`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-043`](../../../spec/architecture.md#arc-043),
[`SPEC-982`](../../../spec/specification.md#spec-982--einschränkungsprotokoll-einträge-port-und-ablage),
[`SPEC-983`](../../../spec/specification.md#spec-983--einschränkungsprotokoll-führen-in-der-datenhaltung),
[`SPEC-984`](../../../spec/specification.md#spec-984--einschränkungsprotokoll-anwenden-bei-der-initialisierung),
[`SPEC-985`](../../../spec/specification.md#spec-985--angabe-zum-auslöser-einer-angewendeten-sicherheitssperre),
[`SPEC-986`](../../../spec/specification.md#spec-986--gemeinsames-aufheben-einer-angewendeten-sicherheitssperre),
[`SPEC-987`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-988`](../../../spec/specification.md#spec-988--wiederanlaufsperre-und-zustand-held),
[`SPEC-989`](../../../spec/specification.md#spec-989--abfrage-und-freigabe-zurückgehaltener-aufträge),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-224`](../../../spec/specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge),
[`SPEC-451`](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz),
[`SPEC-411`](../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-680`](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne),
[`SPEC-674`](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration),
[`SPEC-677`](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 f),
[`SPEC-531`](../../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module),
[`ARC-005`](../../../spec/architecture.md#arc-005), [`ARC-222`](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs — die abgelösten Stellen bleiben im
Text der Vorgänger stehen; diese ADR löst sie ab.

## Kontext

[`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) verlangt, dass eine
bestätigte Einschränkung der Rechte einer Identität einen Restore übersteht, wenn ihr Eintrag in der Ablage steht, und
dass nach einem Restore mit Angabe kein erlaubender Provisionierungsauftrag ein Ziel vor der Freigabe des Security
Officers erreicht. Damit ist der Re-Evaluierungs-Trigger von
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) „das Lastenheft verlangt
weiteren Zustand, der einen Restore überstehen muss“ eingetreten. Die Entscheidung dort kennt zwei Ports und die
Reihenfolge Löschprotokoll, Vermerke; [ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 6
lässt nach einem Restore die Zuordnungen des Sicherungsstands gelten.

Drei Fragen haben Architektur-Wirkung: wo die Einträge liegen und wer sie anwendet, wie eine angewendete
Sicherheitssperre ihren Auslöser kennt, ohne Personendaten in die Ablage zu tragen
([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), und wie die Provisionierung
erlaubende Aufträge zurückhält, ohne Entzüge aufzuhalten.

Bedrohungen: `THR-508` (Rechte leben nach dem Restore wieder auf) und `THR-509` (Aufheben einer angewendeten Sperre
durch ihren Auslöser oder dieselbe Person).

## Entscheidung

Wir wählen **einen dritten Port der Ablage für das Einschränkungsprotokoll, geführt über einen Vertrag in
`open-iam-api` und angewendet je Teilnehmer der Initialisierung zwischen Löschprotokoll und Vermerken, eine Angabe zum
Auslöser als MAC unter einem eigenen Zweck der Schlüsselverwaltung, gebildet erst beim Schreiben in die Ablage, ein
gemeinsames Aufheben über erfasste Zustimmungen, und einen eigenen Auftragszustand `HELD`**.

1. **Dritter Port.** `RestrictionLogArchive` steht neben `DeletionLogArchive` und `DurableMarkArchive` in `blf-api`;
   `blf-archive-postgresql` setzt alle drei in derselben Datenbank um, mit eigener Tabelle und derselben Trennung der
   Rollen. Ein Eintrag trägt Mandant, Objekt, Art, Zeitpunkt, codierten Grund und eine Nutzlast nur in nicht
   rückrechenbarer Form (`SPEC-982`).
2. **Führen.** `IamRestrictionLedger` in `open-iam-api`, umgesetzt in `open-iam-identity`, schreibt in der Transaktion
   der Einschränkung Markierung und ausstehenden Eintrag; `open-iam-access` ruft ihn für Zuweisungen und Zugriffe auf,
   ohne Kante zu `open-iam-identity`. Nach dem Commit gelangt der Eintrag in die Ablage; der Befehl antwortet nach
   einem Versuch oder dem gemeldeten Rückstand und scheitert an keinem der beiden (`SPEC-983`).
3. **Reihenfolge der Initialisierung.** Im Schritt der Ablage zuerst die Einträge ohne Mandant, dann je Mandant
   Löschprotokoll, Einschränkungsprotokoll und Vermerke; im selben Schritt gleicht der Teilnehmer von `blf-security`
   die Vertrauensstände ab. Danach die Prüfoperation. Bei Restore-Angabe gehen dem die Schritte nach
   [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Nr. 5 voraus, dazu das
   Setzen der Wiederanlaufsperre und das Entfallen offener Zustimmungen (`SPEC-411` Nr. 8, `SPEC-428` Nr. 3). Das
   Löschprotokoll wendet das Framework selbst an; das Einschränkungsprotokoll wendet jeder Teilnehmer für seine Arten
   in der Ordnung der Ablage an, ohne Policy, in einer Transaktion je Eintrag; ein unbekannter Eintrag beendet die
   Initialisierung (`SPEC-984`). Die Ordnung ist der Zeitpunkt; die Einträge einer Identität zu Sperre, Aufheben und
   Austritt haben steigende Zeitpunkte, sodass die Kennung des Eintrags nur zwischen Einträgen entscheidet, deren
   Wirkung nicht von der Reihenfolge abhängt (`SPEC-982` Nr. 4, `SPEC-983` Nr. 2). Ein angewendeter Austritt hebt
   eine Sperre des Stands nicht auf; er bleibt fällig, bis die Sperre aufgehoben ist, und seine Löschfrist beginnt mit
   dem Zeitpunkt des Eintrags (`SPEC-984` Nr. 3 c), `SPEC-224` Nr. 1).
4. **Angabe zum Auslöser.** MAC über Principal und Person des Auslösers unter dem Zweck `HOLD_TRIGGER` des
   `LookupKeyProvider`, gebildet beim Schreiben in die Ablage aus dem ausstehenden Eintrag; scheitert die Bildung,
   bleibt der Eintrag ausstehend. Die Sperre selbst scheitert nie an der Schlüsselverwaltung (`SPEC-985`).
5. **Gemeinsames Aufheben.** Ist die Angabe nicht prüfbar, heben zwei Security Officer verschiedener Personen auf,
   jede Zustimmung einzeln geprüft und erfasst; eine erste Zustimmung lebt höchstens `HOLD_RELEASE_CONSENT_MAX_AGE`
   und entfällt mit jedem Restore mit Angabe (`SPEC-986`, `SPEC-987`).
6. **Wiederanlaufsperre.** `open-iam-provisioning` hält je Mandant einen Datensatz der Sperre; ein Auftrag mit
   erlaubender Operation führt unter der Sperre allein seine Entzüge aus und geht nach `HELD`, ohne Versuch und ohne
   Quarantäne. Die Freigabe durch den Security Officer einer anderen Person beendet die Sperre und stellt die Aufträge
   nach `PENDING`. Jedes Paar seiner Person mit einem nicht abgeschlossenen Auftrag bleibt zurückbehalten, gleich in
   welchem Zustand der Auftrag steht, sodass er bei seinem nächsten Schritt und auch ein überholender Auftrag auf eine
   andere Person wartet (`SPEC-988`, `SPEC-989`, `SPEC-119`). Für die Fachdomäne `iam` der Provisionierungsbibliothek
   nach [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) ist diese Sperre ihre Restore-Sperre; deren
   allgemeine Regel mit `ProvisioningRestoreLock` und Freigabe je Fachdomäne gilt für `iam` nicht
   ([`LH-FA-62`](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), `SPEC-680` Nr. 4).
   Der Worker der Bibliothek liest Sperre, Vorbehalt und die Teilung eines Auftrags über den Vertrag `RestoreHold`, den
   `open-iam-provisioning` umsetzt, sendet zuerst die Entzüge und stellt den Auftrag danach per Compare-and-Set nach
   `HELD` (`SPEC-674` Nr. 3 d), `SPEC-677` Nr. 2 f)); die Arbeit `PROVISIONING_ORDER` stößt ihn an, und
   `open-iam-provisioning` bearbeitet Aufträge nicht selbst (`SPEC-531`).
   `HELD` und die Freigabe erweitern `open-iam-api`; die Aussage von ADR-0120 Nr. 3 gilt für die Bibliothek, nicht für
   diese Erweiterung (`SPEC-674` Nr. 4).

## Verglichene Alternativen

**a) Ort der Einträge**

| Option | Pro | Contra |
|---|---|---|
| **A — Dritter Port in derselben Ablage (gewählt)** | Eigene Arten, Zeitordnung und Seitenbildung ohne Umdeutung der Vermerke; dieselbe Datenbank, dieselben Rollen | Inkompatible Änderung für eigene Adapter der Ablage; ein weiterer Vertrag im Testkit |
| B — Neue Kategorien in `DurableMarkArchive` | Kein neuer Port | Vermerke kennen Entstehen und Ende eines Zustands, keine Folge von Ereignissen in Zeitordnung; die Nutzlast des Auslösers passte in keine Kategorie; ein eigener Adapter müsste dennoch angepasst werden |
| C — Einschränkungen aus dem Audit wiederherstellen | Keine zusätzliche Ablage | Das Audit liegt in der Datenhaltung und geht mit ihr zurück; es trägt Personendaten, die die Ablage nicht tragen darf |
| D — Nach jedem Restore alle Identitäten sperren, bis ein Mensch prüft | Kein Protokoll | Widerspricht [`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d); legt den Betrieb still |

**b) Zeitpunkt der Angabe zum Auslöser**

| Option | Pro | Contra |
|---|---|---|
| **A — MAC beim Schreiben in die Ablage (gewählt)** | Die Sperre gelingt bei ausgefallener Schlüsselverwaltung; der Eintrag wartet als Rückstand | Bis zur Bildung steht der Auslöser im Klartext im ausstehenden Eintrag der Datenhaltung |
| B — MAC in der Transaktion der Sperre | Kein Klartext im ausstehenden Eintrag | Eine Sperre scheiterte an der Schlüsselverwaltung, entgegen [`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) c) |
| C — Hash ohne Schlüssel | Kein Port | Rückrechenbar durch Probieren der wenigen Principals eines Mandanten |

**c) Gemeinsames Aufheben**

| Option | Pro | Contra |
|---|---|---|
| **A — Zwei Befehle mit erfasster erster Zustimmung (gewählt)** | Jeder Principal handelt mit eigener Authentisierung; jede Zustimmung ist auditiert | Ein zusätzlicher Datensatz mit Lebensdauer |
| B — Ein Befehl mit zwei Principals | Kein Zwischenzustand | Ein Aufruf trüge die Authentisierung eines zweiten Principals, die das Framework nicht prüfen kann |
| C — Aufheben allein durch den Betreiber | Einfach | Der Betreiber ist kein Principal des Mandanten; [`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) verlangt zwei Security Officer |

**d) Zurückhalten erlaubender Aufträge**

| Option | Pro | Contra |
|---|---|---|
| **A — Eigener Zustand `HELD` (gewählt)** | Kein Worker, keine Lease, kein Versuch; Abfrage und Metrik zählen ihn genau | Ein neuer Wert in einer öffentlichen Aufzählung ändert den Signaturstand |
| B — `PENDING` mit Merkmal, das der Worker prüft | Keine neue Aufzählung | Jeder Worker müsste das Merkmal prüfen; ein vergessener Weg führte erlaubend aus |
| C — Ganze Provisionierung des Mandanten bis zur Freigabe anhalten | Einfach | Entzüge warteten auf die Freigabe, entgegen [`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) |

## Konsequenzen

- Positiv: Eine Einschränkung mit Eintrag in der Ablage gilt nach dem Restore vor jeder Anfrage; ein Neustart wendet
  nichts erneut an.
- Positiv: Die Ablage trägt keine Personendaten; die Angabe zum Auslöser ist ohne den Schlüssel des Mandanten nicht
  zuzuordnen.
- Negativ: Eigene Adapter der Ablage müssen den dritten Port umsetzen.
- Negativ: Das Anwenden verlängert die Wiederherstellung; ob das Recovery Time Objective hält, zeigt erst die Messung
  nach `SPEC-203`.
- Negativ: Nach einem Restore mit Angabe wartet jede erlaubende Änderung auf einen Security Officer.
- Negativ: Ein Ziel, das ein Recht aus einem nicht als Feld geführten Attribut ableitet, erkennt die Sperre nicht
  (`SPEC-988` Nr. 7).
- Negativ: Eine Vertretung, die im Verlustfenster auf anderem Weg als durch Sperre oder Austritt endete, wirkt nach
  dem Restore wieder; Vertretungen stehen nicht im Protokoll
  ([`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) ist geschlossen).

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Ein beim Verlust noch ausstehender Eintrag gilt nach dem Restore nicht (`THR-508`) | `ARC-523` | Das Lastenheft lässt es zu; der Rückstand ist gemeldet, bevor die Einschränkung bestätigt ist | ein Restore-Test nach `SPEC-203` Nr. 4 d) (e) eine Einschränkung mit Eintrag in der Ablage zeigt, die nach dem Restore nicht gilt (Messgröße: ein Fall im Bericht des Restore-Tests) |
| Bei nicht prüfbarer Angabe kann einer der beiden gemeinsam Aufhebenden der Auslöser sein (`THR-509`) | `ARC-523` | Das Lastenheft lässt es zu; die zweite Person ist eine andere, und beide stehen im Audit | eine angewendete Sperre durch zwei Principals derselben Person aufgehoben wird (Messgröße: ein Fall) |
| Ein aus einem nicht geführten Attribut abgeleitetes Recht erreicht das Ziel vor der Freigabe (`THR-508`) | `ARC-524` | Erkennbar ist allein, was die Abbildung eines Ziels als Feld führt | ein Connector ein Recht aus einem nicht als Feld geführten Attribut ableitet (Messgröße: ein Connector) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Port-Contract-Fixtures | `RLA-CT-01` bis `RLA-CT-03` gegen Double und Adapter | `make contract-test` |
| Lebenszyklus-E2E mit Restore | `LC-E2E-015` bis `LC-E2E-017` | `make lifecycle-e2e-embedded`, `make lifecycle-e2e-distributed` |
| Sicherheitsfälle | `SEC-528`, `SEC-529` | `make security-negative-test` |
| Architekturprüfung | `open-iam-access` erreicht `IamRestrictionLedger` allein über `open-iam-api`, keine Kante zu `open-iam-identity` | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Messung nach `SPEC-203` Nr. 4 zeigt, dass die Wiederherstellung mit dem Anwenden das Recovery Time Objective von
  [`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) verfehlt (Ort: Messbericht
  nach `SPEC-203`);
- das Lastenheft die Menge der Einschränkungen in
  [`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) ändert;
- das Lastenheft eine Lebensdauer der Zustimmung zum gemeinsamen Aufheben festlegt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-17 | Proposed | — |
| 2026-12-18 | Accepted durch den Menschen; Index führt ADR-0048, ADR-0052 und ADR-0053 als teils abgelöst | — |
