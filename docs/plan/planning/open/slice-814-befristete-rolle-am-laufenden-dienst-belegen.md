# Slice slice-814: Befristete Rolle am laufenden Dienst belegen
**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-018-aufteilung-der-referenzanwendung](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) ·
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) ·
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-283`, `SPEC-315`, `SPEC-328`, `SPEC-329`, `SPEC-482`,
 `SPEC-308`, `SPEC-309`, `SPEC-310`, `SPEC-317`, `SPEC-344` gelesen, unverändert.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-27.

## 1. Ziel und Abgrenzung

**Ziel:** Der Betreiber verfolgt einen befristeten Rollenantrag von der Anfrage bis zum Entzug über die öffentliche
REST-Schnittstelle der separat gestarteten JVM. Der Dienst läuft mit regulärem Klassenpfad und Keycloak.

- [slice-755](slice-755-rollen-zuweisungen-und-anfragen-im-e2e-belegen.md) behält die Szenarien und ihre Matrixzeilen.
  Der Dienstlauf belegt die Bedienbarkeit, ohne einen zweiten Szenariotreffer zu zählen.
- Die getrennte Adapterprüfung bleibt bestehen.
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
  trägt die verteilte Komposition. Hier zählt allein die Basiskomposition.
- Testhilfsrouten und neue Fachregeln würden den Betreiberweg verändern. Fehlt eine öffentliche Operation, gilt §4.

## 2. Definition of Done

- [ ] Antrag mit Ende, abgewiesene Selbstgenehmigung und Zugriff aus fremdem Mandanten, dann Genehmigung durch
      eine zweite berechtigte Person. Vor der Freigabe bleibt das Ziel unverändert.
- [ ] Zielsystem und Audit belegen die Vergabe. Nach Neustart mit demselben Bestand bleibt die Wirkung einmalig.
      Ab Fristende gilt die Rolle nicht mehr. Zeitgesteuerter Entzug, Zielzustand und Audit sind belegt.
- [ ] Ein Betreiber kann den Lauf mit der Anleitung wiederholen. Gegenproben erkennen fehlende Abwehr, doppelte
      Wirkung und ausbleibenden Entzug jeweils am beobachteten Ergebnis.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Die Beschreibung des Betreiberlaufs stimmt mit den tatsächlich ausgeführten Schritten überein.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Reconciliation-Register bei aufgelöstem Inventurfund aktualisiert.
- [ ] Beobachtungs-Register bei Befund mit Beleg ergänzt, andernfalls §7 ausgefüllt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Paarungen aus Anker, Folge-Slice und Register für die Wellen-Closure vorbereitet.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/user/` | ergänzen | Start, Eingaben, Antworten, Nachweise und Bereinigung |
| `GanzerWegTest`, Teil aus slice-813 | ergänzen | dieselbe Startfolge und öffentliche Adresse; A1 bis A4 als Fälle oder Schritte dieser Klasse |

**Ort der Fälle.** A1 bis A4 brauchen Dienst, Worker, Neustart und Keycloak zugleich. Nach
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) kommen sie deshalb in `GanzerWegTest`; eine
eigene Testklasse mit vollem Start gibt es nicht. A5 ist ein Lauf des Betreibers nach der Anleitung ohne Testklasse.

1. Eine befristete Rolle mit einer offenen Genehmigungsstufe wählen. Vorbereitet sind zwei Mandanten,
   die Zielzuordnung und getrennte Identitäten bei Keycloak. U ist Antragsteller und Begünstigter. U und G
   wären beide fachlich für dieselbe Stufe benannt und durch die Policy zu `access.request.approve` berechtigt.
   G ist eine andere Person, ohne Vertretung oder frühere Beteiligung. Ein dritter Nutzer hat kein Recht.
   Der Client bezieht je Person ein eigenes Token. Er ruft `POST /v1/access-requests` mit `kind=ASSIGN`,
   `roleId`, `identityId`, `justification`, `validFrom` und `validTo` auf. Der Antrag ist anfangs `REQUESTED`.
2. Status und Version über `GET /v1/access-requests/{requestId}` lesen. Bei der Entscheidung
   `POST /v1/access-requests/{requestId}/decision` mit jeweils frischem `If-Match`, `APPROVE` und `reason` nutzen.
   U erhält `FOUR_EYES_VIOLATION`. Die unberechtigte dritte Person erhält `ACCESS_DENIED`. Die Gegenprobe mit
   dem Token des anderen Mandanten hält die Grenze aus R4. Der Antrag bleibt offen, eine Rolle fehlt am Ziel.
   Nur G gibt frei. Der Client ruft keine Ausführung auf (`SPEC-329`, `SPEC-310` Nr. 6).
3. Das Ziel vor der Genehmigung vorübergehend unerreichbar machen. Nach dauerhafter Bestätigung den Dienst
   vor der ersten sichtbaren Zielwirkung beenden. Mit demselben Bestand neu starten und das Ziel wieder zulassen.
   Über den Abruf `EXECUTED`, über `GET /v1/identities/{id}/role-assignments` die Zuweisung und über die
   reguläre Leseoperation des Ziels die Mitgliedschaft belegen. Nach der sichtbaren Vergabe nochmals neu starten.
   Audit und Zielhistorie zeigen genau eine wirksame Vergabe, auch wenn ein Transportaufruf wiederholt wurde.
   Ein unabhängiger Prüfer liest den Auditbeleg autorisiert über `AuditQueryPort` (`SPEC-482`) als Orakel.
   Die Bedienung erfordert diesen internen Leseweg nicht. Token und Zugangsdaten bleiben aus den Belegen.
4. Eine getrennte Fristprobe hält nur den Zeitlauf vor `validTo` durch eine externe Sperre am Speicher an.
   Die Abnahme belegt vorab einen ausschließlich durch diese Rolle erlaubten Zugriff. Beim Fristende prüft
   der Fall die fachliche Entscheidung vor der Bereinigung gemäß `SPEC-315` Nr. 6. Fehlt hierfür ein öffentlicher
   Weg, bleibt der Start nach §4 gesperrt. Danach Entzug und Zielhistorie bis zur normalen Verarbeitungsfrist
   beobachten. Keine direkten Änderungen an Datenbank, Uhr oder Warteschlange.
5. Anleitung mit anonymisierten Antworten, Zeitpunkten und Fehlerdiagnose aus dem Lauf abgleichen. Im Review
   den Dienstklassenpfad sowie die Zuordnung der Matrix gegen slice-755 prüfen.

| Fall | Abnahmekriterium | Gegenprobe im getrennten Prüfbaum |
|---|---|---|
| A1 | Selbstgenehmigung scheitert an der Person, die zweite berechtigte Person entscheidet denselben offenen Antrag. | Allein die Vier-Augen-Prüfung entfällt. |
| A2 | Ein Berechtigter eines anderen Mandanten sieht den fremden Antrag und seine Identität nicht. Die Ablehnung hat keine Zielwirkung. | Die Ressource wird allein über die Kennung aufgelöst. |
| A3 | Neustart vor der Wirkung setzt den Auftrag fort. Nach wirksamer Vergabe bleibt die Zahl der Vergaben beim zweiten Neustart eins. | Der Wiederanlauf übergeht den Auftrag oder vergibt ein zweites Mal. |
| A4 | Vor Ablauf besteht das Recht, ab Ablauf wirkt es auch ohne Fristlauf nicht mehr. Die Zielwirkung wird danach nachweisbar entzogen. | Die Prüfung wartet mit der fachlichen Sperre bis zum Lauf oder der Connector lässt die Rolle stehen. |
| A5 | Ein Betreiber wiederholt den Fall allein mit dem ausgelieferten Paket, der Anleitung und dem regulären Client. | Die Anleitung setzt eine laufende Testklasse voraus. |

**Stempel je Testklasse:**

| Angabe | `GanzerWegTest` |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make keycloak-e2e-embedded`, sobald es mit [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) Ergebnisse übernimmt; bis dahin fährt die Klasse in jedem Lauf |
| Eingang | wie nach [slice-813](slice-813-rest-adapter-der-basiskomposition-am-laufenden-dienst-pruefen.md); kein neuer Dienst |
| Wechselnde Werte | wie nach 813; `validFrom` und `validTo` berechnet der Test aus der Uhr, sie stehen nicht im Eingang |
| Daten | zwei eigene Mandanten und eigene Identitäten bei Keycloak |
| Teile | das Ganze |
| Beleg, gleicher Stand | Übernimmt das Target schon, nennt ein zweiter Aufruf am selben Stand die Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) belegt es |
| Beleg, geänderter Eingang | Gegenproben zu A1 bis A4: Die Klasse fährt und ist rot, ohne weiteren Lauf |

## 4. Trigger

**Einplanung** (`open` → `next`): Welle eröffnet, Fall freigegeben und Planreview eingearbeitet.

**Start** (`next` → `in-progress`): Nach Abschluss von
[slice-811](slice-811-dienstgrenze-der-referenzanwendung-festlegen.md),
[slice-812](slice-812-basiskomposition-als-eigenstaendigen-dienst-starten.md),
[slice-813](slice-813-rest-adapter-der-basiskomposition-am-laufenden-dienst-pruefen.md) und
[slice-755](slice-755-rollen-zuweisungen-und-anfragen-im-e2e-belegen.md) mit dessen IAM-Vorgängern.
Der Plan nennt vor dem Bau das beobachtbare Ziel, die Zuordnung der Rolle und die Fristbehandlung.
Ein realer Connector und ein berechtigter Beobachter für das Ziel sind eingerichtet. Die Rolle wirkt allein
über diese Zuweisung. Der Client kann die fachliche Wirkung vor der Bereinigung über einen regulären Aufruf
belegen. Die Gegenprobe nutzt keine künstlich verstellte Dienstuhr.

**Zurück nach `next/`:** Der Betreiberweg braucht weitere Geschäftsvorfälle. Die Fallmenge vorab trennen.

**Rückführung:** Bei zusätzlichem Fachumfang zurück nach `next/` zur Teilung.
**Zurück nach `open/`:** Fehlt ein Vertrag, zurück
an den Architect. Bei fehlender Zielanbindung plant der Planner den Vorgänger vor dem Start.

## 5. Closure-Trigger

Alle drei Lieferpunkte, Gates, unabhängiges Review, Verifikation und Betreiberbeleg liegen auf dem Lieferstand vor.
Die Closure nennt Commit, Exit je Pflichtlauf und den gezielt ausgeführten Betreiberfall.

## 6. Risiken und offene Punkte

- Ein bloßer Endzustand verdeckt doppelte Vergaben. Die Zielhistorie mit der Kennung des Antrags abgleichen.
- Ein nur übersetzter Fall bleibt ungeprüft. Vor dem Gesamtlauf das Ergebnis des einzelnen Falls lesen
  (`BEO-ALL/neuer-e2e-fall-vor-dem-vollen-lauf-nur-uebersetzt`).

## 7. Closure-Notiz

- **Was gelang:** bei der Closure anhand der Nachweise.
- **Was wich ab:** bei der Closure gegen §3 prüfen.
- **Lerneintrag:** Gegenprobe, Fundstelle und Konsequenz bei der Closure festhalten.
- **Register:** Bei der Closure Beleg oder Ausgang ohne neue Beobachtung nennen.
- **Risiken:** In §6 jeden Ausgang mit Befund oder Beleg abschließen.
- **Prüfläufe:** In dieser Notiz bei der Closure Stand, Exit und Grenzen je Lauf nennen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Der Betreiberfall erweitert `GanzerWegTest` nach slice-813.
Die Anleitung folgt MR-002. Beide Pfade nutzen vorhandene Konventionen, eine eigene Sub-Area entfällt.

**Vorgelagert — offene Beobachtungen sichten:** Register gesichtet. Die Beobachtung zum nur übersetzten
E2E-Fall greift in §6. Beim Start erneut auf erreichte Trigger prüfen.

### Sub-Area: Dienstprüfung der Referenzanwendung

- **Modus:** BF
- **Konventionen-Dichte:** Bestehender Dienststart, REST-Prüfung und Betriebsanleitung nach MR-002.
- **Phase-Reife:** Phase 3 nach den Vorgängern, die Start und Aufruf belegen.
- **Evidenz-/Diskrepanz-Risiko:** Ein Aufruf im Testprozess verdeckt fehlende öffentliche Operationen.
- **Reconciliation-Aufwand:** Ein Betreiberlauf mit Abgleich von Zielhistorie, Audit und Anleitung.
