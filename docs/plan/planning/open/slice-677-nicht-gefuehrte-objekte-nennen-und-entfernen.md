# Slice slice-677: Nicht geführte Objekte nennen und entfernen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), h), i), j) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Boundary (Löschumfang)“) ·
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (neues Objekt nach dem Löschen, mit Merkmal)

**Berührte Spec-Stellen:** `SPEC-679` Nr. 1 bis Nr. 4 · `SPEC-675` Nr. 2 c) und Nr. 4 d) · `SPEC-678` Nr. 1 · `SPEC-680`
Nr. 2 · `SPEC-486` · `SPEC-288` · `SPEC-1002` · `ARC-223` · `SPEC-682` (`PRV-CT-150` bis `PRV-CT-153` ohne die Teilfälle
späterer Slices, `PTC-CT-20`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Nach einem Bestandslauf liest die Fachdomäne einzeln, welche Objekte im Ziel die Bibliothek nicht führt und ob
sie nachweislich ihre eigenen sind; ein nachweislich eigenes kann sie mit ausdrücklicher Freigabe löschen lassen.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Nennen und Löschen liegen zusammen,
weil der Befund der Liste das Löschen trägt; das Löschen braucht `releaseRemoval` aus
[slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md). Der Operator hat Schnitte als
Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bestandslauf, `InventoryRun` und `INCOMPLETE` bei `inventory = PARTIAL` —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-16).
- Nicht deklarierter Inhalt einer geführten Ressource (`InventoryItem.undeclared`) — geliefert mit
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-22). `findings` nennt allein nicht geführte
  Objekte und gibt die Angabe nicht weiter.
- Objekte in einem Teil außerhalb der Bindung, Kopie in einem anderen Teil und neue Fassung mit einer Umsetzung ohne
  `PTC-CT-20` — [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md). Bis dahin ist jeder Umfang außer
  einem Teil der Art `target` und jede neue Fassung abgewiesen („Umfang und Konfiguration“ aus slice-541).
- Anderer Zugang, der das Objekt nicht sieht — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md). Bis
  dahin gibt es keinen Wechsel des Zugangs (G-1).
- `absenceGrants` unter der Restore-Sperre —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- Ablösung und Liste einer Bindung in `RETIRED` — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md): Für sie entsteht keine Liste.
- Löschen eines Objekts mit `NOT_OWN` oder `UNDETERMINED` — nicht vorgesehen
  ([ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md)); es bleibt Sache des Betreibers.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Liste:** `findings` mit Herkunft, Vollständigkeit, Ablauf und Leserecht; N-1 bis N-10 sind grün, ihre Mutationen
      rot.
- [ ] **Löschen und Merkmal:** Merkmalsbefund, Freigabe und Prüfung vor jedem Aufruf, Vertrag des Merkmals; N-11 bis
      N-16 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Anwender- und Adapterdokumentation nennen die drei Herkünfte, wann die Liste vollständig ist,
      ihre Dauer, den Weg zum Löschen und die Anforderung an das Merkmal.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666 und 676 bleiben grün,
      auch G-1 bis G-4. Den Übergangsfall „Merkmalsbefund bis slice-677“ aus slice-674 ersetzt N-11, „Nicht geführte
      Objekte bis slice-677“ aus slice-671 ersetzt N-1; „Fall → Ziel“ nennt beide (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert die Schleife in der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/` | update | `DomainInventoryPort.findings`, `InventoryFindings`, `FindingsState`, `InventoryFinding`, `FindingOwnership` |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DomainInventory.kt` <!-- d-check:ignore (geplante Datei) --> | update | Liste je Lauf, Herkunft, Ablauf |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | `blf_prov_inventory_finding`, Merkmalsbefund an der Ressource, `INVENTORY_FINDING_RETENTION`, Entfernen abgelaufener Listen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-150` bis `PRV-CT-153` nach den Zellen unten, Teilfall aus `PRV-CT-161` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector mit steuerbarem Merkmal |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-20` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` | update | `BGW-SC` für abgelaufene Listen |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/eigenen-adapter-schreiben.md` | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Sagt eine Zelle
nichts anderes, sind `inventory = COMPLETE` und `PTC-CT-20` nachgewiesen.

**Liste** (`SPEC-679` Nr. 1 bis Nr. 4; [ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| N-1 Nennen | B, `PRV-CT-150` | Im Ziel stehen eine geführte Ressource und je ein nicht geführtes Objekt mit `ownershipMarker` wahr, falsch und leer. Lauf `COMPLETE`: `findings` nennt genau die drei mit `OWN`, `NOT_OWN`, `UNDETERMINED`, Bindung, Klasse und `externalKey`, seitenweise mit `limit` 1; `foreign` ist 2 | Leeres Merkmal als `OWN` ausgegeben; als `NOT_OWN` ausgegeben; `foreign` zählt `OWN` mit |
| N-2 Ohne Wirkung und ohne Namen | B, `PRV-CT-150` | Kein Schreibaufruf, keine neue Ressource; kein `externalKey` in Audit, Fehler, Log, Trace und Metrik | `externalKey` im Audit-Ereignis des Laufs |
| N-3 Leserecht | B, `PRV-CT-150` | Ohne `READ` und mit dem Lauf eines anderen Mandanten `ACCESS_DENIED`, auditiert | `findings` ohne Prüfung von `READ`; ohne Prüfung des Mandanten |
| N-4 Ohne Nachweis | B, `PRV-CT-150` | Connector ohne `PTC-CT-20`, der wahr meldet: `UNDETERMINED`; `releaseRemoval` ist `OWNERSHIP_MISSING` | Angabe zählt ohne `PTC-CT-20` |
| N-5 Laufend und unvollständig | B, `PRV-CT-151` | Laufend: `PENDING`. Zweite Seite nicht lesbar und, eigener Lauf, `inventory = PARTIAL`: `run.state` `INCOMPLETE`, die gelesenen Objekte sind genannt, die Liste des vorigen vollständigen Laufs bleibt lesbar | Lauf als `COMPLETE` beendet; laufende Liste als leer und `AVAILABLE` |
| N-6 Geteilter Bereich | B, `PRV-CT-151` | Bindung mit `coordinationRef`: allein das Objekt mit `OWN` genannt, die mit falsch und leer in `withheld`; nach einem Bedarf `ABSENT` zum genannten ist `releaseRemoval` `OWNERSHIP_MISSING` | Einträge mit falsch oder leer genannt; Befund dort zugelassen |
| N-7 Ablauf | B, `PRV-CT-151`, `BGW-SC` | Nach der Frist, nach einem neuen vollständigen Lauf und nach einem Restore mit Angabe, je eigener Lauf: Die alte Liste ist `EXPIRED`, `DOMAIN_INVENTORY_RUN` leert ihren Datensatz | Abgelaufene Liste als `AVAILABLE` und leer geliefert; Einträge bleiben gespeichert |
| N-8 Folge von Läufen | B, `PRV-CT-151` | `COMPLETE`, `INCOMPLETE`, `COMPLETE`: allein die letzte Liste ist `AVAILABLE`. Abbruch und Neubeginn: jedes Objekt einmal | Allein die Liste des unmittelbar vorigen Laufs entfernt; Einträge der abgebrochenen Bearbeitung bleiben |
| N-9 Nach dem Löschen des Quellobjekts | B, `PRV-CT-151` | `RETAIN`, Quellobjekt gelöscht, Ressource entfallen: vor dem nächsten Lauf keine Angabe, danach der `externalKey` allein in der Liste, nach der Frist entfernt | `externalKey` bleibt nach der Frist |
| N-10 Mehrere Objekte | B, Zusatz nach `SPEC-679` Nr. 1 | Der Lauf zeigt zu einer `ResourceRef` zwei Objekte mit eigenem Merkmal: `UNDETERMINED` | `OWN` trotz mehrerer Objekte |

**Löschen und Merkmal** (`SPEC-675` Nr. 4 d), `SPEC-678` Nr. 1, `SPEC-680` Nr. 2):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| N-11 Löschen nach dem Restore | B, `PRV-CT-152` | Restore mit Angabe, danach angelegtes eigenes Objekt im Ziel, die Sperre besteht: Lauf, `findings` `OWN`, Bedarf `ABSENT`, `releaseRemoval` mit dessen `demandId`: genau ein `DELETE`, `VERIFIED`, Objekt fehlt; der Eintrag steht nicht mehr in der Liste. Ebenso, wenn der Bedarf vor dem Lauf erfasst war | `releaseRemoval` ohne Beachtung des Befunds; Löschen mit Befund unter der Restore-Sperre als `OWNERSHIP_MISSING` abgewiesen |
| N-12 Ohne Freigabe | B, `PRV-CT-152` | Bedarf `ABSENT` und Befund, keine Freigabe: kein Auftrag | Befund ersetzt die Löschfreigabe |
| N-13 Nicht eigen | B, `PRV-CT-153` | `NOT_OWN` und `UNDETERMINED`: `releaseRemoval` `OWNERSHIP_MISSING`, kein Auftrag. `OWN` mit einem Bedarf `PRESENT`, dessen Auftrag unter der Restore-Sperre `HELD` ist: ebenso `OWNERSHIP_MISSING` | `releaseRemoval` ohne Unterscheidung von `OWN`; ohne Bedarf `ABSENT` zugelassen |
| N-14 Objekt ersetzt | B, `PRV-CT-153` | `OWN`, nach der Freigabe steht dort ein anderes Objekt gleichen Namens, je mit `ownershipMarker` falsch und leer: kein `DELETE`, `OWNERSHIP_MISSING` in `QUARANTINED`, Objekt unverändert | Befund als lokaler Eigentumsbeleg (`CREATED`) gespeichert |
| N-15 Merkmal am Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-20` | `list` und `read`: wahr allein beim eigenen Objekt und bei ihm nach zwei Ablösungen, auch mit anderem Klassennamen und Schlüssel; leer bei seiner Kopie samt Merkmal unter anderem Namen und ohne Merkmal; falsch oder leer beim Merkmal eines anderen Mandanten und einer anderen Fachdomäne. `list` nennt jedes davon im Umfang und widerspricht `read` nicht. Der Lauf bildet die Ablösung über Sessions mit anderer `bindingId`, Klasse und anderem Schlüssel nach; Kopie in einem anderen Teil: slice-663 | Jedes vorhandene Merkmal als eigen gemeldet; Merkmal nicht mit der Adresse verglichen; Objekt mit unpassendem Merkmal fehlt in `list`; es wird als falsch gemeldet; Merkmal hängt von `bindingId`, Klasse oder `externalKey` ab |
| N-16 Verspätete Anlage mit Merkmal | B, `PRV-CT-161` | Wie L-24 aus slice-666, das neue Objekt trägt das eigene Merkmal, `PTC-CT-20` bestanden: erneut `DELETE`, nach der Frist und einem Lesen ohne Objekt `VERIFIED` | Objekt mit Merkmal gilt als mehrdeutig und bleibt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Merkmal | wahr · falsch · leer; `PTC-CT-20` bestanden · nicht; mehrere Objekte zu einem Schlüssel |
| Lauf | `RUNNING` · `COMPLETE` · `INCOMPLETE` durch Seite · durch `PARTIAL`; abgebrochen und neu begonnen |
| Liste | `PENDING` · `AVAILABLE` · `EXPIRED` durch Frist · neuen Lauf · Restore |
| Bindung | allein im Bereich · mit `coordinationRef` |
| Bedarf zum Objekt | keiner · `ABSENT` vor · nach dem Lauf · `PRESENT` |
| Freigabe | keine · erteilt; Objekt danach unverändert · ersetzt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat N-1 bis N-15 gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md) liegt in `done/`. Kein Slice
in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-682](slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Liste und Löschen gehen nicht in einem Review durch; die
  Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Die Liste hält Namen aus dem Ziel bis zu 90 Tage, auch solche mit Personenbezug, die kein Quellobjekt zuordnet. Die
  Bestätigung nach [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) muss das
  umfassen; sie ist Bedingung vor dem ersten Release ([Roadmap](../in-progress/roadmap.md), `wave-008-release`). —
  **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
