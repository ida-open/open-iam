# Review-Report: slice-198 — Nachschau — 2026-12-08

**Review-Art:** Gezielte Code-Nachschau zu F-1 bis F-3 gegen den Port-Vertrag und die Konventionen.

**Gegenstand:** `c88441e9..e667c74e`.

**Skill:** `.harness/skills/reviewer.md` @ `e667c74e` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- F-1 bis F-3 des Erstreviews zu `slice-198` und der festgeschriebene Korrekturdiff `c88441e9..e667c74e`.
- `SPEC-336` Nr. 3 und 5, `SPEC-357` Nr. 2 und 3, `SPEC-506` Nr. 1 und `SPEC-366` Nr. 3 b).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und `AGENTS.md` §3.
- Gepinnter JDK-21-Quelltext `java.net.URI.Parser.parseServer` zur Bedeutung der leeren Portkomponente.

---

## Nachschau der Erstbefunde

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben | `ALW-SC-10` liest nach einer erfolgreichen Wiederholung beide vollständig gespeicherten Einträge und prüft Version, Ereignis sowie die hinzugefügte Kennung. `AL_FAILURE_RETRY_LEAVES_STAND` hält nur den gespeicherten Stand zurück. |
| F-2 | Ursprünglicher Befund behoben, weitere Randform F-4 | `OBP-SC-04` übernimmt eine vollständige gültige HTTPS-Bindung und weist getrennt einen lokalen Pfad, HTTP, Großbuchstaben im Host, fehlende Firmenkennung und ein zusätzliches Pfadsegment ab. Endpunkt, Secret und die anderen Bindungen bleiben bei diesen Fällen gültig. `OB_SUCCESSFACTORS_LOCATION_UNCHECKED` überspringt allein die Standortprüfung. |
| F-3 | Zielmenge und Zahl der Ereignisse belegt, Dokumentationsgrenze F-5 | `OBP-SC-08` beobachtet beide Ziele zur gleichen Bindungskennung ohne Reihenfolgevorgabe, gleiche Anzahl und genau ein ausgeführtes Ereignis mit der erwarteten Menge entfernter Kennungen. `OB_UNKNOWN_ID_REMOVES_ONE` entfernt nur das erste Ziel je Kennung. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | MEDIUM | Die SuccessFactors-Standortprüfung nimmt `https://sf.example:/company` an. Bei leerer Portkomponente lässt der gepinnte URI-Parser den Port auf `-1` und behält den Host, obwohl die Schreibweise eine zusätzliche Trennstelle zwischen Host und Pfad trägt. | `SPEC-357` Nr. 2 und `SPEC-506` Nr. 1 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryOperatorBindings.kt` · `uri.port == -1` | ja, `make test` mit einer sonst gültigen Bindung mit leerer Portkomponente | Wächter-Rand |
| F-5 | INFO | Die Doku sagt eine einmalig gespeicherte Kennung zu. Die Fixture-Projektion auf `Set<String>` belegt ein Ereignis mit der richtigen Kennungsmenge, während mehrfach gespeicherte Listenelemente darin zusammenfallen. | `SPEC-357` Nr. 3, `SPEC-366` Nr. 3 b) | `docs/developer/bauen-und-testen.md` · `das Audit führt die Kennung einmal` | nein, die konkrete Projektion verwirft Vorkommenszahlen | Prüfungsumfang kleiner als Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing` Allowlist und Mutantenkatalog | Geprüft, ohne weiteren Befund. Die neue Zustandsgegenprobe lässt Versions- und Auditbildung zu und wird vom ergänzten Zustandsorakel erfasst. |
| `blf-testing` Zielentfernung und Ersatz | Geprüft, ohne weiteren Befund. Der Mischfall behält das ersetzte Ziel und beobachtet die tatsächlich entfernten Ziele zusätzlich zum gleich gebundenen Paar. Die Folgewirkungen in der Provisionierung bleiben an ihrer bestehenden Produktgrenze. |
| Verträge und Gate-Bindung | Geprüft, ohne weiteren Befund. Der Diff ändert die produktiven Portsignaturen und die Menge der vorhandenen Fallkennungen nicht. Der Gate-Lauf läuft getrennt am Autorstand. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Wächter-Rand · Prüfungsumfang kleiner als Zusage.

## Verdikt

**Merge-blockierend:** ja, F-4.

**Übergabe:** F-4 an den Implementer. F-5 grenzt die Doku-Aussage vom tatsächlich sichtbaren Beleg ab. Der abschließende
Gate-Lauf und die Verifikation folgen als getrennte Belege.
