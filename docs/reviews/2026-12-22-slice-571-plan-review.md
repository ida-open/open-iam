# Review-Report: slice-571 — 2026-12-22

**Review-Art:** Plan — geprüft gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** slice-571 (Plan), Commit cdd2b1f17 auf dem Zweig `plan-start`; der spätere Commit 50706eb2a ergänzt
allein die Reihenfolge zu slice-582 und ändert an den Befunden nichts

**Skill:** `.harness/skills/reviewer.md` @ Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Plan slice-571; slice-448 §1; Festlegungen F50, F52, F54 bis F57 und F65 bis F69 in slice-558 §3
- Pläne und Arbeitsbäume von slice-566, slice-317 und slice-302, auch nicht committete Änderungen; Plan slice-075
- SPEC-441 Nr. 2, 4 bis 7 und 9, SPEC-256 Nr. 1 a) und 7, SPEC-388 Nr. 7 e), SPEC-401 Nr. 3 c), SPEC-446 Nr. 3,
  SPEC-542 Anm. 10 Nr. 6 und 7
- Hauptcode und Tests von `blf-persistence-postgresql`, `blf-testing`, `ProcessKernel` mit `ProcessKernelTest`
- `AGENTS.md` (Hard Rules)

Alle Befunde stammen aus dem Lesen. Es lief kein Gate, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | §3 lässt die Vorlagen `*-vorher` unverändert, obwohl `contract_object` in `registryStoreTypes` ein Attribut mit `TOKENIZED` bekommt. Fünf dieser Vorlagen leitet `DdlFixtureQuellen` aus demselben Snapshot ab: `upgrade-vorher`, `berechnungsstand-vorher`, `prozessaktivierung-vorher`, `urheberstaende-vorher`, `urhebervertrag-vorher`. Bleiben sie stehen, ist `DdlFixtureTest` rot („gleicht dem Fixture Byte für Byte“). In den Upgrade-Fällen fehlt der Tabelle außerdem die Spalte, die der Speicher schreibt. | SPEC-542 Anm. 10 Nr. 8 a); DoD „`make gates` grün“ | slice-571 §3, Zeile `DdlFixtureQuellen.kt` | ja — `make test`, `make integration-test-blf-persistence-postgresql` | Planaussage widerspricht dem Bestand |
| F-2 | MEDIUM | §3 nennt `RegistryStoreTestTypes.kt` der Referenzanwendung nicht. `DdlFixtureCoreTest` vergleicht dessen Typen mit `registryStoreTypes`; ohne dasselbe Attribut dort ist `make test` rot. Die Datei liegt unter `referenzanwendung/`, damit laufen an der Closure alle E2E-Targets sicher. Die DoD führt sie nur als möglichen Fall. | SPEC-542 Anm. 10 Nr. 6 b) und 7 | slice-571 §2 Gate-Zeile, §3 Datei-Tabelle | ja — `make test` | gekoppelte Datei fehlt im Plan |
| F-3 | MEDIUM | Zelle 21: Die Mutation „Ende als `UNAVAILABLE`“ bleibt grün. `finishStepFailure` unterscheidet nur `OUTCOME_UNKNOWN`; `CONFLICT` und `UNAVAILABLE` ergeben beide `RETRY` mit einem gezählten Versuch ohne Code. Der Fall in `ProcessKernelTest` prüft genau das und sieht die Art nicht. DoD 2 ist mit dieser Mutation nicht erfüllbar, und `blf-process` ist ausgeschlossen. | SPEC-441 Nr. 2 e); DoD 2 | slice-571 §3 Zelle 21 | ja — Mutation in `applyWithRights` | Mutation ohne beobachtbare Wirkung |
| F-4 | LOW | `PostgresAbortedTransactionTest` fehlt in §3. Sein Fall zur Abbruchrichtung im Lesegang der Policy erwartet für `23505` den Abbruch und stützt sich auf `classify`. Nach Nr. 17 ist `23505` beim Lesen `POLICY_UNAVAILABLE`, und die Transaktion bleibt fortsetzbar. §6 nennt `PostgresPolicyBudget` als Risiko, aber nicht das Soll. | SPEC-388 Nr. 7 e), SPEC-441 Nr. 2 h) (5) | slice-571 §3, §6 | ja — `make test` | Folge ohne Zelle |
| F-5 | LOW | Nr. 6 in §3 sagt pauschal „Ein unpassender Wert ist eine Ausnahme“. Die Festlegung nennt nur drei Programmfehler. Ein Wert im falschen Datentyp gehört nicht dazu; `PostgresRegisteredObjectStoreTest` erwartet dafür heute eine leere Seite (`Bool` am Textattribut `name`). Wörtlich gebaut kippt dieser Fall ohne Festlegung. | SPEC-441 Nr. 4 a) (3) | slice-571 §3, Zeile Nr. 6 | ja — `make test` | Plan weiter als die Festlegung |

### Fertiger Wortlaut

**F-1**, letzter Teil der Zeile `DdlFixtureQuellen.kt`, statt „Vorlagen eines Altstands (`*-vorher`) bleiben
unverändert“:

> Der Lauf schreibt jede Vorlage neu, deren Ableitung `registryStoreTypes` oder `standCauseTypes` liest:
> `referenzschema`, `urhebervertrag`, `upgrade-vorher`, `berechnungsstand-vorher`, `prozessaktivierung-vorher`,
> `urheberstaende-vorher` und `urhebervertrag-vorher`. Der Altstand ist dort das Fehlen von Modul- und
> Adaptertabellen, nicht ein älterer Testtyp. Unter `altformen/` und an den Migrationspaaren ändert sich nichts. Es
> ändert sich allein das Testschema; kein Produktschema, kein Upgrade.

**F-2**, neue Zeile in der Datei-Tabelle:

> | `referenzanwendung/src/test/` (`RegistryStoreTestTypes.kt`) | update | Nr. 6: dasselbe Attribut mit `TOKENIZED` wie
> in `registryStoreTypes`; `DdlFixtureCoreTest` hält beide gleich |

In der Gate-Zeile der DoD, statt „ändert er einen Auslöser …“:

> der Diff ändert mit `RegistryStoreTestTypes.kt` einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und die Closure fährt
> alle E2E-Targets nach Nr. 1 dort. Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der
> Implementer `make e2e-embedded` einmal zusätzlich vor dem Review; nach §3 ist das nicht der Fall.

**F-3**, Spalte „Rote Mutation“ der Zelle 21:

> Ende als `OUTCOME_UNKNOWN`; Ende ohne gezählten Versuch; Grenze um eins verschoben; Schleife ohne Grenze (mit
> Zeitgrenze des Falls)

Dazu ein Satz am Ende von „Nr. 21, vorhandener Fall“:

> Grenze: Ein Ende mit `UNAVAILABLE` hat am Schritt dasselbe Ergebnis wie eines mit `CONFLICT`; dass
> `applyWithRights` `CONFLICT` wirft, hält das Review.

**F-4**, `PostgresAbortedTransactionTest` in die Liste der PT-Testklassen und neue Zelle:

> | 17h | Lesegang der Policy endet beim Lesen mit `23505`; mit `55P03` | `POLICY_UNAVAILABLE`, Transaktion schreibt
> danach fest; Abbruch der Transaktion | U (`55P03` vorhanden, `23505` erwartet heute den Abbruch) | `23505` bricht ab;
> `55P03` bricht nicht ab |

In der Satztabelle: „`SPEC-388` Nr. 7 e): Fehler beim Lesen, der kein `CONFLICT` ist | Zelle 17h“.

**F-5**, Zeile Nr. 6 der Datei-Tabelle, statt „Ein unpassender Wert ist eine Ausnahme statt einer leeren Seite“:

> Die drei Programmfehler aus `SPEC-441` Nr. 4 a) (3) sind eine Ausnahme statt einer leeren Seite; ein Klartext in
> einem anderen Datentyp trifft bei einem Attribut ohne `TOKENIZED` weiter nichts

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang | geprüft, ohne Befund: drei Liefer-Punkte, alle elf Nummern verteilt; keine Änderung der Spezifikation |
| Sätze, Zellen, Stufen | geprüft bis auf F-3 bis F-5 ohne Befund: Jede genannte SPEC-Stelle hat eine Zelle oder eine begründete Ausnahme, jede Zelle eine Stufe und eine Mutation |
| Bestand Nr. 1, 5, 16, 17 | geprüft, ohne Befund: `check` nach `seal` im Adapter; die Prüfung von `limit` fehlt genau in den genannten Klassen, `RecordErasure` und Tresor prüfen schon; `PersistenceSettings` wirft `IllegalArgumentException`; `classify` führt `23505` allgemein |
| Bestand Nr. 3, 7, 19, 20 | geprüft, ohne Befund: Die als vorhanden genannten Fälle zu Vorrat, leerer Ergänzung, doppelter `relationId` und `DUE_*` stehen |
| Beleg Nr. 21 | geprüft, ohne Befund außer F-3: Fall, Zahl der Aufrufe, `RETRY`, ein Versuch und Tag stimmen; `applyWithRights` wirft `CONFLICT` |
| Aufrufer von `pageByValue` | geprüft, ohne Befund: im Hauptcode ruft außer Port und Adapter niemand; die Fälle in Integration und E2E übergeben passende Werte |
| Startbedingung | geprüft, ohne Befund: slice-557 liegt in `done/`. Der Zweig von slice-317 ändert bisher allein `blf-security`, der Produktabschnitt hat nicht begonnen |
| Überschneidungen | geprüft, ohne Befund: slice-566, slice-302 und slice-075 ändern keine Datei der Tabelle, auch nicht `RegistryStoreTestTypes.kt`. slice-566 ändert `ProcessKernel.kt` und `ProcessKernelTest.kt`; hier wird beides nur gelesen |
| Läufe | `make gates`, `make integration-test` und an der Closure alle E2E-Targets (F-2). Ein zusätzliches `make e2e-embedded` vor dem Review ist nicht nötig: Nr. 16 ändert allein die Ausnahme bei ungültigen Werten, nicht Start oder Verdrahtung |
| Schema und Upgrade | geprüft bis auf F-1 ohne Befund: kein Produktschema geändert, kein Upgrade nötig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Planaussage widerspricht dem Bestand · gekoppelte Datei fehlt im Plan · Mutation ohne
beobachtbare Wirkung · Folge ohne Zelle · Plan weiter als die Festlegung

## Verdikt

**Merge-blockierend:** ja — F-1, F-2 und F-3. Mit dem Wortlaut oben ist der Plan startreif; F-4 und F-5 halten den
Start nicht auf.

**Übergabe:** Findings gehen an den Planner (Plan-Defekt); die Finding-Klassen gehen in die Slice-Closure §7. Der
Report ersetzt keine Verifikation.
