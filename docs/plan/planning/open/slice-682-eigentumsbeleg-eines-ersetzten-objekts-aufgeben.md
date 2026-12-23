# Slice slice-682: Eigentumsbeleg eines ersetzten Objekts aufgeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), f),
i), j) · [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Boundary (Löschumfang)“) ·
[ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md),
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) (Wert der Anlage)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 4 e), f) und Nr. 5 · `SPEC-677` Nr. 5 und Nr. 7 · `SPEC-679` Nr. 1 und Nr. 4
a) · `SPEC-681` · `SPEC-682` (`PRV-CT-164` bis `PRV-CT-166` ohne die Teilfälle späterer Slices, `releaseOwnership` aus
`PRV-CT-191`, `SEC-533`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Hat das Ziel ein eigenes Objekt durch ein anderes gleichen Namens ersetzt, gibt eine berechtigte Person den
Eigentumsbeleg auf. Danach gilt das neue Objekt als fremd, bis eine andere Person es übernimmt; Geschuldetes bleibt und
bleibt gemeldet.

**Herkunft:** einer von einunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) angelegt. Er setzt Klassifikation,
Schutzmaßnahme, Restore, Bestandslauf, Löschfreigabe, Aufgeben eines Entzugs und Merkmal voraus (slice-673, 675, 674,
671, 666, 676, 677). Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `releaseOwnership` und `OWNERSHIP_RELEASE` als Typen —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- `identityChanged`, `previousFoundElsewhere` und `inSync` in der Lesesicht aus `PRV-CT-164` bis `PRV-CT-166` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md). Hier prüft
  der Test den Befund an seiner Wirkung.
- Zwei Läufe mit Ablösung aus `PRV-CT-164`, Bindung in `RETIRED` aus `PRV-CT-165` und `retireBinding` aus `PRV-CT-166` —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-67). Bis dahin läuft `iam` nicht
  über die Bibliothek (G-4).
- Einordnung eines ersetzten Objekts als mehrdeutig und `adopt` ohne vorheriges Aufgeben (`PRV-CT-162`) —
  [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- Anzeige einer verlorenen Kennung und Entzug nach Bestätigung (`PRV-CT-190` bis `PRV-CT-194`) —
  [slice-692](slice-692-verlorene-kennung-anzeigen.md) und
  [slice-693](slice-693-entzug-bei-verlorener-kennung-bestaetigen.md).
- Zwei Anmeldekonten derselben Person (`PRV-CT-176`) —
  [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md).
- Übernahme ohne Freigabe oder durch dieselbe Person — nicht vorgesehen
  ([ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Befund und Aufgeben:** Ersatz- und Umbenennungsbefund, Berechtigung, Abweisungen und Audit; B-1 bis B-14 und
      B-27 sind grün, ihre Mutationen rot.
- [ ] **Wirkung und Übernahme:** Geschuldetes bleibt, nichts entsteht ohne Bedarf, Übernahme durch eine andere Person,
      Restore und Löschumfang; B-15 bis B-26 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt den Weg vom ersetzten Konto bis zur Übernahme, die Pflicht der
      Fachdomäne vor dem Aufruf und was die Lesesicht bis slice-656 noch nicht zeigt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 681, 673, 675, 674, 678, 671, 666, 676 und 677 bleiben grün, auch G-1 bis G-4.
      Den Übergangsfall „Beleg aufgeben bis slice-682“ aus slice-541 ersetzen B-3 bis B-10; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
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

Die Pfade in `blf-provisioning` und `blf-provisioning-api` legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an; vor `next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Ersatzbefund, Umbenennungsbefund und Vermerk an der Ressource; `releaseOwnership`; Prüfung bei `adopt`; Neuableitung |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DomainInventory.kt` <!-- d-check:ignore (geplante Datei) --> | update | Umbenennungsbefund aus dem Bestandslauf |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-164` bis `PRV-CT-166` ohne die Teilfälle späterer Slices |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Sagt eine Zelle
nichts anderes, sind `PTC-CT-20`, `PTC-CT-22` bis `PTC-CT-24` und `inventory = COMPLETE` nachgewiesen. „Ersetzt“ heißt:
Der Test löscht das eigene Konto im Ziel und legt eines gleichen Namens mit anderer Kennung an. Die Kennung der Klasse
vergibt das Ziel; allein B-27 nimmt eine Klasse mit einem Wert der Anlage. Jede Abweisung prüft dazu: Beleg und Aufträge
unverändert, auditiert, kein Zugriff auf das Ziel.

**Befund und Aufgeben** (`SPEC-675` Nr. 4 e)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| B-1 Bis zum Aufgeben | B, `PRV-CT-164` | Bedarf `PRESENT` und vorrangige Schutzmaßnahme mit `DISABLED`, Konto ersetzt, je ohne und mit eigenem Merkmal: mehrdeutig, `PROTECTIVE_MEASURE_BLOCKED`, kein Aufruf | Ersetztes Konto wird deaktiviert |
| B-2 Audit | B, `PRV-CT-164` | Genau ein Ereignis `OWNERSHIP_RELEASED` mit Person und `causeCode`, ohne Kennung | Audit fehlt; Audit nennt die Kennung |
| B-3 Ohne Berechtigung | B, `PRV-CT-165` | Ohne `OWNERSHIP_RELEASE`, unbekannte `resourceId` und die eines anderen Mandanten: `ACCESS_DENIED` | `OWNERSHIP_RELEASE` nicht gefragt; unbekannte Kennung erhält einen eigenen Code |
| B-4 Ohne Ersatzbefund | B, `PRV-CT-165` | Je einzeln: Kennung unverändert, Konto abwesend, zwei Treffer, Kennung nicht belegt: `OBJECT_VERSION_CONFLICT` | Aufgeben ohne Ersatzbefund |
| B-5 Veraltete Kennung | B, `PRV-CT-165` | Konto erneut ersetzt und gelesen, `targetIdentity` nennt das vorige: `OBJECT_VERSION_CONFLICT` | `targetIdentity` nicht verglichen |
| B-6 Offenes | B, `PRV-CT-165` | Je einzeln: Aufruf mit unbekanntem Ausgang, Auftrag in `IN_PROGRESS`, offene Übernahmeabsicht: `WRITE_LOCKED`; `calls` bleibt | je Bedingung: Aufgeben gelingt; Aufgeben räumt `calls` |
| B-7 Eigene verspätete Anlage | B, `PRV-CT-165` | Die eigene Anlage wirkt verspätet und erzeugt die neue Kennung: `WRITE_LOCKED`, bis ihr Ausgang geklärt ist | Aufgeben vor der Klärung |
| B-8 Nach eigenem Löschen | B, `PRV-CT-165` | Neues Objekt nach eigenem `DELETE`: `OBJECT_VERSION_CONFLICT`, die Löschfreigabe bleibt | Ersatzbefund entsteht nach einem eigenen `DELETE` |
| B-9 Umbenannt | B, `PRV-CT-165` | Der Bestandslauf zeigt das bisherige Konto unter anderem Namen, je bevor und nachdem das neue entsteht: `OBJECT_VERSION_CONFLICT` | Befund entsteht nur bei schon bestehendem Ersatzbefund; er bleibt beim Aufgeben ohne Wirkung |
| B-10 Umbenannt, nicht lesbarer Lauf | B, `PRV-CT-165` | Ein nicht lesbarer Lauf danach ändert nichts: weiter `OBJECT_VERSION_CONFLICT` | Nicht lesbarer Lauf beendet den Befund |
| B-11 Ende durch Löschen | B, `PRV-CT-165` | Altes Konto gelöscht, Lauf in `COMPLETE`: Das Aufgeben gelingt | Lauf in `COMPLETE` beendet den Befund nicht |
| B-12 Ende durch Übernahme | B, `PRV-CT-165` | Das alte Konto wird als eigene Ressource übernommen, danach ein weiterer Bestandslauf: Das Aufgeben gelingt | Lauf nach der Übernahme setzt den Befund erneut |
| B-13 Umbenennung erst nach dem Aufgeben | B, `PRV-CT-165` | Ein Lauf nach dem Aufgeben zeigt das alte Konto: `adopt` durch B `OBJECT_VERSION_CONFLICT` ohne Auftrag; die Schutzmaßnahme bleibt gemeldet, nicht `VERIFIED` | Befund bleibt beim Übernehmen ohne Wirkung |
| B-14 Form des Codes | B, Zusatz nach `SPEC-675` Nr. 4 e) | `causeCode` mit ungültiger Form nach `SPEC-677` Nr. 6 a): `SCHEMA_VALIDATION_FAILED`, ohne den Wert im Audit | Form nicht geprüft |
| B-27 Wert der Anlage | B, `PRV-CT-191` | Der Test ändert den Wert, der die Kennung trägt: `releaseOwnership` ist `CAPABILITY_MISSING`, der Beleg unverändert. Trägt der Test den Wert wieder ein, ist das Objekt eigen, und der Entzug läuft nach `RESUME` | `releaseOwnership` gelingt bei geändertem Wert der Anlage |

**Wirkung und Übernahme** (`SPEC-675` Nr. 4 e) (1) bis (4), `SPEC-679` Nr. 4 a)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| B-15 Fremd bis zur Übernahme | B, `PRV-CT-164` | Nach dem Aufgeben je ohne und mit eigenem Merkmal: fremd, kein Aufruf, die Schutzmaßnahme weiter gemeldet | Objekt gilt wegen eigenen Merkmals als eigen; Aufgeben beendet die Schutzmaßnahme; ihre Meldung entfällt |
| B-16 Dieselbe Person | B, `PRV-CT-164` | `adopt` durch A: `FOUR_EYES_VIOLATION`, ohne Auftrag und Übernahmeabsicht | Dieselbe Person übernimmt |
| B-17 Andere Person | B, `PRV-CT-164` | Vorschau und Freigabe, `adopt` durch B: Die Vorschau zeigt das Deaktivieren; allein die freigegebenen Unterschiede gesendet, `ADOPTED`, das Konto ist deaktiviert | Vorschau verschweigt das Deaktivieren; weitere Änderung gesendet |
| B-18 Löschfreigabe endet | B, `PRV-CT-166` | `REMOVE`, verwaist, `RELEASE` erteilt, ein Mitglied zu entfernen, Konto ersetzt, aufgegeben: Das neue Konto steht unverändert, kein `DELETE` | Löschfreigabe gilt für das neue Konto weiter |
| B-19 Geschuldetes bleibt | B, `PRV-CT-166` | Wie B-18, danach Quellobjekt gelöscht: Die Ressource bleibt, bis `KEEP` und das Verwerfen des Entzugs nichts mehr ausstehen lassen | Ausstehende Behandlung entfällt; zu entfernendes Mitglied entfällt |
| B-20 Übernahme mit neuem Bedarf | B, `PRV-CT-166` | Wie B-18, neuer Bedarf und Übernahme durch B: Das Mitglied wird entfernt, gelöscht wird nichts | Das Mitglied gilt nach der Übernahme als Abweichung und bleibt |
| B-21 Restore | B, `PRV-CT-166` | Restore auf den Stand vor dem Aufgeben: mehrdeutig; auf den danach: fremd; je kein Aufruf | Restore vor das Aufgeben behandelt das neue Konto als eigen; der Vermerk fehlt nach dem Restore |
| B-22 Ohne Bedarf keine Anlage | B, `PRV-CT-166` | `RETAIN`, letzter Bedarf entfallen, ein Mitglied bestätigt, Konto ersetzt, aufgegeben, der Test löscht das neue: kein `CREATE`, kein `ADD_MEMBER`; ebenso, wenn allein eine Schutzmaßnahme lebt | Bestätigte Inhalte ohne Bedarf werden hinzuzufügen; Anwesenheit ohne Bedarf wird hinzuzufügen |
| B-23 Gegenprobe mit Bedarf | B, `PRV-CT-166` | Wie B-22 mit lebendem Bedarf `PRESENT`: ein `CREATE` allein mit dessen Inhalten | Anlage trägt auch früher bestätigte Inhalte |
| B-24 Ende des Vermerks | B, Zusatz nach `SPEC-675` Nr. 4 e) (4) | Nach `ADOPTED` und nach eigener Anlage in `APPLIED`, je eigener Lauf: Das Objekt ist eigen, ein erneuter Ersatz ist wieder mehrdeutig | Vermerk bleibt nach der eigenen Anlage: eigenes Objekt gilt als fremd |
| B-25 Löschumfang | B, `PRV-CT-166` | Nach dem Löschen des Quellobjekts steht `externalKey` auch in der Aufzeichnung der `commandId` nicht mehr, und die Kennung im Vermerk entfällt mit der Ressource | Antwort von `releaseOwnership` liefert den `externalKey`; die Aufzeichnung nennt kein Objekt in `subjects` |
| B-26 Wiederholung | B, Zusatz nach `SPEC-675` Nr. 5 | Derselbe Aufruf mit derselben `commandId`: gleiche Antwort, kein zweites Audit-Ereignis, keine zweite `desiredVersion` | Wiederholung leitet erneut ab |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Objekt unter dem Namen | dasselbe · ersetzt · erneut ersetzt · abwesend · zwei Treffer · Kennung nicht belegt · nach eigenem `DELETE` entstanden |
| Träger der Kennung | vom Ziel vergeben · Wert der Anlage |
| Bisheriges Objekt | gelöscht · umbenannt, vom Lauf gezeigt vor · nach dem Ersatz · erst nach dem Aufgeben · als eigene Ressource geführt |
| Eigenes Merkmal am neuen Objekt | nein · ja |
| Offenes beim Aufruf | nichts · Ausgang unbekannt · `IN_PROGRESS` · Übernahmeabsicht |
| Bedarfe | `PRESENT` · mit Schutzmaßnahme · allein Schutzmaßnahme · keiner |
| Behandlung nach dem letzten Bedarf | `RETAIN` · `REMOVE` mit `RELEASE` · mit `KEEP`; Entzug offen · keiner |
| Person bei `adopt` | dieselbe · andere |
| Restore | keiner · vor · nach dem Aufgeben |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat B-1 bis B-27 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Befund und Wirkung gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Eine Fachdomäne gibt den Beleg auf, obwohl das bisherige Konto unter anderem Namen weiter besteht und kein
  Bestandslauf es gezeigt hat. Der dort geschuldete Entzug läuft dann nicht mehr. Die Pflicht vor dem Aufruf steht in
  der Dokumentation. — **Ausgang:** bei der Closure.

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
