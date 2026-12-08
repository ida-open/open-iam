# Review-Report: slice-198 — zweite Nachschau — 2026-12-08

**Review-Art:** Gezielte Code-Nachschau von F-4 und F-5 gegen den Port-Vertrag und die Konventionen.

**Gegenstand:** `e667c74e..46b27fcf`.

**Skill:** `.harness/skills/reviewer.md` @ `46b27fcf` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- F-4 und F-5 aus der ersten Nachschau zu `slice-198`.
- Korrekturdiff `e667c74e..46b27fcf` und das URI-Parser-Verhalten von `java.net.URI.Parser.parseServer` im gepinnten
  JDK bei leerer Portkomponente.
- `SPEC-357` Nr. 2 und 3, `SPEC-506` Nr. 1 und `SPEC-366` Nr. 3 b).

---

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-4 | Behoben | `MemoryOperatorBindings.validSuccessFactorsLocation` verlangt `uri.rawAuthority == host`. Bei der beanstandeten Eingabe ist die Authority `sf.example:`, der Host ist `sf.example`. Die gültige Eingabe `https://sf.example/company` behält ihre Authority. Der gezielte Gegenadapter erlaubt zusätzlich genau `"$host:"`. Damit wird bei vollständiger Bindung der neue negative Fall in `OBP-SC-04` getroffen. Der Katalog nennt ausschließlich diese Fallkennung für `OB_SUCCESSFACTORS_EMPTY_PORT_ACCEPTED`. |
| F-5 | Behoben | `OBP-SC-08` beobachtet beide Ziele, ein ausgeführtes Ereignis und `removedBindingIds == setOf("shared")`. Entwicklerdoku und Slice-Plan benennen denselben Mengenvergleich. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine neuen Findings | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Testkit-Szenarien, Speicherdouble und Gegenadapterkatalog | Geprüft, ohne Befund. Die Gegenprobe behält Schema, Host, Pfad, Endpunkt und Secret bei. Die gezielte Ausnahme lässt die anderen URI-Prüfungen bestehen. |
| Entwicklerdoku und Planung | Geprüft, ohne Befund. Die Texte entsprechen der durch die Fixture verfügbaren Audit-Sicht. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** —

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Review des Diffs abgeschlossen. Den tatsächlich ausgeführten Gate-Lauf und die Verifikation des
integrierten Stands führen die getrennten Rollen.
