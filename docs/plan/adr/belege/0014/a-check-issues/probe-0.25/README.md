# Probe auf a-check v0.25.0

Stand: 2026-12-02. Dieselben Mini-Bäume wie [`../probe/`](../probe/lauf.sh), mit den Schaltern von v0.25.0 in der
`.a-check.yml` jedes Baums. Das Ergebnis je Entwurf F01 bis F12 steht in [`ergebnis.md`](ergebnis.md). Beleg zu
[ADR-0014](../../../../0014-solid-und-architecture-fitness-functions.md) und
[ADR-0069](../../../../0069-a-check-allein-als-architektur-pruefer.md), abgelegt nach
[MR-001](../../../../../../../harness/conventions/MR-001-belege-der-adrs.md).

Image: `ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776` (v0.25.0).
Aufruf: `bash docs/plan/adr/belege/0014/a-check-issues/probe-0.25/lauf.sh`; braucht Docker und das Image lokal, kein
Netz (`--network none`, der Baum nur lesend eingehängt). Je Verzeichnis ein Mini-Baum, daneben `<probe>.out`, `.err` und
`.exit` des letzten Laufs. Der Basisbaum ist der von `../probe/`: `domain/` (Rolle `domain`), `ports/` (`port`), `app/`
(`app`), `adapters/persistence/` (`adapter`, `driven`), Paketbasis `dev.example`, Kotlin mit `fixed-root`.

Die Probe am Baum dieses Repositories liegt in [`repo/`](repo/lauf.sh): Kopien des eingecheckten Baums, die
Konfiguration des Repositories bleibt unverändert.

## Die Proben

| Probe | Der Baum zeigt | Schalter in `.a-check.yml` |
|---|---|---|
| `basis` | Kontrolle: alle neuen Schalter an, kein Verstoß, kein Befund | `qualified_names`, `cycles`, `coverage`, `strict`, `implements`, `build_edges` |
| `f1` | F01: Befund aus `Leak.kt`; Aufruf mit `--format json` (`f1-json`) und `--format junit` (`f1-junit`) | keiner, die Option ist ein Aufrufschalter |
| `f2` | F02: Block `exceptions:` wie im Entwurf | `exceptions` (unverändert aus `../probe/f2`) |
| `f3` | F03: beide Fälle des Entwurfs, `app-impurity` aus `Leak.kt` und `wrong-direction` in `app-internal` | keiner |
| `f3b` | F03: wie `f3`, dazu eine Regel-ID je Kante | `rule_ids` (aus dem Wunsch des Entwurfs) |
| `f4` | F04: `Fqn.kt` nennt den Adapter voll qualifiziert, ohne `import` | `qualified_names: [kotlin]` |
| `f4b` | F04: derselbe Typ mit `import`; der Import geht vor, ein Befund | `qualified_names: [kotlin]` |
| `f4c` | F04: der Name ist über einen Zeilenumbruch geteilt | `qualified_names: [kotlin]` |
| `f5` | F05: `domain/build.gradle.kts` hängt am Adapter-Modul | `build_edges` |
| `f5b` | F05: eine Koordinate im Kern, durch `tech` an den Adapter gebunden | `build_edges`, `tech` |
| `f6` | F06: `app` und `billing` importieren einander, jede Kante ist erlaubt; `f6-graph` mit `--print-graph` | `cycles: fail` |
| `f7` | F07: `tools/gen/…/Gen.kt` ohne Importe, in keiner Schicht | `coverage: fail`, `strict` |
| `f7-ohne` | F07: derselbe Baum ohne die Schalter, mit v0.25.0 und (`f7-ohne-v0.24`) mit v0.24.0 | keiner |
| `f7b` | F07: dieselbe Datei mit einem Import | `coverage: fail` |
| `f7c` | F07: ein `roots`-Eintrag, unter dem keine Datei liegt | `coverage: fail`, `strict` |
| `f7d` | F07: ein Modul, dessen `build.gradle.kts` in keiner Schicht liegt | `coverage: fail`, `build_edges` |
| `f8` | F08: Schicht `app/**/internal/**` als Ziel eines verbotenen Imports | keiner |
| `f8b` | F08: dieselbe Schicht mit literalem Glob, Gegenprobe | keiner |
| `f9` | F09: Anwendungsschicht nennt `java.sql.Connection` ohne `import` | `forbidden_constructs` je Schicht |
| `f9b` | F09: die Domäne importiert einen Typ, den die geschlossene Liste nicht nennt | `allowed_imports` |
| `f9c` | F09: voll qualifizierter Name in der Domäne, mit `tech`-Muster | `allowed_imports`, `qualified_names`, `tech` |
| `f9d` | F09: derselbe Name ohne `tech`-Muster | `allowed_imports`, `qualified_names` |
| `f10` | F10: `SystemClock` im Adapter implementiert `Clock` aus der Anwendungsschicht | `implements` |
| `f11` | F11: `Row.kt` nennt `java.sql.ResultSet` in der Domäne | keiner |
| `f12` | F12: ein String-Literal und ein Kommentar nennen `java.sql.Connection` | `strings: ignore` |
| `f12b` | F12: Rohstring, Vorlagen-Ausdruck und `Class.forName("java.sql.Driver")` | `strings: ignore` |

**Abweichung von `../probe/`:** `probe/f7` hat die Datei `Gen.kt` nicht; der Baum ist dort gleich `basis`. Hier liegt
sie, ohne Importe, wie im Entwurf beschrieben. `f3`, `f4c`, `f5b`, `f7c`, `f7d`, `f9b` bis `f9d` und `f12b` sind neu;
`f9` hat zusätzlich `Db.kt`, weil die Schicht eine Zeile braucht, die das Muster trifft.
