# Verifikation zu slice-398 — 2026-12-12

**Review-Art:** Verifikation gegen Definition of Done und Spezifikation (Modul 11). Die Frage ist „Bauen wir es
richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-398`, Zweig `slice-398`, verifizierter Stand `1acc7622f`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-12.

**Eingangs-Kontext:** slice-398 §1 bis §7; `SPEC-446` Nr. 3 d), h), i); `SPEC-301` Nr. 5 b); `SPEC-542` Anm. 10
Nr. 9; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md);
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); Review des Slice
(`2026-12-12-slice-398-review.md`, hier nicht wiederholt).

## Selbst gefahrene Sensoren

- `make gates` auf `1acc7622f`: Exit 0; 45 von 47 Einheiten übernommen, Stichprobe gefahren; `stempel-check`:
  Selbstprobe und Stempel gültig, keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt.
- `STICHPROBE_INTEGRATION=integration-blf-persistence-postgresql-jdk21 make integration-test`: Exit 0, 4 Einheiten
  `PASS`. Die Persistenz lief: `PersistenzVertragsfaelleTest` 12 Fälle, 0 Fehler; Bericht 109 Fälle, 0 Fehler,
  darunter `record-store` mit `PERS-CT-01`, `-09`, `-10`, `-14 (Teil)`, `-18` und `ISO-01` bis `ISO-04`; der
  Vergleich mit dem Fake-Lauf im Skript ist grün.
- Mutation an `1acc7622f` im Wegwerf-Arbeitsbaum, `make test`: Zyklus — `requireNotNull` in `RecordErasure.of` durch
  `?: break` ersetzt; `limit` — `require(limit > 0)` zu `>= 0`. `RecordErasureTest` rot auf JDK 21 und 25, je
  Prüfung ihr eigener Fall (Zyklus Zeile 37, `limit` Zeile 46), sonst kein Fall rot; der Baum ist entfernt.

Der Arbeitsbaum blieb nach allen Läufen sauber. Durchstiche: nicht gefahren, nicht verlangt.

## DoD-Konformität

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| `eraseTenant` nach Nr. 3 i), Fälle auf `satztabellen`, `ports` | Integrationslauf oben | erfüllt |
| Mutation je Zeile der Satztabelle | §7 an `951a08627`, nicht nachgefahren (siehe unten) | erfüllt |
| `make gates` grün, `stempel-check` belegt | Lauf oben | erfüllt; Durchstiche an der Closure |
| Review-Report liegt vor | `2026-12-12-slice-398-review.md` | erfüllt |
| Doku-Update | `harness/sensors/integration-test.md`; `SPEC-446` Nr. 3 i) mit Historienzeile | erfüllt |
| Closure-Notiz, Register, Ausgänge der Risiken | Closure-Pflichten | offen (Auflagen) |

Die Mutationen aus §7 sind nicht nachgefahren: Der Fix-Commit ändert die mutierten Stellen (`LIMIT`, Filter,
Schleife, Reihenfolge, Zahl) nicht; die neuen Prüfungen sind oben selbst gefahren. `ports` nennt `record-store` mit
der Menge des Fake-Laufs.

Keine DoD-Zeile sagt zu, was unter „Ausdrücklich NICHT“ steht. Der dritte DoD-Punkt verlangt die Durchstiche zu
Recht: Die Persistenz bleibt unter „Teilweise umgestellte Adapter“ (`SPEC-542` Anm. 10 Nr. 9), die Systemfälle trägt
slice-399.

## Mandantengrenze und Spezifikation

- Kein Löschen über den Mandanten hinaus: `tx.jdbc(tenantId)` prüft den Geltungsraum vor jedem Zugriff,
  `tenant_id` und Rest von `limit` gehen gebunden in die Abfrage, Tabellennamen allein aus den Modulressourcen. Die
  Mutation `OR TRUE` aus §7 macht `PERS-CT-10`, `PERS-CT-18` und `ISO-03` rot.
- Code und `SPEC-446` Nr. 3 i) stimmen überein: keine Schlüsselsperren, Reihenfolge unter den Sperren des Löschlaufs
  (`SPEC-301` Nr. 5 b)), Zyklus als Programmfehler schon beim Bau des Speichers (der Sekundärkonstruktor ruft
  `RecordErasure.of`), `limit > 0` wie bei den Nachbarspeichern. Kein Widerspruch zu ADR oder Lastenheft.

## Review-Finding F-1

Behoben. Die KDoc von `PostgresRecordStore` nennt die sperrenden Operationen einzeln und sagt, dass `eraseTenant`
keine Schlüsselsperren nimmt und die Sperren des Löschlaufs beim Aufrufer liegen; `RecordErasure` trägt dieselbe
Grenze, `SPEC-446` Nr. 3 i) dieselbe Lesart. F-2 und F-3 sind mit Unit-Fällen behoben, deren Mutationen oben anschlagen.

## Befunde

- **V-1 — LOW.** Die Lesart zum Zyklus schrieb der Implementer selbst in `SPEC-446` Nr. 3 i); Plan §4 sah dafür die
  Rückführung an den Architect vor. Die Spezifikation ist fortschreibbar und die Lesart deckt sich mit dem Code. Ohne
  Auflage.
- **V-2 — LOW.** Die Belege in §7 nennen `951a08627` auf dem Zweig (Review F-7). Ohne Auflage, solange der Merge den
  Commit unverändert nach `main` bringt.

## Verdikt

**DoD erfüllt bis auf die Closure-Pflichten; nicht blockierend.** `make gates` grün, Mandantengrenze gehalten,
F-1 behoben, die neuen Prüfungen schlagen bei Mutation an.

**Auflagen an die Closure:**

1. Die drei Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
   auf dem Stand fahren, der nach `main` geht, und `make stempel-check` dort belegen.
2. Wird der Zweig vor dem Merge rebased, nennt §7 statt `951a08627` den Vorgänger auf `main` und die Dateien bis
   zum belegten Stand (`AGENTS.md` §6).
3. Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Ausgang je Risiko aus §6 (Risiko 1: Zyklus jetzt Ausnahme
   beim Bau; Risiko 2: Reihenfolge je Aufruf, belegt durch `PERS-CT-10` und Mutation).
