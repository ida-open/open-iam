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

**Verantwortlich:** Codex (Implementer), Zweig slice-545.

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

Abgleich mit [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md): Dessen Frage d) ist in
`SPEC-401` Nr. 1 e) (4) beantwortet: Jedes Attribut von `properties` ist ein eigenes Feld `properties.<attributeId>`,
als Position nach `SPEC-401` Nr. 4 und in `fieldDependencies` nach `SPEC-457` Nr. 5. Diese Stelle ist der Eingang dieses
Slice: Sie legt fest, was eine Attributposition ist und welche gelesenen Positionen ein Beleg nennt. Die Handler von
`CREATE_OBJECT` und `UPDATE_OBJECT` baut slice-528; dieser Slice ergänzt
an ihnen die Belege.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Objektbefehle selbst und Werttypen —
  [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md); die Antwort auf Frage d) steht in
  `SPEC-401` Nr. 1 e) (4), dieser Slice übernimmt sie.
- Kandidaten ohne Eigenänderungen, Wahl, Fallback und `PROVENANCE_MISSING` —
  [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md); Wegwechsel und Rückwechselgrenze —
  [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md). Hier kommt allein der Fall hinzu, dass
  eine
  Eigenänderung die Rückwechselgrenze nicht aufhebt.
- Ablage und Lesen der Versionsherkunft —
  [slice-295](../done/slice-295-herkunft-von-objektversionen-bewahren.md) hat den Vertrag geliefert; dieser Slice
  erzeugt die Prozessbelege darin.
- Objektbefehle aus einer Activity — [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- Der Ausdruck `result` — [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md); ein Beleg nennt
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

**Startabgleich auf dem Hauptzweig `935a961dc`.** Die Closure-Pläne von
[slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) und
[slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) liegen in `done/`.
`ObjectProcessObjectCommands` bindet beide Objektbefehle. `ProcessStandwahl` arbeitet mit den zwei Versionen,
`ProcessWegwechselTest` belegt die Rückwechselgrenze. F27 aus
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) legt die Feldgrenze
`properties.<attributeId>` fest. Für diesen Start ist keine fachliche Entscheidung offen. Der Rückführungstrigger
aus §4 gilt, wenn der vorhandene Herkunftsvertrag die festgelegten Belege nicht trägt.

| Datei / Komponente | Änderungs-Art | Begründung und beobachtbarer Ausgang |
|---|---|---|
| `blf/core/blf-process` · `ProcessStandwahl.kt` | update | `choose`, `candidate`, `foreign` und `returnLimited`: Versionsbereich unter Objektsperre lesen, belegte Eigenwirkungen je Position prüfen, O samt Positionsversionen bilden, N bis zu relevanten fremden Ursprüngen verfolgen. |
| `blf/core/blf-process` · `ProcessCommandStep.kt` | update | `handler.prepare` erhält die Belege des tatsächlich gewählten Kandidaten. `basis` führt pro festgehaltener Auswertung die gelesenen Overlays, auch beim Fallback auf O. Replay verwendet den vorhandenen Command-Eintrag. |
| `blf/core/blf-engine` · `ObjectProcessObjectCommands.kt`, `EngineObjectWriter.kt` | update | Der bestehende Handler nimmt `fieldProvenance` in den vorbereiteten Befehl auf. `afterObjectWrite` und `ObjectWriteEffects` schreiben bei einer wirksamen Änderung im Versionscommit die Provenienz mit Ereignis- und Befehlsbezug. Der Vergleich von vorher und nachher bestimmt geschriebene und entfernte Positionen. |
| `blf/core/blf-engine` · `ProcessStepEvaluation.kt`; `blf/ports/blf-api` · `ProcessCandidates.kt`, `ObjectVersionProvenance.kt` | read | `CandidateStepInputs` unterscheidet leere von fehlenden Abhängigkeiten. `CandidateSubject.positionVersions` gibt je Positionslesung die Belegversion an. `ProcessFieldProvenance.attributeId` trägt die Attributkennung ohne das Befehlsfeldpräfix. |
| `blf/core/blf-process` · `ProcessKernel.kt`, `ProcessWegwechsel.kt`; `blf-persistence-postgresql` · `ObjectVersionProvenanceJson.kt` | read | Einstieg, Fortsetzung und Speicherung des bereits bestehenden Belegformats. Der Slice ändert keine öffentliche Signatur und migriert keine Altversion. |
| `blf/core/blf-engine/src/test` · `ObjectProcessObjectCommandsTest.kt`, `EngineObjectWriterTest.kt` | update | Nach wirksamem Update Beleg am selben Objekt und derselben Version prüfen. Unverändertes Feld, NO_EFFECT und Abweisung erzeugen keinen zusätzlichen Feld- oder Versionsbeleg. |
| `blf/core/blf-process/src/test` · `ProcessStandwahlTest.kt`, `StandwahlFixture.kt`, `ProcessWegwechselTest.kt` | update | Zustandsraum unten über Kandidaten, gebundene Belege, Gründe, Trace und Rückwechsel prüfen. |
| `blf-persistence-postgresql/src/integration` · `ObjectVersionProvenanceIntegrationTest.kt` | update | Den festgeschriebenen Positionsbeleg nach Entfernen des Outbox-Eintrags über den Herkunftsport lesen und die konkreten Positions-, Entscheidungs- und Branchbezüge vergleichen. |
| `referenzanwendung/src/durchstich` · `ProzessStandwahlPostgresTest.kt`, Fixture am selben Quellsatz | update | E2E K-2: `UPDATE_OBJECT`, getrennte Kandidaten, endgültiger Rollenbestand, fehlender Beleg und aus `branch_returns` gelesene Rückwechselgrenze. `ObjektFallbackFixture.kt` und `ObjectVersionProvenancePostgresTest.kt` liefern bestehende Aufbauten für Objektbefehl und Outbox-Bereinigung. |
| `docs/user/regelpakete.md`, `docs/developer/spec-abdeckung.md` | update | Anwendervertrag zur Eigenwirkung sowie nach letztem Merge erzeugte Matrix. |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | Die bei Unit, PostgreSQL-Integration und Embedded-E2E hinzugekommenen Fälle an ihren Sensoren mitführen. |

### Zustands- und Satztabelle vor Code

| Vertragsstelle und Zustand | Ausgang und Träger |
|---|---|
| `SPEC-441` Nr. 4 f) (1), (2), (4), (5): Version mit Beleg, lesbare Altversion ohne Beleg, fehlende Version, fremder Mandant, Rollback, Bereinigung oder Löschung | Bestehende Persistenzfälle in `ObjectVersionProvenanceIntegrationTest` und `ObjectVersionProvenancePostgresTest` erhalten. Integration ergänzt die Prozessfelder nach Outbox-Bereinigung. Beim Rollback sind Version und Beleg zusammen verworfen. |
| f) (3): wirksames Update mit mehreren vorgeschlagenen Feldern, darunter geändertes, entferntes und unverändertes Feld | Writer-Fall: genau ein Eintrag pro tatsächlich geänderter oder entfernter Attributposition, samt Instanz-, Schritt- und festgeschriebener Command-ID, Ereignisbezug und Urhebern. Die Version eines anderen Objekts sowie ein durch CREATE neu angelegtes Objekt sind keine Eigenversion des Auslösers. |
| f) (3), `SPEC-457` Nr. 5: Literal, direkt gelesene vorhandene oder fehlende Position, verwendetes Regelresultat und Branch-Besuch | Gewählte Feldabhängigkeit von Erreichbarkeitsbedingungen unterscheiden, deren Lesepositionen mit Version übernehmen. Leere belegte Abhängigkeit beim Literal. MATCHED und NOT_MATCHED mit konkreter Entscheidung, belegtes NOT_EVALUATED ohne Entscheidungskennung. Branch mit Schritt, Ziel und Wegwechselzahl. Ausgeführte Regel ohne erforderlichen Beleg: Nr. 4 g). Träger: Handler- und Standwahlfälle. Produktiver Ausdruck `result` bleibt bei slice-312. |
| `SPEC-401` Nr. 4 a): eigene Instanz oder andere Instanz bei identischen Principals, Definition und Korrelation | Prozess-Unit: nur belegte Wirkung derselben Instanz für O zulassen. Mehrere Eigenversionen in Commit-Reihenfolge, auch zweimal auf derselben Position. Ein früher auf N festgeschriebener Schritt ändert die Ereignisgrundlage nicht. |
| a): Weg in O erreichbar oder nur in N; typisierte Wirkung in O gleich, verschieden oder Entfernung | Je Attribut separat. Übernahme allein bei erreichbarem Weg **und** gleicher typisierter Wirkung; zwei Felder derselben Version mit unterschiedlichem Ausgang. Entfernung wie gleiche Wertwirkung prüfen, entfernte Position als solche weiterlesen. Ein Literal aus dem O-Weg bleibt sichtbar, dasselbe Literal aus reinem N-Weg fehlt. Prozess-Unit und PostgreSQL-K-2. |
| a), b), `SPEC-456` Nr. 5: Lesung mit und ohne Positionsüberlagerung | Trace O bindet Ereignisversion und für diese Entscheidung gelesene Eigenpositionen in Commit-Reihenfolge, auch gelesene Abwesenheit; Trace N bindet gesperrte Version mit leeren Overlays. Beide nennen die gesperrte Version. Kandidatenvorschau ohne Schreibung oder Wertkopie in der Instanz. |
| b), h) zweiter Fall: fremde Position direkt gelesen, in ein später gelesenes Feld kopiert oder über Regelresultat bzw. Wegbedingung wirksam; irrelevante Fremdänderung als Kontrolle | N liest den gesperrten Stand. Die Urheber des Ereignisses und der relevanten fremden Ursprünge bleiben über eigene Zwischenschritte erhalten. K-2 am produktiven `advance`: O behält den belegten Ereigniswert; die hinzugekommene betroffene Person erhält keine Rolle. Im Test die persistierte Zuweisung und den gewählten Kandidaten prüfen. |
| a), b): konsumierte Warteereignisse und neuester Urheberstand der Träger, auch bei älterem Wert | Der bestehende Wartepfad und die Urheber der Instanz bleiben erhalten. Die zusätzlichen Träger für Relationslesungen und ihre Einrichtung sind gemäß Wellenplan bei slice-061/slice-566. Die Positionsableitung in diesem Slice gilt für das auslösende Objekt. |
| e), h): derselbe verlassene Branch nach Rückwechsel bei Replay, relevanter Eigenänderung oder irrelevanter Fremdänderung; Gegenfälle relevante Fremdänderung und anderer Branch | Bestehende `ProcessWegwechselTest`-Fälle plus Eigenänderung. Auf PostgreSQL den gespeicherten Stand erneut einlesen und zeigen, dass O auch ohne jetzt betroffene hinzugekommene Identität gewählt bleibt. Replay vervielfacht weder Beleg noch Wirkung. |
| g), h): erforderlicher Positions-, Weg- oder Entscheidungsbeleg fehlt; regulär gelöschte Ereignisversion und temporärer Lesefehler als Abgrenzung | Bei dauerhaftem Belegmangel kein Befehl, NO_EFFECT-Erfolg, Command-Eintrag oder Folgeinstanz. FAILED mit wertfreiem Audit `PROVENANCE_MISSING` und `EVALUATION_ERROR` ohne Wiederholung. Die vorhandenen Fälle für gelöschte Version und wiederholbaren Lesefehler behalten ihre Ausgänge. |

Für die Rot-Proben am committeten Stand eignen sich die Übernahme eines allein in N erreichbaren Literals,
das Abschneiden der Fremdherkunft an der ersten Eigenschreibung und das Öffnen des Branches durch eine
Eigenänderung. Die jeweils zugehörige Zelle oben nennt das fachliche Orakel. Der frische E2E-Lauf folgt
der Closure-Pflicht aus §2.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) und
[slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Belege verlangen eine neue Form von
  `ProcessWriteProvenance` mit Upgrade gespeicherter Herkunft; das wird ein eigener Slice davor.

- `in-progress` → `open` (Unterbrechung des Laufs): Der Operator entscheidet nach Inkrafttreten dieses Triggers
  ausdrücklich über die Aussetzung und lässt die Priorität der Wiederaufnahme offen. Voraussetzung dafür ist,
  dass die unabhängige Verifikation F-1 als offen führt und die unabhängige Prüfung des vorgeschlagenen
  produktiven Herkunftsvertrags keinen vollständigen ausführbaren Abnahmeweg bestätigt.
- Vor der Rückführung verankert der Planner hier den tatsächlichen Beschluss, den letzten Verifikationsbericht
  mit dessen Prüfstand, die unabhängige Beurteilung des Abnahmewegs und die erhaltene Zweigspitze. Die Berichte
  bleiben über ihren Pfad und den dazugehörigen Commit im erhaltenen Zweig auflösbar.
  Zweig, Arbeitsbaum und Belege bleiben erhalten. Die DoD und die Zuständigkeit für den Befund bleiben bei diesem
  Slice. Die Reservierung der Schreibpfade endet mit der Rückführung; der Planner setzt `Verantwortlich:` auf
  `—` und benennt die bisherige Verantwortung im Beschlussbeleg.
- Wiederaufnahme nach einer solchen Unterbrechung: Der Verantwortliche benennt einen konkret verfügbaren
  und unabhängig bestätigten vollständigen Abnahmeweg für F-1. Nach Priorisierung
  gelten der Starttrigger oben, der Abgleich der tatsächlichen Schreibpfade, ein freier Lauf und der Anspruch
  auf `main`. Die Verifikation entscheidet später am integrierbaren Stand über den Befund.

**Rückführungsgrund (2026-12-21).** Die ausdrückliche Freigabe des Operators umfasst die Umplanung
und die Rückführung nach Wirksamwerden des Trigger-Commits `61a0563f9`; die Wiederaufnahme bleibt offen.
Bisher verantwortlich: Codex (Implementer), Zweig `slice-545`, erhaltene Spitze `2e044c0fa`.
F-1 ist offen gemäß den Berichten im Verzeichnis `docs/reviews/` des erhaltenen Zweigs:
`2026-12-20-slice-545-rollenvergabe-nachverifikation.md` und
`2026-12-21-slice-545-stufe3-verifikation.md` (Prüfstand `c90905b1d`, Bericht in `61fa48af6`).
`2026-12-21-slice-545-abnahmeweg-review.md` (`2e044c0fa`) bestätigt die fehlende
vollständige Abnahmemöglichkeit für den Herkunftsvertrag. Der Worktree bleibt für die Wiederaufnahme erhalten.

**Wiederaufnahme (2026-12-21).** Der Operator hat den gemeinsam nachgeprüften Entwurf der wertgebundenen
Herkunft R2 und die Wiederaufnahme freigegeben. Der Bericht
`2026-12-21-slice-545-wertgebundene-herkunft-nachschau.md` im Reviewverzeichnis des wiederaufzunehmenden Zweigs
bestätigt die konkrete Vor-Bau-Machbarkeit des vollständigen Bau- und Nachweisplans.
Der neue Bauauftrag folgt der angenommenen Spezifikation; §3 wird vor der Produktänderung auf die im
gemeinsam geprüften Entwurf ausgewiesene Datei- und Abnahmeplanung nachgezogen. Unabhängige Beurteilung
der tatsächlich gebauten vollständigen Leistung sowie die bisherige Abnahmepflicht bleiben Teil der Closure;
F-1 bleibt offen. Der erhaltene Zweig wird nach dem Anspruch um den aktuellen Hauptzweigstand ergänzt.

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
