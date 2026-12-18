# Review-Report: slice-558 — 2026-12-18 (Abschlussprüfung ADR-0125)

**Review-Art:** Verifikation vor der Vorlage an den Operator, Liefer-Punkt 1 „Prozesskern“: Geprüft werden
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) als Ganzes gegen
Lastenheft, Spezifikation und `AGENTS.md`, die Operator-Fragen in slice-558 §6 (F01/F02, F03) und der Abschluss von
P-1 bis P-7 aus `2026-12-18-slice-558-prozesskern-pruefung.md`. Unabhängiger Lauf in frischem Kontext. Das ist die
dritte Nachrunde nach dem Spec-Review.

**Gegenstand:** slice-558, Bereich `008008051..933470d9a` auf dem Zweig `slice-558`, gelesen allein mit `git show`
und `git diff` am Stand `933470d9a`: `dc1b15f98` (Spezifikation: `SPEC-300` Nr. 5, `SPEC-401` Nr. 1 e), `SPEC-386`
Nr. 2, Historie), `e73eda966`
([ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), `Proposed`),
`933470d9a` (Pläne slice-558 §3 und §6). `57e33e3ca` und `542a8bcd7` (Gebiet Policy, Modell, Provisionierung) sind
nicht Gegenstand.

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

- Vorbericht `2026-12-18-slice-558-prozesskern-pruefung.md` (P-1 bis P-7); slice-558 §3 und §6 am Stand `933470d9a`
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h) vollständig, l)
- `SPEC-402` Nr. 1, 3, 8 und 9; `SPEC-440` Nr. 2 d) und e); `SPEC-366` Nr. 1 a); `SPEC-356` Nr. 7; `SPEC-441` Nr. 4
  e) und f); `SPEC-386` Nr. 2 und 8 c); `SPEC-401` Nr. 1 e), Nr. 3 e) und Nr. 4; `SPEC-235` Nr. 3; `SPEC-236` Nr. 3;
  `SPEC-241`; `SPEC-340` Nr. 3 und 5; F03-Stellen `SPEC-004`, `SPEC-119`, `SPEC-210`, `SPEC-222` Nr. 3, `SPEC-308`,
  `SPEC-310`, `SPEC-359` Nr. 3 und 8, `SPEC-363` Nr. 2, `SPEC-382` Nr. 1 b), `SPEC-408` Nr. 7 d) (5), `SPEC-454` Nr. 3
  c), `SPEC-486`, `SPEC-492` Nr. 3 d), `SPEC-531`
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`Proposed`),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (`Accepted`)
- `AGENTS.md` (Hard Rules, insbesondere §3.9 Wertsemantik)

---

## Ergebnis je Prüfpunkt

| Punkt | Ergebnis | Grund |
|---|---|---|
| 1 — die ADR als Ganzes | Befund | Schlüssig für Lesungen über Relationspfade an Attributen mit lesbarem Vergleich und für Kantenmengen ohne `unknown`; vereinbar mit h), `SPEC-440` Nr. 2 e) und §3.9 (Nr. 2 a), Unit-Fall mit zwei Kodierungen). Offen: Q-1 (direkte Lesungen am auslösenden Objekt, fail-open), Q-2 (Kantenmenge eines neuen Objekts wird dauerhaft `unknown`), Q-3 (Vergleich unter vernichtetem Schlüssel, fail-open), Q-4 (Nr. 2 c) gegen Nr. 2), Q-5, Q-7, Q-10. |
| 1a — Klasse je Träger und Herkunft | Befund | Version, Pfad, Altbestand, erste Änderung, gleicher Wert unverschlüsselt: hält. Version am auslösenden Objekt: Q-1. Gleicher Wert pseudonymisiert: Q-3. Kantenmenge: kein Weg ersetzt einen Urheber (nur Vereinigung); Ende des Ruhens ohne Vereinigung: Q-5. |
| 1b — neues Objekt `unknown` | Befund | Ja: Q-2. Werte eines neuen Objekts werden höchstens bis zur nächsten nachweislichen Änderung `unknown`; seine Kantenmengen dauerhaft. |
| 1c — neue Port-/Schemazusagen | hält | Träger je Kantenmenge mit Port in `blf-api`, Anfangsstand, Vermerk des Vergleichs in `ObjectVersionProvenance`, Herkunft an jeder neuen Version, Upgrade und Sicht-Kante stehen in der Folgepflicht. Keine Funktion ohne Lastenheft-Grundlage, seit Option G gestrichen ist. Rest: Q-10. |
| 1d — Herkunft „Vergleich fehlt“ | hält mit Befund | Neue Zusage an den Schreibweg ist allein der Vermerk des Ergebnisses je pseudonymisiertem Attribut; Träger ist `ObjectVersionProvenance` (Folgepflicht `SPEC-441` Nr. 4). Den Vergleich selbst sagt die ADR nicht neu zu; wo er fehlt, zählt die Version ohne Ende der Suche (fail-closed). Was „weicht ab“ heißt, ist nicht abgegrenzt: Q-3. |
| 2 — Operator-Wahl P-2 und Lesart A/B/C | Befund | Lesart A/B/C korrekt und vollständig (CR-Pfad, eigene ADR bei A, Commit-Ordnung bei C). Frage 2 nicht korrekt: „Neue Objekte trifft das nicht“ hält nicht (Q-2); (i) verschweigt, dass ein pseudonymisierter Wert des Bestands ohne Vergleich nie endet (Q-6), und die Alarmfolge (Q-7). |
| 3 — F03-Tabelle | Befund (LOW) | In der Sache stimmen alle Zeilen. `SPEC-241` Nr. 3 a) ist falsch zitiert (Q-8); die Zeile „übrige Arbeiten“ nennt nicht alle übrigen Arbeiten (Q-9). |
| 4 — P-4 bis P-7 | hält | P-4: `SPEC-401` Nr. 1 e) verweist auf Nr. 3 e) (1) und (3), gescheiterter Versuch nach `retryPolicy`, kein Widerspruch mehr. P-5: „darunter“ mit `SPEC-312` Nr. 7 g) und `SPEC-456`. P-6: `SPEC-386` Nr. 2 nennt den Eintrag nach `SPEC-348` Nr. 11, Urheber in `causes`. P-7: `SPEC-222` Nr. 3. Die Klasse von P-7 kehrt in Q-8 wieder. |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Q-1 | HIGH | Nr. 1 gilt allein für Werte, die ein Schritt „über einen Relationspfad“ liest. Die Lesart in Nr. 5 („gleich ob sie vor oder nach dem Auslöser geschah“) trifft ebenso die direkt am auslösenden Objekt gelesenen Werte; für diese bildet `SPEC-401` Nr. 4 a) den Kandidaten O mit den Urhebern der Ereignisversion. Beispiel: U setzt `wunschrolle` an der eigenen Identität (vom Modell nicht gelesen, ungeprüft), V ändert danach `abteilung`, die Instanz aus Vs Ereignis liest `wunschrolle` direkt und weist U die Rolle mit den Urhebern {V} zu. Das ist Option F am auslösenden Objekt; die ADR nennt den Fall weder als Ausnahme noch als Folgepflicht für `SPEC-401` Nr. 4. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), Halbsatz „gewinnt sie auch dann nicht“; `SPEC-401` Nr. 4 a) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „die Urheber jedes Werts, den er über einen Relationspfad liest“ | nein — die Fitness Function enthält keinen Fall mit direkter Lesung einer früheren Änderung am auslösenden Objekt | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| Q-2 | HIGH | Nr. 3 vereinigt `unknown` in den Träger und beendet es nie. `SPEC-402` Nr. 8 erlaubt einer Instanz mit `unknown` gerade `DELETE_RELATION`, und ein Entzug mit fehlender Angabe wirkt mit `unknown`. Entfernt ein solcher Befehl eine Relation an einem neuen Objekt, ist dessen Kantenmenge dauerhaft `unknown`; liest eine Instanz über Bestand (`unknown`), kann sie so `unknown` auf neue Objekte übertragen, und die Menge wächst. Damit halten „neue Objekte sind nie `unknown`“ (Alternativen, B), „Neue Objekte trifft das nicht“ (slice-558 §6 Frage 2) und „neue Objekte nie `unknown`“ (§3 F01) nicht, und die Wahl (i) steht auf einer falschen Angabe. | `SPEC-402` Nr. 8; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „keine Änderung ersetzt ihn, und `unknown` bleibt nach SPEC-402 Nr. 8“ | nein — der Port-Contract-Fall prüft, dass `unknown` bleibt, nicht, woher es an ein neues Objekt kommt | Urheber `unknown` ohne Ende |
| Q-3 | MEDIUM | Nr. 2 b) wertet „weicht ab“ als nachweisliche Änderung. `SPEC-356` Nr. 7 nennt einen Wert unverändert, wenn eine seiner Gleichheitsformen die gespeicherte Form ist, und `SPEC-236` Nr. 3 a) beendet mit der Vernichtung eines `MAC`-Schlüssels die Gleichheit gegenüber seinen Formen. Liegt die gespeicherte Form unter einem vernichteten Schlüssel (`D1.<keyId>`), kann der Vergleich desselben Klartexts als „weicht ab“ gelten; die Version beendet dann die Suche, und V wird alleiniger Urheber eines Werts, den U gesetzt hat, bzw. ersetzt `unknown` des Bestands. Die ADR grenzt „weicht ab“ nicht gegen „Vergleich fehlt“ bei nicht lesbarem Schlüssel ab. | AGENTS.md §3.9; `SPEC-236` Nr. 3 a); `SPEC-356` Nr. 7 | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „weicht er ab, änderte er sich nachweislich“ | nein — der Durchstich-Fall „denselben Wert, pseudonymisiert“ läuft ohne Schlüsselvernichtung | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| Q-4 | MEDIUM | Nr. 2 sagt „Eine Version, in der er nachweislich gleich blieb, zählt nicht“; Nr. 2 c) sagt „Wer denselben Wert schreibt, auch pseudonymisiert, wird Urheber, ohne die früheren zu verdrängen“. Ein unverschlüsselter gleicher Wert erzeugt keine Version oder eine, in der er nachweislich gleich bleibt, und ein pseudonymisierter mit Vergleich „gleicht“ zählt nicht. Ob V bei gleichem Wert Urheber ist und als Begünstigter abgewiesen wird, muss der Bau raten. | Maintainability; `SPEC-440` Nr. 2 d) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Wer denselben Wert schreibt, auch pseudonymisiert, wird Urheber“ | nein | ADR widerspricht sich selbst |
| Q-5 | LOW | Nr. 3 vereinigt allein beim Anlegen und Entfernen einer Relation. Die Bestätigung eines Ruheeintrags (`SPEC-340` Nr. 5 c)) macht eine ruhende Relation wirksam und ändert, was ein Schritt nach `SPEC-340` Nr. 3 d) aus der Kantenmenge ableitet, ohne Anlegen oder Entfernen; die Bestätigenden kommen nicht in den Träger. Bei `identity_manager` trägt `SPEC-337` Nr. 6 sie in die Herkunft ein, bei anderen Relationsarten fehlt ein Ort. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); `SPEC-340` Nr. 5 c) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Jede Transaktion, die in der Kantenmenge eine Relation anlegt oder entfernt“ | nein | Änderung des gelesenen Stands ohne Eintrag im Träger |
| Q-6 | LOW | Frage 2 (i) sagt „Ein Wert des Bestands wird mit seiner ersten nachweislichen Änderung wieder wirksam“. Bei einem pseudonymisierten Attribut, dessen Schreiben keinen Vergleich vermerkt (Nr. 2 b), etwa ohne Vergleichspfad oder bei Ausfall), endet die Suche nie an einer Version nach dem Bestand; der Wert bleibt `unknown`, auch nach echten Änderungen. Die Folge steht weder in (i) noch in den Konsequenzen. | `SPEC-366` Nr. 1 a); `SPEC-356` Nr. 7 | slice-558 §6 · „Ein Wert des Bestands wird mit seiner ersten nachweislichen Änderung wieder wirksam“ | nein | Folge der Operator-Wahl unvollständig dargestellt |
| Q-7 | LOW | `SPEC-402` Nr. 8 verbindet `unknown` mit dem Audit-Ereignis `CAUSES_UNKNOWN` und `blf.causes.unknown`, „jeder Wert über null ist ein Alarm“. Die ADR sagt nicht, ob die neuen Quellen (Version ohne Herkunft, Kantenmenge des Bestands) beides auslösen; unter (i) wäre das ein dauernder Alarm je Instanz, die über Bestand liest. | `SPEC-402` Nr. 8 | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Folgepflicht nach Annahme: Spec-Sätze in SPEC-386 Nr. 8 c), SPEC-402 Nr. 8“ | nein | Folge der Operator-Wahl unvollständig dargestellt |
| Q-8 | LOW | Die F03-Tabelle belegt die Lease von `PSEUDONYMIZATION_RUN` mit `SPEC-241` Nr. 3 a); Nr. 3 ist „Wechsel des Schlüssels“, Lease und Wiederholung stehen in Nr. 2 a). Die Aussage stimmt, der Verweis nicht; er stand schon am Stand der Vorprüfung. | Maintainability | slice-558 §6 · „ja (`SPEC-241` Nr. 3 a))“ | nein | Falsche Stelle zitiert |
| Q-9 | LOW | Die Zeile „übrige Arbeiten (`SPEC-226`, `SPEC-315`, `SPEC-346`, `SPEC-364`, `SPEC-424`)“ nennt nicht `RECALCULATION_CATCHUP`, `CLEANUP`, `PROCESS_ABORT`, `PROCESS_CLEANUP`, `ISSUER_REJECTION_SUMMARY` (`SPEC-486`) und `SOURCE_HOLD_EXPIRY`, `SOURCE_REPORT_CLEANUP`, `DRIFT_CHECK` (`SPEC-531`). Die Empfehlung („ja“) deckt sie über „übrige“; als abschließend gelesen nicht. | `SPEC-486`; `SPEC-531` | slice-558 §6 · „übrige Arbeiten (`SPEC-226`, `SPEC-315`, `SPEC-346`, `SPEC-364`, `SPEC-424`)“ | nein | Aufzählung unvollständig neben einer allgemeinen Regel |
| Q-10 | LOW | Nr. 2 c) begründet „jede Version, die nach dem Bau entsteht, Herkunft trägt“ mit `SPEC-441` Nr. 4 f) (3). Die Stelle sagt, was der Kern übergibt, nicht, dass jede Version eine Herkunft erhält; (1) und (4) lassen Versionen ohne Herkunft zu. Die Pflicht steht erst in der Folgepflicht („Herkunft an jeder neuen Version“). | Maintainability | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „weil jede Version, die nach dem Bau entsteht, Herkunft trägt (SPEC-441 Nr. 4 f) (3))“ | nein | Bestehende Stelle als Beleg einer erst geplanten Zusage zitiert |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Nr. 2 für unverschlüsselte Attribute über Pfade: Altbestand, neues Objekt, erste Änderung, gleicher Wert, andere Attribute | geprüft, ohne Befund außer Q-4: „U ändert `a`, V danach `b`“ und „V schreibt `a` gleich“ behalten U; eine fehlende Version ergibt `unknown`; eine Historie lebender Objekte wird nicht gekürzt (`SPEC-441` Nr. 4 f) (4)) |
| Nr. 3 Kantenmenge: Anlegen, Entfernen, Anlegen einer bestehenden Relation, Löschen eines Objekts | geprüft, ohne Befund außer Q-2 und Q-5: der Träger wird nur vereinigt, nie ersetzt; `SPEC-440` Nr. 2 e) erzeugt keine Änderung und keinen Verlust |
| Nr. 4 und Option G gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) | geprüft, ohne Befund: P-2 geschlossen, keine Übernahme mehr in der Entscheidung, Option G als CR-Bedarf nach MR-006 |
| Ausnahmen von g) (`onlyBy` für eigene Anfrage, Aktivierung, Zielfreigabe) unter Nr. 1 | geprüft, ohne Befund: die vereinigten `causes` tragen `onlyBy` und `checked` nach `SPEC-402` Nr. 9 d) weiter |
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) | geprüft, ohne Befund: die ADR ändert weder Prüfung noch Ausnahme von h) |
| Lesart Nr. 5, Alternativen A bis H, slice-558 §6 Frage 1 | geprüft, ohne Befund: A mit eigener ADR und Trigger, C mit Commit-Ordnung, CR-Pfad bei keiner der drei; dieselbe Aussage in ADR und Plan |
| Option H und das Upgrade der Versionsherkunft | geprüft, ohne Befund: kein gesetzter Urheber, Bestand bleibt `unknown` |
| F03-Tabelle in der Sache gegen `SPEC-004` b) und d), `SPEC-454` Nr. 3 c), `SPEC-119`, `SPEC-210`, `SPEC-408` Nr. 7 d) (5), `SPEC-359` Nr. 3 und 8, `SPEC-363` Nr. 2, `SPEC-492` Nr. 3 d), `SPEC-222` Nr. 3, `SPEC-382` Nr. 1 b) | geprüft, ohne Befund außer Q-8 und Q-9 |
| Decken-Regel der in `dc1b15f98` geänderten Spec-Zeilen | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein Hash |
| Zeilenlänge und Verweise dieses Reports | geprüft mit `make docs-check-host` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 6 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren
(Q-1, Q-3; Wiederkehr aus N-2, P-1, P-3) · Urheber `unknown` ohne Ende (Q-2; Wiederkehr aus P-1) · ADR widerspricht
sich selbst · Änderung des gelesenen Stands ohne Eintrag im Träger · Folge der Operator-Wahl unvollständig dargestellt ·
Falsche Stelle zitiert (Wiederkehr aus P-7) · Aufzählung unvollständig neben einer allgemeinen Regel (Wiederkehr aus
P-5) · Bestehende Stelle als Beleg einer erst geplanten Zusage zitiert

## Verdikt

**Merge-blockierend:** nein für die Spec-Commits; ja für die Vorlage von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) zur Annahme. Die Frage
F03 ist vorlagefähig; Q-8 und Q-9 sind Korrekturen ohne Einfluss auf die Antwort.

- P-4 bis P-7 sind geschlossen.
- Q-1 und Q-3 sind die dritte Wiederkehr der Klasse aus N-2, Q-2 die von P-1. Verlangt ist die vollständige Abdeckung
  der Klasse statt einer Einzelkorrektur: jede Lesung des Schritts (über Pfade **und** direkt am auslösenden Objekt),
  jede Änderung des gelesenen Stands (Wert, Relation, Ruhen), jede Herkunft von `unknown` (Bestand und Weitergabe
  durch entziehende Befehle) und jede Form des Vergleichs (lesbarer, vernichteter, fehlender Schlüssel).
- **Dritte Nachrunde mit Befund derselben Klasse:** Nach der Regel des Verifiers liegt dem Menschen die Wahl vor,
  (a) weiterzuarbeiten, also die ADR ein weiteres Mal zu fassen und zu prüfen, oder (b) den Rest als Slice in `open/`
  zu führen: die ADR bleibt `Proposed`, der Ausgang der Bedrohung bleibt *offen* (slice-061), und F01/F02 gehen ohne
  Festlegung aus slice-558. Q-1 berührt die Grenze zu
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (`Accepted`); eine Abdeckung der
  direkten Lesungen schärft `SPEC-401` Nr. 4 und gehört bei (a) in dieselbe ADR.
- Q-4 bis Q-7 und Q-10 gehen bei (a) an den Architect; bei (b) in den neuen Slice.

**Übergabe:** Die Befunde gehen an den Planner und den Architect von slice-558 (Rückkante Verifikation → ADR bzw.
Plan); die Wahl (a)/(b) trifft der Operator. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558. Dieser
Report ersetzt kein Review.
