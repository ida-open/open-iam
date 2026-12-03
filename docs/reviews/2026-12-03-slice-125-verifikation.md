# Verifikations-Report: slice-125 — 2026-12-03

**Rolle:** Verifier (Modul 11). Frage: Bauen wir es richtig, gegen Plan und DoD. Kein zweites Review, keine Validierung.

**Vorbehalt:** Verifier einer anderen Maschine als der Bauer (Bauer open-iam-w2, Verifier open-iam-w3, frischer
Kontext). Kein Beleg des Bauers und kein Urteil des Reviews ist ungeprüft übernommen: Die Korrekturen zu F-1 bis F-15
sind an der Stelle der Spezifikation geöffnet, nicht aus dem Plan übernommen.

**Stand:** Commit `1f26121a` auf `origin/main` (Arbeitsbaum `../open-iam-ver125`, detached, nach dem Lauf entfernt).
**Modell:** claude-sonnet-5-5.

**Gegenstand:** Plan `docs/plan/planning/in-progress/slice-125-eigentumsnachweis-bei-vorhandenem-account.md`; Review
`docs/reviews/2026-12-03-slice-125.md`; Commits `df48e231`, `330b2c1c`, `ce12e332`, `3c5e1ef2`, `4ad15de1`,
`6da7ddd4` (alle auf `origin/main`, `git merge-base --is-ancestor` je Treffer). Der Diff enthält keinen Code.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 4 | 4 | 3 |

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` im Arbeitsbaum (Symlink `.harness/state`) | Exit 0, 1164 Dateien, 0 Befunde |
| `grep -oE "^\| (THR\|SEC\|E2E\|PERS-CT\|PSEUDO-E2E)-[0-9]+ " spec/specification.md \| sort \| uniq -d` | leer |
| Zellenzahl `THR-085` 7, `THR-086` 7, `SEC-103` 5 (Nachbarn `THR-083` 7, `SEC-102` 5) | Form der Nachbarn |
| Suche ADR, Slice, Welle, Commit-Hash in den hinzugefügten Zeilen von `330b2c1c` und `3c5e1ef2` unter `spec/` | kein Treffer |
| `git diff` der Slice-Commits auf `spec/lastenheft.md`, `spec/architecture.md` | ohne Änderung durch slice-125 |
| `make gates`, drei Durchstiche | nicht gefahren: Der Slice ändert nur Markdown unter `docs/` und `spec/` (Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nicht verlangt); die DoD-Zeile `make gates` ist offen |

## DoD, Zeile für Zeile

1. **(1) Schutz nach der Festlegung — nicht bestätigt, Haken offen: richtig.** Die Festlegung steht in der
   Spezifikation (`SPEC-365` Nr. 3 d), `SPEC-253` Nr. 10 c), `SPEC-450` Nr. 2 g), `SPEC-451` Nr. 4); „gebaut ist sie“
   und die Mutationen gibt es nicht (kein Code im Diff). Die Zeile sagt nichts zu, was „Benannt statt gebaut“
   (`permissions`) oder „Ausdrücklich NICHT“ ausschließt. Hinweis V-2: „Weglassen von `everManaged`“ färbt mit dem
   Aufbau von `SEC-103` (f) keinen Fall rot.
2. **(2) Grenzen und Leser (`SEC-103` (b) bis (g)) — nicht bestätigt, Haken offen: richtig.** Die Fälle liegen als
   Pflichtfall in der Spezifikation, kein Test läuft. Hinweis V-2 zum Aufbau von (f).
3. **(3) Bedrohungsregister — bestätigt, Haken gesetzt.** `THR-085` (7 Zellen) und `SEC-103` (5 Zellen) stehen in
   `spec/specification.md` (Zeilen 9911 bzw. 7902), keine Dublette, `make docs-check-host` Exit 0 (eigener Lauf); der
   Plan-Kopf nennt `THR-085` und `SEC-103`, der Kopf der Sicherheitsfälle in der Spezifikation `SEC-103`. Der Beleg
   gilt dem Register, nicht der Wirkung: „gemindert“ der zweiten Linie steht im Plan unter dem Vorbehalt „erst wenn die
   Fälle laufen“.
4. **`make gates` grün — nicht bestätigt, offen: richtig** (nicht gefahren, Auftrag).
5. **Drei Durchstiche — nicht bestätigt, offen: richtig;** bei grünem Markdown-Diff nicht gefordert, solange kein Code
   folgt; mit dem Bau (Closure) fällig.
6. **Review durchgeführt — nicht bestätigt, offen: richtig.** Ein Report liegt vor (1 HIGH, 8 MEDIUM, 1 LOW, 3 INFO),
   prüft aber Plan und Spezifikation; Code gibt es noch nicht.
7. **Closure-Notiz — offen** (Plan §7 „offen bis zur Closure“).
8. **Jedes Risiko aus §6 trägt einen Ausgang — nicht bestätigt, offen: richtig.** Drei von fünf tragen ihn;
   `LF-125-1` ist „weiter offen“ ohne Artefakt (V-1).

**Abgleich mit „Benannt statt gebaut“ und „Ausdrücklich NICHT“:** Keine DoD-Zeile sagt zu, was dort steht
(`permissions`-Form, `lockShared`, `allowDelete`). Keine Zeile hängt an der Annahme einer Proposed-ADR: Der Plan nennt
allein [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (`Accepted`). Die Grenzen aus
`slice-114` (geänderter `external_id`, zweites Zielobjekt) sind als
`SEC-103` (b) und (f) Gegenstand der DoD, nicht zugesagt als bereits gebaut. Kein Befund an der DoD. Register-Klasse
`dod-sagt-ungebautes-zu`: kein Treffer.

## Befunde

### V-1. MEDIUM — `LF-125-1` hat weiterhin kein Artefakt (Review F-8 nicht behoben)

- `pfad`: Plan §6 · „weiter offen, Träger Operator-Entscheidung“
- `befund`: `grep -rn LF-125-1 --include=*.md` trifft allein Plan §6 und den Review-Bericht; Roadmap,
  Beobachtungs-Register
  und `open/` nennen sie nicht, obwohl die Schwester-Fragen (`LF-105-1`, Lesart-Fragen aus `slice-094`) eine Zeile mit
  Trigger in der Wellentabelle oder im Drift-Log tragen. Dass die Frage dem Operator gestellt ist, belegt das Repo
  nicht. Failure-Szenario: Die Closure schließt `slice-125`, der Plan wandert nach `done/`, und die Antwort „Speicher
  gehört dazu“ (Register „Nicht verhindert“, Risikoakzeptanz nach
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)) hat keinen Ort, an dem sie
  auf ihre Stelle
  trifft.
- `verifizierbar`: ja (`grep`).
- `klasse`: Pfeil ohne benennbares Artefakt

### V-2. MEDIUM — `SEC-103` (f) trennt `everManaged` nicht und nennt keine Werte (Review F-3, F-9 teilweise offen)

- `pfad`: `spec/specification.md` · „(f) Identität `I3` ohne Paar `everManaged`, ein `account` mit `externalId` `F`“
- `befund`: „Geltend“ verlangt unter anderem gleiche `externalId` wie das Paar. Trägt das Paar von `I3` keine Kennung
  (der Aufbau nennt keine), ist das `account` auch ohne die Bedingung `everManaged` nicht geltend; die Mutation
  „Weglassen
  von `everManaged`“ (DoD 1) lässt (f) grün. Zudem nennt (f) weder das Abgleichsmerkmal von `I3` noch den neuen Wert
  nach der Änderung durch `P2`: Trifft es `F`, folgt `SCOPE_VIOLATION` statt „das Ziel legt ein eigenes Zielobjekt
  an“. Aufbau von (a) (`P1`, `P2`, Typartefakt) ist dagegen herstellbar.
- `verifizierbar`: ja (Mutation auf dem Stand, sobald der Fall läuft).
- `klasse`: Bedingung ohne beobachtbare Folge im Pflichtfall; Aufbau ohne Werte

### V-3. MEDIUM — Maßstab von `ACCOUNT_REPLACED` bei legitimem Kennungswechsel offen

- `pfad`: `spec/specification.md` · „Ersetzt sie ein Objekt, erfasst die Transaktion `DRIFT_REPORTED` mit `finding`
  `ACCOUNT_REPLACED`“
- `befund`: `SPEC-451` Nr. 4 führt die Kennung des Paars mit jedem `VERIFIED` nach, das ein anderes Zielobjekt
  verifiziert, und `SPEC-450` Nr. 2 g) (2) sagt „die verifizierte Anlage ersetzt das `account`“. Ob „nicht geltend“
  gegen
  den Stand des Paars vor oder nach der Nachführung gemessen wird, steht nicht da: Nach der Nachführung ist jedes
  `account` des Anlegens nach einem Verschwinden „nicht gleich“ und meldet `ACCOUNT_REPLACED`, eine Manipulation
  meldet er vor der Nachführung. Die Gegenprobe (g) fährt allein ein unverändertes `account`; ein Fall mit legitimem
  Wechsel fehlt. Failure-Szenario: Fehlalarm im Audit bei jeder Neuanlage, oder bei der anderen Lesart eine stille
  Aktualisierung einer Kennung, die jemand untergeschoben hat.
- `verifizierbar`: nein
- `klasse`: Bedingung ohne eindeutigen Bezugsstand; Gegenprobe fehlt

### V-4. MEDIUM — Leser von Existenz und `state` des `account` außerhalb der genannten Liste

- `pfad`: `spec/specification.md` · „Verwaltete Konten: Beim Löschen einer Identität hindern die Relationen
  `account_of` nicht“ und „der Bestand verwalteter Konten der Identität je Ziel (die Objekte `account` der Identität“
- `befund`: `SPEC-365` Nr. 3 d) nennt als Leser der Kennung den Auftrag, `SPEC-450` Nr. 2 g), `SPEC-363` Nr. 3 und
  Nr. 7, Nr. 2 d) und `SPEC-364` Nr. 2 a). `SPEC-125` i) (1) liest `state = DISABLED` eines `account` als Bestätigung
  und `SPEC-225` Nr. 1 den Bestand der `account` als „verwaltetes Konto der Identität“; beide nennen „geltend“ nicht.
  Der allgemeine Satz „bleibt unbeachtet“ deckt sie dem Wortlaut nach, kein Fall von `SEC-103` fährt sie.
  Failure-Szenario
  (Bruch der ersten Linie, die `SEC-103` selbst als Prämisse nimmt): ein nicht geltendes `account` mit `state`
  `DISABLED` lässt das Löschen der Identität zu, obwohl das Konto im Ziel aktiv ist.
- `verifizierbar`: nein
- `klasse`: Neuer Satz erreicht nicht alle Leser derselben Eigenschaft (benannt statt geprüft)

### V-5. LOW — Plan §1 schreibt dem Lastenheft einen Satz zu, den k) nicht trägt

- `pfad`: Plan §1 · „sagt in `SPEC-365` Nr. 3 (Einleitung) wie im Lastenheft, dass die Übereinstimmung der Daten nie
  einer ist“
- `befund`: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k) nennt drei Nachweise und die Folgen ohne
  Nachweis; „Übereinstimmung … nie ein Nachweis“ steht
  in `spec/lastenheft.md` nicht (kein Treffer auf „Übereinstimmung“ im Absatz), allein in `SPEC-365` Nr. 3. Die
  Festlegung (`account` ist keiner der drei Nachweise; Kennung des Paars; `account_of`, `everManaged`) präzisiert k)
  und widerspricht ihm nicht; der Plan darf das als Lesart führen, nicht als Zitat des Lastenhefts. Lastenheft
  unberührt.
- `verifizierbar`: ja (`grep`).
- `klasse`: Behauptung über die Quelle ohne tragende Stelle

### V-6. LOW — Kopf „Berührte Spec-Stellen“ lässt `SPEC-365` Nr. 2 d) aus

- `pfad`: Plan Kopf · „`SPEC-363` Nr. 3 und Nr. 7 · `SPEC-364` Nr. 2 a) · `SPEC-123` g) — festgelegt (Architect)“
- `befund`: `3c5e1ef2` ändert Nr. 2 d) („für kein anderes Paar verwaltet (Kennung des Paars nach `SPEC-363` Nr. 7)“);
  §1 nennt sie als Leser, der Kopf nicht.
- `verifizierbar`: ja (Diff).
- `klasse`: Kopf des Plans gegen Diff

### V-7. LOW — Bedingung „im Mandanten des Paars“ ohne Fall

- `pfad`: `spec/specification.md` · „`account_of` im Mandanten des Paars auf die Identität des Paars zeigt“
- `befund`: (d) fährt `account_of` auf `I2` desselben Mandanten; ein `account_of` auf eine Identität eines anderen
  Mandanten färbt keinen Fall (Review F-3 nannte den Mandanten ausdrücklich). Die DoD nennt vier Bedingungen und
  führt den Mandanten nicht gesondert.
- `verifizierbar`: ja (Mutation).
- `klasse`: Bedingung ohne beobachtbare Folge im Pflichtfall

### V-8. LOW — `SPEC-363` Nr. 7: „die Identität eines `account` zählt immer als getroffen“ ohne „geltend“

- `pfad`: `spec/specification.md` · „die Identität eines `account` zählt immer als getroffen, auch wenn ihr Merkmal
  abweicht“
- `befund`: Ein nicht geltendes `account` mit `account_of` auf `I2` und der Kennung `F` lässt `I2` als getroffen zählen,
  `F` ist nicht `MANAGED` (so verlangt es `SEC-103` (b)), aber `AMBIGUOUS` oder `ASSIGNABLE` zu `I2` ist weder
  festgelegt noch im Orakel genannt. Der Satz „bleibt unbeachtet“ (`SPEC-365` Nr. 3 d)) legt „ohne Wirkung“ nahe.
- `verifizierbar`: nein
- `klasse`: Satz ohne Bezug zur neuen Bedingung

### V-9. INFO — `THR-086` ist nicht Gegenstand von slice-125; der Weg liegt in einer `Proposed`-ADR

- Die Zeile steht im Register (7 Zellen, „Nicht verhindert“, Pflichtfälle `BES-E2E-051`, `-052`); die hingenommene Folge
  samt Warum und Trigger steht in der ADR zu Quellen und Bestandsaufnahme (Status `Proposed`, Annahme beim Operator).
  Befristung (90 Tage) und Signatur nach
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) nennt keine der beiden
  Stellen; die Zeile des Registers nennt keinen
  Träger. Kein Befund an slice-125; an die Closure von `slice-094`.

### V-10. INFO — Anwenderdokumentation kennt `ACCOUNT_REPLACED` nicht

- `docs/user/ziele-und-quellen.md` führt die Werte von `finding` (u. a. `ACCOUNT_MISSING`); `ACCOUNT_REPLACED` fehlt.
  Solange nichts gebaut ist, richtig; mit dem Bau nachzuziehen (Plan §3 nennt die Datei nicht).

### V-11. INFO — Drift-Log nennt `SEC-103` (b) bis (e), die Wellentabelle (b) bis (g)

- Das Drift-Log ist ein Protokoll und wird nicht rückwirkend geändert; die Wellenzeile `wave-005-iam` trägt (b) bis (g).

## Review-Befunde F-1 bis F-15 einzeln

| F | Stufe | Urteil | Beleg |
|---|---|---|---|
| F-1 | HIGH | **behoben** | `SPEC-450` Nr. 2 g): „Lesen … zur Kennung seines Paars (`SPEC-365` Nr. 3 d))“; Fall (c) in `SEC-103` fährt `Z` und den Sperrauftrag („Schreibaufruf, nicht `VERIFIED` ohne Aufruf, kein `ACCOUNT_MISSING`“) |
| F-2 | MEDIUM | **behoben** | `SPEC-253` Nr. 10 c): Fundort über die stabile Kennung aus Ziel und Identität, „nicht über Attribute oder `account_of`“; Umfang der Neuschreibung, `account_of`, Paar `everManaged`; Fehlerfall `RECONCILING`, danach `RETRIES_EXHAUSTED` |
| F-3 | MEDIUM | **teilweise** | Fälle je Bedingung `externalId` (b), (c), `account_of` (d), `stableId` (e) getrennt; `everManaged` nicht trennbar (V-2), Mandant ohne Fall (V-7) |
| F-4 | MEDIUM | **behoben** (Rest V-4, V-8) | `SPEC-363` Nr. 3 („`externalId` des Paars jedes geltenden `account`“) und Nr. 7 (`stableId` eines Paars mit `everManaged`), `SPEC-365` Nr. 2 d), `SPEC-364` Nr. 2 a); Orakel (b) prüft `serviceExternalIds` und Einstufung |
| F-5 | MEDIUM | **behoben** | `ACCOUNT_REPLACED` in `SPEC-123` g) (Form, `accountRef`), im Orakel (b) bis (f) „genau ein `DRIFT_REPORTED`“; Fehlerfall in `SPEC-253` Nr. 10 c). Maßstab bei Kennungswechsel: V-3 |
| F-6 | MEDIUM | **als Grenze mit Träger geführt** | Zeilen `wave-003-persistenz` (Wächter, Fall (a) im Modul) und `wave-007-kompositionen` (Fall (a), Trigger Start der Welle) stehen; Plan §1 und §6 nennen die erste Linie „offen“. Das Register sagt sie als Festlegung; Wirkung erst mit dem Wächter |
| F-7 | MEDIUM | **behoben** | Der Satz „Schreibzugriff auf den Datenspeicher gehört nicht zu diesem Eintrag“ steht nicht mehr im Register; Plan §6: „führt den Umfang weder so noch so“ |
| F-8 | MEDIUM | **nicht behoben** | V-1 |
| F-9 | MEDIUM | **teilweise** | (a): `P1`, `P2`, Policy, Typartefakt genannt; (f) ohne Abgleichswerte (V-2) |
| F-10 | MEDIUM | **behoben** | Plan §3: Quelle ist das Paar, `OrderProcessor.kt`, `ProvisioningOrder.kt`, `schema/durchstich.sql` (`stable_id`), Ersetzen statt Mischen, KDoc-Absatz und Fälle entfallen |
| F-11 | LOW | **behoben im Plan**, Rest V-5 | Begriff „Kennung des Paars“ gegen „Kennzeichen“ (`ownershipMarker`) getrennt |
| F-12 | INFO | **behoben** | Satz in `THR-085` neu gefasst („ein `account` gilt nur bei …“) |
| F-13 | INFO | **behoben** | `wave-007-kompositionen` trägt (a) bis (g) |
| F-14 | INFO | **behoben** | `SPEC-365` Nr. 3 d): Paar mit `everManaged` ohne Kennung führt keine; Plan: Bestand gibt es nicht |
| F-15 | INFO | **behoben** | Kopf: „`wave-005-iam` (die Roadmap führt ihn dort als Träger …)“ |

## Ausgang je Bedrohung (Modul 4 §Bedrohung, Grenze, Ausgang)

- **`THR-085`, zweite Linie:** Ausgang „gemindert“ ist gegen die Regel (Spezifikation plus Fall) im Aufbau zu 6 von 7
  Fällen herstellbar und im Indikativ (AGENTS.md §3.7); (f) hat die Lücken aus V-2. Die Wirkung hängt am Bau
  (DoD 1 und 2, offen) — richtig als Zusage im Plan geführt, nicht abgehakt.
- **`THR-085`, erste Linie:** „offen“ mit Träger in der Roadmap (`wave-003-persistenz`, `wave-007-kompositionen`),
  Trigger
  Start der Welle. Das Register trägt für `Hoch` keinen Satz „Nicht verhindert“ und keinen Weg nach
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
  (90 Tage, Signatur, Release-Gate); der Weg hängt an der Antwort zu `LF-125-1` (V-1) — der Plan benennt die Antwort
  „ja“ als `Proposed`-ADR mit Annahme durch den Operator.
- **`THR-086`:** nicht Gegenstand des Slice, siehe V-9.
- **Rest von F-14 aus slice-114** („offen, Träger slice-125“): hat jetzt einen Ausgang (Plan §1, §6; Roadmap). slice-114
  liegt in `done/` und verweist auf `slice-125`; keine Änderung dort nötig.

## Spec-Straten

- Keine ADR, kein Slice, keine Welle, kein Commit-Hash in den hinzugefügten Zeilen unter `spec/`, auch nicht in den
  Historie-Zeilen (zweizellig, mit Datum). `spec/lastenheft.md` und `spec/architecture.md` ändert slice-125 nicht.
- Konsistenz `SPEC-365` Nr. 3 d) / `SPEC-450` Nr. 2 g) / `SPEC-253` Nr. 10 c) / `SPEC-451` Nr. 4 / `SPEC-123` g):
  Kennung des
  Paars als Quelle, „geltend“ mit denselben vier Bedingungen, `everManaged` in der Transaktion der Neuschreibung,
  `ACCOUNT_REPLACED` in derselben Transaktion — untereinander stimmig; offen bleibt V-3.
- `MANAGED_TYPE_WRITE_REJECTED` steht in `SPEC-253` Nr. 10 d), in den Fehlertabellen der Ports (Zeilen 805 bis 808, 835,
  4470, 4647). `ACCOUNT_REPLACED` ist ein Wert von `finding` (`SPEC-123` g)), kein Fehlercode; es gibt keine Tabelle,
  die ihn zusätzlich führen müsste.

## Geprüft, ohne Befund

| Bereich | Ergebnis |
|---|---|
| Commit-Messages der slice-125-Commits | LH-Kennung vorhanden, keine `SPEC-`/`ARC-`-Kennung im Betreff (Stichprobe der sechs) |
| Reine Moves (`bae30017`, `877d9b4b`, `6f05bde5`) | Move und Inhalt getrennt |
| Roadmap-Zeilen (`wave-003`, `wave-005`, `wave-007`, Drift-Log) | stehen, verlinken (`slice-125` verlinkt in `wave-005`), `make docs-check-host` grün |
| Durchstich-Pflicht | Diff ohne Datei außerhalb von Markdown/`docs/`/`spec/`: nicht ausgelöst |
| Kennungen (Dubletten, Zellenzahl) | `uniq -d` leer; 7/7/5 Zellen |
| Accepted-ADRs | keine berührt |
| Suche nach einer Proposed-ADR, an der eine DoD-Zeile hängt | keine (allein `LF-125-1` im Plan, kein DoD-Punkt) |
| Suche nach restlichen Lesern „`externalId` des `account`“ in Spezifikation und Sicht | nur `SPEC-365` Nr. 3 d) (Regel) und `SEC-103`; weitere Leser: V-4 |

## Offen für die Closure

DoD 1, 2, 4, 5, 6, 7, 8: Code, Fälle mit Mutationen, `make gates`, drei Durchstiche am verifizierten Stand,
Closure-Notiz. V-1 bis V-4 vor dem Bau klären (Planner bzw. Architect); V-5 bis V-8 sind Wortlaut.

## Summary

0 HIGH, 4 MEDIUM, 4 LOW, 3 INFO. Keine DoD-Zeile ist falsch abgehakt (allein (3), belegt); keine sagt Ungebautes zu.
Von den 15 Review-Befunden sind 10 behoben, 1 als Grenze mit Träger geführt, 2 teilweise (F-3, F-9), 1 nicht (F-8),
ein INFO-Rest (F-11) im Plan behoben.
