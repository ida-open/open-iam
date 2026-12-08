# Slice slice-250: Zugangsdaten des Ziels an die Gegenstelle binden


**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` ([Roadmap](../in-progress/roadmap.md)).  
**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
[CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) Trigger 3, W005-Teil.  
**Berührte Spec-Stellen:** `SPEC-357` Nr. 5 und 6 · `SPEC-095` f) · `SPEC-450` Nr. 4 · `SPEC-141` Nr. 5
· `SPEC-139` · `THR-045` und `SEC-45`.  
**Verantwortlich:** —.  
**Autor:** Codex. **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Der produktive Zielaufruf verwendet Zugangsdaten ausschließlich an der konkreten Gegenstelle, die für
seine wirksame Betreiberbindung vorgesehen ist.

Der W005-Roadmap-Punkt benennt diese Bindung. `slice-048` und `slice-058` tragen die bereits belegte
Mandantenzuordnung, die Übernahme des `TargetAccess` aus der Bindung sowie die Keycloak-Verbote aus CO-002.
Darauf setzt der Slice auf. `SecretProvider.resolve(ref)` löst die Referenz nach `SPEC-095` f) auf.
Die Gültigkeit von Gegenstelle und Referenz stammt aus der wirksamen Betreiberbindung am Zielaufruf.
`slice-247` trägt `checkMapping` und Sichtbarkeitsfenster, `slice-248` die produktive Neuableitung
und manuelle Auftragsentscheidung. Beide liefern einen anderen Prüfgegenstand.

- `slice-249` trägt in `wave-003-persistenz` die installationsweite Belegung der Werte bei Übernahme.
- Die Quellläufe und die Nachweisumgebung jedes weiteren Steckers folgen ihren vorhandenen Adapterplänen.
  W005 liefert den Zielpfad und den Referenzbeleg mit Keycloak. Die vorhandenen W006-Punkte tragen den Adapterrollout.
  Für eigene Connectoren trägt gemäß `SPEC-450` Nr. 4 der Vertragsfall den Nachweis der Gegenstellenprüfung.

## 2. Definition of Done

- [ ] Der produktive Provisionierungspfad übergibt die zur geltenden Zielbindung gehörende `SecretRef` oder
      `workloadIdentity`. Vor jedem Verbindungsaufbau, einschließlich der Token-Anforderung, folgt der Vergleich von
      Schema, Name der Gegenstelle und Port `SPEC-357` Nr. 5. Für einen abweichenden Endpunkt eines Auftrags gibt es
      keine Verbindung und keine Übertragung von Zugangsdaten. Der Auftrag endet nach `SPEC-139` dauerhaft mit
      `BINDING_VIOLATION`.
- [ ] Der Zielanteil von `SEC-45` und die relevanten Varianten aus `BES-E2E-012` belegen im produktiven Pfad
      die Konfigurationsgrenze (`CONNECTOR_CONFIGURATION_INVALID`) und die erneute Prüfung im Betrieb
      (`BINDING_VIOLATION`). Ein positiver Keycloak-Fall erreicht die gebundene Gegenstelle mit der dafür
      vorgesehenen Referenz. Die Probe auf eine geänderte Adresse beobachtet an der fremden Gegenstelle weder
      den Verbindungsaufbau noch Zugangsdaten und deckt die Token-Anforderung mit ab.
- [ ] `make gates` ist grün.
- [ ] Review-Report unter `docs/reviews/` und getrennte Verifikation liegen vor.
- [ ] Die Doku zur Zielbindung ist fortgeschrieben, falls sich der öffentliche Einstieg ändert.
- [ ] Closure-Notiz, Steering-Loop-Lerneintrag, Beobachtungs-Register und Risikoausgänge sind fortgeschrieben.
- [ ] CO-002 und Roadmap nennen den Beleg für den W005-Teil. Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning`, Aufrufpfade für Ziel und Auftrag | update | Vom Auftrag zur wirksamen Zielbindung auflösen. Konfigurationsprüfung und erneute Prüfung vor dem Verbindungsaufbau anhand der vorhandenen Verträge zusammenspannen. |
| `KeycloakTarget.kt` und vorhandene HTTP-/Token-Pfade | update nach Bedarf | Den für den tatsächlichen Verbindungsaufbau verwendeten Endpunkt prüfen. Den bereits belegten Umgang mit Weiterleitungen aus `slice-048` als Bestandsverhalten erhalten. |
| `ProvisioningTargetContract.kt` und produktiver Keycloak-/Bestandsaufnahme-Nachweis | wiederverwenden / gezielt ergänzen | Den vorhandenen `TGT-CT-07` zur falschen Gegenstelle, `SEC-45` zum Zielanteil und `BES-E2E-012` zu Konfiguration und Laufzeit am konkreten Ablauf anbinden. |
| `Secrets.kt` und der bestehende `TargetAccess` | Anschluss prüfen | Bestehende Signaturen und den Fluss der Betreiberreferenz nutzen. |

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-005-iam` ist eröffnet. `slice-249` liegt mit dem W003-Nachweis in `done/`.
Die produktive Zielauflösung und der mit Keycloak ausführbare Testpfad sind verfügbar.

- `in-progress` → `next`, wenn neben dem Referenzpfad ein eigener Connector-Umbau erforderlich wird, der
  getrennt lieferbar ist.
- `in-progress` → `open`, wenn die produktive Auflösung der Zielbindung oder der erforderliche Referenzpfad
  auf einer noch offenen Grundlage wartet.

## 5. Closure-Trigger

Der integrierte Ablauf weist die erlaubte Gegenstelle und die Abweisung einer geänderten Gegenstelle samt Token-Pfad
nach. Die Closure-Notiz hält Review, Verifikation und Lerneintrag und verankert diesen Beleg in CO-002 und der Roadmap.
W003 und W005 sind im Carveout je mit eigenem Beleg auswertbar.

## 6. Risiken und offene Punkte

- Der Auftragspfad weist eine falsche Gegenstelle ab, während der Token-Pfad seine Verbindung dennoch öffnet.
  Der Produktionsbeleg umfasst beide Verbindungswege. **Ausgang:** bei Closure eintragen.
- Der Negativtest prüft nur ein Fehlerobjekt. Der Gegenstellenbeleg erfasst den Verbindungsversuch und die Nutzung
  der Referenz am Transportpfad. **Ausgang:** bei Closure eintragen.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen.
- **Was ging anders als geplant:** offen.
- **Steering-Loop-Eintrag:** offen.
- **Beobachtungs-Register:** offen.
- **Folge-Slices:** bei Closure eintragen, falls die vorhandenen W006-Träger eine Anbindung erhalten.
- **Risiken aus §6:** offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Provisionierungsaufrufe und Keycloak-Transport haben je eine Inventur-Linie
und einen strukturellen Cluster. `SecretProvider` ist ein auflösbarer Vertrag im Nachweispfad.

**Vorgelagert — offene Beobachtungen sichten:** Die Bestandsbelege `slice-048` und `slice-058`
berücksichtigen (CO-002).
Die einschlägige Default-Beobachtung ist im Reviewer-Guide verkörpert. Registerstand beim Start neu prüfen.

Alle berührten Sub-Areas sind GF gemäß `harness/conventions.md`.
