# Review-Report: Umsetzung der Operator-Entscheidungen vom 2026-12-17 — 2026-12-17

**Review-Art:** Plan/Dokument. Geprüft wird, ob zwei angenommene Change Requests nach
[MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md), ihre Einarbeitung in Lastenheft 0.106.0 und
0.107.0, die Nachzüge in Spezifikation, Roadmap und Slices sowie die Vermerke zu
[LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) und
[LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) den fünf Entscheidungen des Operators
folgen. Das Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) gilt sinngemäß; das Gebiet sind
die geänderten Stellen. Bei Spec-Dokumenten blockieren allein ein Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen
die Decken-Regel und eine Zusage ohne Prüfform (seit slice-382). Eine DoD gibt es nicht; gegen eine DoD prüft der
Verifier.

**Gegenstand:** Zweig `cr-entscheidungen`, `git diff 9b2431cf8..b3a0c6879`, acht Commits: `7757aefa0` (Antrag „Auslöser
der Sicherheitssperre im Einschränkungsprotokoll“), `2cc6dc7ba` (Lastenheft 0.106.0), `6b6196b9b` (Antrag „Reichweite
des Notfallentzugs“), `db5c6cf56` (Lastenheft 0.107.0), `0fcc9630f` (Vermerke in zwei Anträgen), `d9b2eb0cf`
(Spezifikation), `a8f07642e` (Roadmap, Wellen-Feld von slice-536 bis slice-541), `b3a0c6879` (slice-534, slice-538,
slice-540).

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

- Die fünf Entscheidungen des Operators vom 2026-12-17 laut Auftrag; beide neuen Anträge vollständig, dazu der geänderte
  Abschnitt in den Anträgen zu Identitätsnachweisen und dynamischer Policy.
- `spec/lastenheft.md` am Stand `b3a0c6879`:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) mit Kriterien,
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) mit Kriterien,
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (`SECURITY_HOLD`),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) bis c),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Schlüssel, Wechsel,
  Vernichtung), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis k),
  [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
  [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e),
  [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise),
  [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy), §1 e), Glossar „Security Officer“,
  „Einschränkungsprotokoll“, „Plattformbetreiber, Betreiber“, Historie 0.105.1 bis 0.107.0.
- `spec/specification.md`: `SPEC-004` j), `SPEC-224` Nr. 1, 3 und 4, `SPEC-300` Nr. 2 und Nr. 3 f), `SPEC-382` Nr. 5 h),
  Bedrohungsregister `TB-12` und `THR-025`, Tabelle der entscheidenden Handlungen, Historie ab 2026-12-17.
- Roadmap (Nächste Wellen, Meilensteine, Abhängigkeitsgraph, Drift-Log); slice-534, slice-538, slice-540, slice-542.
- `AGENTS.md` §3; `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium und §Ziel-Form: Spezifikation;
  `v7.0.0` · `regelwerk/modul-06-roadmap.md` §Roadmap-Struktur.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | `SPEC-300` Nr. 3 f) bleibt eine geschlossene Liste („jeder andere Port nur einen mit `tenantId`, außer …“), während [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) ab 0.107.0 den Notfallentzug für mehrere Mandanten als Übergabe des Betreibers ohne Mandantenkontext zusagt. Den Vermerk „fehlt noch“ trägt allein `SPEC-382` Nr. 5 h). Wer nach `SPEC-300` baut, weist den Eingang des Betreibers ab und bricht [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h). Dieselbe Klasse wurde mit 0.105.1 behoben, als geschlossene Mengen geöffnet wurden (Historie der Spezifikation). Sie ist an allen Stellen dieses Diffs abzudecken: `SPEC-300` Nr. 3 f) und die Verweise darauf in Nr. 2, dazu `TB-12` des Bedrohungsregisters, dessen Klammer die Übergaben aufzählt. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h); Spec-Review Prüffrage 1 | `spec/specification.md` · „jeder andere Port nur einen mit `tenantId`, außer“ | nein — kein Gate liest Aufzählungen gegen das Lastenheft | Geschlossene Menge der Spezifikation schließt eine neue Lastenheft-Zusage aus |
| F-2 | MEDIUM | Der Satz „Lässt sich die Angabe nicht prüfen, wird das Aufheben abgewiesen“ in [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) hat kein Akzeptanzkriterium und keinen Pflichtfall in [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e). Die drei neuen Kriterien prüfen nur Fälle mit prüfbarer Angabe. Eine Umsetzung, die eine nicht prüfbare Angabe als „kein Auslöser“ liest und das Aufheben erlaubt, besteht alle Kriterien. Damit fällt die Vier-Augen-Regel nach [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) still aus. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e); Regel „Zusage ohne Prüfform“ (seit slice-382) | `spec/lastenheft.md` · „Lässt sich die Angabe nicht prüfen, wird das Aufheben abgewiesen.“ | nein | Zusage ohne Prüfform |
| F-3 | MEDIUM | Die Abweisung bei nicht prüfbarer Angabe hat keinen Ausweg. Ist der Schlüssel des Hashs vernichtet, etwa durch eine Vernichtung nach [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), oder ohne den alten gewechselt, bleibt eine angewendete Sperre unaufhebbar. Auch der Wechsel nach `LEFT` ist dann verwehrt, damit auch der fällige Austritt durch den Security Officer nach [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c). Die Identität bleibt `DISABLED` mit `SECURITY_HOLD`, und keine Löschfrist beginnt. Schlüssel und Wechsel überlässt der Antrag der Spezifikation (§2). `SPEC-224` Nr. 3 legt sie „noch nicht“ fest, slice-534 Festlegung 1 a) übernimmt sie. Das Lastenheft bindet nur die Wiedererkennung, „solange der Mandant besteht“. Die Entscheidung des Operators betrifft den Fall der nicht prüfbaren Angabe nicht. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e), [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c); Spec-Review Prüffrage 1 | `spec/lastenheft.md` · „Ihr Aufheben, auch durch den Wechsel nach `LEFT`, ist dem Principal und der Person“ | nein | Fail-closed ohne Ausweg |
| F-4 | MEDIUM | [Lastenheft §1](../../spec/lastenheft.md#1-zweck-und-geltungsbereich) e) sagt zu: Jedes Release liefert alles Spezifizierte. slice-542 in `wave-008-release` startet erst, wenn slice-537 bis slice-540 aus `wave-016` in `done/` liegen. Trotzdem nennt weder der Trigger von `wave-008-release` noch der Graph eine Kante W16 → W8. M5 und M6 stehen ohne Reihenfolge nebeneinander. `wave-008-release` kann damit eröffnet werden, während `wave-016` offen ist, und slice-542 blockiert dann die Welle. Die Entscheidung des Operators schließt allein M4 aus, nicht M5. | `v7.0.0` · `regelwerk/modul-06-roadmap.md` §Roadmap-Struktur (Trigger-Spalte und Kante) | `docs/plan/planning/in-progress/roadmap.md` · „W4 --> W16[wave-016 Fachdomänenunabhängiges BLF]“ | nein | Abhängigkeit ohne Kante im Wellengraph |
| F-5 | LOW | Die DoD-Zeile „Notfallentzug und Bestätigung nach dem Restore“ von slice-538 nennt die Reichweite und den Eingang des Betreibers nicht. Die DoD von slice-540 nennt „Boundary (Reichweite)“ nicht, und ihr Bezug nennt [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) nicht, obwohl [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) seit 0.107.0 auch die Schutzoperation über die Mandantengrenze umfasst. slice-534 hat seine DoD nachgezogen. | Reviewer-Skill §Prüfungen im Plan- und Code-Review (Zuordnung Teilsatz → Lieferpunkt) | `docs/plan/planning/open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md` · „**Notfallentzug und Bestätigung nach dem Restore:**“ | nein | Bezug nachgezogen, Lieferpunkt nicht |
| F-6 | LOW | [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) begrenzt die Schutzoperation auch gegenüber einem Vertrauensanker für mehrere Mandanten. „Boundary (Reichweite)“ prüft allein die Quelle Q. Der Notfallentzug des Betreibers hat Happy, aber kein Negative der eigenen Reichweite, etwa einen Mandanten, für den V nicht gilt. Die Kernzusage hat in beiden Fällen ein Kriterium; es fehlen Randfälle. | [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k), [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h); `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium | `spec/lastenheft.md` · „auch gegenüber einer Quelle von Sicherheitsinformationen (“ | nein | Randfall einer Zusage ohne Kriterium |
| F-7 | LOW | §6 des Antrags „Reichweite des Notfallentzugs“ setzt den „mandantenübergreifend zuständigen Betreiber“ mit dem Betreiber der Installation gleich, der über eine Übergabe nach [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) handelt. Der Antrag steht unter der Überschrift „Der Auftraggeber hat … entschieden“ und ist nicht als Lesart gekennzeichnet. §3 ersetzt zusätzlich die Bedingung nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und streicht k) für den Betreiber; §6 nennt das nicht. Inhaltlich ist beides folgerichtig: Das Lastenheft kennt den Betreiber nur über Übergaben, er hat keine Person im Mandanten, und der Entzug schränkt nur ein. Die Grenze zwischen Entscheidung und Auslegung ist im Antrag aber nicht sichtbar. | [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md) | `docs/plan/cr/CR-reichweite-des-notfallentzugs.md` · „Zuständig über die Mandanten ist der Betreiber der Installation“ | nein | Auslegung als Entscheidung des Auftraggebers geführt |
| F-8 | INFO | `SPEC-004` j) trägt den Vermerk „vom Operator am 2026-12-17 bestätigt“ im Text, nicht allein in der Historie. Dasselbe Muster steht schon bei `SPEC-313`; es entspricht der Praxis des Repos und ist hier nur vermerkt. | Maintainability | `spec/specification.md` · „Lesart der Spezifikation, vom Operator am 2026-12-17 bestätigt“ | nein | Herkunftsvermerk im Text der Spezifikation |
| F-9 | INFO | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) nennt mit „etwa als Hash mit einem Schlüssel des Mandanten“ ein technisches Wie. Das „etwa“ macht es zum Beispiel; die Form legt nach dem Antrag die Spezifikation fest. Der Wortlaut folgt der Entscheidung des Operators. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Spec-Stratifizierung | `spec/lastenheft.md` · „etwa als Hash mit einem“ | nein | Beispiel des Wie im Lastenheft |

## Antworten auf die Prüffragen des Auftrags

- **Lesart „Betreiber der Installation über eine Übergabe nach
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)“:** Sie ist mit dem
  Lastenheft vereinbar. Das Glossar kennt nur den Betreiber der Installation, und dieser handelt durchgehend über
  Übergaben ohne Sicherheitskontext.
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) bleibt gewahrt, weil kein
  Principal über Mandanten zugreift. Als Lesart ist sie im Antrag nicht gekennzeichnet (F-7).
- **Ausnahme von [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)/k) beim
  Betreiber:** Sie ist folgerichtig, weil der Betreiber weder Systemrolle noch Person im Mandanten hat. Eine
  Selbstbegünstigung ist bei einer rein einschränkenden Handlung nicht erkennbar. Sie geht über den Wortlaut der
  Entscheidung hinaus (F-7) und erweitert keine Befugnis eines Principals.
- **Ausweitung auf [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k):** §6
  des Antrags führt sie als Teil der Entscheidung („dieselbe Klarstellung“), und der Auftrag nennt
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) unter dieser
  Entscheidung. Sie schränkt nur ein: Eine mandantenübergreifende Schutzoperation gibt es nicht. Ein
  Out-of-Scope-Eintrag in [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  fehlt, der Ausschluss steht aber als Satz in k). Randfälle ohne Kriterium: F-6.
- **[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung):** Kein Widerspruch.
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) entfernt die Einträge des Protokolls mit dem
  Mandanten, und der Hash folgt dem bestehenden Muster der Zuordnung in b). Der Wechsel und die Vernichtung von
  Schlüsseln nach [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sind der
  Auslöser von F-3.
- **[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog):** Kein Widerspruch. Die Ausnahme von
  der Policy und die Systemrolle je Mandant bleiben unverändert. Das Glossar „Security Officer“ ist auf den eigenen
  Mandanten begrenzt.
- **`SPEC-224` Nr. 3:** Die Festlegung ist mit
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) vereinbar. Nr. 1 („der
  Principal … mit seiner Identität und Person“) und Nr. 4 („die Stände beim Auslösen“) sind über den Satz „wie
  `holdTriggeredBy` sie führt, legt diese Spezifikation noch nicht fest“ geöffnet.
- **`SPEC-382` Nr. 5 h):** Die Grenze ist zutreffend als „noch nicht festgelegt“ ausgewiesen.
- **`SPEC-300` Nr. 3 f):** Hier steht nur ein Vermerk an anderer Stelle. Die Liste widerspricht dem Lastenheft (F-1).
- **Schlüsselwechsel beim Hash:** Er ist nicht geregelt. Das Lastenheft verlangt die Wiedererkennung, solange der
  Mandant besteht, und die Abweisung, wenn sie scheitert. Form, Schlüssel und Wechsel liegen bei slice-534 Festlegung 1
  a). Ohne Ausweg ist die Abweisung eine Sackgasse (F-3), und ohne Kriterium bleibt sie ungeprüft (F-2).
- **Fehlende Kante W16 → W8:** Das ist ein Befund (F-4).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, `spec/lastenheft.md` (neue Sätze, Kriterien, Historie 0.106.0 und 0.107.0) | geprüft, ohne Befund — nur `LH-*` und der Glossar-Anker, keine `SPEC-*`, keine ADR, kein Slice, kein Pfad außerhalb von `spec/` |
| Decken-Regel, `spec/specification.md` (`SPEC-004`, `SPEC-224`, `SPEC-382`, Historie) | geprüft, ohne Befund — keine ADR, kein Slice, keine Welle, kein Commit |
| Historie des Lastenhefts | geprüft, ohne Befund — Spalte Verweis nennt den Antrag mit Titel als Text, ohne Link und Pfad; Version 0.107.0 im Kopf |
| Commit-Schnitt nach MR-006 | geprüft, ohne Befund — `2cc6dc7ba` und `db5c6cf56` ändern allein `spec/lastenheft.md`; je Antrag ein Commit; keine `SPEC-*`/`ARC-*` in Commit-Messages; kein `git mv` |
| Zitate des Lastenhefts in beiden Anträgen | geprüft, ohne Befund — Wortlaut zu [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und d), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und c), [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k), [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) und Glossar gleich dem Lastenheft vor der Änderung; Links nur ergänzt; eingefügter Text gleich §3 der Anträge |
| Kriterien Happy/Boundary/Negative ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore), [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf), [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)) | geprüft — Given/When/Then mit beobachtbarem Ergebnis; Lücken in F-2 und F-6 |
| Entscheidung 2 (CR A) | geprüft — Treue gegeben; die Abweisung bei nicht prüfbarer Angabe geht über die Entscheidung hinaus (F-2, F-3) |
| Entscheidung 3 (CR B) | geprüft — Treue gegeben; Auslegung und Ausnahme in F-7 |
| Entscheidung 4 ([LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise), [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy)) | geprüft, ohne Befund — Vermerk in beiden Anträgen; das Lastenheft trägt die vorläufige Regel bereits und ist unverändert |
| Entscheidung 5 (`SPEC-004` j)) | geprüft — Bestätigung vermerkt, Historie-Zeile vorhanden (F-8) |
| Entscheidung 1, Roadmap (M6, Wellenzeile, Drift-Log) | geprüft — M6 und Wellenzeile folgen der Entscheidung; Drift-Log führt eine Umplanung, keine Schließung; fehlende Kante in F-4 |
| slice-534, slice-536 bis slice-541 | geprüft — Wellen-Feld, Bezug, Festlegungen und Risiken nachgezogen; Ausgang „entfallen“ mit Anker; DoD-Lücken in F-5 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Geschlossene Menge der Spezifikation schließt eine neue Lastenheft-Zusage aus · Zusage
ohne Prüfform · Fail-closed ohne Ausweg · Abhängigkeit ohne Kante im Wellengraph · Bezug nachgezogen, Lieferpunkt nicht
· Randfall einer Zusage ohne Kriterium · Auslegung als Entscheidung des Auftraggebers geführt · Herkunftsvermerk im Text
der Spezifikation · Beispiel des Wie im Lastenheft

Die Klasse von F-1 trat schon mit Lastenheft 0.105.1 auf. Dieser Report verlangt deshalb ihre vollständige Abdeckung im
Gebiet dieses Diffs, keine Einzelkorrektur an `SPEC-300` Nr. 3 f) allein.

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2.

- **F-1** ist ein Widerspruch der Spezifikation zum Lastenheft.
- **F-2** ist eine Zusage des Lastenhefts ohne Prüfform.

Beide blockieren nach der Regel für Spec-Dokumente (seit slice-382). F-2 betrifft das Lastenheft und braucht deshalb
einen Nachtrag zum angenommenen Antrag mit eigenem Lastenheft-Commit nach MR-006.

**Nicht blockierend, aber zu entscheiden:**

- **F-3** fragt nach dem Ausweg bei nicht prüfbarer Angabe. Das ist eine Entscheidung zum Lastenheft und geht über den
  Architect an den Operator; bis dahin führt slice-534 sie als Risiko.
- **F-4** geht an den Planner.

F-5 bis F-9 gehen an den Verfasser bzw. an die Slices beim Start.

**Übergabe:** Findings an den Verfasser der Änderung; F-3 über den Architect an den Operator. Der Report ersetzt keine
Verifikation.
