# Review-Report: slice-743 — 2026-12-24

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-743 (Freigabeschlüssel der Installation übernehmen), Commit `1921cf893`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Vorgabe des Nutzers laut Auftrag: Entwicklungsdatenbanken werden neu angelegt, kein Upgrade-Target; Bau nach slice-446
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
- SPEC-336 Nr. 1 bis Nr. 5, SPEC-352 Nr. 1 und Nr. 6, SPEC-354, SPEC-357, SPEC-386 Nr. 6, SPEC-446 Nr. 3 und Nr. 5,
  SPEC-542 Anm. 10 Nr. 7, `SEC-36`, `SOLID-ZEIT-01`
- [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)
- `AGENTS.md` §3 (Hard Rules), §4 der Welle wave-004-kern
- Pläne zu slice-446, slice-712, slice-538, slice-522
- Code: `TenantAllowlist.kt`, `RulePackageCatalog.kt`, `PackageApprovals.kt`, `CatalogFixture.kt`,
  `AllowlistScenarios.kt`, `SatzWelt.kt`, `KatalogWelt.kt`, `PostgresUnitOfWork.kt`, `PostgresStores.kt`,
  `PostgresAuditLog.kt`, `DdlFixtureQuellen.kt`, `TenantAllowlistPostgresTest.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation. Aussagen zum Verhalten unter Nebenläufigkeit und zu
Mutationen folgen aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Installation fehlt der Schutz, den beim Mandanten der ausschließlich gesperrte Mandantensatz gibt; der Plan nennt keinen Ersatz. Für zwei Übernahmen genügt der Primärschlüssel. Eine Abweisung schreibt aber keinen Stand: Sie liest die `version` ohne Sperre (Isolation `READ COMMITTED`) und wartet erst am Kettenkopf. Schreibt eine andere Instanz dazwischen den nächsten Stand fest, steht das `REJECTED` hinter dessen `EXECUTED` und nennt die alte `version`. Verlangt ist die des weiter geltenden Stands. Keine Zelle prüft das. | SPEC-336 Nr. 1; SPEC-386 Nr. 6 | Plan §3, Dateitabelle Zeile 1 und Zelle I10; `TenantAllowlist.kt` · `requireActive`, `applyToActiveTenant`; `PostgresAuditLog.kt` · `lockHead` | ja — E2E mit angehaltener Übernahme | Schutz des Mandanten fällt für die Installation weg |
| F-2 | MEDIUM | Zelle I13 (b) ist so nicht baubar. „Ein neuer trägt“: Eine Unterschrift nimmt der Katalog nur an, wenn ihr Schlüssel schon im geltenden Stand steht; ein erstmals übergebener Schlüssel kann beim Aktivieren keine tragen. Außerdem fehlt der Fehlercode für den entfernten Schlüssel, und es fehlt, wo die Übernahme angehalten wird. Der Speicher des Fixtures kennt keine Isolation: Hält der Test sie nach dem Schreiben an, sieht die Aktivierung den neuen Stand auch ohne `ordered`, und die Mutation bleibt grün. | SPEC-336 Nr. 4 und Nr. 5; wave-004-kern §4; `SOLID-ZEIT-01` | Plan §3, Matrix, Zelle I13; `PackageApprovals.kt` · `admitted`; `CatalogFixture.kt` · `unitOfWork` | ja — Unit in `blf-catalog` | Zelle nicht baubar oder Mutation bleibt grün |
| F-3 | LOW | I10 erwartet an PostgreSQL „zwei Stände 1 und 2“. Eine Datenbank hat nur eine Installation, und `TenantAllowlistPostgresTest` nutzt die gemeinsame Datenbank des Laufs. Schon I4, I7 und I12 derselben Klasse erhöhen die `version`; das Ergebnis hinge an der Reihenfolge der Tests. Beim Mandanten legt jeder Fall einen eigenen an. | Maintainability (Ausführbarkeit der Matrix) | Plan §3, Matrix, Zellen I4, I7, I10, I12 (E2E); `TenantAllowlistPostgresTest.kt` · `url` | ja — `make e2e-embedded` | Fälle teilen sich einen Stand |
| F-4 | LOW | Der Teil-Vermerk der Szenarien nennt als Träger „wave-004-kern beim Anschluss der produktiven Übernahme“. Dieser Slice ist der Anschluss; danach zeigt der Vermerk auf Erledigtes. Die Datei fehlt in der Tabelle. | `AGENTS.md` §3.7 | Plan §3, Dateitabelle; `AllowlistScenarios.kt` · `SEEN` | nein — Review | Vermerk nennt erledigten Träger |
| F-5 | INFO | Die DoD macht die E2E-Läufe davon abhängig, ob der Diff einen Auslöser ändert. Der Slice ändert `referenzanwendung/`; die Läufe sind immer fällig. | SPEC-542 Anm. 10 Nr. 7 | Plan §2, Pflicht „Ändert der Diff einen Auslöser …“ | nein — Review | Bedingung ist immer erfüllt |

## Wortlaut

**F-1, §3, nach der Dateitabelle einfügen:**

> **Sperre der Installation:** Die Installation hat keinen Mandantensatz, den die Übergabe sperren könnte. Zwei
> Übernahmen trennt der Primärschlüssel `version`; die unterlegene endet mit Konflikt und beginnt neu. Eine Abweisung
> liest den geltenden Stand und sperrt danach den Schlüssel der nächsten `version` ausschließlich (`get` mit Sperre auf
> einen Schlüssel ohne Datensatz, `SPEC-446` Nr. 3 d)). Ist er inzwischen belegt, ist das ein Konflikt, und die
> Transaktion beginnt neu. Beide Wege nehmen diese Sperre vor dem Kettenkopf des Audits, der die letzte Sperre bleibt
> (`SPEC-386` Nr. 6). Beim Mandanten bleibt es bei der Sperre des Mandantensatzes.

Neue Zelle nach I13:

> | I14 | eine Instanz hält ihre Übernahme nach dem Audit-Ereignis und vor dem Commit an; eine zweite übergibt eine
> ungültige Liste und wartet; danach Commit der ersten | erst `EXECUTED` mit der neuen `version`, dann `REJECTED` mit
> derselben `version`; der Stand bleibt | E2E (PostgreSQL) | Abweisung liest die `version` ohne Sperre |

In der Satztabelle, Zeile „Nr. 1: `REJECTED` mit `reasonCode` …“: „I5, I14“. In der DoD-Zeile der Satztabelle I14 bei
Übernahme ergänzen.

**F-2, Zelle I13 ersetzen:**

> | I13 | Mandant, nebenläufig: Eine Übernahme hält vor dem Schreiben des neuen Stands an; dann beginnt eine
> Aktivierung desselben Mandanten; danach läuft die Übernahme weiter und (a) scheitert, (b) gelingt und entfernt
> den Schlüssel einer Unterschrift, (c) gelingt und nimmt einen Schlüssel wieder auf, der bei der Entgegennahme des
> Pakets im Stand war und seither fehlt | (a) `RULE_PACKAGE_NOT_APPROVED`; (b) `RULE_PACKAGE_INTEGRITY_FAILED`;
> (c) aktiviert | Unit | Sperre `ordered` entfernt; je Aufruf neu angelegt |

Unter der Matrix ergänzen:

> Der Test zu I13 lässt die Übernahme erst weiterlaufen, wenn der Faden der Aktivierung an der Sperre wartet oder
> beendet ist. Er liest das am Zustand des Fadens ab, ohne Wartezeit (`SOLID-ZEIT-01`).

**F-3, unter der Matrix ergänzen:**

> Die E2E-Fälle der Installation teilen sich je Datenbank einen Stand und eine Kette. Sie laufen in einer eigenen
> Testklasse auf einer eigenen Datenbank (`installDerivedSchema`), die jeder Fall leer beginnt.

In der Dateitabelle, Zeile `referenzanwendung/src/durchstich/`: „(`TenantAllowlistPostgresTest.kt`,
`TenantPolicyGraphFixture.kt`; neue Testklasse für die Installation) | neu, update“.

**F-4, Dateitabelle, neue Zeile:**

> | `blf/testing/blf-testing/src/main/` (`AllowlistScenarios.kt`) | update | Teil-Vermerk: Der Träger „wave-004-kern
> beim Anschluss der produktiven Übernahme“ entfällt; genannt sind die Fälle dieses Slice und für die Aktivierung in der
> Installation slice-712 |

**F-5, §2, Satzanfang ersetzen:**

> Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (`referenzanwendung/`); die Closure fährt alle
> E2E-Targets nacheinander …

## Antworten zu den Fragen des Auftrags

- **SPEC-336:** Jeder Satz hat eine Zelle oder eine begründete Ausnahme. Offen ist allein die `version` einer Abweisung
  neben einer Übernahme (F-1).
- **SPEC-357:** Sie wirkt hier nur über `changedBy`; das trägt slice-446 Nr. 11, I6 wendet es an.
- **Tabelle:** `version` als Schlüssel und `entries` entsprechen SPEC-446 Nr. 5 („wie die Tabelle des Mandanten“).
  Tabellen mit dem Präfix `blf_installation_` nimmt der Speicher ohne Mandant an.
- **Lesen des Stands:** I12 deckt die Lesung je Transaktion und die Schlüsselhistorie ab.
- **Szenarien am Kern:** ALW-SC-01 bis ALW-SC-10 sind baubar. Die Mandanten A und B legt `SatzWelt` an. Die Fassung
  stellt die Kennung für den nächsten Aufruf um, der Konstruktor nimmt sie fest; der Aufbau baut den Port dafür neu.
- **I5:** Die Mutation trägt. Ohne die Prüfung scheitert U+FFFF erst am Audit, und die Antwort ist
  `PERSISTENCE_UNAVAILABLE` statt `ALLOWLIST_INVALID`.
- **I13:** Der Fall gehört hierher, weil der Slice `ordered` ändert. Teil (a) ist baubar, (b) erst mit dem Wortlaut zu
  F-2.
- **Schnitt:** Die Abgrenzung zu slice-446, slice-712, slice-538 und slice-522 widerspricht deren Plänen nicht.
- **Größe:** drei Liefer-Punkte; die Rückführung für Abweichungen beim Mandanten ist benannt. Kein Teilen nötig.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Ist-Angaben des Plans gegen den Code | treffen zu: `PORT_NOT_CONFIGURED`, fehlende Tabelle, kein Lauf der Szenarien am Kern |
| Zwei gleichzeitige Übernahmen | `insertIfAbsent` sperrt den Schlüssel und meldet den belegten; die Wiederholung vergleicht neu |
| Form der Kennung (I2) gegen SPEC-354 | 1 bis 64 Zeichen aus `[A-Za-z0-9_-]`; Grenzen und Gegenprobe stimmen |
| Aufrufer des Konstruktors von `TenantAllowlist` | alle in der Dateitabelle |
| Fixtures `berechnungsstand-vorher`, `prozessaktivierung-vorher`, `urheberstaende-vorher` | aus dem Referenzschema abgeleitet; die neue Tabelle kommt mit dem Schreib-Target hinein |
| Kein Upgrade-Target | entspricht der Vorgabe; als Ausschluss begründet |
| Reihenfolge nach slice-446 | in §4 des Plans und in der Welle gleich |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen:** Schutz des Mandanten fällt für die Installation weg · Zelle nicht baubar oder Mutation bleibt grün
· Fälle teilen sich einen Stand · Vermerk nennt erledigten Träger · Bedingung ist immer erfüllt.

## Verdikt

Baubar: ja, sobald F-1 und F-2 mit dem Wortlaut oben eingearbeitet sind und slice-446 in `done/` liegt. F-3 und F-4
gehören in dieselbe Änderung. F-5 ist ein Hinweis. Eine zweite Durchsicht ist bei Übernahme des Wortlauts nicht nötig.

**Übergabe:** an den Planner über den Koordinator.
