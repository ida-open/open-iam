# Review-Report: Nachschau zum zeitweise nicht erreichbaren Schlüssel beim Aufheben der Sicherheitssperre — 2026-12-17

**Review-Art:** Nachschau, die einzige zum Report `2026-12-17-cr-fail-closed-review.md`. Sie prüft die Korrekturen zu
F-1 bis F-7, die neuen Festlegungen in `SPEC-224` Nr. 3 a) bis e) und ob die Korrekturen neue Widersprüche erzeugen.
Danach wird nichts mehr korrigiert; was offen ist oder neu auffällt, steht hier. Das Spec-Review nach
[MR-005](../../harness/conventions/MR-005-spec-review.md) gilt sinngemäß. Bei Spec-Dokumenten blockieren allein ein
Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform (seit slice-382).

**Gegenstand:** Zweig `cr-ausweg-fail-closed`, vier Commits: `b94c2454c` (Lastenheft 0.109.1), `a6e9f8699` (Antrag §7),
`9fbb83527` (Spezifikation), `d2c518796` (slice-534).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext:** der Report der Runde davor; der Diff der vier Commits;
[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e) mit allen Kriterien,
Historie 0.109.1; `SPEC-224` Nr. 3 und 4, `SPEC-546`, `SPEC-120`, `SPEC-129`, `SPEC-227` Nr. 1 und 3, `SPEC-346` Nr. 2
mit Port `LookupKeyProvider` und `LKP-CT-01` bis `LKP-CT-03`, `SPEC-301` Nr. 5 e) (2), `SPEC-202` Nr. 6, `SPEC-348` Nr.
8, `DF-19`, `THR-025`; slice-534 (Bezug, Festlegungen 1 a) und d), Fälle, Mutationen).

---

## Ausgang je Finding

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 (HIGH, blockierend) | **geschlossen** | Der Satz „Wie das Framework die Fälle feststellt, legt die Spezifikation fest.“ ist aus e) gestrichen. Im Lastenheft nennt keine Stelle mehr die Spezifikation. |
| F-2 (MEDIUM, blockierend) | **geschlossen** | e) sagt jetzt: „Weder Zeitablauf noch die Zahl der Versuche machen aus dem Ausfall ein endgültiges Fehlen.“ Das neue Kriterium „Negative (Ausfall ohne Frist)“ prüft mit steuerbarer Uhr, mindestens 100 Versuchen und mindestens 400 Tagen. Seine Gegenprobe trifft genau das Failure-Szenario der Runde davor (Frist oder Zählgrenze). Zur endlichen Schranke siehe M-3. |
| F-3 (MEDIUM) | **geschlossen** | `SPEC-224` Nr. 3 d) zählt die mehrdeutigen Ausgänge abschließend auf. slice-534 hat je Ausgang einen Fall und eine Mutation „gefangene Ausnahme als leerer Bestand“. |
| F-4 (MEDIUM) | **geschlossen** | Der Weg ist doppelt behandelt. Gemindert ist er dadurch, dass kein Driving Port, keine Berechtigung und keine Systemrolle eines Mandanten einen Schlüssel des Zwecks `HOLD_TRIGGER` entfernt und `LookupKeyProvider` keine Operation dafür hat. Hinzu kommt die Trennung der Verwahrung von der Systemrolle `security-officer` (`SPEC-202` Nr. 6). Als Grenze benennt `THR-025` die kompromittierte oder fehlerhafte Schlüsselverwaltung, einen Betreiber, der einen zu erhaltenden Schlüssel entfernt, und einen Auslöser, der die Verwahrung entgegen Nr. 6 verwaltet. |
| F-5 (LOW) | **geschlossen** | „Boundary (gemeinsames Aufheben)“ verlangt „Je ein Lauf für jeden der beiden Fälle“ und „in jedem Lauf“. |
| F-6 (LOW) | **geschlossen, anders als erwartet und richtig** | Siehe Prüffrage 4. |
| F-7 (LOW) | **geschlossen** | `HOLD_TRIGGER_KEY_UNAVAILABLE` steht in `SPEC-120`, in `SPEC-129` (503), in `SPEC-227` Nr. 1 und 3 und in beiden Zeilen von `SPEC-348` Nr. 8. |
| F-8 (INFO) | **geschlossen** | `SPEC-224` Nr. 3 e) legt die erste Zustimmung bei geändertem Fall geschlossen fest, und slice-534 hat Fälle für c) → d) und c) → b) mit Mutation. |
| F-9, F-10 (INFO) | unverändert | Außerhalb des Auftrags. |

## Antworten auf die Prüffragen

**1. Deckung der Sätze von e).** Vollständig. §7 des Antrags ordnet jedem Satz, den 0.109.0 und 0.109.1 in e) einführen,
ein Kriterium zu. Geprüft gegen den Wortlaut stimmt die Zuordnung:

- Abweisung des Einzelnen bei ungültiger Form und bei endgültig fehlendem Schlüssel und die Bedeutung von „endgültig
  fehlt“: „Negative (Auslöser nicht prüfbar)“, mit beiden Fällen.
- Gemeinsames Aufheben je Fall: „Boundary (gemeinsames Aufheben)“.
- Wiederholbare Abweisung bei Ausfall, auch der Zustimmungen: „Negative (Schlüssel zeitweise nicht erreichbar)“.
- Rückkehr zur Regel für eine prüfbare Angabe: „Boundary (Schlüssel wieder erreichbar)“.
- Keine Frist und keine Zählgrenze: „Negative (Ausfall ohne Frist)“.

Jedes Kriterium wird unter der falschen Umsetzung rot, die seine Gegenprobe oder sein Dann-Teil nennt. Die Klasse
*Zusage ohne Prüfform* ist für e) vollständig abgedeckt.

**2. Berichtigung 0.109.1.** Zulässig als Patch und nach dem Muster von 0.107.1 und 0.108.1. Gestrichen ist ein Satz,
der nichts zusagte. „Weder Zeitablauf noch die Zahl der Versuche …“ schreibt aus, was „solange sie es nicht ist, bleibt
die Sperre“ schon zusagte, und §6 des Antrags führte es als Auslegung. Dazu kommen ein Kriterium und eine Pflicht je
Fall. Die Entscheidung ändert sich nicht. `b94c2454c` ändert allein `spec/lastenheft.md`. Die Historie nennt den Antrag
mit Titel als Text, ohne Link.

**3. Neue Festlegungen in `SPEC-224` Nr. 3 a) bis e).**

- *Port und Zweck:* `HOLD_TRIGGER` steht in der geschlossenen Menge von `SPEC-346` Nr. 2 a). Damit gilt `LKP-CT-01` („je
  Zweck“) auch für ihn. `LKP-CT-02` hält den früheren Schlüssel lesbar, so wie b) des Lastenhefts es verlangt.
  `LKP-CT-03` verlangt bei nicht erreichbarer Verwahrung eine Ausnahme und nie einen leeren Bestand als Erfolg. Das
  passt zu d). Für die Antworten dieses Zwecks verweist `SPEC-346` Nr. 2 b) auf `SPEC-224` Nr. 3 statt auf
  `PRINCIPAL_KEY_UNAVAILABLE`; das ist widerspruchsfrei. Die Vernichtungsregel von Nr. 2 a) nennt jetzt die Einträge des
  Einschränkungsprotokolls, `SPEC-301` Nr. 5 e) (2) den Auslöser. `DF-19` nennt den Datenfluss.
- *`SPEC-546` (5 s, fest):* Die Kennung ist neu und eindeutig. Die Konstante wirkt allein in Richtung d), also
  geschlossen. Sie ist eine Zeitgrenze je Aufruf und keine Frist, nach der ein Ausfall endgültig würde; einen
  Widerspruch zu e) gibt es nicht.
- *`HOLD_TRIGGER_KEY_UNAVAILABLE`:* Die Kennung ist in allen genannten Stellen gleich geführt. `SPEC-120` sagt auch
  „kein Ausfall wird durch Dauer oder Zahl der Versuche zum endgültigen Fehlen“.
- *Geschlossene Mengen:* `SPEC-346` Nr. 2 a), `SPEC-301` Nr. 5 e) (2) und `DF-19` sind nachgezogen. Einen Zweck
  außerhalb von Nr. 2 a) nennt keine andere Liste. Die Liste der Objektarten des Audits (`ACCOUNT_EXEMPTION` als
  Objektart) ist eine andere Menge und nicht betroffen.
- *Trennung in `SPEC-202` Nr. 6:* Das ist eine Pflicht des Betreibers, die das Framework nicht prüfen kann. `THR-025`
  benennt ihren Bruch als „Nicht verhindert“, und das genügt. Zum Bezug des Relativsatzes siehe M-2.
- *`THR-025`:* Minderung und Grenze stimmen mit Nr. 3 überein. Die Verweise zeigen nur aufwärts ins Lastenheft oder auf
  `SPEC-*`.
- **Bleibt der Zweifelsfall in d) geschlossen?** Ja. c) ist positiv und eng bestimmt: `readableKeyIds` endet ohne
  Ausnahme, nennt den aktiven Schlüssel, den `activeKeyId` meldet, und nennt die `keyId` der Angabe nicht. b) verlangt
  `mac` mit 32 Bytes. Jeder andere Ausgang ist d): Ausnahme, Zeitgrenze, leerer Bestand, Bestand ohne den aktiven
  Schlüssel, `mac` ohne 32 Bytes. Damit ist d) die Restklasse, und eine neue Fehlerart fällt von selbst auf die
  geschlossene Seite. c) bleibt bei einer Antwort, die wohlgeformt und falsch ist, etwa von einer Schlüsselverwaltung
  mit falscher Zuordnung zum Mandanten oder einem älteren Stand. Diesen Rest benennt `THR-025` als „fehlerhafte
  Schlüsselverwaltung“.
- *e):* Die erste Zustimmung hält ihren Fall. Vollendet wird nur bei gleichem Fall; bei b) vollendet sie nie. Die Regel
  ist geschlossen, und die Prüfreihenfolge in Nr. 4 („Feststellung des Falls nach Nr. 3“ vor der Vier-Augen-Regel)
  stimmt damit überein.

**4. F-6: Ist die Lesart des Architects richtig?** Ja. e) sagt den Ausweg für „Ist die Form der Angabe ungültig“ ohne
Bedingung zu. Der Satz zum Ausfall spricht von „er“, dem Schlüssel der Angabe; bei ungültiger Form wird kein Schlüssel
gefragt. Eine Abweisung während eines Ausfalls hätte das Lastenheft eingeschränkt. Sie hätte außerdem nichts geschützt:
Ein Ausfall kann eine ungültige Form weder herbeiführen noch beheben, und der Auslöser bleibt in diesem Fall ohnehin
ungeprüft. Die Erwartung der Runde davor folgte dem Spezifikationstext von 0.109.0 und war die schwächere Lesart. Die
Fassung in a) folgt dem Lastenheft, und slice-534 hat den Fall „ungültige Form bei nicht erreichbarer
Schlüsselverwaltung mit dem Ausweg“.

**5. Neue Widersprüche.** Keine. Gelesen wurden die Prüfreihenfolge (Nr. 4) gegen a) bis e), `SPEC-120` gegen Nr. 3 d)
(Erfassung als `LIFECYCLE_CHANGE` nach `SPEC-227` Nr. 1), der Satz „übrige Fehlerkennungen … noch nicht festgelegt“
gegen `LIFECYCLE_TRANSITION_INVALID` in b) und gegen `SPEC-348` Nr. 8, und `SPEC-346` Nr. 2 a) und b) gegen `SPEC-301`
Nr. 5 e) (2). Die Decken-Regel ist in allen drei Straten eingehalten (Negativbefunde).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| M-1 | LOW | Die DoD-Zeile „Anwenden in der Initialisierung“ von slice-534 nennt „die Kriterien zum Auslöser der Sperre aus Lastenheft 0.106.0, 0.107.1, 0.108.0 und 0.109.0“, aber nicht 0.109.1. „Negative (Ausfall ohne Frist)“ steht im Bezug und in den Mutationen, nicht in der Liste der Fälle. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | slice-534 · „aus Lastenheft 0.106.0, 0.107.1, 0.108.0 und 0.109.0 (Bezug)“ | nein | Versionsliste nicht nachgezogen |
| M-2 | LOW | In `SPEC-202` Nr. 6 bezieht sich „deren Verwahrung keine Person verwaltet, der … `security-officer` zugeteilt ist“ grammatisch auf alle drei vorangehenden Schlüsselgruppen (Quellen, Ausnehmungen, Auslöser). Gemeint ist nach `SPEC-224` Nr. 3 und `THR-025` der Zweck `HOLD_TRIGGER`. Die weitere Lesart schränkt den Betreiber stärker ein und verliert keinen Schutz. | `SPEC-202` Nr. 6 | `spec/specification.md` · „und des Auslösers einer Sicherheitssperre (Zweck `HOLD_TRIGGER`), deren“ | nein | Wortlaut ohne Wirkung |
| M-3 | INFO | „Negative (Ausfall ohne Frist)“ prüft mit endlicher Schranke (100 Versuche, 400 Tage). Eine Schwelle darüber bliebe grün. Einen Befund gibt es nicht: Ein Test belegt keine Abwesenheit ohne Ende, die Schranke liegt über jeder üblichen Frist, und `SPEC-224` Nr. 3 d) schließt Frist, Zähler und Schutzschalter ausdrücklich aus. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/lastenheft.md` · „mindestens 100-mal versuchen, während die Uhr über mindestens 400 Tage“ | nein | — |
| M-4 | INFO | slice-534 Festlegung 1 d) führt noch „Dauer einer offenen ersten Zustimmung“ als festzulegen. `SPEC-224` Nr. 3 e) nennt als Ende allein „wenn die Sperre auf anderem Weg endet“. Das ist kein Widerspruch, weil e) eine Ende-Bedingung nennt und keine ausschließliche. Eine Dauer, die der Architect festlegt, muss mit e) vereinbar sein. | `SPEC-224` Nr. 3 e) | slice-534 · „Dauer einer offenen ersten Zustimmung, die übrigen Fehlerkennungen“ | nein | Offene Festlegung mit Träger |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, `spec/lastenheft.md` (0.109.1) | geprüft, ohne Befund: nur `LH-*`; keine `SPEC-*`, keine ADR, kein Slice, kein Pfad, keine Nennung der Spezifikation im Text der Anforderungen |
| Decken-Regel, `spec/specification.md` (`SPEC-224` Nr. 3 und 4, `SPEC-546`, `SPEC-120`, `SPEC-129`, `SPEC-202` Nr. 6, `SPEC-227`, `SPEC-301`, `SPEC-346`, `SPEC-348` Nr. 8, `DF-19`, `THR-025`, Historie) | geprüft, ohne Befund: nur Verweise aufwärts ins Lastenheft und auf `SPEC-*`/`THR-*`; keine ADR, kein Slice, keine Welle, kein Review |
| Anforderung am falschen Ort, `spec/specification.md` | geprüft, ohne Befund: a) bis e) und das Verbot, Schlüssel zu entfernen, präzisieren b) und e) des Lastenhefts |
| Commit-Schnitt nach MR-006 | geprüft, ohne Befund: `b94c2454c` allein `spec/lastenheft.md`; Antrag, Spezifikation und Slice je eigener Commit; keine `SPEC-*`/`ARC-*` in Commit-Messages |
| Zitate des Antrags §7 gegen Lastenheft 0.109.1 | geprüft, ohne Befund: gestrichener Satz, neuer Wortlaut, „Boundary (gemeinsames Aufheben)“ und „Negative (Ausfall ohne Frist)“ stimmen wörtlich überein |
| slice-534 Fälle und Mutationen | geprüft, ohne Befund außer M-1: je mehrdeutigem Ausgang nach d) ein Fall, ungültige Form bei Ausfall, beide Wechsel nach e); Mutationen zu Frist, mehrdeutiger Antwort und zweiter Zustimmung ohne erneute Feststellung |
| `spec/architecture.md` | geprüft, ohne Befund: nicht berührt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 2 |

**Wiederholte Klassen (seit slice-330):** Keine Klasse der Runde davor kehrt wieder. *Zusage ohne Prüfform* ist für e)
vollständig abgedeckt (Prüffrage 1), *Geschlossene Aufzählung nicht nachgezogen* für die Fehlerkennungen des
Lebenszyklus (F-7). M-1 ist eine Versionsliste im Plan, keine geschlossene Menge einer Festlegung.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind geschlossen, F-3 bis F-8 ebenso, und die Korrekturen erzeugen keinen
Widerspruch. Der Zweifelsfall in d) bleibt geschlossen, und die Lesart zu F-6 folgt dem Lastenheft.

**Offen und übergeben:** M-1 an slice-534 vor seinem Start; M-2 an den Verfasser beim nächsten Commit der Spezifikation;
M-4 an den Architect in slice-534 Liefer-Punkt 1 d). A-3 der Runde zum Ausweg bleibt beim Planner. Nach der Regel der
Nachschau wird hier nicht mehr korrigiert. Der Report ersetzt keine Verifikation.
