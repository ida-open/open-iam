# Slice slice-249: Belegung von Zugangsdaten und Orten je Mandant


**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i) und
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a).
[CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) Trigger 3, W003-Teil.  
**Berührte Spec-Stellen:** `SPEC-357` Nr. 2 bis 4 · `SPEC-366` Nr. 3 b) und 8 · `SPEC-123` ·
`SPEC-446` Nr. 3 g) und 5 · `SPEC-095` f).
**Verantwortlich:** —.  
**Autor:** Codex. **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Die Übernahme belegt jeden `SecretRef`, jede `workloadIdentity` und jede `location` installationsweit
für höchstens einen Mandanten. Die Keycloak-Basiskomposition wahrt diese Grenze einschließlich ihrer Voreinstellung.

Der Roadmap-Punkt bezeichnet bereits genau diese Belegung. Die technische Grundlage liefern der Driving Port
`OperatorBindingPort.apply` und die vorhandenen `OperatorBindingScenarios`, insbesondere
`bindsAValueInOneTenantOnly` mit Konflikt- und Freigabevarianten.
`slice-254` liefert den Installationspfad und das Einfügen bei freiem Primärschlüssel. `slice-059` trägt den
allgemeinen Sperrvertrag für fehlende Schlüssel. Die Claim-Konkurrenz nutzt die Primärschlüsselentscheidung
von `insertIfAbsent` nach SPEC-357 Nr. 2 a). `slice-265` liefert die kanonische Form und Rücklesbarkeit von
`bindingChange`. `slice-132` setzt den Claim-Nachweis für `LDAP-E2E-023` Teilfall (10) voraus.

Der produktive Bindungsspeicher stellt das Freigeben für einen Mandanten und das Zurücksetzen für Restore bereit.
Die PostgreSQL-Fälle prüfen diese Operationen am Bindungsspeicher. Workflow und Nachweis über die vollständigen
Eintrittspunkte des Löschlaufs und `InitializationParticipant.applyRestore` trägt der Anschluss des Lebenszyklus
in Wave 004. Der SPEC-357-Nr.-4-Vertrag hält den Aufruf der Zielentfernung in derselben Übernahmetransaktion.
Die Änderungen an Abbildung, Bestandsaufnahme und Aufträgen trägt der produktive IAM-Zielpfad in Wave 005.

- `slice-250` trägt in `wave-005-iam` die Gegenstellenprüfung bei der Verwendung der Referenz.
- Die LDAP-spezifische Erkennung nach `SPEC-501` Nr. 10 gehört zu `slice-132`.
  Sie ist ein eigener Hinweis für den Betreiber.

## 2. Definition of Done

- [ ] `OperatorBindingPort.apply` hält in der produktiven Übernahmetransaktion die Belegungen nach `SPEC-357` Nr. 2 a).
      Die Schlüsselbildung folgt den drei vorgegebenen kanonischen JSON-Arrays und SHA-256.
      Der Claim-Pfad arbeitet ohne Mandantenkennung nach `SPEC-446` Nr. 3 a). `referenceSecretRefs` zählen als
      `SecretRef`. Ein fremder Inhaber ergibt `OPERATOR_BINDING_INVALID` und
      `OPERATOR_BINDING_CHANGE` mit `REJECTED` im Aufrufmandanten. Der angenommene Stand, seine Version und die
      Belegungen bleiben erhalten. Fehler und Ereignis geben den anderen Mandanten nicht preis. Ein angenommener
      veränderter Stand führt das kanonisch aus PostgreSQL zurücklesbare `bindingChange` mit der tatsächlichen
      Differenz. Ein unveränderter vollständiger Stand schreibt weder Version noch Ereignis.
- [ ] Die vorhandenen Vertragsfälle sind an der produktiven Übernahme mit PostgreSQL belegt. Der Nachweis erfasst jede
      der drei Wertarten, `referenceSecretRefs` gegen `secretRefs`, zwei gleichzeitige Übernahmen desselben Werts
      mit höchstens einem Erfolg sowie die Freigabe und Rücknahme von Belegungen nach `SPEC-357` Nr. 2 a) und 3.
      Ein Fehler beim Erfolgs-Audit lässt Stand, Versionszeile und alle Claims unverändert. Der Test der
      Freigabeoperation für den Löschlauf lässt fremde Claims bestehen. Der Restore-Teilnehmer entfernt alle
      Claims und deaktiviert den wiederhergestellten Stand vor neuer Übergabe. Der Ortskonflikt trägt den
      W003-Anteil von `SEC-45`.
- [ ] Die Keycloak-Basiskomposition verwendet ausschließlich eine vom Betreiber wirksam gebundene Referenz oder eine
      Voreinstellung, deren zulässiger Einsatz die Eindeutigkeit wahrt. Ein Lauf mit zwei Mandanten belegt, dass
      die Komposition keine Referenz gemeinsam belegt und getrennte explizite Referenzen wirksam bleiben.
- [ ] `make gates` ist grün.
- [ ] Review-Report unter `docs/reviews/` und getrennte Verifikation liegen vor.
- [ ] Die betreiberseitige Angabe der Keycloak-Referenz ist am betroffenen Einstieg dokumentiert.
- [ ] Closure-Notiz, Steering-Loop-Lerneintrag, Beobachtungs-Register und Risikoausgänge sind fortgeschrieben.
- [ ] CO-002 und Roadmap nennen den Beleg für den W003-Teil. Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security` und `OperatorBindingPort.apply` | neu | Produktiver vollständiger Stand, Claim-Transaktion und Audit |
| Schemaressource in `blf-security` und PostgreSQL-Komposition | ergänzen | Bindungen, Versionszeile und Claims |
| Vertrag `TargetRemovalParticipant` | deklarieren und binden | Übergabe der Zielentfernung mit demselben `tx` gemäß SPEC-357 Nr. 4 |
| `OperatorBindingScenarios.kt` und produktive Testbindung | wiederverwenden / gezielt ergänzen | `SPEC-357` Nr. 2 a) gegen den realen Speicher belegen. Vorhandene Fälle für Werte, Ersatz und Rollback verwenden, Konkurrenz und Lifecycle-Anschlüsse abdecken. |
| Basiskomposition und ihre Aufrufer | update | Keycloak-Referenz vor der Nutzung wirksam übernehmen |

Die Übernahme initialisiert bei Bedarf die mandantengebundene Versionszeile in
`blf_operator_binding_state` mit `insertIfAbsent` und sperrt dann die vorhandene Zeile.
Sie vergleicht den vollständigen Stand und schreibt Bindungen und Version im selben `tx`.
`blf_installation_binding_claim` verwendet `tenantId = null`, den Schlüssel `claim_key` und den Index `holder`.
Der produktive PostgreSQL-Fall belegt an zwei Verbindungen das tatsächliche Warten an der Primärschlüsseleinfügung
und nach Commit oder Rollback den endgültigen Besitzer. Eine fachliche Abweisung rollt sämtliche Änderungen
zurück und erfasst danach `REJECTED` im Aufrufmandanten. Die Erfolgserfassung gehört in die Übernahmetransaktion.

Der konkrete Bindungsspeicher verwendet die bereits vorhandenen Installationsoperationen des `RecordStore`.
Der Zielentfernungsvertrag wird am Aufruf mit derselben Transaktion geprüft. Die produktive Fachumsetzung
der Zielwirkung und der Anschluss an die vollständigen Workflows werden über die in §1 genannten Träger belegt.

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-003-persistenz` ist eröffnet und führt diesen Slice. `SPEC-357` Nr. 2 a)
und Nr. 3 legen die Belegung fest. `slice-254` liegt in `done/` und liefert den Installationspfad des
`RecordStore`. `slice-265` liegt in `done/` und belegt den produktiven PostgreSQL-Roundtrip von
`bindingChange`. Der bestehende PostgreSQL-Durchstich trägt die Fälle dieses Slice.

- `in-progress` → `next`, wenn der Zuschnitt außer dem Träger der Belegung und den betroffenen Kompositionseinstiegen
  weitere ungebundene Schnittstellenarbeit verlangt.
- `in-progress` → `open`, wenn eine im Plan konkret benannte externe Transaktions- oder Schemafunktion ausfällt.

## 5. Closure-Trigger

Transaktions-, Konkurrenz- und Kompositionsbelege liegen auf dem integrierten Stand vor. Review und Verifikation sind
dokumentiert. Die Closure-Notiz hält den Lerneintrag und verankert den W003-Nachweis in CO-002 und der Roadmap.

## 6. Risiken und offene Punkte

- Ein Katalogfall belegt die In-Memory-Umsetzung, während eine produktive Transaktion die Belegung vorzeitig freigibt.
  Der Produktionsnachweis deckt die Freigabe und die konkurrierende Übernahme ab. **Ausgang:** bei Closure eintragen.
- Ein alter Kompositionsaufruf greift weiter auf die gemeinsame Referenz zu. Der Nachweis umfasst die
  normale Basiskomposition
  und ihre Aufrufer. **Ausgang:** bei Closure eintragen.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen.
- **Was ging anders als geplant:** offen.
- **Steering-Loop-Eintrag:** offen.
- **Beobachtungs-Register:** offen.
- **Folge-Slices:** `slice-250` für den W005-Teil von CO-002. In Wave 004 prüft der Anschluss von
  `FrameworkLifecycle` und Mandantenlöschlauf die produktive Bindung der Restore- und Freigabeoperation.
  Der IAM-Zielpfad in Wave 005 prüft die tatsächliche Weiterverarbeitung nach SPEC-357 Nr. 4.
- **Risiken aus §6:** offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Betreiberübernahme mit Installationsspeicher und Referenzkomposition sind
je eine Inventur-Linie und ein struktureller Cluster. Die Kanalprüfung bei Benutzung liegt im W005-Teil.

**Vorgelagert — offene Beobachtungen sichten:** Der einschlägige Eintrag
[`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`](../observations/BEO-ALL/zugesagte-grenze-als-verstellbarer-default/state.md)
ist im Reviewer-Guide verkörpert. Registerstand beim Start neu prüfen.

Alle berührten Sub-Areas sind GF gemäß `harness/conventions.md`.
