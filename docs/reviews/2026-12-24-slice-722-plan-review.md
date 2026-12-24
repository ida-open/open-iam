# Review-Report: slice-722, Plan vor dem Bau — 2026-12-24

**Review-Art:** Plan — gegen Lastenheft, Spezifikation, Sicht und den Bestand im Code.

**Gegenstand:** slice-722 in `open/`, gelesen auf `main` `7daef8f91`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d)
- SPEC-119 Nr. 3, SPEC-139, SPEC-483, SPEC-542 Anm. 10, `PROV-E2E-003`, Sicht zu `resumeTarget`
- [ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md)
- Port, Szenarien, Fixture, Double und Verletzungskatalog von `ProvisioningOrderPort`; slice-512
- `AGENTS.md` (Hard Rules)

**Belege:** Alles gelesen, kein Test und kein `make`-Lauf gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| P-1 | MEDIUM, blockiert | WA-1 und WA-3 verlangen Belege, die der Vertragsfall nicht sehen kann. Port und Fixture zeigen kein `PROVISIONING_DECISION`, und `ErrorCode` führt `PROVISIONING_RESUME_REJECTED` nicht; beides nennt `POR-SC-07` schon als Grenze (`NO_RESUME`). Die DoD „WA-1 bis WA-3 sind grün“ wäre so nicht erfüllbar. | SPEC-119 Nr. 3 d), SPEC-483 Nr. 6 c) | §3 · „je ein `PROVISIONING_DECISION`“, „`REJECTED` mit `PROVISIONING_RESUME_REJECTED`, erfasst“ | ja, `make test` | Zelle auf falscher Teststufe |
| P-2 | MEDIUM, blockiert | Der Teilfall von WA-2 „Auftrag mit dem Code `CONNECTOR_PERMANENT_FAILURE`“ ist nicht herstellbar: `OrderSeed` hat kein Feld für `lastErrorCode`, das Double liefert dort immer `null`. Der Bestand führt den Code stattdessen als Grund, was SPEC-139 nicht kennt, und nennt von den zwölf übrigen Gründen nur vier. | SPEC-139, SPEC-483 Nr. 6 | §3, WA-2; `ResumeTargetScenarios.kt` · `outsideTheSet` | ja, `make test` | Zelle nicht herstellbar |
| P-3 | MEDIUM, blockiert | Die Mutation von WA-3 ist schon heute rot, über den überholten Auftrag mit `RETRIES_EXHAUSTED` (`SUPERSEDED_RESUMED`). Eine Umsetzung, die nur überholte Aufträge mit `TRANSPORT_NOT_SECURED` aufnimmt, hat keine Mutation. Für WA-1 und WA-2 nennt der Plan keine Einträge im Katalog. | SPEC-119 Nr. 3 d) | §3, WA-3, Spalte „Rote Mutation“ | ja, `make test` | Tragende Stelle ohne Fall |
| P-4 | MEDIUM, blockiert | Zwei Dokumente fehlen in der Dateiliste und nennen weiter nur `RETRIES_EXHAUSTED`: die Anleitung für Betreiber und die Sicht, dort im Diagramm und im Text. Eine Person mit abgelaufenem Zertifikat fände die gemeinsame Wiederaufnahme nicht, und die Sicht widerspricht der Spezifikation. | SPEC-483 Nr. 6; DoD „Doku-Update“ | `docs/user/ziele-und-quellen.md`, Schritt 3 unter „Entscheiden“; `spec/architecture.md`, Abschnitt zu `resumeTarget` | ja, `grep RETRIES_EXHAUSTED` | Nachzuziehende Datei fehlt |
| P-5 | LOW | „Der Operator hat den Bau nicht freigegeben“ stimmt laut Auftrag nicht mehr. | Auftrag vom 2026-12-24 | §1, Herkunft | nein | Plan veraltet |
| P-6 | INFO | Für `harness/README.md` ist keine Änderung nötig: Die Zeilen von `make test` und `make contract-test` nennen die Menge von `resumeTarget` nicht. Bleibt sie aus, ist das kein Mangel. | `AGENTS.md` §4 | §3, letzte Zeile der Dateiliste | — | — |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **P-1 bis P-3:** Zellen in §3 ersetzt durch:

  | Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
  |---|---|---|---|
  | WA-1 Menge | `SPEC-483` Nr. 6, `POR-SC-07` | Aufträge eines Ziels in `QUARANTINED` mit `RETRIES_EXHAUSTED` und mit `TRANSPORT_NOT_SECURED`, beide mit Zählern über 0: je `RESUMED` ohne Code, `RECONCILING`, beide Zähler 0, Version um eins höher | Neu `SET_ONLY_RETRIES_EXHAUSTED`: allein `RETRIES_EXHAUSTED` zählt |
  | WA-2 Übrige Gründe | `SPEC-483` Nr. 6, `POR-SC-07` | Je ein Auftrag mit jedem der zwölf übrigen Gründe der Tabelle in `SPEC-139`: unverändert, nicht genannt. `CONNECTOR_PERMANENT_FAILURE` entfällt dort als Grund, es ist ein `ErrorCode` | Neu `SET_ALL_PERMANENT_REASONS`: jeder Grund mit dem Audit-Ergebnis `PERMANENT_FAILURE` zählt; Bestand `SET_IGNORES_REASON` |
  | WA-3 Überholt | `SPEC-119` Nr. 3 d), `POR-SC-07` | Überholter Auftrag mit `TRANSPORT_NOT_SECURED`: bleibt unverändert `QUARANTINED`, die Antwort nennt ihn mit `REJECTED` | Neu `SUPERSEDED_TRANSPORT_RESUMED`: allein dieser wird aufgenommen; Bestand `SUPERSEDED_RESUMED` |

  Darunter: „Die drei neuen Verletzungen stehen in `BatchDefect` und in `ProvisioningOrderCatalog.batches`, je mit
  genau `POR-SC-07`. Grenze der Teststufe: `PROVISIONING_DECISION` und der Code `PROVISIONING_RESUME_REJECTED` sind am
  Vertrag nicht beobachtbar (Grenze `NO_RESUME` von `POR-SC-07`); beides belegt `PROV-E2E-003` in slice-512.“

- **P-1:** Satztabelle, die Zeilen zu `SPEC-119` Nr. 3 d) ersetzt durch:

  | Stelle | Ausgang |
  |---|---|
  | `SPEC-119` Nr. 3 d), Menge und Wirkung am Auftrag | WA-1, WA-2 |
  | `SPEC-119` Nr. 3 d), überholter Auftrag bleibt, `REJECTED` | WA-3 |
  | `SPEC-119` Nr. 3 d), `PROVISIONING_DECISION` mit `RESUMED` und `REJECTED`, Code `PROVISIONING_RESUME_REJECTED`, zuerst lesen | slice-512, `PROV-E2E-003` |

- **P-3, P-4:** Dateiliste in §3, die Zeile zum Double ersetzt und zwei Zeilen ergänzt:

  | Datei / Komponente | Änderungs-Art | Begründung |
  |---|---|---|
  | `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryOrderBatch.kt`, `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderCatalog.kt` | update | Menge des Doubles, drei neue Verletzungen |
  | `docs/user/ziele-und-quellen.md` | update | Schritt 3 unter „Entscheiden“: auch `TRANSPORT_NOT_SECURED`, nachdem die Ursache behoben ist |
  | `spec/architecture.md` | update | `resumeTarget`, Diagramm und Text: beide Gründe wie in `SPEC-483` Nr. 6 |

- **P-5:** letzter Satz der Herkunft: „Der Operator hat den Bau am 2026-12-24 freigegeben.“

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lastenheft | Kein Widerspruch: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) sieht die gemeinsame Wiederaufnahme mehrerer Aufträge vor; der dauerhafte Fehler bleibt |
| [ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) | Kein Widerspruch: Sie überlässt die Frage ausdrücklich dem Lastenheft. Keine Zeile ihrer Fitness Function trifft diesen Slice |
| Signaturstand der Ports | Bleibt gleich; am Port ändert sich nur das KDoc |
| Vertragskennungen | Keine neue nötig, alle Zellen liegen in `POR-SC-07`; `ViolationTests` liest `BatchDefect` vollständig |
| E2E an der Closure | Kein Auslöser nach SPEC-542 Anm. 10 Nr. 7 |
| Integrationsstempel | Können durch die Änderung in `open-iam-api` ungültig werden; die DoD deckt das ab |
| Berechtigung, eigene Person, leere Menge, Lesbarkeit | Hängen nicht am Grund; der Bestand in `POR-SC-08` bis `POR-SC-10` reicht |
| Parallele Slices | slice-578, slice-696 und slice-726 nennen die beiden Dateien aus der Startbedingung nicht |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zelle auf falscher Teststufe · Zelle nicht herstellbar · Tragende Stelle ohne Fall ·
Nachzuziehende Datei fehlt · Plan veraltet

## Verdikt

Der Schnitt ist richtig und baubar, der Plan in der gelesenen Fassung **noch nicht startbereit**. Mit dem Wortlaut zu
P-1 bis P-4 ist er es; wird er unverändert übernommen, braucht es keine Nachschau.
