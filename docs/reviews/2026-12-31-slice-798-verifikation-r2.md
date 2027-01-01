# Review-Report: slice-798 — 2026-12-31 · Nachverifikation

**Review-Art:** Nachverifikation gegen DoD und Plan nach Modul 11, begrenzt auf V-1, die Übernahme von `main` und die
Vollständigkeit des Plans

**Gegenstand:** `slice-798`, Stand `8659cfc31` mit `main` `2e93d0a59`;
Vergleichsstand der ersten Verifikation `d21b0d2c0`

**Skill:** `.claude/agents/verifier.md` @ `8659cfc31` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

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

- Bericht der ersten Verifikation mit V-1, Plan von `slice-798` §§2 bis 6
- `E2E-010`, `E2E-020`, `SEC-29`, SPEC-300 Nr. 3, SPEC-302, SPEC-542 Anm. 10 Nr. 1
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)
- Protokolle des Implementers zu den drei Klassen, den Modultests und den vier neuen Mutationen

Gelesen wurden Diffs, Code und Protokolle. Eigene Testläufe gab es in dieser Runde nicht.

---

## Findings

Keine.

## V-1

**Geschlossen mit `15c8fca86`.** `rejection` liefert Code, Text, Ursachen, unterdrückte Ausnahmen und die Felder einer
Unterklasse. Der Fall ohne Mandanten und `assertRejected` vergleichen dieses Ganze mit einer Abweisung, die allein ihren
Code trägt. Dasselbe gilt in `TenantBoundaryPostgresTest` und `ObjectReadRightsPostgresTest`; dort sind
zwei Zusätze festgelegt: der Pfad `properties.code` bei T4 und der Modellstand bei `ACCESS_DENIED`. Keine der Klassen
vergleicht noch allein den Code. M6 vergleicht die Antwort und den Code am Zähler; eine Ausnahme gibt es dort nicht.

| Zelle | Mutation | Rot im Protokoll |
|---|---|---|
| M7 zu M5 | Text von `TENANT_SUSPENDED` nennt den Mandantensatz | allein der Fall zur Sperre, am Vergleich in `assertRejected` |
| M7 zu M1 | Text von `TENANT_CONTEXT_MISSING` nennt einen Mandanten | allein der Fall ohne Mandanten, am Vergleich der Abweisung |
| M7 zu M3 | Ursache an `TENANT_UNKNOWN` mit der Kennung von A | allein der Fall zum unbekannten Mandanten, in `assertRejected` |
| T4 | Text nennt den Wert | allein der Fall zum eindeutigen Wert, am Vergleich der Abweisung |

Die erste Zeile ist die Änderung aus Probe 2 des ersten Berichts, die dort grün blieb. Zu M4 führt die Matrix keine
eigene Mutation des Textes; der Fall läuft durch denselben Vergleich wie M1.

## Übernahme von `main`

| Gegenstand | Ergebnis |
|---|---|
| Testklassen, Fixture, Testkit | Die Merges `934c5be1b` und `8659cfc31` ändern keine Datei des Slice unter `src/`. |
| `harness/README.md` | Der einzige Konflikt lag in der Zeile zu `make test`; sie führt beide Seiten. Gegen `main` kommen genau die drei Ergänzungen des Slice hinzu, nichts entfällt. |
| `harness/sensors/` | Der Zusatz des Slice in den drei Beschreibungen ist zeilengleich mit dem der ersten Verifikation; aus `main` entfällt keine Zeile. |
| `Basiskomposition.kt` | `slice-567` bindet die Worker an ihre Fehlerbehandlung, ergänzt `endJvm` am Ende mit Vorgabe und schließt die Bindung in `close`. Objektports, Verbindungsquelle und Nachrichteneingang sind unverändert. |
| `BlfModelComposition.kt` | Dieselbe Bindung; die Fixture benutzt diese Klasse nicht. |
| Mutationen | Keine Datei, an der eine Mutation der Matrix ansetzt, liegt unter den 26 im Hauptcode geänderten. Die roten Belege gelten weiter. |
| `spec/` | Geändert sind Stellen zu Teststufen, Ausnahmen und Beispielen der Architekturprüfung sowie die Historie. `E2E-010`, `E2E-020`, `SEC-29`, SPEC-300 und SPEC-385 sind unberührt. |
| Zwei Gruppen | Keine neue Datei des Slice enthält `"docker"` oder `openiam.embedded`; nach SPEC-542 Anm. 10 Nr. 1 a) hebt sie die Freigabe nicht auf. |

Nach der Übernahme bestanden laut Protokoll die drei Klassen und die Tests von `blf-testing` und `referenzanwendung`.

## Plan

Der Plan führt die Nacharbeit zu V-1, die vier Mutationen in der Matrix, die Übernahme samt geändertem Hauptcode und die
Reihenfolge der Abschlussläufe. Es fehlen allein die Belege der Abschlussläufe, Häkchen, Ausgänge der Risiken und §7.

## Offen bis zur Closure

- `make gates` grün; danach `make integration-test`. Die Matrix führt drei Integrationseinheiten als „nicht bewertet“.
- `make spec-abdeckung`, Stempel und Matrix in einem Commit; danach nennt `make stempel-check` keine Einheit.
- `make e2e-embedded` und `make keycloak-e2e-embedded` auf dem Stand für `main`, mit Exit und Commit in §7. Zu
  `make e2e-embedded` gehören die Betriebsart und bei seriellem Lauf der Grund des Runners.
- Closure-Notiz mit Lerneintrag, Register und Ausgang jedes Risikos aus §6; die Häkchen. Die drei Paarungen prüft die
  Closure der Welle.

Die Bestätigung von `make stempel-check` steht aus; sie ist auf dem Commit mit den neuen Stempeln zu geben.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**V-1 geschlossen, Liefer-Punkte bestätigt.** Mandantenkontext, Mandantengrenze und Leserechte sind im Umfang der DoD
belegt. Die Übernahme von `main` hat keinen Fall und keine Aussage des Slice entwertet. Die Closure folgt nach den
offenen Läufen.
