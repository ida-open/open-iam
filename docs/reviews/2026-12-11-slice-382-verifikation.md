# Verifikation zu slice-382 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Modul 11). Die Frage ist
„Bauen wir es richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-382`, Zweig `slice-382`, Vorgänger auf `main` `012351320`; verifizierter Stand `68c364c09`.
Seit dem belegten Gate-Stand `da30f9a3f` änderte sich allein der Slice-Plan.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

**Eingangs-Kontext**

- slice-382 §1, §2 (DoD), §3 (Matrix, weitere Stellen, Ausgänge der Befunde), §6.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) (Entscheidung Nr. 1 bis 8, §Übergang, §Folgen für die
  Spezifikation); [ADR-0103](../plan/adr/0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) ist `Proposed`,
  die Spezifikation folgt ihr nicht.
- `SPEC-542` Anm. 10 und die nachgezogenen Stellen `SPEC-024`, `SPEC-513` Anm. 6, `SPEC-054`, `SPEC-088`, `SPEC-540`
  Anm. 9, `SPEC-537` Anm. 8 Nr. 10, `SPEC-111`, `SPEC-280`, `SPEC-307`, Historie.
- Drei Review-Runden zu slice-382 in diesem Verzeichnis; sie werden nicht wiederholt.

---

## Eigene Läufe

| Lauf | Stand | Exit | Anmerkung |
|---|---|---|---|
| `make gates` | `68c364c09` | 0 | im Arbeitsbaum `/Development/ida-open/open-iam-slice-382` unter `MemoryMax=12G`; `stempel-check: Selbstprobe und Stempel gueltig`, `coverage-check` 0 Module unter der Untergrenze; Arbeitsbaum danach sauber, kein Stempel geändert |
| `make docs-check` | `68c364c09` mit diesem Bericht | 0 | Referenz-Richtung der Spec-Straten eingeschlossen |

Durchstiche entfallen: Der Diff `012351320..68c364c09` ändert allein Dateien unter `docs/` und `spec/`
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt für Diffs außerhalb
der Doku).

## DoD-Konformität

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Neuer Eintrag in §7 | `SPEC-542` mit Anm. 10 Nr. 1 bis 11: Stufen samt Core (Nr. 1), Einheit (Nr. 2), Eingänge (Nr. 3), Stichprobe (Nr. 4), Pflichtläufe (Nr. 6) mit geschlossener Liste der Auslöser (Nr. 7), Targets je Stufe (Tabelle in Nr. 1), DDL, Ableitung, Generator-Einheit (Nr. 8), „umgestellt“ und „vollständige Umstellung“ (Nr. 9), Zeile „Umgestellte Adapter: keine“ | erfüllt |
| Nachzug der fünf Stellen | `SPEC-024` „Unit-Tests ohne Testumgebung“; `SPEC-513` Anm. 6 (Integrations- und Generator-Einheiten, Stichprobe im Aggregat, `make stempel-check` nennt ungültige, rot für E2E-/Durchstich-Stempel); `SPEC-054` und `SPEC-088` mit getrennten Zeilen Slice-/Welle-Closure, Stufe „Release-Kandidat“, Release mit Einheiten ohne Stempel; `SPEC-540` Anm. 9 Nr. 1 Gegenstand nach Nr. 6 der ADR; je eine Historie-Zeile | erfüllt |
| Übergang vollständig | Matrix in §3 des Plans, jede Zelle mit Satz in Anm. 10 Nr. 9 (drei Spiegelstriche, 6 a) im Satz davor) bzw. Nr. 6; Welle-Closure im Satz darunter | erfüllt |
| `make gates` grün | Beleg des Implementers auf `da30f9a3f`, Vorgänger auf `main` und geänderte Dateien genannt (`AGENTS.md` §6); vom Verifier auf `68c364c09` nachgefahren, Exit 0 | erfüllt |
| Closure-Pflichten (Review, Doku-Update, Closure-Notiz, Register, Risiken, Paarungen) | offen; gehören der Closure | nicht Gegenstand |

## Entscheidungs-Konformität

- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 bis 8:** Stufen, Klassenpfad ohne Core,
  `:referenzanwendung` und zweiten Adapter, Eingänge a) bis e), Stichprobe mit Löschen und Exit 1, Pflichtläufe a)
  bis d), `make gates` ohne Docker, Gegenstand des Messlaufs, DDL als Fixture mit Ableitung in `make test` und
  Generator-Einheit: im Wortlaut der Spezifikation getroffen. Was die Spezifikation zusätzlich festlegt (Namen,
  geschlossene Compose-Form, Exit 2 der Vorbedingungen, `STICHPROBE_INTEGRATION`, Rot von `make stempel-check` bei
  Formverletzung und abweichender Liste), präzisiert und widerspricht keiner Nummer; insbesondere bleibt ein
  ungültiger Integrationsstempel nach Nr. 4 a) der ADR nicht rot.
- **§Übergang:** Core-/umgestellte-Adapter-Slices ohne Durchstiche ab dem ersten umgestellten Adapter, jeder andere
  Slice mit Code wörtlich nach 0071 Nr. 3 a) und 0101 Nr. 5, Welle-Closure bis zur vollständigen Umstellung mit
  Durchstichen auf frischem Klon und Aggregat: Anm. 10 Nr. 9 deckungsgleich.
- **Lastenheft:** unverändert. Die Spezifikation ordnet die Integrations-E2E der Stufe E2E zu (Nr. 1 c)) und schränkt
  keinen Pflichtfall je Komposition ein; Release fährt alles ohne Stempel (Nr. 6 d)). Die Spannungen zum Wortlaut
  ([LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) „seine E2E“, Begriff
  „Integrations-E2E“) stehen als Change Request in §6 des Plans, nicht als Einschränkung in der Spezifikation.
- **Decken-Regel:** Keine hinzugefügte Zeile der Spezifikation nennt eine ADR, einen Slice oder eine Welle, auch nicht
  die Historie; `make docs-check` grün.
- **[ADR-0103](../plan/adr/0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) (`Proposed`):** Die
  Spezifikation folgt ihr nicht; Nr. 6 b) löst weiter alle E2E-Targets aus.

## Plan-vs-Code-Diff an den Planner

Kein Code. Der Diff deckt §3 des Plans: `spec/specification.md` (neuer Eintrag, fünf Pflichtstellen, gefundene
Stellen mit Ausgang), dazu Review-Berichte, die ADR zur Slice-Closure je Komposition samt Index und die
nachgezogenen Pläne von slice-383, slice-384 und slice-389 — alle im DoD-Beleg genannt. Nichts aus „Ausdrücklich
NICHT“ ist gebaut: kein Target, kein Stempel, kein Eintrag in die Liste der umgestellten Adapter, kein
Lastenheft-Diff, keine Umbenennung der Durchstich-Targets.
Keine DoD-Zeile sagt zu, was dort ausgeschlossen ist.

## Befunde

| # | Schwere | Befund |
|---|---|---|
| V-1 | LOW | Historie zu `SPEC-513`: einmal „Anm. 6 Nr. …“, später „Anm. 6 Satz …“. Keine Auflage. |

Keine Zusage ohne Prüfweg: Jede Nummer von Anm. 10 nennt ihr Gate, ihre Probe (Nr. 10) oder ausdrücklich ihren Halter
(Nr. 11: Verifikation bzw. Review).

## Verdikt

**Bestanden.** Die drei Liefer-Punkte und der Gate-Beleg sind belegt, kein Widerspruch zur Entscheidung der
Teststufen oder zum Lastenheft, kein Verstoß gegen die Decken-Regel.

**Auflagen an die Closure:** keine über die offenen Closure-Pflichten der DoD hinaus. Der Beleg der Closure nennt den
verifizierten Stand `68c364c09` (bzw. nach Rebase den Vorgänger auf `main` mit den bis dahin geänderten Dateien).
