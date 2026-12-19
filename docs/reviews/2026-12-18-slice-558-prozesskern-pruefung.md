# Review-Report: slice-558 — 2026-12-18 (Prüfung der Korrekturen Prozesskern)

**Review-Art:** Verifikation der Korrekturen nach der Nachschau zum Spec-Review nach MR-005, Liefer-Punkt 1
„Prozesskern“. Geprüft werden die Korrekturen zu N-1 bis N-8 aus `2026-12-18-slice-558-spec-prozesskern-nachschau.md`
gegen Lastenheft, die ungeänderten Stellen der Spezifikation und die Form der ADR, und die Widersprüche, die die
Korrekturen neu erzeugen. Unabhängiger Lauf in frischem Kontext; das Nachschau-Budget ist aufgebraucht.

**Gegenstand:** slice-558, Bereich `3733fbbfa..76e81c085` auf dem Zweig `slice-558`, gelesen allein mit `git show` am
Stand `76e81c085`: `6fa6933a9` (Spezifikation: `SPEC-300` Nr. 5, `SPEC-441` Nr. 1 a) und Nr. 4 a) (2), `SPEC-440`
Nr. 6 b), `SPEC-386` Nr. 4 f), Nr. 5 und Nr. 9 a) (4), `SPEC-387` Nr. 7, `SPEC-401` Nr. 1 e), Historie), `16a84e238`
([ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), `Proposed`), `76e81c085`
(Pläne slice-558 §3 und §6, slice-434, slice-297, slice-528).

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

- Vorbericht `2026-12-18-slice-558-spec-prozesskern.md` und Nachschau
  `2026-12-18-slice-558-spec-prozesskern-nachschau.md` (N-1 bis N-8); slice-558 §3 und §6 am Stand `76e81c085`
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) bis f) samt allen
  Akzeptanzkriterien; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und l);
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) und l)
- Ungeänderte Nachbarstellen: `SPEC-123`, `SPEC-222` Nr. 3 und 5, `SPEC-226` Nr. 3, `SPEC-300` Nr. 2 d) und Nr. 6,
  `SPEC-304` Nr. 1 (`ISO-01` bis `ISO-06`), `SPEC-312` Nr. 7 g), `SPEC-348` Nr. 11, `SPEC-359` Nr. 2, 3 und 8,
  `SPEC-361` Nr. 1 und 2, `SPEC-363` Nr. 2, `SPEC-366` Nr. 3 a), `SPEC-386` Nr. 1 bis 3, `SPEC-401` Nr. 3 e),
  `SPEC-402` Nr. 1, 5 und 8, `SPEC-403` Nr. 2, `SPEC-408`, `SPEC-440` Nr. 2 d) und e), `SPEC-454` Nr. 3 c),
  `SPEC-456`, `SPEC-483`, `SPEC-489`, `SPEC-492` Nr. 3 d), `SPEC-984` Nr. 4
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) am Stand `76e81c085`
- `AGENTS.md` (Hard Rules, insbesondere §3.9 Wertsemantik)

---

## Ergebnis je Prüfpunkt

| Punkt | Ergebnis | Grund |
|---|---|---|
| 1 — N-1/F-1, [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) | hält | `SPEC-300` Nr. 5 verwirft die fremde Zeile, bevor etwas aus ihr entsteht, und deckt Kennung, Liste, Seite, Zählung, Prüfung, Hintergrundarbeit, `limit`, `POLICY_QUERY_SCAN_SIZE`, `restrictedToReadable`, jedes andere Feld, Cursor, Fehlercode, Log und Audit. `SPEC-441` Nr. 1 a) und Nr. 4 a) (2) und `SPEC-387` Nr. 7 folgen. Die Grenze (N-8) ist benannt; `ISO-01`, `ISO-04` und `ISO-05` halten Anzahl, Eindeutigkeit und Relation. Rest: P-5 (LOW). |
| 2 — N-2/N-5, [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) | Befund | Nr. 2 (Version des gelesenen Werts) schließt den Fall aus N-2 für Attribute. Lesart Nr. 5 und Option C sind nach N-5 richtig begründet; A/B/C stimmen als Operator-Frage. Offen: P-1 (`unknown` an Kantenmengen, fail-open oder dauernder Stillstand), P-2 (Übernahme als Ausnahme zu g), die das Lastenheft nicht trägt), P-3 (Wertvergleich bei pseudonymisierten Attributen). |
| 3 — N-3, `SPEC-440` Nr. 6 b) | hält | Kein Satz von `SPEC-123` oder `SPEC-348` Nr. 11 bricht: Der Eintrag der Verarbeitung stellt `actor` ohne `causes`, wie Nr. 11 es sagt; `source-scheduler` und Anfordernder folgen `SPEC-359` Nr. 2 und `SPEC-366` Nr. 3 a); `lifecycle-scheduler`, `restriction-log` und `restore` stehen an ihren Stellen (`SPEC-226`, `SPEC-984`, `SPEC-312`). Der Ersatzname nach der Arbeit greift nur, wo keine Stelle einen nennt, und kollidiert mit keinem bestehenden Namen. `SPEC-386` Nr. 5 nimmt die Systemwege konsistent aus. Rest: P-6 (LOW). |
| 4 — Stichprobe N-4, N-6, F03 | Befund | N-6 geschlossen (Lauf allein auf der prüfenden Seite, Nr. 9 a) (4) mit Nr. 5 vereinbar). N-4 geschlossen, erzeugt aber P-4 (MEDIUM). F03-Tabelle stimmt in der Sache mit `SPEC-004`, `SPEC-363` Nr. 2, `SPEC-454` Nr. 3 c), `SPEC-359` Nr. 8 und `SPEC-492` Nr. 3 d); eine Stelle ist falsch zitiert (P-7, LOW). |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| P-1 | HIGH | Wiederkehr der Klasse aus N-2 („Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren“). Nr. 3 sagt nicht, woran eine Transaktion vereinigt, wenn die Kantenmenge noch keinen Träger hat. Vereinigt sie in eine leere Menge, endet `unknown` mit der ersten neuen Relation, während die Altkanten (etwa von U) stehen bleiben; das ist der fail-open-Weg, den N-2 dem Neuschreiben vorwarf. Vereinigt sie in `unknown`, bleibt es nach `SPEC-402` Nr. 8 („bleibt bei jeder Vereinigung“) für immer, auch für Kantenmengen neu angelegter Objekte, die vor ihrer ersten Relation ebenfalls keinen Träger haben. Jede Instanz, die über sie liest, endet dann mit `CAUSES_MISSING`, und die Übernahme nach Nr. 4 (b) erfasst allein Kantenmengen „ohne Träger“, nicht einen Träger mit `unknown`. Nr. 4 (a) gilt nur für Attribute; für Kantenmengen nennt die ADR keinen Weg, auf dem `unknown` legitim endet, und unterscheidet Altbestand nicht von neuen Objekten. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); `SPEC-402` Nr. 8 | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „vereinigt die `causes` dieser Änderung in den Träger der Kantenmenge; keine Änderung ersetzt ihn. Eine Kantenmenge ohne Träger ist `unknown`.“ | nein — die Fitness Function prüft das Vereinigen bei vorhandenem Träger, nicht den ersten | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| P-2 | HIGH | Die Übernahme des Bestands (Nr. 4 (b)) ist eine neue Ausnahme zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Unter der Lesart der ADR selbst (Nr. 5: „einen Vorteil, den die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht“) gewinnt der unbekannte frühere Urheber nach der Übernahme den Vorteil, den g) ausschließt; die Ausnahmen in g) sind abschließend genannt, und das Bestätigen nach l) gilt allein unbestimmten berechneten Werten und zeigt den Wert vorher. Eine pauschale Übernahme je Typ ohne Sicht auf die betroffenen Werte erweitert das Lastenheft und braucht nach MR-006 einen CR. Die Folge ohne Übernahme (Kantenmengen des Altbestands bleiben `unknown`, siehe P-1) steht nicht als eigene Wahl vor dem Operator. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l); `v7.0.0` · `regelwerk/modul-03-spec.md` §Spec-Stratifizierung — Drei Schichten | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Die Freigabe setzt an jeder Version, deren Urheber nach Nr. 2 `unknown` sind, und an jeder Kantenmenge ohne Träger die Urheber“ | nein — kein Gate liest ADR gegen Lastenheft | ADR erweitert eine Anforderung ohne Change Request |
| P-3 | MEDIUM | Nr. 2 bestimmt die Version, „deren Wert des Attributs von dem ihrer Vorgängerin abweicht“, ohne zu sagen, ob Wert oder gespeicherte Form verglichen wird. Ein pseudonymisiertes Attribut erzeugt bei gleichem Wert stets eine Version (`SPEC-440` Nr. 2 d)). Vergleicht der Bau die Form, macht das Schreiben gleicher Werte durch V diese zu Urhebern eines Werts, den U gesetzt hat, und hebt `unknown` auf. Das widerspricht Nr. 4 (a) („Gleiches Schreiben ändert nichts“) und ist dieselbe Klasse wie P-1. AGENTS.md §3.9 verlangt die Wertsemantik; die Fitness Function prüft gleiches Schreiben nicht an einem pseudonymisierten Attribut. | AGENTS.md §3.9; `SPEC-440` Nr. 2 d) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „der jüngsten Version, deren Wert des Attributs von dem ihrer Vorgängerin abweicht“ | nein | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| P-4 | MEDIUM | Die Korrektur zu N-4 widerspricht `SPEC-401` Nr. 3 e) (3). Nr. 1 e) sagt für die Verstöße eines Objektbefehls aus einer Activity „`CommandRejected` mit `SCHEMA_VALIDATION_FAILED` …: keine Wirkung, kein `NO_EFFECT` und kein gescheiterter Versuch“. Nr. 3 e) (3) sagt „Jede andere Abweisung ist ein gescheiterter Versuch nach `retryPolicy`“, und (1) „Fängt eine Activity die Ausnahme und kehrt zurück, gilt der Versuch dennoch als gescheitert“. slice-297 muss raten, ob der Schritt wiederholt wird. | `SPEC-401` Nr. 3 e) (1) und (3); [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | `spec/specification.md` · „keine Wirkung, kein `NO_EFFECT` und kein gescheiterter Versuch“ (`SPEC-401` Nr. 1 e)) | nein | Korrektur widerspricht einer ungeänderten Nachbarstelle |
| P-5 | LOW | Nr. 5 sagt „Das gilt für jede Antwort mit `restrictedToReadable`“ und zählt in Klammern auf, ohne `SPEC-456` (`EvaluationResult`) und `SPEC-312` Nr. 7 g) (`CampaignStartPreview` mit `reviewerMissing` und `previewDigest` über „auch der nicht gezeigten“ Positionen). Der allgemeine Satz davor deckt beide; als abschließend gelesen nicht. | `SPEC-300` Nr. 6 | `spec/specification.md` · „(SPEC-387 Nr. 7, SPEC-403 Nr. 2, SPEC-408, SPEC-483, SPEC-489)“ (`SPEC-300` Nr. 5) | nein | Aufzählung unvollständig neben einer allgemeinen Regel |
| P-6 | LOW | `SPEC-386` Nr. 2 nennt als Handelnde (`actors`) „bei einer Verarbeitung ihre Urheber“, `SPEC-440` Nr. 6 b) sagt, die Urheber stehen „nicht als weitere Einträge“ in `actors`. Der Bezug auf `ActorRecord.causes` trägt sich über `SPEC-348` Nr. 11; derselbe Name hat an beiden Stellen verschiedenen Inhalt. | Maintainability | `spec/specification.md` · „Die Urheber einer Verarbeitung stehen allein in den `causes` ihres Eintrags“ (`SPEC-440` Nr. 6 b)) | nein | Ein Name, zwei Inhalte |
| P-7 | LOW | Die F03-Tabelle belegt `AUDIT_CHECKPOINT` mit `SPEC-222` Nr. 5; Nr. 5 ist der Restore. Die Wiederholung „bis sie gelingt“ ohne Höchstzahl steht in Nr. 3. Die Aussage stimmt, der Verweis nicht; er stammt aus der Tabelle der Nachschau. | Maintainability | slice-558 §6 · „nein, ohne Höchstzahl (`SPEC-222` Nr. 5)“ | nein | Falsche Stelle zitiert |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ganze Spezifikation nach `restrictedToReadable`, `SCAN_SIZE`, `nextCursor`, `cursor`, Anzahl | geprüft: `SPEC-057`, `SPEC-085`, `SPEC-132`, `SPEC-155`, `SPEC-312`, `SPEC-317`, `SPEC-387`, `SPEC-399`, `SPEC-403`, `SPEC-408`, `SPEC-456`, `SPEC-483`, `SPEC-489`; jede Antwort fällt unter den allgemeinen Satz von `SPEC-300` Nr. 5, außer P-5 ohne Befund |
| `SPEC-441` Nr. 1 a) gegen `SPEC-300` Nr. 5 | geprüft, ohne Befund: die fremde Zeile ist kein Ausfall, sie wird verworfen; kein `PERSISTENCE_UNAVAILABLE`, das die Existenz verriete |
| [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 2 für Attribute | geprüft, ohne Befund außer P-3: spätere Versionen anderer Attribute ersetzen die Urheber nicht; der Fall „U ändert `a`, V danach `b`“ endet mit `OWN_ADVANTAGE_REJECTED` |
| [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5, Alternativen A/B/C und Operator-Frage in slice-558 §6 | geprüft, ohne Befund: N-5 geschlossen, C neu bewertet, A mit eigener ADR und Trigger, CR-Pfad nach MR-006 benannt; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) betrifft Ziele und wird von keiner Option berührt |
| `SPEC-440` Nr. 6 b) gegen `SPEC-123`, `SPEC-348` Nr. 11, `SPEC-361` Nr. 1, `SPEC-386` Nr. 2 bis 5 | geprüft, ohne Befund außer P-6 |
| `SPEC-386` Nr. 5 gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) und l) | geprüft, ohne Befund: jeder Lauf hält nach `SPEC-361` Nr. 2 zurück und wird nicht abgewiesen; Einschränkungsprotokoll, Schutzoperation und Notfallentzug ohne Prüfung im Befehl |
| Decken-Regel der geänderten Spec-Zeilen | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein Hash |
| Pläne slice-434, slice-297 (Satztabelle in slice-558 §3) | geprüft, ohne Befund: je geänderte Stelle eine Zeile mit Ort des Nachweises |
| Zeilenlänge und Verweise dieses Reports | geprüft mit `make docs-check-host` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren
(Wiederkehr aus N-2) · ADR erweitert eine Anforderung ohne Change Request · Korrektur widerspricht einer ungeänderten
Nachbarstelle · Aufzählung unvollständig neben einer allgemeinen Regel · Ein Name, zwei Inhalte · Falsche Stelle zitiert

## Verdikt

**Merge-blockierend:** nein für die Spec-Commits, ja für die Vorlage von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) an den Operator.

- N-1 ist geschlossen; [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)
  hält. N-3, N-4, N-5, N-6, N-7 und N-8 sind geschlossen.
- P-1 und P-3 sind eine Wiederkehr der Klasse aus N-2. Verlangt ist die vollständige Abdeckung statt einer weiteren
  Einzelkorrektur: je Träger (Version, Kantenmenge) und je Herkunft (Altbestand, neues Objekt, erste Änderung,
  gleicher Wert auch pseudonymisiert) der Satz, wann `unknown` bzw. ein Urheber endet; kein Weg, auf dem eine Schreibung
  ohne echte Wertänderung einen früheren Urheber oder `unknown` ersetzt.
- P-2: Die Vorlage nennt die Übernahme als CR-Bedarf nach MR-006 oder nimmt sie heraus und legt die Folge
  (Altbestand bleibt `unknown`) als Wahl vor.
- P-4 zwingt slice-297 zu raten und wird vor dessen Start behoben.
- P-5 bis P-7: Korrektur oder Begründung durch den Architect.

**Übergabe:** Alle Befunde sind behebbar und gehen an den Architect von slice-558 (Rückkante Verifikation → ADR bzw.
Spezifikation). Dies ist die zweite Nachrunde nach dem Spec-Review; findet eine dritte noch einen Befund derselben
Klasse, legt der Bericht dem Menschen die Wahl vor, weiterzuarbeiten oder den Rest als Slice in `open/` zu führen. Die
**Finding-Klassen** gehen in die Closure-Notiz von slice-558. Dieser Report ersetzt kein Review.
