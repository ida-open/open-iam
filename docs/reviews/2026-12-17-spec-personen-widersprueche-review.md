# Review-Report: Spec-Angleichung Personen im Berechtigungsexport — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md), beschränkt auf die
geänderten Stellen, und Plan-Review des nachgezogenen Plans von slice-532

**Gegenstand:** Zweig `spec-personen-widersprueche`, Basis `57afe5cd6` auf `main`, zwei Commits: `7021a5604`
(`spec/specification.md`: `SPEC-383` Zeile `access.report.read`, `SPEC-313` Nr. 1, 3 und 5, Orakel von `GOV-E2E-012`
in `SPEC-317`, `SPEC-338` Nr. 8, Historie-Zeile) und `4f8d85d99` (Plan slice-532, Kopf und Liefer-Punkt 1 d) bis h)).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`)
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Lastenheft 0.101.0: [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) (Beschreibung, a) bis e),
  alle Kriterien, Out-of-Scope), [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) und
  f), [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) (Payload-Scanner über die Exporte)
- Antrag „Personen im Berechtigungsexport“ unter `docs/plan/cr/` (Status angenommen)
- Spezifikation: `SPEC-383`, `SPEC-313`, `SPEC-314` Nr. 2 und Nr. 8 a), `SPEC-312` Nr. 6, `SPEC-126`, `SPEC-338`
  Nr. 3, 5 und 8, `SPEC-348` Nr. 5, `SPEC-317` (`GOV-E2E-012`, `GOV-E2E-051`), `SPEC-057` (`SEC-34`), `THR-035`
- Pläne slice-509, slice-532, slice-533
- Bestand: `AccessReports.kt` (`open-iam-api`), `AccessReportContract.kt`, `RoleAssignmentContract.kt`,
  `MemoryAccessReports.kt` (`open-iam-testing`); Suche nach `GOV-E2E-012`, `access.report.read` und
  `AccessReportPort` in `iam/`, `blf/` und `referenzanwendung/`
- `AGENTS.md` §3 (Hard Rules), `modul-03-spec.md` (Decken-Regel)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das Kriterium „Boundary (leer)“ sagt „ist er leer und kein Fehler“; die neue Fassung sagt nur „kein Eintrag einer Zuweisung oder eines Zugriffs“ und ist nicht als Lesart ausgewiesen. Für eine Rolle oder ein Angebot verlangt e) nichts außer Einträgen, trotzdem sagt die Fassung dort kein leeres Ergebnis mehr zu. Folge: Ein Bericht nach einer Rolle ohne Zuweisung, der Blöcke zu Person oder Principals trägt, erfüllt die Spezifikation und verletzt das Kriterium. Auch kann der Verifier eine beabsichtigte Abweichung nicht von einer unbeabsichtigten unterscheiden. | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) „Boundary (leer)“ | `spec/specification.md` · „ist der Abruf kein Fehler und nennt zu ihr bzw. ihm keinen Eintrag einer Zuweisung oder“ | nein — kein Gate liest Kriterium gegen Festlegung | Abweichung vom Wortlaut eines Kriteriums ohne Lesart |
| F-2 | INFO | Das Lastenheft widerspricht sich selbst: Nach „Boundary (leer)“ ist der Bericht zu einer Identität ohne Zuweisung leer. Nach e) nennt er aber ihre Person und Principals, und eine weitere Identität erscheint „auch ohne Zuweisung“. Die Spezifikation folgt e) (F-1). Der Widerspruch gehört an den Verfasser des Lastenhefts, als Change Request nach MR-006. | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e), „Boundary (leer)“ | `spec/lastenheft.md` · „ist er leer und kein Fehler“ | nein | Widerspruch zwischen Kriterium und Beschreibung im Lastenheft |
| F-3 | MEDIUM | Die Lesart „Exporte nach jeder Identität und jeder Rolle“ lässt den Export nach einem Angebot aus, den `export(filter)` mit `offerId` führt (`SPEC-314` Nr. 8 a)). Auch nennt sie nicht, dass der Exportierende die Zuordnungen lesen und `access.report.read` an jedem Objekt haben muss. Folge: Exportiert ein Principal ohne Leserecht auf die Zuordnungen, steht kein Principal im Export, und der Fall des Scanners ist grün, ohne etwas zu prüfen. Ein Leck über den Export nach Angebot bleibt ebenfalls unentdeckt. | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) „Negative (gelöschte Identität)“, [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) | `spec/specification.md` · „Der Export des ganzen Mandanten sind die Exporte nach jeder Identität und jeder Rolle des Mandanten“ | nein — erst ein Fall in `SPEC-317`/`SEC-34` macht es prüfbar | Prüfmenge einer Lesart enger als die geprüfte Zusage |
| F-4 | LOW | In [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f) ist „Die Berichte“ das Subjekt für Art, Verantwortliche und Person. `SPEC-338` Nr. 8 bezieht Art und Verantwortliche auf `SPEC-312` Nr. 6 und `SPEC-313`, die Person nur auf die Berechtigungsberichte, ohne das als Lesart auszuweisen. Die Einschränkung ist tragfähig, denn [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) legt die Person nur für Abruf und Export nach b) fest. | [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f) | `spec/specification.md` · „die Berechtigungsberichte auch die Person nach“ | nein | Lesart nicht ausgewiesen |
| F-5 | LOW | Zwei Verweise auf geänderte Stellen sind nicht nachgezogen. Die Lesart in `SPEC-314` Nr. 2 stützt die „leere Seite“ darauf, dass `SPEC-313` Nr. 1 „beides“ nenne, doch Nr. 1 sagt nicht mehr „leer“. `SPEC-312` Nr. 6 verweist für die Attribute einer Position auf `SPEC-313` Nr. 3; Nr. 3 unterscheidet jetzt nach Art des Berichts und kennt keine Position einer Kampagne. | Maintainability (Skill §Spec-Review, Vollständige Zuordnung) | `spec/specification.md` · „SPEC-313 Nr. 1 nennt beides für `byIdentity`“ und „die Attribute der Identität nach SPEC-313 Nr. 3“ | nein | Verweis auf umformulierte Stelle nicht nachgezogen |
| F-6 | MEDIUM | Plan slice-532 d) fragt nicht, ob der Bericht nach Angebot und der Export mit `offerId` Person und Principals nennen. [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) bindet sie an „Abruf und Export nach b)“ (nach Identität und nach Rolle), d) nennt Zugriffe aus Angeboten. Es bleiben zwei Lesarten. Bei der einen stehen Kennungen von Principals, auch E-Mail-Adressen ([LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), in einer Sicht, die das Lastenheft dafür nicht nennt. | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) b), d), e) | `docs/plan/planning/open/slice-532-…` · „die Person je Zuweisung im Bericht nach Rolle“ | nein | Frage der Festlegung fehlt im Plan |
| F-7 | MEDIUM | Plan slice-532 d) fragt nicht nach der Form einer Identität ohne Eintrag. `AccessReportEntry` steht je Zuweisung bzw. Zugriff. Nach e) erscheint eine weitere Identität mit ihren Principals „auch ohne Zuweisung“, und je Identität nennt der Bericht ihre Principals. Folge: Eine Festlegung, die Person und Principals nur an den Eintrag hängt, lässt eine Identität ohne Zuweisung samt ihren Principals aus und verletzt e). Auch der Abgleich mit „Boundary (leer)“ (F-1, F-2) fehlt als Frage. | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e), „Boundary (leer)“ | `docs/plan/planning/open/slice-532-…` · „weitere Identitäten der Person allein mit Kennung“ | nein | Frage der Festlegung fehlt im Plan |
| F-8 | MEDIUM | Plan slice-532 d) verlangt „ein Feld für den Wegfall“, sagt aber nicht, welcher Wegfall gemeint ist. In [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) ist Wegfall Austritt, `DELETED` oder Löschen. In `SPEC-338` Nr. 5 entsteht ein Wegfalleintrag auch bei einer Sicherheitssperre und bei fälligem Austritt. Den fälligen Austritt nennt d) nicht. Folge: Wird das Feld aus dem Wegfalleintrag abgeleitet, steht I2 unter `SECURITY_HOLD` oder bei fälligem Austritt von I1 „ohne Person“. Das widerspricht „Boundary (Verantwortung)“ und e) („auch während diese Verantwortung nicht wirksam ist“). | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e), [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) | `docs/plan/planning/open/slice-532-…` · „ein Feld für den Wegfall“ | nein | Mehrdeutiger Begriff in einer Planfrage |
| F-9 | INFO | Bestand und Folge-Slices: Keine Zusage, die ein Test heute hält, ist gebrochen. Für `GOV-E2E-012` gibt es keinen Fall, `AccessReportPort` hat keine Umsetzung in `src/main` (slice-509), und die Vertragsfälle prüfen Rechte als Menge im Kontext, nicht je Ressource. `RPT-SC-05` erwartet ein leeres Ergebnis; das ist mit der neuen Fassung vereinbar, solange die Fixture keine weitere Identität führt. Nicht mehr zutreffend sind: in slice-533 §4 und §6 „`SPEC-313` Nr. 1 macht `access.report.read` zur einzigen Leseberechtigung je Mandant“, im KDoc von `AccessReportPort` „ist das Ergebnis leer“ und im KDoc von `RPT-SC-05` „leer“. slice-533 führt beide Dateien in §3. slice-509 baut die Prüfung am Objekt des Filters, auch für den Export. | Maintainability | `docs/plan/planning/open/slice-533-…` · „zur einzigen Leseberechtigung je Mandant“ | nein | Planstand nach Spec-Änderung nicht nachgezogen |
| F-10 | INFO | `SPEC-383` sagt „je weitere Identität der Person“ ohne den Zusatz „nach [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e)“. Nach `SPEC-348` Nr. 5 gehört eine Dienstidentität auch dann zur Person, wenn ihre Verantwortliche weggefallen ist (`lost`). Diese Lesart widerspräche „Boundary (Austritt der Verantwortlichen)“. Der Verweis auf `SPEC-313` Nr. 3 trägt den Zusatz, und Plan slice-532 d) stellt die Frage nach dem Person-Begriff. | [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) | `spec/specification.md` · „zusätzlich je weitere Identität der Person“ | nein | Begriff ohne Bezug auf seine Festlegung |
| F-11 | INFO | Der Plan von slice-532 nennt den Commit `7021a5604`, der bisher nur auf dem Zweig liegt. Auf `main` löst er nur auf, wenn der Zweig ohne Rebase gemergt wird (AGENTS.md §6, „Beleg mit Commit“). | AGENTS.md §6 | `docs/plan/planning/open/slice-532-…` · „(Commit `7021a5604`)“ | ja — `git merge-base --is-ancestor 7021a5604 origin/main` nach dem Merge | Commit löst auf main nicht auf |

## Antworten auf die Prüffragen

1. **Lastenheft.**
   - Die Lesart „Export des ganzen Mandanten = Exporte je Identität und Rolle“ ist tragfähig. b) sagt nur einen Export
     nach Identität und nach Rolle zu, einen Export des Mandanten führt das Lastenheft nicht. Die Lesart erweitert also
     nichts, und `byIdentity` erfasst auch die Zugriffe. Für
     [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) reicht sie nicht ganz (F-3): Der
     Export nach Angebot fehlt, und das Leserecht des Exportierenden auf die Zuordnungen ist nicht gesetzt.
   - Die Person in `SPEC-338` Nr. 8 nur auf die Berechtigungsberichte zu beziehen, ist mit
     [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) gedeckt. Es fehlt allein der Vermerk als
     Lesart (F-4).
   - „bzw. Angebot“ in `SPEC-383`, `SPEC-313` Nr. 1 und Nr. 3 präzisiert und erweitert nichts. `byOffer` und `offerId`
     stehen schon in `SPEC-313` Nr. 1 und `SPEC-314` Nr. 8. Ein Angebot ist ein Objekt (`access.offer.read`:
     `O` Angebot), [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) c) und d) verlangen die
     Berechtigung auch für die Zugriffe aus Angeboten. Die Fassung schließt eine Lücke, denn die Ressource von
     `byOffer` war bisher nicht genannt.
   - Der Export am Objekt des Filters statt `T` hebt den früheren Widerspruch auf: Nach „Boundary (Leserecht je
     Identität)“ wird der Export nach I1 abgewiesen.
   - `identityAttributes` einer weiteren Identität ist leer. Das trifft „Boundary (Pseudonym bei Person)“ und e) („fügt
     einer Identität kein Attribut außer ihrer Kennung hinzu“).
   - „Kein Eintrag“ statt „leer“: siehe F-1 und F-2.
2. **Spezifikation.** Zu `SPEC-126` (Berechtigung vor Existenz, `ALL_OF_TYPE`), `SPEC-235` Nr. 3, `SPEC-314` Nr. 8 a)
   (genau ein Feld), `SPEC-349` (eigene Berechtigung `principal.link.read`, unverändert) und `SPEC-348` Nr. 5 besteht
   kein Widerspruch. Der Person-Begriff von `SPEC-348` Nr. 5 weicht von e) ab, das bestand schon vorher und ist im Plan
   als Frage geführt (F-10). Nicht nachgezogen sind zwei Verweise (F-5).
3. **Bestehende Fälle.** Kein Fall bricht (F-9). Nachzuziehen hat slice-533 die Beschreibung von §4 und §6 sowie die
   KDoc-Zeilen der Dateien, die es ohnehin ändert. slice-509 übernimmt die geänderte Fassung beim Bau und muss am Plan
   nichts ändern.
4. **Decken-Regel.** Im Diff der Spezifikation steht keine ADR, kein Slice, keine Welle und kein Commit. Die
   Historie-Zeile nennt Datum, Änderung, die Lastenheft-Version und die Anforderungen. Das ist korrekt.
5. **Plan slice-532.** d) bis h) passen zum Lastenheft. g) (Sicht) und h) (Komposition ohne Identitäten) sind
   berechtigte Ergänzungen. Vollständig sind sie nicht (F-6, F-7, F-8).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` `SPEC-383` Zeile `access.report.read` | geprüft; Befund allein F-10 (INFO) |
| `spec/specification.md` `SPEC-313` Nr. 1 | geprüft; Befund F-1 |
| `spec/specification.md` `SPEC-313` Nr. 3 | geprüft, ohne Befund gegen das Lastenheft |
| `spec/specification.md` `SPEC-313` Nr. 5 | geprüft; Befund F-3 |
| `spec/specification.md` `SPEC-317` `GOV-E2E-012` | geprüft, ohne Befund (Orakel folgt Nr. 1) |
| `spec/specification.md` `SPEC-338` Nr. 8 | geprüft; Befund F-4 |
| `spec/specification.md` Historie-Zeile | geprüft, ohne Befund (Decken-Regel eingehalten) |
| `spec/specification.md` Verweise `SPEC-126`, `SPEC-235`, `SPEC-314`, `SPEC-349`, `SPEC-348`, `SPEC-312` | geprüft; Befund F-5 |
| `iam/`, `blf/`, `referenzanwendung/` (Fälle zu `SPEC-313`, `GOV-E2E-012`, `access.report.read`) | geprüft, ohne gebrochene Zusage |
| slice-532 Kopf und Liefer-Punkt 1 d) bis h) | geprüft; Befunde F-6, F-7, F-8, F-11 |
| slice-509, slice-533 | geprüft; Befund F-9 (INFO) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Abweichung vom Wortlaut eines Kriteriums ohne Lesart · Widerspruch zwischen Kriterium
und Beschreibung im Lastenheft · Prüfmenge einer Lesart enger als die geprüfte Zusage · Lesart nicht ausgewiesen ·
Verweis auf umformulierte Stelle nicht nachgezogen · Frage der Festlegung fehlt im Plan · Mehrdeutiger Begriff in einer
Planfrage · Planstand nach Spec-Änderung nicht nachgezogen · Begriff ohne Bezug auf seine Festlegung · Commit löst auf
main nicht auf

## Verdikt

**Merge-blockierend:** nein. Es gibt keinen Widerspruch zum Lastenheft oder zu einer ADR, keinen Verstoß gegen die
Decken-Regel und keine Zusage ohne Prüfform. Nur diese drei blockieren ein Review an einer Spezifikation
(Reviewer-Typ, seit slice-382). Die vier früheren Widersprüche sind aufgehoben. F-1, F-3 und F-5 gehen an den Verfasser
der Spezifikation, F-6 bis F-8 an Liefer-Punkt 1 von slice-532, F-9 an slice-533 und F-2 an den Verfasser des
Lastenhefts.

**Übergabe:** Die Findings gehen an den Verfasser bzw. an die genannten Slices. Die Finding-Klassen gehen in die
Closure von slice-532. Dieser Report ersetzt keine Verifikation.

---

## Nachschau

**Gegenstand:** `git diff 7150f62f0..HEAD` auf dem Zweig `spec-personen-widersprueche`, zwei Commits: `4b2dd45ae`
(`spec/specification.md`: `SPEC-383`, `SPEC-313` Nr. 1 und 5, `SPEC-312` Nr. 6, `SPEC-314` Nr. 2, `SPEC-317`
`GOV-E2E-012`, `SPEC-338` Nr. 8, Historie-Zeile) und `eee721efc` (Pläne slice-532 Kopf und Liefer-Punkt 1 d),
slice-533 Liefer-Punkte, §4 und §6). Die drei Commits liegen bisher nur auf dem Zweig.

**Lauf:** einzige Nachschau nach Skill §Spec-Review, Budget und Ende Nr. 4, in frischem Kontext; geprüft sind allein
die Korrekturen zu F-1 bis F-11. Danach wird nicht mehr korrigiert.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

### Ausgang je Befund

| ID | Geschlossen | Stelle |
|---|---|---|
| F-1 | ja | `SPEC-313` Nr. 1 · „Lesart der Spezifikation zu [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) „Boundary (leer)“ und e), Frage an den Operator offen“; Orakel von `GOV-E2E-012` „leer ohne Fehler (SPEC-313 Nr. 1)“. Bericht nach Rolle oder Angebot ohne Zuweisung bzw. Zugriff ist wieder „leer und kein Fehler“. |
| F-2 | nein, außerhalb des Gegenstands | Der Widerspruch im Lastenheft besteht weiter. Die Spezifikation weist ihn in `SPEC-313` Nr. 1 als offene Frage aus, slice-532 d) hält die Form „auch nach der Antwort des Operators“ offen. Einen Change Request dazu gibt es unter `docs/plan/cr/` nicht; er gehört an den Verfasser des Lastenhefts (MR-006). |
| F-3 | ja | `SPEC-313` Nr. 5 · „Exporte nach jeder Identität, jeder Rolle und jedem Angebot“ und „läuft mit einem Aufrufer, der `access.report.read` an jedem dieser Objekte hat und die Zuordnungen lesen darf (`principal.link.read`)“. |
| F-4 | ja | `SPEC-338` Nr. 8 · „(Lesart der Spezifikation: [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f) nennt die Person für „die Berichte“, [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) legt sie allein für Abruf und Export nach b) fest)“. |
| F-5 | ja | `SPEC-314` Nr. 2 · „SPEC-313 Nr. 1 nennt für `byIdentity` die Existenzaussage und den leeren Bericht …; weitere Identitäten der Person nennt sie nicht“; `SPEC-312` Nr. 6 · „die Attribute der Identität der Position, die der Aufrufer nach SPEC-126 lesen darf“. |
| F-6 | ja | slice-532 d) · „ob der Bericht nach Angebot (`byOffer`) und der Export mit `offerId` Person und Principals nennen“, samt [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). |
| F-7 | ja | slice-532 d) · „die Form einer Identität ohne Eintrag … muss sie samt Principals tragen und mit der Lesart zu „Boundary (leer)“ in `SPEC-313` Nr. 1 übereinstimmen“. |
| F-8 | ja | slice-532 d) · „Welcher Wegfall: der nach [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) (Austritt, `DELETED`, Löschen), also `lost` nach `SPEC-338` Nr. 5“. Gegen `SPEC-338` Nr. 5 gelesen: `lost` wird allein bei `DISABLED` mit `LEFT` und beim Löschen wahr, der Wegfalleintrag auch bei Sperre und `EXIT_DUE`. Die Unterscheidung stimmt. |
| F-9 | ja | slice-533 §4 · „mehr als die Entscheidung über `access.report.read` am Objekt des Filters und je weitere Identität der Person (`SPEC-383`)“; §6 · „`SPEC-383` prüft `access.report.read` am Objekt des Filters“; Liefer-Punkt 1 (KDoc von `AccessReportPort`) und 2 (`RPT-SC-05` mit Gegenfall). Beide KDoc-Zitate stehen so im Bestand (`AccessReports.kt`, `AccessReportContract.kt`). |
| F-10 | ja | `SPEC-383` · „je weitere Identität der Person nach [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e)“; Historie-Zeile gleich. |
| F-11 | ja | slice-532 Kopf nennt statt des Commits die Historie-Zeile „Lastenheft 0.101.0, Personen im Berechtigungsexport“. In beiden Plänen steht kein Commit-Hash mehr. |

### Antworten auf die Prüffragen

1. **Lesart zu „Boundary (leer)“ (`SPEC-313` Nr. 1).** Sie bleibt dem Wortlaut am nächsten. Im Aufbau des Kriteriums
   (eine Identität bzw. Rolle ohne Zuweisung, keine weitere Identität) ist der Bericht leer und kein Fehler, wie das
   Kriterium sagt. Abgewichen wird allein im Fall, den das Kriterium nicht aufbaut und den e) ausdrücklich regelt: Eine
   weitere Identität der Person erscheint „auch ohne Zuweisung“. „Erscheint“ bindet die Ausnahme an das Leserecht
   (Nr. 3); ohne Recht auf die weitere Identität bleibt der Bericht leer, das trifft e) „ohne Hinweis, dass etwas
   fehlt“. Für Rolle und Angebot sagt die Fassung wieder „leer“ zu, damit ist der Fall aus F-1 (Blöcke zu Person oder
   Principals im leeren Rollenbericht) ausgeschlossen. Als Lesart mit offener Frage an den Operator ist sie klar
   markiert („Frage an den Operator offen“, „Bis zur Antwort“); dieselbe Form führt die Spezifikation schon bei
   `THR-043` („Offen, Entscheidung des Operators“). Offen bleibt nach e), ob eine Identität ohne Zuweisung, aber mit
   Principals ihre Principals nennt; die Lesart sagt „leer“, das ist die Seite des Kriteriums und keine Erweiterung.
2. **Lesart zu Nr. 5 gegen [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e).** Die
   Messmethode verlangt den Scanner „über die Exporte“ mit synthetischen Kennungen der Zuordnung einer gelöschten
   Identität. Mit Angebot und dem Aufrufer, der `access.report.read` an jedem Objekt und `principal.link.read` hat,
   deckt die Prüfmenge jeden Export, den `SPEC-314` Nr. 8 a) zulässt, und ein grüner Scanner sagt etwas aus.
   `principal.link.read` ist die Berechtigung für das Lesen der Zuordnungen (`SPEC-383`, Zeile Principal-Zuordnung).
   Die Vermerke in `SPEC-338` Nr. 8, `SPEC-314` Nr. 2, `SPEC-312` Nr. 6 und `SPEC-383` stimmen mit `SPEC-313` Nr. 1,
   3 und 5 überein; `SPEC-314` Nr. 2 verkürzt die Bedingung von Nr. 1 auf „ohne Zuweisung“, schließt aber weitere
   Identitäten für `assignments` ausdrücklich aus, das trägt die leere Seite.
3. **Neue Widersprüche, Decken-Regel, Historie.** Kein neuer Widerspruch zwischen Lastenheft und Spezifikation oder
   innerhalb der Spezifikation. Im Spec-Diff steht keine ADR, kein Slice, keine Welle, kein Commit; „Operator“ ist eine
   Rolle. Die Historie-Zeile ersetzt die Zeile aus `7021a5604`; da diese nie auf `main` lag, ist das eine Änderung und
   kein rückwirkend geändertes Protokoll. Ihr Inhalt deckt jede geänderte Stelle (siehe N-2).
4. **Pläne.** slice-532 d) stellt die drei fehlenden Fragen (F-6 bis F-8) vollständig. slice-533 §4, §6 und die
   Liefer-Punkte 1 bis 3 sind nachgezogen; Liefer-Punkt 3 nennt den Export nach jedem Angebot und den Aufrufer mit
   Leserecht auf die Zuordnungen. Der vorläufige Zustandsraum in slice-533 §3 ist nicht nachgezogen (N-1).

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | slice-532 d) sagt „die Matrix führt den fälligen Austritt als eigenen Stand“, der Zustandsraum in slice-533 §3 führt bei der Verantwortlichen aber nur „wirksam · unter `SECURITY_HOLD` · gewechselt (I3) · gelöscht · ausgetreten“. Liefer-Punkt 1 von slice-533 gibt die Lesart als „leer nur ohne weitere Identität der Person“ wieder, `SPEC-313` Nr. 1 sagt „keine weitere Identität ihrer Person erscheint“ (ohne Leserecht auf sie ist der Bericht leer). Zweites Auftreten der Klasse aus F-9: Verlangt ist die vollständige Abdeckung, also slice-533 §2 und §3 ganz gegen die Korrekturen dieses Zweigs zu lesen, nicht nur diese zwei Stellen. | Maintainability (Reviewer-Typ, Klasse in der Nachschau, seit slice-330) | `docs/plan/planning/open/slice-533-…` · „gewechselt (I3) · gelöscht · ausgetreten“ und „leer nur ohne“ | nein | Planstand nach Spec-Änderung nicht nachgezogen |
| N-2 | INFO | Die Historie-Zeile sagt zu `SPEC-312` Nr. 6 „Attribute der Position ohne Verweis darauf“; die Stelle trägt weiter „(wie SPEC-313 Nr. 3 bei der Identität einer Zuweisung)“, nun als Vergleich, nicht als Quelle der Regel. Wirkung auf das Verhalten hat das nicht. | Maintainability | `spec/specification.md` · „Attribute der Position ohne Verweis darauf“ | nein | Wortlaut ohne Wirkung |

### Negativbefunde der Nachschau

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` `SPEC-383`, `SPEC-313` Nr. 1, 3 und 5, `SPEC-312` Nr. 6, `SPEC-314` Nr. 2, `SPEC-317` `GOV-E2E-012`, `SPEC-338` Nr. 8 | geprüft, ohne neuen Widerspruch; Decken-Regel eingehalten |
| `spec/specification.md` Historie-Zeile | geprüft; Befund allein N-2 (INFO) |
| slice-532 Kopf und Liefer-Punkt 1 d) | geprüft, ohne Befund |
| slice-533 Liefer-Punkte 1 bis 3, §4, §6 | geprüft; Befund N-1 (zusammen mit §3) |

### Verdikt der Nachschau

**Merge-blockierend:** nein. Zehn der elf Befunde sind geschlossen; F-2 liegt außerhalb des Gegenstands und geht als
Change Request an den Verfasser des Lastenhefts. Es gibt keinen Widerspruch zum Lastenheft oder zu einer ADR, keinen
Verstoß gegen die Decken-Regel und keine Zusage ohne Prüfform; kein HIGH ist offen, ein Slice in `open/` ist daher
nicht nötig. N-1 geht an slice-533 vor dessen Start (Matrix vor dem Code), N-2 bleibt im Bericht. Nach dieser
Nachschau wird nicht mehr korrigiert.
