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
**Berührte Spec-Stellen:** `SPEC-357` Nr. 2, 2 a) und 3 · `SPEC-446` Nr. 3 g) und 5 · `SPEC-095` f).  
**Verantwortlich:** —.  
**Autor:** Codex. **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Die Übernahme belegt jeden `SecretRef`, jede `workloadIdentity` und jede `location` installationsweit
für höchstens einen Mandanten. Die Keycloak-Basiskomposition wahrt diese Grenze einschließlich ihrer Voreinstellung.

Der Roadmap-Punkt bezeichnet bereits genau diese Belegung. Die technische Grundlage liefern der Driving Port
`OperatorBindingPort.apply` und die vorhandenen `OperatorBindingScenarios`, insbesondere
`bindsAValueInOneTenantOnly` mit Konflikt- und Freigabevarianten.
`slice-059` liefert Werttypen und Sperrverhalten der Bestandswege. `slice-132` ergänzt einen LDAP-Hinweis
zu überlappenden Basen und setzt die Abweisung einer fremden `SecretRef` in `LDAP-E2E-023` Teilfall (10) voraus.
Diese Pläne tragen je ihren eigenen Prüfgegenstand.

- `slice-250` trägt in `wave-005-iam` die Gegenstellenprüfung bei der Verwendung der Referenz.
- Die LDAP-spezifische Erkennung nach `SPEC-501` Nr. 10 gehört zu `slice-132`.
  Sie ist ein eigener Hinweis für den Betreiber.

## 2. Definition of Done

- [ ] `OperatorBindingPort.apply` hält in der produktiven Übernahmetransaktion die Belegungen nach `SPEC-357` Nr. 2 a).
      Die Schlüsselbildung folgt den drei vorgegebenen kanonischen JSON-Arrays und SHA-256.
      Der Claim-Pfad arbeitet ohne Mandantenkennung nach `SPEC-446` Nr. 3 a). `referenceSecretRefs` zählen als
      `SecretRef`. Ein fremder Inhaber ergibt `OPERATOR_BINDING_INVALID` und
      `OPERATOR_BINDING_CHANGE` mit `REJECTED` im Aufrufmandanten. Der angenommene Stand, seine Version und die
      Belegungen bleiben erhalten. Fehler und Ereignis geben den anderen Mandanten nicht preis.
- [ ] Die vorhandenen Vertragsfälle sind an der produktiven Übernahme mit PostgreSQL belegt. Der Nachweis erfasst jede
      der drei Wertarten, `referenceSecretRefs` gegen `secretRefs`, zwei gleichzeitige Übernahmen desselben Werts
      mit höchstens einem Erfolg sowie die Freigabe und Rücknahme von Belegungen nach `SPEC-357` Nr. 2 a) und 3.
      Löschlauf und Restore werden an den dort festgelegten Eintrittspunkten belegt. Der Ortskonflikt trägt den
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
| `blf-security`, Umsetzung von `OperatorBindingPort.apply` | update | Neu belegte Schlüssel mit `insertIfAbsent` übernehmen, entfallene in derselben Transaktion entfernen, Rollback prüfen. |
| `blf-api` (`RecordStore`) und `blf-persistence-postgresql` (`PostgresRecordStore`) | anpassen | Die von der Belegung benötigten Claim-Operationen auf `blf_installation_binding_claim` verwenden nach `SPEC-446` Nr. 3 a) keine Mandantenkennung und keine Spalte `tenant_id`. |
| `blf-security`-Schemaressource und ihre Einbindung in die PostgreSQL-Komposition | ergänzen | `blf_installation_binding_claim` mit `claim_key` und Index `holder` nach `SPEC-446` Nr. 5 deklarieren. Die Ressource in den produktiven Schemaaufbau einbinden. |
| `OperatorBindingScenarios.kt` und produktive Testbindung | wiederverwenden / gezielt ergänzen | `SPEC-357` Nr. 2 a) gegen den realen Speicher belegen. Vorhandene Fälle für Werte, Ersatz und Rollback verwenden, Konkurrenz und Lifecycle-Anschlüsse abdecken. |
| `Basiskomposition.kt` und `BasiskompositionTest.kt` | update | Gemeinsamen Fallback `KEYCLOAK_SECRET` auflösen oder vor Nutzung nach denselben Belegungsregeln begrenzen. Betroffene Referenzwege zusammen mit dem Einstieg prüfen. |

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-003-persistenz` ist eröffnet und führt diesen Slice. `SPEC-357` Nr. 2 a)
und Nr. 3 legen die Belegung fest. `slice-254` hat den Installationspfad des `RecordStore` geliefert.
Der vorhandene PostgreSQL-Pfad liefert die Testumgebung. Dieser Slice
liefert die Übernahmetransaktion sowie die Ressource und Einbindung von `blf_installation_binding_claim`.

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
- **Folge-Slices:** `slice-250` für den W005-Teil von CO-002.
- **Risiken aus §6:** offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Betreiberübernahme mit Installationsspeicher und Referenzkomposition sind
je eine Inventur-Linie und ein struktureller Cluster. Die Kanalprüfung bei Benutzung liegt im W005-Teil.

**Vorgelagert — offene Beobachtungen sichten:** Der einschlägige Eintrag
[`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`](../observations/BEO-ALL/zugesagte-grenze-als-verstellbarer-default/state.md)
ist im Reviewer-Guide verkörpert. Registerstand beim Start neu prüfen.

Alle berührten Sub-Areas sind GF gemäß `harness/conventions.md`.
