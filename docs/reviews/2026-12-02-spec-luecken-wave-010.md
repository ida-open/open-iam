# Review-Report: Spec-Lücken des ersten Durchstichs in der Spezifikation — 2026-12-02

**Review-Art:** Spec-Review einer Spec-Änderung nach [MR-005](../../harness/conventions/MR-005-spec-review.md)
(`.harness/skills/reviewer.md` §Spec-Review), angewandt auf einen Diff statt eines Gebiets. Geprüft gegen die
Spezifikation selbst, das Lastenheft, die Sicht und die Hard Rules in `AGENTS.md` §3; nicht gegen eine DoD und nicht
gegen den Code.

**Gegenstand:** Commit `cb50d6b` (Änderung an `spec/specification.md`, geschrieben von w1):
[`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 2,
`SPEC-441` Nr. 3 e) und Nr. 7, `SPEC-123` Manipulationserkennung a) (1) bis (4), `SPEC-249`, `SPEC-401` Nr. 3 a),
`SPEC-119` Nr. 3, `SPEC-314` Nr. 4 b), `SPEC-348` Nr. 11, eine Historie-Zeile. Geprüft im Arbeitsbaum
`open-iam-review-spec-luecken`, losgelöst auf `cb50d6b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-02 · Rechner
open-iam-w3.

**Vorbehalt:** Ob der Code den neuen Stellen schon folgt, ist nicht Gegenstand. Die Begründungen der Commit-Message
sind nicht übernommen, sondern gegen die Spezifikation neu gelesen.

**Eingangs-Kontext:**

- `git show cb50d6b`; `spec/specification.md` auf `cb50d6b`:
  [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) ganz, `SPEC-027`, `SPEC-460` Nr. 3,
  `SPEC-461` Nr. 2, `SPEC-465` Nr. 1 und Nr. 4, `SPEC-386` Nr. 8 e), `SPEC-026`, `SPEC-125` b) und i), `SPEC-440`
  Nr. 2 f) und h), `SPEC-123` ganz, `SPEC-222` Nr. 1 bis Nr. 5, `SPEC-352` Nr. 1, `SPEC-463` Nr. 1 bis Nr. 4,
  `SPEC-268`, `SPEC-249`, `SPEC-309` Nr. 1 bis Nr. 6, `SPEC-315`, `SPEC-314` Nr. 4, `SPEC-382` Nr. 5 f), `SPEC-348`
  Nr. 11, `SPEC-401` Nr. 3, `SPEC-462` Nr. 4, `SPEC-441` Nr. 3, `SPEC-486` Nr. 1, `SPEC-279` Nr. 2, Historie
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
- `spec/architecture.md`: `ARC-005`, `ARC-007`, `ARC-043`, `ARC-098`, Datenfluss-Sicht
- [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) (schärft
  [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation))
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

F-1 HIGH | quelle: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) c),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
Reviewer-Skill §Spec-Review, Vollständige Zuordnung | verifizierbar: nein
klasse: Hash-Inhalt über eine unvollständige Feldliste bestimmt

- Pfad: `spec/specification.md` · „das JSON-Objekt aus jedem Feld von `AuditEvent` außer `eventHash`“ und „Außerhalb
  dieses Objekts geht nichts in den Hash ein“ (`SPEC-123`, Manipulationserkennung a) (1)).
- Befund: (1) bestimmt den gehashten Inhalt über die Feldliste von `AuditEvent`. Drei Ereignisse tragen Inhalte, für die
  diese Liste kein Feld führt: `AUDIT_RETENTION` (Anzahl, Zeitbereich, Hash des letzten entfernten Ereignisses,
  `SPEC-123` „Append-only und Aufbewahrung“ c)), `AUDIT_CHAIN_REMOVED` (dasselbe, ebenda e)) und `AUDIT_RESTORE`
  (`restoreId`, Grenzen der Lücke, `headAuditId`, `SPEC-222` Nr. 5 (c)). Nach (1) gehen diese Werte nicht in
  `eventHash` ein; nach dem Wortlaut der drei Stellen gehören sie zum Ereignis. Die Lücke der Feldliste bestand vorher,
  der Diff macht sie zur Regel des Hashs.
- Szenario: Eine Umsetzung legt die Werte in einem eigenen Feld neben dem `AuditEvent` ab und hasht nach (1). Wer
  Schreibzugriff auf den Speicher hat, ändert in einem `AUDIT_RETENTION` vor dem jüngsten Prüfpunkt die Zahl der
  entfernten Ereignisse; die Prüfung meldet kein `HASH_MISMATCH`. Die Zusage, eine Manipulation vor der letzten
  Absicherung zu melden, fällt für diese Inhalte still aus. Eine zweite Umsetzung, die sie mit hasht, folgt den drei
  Stellen und widerspricht (1).

F-2 HIGH | quelle: `AGENTS.md` §3.4, Reviewer-Skill HIGH „Decken-Regel verletzt“ (umschriebene Nennung) |
verifizierbar: nein — das Doku-Gate fängt nur die Kennungsformen
klasse: Anlass aus der Planungsschicht in der Historie der Spezifikation

- Pfad: `spec/specification.md` · „Abweichungen des ersten Durchstichs entschieden“ (Historie, Zeile vom 2026-12-02).
- Befund: Die Zeile nennt als Anlass den ersten Durchstich, also die Welle bzw. ihre Slices, umschrieben statt mit
  Kennung. Die Spezifikation steht im Rang über ADR und Slice; ihre Historie sagt, was gilt, nicht, wer es bemerkt hat.
  Die übrigen Zeilen des Tages nennen nur den Gegenstand.
- Szenario: Nach der Archivierung der Welle verweist eine unveränderliche Zeile der Spezifikation auf ein Ereignis der
  Zeitschicht, das kein Spec-Dokument erklärt. Ein Leser kann nicht entscheiden, ob „entschieden“ eine Festlegung oder
  eine nachgezogene Umsetzung beschreibt; die Herkunft gehört an die Closure-Seite.

F-3 MEDIUM | quelle: `SPEC-463` Nr. 1 a), `SPEC-123` Manipulationserkennung a) (3), Reviewer-Skill §Spec-Review,
Prüffrage 1 und Vollständige Zuordnung | verifizierbar: nein
klasse: Wertform des kanonischen Inhalts widersprüchlich und unvollständig

- Pfad: `spec/specification.md` · „Versionen als ganze JSON-Zahl, Kennzeichen als JSON-Wahrheitswert, Kennungen und
  Codes als Zeichenkette“ (`SPEC-123`, Manipulationserkennung a) (3)).
- Befund: `rulePackageVersion` im `AuditEvent`, `evaluations[].rulePackageVersion` und `ruleApproval.version` sind
  Paketversionen, nach `SPEC-463` Nr. 1 a) Zeichenketten aus `[A-Za-z0-9._-]{1,64}`, etwa `1.2.0`; als ganze JSON-Zahl
  sind sie nicht darstellbar. Ohne Form bleiben Zahlen, die keine Version sind (`maxAssignmentDays` in
  `governance.before`/`after`, `drift.count`, `sourceRun.counts`), die Schreibweise einer UUID und die Behandlung von
  Zeitpunkten mit Mikrosekunden gegen die Millisekunden von `SPEC-268`. Der Verweis „wie SPEC-463 Nr. 3“ trägt die dort
  gegebene Gleichheit mit `jq -cjS` nicht mit, weil sie unter `SPEC-463` Nr. 2 gilt (keine JSON-Zahl).
- Szenario: Eine Umsetzung liest (3) wörtlich und scheitert bei jedem Zurückschreiben aus einem Paket `1.2.0` am
  Bilden des Inhalts; da das Anfügen der letzte Schritt der Transaktion ist, scheitert die Mutation. Eine andere
  schreibt die Version als Zeichenkette. Eine Prüfoperation der einen meldet für Ereignisse der anderen
  `HASH_MISMATCH`, ebenso nach einem Wechsel der Rundung von Zeitpunkten.

F-4 LOW | quelle: [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
Reviewer-Skill §Spec-Review, Prüffrage 1 | verifizierbar: nein
klasse: Einleitung und Regel desselben Abschnitts nennen verschiedene Auslöser

- Pfad: `spec/specification.md` · „je eine Aufgabe für jedes Objekt, dessen Regeln über einen Pfad das geänderte
  Objekt bzw. die geänderte Relation lesen“ (Einleitung des Abschnitts
  [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation)) gegen „Ein Pfad zählt, wenn Y angelegt wird
  oder die Änderung ein Attribut ändert, das die Regel über diesen Pfad an Y liest“ (Nr. 2).
- Befund: Nr. 2 verengt jetzt auch Pfade mit Relationsschritt auf geänderte gelesene Attribute; die Einleitung lässt
  jede Änderung eines gelesenen Objekts auslösen. Das Ergebnis der Neuberechnung hängt davon nicht ab (siehe
  Prüfpunkt 1), wohl aber die Zahl der Aufgaben, die E2E-002 je Ursache zählt.

F-5 LOW | quelle: `SPEC-123` Manipulationserkennung a) (1) | verifizierbar: nein
klasse: Hashverfahren nennt previousHash neben statt in dem Inhalt

- Pfad: `spec/specification.md` · „SHA-256 (FIPS 180-4) über den kanonischen Inhalt eines Ereignisses und
  `previousHash`“ (`SPEC-249`).
- Befund: Nach (1) steht `previousHash` im kanonischen Objekt, und außerhalb geht nichts ein. Die Zeile `SPEC-249`
  liest sich weiter als Verkettung von Inhalt und `previousHash`; der neue Rückverweis auf (1) entscheidet es, der
  Wortlaut nicht.

F-6 LOW | quelle: `SPEC-486` Nr. 1 a), Reviewer-Skill §Spec-Review, Prüffrage 4 | verifizierbar: nein
klasse: Ordnung einer Liste ohne Vergleichsregel

- Pfad: `spec/specification.md` · „aufsteigend nach `tenantId`“ (`SPEC-441` Nr. 3 e)).
- Befund: Welche Ordnung gilt, sagt e) nicht; an anderen Stellen nennt die Spezifikation die Bytefolge (`SPEC-460`
  Nr. 3 c)). Ein Adapter auf einer Datenbank mit sprachabhängiger Kollation ordnet `a-x` und `B` anders als einer nach
  Bytes; `SPEC-486` Nr. 1 a) übernimmt die Reihenfolge für die Läufe über alle Mandanten.

F-7 LOW | quelle: `SPEC-279` Nr. 2 b), Reviewer-Skill §Spec-Review, Vollständige Zuordnung | verifizierbar: nein
klasse: Zuordnungstabelle nicht nachgezogen

- Pfad: `spec/specification.md` · „Ein Worker in `open-iam-provisioning` (Paket `adapter.driving`, SPEC-279 Nr. 2 b))“
  (`SPEC-119` Nr. 3).
- Befund: Die Zeile `open-iam-provisioning` in `SPEC-279` Nr. 2 b) nennt als zweite Rolle „Fristen, Bestand,
  Neuableitung (SPEC-363)“, den Auftrags-Worker nicht; in der Sicht nennt ihn keine `ARC-*` außer dem allgemeinen
  `ARC-007` (`ARC-098` zählt Zuordnung, Quellen und Bestandsaufnahme). Das Gate betrifft das nicht, weil das Modul
  schon in der Tabelle steht.

F-8 INFO | quelle: [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
Reviewer-Skill §Spec-Review, Prüffrage 4 | verifizierbar: nein
klasse: Verengung eines Auslösers ohne Gegenfall

- Pfad: `spec/specification.md` · [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 2;
  Pflichtfall E2E-002 (`SPEC-085`).
- Befund: Kein Pflichtfall prüft, dass die Änderung eines nicht gelesenen Attributs am Ende eines Pfads mit
  Relationsschritt keine Aufgabe erzeugt. Die Festlegung ist nicht kritisch im Sinn der Prüffrage 4 (kein Recht, kein
  Audit, keine Preisgabe hängt daran); E2E-002 prüft nur den Fall mit gelesenem Attribut.

## Prüfpunkte des Auftrags

| Nr. | Frage | Ergebnis |
|---|---|---|
| 1 | Nr. 2 verengt den Auslöser bei Pfaden mit Relationsschritt; hält das [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)? | hält: [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) sagt Neuberechnung bei Änderung zu, der Happy Path ändert ein Quellfeld. Eine Regel liest am Pfadende allein über `attr` ein Attribut oder `$id` (`SPEC-460` Nr. 3, `SPEC-461` Nr. 2 b)); `$id` ändert sich nie, eine Änderung eines nicht gelesenen Attributs ändert kein Ergebnis. Anlegen bleibt Auslöser; Löschen am Pfadende verhindert Restrict, außer bei Relationen, die die Löschung mit `RelationChanged.v2` entfernt (`SPEC-125` b) und i), `SPEC-440` Nr. 2 f)). Mit Messaging-Adapter kennt der Consumer die geänderten Attribute aus den offenen Einträgen (`SPEC-386` Nr. 8 e)), nicht aus `ObjectChanged.v2`; das galt schon für Pfade ohne Relationsschritt. Keine Erweiterung, keine Verengung einer Zusage; [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) entscheidet „jedem passenden Pfad“ und widerspricht nicht. Wortlaut der Einleitung F-4, Gegenfall F-8 |
| 2 | Form des Hashs gegen `SPEC-222` und `SPEC-463` Nr. 3 | gegen `SPEC-222` Nr. 4 kein Widerspruch: (4) und `SPEC-441` Nr. 7 lassen den Inhalt aus dem gespeicherten Ereignis neu bilden, `HASH_MISMATCH` bleibt definiert, Prüfpunkte decken Anker und Lücke unabhängig. Gegen `SPEC-463` Nr. 1 a) Widerspruch bei Paketversionen, Gleichheit mit `jq` trägt nicht (F-3); Feldliste unvollständig (F-1); Wortlaut `SPEC-249` (F-5) |
| 3 | Wertemenge von `transition` bei `ROLE_ASSIGNMENT_CHANGE` | vollständig und widerspruchsfrei: `SPEC-309` Nr. 2 kennt Anlage (`SCHEDULED` oder `ACTIVE`), `SCHEDULED → ACTIVE`, `SCHEDULED`/`ACTIVE → ENDED` und die Verlängerung, die nur `validTo` ersetzt (`SPEC-315` Nr. 3 c)); eine beendete Zuweisung wird nicht verlängert, sondern neu angelegt. Ein Verkürzen von `validTo` gibt es nicht; „verkürzen“ in `SPEC-386` Nr. 7 b) meint die Wirkung auf Rechte. Deckt sich mit der Spalte „Erfasst“ in `SPEC-314` Nr. 4 und dem abgewiesenen `CREATE` in a) |
| 4 | Straten und Historie | Historie-Zeile vorhanden; keine ADR, kein Slice, keine Kennung einer Welle im Diff, aber der Anlass umschrieben (F-2) |
| 5 | Widersprüche, neue Defaults (`SPEC-127` Nr. 1), Fehler-Codes mit Ort | F-1, F-3 bis F-7; kein neuer Default, kein neuer Fehler-Code |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `SPEC-401` Nr. 3 a): `decisionId` aus den `results` gegen `SPEC-462` Nr. 4 (zuletzt ausgeführtes `EVALUATE_RULE`) und `SPEC-309` Nr. 4 (ohne eine die `commandId`); optional im Kontext wie in `origin` | geprüft, ohne Befund |
| `SPEC-348` Nr. 11: `actor` ohne `causes` gegen `AuditEvent.actor { issuer, principalId }` (`SPEC-123`) und die Fälle der Verarbeitung nach `SPEC-382` Nr. 5 f); kein Konflikt mit den Akteuren der Zeitsteuerung (`SPEC-314` Nr. 4, `SPEC-315` Nr. 5) | geprüft, ohne Befund |
| `SPEC-441` Nr. 7: verlustfreie Rückgabe gegen `SPEC-123` a) (4) und `SPEC-222` Nr. 4; „Den Hash berechnet nie der Adapter“ bleibt | geprüft, ohne Befund |
| `SPEC-441` Nr. 3 e): Signatur `list(tx, state?)` vorhanden, `SPEC-486` Nr. 1 a) lässt `DELETED` selbst aus, Verweis kommt an | geprüft, ohne Befund (Ordnung F-6) |
| `SPEC-119` Nr. 3: Ort gegen `SPEC-279` Nr. 2 a) und b) und das Muster der übrigen Worker (`SPEC-315` Nr. 5, `ARC-081`, `ARC-098`) | geprüft, ohne Befund (Tabelle F-7) |
| Anforderung am falschen Ort: keine neue Zusage gegenüber dem Lastenheft; alle Stellen präzisieren [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | geprüft, ohne Befund |
| Kennungen und Verweise des Diffs (`SPEC-440` Nr. 2 f), `SPEC-125` b), `SPEC-486` Nr. 1 a), `SPEC-462` Nr. 4, `SPEC-309` Nr. 4, `SPEC-279` Nr. 2 b), `SPEC-121` Nr. 1, `SPEC-268`, `SPEC-463` Nr. 3) kommen an | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Hash-Inhalt über eine unvollständige Feldliste bestimmt · Anlass aus der
Planungsschicht in der Historie der Spezifikation · Wertform des kanonischen Inhalts widersprüchlich und unvollständig ·
Einleitung und Regel desselben Abschnitts nennen verschiedene Auslöser · Hashverfahren nennt previousHash neben statt in
dem Inhalt · Ordnung einer Liste ohne Vergleichsregel · Zuordnungstabelle nicht nachgezogen · Verengung eines
Auslösers ohne Gegenfall

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2 (HIGH). F-3 blockiert nach der Vorlage typischerweise mit; nach der
Operator-Vorgabe (Framework vor Gates, keine dritte Runde) entscheidet der Auftraggeber, ob F-3 mit F-1 behoben wird,
weil beide dieselbe Stelle (`SPEC-123` a) (1) bis (3)) betreffen.

**Übergabe:** Findings an den Autor der Spec-Änderung (w1) über den Auftraggeber. Dieser Report ist Lauf-Beleg und
ersetzt keine Verifikation.
