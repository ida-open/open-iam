# Review-Report: slice-200 — 2026-12-08

**Review-Art:** Code gegen den Plan, die fachlichen Entscheide und die Hard Rules.

**Gegenstand:** `slice-200`, `c51fd7ae..0786664e`.
Vor-Code-Plan `fe70c5ec`, Spec-Entscheid `39c584c7`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-200` §§1–4 und die Grenzen von `slice-194`, `slice-183` und `slice-197`.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte). `ARC-078`, `ARC-080`, `ARC-111`.
- `SPEC-126`, `SPEC-288`, `SPEC-299` Nr. 2 d), `SPEC-311`, `SPEC-313`, `SPEC-314` Nr. 8 e),
  `SPEC-348` Nr. 5, `SPEC-383` und `SPEC-412`.
- [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0053](../plan/adr/0053-genehmigungsstufen-und-vertretung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md), `AGENTS.md` §§3–4.
  Vorbefunde aus
  `slice-183`, `slice-194`, `slice-197`, `slice-199`, `slice-201` und `slice-202`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Deputy-Fälle kündigen objektbeschränktes Leserecht als Teil-Vermerk an, obwohl ihr öffentlicher Aufbau über `GovernanceFixture` bereits `FixtureRights.allow(actor, action, ResourceRef.Object(id))` anbietet. Ein Adapter, der für eine unbekannte Kennung schon bei einer Leseberechtigung für ein einzelnes anderes Objekt `OBJECT_NOT_FOUND` liefert, bleibt grün. | `SPEC-126` „Existenzaussagen“, `SPEC-299` Nr. 2 d) (2) f), `SPEC-412` Nr. 3 und Nr. 4 a) | `DeputyContract.kt` · „ohne objektbeschränktes Leserecht“ und „ohne Audit, Ereignis oder objektbeschränktes Leserecht“ | ja · Mutation der Typentscheidung auf ein objektbeschränktes Leserecht im Vertragslauf | Schutzzusage mit beobachtbarer Lücke als Teil-Vermerk |
| F-2 | MEDIUM | Der Vergleich für `end` an einer unbekannten Kennung variiert `deputy.read` nur bei vorhandenem `deputy.end`. Ein Adapter, der allein mit `deputy.read` Existenz per `OBJECT_NOT_FOUND` preisgibt, bleibt grün. | `SPEC-126` „Existenzaussagen“, `SPEC-412` Nr. 4 a) | `DeputyContract.kt` · „end einer unbekannten Vertretung mit deputy.end und Leserecht“ | ja · Mutant mit leseberechtigtem Aufrufer ohne `deputy.end` | Fehlende Kombinationsprobe der Schutzreihenfolge |
| F-3 | LOW | Die Versionsprobe am aktiven Datensatz verwendet nur eine höhere Version. Ein Vergleich `expectedVersion > version` lässt einen in der Vergangenheit gebliebenen Aufrufer eine aktive Vertretung beenden und besteht diese Probe weiterhin. | `SPEC-412` Nr. 4 a), Vorbefund V-6 in `slice-197` | `DeputyContract.kt` · „end mit falscher Version“ | ja · Versionsmutation und aktiver Datensatz mit höherem Versionsstand als der Request | Versionsgrenze nur in einer Richtung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `iam/testing/open-iam-testing/src/main`, Deputy | Fremdes und unbekanntes `list` ohne Leserecht, Beziehungen beider Beteiligten und der Vorrang vor fehlerhaftem `limit` geprüft. Der aktive und bereits beendete Zustand werden getrennt aufgebaut. Der exakte Enum-Code zum bereits beendeten Zustand und die Wirkung vor dem Commit bleiben benannte Grenzen. |
| `iam/testing/open-iam-testing/src/main`, SoD | Erstanlage mit Version 1 sowie Personen- und Dienstidentitätsbezug im Rückgabewert geprüft. Der zweite Principal ist derselben Personenidentität zugeordnet. Die Systemrollenzuteilung und Folgezustandsversionen sind als Grenzen ausgewiesen. |
| `iam/testing/open-iam-testing/src/main`, Bericht | Gemischte Reihenfolge in derselben Identität, Seitengrenze und Export geprüft. Rollen- und Zugriffslisten behalten die bisherigen Orakel. Der Zugriff aus einer Beziehung ohne Datensatz bleibt prüfbar. |
| `iam/testing/open-iam-testing/src/main`, öffentliche Form | Öffentliche Signaturen der drei Testkit-Einstiege und der Aufbautypen geprüft, ohne Befund. |
| `iam/testing/open-iam-testing/src/test` | Die exakten Fallzuordnungen der vorhandenen und neuen Defekte sowie der Teil-Vermerke stimmen mit den eingesehenen JUnit- und Vertragsbelegen überein. F-1 bis F-3 beschreiben Gegenfälle außerhalb des vorhandenen Katalogs. |
| `docs/plan/planning`, `docs/developer` und `harness` | Nachgeführte Sensor-Bindung und getrennte Festlegung geprüft. Die Spezifikation enthält eine einzige Überschrift für `SPEC-367`. |
| Hard Rules | `git diff --check c51fd7ae HEAD` endet leer mit Exit 0. Keine Stempel, Werkzeuge, Gate-Schwellen oder Laufzeitmodule im geprüften Diff. Keine neue Kotlin-Zeile über 120 Zeichen in den Hauptquellen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Schutzzusage mit beobachtbarer Lücke als Teil-Vermerk · Fehlende
Kombinationsprobe der Schutzreihenfolge · Versionsgrenze nur in einer Richtung.

## Verdikt

**Merge-blockierend:** ja, F-1 und F-2.

**Übergabe:** Statischer Review des festen Code-Stands. Die vorliegenden Logs zu Architektur, SOLID und
Dokumentation weisen keine Befunde aus. Der vorliegende Vertragsbericht enthält 541 bestandene Fälle.
Die Findings gehen an den Implementer. Eine unabhängige Verifikation folgt auf dem korrigierten Stand.
