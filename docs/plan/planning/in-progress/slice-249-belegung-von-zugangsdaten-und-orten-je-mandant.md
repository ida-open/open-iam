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
**Berührte Spec-Stellen:** `SPEC-095` f) · `SPEC-123` · `SPEC-357` Nr. 2 bis 4 und 7 ·
`SPEC-366` Nr. 3 b) und 8 · `SPEC-386` Nr. 6 · `SPEC-402` Nr. 2 · `SPEC-440` Nr. 6 · `SPEC-442` ·
`SPEC-446` Nr. 3 g) und 5 · `SPEC-453` Nr. 1 bis 3 · `SPEC-506` Nr. 1.
**Verantwortlich:** Codex (Zweig slice-249).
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
Die Sicherheits-Übernahme validiert `singleHolder` , hält die Rechtezählerregel und schreibt Audit-Diff und
Warnungen.
Die fachliche Anwendung der Erklärung in der IAM-Policy trägt der Anschluss des IAM-Zielpfads in Wave 005.

- `slice-250` trägt in `wave-005-iam` die Gegenstellenprüfung bei der Verwendung der Referenz.
- Die LDAP-spezifische Erkennung nach `SPEC-501` Nr. 10 gehört zu `slice-132`.
  Sie ist ein eigener Hinweis für den Betreiber.

## 2. Definition of Done

- [x] `OperatorBindingPort.apply` hält in der produktiven Übernahmetransaktion die Belegungen nach `SPEC-357` Nr. 2
  a).
      Die Schlüsselbildung folgt den drei vorgegebenen kanonischen JSON-Arrays und SHA-256.
      Der Claim-Pfad arbeitet ohne Mandantenkennung nach `SPEC-446` Nr. 3 a). `referenceSecretRefs` zählen als
      `SecretRef`. Ein fremder Inhaber ergibt `OPERATOR_BINDING_INVALID` und
      `OPERATOR_BINDING_CHANGE` mit `REJECTED` im Aufrufmandanten. Der angenommene Stand, seine Version und die
      Belegungen bleiben erhalten. Fehler und Ereignis geben den anderen Mandanten nicht preis. Ein angenommener
      veränderter Stand führt das kanonisch aus PostgreSQL zurücklesbare `bindingChange` mit der tatsächlichen
      Differenz. Ein unveränderter vollständiger Stand schreibt weder Version noch Ereignis.
      Der Übernahmepfad prüft angemeldete Quellprofile und `singleHolder`. Er belegt `singleHolder`-Validierung,
      Rechtezähler, `DECLARED`/`CHANGED`/`WITHDRAWN` und `WARN` für eine angenommene Liste mit Erklärung,
      auch wenn der vollständige Stand unverändert ist.
- [x] Die vorhandenen Vertragsfälle sind an der produktiven Übernahme mit PostgreSQL belegt. Der Nachweis erfasst
  jede
      der drei Wertarten, `referenceSecretRefs` gegen `secretRefs`, zwei gleichzeitige Übernahmen desselben Werts
      mit höchstens einem Erfolg sowie die Freigabe und Rücknahme von Belegungen nach `SPEC-357` Nr. 2 a) und 3.
      Ein Fehler beim Erfolgs-Audit lässt Stand, Versionszeile und alle Claims unverändert. Der Test der
      Freigabeoperation für den Löschlauf lässt fremde Claims bestehen. Der Restore-Teilnehmer entfernt alle
      Claims und deaktiviert den wiederhergestellten Stand vor neuer Übergabe. Der Zielentfernungsfall prüft
      Rechtezähler, denselben `tx`, Ersatz und Rücknahme der Teilnehmerwirkung. Bei unaufgelöster Entfernen-ID
      scheitert die Übernahme vor Commit. Der Ortskonflikt trägt den W003-Anteil von `SEC-45`.
- [x] Die Keycloak-Basiskomposition verwendet ausschließlich eine vom Betreiber wirksam gebundene Referenz oder eine
      Voreinstellung, deren zulässiger Einsatz die Eindeutigkeit wahrt. Ein Lauf mit zwei Mandanten belegt, dass
      die Komposition keine Referenz gemeinsam belegt und getrennte explizite Referenzen wirksam bleiben.
      Die explizite Betreiberübergabe folgt auf Schema- und Mandanteninitialisierung. Der normale Zugangspfad
      prüft vor der Secret-Auflösung, dass eine passende Übernahme gilt.
- [x] `make gates` ist grün.
- [x] Review-Report unter `docs/reviews/` und getrennte Verifikation liegen vor.
- [x] Die betreiberseitige Angabe der Keycloak-Referenz ist am betroffenen Einstieg dokumentiert.
- [x] Closure-Notiz, Steering-Loop-Lerneintrag, Beobachtungs-Register und Risikoausgänge sind fortgeschrieben.
- [x] CO-002 und Roadmap nennen den Beleg für den W003-Teil. Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security` | neu | Vollständiger Stand, Quellprofile, `singleHolder`, Claims und Audit |
| Modulressource und PostgreSQL-Komposition | ergänzen | Gemeinsames Schema für Bindungen, Versionszeile und Claims |
| Vertrag `TargetRemovalParticipant` | deklarieren und binden | Zielermittlung und Zielentfernung im Übernahme-`tx` |
| `OperatorBindingScenarios.kt` und PostgreSQL-Fixture | ergänzen | Übernahme, Konkurrenz, Fehler und Lifecycle |
| Basiskomposition und betreiberseitige Anleitung | update | Explizite Übergabe beim Referenzeinstieg vor Secret-Nutzung |

**Prüfung und Übernahme.** CSV und SuccessFactors haben eingebaute Quellprofile. Die Komposition meldet eigene
Profile explizit mit Typkennung, Ortsprüfung und Angabe zur Netznutzung an. Ein unbekanntes Profil wird vor
Übernahme abgewiesen. Netzquellen benötigen Endpunkte und Secret-Referenzen. Endpunkte und Standortform werden
nach SPEC-357 und SPEC-506 geprüft. Die Verwendung der `settings` bleibt beim Quelladapter. `referenceSecretRefs`
zählt wie `secretRefs`. Beide Rollen bilden über den vollständigen Stand eine disjunkte Referenzmenge. Mehrere
Bindungen desselben Mandanten dürfen einen Wert in derselben Rolle halten. Verglichen wird nach `bindingId`,
unabhängig von der Reihenfolge der Bindungsliste.

**Rechtezähler und Stand.** Vor dem Schreiben werden erwartete Standversion und nötiger Zählermodus ermittelt.
Der Rechtezähler ist die erste Anweisung in der Übernahmetransaktion. Zielentfernung sowie Abgabe oder Rücknahme
einer Eindeutigkeitserklärung verwenden `ADVANCE`. Andere Änderungen nehmen `SHARED`. Nach der Sperre
werden Stand und notwendiger Modus erneut geprüft. Bei Abweichung wird ohne Wirkung neu begonnen. Der
mandantengebundene Stand wird über `blf_operator_binding_state` mit `insertIfAbsent` bei Bedarf initialisiert
und exklusiv gelesen. Eine erstmals leere wirkungslose Übernahme hinterlässt keine Versionszeile.

`singleHolder` erlaubt `User` bei Kubernetes und `entity` bei Vault als Zielbindung, jeweils mit dem begrenzten
Entscheidungsverweis gemäß SPEC-357 Nr. 7 a). Die gebundene Erklärung wird im Vollstand gespeichert. Der
Erfolgs-Diff trägt Abgabe, Änderung und Rücknahme gemäß SPEC-366 Nr. 3 b). Eine Änderung allein am Verweis berührt
das Audit, während die wirksame Erklärung gleich bleibt. Die Rücknahme hängt nicht vom Zustand bestehender
Zuweisungen ab. Nach erfolgreicher Übernahme folgt für jede in der Liste enthaltene Erklärung ein `WARN` mit
`targetId` und `objectClass`. Das gilt auch für eine angenommene Liste ohne Änderung an Stand oder Version.

**Claims und Audit.** `blf_installation_binding_claim` verwendet `tenantId = null`, den Schlüssel `claim_key`
und den Index `holder`. Neue Werte werden in stabiler Schlüsselreihenfolge mit `insertIfAbsent` belegt. Ein
fremder `holder` führt zur fachlichen Abweisung. Eine nach dem Einfügekonflikt zwischenzeitlich freigegebene
Zeile führt zur Wiederholung nach dem Konfliktbudget. Freigabe erfolgt mit Vergleich des eigenen Inhabers erst,
wenn der Wert im vollständigen neuen Stand fehlt. Pro übernommener Änderung werden Bindungen, Versionszeile,
Claims, Zielwirkung und `OPERATOR_BINDING_CHANGE` gemeinsam festgeschrieben. Ein fachlicher Fehler rollt die
Übernahme zurück. `REJECTED` wird anschließend in einer eigenen Transaktion im Aufrufmandanten erfasst.
Erfolg und Abweisung enthalten keine Secret-Namen, Orte oder fremden Inhaber.

**Zielentfernung und Lifecycle.** Der Vertrag aus SPEC-440 Nr. 6 ermittelt unbekannte Entfernen-IDs über
`targetsNaming(tx, …)` und meldet jede wirksame Zielentfernung mit `removed(tx, …)` im selben Übernahme-`tx`.
Ein Ersatz mit derselben `targetId` löst keine Entfernung aus. Der Urheber ist `OPERATION` mit `changedBy`,
falls bekannt. Der PostgreSQL-Fall belegt den Ablauf mit einer Teilnehmerwirkung, die bei fehlgeschlagenem
Erfolgs-Audit zurückrollt. Eine unbekannte Entfernen-ID bleibt wirkungslos, wenn `targetsNaming` die leere
Zielmenge tatsächlich festgestellt hat. Eine unaufgelöste ID oder eine wirksame Entfernung ohne gebundenen
Teilnehmer lässt die Übernahme vor Commit scheitern. Für Löschlauf und Restore werden die gezielte Freigabe
über `holder` und die gemeinsame Entwertung von
Vollständen und Claims im produktiven Speicher belegt. Ihre vollständigen Aufrufer und die fachlichen
Zielwirkungen bleiben bei den in §1 benannten Trägern.

**Referenzanwendung.** Nach der Schema- und Mandanteninitialisierung übergibt der Betreiber ausdrücklich den
vollständigen Stand. Der normale Keycloak-Pfad verwendet den übernommenen Zugang vor der ersten Nutzung und
sperrt den Zugriff bei fehlendem oder nach Restore entwertetem Stand. Die feste Voreinstellung kann beim
Einmandantenaufruf als Betreiberangabe wirksam übernommen werden. Beansprucht sie ein zweiter Mandant, entscheidet
auch hier der installationsweite Claim. Der Konfliktfall verwendet zwei gültige verschiedene Ziel-IDs. Ein eigener
Fall prüft doppelte Ziel-IDs nach SPEC-453. Technisches Scheitern der Übernahme meldet `PERSISTENCE_UNAVAILABLE`.
Diese Instanz sperrt Quellenläufe und Zielaufrufe dieses Mandanten bis zur nächsten erfolgreichen Übergabe.
Die Anleitung nennt den konkreten Referenzeinstieg und die Betreiberangaben. Die vollständige
Gegenstellenprüfung bleibt beim in §1 genannten Träger.

**Prüfbelege.** Die vorhandenen Vertragsfälle laufen mit der realen Übernahme. Zusätzliche PostgreSQL-Fälle
beobachten blockierte Einfügung und endgültigen Inhaber nach Commit bzw. Rollback, den Erhalt eines mehrfach
referenzierten Claims und den Abbruch mit unverändertem Stand und unveränderter Version bei einem Auditfehler.
Eine unbekannte Typkennung hinterlässt weder Bindung noch Claim.
Eine kontrollierte Gegenprobe macht die Claim-Umgehung oder die vorzeitige Freigabe sichtbar. Der Keycloak-Fall
prüft beide Mandanten über den normalen Einstieg und beobachtet die Secret-Auflösung mit einem zählenden Provider.

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-003-persistenz` ist eröffnet und führt diesen Slice. `SPEC-357` Nr. 2 a)
und Nr. 3 legen die Belegung fest. `slice-254` liegt in `done/` und liefert den Installationspfad des
`RecordStore`. `slice-265` liegt in `done/` und belegt den produktiven PostgreSQL-Roundtrip von
`bindingChange`. Der bestehende PostgreSQL-Durchstich trägt die Fälle dieses Slice.

- `in-progress` → `next` , wenn der Zuschnitt außer dem Träger der Belegung und den betroffenen
  Kompositionseinstiegen
  weitere ungebundene Schnittstellenarbeit verlangt.
- `in-progress` → `open`, wenn eine im Plan konkret benannte externe Transaktions- oder Schemafunktion ausfällt.

## 5. Closure-Trigger

Transaktions-, Konkurrenz- und Kompositionsbelege liegen auf dem integrierten Stand vor. Review und Verifikation
sind
dokumentiert. Die Closure-Notiz hält den Lerneintrag und verankert den W003-Nachweis in CO-002 und der Roadmap.

## 6. Risiken und offene Punkte

- Ein Katalogfall belegt die In-Memory-Umsetzung, während eine produktive Transaktion die Belegung vorzeitig
  freigibt.
  Der Produktionsnachweis deckt die Freigabe und die konkurrierende Übernahme ab. **Ausgang:** entfallen.
  Konkurrenzprobe und gezielter Gegenlauf belegen den Claim-Schutz.
- Ein alter Kompositionsaufruf greift weiter auf die gemeinsame Referenz zu. Der Nachweis umfasst die normale
  Basiskomposition und ihre Aufrufer. **Ausgang:** eingetreten im ersten Kandidaten. Der produktive Datei-Provider
  und die Bindungsfälle prüfen den korrigierten Pfad.
- Das bestätigte Quellprofil muss mit dem tatsächlich komponierten Adapter übereinstimmen. Der öffentliche
  `IdentitySource` meldet keine Netznutzung. Der Quelladapter-Vertrag und der Betreiberweg benennen die
  Registrierung.
  **Ausgang:** weiter offen bis zur Anbindung des IAM-Quellenpfads in Wave 005.

## 7. Closure-Notiz

- **Was hat funktioniert:** Betreiberübernahme, installationsweite Belegung und Audit bilden eine
  Datenbanktransaktion. PostgreSQL belegt Konkurrenz, Restore, Rücknahme und Rollback. Der Keycloak-Pfad
  löst die übernommene Referenz vor dem Zielaufruf auf.
  [Verifikation](../../../reviews/2026-12-08-slice-249-verifikation.md) .
- **Was ging anders als geplant:** Der erste Nachweis brauchte einen tatsächlichen Datei-Provider ohne
  Standardreferenz. Die Nachschau trennte fehlende Übernahme, unzulässige Zielkonfiguration und fremden
  Mandanten in der Fehlerzuordnung. Ein fehlender persistenter Stand bleibt nach leerer Erstannahme
  und nach Restore vorübergehend.
- **Steering-Loop-Eintrag:** Fälle für eine fehlende Bereitschaft lesen den persistenten Stand nach
  primär akzeptierter leerer Eingabe und nach Restore aus einem Replikat. Ein ersetzter versionierter
  Stand belegt die Konfigurationsabweisung gesondert.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall`, mit dem Beleg zum leeren Erststand.
- **Folge-Slices:** [slice-250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md)
  bindet die Verwendung der Zugangsdaten an die Gegenstelle. Die Lifecycle-Anbindung von Restore und
  Freigabe und der produktive IAM-Quellenpfad folgen in Wave 004 und Wave 005.
- **Risiken aus §6:** Zwei im PostgreSQL- und Keycloak-Pfad geprüft. Das tatsächlich komponierte
  Quellprofil bleibt Gegenstand des IAM-Quellenpfads.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Betreiberübernahme mit Installationsspeicher und Referenzkomposition sind
je eine Inventur-Linie und ein struktureller Cluster. Die Kanalprüfung bei Benutzung liegt im W005-Teil.

**Vorgelagert — offene Beobachtungen sichten:** Der einschlägige Eintrag
[`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`](../observations/BEO-ALL/zugesagte-grenze-als-verstellbarer-default/state.md)
ist im Reviewer-Guide verkörpert. Registerstand beim Start neu prüfen.

Alle berührten Sub-Areas sind GF gemäß `harness/conventions.md`.
