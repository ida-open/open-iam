# Review-Report: slice-558 — 2026-12-18

**Review-Art:** Nachschau zum Spec-Review nach MR-005, Liefer-Punkt 2 „Policy, Modell, Provisionierung und IAM“.
Geprüft werden allein die Korrekturen der Befunde F-1 bis F-16 aus `2026-12-18-slice-558-spec-policy-iam.md`. Dazu
gehören neue Widersprüche, die diese Korrekturen erzeugen, auch zu ungeänderten Stellen, und für die Klassen von F-1
und F-9 jede neue Festlegung des Liefer-Punkts.

**Gegenstand:** slice-558, Commits `9e4886de5` und `a09f73e3b` auf dem Zweig `slice-558`, geprüft am Stand
`a09f73e3b` (Bereich `ea67ef9f5..a09f73e3b`): `spec/specification.md` (`SPEC-119` Nr. 3, `SPEC-125` c) und g) (1),
`SPEC-137` Nr. 11 f), `SPEC-339` Nr. 2, `SPEC-341` Nr. 1 c), `SPEC-382` Nr. 1 c) und Nr. 8 mit `POL-CT-24`,
`SPEC-384` Nr. 4 b), d) und e) (5), `SPEC-387` Nr. 9 b) (4), `SPEC-388` Nr. 1 e) (2) mit `PRS-CT-01`, `SPEC-440`
Nr. 5 g) und Nr. 6 i), Historie), die Pläne slice-365, slice-378, slice-412, slice-436 und slice-446 sowie §3 und §6
von slice-558.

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

- Vorbericht `2026-12-18-slice-558-spec-policy-iam.md` (F-1 bis F-16); slice-558 §3 (Festlegungen und Satztabelle
  Policy/Modell/IAM) und §6
- [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) (`Accepted`,
  Entscheidung Nr. 1 bis 4, Konsequenzen, Fitness Function)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), b), d),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) und p)
- Unveränderte Nachbarstellen: `SPEC-125` b), h), i), `SPEC-314` Nr. 1, `SPEC-341` Nr. 1 b) und Nr. 10 d), `SPEC-383`
  Nr. 2, `SPEC-385`, `SPEC-386` Nr. 4 c) und Nr. 7 b), `SPEC-388` Nr. 1 a) und b), `SPEC-404` Nr. 3, `SPEC-424`
  Nr. 6, `SPEC-428` (`InitializationParticipant`), `SPEC-440` Nr. 5 d), e), k) und Nr. 6 b), `SPEC-441` Nr. 2 g),
  `SPEC-450` Nr. 3; `spec/architecture.md` (Verträge `MutationParticipant`, `IdentityRemovalParticipant`, Ablauf der
  Initialisierung)
- Pläne in `open/`: slice-315, slice-415, slice-529, slice-554
- `MutationParticipant` in `blf-api` (`Catalog.kt`) am Stand `a09f73e3b`, soweit F-13 es verlangte
- `AGENTS.md` (Hard Rules)

---

## Ausgang je Befund des Vorberichts

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | geschlossen an der Stelle; Klasse nicht vollständig | `SPEC-384` Nr. 4 e) (5) nennt „die folgenden Listen“ und nimmt den Wert eines `LIST`-Attributs aus; `SPEC-387` folgt. Der Plan von slice-415 trägt den alten Quantor weiter (N-1), `SPEC-339` Nr. 2 eine neue Instanz (N-2) |
| F-2 | geschlossen | `SPEC-382` Nr. 1 c) bindet an „im Mandanten der Anfrage … nicht in einem eigenen Bestand der Umsetzung“, wörtlich mit [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d); Nr. 8 zieht nach |
| F-3 | geschlossen | `POL-CT-24` baut die Identität des anderen Mandanten mit `active` wahr und dort aktiv angelegt; die Mutation „installationsweit“ liefert für sie `ALLOW` und wird rot |
| F-4 | geschlossen | `removing` steht mit Signatur in `SPEC-341` Nr. 1 c) und als Schritt in `SPEC-440` Nr. 5 g), wie [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) Nr. 1 und 2 es festlegen. Neue Lücken am Vertrag: N-3, N-5 |
| F-5 | geschlossen | `SPEC-384` Nr. 4 b) und d): Felder je Art nach `SPEC-383` Nr. 2, fehlendes Feld ohne Wert, Verweise in `links` mit Leser nach `SPEC-387` Nr. 9 b) (4); `ACCESS_REQUEST` mit `requestedRole` neben `requestedTarget` ist ein Verstoß |
| F-6 | geschlossen | F38 nennt [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) |
| F-7 | geschlossen | F44 und slice-436 nennen „freigeschaltetes Feld, das nicht in `restrictingFields` steht“ |
| F-8 | offen | Der falsche Aufrufer ist ersetzt, der neue ruft `planned` ebenfalls nicht (N-4) |
| F-9 | geschlossen an der Stelle; Klasse nicht vollständig | `SPEC-339` Nr. 2 trägt die Ausnahme an der Regel, `SPEC-119` Nr. 3 ebenso; `SPEC-341` Nr. 1 c) erzeugt eine neue Instanz (N-5) |
| F-10 | geschlossen | slice-412 Q1 gibt eine Antwort und folgt `SPEC-357` Nr. 2 |
| F-11 | geschlossen | `PRS-CT-01` setzt `validTo` gleich `at`; die Mutation `<` statt `≤` wird rot |
| F-12 | geschlossen | Startbedingung von slice-436 nennt slice-554, das `TargetObject.attributes` nach `SPEC-450` Nr. 2 baut |
| F-13 | geschlossen als Präzisierung | Siehe Abschnitt „Prüffrage F-13“ unten; eine Lücke am Weg ohne Handelnde bleibt (N-6) |
| F-14 | geschlossen | §6 nennt die Annahme („Solange `ObjectCommandPort.delete` der einzige Weg … ist“) |
| F-15 | angenommen | §6 führt es als akzeptiertes Negativ mit Grund |
| F-16 | geschlossen | `SPEC-137` Nr. 11 f) verweist auf e) und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p); p) sagt selbst „ist jedes Entfernen und Ändern kein Entzug, sondern ein neues Recht“, die Ausnahme verengt p) nicht |

**Prüffrage F-13 (Präzisierung oder Änderung der ADR):** Präzisierung.
[ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) Nr. 1 ruft `removing`
„nach Schritt g) und vor Schritt h)“. Gemeint sind die Schritte des Ablaufs eines ändernden Aufrufs nach `SPEC-440`
Nr. 5, und der Kontext nennt `ObjectCommandPort.delete`. Das Anwenden des Löschprotokolls (`SPEC-125` g)) hat diese
Schritte nicht und umgeht nach g) (1) Berechtigung, Wächter und Validierung. Nr. 4 der ADR bleibt wahr, weil die Bindung
des Teilnehmers in der Initialisierung vor dem Anwenden geprüft wird. Die Begründung in F47 („liefe ohne Transaktion des
Commands“) trägt die Abgrenzung nicht; g) (1) hat eine eigene Transaktion, und `removing` nimmt `tx`. Der tragende Grund
ist der abweichende Umfang: g) (5) entfernt Konten ohne die Bedingungen nach i), `IdentityRemovalParticipant` hält sie.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill. Die Kennungen `N-*` sind neu; die des
Vorberichts behalten `F-*`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Der Plan des Bau-Slice von F41 sagt weiter „Jede Liste innerhalb eines Eintrags ist eine Menge, auch `reviewers`“. Ein Bau nach dem Plan weist einen Prüffall mit `["a", "a"]` im Wert eines `LIST`-Attributs ab, `SPEC-384` Nr. 4 e) (5) lässt ihn jetzt zu. F-1 trat in Liefer-Punkt 1 (F-3) und hier (F-1) auf; die Korrektur hat die Spezifikation, nicht alle Träger der Festlegung erreicht. | Spec-Review Frage 1 (Widerspruch); Skill: Wiederholung eines Musters | slice-415 · „Jede Liste innerhalb eines Eintrags ist eine Menge, auch `reviewers` eines Datensatzes“ | nein | Quantor einer Fallunterscheidung weiter als ihre Grundmenge |
| N-2 | LOW | Die neue Ausnahme sagt, die Initialisierung schreibe bei „einem Mandanten ohne Zeile“ die Zeile; der Absatz darunter schreibt allein je Mandant, „der nicht `DELETED` ist“. Für einen `DELETED` Mandanten ohne Zeile sagen beide Sätze Verschiedenes; F45 und slice-529 („ein `DELETED` Mandant ohne Zeile bleibt“) folgen dem zweiten. Dieselbe Klasse wie N-1. | Spec-Review Frage 1 (Widerspruch in einer Stelle) | `spec/specification.md` · „Ausgenommen ist die Initialisierung bei einem Mandanten ohne Zeile: Sie schreibt die Zeile“ (`SPEC-339` Nr. 2) | nein | Quantor einer Fallunterscheidung weiter als ihre Grundmenge |
| N-3 | MEDIUM | `removing(tx, tenantId, typeId, objectId, causes)` erhält keinen Handelnden und liefert der Object-Komponente nichts. Die Folgen nach `SPEC-125` h) beenden Zuweisungen mit je einem Audit-Ereignis, das `actor` trägt (`SPEC-309` Nr. 6, `SPEC-123`). `SPEC-386` Nr. 7 b) prüft „das Löschen der Identität“ als Beenden; die Prüfung in `SPEC-440` Nr. 5 k) bekommt „die inzwischen bestimmte Änderung“, aber keine Stelle sagt, ob sie die von `removing` beendeten Zuweisungen sieht. Ein Bau mit Vorher aus `open` (Nr. 5 d)) erkennt das Beenden, ein Bau mit Vorher aus der Lesesicht nach `removing` nicht. | [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) (Signatur); Skill: Handlung ohne Port | `spec/specification.md` · „`removing(tx, tenantId, typeId, objectId, causes)` beim Löschen eines Objekts eines teilnehmerpflichtigen Typs“ (`SPEC-341` Nr. 1 c)) | nein | Vertrag ohne Handelnden und ohne Rückfluss in die nachfolgende Prüfung |
| N-4 | MEDIUM | Die Korrektur von F-8 nennt als zweiten Aufrufer „die Auswertung des ausgelieferten Modells (SPEC-385)“. `SPEC-382` bis `SPEC-385` lesen weder `PlannedRelationSource` noch vorgemerkte Zugriffe; die Aufrufer sind `SPEC-386` Nr. 4 c) und `SPEC-404` Nr. 3, beide mit `RightsChange.at`. Ein Bau nach dem Satz gibt der Entscheidung die Quelle und erteilt Rechte aus vorgemerkten Zugriffen, gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 2. F47-Zelle und slice-446 Nr. 9 („sonst der Zeitpunkt der Entscheidung“) tragen dasselbe. | Maintainability; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) | `spec/specification.md` · „bei der Auswertung des ausgelieferten Modells (SPEC-385) der Zeitpunkt der Entscheidung“ (`SPEC-388` Nr. 1 e) (2)) | nein | Verweis auf einen Aufrufer, der den Vertrag nicht ruft |
| N-5 | MEDIUM | Derselbe Punkt c) sagt neu „Eine `BlfException` aus `removing` bricht die Löschung ab“ und weiter unten unverändert „Der Teilnehmer weist keine Änderung ab“. `open-iam-identity` gibt in `removing` die Ausnahme von `IdentityRemovalParticipant` weiter (`SPEC-341` Nr. 10 d)). Ein Bau nach dem zweiten Satz fängt sie und löscht, obwohl etwa die offenen Anfragen nicht gescheitert sind. Die Ausnahme steht nicht an der Regel; dritte Instanz der Klasse nach Liefer-Punkt 1 F-9 und hier F-9. | Spec-Review Frage 1 (Widerspruch in einer Stelle); Skill: Wiederholung eines Musters | `spec/specification.md` · „Der Teilnehmer weist keine Änderung ab.“ (`SPEC-341` Nr. 1 c)) | nein | Ausnahme steht nicht an der allgemeinen Regel |
| N-6 | MEDIUM | Der neue Satz schließt `removing` beim Anwenden des Löschprotokolls aus, „dort gilt der Umfang nach SPEC-125 g) (1) bis (5)“. g) (2), (3) und (5) beenden Zuweisungen über die Zuweisungsschranke, lassen Anfragen scheitern und entfernen Konten, also Wirkungen in `open-iam-access`, `open-iam-governance` und `open-iam-provisioning`. Das Framework kennt die IAM-Module nicht, und `InitializationParticipant` hat keine Operation zum Anwenden einer Löschung. Damit hat dieser Weg keinen Vertrag, F47 nennt aber einen „zweiten Weg“. Die Lücke bestand vorher; der Satz schließt den einzigen benannten Vertrag aus. Schon geführt: slice-315 („Löschungen … über die Modulteilnehmer“) baut den Weg. | Skill: Handlung ohne Port | `spec/specification.md` · „Beim Anwenden einer Löschung aus dem Löschprotokoll (SPEC-125 g)) läuft `removing` nicht“ (`SPEC-440` Nr. 6 i)) | nein | Handlung ohne Port |
| N-7 | LOW | `Schärft:` der ADR nennt `SPEC-440` Nr. 5 h), Nr. 6 i) und `SPEC-341` Nr. 1 c). Der Satz steht in Nr. 5 g); geschärft sind außerdem `SPEC-125` c) und g) (1). Wer über die `Schärft:`-Felder sucht, welche ADR eine Spec-Stelle bewegt hat, findet `SPEC-125` und Nr. 5 g) nicht. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `docs/plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md` · „Nr. 5 h) und Nr. 6 i)“ | nein | Schärft-Feld deckt die bewegten Stellen nicht |
| N-8 | LOW | Die rote Mutation zu F47 „`removing` nach h) gerufen: die Identität mit Zuweisung endet mit `OBJECT_REFERENCED`“ trifft nicht: `role_assignment` besteht allein, solange die Zuweisung `ACTIVE` ist (`SPEC-309` Nr. 1 c)). Eine aktive Zuweisung hindert in beiden Reihenfolgen, eine künftige in keiner. Rot wird die Mutation erst mit einem Hindernis, das `removing` entfernt, etwa dem bestätigten Konto der Fitness Function der ADR. | Skill: Tragende Stelle ohne Fall | slice-558 §3 · „`removing` nach h) gerufen: die Identität mit Zuweisung endet mit `OBJECT_REFERENCED`“ | ja — Mutation „`removing` nach h)“ gegen den Fall mit künftiger Zuweisung | Rote Mutation mit Aufbau, der die Mutation nicht trifft |
| N-9 | INFO | „dort gilt der Umfang nach SPEC-125 g) (1) bis (5)“ lässt g) (6) (Neuberechnung, Aufträge, Audit, Outbox) aus. (6) ist kein Umfang, sondern Folge; wer die Aufzählung als abschließend liest, sucht dort Audit und Outbox nicht. | Maintainability | `spec/specification.md` · „dort gilt der Umfang nach SPEC-125 g) (1) bis (5)“ (`SPEC-440` Nr. 6 i)) | nein | Teilverweis auf eine Aufzählung ohne Grund der Grenze |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Vereinbarkeit mit [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) | geprüft, ohne Befund außer N-3, N-7: Signatur wörtlich, Aufruf bei jedem gebundenen Teilnehmer, nach Existenz und Version, vor den Referenzen, in der Transaktion der Löschung; Abbruch durch `BlfException`, h) sieht den Stand danach; andere Typen rufen nicht; die übrigen Module führen nichts aus; keine Accepted-ADR überschrieben |
| Transaktion und Mandantentrennung von `removing` | geprüft, ohne Befund: läuft in der `UnitOfWork` nach `SPEC-440` Nr. 5 nach Berechtigung e), eine Abweisung rollt alles zurück; `tenantId` und `tx` binden die Speicher nach `SPEC-441` Nr. 2 g) |
| `SPEC-125` c), g) (1), h), i) gegen `SPEC-440` Nr. 5 | geprüft, ohne Befund außer N-6, N-9: Prüfreihenfolge Berechtigung, Version, Folgen des Moduls, Referenzen an beiden Stellen gleich; die Ausnahmen in b) decken die Entfernungen durch `removing` |
| F-1-Klasse über alle neuen Festlegungen | geprüft: `SPEC-384` Nr. 4 b), d), e) (5), `SPEC-387` Nr. 9 b) (4), `SPEC-382` Nr. 1 c), `SPEC-440` Nr. 5 g), `SPEC-125` c), `SPEC-137` Nr. 11 f), `SPEC-119` Nr. 3 ohne Befund; Befunde N-1, N-2 |
| F-9-Klasse über alle neuen Festlegungen | geprüft: `SPEC-339` Nr. 2, `SPEC-119` Nr. 3, `SPEC-440` Nr. 6 i), `SPEC-125` b) ohne Befund; Befund N-5 |
| Lastenheft: F-2 gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), d) und [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) | geprüft, ohne Befund: a) verlangt die Verweigerung von jeder Umsetzung, an „im Mandanten nicht vorhanden“; gleiche Entscheidung für fremd und unbekannt |
| Neue Funktion ohne Lastenheft | geprüft, ohne Befund: `removing` ist ein Vertrag zu [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), die Feldregeln präzisieren die Prüffälle nach [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e), die Zeitgrenze von `planned` folgt `SPEC-424` Nr. 4 |
| Baubarkeit der neuen Plan-Zellen F31, F38, F41, F44, F47, F48 | geprüft, ohne Befund außer N-8: je Zelle ein Aufbau mit roter Mutation, die der Satz trägt |
| Decken-Regel (`spec/specification.md` samt Historie; Lastenheft und Sicht) | geprüft, ohne Befund: keine ADR-, Slice- oder Wellenkennung und kein Hash in den neuen Zeilen; Lastenheft und Sicht unverändert |
| Historie | geprüft, ohne Befund: die Zeile vom 2026-12-18 nennt jede geänderte Stelle, `POL-CT-24` und `PRS-CT-01` eingeschlossen |
| Sicht (`spec/architecture.md`) | geprüft, ohne Befund: Die Tabelle der Verträge führt `MutationParticipant` mit Aufrufer Object-Komponente und den vier IAM-Modulen; `removing` braucht keine neue Kante |
| Zeilenlänge der geänderten Dateien | geprüft, ohne Befund: neue Zeilen außerhalb der Tabellen unter 121 Zeichen; der Lauf `make docs-check-host` nach dem Commit hält es |
| Pläne slice-365, slice-378, slice-412, slice-436, slice-446 Nr. 6 | geprüft, ohne Befund außer N-4 (slice-446 Nr. 9) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Quantor einer Fallunterscheidung weiter als ihre Grundmenge · Vertrag ohne
Handelnden und ohne Rückfluss in die nachfolgende Prüfung · Verweis auf einen Aufrufer, der den Vertrag nicht ruft ·
Ausnahme steht nicht an der allgemeinen Regel · Handlung ohne Port · Schärft-Feld deckt die bewegten Stellen nicht ·
Rote Mutation mit Aufbau, der die Mutation nicht trifft · Teilverweis auf eine Aufzählung ohne Grund der Grenze

**Wiederkehrende Klassen:** In dieser Nachschau kehren drei Klassen der Vorrunde zurück. „Quantor einer
Fallunterscheidung weiter als ihre Grundmenge“ steht in N-1 und N-2 und tritt damit zum dritten Mal auf.
„Ausnahme steht nicht an der allgemeinen Regel“ (N-5) tritt ebenfalls zum dritten Mal auf, „Verweis auf einen
Aufrufer, der den Vertrag nicht ruft“ (N-4) zum zweiten Mal. Verlangt ist die vollständige Abdeckung der Klasse, keine
Einzelkorrektur. Jede Festlegung des Liefer-Punkts wird mit jedem Träger gelesen: Spezifikation, Satztabelle, Zellen von
§3 und den Plänen der Bau-Slices. Für die Verweis-Klasse gilt das je genanntem Aufrufer gegen dessen Text. Die ersten
beiden Klassen erreichen mit dieser Runde den Zähler drei; die Closure von slice-558 trägt sie ins Register (Skill
§Pflege).

## Verdikt

**Merge-blockierend:** nein. Kein Widerspruch zu ADR oder Lastenheft, keine Verletzung der Decken-Regel und keine
Zusage ohne Prüfform (Regel für Spec-Reviews, slice-382). N-4 nennt einen Aufrufer, der den Vertrag nicht ruft. Erst ein
Bau nach dem Satz bräche [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b); der Satz selbst
erteilt kein Recht. Von 16 Befunden sind 14 geschlossen, F-15 ist angenommen und F-8 offen.

**Übergabe:** Auftragsgemäß gehen die behebbaren Befunde an den Architect von slice-558 (Rückkante Review →
Spezifikation): N-1, N-2, N-4, N-5, N-7 als Satz- oder Planzug, N-8 als Zelle. N-3 berührt die Signatur der angenommenen
[ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md). Bleibt die Signatur,
legt eine Lesart in `SPEC-341` Nr. 1 c) fest, woher Handelnder und Änderung kommen. Ändert sie sich, braucht es eine
Folge-ADR (AGENTS.md §3.5). N-6 ist schon in slice-315 geführt und blockiert nicht; die Spezifikation des Vertrags
gehört vor dessen Bau. N-9 verlangt nichts. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558. Dieser
Report ersetzt keine Verifikation.
