# Slice slice-545: Eigenänderungen mit Positionsbelegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md).

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a), b), e) und h) · `SPEC-441` Nr. 4 f) · `SPEC-457` Nr. 5 ·
`SPEC-456` Nr. 5 · `SPEC-124` · `ARC-004` · `ARC-087`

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

Herkunft: Zerlegung von [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) nach dessen
Startabgleich in §3 (Rückführung „blockiert“: der Positionsbeleg der Eigenwirkung entsteht erst mit dem Objektbefehl);
dieser Slice trägt dort Teil d). Die Bedrohung steht im Wortlaut in
[slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md); dieser Slice schließt den Weg über eine eigene
Feldkopie
eines fremd geänderten Werts.

**Ziel:** Eine Prozessschreibung am auslösenden Objekt hinterlässt je geänderter Attributposition einen Positions- und
Wegbeleg nach `SPEC-441` Nr. 4 f), und O nimmt nach
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 allein die so belegten
Eigenänderungen derselben Instanz auf, während N die über sie gelangte Fremdherkunft bis zur Wirkung führt.

Abgleich mit [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md): Dessen Frage d) ist in `SPEC-401` Nr. 1
e) (4) beantwortet: Jedes Attribut von `properties` ist ein eigenes Feld `properties.<attributeId>`, als Position nach
`SPEC-401` Nr. 4 und in `fieldDependencies` nach `SPEC-457` Nr. 5. Diese Stelle ist der Eingang dieses Slice: Sie legt
fest, was eine Attributposition ist und welche gelesenen Positionen ein Beleg nennt. Die Handler von `CREATE_OBJECT`
und `UPDATE_OBJECT` baut slice-528; dieser Slice ergänzt
an ihnen die Belege.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Objektbefehle selbst und Werttypen —
  [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md); die Antwort auf Frage d) steht in `SPEC-401` Nr. 1
  e) (4), dieser Slice übernimmt sie.
- Kandidaten ohne Eigenänderungen, Wahl, Fallback und `PROVENANCE_MISSING` —
  [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md); Wegwechsel und Rückwechselgrenze —
  [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md). Hier kommt allein der Fall hinzu, dass
  eine
  Eigenänderung die Rückwechselgrenze nicht aufhebt.
- Ablage und Lesen der Versionsherkunft —
  [slice-295](../done/slice-295-herkunft-von-objektversionen-bewahren.md) hat den Vertrag geliefert; dieser Slice
  erzeugt die Prozessbelege darin.
- Objektbefehle aus einer Activity — [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md).
- Der Ausdruck `result` — [slice-312](slice-312-produktive-prozessausdruecke-anbinden.md); ein Beleg nennt
  Regelresultate, soweit der Kern sie schon kennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Positions- und Wegbelege der Prozessschreibung.** Jede Schreibung eines Objektbefehls am auslösenden Objekt
      legt je geänderter Attributposition `ProcessWriteProvenance` nach `SPEC-441` Nr. 4 f) im Commit der Version ab:
      schreibender Schritt, gelesene Positionen, verwendete Regelresultate und Verzweigungen, gebunden an Instanz,
      Belegversionen und festgeschriebenen Befehl, je Feld `properties.<attributeId>` (`SPEC-401` Nr. 1 e) (4)).
      Ein Fall in
      `make integration-test-blf-persistence-postgresql` hält die Belege nach dem Bereinigen der Outbox lesbar.
- [ ] **O mit Eigenänderungen in `make test`.** Nach `SPEC-401` Nr. 4 a) kommen in Commit-Reihenfolge allein die je
      Position auch auf O belegten Eigenänderungen hinzu (Bedingung in O erfüllt, gleiche typisierte Wirkung
      einschließlich Entfernung). Gleiche Principals, Definition oder Korrelation belegen keine Eigenänderung; ein
      früher N-Schritt ersetzt die Grundlage von O nicht. N führt fremde Ursprünge über eigene Zwischenschreibungen
      weiter (b)). Eine Eigenänderung hebt die Rückwechselgrenze nicht auf (e)). `processBasis` unterscheidet die um
      Eigenänderungen ergänzte Grundlage vom gesperrten Stand (`SPEC-456` Nr. 5). Eine eigene Schreibung mit Beleg
      endet nicht mehr nach g).
- [ ] **K-2 und Eigenwirkung am produktiven Weg.** Nach `SPEC-401` Nr. 4 h) zweiter Fall kopiert eine Eigenmutation mit
      `UPDATE_OBJECT` einen fremd geänderten Wert in eine später gelesene Position: O behält den belegten
      Ereigniswert, N führt die Fremdherkunft bis zur Wirkung, die betroffene Person erhält keine Rolle; ohne
      Positionsbeleg bleiben Befehl, Erfolg und Folgeinstanz aus. Ein eigenes Literal aus einem in O gültigen Schritt
      bleibt in O sichtbar, dasselbe Literal aus einem nur in N erreichbaren Schritt bleibt ausgeschlossen. Am
      produktiven `advance` in `make e2e-embedded`. Dort liest ein Fall die Rückwechselgrenze aus `branch_returns`
      zurück: Replay, Eigenänderung und eine für den Branch irrelevante Fremdänderung lassen den N-Zweig gesperrt
      (Fitness Function „Rückwechsel“ in
      [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md); übernommen aus dem Code-Review von
      [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md), F-3).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit den Zustandsraum aus dem Wortlaut von `SPEC-401`
      Nr. 4 a), b) und h) zweiter Fall sowie `SPEC-441` Nr. 4 f) (je Position: eigene Schreibung belegt oder nicht,
      Bedingung in O erfüllt oder nicht, Wirkung gleich, verschieden oder Entfernung, Literal aus O-gültigem oder nur
      N-erreichbarem Schritt, Fremdwert kopiert oder nicht; Paare, wo die Spezifikation eine Rangfolge setzt) und
      jeden Satz dieser Stellen mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [ ] E2E an der Closure nach `SPEC-542` Anm. 10 Nr. 7 (der Diff ändert Dateien unter `referenzanwendung/`): jedes
      E2E-Target nach Nr. 1 einmal, nacheinander, auf dem Stand, der nach `main` geht; Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: [`docs/user/regelpakete.md`](../../../user/regelpakete.md) nennt, wann eine eigene Schreibung in der
      Ereignisgrundlage mitwirkt.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt` | update | Feld- und Wegbelege der Prozessschreibung erzeugen (`SPEC-441` Nr. 4 f)) |
| Handlerklasse der Objektbefehle aus slice-528 in `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` | update | gelesene Positionen und Bedingungen des Schritts an den Schreiber übergeben |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ObjectVersionProvenance.kt` | read | `ProcessWriteProvenance` führt je `ProcessFieldProvenance` die `attributeId`; das trägt ein Feld `properties.<attributeId>` nach `SPEC-401` Nr. 1 e) (4) (slice-558 §3, F27), Form und Signaturstand bleiben |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/ObjectVersionProvenanceJson.kt` | read | Form der Belege bleibt (F27) |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | O um belegte Eigenänderungen ergänzen, `processBasis` |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/ObjectVersionProvenanceIntegrationTest.kt` | update | Belege der Prozessschreibung nach dem Bereinigen der Outbox |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/` (Testklasse der Standwahl) | update | Fälle der Matrix zu a), b) und e) |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | K-2 und Eigenwirkung am produktiven `advance` |
| `docs/user/regelpakete.md` | update | eigene Schreibung in der Ereignisgrundlage |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-19** (Planner): Frage d) von slice-528 ist mit F27 in `SPEC-401` Nr. 1 e) (4) festgelegt; die
  bedingten Zeilen zu `ObjectVersionProvenance.kt` und `ObjectVersionProvenanceJson.kt` werden zu „read“, weil die
  Form schon je Attribut belegt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) und
[slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Belege verlangen eine neue Form von
  `ProcessWriteProvenance` mit Upgrade gespeicherter Herkunft; das wird ein eigener Slice davor.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Belege je Position vergrößern die Versionsherkunft so, dass das Schreiben eines Objekts messbar langsamer wird —
  **Ausgang:** bei Closure, mit dem beobachteten Wert.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
