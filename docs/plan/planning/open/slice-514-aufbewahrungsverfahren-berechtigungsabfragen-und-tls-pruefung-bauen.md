# Slice slice-514: Aufbewahrungsverfahren und Berechtigungsabfragen des Kerns bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) Happy, Boundary, Negative ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-191` · `SPEC-192` — gelesen, nicht geändert; Träger dieser Stellen nach slice-491
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine
Änderung ist ein eigener Schritt des Architects.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-223`
· `SPEC-394` · `SPEC-395` — gelesen, nicht geändert.
`SPEC-222` Nr. 3, Nr. 4 b) und Nr. 5 (g), `SPEC-193` und `SPEC-458` Nr. 3 und Nr. 4 (Prüfpunkte im Abstand,
Wiederholung nach Signaturausfall, ausstehender Prüfpunkt nach einem Restore, Pflicht des Schlüsselports) — gelesen,
nicht geändert.
Aus slice-557 §6 (F-6): `SPEC-441` Nr. 2 a) · `SPEC-388` Nr. 7 e) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Zwei Ports des Kerns ohne Umsetzung in `src/main` bekommen eine: das Aufbewahrungsverfahren des Audits
(`AuditRetention`, `ARC-056`) mit Archiv, Online-Dauer, Ablauf der Frist und Prüfpunkten und die Berechtigungsabfragen
(`PolicyQueryPort`, `ARC-084`, Umsetzung in `blf-policy`). Die Komposition bindet `CursorKeyProvider`; fehlt er mit
`blf-policy`, scheitert der Start mit `PORT_NOT_CONFIGURED` (`SPEC-388` Nr. 1). Bisher halten nur Testdoubles im Testkit
die Verträge. Pflichtfälle des Query-Ports sind dabei `SPEC-385` Nr. 4 a) (Vergleich zweier pseudonymisierter Werte über
die Gleichheitsformen, auch in Abfrage und Erklärung, keine Form in der Erklärung) und `SEC-530` ((a) ohne Form in der
Erklärung, (d) Ausfall von `keys` in der Abfrage `POLICY_UNAVAILABLE`), aus
[slice-556](../done/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md) §6. Die
Erzeugung eines Prüfpunkts und ihren Fall nach `SPEC-222` Nr. 2 c) (slice-558 §3, F58) liefert vorher
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md); das
Aufbewahrungsverfahren benutzt
dieselbe Erzeugung. Steht nach einem Restore ein Prüfpunkt aus, holt ihn der Worker dieses Slice im laufenden Betrieb
nach; bis dahin holt ihn allein ein Neustart mit derselben Restore-Angabe nach (§3).

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Prüfung der TLS-Einstellung bei der Initialisierung mit `tlsDeviations`
  ([LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
  Negative, `SPEC-276`, `SPEC-277`) — [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md)
  übernimmt sie samt diesen Positionen aus der Zuordnung in slice-490 und slice-492.
- Die Mandantenverwaltung und das Audit gelöschter Mandanten — sie baut slice-510; die Positionen
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Boundary und
  [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
  trägt slice-510, das nach diesem Slice startet.
- Die Fälle für gebauten Code von Audit, Mandanten und Policy — sie trägt slice-500.
- Positionen anderer Träger — die Zuordnung in
  [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) §3
  nennt sie; ein hier mitgebauter Fall einer fremden Position ändert ihren Träger nicht.
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] `AuditRetention` hat eine Umsetzung, die der Worker des Kerns fällig ausführt; die Vertragsfälle des Testkits
      laufen gegen sie, und jeder Lauf löst einen Prüfpunkt aus. Derselbe Worker erzeugt je Mandant und für die
      Installation Prüfpunkte im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` und wiederholt nach einem Signaturausfall nach
      `SPEC-222` Nr. 3; `SEC-97` belegt es.
- [ ] `PolicyQueryPort` hat in `blf-policy` eine Umsetzung, gebunden in der Referenzanwendung; die Vertragsfälle
      laufen gegen sie. `CursorKeyProvider` ist gebunden und beim Start geprüft (C-1). Unter `withinPolicyBudget` laufen
      Anweisungen über die unbeobachtete Verbindung des Budgets, und den Abbruch setzt allein die Art der Ausnahme, die
      das Budget verlässt (`SPEC-441` Nr. 2 a), `SPEC-388` Nr. 7 e)): Kein Lesepfad, den die Umsetzung dort neu nimmt,
      übersetzt eine `SQLException` in eine `RecordViolation`, eine `StoreViolation` oder ein Ergebnis; nimmt sie einen
      neuen Lesepfad von `PostgresPolicyDataSource`, hält ein Fall in `PostgresAbortedTransactionTest` den Abbruch nach
      `40001` auf ihm (slice-557 §6, Code-Review F-6).
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `POL-E2E-005`, `POL-E2E-020`, `POL-E2E-021`, `POL-E2E-022`, `POL-E2E-023`, `POL-E2E-024`,
      `POL-E2E-025`, `POL-E2E-026`, `POL-E2E-027`, `POL-E2E-028`, `POL-E2E-036`, `POL-E2E-040` laufen vollständig in
      `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die
      Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/` | update | Aufbewahrungsverfahren nach `ARC-056` |
| `blf/core/blf-policy/src/main/` | update | Umsetzung von `PolicyQueryPort` nach `ARC-084` |
| `referenzanwendung/src/main/` | update | Bindung von Aufbewahrungsverfahren und Abfragen |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

`AuditChainStore` ist mit [slice-809](../in-progress/slice-809-audit-daten-ohne-mandantensatz-melden.md) bei elf
Operationen und damit voll (`SPEC-181`).
Braucht das Aufbewahrungsverfahren eine weitere, teilt der Slice den Port nach
`SPEC-441` Nr. 10 und nennt ihn vor dem Start in der Tabelle.

**Pflichtport der Abfragen** (`SPEC-388` Nr. 1, `SPEC-387` Nr. 7 c)), übernommen aus dem
[Planreview](../../../reviews/2026-12-25-slice-073-plan-review.md) zu slice-073:

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| C-1 | Komposition mit `blf-policy` ohne `CursorKeyProvider`; Gegenprobe mit ihm | `PORT_NOT_CONFIGURED` mit dem Namen des Ports, vor der ersten Verbindung; Gegenprobe startet | Port nicht geprüft | Unit |

**Übergabe aus** [slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md)
(ausstehender
Prüfpunkt nach einem Restore, `SPEC-222` Nr. 3 und Nr. 5 (g)); die Zellen gehören zum ersten Liefer-Punkt:

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| P-1 | Schlüssel kehrt zurück, die Instanz führt die Angabe | nach `AUDIT_CHECKPOINT_RETRY` ein Prüfpunkt mit `gap`, ohne Neustart | Wiederholung ohne `gap` | Unit |
| P-2 | Prüfpunkt steht aus, die Instanz führt keine Angabe, Intervall abgelaufen | kein Prüfpunkt, `WARN`, `blf.audit.checkpoint.age` wächst | regulärer Prüfpunkt mit r + 1 | Unit |
| P-3 | Prüfpunkt steht aus, Aufbewahrungslauf, der einen braucht | nichts entfernt, `CHECKPOINT_SIGNING_UNAVAILABLE` | Lauf erzeugt einen Prüfpunkt ohne `gap` | Unit |
| P-4 | Start ohne Restore-Angabe und ohne gebundenen `AuditKeyProvider` | `PORT_NOT_CONFIGURED` mit dem Portnamen (`SPEC-458` Nr. 4); den Start mit Angabe belegt slice-578 | Pflicht nur mit Angabe | Unit |

**Nachweis einer verfahrensgemäß entfernten Kette:** Der Prüfer meldet eine entfernte Kette als `CHAIN_BROKEN`,
solange der Kettenkopf steht; ist auch er gelöscht, meldet er heute `OK`. Fehlt auch der Kettenkopf, ist das Ergebnis
bei einem Mandanten in `DELETED` ebenfalls `CHAIN_BROKEN` (P-7). Rechtmäßig entfernen kann sie erst dieser Slice,
deshalb braucht `SPEC-222` Nr. 4 b) vorher eine Ziffer (3). Vorschlag aus dem Spec-Review zu slice-578: Der Prüfer
sucht im Audit der Installation `AUDIT_CHAIN_REMOVED` mit der `tenantId`; gleicht `lastRemovedHash` dem `eventHash`
des Kettenkopfs, ist das Ergebnis `OK` ohne Prüfgrenzen, sonst `CHAIN_BROKEN`. Eine ADR entscheidet das vor dem Bau,
auch was gilt, wenn `AUDIT_CHAIN_REMOVED` nach Ablauf seiner eigenen Frist entfernt ist. Die Zellen sind bis dahin
vorläufig:

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| P-5 | Kette vom Aufbewahrungsverfahren entfernt, `lastRemovedHash` gleicht dem Kettenkopf | `OK` ohne Prüfgrenzen; R-18 aus slice-578 zieht mit | `AUDIT_CHAIN_REMOVED` nicht gelesen | Unit |
| P-6 | Kette entfernt; je ein Lauf ohne `AUDIT_CHAIN_REMOVED`, mit dem eines anderen Mandanten und mit abweichendem `lastRemovedHash` | `CHAIN_BROKEN` | Vorhandensein des Ereignisses genügt; `tenantId` nicht verglichen | Unit |
| P-7 | Mandant in `DELETED`, Ereignisse, Prüfpunkte und Kettenkopf gelöscht; eigener Lauf mit `AUDIT_CHAIN_REMOVED` | `CHAIN_BROKEN`, in beiden Läufen | fehlender Kettenkopf ergibt `OK` (Stand auf `main`) | Unit |

**Restore neben dem Entfernen einer Kette**, aus der Closure von slice-578: `StoredAuditRecovery.record` liest den
Mandantenzustand ohne Sperre. Sobald dieser Slice Ketten entfernt, kann der Zustand beim Anfügen veraltet sein. An eine
entfernte Kette fügt der Restore nichts an (`SPEC-222` Nr. 5 (a)); der Lauf liest den Zustand dafür unter Sperre oder
prüft ihn unter der Sperre des Kettenkopfs erneut.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| P-8 | Start mit Angabe hat den Zustand vor `DELETED` gelesen; danach gehen Übergang und Entfernen der Kette durch, dann läuft der Start weiter | kein `AUDIT_RESTORE`, kein Prüfpunkt, kein neuer Kettenkopf | Zustand ohne Sperre gelesen (Stand auf `main`) | Unit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) ist
eröffnet, [slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) liegt in
`done/`, die ADR
und `SPEC-222` Nr. 4 b) (3) zum Nachweis einer entfernten Kette liegen auf `main`, soweit der Teil die Aufbewahrung
baut, die Frage zum Anker aus §6 ist beantwortet, und §3 führt für beide Gegenstände aus dem Ziel Zellen und
Mutationen. Gehen sie nicht in einem Review durch, zerlegt der Planner vorher; die Teile übernehmen die Positionen aus
**Bezug**, und die Zuordnungstabelle in slice-490 §3 zieht ihren Träger nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 wächst im Lauf um ein Modul außerhalb
  der genannten.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Frage an den Architect, Anker eines regulären Prüfpunkts:** Nach `SPEC-222` Nr. 2 b) übernimmt auch ein regulärer
  Prüfpunkt den Anker des vorigen, ohne dessen Signatur zu prüfen; ein gefälschter Anker würde so mit gültiger
  Signatur fortgeschrieben. Beim Restore gilt der Anker des jüngsten Prüfpunkts mit gültiger Signatur (Nr. 5 (d),
  Zelle R-30 aus slice-578); dieselbe Regel gehört hierher. Sie ist vor dem Start zu klären, danach erhält §3 ihre
  Zelle. — **Ausgang:** bei der Closure.
- slice-510 wartet für die beiden Audit-Positionen aus §1 auf das Aufbewahrungsverfahren; teilt sich dieser Slice, nennt
  der Start von slice-510 den Teil, der es baut. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Module des Kerns und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
