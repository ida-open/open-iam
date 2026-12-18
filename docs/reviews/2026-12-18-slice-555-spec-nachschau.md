# Review-Report: slice-555 — 2026-12-18 (Nachschau)

**Review-Art:** Nachschau des Spec-Reviews nach MR-005 (Skill §Spec-Review, Budget und Ende Nr. 4): allein die
behobenen Findings F-1 bis F-5 aus `2026-12-18-slice-555-spec.md`, am korrigierten Stand, vor jedem Code. Geprüft
gegen Lastenheft, ADRs, die übrigen Stellen der Spezifikation und den Code, auf den sich eine Begründung stützt.

**Gegenstand:** slice-555, geprüft allein Commit `5bef7d108` auf dem Zweig `slice-555` (Architect nach dem
Spec-Review): `SPEC-124`, `SPEC-454` Nr. 11, Historie; §3 des Plans (Teil A Frage 2 und 3, Dateitabelle, Zellen 8,
12 und 14, Satztabelle).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Vorbericht `2026-12-18-slice-555-spec.md` (F-1 bis F-5); slice-555 §3 auf dem Stand von `5bef7d108`
- [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) (Nr. 1 bis 4, Konsequenzen,
  Re-Evaluierungs-Trigger);
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  (Nr. 2 b), Nr. 3, Kontext zu `S0`)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), alle Absätze und
  Akzeptanzkriterien
- `SPEC-124`, `SPEC-401` Nr. 4 f), `SPEC-446` Nr. 3 g) und j), `SPEC-454` Nr. 11
- Code: `StandwahlFixture` (`records`, `unitOfWork`), `ProcessKernelFixture.find`, `MemoryUnitOfWork` und
  `MemoryDatabase` der Test-Fixtures von `blf-testing`, `UnitOfWorkContract` und die `RecordStore*`-Vertragsfälle,
  `StartKey` in `ProcessInstances`, `CanonicalJson` (`blf-model`), Build-Datei von `blf-process` und
  `blf-persistence-postgresql`, `postgresql-process-start-key.sql`
- `docs/referenzanwendung/registry-text-upgrade.md` §Prozesswartezeiten und Aufträge nachrüsten
- `.claude/commands/implement-slice.md` (Regel zum gebundenen Double); `AGENTS.md` (Hard Rules)

---

## Ausgang je Finding des Vorberichts

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 (MEDIUM) | behoben | Der Ersatz-Speicher in `StandwahlFixture` soll den eindeutigen Index `blf_process_instance_start` mit `RecordViolation` nachbilden und `execute` danach zurückrollen und werfen, auch wenn die Arbeit die Verletzung fing. Unter der Mutation „Bestehen über abgefangene Einfügung“ wirft dann `execute`; der Stand vor der Transaktion kehrt zurück (`rows`, `commands`), der Commit des zweiten Schritts fehlt, Zelle 2 und 4 werden rot. Die Aussage zum gebundenen Double stimmt: `MemoryUnitOfWork.execute` ruft `commit(tx)`, sobald `work` normal zurückkehrt, und kennt keinen Zustand „allein zurückrollbar“. Die Wahl des Ersatz-Speichers ist zulässig, weil `blf-process` keine Kante zu `blf-testing` hat und [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b) dem Kern-Modul keine gibt; das gebundene Double hielte die Mutation grün. Folgebefunde N-1 und N-2. |
| F-2 (INFO) | behoben | Beide Ersatz-Speicher stehen in der Dateitabelle als `update` mit `find` am Index; `ProcessKernelFixture.find` filtert heute allein die Korrelationsindizes und den Rest. |
| F-3 (LOW) | behoben | `SPEC-454` Nr. 11 nennt die Folge, §3 Frage 2 begründet den fehlenden Wächter, Zelle 12 prüft den Nachzustand. Ohne Wächter vertretbar: Der Nachschritt der gewöhnlichen Schlüssel ist ein SQL-Schritt der Betriebsanleitung ohne Make-Target; `registry-text-upgrade-plan` und `object-version-provenance-upgrade-plan` gehören zu anderen Upgrades und prüfen die Prozesstabelle nicht. Kein Werkzeug des Prozess-Upgrades könnte die Prüfung mitleisten. [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) sagt keine einzige Folgeinstanz je Ereignis zu; das Boundary-Kriterium betrifft die erneute Zustellung nach Absturz. [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 3 lässt doppelte Folgezeilen zu Ende laufen; die Positiv-Konsequenz „höchstens eine“ setzt die Betriebsreihenfolge voraus. Folgebefund N-3. |
| F-4 (LOW) | behoben | Zelle 8 bindet den Text an `CanonicalJson.write(listOf("followUp", parent, trigger))`; `CanonicalJson` liegt in `blf-model` und ist aus `blf-persistence-postgresql` erreichbar, `StartKey` ist `internal` und hält über `ProcessInstancesTest` (Zelle 1) dieselbe Liste. Die Gegenprobe über die Einfügung am Index bindet beide Seiten. Folgebefund N-5. |
| F-5 (INFO) | behoben | `SPEC-124` bestimmt die zulässigen weiteren Folgeinstanzen über das Merkmal „`start_key` nicht ihr Folgeschlüssel“, ohne Zeitbezug; das deckt Bestandsduplikate nach dem Nachschritt und die Instanz aus N-3. Satztabelle (Zelle 9, 12) nachgezogen. |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Außerhalb des Gebiets (Testkit, `SPEC-446` Nr. 3 g)): Das gebundene Double schreibt nach einer abgefangenen `RecordViolation` fest, und kein Vertragsfall von `UnitOfWork` oder `RecordStore` prüft „die Transaktion lässt sich danach allein zurückrollen“. Ein Kern- oder IAM-Modul, das die Verletzung fängt und weiterarbeitet, besteht `make test` gegen das Double, unter PostgreSQL geht sein Commit verloren. §3 begründet den Verzicht und nennt keinen Träger. | `SPEC-446` Nr. 3 g); [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 3; Skill MEDIUM „Tragende Stelle ohne Fall“ | `MemoryDatabase.kt` · `commit(tx)`; slice-555 §3 · `gehört nicht in diesen Slice` | ja — ein Vertragsfall in `make contract-test`, der nach gefangener Verletzung festschreibt | Gebundenes Double hält Abbruchzustand nach Verletzung nicht |
| N-2 | LOW | `StandwahlFixture` ist ein eigener Fake von `RecordStore` und `UnitOfWork`, für die das Testkit Vertragsfälle führt, und fährt sie nicht; §3 erweitert ihn um Index und Abbruchzustand, ohne die Abweichung von der Regel zum gebundenen Double zu nennen. Der Zustand besteht schon vor dem Slice, und [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b) gibt `blf-process` keine Kante zum Testkit. | `.claude/commands/implement-slice.md` (Regel zum gebundenen Double, seit wave-012-teststufen) | slice-555 §3 · `der Ersatz-Speicher in` | nein — Review | Eigener Fake eines Ports mit Vertragsfällen ohne Vermerk |
| N-3 | LOW | `SPEC-401` Nr. 4 f) sagt ohne Bedingung „legt er keine zweite an“, `SPEC-454` Nr. 11 nennt jetzt den Fall, in dem der Kern vor dem Nachschritt eine weitere anlegt; der neue Satz legt sie ohne die Bedingung an, dass ein weiterer Schritt bei derselben Version O wählt. Auf das Verhalten des Kerns wirkt das nicht. | `SPEC-401` Nr. 4 f), `SPEC-454` Nr. 11; Skill §Spec-Review LOW | `spec/specification.md` · `legt zu ihrem Ereignis eine weitere` | nein | Ausnahme an einer Stelle, Gegenstelle unbedingt |
| N-4 | INFO | Die Dateitabelle führt für die Anleitung zum Registry-Upgrade allein „Nachschritt und Kollisionsregel“, §3 Frage 2 und die Satztabelle verlangen dort auch die Folge eines Kerns vor dem Nachschritt. Zuständig: Implementer. | Maintainability | slice-555 §3 · `Nachschritt und Kollisionsregel für den Betreiber` | nein | Dateitabelle hinter Entscheidung |
| N-5 | INFO | Die Mutation „Kennung im SQL ohne Kleinschreibung“ in Zelle 8 wird nur rot, wenn `follow_up_of` im Aufbau eine Kennung in Großschreibung trägt; der Kern schreibt sie klein. Der Aufbau braucht dafür eine erreichbare Bestandsform, sonst ist die Mutation nicht beobachtbar. Zuständig: Implementer. | Skill §Prüfungen im Plan- und Code-Review (Aufbau aus durchgerechnetem Zustand) | slice-555 §3 · `Kennung im SQL ohne Kleinschreibung` | ja — Mutation gegen `make integration-test-blf-persistence-postgresql` | Mutation ohne erreichbaren Aufbau |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in `spec/specification.md` (`SPEC-124`, `SPEC-454` Nr. 11, Historie) | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein Commit; die Historie nennt Gegenstand und Kennungen |
| `SPEC-124` neu gegen `SPEC-401` Nr. 4 f) und `SPEC-454` Nr. 11 | geprüft, ohne Befund außer N-3: Merkmal, Kollisionsregel und Folge des frühen Kerns passen zusammen; jede zulässige weitere Instanz trägt einen fremden Schlüssel |
| [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), alle Absätze und Kriterien | geprüft, ohne Befund: keine Verengung einer Zusage, keine neue Zusage |
| [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 1 bis 4 | geprüft, ohne Befund: kein Widerspruch; der frühe Kern ist ein Bedienfehler, den die Spezifikation benennt |
| Zelle 14 und Zelle 2 unter der Mutation | geprüft, ohne Befund: mit dem geplanten Ersatz-Speicher rot; der Fall unter PostgreSQL (D) läuft ohne Mutation, wie §3 sagt |
| Satztabelle nach `5bef7d108` | geprüft, ohne Befund: jeder geänderte Satz hat Zelle oder benannte Ausnahme |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Gebundenes Double hält Abbruchzustand nach Verletzung nicht · Eigener Fake eines
Ports mit Vertragsfällen ohne Vermerk · Ausnahme an einer Stelle, Gegenstelle unbedingt · Dateitabelle hinter
Entscheidung · Mutation ohne erreichbaren Aufbau

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind behoben; Teil A widerspricht weder Lastenheft noch ADR und hält die
Decken-Regel. N-1 liegt außerhalb des Gebiets (Testkit) und blockiert slice-555 nicht; als MEDIUM ohne Träger geht es
an die Welle-Closure. N-2 bis N-5 gehen an Implementer bzw. Closure. Weitere Nachschauen gibt es nicht.

**Übergabe:** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieser Skill, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht. Der Report ersetzt keine
Verifikation — DoD-/Spec-Konformität prüft der Verifier separat
(Modul 11; anderes Prüf-Artefakt, anderer Eingabe-Kontext).
