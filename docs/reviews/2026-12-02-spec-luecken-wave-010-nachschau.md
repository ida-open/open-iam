# Review-Report: Nachschau 926f20a zu den Spec-Lücken des ersten Durchstichs — 2026-12-02

**Review-Art:** Nachschau eines Spec-Reviews nach [MR-005](../../harness/conventions/MR-005-spec-review.md)
(`.harness/skills/reviewer.md` §Spec-Review, Budget und Ende Nr. 4): geprüft werden allein die behobenen Findings
F-1 bis F-6 aus [2026-12-02-spec-luecken-wave-010.md](2026-12-02-spec-luecken-wave-010.md) und ob ihre Korrektur eine
neue Lücke öffnet. F-7 ist nicht Gegenstand.

**Gegenstand:** Commit `926f20a` (Änderung an `spec/specification.md`, geschrieben von w1), geprüft im Arbeitsbaum
`open-iam-review-spec-luecken`, losgelöst auf `origin/main` (`926f20a`).

**Skill:** `.harness/skills/reviewer.md` @ Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-02 · Rechner
open-iam-w3.

**Form:** Eigener Bericht statt eines angehängten Abschnitts, weil der Skill für die Nachschau einen eigenen Bericht
und für Folgeläufe eine neue Datei verlangt; der erste Report bleibt unverändert.

**Eingangs-Kontext:** `git show 926f20a`; `spec/specification.md` auf `926f20a`: `SPEC-123` ganz, `SPEC-222` Nr. 2
und Nr. 5, `SPEC-463` Nr. 1 bis Nr. 3, `SPEC-249`, `SPEC-268`, `SPEC-408` Nr. 9, `SPEC-366` Nr. 3 b), `SPEC-403`,
`SPEC-301` Nr. 5, [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation), `SPEC-441` Nr. 3 e),
Historie;
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) c);
`AGENTS.md` §3.4.

---

## Stand der Findings

| ID | Stand | Beleg |
|---|---|---|
| F-1 | offen (HIGH) | `chainMaintenance` schließt `AUDIT_RETENTION`, `AUDIT_CHAIN_REMOVED` und `AUDIT_RESTORE`. Der neue Satz in (1) „Jeder Inhalt, den ein Abschnitt einem Ereignis zuschreibt, steht in einem dieser Felder“ hält für die übrigen Ereignisse nicht: siehe N-1 |
| F-2 | geschlossen | Historie-Zeile nennt nur den Gegenstand; die neue Zeile ebenso |
| F-3 | geschlossen | (3) nennt Paketversionen als Zeichenkette mit Verweis auf `SPEC-463` Nr. 1 a), Zahlen nach RFC 8785, UUID klein in 8-4-4-4-12, Zeitpunkte auf Millisekunden abgeschnitten; der Verweis „wie SPEC-463 Nr. 3“ ist entfallen |
| F-4 | geschlossen | Einleitung von [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) nennt „ein geändertes Attribut des Objekts“ mit Verweis auf Nr. 2 |
| F-5 | geschlossen | `SPEC-249`: „über den kanonischen Inhalt eines Ereignisses, der `previousHash` einschließt“ |
| F-6 | geschlossen | `SPEC-441` Nr. 3 e): „aufsteigend nach der Bytefolge von `tenantId` in UTF-8“ |

## Neue Findings

N-1 HIGH | quelle: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) c), Reviewer-Skill
§Spec-Review, Vollständige Zuordnung | verifizierbar: nein
klasse: Hash-Inhalt über eine unvollständige Feldliste bestimmt

- Pfad: `spec/specification.md` · „Jeder Inhalt, den ein Abschnitt einem Ereignis zuschreibt, steht in einem dieser
  Felder“ (`SPEC-123`, Manipulationserkennung a) (1)).
- Befund: `AuditEvent` führt kein Feld `targetChange`, das `MAPPING_CHANGE` und `TARGET_SETTING_CHANGE` nach
  `SPEC-408` Nr. 9 und `SPEC-366` Nr. 3 b) tragen (`transition`, `state`, `releasedFields[]`).
  Ebenso ohne Feld sind `attributeId` von `CALCULATION_CONFIRMATION` („mit `attributeId` und Regelstand“,
  `SPEC-403`) und das `DESTROYED` von `PSEUDONYM_KEY_CHANGE` (`SPEC-301` Nr. 5), das kein Wert von `outcome`
  ist. Die Lücken bestanden vorher; der neue Satz behauptet die Vollständigkeit, die Feldliste trägt sie nicht.
- Szenario: Eine Umsetzung legt `targetChange` neben dem `AuditEvent` ab. Wer Schreibzugriff auf den Speicher hat,
  ändert vor dem jüngsten Prüfpunkt die freigeschalteten Felder einer Abbildung im Audit; die Prüfung meldet kein
  `HASH_MISMATCH`. Das ist F-1 an anderen Ereignissen.

N-2 LOW | quelle: `SPEC-123` Manipulationserkennung a) (2) und (3), Reviewer-Skill §Spec-Review, Vollständige
Zuordnung | verifizierbar: nein
klasse: Form eines neuen Audit-Felds ohne Optionalität und Wertform

- Pfad: `spec/specification.md` · „`transferred` und `removed` je mit `count`, `from` und `to`, dazu
  `lastRemovedHash`“ (`SPEC-123` a)).
- Befund: `chainMaintenance` steht als Aufzählung, nicht als Struktur mit `?`. Offen ist, ob `from`, `to` und
  `lastRemovedHash` bei einem Lauf ohne entfernte Ereignisse fehlen, was nach (2) den Hash bestimmt. `lastRemovedHash`
  nennt (3) nicht unter den 64 Hexziffern, er fällt unter „wie gespeichert“. Innerhalb einer Umsetzung bleibt der Hash
  stabil, weil die Prüfoperation aus dem gespeicherten Ereignis neu bildet.

## Negativbefunde der Nachschau

| Bereich | Ergebnis |
|---|---|
| `chainMaintenance` gegen `SPEC-222` Nr. 2 c) und Nr. 5 (c), (d): `gap { fromSequence, toSequence, from, to }` gleicht dem Feld des Prüfpunkts, `restoreId` und `headAuditId` wie in Nr. 5 (c); die Prüfpunkte bleiben eigene, signierte Datensätze | geprüft, ohne Befund |
| `chainMaintenance` gegen `SPEC-463`: Zahlen stehen nach (3) als JSON-Zahl in der Form nach RFC 8785; der Inhalt fällt nicht unter die Einschränkungen von `SPEC-463` Nr. 2, kein Verweis auf deren `jq`-Gleichheit mehr; `count` und `sequence` bleiben unter 2^53 | geprüft, ohne Befund |
| `AUDIT_CHAIN_REMOVED` im Audit der Installation: `installationId` statt `tenantId` nach (1) und `SPEC-352` Nr. 1 | geprüft, ohne Befund |
| Decken-Regel im Diff samt Historie (`AGENTS.md` §3.4) | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 (N-1; F-1 damit offen) |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Hash-Inhalt über eine unvollständige Feldliste bestimmt · Form eines neuen Audit-Felds
ohne Optionalität und Wertform

## Verdikt

**Merge-blockierend:** ja — N-1. Nach der Regel der Nachschau wird nichts mehr korrigiert; ein offenes HIGH führt ein
Slice in `open/` (Reviewer-Skill §Spec-Review, Budget und Ende Nr. 4). Das entscheidet der Auftraggeber.
