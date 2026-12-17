# Review-Report: Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre — 2026-12-17

**Review-Art:** Plan/Dokument. Geprüft wird, ob der Antrag „Zeitweise nicht erreichbarer Schlüssel beim Aufheben der
Sicherheitssperre“ nach [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md), seine Einarbeitung
in Lastenheft 0.109.0, der Nachzug der Spezifikation und der Nachzug in slice-534 der Entscheidung des Operators vom
2026-12-17 folgen (fail-closed bei zeitweise nicht erreichbarem Schlüssel, Ausweg allein bei ungültiger Angabe oder
endgültig fehlendem Schlüssel). Das Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) gilt
sinngemäß; das Gebiet sind die geänderten Stellen. Bei Spec-Dokumenten blockieren allein ein Widerspruch zu ADR oder
Lastenheft, ein Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform (seit slice-382). Gegen eine DoD prüft der
Verifier.

**Gegenstand:** Zweig `cr-ausweg-fail-closed`, `git diff 2271acea1..708f5412e`, fünf Commits: `259798319` (Antrag),
`d9fb300c3` (Lastenheft 0.109.0), `ad2185ee6` (Spezifikation), `ace1b3f5b` (slice-534), `708f5412e` (Status des Antrags
zu Personen im Berechtigungsexport).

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

**Eingangs-Kontext:**

- Die Entscheidung des Operators im Wortlaut des Auftrags; A-2 im Report `2026-12-17-cr-ausweg-sperre-review.md`, N-1
  in `2026-12-17-cr-ausweg-sperre-review-2.md` und die dort geführten Klassen; der neue Antrag vollständig, §6 des
  Antrags „Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre“.
- `spec/lastenheft.md` am Stand `708f5412e`:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) bis i) mit allen Kriterien,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und k),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (`SECURITY_HOLD`),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c),
  [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e), Glossar „Vier-Augen-Regel“, Historie
  0.106.0 bis 0.109.0; jede Fundstelle von „Spezifikation“ und „Schlüsselverwaltung“ im Lastenheft.
- `spec/specification.md`: `SPEC-224` Nr. 3 und 4, `SPEC-227` Nr. 1 und 3, `SPEC-348` Nr. 1 und 8, `SPEC-120`,
  `SPEC-129` (Zeile von `LIFECYCLE_HOLD_RELEASE_REJECTED`), `THR-025`, `SEC-20`, `LC-E2E-006`, Historie ab 2026-12-17.
- slice-534 (Bezug, berührte Spec-Stellen, Liefer-Punkt 1 a), d) und f), Mutationen, Risiken).
- `AGENTS.md` §3; `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium und Decken-Regel.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Das Lastenheft nennt die Spezifikation: „Wie das Framework die Fälle feststellt, legt die Spezifikation fest.“ Das ist eine umschriebene Nennung des Stratums darunter. Nach `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium referenziert das Lastenheft „auch nicht `specification.md`“. Es ist die einzige solche Stelle im Lastenheft; das Doku-Gate fängt sie nicht, weil keine Kennung darin steht. Der Satz sagt außerdem nichts zu, sondern verteilt Zuständigkeit. | Decken-Regel (`AGENTS.md` §3.4 sinngemäß, Skill-HIGH „Decken-Regel verletzt“) | `spec/lastenheft.md` · „Wie das Framework die Fälle feststellt, legt die Spezifikation fest.“ | nein | Decken-Regel: umschriebene Nennung eines tieferen Stratums |
| F-2 | MEDIUM | Der Satz „solange sie es nicht ist, bleibt die Sperre“ trägt die Kernaussage der Entscheidung. Ein zeitweiser Ausfall wird nie zum endgültigen Fehlen, auch nicht nach einer Frist; §6 des Antrags begründet das als Auslegung. Kein Kriterium prüft das über die Zeit. „Negative (Schlüssel zeitweise nicht erreichbar)“ prüft einen Zeitpunkt ohne Fortschreiten der Uhr und ohne Wiederholung. Failure-Szenario: Eine Umsetzung führt einen Schutzschalter ein, der nach einer Frist oder nach N gescheiterten Anfragen einen Ausfall als „fehlt“ behandelt. Dann öffnet sich nach Ablauf der Ausweg, und der Auslöser hebt mit einem zweiten Security Officer auf. Jedes Kriterium bleibt grün. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e); Spec-Review Prüffrage 4 | `spec/lastenheft.md` · „und solange sie es nicht ist, bleibt die Sperre“ | nein | Zusage ohne Prüfform |
| F-3 | MEDIUM | `SPEC-224` Nr. 3 hält den Zweifelsfall geschlossen: „Eine Antwort, die weder den Schlüssel liefert noch sein Fehlen bestätigt, zählt als nicht erreichbar.“ Das ist eine kritische Festlegung, denn ihr stiller Ausfall öffnet dem Auslöser den Ausweg. Sie hat keinen Pflichtfall. slice-534 nennt sie in Festlegung 1 a), aber die Mutationen und Fälle führen nur den Ausfall („zeitweiser Ausfall … als endgültig fehlender Schlüssel behandelt“), nicht die mehrdeutige Antwort. Failure-Szenario: Die Umsetzung fängt eine Ausnahme oder Fehlerantwort der Schlüsselverwaltung und gibt „kein Schlüssel“ zurück. Damit wird eine Fehlerantwort zum endgültigen Fehlen. Ein Test mit nicht erreichbarer Schlüsselverwaltung, etwa mit abgelehnter Verbindung, bleibt grün. | `SPEC-224` Nr. 3; [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e); Skill-MEDIUM „Tragende Stelle ohne Fall“ | `spec/specification.md` · „Eine Antwort, die weder den Schlüssel liefert noch sein Fehlen bestätigt, zählt als nicht“ | nein | Tragende Stelle ohne Fall |
| F-4 | MEDIUM | Die Schlüsselverwaltung kann „endgültig fehlt“ vortäuschen, wenn sie kompromittiert ist oder fehlerhaft arbeitet, oder ein Principal mit Rechten an ihr kann den Schlüssel entfernen. Antwortet sie „führt ihn nicht“, öffnet sich der Ausweg, obwohl der Schlüssel nach b) erhalten bleiben müsste. Benannt ist allein die Folge: In `THR-025` „Nicht verhindert“ ist einer der beiden Aufhebenden der Auslöser. Nicht benannt ist, dass der Auslöser diesen Zustand selbst herbeiführen kann. slice-534 Festlegung 1 a) verlangt nur, dass „ein Ausfall es nicht vortäuschen kann“. Failure-Szenario: Security Officer A löst die Sperre aus und hat Zugriff auf die Schlüsselverwaltung. Er entfernt den Schlüssel und hebt die Sperre mit einem gutgläubigen C gemeinsam auf; mit vorhandenem Schlüssel wäre A abgewiesen worden. | `THR-025` ([MR-004](../../harness/conventions/MR-004-bedrohungsregister.md)); [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e) | `spec/specification.md` · „bei ungültiger Angabe oder endgültig fehlendem Schlüssel ist einer der beiden gemeinsam Aufhebenden der Auslöser“ | nein | Bedrohung an der Grenze ohne benannten Weg |
| F-5 | LOW | „Boundary (gemeinsames Aufheben)“ nennt die gesperrte Identität L mit „deren Angabe ebenso ungültig ist oder deren Schlüssel ebenso endgültig fehlt“. Mit „oder“ genügt ein Lauf mit einem der beiden Fälle. Der Erfolg des Auswegs beim endgültig fehlenden Schlüssel ist damit nur geprüft, wenn „Der Fall von ‚Negative (Auslöser nicht prüfbar)‘“ als „je Fall“ gelesen wird. Diese Lesart trägt, steht aber nicht da. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/lastenheft.md` · „deren Angabe ebenso ungültig ist oder deren“ | nein | Kriterium mit Alternative ohne Pflicht je Fall |
| F-6 | LOW | Was gilt, wenn die Form ungültig ist und die Schlüsselverwaltung zugleich nicht erreichbar ist? e) gibt bei ungültiger Form den Ausweg und weist bei nicht erreichbarem Schlüssel ab. `SPEC-224` Nr. 4 prüft die Erreichbarkeit vor der Vier-Augen-Regel „bei einer angewendeten Sicherheitssperre“ und weist deshalb auch bei ungültiger Form ab. Die Lesart ist geschlossen und hat keine Sicherheitswirkung: Das Aufheben wartet bis zur Rückkehr. Ein Kriterium dazu fehlt. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e); `SPEC-224` Nr. 4 | `spec/specification.md` · „bei einer angewendeten Sicherheitssperre die Erreichbarkeit der Schlüsselverwaltung nach Nr. 3“ | nein | Überschneidung zweier Fälle nur in der Spezifikation entschieden |
| F-7 | LOW | Die Fehlerklassen des Lebenszyklus (`SPEC-227` Nr. 3) und der Katalog zu den Negative-Kriterien (`SPEC-120`) nennen die neue wiederholbare Abweisung nicht, auch nicht als „noch nicht festgelegt“. „Negative (Schlüssel zeitweise nicht erreichbar)“ verlangt eine eindeutige Fehlerkennung. `SPEC-224` Nr. 3 öffnet „die Kennung der wiederholbaren Abweisung“, und slice-534 führt ihre Abbildung nach `SPEC-129`. Das ist kein Widerspruch; die Aufzählungen sind unvollständig. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e); Vollständige Zuordnung | `spec/specification.md` · „`LIFECYCLE_HOLD_RELEASE_REJECTED` und `LIFECYCLE_CONFIGURATION_INVALID` stehen in SPEC-120“ | nein | Geschlossene Aufzählung nicht nachgezogen |
| F-8 | INFO | Zur ersten Zustimmung, wenn sich der Fall vor der zweiten ändert (Prüffrage 4): tragbar als „noch nicht festgelegt“. Begründung im Abschnitt „Antworten“. Eine ungültige Form ändert sich nicht. Geht „endgültig fehlt“ in einen Ausfall über, weist der Ausfall die zweite Zustimmung ab, und die Sperre bleibt. Kommt der Schlüssel zurück, gilt nach `SPEC-224` Nr. 3 für jede Zustimmung zu ihrem Zeitpunkt Nr. 4 gegen den Auslöser. Ein Auslöser als zweiter Zustimmender wird dann abgewiesen. Offen bleibt allein, was aus der ersten Zustimmung wird. Das trifft nur eine Schlüsselverwaltung, die „endgültig“ widerruft, also den Fall aus F-4. | `SPEC-224` Nr. 3; slice-534 Festlegung 1 d) | `spec/specification.md` · „was mit einer erfassten ersten Zustimmung geschieht, wenn sich“ | nein | Offene Festlegung mit Träger |
| F-9 | INFO | `THR-025` nennt die wiederholbare Ablehnung als Minderung; `SEC-20` hat keinen Fall dazu, und keine `LC-E2E-*`-Zeile nennt den Pflichtfall von [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e). Das ist dieselbe Lage wie A-9 der Runde zum Ausweg; Träger bleibt slice-534 Liefer-Punkt 1 f). | `THR-025`, `SEC-20` | `spec/specification.md` · „bei nicht erreichbarer Schlüsselverwaltung wiederholbare Ablehnung jedes Aufhebens“ | nein | Pflichtfall ohne Szenario-Zeile |
| F-10 | INFO | „Boundary (Schlüssel wieder erreichbar)“ hat keinen Satz „Gegenprobe“. Es unterscheidet trotzdem: Eine Umsetzung, die nach der Rückkehr den Ausweg öffnet oder weiter abweist, scheitert an „B hebt die Sperre allein auf“. Ein Befund ist das nicht; die Kriterien vom Typ Boundary dieses Absatzes tragen durchweg keinen solchen Satz. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/lastenheft.md` · „Boundary (Schlüssel wieder erreichbar)“ | nein | — |

## Antworten auf die Prüffragen des Auftrags

**1. Treue zur Entscheidung.** Treu umgesetzt. Ein zeitweise nicht erreichbarer Schlüssel öffnet den Ausweg nicht: e)
weist Aufheben und Zustimmung ohne Zustandsänderung und wiederholbar ab, und der Ausweg ist auf ungültige Form und
endgültig fehlenden Schlüssel beschränkt.

- *Trennschärfe und Prüfbarkeit:* Ja. Unterschieden wird nach der Antwort der Schlüsselverwaltung, nicht nach einer
  Dauer („erreichbar und führt ihn nicht mehr“ gegen „nicht erreichbar“). Beide Fälle lassen sich im Test gezielt
  herstellen, und beide haben ein Kriterium. Eine Lücke bleibt: Die Zusage, dass der Ausfall nie durch Zeitablauf
  endgültig wird, hat keine Prüfform (F-2).
- *Zweifelsfall:* Die Regel „weder Schlüssel noch bestätigtes Fehlen zählt als nicht erreichbar“ hält ihn in der
  Spezifikation geschlossen und präzisiert das Lastenheft zulässig. Das Lastenheft teilt nur in zwei Fälle und lässt
  die Fehlerantwort offen; die Spezifikation ordnet sie der sicheren Seite zu. Ein Fall, der diese Zuordnung hält,
  fehlt (F-3).
- *Vortäuschung von „endgültig fehlt“:* Möglich, wenn die Schlüsselverwaltung kompromittiert ist oder fehlerhaft
  arbeitet, und ebenso durch einen Principal, der den Schlüssel entfernen darf. Benannt ist die Folge, nicht der Weg
  (F-4).

**2. Form.**

- Zusagen und Kriterien: Die neuen Sätze von e) haben ein Kriterium. Die Abweisung bei Ausfall prüft „Negative
  (Schlüssel zeitweise nicht erreichbar)“ mit Gegenprobe. Die Rückkehr prüft „Boundary (Schlüssel wieder erreichbar)“
  (F-10). Die Beschränkung des Auswegs prüfen „Negative (Auslöser nicht prüfbar)“ mit beiden Fällen und „Boundary
  (gemeinsames Aufheben)“ (F-5). Offen ist der Satz „solange … bleibt die Sperre“ (F-2).
- Historie: Zeile 0.109.0 nennt „Antrag ‚Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre‘“
  als Text, ohne Link und ohne Pfad. Der Minor-Sprung passt zu geänderten Zusagen.
- Commit-Schnitt: `d9fb300c3` ändert allein `spec/lastenheft.md`. Die Umstellung von „Negative (Schlüsselwechsel)“ ist
  nur ein neuer Zeilenumbruch, ohne Änderung im Wortlaut (Wortdiff mit `-w` leer).
- Decken-Regel: Spezifikation und slice-534 halten sie ein. Das Lastenheft verletzt sie mit dem Satz zur Spezifikation
  (F-1).

**3. Konsistenz.**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und k): kein Widerspruch. j)
  nennt die Zustimmung schon als entscheidende Handlung. Eine abgewiesene Zustimmung bei Ausfall ist auditiert, wie e)
  verlangt.
- [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität): der Satz unter `SECURITY_HOLD` stimmt mit
  e) überein, einschließlich der Grenze und der wiederholbaren Abweisung.
- [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c): kein Widerspruch. Unter
  `SECURITY_HOLD` vollzieht der Security Officer den fälligen Austritt „unter den bestehenden Bedingungen“; bei einem
  Ausfall wartet er wie das Aufheben. Das Kriterium für den Ausfall umfasst die Zustimmungen zum Wechsel nach `LEFT`.
- [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) („bleibt erhalten“) und h)
  (Muster der fehlenden zweiten Person): vereinbar.
- [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e): Pflichtfall nachgezogen; der Wortlaut
  stimmt mit §4 des Antrags überein.
- Glossar „Vier-Augen-Regel“: nachgezogen, mit der Grenze des ungeprüften Auslösers. **N-1 ist geschlossen**, und mit
  e), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und dem Glossar ist die Klasse *Grenze
  nur an einer von zwei Stellen* vollständig abgedeckt.
- `SPEC-224` Nr. 3 und 4: vereinbar mit e). Die Spezifikation stellt den Fall je Befehl und Zustimmung zu deren
  Zeitpunkt fest, prüft die Erreichbarkeit vor dem Vergleich und verwendet eine eigene Kennung, nicht
  `LIFECYCLE_HOLD_RELEASE_REJECTED`. Zur Überschneidung mit ungültiger Form siehe F-6.
- `SPEC-227` Nr. 1: die wiederholbare Abweisung steht unter den erfassten Ablehnungen. Nr. 3 ist nicht nachgezogen
  (F-7).
- `SPEC-348` Nr. 1 und 8: beide Zeilen sind auf „ungültige Angabe oder endgültig fehlender Schlüssel“ beschränkt; die
  Zeile der Sicherheitssperre nennt die Abweisung vor dem Vergleich.
- `THR-025`: Minderung und Grenze nachgezogen, mit Verweis aufwärts. Der Weg aus F-4 fehlt; zu `SEC-20` siehe F-9.
- Geschlossene Listen: Gelesen wurden `SPEC-224` Nr. 4 (Prüfreihenfolge), `SPEC-227` Nr. 1 und 3, `SPEC-348` Nr. 1 und
  8, `SPEC-120`, `SPEC-129`, `SEC-20` und `LC-E2E-006`. Keine Liste widerspricht. Unvollständig sind `SPEC-227` Nr. 3
  und `SPEC-120` (F-7). Fundstellen des alten Wortlauts „nicht prüfbar“ stehen nur noch in den Titeln der Kriterien,
  deren Inhalt geändert ist, und in Historien-Zeilen, die Protokoll bleiben.

**4. Erste Zustimmung bei geändertem Fall.** Tragbar als „noch nicht festgelegt“ mit slice-534 als Träger (F-8).
Begründung: Die Fälle, die zwischen den beiden Zustimmungen wechseln können, sind eng. Eine ungültige Form bleibt
ungültig, weil der Eintrag unveränderlich ist. Bei einem Ausfall wird schon die erste Zustimmung abgewiesen. Ein
Übergang von „endgültig fehlt“ in einen Ausfall weist die zweite Zustimmung wiederholbar ab, und die Sperre bleibt.
Bleibt der Übergang von „endgültig fehlt“ zu „führt den Schlüssel“: Hier stellt die zweite Zustimmung nach `SPEC-224`
Nr. 3 den Fall neu fest und läuft gegen den Auslöser. Ein Auslöser als zweiter Zustimmender wird damit abgewiesen. Der
Übergang setzt eine Schlüsselverwaltung voraus, die „endgültig“ falsch gemeldet hat (F-4). Die Festlegung in slice-534
1 d) muss geschlossen ausfallen und einen Fall bekommen: Eine Zustimmung, deren Fall sich geändert hat, darf das
Aufheben nicht vollenden.

**5. slice-534.** Nachgezogen: Bezug auf 0.109.0 mit allen neuen und geänderten Kriterien; berührte Spec-Stellen
(`SPEC-227` Nr. 1, `SPEC-348` Nr. 8); Festlegung 1 a) (Antworten der Schlüsselverwaltung) und 1 d) (Umgang mit der
ersten Zustimmung, Kennung und Abbildung); Fälle in 1 f) mit dem Pflichtfall; eine Mutation, die „Negative (Schlüssel
zeitweise nicht erreichbar)“ rot färbt; im Risiko A-3 die wiederholbare Abweisung. Es fehlen ein Fall und eine Mutation
zur mehrdeutigen Antwort (F-3) und eine Mutation „Ausfall nach Frist als endgültig behandelt“ (F-2). A-3 der Runde zum
Ausweg bleibt *weiter offen*: Der neue Befehl und die wiederholbare Abweisung vergrößern den Teil, den kein Slice
verbindlich baut.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, `spec/lastenheft.md` (e), Kriterien, `SECURITY_HOLD`, Pflichtfall, Glossar, Historie 0.109.0) — Kennungen | geprüft, ohne Befund: nur `LH-*` und Glossar-Anker; keine `SPEC-*`, keine ADR, kein Slice, kein Pfad. Die umschriebene Nennung steht in F-1 |
| Decken-Regel, `spec/specification.md` (`SPEC-224` Nr. 3 und 4, `SPEC-227` Nr. 1, `SPEC-348` Nr. 1 und 8, `THR-025`, Historie) | geprüft, ohne Befund: nur Verweise aufwärts ins Lastenheft; keine ADR, kein Slice, keine Welle, kein Commit, kein Review, kein Antrag |
| Anforderung am falschen Ort, `spec/specification.md` | geprüft, ohne Befund: Abweisung je Zeitpunkt, eigene Kennung und „zählt als nicht erreichbar“ präzisieren e) auf der geschlossenen Seite; keine neue Zusage |
| Historie des Lastenhefts | geprüft, ohne Befund: Titel als Text, ohne Link; Version 0.109.0 im Kopf; Minor-Sprung |
| Commit-Schnitt nach MR-006 | geprüft, ohne Befund: Antrag, Lastenheft, Spezifikation und Slice je ein Commit; `d9fb300c3` allein `spec/lastenheft.md`; keine `SPEC-*`/`ARC-*` in Commit-Messages; kein `git mv` |
| Zitate des Antrags (§3, §4) gegen Lastenheft 0.109.0 | geprüft, ohne Befund: e), beide neuen Kriterien, die zwei geänderten Kriterien, `SECURITY_HOLD`, Pflichtfall und Glossar stimmen wörtlich überein |
| Antrag §6, Trennung Entscheidung/Auslegung | geprüft, ohne Befund: zwei Entscheidungen, drei Auslegungen getrennt geführt; §6 des Antrags zum Ausweg vermerkt die Entscheidung von A-2 |
| `708f5412e` (Status des Antrags zu Personen im Berechtigungsexport) | geprüft, ohne Befund: Version 0.101.0 stimmt mit der Historie überein |
| `spec/architecture.md` | geprüft, ohne Befund: nicht berührt; keine Stelle zum gemeinsamen Aufheben |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Decken-Regel: umschriebene Nennung eines tieferen Stratums · Zusage ohne Prüfform ·
Tragende Stelle ohne Fall · Bedrohung an der Grenze ohne benannten Weg · Kriterium mit Alternative ohne Pflicht je
Fall · Überschneidung zweier Fälle nur in der Spezifikation entschieden · Geschlossene Aufzählung nicht nachgezogen ·
Offene Festlegung mit Träger · Pflichtfall ohne Szenario-Zeile

**Wiederholte Klassen (seit slice-330):**

- *Zusage ohne Prüfform* tritt zum dritten Mal an demselben Absatz e) auf: F-2 der Runde zu den Entscheidungen, A-1
  der Runde zum Ausweg, jetzt F-2. Verlangt ist die vollständige Abdeckung: Jeder Satz, den 0.109.0 in e) neu
  einführt, braucht ein Kriterium, das unter einer benannten falschen Umsetzung rot wird, oder eine benannte Grenze.
  Nach dieser Durchsicht ist allein der zeitliche Teil von „solange … bleibt die Sperre“ offen. Bei der dritten
  Wiederholung fragt §Pflege des Skills, ob eine Regel fehlt: Ein Antrag, der eine Zusage einführt, nennt je Satz das
  Kriterium oder die Grenze, wie §7 des Antrags zum Ausweg es nachträglich tat.
- *Geschlossene Aufzählung nicht nachgezogen* (A-4, A-5, jetzt F-7). Vollständig abzudecken sind alle Aufzählungen der
  Fehlerkennungen des Lebenszyklus: `SPEC-227` Nr. 3, `SPEC-120` und `SPEC-129`. Die letzten beiden genügen als „noch
  nicht festgelegt“, bis slice-534 die Kennung setzt.
- *Pflichtfall ohne Szenario-Zeile* (A-9, jetzt F-9): unverändert bei slice-534 Liefer-Punkt 1 f).

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2.

- **F-1** verletzt die Decken-Regel. Behoben wird sie, indem der Satz „Wie das Framework die Fälle feststellt, legt die
  Spezifikation fest.“ aus e) gestrichen wird. Die Zuständigkeit folgt aus der Straten-Ordnung, und `SPEC-224` Nr. 3
  trägt die Festlegung schon.
- **F-2** ist eine Zusage des Lastenhefts ohne Prüfform auf dem Kern der Entscheidung. Behoben wird sie mit einem
  Kriterium oder einer Erweiterung von „Negative (Schlüssel zeitweise nicht erreichbar)“. Darin wird über eine lange
  Zeit mit gesteuerter Uhr und wiederholt aufgehoben, und eine Gegenprobe nennt die Umsetzung, die den Ausfall nach
  einer Frist oder einer Zahl von Versuchen als endgültig behandelt.

Beides gehört in einen Nachtrag zum Antrag und in einen eigenen Lastenheft-Commit nach MR-006 (0.109.1, Berichtigung
ohne Änderung der Entscheidung).

**Nicht blockierend, aber zu entscheiden:**

- **F-3** geht an slice-534 (Festlegung 1 a), Fälle und Mutationen). Das ist ein Fall im selben Slice, kein
  Folge-Slice.
- **F-4** geht an den Architect. Er entscheidet, ob `THR-025` den Weg als „Nicht verhindert“ nennt oder ob
  slice-534 1 a) ihn mindert, etwa dadurch, dass der Schlüssel dieser Klasse allein mit dem Mandanten entfernt
  werden kann und das Entfernen auditiert ist.
- **F-5** bis **F-7** gehen an den Verfasser. F-5 und F-6 passen in denselben Lastenheft-Commit wie F-1 und F-2.
- **F-8** und **F-9** bleiben bei slice-534.

**Übergabe:** Findings an den Verfasser der Änderung; F-4 an den Architect; F-3, F-8 und F-9 an slice-534 vor seinem
Start. Der Report ersetzt keine Verifikation.
