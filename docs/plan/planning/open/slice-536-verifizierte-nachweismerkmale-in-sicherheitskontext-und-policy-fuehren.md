# Slice slice-536: Verifizierte Nachweismerkmale in Sicherheitskontext und Policy führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) d),
e) und g), „Boundary“ (Bearer-Kennzeichnung, Migration der OIDC-Zuordnungen) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) (Sicherheitskontext mit den
verifizierten Merkmalen) · [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
a) (Vertrauensdomäne) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Kern ohne Netzwerkdienst) · [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 3. (Bedingungen
über die Merkmale) · [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) (öffentliche
Verträge der Authentisierung) · [LH-RB-07](../../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-547` (Feld `proof` in `SecurityContext` und `Call`, Pfade der Bedingungen,
`POL-CT-21` bis `POL-CT-23`) · `SPEC-548` (Namensräume je Profil, Migration ohne Umschreiben, mehrere Nachweise eines
Aufrufs) · `SPEC-042` · `SPEC-092` · `SPEC-091` Nr. 6 (`proof` des OIDC-Profils) · `SPEC-382` Nr. 1 d) · `SPEC-384`
Nr. 2 d) · `SPEC-532` (Signaturstand) · `ARC-115`, `ARC-082`; `SEC-128` und `PROOF_CONFLICT` (`SPEC-548` Nr. 4)
brauchen den Prüfweg und gehören zu slice-537. Die Spezifikation legt alles
fest, was dieser Slice baut; er ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der providerneutrale Sicherheitskontext und der `Call` des Policy-Ports tragen Nachweisprofil, Aussteller bzw.
Vertrauensdomäne, Prüfzeitpunkt, Gültigkeitsgrenze und die nachgewiesenen Bindungs- und Assurance-Merkmale, ein
Bearer-Nachweis bleibt als solcher gekennzeichnet, und das Berechtigungsmodell lässt Bedingungen über diese Merkmale zu,
nach `SPEC-547` und `SPEC-548`.

**Herkunft:** Lastenheft 0.103.0, angenommener Antrag [CR — Providerneutrale kryptografische
Identitätsnachweise](../../cr/CR-kryptografische-identitaetsnachweise.md). Der Antrag ist in drei Slices geschnitten:
dieser trägt den Kontext, [slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md) die
drei weiteren Profile, [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) Vertrauensanker,
Widerruf und Notfallentzug. Grund: Der Kontext ändert Ports in `blf-api` und die Modellauswertung in `blf-policy`, die
Profile sind eigene Adapter.

Bestand am Basis-Commit `6fbf9d408`: `SecurityContext` in `Context.kt` und `Call` in `Authorization.kt` (`blf-api`)
haben keine dieser Felder; `ModelEvaluation.kt` (Zeile 213, `read`) und `ModelPackageReader.kt` (Zeile 331) kennen als
Quellen nur `call.*` und `principal.*` und weisen ein Merkmal als Quelle ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Profile X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID — Folge-Slice
  [slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md) nach `SPEC-549` bis `SPEC-553`.
- Vertrauensanker, Widerruf, Rotation, Notfallentzug und die Bestätigung nach einem Restore
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf)) —
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md).
- Die Validierung des OIDC-Access-Tokens selbst — [slice-511](slice-511-providerneutrale-authentisierung-bauen.md);
  dieser Slice legt fest, welche Merkmale das Profil OIDC in den Kontext schreibt. Liegt slice-511 beim Start schon in
  `done/`, zieht dieser Slice `blf-security-oidc` nach (§3); sonst schreibt slice-511 sie.
- Die Nachweise je Release ([LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise)) —
  [slice-542](slice-542-release-nachweise-der-identitaetsnachweise-und-der-dynamischen-policy.md).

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

- [ ] **Sicherheitskontext und `Call`:** `ProofAttributes` und `AttestationAttributes` nach `SPEC-547` Nr. 1 in
      `Context.kt` und `Authorization.kt`, darunter `entryId` und `trustRefs`, Signaturstand, Übergabe in den
      Autorisierungsschritt, Namensraum des OIDC-Profils nach `SPEC-548` Nr. 1 und Nr. 2 ohne Umschreiben der
      Zuordnungen; Fälle in `make test` und in den Vertragsfällen des Policy-Ports (`make contract-test`).
- [ ] **Merkmale als Quellen von Bedingungen:** `ModelPackageReader` nimmt die Pfade nach `SPEC-547` Nr. 2 an und weist
      einen anderen unter `call.proof` mit `RULE_PACKAGE_REJECTED` ab, `ModelEvaluation` liest sie, eine Bedingung über
      ein fehlendes Merkmal ist nicht erfüllt; `PolicyTestCase.call` nimmt `proof` an; `POL-CT-21` bis `POL-CT-23` und
      Fälle zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 3. und
      [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und jeden Satz der zitierten Kriterien
      und der berührten Stellen der Spezifikation mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Bearer-Kennzeichnung entfernt, nicht belegtes Merkmal als
      belegt gesetzt, fehlendes Merkmal in einer Bedingung als wahr gelesen, Vertrauensdomäne beim Vergleich ignoriert;
      je mit dem Fall, der rot wird, in §3.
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
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); `SPEC-547` und `SPEC-548`
      haben vor dem Code ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md);
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: Spec-Review der berührten Festlegungen, dann Matrix und Satztabelle hier, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Context.kt` | update | Felder des `SecurityContext` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Authorization.kt` | update | Felder des `Call` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelEvaluation.kt` | update | Merkmale lesen |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPackageReader.kt` | update | Merkmale als Quelle annehmen |
| `blf/core/blf-security/` (Bildung des Kontexts) | update | Felder befüllen |
| `blf/adapters/driving/blf-security-oidc/` | update, wenn [slice-511](slice-511-providerneutrale-authentisierung-bauen.md) beim Start in `done/` liegt | Merkmale des Profils OIDC, Bearer-Kennzeichnung |
| `blf/testing/blf-testing/` (Vertrag des Policy-Ports) | update | Vertragsfälle mit Merkmalen |
| Testdateien in `blf-policy`, `blf-security`, `blf-testing` | neu / update | Kriterien in **Bezug** |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Nachweisprofil | OIDC (Bearer) · X.509 mit mTLS · X.509-SVID · JWT-SVID |
| Merkmal | belegt · nicht belegt · abgelaufen (Gültigkeitsgrenze) |
| Vertrauensdomäne | dem Mandanten zugeordnet · fremd |
| Bedingung im Modell | über ein Merkmal · ohne |

Paare mit Rangfolge: nicht belegtes Merkmal × Bedingung (keine Erlaubnis); fremde Vertrauensdomäne × Mandant (Abweisung
vor jeder Bedingung).

Messbefehl für den Bestand: `grep -n '"call\.\|"principal\.'
blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelEvaluation.kt
blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPackageReader.kt`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-016-fachdomaenenunabhaengiges-blf` ist eröffnet (ihre Welle-Datei
liegt flach unter `docs/plan/planning/` auf `main`), [wave-004-kern](../wave-004-kern.md) liegt in `done/`
(mit vollständigen Closure-Belegen), und kein Slice in `in-progress/` nennt in seiner §3 `Context.kt`
oder `ModelEvaluation.kt` (`grep -l 'Context.kt\|ModelEvaluation.kt' docs/plan/planning/in-progress/*.md` ohne Treffer).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Kontext verlangt eine Änderung an mehr als einem Driving
  Adapter; dann trägt ein eigener Slice diesen Teil.
- `in-progress` → `open` (blockiert): Eine Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; ein Antrag
  nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und
  ist nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Neue Felder in `SecurityContext` und `Call` ändern öffentliche Ports nach M2; jeder Adapter und jedes Double, das sie
  baut, zieht mit. Der Signaturstand zeigt jede Änderung;
  [slice-511](slice-511-providerneutrale-authentisierung-bauen.md) baut auf den neuen Feldern.
- Die Merkmale können über Bedingungen eine Erlaubnis tragen, die ein Angreifer mit einem schwächeren Profil zu
  erreichen versucht; Festlegung c) und die Mutation „fehlendes Merkmal als wahr“ halten das fail-closed.

- Bei der Eröffnung erneut gesichtet: `BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (zwei Belege).
  Die Satztabelle/Matrix der Nachweismerkmale ist am tatsächlichen vollständigen Merkmalbestand zu prüfen.
- `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (zwei Belege): Der Vertrags- und Signaturabgleich
  für die veränderten öffentlichen Typen erfasst auch die vom Compiler erzeugten öffentlichen Methoden
  und die tatsächlich betroffenen Aufrufer.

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
Module `blf-api`, `blf-policy`, `blf-security`, `blf-testing` und, wenn slice-511 in `done/` liegt, `blf-security-oidc`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (verkörpert) — keine ADR wird abgelöst;
`BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (offen, zwei Belege) — die Satztabelle führt jedes Merkmal aus
[LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e);
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (verkörpert) — die Festlegungen stehen vor dem Code.
Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
