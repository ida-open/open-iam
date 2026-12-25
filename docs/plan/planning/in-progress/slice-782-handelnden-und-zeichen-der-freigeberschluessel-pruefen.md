# Slice slice-782: Handelnden und Zeichen der Freigeberschlüssel prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) —
[slice-743](../open/slice-743-freigabeschluessel-der-installation-uebernehmen.md) baut darauf auf und liegt vor der
Closure der
Welle in `done/`.

**Bezug:**
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1, Nr. 3 und Nr. 5 · `SEC-36` · `SPEC-128` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-782.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Angabe `changedBy`, die keinen handelnden Principal nennt, steht nicht mehr als Handelnder im Audit der
Freigeberschlüssel, und eine Liste mit Zeichen, die ein Audit-Ereignis nicht führen kann, wird abgewiesen, statt die
Aktivierungen zu sperren.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-446-plan-review.md), F-1): aus
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md); die
Nummern 11 und
12 behalten hier ihre Zahl.

- Nr. 11, **Handelnder der Freigeberschlüssel:** `TenantAllowlist` liest `changedBy` mit `ActingPrincipal.of`; eine
  Angabe, die keinen Principal nennt, gilt als nicht mitgegeben.
  **Festgelegt** in `SPEC-336` Nr. 1 (2026-12-24): Dann ist `actor` der Systemakteur, und das Log meldet die Angabe
  mit `WARN`. Die Zelle Nr. 11 steht in §3.
- Nr. 12, **Zeichen in Freigeberschlüsseln:** `ApprovalKeys.validAllowlist` weist `keyId` und `principal` mit Zeichen
  ab, die ein Audit-Ereignis bzw. ein Principal nicht führen kann, bevor die Übernahme etwas erfasst.
  **Festgelegt** in `SPEC-336` Nr. 1 und `SEC-36` (2026-12-24): Eine solche Liste ist `ALLOWLIST_INVALID`. Die Zelle
  Nr. 12 steht in §3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Übergabe der Freigeberschlüssel der Installation — `TenantAllowlist` nimmt sie heute nicht an
  (`PORT_NOT_CONFIGURED`); [slice-743](../open/slice-743-freigabeschluessel-der-installation-uebernehmen.md) baut sie.
- Keine der Nummern 1 bis 10 zu den Fällen von `blf-testing` —
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md).
- Keine Änderung der Spezifikation — beide Festlegungen stehen in `SPEC-336` Nr. 1.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Handelnder** (Nr. 11): `actor` im `ALLOWLIST_CHANGE` ist der übergebene Principal oder, wenn die Angabe keinen
      nennt, der Systemakteur; dann steht genau ein `WARN` je Übergabe im Log. — Unit und Vertrag belegt; der Fall an
      PostgreSQL läuft erst mit `make e2e-embedded`, siehe §7.
- [x] **Zeichen** (Nr. 12): Eine Liste, deren `keyId` oder `principal` ein Audit-Ereignis nicht führen kann, endet mit
      `ALLOWLIST_INVALID`, und Aktivierungen bleiben möglich.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Slice ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      `make e2e-embedded` und `make keycloak-e2e-embedded` je einmal und nacheinander auf dem Stand für `main`; §7 nennt
      je Target Exit und Commit ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün. — Exit 0 auf `50482f7a6`, gemeinsam mit slice-434; auf `main` steht er aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ApprovalKeys.kt` in `blf-catalog` | update | Nr. 12: `validAllowlist` prüft die Zeichen von `keyId` und `principal` |
| `TenantAllowlist.kt` in `blf-catalog` | update | Nr. 11: Meldung mit `FrameworkLog` wie in `AdoptOperatorBindings`, einmal je Übergabe vor dem ersten Versuch; keine neue Verdrahtung |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistInputTest.kt`) | neu | Nr. 11 und Nr. 12: Einheitsfälle; `TenantAllowlistTest.kt` hat schon über 700 Zeilen |
| `blf/core/blf-catalog/src/test/` (`CatalogFixture.kt`) | update | Nr. 12: Das Audit des Aufbaus weist wie `ChainedAuditWriter` ein Ereignis ab, das `AuditJson.requireAppendable` nicht zulässt |
| `blf/testing/blf-testing/` (`MemoryAllowlist.kt`, `DrivingDefect.kt`, `DrivingViolationTest.kt`, `AllowlistScenarios.kt`) | update | Nr. 11: Regel im Double, je Mutation der Vertragszellen eine Verletzung; `ALW-SC-05` und `ALW-SC-06` je für Mandant und Installation; Nr. 12: Zeichenprüfung im Double mit je einer Verletzung für `keyId` und `principal` |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest.kt`) | update | Eine ungültige Liste hebt die Sperre nach einer gescheiterten Übernahme nicht auf (V-2 der Verifikation) |
| `referenzanwendung/src/durchstich/` (`TenantAllowlistPostgresTest.kt`) | update | Nr. 11: neuer Fall zur Übernahme mit dem Systemakteur und Aktivierung an PostgreSQL; der Fall zum ungültigen Auditwert behält Namen und Zusage und löst ihn mit einer Version über 2^53 − 1 aus (V-1) |
| `blf/testing/blf-testing/src/test/` (`TenantAllowlistCatalogTest.kt`) | update | Nr. 11: Der Fall zur nicht erfassbaren Abweisung löst den Ausfall am Ausgang `REJECTED` aus; ein Surrogat in `changedBy` steht nicht mehr im Ereignis |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Allowlist.kt` | update | Nr. 11: KDoc; der Signaturstand ändert sich nicht |
| `docs/user/autorisierung-einrichten.md` | update | Nr. 11: wann statt der Person „System“ im Audit steht und dass das Log es meldet; Nr. 12: Ursachen von `ALLOWLIST_INVALID` |
| `blf/domain/blf-model/src/main/` (`ActingPrincipal.kt`), `blf/testing/blf-model-tests/` (`ActingPrincipalTest.kt`) | update | Nr. 12: Die Zeichenregel eines Principals (`SPEC-382` Nr. 4) steht einmal in `ActingPrincipal`; `of` und die Listenprüfung lesen sie |
| `harness/sensors/test.md`, `harness/sensors/contract-test.md`, `docs/developer/bauen-und-testen.md` | update | Was die neuen Fälle prüfen |
| `blf/domain/blf-model/src/main/` (`AuditJson.kt`) | update | Nr. 12: `isIJsonText` ist öffentlich; `blf-catalog` und das Double prüfen damit `keyId` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |

**Matrix zu Nr. 11:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Nr. 11 | `changedBy` wie in P9 von [slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md); jeweils (a) geänderte gültige Liste, (b) ungültige Liste (doppelte `keyId`), (c) unveränderte Liste; dazu (d) wie (a), der erste Versuch endet mit einem Konflikt; (e) wie (a), der Mandant ist `SUSPENDED`; (f) wie (a), das Ereignis lässt sich nicht erfassen | (a) übernommen, genau ein `ALLOWLIST_CHANGE` mit `EXECUTED`, danach sperrt die Instanz keine Aktivierung; (b) `ALLOWLIST_INVALID`, genau eines mit `REJECTED`, Stand unverändert; (c) kein Ereignis; (d) wie (a), genau ein `WARN`; (e) `TENANT_SUSPENDED`, (f) `PERSISTENCE_UNAVAILABLE`, je ohne Ereignis und mit genau einem `WARN`, wenn die Angabe keinen Principal nennt. `actor` ist der übergebene Principal, wenn die Angabe einen nennt, sonst `{ system, allowlist }`. `WARN` wie in P9 | Unit (Mandant); `{ system, provisioning-worker }` und U in (a) und (b) auch Vertrag, ohne Log, für den Mandanten und, wo der Aufbau sie anbietet, die Installation | wie P9, auch „`WARN` je Versuch“, dazu: die Angabe macht die Liste ungültig |

Den Eintrag schreibt derselbe Weg wie in
[slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md);
`operation` ist `applyAllowlist`.

Ergänzt beim Bau: (g) wie (a), vor der Initialisierung: `NOT_INITIALIZED`, kein Ereignis, `WARN` wie in (a) —
„jede solche Übergabe, auch eine abgewiesene“ schließt sie ein; rote Mutation: Meldung erst nach der Prüfung
der Initialisierung.
Eine Übergabe für die Installation meldet dieselbe Stelle mit `scope` statt `tenant_id` und endet weiter mit
`PORT_NOT_CONFIGURED`; ihr Ereignis baut
[slice-743](../open/slice-743-freigabeschluessel-der-installation-uebernehmen.md).

**Matrix zu Nr. 12:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Nr. 12 | `keyId` je mit Surrogat, U+FFFF, U+FDD0; `principal.issuer` ebenso und mit U+0000; `principal.principalId` je mit Surrogat, U+FFFF, U+FDD0; Gegenproben `keyId` und `principalId` mit U+0000 | `ALLOWLIST_INVALID`, genau ein Ereignis `REJECTED` ohne `allowlistChange`, bisheriger Stand gilt, Aktivierung gegen ihn gelingt; Gegenproben übernommen | Unit; U+FFFF in `keyId` auch Vertrag | Prüfung entfällt (`PERSISTENCE_UNAVAILABLE` und Aktivierungssperre); je Feld entfällt; U+0000 in `keyId` oder `principalId` abgewiesen |

Ergänzt beim Bau: `principal` mit U+FFFF auch im Vertrag, mit eigener Verletzung im Double, damit beide Felder dort
stehen. Gegenprobe: `principal` mit dem Aussteller `system` wird übernommen, denn `SPEC-336` Nr. 1 schließt dort allein
Zeichen aus; rote Mutation: `ActingPrincipal.of` statt der Zeichenregel. Jede Liste führt den unzulässigen Eintrag neben
einem zulässigen, einmal davor und einmal dahinter.

**Satztabelle zu Nr. 11 und Nr. 12:**

| Satz | Ausgang |
|---|---|
| `SPEC-336` Nr. 1 und Nr. 3, `SEC-36`: `actor` in `ALLOWLIST_CHANGE` bei `EXECUTED` und `REJECTED`; eine Angabe, die keinen nennt, steht nicht im Ereignis und macht die Liste nicht ungültig | Nr. 11 |
| `SPEC-336` Nr. 1: genau ein Logeintrag `WARN` je Übergabe, auch abgewiesen und ohne Änderung, ohne den Wert | Nr. 11 |
| `SPEC-336` Nr. 1, `SEC-36`: Zeichen in `keyId` und `principal`; das Ereignis nennt keines von beiden | Nr. 12 |
| `SPEC-336` Nr. 1, `SPEC-128`: für die Installation mit `scope` statt `tenant_id` | der Logeintrag: Nr. 11, Ergänzung; das Ereignis: Ausnahme, [slice-743](../open/slice-743-freigabeschluessel-der-installation-uebernehmen.md) |
| `SPEC-336` Nr. 5: Die Sperre gilt, „bis eine Übergabe gelingt“; eine ungültige Liste ist keine gelungene Übergabe | `TenantAllowlistTest`, Unit, zwei ungültige Listen; rote Mutation: `REJECTED` hebt die Sperre auf |
| DoD Handelnder / Zeichen | Nr. 11 / Nr. 12 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md) liegt
in `done/` (erfüllt). Kein Slice in `in-progress/` ändert `TenantAllowlist.kt`,
`ApprovalKeys.kt`, `AuditJson.kt` oder `MemoryAllowlist.kt` (Ort: die Pläne in `in-progress/`).
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) ändert in `blf-catalog` allein die
Paketprüfung und hält den Start nicht an. Der Nutzer hat den Bau am 2026-12-25 freigegeben.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-743](../open/slice-743-freigabeschluessel-der-installation-uebernehmen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Prüfung der Zeichen verlangt eine Änderung an weiteren Audit-Ereignissen; Nr. 12
  geht dann als eigener Slice danach.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht der Festlegung in `SPEC-336` Nr. 1; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `isIJsonText` wird in `blf-model` öffentlich; dann ändern sich die Stempel jeder Einheit, die das Modul im Klassenpfad
  nennt. — **Ausgang:** eingetreten, wie erwartet. Die Einheiten liefen auf dem gemeinsamen Stand mit slice-434 neu,
  alle Stempel sind gültig.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Closure, vorbereitet am 2026-12-25.** Nennt `changedBy` keinen handelnden Principal, steht im Audit der
Freigeberschlüssel der Systemakteur, und das Log meldet die Angabe einmal. Eine Liste mit Zeichen, die ein
Audit-Ereignis nicht führen kann, wird abgewiesen und sperrt keine Aktivierung mehr.

- **Ausstehend vor `done/`:**
  - `make e2e-embedded` und `make keycloak-e2e-embedded`, gemeinsam für slice-434, slice-742 und slice-782. Erst
    `make e2e-embedded` fährt die beiden Fälle zu V-1 in `TenantAllowlistPostgresTest`; danach folgt das Häkchen
    „Handelnder“. Wird einer rot, ist V-1 wieder offen:
    - „ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam“
    - „changedBy ohne handelnden Principal wird mit dem Systemakteur uebernommen und sperrt keine Aktivierung“
  - Matrix: Sie entstand auf `00279e20e`, vor dem letzten Merge von `main`; `SPEC-1014` fehlt ihr. Nach dem letzten
    Merge läuft `make spec-abdeckung` neu, danach das Häkchen dazu.
  - `make gates` auf `main` nach dem Merge.
- **Was hat funktioniert:** Die Zeichenregel eines Principals steht jetzt einmal in `ActingPrincipal`; der handelnde
  Principal und die Liste lesen dieselbe.
- **Was ging anders als geplant:** Ein E2E-Fall verlangte noch das alte Verhalten (V-1). Damit änderte der Slice
  `referenzanwendung/`, und beide E2E-Targets wurden Pflicht.
- **Review und Verifikation:** [Review](../../../reviews/2026-12-25-slice-782-review.md) ohne blockierenden Befund,
  [Verifikation mit Nachtrag](../../../reviews/2026-12-25-slice-782-verifikation.md) und
  [Nachverifikation](../../../reviews/2026-12-25-slice-434-nachverifikation.md) auf dem gemeinsamen Stand: frei, E2E
  vorbehalten. V-1 ist im Quelltext behoben, V-2 schließt der Fall mit zwei ungültigen Listen.
- **Hingenommen:** F-1 des Reviews. `AuditCheckpointSignatures` in `blf-security` führt dieselbe Zeichenregel ein
  zweites Mal; beide stimmen überein. Einen Träger hat das nicht.
- **Lerneintrag, benannte Lücke:** Zwei gleich gebaute Fälle setzten das alte Verhalten voraus, einer in `make test`,
  einer im Quellsatz `durchstich`. Nur den ersten meldete ein Lauf. Plan, Bau und Review nannten den zweiten nicht, und
  `make gates` blieb grün; die Verifikation fand ihn beim Lesen.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Ändert ein Slice die Antwort eines Eingangs, sucht der Plan
  die Fälle dazu in allen Quellsätzen, auch in `durchstich` und `integration`, und §3 nennt jeden.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** Beleg zu [E2E-Fall lehrt alten
  Zustand](../observations/BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand/evidence/slice-782.md)
  (V-1) und zu
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-782.md) (V-2).
  `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` aus §8 trat nicht neu ein.
- **Folge-Slice:** [slice-743](../open/slice-743-freigabeschluessel-der-installation-uebernehmen.md) baut die Übergabe
  der Installation auf diesen Stellen auf.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slice und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiko aus §6:** eingetreten; Ausgang dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make gates`, slice-782 allein, vor V-1 | `7ebdf12cd` | 0 |
| `make gates`, gemeinsam mit slice-434 und slice-742 | `50482f7a6` | 0 |
| `make e2e-embedded` | steht aus | steht aus |
| `make keycloak-e2e-embedded` | steht aus | steht aus |
| `make gates` auf `main` | steht aus | steht aus |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-catalog`, `blf-model`,
`blf-api`, das Testkit und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu sichten.
Bekannt: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (die Umsetzung übernimmt eine Angabe, die der Vertrag
nicht als Handelnden zulässt).

Alle berührten Sub-Areas GF.
