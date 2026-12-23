# Slice slice-577: Zuordnungen der Aufträge als Stellen der Abbildungsversion führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
Boundary (Löschumfang, Auftrag zu einem anderen Objekt), Boundary (Löschen nach Restore) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

**Berührte Spec-Stellen:** `SPEC-451` · `SPEC-125` e) und g) · `SPEC-119` Nr. 3 f) · `SPEC-408` Nr. 5 e) und 7 a) ·
`SPEC-357` Nr. 4 · `SPEC-138` Nr. 7 · `SPEC-155` (`PROV-E2E-011`). Den Nachtrag dazu schreibt der Architect vor dem
Bau (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Provisionierungsauftrag trägt nie die externe Kennung eines anderen Objekts, und das Löschen dieses
Objekts lässt jeden Entzug ausführbar. Dafür führt er seine Zuordnungen als Stellen in der Abbildung seiner
`mappingVersion` statt mit Namen.

**Herkunft:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary
(Löschumfang, Auftrag zu einem anderen Objekt)“ aus Lastenheft 0.114.0 und die Nachschauen R4 und R5 der Normpatches
zu [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) (R4-5: kein Träger; R5-2:
Formwechsel ohne Aussage zum Bestand). Heute speichert `open-iam-provisioning` Zuordnungen in `desired` und
`verification` mit `name` und `qualifier`; ein Name kann die Kennung einer Gruppe sein, auf die ein anderes
Quellobjekt abgebildet ist.

**Warum ein eigener Slice:** [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) hat
drei Liefer-Punkte und zwei Gegenstände (Rollenkatalog, Zielkonfiguration). Die Speicherform mit allen Lesern, der
Löschumfang mit Restore und der Umgang mit vorhandenen Aufträgen wären drei weitere. Er steht nach slice-507, weil
erst dort gespeicherte Abbildungsversionen entstehen, aus denen eine Stelle auflösbar ist, und vor den Connectoren mit
Gruppenklasse, weil erst dort ein gelöschtes Quellobjekt im Ziel eine Gruppe sein kann.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Nachweis mit einer echten Gruppe im Ziel —
  [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md),
  [slice-502](slice-502-ldap-connector-als-provisionierungsziel-bauen.md) und
  [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md); die Abbildung von Keycloak kennt
  keine Gruppenklasse für andere Quellobjekte. Hier steht das Ziel des Testkits.
- Der Lauf „in Quarantäne, nach dem Löschen verworfen und neu gestellt“ über den Port —
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) baut `ProvisioningOrderPort`.
- Der Löschumfang in den Aufträgen des gelöschten Objekts selbst —
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md).
- Aufträge anderer Fachdomänen in `blf-provisioning` — ihren Löschumfang baut
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md).
- Kein geänderter Port der Connectoren: Sie erhalten und melden weiter `TargetGrant`; das Auflösen liegt im Framework.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Speicherform:** `desired` und `verification` jedes Auftrags führen Zuordnungen allein als Stellen; jeder Leser
      löst sie aus der Abbildung dieses Auftrags auf und vergleicht die Einträge, nie die Stellen. Die Zellen G-1 bis
      G-6 in §3 laufen in `make test`, G-6 auch in `make integration-test`.
- [ ] **Löschen:** Das Löschen eines Quellobjekts, regulär und bei der Wiederanwendung nach einem Restore, verwirft
      und ändert keinen Auftrag eines anderen Objekts, und dessen Entzüge wirken. Die Zellen G-7 bis G-10 laufen in
      `make test`.
- [ ] **Vorhandene Aufträge:** Aufträge mit Namen werden so behandelt, wie es der Architect vor `next/` festgelegt hat
      (§4); Zelle G-11 belegt es, und die Betreiberanleitung nennt einen nötigen Schritt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor dem ersten Code-Commit jeden Satz des Nachtrags zu `SPEC-451` mit Zelle und Fall,
      Probe mit Träger oder Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/`: `ProvisioningOrder.kt`, `DesiredStateRecorder.kt` | update | Stellen beim Entstehen und beim Verifizieren schreiben |
| Ebenda: `OrderProcessor.kt`, `OrderWriter.kt`, `Revocations.kt`, Umsetzung von `RestoreHold` für `iam` aus slice-660 | update | Auflösen vor Übergabe, Auswertung und Vergleich; Pfade nach dem Umzug durch slice-660 neu lesen |
| Ebenda: Zielkonfiguration aus slice-507 | update | Abbildungsversion je Auftrag lesen; Vergleich vor der Freigabe über die Einträge |
| `iam/application/open-iam-provisioning/src/test/` | neu | Zellen G-1 bis G-11 |
| `iam/testing/open-iam-testing/src/` | update | Ziel des Testkits mit einer Gruppenklasse für andere Quellobjekte |
| Integrationseinheit der Persistenz | update | G-6 und, falls festgelegt, G-11 an gespeicherten Zeilen |
| `docs/referenzanwendung/` | update, falls §4 einen Umstellungsschritt festlegt | Schritt des Betreibers für vorhandene Aufträge |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | aus den Läufen |

**Zellen** (G ist ein Quellobjekt ohne Lebenszyklus, im Ziel eine Gruppe; J, K und L sind Identitäten in dieser
Gruppe):

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| G-1 | Auftrag, der die Gruppe und eine andere Zuordnung verlangt | der gespeicherte Datensatz führt allein Stellen, weder Name noch `qualifier`; das Ziel erhält die richtigen `TargetGrant` | Name wird mitgespeichert |
| G-2 | derselbe Auftrag nach `VERIFIED`, im Ziel dazu eine Zuordnung außerhalb der Positivliste | `verification` führt allein Stellen der Positivliste; die fremde Zuordnung steht nicht darin | gelesene Zuordnung mit Namen gespeichert |
| G-3 | Berechtigung, deren Zielobjekt nicht in der Positivliste steht | der Auftrag entsteht mit einer Stelle und endet wie bisher mit `PRIVILEGE_EXCEEDED` | Stellen allein über die Positivliste gezählt |
| G-4 | zwei gleiche Einträge in der Abbildung | beide lösen auf den ersten auf, kein zweiter Auftrag, keine Differenz | der letzte gleiche Eintrag gilt |
| G-5 | neue Abbildungsversion mit denselben, umgestellten Einträgen | kein neuer Auftrag; der Vergleich vor der Freigabe erkennt dieselben Rollen | Stellen statt Einträge verglichen |
| G-6 | offener Auftrag mit alter Version; danach neue Version, dann Entfernen des Ziels | die alte Version ist unverändert lesbar, der Auftrag löst aus ihr auf | aus der wirksamen Abbildung aufgelöst bzw. alte Version entfernt |
| G-7 | J mit offenem Auftrag, der J aus der Gruppe nimmt und eine andere Zuordnung belässt; G wird gelöscht | der Auftrag bleibt unverändert und wirkt; J behält die andere Zuordnung; weder vor noch nach dem Löschen nennt ein Auftrag von J die Kennung der Gruppe | Löschen verwirft bzw. ändert Aufträge anderer Objekte |
| G-8 | L ohne offenen Auftrag; G wird gelöscht, danach verliert L die Rolle | ein neuer Auftrag nimmt L aus der Gruppe | Zuordnungen gelöschter Quellobjekte beim Entzug ausgelassen |
| G-9 | K mit offenem Auftrag, der die Gruppe weiter verlangt; G wird gelöscht; danach bildet eine Freigabe die Berechtigung nicht mehr auf die Gruppe ab, belässt sie in der Positivliste und stellt deren Einträge um | K bleibt bis zur Freigabe Mitglied, danach nimmt ein Auftrag K heraus; für J und L entsteht keiner; die Gruppe besteht im Ziel | Löschen nimmt die Mitgliedschaft bzw. Vergleich der Stellen |
| G-10 | Sicherung mit den offenen Aufträgen aus G-7 und G-9, G danach gelöscht, Restore, Wiederanwendung des Löschprotokolls | wie G-7 und G-9 | Wiederanwendung verwirft bzw. ändert Aufträge anderer Objekte |
| G-11 | vorhandene Aufträge mit Namen, offen und abgeschlossen | nach der Festlegung aus §4 | mit der Festlegung zu benennen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), beides steht vorher auf `main` bzw. in §6:

- Der Nachtrag des Architects zu `SPEC-451` gilt auf `main`: Zuordnungen als Stellen, Auflösen, Vergleich,
  Aufbewahrung der Abbildungsversion und Entzug nach dem Löschen. Bis dahin beschreibt dieser Plan ein Zielbild.
- Der Architect hat festgelegt, was mit vorhandenen Aufträgen geschieht, die Namen führen: umstellen, beim Lesen
  auflösen oder ausschließen, je für offene und abgeschlossene, auch wenn der Name in der Abbildung ihrer Version
  nicht mehr zu finden ist und nach dem Restore einer Sicherung mit der alten Form. G-11 bekommt Erwartung und
  Mutation.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet; slice-660
und slice-507 liegen in `done/` (bei einem Schnitt von slice-507 der Teil mit der Zielkonfiguration), ebenso
[slice-713](slice-713-zielobjekte-aus-anwendungstypen-bauen.md) (Quellobjekte ohne
Lebenszyklus, Zelle G-8), und kein Slice
in `in-progress/` ändert den Auftragsfluss von `open-iam-provisioning`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor der erste Connector mit Gruppenklasse schließt
(slice-501, slice-502, in slice-503 die Module `aws-iam`, `aws-identity-center`, `google` und `vault`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung zu vorhandenen Aufträgen verlangt ein eigenes
  Upgrade-Werkzeug mit eigenem Target; dann trägt ein Folge-Slice den dritten Liefer-Punkt.
- `in-progress` → `open` (blockiert): Eine Stelle, die Zuordnungen eines Auftrags auswertet, hat keinen Zugriff auf
  die Abbildung seiner Version, und die Spezifikation nennt keinen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Umgang mit vorhandenen Aufträgen ist offen (§4). — **Ausgang:** bei der Closure.
- [slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) ändert ebenfalls die Form des
  Auftrags (`SPEC-451`) und erweitert `PROV-E2E-011`; beide laufen nacheinander, der spätere liest §3 gegen den
  Bestand. — **Ausgang:** bei der Closure.
- slice-507 oder slice-660 bringt weitere Leser von Zuordnungen, die §3 nicht nennt; vor dem Start wird die
  Datei-Liste gegen den Bestand gelesen. — **Ausgang:** bei der Closure.
- Verzögert sich dieser Slice, warten die Closures der Connectoren mit Gruppenklasse. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert ein IAM-Modul und sein
Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` (dieser Slice ist der
Träger zu R4-5 und R5-2) und `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich` (alle Leser der Zuordnungen in
§3 führen).

Alle berührten Sub-Areas GF.
