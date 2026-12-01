# Review-Report: slice-003 — 2026-12-01

**Review-Art:** Code (gegen Plan, Entscheidungen und Hard Rules). Die DoD ist nicht geprüft.

**Gegenstand:** slice-003, Commit `ce6e3b8` (Build-Gerüst, `make test` in den Gates)

**Skill:** `.harness/skills/reviewer.md` Version 6 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-01

**Eingangs-Kontext:**

- Slice-Plan slice-003
- [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md),
  [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md),
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md),
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
- `SPEC-024`, `SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-199`, `SPEC-279`, `SPEC-487`
- `AGENTS.md` §3

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Folgepflicht „ein Gate, das die Versionen der Build-Werkzeuge vergleicht, sobald Build und Tests laufen" ist mit diesem Commit fällig. Es gibt weder das Gate noch einen Slice in `open/`, und der Plan nennt die Pflicht nicht; `tools/repo/gradle.sh` prüft allein den Verzeichnisnamen. | [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) §Konsequenzen | `tools/repo/gradle.sh` · „Grenze: Geprueft wird das Verzeichnis der gepinnten Version" | nein — kein Gate vergleicht die gemeldete Version | Fällige Folgepflicht einer ADR ohne Träger |
| F-2 | MEDIUM | Ein Schlüssel in `jvm-targets.properties`, der kein Artefakt nennt, wird still ignoriert. Mit `blf-micronault=25` blieb `make test` grün, und eine Klasse in `blf-micronaut` hatte Class-Version 65 (Java 21) statt 69. | [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) Nr. 2, `SPEC-199` | `build-logic/src/main/kotlin/openiam.library.gradle.kts` · `jvmTargets.getProperty(project.name, ` | ja — Mutationsprobe mit `make test` (grün, obwohl falsch) | Konfigurationsschlüssel ohne Abgleich fällt still auf den Default |
| F-3 | LOW | Die Netz-Sperre sucht die Distribution nur nach Dateinamen. Nach geändertem Host in `distributionUrl` (Dateiname gleich) lud `make test` aus dem Netz („Downloading https://example.invalid/…"), entgegen der Zusage „`test` holt nichts aus dem Netz". | `harness/README.md` §Safety („ohne Netz"), `SPEC-024` | `tools/repo/gradle.sh` · `compgen -G "$GRADLE_USER_HOME/wrapper/dists/$dist/*/` | ja — `make test` in einem Netz-Namespace mit geänderter URL | Zusage eines Wächters gilt am Rand nicht |
| F-4 | LOW | Plan §3 nennt „`blf-model` unter `blf/domain/`" unter den **nicht umgesetzten** Modulen; Tabelle desselben Abschnitts, `settings.gradle.kts` und Commit-Message führen `blf-model` unter `blf/domain/` als umgesetzt. | Maintainability (Plan lebt in §3, Modul 9) | Slice-Plan slice-003 · „und für das Domain-Modell (`open-iam-domain`, `blf-model` unter `blf/domain/`)" | nein | Plan widerspricht sich selbst |
| F-5 | LOW | `mode=()` mit `"${mode[@]}"` unter `set -u` bricht in Bash 4.0 bis 4.3 mit „unbound variable" ab (`make build-fetch`); das Inventar sagt Bash ab 4.0 zu. Aus der Bash-Semantik abgeleitet, nicht mit alter Bash ausgeführt. | `tools/repo/environment-inventory.txt` · `bash\|Mindestversion\|pflicht\|manifest:4.0` | `tools/repo/gradle.sh` · `fetch) mode=() ;;` | nein — kein Gate fährt Bash 4.3 | Skript verlangt mehr als die zugesagte Mindestversion |
| F-6 | INFO | `distributionSha256Sum` prüft der Wrapper nur beim Laden. Mit auf Nullen gesetzter Summe und abgelegter Distribution blieb `make test` grün; die Gegenprobe „verfälschte Prüfsumme" des Plans trägt für diese Datei nur beim Erstbezug (Verifier). | [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 1 | `gradle/wrapper/gradle-wrapper.properties` · `distributionSha256Sum=` | ja — Mutationsprobe | Prüfsumme wirkt nur beim Abruf |
| F-7 | INFO | Die Umgebung kann den Lauf weiter verstellen: Mit `GRADLE_OPTS=-Dorg.gradle.dependency.verification=off` blieb `make test` trotz verfälschter Prüfsumme grün. Der Skriptkopf nennt allein `JAVA_HOME`, `GRADLE_USER_HOME` und `VIPER_HOME` als nicht gelesen. | Maintainability | `tools/repo/gradle.sh` · „der Umgebung werden nicht gelesen" | ja — Mutationsprobe | Umgebungsvariable hebt eine Prüfung auf |
| F-8 | INFO | Ein Verzeichnis mit `build.gradle.kts`, das `settings.gradle.kts` nicht nennt, wird nicht gebaut; ein roter Test darin ließ `make test` grün. Kein Gate hält Verzeichnisse und Matrizen gegeneinander (Hinweis für slice-004). | `SPEC-107`, `SPEC-110` | `settings.gradle.kts` · „Ein neues Artefakt ist hier eine Zeile und ein Verzeichnis" | ja — Mutationsprobe | Modul außerhalb der Modulliste bleibt unbemerkt |
| F-9 | INFO | Gebaut wird allein mit einer Kotlin-Version; die vorherige Minor-Version aus `SPEC-199` kommt weder im Build noch im Plan vor. Zuständig: Verifier bzw. Planner. | `SPEC-199`, [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) | `gradle/libs.versions.toml` · `kotlin = "2.4.21"` | nein | Matrixachse ohne Träger |

### Failure-Szenarien zu HIGH und MEDIUM

- **F-1:** Das Verzeichnis `jdk21-21.0.13.1` im Werkzeugverzeichnis enthält nach Handeingriff oder Fehlablage eine
  andere 21er-JDK. `make gates` bleibt grün und belegt ein Ergebnis mit einem nicht gepinnten Werkzeug. Eine falsche
  Hauptversion fängt dagegen die Toolchain-Auflösung (Probe rot). Eine falsche Patch-Version ist nicht probiert; die
  Grenze nennt das Skript selbst.
- **F-1, Rangfrage:** `SPEC-487` Anm. 4 sagt „ein Gate vergleicht sie nicht", `AGENTS.md` §3.1 „noch nicht". Beides
  hebt die Folgepflicht der angenommenen ADR nicht auf, die Spezifikation steht aber im Rang über ihr. Ob das Gate
  nachzuliefern oder die Pflicht per Folge-ADR zu ändern ist, entscheidet nicht der Reviewer; bei Widerspruch des
  Implementers geht F-1 an den Architect.
- **F-2:** Ein Tippfehler oder eine Umbenennung veröffentlicht `blf-micronaut` für Java 21, das sein Framework nach
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) nicht lädt. Den Ziel-Nachweis führt allein der Test in
  `blf-api`, und er liest die eigene Testklasse.

## Proben

Alle Mutationen in einem Klon im Scratchpad; Werkzeugverzeichnis über `.harness/state/tools`.

| Probe | Ergebnis |
|---|---|
| `make test` im Repository und im Klon | grün |
| `env -i`, Netz-Namespace mit Loopback | grün, 53 Tasks ausgeführt |
| Netz-Namespace ohne aktives Loopback | Gradle startet nicht (keine Wildcard-IP); mit Loopback grün |
| `JAVA_HOME`, `GRADLE_USER_HOME`, `VIPER_HOME` auf nicht vorhandene Pfade | grün (werden nicht gelesen) |
| Roter Test in `blf-api` und in `open-iam-access` | rot |
| `default=25` | rot (Class-Version) |
| Testquelle ohne Testfall | rot |
| Verfälschte Prüfsumme in `verification-metadata.xml` | rot |
| Verfälschte Wrapper-JAR-Prüfsumme | rot, Exit 2 |
| Verknüpfung oder JDK fehlt | rot, Meldung mit Verweis auf `.viper.sh` |
| Falsche Hauptversion im JDK-Verzeichnis | rot |
| Wrapper-JAR gegen das JAR in der Distribution 9.9.3 | gleiche SHA-256 |
| `shellcheck` auf `tools/repo/gradle.sh` und `.viper.sh` | ohne Befund |
| Verbliebene Gradle- oder Kotlin-Daemons nach den Läufen | keine |

Nicht geprüft: `.viper.sh` ausgeführt; `make build-fetch` mit leerem Gradle-User-Home (Netz), also auch nicht die
Vollständigkeit von `verification-metadata.xml` für einen Erstbezug; `make build-checksums`; IDE-Aufruf der
Entwicklerdokumentation.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `settings.gradle.kts` | geprüft, ohne Befund außer F-8: 42 Projekte, Namen und Verzeichnisse passen zu Matrizen und `SPEC-279` |
| `blf/**/build.gradle.kts` | geprüft, ohne Befund: jede Kante innerhalb `SPEC-107`, keine IAM- oder Technik-Abhängigkeit (`SPEC-061`) |
| `iam/**/build.gradle.kts` | geprüft, ohne Befund: jede Kante innerhalb `SPEC-110` |
| `blf/core/blf-api/src/test/` | geprüft, ohne Befund außer dem Bezug in F-2; keine Suppression |
| `build-logic/`, `gradle.properties`, `gradle/` | geprüft; F-2, F-6, F-9; feste Versionen, Prüfsummen vorhanden, Signaturprüfung aus |
| `tools/repo/` | geprüft; F-1, F-3, F-5, F-7; Quoting und Exit-Codes ohne Befund; Programme im Inventar |
| `repo.mk` | geprüft, ohne Befund: `test` in `GATE_CHECKS`, je Target eine Zeile in §Sensors |
| `.viper.sh` | statisch geprüft, ohne Befund: gibt nichts über Umgebungsvariablen weiter, Ort über die Verknüpfung |
| `harness/README.md`, `README.md`, `README.de.md` | geprüft, ohne Befund (ADR-Statusangabe: 6 Accepted, 57 Proposed) |
| `docs/developer/` | geprüft, ohne Befund außer den Grenzen aus F-3 und F-6 |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund |
| Suppression, `git mv`, Commit-Kennungen | geprüft, ohne Befund |
| Port- und IAM-Domain-Module | nicht umgesetzt wegen [ADR-0008](../plan/adr/0008-generischer-framework-kern.md); kein Befund |
| `LH-*`-Bezug: [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | Modulorte geprüft; Publikation laut Plan §1 nicht Teil |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Fällige Folgepflicht einer ADR ohne Träger · Konfigurationsschlüssel ohne Abgleich
fällt still auf den Default · Zusage eines Wächters gilt am Rand nicht · Plan widerspricht sich selbst · Skript
verlangt mehr als die zugesagte Mindestversion

## Verdikt

**Merge-blockierend:** ja (F-1, F-2). Projektkanten, roter Test und netzloser Lauf halten den Proben stand.

**Übergabe:** Findings an den Implementer; F-1 bei Widerspruch an den Architect. Die Finding-Klassen gehen in die
Slice-Closure §7. DoD- und Spec-Konformität prüft der Verifier.

## Nachschau

**Gegenstand:** Commits `8027709` und `4458109` · **Datum:** 2026-12-01 · Proben in Klonen im Scratchpad.

### Frühere Findings

| ID | Stand | Beleg |
|---|---|---|
| F-1 | behoben | `make build-tools-verify` steht in den Gates. Falsche Patch-Version der JDK, falsche `shellcheck`-Version, fehlendes Werkzeug und Eintrag ohne Prüfweg: Exit 1; fehlerhafte oder leere Pin-Datei und fehlende Verknüpfung: Exit 2 |
| F-2 | behoben | `blf-micronault=25` und `blf-bom=25` brechen den Build. Eine gelöschte Zeile `blf-micronaut=25` bleibt grün: den Wert selbst hält kein Test |
| F-3 | behoben | Anderer Pfad auf erreichbarem Host: `ConnectException` am geschlossenen Port, kein Abruf |
| F-4 | behoben | Plan §3 führt nur den Ort von `blf-model` als umgesetzt |
| F-5 | behoben | Das Argument-Array ist nie leer; nicht mit alter Bash ausgeführt |
| F-7 | behoben | `GRADLE_OPTS`, `JAVA_OPTS`, `JAVA_TOOL_OPTIONS`, `JDK_JAVA_OPTIONS`, `_JAVA_OPTIONS` mit abgeschalteter Prüfung: jeweils rot |
| F-6, F-8, F-9 | mit Träger | Grenze in `gradle.sh` und `SPEC-487`; Zeile in slice-004; Risiko in slice-003 §6 |

### Vorgaben des Nutzers

- **Werkzeugprüfung als Gate:** erfüllt; geprüft wird jeder Eintrag von `tools/repo/tool-pins.txt` und Gradle.
- **Vor jedem inhaltlichen Check, auch mit `make -j`:** für die Gate-Kette erfüllt. Mit falscher `shellcheck`-Version
  startete unter `make -j8 gates`, `make -k -j8 gates` und bei einzelnem Aufruf von `test`, `docs-check-host` und
  `baseline-verify` kein inhaltlicher Check. Außerhalb der Kette siehe N-1.
- **`build-fetch` ohne Tests:** erfüllt; ein roter Test mit Marker-Datei lief nicht, unter `make test` lief er.
- **`.viper.sh` installiert nur:** siehe N-3.

### `SPEC-487`

Geprüft, ohne Befund: Ordnung, Exit-Codes des Skripts, Netzlosigkeit und Grenzen passen zum Verhalten; die Historie hat
ihre Zeile; keine ADR und kein Slice genannt. Über `make` erscheint jeder Fehler als Exit 2 von `make`.

### Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | `make docs-check` lief bei falscher Werkzeugversion mit Exit 0 ohne jede Werkzeugprüfung; ebenso stehen die `doc-*`-Targets außerhalb der Ordnungskanten. Der Sensor-Text sagt „ein inhaltlicher Check, einzeln aufgerufen, fährt sie ebenso zuerst". | Vorgabe des Nutzers, `SPEC-487` | `harness/sensors/environment-check.md` · „ein inhaltlicher Check, einzeln aufgerufen" | ja — Mutationsprobe | Zusage weiter als ihre Durchsetzung |
| N-2 | LOW | Die Gates brauchen jetzt alle gepinnten Werkzeuge, auch Maven, `shellcheck` und `bats`; §Safety nennt weiter nur „für `make test` die gepinnten JDKs". | Maintainability | `harness/README.md` · „für `make test` die gepinnten JDKs" | nein | Doku nach neuem Gate nicht nachgezogen |
| N-3 | INFO | `.viper.sh` ist bis auf einen Kommentar unverändert und vergleicht beim Einrichten weiter Versionen; `SPEC-487` sagt das so. Heißt „installiert nur" auch „prüft nicht", ist die Vorgabe offen. Zu klären mit dem Nutzer. | Vorgabe des Nutzers | `.viper.sh` · „Zusage: Exit 0 nur, wenn jedes Werkzeug" | nein | Auslegung einer Vorgabe offen |

**Offen, nur genannt:** `AGENTS.md` §3.1 sagt weiter „ein Gate dafür gibt es noch nicht" und führt
`make build-tools-verify` nicht. Die Änderung braucht die Zustimmung des Nutzers.

### Verdikt der Nachschau

Aus dem Review blockiert nichts den Abschluss des Slice: kein offenes HIGH oder MEDIUM. N-1 bis N-3 und `AGENTS.md`
§3.1 gehören mit Ausgang in die Closure-Notiz. Die DoD prüft der Verifier.
