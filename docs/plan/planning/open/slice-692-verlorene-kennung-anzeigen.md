# Slice slice-692: Verlorene Kennung anzeigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), i),
Negative (Redaction) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) ·
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) (gemeinsamer Teil, Teil A)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 und Nr. 4 · `SPEC-675` Nr. 4 f), Nr. 5 f) und Nr. 6 · `SPEC-679` Nr. 2 und
Nr. 3 · `SPEC-681` · `SPEC-682` (`PRV-CT-190`, `PRV-CT-191` ohne `releaseOwnership`, `SEC-536`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Hat jemand am Ziel den Wert geändert, an dem die Bibliothek ihr Objekt erkennt, zeigt die Lesesicht das. Eine
eigens berechtigte Person lässt sich den richtigen Wert anzeigen und trägt ihn am Ziel ein; danach verwaltet die
Bibliothek das Objekt wieder.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) angelegt. Er liegt nach slice-656 und
slice-686, weil er die Lesesicht erweitert und die bestätigte Abwesenheit braucht; der Umbenennungsbefund kommt aus
slice-682. Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `releaseOwnership` bei einem Wert der Anlage aus `PRV-CT-191` —
  [slice-682](slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) (B-27): So gibt es die Falle
  in keinem Zwischenstand.
- Bestätigter Entzug (`PRV-CT-192` bis `PRV-CT-194`, `PTC-CT-26`) —
  [slice-693](slice-693-entzug-bei-verlorener-kennung-bestaetigen.md).
- Schreiben des Werts durch die Bibliothek und Prüfung, ob es dasselbe Objekt ist — nicht vorgesehen
  ([ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md)); die Dokumentation nennt die
  Prüfung am Ziel.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Verlorene Kennung:** Befund, Lesesicht und Wiederherstellung; VK-1 bis VK-5 sind grün, ihre Mutationen rot.
- [ ] **Anzeige:** `expectedIdentity` mit Berechtigung, Abweisungen und Audit; VK-6 bis VK-13 sind grün, ihre Mutationen
      rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt den Weg: am Ziel prüfen, dass es dasselbe Objekt ist, den Wert
      zeichengleich eintragen, wartende Aufträge mit `RESUME` fortsetzen; dazu die Folge eines Werts am falschen Objekt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün, auch B-27 aus slice-682 und U-67 aus slice-660.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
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
| `blf/ports/blf-provisioning-api/` | update | `expectedIdentity`, `IDENTITY_DISCLOSE` in `AuthorityOperation`, `ResourceView.identityUnproven` |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Verlorene Kennung und zwischenzeitliche Abwesenheit an der Ressource, gesetzt durch Auftrag und Bestandslauf; Anzeige nach dem Audit |
| `iam/application/open-iam-provisioning/` (`ProvisioningAuthority`) | update | `IDENTITY_DISCLOSE` für `iam` abgewiesen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-190`, `PRV-CT-191` ohne `releaseOwnership` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für VK-11 |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, I der
IAM-Anschluss. Die Klasse trägt einen Wert der Anlage als Kennung und Merkmal, das Objekt ist eigen, ein Entzug ist
offen, dazu eine Schutzmaßnahme.

**Verlorene Kennung** (`SPEC-675` Nr. 4 f) und Nr. 5 f)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| VK-1 Wert geleert oder anderer | B, `PRV-CT-190` | Je eigener Lauf: mehrdeutig, `identityUnproven` wahr, `identityChanged` falsch, `inSync` falsch, `PROTECTIVE_MEASURE_BLOCKED`, kein Aufruf | `identityChanged` ist bei geändertem Wert der Anlage wahr; `identityUnproven` bleibt falsch |
| VK-2 Wieder eingetragen | B, `PRV-CT-190` | Der Test trägt den angezeigten Wert ein: Nach `RESUME` läuft der Entzug, `identityUnproven` ist falsch, eine Erweiterung läuft | Befund überdauert ein Lesen mit der Kennung |
| VK-3 Ein Zeichen Unterschied | B, `PRV-CT-190` | Weiter mehrdeutig | Vergleich ohne Groß- und Kleinschreibung oder nach Kürzung |
| VK-4 Bestandslauf und nicht lesbares Ergebnis | B, Zusatz nach `SPEC-675` Nr. 4 f) | Allein ein Bestandslauf zeigt den anderen Wert: wie VK-1. Ein nicht lesbares Ergebnis danach ändert nichts | Allein ein Auftrag setzt den Befund; ein nicht lesbares Ergebnis beendet ihn |
| VK-5 Nach eigenem `DELETE` | B, Zusatz nach `SPEC-675` Nr. 4 f) | Ein nach dem eigenen Löschen erschienenes Objekt ohne den Wert: `identityUnproven` falsch | Befund entsteht auch nach einem eigenen `DELETE` |

**Anzeige** (`SPEC-675` Nr. 4 f), `SPEC-679` Nr. 3):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| VK-6 Wert und Audit | B, `PRV-CT-190` | `expectedIdentity` liefert den ursprünglichen Wert; genau ein Ereignis `IDENTITY_DISCLOSED` mit Person und Code. Der Wert steht in keinem Audit, Log, Fehler, Trace und keiner Metrik | Audit fehlt; es nennt den Wert |
| VK-7 Ohne Berechtigung | B, `PRV-CT-191` | Mit `READ` allein und mit der `resourceId` eines anderen Mandanten: `ACCESS_DENIED`, kein Wert | Anzeige gelingt mit `READ` allein; andere Mandanten erhalten einen eigenen Code |
| VK-8 Ohne verlorene Kennung | B, `PRV-CT-191` | Je einzeln Kennung unverändert, Objekt abwesend, Kennung vom Ziel vergeben und geändert: `OBJECT_VERSION_CONFLICT` | Anzeige gelingt ohne verlorene Kennung |
| VK-9 Umbenannt | B, `PRV-CT-191` | Ein Bestandslauf zeigt die bisherige Kennung unter anderem Namen: `OBJECT_VERSION_CONFLICT` | Anzeige gelingt trotz Umbenennungsbefund |
| VK-10 Zwischenzeitlich abwesend | B, `PRV-CT-191` | Objekt als abwesend gelesen und, eigener Lauf, nach `SPEC-675` Nr. 6 bestätigt, danach eines ohne Kennung am selben Platz: `OBJECT_VERSION_CONFLICT` | Anzeige gelingt nach zwischenzeitlicher Abwesenheit, je gelesen und bestätigt |
| VK-11 `iam` | I, `PRV-CT-191` | `ACCESS_DENIED`, auditiert, kein Wert | Die `ProvisioningAuthority` von `iam` erlaubt `IDENTITY_DISCLOSE` |
| VK-12 Gestörtes Audit | B, `PRV-CT-191` | Kein Wert | Audit folgt erst nach dem Wert |
| VK-13 Form und unbekannte Kennung | B, Zusatz nach `SPEC-675` Nr. 4 f) | `causeCode` mit ungültiger Form: `SCHEMA_VALIDATION_FAILED`, ohne ihn im Audit. Unbekannte `resourceId`: `ACCESS_DENIED` | Form nicht geprüft; unbekannte Kennung erhält einen eigenen Code |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Wert der Anlage am Objekt | unverändert · geleert · anderer · ein Zeichen anders · wieder eingetragen |
| Träger der Kennung | Wert der Anlage · vom Ziel vergeben |
| Seit dem letzten Lesen mit der Kennung | durchgehend gezeigt · nicht lesbar · abwesend gelesen · Abwesenheit bestätigt · eigenes `DELETE` · umbenannt gezeigt |
| Gelesen durch | Auftrag · Bestandslauf |
| Aufrufende | mit `IDENTITY_DISCLOSE` · mit `READ` allein · anderer Mandant · `iam` |
| Audit | gelingt · gestört |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat VK-1 bis VK-13 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-693](slice-693-entzug-bei-verlorener-kennung-bestaetigen.md) beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Befund und Anzeige gehen nicht in einem Review durch; die
  Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Wer am Ziel schreiben darf, kann den angezeigten Wert auf ein fremdes Objekt am selben Platz setzen; die Bibliothek
  verwaltet dann dieses. Die Entscheidung nimmt das hin; die Dokumentation nennt es. — **Ausgang:** bei der Closure.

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
