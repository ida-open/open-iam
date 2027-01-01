# Slice slice-535: Erlaubende Provisionierungsaufträge nach dem Restore zurückhalten und freigeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) bis i),
„Boundary (offener Auftrag)“, „Boundary (Wiederanlaufsperre und Freigabe)“, „Boundary (gemischter Auftrag und Felder)“,
„Boundary (Neustart ohne Restore)“, „Boundary (Restore ohne Angabe)“, „Negative (Freigabe)“ · Folgeänderungen:
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (zurückgehaltener Auftrag als eigener Zustand),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und j),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Restore-Angabe),
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
(Abfrage der zurückgehaltenen Aufträge),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a),
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) (Freigabe für die eigene Person) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), teilweise abgelöst
durch [ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** festgelegt vor dem Code (Historie-Zeile vom 2026-12-17 zu Lastenheft 0.109.1), hier
gelesen, nicht geändert: `SPEC-988` (Wiederanlaufsperre, `HELD`, erlaubende Operationen, Grenze) · `SPEC-989` (Abfrage
und Freigabe) · `SPEC-990` · `SPEC-991` · `SPEC-119` Nr. 3, auch „Nicht lesbarer Auftrag“ h) · `SPEC-428` Nr. 3 d) und
h), Nr. 6 · `SPEC-383` · `SPEC-348` Nr. 1 und Nr. 8 · `SPEC-123` · `SPEC-137` Nr. 11 · `SPEC-301` Nr. 5 b) · `SPEC-451`
Nr. 7 · `SPEC-455` · `SPEC-483` · `SPEC-532` (Signaturstand) · `SPEC-234` (`LC-E2E-017`) · `SPEC-317` (`GOV-E2E-064`) ·
`SEC-528` · `SPEC-674` Nr. 2 und Nr. 3 d) (`RestoreHold`) · `SPEC-677` Nr. 2 f) und Nr. 6 d) · `SPEC-682` (`PRV-CT-229`
(11)) · `SPEC-680` Nr. 4 · `ARC-524`, `ARC-043` (Diagramm und Absatz), `ARC-222` (Kante zu `ARC-524`) · Ablauf R4b und
R9.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach einem Restore mit Restore-Angabe hält das Framework in jedem Mandanten jeden erlaubenden
Provisionierungsauftrag zurück, führt einschränkende Operationen sofort aus, meldet die zurückgehaltenen Aufträge, macht
sie berechtigt abfragbar und gibt sie auf die Freigabe des Security Officers frei. Zustand und Freigabe stehen in
`SPEC-988`, `SPEC-989` und `ARC-524`, die Entscheidung in
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 6.

**Herkunft:** Lastenheft 0.102.0, angenommener Antrag [CR — Einschränkungen überdauern den
Restore](../../cr/CR-einschraenkungen-ueberdauern-den-restore.md); zweiter Teil nach
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md). Die
Spezifikation hat die geschlossene Zustandsmenge geöffnet (Historie-Zeile vom 2026-12-17: „zurückgehaltener Auftrag als
eigener Zustand ohne Worker, Versuch und Quarantäne, gelöst allein durch die Freigabe“); Kennung `HELD`, Übergänge
und Port stehen jetzt in `SPEC-119` Nr. 3 und `SPEC-988`. N-1 (gemischter Auftrag) schließt `SPEC-988` Nr. 4, N-2
(Verwerfen) `SPEC-119` Nr. 3 mit `HELD → DISCARDED` und `SPEC-301` Nr. 5 b).

Bestand am Basis-Commit `6fbf9d408`: `ProvisioningOrderState` in `ProvisioningOrders.kt` (`open-iam-api`) und
`OrderState` in `ProvisioningOrder.kt` (`open-iam-provisioning`) kennen den Zustand nicht; ein neuer Wert ändert den
Signaturstand nach `SPEC-532`. Nach [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
slice-839, slice-840 und [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegen `OrderState`
mit `HELD`, der Vertrag `RestoreHold` und der Worker in der Bibliothek (`SPEC-674` Nr. 2 und Nr. 3 d)), und
`open-iam-provisioning` setzt `RestoreHold` für `iam` minimal um: `state` liefert `NONE`, `split` teilt nach `SPEC-674`
Nr. 3 d). Dieser Slice baut sie zur vollen Umsetzung aus; der Bestand wird beim Start neu gemessen.

**Übernahme aus slice-660:** `split` und `kind` eines gemischten Auftrags der Fachdomäne `iam` (`SPEC-677` Nr. 1 d))
und die Bindung der Umsetzung an den Worker bleiben, wie slice-660 sie liefert, samt ihren Fällen. **Rest, den dieser
Slice hinzufügt:** `state` mit `ACTIVE` aus `RestartHold` und `RETAINED` aus `TargetPair.retainedHold` (`SPEC-988` Nr.
1), das Setzen von `RestartHold`, der Übergang nach `HELD` und Freigabe und Abfrage (Liefer-Punkte).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Einschränkungsprotokoll und sein Anwenden —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md). Das Setzen
  der Sperre in `SPEC-428` Nr. 3 d) baut dieser Slice; es hängt nicht am Einschränkungsprotokoll.
- Die Sperre der fachdomänenunabhängigen Provisionierung je Fachdomäne
  ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) und l)), der Vertrag
  `RestoreHold` mit `HoldState` und `HoldSplit` in `blf-provisioning-api`, sein Aufrufer, die Prüfung nach
  `SPEC-677` Nr. 2 f) im Worker von `blf-provisioning`, und die minimale Umsetzung von `RestoreHold` für `iam` mit
  `split` und `kind` —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), der vor diesem Slice in `done/`
  liegt. Die IAM-Provisionierung behält nach
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) die Sperre dieses
  Slice; er baut die Umsetzung von `RestoreHold` für `iam` in `open-iam-provisioning` zur vollen aus (Liefer-Punkt
  „Zurückhalten“).
- Die Sperre externer Freigaben
  ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f)) und die
  Bestätigung der Vertrauensstände
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c)) — andere
  Gegenstände in [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) und
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md).
- Die Transportabbildung von Abfrage und Freigabe über HTTP — die Referenzanwendung bindet die Ports in
  `wave-007-kompositionen`.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Wiederanlaufsperre setzen:** `RestartHold` in `iam_restart_hold` (`SPEC-988` Nr. 1 und Nr. 2), gesetzt in
      `SPEC-428` Nr. 3 d) einmal je `restoreId` und Mandant, auch bei gesperrtem Mandanten, ohne Ablage; entfernt im
      Löschlauf des Mandanten (`SPEC-301` Nr. 5 b)); Metrik `iam.provisioning.held` und Logeintrag (`SPEC-988` Nr. 6,
      `SPEC-990`, `SPEC-455`); Fälle „Boundary (Neustart ohne Restore)“ und „Boundary (Restore ohne Angabe)“, eine
      zweite Initialisierung mit derselben `restoreId`.
- [ ] **Zurückhalten:** `HELD` in `ProvisioningOrderState`, Abbildung auf `OrderState` der Bibliothek, Signaturstand;
      Ausbau der minimalen Umsetzung des Vertrags `RestoreHold` aus slice-660 in `open-iam-provisioning` nach
      `SPEC-674` Nr. 3 d), über die der Worker von `blf-provisioning` die Prüfung nach `SPEC-677` Nr. 2 f) führt:
      `state` mit `ACTIVE` aus `RestartHold` und `RETAINED` aus `TargetPair.retainedHold`; `split` (Entzüge nach
      `SPEC-137` Nr. 11 a), erlaubende Operationen nach `SPEC-988` Nr. 3) und `kind` eines gemischten Auftrags nach
      `SPEC-677` Nr. 1 d) übernimmt er aus slice-660. Der Versuch führt Entzüge aus und geht nach
      `HELD` bzw. bei beendeter Sperre nach `PENDING` (`SPEC-988` Nr. 4, `SPEC-119` Nr. 3), verbraucht keine
      Wiederholung und quarantäniert nicht; `HELD → DISCARDED` bei überholtem Auftrag, gelöschtem Quellobjekt und
      entferntem Ziel. Fälle
      in `make test` und im Vertrag des Testkits (`ProvisioningOrderContract`) zu „Boundary (offener Auftrag)“ und
      „Boundary (gemischter Auftrag und Felder)“, darunter gemischter Auftrag nach dem Restore: Entzug gesendet und
      verifiziert, erlaubender Teil `HELD`, gleichzeitiges Ende der Sperre und Compare-and-Set, `kind = EXTENDING`
      für einen gemischten Auftrag, `LC-E2E-017`
      (`SPEC-234`) in `make e2e-embedded`, solange das Makefile kein eigenes Target dafür führt, `SEC-528` (c).
      `LC-E2E-017` trägt zusätzlich den Tag zu
      [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a): Ein erlaubender Auftrag
      wartet nach dem Restore bis zur Freigabe, ein Entzug läuft sofort, beides im Ziel gelesen.
- [ ] **Freigabe und Abfrage:** `listHeld` und `releaseHeld` am `ProvisioningOrderPort` nach `SPEC-989` und `SPEC-483`,
      Aktionen in `SPEC-383` und der Policy (`SPEC-989` Nr. 4), entscheidende Handlung nach `SPEC-348` Nr. 1 und Nr. 8,
      die Ausnahme für die eigene Person mit `TargetPair.retainedHold` (`SPEC-988` Nr. 1, Nr. 4 und Nr. 5, `SPEC-989`
      Nr. 3 c) bis e), `SPEC-451` Nr. 7) für jeden nicht abgeschlossenen Auftrag der eigenen Person samt überholendem
      Auftrag und Folge zur Freigabe (`SPEC-988` Nr. 4 e)), Audit `PROVISIONING_HOLD_RELEASE` und
      `PROVISIONING_DECISION` (`SPEC-123`), Abfrage berechtigt und mandantengetrennt; Fälle zu „Boundary
      (Wiederanlaufsperre und Freigabe)“ und „Negative (Freigabe)“, `GOV-E2E-064` (`SPEC-317`) in `make e2e-embedded`,
      solange das Makefile kein eigenes Target dafür führt, `SEC-528` (d); nicht lesbarer Auftrag in `HELD` (NP-13).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Spec-Review und vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Zurückhalten entfernt, gemischter Auftrag ganz
      zurückgehalten, Prüfung f) als Abweisung vor dem Schreibaufruf (Entzug des gemischten Auftrags fehlt),
      Wiederholungszähler beim Zurückhalten erhöht, Freigabe ohne Prüfung der Systemrolle, Ausnahme für die eigene
      Person entfernt, Mandantenfilter der Abfrage entfernt; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] **E2E-Szenarien:** `POL-E2E-003` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht. Das gilt allein, wenn dieser Slice den `SystemRoleProvider` als erster von
      [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md),
      [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) und
      [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) in die Basiskomposition einbindet;
      sonst entfällt die Zeile mit Verweis auf den ersten.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen nach
      **Berührte Spec-Stellen** bekommen ein Spec-Review nach
      [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor dem Code; unabhängige Verifikation belegt die
      DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: Die Festlegungen liegen (**Berührte Spec-Stellen**,
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md)); erst das Spec-Review,
dann
Matrix und Satztabelle hier, dann Code. Streicht oder ergänzt der Lauf Zeilen der Tabelle, ist das eine Planänderung
vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/ProvisioningOrders.kt` | update | `HELD`, `listHeld`, `releaseHeld` und ihre Typen (`SPEC-988`, `SPEC-989`) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt` | update | Abbildung von `HELD` der Bibliothek auf `ProvisioningOrderState` (Stand nach slice-660) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/IamRestoreHold.kt` | update | Ausbau der minimalen Umsetzung aus slice-660: `state` aus `RestartHold` und `TargetPair.retainedHold` (`SPEC-674` Nr. 3 d), `SPEC-988` Nr. 1 und Nr. 4) |
| Initialisierungsteilnehmer von `open-iam-provisioning` | update | `RestartHold` setzen (`SPEC-428` Nr. 3 d)) |
| `blf/adapters/driven/blf-persistence-postgresql/` (neutrales Schema, DDL) | update | `iam_restart_hold`, Feld `held` des Auftrags (`SPEC-451` Nr. 7) |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | update | Vertragsfälle des Zustands |
| Testdateien in `open-iam-provisioning` und `open-iam-testing` | neu / update | Kriterien in **Bezug** |
| `iam/ports/open-iam-api/src/test/java/…/JavaCallersTest.java` (`JAV-01`) | update | Java-Aufruf neuer Operationen |
| `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep.kt`) | update | `provisioning.order.release-held` in `RESERVED` (`SPEC-383`, Kennzeichen `S`) |
| `referenzanwendung/src/main/` (`Basiskomposition.kt`) | update | `SystemRoleProvider` mit zwei Personen je Mandant, falls ihn [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) oder [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md) noch nicht gebaut hat |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (die Matrix mit Fällen steht vor dem ersten Code-Commit hier):**

| Achse | Stände |
|---|---|
| Initialisierung | mit Restore-Angabe · ohne (Neustart) · Restore ohne Angabe |
| Herkunft des Auftrags | offen im Sicherungsstand · entstanden bis zur Freigabe · nach der Freigabe |
| Operationen | allein einschränkend · allein erlaubend · gemischt · allein andere Attribute · Feld mit abgeleiteter Anmeldung |
| Freigebender | Security Officer · ohne Systemrolle · ohne Erlaubnis der Policy · Person des Auftrags |
| Gegenstand | Identität, Mandant, Ziel vorhanden · gelöscht bzw. entfernt |
| Zeile des Auftrags | lesbar · nicht lesbar |
| Ablage | erreichbar · nicht erreichbar (Sperre gilt auch ohne Ablage) |
| Sperre beim Compare-and-Set | aktiv · zwischen Lesen und Schreiben beendet |

Paare mit Rangfolge: gemischter Auftrag × Zurückhalten (Entzug zuerst); Freigebender × Person des Auftrags (bleibt
zurückgehalten); Initialisierung × Herkunft.

**Nicht lesbarer Auftrag** (`PRV-CT-229` (11)), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md):

| Zelle | Aufbau | Erwartung | Rote Mutation | Träger, Stufe |
|---|---|---|---|---|
| NP-13 | `PRV-CT-229` (11): Freigabe nach Restore, Zeile zur eigenen und zu einer anderen Person, Dienstidentität ohne lesbare Person | übrige laufen; eigene bleibt `HELD`, `retainedHold` am Paar; der jüngere entzieht und wartet mit dem Recht bis zur Freigabe durch eine andere Person; nach der Heilung ist `held` der freigegebenen leer | a) Freigabe scheitert ganz; b) kein `retainedHold`; c) Dienstidentität gilt als fremd; d) Entzug wartet mit; e) `held` bleibt nach der Heilung stehen | 535 |

Messbefehl für den Bestand: `grep -n 'enum class'
iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/ProvisioningOrders.kt
iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-005-iam` ist eröffnet (`ls docs/plan/planning/wave-005-*.md` hat
einen Treffer auf `main`), und
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) steht auf `Accepted`
(ADR-Index), und [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegt in
`done/`, ebenso
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe).
Kein Slice in `in-progress/` nennt in seiner §3 `open-iam-provisioning` oder `blf-provisioning` (`grep -l
'open-iam-provisioning\|blf-provisioning' docs/plan/planning/in-progress/slice-*.md` ohne Treffer).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Erkennung nach `SPEC-988` Nr. 3 verlangt eine Änderung am
  Connector-Vertrag nach
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), die jeder Connector umsetzen muss; dann trägt
  ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Das Verwerfen nach `SPEC-119` Nr. 3 braucht eine Zusage, die das Lastenheft nicht
  trägt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) legt den Vertrag `RestoreHold` in
  der Bibliothek an, slice-839 und slice-840 Zustandsmaschine und Worker, slice-674 die Prüfung dazu,
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) bindet `iam` daran; weichen Form oder Pfade
  dort vom Stand nach `SPEC-674` Nr. 3 d) und von dieser §3 ab, zieht der Planner §3 vor dem Übergang nach `next/` nach.
- Ob ein Connector ein Feld als erlaubend erkennt, hängt an der Abbildung je Ziel; ein falsch eingestuftes Feld öffnet
  eine Anmeldung vor der Freigabe. Träger der Einstufung ist die Abbildung (`SPEC-988` Nr. 3 und Nr. 7); ein nicht als
  Feld geführtes Attribut bleibt eine hingenommene Grenze
  ([ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md), `THR-508`).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, `open-iam-api`, `open-iam-provisioning`, die Persistenz und `open-iam-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/praezisierung-laesst-lesart-offen` (offen, zwei Belege) — N-1 und N-2 sind diese Klasse,
`SPEC-988` Nr. 4 und `SPEC-119` Nr. 3 schließen sie; `BEO-ALL/eingabepruefung-vor-berechtigung` (offen, zwei Belege) —
die Matrix der
Abfrage führt das Paar Recht × Eingabe; `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (verkörpert) —
Festlegungen vor dem Code. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
