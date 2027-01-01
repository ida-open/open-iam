# Belege zu ADR-0245

Lauf am 2026-12-31 mit a-check v0.29.1
(`ghcr.io/pt9912/a-check@sha256:3db82928cae6196906412efcd598795778568d8fe1416d1f2cb4f71abb86a77c`), ohne Netz, auf einer
Kopie des Stands `b70f1665f` mit dem Beispielbaum darüber.

## Zuordnung in `.a-check.yml`

Ein `id` am Eintrag geht `rule_ids` vor, darin gilt der erste passende Eintrag. Jeder der 15 Einträge unter
`constructs` trägt ein `id`: Port-Namen `HEX-05`, `AuditChainStore` `ARCH-NEG-29`, `AuditLog` `ARCH-NEG-30`,
Pseudonym-Schlüssel und Aufruf von `keys` `ARCH-NEG-11`, `ProcessStepPort` `HEX-03`, Deklaration und Nennung
eines Pakets der zweiten Rolle `HEX-01`, die vier Namen der JDK-Technik `HEX-02`, die zwei Sperrlisten der
Typmodule `SPEC-076.d`, Abgabe an einen Thread `ARCH-NEG-40`. Unter `shapes` trägt allein die
Sollform von `blf-model-tests` ein `id`, `SPEC-076`: Das Testprojekt liegt in der Schicht `werkzeug`, gehört aber nicht
zum Testkit. Dazu:

```yaml
rule_ids:
  - {from: iam-types, id: SPEC-076.d}
  - {from: werkzeug, rule: shape-unlisted, id: SPEC-076.h}
  - {from: iam-werkzeug, rule: shape-unlisted, id: SPEC-076.h}
  - {from: iam-domain, rule: shape-unlisted, id: SPEC-076.g}
  - {rule: shape-unlisted, id: SPEC-076}
  - {rule: shape-differs, id: SPEC-076}
  - {rule: shape-unused, id: SPEC-076}
  - {rule: layer-unassigned, id: SPEC-279.2}
  - {rule: forbidden-construct, id: HEX-03}
  - {from: iam-domain, rule: wrong-direction, id: SPEC-076.g}
  - {from: driven, id: HEX-04}
  - {from: iam-driven, id: HEX-04}
  - {from: adapter, id: HEX-03}
  - {to: adapter, id: HEX-01}
  - {rule: wrong-direction, id: HEX-01}
  - {rule: app-impurity, id: HEX-02}
  - {rule: port-impurity, id: HEX-02}
  - {from: app, id: HEX-01}
  - {from: port, id: HEX-01}
```

Die letzten beiden Einträge fangen die Regeln, die heute kein Beispiel auslöst (etwa `port-locality`).

## Ergebnis

107 Befunde, alle mit Kennung (61 Regel, 38 Fall, 8 allein `SPEC-076`), Exit 1; die Multimenge `pfad:zeile: regel` ist
die ohne Kennungen (ausgenommen die Zeilennummer von B39, die auf die Regelzeile in `.a-check.yml` zeigt). Der Baum
ohne Beispiele: 0 Befunde, Exit 0.

Probe für die Deklaration: Eine Klasse im Paket `io.github.pt9912.openiam.blf.policy.adapter.driving` in `blf-policy`
ist `construct-leak` mit `HEX-01`. Eine fremde Projektkante in `blf-model-tests` ist `shape-unlisted` mit `SPEC-076`,
an `blf-testing` bleibt es `SPEC-076.h`. Bei Build-Dateien steht das Modul statt des Beispiels.

| Befunde | Beispiel | Regel | Kennung |
|---|---|---|---|
| 1 | B01 | `app-impurity` | `HEX-02` |
| 1 | B02 | `app-impurity` | `HEX-02` |
| 1 | B03 | `app-impurity` | `HEX-02` |
| 1 | B04 | `app-impurity` | `HEX-02` |
| 1 | B05 | `app-impurity` | `HEX-02` |
| 1 | B06 | `app-impurity` | `HEX-01` |
| 1 | B07 | `wrong-direction` | `HEX-01` |
| 1 | B08 | `lateral-adapter` | `HEX-03` |
| 1 | B09 | `lateral-adapter` | `HEX-04` |
| 1 | B10 | `construct-leak` | `HEX-05` |
| 1 | B13 | `app-impurity` | `HEX-02` |
| 1 | B15 | `wrong-direction` | `SPEC-076.g` |
| 1 | B16 | `wrong-direction` | `HEX-04` |
| 1 | B17 | `app-impurity` | `HEX-02` |
| 1 | B17 | `construct-leak` | `HEX-02` |
| 3 | B18 | `construct-leak` | `SPEC-076.d` |
| 1 | B19 | `construct-leak` | `HEX-01` |
| 1 | B20 | `forbidden-construct` | `HEX-03` |
| 1 | B21 | `forbidden-construct` | `HEX-03` |
| 1 | B22 | `forbidden-construct` | `HEX-03` |
| 1 | B23 | `forbidden-construct` | `HEX-03` |
| 1 | B24 | `forbidden-construct` | `HEX-03` |
| 1 | B25 | `forbidden-construct` | `HEX-03` |
| 1 | B26 | `forbidden-construct` | `HEX-03` |
| 1 | B27 | `app-impurity` | `HEX-02` |
| 1 | B29 | `construct-leak` | `HEX-05` |
| 12 | B32 | `construct-leak` | `HEX-05` |
| 3 | B33 | `construct-leak` | `ARCH-NEG-29` |
| 3 | B34 | `construct-leak` | `ARCH-NEG-30` |
| 1 | B35 | `construct-leak` | `ARCH-NEG-29` |
| 1 | B35 | `construct-leak` | `ARCH-NEG-30` |
| 1 | B39 | `shape-unused` | `SPEC-076` |
| 2 | B40 | `construct-leak` | `ARCH-NEG-40` |
| 8 | B42 | `construct-leak` | `ARCH-NEG-11` |
| 7 | B43 | `construct-leak` | `HEX-03` |
| 1 | B43 | `forbidden-construct` | `HEX-03` |
| 5 | B44 | `import-unlisted` | `SPEC-076.d` |
| 2 | B45 | `layer-unassigned` | `SPEC-279.2` |
| 20 | B47 | `construct-leak` | `ARCH-NEG-11` |
| 1 | blf-api | `shape-unlisted` | `SPEC-076` |
| 1 | blf-archive-postgresql | `shape-unlisted` | `SPEC-076` |
| 1 | blf-catalog | `shape-unlisted` | `SPEC-076` |
| 2 | blf-testing | `shape-unlisted` | `SPEC-076.h` |
| 1 | open-iam-access | `shape-unlisted` | `SPEC-076` |
| 1 | open-iam-access-types | `shape-unlisted` | `SPEC-076.d` |
| 1 | open-iam-governance | `shape-unlisted` | `SPEC-076` |
| 1 | open-iam-identity-types | `shape-unlisted` | `SPEC-076.d` |
| 1 | open-iam-provisioning | `shape-unlisted` | `SPEC-076` |
| 1 | open-iam-provisioning-types | `shape-unlisted` | `SPEC-076.d` |
| 1 | open-iam-testing | `shape-unlisted` | `SPEC-076.h` |
| 1 | referenzanwendung | `shape-differs` | `SPEC-076` |

## Dauer und Berichtsform

Drei Läufe je Fall nacheinander auf dem Baum, ein Lauf je Berichtsform auf den Beispielen, unter Fremdlast:

| Fall | Dauer |
|---|---|
| Baum mit Kennungen | 6,5 bis 7,0 s |
| Baum ohne Kennungen | 6,8 bis 7,0 s |
| Beispiele, Text | 6,9 s |
| Beispiele, `--format json` | 6,4 s |
| Beispiele, `--format junit` | 6,4 s |

`--format json` schreibt ein Dokument mit `schema: a-check-report/1`, `exit_code`, `scanned`, `summary`, `findings` und
`notices` auf stdout und nichts auf stderr. Es führt weder `gate` noch `status`, `commit` oder `artifactDigest`.
