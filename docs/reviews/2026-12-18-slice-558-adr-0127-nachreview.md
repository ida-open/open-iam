# Review-Report: slice-558 — 2026-12-18

**Review-Art:** Design-Review der korrigierten
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
vor der Entscheidung des Operators, zugleich Nachreview des Spec-Commits nach der Prüfung
`2026-12-18-slice-558-adr-0127-pruefung.md` (R-1 bis R-8). Geprüft wird, ob R-1 bis R-7 geschlossen sind und ob die
Korrektur neue Widersprüche erzeugt.

**Gegenstand:** slice-558, Commit `72042d3e7` auf dem Zweig `slice-558` (Bereich `72042d3e7^..72042d3e7`, gelesen mit
`git show`): [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
`spec/specification.md`
([SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 e) (2), Historie), Zellen F47 und F48, Satztabelle und §6 von slice-558, Ziel und DoD von slice-415.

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

- Prüfbericht `2026-12-18-slice-558-adr-0127-pruefung.md` (R-1 bis R-8); slice-558 §3 und §6; slice-415 §1 und §2
- [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) (`Accepted`),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) (`Proposed`), ADR-Index
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) h),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), b), h)
- Unveränderte Nachbarstellen, gelesen am Stand des Commits:
  [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) b), e), e1);
  [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) b) bis i);
  [SPEC-224](../../spec/specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) Nr. 1;
  [SPEC-309](../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 1 c), Nr. 2, 3 b), 5, 6;
  [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6 d);
  [SPEC-311](../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4 e);
  [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz)
  Nr. 1 und 4; [SPEC-360](../../spec/specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall)
  Nr. 8 und 10; [SPEC-383](../../spec/specification.md#spec-383--aktionen) Nr. 2 und 3;
  [SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 und 7;
  [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
  Nr. 1 a), b), e);
  [SPEC-404](../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen)
  Nr. 3 und 7; [SPEC-412](../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 4
  und 7;
  [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
  Nr. 1, 4, 6, 7; [SPEC-425](../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 4;
  [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2, 5, 6
- `AGENTS.md` (Hard Rules, §3.4 und §3.5)

---

## Ausgang je Befund der Prüfung

| Befund | Ausgang | Beleg |
|---|---|---|
| R-1 | geschlossen | Entscheidung Nr. 5 legt `actor` je Ereignisart fest: Systemauslöser für `ACCESS_REQUEST_CHANGE` (`FAIL`) nach [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6 d) und [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) Nr. 4, für das Ende einer Ausnahme nach [SPEC-311](../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4 e), einer Vertretung nach [SPEC-412](../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 7 und für `PROVISIONING_DECISION` nach [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) e1); der Principal nur dort, wo keine Stelle einen Systemauslöser nennt. Gegen jede Stelle gelesen, ohne Widerspruch; der Fall `actor` der Fitness Function verlangt `governance-scheduler`. Rest: Q-6 (LOW) |
| R-2 | an der Stelle geschlossen, Klasse offen | `Schärft:` nennt jetzt [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 1 b), [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 b), die Stellen aus R-1, [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) Nr. 6 b) und [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) h), i). Nr. 3 nimmt das Vorher jedes geführten Eintrags aus `before`; der Fall „eigene Vorteile“ wird bei einem Guard mit Vorher aus der Lesesicht rot. Dritte Instanz der Klasse: Q-2 |
| R-3 | an der Stelle geschlossen, Klasse offen | `removals` führt Konten samt `account_of` und Zugriffe aus Anfragen; die Object-Komponente entfernt sie selbst, ohne zweite Prüfung auf eigene Vorteile. Der Port-Contract-Fall verlangt bei bestätigtem Konto genau diese Einträge, ohne Schreiben durch den Teilnehmer. Zweite Instanz der Klasse: Q-1 |
| R-4 | geschlossen | Nr. 4: Objekt und Beziehung genau einmal, Zuweisungs- und Datensatzkennung genau einem Teilnehmer, sonst `IllegalStateException` und Rückrollen; Fall „Vereinigung“ in der Fitness Function. Rest: Q-4 (LOW), Q-9 (INFO) |
| R-5 | geschlossen | F47 (a) bis (c) sind über die Ports herstellbar: (a) `DELETED` nur nach `LEFT`, das Konto bestätigt nach [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) i) (1); (b) `PLANNED` hat kein Konto ([SPEC-224](../../spec/specification.md#spec-224--lebenszyklus-der-identität-zustände-gründe-und-übergänge) Nr. 1), ist zuweisbar, eine `SCHEDULED` Zuweisung trägt kein `role_assignment`. Durchgerechnet: „`removing` nach h)“ wird in (a) `OBJECT_REFERENCED`, „`removing` nicht gerufen“ lässt in (b) die Zuweisung `SCHEDULED`, „Vorher aus der Lesesicht“ endet `ALLOW`. Rest: Q-7 (LOW) |
| R-6 | geschlossen | [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 1 e) (2) nennt `at` je Aufrufer, siehe Prüffrage 3. Der neue Fall in F48 wird unter seiner Mutation nicht rot: Q-3 |
| R-7 | geschlossen | Ziel und DoD von slice-415 nennen die sieben Listen von [SPEC-384](../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung) Nr. 4 e) (5) in beiden Richtungen gleich und die Ausnahme des `LIST`-Attributs. Rest: Q-8 (LOW) |
| R-8 | ohne Folge | verlangte nichts |

**Prüffrage 2 — [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) als Ganzes:**

- **`actor`-Tabelle und Ersatzregel:** Jede Zeile hält gegen ihre Stelle. `ROLE_ASSIGNMENT_CHANGE`,
  `ACCESS_GRANT_CHANGE` und das Ereignis zum Konto haben keine Stelle mit Systemauslöser; der erste Eintrag von
  `actors` folgt [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 b).
  Die Ersatzregel deckt die übrigen Folgen von
  [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) h) und i) ab, etwa den Verfall eines
  angehaltenen Laufs mit `DATA_DELETED` nach
  [SPEC-360](../../spec/specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 10,
  der keinen Systemauslöser nennt. Gelesen mit „Stelle“ als die Stelle der Folge, die h) bzw. i) zitiert, ist sie
  eindeutig und richtig. `correlationId` aus `write` passt zu
  [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) e1). Zu
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) h) gibt es keinen Widerspruch.
- **Prüfung in k):** Für Zuweisungen, Datensätze, entfernte Objekte und Beziehungen kommt das Vorher allein aus
  `before`, und der Fall „eigene Vorteile“ macht den falschen Bau rot. Ein entferntes Objekt ohne `before` gibt es
  nicht, weil die Object-Komponente den Stand selbst liest; ein nicht gefundener Eintrag ist Q-5. Es bleibt ein
  fail-open-Weg außerhalb von `RemovalEffect`, nämlich vorgemerkte Zugriffe und offene Anfragen `ASSIGN` auf Zugriffe
  (Q-1).
- **`removals` ohne e), f), i):** Der Mandant bleibt gewahrt, weil die Object-Komponente im `tx` des Mandanten liest
  und `AuditWriter` jedes Ereignis auf den Geltungsraum prüft. Ohne e) folgt die Löschung
  [SPEC-383](../../spec/specification.md#spec-383--aktionen) Nr. 3 („allein `object.delete`“). Ohne f) bleibt der
  Schreiber verwalteter Typen bei
  [SPEC-253](../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 10 d). Eine Validierung
  läuft beim Entfernen durch Löschen ohnehin nicht. `ObjectChanged.v2` und `RelationChanged.v2` entstehen einmal
  je Eintrag. Beim Zugriff aus einer Anfrage widerspricht das
  [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
  Nr. 7 und [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 h) (Q-2).
- **Doppelte Kennungen:** `IllegalStateException` rollt die ganze Transaktion zurück. Es gibt keinen Fehlercode und
  kein Audit einer Abweisung, wie bei den Vorbedingungen nach
  [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 b). Was die Ausnahme trägt, sagt
  die ADR nicht (Q-9).
- **Allaussagen in beide Richtungen:** „Ein Teilnehmer ohne Folgen liefert leere Listen“, „Kein Teilnehmer schreibt
  ein Audit-Ereignis selbst“ und „`correlationId` für jedes Ereignis der Transaktion“ gelten für ihre Grundmenge,
  ohne Gegenbeispiel. „Was er sonst schreibt …, geht nicht in die Prüfung auf eigene Vorteile ein“ ist zu weit (Q-1).
  „Danach liest sie den Stand“ (Nr. 3) und „`before` ist ihr Stand vor `removing`“ (Nr. 4) widersprechen einander,
  sobald `removing` den Ruhe-Datensatz einer Beziehung entfernt (Q-4).
- **Form:** Fünf Alternativen mit Trade-off. Der Re-Evaluierungs-Trigger nennt die Stelle
  [SPEC-253](../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 10 d). Die Fitness Function
  hat sechs Zeilen mit vorhandenen Targets. Die Folgepflicht nennt die Stellen von `Schärft:`; ihren Träger nennt die
  DoD von slice-558 (Spec-Satz nach der Annahme). `Supersedes:` nennt
  [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md). Sie ist im Commit
  unberührt und steht im Index `Accepted`,
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) dort `Proposed` mit
  vollem `Bezug:`. `Schärft:` ist unvollständig
  (Q-2).

**Prüffrage 3 — Satz
[SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 e) (2):** Richtig gegen
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b). Ein vorgemerkter Zugriff verleiht kein Recht,
und ein abgelaufener zählt auch für die Prüfung nicht.
[SPEC-404](../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) Nr. 3 a) liest
`PlannedRelationSource` ohne eigenes `at`. `DerivedEffectGuard.check(tenantId, actors[], change)` (Nr. 7) nennt keine
`RightsChange`, und der Satz gibt ihm einen Prüfzeitpunkt für Vorher und Nachher, ohne einer Stelle zu widersprechen.
Die Aufzählung „allein zwei Prüfungen“ deckt jeden Aufrufer von `planned` in der Spezifikation. Die Decken-Regel ist
eingehalten (allein ein `LH-*`-Verweis, keine ADR, kein Slice, kein Hash). Die neue Historienzeile nennt die eine
geänderte Stelle. Ein vorgemerkter Zugriff ist eine Beziehung nach b) 2., und der Vergleich mit b) 1. ist eine
Begründung, keine neue Zusage. Rest: Q-10 (INFO).

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill. Die Kennungen `Q-*` sind neu.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Q-1 | MEDIUM | Beim Löschen entfallen in `removing` auch die vorgemerkten Zugriffe der Identität ([SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) Nr. 6 b), ohne Beziehung, kein `recordKind` nach [SPEC-383](../../spec/specification.md#spec-383--aktionen) Nr. 2). Ebenso scheitern ihre offenen Anfragen `ASSIGN` auf Zugriffe. Keine Liste von `RemovalEffect` führt ihr Tripel, und Nr. 2 nimmt „was er sonst schreibt“ aus der Prüfung. `PlannedRelationSource` liest in k) die Lesesicht nach `removing`, das Tripel fehlt vorher wie nachher. Ein Verbot, das [SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 c) über eine vorgemerkte Beziehung vorher als möglich zählt, entfällt ungesehen, und die Löschung endet `ALLOW`. Bei der Zuweisung in `SCHEDULED` weist der Fall der Fitness Function dagegen ab. | [SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 c); [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „Was er sonst schreibt (Begründungen, Vermerke, Läufe), nennt die Wirkung nicht“ | ja — Fall im Use Case wie „eigene Vorteile“, mit vorgemerktem Zugriff in eine Gruppe, deren Mitgliedschaft ein Verbot trägt, statt der Zuweisung | Rückgabetyp deckt nicht alle Wirkungen, die er nennen soll |
| Q-2 | MEDIUM | Für einen Zugriff aus einer Anfrage schreibt nach Nr. 3 die Object-Komponente `RelationChanged.v2` und ein Audit-Ereignis der Beziehung. Nach Nr. 5 liefert der Teilnehmer `ACCESS_GRANT_CHANGE`. [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) Nr. 7 legt dagegen ein `ACCESS_GRANT_CHANGE` mit `AccessGrantChanged.v1` und `RelationChanged.v2` fest. Nach [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 h) tritt die eigene Aktion an die Stelle von `RELATION_DELETE`. Ein Teilnehmer nach Nr. 7 erzeugt ein zweites `RelationChanged.v2`, und das Audit trägt zwei Ereignisse statt eines. `Schärft:` nennt keine der beiden Stellen. Dritte Instanz der Klasse nach N-7 und R-2. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation; [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „mit `ObjectChanged.v2` bzw. `RelationChanged.v2` und je einem Audit-Ereignis“ | ja — Fall im Use Case: Löschen einer Identität mit Zugriff aus Anfrage, Zahl der Audit-Ereignisse und Outbox-Zeilen zur Beziehung | Schärft-Feld deckt die bewegten Stellen nicht |
| Q-3 | MEDIUM | Der neue Fall in F48 setzt `validTo` gleich dem Prüfzeitpunkt und erwartet „kein Gewinn“. Die Mutation liest für Nachher die vorgestellte Uhr. Dann liegt auch Nachher an oder hinter `validTo`, der Zugriff trägt auf beiden Seiten nicht bei, und der Fall bleibt grün. Ein Gewinn entsteht nur, wenn Nachher den Zugriff zählt und Vorher nicht. Eine vorgestellte Uhr kann diesen Gewinn allein wegnehmen, und „kein Gewinn“ ist schon erwartet. Damit wird die Stelle „einmal je Aufruf … für Vorher und Nachher gleich“ unter ihrem Bruch nicht rot. | Skill: Tragende Stelle ohne Fall | slice-558 §3, Zeile F48 · „`DerivedEffectGuard.check` liest die Uhr für Nachher erneut, nachdem der Fall sie über `validTo` stellt: der Fall wird rot“ | ja — Mutation auf committetem Stand | Rote Mutation, die den Fall nicht kippen kann |
| Q-4 | LOW | Nr. 3 lässt die Object-Komponente den Stand der `removals` nach `removing` lesen. Nr. 4 setzt `before` auf den Stand vor `removing`. [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) h) entfernt in `removing` die Datensätze der ruhenden Beziehungen. Für eine ruhende Beziehung liefern die beiden Sätze daher verschiedene `RelationState.dormant`. Ein falsches `dormant = false` lässt das Vorher mehr zählen und wirkt fail-closed. | Maintainability | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „`before` ist ihr Stand vor `removing`“ | nein | Zwei Sätze nennen verschiedene Zeitpunkte für denselben Stand |
| Q-5 | LOW | Für einen Eintrag in `removals`, den es im Mandanten nicht gibt oder dessen `typeId` nicht passt, fehlt eine Regel; für doppelte Kennungen legt Nr. 4 eine fest. Ein ausgelassenes Konto lässt `account_of` stehen, und h) weist ab: fail-closed. | Maintainability | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „liest sie den Stand jedes Objekts und jeder Beziehung aus `removals`“ | nein | Vertragsrand ohne Regel |
| Q-6 | LOW | Die Grund-Zelle von `DEPUTYSHIP_CHANGE` nennt allein `LIFECYCLE` nach [SPEC-412](../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 4 b). Das Löschen der festlegenden Identität beendet eine Vertretung mit `appointedAs = MANAGER` mit `MANAGER_CHANGED` (Nr. 4 d)). Der `actor` ist nach Nr. 7 derselbe, die Zeile bleibt richtig. | Maintainability | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „das Löschen beendet dort mit `LIFECYCLE`“ | nein | Begründung nennt eine Teilmenge der Fälle |
| Q-7 | LOW | F47 (c) („Identität mit Zuweisung in `ACTIVE`: `OBJECT_REFERENCED`“) hat keine rote Mutation und schließt kein Konto aus. Eine aktive Identität mit Konto endet schon über `account_of` mit `OBJECT_REFERENCED` ([SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) i)), auch wenn `removing` aktive Zuweisungen beendete. | Skill: Tragende Stelle ohne Fall | slice-558 §3, Zeile F47 · „(c) Identität mit Zuweisung in `ACTIVE`: `OBJECT_REFERENCED`“ | ja — Mutation „`removing` beendet auch `ACTIVE`“ | Fall, dessen Ergebnis eine zweite Ursache trägt |
| Q-8 | LOW | Der Herkunftsabsatz von slice-415 sagt weiter „die ersten drei Listen“. Das Ziel führt die Listen jetzt in neuer Folge: `assignedTo`, `permissions`, `owners`. Damit zählt `owners` zu den drei, und dasselbe Satzglied sagt „bzw. liest `owners` allein auf die Form“. | Maintainability | slice-415 · „Der Leser legt die ersten drei Listen und `permissions` von `call` zu Mengen zusammen“ | nein | Positionsverweis nach Umordnung verschoben |
| Q-9 | INFO | Bei `IllegalStateException` (Nr. 4) rollt die ganze Transaktion zurück, ohne Code und ohne Audit der Abweisung. Ob die Meldung Kennungen trägt, sagt die ADR nicht; [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 b) sagt es für die Vorbedingungen von `ObjectWriter` („ohne Kennungen, Code und Audit“). Die Antwort gehört in den Spec-Satz nach der Annahme. | Maintainability | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „bricht die Löschung mit `IllegalStateException` ab“ | nein | Vertragsrand ohne Regel |
| Q-10 | INFO | Ein Command, der in k) beide Guards ruft, hat zwei Prüfzeitpunkte: `RightsChange.at` und die eigene Lesung von `DerivedEffectGuard.check`. Jeder bleibt in sich gleich; ein vorgemerkter Zugriff mit `validTo` zwischen beiden zählt in der einen Prüfung und nicht in der anderen. Keine Stelle verlangt einen gemeinsamen. | Maintainability | `spec/specification.md` · „mit `at` gleich dem Prüfzeitpunkt, den `DerivedEffectGuard.check` einmal je Aufruf aus `Clock` liest“ | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang des Commits | geprüft, ohne Befund: vier Dateien, alle Träger von R-1 bis R-7 oder der Korrektur der ADR |
| Supersedure, Index, AGENTS.md §3.5 | geprüft, ohne Befund: [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) unverändert und `Accepted`; `Supersedes:` und Index-Zeile von [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) vorhanden; keine Accepted-ADR überschrieben |
| `actor` je Ereignisart gegen [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung), [SPEC-311](../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen), [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz), [SPEC-412](../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren), [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) e1), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | geprüft: jede Zeile richtig; Befund Q-6 allein an einer Begründung |
| Ersatzregel | geprüft, ohne Befund: Grundmenge sind die Folgen nach [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) h) und i); die Ereignisse des Commands selbst folgen [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 b) |
| Mandant ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) | geprüft, ohne Befund: Lesen und Entfernen der `removals` im `tx` des Mandanten, `AuditWriter` prüft jedes Ereignis auf den Geltungsraum |
| Validierung und Berechtigung der `removals` | geprüft, ohne Befund: [SPEC-461](../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 3 a) wertet beim Entfernen durch Löschen keine Validierung aus; [SPEC-383](../../spec/specification.md#spec-383--aktionen) Nr. 3 fragt allein `object.delete` |
| Löschprotokoll | geprüft, ohne Befund: Nr. 7 und [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 i) schließen `removing` aus; [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) g) (5) entfernt die Konten dort ohne die Bedingungen nach i) |
| F47 (a), (b) und ihre Mutationen | geprüft, ohne Befund: Aufbau über die Ports herstellbar, jede genannte Mutation kippt ihren Fall; Befund Q-7 an (c) |
| Decken-Regel (`spec/specification.md` samt Historie; Lastenheft und Sicht) | geprüft, ohne Befund: keine ADR-, Slice- oder Wellenkennung und kein Hash in den neuen Zeilen; Lastenheft und Sicht unverändert |
| Anforderung am falschen Ort | geprüft, ohne Befund: der Satz zu `at` präzisiert, wie [SPEC-404](../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) Nr. 3 a) `planned` liest, und sagt nichts Neues zu |
| slice-415 | geprüft: Ziel, „Festgelegt“ und DoD nennen dieselben sieben Listen; Befund Q-8 im Herkunftsabsatz |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 5 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Rückgabetyp deckt nicht alle Wirkungen, die er nennen soll · Schärft-Feld deckt die
bewegten Stellen nicht · Rote Mutation, die den Fall nicht kippen kann · Zwei Sätze nennen verschiedene Zeitpunkte für
denselben Stand · Vertragsrand ohne Regel · Begründung nennt eine Teilmenge der Fälle · Fall, dessen Ergebnis eine
zweite Ursache trägt · Positionsverweis nach Umordnung verschoben

**Wiederkehrende Klassen:** „Schärft-Feld deckt die bewegten Stellen nicht“ tritt zum dritten Mal auf (N-7, R-2, Q-2),
„Rückgabetyp deckt nicht alle Wirkungen, die er nennen soll“ zum zweiten (R-3, Q-1). Verlangt ist die vollständige
Abdeckung der Klasse, keine Einzelkorrektur. Für
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) heißt das: Jede Wirkung
von `removing`, die eine Prüfung oder ein Ereignis liest, steht in `RemovalEffect` oder in einem benannten
Ausschluss mit
der Stelle, die ihn trägt. Das gilt auch für die vorgemerkten Beziehungen von
[SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 c). Jede
Stelle, die für den Weg der Löschung danach anders gilt, steht in `Schärft:`, darunter
[SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 7 und [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 h). Die Klasse „Schärft“
ist nach dem Skill (§Pflege) beim dritten Auftreten ein Anlass für den Steering Loop. Zu prüfen ist eine
Fitness Function, die je `Proposed`-ADR die Stellen ihres Entscheidungstexts gegen `Schärft:` hält.

## Verdikt

**Merge-blockierend:** nein für den Commit. Die Spezifikation ändert allein
[SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 e) (2), richtig und ohne Verstoß gegen die Decken-Regel. Bis zur Annahme gilt sie nach
[ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md). Ein Widerspruch zu
Lastenheft oder Accepted-ADR liegt nicht vor, ebenso keine Zusage ohne Prüfform (Regel für Spec-Reviews, slice-382).

**[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) annahmefähig:** nein,
in dieser Fassung. R-1 bis R-7 sind geschlossen, die Richtung trägt. Zwei Lücken stehen aber im Entscheidungstext und
wären nach der Annahme nur per Folge-ADR zu schließen. Q-1: Nr. 2 nimmt die vorgemerkten Zugriffe und offenen
Anfragen auf Zugriffe aus der Prüfung auf eigene Vorteile. Das widerspricht
[SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 c), ohne
die Stelle in `Schärft:` zu nennen. Q-2: Audit und Outbox eines Zugriffs aus einer Anfrage stehen gegen
[SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 7 und [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 h). Die eigene Begründung
der ADR gegen einen Nachzug von `Schärft:` gilt auch für sie. Beide Korrekturen sind klein und liegen in der Datei
selbst (`Proposed`). Q-4 bis Q-6 und Q-9 können mitgehen; danach ist die ADR annahmefähig.

**Übergabe:** Q-1, Q-2, Q-4 bis Q-6 und Q-9 an den Architect von slice-558 (Korrektur der vorgeschlagenen ADR vor der
Vorlage). Q-3 und Q-7 gehen als Zellenzug in F47 und F48, bevor slice-446 baut, Q-8 als Planzug in slice-415. Q-10
verlangt nichts. Nach der Regel des Skills für Spec-Reviews folgt keine weitere Nachschau; die korrigierte ADR prüft
der Operator bei seiner Entscheidung. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558. Dieser Report
ersetzt keine Verifikation.
