# Review-Report: slice-558 — 2026-12-19 (Nachprüfung ADR-0125)

**Review-Art:** Gezielte Nachschau vor der Vorlage an den Operator. Geprüft wird, ob
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) die Befunde W-1 bis W-7
und W-10 aus `2026-12-19-slice-558-adr-0125-neuentwurf-pruefung.md` schließt und ob die Überarbeitung eine neue
fail-open-Lücke oder einen Widerspruch zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) oder
[ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) erzeugt. Unabhängiger Lauf in frischem
Kontext; eine Runde.

**Gegenstand:** Commit `f94658298` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit `git show` am Stand
`cd606d577`: die ADR (`Proposed`) und slice-558 §3 und §6 (F01/F02). Die Spezifikation ist am selben Stand gelesen;
ungesicherte Änderungen anderer Läufe im Arbeitsbaum sind nicht Gegenstand.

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Vorbericht `2026-12-19-slice-558-adr-0125-neuentwurf-pruefung.md` (W-1 bis W-10, Abläufe A-1 bis A-7)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod)
- `SPEC-309` Nr. 1 bis 3; `SPEC-311` Nr. 3 und 4; `SPEC-386` Nr. 8 und 9; `SPEC-401` Nr. 4; `SPEC-402` Nr. 2, 8
  und 9; `SPEC-440` Nr. 2; `SPEC-441` Nr. 4 f); `SPEC-253` (Richtung von `role_assignment`)
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) (beide `Accepted`)
- `AGENTS.md` §3.5 und §3.7

---

## Neu durchgerechnete Abläufe

„Menge(S, v)“ ist die Urhebermenge des Stands S zur Version v nach Nr. 4 a).

**A-2 — Eigenänderung mit neuem Wert (hält).**
1. U setzt `zielrolle` an Abteilung B. V ändert `abteilung_kurz` an Us Identität I; Ereignisversion e.
2. Schritt 1 schreibt `wunschrolle := attr(path [x_abteilung], zielrolle)`, neuer Wert, Version e+1. Nach Nr. 3 c)
   und 5 a) vereinigt die Transaktion {V} ∪ Menge(I/`x_abteilung`) ∪ Menge(B.`zielrolle`) ∋ U in I.`wunschrolle`.
3. Schritt 2 `ASSIGN_ROLE` mit `roleId := wunschrolle`. O verwendet den Wert der belegten Eigenänderung und liest nach
   Nr. 4 a) Menge(I.`wunschrolle`, e+1) ∋ U; N liest zur gesperrten Version, ebenso ∋ U.
4. Beide Kandidaten: `OWN_ADVANTAGE_REJECTED`. W-1 ist für diesen Fall geschlossen.

**A-2' — Eigenänderung mit gleichem Wert nach einer fremden Version (fail-open, X-1).**
1. W hat früher `wunschrolle = R` an I gesetzt. U setzt `zielrolle = R` an B. V ändert `abteilung_kurz` an I;
   Ereignisversion e.
2. Vor Schritt 1 ändert X `telefon` an I; Version e+1. Mit `wunschrolle` hat das nichts zu tun.
3. Schritt 1 schreibt `wunschrolle := R`, gleicher Wert, keine Version (`SPEC-440` Nr. 2 d)). Nach Nr. 2 vereinigt
   der Träger trotzdem {V} ∪ … ∋ U, nach Nr. 4 a) „mit der Objektversion, die nach der Transaktion gilt; ohne neue
   Version ist das die bisherige“, also mit e+1.
4. Schritt 2: Eine belegte Eigenänderung gibt es nicht, weil keine Version entstand. O verwendet `wunschrolle` zur
   Ereignisversion e und liest Menge(I.`wunschrolle`, e). Der Eintrag aus Schritt 1 entstand, während e+1 galt, und
   fehlt; die Menge trägt W, nicht U.
5. N liest zur gesperrten Version ≥ e+1 und enthält U. Weg und Befehlsfelder sind gleich (R), also wirkt O
   (`SPEC-401` Nr. 4 c)). `ASSIGN_ROLE` R an I mit {V, W, …}: besteht.
6. Hätte U `zielrolle` nicht auf R gesetzt, hätte Schritt 1 einen anderen Wert geschrieben, O hätte die Eigenänderung
   verwendet und U nicht R erhalten. Us eigene, nicht geprüfte Änderung bestimmt die Wirkung; U gewinnt R.
Ohne die fremde Version e+1 entsteht der Eintrag zu e, und O liest ihn; das ist der Fall, den die Konsequenzen
(„vereinigt er nach Nr. 2 trotzdem, zur bisherigen Version, und O liest sie dort“) und die Fitness Function nennen.

**A-3 — Gespeichertes berechnetes Attribut (hält).**
1. `c = if(flag, x, y)` an I, `flag` falsch. U setzt `x`; der Positionsträger von `x` erhält U (Nr. 2 a)).
2. Das Zurückschreiben ergibt denselben Wert, keine Version, vereinigt aber nach Nr. 2 a) und 3 b) Menge(`flag`) ∪
   Menge(`x`) ∋ U ∪ Menge(`y`) in `c`. Fällt der Auftrag mit einem anderen zusammen oder läuft er später, liest jeder
   spätere Lauf Menge(`x`) ∋ U erneut.
3. V setzt `flag`; der Lauf schreibt `c = x` mit {V} und denselben Mengen. Die Prüfung der Berechnung bleibt bei
   `SPEC-386` Nr. 8 b), die Ursachen des Ereignisses ebenso.
4. Die Instanz liest `c`, Menge ∋ U; `ASSIGN_ROLE` an I: `OWN_ADVANTAGE_REJECTED`. W-2 ist geschlossen; die Abweisung
   hängt am Zeitpunkt, den der Halbsatz in g) offenlässt, der Vorteil entsteht nicht.

**Option M — `c = x oder y` (Ablehnung trägt).** `y` wahr von W. U setzt `x` wahr, `c` bleibt wahr. W setzt `y`
falsch, `c` bleibt wahr und hängt allein an `x`. Unter M (Vereinigung nur bei geänderter Form) trägt `c` keinen Eintrag
von U: fail-open, wie die Tabelle sagt. Unter K vereinigt das Zurückschreiben in Schritt 1 und 2 trotz gleicher Form
Menge(`x`) ∋ U in `c`. Die Begründung gegen M hält.

**W-5 — Funktionstrennung (hält).**
1. U trägt Rolle A an I; A und B stehen in Funktionstrennung (`SPEC-311` Nr. 3).
2. U beendet A selbst. Die Zuweisungsschranke vereinigt {U} in die Zuweisungslage (I, A) (Nr. 2 c), Nr. 6 d)); beim
   Beenden entfällt `OWN_ASSIGNMENT` (`SPEC-402` Nr. 9 d)).
3. Die Instanz aus Vs Ereignis weist U die Rolle B zu. Der Befehl liest nach Nr. 5 c) die Lagen (I, B) und, über die
   Funktionstrennung, (I, A) an jeder Identität der Person; (I, A) enthält U ohne `onlyBy`.
4. Urheber {V, U, …}: `OWN_ADVANTAGE_REJECTED`. Ohne das Beenden: `SOD_CONFLICT`. U gewinnt B auf keinem der beiden
   Wege. Läuft das Beenden an einer zweiten Identität I2 derselben Person, liest der Befehl (I2, A) ebenso.

## Ergebnis je Befund des Vorberichts

| Befund | Ergebnis | Grund |
|---|---|---|
| W-1 | teilweise geschlossen | Nr. 4 a) liest die Menge zur verwendeten Version, Nr. 3 c) trägt die Pfadlesungen in die Eigenänderung (A-2). Rest: gleicher Wert nach einer fremden Version (A-2', X-1). |
| W-2 | geschlossen | Nr. 3 b) mit nicht gewählten Zweigen und Pfaden, Nr. 2 a) auch ohne neue Version (A-3); `SPEC-386` Nr. 8 b) und `SPEC-004` stehen in `Schärft:`. |
| W-3 | geschlossen | Nr. 4 b): Träger in derselben Transaktion nach den Relationen bzw. Zuweisungen gelesen, sonst `unknown`; Unit-Fall mit gestellter Nebenläufigkeit. |
| W-4 | geschlossen | Nr. 6 d): Ruheeinträge allein über einen Port mit Pflicht-`CauseSet`, die drei IAM-Wege schreiben über ihn; Vertragsfall nennt das Entfernen. |
| W-5 | geschlossen | Zuweisungslage als Stand, gelesen vom Befehl (Nr. 1 c), 5 c)); Ablauf oben. Zur Ausnahmeliste in Nr. 5 c) siehe X-2. |
| W-6 | geschlossen | Nr. 6 b): neue Relationsart und neues Attribut beginnen mit den `causes` der Aktivierung; Entscheidung, Konsequenzen, Plan und Unit-Fall stimmen überein. |
| W-7 | geschlossen | `SPEC-386` Nr. 8 d) steht in `Schärft:`, Nr. 5 a) nennt die Ursachen eines Ereignisses aus `EMIT_EVENT`, Unit-Fall rot unter der Mutation. |
| W-10 | geschlossen | Lesarten heißen nach ihrem Inhalt, Plan und ADR nennen K bzw. A, C und V gleich. |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| X-1 | HIGH | Nr. 4 a) ordnet den Eintrag einer Schreibung ohne neue Version „der bisherigen“ Version zu. Liegt zwischen Ereignisversion e und der Eigenschreibung mit gleichem Wert eine fremde Version e+1, steht der Eintrag bei e+1. O verwendet dann den Wert zu e, weil ohne Version keine belegte Eigenänderung besteht, und liest den Eintrag nicht („während v galt“ endet mit e+1). Bei gleichen Kandidaten wirkt O. Ablauf A-2': U bestimmt mit der eigenen, nicht geprüften Änderung von `zielrolle`, dass O den alten Wert R verwendet, und erhält R. Die Konsequenzen sagen für diesen Fall „und O liest sie dort“; das gilt nur ohne fremde Version dazwischen. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), „gewinnt sie auch dann nicht“; `SPEC-401` Nr. 4 a) und c) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „ohne neue Version ist das die bisherige“ | nein — der Fall W-1 der Fitness Function schreibt den gleichen Wert ohne fremde Version dazwischen | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| X-2 | LOW | Nr. 5 c) nennt „allein“ Eindeutigkeit, offene Anfrage und Kataloge als Prüfungen ohne Stand. Die Zuweisungsschranke liest außerdem gültige Ausnahmen der Funktionstrennung (`SPEC-311` Nr. 3 und 4), Zustand und wirksame Verantwortliche der Identität (`SPEC-309` Nr. 3 b)) und die Genehmigungspflicht (Nr. 3 d)); keine davon ist als Stand nach Nr. 1 oder als Ausnahme genannt. Der Trigger „ein Befehl prüft einen Zustand außerhalb von Nr. 1 und der Ausnahme in Nr. 5 c)“ ist damit schon bei der Annahme erfüllt. Einen Weg zu einem Vorteil fand die Prüfung nicht: Eine Ausnahme genehmigt allein ein Security Officer außerhalb der Person des Begünstigten, und g) schließt den Genehmigenden schon aus. | Maintainability; `SPEC-309` Nr. 3; `SPEC-311` Nr. 4 a) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Ausgenommen sind allein zwei Prüfungen“ | nein | Aufzählung unvollständig neben einer allgemeinen Regel |
| X-3 | LOW | Bestand und Nr. 5 c) belegen die Funktionstrennung „je Person“ bzw. „an jeder Identität der Person“ mit `SPEC-309` Nr. 2. Nr. 2 sind die Zustände einer Zuweisung; die Serialisierung je Person steht in Nr. 3 a), die Prüfung in Nr. 3 g) und `SPEC-311` Nr. 3. | Maintainability | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „an jeder Identität der Person (SPEC-309 Nr. 2)“ | nein | Falsche Stelle zitiert |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zuweisungslage gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), Ausnahme der eigenen Anfrage | geprüft, ohne Befund: das Ausführen einer eigenen Anfrage trägt `OWN_ASSIGNMENT`, `onlyBy` wandert (`SPEC-402` Nr. 9 d) und g)), eine bestehende Zuweisung derselben Rolle bleibt über `SPEC-309` Nr. 3 e) ohne Wirkung; erst Beenden oder Ablauf machen U zum gewöhnlichen Eintrag, und das steht in den Konsequenzen und in §6 Frage 2 |
| Zuweisungslage und `role_assignment` | geprüft, ohne Befund: `role_assignment` geht von der Rolle zur Identität (`SPEC-253`), ein vorwärts gelesener Pfad ab einer Identität erreicht sie nicht; die Zuweisungslage ist je Identität und Rolle geschnitten (Option L) |
| Zuweisungslage und `SPEC-309`: Nebenläufigkeit, zweite Identität der Person, Austritt, zeitgesteuertes Ende | geprüft, ohne Befund: die Schranke serialisiert je Person und vereinigt in derselben Transaktion (Nr. 4 b), 6 d)); jedes Beenden, auch durch Frist oder Austritt, schreibt die Lage |
| [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | geprüft, ohne Befund außer X-1: Nr. 4 a) ergänzt die Urheber von O um die Menge der verwendeten Eigenänderung; Bildung, Wahl, Fallback, Wegwechsel und Folgeinstanz bleiben, keine Festlegung wird aufgehoben, kein Verstoß gegen §3.5 |
| [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) | geprüft, ohne Befund: `onlyBy`, `checked` und `exemptAt` wandern mit jeder Vereinigung, auch in die neuen Träger; die Geltung liest die Prüfung beim Bezug |
| Nr. 2 a) „wenn die Transaktion sie nennt“ gegen `SPEC-440` Nr. 2 c) | geprüft, ohne Befund: `update` nennt nur geänderte Attribute, eine Pflege der eigenen Telefonnummer zieht keine anderen Positionen nach |
| Nr. 3 b) Zurückschreiben, zusammengefasste und spätere Aufträge, transitive Berechnung | geprüft, ohne Befund: jeder Lauf liest die Mengen seiner Eingaben neu, eine berechnete Eingabe bringt ihre eigene Menge |
| Option M und die übrigen Alternativen | geprüft, ohne Befund: Beispiel unter M ist unter M fail-open, unter K nicht; L begründet den Schnitt je Rolle |
| Verlinkung und Zeilenlänge dieses Berichts | geprüft mit `make docs-check-host` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren (X-1;
Rest von W-1) · Aufzählung unvollständig neben einer allgemeinen Regel (Wiederkehr aus Q-9) · Falsche Stelle zitiert
(Wiederkehr aus Q-8 und W-9)

## Verdikt

**Merge-blockierend:** ja für die Vorlage von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) zur Annahme, solange X-1
offen ist; nein für den übrigen Inhalt.

- W-2 bis W-7 und W-10 sind geschlossen, W-1 bis auf X-1. Die Zuweisungslage erzeugt keine neue fail-open-Lücke und
  keinen Widerspruch zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) oder
  [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md).
- X-1 ist eng: Es braucht eine Eigenschreibung mit gleichem Wert, eine fremde Version zwischen Ereignis und Schritt
  und die Wahl von O. Die Stelle ist örtlich (Nr. 4 a), Zuordnung des Eintrags einer Schreibung ohne Version zu O), und
  die Konsequenzen behaupten für genau diesen Fall Abdeckung. Die Klasse ist dieselbe wie zuvor; vollständig abgedeckt
  ist sie, wenn jede Schreibung, die eine Instanz selbst an einer Position verlangt, auch ohne Version in jeden
  Kandidaten dieser Instanz eingeht.
- X-2 und X-3 ändern die Entscheidung nicht.
- Nach einer Korrektur von X-1 genügt eine gezielte Nachschau allein dieser Stelle; danach ist die ADR vorlagefähig.

**Übergabe:** Die Befunde gehen an den Architect von slice-558 (Rückkante Review → ADR). Die **Finding-Klassen** gehen
in die Closure-Notiz von slice-558.

---

## Nachschau zu X-1 bis X-3 (2026-12-19)

**Gegenstand:** Commit `dd96cc092` auf dem Zweig `slice-558`, gelesen mit `git show`: in
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 4 (neu), die
Leseordnung, die Liste in Nr. 5 c), die Verweise auf `SPEC-309` und `SPEC-311`, die Folgeänderungen in Nr. 3, Nr. 6,
Option K und Kontext; slice-558 §3 F01 und §6 F01/F02. Die Spezifikation ist am selben Stand gelesen. Geprüft sind
allein diese Stellen.

### Durchgerechnet

**A-2 (hält).** Schritt 1 schreibt `wunschrolle` aus einer Pfadlesung und vereinigt nach Nr. 3 c) und 5 a)
{V} ∪ Menge(I/`x_abteilung`) ∪ Menge(B.`zielrolle`) ∋ U in den Träger von I.`wunschrolle`. Schritt 2 `ASSIGN_ROLE`:
O und N lesen nach Nr. 4 den neuesten Stand dieses Trägers, er enthält U. Beide Kandidaten:
`OWN_ADVANTAGE_REJECTED`.

**A-2' (hält).**
1. W hat `wunschrolle = R` gesetzt, U setzt `zielrolle = R`, V löst aus (Ereignisversion e), X ändert `telefon`
   (Version e+1).
2. Schritt 1 schreibt R, keine Version; der Träger von `wunschrolle` erhält trotzdem U (Nr. 2 a), 3 c)). Eine
   Zuordnung zu e+1 gibt es nicht mehr.
3. Schritt 2: O verwendet den Wert zu e, liest die Menge aber aus dem neuesten Stand des Trägers, der U enthält;
   N ebenso. Bei gleichen Kandidaten wirkt O und wird abgewiesen.
X-1 ist geschlossen; der Fall der Fitness Function nennt jetzt die fremde Zwischenversion und die Mutation „Menge zur
verwendeten Version lesen“.

**Leseordnung und Sperre (hält).** Der Wert und der Eintrag im Träger werden in derselben Transaktion festgeschrieben,
der Träger wächst nur, und gelesen wird er in der Transaktion des Schritts nach dem Wert. Bei einem Fremdobjekt ohne
Sperre sieht die Lesung des Trägers mindestens den festgeschriebenen Stand, aus dem der Wert stammt, unter jeder
Isolation ab „gelesen festgeschrieben“, auch über mehrere Seiten von `bySource`; eine später festgeschriebene
Schreibung kann nur hinzufügen. Am auslösenden Objekt gilt dasselbe unter der Sperre; O liest einen Wert der Historie,
dessen Urheber der neueste Stand enthält. Eine fehlende Sperre der Fremdobjekte öffnet keine Lücke.

**Adapter ohne die Ordnung (hält).** Die Reihenfolge der Lesungen bestimmt der Kern; ein Adapter muss allein im selben
Transaktionsverlauf festgeschriebene Einträge zeigen. Ein Adapter, der den Träger aus einem älteren Stand liefert,
etwa aus einem Zwischenspeicher, wäre fail-open; diesen Fall fängt der Port-Contract-Fall „Lesen nach dem Wert in
derselben Transaktion“, den jeder eigene Adapter besteht (`SPEC-441`). Der Satz „ist die Menge `unknown`“ greift für
einen Adapter, der es erklärt.

**Nr. 5 c) und Verweise (hält).** Jede Ausnahme steht mit Grund an der Regel: Eindeutigkeit und offene Anfrage
(Grenze in den Konsequenzen), Kataloge und Genehmigungspflicht (`SPEC-309` Nr. 3 d), Freigabe zweier Personen),
Ausnahmen der Funktionstrennung (`SPEC-311` Nr. 3 bis 5; genehmigt von einer getrennten Person, die
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) schon ausschließt), Zustand und Verantwortliche
der Identität (`SPEC-309` Nr. 3 b)). Für die letzte fand die Prüfung keinen Weg, auf dem eine Person das Tor selbst
ungeprüft öffnet: Die Benennung als Verantwortliche ist eine rechterelevante Beziehung und wird nach h) geprüft, der
Zustand wechselt über Übergänge mit eigenen Urhebern. Die Verweise stimmen: `SPEC-309` Nr. 3 a) und g), Nr. 3 b) und
d); `SPEC-311` Nr. 3, 4 und 5. Der Trigger ist bei der Annahme nicht mehr erfüllt. X-2 und X-3 sind geschlossen.

**Folgeänderungen (hält).** Nr. 3 liest die Quellen „aus ihrem Träger nach Nr. 4“, Nr. 6 nennt „ohne Eintrag im
Träger“ ohne Version, Option K und Kontext sprechen vom neuesten Stand, Plan §3 F01 und §6 F01/F02 sagen dasselbe.

### Findings der Nachschau

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Y-1 | LOW | §6 Frage 3 sagt, die Entscheidung lasse „Kandidatenbildung, Wahl und Fallback unverändert“. Der Ablauf des Fallbacks bleibt, seine Wirkung nicht: Weist die Prüfung N ab, weil die Begünstigte einen Stand nach dem Ereignis geschrieben hat, den auch O liest, liest O nach Nr. 4 dieselbe Menge und wird ebenfalls abgewiesen. Der Weg N → O nach [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 wirkt danach nur noch, wenn der abweisende Eintrag in einem Stand liegt, den allein N liest. Die Konsequenzen der ADR nennen die Folge allgemein („auch sie können abweisen“), die Frage, über die der Operator Schärfung oder Ablösung entscheidet, nennt sie nicht. Fail-closed; kein Vorteil entsteht. | Maintainability; [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 | slice-558 §6 · „und lässt Kandidatenbildung, Wahl“ | nein | Folge der Operator-Wahl unvollständig dargestellt |

### Ergebnis der Nachschau

| Befund | Ergebnis |
|---|---|
| X-1 | geschlossen (A-2') |
| X-2 | geschlossen |
| X-3 | geschlossen |

**Verdikt der Nachschau:** Kein HIGH und kein MEDIUM offen.
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ist vorlagefähig. Der
neueste Stand öffnet keine neue fail-open-Lücke und widerspricht weder
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) noch
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) oder
[ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md); er weist mehr ab. Y-1 ist ein Satz
in §6 Frage 3 und kann mit der Vorlage korrigiert werden.
