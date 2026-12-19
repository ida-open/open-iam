# Slice slice-555: Folgeinstanz je Elterninstanz und Auslöseereignis bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Scope);
[ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md),
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (fort, außer der Eindeutigkeit in Nr. 6).

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 f) · `SPEC-124` · `SPEC-454` Nr. 11 · gelesen, nicht geändert:
`SPEC-123` (`followUpInstanceId`), `SPEC-446` Nr. 3 f), g), j) (Abfrage am Index, Abbruchzustand, Textvergleich).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-555`

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) löst die Eindeutigkeit der
Folgeinstanz aus [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 6 ab und nennt
unter *Konsequenzen* drei Folgepflichten (Spezifikation, Kern, Fälle); dieser Slice trägt alle drei. Anlass ist der
Befund aus [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md): Am Schritt `revoke` des
Referenzpakets entstehen zwei Folgeinstanzen zum selben Ereignis, und ein nach einem Wegwechsel erneut erreichter
Schritt legt für eine neuere Version keine an.

**Ziel:** Eine Folgeinstanz ist je Mandant, Elterninstanz und Ereigniskennung der gesperrten Version eindeutig —
Spezifikation, Kern, Bestands-Upgrade und Fälle sagen und tun dasselbe.

Im Einzelnen:

- **Spezifikation (Teil A, Architect, vor dem Code):** `SPEC-401` Nr. 4 f) nennt die Eindeutigkeit je Mandant,
  Elterninstanz und Ereigniskennung der gesperrten Version; `SPEC-124` streicht „je Mandant und `followUpOf`
  eindeutig“ und sagt, dass `followUpOf` den Schritt der ersten Anlage nennt; `SPEC-454` Nr. 11 nennt den `start_key`
  `["followUp", parentInstanceId, triggerEventId]`, das Upgrade bestehender Folgezeilen samt Kollisionsregel und die
  Feldbeschreibung von `followUpOf` („Elterninstanz und Schritt der ersten Anlage“).
- **Kern** (`blf-process`): `StartKey.followUp(parentInstanceId, triggerEventId)`; `insertFollowUp` bildet den
  Schlüssel aus der Ereigniskennung der gesperrten Version und entscheidet über das Bestehen am `start_key`, nicht an
  der daraus abgeleiteten `instanceId` ([ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md)
  Nr. 1 und Nr. 4).
- **PostgreSQL:** der Nachschritt, der bestehende Folgezeilen an den neuen Schlüssel bindet, mit der Kollisionsregel
  aus Teil A; der Fall „wiederholte Einfügung derselben Folgeanlage“ nach `SPEC-454` Nr. 11 mit derselben
  Elterninstanz und demselben Ereignis aus einem zweiten Schritt.
- **Fälle:** Zwei Befehlsschritte bei derselben gesperrten Version legen genau eine Folgeinstanz an, `followUpOf`
  nennt den ersten Schritt, das Audit des zweiten nennt keine `followUpInstanceId`; der Fall im Referenzpaket (`revoke`
  nach dem Wechsel) kippt auf genau eine Folgeinstanz; neu: ein nach dem Wegwechsel erneut erreichter Schritt bei
  neuerer Version legt eine zweite Folgeinstanz zum neuen Ereignis an.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Alternative D der ADR (Eindeutigkeit je Mandant, Definition und Ereignis über Elterninstanzen hinweg) —
  [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) verwirft sie, weil die zuerst
  angelegte Folgeinstanz mit ihrer kleineren Urhebermenge die Prüfung auf eigene Vorteile schwächte; nur ihr
  Re-Evaluierungs-Trigger öffnet sie wieder.
- Zwei Folgeinstanzen zum Ereignis von V2 aus einer Kette (Folgeinstanz zu V1 legt eine zu V2 an, die Elterninstanz
  ebenfalls) — die ADR nimmt sie unter *Konsequenzen* als Grenze hin; ein Fall, der sie verhindert, setzte D um.
- Zusammenführen doppelter Bestandszeilen beim Upgrade — die ADR Nr. 3 lässt die übrigen Zeilen mit ihrem alten
  Schlüssel zu Ende laufen; das Upgrade löscht und beendet keine Instanz und ergänzt weder Ereignisversion noch Urheber.
- Koexistenz von Folgeinstanz und gewöhnlicher Instanz desselben Ereignisses — entschieden in
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), von
  [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) ausdrücklich nicht berührt.
- Auslöser, Urheber, Korrelationssperre und Audit-Form der Folgeinstanz (`SPEC-401` Nr. 4 f) übrige Sätze,
  `SPEC-123`) — sie bleiben; der Slice ändert allein Schlüssel und Bestehensprüfung.
- Eigenänderungen der Instanz und `fieldDependencies` —
  [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Teil A — Spezifikation vor dem Code.** Der Architect beantwortet die Fragen aus §3 *Teil A* in
      `spec/specification.md` (`SPEC-401` Nr. 4 f), `SPEC-124`, `SPEC-454` Nr. 11 samt Kollisionsregel und Tabelle der
      Felder); der Commit liegt vor dem ersten Code-Commit, und Spezifikation, Sicht und
      [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) widersprechen sich nicht.
- [x] **Kern und Fälle in `make test`.** `StartKey.followUp` und `insertFollowUp` folgen
      [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 1 und Nr. 4; die Fälle der
      Zustandstabelle in §3 sind grün, darunter: zwei Befehlsschritte bei derselben gesperrten Version — genau eine
      Folgeinstanz, `followUpOf` nennt den ersten Schritt, das Audit des zweiten keine `followUpInstanceId`; erneut
      erreichter Schritt nach dem Wegwechsel bei neuerer Version — zweite Folgeinstanz zum neuen Ereignis; eine
      übernommene Bestandszeile mit alter Kennung und neuem Schlüssel verhindert eine zweite Anlage; Replay und
      Rollback legen keine an. Der Referenzpaket-Fall (`revoke` nach dem Wechsel) erwartet genau eine Folgeinstanz,
      im Kern-Fall und im Fall von `make e2e-embedded`.
- [x] **PostgreSQL in `make integration-test-blf-persistence-postgresql`.** Die wiederholte Einfügung derselben
      Folgeanlage aus einem zweiten Schritt (gleiche Elterninstanz, gleiches Ereignis) scheitert an
      `(tenant_id, start_key)`; eine Folgeanlage zu einem anderen Ereignis derselben Elterninstanz gelingt. Der
      Nachschritt des Upgrades bindet Bestandsfolgezeilen an den neuen Schlüssel, bei zwei und bei drei Zeilen mit
      demselben neuen Schlüssel genau eine nach der Regel aus Teil A, ohne Instanz zu löschen oder zu beenden, ohne
      gewöhnliche Zeilen zu berühren; ein zweiter Lauf ändert nichts.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit, nach Teil A, je Satz der dann geltenden
      Fassung von `SPEC-401` Nr. 4 f), `SPEC-124` (Eindeutigkeit, `followUpOf`) und `SPEC-454` Nr. 11 (Schlüssel,
      Upgrade, Kollisionsregel, Belegsatz) den Ausgang: Zelle mit Fall, Probe mit Träger oder Ausnahme mit Grund. Die
      Zustandstabelle in §3 ist der Ausgangspunkt; Teil A kann Zellen hinzufügen.
- [x] Mutationen: Jede Mutation aus §3 ist in einer Wegwerfkopie des committeten Stands gefahren und rot; Ergebnis
      je Mutation in §3 (Tabelle „Mutationsproben“).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [x] E2E an der Closure nach `SPEC-542` Anm. 10 Nr. 7 (der Diff ändert den Fall
      `ProzessStandwahlPostgresTest` unter `referenzanwendung/`): jedes E2E-Target nach Nr. 1 einmal, nacheinander,
      auf dem Stand, der nach `main` geht; Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: die
      [Anleitung zum Registry-Upgrade](../../../referenzanwendung/registry-text-upgrade.md) nennt den Nachschritt für
      Bestandsfolgezeilen und seine Kollisionsregel;
      [`harness/sensors/integration-test.md`](../../../../harness/sensors/integration-test.md) nennt die neuen Fälle
      der Einheit (AGENTS.md §4); [`docs/user/regelpakete.md`](../../../user/regelpakete.md) sagt, dass je
      Elterninstanz und Ereignis höchstens eine Folgeinstanz entsteht.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### Teil A — Fragen an den Architect (vor dem Code)

Der Architect entscheidet in der Spezifikation; der Implementer beginnt erst mit dem Commit von Teil A. Die Fragen
stehen mit ihrer Entscheidung; keine weicht von
[ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) ab, die Spezifikation trägt sie in
`SPEC-401` Nr. 4 f), `SPEC-124` und `SPEC-454` Nr. 11. Die Sicht (`spec/architecture.md`, `ARC-004`) nennt weder
Schlüssel noch Eindeutigkeit der Folgeinstanz und bleibt unverändert.

1. **Kollisionsregel beim Upgrade** (ADR Nr. 3: „nach einer deterministischen Regel der Spezifikation“).
   **Entscheidung: a) die kleinste `instance_id`**, als vorzeichenlose Folge der 16 Bytes (die Ordnung des Adapters
   und des Doubles nach `SPEC-446` Nr. 3 f); in PostgreSQL der Vergleich von `uuid`). Trägt schon eine Zeile des
   Mandanten den neuen Schlüssel, erhält ihn keine weitere.
   - Warum nicht b): Der Nachschritt bräuchte die Definition aus dem Regelpaket, und nach einem Wegwechsel zurück ist
     „der erste Schritt“ nicht eindeutig; die Rückführung nach `next` aus §4 tritt damit nicht ein. c) hat keinen
     Bestand, d) widerspricht ADR Nr. 3.
   - Warum a) trägt: Welche Zeile den Schlüssel trägt, wirkt allein darauf, dass zu Elterninstanz und Ereignis keine
     weitere angelegt wird; jede kollidierende Zeile hat dieselbe Elterninstanz, dasselbe Ereignis und dieselbe
     Herkunftsart, `followUpOf` jeder Zeile bleibt ihre eigene erste Anlage. Eine fachliche Reihenfolge brächte also
     keine andere Wirkung.
   - Folge für Upgrade und Fall: Zelle 9 prüft bei zwei und drei Zeilen, dass die kleinste Kennung gewinnt (Mutation:
     größte); Zelle 12 und 13 neu.
2. **Ort und Lauf des Nachschritts.** **Entscheidung: ein eigener Nachschritt** neben
   `postgresql-process-start-key.sql` (Name nach Wahl des Implementers, etwa `postgresql-process-follow-up-key.sql`),
   ohne Schemapaar.
   - Erkennung: jede Zeile mit `follow_up_of`, in jedem Status (auch eine beendete Folgeinstanz deckt ihr Ereignis
     ab), deren `start_key` nicht der neue Schlüssel aus `follow_up_of.instanceId` und `trigger_event_id` ist. Die
     Form des alten Schlüssels wird nicht geparst.
   - Idempotenz: Eine Zeile mit dem neuen Schlüssel ist kein Kandidat, und ein belegter neuer Schlüssel wird nicht
     vergeben; ein zweiter Lauf ändert darum nichts, auch nicht nach Anlagen des neuen Kerns.
   - Sperre und Reihenfolge: `LOCK TABLE blf_process_instance IN ACCESS EXCLUSIVE MODE` in derselben Transaktion,
     bei angehaltener Anwendung; nach dem Nachschritt der gewöhnlichen Schlüssel, wenn beide laufen (der bindet nur
     `start_key IS NULL`, Zeilen ohne `follow_up_of`), und vor dem ersten Schritt des neuen Kerns. Ein Bestand, der
     den Startschlüssel schon hat, fährt allein den neuen Nachschritt.
   - Die Textform des Schlüssels entsteht wie im bestehenden Nachschritt mit `to_json`; die Kennung aus
     `follow_up_of` steht in Kleinschreibung wie im Kern.
   - Folge für Doku: die Anleitung zum Registry-Upgrade nennt den Nachschritt, seinen Zeitpunkt, die Regel und die
     Folge eines Kerns, der vor ihm läuft.
   - Kein Wächter gegen einen Kern vor dem Nachschritt (Spec-Review F-3): Das Merkmal „Nachschritt offen“ (eine
     Folgezeile mit fremdem Schlüssel, deren Folgeschlüssel frei ist) ließe sich nur mandantenübergreifend über die
     ganze Tabelle prüfen und bräuchte einen eigenen Initialisierungsschritt. Die Folge ist begrenzt: je übersehener
     Bestandszeile und Ereignis höchstens eine weitere Folgeinstanz, dieselbe Art Doppelung, die der Bestand schon
     trägt und ADR Nr. 3 zu Ende laufen lässt. `SPEC-454` Nr. 11 nennt die Folge, `SPEC-124` bestimmt die zulässigen
     weiteren Folgeinstanzen über das Merkmal des Schlüssels.
3. **Bestehen am `start_key`.** **Entscheidung: Abfrage** mit `RecordStore.find` am Index
   `blf_process_instance_start` (`equals` = `[startKey]`, `limit` 1, ohne Sperre) vor der Einfügung. Ohne Sperre
   genügt, weil Folgeschlüssel einer Elterninstanz allein ihre Schritte anlegen und jeder davon die Elterninstanz
   `EXCLUSIVE` hält (`SPEC-454` Nr. 11). Die Abweisung der Einfügung scheidet aus: Nach `RecordViolation` lässt sich
   die Transaktion allein zurückrollen (`SPEC-446` Nr. 3 g)), der Commit des Befehls ginge verloren.
   - Folge für Code: `records.get` über die abgeleitete Kennung entfällt als Bestehensprüfung; eine dennoch auftretende
     `RecordViolation` bleibt ein Fehler des Schritts, kein Bestehen.
   - Folge für Fall: Zelle 4 (Mutation: Prüfung über die abgeleitete Kennung) und Zelle 14 neu.
   - Ort der Mutation „Bestehen über abgefangene Einfügung“ (Spec-Review F-1): der Ersatz-Speicher in
     `StandwahlFixture.kt` bildet den eindeutigen Index `blf_process_instance_start` nach `SPEC-446` Nr. 3 g) nach —
     eine Einfügung mit belegtem `start_key` wirft `RecordViolation` mit dem Namen des Index, und die Transaktion
     lässt sich danach allein zurückrollen: `execute` stellt den Stand vor ihr wieder her und wirft, auch wenn die
     Arbeit die Verletzung abgefangen hat. Damit wird Zelle 2 in U rot (der Commit des zweiten Schritts bleibt aus).
     Das gebundene Double des Testkits hält diesen Zustand nicht (`MemoryUnitOfWork` schreibt nach einer abgefangenen
     Ausnahme fest); es dafür zu erweitern, träfe jeden Nutzer des Doubles und gehört nicht in diesen Slice. Die
     Integrationseinheit der Persistenz führt den Kern nicht aus. Unter PostgreSQL trägt den Weg zusätzlich der
     Referenzpaket-Fall in `make e2e-embedded` (Zelle 2, D), ohne Mutation.
   - Abweichung von der Regel zum gebundenen Double (`.claude/commands/implement-slice.md`, seit
     wave-012-teststufen; Spec-Nachschau N-2): `StandwahlFixture` und `ProcessKernelFixture` sind eigene Fakes von
     `RecordStore` und `UnitOfWork` und fahren die Vertragsfälle des Testkits nicht. Grund:
     [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
     Nr. 2 b) deckt keine Kante aus einem Kern-Modul zu den Test-Fixtures, und die Fälle von `blf-process` laufen im
     eigenen Test-Task. Der Zustand bestand vor diesem Slice; der Slice erweitert die Fakes allein um `find` am Index
     `blf_process_instance_start` und, in `StandwahlFixture`, um dessen Eindeutigkeit mit dem Abbruchzustand nach
     `SPEC-446` Nr. 3 g). Der Abbruchzustand ist damit allein für diesen Index nachgebildet; das ist die Grenze der
     Fakes, ihr KDoc nennt sie. Ein eigener Träger für die Fakes entsteht nicht: Die Wirkung unter PostgreSQL trägt
     Zelle 2 (D).
   - Träger für das gebundene Double (Spec-Nachschau N-1): Kein offener Slice hält `SPEC-446` Nr. 3 g) in einem
     Vertragsfall (gesucht in `open/`, `next/`, `in-progress/` nach Abbruchzustand, Rückrollen und `MemoryUnitOfWork`;
     [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
     betrifft die Fälle des PostgreSQL-Adapters, nicht das Double).
     [slice-557](../in-progress/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md) trägt den Vertragsfall
     und den Abbruchzustand des Doubles; dieser Slice hängt nicht von ihm ab.
4. **Kennung einer neuen Folgeinstanz.** **Entscheidung: bleibt abgeleitet** aus Mandant und neuem `start_key`
   (`UUID.nameUUIDFromBytes("<tenant>|<startKey>")`, Version 3). Die Spezifikation legt die Ableitung nicht fest; sie
   sagt allein, dass die Kennung nicht über das Bestehen entscheidet und eine übernommene Bestandszeile ihre behält.
   - Folge für Code: allein der Eingang `startKey` ändert sich. Folge für Fall: `ProcessStandwahlTest` rechnet die
     erwartete Kennung aus dem neuen Schlüssel.
   - Akzeptiertes Negativ: Ein alter Schlüssel `["followUp", P, stepId]` einer verbliebenen Bestandszeile fiele nur
     dann mit einem neuen zusammen, wenn eine `stepId` die Textform einer späteren Ereigniskennung wäre; die Folge
     wäre allein, dass zu diesem Ereignis keine Folgeinstanz entsteht. Kein Fall, kein Folge-Slice.

### Dateien

Messbefehl für den Bestand der Fälle zur Folgeinstanz (auf dem Stand nach dem Merge von slice-544):
`git grep -n -i 'folgeinstanz\|followUp\|Folgeanlage' -- '*Test.kt' '*Fixture.kt'`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update (Architect, Teil A) | `SPEC-401` Nr. 4 f), `SPEC-124`, `SPEC-454` Nr. 11, Folgepflicht Spezifikation der ADR |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt` | update | `StartKey.followUp(parentInstanceId, triggerEventId)` und sein KDoc |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStep.kt` | update | `insertFollowUp`: Schlüssel aus der Ereigniskennung der gesperrten Version, Bestehen am `start_key` nach Teil A Frage 3, KDoc |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Konstante `START_INDEX` für den Index `blf_process_instance_start`, die `insertFollowUp` und die Ersatz-Speicher nennen |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstancesTest.kt` | update | Textform des neuen Schlüssels (`SPEC-454` Nr. 11) |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahlTest.kt` | update | „Folgeinstanz bleibt eindeutig“ auf die neue Achse (übernommene Bestandszeile mit alter Kennung und neuem Schlüssel, Zelle 4); „hinzugekommene Identitaet waehlt O und legt die Folgeinstanz an“ mit Schlüssel und Kennung aus dem neuen Schlüssel (Zelle 1); neu: „zweiter Befehlsschritt bei derselben gesperrten Version legt keine zweite Folgeinstanz an“ (Zelle 2, 14) ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary) |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessWegwechselTest.kt` | update | neu: „erneut erreichter Schritt legt bei neuerer Version eine zweite Folgeinstanz an“ (Zelle 3); „Befehl nach dem Wegwechsel legt bei derselben Version keine zweite Folgeinstanz an“, der Kern-Fall zum Referenzpaket-Fall `revoke` (Zelle 2) |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/StandwahlFixture.kt` | update | `find` am Index `blf_process_instance_start`; eindeutiger Index mit `RecordViolation` und Transaktion danach allein zurückrollbar (`SPEC-446` Nr. 3 g), Teil A Frage 3); Definition `ZWEI_BEFEHLE`; `anlage` liest Herkunft, Schlüssel und Ereignisgrundlage einer Zeile |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernelFixture.kt` | update | `find` am Index `blf_process_instance_start`, sonst liefert die Bestehensprüfung dort nie einen Treffer |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | `revoke` nach dem Wechsel: genau eine Folgeinstanz statt zwei, KDoc nachgezogen; E2E-Auslöser |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/resources/META-INF/open-iam/postgresql-process-follow-up-key.sql` (Nachschritt nach Teil A Frage 2) | neu | Bindung der Bestandsfolgezeilen an den neuen Schlüssel mit Kollisionsregel |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/NeutralesUpgradeIntegrationTest.kt` | update | bestehender Fall mit dem Folgeschlüssel aus Elterninstanz und Ereignis; neu: wiederholte Einfügung derselben Folgeanlage aus zweitem Schritt; anderes Ereignis gelingt; Upgrade mit Kollision zu zwei und drei Zeilen, ohne Kollision, gewöhnliche Zeile unberührt, zweiter Lauf |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Nachschritt, sein Zeitpunkt und die Kollisionsregel für den Betreiber; die Folge eines Kerns, der vor dem Nachschritt läuft (`SPEC-454` Nr. 11) |
| `harness/sensors/integration-test.md` | update | neue Fälle der Einheit `blf-persistence-postgresql` (AGENTS.md §4) |
| `harness/README.md` | update | Zeile von `make integration-test-blf-persistence-postgresql` in §Sensors nennt die neuen Fälle (AGENTS.md §4) |
| `docs/user/regelpakete.md` | update | höchstens eine Folgeinstanz je Elterninstanz und Ereignis |
| `docs/developer/spec-abdeckung.md`, `stempel/*` | update (erzeugt) | Matrix aus `make spec-abdeckung`, Stempel der Läufe |

### Zustandstabelle (nach Teil A)

Achsen aus dem Wortlaut von [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 1
bis 4 und `SPEC-401` Nr. 4 f): Schritt (erster · weiterer · erneut erreichter), gesperrte Version (dieselbe ·
neuere), vorhandene Zeile (keine · neuer Schlüssel · übernommene Bestandszeile mit alter Kennung), Lauf (Commit ·
Replay · Rollback); Upgrade: Zeilen je neuem Schlüssel (eine · zwei · drei), Zeilenart (Folge · gewöhnlich), Lauf
(erster · zweiter); nach Teil A dazu Status der Folgezeile (laufend · beendet) und neuer Schlüssel (frei · belegt).
U = `make test`, I = `make integration-test-blf-persistence-postgresql`, D = `make e2e-embedded`.

| # | Zustand | Erwartung | Fall | Mutation (muss rot werden) |
|---|---|---|---|---|
| 1 | erster Schritt, keine Zeile | Folgeinstanz mit Schlüssel `["followUp", parent, triggerEventId]`, `followUpOf` mit diesem Schritt, Audit nennt `followUpInstanceId` | U | Schlüssel mit `stepId` statt Ereigniskennung |
| 2 | weiterer Schritt, dieselbe gesperrte Version | keine zweite Folgeinstanz, `followUpOf` unverändert, Audit ohne `followUpInstanceId` | U (neu), D Referenzpaket `revoke` | Audit nennt die Kennung auch bei bestehender Folgeinstanz; zweiter Schritt überschreibt `follow_up_of` |
| 3 | erneut erreichter Schritt, neuere Version | zweite Folgeinstanz zum neuen Ereignis | U (neu) | Schlüssel aus der Ereignisversion der Elterninstanz statt der gesperrten |
| 4 | übernommene Bestandszeile: alte Kennung, neuer Schlüssel | keine zweite Anlage | U (neu) | Bestehensprüfung über die abgeleitete `instanceId` statt `start_key` |
| 5 | Replay, Rollback | keine Folgeinstanz, kein neuer Wiederholungsschlüssel | U (bestehend, nachgezogen) | — bestehende Mutationen aus slice-543 und slice-544 gelten fort |
| 6 | PostgreSQL: zweite Einfügung, gleiche Elterninstanz und Ereignis | scheitert an `(tenant_id, start_key)` | I | Index ohne `start_key` (Fixture) |
| 7 | PostgreSQL: andere Ereigniskennung derselben Elterninstanz | gelingt | I | — Gegenprobe zu 6 |
| 8 | Upgrade: eine Folgezeile | neuer Schlüssel, Kennung bleibt; der Text gleicht buchstabengenau (`SPEC-446` Nr. 3 j)) dem von `CanonicalJson.write(listOf("followUp", parent, trigger))`, demselben Schreiber und derselben Liste wie `StartKey.followUp` (dessen Textform hält `ProcessInstancesTest`, Zelle 1); danach scheitert die Einfügung einer Folgeanlage mit diesem Schlüssel an `(tenant_id, start_key)` | I | Nachschritt ausgelassen; Leerzeichen nach dem Komma im SQL. Die Mutation „Kennung ohne Kleinschreibung“ entfällt: `follow_up_of.instanceId` schreibt allein der Kern, mit `UUID.toString()` in Kleinschreibung, und `trigger_event_id` liegt in `uuid` und wird als Text klein ausgegeben; eine Bestandsform mit Großschreibung entsteht nicht. |
| 9 | Upgrade: zwei und drei Zeilen, ein neuer Schlüssel | genau eine trägt ihn nach Teil A Frage 1, die übrigen behalten den alten, keine gelöscht oder beendet | I | Regel umgekehrt; Übrige gelöscht; Status geändert |
| 10 | Upgrade: gewöhnliche Zeile | unberührt | I | Filter auf Folgezeilen entfernt |
| 11 | Upgrade: zweiter Lauf | keine Änderung | I | Nachschritt bindet bei jedem Lauf neu (Kollision kippt) |
| 12 | Upgrade: neuer Schlüssel schon von einer Zeile getragen (vom Kern angelegt, auch wenn der Kern vor dem Nachschritt lief) | keine weitere Zeile erhält ihn, beide laufen zu Ende | I | Bedingung „Schlüssel frei“ entfernt |
| 13 | Upgrade: beendete Folgezeile (`COMPLETED`/`FAILED`) | erhält den neuen Schlüssel, Status bleibt | I | Filter auf `RUNNING` |
| 14 | Kern: Bestehen über `find` am Index, Elterninstanz gesperrt | kein Abbruch der Transaktion, Commit des Befehls bleibt | U (Zelle 2 und 4; Ersatz-Speicher nach Teil A Frage 3) | Bestehen über abgefangene Einfügung |
| 15 | Upgrade: derselbe Folgeschlüssel in den Mandanten A und B, ohne Träger und mit Träger in A | in jedem Mandanten erhält ihn seine Zeile; der Träger in A sperrt ihn allein in A | I | `tenant_id` aus `DISTINCT ON` entfernt; `tenant_id` aus `NOT EXISTS` entfernt |
| 16 | Upgrade: `follow_up_of` ohne `instanceId` oder mit JSON-`null` (Form, die der Kern nicht schreibt) | Zeile behält ihren Schlüssel | I | Filter `follow_up_of IS NOT NULL` statt `follow_up_of ->> 'instanceId' IS NOT NULL` |

### Satztabelle (nach Teil A)

Je Satz der geltenden Fassung, soweit Teil A ihn geändert hat; Zellen aus der Zustandstabelle.

| Stelle | Satz | Ausgang |
|---|---|---|
| `SPEC-401` Nr. 4 f) | Eindeutigkeit je Mandant, Elterninstanz und Ereigniskennung der gesperrten Version | Zelle 1, 6 |
| `SPEC-401` Nr. 4 f) | weiterer Schritt bei derselben gesperrten Version legt keine zweite an | Zelle 2 |
| `SPEC-401` Nr. 4 f) | anderer oder erneut erreichter Schritt bei neuerer Version legt die zu deren Ereignis an | Zelle 3 |
| `SPEC-401` Nr. 4 f) | `followUpOf` nennt den Schritt der ersten Anlage und bleibt unverändert | Zelle 1, 2 |
| `SPEC-401` Nr. 4 f) | `followUpInstanceId` allein im anlegenden Commit | Zelle 1, 2 |
| `SPEC-124` | Anlage je Mandant, Elterninstanz und `triggerEventId` eindeutig; Anlageschlüssel, nicht Kennung | Zelle 2, 4 |
| `SPEC-124` | weitere zum selben Ereignis allein mit `start_key` ungleich ihrem Folgeschlüssel | Zelle 9, 12 |
| `SPEC-454` Nr. 11 | Schlüssel `["followUp", parentInstanceId, triggerEventId]` | Zelle 1 (Textform in `ProcessInstancesTest`) |
| `SPEC-454` Nr. 11 | Bestehen per `find` ohne Sperre; Abweisung der Einfügung ist keine Prüfung | Zelle 4, 14 |
| `SPEC-454` Nr. 11 | Nachschritt: Zeilen mit `follow_up_of` in jedem Status | Zelle 8, 10, 13 |
| `SPEC-454` Nr. 11 | kleinste `instance_id`; belegter Schlüssel wird nicht vergeben; übrige laufen zu Ende | Zelle 9, 12 |
| `SPEC-454` Nr. 11 | zweiter Lauf ändert nichts | Zelle 11 |
| `SPEC-454` Nr. 11 | Lauf bei angehaltener Anwendung, eine Transaktion, nach dem gewöhnlichen Nachschritt | Ausnahme: Betriebsanweisung, kein Fall; getragen von der Anleitung zum Registry-Upgrade |
| `SPEC-454` Nr. 11 | Kern vor dem Nachschritt: weitere Folgeinstanz, deren Schlüssel der Nachschritt nicht vergibt | Zelle 12 (Nachzustand); die Anleitung zum Registry-Upgrade nennt die Folge |
| `SPEC-454` Nr. 11 | Belegsatz PostgreSQL (zweiter Schritt, anderes Ereignis, Nachschritt mit und ohne gleichen Schlüssel) | Zelle 6, 7, 8, 9 |

### Fälle je Zelle

U = `blf-process` (`make test`), I = `NeutralesUpgradeIntegrationTest`
(`make integration-test-blf-persistence-postgresql`), D = `make e2e-embedded`.

| Zelle | Fall |
|---|---|
| 1 | U `ProcessStandwahlTest` „hinzugekommene Identitaet waehlt O und legt die Folgeinstanz an“; Textform in `ProcessInstancesTest` „start_key ist das kanonische JSON-Array beider Anlagearten“ |
| 2 | U `ProcessStandwahlTest` „zweiter Befehlsschritt bei derselben gesperrten Version legt keine zweite Folgeinstanz an“; U `ProcessWegwechselTest` „Befehl nach dem Wegwechsel legt bei derselben Version keine zweite Folgeinstanz an“ (Kern-Fall zu `revoke`); D `ProzessStandwahlPostgresTest` „das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung an P2“ (an der Closure) |
| 3 | U `ProcessWegwechselTest` „erneut erreichter Schritt legt bei neuerer Version eine zweite Folgeinstanz an“ |
| 4 | U `ProcessStandwahlTest` „Folgeinstanz bleibt eindeutig“ (übernommene Bestandszeile, Kennung aus dem alten Schlüssel) |
| 5 | U `ProcessWegwechselTest` „zurueckgerollter Wegwechsel verbraucht keine Zahl“ und die Replay-Fälle, unverändert |
| 15 | I „Nachschritt vergibt den Folgeschluessel je Mandant“ |
| 16 | I „Nachschritt bindet Folgezeilen jedes Status an ihren Folgeschluessel“ (zwei Zeilen ohne Elterninstanz) |
| 6, 7 | I „Folgeanlage aus einem zweiten Schritt scheitert, zu einem anderen Ereignis gelingt sie“ |
| 8, 10, 13 | I „Nachschritt bindet Folgezeilen jedes Status an ihren Folgeschluessel“ |
| 9, 11 | I „Nachschritt vergibt einen Folgeschluessel an die kleinste Kennung, ein zweiter Lauf aendert nichts“ |
| 12 | I „Nachschritt vergibt einen belegten Folgeschluessel nicht“ |
| 14 | U die Fälle der Zellen 2 und 4 am Ersatz-Speicher `StandwahlFixture` |

### Mutationsproben

Gefahren in einer Wegwerfkopie (`git worktree --detach`) des Commits `4c1f35759`, die U-Fälle über
`:blf-process:test` mit `ProcessStandwahlTest`, `ProcessWegwechselTest` und `ProcessInstancesTest`, die I-Fälle über
`:blf-persistence-postgresql:integrationTest` mit `NeutralesUpgradeIntegrationTest`. Beide unveränderten Läufe grün.
Jede Mutation einzeln, danach zurückgesetzt.

| Zelle | Mutation | rot |
|---|---|---|
| 1 | Schlüssel mit `stepId` statt Ereigniskennung | „hinzugekommene Identitaet …“, „Folgeinstanz bleibt eindeutig“, „zweiter Befehlsschritt …“, „Befehl nach dem Wegwechsel …“, „erneut erreichter Schritt …“ |
| 2 | Audit nennt die Kennung der bestehenden Folgeinstanz | „zweiter Befehlsschritt …“, „Befehl nach dem Wegwechsel …“, „Folgeinstanz bleibt eindeutig“ |
| 2 | zweiter Schritt überschreibt `follow_up_of` mit seinem Schritt | „zweiter Befehlsschritt …“, „Befehl nach dem Wegwechsel …“, „Folgeinstanz bleibt eindeutig“ |
| 3 | Schlüssel aus dem Auslöser der Elterninstanz statt der gesperrten Version | „erneut erreichter Schritt …“, „hinzugekommene Identitaet …“, „Folgeinstanz bleibt eindeutig“ |
| 4 | Bestehen über `get` der abgeleiteten Kennung statt `find` am Index | „Folgeinstanz bleibt eindeutig“ |
| 14 | Bestehen über die abgefangene `RecordViolation` der Einfügung | „zweiter Befehlsschritt …“, „Befehl nach dem Wegwechsel …“, „Folgeinstanz bleibt eindeutig“ |
| 6 | Index `blf_process_instance_start` des Fixtures `referenzschema` ohne `start_key` | „Folgeanlage aus einem zweiten Schritt …“ (und die drei Nachschritt-Fälle) |
| 8 | Nachschritt ausgelassen (`UPDATE` entfernt) | „Nachschritt bindet …“, „… kleinste Kennung …“ |
| 8 | Leerzeichen nach dem Komma im SQL-Schlüssel | „Nachschritt bindet …“, „… kleinste Kennung …“, „… belegten Folgeschluessel nicht“ |
| 9 | Regel umgekehrt (`instance_id DESC`) | „… kleinste Kennung …“ |
| 9 | übrige Zeilen gelöscht | „… kleinste Kennung …“, „… belegten Folgeschluessel nicht“ |
| 9 | Status der übrigen Zeilen geändert | „… kleinste Kennung …“, „… belegten Folgeschluessel nicht“ |
| 10 | Filter auf Folgezeilen entfernt | „Nachschritt bindet …“ |
| 11, 12 | Bedingung „Schlüssel frei“ (`NOT EXISTS`) entfernt: der zweite Lauf vergibt den Schlüssel erneut | „… kleinste Kennung …“ (zweiter Lauf), „… belegten Folgeschluessel nicht“ |
| 13 | Filter auf `RUNNING` | „Nachschritt bindet …“ |
| 15 | `tenant_id` aus `DISTINCT ON` und `ORDER BY` entfernt | „Nachschritt vergibt den Folgeschluessel je Mandant“ |
| 15 | `tenant_id` aus `NOT EXISTS` entfernt | „Nachschritt vergibt den Folgeschluessel je Mandant“ |
| 16 | Filter `follow_up_of IS NOT NULL` statt `follow_up_of ->> 'instanceId' IS NOT NULL` | „Nachschritt bindet …“ |

Zelle 5 ohne neue Mutation (bestehende Proben aus slice-543 und slice-544). Grenze zu Zelle 5: Kein Fall zählt nach
einem Replay die Folgeinstanzen; dass ein Replay keine anlegt, trägt allein, dass der Replay-Pfad die Standwahl und
damit `insertFollowUp` nicht erreicht („Replay ohne Standwahl“, „Replay nach Rueckwechsel bleibt bei O“). Der Zustand
bestand vor dem Slice. Zelle 7 ist die Gegenprobe zu 6. Die Mutation „Kennung ohne Kleinschreibung“ entfällt nach
Zelle 8; das `lower` im Nachschritt hält kein Fall. Zelle 16 schließt die Form `follow_up_of` ohne `instanceId` aus dem
Nachschritt aus; ohne den Ausschluss setzte er `start_key` dieser Zeile auf SQL-NULL.
Die Mutationen der Zellen 1 bis 4 und 14 liefen nach dem Umbau von „Folgeinstanz bleibt eindeutig“ auf eine echte
Bestandsfolgezeile erneut; die Spalte „rot“ nennt diesen Lauf.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): alle drei Bedingungen —

- [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) steht auf `Accepted` (der
  Statuskopf der ADR);
- [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) liegt in `done/` und ist auf `main`
  gemergt — er ändert dieselben Dateien und schreibt den Referenzpaket-Fall, den dieser Slice kippt;
- kein Slice in `in-progress/` ändert
  `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStep.kt` (seine
  Datei-Tabelle in §3 nennt die Datei).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Teil A Frage 1 fällt auf b) und verlangt die Definition im Nachschritt; dann geht
  der Nachschritt samt Liefer-Punkt 3 in einen eigenen Slice, und dieser behält Teil A und Liefer-Punkt 2.
- `in-progress` → `open` (blockiert): Teil A Frage 1 fällt auf d) (Abbruch des Upgrades); das widerspricht
  [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 3 und wartet auf eine
  Folge-ADR.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte und Pflichten aus §2 abgehakt, Review-Report liegt vor, `make gates` und die E2E-Läufe aus §2 grün
auf dem Stand, der nach `main` geht; die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Integrationsstempel von `blf-persistence-postgresql` wird beim Merge nach `main` von einem parallelen Slice
  derselben Einheit überdeckt (`BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel`) — **Ausgang:** bei
  Closure.
- Der Referenzpaket-Fall liegt im Durchstich; eine Änderung dort verlängert ihn nicht, solange kein Fall mit eigener
  Mandanten-Fixture hinzukommt (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`) — **Ausgang:** bei Closure,
  mit der gemessenen Dauer von `make e2e-embedded`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register.

**Ergebnis.** Eine Folgeinstanz ist je Mandant, Elterninstanz und Ereigniskennung der gesperrten Version eindeutig
([ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 1 bis 4): `StartKey.followUp`
bildet den Schlüssel aus der Ereigniskennung der gesperrten Version, `insertFollowUp` entscheidet über das Bestehen per
`find` am Index `blf_process_instance_start`, `followUpOf` nennt den Schritt der ersten Anlage. Der Nachschritt
`postgresql-process-follow-up-key.sql` bindet Bestandsfolgezeilen an den Folgeschlüssel, bei gleichem Schlüssel die
mit der kleinsten `instance_id`, je Mandant. Der Referenzpaket-Fall (`revoke` nach dem Wechsel) endet unter PostgreSQL
mit genau einer Folgeinstanz.

**Belege.** [Spec-Review](../../../reviews/2026-12-18-slice-555-spec.md),
[Spec-Nachschau](../../../reviews/2026-12-18-slice-555-spec-nachschau.md),
[Code-Review](../../../reviews/2026-12-18-slice-555-code.md),
[Verifikation](../../../reviews/2026-12-18-slice-555-verifikation.md). Die Nachbesserung nach Review und Verifikation
(`14380191b` bis `f006383bf`) hat keine Nachschau; die Closure hat sie lesend gegen die Befunde und `SPEC-454` Nr. 11
geprüft (unten).

**DoD.** `main` ist in `8f7785919` in den Zweig gemergt. Konflikte: `ProcessKernelFixture.kt` (`main` filtert `find`
nach dem Mandanten der Zeile; der Zweig `find` am Index `blf_process_instance_start`) — gelöst mit beiden, der
Startindex filtert jetzt wie der echte Index `(tenant_id, start_key)` auch nach dem Mandanten; `spec/specification.md`
(Historie) — beide Zeilenblöcke behalten; die Matrix neu erzeugt. Danach `make gates` Exit 0, `make umzugsbilanz`
darin Basis `9471ccd59`, Fälle 3101 → 3109, bilanzpflichtig 0, Befunde 0; Stempel in `918602a1e`. `make stempel-check`
Exit 0, „Selbstprobe und Stempel gueltig“, keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` lief nicht.
`make spec-abdeckung` Exit 0, 2682 Fälle mit Kennung, 0 Befunde, Matrix in `69c47d4fa`. Die Ergebnisse der Mutationen
stehen in §3 (Tabelle „Mutationsproben“), jede rot.

**E2E an der Closure** (`SPEC-542` Anm. 10 Nr. 7,
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), nacheinander auf `69c47d4fa`, dem
Stand nach dem letzten Merge von `main`; danach ändern sich nur diese Notiz, die DoD, das Register und die
Planungsdokumente:

| Target | Exit | Fälle | Dauer |
|---|---|---|---|
| `make e2e-embedded` | 0 | 181, keiner rot oder übersprungen; darunter `ProzessStandwahlPostgresTest` 4 mit „das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung an P2“ (Zelle 2, D) | 324 s |
| `make keycloak-e2e-embedded` | 0 | 12 im Lauf `keycloak`, 1 im Lauf `ganzer-weg`, keiner rot | 162 s |

**Nachbesserung gegen Befunde und Spezifikation (Closure, lesend).** Die Zeile in `harness/README.md` §Sensors nennt
„Folgeschlüssel samt Upgrade“ (Code-Review F-1, Verifikation F-1). „Folgeinstanz bleibt eindeutig“ baut eine echte
Bestandsfolgezeile (`follow_up_of` an `assign`, Auslöser und Version der gesperrten Version 2), das KDoc sagt dasselbe
(Code-Review F-2). „Nachschritt vergibt den Folgeschluessel je Mandant“ trennt beide Bedingungen des Mandanten; der
Aufbau rechnet durch: `freiA`/`freiB` erhalten den Schlüssel je in ihrem Mandanten, `altA` bleibt wegen `traegerA`,
`altB` erhält ihn (Code-Review F-4, Verifikation F-4, Zelle 15). Der Filter `follow_up_of ->> 'instanceId' IS NOT NULL`
(Code-Review F-3, Zelle 16) erfasst genau die Zeilen, die `SPEC-454` Nr. 11 nennt: Der Satz bindet „jede Zeile mit
`follow_up_of` … an“ den Folgeschlüssel „aus `follow_up_of.instanceId` und `trigger_event_id`“, und die Feldzeile
bestimmt `followUpOf` als „Elterninstanz und Schritt der ersten Anlage“. Ein Wert ohne `instanceId` oder mit JSON-`null`
nennt keine Elterninstanz, ist also kein `followUpOf` im Sinn der Stelle, und für ihn gibt es keinen Folgeschlüssel,
an den der Satz binden könnte. `trigger_event_id` ist `required` (Schema `blf-process.yaml`), der zweite Teil des
Schlüssels fehlt nie. Ohne den Filter setzte der Nachschritt `start_key` solcher Zeilen auf SQL-NULL, was keine Stelle
zulässt. Der Kern schreibt die Form nicht; Anleitung und Sensor-Beschreibung nennen sie. Keine Abweichung vom Code zur
Spezifikation.

**Befunde und ihr Ausgang.**

- Spec-Review F-1 (Mutation am Ersatz-Speicher nicht beobachtbar): behoben in Teil A; `StandwahlFixture` bildet Index
  und Abbruchzustand nach (`SPEC-446` Nr. 3 g)), Mutation Zelle 14 rot.
- Spec-Review F-2 (Ersatz-Speicher nicht in der Datei-Tabelle): behoben, beide in §3.
- Spec-Review F-3 (Folge eines Kerns vor dem Nachschritt unbenannt): behoben; `SPEC-454` Nr. 11 und die Anleitung zum
  Registry-Upgrade nennen sie, Zelle 12 hält den Nachzustand; kein Wächter, begründet in §3 Teil A Frage 2.
- Spec-Review F-4 (Textform nicht an den Kern gebunden): behoben, Zelle 8 gegen `CanonicalJson`.
- Spec-Review F-5 (Zeitbezug statt Merkmal): behoben, `SPEC-124` nennt das Merkmal des Schlüssels.
- Spec-Nachschau N-1 (gebundenes Double hält den Abbruchzustand nach `RecordViolation` nicht): *weiter offen*,
  außerhalb von §1 (Testkit); Träger
  [slice-557](../in-progress/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md), dessen Ziel den
  Vertragsfall zu `SPEC-446` Nr. 3 g) für Adapter und Double nennt; in
  [wave-004-kern](../wave-004-kern.md) §4 aufgenommen.
- Spec-Nachschau N-2 (eigener Fake ohne Vermerk): behoben, §3 Teil A Frage 3 nennt Abweichung, Grund und Grenze.
- Spec-Nachschau N-3 (Ausnahme an einer Stelle, Gegenstelle unbedingt): behoben in Teil A, `SPEC-401` Nr. 4 f) nennt
  die Bedingung „wenn eine ihren Folgeschlüssel trägt“.
- Spec-Nachschau N-4 (Datei-Tabelle hinter der Entscheidung): behoben.
- Spec-Nachschau N-5 (Mutation ohne erreichbaren Aufbau): behoben, die Mutation entfällt mit Grund in §3 (Zelle 8).
- Code-Review F-1, Verifikation F-1 (Sensor-Zeile): behoben, siehe oben.
- Code-Review F-2 (Aufbau weicht vom KDoc ab): behoben; die Mutationen der Zellen 1 bis 4 und 14 liefen danach erneut
  rot.
- Code-Review F-3 (`follow_up_of` ohne `instanceId`): behoben, Zelle 16 mit roter Mutation.
- Code-Review F-4, Verifikation F-4 (Mandant im Nachschritt ohne Fall): behoben, Zelle 15 mit zwei roten Mutationen.
- Verifikation F-2 (`main` weiter): geschlossen durch Merge, Gates, Stempel, Matrix und E2E oben.
- Verifikation F-3 (kein Fall zählt nach einem Replay die Folgeinstanzen): ohne Fall, mit Begründung: Die Replay-Fälle
  zeigen, dass der Replay-Pfad die Standwahl und damit `insertFollowUp` nicht erreicht (keine Vorbereitung, keine
  Sperre des Objekts, kein Auswahl-Audit); ein Zählen dahinter würde unter keiner Mutation rot, weil eine erreichte
  Bestehensprüfung die vorhandene Folgeinstanz fände. Die Grenze steht in §3. Kein behebbarer Befund offen.

**Risiken aus §6.**

1. Integrationsstempel von `blf-persistence-postgresql` beim Merge nach `main` überdeckt: *entfallen*. `main` hat den
   Stempel seit der Basis nicht geändert (`git diff --name-only HEAD...main` vor dem Merge nennt ihn nicht); nach dem
   Merge ist er gültig. Läuft vor dem Merge nach `main` ein anderer Slice derselben Einheit dort ein, gilt der Merge von
   `main` an der Closure erneut.
2. Dauer der Durchstiche: *entfallen*. Der Slice hängt keinen Fall mit eigener Mandanten-Fixture an; `make e2e-embedded`
   324 s bei 181 Fällen, Fallzahl gleich dem Lauf an der Closure von slice-544.

**Lerneintrag.**

- *Neuer Sensor, mit Träger:* Ein Vertragsfall der Persistenz-Ports hält `SPEC-446` Nr. 3 g) — nach einer abgefangenen
  `RecordViolation` schreibt `execute` nichts fest —, und Adapter und gebundenes Double bestehen ihn. Ohne ihn besteht
  ein Modul, das die Verletzung fängt, `make test` gegen das Double, und unter PostgreSQL geht sein Commit verloren;
  hier fiel es nur auf, weil der eigene Ersatz-Speicher des Kerns den Abbruchzustand nachbilden musste. Träger
  [slice-557](../in-progress/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md).

**Beobachtungs-Register.** `evidence/slice-555.md` angelegt in:

- `BEO-ALL/tragende-stelle-ohne-fall` (Spec-Review F-1, F-4; Code-Review F-3, F-4; Verifikation F-4), verkörpert;
- `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (Spec-Nachschau N-2; Mandant des Startindex beim Merge), verkörpert;
- `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (Spec-Nachschau N-1), verkörpert;
- `BEO-ALL/plan-tabelle-neben-dem-code` (Spec-Review F-2, Spec-Nachschau N-4), verkörpert;
- `BEO-ALL/auslassung-ohne-benennung` (Spec-Review F-3, Verifikation F-3), verkörpert;
- `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` (Spec-Nachschau N-3), verkörpert;
- `BEO-ALL/spezifikation-nennt-planungsstand` (Spec-Review F-5), offen;
- `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (Spec-Nachschau N-5), verkörpert;
- `BEO-ALL/target-zeile-hinter-dem-inhalt` (Code-Review F-1, Verifikation F-1), verkörpert;
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Code-Review F-2), verkörpert;
- `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Verifikation F-2), verkörpert.

Kein Eintrag erreicht mit diesem Slice genau 3×.

**Folge-Slices.** Keiner neu. Träger besteht: slice-557 (Spec-Nachschau N-1, Lerneintrag).

**Was ging anders als geplant:** Nach Review und Verifikation kamen zwei Zellen (15, 16) und die echte
Bestandsfolgezeile in Zelle 4 dazu, ohne Nachschau; die Closure prüfte sie lesend. Der Merge von `main` gab dem
Startindex des Ersatz-Speichers in `ProcessKernelFixture` den Mandanten. Die Closure ging nicht an den Implementer
zurück.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`); berührt sind
`blf-process`, `blf-persistence-postgresql` und der Durchstich der Referenzanwendung, keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register `../observations/BEO-ALL/` durchgegangen; Treffer für `*`:

- `BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel` (offen, 1×) — Risiko in §6.
- `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (offen, 4×) — Risiko in §6.
- `BEO-ALL/abweichung-gedeckt-von-proposed-adr` und `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (beide verkörpert) —
  getragen durch die Start-Bedingung in §4: Der Code weicht von der Eindeutigkeit aus
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 6 erst ab, wenn die ablösende
  Entscheidung angenommen ist.
- `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (verkörpert) — dieser Slice trägt die drei Folgepflichten der ADR.
- `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` — der Referenzpaket-Fall schreibt bisher zwei
  Folgeinstanzen fest; Liefer-Punkt 2 kippt ihn nach Teil A, nicht davor.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
