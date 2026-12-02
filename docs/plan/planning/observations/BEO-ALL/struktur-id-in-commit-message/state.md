**Stand:** verkörpert — `.githooks/commit-msg` Abschnitt STRUKTUR-IDS · seit wave-010-durchstich

Proben gegen den Hook nach dem Review der Closure (F-6), je Message-Datei mit einer `LH`-Kennung:

| Probe | Exit |
|---|---|
| `SPEC-203` im Betreff; `ARC-012` im Rumpf; `` `SPEC-203` `` in Backticks | 1 |
| „Merge SPEC-203 …“ und „Revert SPEC-203 …“ von Hand geschrieben | 1 |
| `Merge branch '…'` mit `SPEC-203` im Rumpf; `Revert "…SPEC-203…"` | 0 |
| CRLF, `SPEC-203` allein unter der Schnittlinie von `git commit -v`; `SPEC-203` allein in einer Kommentarzeile | 0 |
| `XSPEC-1`, `a-SPEC-2`, `SPEC_3` | 0 |
| echtes `git merge --no-ff`, `git revert` und `git commit -v` in einem Wegwerf-Repo mit Hook | 0 |

Grenze: umschriebene Nennungen; ein anderer `core.commentChar` als `#`.
