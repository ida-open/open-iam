# Review-Report: slice-571 — 2026-12-22

**Review-Art:** Code — gegen Plan, Spezifikation (Zielbild), ADRs und Hard Rules, nicht gegen die DoD.

**Gegenstand:** `slice-571`, `git diff b63a86fcf..2d7a9192f`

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

- Plan `slice-571`, §1 und §3 mit Matrix und Satztabelle
- `SPEC-441` Nr. 2 a), d), e), g), h), Nr. 4 a), c), d), Nr. 5 bis 7 · `SPEC-446` Nr. 3 h), i) · `SPEC-236` Nr. 5,
  7, 8 ·
  `SPEC-256` Nr. 1 a), Nr. 7 · `SPEC-388` Nr. 7
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ·
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md)
- `AGENTS.md` (Hard Rules)
- Belege des Implementers: Protokolle von `make gates`, `make test`, `make integration-test` und den Mutationen

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Außerhalb des Slices, vor ihm entstanden: Drei Fälle stellen die Uhr, lassen `keys` aber in echter Zeit laufen; als Restfrist bleiben 1 ms (zweimal) und 5 ms. Antwortet der virtuelle Thread unter Last später, endet der Fall mit `POLICY_UNAVAILABLE`; so rot im ersten Lauf von `make test`. | Reviewer-Skill (nebenläufiger Fall), `SPEC-388` Nr. 7 b) | `blf/core/blf-security/src/test/…/pseudonym/ReadableEqualityFormsTest.kt` · `clock += 49_000_000; view.forms()`, `clock += 45_000_000; later.forms()`, `clock += 49_000_000; budgeted.forms()` | ja — `make test` unter Last | Gestellte Uhr mit echter Wartezeit am selben Fall |
| F-2 | LOW | Bei einem Attribut, das der Objekttyp nicht führt, liefert `pageByValue` die leere Liste, bevor es die Suchwerte prüft; ein unbestimmter Wert ist dort kein Programmfehler. Das Double weist ihn ab. Kein Fall prüft die Kombination. | `SPEC-441` Nr. 4 a) (3) | `blf/adapters/driven/blf-persistence-postgresql/src/main/…/PostgresRegisteredObjectStore.kt` · `val property = layout.byAttribute[attributeId] ?: return emptyList()` | ja — ein Fall in `make test` | Adapter und Double weichen an einer Randform ab |

### Vorschläge

- **F-1:** Die Budgets und die Schritte der gestellten Uhr in allen drei Fällen mit 1000 malnehmen:
  `withinPolicyBudget(50_000)` und `clock += 49_000_000_000`, im zweiten Fall 40 und 45 Sekunden,
  im geschachtelten Teil 50 000, 1 000 000 und
  60 Sekunden, dazu `listOf(50_000L, 50_000L)` in der Prüfung der Budgets. Die echte Wartezeit reicht dann bis
  `POLICY_MAX_DURATION` (1 s); was die Fälle belegen, bleibt gleich. Der Fall zum blockierenden `keys` bleibt, wie er
  ist: Er erwartet den Ablauf. Eine Korrektur allein des rot gesehenen Falls genügt nicht. Probe in einer
  Wegwerfkopie des geprüften Stands: Antwortet `keys` nach 20 ms, sind genau diese drei Fälle rot; mit der Korrektur
  ist die Klasse bei derselben Verzögerung grün.
- **F-2:** `require(UndeterminedValue !in values)` vor die Suche nach dem Attribut ziehen und den Unit-Fall um ein
  nicht geführtes Attribut ergänzen.

## Antworten auf die Prüffragen

1. **`23505`:** Die fünf Stellen sind genau die aus `SPEC-441` Nr. 2 h) (5). Beim Zähler gilt `CONFLICT` allein,
   wenn die
   Zeile beim Lesen fehlte. Die übrigen Anweisungen, die einfügen, sind einzeln gelesen: Sie nutzen `ON CONFLICT`, der
   Speicher übersetzt die Verletzung (`StoreViolation`, `RecordViolation`), oder die Spezifikation verlangt
   `UNAVAILABLE`
   (Outbox, Audit, Prüfpunkt). Den Konflikt beim Anlegen der Siegelzeile bildet `blf-security` aus `RecordViolation`,
   nicht aus der Einstufung; er bleibt. Eine endlose Wiederholung entsteht nicht: Die gelesenen Wiederholungen sind
   begrenzt, und der Diff ändert keine. Ein Auftrag mit dauerhaft belegter `jobId` endet nach der Höchstzahl.
   **Tresor:** `addRef` und `release` enden bei `23505` mit `PSEUDONYMIZATION_UNAVAILABLE` (`SPEC-236` Nr. 5).
   Praktisch
   tritt das nicht ein: Beide Funktionen ändern oder löschen nur. `insert` und `reseal` fangen den doppelten
   Schlüssel in der Datenbankfunktion ab und melden `UNIQUENESS_VIOLATED`.
2. **Fremde Auditkette:** Adapter und Double prüfen nach `seal` und vor dem Schreiben von Ereignis und Kopf. Die
   Kopfzeile, die der Adapter beim Sperren anlegt, rollt zurück; `SPEC-441` Nr. 7 nennt das. Ein Unterschied bleibt
   und ist zulässig: Der Adapter vergleicht auch die Kennung der Installation, das Double kennt keine.
3. **Eingaben:** Die Meldungen zu `limit`, `pageByValue` und `InitializationFailed` nennen keinen Wert, `parameter`
   allein den Namen der Einstellung. Die Ursache eines `CONFLICT` trägt wie vor dem Slice die `SQLException`.
4. **Testschema:** Sieben Vorlagen, je eine Spalte `a_token` und ein Index, sonst keine Zeile. Das Attribut ist
   optional;
   kein bestehender Fall verliert eine Prüfung. Entfernt ist allein die Erwartung, dass `eraseTenant` mit 0 den Wert 0
   liefert; sie widersprach `SPEC-441` Nr. 4 d).
5. **Mutationen:** Es genügt. Jede Mutation einer Gruppe trifft einen anderen Speicher und macht dessen eigenen Fall
   rot.
   Für Zelle 19b steht der Fall gegen PostgreSQL: Er legt dieselbe `relationId` in B an und liest sie zurück; der
   Primärschlüssel der Vorlage ist `(tenant_id, relation_id)`. Die einzige grün gebliebene Mutation (`limit` am
   `StandCauseStore`) ist wirkungslos, weil `RecordErasure` dieselbe Prüfung führt.
6. **Wackliger Fall:** F-1.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-persistence-postgresql`, Hauptcode | geprüft, F-2 |
| `blf-persistence-postgresql`, Unit- und Integrationsfälle, Vorlagen der DDL | geprüft, ohne Befund |
| `blf-testing`, Verträge, Double und `Defect` | geprüft, ohne Befund |
| `referenzanwendung`, Testtypen | geprüft, ohne Befund; keine Stelle im Hauptcode verlangt beim Start einen Tresor wegen `TOKENIZED` |
| Kommentare und KDoc im Diff, Sensor-Beschreibungen, „Fall → Ziel“ | gelesen, ohne Befund |
| Suppression, Move mit Inhalt, Commit-Kennungen | geprüft, ohne Befund |
| `stempel/`, `docs/developer/spec-abdeckung.md` | nur auf Herkunft aus den Läufen gesehen, nicht nachgerechnet |

Nicht gefahren: `make gates`, Integration und E2E; gelesen sind die Protokolle. Der letzte Lauf von `make gates` ist
grün,
die drei Integrationseinheiten sind grün. Die E2E-Targets stehen nach dem Plan zur Closure an, weil
`RegistryStoreTestTypes.kt` sie auslöst.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (außerhalb des Slices) |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Gestellte Uhr mit echter Wartezeit am selben Fall · Adapter und Double weichen an
einer
Randform ab

## Verdikt

**Merge-blockierend:** nein. F-1 ist MEDIUM, liegt aber außerhalb des Diffs und besteht auf `main`; er kann `make
test`
bei jedem Slice unter Last rot färben und sollte bald als eigene Änderung behoben werden. F-2 hat keinen bekannten
Aufrufer mit Folge und lässt sich im Slice mit einer Zeile und einem Fall schließen.

**Übergabe:** F-2 geht an den Implementer, F-1 an den Koordinator zur Einordnung; die Finding-Klassen gehen in die
Closure-Notiz §7. Der Report ersetzt keine Verifikation.
