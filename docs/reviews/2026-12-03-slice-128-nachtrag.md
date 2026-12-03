# Review-Report: slice-128, Nachtrag zum Lastenheft 0.94.0 nach der Nacharbeit — 2026-12-03

**Review-Art:** Code-Review ohne Code: Diff des Lastenhefts gegen Plan, Entscheidung des Operators (C ja; D1 und D-c;
E-a) und Hard Rules. Die DoD ist nicht geprüft; das ist die Frage der Verifikation.

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8). Der Text nach der Nacharbeit ist selbst gelesen, nicht aus
[Review](2026-12-03-slice-128.md), [Zweitlesen](2026-12-03-slice-128-lastenheft-zweitlesen.md) oder
[Verifikation](2026-12-03-slice-128-verifikation.md) übernommen; deren Findings gelten Ständen, die der Zweig nicht mehr
trägt (Verifikation MEDIUM-3). Gefahren: `git diff main...slice-128 -- spec/lastenheft.md` (37 Zeilen hinzu, 25
entfernt), `.harness/state/bin/d-check` (1195 Dateien, 0 Befunde), Zeilenlänge der hinzugefügten Zeilen, Suche nach
Kennungen außerhalb der Straten im hinzugefügten Text, `grep` nach „Merkmal“, „Rücknahme“, „Rückkehr“, „Restore“ im
Lastenheft und in der Spezifikation. Nicht gefahren: `make gates` (kein Code im Diff).

**Gegenstand:** Zweig `slice-128` auf `73fa9a88`; Lastenheft-Commits `e43aab9d`, `a8a1abf2`, `1b22fc54` (der Text, den
der Diff gegen `main` zeigt, ist der Stand von `1b22fc54`; `9698aa4b` liegt nach dem Rebase nicht mehr auf dem Zweig),
Plan und Roadmap `73fa9a88`. Der Zweig trägt 29 Commits vor `main`; ins Lastenheft schreiben nur die drei genannten.

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:**
[Plan](../plan/planning/in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md)
(§1, §4, §6), [Roadmap](../plan/planning/in-progress/roadmap.md) (`LF-128-1`, `LF-128-2`),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Glossar, Historie; zum Abgleich
[SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d) und Nr. 7,
[SPEC-492](../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter); `AGENTS.md` §3.

## Zusammenfassung

| Stufe | Zahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 5 |

## Antwort auf `LF-128-2` (Absturz-Satz, Frage des Auftrags)

Der Satz „…ein Absturz des Prozesses während der Initialisierung ausgenommen: Dann besteht das beim Restore angelegte
Merkmal des Messaging-Brokers bis zur Rückkehr zur Zustellung im Prozess“ ist

- **nicht lesbar ohne die Spezifikation** (MEDIUM-1): „Merkmal“ und „beim Restore angelegt“ führt das Lastenheft
  nirgends
  ein, und die Wirkung des Merkmals (die Installation gilt als nutzend) steht nicht im Satz;
- **formal widerspruchsfrei** zu „abgebrochene Initialisierung ändert daran nichts“ (als Ausnahme gefasst) und zu
  „Rückkehr … nicht zugesagt“ (die Rückkehr ist dort die Bedingung eines Endes, keine Zusage, dass sie eintritt);
  ein Rest an Spannung steht in MEDIUM-2;
- **in der Zeit weiter als der freigegebene Vorschlag** („vor der Rücknahme“), im Inhalt nicht (MEDIUM-2).

## Findings

### MEDIUM-1 — Absturz-Satz in LH-FA-10 hängt an zwei Begriffen, die das Lastenheft nicht führt

- `kategorie`: MEDIUM
- `quelle`: [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen); Decken-Regel
  und
  Prüffrage 1 und 3 des Spec-Reviews (Widerspruch; Lesbarkeit ohne die untere Schicht)
- `pfad`: `spec/lastenheft.md` · „angelegte Merkmal des Messaging-Brokers bis zur Rückkehr zur Zustellung im Prozess“
- `befund`: „Restore“ ist im Lastenheft der Restore der Datenhaltung
  ([LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit));
  dass eine Initialisierung nach einem Restore ein Merkmal des Brokers als ersten Schritt anlegt, steht allein in
  [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d). „Merkmal des
  Messaging-Brokers“
  hat im Lastenheft keine zweite Fundstelle, und der Satz sagt nicht, dass das bestehende Merkmal die Installation als
  nutzend gelten lässt (der Absatz davor definiert „nutzend“ nur über den erfolgreichen Abschluss).
- `szenario`: Ein Abnehmer liest „Restore“ als den Restore der Datenhaltung und „Merkmal“ als beliebige Marke des
  Brokers; er kann ohne die Spezifikation weder den Fall bauen (Initialisierung mit Restore, Absturz) noch die erwartete
  Folge prüfen. Eine Umsetzung, die das Merkmal nach dem Absturz entfernt, ist am Wortlaut nicht als Bruch erkennbar.
- `verifizierbar`: nein (Wortlaut; kein Gate liest ihn)
- `klasse`: Zusage hängt an Begriffen der unteren Schicht, im Lastenheft ohne Definition

### MEDIUM-2 — „während der Initialisierung“ reicht über „vor der Rücknahme“ hinaus; Überlapp mit dem Satz zum Abschluss

- `kategorie`: MEDIUM
- `quelle`: [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen); Plan §6
  (Abweichung
  D-c, `LF-128-2`); Prüffrage 1 des Spec-Reviews
- `pfad`: `spec/lastenheft.md` · „ein Absturz des Prozesses während der Initialisierung ausgenommen“
- `befund`: Der freigegebene Vorschlag band die Zusage an den Absturz vor der Rücknahme. Der Satz sagt „besteht“ für
  jeden
  Absturz während der Initialisierung, auch nach einer gelungenen Rücknahme, in der das Merkmal nach
  [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d) nicht mehr besteht. Der
  Folgesatz „Endet der Prozess … während dieses Abschlusses, ist nicht zugesagt, dass die Installation nicht als nutzend
  gilt“ deckt einen Teil derselben Zeit mit der schwächeren Aussage; „bis zur Rückkehr“ steht im selben Absatz wie
  „Rückkehr … nicht zugesagt“.
- `szenario`: Eine Initialisierung nach Restore nimmt das Merkmal zurück und stürzt noch vor dem Ende der
  Initialisierung
  ab. Ein Abnehmer nach Wortlaut erwartet das Merkmal, die Umsetzung nach der Spezifikation hat es entfernt; die
  Abnahme verneint, was die Spezifikation zusagt.
- `verifizierbar`: nein
- `klasse`: Zeitfenster der Zusage weiter als die Freigabe; zwei Sätze zum selben Fenster mit verschiedener Stärke

### MEDIUM-3 — Nachweis von LH-RB-12 nennt weniger Orte als die Ausnahme der Vorgabe

- `kategorie`: MEDIUM
- `quelle`: [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Vorgabe, Nachweis);
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e)
- `pfad`: `spec/lastenheft.md` · „in Audit, Telemetrie und Fehlermeldungen nicht als Treffer“
- `befund`: Die Vorgabe lässt die Korrelationskennung in Ereignissen, Audit, Protokoll, Telemetrie und Fehlermeldungen
  auch nach dem Löschen stehen; der Nachweis nimmt sie nur in drei dieser Orte aus der Trefferwertung. Derselbe Nachweis
  verlangt „Ereignisse und Aufträge ohne Treffer“ nach dem Löschen und führt Logs und Ereignisse über
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) und die Bestandsprüfung der
  führenden Quelle.
- `szenario`: Die Kennung `max.mustermann:42` steht byte-gleich in einem Ereignis und im Protokoll; der Scanner wertet
  sie
  dort als Treffer, die Abnahme nach
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) verneint, was die Vorgabe zusagt.
  Der Wortlaut ist der freigegebene
  (Plan §6, `LF-128-2`); das Finding bleibt in seiner Stufe, bis der Operator die Angleichung entscheidet.
- `verifizierbar`: nein
- `klasse`: Nachweis enger als die Zusage, die er prüft

### LOW-1 — Roadmap-Zeile `LF-128-1` nennt den Gegenstand in alter Fassung

- `kategorie`: LOW
- `quelle`: `AGENTS.md` §3.7 (Zustandsfeld nennt, was ist); Plan §6
- `pfad`: `docs/plan/planning/in-progress/roadmap.md` · „(erklärter Verbraucher, Absturz vor der Rücknahme)“
- `befund`: Das Lastenheft und Plan §6 sagen „Absturz während der Initialisierung“; die Zeile `LF-128-1` führt noch die
  Fassung „vor der Rücknahme“, die nicht mehr im Text steht.
- `verifizierbar`: nein
- `klasse`: Zustandsfeld folgt dem Text nicht nach

### INFO-1 — Wortlaut C, D1, E-a gegen die Freigabe

Gelesen gegen §1 des Plans, Zeichen für Zeichen: C
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)
und Glossar) und D1 im Wortlaut des Vorschlags; E-a in
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
der Vorgabe von [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und in
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) („Inhalt der Ereignisse“) im
Wortlaut;
der Nachweis von
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) steht auf dem freigegebenen Wortlaut
(die Zeile „…als Treffer;“ vor „schriftliche
Bestätigung“ bricht kurz, ohne Wirkung). Der Zusatz „Glossar“ führt
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
in der Kennungsliste der Zeile; das ist nachgezogen, keine Zusage. Offen ist nur, was MEDIUM-1 bis MEDIUM-3 nennen.

### INFO-2 — Decken-Regel, Kopf, Historie, Zeilenlänge, d-check

- Im hinzugefügten Text keine `SPEC-`, `ARC-`, `THR-`, `SEC-`, `LF-`, ADR-, Slice- oder Wellen-Kennung und kein Wort
  „Spezifikation“; die Historienzeile nennt allein `LH-*` und „Glossar“. Keine Decken-Verletzung.
- Kopf 0.94.0, Datum 2026-12-03; Historienzeile mit Datum, Änderung und Verweis-Spalte „—“; sie nennt weder die
  geänderte
  Abnahmebedingung (Bestätigung des Datenschutzbeauftragten schließt die Ausnahme ein) noch den Scanner-Satz von
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) — Wortlaut ohne Wirkung, kein
  Finding.
- Hinzugefügte Fließtext-Zeilen höchstens 120 Zeichen; länger sind allein die Tabellenzeilen Glossar und Historie, wie
  im
  Bestand. `.harness/state/bin/d-check`: 1195 Dateien, 0 Befunde.

### INFO-3 — Feldname „Span-Attribut `correlation_id`“ im Lastenheft

Ein Feldname der Technik-Schicht steht in
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)
und
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); Wortlaut aus der Freigabe, kein
Befund des Diffs. Ob er ins Lastenheft gehört, entscheidet der Operator.

### INFO-4 — Rückkehr als Handlung ohne Beschreibung im Lastenheft

[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) führt „die Rückkehr eines
Messaging-Brokers zur Zustellung im Prozess“ als Ereignis der Installation;
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
nennt sie nur als „nicht zugesagt“ und sagt nicht, wer sie auslöst. Das Ereignis ist deshalb ohne die Spezifikation
([SPEC-492](../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter)) nicht auslösbar zu denken. Ohne
Widerspruch, zusammen mit den Kriterien (`LF-128-1`) vom Operator zu schärfen.

### INFO-5 — Zuständigkeit Verifier: DoD-Zeile D, Kriterien

Die DoD-Zeile D ist abgehakt („im Wortlaut der Freigabe“), Plan §6 führt D-c als Abweichung weiter offen; das gehört zur
Verifikation, nicht zu diesem Review. Akzeptanzkriterien zu den neuen Sätzen und zur Ausnahme der Korrelationskennung
(Negativfall „Inhalt der Ereignisse“ in
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
nennt die Ausnahme nicht) sind als `LF-128-1` mit Ausgang geführt; hier kein eigenes Finding.

## Geprüft, ohne Befund

- `spec/lastenheft.md`, Kopf und Historie: Version, Datum, Verweis-Spalte, Decken-Regel — ohne Befund.
- `spec/lastenheft.md`, Glossar „Audit der Installation“ und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f): Liste
  und Kennungen stimmen überein — ohne Befund.
- `spec/lastenheft.md`, D1 (erklärter Verbraucher) neben „Nutzt die Installation einen Messaging-Broker …“ — ohne
  Widerspruch.
- `spec/lastenheft.md`, [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Inhalt der
  Ereignisse“ — ohne Befund.
- `harness/`, `AGENTS.md`: keine Änderung im Diff, keine Hard Rule berührt (§3.3: Lastenheft-Änderung als eigene
  Commits).

