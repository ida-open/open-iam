# Review-Report: slice-558 — 2026-12-19 (Nachreview der Spec-Sätze zu ADR-0127 und F34 bis F40)

**Review-Art:** Spec-Review (MR-005) der Sätze, die
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) nach ihrer Annahme in die
Spezifikation und die Sicht trägt, und der Festlegungen F34 bis F37, F39 und F40. Unabhängiger Lauf in frischem
Kontext, eine Runde. Blockierend sind nach dem Adaptions-Block der Rolle allein ein Widerspruch zu ADR oder
Lastenheft, ein Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform; alles Übrige geht an den Verfasser oder
einen Folge-Slice.

**Gegenstand:** Commit `005af2bf2` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit `git show`; dazu
die Stellen der Spezifikation am selben Stand, auf die die geänderten Sätze verweisen. Ungesicherte Änderungen
anderer Läufe im Arbeitsbaum sind nicht Gegenstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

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

**Eingangs-Kontext:**

- slice-558 §3 (Festlegungen F34 bis F40, F47, Satztabelle „Löschen mit Teilnehmer und Policy-Nachtrag“) und §6;
  die Vermerke in slice-375, slice-377 und slice-378
- [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) (`Accepted`), Entscheidung
  Nr. 1 bis 8 und `Schärft:`
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), c), d), i), k) samt „Negative (Mandant)“
- Spezifikation: SPEC-440 Nr. 2, 5, 6; SPEC-341 Nr. 1, 10; SPEC-388 Nr. 1 a), b), e) und Nr. 7; SPEC-382 Nr. 1, 8;
  SPEC-385; SPEC-460 Nr. 7, 10; SPEC-125; SPEC-424 Nr. 6, 7; SPEC-310 Nr. 6; SPEC-311 Nr. 4; SPEC-314 Nr. 4;
  SPEC-412 Nr. 7; SPEC-123 e1); SPEC-653 Nr. 2; SPEC-451 Nr. 6; Sicht ARC-002
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | MEDIUM (blockierend: Widerspruch zur ADR) | `open-iam-identity` vereinigt die Wirkungen der `removeIdentity`-Aufrufe allein nach SPEC-440 Nr. 6 i) (1), also zusammenlegend; [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 2 verlangt die Vereinigung „nach Nr. 5“, die auch den Abbruch bei einer Zuweisungs-, Datensatz- oder `pendingId` zweier Teilnehmer umfasst. Da allein `open-iam-identity` als `MutationParticipant` eine nicht leere Wirkung liefert, erreicht ein Doppel aus `open-iam-access` und `open-iam-governance` die Prüfung nach (2) nie und wird mit unbestimmtem `before`/`after` zusammengelegt; Fall (h) der Fitness Function prüft allein zwei `MutationParticipant`. | [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 2, Nr. 5 | `spec/specification.md` · „eigenen nach SPEC-440 Nr. 6 i) (1).“ (SPEC-341 Nr. 1 c) (4)) | ja — Fall mit zwei `removeIdentity`-Umsetzungen, die dieselbe Zuweisungskennung nennen, in `make test` | Aufrufer, der den Vertrag nicht ruft |
| R-2 | MEDIUM (blockierend: Zusage ohne Prüfform) | Bei `SOD_EXCEPTION_CHANGE` und `DEPUTYSHIP_CHANGE` beim Löschen nennt (5) „Auslöser System“ ohne `principalId`; die Rückfallregel in Nr. 6 b) („Name der Arbeit nach SPEC-486 bzw. SPEC-531“) greift in einem Command nicht, also lässt der Satz den `actor` dieser Audit-Ereignisse offen. Für diese beiden Zeilen und für `PROVISIONING_DECISION` mit `provisioning-worker` beim Löschen führt weder F47 noch die Fitness Function einen Fall. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 6 | `spec/specification.md` · „bei `SOD_EXCEPTION_CHANGE` (Ende) der Auslöser“ (SPEC-440 Nr. 6 i) (5)) | ja — Fall im Use Case mit Ausnahme, Vertretung und offenem Auftrag beim Löschen, der `actor` je Ereignis vergleicht | Zusage ohne Prüfform |
| R-3 | MEDIUM | SPEC-388 Nr. 1 b) nimmt beim Löschen das Vorher jedes geführten Eintrags „allein aus dessen `before`, nicht aus der Lesesicht“, derselbe Absatz lässt das Vorherbild die Gleichheitsformen „der Lesesicht“ nennen, und `ObjectInstance` trägt keine. Für die Objekte aus `objects`, die die Object-Komponente vor h) entfernt (`delete` entfernt auch die Gleichheitsformen), hat das Vorher so keine Formen: Ein Vergleich `D1` ist vorher unbekannt, ein Verbot trifft vorher zu und entfällt nachher, und die Löschung endet `OWN_ADVANTAGE_REJECTED`, obwohl kein Gewinn vorliegt. Wann `before` eines Objekts aus `objects` gelesen wird, sagt allein Nr. 6 i) (4) mit „Stand in der Lesesicht“, nicht vor dem Entfernen wie bei den Relationen in Nr. 5 g). | SPEC-388 Nr. 1 b) (Vorherbild, nach dem Merge von slice-556), [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 4 | `spec/specification.md` · „nimmt der Guard das Vorher jedes“ (SPEC-388 Nr. 1 b)) | ja — Fall im Use Case mit `DETERMINISTIC`-Attribut am Konto und Verbot darauf, Löschung muss gelingen | Ausnahme, die nicht an der allgemeinen Regel steht |
| R-4 | MEDIUM | Die Objekte und Relationen aus den Wirkungen entfernt die Object-Komponente in g); zu l) steht allein „was die Wirkungen nach g) nennen, ist dann schon entfernt“. Ob `MutationParticipant.apply` sie als Teil der geschriebenen Änderung erhält, sagt keine Stelle; SPEC-653 Nr. 2 b) invalidiert Entscheidungen allein über `apply` „mit der geschriebenen Änderung“ und verlangt `objectsChanged` nur von Modulen, die ohne die Object-Komponente schreiben. Ein Bau, der `apply` nur die Schreibvorgänge aus l) gibt, lässt eine externe Entscheidung, deren Abhängigkeitsstand allein die Gruppe eines entfernten Zugriffs nennt, ohne Invalidierung stehen; dasselbe gilt für `open-iam-provisioning` nach SPEC-451 Nr. 6. | SPEC-653 Nr. 2 b), SPEC-451 Nr. 6 | `spec/specification.md` · „was die Wirkungen nach g) nennen, ist dann schon“ (SPEC-440 Nr. 5 l)) | ja — Fall mit `blf-decision`, Entscheidung mit Abhängigkeit auf die Gruppe eines Zugriffs aus Anfrage, Löschen der Identität | Aufrufer, der den Vertrag nicht ruft |
| R-5 | MEDIUM | F35 nimmt den gelesenen `DECIMAL` von der Grenze aus, damit ein gespeicherter gültiger Wert keine Entscheidung zu `POLICY_UNAVAILABLE` macht; der Satz unterwirft aber jedes „Ergebnis einer Funktion“ der Grenze, auch das von `coalesce` oder `if`, das den gelesenen Wert unverändert weitergibt. `coalesce(betrag, 0)` über einem Wert mit 40 Stellen ist so `EVALUATION_ERROR`, `betrag` allein nicht; der Fall zu F35 prüft allein `eq` und `add`. | SPEC-460 Nr. 7 a), slice-558 §3 F35 | `spec/specification.md` · „Die Grenzen gelten für Ergebnisse von Funktionen.“ (SPEC-460 Nr. 7 a)) | ja — Fall mit `coalesce` über einem gelesenen Wert mit mehr als 38 Stellen | Quantor weiter als seine Grundmenge |
| R-6 | LOW | Der neue Satz zu `pending` verweist für „beim Löschen mit Teilnehmer“ auf SPEC-440 Nr. 6 k); Nr. 6 endet mit j), der Ablauf steht in Nr. 6 i). | Maintainability | `spec/specification.md` · „beim Löschen mit Teilnehmer (SPEC-440 Nr. 6“ (SPEC-388 Nr. 1 b)) | nein | Verweis, der nicht ankommt |
| R-7 | LOW | Die Verweigerung eines nicht vorhandenen Ziels durch jede Umsetzung stützt der Satz auf [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) und k); tragend sind a) (Vertrag jeder Umsetzung, Mandanten getrennt) und i) samt „Negative (Mandant)“, wie der Plan zu F40 selbst i) nennt. c) betrifft fehlende Werte und Verbot vor Erlaubnis. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), i) | `spec/specification.md` · „Ziel, das in keinem Mandanten vorhanden ist ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)“ (SPEC-382 Nr. 1 h)) | nein | falscher Lastenheft-Punkt |
| R-8 | INFO | Die Lesart von „braucht“ in [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) (F34) steht als Lesart der Spezifikation bereits im Text; der Plan legt sie dem Operator mit Empfehlung vor, eine Bestätigung ist im Gegenstand nicht festgehalten. Zuständig: Operator. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) | `spec/specification.md` · „Lesart der Spezifikation: Ein Wert, dessen“ (SPEC-385 Nr. 4) | nein | — |
| R-9 | INFO | `RemovalEffect` führt `auditEvents[]` ohne Elementtyp; [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 2 nennt `List<AuditEventDraft>`. `AuditWriter.append` führt seine Liste ebenso ohne Typ, die Form folgt aus (4) und SPEC-123. | [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 2 | `spec/specification.md` · „identityMembership: IdentityMembershipChange, auditEvents[]“ (SPEC-341 Nr. 1 c)) | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel (`spec/`, hinzugefügte Zeilen) | geprüft, ohne Befund: keine ADR-, Slice-, Wellen- oder F-Kennung, kein Commit-Hash; ARC-002 ohne ADR-Bezug und ohne eigene Zusage |
| `Schärft:` von [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) gegen die bewegten Stellen | geprüft, ohne Befund: SPEC-440 Nr. 2 h), Nr. 5 g), h), k), l), n), Nr. 6 b), i); SPEC-341 Nr. 1 c), Nr. 10 d); SPEC-125 b), c), h), i); SPEC-388 Nr. 1 b), e); SPEC-424 Nr. 6 b), Nr. 7; SPEC-310 Nr. 6 d); SPEC-311 Nr. 4 e); SPEC-314 Nr. 4; SPEC-412 Nr. 7; SPEC-123 e1); ARC-002 — jede liegt im Feld |
| Treue zu [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 1 bis 8 außer R-1 und R-9 | geprüft, ohne Befund: Signaturen, Inhalt der Wirkung, Reihenfolge Vorlesen → `removing` → Entfernen → h), eine Prüfung in k), `ownAudit` mit genau einem `ACCESS_GRANT_CHANGE` und einem `RelationChanged.v2`, Vertragsrand mit `IllegalStateException` ohne Kennungen, kein `removing` beim Löschprotokoll |
| Ausnahmen an der allgemeinen Regel (SPEC-440 Nr. 2 h), Nr. 6 b); SPEC-125 b), c); SPEC-310 Nr. 6 d); SPEC-311 Nr. 4 e); SPEC-314 Nr. 4; SPEC-412 Nr. 7; SPEC-123 e1)) | geprüft, ohne Befund außer R-3: jede allgemeine Regel nennt den Fall des Löschens oder verweist auf Nr. 6 i) |
| Mandant beim Löschen | geprüft, ohne Befund: die trennende Eingabe ist der Mandant des `WriteContext`; ein Objekt oder eine Relation der Wirkung außerhalb des Mandanten bricht ab |
| F34 gegen SPEC-460 Nr. 10 a), c), e) und SPEC-385 Nr. 3 | geprüft, ohne Befund: der fehlende Wert reicht wie in Nr. 10 a) durch, die drei Funktionen werten ihn nach c) aus, Nr. 3 (fehlende Quelle) bleibt davor; das Beispiel `isNull(eq(rank, 1))` folgt daraus |
| F36, F37 gegen SPEC-385 Nr. 5, 8 c), 9 und `PolicyReadView.relations` | geprüft, ohne Befund: die Datenhaltung liefert je Art und Richtung mit Kennzeichen ruhend, die Zählung hängt damit allein vom Datenstand ab |
| F39, F40 gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), i), k), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) und SPEC-387 Nr. 1 (Form der Abfrage) | geprüft, ohne Befund außer R-7: fremdes und unbekanntes Ziel verweigert gleich; die Abfrage weist ein fehlendes Ziel schon mit `SCHEMA_VALIDATION_FAILED` ab, kein Widerspruch zur Nicht-Bildbarkeit am Port; der Objektport prüft die Existenz des Ziels vorher (SPEC-440 Nr. 5 e)) |
| Rote Mutation je Festlegung (F34 bis F37, F39, F40, F47) | geprüft: jede nennt Fall und Mutation; Lücken allein R-1 (Weg über `removeIdentity`), R-2 und R-5 |
| Vermerke in slice-375, slice-377, slice-378 | geprüft, ohne Befund: sie geben die Sätze der Spezifikation wieder |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Aufrufer, der den Vertrag nicht ruft · Zusage ohne Prüfform · Ausnahme, die nicht
an der allgemeinen Regel steht · Quantor weiter als seine Grundmenge · Verweis, der nicht ankommt · falscher
Lastenheft-Punkt

„Aufrufer, der den Vertrag nicht ruft“ tritt in diesem Lauf zweimal auf (R-1, R-4), beide am Weg der Wirkung von den
Modulen bis zu den Empfängern der Object-Komponente. Die Klasse verlangt eine Abdeckung des ganzen Wegs: jeder
Empfänger einer Wirkung (Vereinigung in `open-iam-identity`, Prüfung, `apply` jedes `MutationParticipant`, Outbox,
Audit) mit der Regel, die er auf sie anwendet — nicht allein die zwei Stellen.

## Verdikt

**Merge-blockierend:** ja — kein HIGH; R-1 weicht von
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 2 ab, und R-2 sagt
Handelnde ohne Prüfform zu.
Beide blockieren nach der Regel für Spec-Reviews. R-3 bis R-5 sind MEDIUM ohne Widerspruch zu ADR oder Lastenheft
und gehen an den Verfasser oder einen Folge-Slice; R-6 bis R-9 an den Verfasser.

**Übergabe:** Findings gehen an den Architect als Verfasser der Sätze; die Finding-Klassen gehen in die
Slice-Closure §7. Der Report ersetzt keine Verifikation.

## Nachschau 2026-12-19

**Gegenstand:** Commit `0e3149b7a` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit `git show`; dazu
`18cfb61c7` auf demselben Zweig, soweit er SPEC-385, SPEC-460 und SPEC-461 berührt. Eine Runde, geprüft werden die
Korrekturen zu R-1 bis R-7 und R-9; R-8 liegt beim Operator. Gleicher Skill, gleiches Modell.

| ID | Ausgang | Beleg |
|---|---|---|
| R-1 | geschlossen | SPEC-341 Nr. 1 c) (4) und Nr. 10 d) vereinigen nach SPEC-440 Nr. 6 i) (1) und (2), mit Abbruch auch zwischen den Wirkungen von `open-iam-access` und `open-iam-governance`; Fall (i) mit roter Mutation |
| R-2 | geschlossen | `lifecycle-scheduler` für das Ende von Ausnahme und Vertretung, `provisioning-worker` mit voller Form, an der allgemeinen Regel in SPEC-311 Nr. 4 e) und SPEC-412 Nr. 7; Fall (l) mit roter Mutation |
| R-3 | geschlossen | Stand und Formen werden in SPEC-440 Nr. 5 g) vor dem Entfernen gelesen und als `beforeEqualityForms` geführt; die Ausnahme steht an der Vorherbild-Regel in SPEC-388 Nr. 1 b); Fall (m) mit roter Mutation |
| R-4 | geschlossen | `apply` erhält das gelöschte und jedes entfernte Objekt und jede entfernte Relation (SPEC-341 Nr. 1 c), SPEC-440 Nr. 5 l), Nr. 6 i) (3)); SPEC-125 i) schließt einen Auftrag daraus aus; Fälle (j) und (k) |
| R-5 | geschlossen | SPEC-460 Nr. 7 a) nimmt durchreichende Funktionen aus; der Fall zu F35 führt `coalesce` und `if` mit Mutation |
| R-6 | geschlossen | Verweis auf SPEC-440 Nr. 6 i) |
| R-7 | geschlossen | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und i) |
| R-9 | geschlossen | `auditEvents: List<AuditEventDraft>` |

**`beforeEqualityForms` und
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md):** Die ADR legt in Nr. 4 fest,
dass die Lesesicht für kein Vorher eines geführten Eintrags Quelle ist, und ihr `Schärft:` nennt SPEC-388 Nr. 1 b) und
SPEC-440 Nr. 5 g). Gleichheitsformen gehören nach SPEC-388 Nr. 1 b) zum Vorherbild und stehen nicht in
`ObjectInstance`; ein Vorher ohne Lesesicht braucht sie also in der Änderung. Das Feld setzt Nr. 4 um und trifft keine
neue Entscheidung; die abgewiesene Alternative F der ADR (Entfernen erst nach k)) bleibt abgewiesen. Eine Folge-ADR
ist nicht nötig. Die Konsequenzen der ADR nennen als Vertragsänderung allein `pending`; das ist eine
Unvollständigkeit der Begründung, kein Widerspruch (N-2).

**Neue Widersprüche:** keine gefunden. `18cfb61c7` ändert in SPEC-461 Nr. 2 das Schreiben eines `INTEGER` als
`DECIMAL` und in SPEC-460 Nr. 3 c) den Typ einer Sammlung über einen Pfad; die Ausnahme „auch nach `DECIMAL`
gewandelt“ in SPEC-460 Nr. 7 a) passt dazu, und Nr. 7 c) gilt für den geschriebenen Wert unverändert. SPEC-385 Nr. 7 d)
aus `18cfb61c7` berührt die Sätze dieses Berichts nicht. Die Vorherbild-Regel nach slice-556 nennt die Formen der
Lesesicht weiter für jeden Erzeuger ohne `beforeEqualityForms`; der Vergleich nach SPEC-386 Nr. 4 a) liest `before`,
`after` und `afterEqualityForms` wie bisher.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Die Spalte „Festlegung“ zu F35 im Plan nennt weiter „Ergebnisse von Funktionen“; die Spezifikation sagt „Werte, die eine Funktion berechnet“ und nimmt durchreichende Funktionen aus. Die Spalte „Fall“ folgt der Spezifikation. Zuständig: Verfasser. | slice-558 §3 F35 | slice-558 · „die Grenze von 38 Stellen gilt für Ergebnisse von Funktionen“ | nein | — |
| N-2 | INFO | `beforeEqualityForms` ändert den Vertrag `RightsChangeGuard`; die Konsequenzen von [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) nennen allein `pending`. Ein Guard, der das Feld außerhalb des Löschens erhält, ist nicht als Vorbedingung abgewiesen; jeder andere Erzeuger lässt es weg. Zuständig: Architect, bei der nächsten Berührung. | [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Konsequenzen | `spec/specification.md` · „jeder andere Erzeuger lässt es weg“ (SPEC-388 Nr. 1 b)) | nein | — |

**Verdikt der Nachschau:** nicht mehr merge-blockierend. R-1 bis R-7 und R-9 sind geschlossen, R-8 liegt beim
Operator, N-1 und N-2 sind INFO. Nach der Regel für Nachschauen wird nichts mehr korrigiert.
