# Review-Report: slice-239, Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 und F-2.

**Gegenstand:** `slice-239`, Stand `b1578f9091e8d94333319e605e3fedd89b9939d9`, Basis `e22bd057`.
Quellkorrektur `50ef779b18152f5acc38e4522a0f15d81e1e54aa`. Die geprüfte Quellenform steht auch in
`9fdc814c843ed3be865d78aacca11f6c4b707263` mit einem zusätzlichen Doku-Zeilenumbruch.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

**Eingangs-Kontext**

- `slice-239` §3, F-1 und F-2 der Erstprüfung sowie [AGENTS.md](../../AGENTS.md).
- [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3.
- [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-3 | MEDIUM | Die neue Zählersicht ist eine abstrakte Pflichtmethode der bereits öffentlich aufrufbaren `ReidentificationFixture`. Eine bestehende Fixture, die den bisherigen Vertrag erfüllt, lässt sich mit dem neuen Interface ohne zusätzliche Methode nicht mehr übersetzen. Das ist ein Quellkompatibilitätsbefund am lokalen Testkit. Ein veröffentlichter Vergleichsstand war nicht Teil der Prüfung. | `SPEC-299` Nr. 2, öffentlicher Testkit-Einstieg | `ReidentificationScenarios.kt` · `interface ReidentificationFixture : TenantStateFixture, ReidentificationIdentityObservations` | Ja, eine vorhandene Implementierung der bisherigen Fixture unverändert gegen das neue Interface kompilieren. | Erweiterung macht neue Fixture-Methode verpflichtend |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. Die Fixture liest den Zähler ohne Datenzugriff. Die Gegenprobe ruft den normalen, gezählten Zugriff auf dieselbe Zuordnungstabelle auf und meldet anschließend weiter `TENANT_CONTEXT_MISSING`. Auch ein ergebnisloser Zugriff erhöht den Zähler. Die Positivkontrolle prüft den Anstieg unmittelbar nach dem berechtigten Auftrag, vor weiteren Grant-Leseaufrufen. |
| F-2 | Erledigt. Der Sensor nennt wieder die Rückführung und verweist auf den dokumentierten Kontextnachweis. Der Doku-Folgecommit `9fdc814c` ändert nur den Zeilenumbruch. |
| Bestand und Grenzen | Die früheren Katalogurteile für `.15` und `.19` bleiben im R2-Diff erhalten. Geltungsraum und Schlüssel der Zuordnung bleiben erhalten. Die Fallmatrix beobachtet die vorbereiteten Grants und die freie Request-Kennung. Andere neu angelegte Grants oder Aufzeichnungen der `decide`-Befehle gehören nicht zu diesem Orakel. Der Verwaltungsweg bleibt bei `wave-005-iam`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Erweiterung macht neue Fixture-Methode verpflichtend.

## Verdikt

**Merge-blockierend:** ja. F-1 und F-2 sind erledigt. F-3 betrifft bestehende Testkit-Aufrufer.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
