# Review-Report: ADR-0213 Keine Stichprobe bei `make integration-test` — 2026-12-23

**Review-Art:** Design (ADR mit Entwurf der Spezifikation, vor der Annahme)

**Gegenstand:** [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md), `Proposed`, Stand
`e3ade1b0d`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md), SPEC-513 Anm. 6, SPEC-542 Anm. 10,
`AGENTS.md` §3.6, slice-700,
`tools/repo/stempel.sh`, `tools/repo/integration-probe.sh`, `.claude/commands/close-welle.md`. Die Entscheidung des
Operators steht im Auftrag des Koordinators und in der ADR; geprüft ist, ob der Text sie trägt.

**Vorgehen:** Gelesen, nicht gefahren. Alle Nennungen der Stichprobe in den genannten Quellen gegen die Umfangstabelle
und die Textliste gehalten; die Mutationen I1 bis I6 am Quelltext durchdacht. Den Bau gibt es noch nicht.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) sagt an zwei weiteren Stellen, dass die Integration bleibt, wie sie ist: in der Textliste (`harness/README.md`, `integration-test.md`, `close-welle.md`) und in „P4, P7 und P8 gibt es schon; sie bleiben“. Die Umfangstabelle nennt sie nicht, und nach „Alles hier nicht Genannte gilt fort“ widersprächen sie der Textliste hier. Der Kopf nennt P8 nicht. | [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) §Texte außerhalb der Spezifikation, §Fitness Function | [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md), Kopf und §Umfang der Ablösung | ja, durch Lesen | Umfang einer Teilablösung unvollständig |
| F-2 | LOW | slice-700 schließt die Auswahl von `make integration-test` aus, verlangt mit P8 genau eine gefahrene Einheit und behält `arbeitsbaum_hash`. Das widerspricht I1. Mit beiden ADRs hat `arbeitsbaum_hash` keinen Aufrufer mehr. Die ADR nennt diese Folge für den Bau nicht. | [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md) Nr. 1, I1; slice-700 | [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md) §Konsequenzen „Bau“; slice-700 Ausschluss und P8 | ja, `grep` | Plan folgt der Entscheidung noch nicht |
| F-3 | LOW | Der Entwurf zu SPEC-542 Nr. 4 sagt nicht, was gilt, wenn die Variable eine Einheit ohne passenden Stempel nennt. I5 prüft das, hat aber keinen Satz in der Spezifikation. | [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md) I5 | [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md) §Entwurf der Spezifikation | ja, durch Lesen | Prüffall ohne Festlegung |

Kein Befund blockiert die Annahme.

## Wortlaut

**F-1**, Kopf, letzter Teil von „Supersedes“:

> [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) Nr. 5 und Zeile P8 der Fitness Function.

**F-1**, §Umfang der Ablösung, neue letzte Zeile:

> Stelle: [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) §Texte
> außerhalb der Spezifikation und „P8 … bleiben“, soweit sie `make integration-test`
> unverändert lassen. Ausgang: abgelöst durch §Texte außerhalb der Spezifikation und I1 bis I6 dieser ADR.

**F-2**, §Konsequenzen, Punkt „Bau“, am Ende:

> `arbeitsbaum_hash` in `tools/repo/stempel.sh` hat danach keinen Aufrufer mehr und entfällt. I1 ersetzt den Fall
> „Aggregat mit Stempeln: eine Stichprobe“ der Integrationsprobe.

**F-2**, slice-700, vor dem Start des Baus: Der Ausschluss „Keine Änderung an der Auswahl von `make integration-test`“
samt „`arbeitsbaum_hash` weiter“ entfällt; [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md)
kommt in den Bezug; I1 bis I6 ersetzen P8 in der Testtabelle und in
den beiden Zuordnungen; die fünf Texte aus [ADR-0213](../plan/adr/0213-keine-stichprobe-bei-make-integration-test.md)
kommen in die Datei-Tabelle.

**F-3**, SPEC-542 Anm. 10 Nr. 4, nach „… schreibt der Lauf ihren Stempel nicht neu.“:

> Hat die genannte Einheit keinen passenden Stempel, fährt sie wie ohne Nennung und bekommt ihn nach `PASS`.

## Antworten

1. **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 3 und Nr. 4 c):** vollständig abgelöst, samt
   Umfangszeilen, Konsequenz und Trigger. Die übrigen
   Nennungen dort sind Folgepflichten der damaligen Annahme und schon erfüllt.
2. **[ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) Nr. 5 und P8:** in der Sache abgelöst;
   Ergänzung in F-1.
3. **SPEC-542 Anm. 10 Nr. 4 und Nr. 11:** Anfang und Ende der ersetzten Stellen treffen den heutigen Text. Der Ausgang
   eines roten Laufs steht weiter im Satz danach. Ergänzung in F-3.
4. **Closure einer Welle:** widerspruchsfrei. Das Aggregat bleibt Pflicht, belegt bei lauter passenden Stempeln aber
   allein deren Passen; die ADR sagt das ausdrücklich. E2E und Release bleiben unberührt.
5. **I1 bis I6:** Jede genannte Mutation macht ihren Fall nach dem Quelltext rot. Neu zu bauen sind I1, I2 und der
   Exit 3 mit Wahl in I4; für I3, I5, I6 und den Exit 1 gibt es Fälle in der Integrationsprobe.

## Negativbefunde

- Decken-Regel: Der Entwurf der Spezifikation nennt keine ADR, keinen Slice und keine Welle beim Namen.
- `AGENTS.md` §3.6: Die Lockerung steht in einer eigenen ADR und ist als solche benannt.
- `Accepted`-ADRs: [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) bleiben im Wortlaut; vorgesehen ist allein
  der Vermerk im Index.
- SPEC-513 Anm. 6 Nr. 1 und Nr. 6, SPEC-542 Anm. 10 Nr. 6 und Nr. 10: keine setzt eine automatische Stichprobe voraus.
- Textliste: Die fünf genannten Dateien decken die gefundenen Nennungen zu `make integration-test`; jene zu `make test`
  gehören zu [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md).

## Verdikt

**Annehmbar: ja.** Der Text trägt die Entscheidung, ohne Widerspruch zu Lastenheft oder Spezifikation. F-1 und F-3 sind
kleine Ergänzungen, am besten vor der Annahme, weil die ADR danach fest ist. F-2 gehört vor den Start des Baus in
slice-700. Eine weitere Nachschau ist nicht nötig.
