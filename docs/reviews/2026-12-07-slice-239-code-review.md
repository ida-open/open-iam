# Review-Report: slice-239, Code — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `e22bd0576aba1a906fd21c9e86ca4ba92c1dfc65`, Basis `af0ed6ee`, Vorabplan `477e8474`.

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

- `slice-239` §1 und §3, Bereitschaftsprüfung sowie [AGENTS.md](../../AGENTS.md).
- [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals) und
  [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3.
- [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 2 sowie
  [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) Nr. 5.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|
| F-1 | MEDIUM | Die fehlende Mandantenkennung gewinnt im Orakel gegen konkurrierende Fehler bei Form und Berechtigung. Die Vorgabe, vorher keine Identitätsauflösung durchzuführen, ist am Vergleichscode nicht beobachtbar. Das Double kehrt in `resolve` bei fehlendem Mandanten sofort zurück, und `MISSING_TENANT_LATE` kann schon an der späteren Form oder Berechtigung scheitern. Ein vorzeitiges Lesen der Zuordnung, dessen Ergebnis der Adapter verwirft, lässt dieselben beobachteten Fehler und Freigaben stehen. | `SPEC-300` Nr. 3 a) bis d), `SPEC-346` Nr. 3, `slice-239` §3 | `ReidentificationPersonScenarios.kt` · `requiresATenant`; `ReidentificationPeople.kt` · `if (context.tenantId == null) return` | Ja, ein beobachteter Zuordnungszugriff allein vor der Mandantenprüfung bei weiter unverändertem `TENANT_CONTEXT_MISSING`. | Früher Zugriff bleibt hinter richtigem Fehlercode verborgen |
| F-2 | LOW | Die Sensorzeile ersetzt die bestehende Fallfamilie „Rückführung“ durch den allgemeinen Begriff „Kontextprüfung“. Das ordnet die Erweiterung nicht mehr der tatsächlichen Fallfamilie zu. | AGENTS.md §4 | `harness/README.md` · `Archiv/Kontextprüfung/Ausfall` | Nein, die Registrierung ist im Katalog ablesbar. | Sensorbezeichnung verliert Fachbezug |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Identitätsabfolge | Fehlender und inaktiver Datensatz werden je bei vorhandener Principal-Zeile hergestellt. Die aktive abweichende Kennung ergibt Mismatch. Eine passende oder weggelassene Angabe ergibt je `ACCESS_DENIED`. Die Matrix prüft alle vier Operationen. Die Reihenfolge- und Auslassungsdefekte unterscheiden beide Datensatzfälle. |
| Zustandsorakel | Die Fälle vergleichen die vollständigen Ansichten des vorbereiteten offenen und genehmigten Grants. Ein neuer request mit geänderter Attributmenge prüft die freie Kennung der abgewiesenen Anforderung. Die vorbereiteten Grant-Ansichten sind der sichtbare Zustand; weitere, nicht zurückgegebene Freigaben und die Aufzeichnungen von `decide` werden hier nicht gelesen. |
| Bestehende Fälle | Die allgemeine Aktivitätsprüfung darf die spätere Bedingung für entscheidende Handlungen nicht verdecken. `.19` verwendet dafür eine aktive Dienstidentität derselben Person: Sie passiert den allgemeinen Kontext und scheitert noch vor dem Personenvergleich. Die `.15`-Defekte für fehlende oder inaktive Identität wirken an der neuen zuständigen Prüfung. |
| Geltungsraum | Die Auflösung wird weiter mit dem Schlüssel aus Mandant, Aussteller und Principal geführt. Der neue frühe Null-Mandantenpfad bleibt auf Rückführung begrenzt. Die Mandantenverwaltung wird weder simuliert noch als geprüft gemeldet. `wave-005-iam` trägt den echten Verwaltungskontext. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Früher Zugriff bleibt hinter richtigem Fehlercode verborgen ·
Sensorbezeichnung verliert Fachbezug.

## Verdikt

**Merge-blockierend:** ja. F-1 lässt einen Bruch der zugesagten Abfolge bei fehlendem Mandanten grün.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
