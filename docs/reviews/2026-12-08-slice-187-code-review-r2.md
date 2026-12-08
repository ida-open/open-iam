# Review-Report: slice-187 R2 — 2026-12-08

**Review-Art:** Code-Nachschau gegen Plan, Spezifikation und Repository-Konventionen.

**Gegenstand:** `slice-187`, `965e4f3d..d504f176`, Plan-Nachtrag `8c153d27`.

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

- `slice-187` §1 und §3, Erstreview F-1 bis F-7 und Träger `slice-242` für den Kettenspeicher.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- `ARC-056`, `ARC-071`, `ARC-072`, `SPEC-087`, `SPEC-123` c), `SPEC-241` Nr. 2 c), `SPEC-340` Nr. 2,
  `SPEC-341` Nr. 3, `SPEC-359` Nr. 6 und 10 b), `SPEC-366` Nr. 3 d), `SPEC-408` Nr. 9 und `SPEC-458` Nr. 3, 5.
- `AGENTS.md` §3 und §4. Gegenstände aus dem vorigen Review bleiben über F-1 bis F-7 nachvollziehbar.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | F-2 aus dem Erstreview bleibt beim Objektbezug offen. Ein abgewiesener `MANAGED_WRITE` mit `objectRef.typeId = account_of` und ohne `organisation.relationTypeId` wird als `ORGANISATION_CHANGE` angenommen. Mit `objectRef.typeId = org_unit` und `organisation.relationTypeId = identity_manager` werden ferner zwei widersprechende Typbezüge angenommen. | `SPEC-123` c), `SPEC-341` Nr. 3 und b) | `AuditOrganisationFields.kt` · `typeId?.takeIf(MANAGED_RELATION_ACTIONS::containsKey)` | ja, API-Gegenproben in `make test` | Wächter akzeptiert eine fachfremde Audit-Feldform |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 des Erstreviews · fehlender Audit-Schlüssel | Behoben. Die fachliche Ausnahmeprüfung erfasst auch `Error` und wertet sie als `FAIL`. Der neue Mutant führt exakt `AKP-CT-02` und `ISO-01` im Katalog. Die eingebauten Ausfälle der Verwahrung verbleiben in `AKP-CT-03` beim Infrastruktur-Orakel. |
| F-2 des Erstreviews · Organisationsaktion | Teilweise behoben. Die in der Organisationsgruppe ausdrücklich genannte Relation wird gegen die Aktionsmenge geprüft. Die Orakel sichern die Grenze der Organisationseinheit für `RESPONSIBLE_CHANGE` sowie die erlaubten Relationsarten. Der verbleibende Befund betrifft bereits bekannte Typangaben im Objektbezug. |
| F-3 des Erstreviews · ruhende Stellung | Behoben. Die Stellung verlangt kanonischen UUID-Text, wenn eine Kennung vorliegt. Eine erfolgreiche Bestätigung braucht die Kennung. Fehlende, verkürzte und frei formulierte Werte sind im Orakel getrennt. |
| F-4 des Erstreviews · Laufende in Quarantäne | Behoben. Quarantäne verlangt die Fortschrittsgruppe und einen Code aus der fachlichen öffentlichen Menge oder den ausdrücklichen Audit-Fallback. Welcher Code zum tatsächlichen Lauf gehört, bleibt am produktiven Schreiber. |
| F-5 des Erstreviews · Zählermenge | Behoben. Der Vollbericht trägt die 22 geschlossenen Schlüssel aus `SPEC-359`, mit Nullwerten und ausschließlich nichtnegativen Zahlen. Der Test unterscheidet fehlende, zusätzliche und negative Werte. |
| F-6 des Erstreviews · Zieländerung und Neuableitung | Behoben. Fachliche Zustände sind an die passende Änderungs- oder Ableitungskennung gebunden. Die Abweisung einer Zieländerung übernimmt keine Neuableitung und keine Freischaltung. |
| F-7 des Erstreviews · JVM-Form | Die R2-Korrektur ändert die öffentliche Form von `AuditOrganisationChange` nicht erneut. Die in R1 dokumentierte `copy`-Erweiterung bleibt. Der weiter sichtbare alte JVM-Konstruktor wurde im Diff nicht verändert. |
| Statische Nachweise | `git diff --check 965e4f3d d504f176` Exit 0. Das Implementer-Log trägt Architektur, SOLID und Doku mit jeweils 0 Befunden. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wächter akzeptiert eine fachfremde Audit-Feldform.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft die geschlossene Feldform im Audit-Draft.

**Übergabe:** Der feste Diff und die beiden beobachtbaren Objektbezüge gehen an den Implementer. Die
Katalogwirksamkeit und JVM-Prüfung folgen im laufenden gemeinsamen Gate. Die Nachschau enthält keinen eigenen JVM-Lauf.
