# Slice slice-666: Löschfreigabe und Löschumfang der Bibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), i) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Boundary (Löschumfang, Ressource
einer Fachdomäne)“) · [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
(Löschen und Abwesenheit) · [ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) (Ende der Löschfreigabe),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (neues Objekt nach dem Löschen)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 2 b) und c) · `SPEC-676` Nr. 1 · `SPEC-677` Nr. 1 e), Nr. 2 e), Nr. 3,
Nr. 5 und Nr. 7 a) · `SPEC-679` Nr. 4 · `SPEC-341` Nr. 1 c) · `SPEC-677` Nr. 9 a) · `SPEC-119` Nr. 3 · `ARC-222`,
`ARC-223` · `SPEC-681`, `SPEC-682` (`PRV-CT-229` (7) und (9))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Ressource im Ziel wird allein mit ausdrücklicher Freigabe der Fachdomäne gelöscht, und nach dem Löschen
eines Quellobjekts bleibt in der Bibliothek keine Angabe zu ihm, sobald seine Zugänge entzogen sind.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil
er für ein Review zu groß war. Beide Gegenstände liegen zusammen, weil `PRV-CT-121` sie gemeinsam prüft. Der Operator
hat den Schnitt als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Teilfälle zu `absenceGrants` —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md); zu `retireBinding`,
  Ablösung und entfallendem Teil — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `removalRelease`, `orphaned` und die entfallene Ressource in der Lesesicht —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md); bis dahin
  lesen die Fälle die Freigabe über die Antwort des Aufrufs und das Journal des Connectors.
- Löschfreigabe und Löschen einer Ressource mit zurückgehaltenem Inhalt (`E2E-065` (o)) —
  [slice-672](slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md), der das Zurückhalten baut.
- Löschfreigabe und gelöschtes Quellobjekt neben einer allein lebenden Schutzmaßnahme und Aufgeben eines Entzugs durch
  `DISCARD` bei bestehendem Quellobjekt (`PRV-CT-156`, `PRV-CT-158`) —
  [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md). Bis dahin bleibt eine
  Ressource, an der allein eine Schutzmaßnahme lebt, nach dem Löschen des Quellobjekts geführt, und der Entzug der
  Maßnahme läuft weiter (Übergangsfall in §3). „Verworfener Entzug“ aus slice-839 gilt bei bestehendem Quellobjekt
  fort; das gelöschte regelt E-13.
- `releaseRemoval` für ein nicht geführtes, nachweislich eigenes Objekt (`SPEC-675` Nr. 4 d)) —
  [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md). Bis dahin gilt „Merkmalsbefund“ aus
  slice-674.
- Ende der Löschfreigabe mit einer Übernahme (`PRV-CT-174`, `PRV-CT-175`) —
  [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md). Bis dahin sperrt eine geltende
  Freigabe die Übernahme.
- `iam` — für sie gelten Löschfreigabe und Löschumfang der Bibliothek nicht; das prüft
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Angaben in eigenen Datensätzen einer Fachdomäne, einem eigenen `OrderStore` und eigenen Freigabedatensätzen — die
  Fachdomäne entfernt sie selbst ([ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md)); die
  Anwenderdokumentation nennt die Grenze.
- Neue Typen in `blf-api` oder `blf-provisioning-api`: Signatur und Datentypen stehen seit slice-824 und
  slice-541 (E-27).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Löschfreigabe:** Wirkung, Ende, Wiederholung und `KEEP` nach
      [ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md); L-1 bis L-26, Z-19, Z-24 und die
      Zellen zu `PRV-CT-50` und `PRV-CT-51` sind grün, ihre Mutationen rot.
- [ ] **Löschumfang:** Leeren der Aufträge, Angaben bis zum Entzug und Ende der Ressource nach
      [ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md), auch nach dem Löschprotokoll; E-1
      bis E-29, NP-10 und NP-11 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Löschfreigabe vorab und nachträglich, `KEEP` und der Löschumfang mit seiner Grenze stehen in
      der Anwenderdokumentation (§3).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716 und 671 bleiben grün, auch G-1
      bis G-4. Die Übergangsfälle „Löschfreigabe bis slice-666“ aus slice-541 und „Kein Löschen im Ziel bis slice-666“
      aus slice-839 ersetzen `PRV-CT-115` und `PRV-CT-116`, „Gelöschtes Quellobjekt bis slice-666“ aus slice-839 ersetzt
      `PRV-CT-121`; „Fall → Ziel“ nennt alle drei (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`, E-27).
- [ ] Der Slice ändert die Initialisierung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Löschfreigabe an der Ressource; Angaben an einem Ort, Leeren von `operations`, Umsetzung von `MutationParticipant.applied`, Ende einer Ressource ohne Bedarf (`SPEC-679` Nr. 4) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectMutationHooks.kt`, `ArchivedObjectDeletion.kt` | update | Der Teilnehmer von `blf-provisioning` läuft nach allen anderen, auch beim Anwenden des Löschprotokolls (`SPEC-341` Nr. 1 c)) |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | Löschfreigabe vorab und nachträglich, `KEEP`, Ende der Freigabe; Löschumfang mit seiner Grenze: Quellobjekte, die kein Objekt des Frameworks sind, ein eigener `OrderStore` und eigene Freigabedatensätze räumt die Fachdomäne selbst; ein ungeklärter Aufruf hält die Kennung bis zur Klärung ([ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md), [ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Vertragsfälle `PRV-CT-115` bis `PRV-CT-117` und `PRV-CT-120` bis `PRV-CT-122` ohne die Teilfälle späterer Slices, Teilfälle aus `PRV-CT-02`, `PRV-CT-04` (Entfernung mit Löschfreigabe, L-16), `PRV-CT-09`, `PRV-CT-13`, `PRV-CT-19` und `PRV-CT-22`, `PRV-CT-161` (Löschen) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContract.kt` <!-- d-check:ignore (geplante Datei) --> und ihr Lauf | update | `PRV-CT-50`, `PRV-CT-51`, Teilfälle aus `PRV-CT-46` und `PRV-CT-48` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine Vertrags-
oder Signaturprüfung.

**Bau-Zellen zur Löschfreigabe** (`SPEC-675` Nr. 2 b) und c), `SPEC-676` Nr. 1 a) (3), `SPEC-677` Nr. 2 e) und Nr. 3;
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md)).
Die Teilfälle zu `absenceGrants` liegen in slice-658, zu `retireBinding`, Ablösung und entfallendem Teil in slice-659,
zur Lesesicht in slice-656, der zu `iam` in slice-660.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| L-1 Nachholen | B, `PRV-CT-115` | `REMOVE`, letzter Bedarf mit Beleg entfallen: kein Auftrag, `REMOVAL_NOT_AUTHORIZED`. `releaseRemoval` mit leerem `demands`: genau ein Löschauftrag, `VERIFIED` | `releaseRemoval` speichert allein |
| L-2 Beleg später | B, `PRV-CT-115` | Ohne Beleg: Freigabe erteilt, kein Auftrag; nach der Nachermittlung ohne Bedarf läuft das Löschen ohne weiteren Aufruf | Die Ableitung mit dem Beleg liest die Freigabe nicht; Löschen ohne Beleg |
| L-3 Wiederholung | B, `PRV-CT-115` | Zweite Person mit anderer `commandId` bei offenem Auftrag: gleiche Antwort, ein `DELETE` im Journal | Je Aufruf ein Auftrag |
| L-4 Quarantäne wegen fehlender Voraussetzung | B, `PRV-CT-115` | `REMOVAL_NOT_AUTHORIZED` und Beleg wieder vorhanden: neuer Auftrag läuft, der alte ist `DISCARDED` mit `ORDER_SUPERSEDED` | Der quarantänisierte Auftrag bleibt offen |
| L-5 Quarantäne aus anderem Grund | B, `PRV-CT-115` | `DELETE` vom Ziel `REJECTED`: erneute Freigabe, danach Aufbau und Nachermittlung, je ohne Schreibaufruf; erst nach `RESUME` ein weiterer | Freigabe umgeht die Quarantäne; Aufbau ersetzt jeden offenen Auftrag |
| L-6 Verworfen | B, `PRV-CT-115` | Nach `DISCARD` bzw. `RELEASE_WITHDRAWN`, danach Aufbau: kein Auftrag; nach neuer Freigabe gelöscht. `ORDER_SUPERSEDED` beendet sie nicht | Freigabe überdauert `DISCARD`; sie überdauert `RELEASE_WITHDRAWN`; sie endet auch mit `ORDER_SUPERSEDED` |
| L-7 Sperren | B, `PRV-CT-115` | Schreibsperre bei einem Connector ohne bestandenen Fall `PTC-CT-15` bzw. Bindung `BLOCKED`: Der Auftrag entsteht, wartet und läuft nach dem Ende | Sperre verhindert den Auftrag und geht mit der Freigabe verloren; Auftrag umgeht die Sperre |
| L-8 Abweisungen | B, `PRV-CT-115` | Ohne `DELETE` in `released` und bei `RETAIN` ohne Bedarf mit `ABSENT` `OPERATION_NOT_RELEASED`, ohne Eigentum `OWNERSHIP_MISSING` (Ausnahme nach `SPEC-675` Nr. 4 d): slice-677), je auditiert und ohne gespeicherte Freigabe | je Code: Prüfung fehlt; die Freigabe wird trotzdem gespeichert |
| L-9 Fremde Ressource und Audit | B, `PRV-CT-115` | Unbekannte und fremde `resourceId`: `ACCESS_DENIED`, auditiert, der andere Mandant unverändert. Erteilen, Ersetzen, Ende und `KEEP` stehen je einmal im Audit, mit Person bei jedem Aufruf | Mandant nicht geprüft; je Ereignis: fehlt |
| L-10 Behalten | B, `PRV-CT-115` | `KEEP`, je eigener Lauf: verwaist ohne Auftrag; Vorabfreigabe `{d1}`, danach d1 entfallen; Auftrag in `QUARANTINED` nach `REJECTED`; nach `DISCARD`; ohne `DELETE` in `released`: kein weiteres `DELETE`, Ziel unverändert. Ein offener Entzug eines Mitglieds wird `VERIFIED`. Neuer Bedarf, wieder entfallen: `REMOVAL_NOT_AUTHORIZED` | Ressource bleibt offen; Vorabfreigabe bleibt; Auftrag läuft weiter; `KEEP` verlangt ein freigegebenes `DELETE`; auch der übrige Entzug entfällt; neuer Bedarf beendet es nicht |
| L-11 Behalten bei unbekanntem Ausgang | B, `PRV-CT-115` | `KEEP` nach `UNKNOWN` des `DELETE`: kein weiterer Aufruf, die Schreibsperre bleibt; der Arbeitslauf liest ohne Schreibaufruf, höchstens je Höchstwartezeit, und klärt. Mit bestandenem Fall `PTC-CT-15` läuft ein offener Entzug eines Mitglieds vor dem Ende der Frist | Sperre entfällt mit `KEEP`; kein Lesen ohne offenen Auftrag; der überholte Auftrag hält den Entzug auf |
| L-12 Freigabe nach dem Behalten | B, `PRV-CT-115` | `RELEASE`, während der überholte Auftrag noch offen ist: Mit dem Aufruf entsteht ein neuer Löschauftrag; ohne einen solchen wird ebenso gelöscht | Der überholte Auftrag gilt als der einzige |
| L-13 Behalten vor dem Löschen eigener Angaben | B, `PRV-CT-115` | Freigabe `{d1}`, `KEEP`, Quellobjekt gelöscht, `ReleaseCheck` antwortet `RELEASED`: kein `DELETE` | Der Entfall von d1 beendet `KEEP` |
| L-14 Behalten abgewiesen | B, `PRV-CT-115` | Falsche `demands` `OBJECT_VERSION_CONFLICT`; lebendes `ABSENT` und `RETAIN` je `OPERATION_NOT_RELEASED`; ohne Wirkung | je Prüfung: fehlt |
| L-15 Freigabeprüfung | B, `PRV-CT-115` | `ReleaseCheck` antwortet nach dem fachlichen Stand und kennt die abgeleitete Version nicht: gelöscht | Falsche `resourceId` übergeben; `RELEASED` zu einer abgeleiteten Version gilt nicht |
| L-16 Vorab | B, `PRV-CT-116` | Freigabe `{d1}`, d1 entfällt: gelöscht ohne `REMOVAL_NOT_AUTHORIZED` | Die Ableitung beim Entfall liest die Freigabe nicht |
| L-17 Ende durch neuen Bedarf | B, `PRV-CT-116`, `PRV-CT-156` | Beendet: d2 kommt hinzu, je mit `PRESENT` und mit `DISABLED`; d1 entfällt ohne Beleg und wird mit derselben `demandId` erneut erfasst; anderes `source`; m ohne `protective` wechselt von `ABSENT` auf `PRESENT` und, eigener Lauf, auf `DISABLED`; ein Bedarf wechselt von `protective` auf nicht `protective`. Bestehen bleibt sie, wenn der Aufbau d1 unverändert oder mit geändertem übrigem Inhalt nennt | Neuer Bedarf beendet sie nicht; einer mit `DISABLED` beendet sie nicht; erneut erfasster gilt nicht als neu; jede Erfassung beendet sie; je Wechsel: beendet nicht |
| L-18 Erwartete Bedarfe | B, `PRV-CT-116` | Leeres `demands` bei lebendem d1 und `{d1}` bei verwaister Ressource: `OBJECT_VERSION_CONFLICT`. Freigabe und Erfassung von d2 gleichzeitig, in beiden Reihenfolgen: nie ein `DELETE` nach dem Commit von d2 | `demands` nicht verglichen; Vergleich ohne Sperre der Ressource |
| L-19 Schutzmaßnahme | B, `PRV-CT-116` | Freigabe `{d1}`, danach m mit `ABSENT`: kein `DELETE`; `{d1, m}` ersetzt sie, `DELETE` läuft. Vorrangiges m mit Beleg, Freigabe `{d1, m}`, danach d2: `DELETE` läuft; entfällt m vorher, folgt nach dem Entfall von d1 und d2 keines | `ABSENT` ohne Nennung genügt; alte Freigabe wird trotz anderer `demands` zurückgegeben; neuer Bedarf beendet auch die der Maßnahme; sie gilt nach dem Entfall der Maßnahme weiter |
| L-20 Deaktivieren | B, `PRV-CT-117`, `PRV-CT-156` | `DISABLE` ohne `absenceGrants`: ein `DISABLE` ohne `releaseRemoval`. Vorher `KEEP`: kein `DISABLE`, die Ressource bleibt aktiv; nach `RELEASE` deaktiviert. Freigabe `{d1, m}`, die Schutzmaßnahme m mit `DISABLED` wird `VERIFIED`, d1 lebt: Die Freigabe besteht | Das Deaktivieren der Maßnahme beendet die Freigabe; Deaktivieren verlangt immer eine Freigabe; `KEEP` gilt allein für `REMOVE` |
| L-21 Freigegebene Entfernung | B, `PRV-CT-02` | Klasse mit allein `CREATE` und `DELETE`: Die Anlage steht seit slice-541; mit Löschfreigabe ist die Entfernung `VERIFIED` | `DELETE` verlangt eine Operation, die die Klasse nicht hat |
| L-22 Schutzmaßnahme `ABSENT` mit Löschfreigabe | B, `PRV-CT-19`, Z-28 (1) | Ein Bedarf verlangt die Ressource, eine vorrangige Schutzmaßnahme `ABSENT`; mit Beleg, `DELETE` freigegeben, Löschfreigabe erteilt, eigene Ressource vorhanden: Der Fake-Connector zeichnet allein `DELETE` auf, `PROVISIONING_CONFLICT` ist gemeldet. (2) bis (5) aus Z-28 trägt slice-675 | Konfliktsperre hält auch das freigegebene Löschen der Maßnahme auf |
| L-23 Beleg entfällt vor dem Schreiben | B, `PRV-CT-48`, `SPEC-676` Nr. 1 e) (3) | Der Löschauftrag steht, danach verliert die Ressource den Beleg: Auf der bestätigten Ressource `REMOVAL_NOT_AUTHORIZED`, bei mehrdeutig `WRITE_LOCKED`, je `QUARANTINED` ohne `DELETE` | Löschen prüft den Beleg beim Schreiben nicht; Löschen auf der bestätigten Ressource endet mit `WRITE_LOCKED` |
| L-24 Verspätete Anlage nach dem Löschen | B, `PRV-CT-161` | `CONVERGENT_SET`, Frist 10 Minuten, eine wiederholte Anlage, danach freigegebenes `DELETE`: sofort gesendet, vor der Frist nicht `VERIFIED`. Die erste Anlage erzeugt ein Objekt mit neuer Kennung, ohne eigenes Merkmal: kein weiterer Aufruf, es bleibt, `QUARANTINED` mit `OWNERSHIP_MISSING`. Mit Merkmal: slice-677 (N-16); Ende durch `DISCARD`: slice-676 (A-19) | Löschen wird vor der Frist `VERIFIED`; verspätet Entstandenes ohne Merkmal wird gelöscht |
| L-25 Offene Übernahmeabsicht | B, Zusatz nach `SPEC-679` Nr. 4 a) | Allein O verlangt die Ressource; O wird gelöscht, während ein Auftrag der Übernahme in `IN_PROGRESS` steht: Die stabile Kennung steht in der Übernahmeabsicht, bis die Ressource endet, danach nirgends mehr. Verlangt auch P die Ressource: slice-695 (EA-22) | Kennung überdauert das Ende der Ressource |
| L-26 Späte Anlage nach dem Löschen | B, Zusatz nach `SPEC-677` Nr. 9 a) und `SPEC-675` Nr. 2 | Worker 1 füllt allein den Entwurf einer Anlage und verliert die Lease; danach Bedarf mit `ABSENT` und Löschfreigabe, `DELETE` ist `VERIFIED`. Rückkehr ohne `PROCEED` mit `UNKNOWN`, die Anlage wirkt: kein `DELETE` ohne neue Freigabe, `REMOVAL_NOT_AUTHORIZED` gemeldet; nach neuer Freigabe gelöscht. Eigener Lauf: Der Entwurf aktiviert, die Ressource ist danach deaktiviert: Es gilt dieselbe Regel zum Aktivsein wie ohne späten Aufruf | Beendete Löschfreigabe lebt wieder auf; Löschen ohne Freigabe; keine Meldung |
| Übernahme neben einer Löschfreigabe bis slice-691 | B, Übergangsfall ohne Kennung | Je eigener Lauf: `adopt` bei geltendem `RELEASE` und bei einem Löschauftrag in `IN_PROGRESS`, in `RECONCILING` oder mit Aufruf in `calls`; `releaseRemoval` mit `RELEASE` bei offener Übernahme: je `WRITE_LOCKED`, Freigabe, Auftrag und Übernahmeabsicht unverändert. In slice-691 ersetzen LU-1, LU-8 und LU-11 den Fall | je Lauf: angenommen, und die Freigabe gilt für das übernommene Objekt |

**Zellen aus der Klassifikation, die eine Löschfreigabe brauchen** (Herkunft:
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) §3; Kennungen unverändert).
Beobachtet wird, was der Fake-Connector aufzeichnet, dazu Auftrag, Bestand und Meldung.

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|---|
| Z-19 | `SPEC-677` Nr. 2 e) (`DELETE`) | B, `PRV-CT-09`, `PRV-CT-13`, `PRV-CT-22`, `PRV-CT-46` | Löschen mit Beleg und Löschfreigabe, je einzeln ohne freigegebene Operation, ohne Fähigkeit und ohne Eigentum: `OPERATION_NOT_RELEASED`, `CAPABILITY_MISSING`, `OWNERSHIP_MISSING`; allein ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`; je `QUARANTINED` | Jede Abweisung eines `DELETE` endet mit `REMOVAL_NOT_AUTHORIZED` |
| Z-24 | `SPEC-677` Nr. 2 e) (gewünschte Abwesenheit) | B, `PRV-CT-50`, `PRV-CT-51` | Ziel abwesend und Abwesenheit freigegeben: kein Schreibaufruf, `VERIFIED` erst nach dem Lesen. Mit offenem unbekanntem Ausgang einer früheren Anlage: nicht `VERIFIED`, Schreibsperre bleibt | Abwesenheit erfüllt das Soll trotz offenen unbekannten Ausgangs; `VERIFIED` ohne Lesen |

| Kriterium | Träger | Fallkennung | Regulärer Fall und Orakel |
|---|---|---|---|
| Boundary (Zielabwesenheit und letzter Bedarf) | B | `PRV-CT-50` | Nachgewiesene Abwesenheit mit entfallenem letztem Bedarf und freigegebenem Abwesenheitssoll: ziel-fehlend, Soll erfüllt, keine Zieländerung. |
| Boundary (gewünschte Abwesenheit) | B | `PRV-CT-51` | Ziel bereits abwesend und Abwesenheit Soll: erfüllt ohne Schreibzugriff. |

**Bau-Zellen zum Löschumfang** (`SPEC-679` Nr. 4, `SPEC-676` Nr. 1, `SPEC-341` Nr. 1 c), `SPEC-677` Nr. 5 und Nr. 7 a);
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md)).
O und P sind Quellobjekte, die dieselbe Ressource verlangen, O die Mitglieder a und b, P b und c, alle mit
synthetischen Personendaten; in `PRV-CT-121` verlangt O die Ressource allein. Der Teil der Lesesicht liegt in
slice-656.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| E-1 Aufträge geleert | B, `PRV-CT-120` | O wird gelöscht. Sofort: kein Bedarf mit `source` O; `operations` jedes Auftrags in `VERIFIED`, `DISCARDED`, `QUARANTINED` und `HELD` leer; Kennungen, Zustand, `results` und Codes unverändert | Ein abgeschlossener Auftrag behält `operations`; ein überholter in `HELD` oder `QUARANTINED` behält sie; das Löschen lässt die Bedarfe bestehen |
| E-2 Entzug an der gemeinsamen Ressource | B, `PRV-CT-120` | Genau ein Entzug von a; b und c, die P verlangt, bleiben im Ziel | Das Löschen verwirft den Entzug; auch b wird entzogen |
| E-3 Angabe bis zur Bestätigung | B, `PRV-CT-120` | Bis `VERIFIED` steht a allein an der Ressource und im Entzug, danach findet der Scanner a in keiner Tabelle der Bibliothek; bei abgewiesenem Entzug bleibt a bis nach `RESUME` und `VERIFIED` | a wird entfernt, bevor der Entzug `VERIFIED` ist; a bleibt nach `VERIFIED` stehen |
| E-4 Laufender Auftrag | B, `PRV-CT-120` | Löschen nach dem ersten von zwei Aufrufen: kein zweiter, `operations` mit seinem Ende leer, dann der Entzug | Der überholte Auftrag sendet weiter; `operations` bleibt nach seinem Ende gefüllt |
| E-5 Unbekannter Ausgang | B, `PRV-CT-120` | Erster Aufruf `UNKNOWN`: Schreibaufrufe allein nach `SPEC-677` Nr. 3; der Entzug ist am Ende `VERIFIED` | `operations` wird sofort geleert |
| E-6 Verwerfen bei unbekanntem Ausgang | B, `PRV-CT-120` | `DISCARD`, je mit `IDEMPOTENCY_KEY` und `CONDITIONAL_WRITE`: Sperre und das zur Klärung Nötige bleiben; zeigt das Ziel die Wirkung, ist `operations` danach leer. Ohne Wirkung bei unverändertem Stand bleibt beides | `DISCARD` leert `operations` trotz ungeklärtem Aufruf; jedes Lesen klärt den Aufruf |
| E-7 Aufzeichnung zu `adopt` | B, `PRV-CT-120` | Nach dem Löschen von O ist der Digest der `commandId` entfernt | Die Aufzeichnung nennt kein Objekt in `subjects` |
| E-8 Bedarf eines gelöschten Objekts | B, `PRV-CT-120` | `record` mit einem Bedarf von O nach dem Löschen und gleichzeitig in beiden Reihenfolgen, daneben einer von P: allein der von P ist geführt. `removed` mit einem schon entfallenen Bedarf gelingt | `record` nimmt den Bedarf an; es prüft das Bestehen ohne Sperre; ein schon entfallener in `removed` scheitert |
| E-9 Entfall ohne Löschen | B, `PRV-CT-120`, Gegenprobe | P lässt b entfallen: b wird entzogen und ist danach nirgends mehr | Aufträge und Stand werden allein beim Löschen eines Objekts bereinigt |
| E-10 Allein verlangt, freigegeben | B, `PRV-CT-121` | `REMOVE` mit Vorabfreigabe, O gelöscht: ein `DELETE`, `VERIFIED`; danach keine Angabe und kein Datensatz der Ressource, Aufträge mit Kennungen | Die Ressource bleibt nach `VERIFIED` bestehen |
| E-11 Allein verlangt, ohne Freigabe | B, `PRV-CT-121` | Kein `DELETE`, `ORPHANED` und `REMOVAL_NOT_AUTHORIZED` gemeldet, Feldwerte und bestätigte Mitglieder sofort entfernt, Schlüssel vorhanden; nach `RELEASE` gelöscht und nirgends mehr. In eigenem Lauf `KEEP`: entfallen, auditiert, Ziel unverändert. Beides ebenso, wenn die Fachdomäne den Bedarf vorher oder in derselben Transaktion entfallen lässt | `REMOVE` ohne Freigabe gilt nicht als ausstehend; `KEEP` lässt die Angaben stehen; eine schon vorher verwaiste Ressource bleibt vom Löschen unberührt; bestätigte Inhalte bleiben bis zum Löschen gespeichert |
| E-12 `DISABLE` und `RETAIN` | B, `PRV-CT-121` | `DISABLE`: deaktiviert, dann entfallen. `RETAIN` ohne offenen Entzug: sofort entfallen, Ziel unverändert; mit offenem Entzug von a läuft dieser zuerst | Die Ressource entfällt trotz offenem Entzug sofort; sie entfällt vor dem Deaktivieren |
| E-13 Aufgegeben | B, `PRV-CT-121` | `DELETE` abgewiesen, `DISCARD`: entfallen, auditiert, Ziel unverändert. Entzug von a verworfen, während `REMOVE` auf die Freigabe wartet: Das Löschen steht weiter aus. Neben einer lebenden Schutzmaßnahme: slice-676 (A-8) | `DISCARD` lässt ihre Angaben stehen; `DISCARD` eines Mitgliedsentzugs gibt auch das Löschen auf |
| E-14 Verworfen bei unbekanntem Ausgang | B, `PRV-CT-121` | `DISCARD`, je mit `IDEMPOTENCY_KEY` und `CONDITIONAL_WRITE`: Ein neuer Bedarf auf denselben Schlüssel erweitert nicht vor der Klärung; ohne ihn klärt der Arbeitslauf den Ausgang, sobald das Ziel die Wirkung zeigt, und die Ressource entfällt. Ohne Wirkung bei unverändertem Stand bleiben Kennung und Sperre | `DISCARD` hebt die Schreibsperre auf; nach `DISCARD` klärt niemand den Ausgang; jedes Lesen klärt den Aufruf |
| E-15 Laufende Anlage | B, `PRV-CT-121` | `CREATE` gesendet und angehalten, O gelöscht: Die Ressource bleibt geführt; nach der Antwort wird sie nach `REMOVE` behandelt | Ein laufender Auftrag gilt nicht als ausstehend |
| E-16 Ohne Beleg | B, `PRV-CT-121` | `RETAIN`, O gelöscht: Ressource und Eigentumsnachweis bleiben, die Situation ist gemeldet; ein danach ermittelter Bedarf von P übernimmt sie, ein späterer Entzug für P läuft | Ein fehlender Beleg gilt nicht als ausstehend; die Meldung entfällt |
| E-17 Teilnehmer der Fachdomäne | B, `PRV-CT-121` | Er erfasst in `applied` einen Bedarf von Q an derselben Ressource: Sie bleibt mit ihrem Eigentumsnachweis bestehen | `applied` der Bibliothek läuft vor dem der Fachdomäne |
| E-18 Neuer Bedarf vor dem Ende | B, `PRV-CT-121` | Q verlangt denselben Schlüssel vor der Freigabe, mit Mitglied d: a im Ziel entzogen, d hinzugefügt, `DriftHandler` nicht gefragt | Der Zugang des gelöschten Objekts bleibt als Abweichung stehen |
| E-19 Nie angelegt | B, `PRV-CT-121` | Offene Anlage verworfen, kein Aufruf, sofort entfallen | Die nie gesendete Anlage gilt als ausstehend |
| E-20 Entfallene Ressource | B, Zusatz nach `SPEC-675` Nr. 2 c) | `releaseRemoval` ist je mit `RELEASE` und `KEEP` `ACCESS_DENIED`, wie bei einer unbekannten | Entfallene Ressource erhält einen eigenen Code |
| Allein lebende Schutzmaßnahme bis slice-676 | B, Übergangsfall ohne Kennung | An der Ressource lebt allein eine Schutzmaßnahme m, je eigener Lauf: (1) `releaseRemoval` mit `RELEASE` und `KEEP`: `OPERATION_NOT_RELEASED`, auditiert, nichts gespeichert. (2) Freigabe `{d1}` erteilt, d1 entfällt neben m: kein `DELETE`. (3) Das Quellobjekt von d1 wird gelöscht: Die Ressource bleibt geführt, der Entzug von m läuft weiter. In slice-676 ersetzen A-1, A-2 und A-5 den Fall | (1) angenommen. (2) `DELETE` neben lebender Maßnahme. (3) Ressource samt Maßnahme entfällt |
| E-21 Bestand nach dem Restore | B, `PRV-CT-122` | Sicherung mit den Beständen aus `PRV-CT-120` und `PRV-CT-121`, danach O gelöscht, Restore je mit und ohne Angabe: Vor `READY` derselbe Bestand wie nach dem Löschen | `applied` wirkt beim Anwenden des Löschprotokolls nicht |
| E-22 Entzüge nach dem Restore | B, `PRV-CT-122` | Die Entzüge laufen sofort, a wird nie hinzugefügt, am Ende findet der Scanner keine Angabe von O | Ein Entzug wartet auf die Freigabe der Restore-Sperre; das offene Hinzufügen läuft |
| E-23 Im Verlustfenster gelöscht | B, `PRV-CT-122` | Ressource mit `REMOVE` fehlt im Ziel: nach der erneuten Freigabe `VERIFIED` ohne Schreibaufruf | `DELETE` wird trotz belegter Abwesenheit gesendet |
| E-24 Offene Anlage der Sicherung, ausgeführt | B, `PRV-CT-122` | Gelesen, dann nach `REMOVE` behandelt | Eine offene Anlage der Sicherung gilt nicht als ausstehend |
| E-25 Offene Anlage der Sicherung, nicht ausgeführt | B, `PRV-CT-122` | Nach dem Lesen entfallen, ohne Schreibaufruf | Die Ressource bleibt nach dem Lesen stehen; die Anlage wird gesendet |
| E-26 Lesen ohne offenen Auftrag | B, Zusatz nach `SPEC-679` Nr. 4 e) | Steht allein die offene Anlage der Sicherung aus, liest der Arbeitslauf höchstens je Höchstwartezeit, unter den Prüfungen der Bindung; an einer gesperrten Bindung liest er nicht | Liest in jedem Durchgang; Prüfungen der Bindung fehlen |
| E-27 Keine geänderte Signatur | V, `make port-signaturen-check` | Der Löschumfang bringt keine neue Signatur in `blf-api` und `blf-provisioning-api` | `source` je Mitglied oder je Operation im Vertrag |
| E-28 Verworfen während des Füllens | B, `PRV-CT-05`, „Entwurf ohne `PROCEED`“, `SPEC-677` Nr. 9 a) | Worker 1 füllt allein den Entwurf für `ADD_MEMBER` a, das Quellobjekt wird gelöscht, der Auftrag ist `DISCARDED`, ohne Übernahme; ein anderer Bedarf hält die Ressource. Rückkehr ohne `PROCEED` mit `UNKNOWN`: Der Aufruf steht in `calls`, a ist zu entfernen und vor dem Ende der Frist nicht bestätigt entzogen | Eintrag allein nach einer Übernahme; Auftrag wird wieder geöffnet |
| E-29 Ressource nicht mehr geführt | B, `PRV-CT-05`, eigener Lauf | Wie E-28, die Ressource ist vor der Rückkehr beendet: allein ein Logeintrag `WARN` mit `SENT_POSSIBLE`, kein Eintrag in `calls`, kein Auftrag, die Ressource entsteht nicht neu | Kein Logeintrag; Rückkehr legt die Ressource wieder an |
| NP-10 Nicht lesbarer Auftrag, Quellobjekt gelöscht | B, `PRV-CT-229` (7), PostgreSQL | Je ein nicht lesbarer Auftrag in `PENDING` und `VERIFIED` mit synthetischem Wert: Das Löschen gelingt, der erste ist `DISCARDED`, der zweite bleibt `VERIFIED`, der Wert steht in keiner Zeile | Löschen scheitert an der Zeile; Wert bleibt in der abgeschlossenen; `VERIFIED` wird `DISCARDED` |
| NP-11 Nicht lesbarer Auftrag, weiterer Bedarf bleibt | B, `PRV-CT-229` (9), PostgreSQL | Ältere nicht lesbare Aufträge in `VERIFIED`, `HELD` und `IN_PROGRESS` mit abgelaufener Lease: kein Wert mehr darin, der erste bleibt `VERIFIED`, die übrigen `DISCARDED`, der jüngere entzieht | Alte Zeile bleibt beim Entstehen des jüngeren unverändert |

**Rückkehr eines Aufrufs ohne `PROCEED`** (`SPEC-677` Nr. 9 a), `SPEC-119` Nr. 3): ohne Übernahme E-28; Ressource nicht
mehr geführt E-29; beendete Löschfreigabe, Ende von Anwesenheit und Aktivsein L-26. Übrige Sätze: slice-734.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Löschfreigabe | keine · vorab mit den lebenden · mit anderen `demands` · nach dem Entfall · `KEEP`; beendet durch neuen Bedarf · Verwerfen · Löschen |
| Auftrag der Behandlung | keiner · offen · `QUARANTINED` mit `REMOVAL_NOT_AUTHORIZED` · aus anderem Grund · verworfen · Ausgang unbekannt · überholt durch `KEEP` |
| Quellobjekt des Bedarfs | besteht · gelöscht · Löschen gleichzeitig mit `record` · Löschen aus dem Löschprotokoll; Ressource gemeinsam · allein verlangt |
| Aufruf ohne `PROCEED` bei der Rückkehr | Auftrag offen · verworfen; Ressource geführt · gelöscht im Ziel · nicht mehr geführt |
| Ausstehend nach dem Löschen | nichts · je Punkt (1) bis (6) aus `SPEC-679` Nr. 4 e) |
| Vollständigkeitsbeleg | vorhanden · fehlt · entfällt vor dem Schreibaufruf |
| Ziel beim Löschen | Ressource vorhanden · nachgewiesen abwesend · Ausgang einer Anlage unbekannt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat L-1 bis L-26 und E-1 bis E-29 gegen die Spezifikation gelesen; der
Bericht liegt nach der Vorlage unter `docs/reviews/`. L-26, E-28 und E-29 sind noch ungeprüft
([Review](../../../reviews/2026-12-24-offener-aufruf-ohne-lease-review.md)).

**Start** (`next` → `in-progress`): [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) liegt in
`done/`, ebenso
[slice-731](slice-731-loeschen-eines-objekts-mit-fremden-objekten-darin-festlegen.md): Er legt fest, wann ein `DELETE`
für ein Objekt mit anderen Objekten darin nachgewiesen ist, und trägt die Folge ohne Nachweis in §3 ein, bevor dieser
Slice beginnt. [ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md) und
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md) sind angenommen, ihr Text steht
gegengelesen in der Spezifikation ([Gegenlesen der
Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0180-0181-0182-0185-review.md)). Über jede vorgelegte ADR, die
`SPEC-675` Nr. 2 oder `SPEC-679` Nr. 4 ändert, ist entschieden; nimmt der Operator sie an, führt §3 den Teil dieses
Slice. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder `ObjectMutationHooks.kt`, und der Operator hat
den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md)
beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Löschfreigabe und Löschumfang gehen nicht in einem Review
  durch; dann geht der zweite Liefer-Punkt in einen eigenen Slice direkt danach, und E-10, E-11 und E-13 (beide
  Gegenstände) liegen dort.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein ungeklärter Aufruf hält die Kennung einer Ressource auch nach dem Löschen ihres Quellobjekts, unter Umständen
  ohne Ende. Die Bestätigung nach
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) muss das umfassen; sie ist
  Bedingung vor dem ersten Release ([Roadmap](../in-progress/roadmap.md), `wave-008-release`). — **Ausgang:** bei der
  Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md); die Treffer aus
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) §6 und §8 gelten auch hier.

Alle berührten Sub-Areas GF.
