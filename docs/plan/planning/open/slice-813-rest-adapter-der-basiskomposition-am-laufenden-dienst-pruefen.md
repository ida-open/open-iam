# Slice slice-813: REST-Adapter der Basiskomposition am laufenden Dienst prüfen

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
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) (Boundary),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Happy),
[LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) (Boundary),
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
(Negative),
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises)
(Happy, Negative),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)
(Negative),
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) (Happy, Boundary),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md).

**Berührte Spec-Stellen:** `SPEC-129`, `SPEC-283`, `SPEC-300`, `SPEC-309`, `SPEC-310`, `SPEC-329`,
`SPEC-388`, `SPEC-454`, `SPEC-480`, `ARC-007`, `ARC-008` — gelesen. Eine Vertragslücke geht vor dem Bau an 811.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-27.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Basiskomposition nimmt einen befristeten Rollenantrag über HTTP an, gibt ihn einzeln zurück
und nimmt die Entscheidung dazu an. Die weitere Komposition nutzt in 512 denselben Adapter.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Paket, Start und Bereitschaft liefert 812. Rechte, Speicherung und Ausführung gehören zu 508 und den IAM-Ports.
- 814 belegt den befristeten Rollenbestand bis zum Ablauf. 813 endet beim belegten Entscheidungszustand.
- 512 bindet den Adapter verteilt und trägt Parität, übrige Routen und deren Fälle. Kein zweiter Controller dort.
  Listen, Rücknahme, Sammelanträge und direkte Rollenzuweisung gehören nicht zur ersten Strecke.

- [slice-814](slice-814-befristete-rolle-am-laufenden-dienst-belegen.md) nutzt diese vier Operationen.

## 2. Definition of Done

- [ ] Die vier Operationen aus §3 gehen durch denselben REST-Adapter an die IAM-Ports und liefern
      die Vertragsantworten einschließlich Versionsbezug. Die Basiskomposition bindet den Adapter aus der
      von 811 festgelegten Grenze. Die weitere Komposition kann ihn ohne Abhängigkeit vom Startmodul verwenden.
- [ ] Die Sicherheits- und Fehlerfälle aus §3 belegen über HTTP den Kontext, die Wirkung und das Audit.
- [ ] Die Dienstprobe aus §3 läuft reproduzierbar mit echtem HTTP und PostgreSQL: R1, R2 und R6 in `GanzerWegTest` am
      Artefakt aus 812, R3 bis R5 gegen einen Ausschnitt mit REST-Adapter. Keine weitere Testklasse startet das Ganze.

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main` und nennt je Lauf Commit und Exit in §7.
- [ ] Die Matrix aus `make spec-abdeckung` liegt vor. Gültige Integrationsstempel belegt `make stempel-check`,
      fehlende Einheiten fährt `make integration-test` nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Die Nutzeranleitung nennt Voraussetzungen, unterstützte Operationen und Fehler.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Reconciliation-Register bei aufgelöstem Inventur-Fund fortgeschrieben.
- [ ] Beobachtungs-Register bei neuer Beobachtung fortgeschrieben. Beleg in evidence/, kein manueller Zähler.
      Andernfalls in §7 festhalten, dass keine Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) trägt die nächste Wellen-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| REST-Driving-Adapter der Referenzanwendung nach 811 | neu | Anfragen, Ressourcenlimits, Tokenprüfung, Transportabbildung und Kontext für den öffentlichen Port |
| Basiskomposition aus 812 | update | Adapter einmal binden, keine Transporttypen in Anwendung oder IAM |
| `GanzerWegTest` mit R1, R2 und R6, Testklasse mit R3 bis R5 am Ausschnitt, Sensorbeschreibung | neu / update | HTTP-Fälle mit austauschbarer Dienstadresse, Pflichten zu den Läufen gemäß SPEC-542 Anm. 10 Nr. 7 |

**Zuständigkeit:** Die im Betrieb geladene Policy entscheidet. Eine zu breite Realm-Rolle oder eine feste
Zuteilung darf einen Zugriff ohne die fachliche Berechtigung nicht ermöglichen. An der Genehmigung prüfen
zwei getrennte Fälle fehlendes Recht (`ACCESS_DENIED`) und berechtigte Selbstgenehmigung
(`FOUR_EYES_VIOLATION`). Der zweite Fall setzt eine passende Besetzung der offenen Stufe voraus.

**Ansatz:** Der erste öffentliche Aufruf übernimmt die OIDC-Bindung aus 812 und belegt die Bindung an den Mandanten.
Die Prüffälle aus 814 verwenden anschließend unverändert diese Routen.

**Schnitt:** §6 der Spezifikation nennt in `SPEC-329` Antrag und Entscheidung ausdrücklich.
Es geht um eine Zugriffsanfrage nach `SPEC-310`, nicht um Rollenänderung oder direkte Zuweisung.
Die Ausführung ist keine HTTP-Operation. Der Adapter importiert weder Store noch Connector noch
`ProcessStepPort`. Startcode liefert Ports und Bindungen. Der Client braucht nur Dienstadresse und Testdaten.

**Ort der Fälle.** Nach [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)
startet allein `GanzerWegTest` das Ganze. R1, R2 und R6 sind Schritte seines Wegs und belegen, dass die Wurzel den
Adapter an Ports, Tokenprüfung und Mandant bindet. R3 bis R5 laufen in einer eigenen Klasse gegen einen Ausschnitt mit
REST-Adapter; er braucht Datenhaltung, Katalog, Objekte, Identität, Zugriff und den Listener. Der Laufzeitfehler in R5
kommt allein dort vor.

**Prüfplan:** In `GanzerWegTest` den Dienst aus 812 als eigenen Prozess starten und die Bereitschaft abwarten, im
Ausschnitt den Listener im Testprozess öffnen. Beide sprechen über den echten Listener mit gültigen und absichtlich
ungültigen Tokens. Das vorbereitete Rollenangebot, zwei Mandanten und
getrennte Identitäten für Antrag und Entscheidung stammen aus dem Fixture. Nur Einrichtung und unabhängige
Kontrolle dürfen die Dienstgrenze umgehen. Je Fall eigene Daten; was er startet, beendet er.

| Fall | Eingabe über HTTP | Beobachtung und rote Gegenprobe |
|---|---|---|
| R1 Happy | `POST /v1/access-requests` mit `kind=ASSIGN`, Identität, Rolle, Begründung und beiden Zeitgrenzen; `GET /v1/access-requests/{requestId}` | Kennung aus der Antwort führt zum eigenen Antrag mit beiden Grenzen und passender Version. Vertauschte Grenzen oder feste Kennung fallen auf. |
| R2 Happy | Zweite berechtigte Person entscheidet mit `POST /v1/access-requests/{requestId}/decision`, `APPROVE`, Grund und frischem `If-Match`. | Abruf und Audit belegen genau diese Entscheidung samt Person und Mandant. Ein bloßes HTTP-Erfolgsresultat ohne Portwirkung reicht nicht. |
| R3 Boundary | Entscheidung ohne und mit veralteter Vorbedingung auf getrennten offenen Anträgen; außerdem ungültiger Rumpf | Vertraglicher Fehler nach `SPEC-129`, Stand und positive Audits unverändert. Ignorieren von `If-Match` färbt rot. |
| R4 Negative | Fehlendes oder falsch signiertes Token, falsche Audience, anderer Mandant mit bekannter Kennung, unberechtigte Entscheidung | Keine fremden Daten und kein Entscheidungscommit. Status, Ablehnungsbeleg und Korrelation nach Vertrag prüfen. Ein fest verdrahteter Mandant oder Vertrauen in eine behauptete Identität fällt auf. |
| R5 Negative | Markierte Geheimwerte in Token und fehlerhafter Eingabe; Laufzeitfehler am Testport | Fehlercode und Korrelation nach `SPEC-129`; weder Token noch interne Ausnahme in Antwort oder Telemetrie. Offenlegung des Ausnahmetextes färbt rot. |
| R6 Lesen | `GET /v1/identities/{id}/role-assignments` nach `SPEC-328` mit eigener und mandantenfremder Identität | Die berechtigte Abfrage liefert die erwartete Zuweisung. Die zweite legt keine fremden Daten offen. Ein fest verdrahteter Identitätsbezug fällt auf. |

R1 bis R4 und R6 fahren gegen den echten IAM-Bestand, im Ausschnitt gegen dieselben Bausteine.
Nur für den internen Fehler in R5 darf die Probe den
Driving Port gezielt scheitern lassen. Die Sicherheitsgrenze und das HTTP-Protokoll bleiben echt.
Auf einem weiteren offenen Antrag belegt eine erlaubte Ablehnung mit `REJECT` den zweiten Vertragsausgang.

**Stempel je Testklasse:**

| Angabe | `GanzerWegTest` |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make keycloak-e2e-embedded`, sobald es mit [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) Ergebnisse übernimmt; bis dahin fährt die Klasse in jedem Lauf |
| Eingang | wie nach [slice-812](slice-812-basiskomposition-als-eigenstaendigen-dienst-starten.md), dazu der REST-Adapter |
| Wechselnde Werte | wie nach 812; Tokens entstehen im Test und stehen in keiner Datei |
| Daten | zwei eigene Mandanten, je Fall eigene Anträge |
| Teile | das Ganze |
| Beleg, gleicher Stand | Übernimmt das Target schon, nennt ein zweiter Aufruf am selben Stand die Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) belegt es |
| Beleg, geänderter Eingang | rote Mutationen zu R1, R2 und R6: Die Klasse fährt und ist rot, ohne weiteren Lauf |

Für die Klasse mit R3 bis R5 gilt: Eingang sind Ausschnitt mit Datenhaltung, Katalog, Objekten, Identität und Zugriff,
REST-Adapter, Fixture, Schemas und Dienste mit Digest. Den Port des Listeners vergibt das System; die Klasse liest ihn
vom Listener, nicht aus Datei oder Umgebung. Sie hat eine eigene Datenbank. Die roten Mutationen zu R3 bis R5 lassen sie
fahren. **Offen vor `next`:** ihr Name und ihr Target. Prüft sie Tokens gegen Keycloak, ist es
`make keycloak-e2e-embedded`, sonst `make e2e-embedded`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung:** Bestätigtes Ergebnis aus 811 und Planreview der ersten HTTP-Strecke.

**Start** (`next` → `in-progress`): 811 hat die Dienstgrenze bestätigt. Für den Sicherheitskontext gelten
die Herkunft des Mandanten nach `SPEC-300` und die Tokenprüfung aus 812.
[slice-812](slice-812-basiskomposition-als-eigenstaendigen-dienst-starten.md),
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md)
und [slice-769](slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md)
liegen in `done/`. Die Probe belegt die Policy mit einem wirksamen Verbot bei ansonsten erlaubtem Antrag.
WIP-Platz, Priorisierung und Bauauftrag liegen vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Ein zweites Framework oder weitere Verträge werden nötig. Vor dem Bau neu schneiden.
- `in-progress` → `open`: Port, Entscheidungsstand oder Authentisierung fehlen. An 811 zur Klärung zurückgeben.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Dienstprobe und die Gate-Belege sind grün. Unabhängiges Review und Verifikation liegen vor.
§7 hält fest, welche Gegenprobe die Grenze am Dienst belegt.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Abweichende Mandantenbindung zwischen Kompositionen. Die Gegenprobe R4 prüft den Anspruch.
  **Ausgang:** bei Closure eintragen.
- Erwartete Version oder Befristung geht bei der Abbildung verloren. R1 und R3 prüfen beide Grenzen.
  **Ausgang:** bei Closure eintragen.

## 7. Closure-Notiz

- **Was gelang:** bei der Closure anhand der Nachweise.
- **Was wich ab:** bei der Closure gegen §3 prüfen.
- **Lerneintrag:** Gegenprobe, Fundstelle und Konsequenz bei der Closure festhalten.
- **Register:** Bei der Closure Beleg oder Ausgang ohne neue Beobachtung nennen.
- **Risiken:** In §6 jeden Ausgang mit Befund oder Beleg abschließen.
- **Prüfläufe:** In dieser Notiz bei der Closure Stand, Exit und Grenzen je Lauf nennen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** §3 folgt dem gemeinsamen Adapter und seiner Probe. Das Register
führt für diese Pfade allein `ALL`. Eine Änderung der IAM-Fachregeln wäre ein anderer Vorgang bei 508.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/double-und-adapter-weichen-an-randform-ab`,
Beleg `evidence/slice-807.md`: Der Befund betraf ein fremdes Ereignis. Hier stehen Token und fremde Kennung
am echten Dienst gegen die Versuchung, nur das Verhalten eines Doubles zu prüfen. Keine Registerauflösung.

### Sub-Area: ALL

- **Modus:** GF nach `harness/conventions.md`, Modus-Deklaration pro Sub-Area.
- **Konventionen-Dichte:** `SPEC-329` bindet Pfade und Felder, `ARC-007` und `ARC-008` die Richtung.
- **Phase-Reife:** Phase 1 beim Start nach 812. Der Dienst läuft, die vier Routen haben noch keinen Dienstbeleg.
- **Evidenz-/Diskrepanz-Risiko:** Die direkte Portprobe kann eine falsche Bindung verdecken. R1 bis R4 prüfen HTTP.
- **Reconciliation-Aufwand:** kein Inventurabbau. Doppelter Adapter oder Vertragswiderspruch löst §4 aus.
