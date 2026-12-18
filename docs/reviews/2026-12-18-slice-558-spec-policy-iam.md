# Review-Report: slice-558 — 2026-12-18

**Review-Art:** Spec-Review nach MR-005, Liefer-Punkt 2 „Policy, Modell, Provisionierung und IAM“, vor jedem Code.
Geprüft gegen Lastenheft, die übrigen Stellen der Spezifikation und die Sicht (Widerspruch, Decken-Regel, Zusage ohne
Prüfform), gegen die Fehlerklassen der Reviews zu Liefer-Punkt 1 und gegen die Form der ADR.

**Gegenstand:** slice-558, Bereich `008008051..57e33e3ca` auf dem Zweig `slice-558`, geprüft am Stand `57e33e3ca`:
die Festlegungen in `spec/specification.md` (`SPEC-119` Nr. 3, `SPEC-253` Nr. 10 c), `SPEC-339` Nr. 2, `SPEC-341`
Nr. 3 und Nr. 10, `SPEC-357` Nr. 2, `SPEC-382` Nr. 1 c) und Nr. 8 mit `POL-CT-24`, `SPEC-383`, `SPEC-384` Nr. 4 d)
und e), `SPEC-387` Nr. 9 b) (4), `SPEC-388` Nr. 1 e) mit `PRS-CT-01`, `SPEC-440` Nr. 6 i), Historie),
[ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) (`Proposed`), die
nachgezogenen Pläne slice-365, slice-378, slice-412, slice-415, slice-435, slice-436, slice-446, slice-448, slice-452
und slice-529, die Tabellen „Festlegungen Policy/Modell/IAM“ und „Satztabelle Policy/Modell/IAM“ und §6 des Plans von
slice-558.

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

- slice-558 §3 (Festlegungen und Satztabelle Policy/Modell/IAM) und §6
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis k),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) und p),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Zeitzone“,
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
- Unveränderte Nachbarstellen: `SPEC-382` Nr. 1 a) und h), `SPEC-383` Nr. 1 bis 3 und Tabelle, `SPEC-384` Nr. 1 bis 3,
  `SPEC-386` Nr. 4 c), `SPEC-404` Nr. 3, `SPEC-424` Nr. 4, `SPEC-125` b), g) und h), `SPEC-137` Nr. 11 a) bis f),
  `SPEC-253` Nr. 10 d) und Nr. 12 d), `SPEC-314` Nr. 1, `SPEC-341` Nr. 1 b), c) und Nr. 10 d), `SPEC-440` Nr. 3 und 5,
  der Wertvergleich von Listen vor `SPEC-001`; `spec/architecture.md` (`ARC-002`)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) (Bezug der neuen ADR)
- Code am Stand `57e33e3ca`, soweit eine Prüffrage es verlangte: `TargetObject` in `Provisioning.kt`,
  `PolicyEntryCases` (Aufbau der Policy-Vertragsfälle)
- Vorberichte `2026-12-18-slice-558-spec-prozesskern.md`, `-nachschau.md`, `-prozesskern-pruefung.md`
- `AGENTS.md` (Hard Rules)

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der neue Satz sagt „Innerhalb eines Eintrags ist jede Liste eine Menge“; die Aufzählung danach nennt sieben Listen. Wörtlich gehört auch der Wert eines Attributs vom Typ `LIST` in `attributes` oder `proposed` dazu, für den gleiche Elemente zulässig sind („Die Position und Anzahl gleicher Werte gehen in den Vergleich ein“, vor `SPEC-001`). Ein Leser nach dem Wortlaut weist einen Prüffall mit `["a", "a"]` als Verstoß ab, ein Leser nach der Aufzählung nicht. Dieselbe Klasse wie F-3 des Reviews zu Liefer-Punkt 1. | Spec-Review Frage 1 (Widerspruch) | `spec/specification.md` · „Innerhalb eines Eintrags ist jede Liste eine Menge“ (`SPEC-384` Nr. 4 e) (5)) | nein — kein Gate liest Spec gegen Spec | Quantor einer Fallunterscheidung weiter als ihre Grundmenge |
| F-2 | MEDIUM | „Führt eine Umsetzung die zugeordnete Identität im Mandanten nicht“ knüpft die Verweigerung an den Bestand der Umsetzung; Nr. 1 sagt von der ausgelieferten Umsetzung, sie „führt keinen eigenen Datenbestand“, und a) lässt eine Umsetzung mit eigenem Bestand zu. Wörtlich führt `blf-policy` keine Identität und verweigert jede Anfrage mit Identität. Eine eigene Umsetzung mit eigener Kopie kann „führt“ an dieser Kopie messen statt an der Lesesicht des Mandanten. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d) knüpfen an „im Mandanten nicht vorhanden“. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), d) | `spec/specification.md` · „Führt eine Umsetzung die zugeordnete Identität im Mandanten nicht“ (`SPEC-382` Nr. 1 c)) | nein | Bezugsgröße einer Zusage an den Bestand der Umsetzung statt an den Mandanten gebunden |
| F-3 | MEDIUM | Der Aufbau nennt `active` wahr allein für die Identität, die es in keinem Mandanten gibt; für die Identität, die allein ein anderer Mandant führt, nennt er keinen Wert. Baut der Fall sie mit `active` falsch, verweigert jede Umsetzung schon nach `POL-CT-05`. Eine Umsetzung, die das Vorhandensein installationsweit statt im Mandanten prüft, liefert dann in beiden Fällen `DENY` und besteht. Die Mandantentrennung, um die es dem zweiten Teil geht, hat damit keine rote Mutation. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c), f); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) i) | `spec/specification.md` · „und Anfrage mit einer Identität, die allein ein anderer Mandant führt“ (`POL-CT-24`) | ja — Mutation „Prüfung installationsweit“ gegen `POL-CT-24` in einem eigenen Arbeitsbaum | Mandantenfall lässt die trennende Eingabe offen |
| F-4 | MEDIUM | Der neue Satz in Nr. 6 i) sagt zu, dass das Modul des Typs vor Schritt h) die Folgen nach `SPEC-125` h) und i) ausführt. Der Ablauf in Nr. 5 nennt zwischen g) und h) keinen Aufruf, und `MutationParticipant` in `SPEC-341` Nr. 1 c) hat allein `lock`, `apply` und `rejected`. Den Vertrag trägt nur die `Proposed` [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md); bis zu ihrer Annahme beschreibt das Zielbild eine Handlung, für die keine Stelle der Spezifikation Operation und Signatur festlegt. Der Plan führt das als Bedingung („bis zur Annahme der ADR kein Code“); die Spezifikation sagt es nicht. | Maintainability (Skill: Handlung ohne Port) | `spec/specification.md` · „es führt vor der Prüfung der eingehenden Referenzen (Nr. 5 h)) die Folgen nach SPEC-125 h) und i) aus“ (`SPEC-440` Nr. 6 i)) | nein | Handlung ohne Port |
| F-5 | MEDIUM | `RECORD` ist nach F31 bis F33 festgelegt, die Einträge von `records` im Prüffall aber nicht: Kein Satz sagt, ob ein Feld von `fields` oder `links`, das `SPEC-383` Nr. 2 für diese Art nicht nennt (etwa `links.beneficiary` bei `CAMPAIGN`), oder ein fehlendes (`fields.state`) ein Verstoß ist. Ebenso offen ist, ob `links.beneficiary`, `requestedRole` und `reviewers[].identityId` mit einer Kennung, die `identities` bzw. `roles` nicht führt, ein Verweis auf ein nicht geführtes Objekt nach d) ist, und was er nach `SPEC-387` Nr. 9 b) (4) liest. Der Bau von slice-365 muss das wählen; zwei Leser gäben verschiedene Berichte. | Spec-Review Frage 4 (Prüfbar); Prüffrage 4 des Auftrags | `spec/specification.md` · „`fields` und `links` folgen SPEC-383 Nr. 2“ (`SPEC-384` Nr. 4 b)) | nein | Frage des Gebiets ohne Festlegung beim Abschluss der Nachbarfrage |
| F-6 | LOW | Die Spalte „Verworfen“ zu F38 begründet mit „verriete den anderen Mandanten (k))“. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) k) regelt das Ziel einer Beziehung; die Zusage „kein Hinweis auf seine Existenz“ steht in [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c). | Spec-Review Frage 1 (Lastenheft-Wortlaut) | slice-558 §3 · „eine verschiedene Antwort für fremd und unbekannt verriete den anderen Mandanten (k))“ | nein | Begründung zitiert den falschen Punkt des Lastenhefts |
| F-7 | LOW | F44 und slice-436 nennen „aus einem nicht gesperrten Feld“; `SPEC-137` Nr. 11 und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) sagen „freigeschaltetes Feld“, f) nimmt zusätzlich `restrictingFields` aus. „Nicht gesperrt“ ist keines der beiden Merkmale. | Spec-Review Frage 1 (Lastenheft-Wortlaut) | slice-436 · „das Entfernen eines Werts aus einem nicht gesperrten Feld ist ein Entzug“ | nein | Plan umschreibt ein Merkmal des Lastenhefts mit eigenem Wort |
| F-8 | LOW | `at` ist „der Zeitpunkt der Prüfung (`RightsChange.at`) bzw. der Entscheidung (SPEC-382 Nr. 1 c))“. Keine Entscheidung nach `SPEC-382` Nr. 1 c) ruft `planned`; die Aufrufer sind `SPEC-386` Nr. 4 c) und `SPEC-404` Nr. 3 a). Wer den zweiten Fall sucht, findet keinen Aufrufer und keinen Zeitpunkt für `SPEC-404`. | Maintainability | `spec/specification.md` · „bzw. der Entscheidung (SPEC-382 Nr. 1 c))“ (`SPEC-388` Nr. 1 e) (2)) | nein | Verweis auf einen Aufrufer, der den Vertrag nicht ruft |
| F-9 | LOW | Nr. 2 sagt „Fehlt die Zeile des Mandanten … endet die Operation, die sie liest, mit `PERSISTENCE_UNAVAILABLE`“; der neue Satz lässt die Initialisierung bei fehlender Zeile schreiben. Die Initialisierung liest die Zeile; die Ausnahme steht nicht an der allgemeinen Regel. | Spec-Review Frage 1 (Widerspruch in einer Stelle) | `spec/specification.md` · „Ein Mandant ohne Zeile weicht ab“ (`SPEC-339` Nr. 2) | nein | Ausnahme steht nicht an der allgemeinen Regel |
| F-10 | LOW | slice-412 sagt „Der Vorbehalt bleibt ohne Prüfung; ein Quellprofil unter der Kennung eines Connectors ist zulässig“. Ein Vorbehalt ohne Prüfung ist eine Pflicht des Betreibers, „zulässig“ ist keine; `SPEC-357` Nr. 2 sagt allein „entsteht sie“ und trennt die Mengen. | Maintainability | slice-412 · „Der Vorbehalt bleibt ohne Prüfung; ein Quellprofil unter der Kennung eines Connectors ist zulässig“ | nein | Nachzug eines Plans nennt zwei Antworten auf eine Frage |
| F-11 | LOW | `PRS-CT-01` nennt „`validTo` ≤ `at`“ als einen Zugriff, ohne den Fall `validTo` = `at`. Eine Umsetzung mit `<` besteht den Fall, wenn der Aufbau einen Zeitpunkt vor `at` wählt. | Spec-Review Frage 4 (Pflichtfall) | `spec/specification.md` · „ein vorgemerkter mit `validTo` ≤ `at`“ (`PRS-CT-01`) | ja — Mutation `<` statt `≤` gegen `PRS-CT-01` | Grenzwert einer Ungleichung ohne Fall |
| F-12 | LOW | Die Startbedingung von slice-436 nennt einen Stand des Hauptcodes („`TargetObject` führt `attributes` nach `SPEC-450` Nr. 2“), nicht den Slice, der ihn liefert; am Stand `57e33e3ca` führt `TargetObject` kein `attributes`, und slice-554 baut das Feld. | Maintainability (`v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang) | slice-436 · „`TargetObject` führt `attributes` nach `SPEC-450` Nr. 2 im Hauptcode“ | nein | Startbedingung ohne liefernden Slice |
| F-13 | LOW | Entscheidung Nr. 1 ruft `removing` „beim Löschen eines Objekts eines teilnehmerpflichtigen Typs“. Ob das auch für das Anwenden einer Löschung aus dem Löschprotokoll bei der Initialisierung gilt (`SPEC-125` g) (1), ohne Handelnden, mit eigenen Folgen in (2) bis (5)), sagt die ADR nicht; Konsequenzen und Fitness Function nennen den Weg nicht. | [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) (Form: Konsequenzen) | `docs/plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md` · „beim Löschen eines Objekts eines teilnehmerpflichtigen Typs nach Schritt g) und vor Schritt h)“ | nein | Weg ohne Handelnde in der ADR unbenannt |
| F-14 | INFO | „Ohne die Operation `removing` ist eine Identität nicht löschbar“ (§6) stimmt unter der Festlegung, dass `ObjectCommandPort.delete` der einzige Weg ist (`SPEC-125` b)): `lock` liegt in d), `apply` in l), `MutationGuard` in i), keine Stelle zwischen g) und h). Option B der ADR wäre ein Weg ohne `removing`; die ADR verwirft ihn mit Grund. | Maintainability | slice-558 §6 · „Ohne die Operation `removing` ist eine Identität nicht löschbar“ | nein | Aussage gilt unter einer Annahme, die daneben steht |
| F-15 | INFO | F48 schließt einen vorgemerkten Zugriff mit `validTo` ≤ `at` aus `planned` aus; dieselbe Prüfung (`SPEC-386` Nr. 4 c)) nimmt „alle nicht beendeten Zuweisungen“, ohne zu sagen, ob eine Zuweisung mit vergangenem Ende vor dem Lauf der Zeitsteuerung dazugehört. Außerhalb dieses Diffs; zuständig: Architect, falls es eine Frage ist. | Maintainability | `spec/specification.md` · „Ausgewertet wird mit allen nicht beendeten Zuweisungen von `i`“ (`SPEC-386` Nr. 4 c)) | nein | Gleiche Zeitgrenze an zwei Eingaben derselben Prüfung verschieden geregelt |
| F-16 | INFO | F44 setzt „kein neuer Satz, die Stelle ist eindeutig“. `SPEC-137` Nr. 11 f) nimmt Felder in `restrictingFields` vom Entzug aus, [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nennt jedes freigeschaltete Feld. Ob das eine Verengung ist, hängt daran, ob ein einschränkendes Feld freigeschaltet heißt; die Stelle ist ungeändert und nicht Gegenstand dieses Laufs. Zuständig: das Gebiet der Provisionierung. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | `spec/specification.md` · „das nicht in `restrictingFields` steht“ (`SPEC-137` Nr. 11 f)) | nein | Ausnahme einer Spec-Stelle ohne benannte Lesart des Lastenhefts |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel (`spec/specification.md` samt Historie; Lastenheft und Sicht) | geprüft, ohne Befund: keine ADR-, Slice- oder Wellenkennung und kein Hash in den neuen Zeilen; Lastenheft und Sicht unverändert |
| Historie | geprüft, ohne Befund: jede geänderte Stelle steht in der Zeile vom 2026-12-18, `POL-CT-24` und `PRS-CT-01` eingeschlossen |
| Satztabelle Policy/Modell/IAM | geprüft, ohne Befund: jede geänderte Stelle des Diffs hat eine Zeile mit Frage und Ausgang; `SPEC-341` Nr. 3 steht in der Zeile zu `SPEC-339` Nr. 2 |
| F31 bis F33 (`SPEC-383` Passung, `SPEC-384` Nr. 4 d), e) (2), (3), (5)) | geprüft, ohne Befund außer F-5: Felder und Aktion bei `RECORD` vollständig, `O` bei jedem Typ mit `SPEC-384` Nr. 3 und den Zeilen `pseudonym.query`, `organisation.*` vereinbar; je Zeile eine rote Mutation denkbar |
| F38 (`SPEC-382` Nr. 1 c), Nr. 8, `POL-CT-24`) | geprüft, ohne Befund außer F-2, F-3, F-6: hält [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d) ohne Erweiterung; gleiche Entscheidung für fremd und unbekannt nach [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c); der Testkit baut die Lesesicht selbst, der Fall ist baubar |
| F41, F42 (`SPEC-384` Nr. 4 e) (5), `SPEC-387` Nr. 9 b) (4)) | geprüft, ohne Befund außer F-1: Leser von Doppel und Ansatz bestimmt; „ohne Wert von `direction` entfällt“ folgt aus der allgemeinen Regel in (4) |
| F43 (`SPEC-119` Nr. 3, `SPEC-253` Nr. 10 c)) | geprüft, ohne Befund: Einleitung, Kanten `IN_PROGRESS → RECONCILING`, `RECONCILING → RECONCILING` und b) sagen dasselbe; ohne schreibenden Aufruf Fehler ohne Zielwirkung, mit dem Satz zu Fehlern vor dem ersten schreibenden Aufruf vereinbar; Zielbild, nicht Ist |
| F44 (`SPEC-137` Nr. 11) | geprüft, ohne Befund außer F-7 und F-16: kein neuer Satz; Lesart 1 hält [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) „Feld mit mehreren Werten … je Wert“ |
| F45 (`SPEC-339` Nr. 2, `SPEC-341` Nr. 3) | geprüft, ohne Befund außer F-9: hält [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „im Audit jedes Mandanten erfasst“; `zoneChange.from?` nur für diesen Fall; `DELETED` bleibt ausgenommen |
| F46 (`SPEC-357` Nr. 2) | geprüft, ohne Befund außer F-10: der neue Satz trennt Quell- und Zielkennungen und schließt die Lücke ohne Ortsvertrag; Fehler nennt keinen anderen Mandanten |
| F47 und [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) Form | geprüft, ohne Befund außer F-4, F-13, F-14: vier Alternativen mit Trade-off, Trigger, Fitness Function, `Schärft:` mit `ARC-002`, `Bezug:` aufwärts; keine neue Kante der Sicht; mit `SPEC-341` Nr. 10 d) und `SPEC-125` b) vereinbar |
| F48 (`SPEC-388` Nr. 1 e) (2), `PRS-CT-01`) | geprüft, ohne Befund außer F-8, F-11: mit `SPEC-424` Nr. 4 vereinbar; Mandantentrennung des Falls bleibt erhalten |
| F49 (`SPEC-341` Nr. 10) | geprüft, ohne Befund: trägt [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) „ohne Kotlin-spezifische Annahmen“; keine Stelle erlaubt eine Voreinstellung an diesen Ports |
| Neue Funktionen ohne Lastenheft | geprüft, ohne Befund: jede neue Abweisung präzisiert eine bestehende Zusage (Prüffall, Bindung, Zeitzone), keine neue Funktion |
| Pläne slice-365, slice-378, slice-415, slice-435, slice-446, slice-448, slice-452, slice-529 | geprüft, ohne Befund: Architect-Teil der festgelegten Fragen entfernt; verbleibende Architect-Sätze betreffen F39, F40, slice-412 Q2 und die übrigen Nummern von slice-446 und slice-448; Startbedingungen ohne Bedingung auf eine erledigte Entscheidung |
| Pläne slice-412, slice-436 | geprüft, ohne Befund außer F-10 und F-12 |
| `spec/architecture.md` | geprüft, ohne Befund: keine neue Komponente, Schnittstelle oder Kante; `MutationParticipant` und `PlannedRelationSource` bestehen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 8 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Quantor einer Fallunterscheidung weiter als ihre Grundmenge · Bezugsgröße einer
Zusage an den Bestand der Umsetzung statt an den Mandanten gebunden · Mandantenfall lässt die trennende Eingabe offen ·
Handlung ohne Port · Frage des Gebiets ohne Festlegung beim Abschluss der Nachbarfrage · Begründung zitiert den
falschen Punkt des Lastenhefts · Plan umschreibt ein Merkmal des Lastenhefts mit eigenem Wort · Verweis auf einen
Aufrufer, der den Vertrag nicht ruft · Ausnahme steht nicht an der allgemeinen Regel · Nachzug eines Plans nennt zwei
Antworten auf eine Frage · Grenzwert einer Ungleichung ohne Fall · Startbedingung ohne liefernden Slice · Weg ohne
Handelnde in der ADR unbenannt · Aussage gilt unter einer Annahme, die daneben steht · Gleiche Zeitgrenze an zwei
Eingaben derselben Prüfung verschieden geregelt · Ausnahme einer Spec-Stelle ohne benannte Lesart des Lastenhefts

**Wiederkehrende Klassen aus Liefer-Punkt 1:** „Quantor einer Fallunterscheidung weiter als ihre Grundmenge“ (F-1, dort
F-3) und „Ausnahme steht nicht an der allgemeinen Regel“ (F-9, dort F-9) treten zum zweiten Mal auf. Der Architect
prüft für beide Klassen jede neue Festlegung dieses Liefer-Punkts, nicht allein die genannte Stelle.

## Verdikt

**Merge-blockierend:** nein — kein Widerspruch zum Lastenheft, keine Verletzung der Decken-Regel und keine Zusage ohne
Prüfform (Regel für Spec-Reviews, slice-382). Die fünf MEDIUM sind behebbar und gehen an den Architect zurück, weil
F-1, F-2, F-3 und F-5 einen Bau-Slice zwingen zu raten; F-4 schließt sich mit der Annahme von
[ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) und ihrer Folgepflicht
und geht mit ihr an den Operator. Die LOW gehen an den Architect zur Annahme oder Begründung; INFO ohne erwartete
Aktion.

**Übergabe:** Findings gehen an den Architect von slice-558 (Rückkante Review → Spezifikation); eine Nachschau prüft
allein die behobenen Findings. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558 und von dort in den
Zähler. Dieser Report ersetzt keine Verifikation.
