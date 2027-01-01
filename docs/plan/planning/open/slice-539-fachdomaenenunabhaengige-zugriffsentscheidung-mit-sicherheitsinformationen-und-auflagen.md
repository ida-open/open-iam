# Slice slice-539: Fachdomänenunabhängige Zugriffsentscheidung mit Sicherheitsinformationen und Auflagen bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-58](../../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) a) bis g),
Happy, Boundary, Negative ·
[LH-FA-59](../../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen)
a) bis e), Happy, Boundary, Negative · Folgeänderungen aus Lastenheft 0.104.0:
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
(Simulation keine ausführbare Erlaubnis),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Freigabe gilt für
Policies, Kontextbedingungen und Auflagen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) (generische
Verträge), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md);
[ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md),
[ADR-0178](../../adr/0178-typartefakt-der-stellvertretungen.md)

**Berührte Spec-Stellen:** `SPEC-382` (Policy-Port) · `SPEC-384` (Berechtigungsmodell, Quellen von Bedingungen) ·
[`LH-FA-58.a`](../../../../spec/specification.md#lh-fa-58a--fachdomänenunabhängige-zugriffsentscheidung),
[`LH-FA-59.a`](../../../../spec/specification.md#lh-fa-59a--sicherheitsinformationen-und-auflagen), `SPEC-646` bis
`SPEC-651`, `SPEC-656` bis `SPEC-659`, `SPEC-661` bis `SPEC-665`, `SPEC-673`, `SPEC-027` (`decisionModel`) ·
Typ der Stellvertretungen: `SPEC-253` Nr. 1 und Nr. 10 bis Nr. 12, `SPEC-107`, `SPEC-279` Nr. 2,
`E2E-066` (`SPEC-085`) · `ARC-063`, `ARC-215` bis `ARC-217`, `ARC-220`, `ARC-221`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine JVM-Anwendung ohne IAM-Abhängigkeit bewertet eigene Subjekt-, Ressourcen- und Aktionstypen deklarativ,
erhält eine Entscheidung mit Kennung, Policy-Version, Gültigkeitsgrenze und Auflagen und bezieht
Sicherheitsinformationen mit Herkunft und Gültigkeit ein, ohne dass fehlende, veraltete oder widersprüchliche
Informationen eine Erlaubnis tragen; ADR und Verträge stehen in
[ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) und den berührten Spec-Stellen.

**Herkunft:** Lastenheft 0.104.0 und 0.105.1, angenommener Antrag [CR — Fachdomänenunabhängige dynamische
Policy-Entscheidungen](../../cr/CR-dynamische-blf-policy.md). Der Antrag ist in zwei Slices geschnitten: dieser trägt
die Entscheidung, die Sicherheitsinformationen und die Auflagen
([LH-FA-58](../../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
[LH-FA-59](../../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen)),
[slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) die Trust-Infrastruktur, die
Neubewertung und die Schutzoperation
([LH-FA-60](../../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur),
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)). Die ADR dieses Slice
gilt für beide.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `AccessDecisionPort`, `EnforcementPort` und `EnforcementPointNotifier` mit ihren Typen und Fehlercodes und der
  Einstieg
  `access-decision` —
  [slice-828](../in-progress/slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md).
  Hier laufen seine Fälle mit `blf-decision` an der Stelle der Gegenseite, dazu die dort
  ausgelassenen Teile von `DEC-CT-08` und `DEC-CT-09` und die Ergebnisse und Ausnahmen nach `SPEC-647` Nr. 6.
- Register der Quellen, Signale und Entscheidungen, Neubewertung, Invalidierung, Enforcement Points, Sperre externer
  Freigaben nach einem Restore und Schutzoperation —
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md). Dieser Slice nimmt
  Sicherheitsinformationen über einen Port entgegen, den
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) mit der Trust-Infrastruktur
  füllt; hier speist ihn ein Testdouble.
- Die IAM-spezifische Autorisierung bleibt, wie sie ist
  ([LH-FA-58](../../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) a)); die
  ausgelieferte Policy der Referenzanwendung tragen
  [slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) und
  [slice-769](slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md).
- Merkmale der Identitätsnachweise als Quellen —
  [slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md).
- Zielwerte für Latenz, Gültigkeit und Uhrabweichung — setzt nach
  [LH-QA-43](../../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) eine Änderung des Lastenhefts;
  die Messung je Release trägt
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

Die Festlegungen stehen vor diesem Slice:
[ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) (Modul `blf-decision`,
Fitness Functions `ARCH-NEG-36` und `ARCH-NEG-37`),
[`LH-FA-58.a`](../../../../spec/specification.md#lh-fa-58a--fachdomänenunabhängige-zugriffsentscheidung),
[`LH-FA-59.a`](../../../../spec/specification.md#lh-fa-59a--sicherheitsinformationen-und-auflagen), `SPEC-646` bis
`SPEC-651`, `SPEC-656` bis `SPEC-659` mit Fehlercodes in `SPEC-658` und Defaults `SPEC-661` bis `SPEC-665` und
`SPEC-673`, Sicht `ARC-215` bis `ARC-217`.

- [ ] **Generische Entscheidung:** Auswertung ohne IAM-Fachtypen, Bindung an Mandant, Aufrufer und Subjekt, Simulation
      ohne ausführbare Erlaubnis, Verbote und Auswertungsgrenzen ohne Freigabe, historische Entscheidung mit gelöschter
      Evidenz; Fälle zu den Kriterien von
      [LH-FA-58](../../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) und eine
      Komposition ohne IAM-Abhängigkeit im Test.
- [ ] **Sicherheitsinformationen und Auflagen:** Annahme über den Port mit Prüfung von Herkunft, Zeitbasis, Wiederholung
      und Bindung, getrennte Ausgänge für fehlend, veraltet, nicht vertrauenswürdig, widersprüchlich und nicht
      verfügbar, Auflagen als Teil der Entscheidung; Fälle zu den Kriterien von
      [LH-FA-59](../../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen).
- [ ] **Typ der Stellvertretungen** ([ADR-0178](../../adr/0178-typartefakt-der-stellvertretungen.md)): Das
      Artefakt `blf-decision-types` mit dem verwalteten Typ `decision_delegation`, von `blf-decision` verlangt; die
      Zellen D-1 bis D-4 in §3 bestehen.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Simulation als Erlaubnis zurückgegeben, veraltete
      Information als gültig gelesen, Auflage aus der Entscheidung entfernt, Verbot ignoriert, Mandantenbindung der
      Anfrage entfernt; je mit dem Fall, der rot wird, in §3.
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
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen (`SPEC-646`
      bis `SPEC-660`) bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst das Spec-Review der Festlegungen, dann Matrix und Satztabelle hier, dann Code. Das Modul ist
`blf-decision` nach [ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/` (Verträge der Auswertung und der Sicherheitsinformationen, die Verträge der Komposition; die der Entscheidung und der Auflagen liegen aus slice-828 vor) | neu | öffentliche Verträge nach [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `blf/core/blf-decision/` | neu | Auswertung ohne IAM-Fachtypen (`SPEC-646`) |
| `blf/types/blf-decision-types/` | neu | Typmodul `decision_delegation`, Paket `io.github.pt9912.openiam.blf.decision.types`, allein auf `blf-api` (`SPEC-646` Nr. 1 e)), mit Beschreibungen nach `SPEC-253` Nr. 13 und dem Test des Typartefakts; Ort neben `blf/core/`, wie `iam/types/`, weil a-check die Regeln der Typmodule je Pfad anwendet |
| `blf/core/blf-catalog/`, `TypeRules.kt` | update | `decision_delegation` in der Liste zu `@Managed` (`SPEC-253` Nr. 12 d)); dass `blf-decision` den Typ verlangt (`SPEC-253` Nr. 11), meldet das Modul bei der Initialisierung |
| `blf/bom/`, `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` | update | BOM führt beide neuen JARs (`SPEC-060`); Untergrenze je neuem Modul |
| `.a-check.yml`, `blf/testing/blf-testing/build.gradle.kts` samt Lauf `TypeModule*Test` | update | Schicht, Allowlist, Importliste und Sperrliste der Typmodule (`SPEC-076` d)) auch für `blf/types/`; Sollform der Projekte. Die Eigenschaft `openiam.typeModules.directory` nennt heute allein `iam/types`; der Lauf liest danach beide Verzeichnisse |
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts` und a-check-Regeln | update | neue Module und ihre Grenzen, `ARCH-NEG-36` und `ARCH-NEG-37` ([LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)) |
| `blf/testing/blf-testing/` | update | Vertragsfälle und Double der Sicherheitsinformationen |
| Testdateien des neuen Moduls | neu | Kriterien in **Bezug** |
| `docs/user/regelpakete.md` | update | `decision_delegation` in der Aufzählung der verwalteten Typen, für die eine `REJECT`-Regel unzulässig ist (`SPEC-253` Nr. 10 d)) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Bau-Zellen zum Typ der Stellvertretungen** ([ADR-0178](../../adr/0178-typartefakt-der-stellvertretungen.md),
`SPEC-646` Nr. 1 e)):

| Zelle | Fall | Erwartung | Rote Mutation | Lauf |
|---|---|---|---|---|
| D-1 | `E2E-066` (a): Installation mit `blf-decision` und `blf-decision-types` | `READY` | `decision_delegation` fehlt in der Liste der verwalteten Typen | `make e2e-embedded` |
| D-2 | `E2E-066` (b): Anlegen, Ändern und Löschen über den Objektport; Anlegen über `DecisionAdminPort.delegate` | je `MANAGED_TYPE_WRITE_REJECTED` ohne Mutation; `delegate` gelingt | Der Typ trägt kein `@Managed`; rot auch im Test des Typartefakts, der die Kennzeichnung und genau die Attribute nach `SPEC-648` Nr. 1 e) hält | `make e2e-embedded`, `make test` |
| D-3 | `E2E-066` (c): dieselbe Installation ohne `blf-decision-types` | `TYPE_REGISTRATION_INVALID` mit `decision_delegation` in `parameter` | `blf-decision` verlangt den Typ nicht | `make e2e-embedded` |
| D-4 | Build-Dateien: `blf-decision-types` nennt allein `blf-api`; `blf-decision` nennt `blf-decision-types` nicht | kein Befund | Die Build-Datei von `blf-decision-types` nennt `blf-model`; die von `blf-decision` nennt `blf-decision-types` | `make architecture-check` |

**Zellen zu den Grenzen der Auswertung** (D-5: `SPEC-648` Nr. 7 e), `SPEC-388` Nr. 1 d); D-6: `SPEC-043` e) (3)), aus
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md):

| Zelle | Fall | Erwartung | Rote Mutation | Lauf |
|---|---|---|---|---|
| D-5 | Vorschau berechneter Werte endet mit `TimedOut` | `POLICY_UNAVAILABLE`, die Änderung entsteht nicht | das Zeitende gilt als „kein Vorteil“ | `make test` |
| D-6 | `maxDepth` gesenkt; Entscheidungsmodell mit einem Ausdruck über dem eingestellten Wert, höchstens Tiefe 32; Gegenprobe Tiefe 33 | übergeben, geladen und ausgewertet; die Gegenprobe weist die Übergabe ab | Übergabe oder Auswertung nimmt den eingestellten Wert | `make test` |

**Verteilter Lauf:** `E2E-066` gilt nach `SPEC-085` in beiden Läufen. D-1 bis D-3 tragen den der Basiskomposition. Den
der weiteren Komposition mit `make e2e-distributed` übernimmt
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), der dieses Target erst baut. Liegt
er vor diesem Slice in `done/`, fährt dieser Slice D-1 bis D-3 auch dort, mit denselben Mutationen.

`E2E-060` bleibt grün: Ein Typmodul der Anwendung mit `@Managed` wird weiter abgewiesen. Pflicht-Ports nach `SPEC-646`
Nr. 1 c), die erst [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) füllt, bindet
der Fall als Double.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Regelergebnis | Erlaubnis · Verbot · keine Regel · nicht auswertbar · Grenze überschritten |
| Information | gültig · fehlend · veraltet · nicht vertrauenswürdig · widersprüchlich · nicht verfügbar |
| Entscheidungsart | intern · extern (Glossar „Externe Entscheidung“) |
| Anfrage | eigener Mandant · fremder Mandant · Stellvertretung autorisiert · nicht autorisiert · Simulation |
| Auflage | keine · Voraussetzung · fortlaufend · nachgelagert |

Paare mit Rangfolge: Verbot × Erlaubnis (Verbot gewinnt); Information × Entscheidungsart (veraltet trägt extern nichts);
Simulation × Ergebnis (nie ausführbar).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-016-fachdomaenenunabhaengiges-blf` ist eröffnet (ihre Welle-Datei
liegt flach unter `docs/plan/planning/` auf `main`),
[slice-828](../in-progress/slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md) liegt
in `done/`, und
kein Slice in `in-progress/` nennt in seiner §3 ein Modul unter
`blf/core/blf-policy/` (`grep -l 'blf-policy' docs/plan/planning/in-progress/*.md` ohne Treffer).
Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert, und keiner ändert `.a-check.yml`.

Der eigenständige Harness-Träger
[slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md)
liegt ebenfalls in `done/` (erfüllt);
seine belegte, verkörperte Aufrufstellen-/Ausgangsregel gilt beim Plan-/Review-Abgleich dieses Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Review von
  [ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) verlangt die generische Auswertung
  als Umbau von `blf-policy` statt als neues Modul; dann trägt ein eigener Slice den Umbau, und dieser baut darauf.
- `in-progress` → `open` (blockiert): Eine Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; ein Antrag
  nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und
  ist nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, [ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) steht
auf `Accepted`, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert Spec-Review, Code-Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Die Nachschau des Annahme-Reviews lässt L2 teilweise offen: Ob „explizite Mandantenbindungen“ globaler Quellen
  ([LH-FA-60](../../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a)) alle Mandanten ausdrücklich
  nennen müssen; festgelegt in `SPEC-649` Nr. 1 a) als eigene Bindung je Mandant (Lesart, dem Operator vorgelegt),
  gebaut in [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md).
- Die generische Auswertung kann die interne Semantik nach
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f) still ändern; die Matrix führt das Paar
  Information × Entscheidungsart, und die bestehenden Vertragsfälle des Policy-Ports laufen unverändert mit.

- `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (zwei Belege): Die bestehenden öffentlichen
  Policy-Verträge und die tatsächlichen veröffentlichten Formen bleiben im Abgleich der API erhalten.
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`: Die vorgesehenen regulären Policy-/Portfälle
  beobachten die geschuldeten Fehlerfolgen über die wirklichen Aufrufgrenzen, einschließlich der Quelle von
  Sicherheitsinformationen.
  Der eigenständige Harness-Träger 574 schließt die übergreifende Beobachtung vor dem Start dieses Slice.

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
Spezifikation, zwei ADRs, `blf-api`, je ein neues Modul unter `blf/core/` und `blf/types/`, `blf-catalog` und
`blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (verkörpert) — die ADR steht vor dem Code;
`BEO-ALL/fake-eines-ports-ohne-vertragslauf` (verkörpert) — das Double der Sicherheitsinformationen läuft gegen den
Vertrag. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
