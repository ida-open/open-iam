# Verifikation slice-104: Paketnamen je Modul und Ort der Pins in AGENTS.md — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) mit
[LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung).
Gegenstand sind die drei Commits `5750a237` (Tabelle in `SPEC-279` Nr. 2 f)), `0f8a5d85` und `1fcd4dea`
(`AGENTS.md` §3.1).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage der Commit-Nachrichten ist ohne eigenes
Lesen oder eigenen Lauf übernommen. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist `make docs-check-host`.

**Stand:** `1fcd4dea`, zugleich `origin/main`. Arbeitsbaum detached, nach den Läufen sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Beide Liefer-Punkte sind im Stand erfüllt; die Tabelle deckt sich mit dem Quelltext. Offen bleiben die
Punkte „ohne zu zählen“ (Review, Gegenlesung des Architect, Closure-Notiz, Ausgänge aus §6).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 0 | 3 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Tabelle Modul → Basispaket in `specification.md` bei `SPEC-279` Nr. 2 | steht als Nr. 2 f), 16 Zeilen mit Paket, dazu Sammelzeilen „kein Code“ | ja |
| (1) | Zeilen aus dem Code gelesen | Je Verzeichnis mit `src/` und Kotlin-Dateien unter `src/main` das kürzeste `package` gelesen: alle 16 Module der Tabelle decken sich wörtlich (`blf-api` … `blf-persistence-postgresql`, `open-iam-api`, `-domain`, `-identity`, `-access`, `-provisioning`, `-connector-keycloak`, `referenzanwendung`) | ja |
| (1) | je Modul der Settings-Liste mit Quelltext eine Zeile | Außer den 16 liegt unter keinem Settings-Modul Kotlin-Quelltext (`find … -name src`; die übrigen Treffer sind Belege unter `docs/plan/adr/belege/`, Beispielbäume und `tools/repo/solid`, keine Module); jedes Modul der Settings-Liste steht in der Tabelle, die `connector-*` und `source-*` über die Sammelzeile | ja |
| (1) | Module ohne Code „kein Code“ | Zeilen für `blf-archive-postgresql`, `-security-oidc`, `-testing`, Starter/Micronaut/Temporal, Messaging, OTel, `open-iam-governance`, `*-types`, `connector-*`/`source-*`, BOMs; keines davon hat Quelltext | ja |
| (1) | `SPEC-201` bleibt gültig, Tabelle widerspricht nicht | `SPEC-201` unverändert („Basispaket gleich der Group-ID“); Nr. 2 f) setzt „unter der Group-ID“, alle Pakete beginnen mit `io.github.pt9912.openiam` | ja |
| (1) | Spec nennt keinen Slice, keine ADR | Hinzugefügte Zeilen der drei Commits: 0 Treffer für `slice-`, `wave-`, `ADR-`, Hash; Historie-Zeile `2026-12-03 \| Basispaket je Modul …` hat zwei Zellen wie der Kopf | ja |
| (2) | `AGENTS.md` §3.1 nennt die Build-Konfiguration als vierten Ort | Absatz nennt `d-check.mk`, `tools/repo/tool-pins.txt`, die Inventare und die Build-Konfiguration mit `gradle/libs.versions.toml`, `gradle/jvm-targets.properties`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/verification-metadata.xml`; alle vier Dateien liegen, ebenso `tools/repo/tool-pins.txt` und `tools/repo/environment-inventory.txt` | ja |
| (2) | Absatz zu `verification-metadata.xml` unberührt | Diff `0f8a5d85`, `1fcd4dea` berührt nur den ersten Absatz | ja |
| (2) | Architect liest gegen | Kein Beleg im Stand | nein (offen) |
| — | `jvm-targets.properties` zusätzlich genannt | Über den Wortlaut der DoD hinaus (`1fcd4dea`); die Datei existiert und trägt JDK-Versionen. Vorgabe-Wortlaut ist „…“, keine Abgrenzung dagegen | ja, INFO |
| — | `make gates` und `make docs-check` grün | `make docs-check-host` Exit 0, 719 Dateien, 0 Befunde, `linelength` ohne Befund; `make gates` nicht gefahren (nur Doku-Änderung, Doku-Weg) | teils |
| — | Review mit Architect als Gegenleser | kein Report `docs/reviews/*slice-104*` außer diesem | nein (offen) |
| — | Closure-Notiz mit Lerneintrag | §7 „wird bei Closure gefüllt“ | nein (offen) |
| — | Risiken aus §6 mit Ausgang | beide ohne Ausgang; der Code zeigt, dass beide entfallen (ein Basispaket je Modul, Tabelle bei `SPEC-279`, keine neue Nummer) | nein (offen) |

## Plan gegen Code

- §3: `spec/specification.md` (`SPEC-279`) und `AGENTS.md` §3.1 geändert, wie geplant. Im Diff seit `5750a237~1` liegen
  zusätzlich Roadmap und der Plan von slice-108 (zwei Dateien, andere Commits); nicht Gegenstand.
- „Ausdrücklich NICHT“ (§1): kein Code verschoben oder umbenannt, kein Gate für Paketnamen, keine weitere Hard Rule;
  die Tabelle fordert Pakete, die der Code trägt (keine Abweichung). Keine DoD-Zeile sagt zu, was dort steht.
- „Benannt statt gebaut“: Der Paketnamen-Wächter bleibt ungebaut; die Tabelle behauptet keine Prüfung („Stand des
  Quelltexts“).
- Durchstich-Belege nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind
  nicht verlangt: Die Änderungen liegen in `spec/` und `AGENTS.md`, beide Markdown.

## Straten und Zeilenlänge

- Hinzugefügte Zeilen der drei Commits: keine über 120 Zeichen; Gate `linelength` grün.
- Straten-Regel: kein ADR, Slice, Welle oder Hash in den hinzugefügten Spec-Zeilen.

## Befunde

**HIGH, MEDIUM, LOW:** keine.

**INFO**

- **N-1 Wortlaut der Regel.** Nr. 2 f) leitet das Paket aus dem Artefaktnamen ab („Group-ID, dann `blf` oder `iam`, …“)
  und gilt als Regel für künftige Module; dass sie für ein Modul, das später abweicht, bindend ist, sagt der Text mit
  „Stand des Quelltexts“ nicht. Keine Zusage der DoD verlangt mehr.
- **N-2 Zusatz `jvm-targets.properties`.** Über die DoD hinaus, ohne Widerspruch zu §1.
- **N-3 Offene Nebenpunkte.** Review, Gegenlesung durch den Architect für die geänderte Hard Rule, Closure-Notiz und
  Ausgänge sind vor `done/` zu liefern.

## Grenzen dieser Verifikation

- `make gates` nicht gefahren; `make docs-check-host` brauchte im Arbeitsbaum die verlinkte Werkzeugablage
  (`.harness/state`, ignoriert).
- Die Pakete sind gegen das jeweils kürzeste `package` unter `src/main` gelesen, nicht gegen jede Datei; Unterpakete
  (zweite Rolle nach a)) sind nicht einzeln geprüft.
- Das Lastenheft ist nicht neu bewertet.
