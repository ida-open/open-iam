# Review-Report: slice-558 — 2026-12-18

**Review-Art:** Design-Review der vorgeschlagenen
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
vor der Entscheidung des Operators, zugleich Nachreview des
Spec-Commits nach der Nachschau zu Liefer-Punkt 2 „Policy, Modell, Provisionierung und IAM“. Geprüft wird, ob N-1 bis
N-9 aus `2026-12-18-slice-558-spec-policy-iam-nachschau.md` geschlossen sind und ob die Korrekturen und die ADR neue
Widersprüche erzeugen.

**Gegenstand:** slice-558, Commit `1fcc44c77` auf dem Zweig `slice-558` (Bereich `1fcc44c77^..1fcc44c77`, gelesen
mit `git show`): [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md), ADR-Index,
`spec/specification.md` (`SPEC-339` Nr. 2, `SPEC-341` Nr. 1 c), `SPEC-388` Nr. 1 e) (2), `SPEC-440` Nr. 6 i),
Historie), §3 und §6 von slice-558, die Pläne slice-315, slice-415, slice-435, slice-446 und slice-448. Der Commit
berührt allein Träger von Liefer-Punkt 2.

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

- Nachschau-Bericht `2026-12-18-slice-558-spec-policy-iam-nachschau.md` (N-1 bis N-9); slice-558 §3 und §6
- [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) (`Accepted`),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) (`Proposed`)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), b), h)
- Unveränderte Nachbarstellen: `SPEC-123`, `SPEC-125` b) bis i), `SPEC-224` Nr. 3, `SPEC-253` Nr. 10 d), `SPEC-309`
  Nr. 3 b) und Nr. 6, `SPEC-310` Nr. 6 d), `SPEC-311` Nr. 4 e), `SPEC-314` Nr. 1 und Nr. 4, `SPEC-386` Nr. 2 bis 4
  und Nr. 7, `SPEC-388` Nr. 1 a) und b), `SPEC-401`, `SPEC-404` Nr. 3 und Nr. 7, `SPEC-440` Nr. 2, Nr. 5, Nr. 6 b)
  und c); `spec/architecture.md` (`ARC-002`, Tabelle der Verträge)
- `AGENTS.md` (Hard Rules, §3.5 Accepted-ADRs)

---

## Ausgang je Befund der Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| N-1 | geschlossen | slice-415 nennt die Listen von `SPEC-384` Nr. 4 e) (5) einzeln und nimmt den Wert eines `LIST`-Attributs aus; Rest der Klasse: R-7 |
| N-2 | geschlossen | `SPEC-339` Nr. 2 nimmt den `DELETED` Mandanten aus der Ausnahme; „Ein Mandant ohne Zeile weicht ab“ trägt den Fall ohne Abweichung der Zone |
| N-3 | übergeben an [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) | Signatur und Rückfluss in der ADR; die Spezifikation gilt bis zur Annahme nach [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md), und §3 hält den Bau von `removing` zurück. Lücken der ADR: R-1 bis R-4 |
| N-4 | geschlossen | `SPEC-388` Nr. 1 e) (2), F48 und slice-446 Nr. 9 nennen allein `SPEC-386` Nr. 4 c) und `SPEC-404` Nr. 3 a); beide lesen `PlannedRelationSource`. „Eine Entscheidung liest keinen vorgemerkten Zugriff“ folgt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) (Rechte allein aus Zuweisungen und Beziehungen); die Mutation „`decide` liest `planned`“ wird rot. Rest: R-6 |
| N-5 | geschlossen | Die Ausnahme steht an der Regel „Der Teilnehmer weist keine Änderung ab“; kein weiterer Träger der Regel in `spec/`, `docs/plan/adr/` und den offenen Plänen |
| N-6 | geschlossen als geführt | slice-315 §1 nennt den offenen Vertrag der IAM-Module beim Anwenden des Löschprotokolls und gibt ihn vor dem Code an den Architect |
| N-7 | an der Stelle geschlossen, Klasse offen | Das `Schärft:`-Feld von [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) nennt Nr. 5 g), `SPEC-125` c) und g) (1). Es deckt weitere bewegte Stellen nicht (R-2) |
| N-8 | geschlossen | Durchgerechnet gegen `SPEC-125`: Ohne Mutation entfernt `removing` Konto und `account_of`, die künftige Zuweisung trägt kein `role_assignment` (`SPEC-309` Nr. 1 c)), h) findet keine Referenz. Mit `removing` nach h) zählt die generische Prüfung `account_of` (`removedWithTarget` falsch, `SPEC-253` Nr. 10 d)), die Löschung endet mit `OBJECT_REFERENCED`, der Fall wird rot. Der Aufbau hat einen anderen Mangel: R-5 |
| N-9 | geschlossen | `SPEC-440` Nr. 6 i), F47, Satztabelle, slice-558 §6 und slice-315 nennen g) (1) bis (6); kein Träger nennt mehr „(1) bis (5)“ |

**Prüffrage [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) als Ganzes:**

- **Signatur:** `WriteContext` trägt Mandant, `causes`, `actors` und `correlationId`. Gelöscht wird allein über
  `ObjectCommandPort.delete` (`SPEC-125` b)); ein Prozess löscht keine Objekte (`SPEC-401`), und kein öffentlicher
  Driving Port nimmt einen Systemkontext an (`SPEC-382` Nr. 4). `actors[0]` ist auf diesem Weg immer der aufrufende
  Principal. Ein Systempfad nach `SPEC-440` Nr. 6 b) erreicht `removing` nicht, und `actors` ist nie leer. Mit
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ist die Signatur vereinbar.
  `RemovalEffect` verwendet die Typen von `SPEC-388` Nr. 1 b) und deckt die Folgen nicht ganz (R-3).
- **Fail-open-Weg:** Einen fail-open-Weg gibt es nur bedingt. Die Prüfung in k) sieht das Beenden, wenn sie das
  Vorher jedes Eintrags des Deltas aus `before` nimmt. Sie sieht es nicht, wenn sie das Vorher aus der Lesesicht liest,
  die `removing` schon geändert hat (R-2), oder für eine Wirkung, die `RemovalEffect` nicht ausdrücken kann (R-3). Der
  Fall im Use Case der Fitness Function würde den ersten Bau rot zeigen. Beim Löschprotokoll läuft `removing` nicht,
  und g) (1) schließt die Prüfung ausdrücklich aus; das ist kein fail-open-Weg.
- **Form:** Vier Alternativen mit Trade-off, Re-Evaluierungs-Trigger mit der richtigen Stelle `SPEC-253` Nr. 10 d),
  Fitness Function mit vier Zeilen und Folgepflicht mit Träger sind vorhanden. Die Supersedure ist sauber:
  [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md)
  ist im Commit unberührt und steht im Index weiter `Accepted`.
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
  steht mit `Proposed` und vollem `Bezug:` im Index.
- **Keine Lesart trägt:** Die Begründung ist stichhaltig. `causes` führt keine `correlationId`, und `SPEC-123`
  verlangt sie an jedem Ereignis. Diese Lücke allein verlangt eine Änderung der Signatur, unabhängig davon, wie man
  „`open` bindet die Mandantensicht“ liest. Die Begründung „der `actor` ist der erste Eintrag von `actors`“ geht über
  `SPEC-440` Nr. 6 b) hinaus. Der Satz gilt dort für die Ereignisse aus `apply`, und für das Scheitern von Anfragen
  legt die Spezifikation einen anderen `actor` fest (R-1).

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill. Die Kennungen `R-*` sind neu.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | MEDIUM | Entscheidung Nr. 1 macht `actors[0]` zum `actor` „jedes Audit-Ereignisses der Folgen“. `SPEC-310` Nr. 6 d) und `SPEC-314` Nr. 4 legen für das Scheitern offener Anfragen beim Löschen des Begünstigten `actor { issuer = "system", principalId = "governance-scheduler" }` fest. `SPEC-311` Nr. 4 e) legt für das Ende einer Ausnahme beim Löschen der Verantwortlichen „Auslöser System“ fest. Nach der Annahme schreibt ein Bau nach `SPEC-314` den Systemakteur, der Fall der Fitness Function verlangt den Principal, und beide Stellen stehen in der Spezifikation nebeneinander. Die Folgepflicht nennt die drei Stellen nicht. Vierte Instanz der Klasse aus N-1 und N-2. | [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md); Spec-Review Frage 1 (Widerspruch) | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „sein erster Eintrag von `actors` ist der `actor` jedes Audit-Ereignisses der Folgen“ | ja — Fall im Use Case der Fitness Function gegen einen Bau nach `SPEC-314` Nr. 4 | Quantor einer Fallunterscheidung weiter als ihre Grundmenge |
| R-2 | MEDIUM | Das `Schärft:`-Feld deckt die bewegten Stellen weiter nicht. Es fehlen die Stellen zum `actor` der Folgen aus R-1 (`SPEC-310` Nr. 6 d), `SPEC-311` Nr. 4 e), `SPEC-314` Nr. 4) und `SPEC-440` Nr. 6 b), dessen Satz über den ersten Eintrag von `actors` auf Teilnehmer ausgedehnt wird. Es fehlt auch `SPEC-388` Nr. 1 b): Dort ist die Änderung „eine Überlagerung der Lesesicht“, und bisher ist vor k) nichts geschrieben. Nach Nr. 3 der ADR zeigt die Lesesicht in k) schon das Nachher dessen, was `removing` schrieb. Ein Guard, der das Vorher aus der Lesesicht liest, sieht die beendete Zuweisung auf keiner Seite und lässt die Löschung zu Gunsten durch. Zweite Instanz der Klasse von N-7. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „Nr. 1 c) und Nr. 10 d)“ (Feld `Schärft:`) | ja — Fall im Use Case (`OWN_ADVANTAGE_REJECTED`) gegen einen Guard mit Vorher aus der Lesesicht | Schärft-Feld deckt die bewegten Stellen nicht |
| R-3 | MEDIUM | `RemovalEffect` führt Relationen, Zuweisungen, Datensätze und Audit-Ereignisse, aber keine Objekte. `open-iam-provisioning` entfernt in `removeIdentity` jedes `account` der Identität, ein Objekt mit `ObjectChanged.v2` (`SPEC-125` i)). Die Fitness Function verlangt, dass der `RemovalEffect` „genau das Geschriebene“ nennt; für ein bestätigtes Konto kann sie das nicht. Über welchen Schreiber der Teilnehmer den verwalteten Typ `account` entfernt, sagt die ADR nicht. Über `ObjectWriter` liefen die Schritte g) bis l) mit einer eigenen Prüfung auf eigene Vorteile. Diese Teilprüfung verwirft Alternative D. | [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md); Skill: Handlung ohne Port | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „`RemovalEffect { relations: List<PlannedRelationChange>, assignments: List<PlannedAssignmentChange>,`“ | ja — Port-Contract-Fall „nennt genau das Geschriebene“ mit bestätigtem Konto | Rückgabetyp deckt nicht alle Wirkungen, die er nennen soll |
| R-4 | LOW | Nr. 2 und 3 „vereinigen“ die Wirkungen der Teilnehmer mit der eigenen Änderung ohne Regel für eine Kennung, die zweimal vorkommt. `SPEC-388` Nr. 1 a) weist eine doppelte Kennung mit `IllegalArgumentException` ab. Bestimmt die Object-Komponente ihre ausgehenden Relationen (`SPEC-440` Nr. 2 f)) vor `removing`, erscheinen die Zugriffe, die `open-iam-access` entfernt, doppelt. | Maintainability | `docs/plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md` · „vereinigt die Wirkungen aller Teilnehmer mit ihrer eigenen Änderung“ | nein | Vereinigung ohne Regel für gleiche Kennung |
| R-5 | LOW | Der Fall zu F47 verlangt eine Identität „mit Lebenszyklus `DELETED`, bestätigtem Konto … und künftiger Zuweisung“. `DELETED` folgt nur auf `LEFT` (`SPEC-224` Nr. 3), `LEFT` beendet auch noch nicht begonnene Zuweisungen (`SPEC-309` Nr. 6), und eine Zuweisung an `DELETED` ist `IDENTITY_NOT_ASSIGNABLE` (Nr. 3 b)). Über die Ports ist der Zustand nicht herstellbar; „Zuweisung beendet“ wird an einem Zustand belegt, den die Spezifikation ausschließt. Die rote Mutation trägt das Konto allein. | Skill: Tragende Stelle ohne Fall | slice-558 §3 · „Identität mit Lebenszyklus `DELETED`, bestätigtem Konto (`SPEC-125` i) (1)) und künftiger Zuweisung“ | ja — Aufbau des Falls über die Ports | Aufbau verlangt einen Zustand, den die Spezifikation ausschließt |
| R-6 | LOW | „`at` ist `RightsChange.at` der Prüfung auf eigene Vorteile“ gilt auch für den genannten Aufrufer `SPEC-404` Nr. 3 a). `DerivedEffectGuard.check(tenantId, actors[], change)` nennt keinen `RightsChange`. Mit eigener Policy und registriertem `account` ist `PlannedRelationSource` Pflicht, `RightsChangeGuard` aber nicht. Woher `at` dort kommt, sagt der Satz nicht; beide Lesarten lesen `Clock` und unterscheiden sich allein an der Grenze `validTo` gleich `at`. | Maintainability | `spec/specification.md` · „`at` ist `RightsChange.at` der Prüfung auf eigene Vorteile“ (`SPEC-388` Nr. 1 e) (2)) | nein | Bezug auf ein Feld, das der genannte Aufrufer nicht hat |
| R-7 | LOW | Das Ziel von slice-415 nennt weiter fünf Listen, ohne `reviewers` und `permissions` einer Rolle; der Absatz „Festgelegt“ darunter nennt sieben. Die DoD verlangt „je Liste ein Fall“, ohne zu sagen, welche Aufzählung gilt. | Spec-Review Frage 1 (Widerspruch in einem Plan) | slice-415 · „eine Berechtigung zweimal in `permissions` von `call` und eine vorgeschlagene Beziehung zweimal in `proposedRelations`“ | nein | Träger nennt eine Teilmenge der Festlegung |
| R-8 | INFO | Der Auftrag nennt den Bereich `12425bc49^..1fcc44c77`. `12425bc49` ist das Kind von `1fcc44c77`, der Bereich ist leer. Geprüft wurde `1fcc44c77^..1fcc44c77`. | Maintainability | — | nein | Bereichsangabe ohne Inhalt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang des Commits | geprüft, ohne Befund: neun Dateien, alle Träger von Liefer-Punkt 2 (F41, F43, F45, F47, F48, F49, Satztabelle, §6, ADR); slice-446 allein Nr. 6 und 9, slice-448 allein Nr. 18 |
| Supersedure und Index | geprüft, ohne Befund: [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) unverändert; `Supersedes:` und Index-Zeile von [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) vorhanden; keine Accepted-ADR überschrieben (AGENTS.md §3.5) |
| Weg ohne Handelnde | geprüft, ohne Befund: Löschen allein über `ObjectCommandPort.delete`, kein Prozessbefehl und kein Systemkontext erreicht `removing`; beim Löschprotokoll schließt g) (1) `removing` und die Prüfung aus |
| Mandant ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) | geprüft, ohne Befund: Mandant aus `write.tenantId`, `tx` des Mandanten der Löschung |
| Klasse „Quantor weiter als die Grundmenge“ über alle Träger | geprüft: slice-415, F41, `SPEC-339` Nr. 2, F45, slice-529-Zeile der Satztabelle, F43 und slice-435 ohne Befund; Befunde R-1, R-7 |
| Klasse „Ausnahme nicht an der Regel“ über alle Träger | geprüft, ohne Befund: `SPEC-341` Nr. 1 c), `SPEC-339` Nr. 2, `SPEC-119` Nr. 3, `SPEC-440` Nr. 6 i) mit Nr. 5 g) (Ablauf eines Aufrufs des Ports, das Löschprotokoll ist keiner), [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 4 und 5 |
| Klasse „Aufrufer, der nicht ruft“ über alle Träger | geprüft: `SPEC-388` Nr. 1 e) (2), F48, slice-446 Nr. 9, Zitate der ADR (`SPEC-386` Nr. 7 b), `SPEC-388` Nr. 1 b), `SPEC-253` Nr. 10 d)) ohne Befund; Befund R-6 |
| Decken-Regel (`spec/specification.md` samt Historie; Lastenheft und Sicht) | geprüft, ohne Befund: keine ADR-, Slice- oder Wellenkennung und kein Hash in den neuen Zeilen; Lastenheft und Sicht unverändert |
| Historie | geprüft, ohne Befund: die neue Zeile nennt genau die vier geänderten Stellen |
| Anforderung am falschen Ort | geprüft, ohne Befund: „keine Entscheidung liest vorgemerkte Zugriffe“ präzisiert [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Quantor einer Fallunterscheidung weiter als ihre Grundmenge · Schärft-Feld deckt die
bewegten Stellen nicht · Rückgabetyp deckt nicht alle Wirkungen, die er nennen soll · Vereinigung ohne Regel für gleiche
Kennung · Aufbau verlangt einen Zustand, den die Spezifikation ausschließt · Bezug auf ein Feld, das der genannte
Aufrufer nicht hat · Träger nennt eine Teilmenge der Festlegung · Bereichsangabe ohne Inhalt

**Wiederkehrende Klassen:** „Quantor einer Fallunterscheidung weiter als ihre Grundmenge“ tritt zum vierten Mal auf
(R-1), diesmal in einer ADR. „Schärft-Feld deckt die bewegten Stellen nicht“ tritt zum zweiten Mal auf (R-2). Verlangt
ist die vollständige Abdeckung der Klasse, keine Einzelkorrektur. Für das `Schärft:`-Feld von
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
heißt das: Jede
Stelle der Spezifikation, deren Aussage nach der Annahme anders gilt, steht im Feld und in der Folgepflicht. Gemeint
sind auch Stellen, die die ADR nicht zitiert, etwa der `actor` jeder Folge nach `SPEC-125` h) und i) und die
Voraussetzungen von `RightsChangeGuard`. Jeder Allsatz der ADR („jedes Audit-Ereignis“, „genau das Geschriebene“) wird
gegen die Menge gelesen, über die er spricht.

## Verdikt

**Merge-blockierend:** nein für den Commit. N-1 bis N-9 sind geschlossen oder übergeben, die Spezifikation gilt bis
zur Annahme unverändert nach
[ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md).
Ein Widerspruch zu Lastenheft oder Accepted-ADR, eine Verletzung der
Decken-Regel und eine Zusage ohne Prüfform liegen nicht vor (Regel für Spec-Reviews, slice-382).

**[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
vorlagefähig:** nein, in dieser Fassung. Die Richtung (Alternative A) trägt, und die Begründung gegen eine
Lesart ist stichhaltig. Nach der Annahme ist die ADR unveränderlich. Angenommen wie vorgelegt, widerspräche ihre
Entscheidung Nr. 1 `SPEC-310` Nr. 6 d) und `SPEC-314` Nr. 4 (R-1), und ihre Fitness Function wäre für das Konto
unerfüllbar (R-3). Das `Schärft:`-Feld nennt `SPEC-388` Nr. 1 b) nicht, an dem die Prüfung in k) hängt (R-2). Die
ADR ist `Proposed`, R-1 bis R-3 korrigiert der Architect in der Datei selbst. Danach ist sie vorlagefähig; R-4 kann
mitgehen.

**Übergabe:** R-1 bis R-4 an den Architect von slice-558 (Korrektur der vorgeschlagenen ADR vor der Vorlage), R-5 und
R-7 als Zellen- bzw. Planzug, R-6 als Satz, R-8 verlangt nichts. Nach der Regel des Skills für Spec-Reviews folgt
keine weitere Nachschau dieses Liefer-Punkts. Die korrigierte ADR prüft der Operator bei seiner Entscheidung. Die
**Finding-Klassen** gehen in die Closure-Notiz von slice-558. Dieser Report ersetzt keine Verifikation.
