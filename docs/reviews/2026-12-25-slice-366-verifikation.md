# Verifikations-Report: slice-366 — Principal-Quellen im Modellausdruck belegen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-366`, Zweig `slice-366`, Stand `0ea28dea3`, Diff ab `0ead0c0c4`. Kein Hauptcode geändert.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-366` und sein Planreview; das Code-Review lief zugleich und ist nicht gelesen
- SPEC-460 Nr. 3 b) und d), SPEC-384 Nr. 2 d) und Nr. 4 c), SPEC-385 Nr. 3 und Nr. 4, SPEC-382 Nr. 3 und Nr. 6, SPEC-386
  Nr. 4 a), SPEC-542 Anm. 10 Nr. 5 bis 7, SPEC-513 Anm. 6 Satz 3
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

**Sicherheitskritisch** sind P5, P6, P7, P9 und P10: Eine falsch gelesene Systemrolle, ein übergangenes Verbot oder ein
Prüffall, der anders ausgeht als die Entscheidung, ergäbe eine unzulässige Berechtigung. P8 schützt vor eigenen
Vorteilen und zählt dazu. Kommentare sind unkritisch.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Entscheidung und Prüffall | erfüllt | P1 bis P10 je mit Fall, grün auf JDK 21 und 25, rot unter ihren Mutationen |
| Kommentare | erfüllt | beide genannten Stellen und eine dritte sagen nichts Falsches mehr |
| Anwenderdokumentation | erfüllt | jede geänderte Aussage gegen Code oder eigene Probe gehalten |
| Tags und Matrix | erfüllt auf `0ea28dea3` | Matrix in der Kopie neu erzeugt, bytegleich, 0 Befunde; nach dem nächsten Merge von `main` erneut zu erzeugen |
| `make gates` | erfüllt auf `0ea28dea3` | der Nachweis nennt diesen Commit; auf `main` offen |
| E2E an der Closure | entfällt | kein Auslöser, siehe unten |
| Review | offen | lief zugleich |
| Closure-Notiz, Register, Ausgang des Risikos | offen | Closure |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt. `make stempel-check` nennt keine Einheit ohne gültigen Stempel (selbst
gerechnet, ohne Docker).

## Zellen

Eigene Mutationen in einer Wegwerfkopie, je einzeln und auf beiden JDKs mit gleichem Ergebnis:

| Zelle | Mutation | Ergebnis |
|---|---|---|
| P1, P2 | `principalId` liest `issuer`; `principalType` liest `principalId` | beide rot |
| P3, P4 | `principalType` ohne `call` lesbar; fehlender Typ als leerer Text | beide rot |
| P5 | `systemRoles` immer leer | rot, auch an P9 und P10 |
| P6 | `systemRoles` nennt auch `call.permissions`; nennt auch die Berechtigungsnamen der Katalogrollen | beide rot, je an ihrer Teilaussage |
| P7 | fehlender Principal gilt als leerer Wert, für alle Quellen und einzeln für `principalId`, `principalType` und `systemRoles` | viermal rot, einzeln genau an der eigenen Quelle |
| P8 | `principal.*` im Vergleich nicht offen | rot |
| P9 | zugeteilte Rolle gehalten; erste Antwort gehalten, auch die leere; Rollen nicht an den Port gegeben | alle rot |
| P10 | `systemRoles` des Falls nicht übernommen; nicht geführter Principal erbt sie von einem anderen; Typ des Falls nicht übernommen | alle rot |

18 Mutationen, alle rot an der Aussage ihrer Zelle.

## Satztabelle

| Satz | Urteil |
|---|---|
| SPEC-460 Nr. 3 b): drei Quellen und ihre Typen | stimmt; `principal.issuer` im Bestand von `ModelDecisionTest` |
| SPEC-385 Nr. 3: ohne `call` bzw. ohne Principal unbekannt, auch unter `exists` | stimmt, P3 und P7 |
| SPEC-385 Nr. 4: fehlender Wert unbekannt, `exists` falsch | stimmt, P4 |
| SPEC-382 Nr. 3 und Nr. 6: Rolle allein vom Provider, je Entscheidung | stimmt, P5, P6 und P9 |
| SPEC-384 Nr. 4 c): Prüffall wie Entscheidung | stimmt, P10 |
| SPEC-386 Nr. 4 a): offen im Vergleich | stimmt, P8 |
| SPEC-384 Nr. 2 d): zulässige Quellen | belegt im Bestand, in der Tabelle nicht genannt (V-1) |
| SPEC-384 Nr. 8 | Ausnahme mit Träger `slice-712` |

Die Tags der neuen Fälle nennen die Stellen, die der jeweilige Fall prüft.

## Anwenderdokumentation

Eigene Probe über `checkCandidate`, alles angenommen: Literale für `DATE`, `UUID`, `ENUM` und eine Liste; `in`, `size`,
`isEmpty` und `distinct`; `dateAdd` und `dateDiff` auf `DATETIME`; `ENUM` mit einer Konstante seiner Werteliste; dazu
`offerId`, `relationTypeId` und `state` einer Anfrage gegen ein Literal. Die gestrichenen Einschränkungen galten also
nicht mehr. Die Sätze zu `principal.systemRoles` und zur Frage eines Prozesses decken P6 und P7.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | SPEC-384 Nr. 2 d) steht unter „Berührte Spec-Stellen“, hat in der Satztabelle aber keine Zeile. Belegt ist sie: `ModelPackageReadTest`, „Bedingungen mit jeder Quelle …“ | Plan, Kopf und §3 | Slice-Plan §3 · „Satztabelle“ | nein | Satztabelle unvollständig |
| V-2 | INFO | §4 sagt noch „die Freigabe steht aus“, der Slice ist aber gebaut | Plan §4 | Slice-Plan §4 · „Start“ | nein | Plan nennt überholten Stand |

**Vorschlag:** V-1: Zeile „`SPEC-384` Nr. 2 d) — Bestand: `ModelPackageReadTest`“ ergänzen. V-2: Freigabe mit Datum
eintragen oder den Satz streichen. Beides bei der Closure, ohne Nachschau.

## Plan gegen Diff

Alle Dateien aus §3 sind geändert, keine weitere. `umzugsbilanz` endet mit 0 Befunden; kein Fall entfällt.

**E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7:** keiner. Der Diff ändert Testquellen von `blf-policy` und `blf-testing`,
`harness/sensors/test.md`, `docs/` und `stempel/`. Nichts liegt unter `referenzanwendung/` oder
`referenzanwendung-typen/`, nichts gehört zum Rahmen, und kein Skript der E2E-Targets ist berührt. `src/test/` eines
Moduls löst nach Nr. 7 ausdrücklich nicht aus. Die Closure braucht deshalb keinen E2E-Lauf.

## Selbst gefahren

Wegwerfkopie von `0ea28dea3`, danach gelöscht; kein Docker. Gefahren sind `ModelDecisionTest`, `ModelCaseReadTest`,
`ChangeKindGuardTest`, `ModelExpressionTypesTest` und `ModellSystemrolleTest`. `make test` und `make gates` liefen hier
nicht.

## Verdikt

**Bestätigt, nicht blockierend.** Die drei Liefer-Punkte sind erfüllt.

## Ausstehend für die Closure

1. `main` einmischen, `make spec-abdeckung` und `make gates` auf dem Endstand; `main` ist seit der Basis weitergelaufen,
   bisher allein mit Dateien unter `docs/`.
2. Review-Befunde einarbeiten, V-1 und V-2.
3. §7 mit Lerneintrag und Register; Risiko aus §6: entfallen, kein Fall verlangte Hauptcode.
4. Dieser Report unter `docs/reviews/`, Häkchen der DoD.

## Nachtrag zu `3b6be1aa1`

Während der Prüfung kam ein Commit allein unter `docs/` hinzu; er ist nur gelesen. Er legt das Review ab, trägt die
Freigabe in §4 ein (V-2 erledigt) und ergänzt die Anleitung: Ein Verbot mit `permission` oder `path` trifft bei der
Frage eines Prozesses nie zu. Das stimmt mit SPEC-385 Nr. 3 überein: Ein Prozess hat keine Identität, und ohne sie
treffen beide nicht zu. Die Belege oben gelten weiter.
