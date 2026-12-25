# Review-Report: Planreview slice-806 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, Entscheidungen und den Code, auf dem der Slice aufsetzt.

**Gegenstand:**
[slice-806](../plan/planning/open/slice-806-decideforauthorization-in-process-proof-check-halten.md), Plan und Code auf
`main` `a46e56769`; dazu der Zweig von
[slice-743](../plan/planning/in-progress/slice-743-freigabeschluessel-der-installation-uebernehmen.md) auf `f2b95a72a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Ein Pfad auf den geprüften Gegenstand
> hält den Stand des Laufs fest. Die Kennungen sind auf Wunsch des Auftrags verlinkt.

**Eingangs-Kontext:**

- [SPEC-082](../../spec/specification.md#spec-082--negative-architecture-fixtures) (Auswahllisten),
  [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 5,
  [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1,
  [SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 6,
  [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
  Nr. 1 und Nr. 7
- [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md)
- [Verifikation zu slice-804](2026-12-25-slice-804-verifikation.md), V-2; `AGENTS.md` (Hard Rules)

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf. Der Hinweis V-2, aus dem der Slice folgt, stammt vom selben
Agenten wie dieses Review.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Schnitt lässt `checkScope` aus, ohne es zu nennen. `decideForAuthorization` prüft die Transaktion allein über diese private Methode, und auch sie steht in keiner Liste. E5 hält den Aufruf, nicht die Prüfung: Wer den Rumpf von `checkScope` leert, erhält weiter keinen Befund. §1 nennt als ausgelassen nur die Hülle; weitere nicht gehaltene Körper auf demselben Weg fehlen dort (Liste unten) | Plan §1, §3 E5; [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 b) | `TenantModelPolicy.kt` · „private fun checkScope“ | ja — Zelle E8 | Prüfung nur am Aufruf |
| F-2 | LOW | Der Maßstab des Lesens ist unvollständig. Die Zeitgrenze steht in SPEC-385 Nr. 6, der Geltungsraum vor jedem Lesen in SPEC-388 Nr. 1 und Nr. 7 a); der Plan nennt nur `SPEC-300` und `SPEC-382` Nr. 1. Er sagt auch nicht, wo der Körper zu lesen ist: `soll.tsv` hält allein Prüfsummen | Plan §2, zweiter Liefer-Punkt; §3 „Neue Zeilen“ | `TenantModelPolicyTest.kt` · „fremder Geltungsraum ist ScopeViolation vor jedem Lesen“ | nein — Review | Maßstab unvollständig |
| F-3 | LOW | Der Ort der Startbedingung trägt nicht: Der Plan von slice-743 nennt `soll.tsv` nicht, sein Zweig ändert die Datei aber. slice-806 nennt slice-743 zwar beim Namen, ein weiterer solcher Slice bliebe unbemerkt | Plan §4, Start | Diff slice-743: `tools/repo/process-proof/soll.tsv` | ja — `git diff --name-only main...<zweig>` | Beobachtungsort unvollständig |

### Nicht gehaltene Körper auf dem Weg der Entscheidung (zu F-1)

| Körper | Was er trägt | Vorschlag |
|---|---|---|
| `TenantModelPolicy.checkScope` | Transaktion passt zum Mandanten | in diesen Slice, eine weitere Zeile |
| `TenantModelPolicy.checkedEnvelope`, `foreignOperation` | Inhalt gehört zum Stand; nicht zugelassene Operation | auslassen, mit Grund; Fälle in `TenantModelPolicyTest` |
| `ModelEvaluation.path`, `target`, `step`, `forms`, `pseudonymsEqual`; Klasse `ModelPath` | Beziehungswege, Ziel, Aufwand, Gleichheit pseudonymisierter Werte | auslassen, mit Grund; Fälle in `ModelPathTest`, `ModelPathDecisionTest`, `PseudonymEqualityDecisionTest` |
| `CheckedPolicyView.kt`, `MutationReadView` | Hülle gegen fremde Zeilen | bleibt ausgelassen, wie im Plan |

Eine Sicherheitslücke ist das nicht: Der Code ist richtig, und die genannten Fälle halten ihn in `make test`.

## Wortlaute

Links sind von `docs/reviews/` aus gesetzt; im Plan ist der Pfad anzupassen.

### §1 (F-1)

Ziel:

> **Ziel:** `make process-proof-check` hält die Körper von `TenantModelPolicy.decideForAuthorization` und `checkScope`,
> sodass jede Änderung daran eine Abweichung der Sollform ist und fachlich gelesen wird.

Zum Ist, am Ende des zweiten Punkts:

> Die Transaktion prüft sie über die private Methode `checkScope`, die ebenfalls in keiner Liste steht.

Der Punkt „Keine weiteren Körper“ wird:

> - Keine weiteren Körper auf dem Weg der Entscheidung. Ihr Verhalten halten Fälle in `make test`:
>   - die Hülle in `CheckedPolicyView.kt` und `MutationReadView`: P1 bis P10 aus
>     [slice-762](../plan/planning/done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md); dass die Hülle
>     angelegt wird, hält danach der neue Eintrag;
>   - `checkedEnvelope` und `foreignOperation`: die Fälle zu Digest, Paket, Version und Operation in
>     `TenantModelPolicyTest`;
>   - `path`, `target`, `step`, `forms` und `pseudonymsEqual` an `ModelEvaluation` und die Klasse `ModelPath`:
>     `ModelPathTest`, `ModelPathDecisionTest` und `PseudonymEqualityDecisionTest`.

### §2 (F-1, F-2)

> - [ ] **Auswahl:** `decideForAuthorization` und `checkScope` stehen am Eintrag `TenantModelPolicy`; die Sollform
>       gewinnt genau die Zeilen dieser Körper samt ihren synthetischen Teilen, keine andere Zeile ändert sich oder
>       entfällt, auf beiden JDKs.
> - [ ] **Fachlich gelesen:** §3 nennt zu jeder neuen Zeile, was ihr Körper tut, geprüft gegen `SPEC-300` Nr. 5,
>       `SPEC-382` Nr. 1, `SPEC-385` Nr. 6 und `SPEC-388` Nr. 1 und Nr. 7 a); das Review liest sie unabhängig noch
>       einmal.

Dieselben Stellen gehören in „Berührte Spec-Stellen“.

### §3 (F-1, F-2)

In der Dateitabelle steht bei `ExpressionProofPolicy.java`: „`decideForAuthorization` und `checkScope` am Eintrag
`TenantModelPolicy`“. Neue Zelle, die wie E2 bis E6 zuerst ohne den Eintrag läuft:

| Zelle | Stand des Körpers | Erwartung | Rote Mutation |
|---|---|---|---|
| E8 | `checkScope` wirft nicht | Abweichung der Sollform | Rumpf von `checkScope` leer |

Unter „Neue Zeilen“ am Anfang:

> Gelesen wird der Körper in `build/reports/process-proof/jdk<n>/jvm-bodies.txt` neben dem Kotlin-Quelltext, nicht
> allein die Prüfsumme in `soll.tsv`. Erwartet sind vier Zeilen: `decideForAuthorization`, ihre zwei Lambdas und
> `checkScope`.
> Eine andere Zahl wird vor dem Fortschreiben geklärt.

In der Satztabelle steht bei [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
„Tatsächliche Struktur und Konsum“: „E1 bis E6 und E8“.

### §4 (F-3)

> Dazu ändert kein Slice in `in-progress/` die Datei `tools/repo/process-proof/soll.tsv` (Ort: die Pläne in
> `in-progress/` und je Zweig `git diff --name-only main...<zweig>`).

## Antworten zu den Fragen

1. **Das Ist stimmt.** `decide` ruft allein `decideForAuthorization`. `Basiskomposition.kt` und `BlfModelComposition.kt`
   rufen `decideForAuthorization` direkt; `DefaultAuthorizationStep` ruft den Port der Komposition, auch für mehrere
   Fragen einzeln. `TenantModelPolicy.decide` nutzen außer den Tests nur `decideBatch`, das im Hauptcode niemand für
   eine Entscheidung aufruft. Der gehaltene Körper `decide` liegt also nicht auf dem Weg der Komposition.
2. **Der Schnitt reicht mit `checkScope`.** `decideFromActive`, `checkedActive`, `evaluate`, `attempt` und die
   gehaltenen Methoden an `ModelRules` tragen den Rest und stehen schon in der Sollform.
3. **Die neuen Zeilen werden fachlich geprüft,** nicht nur übernommen: eigener Liefer-Punkt, Tabelle, Gegenlesung im
   Review und Rückführung bei einem Fehler. F-2 ergänzt Maßstab und Leseort.
4. **Die DoD ist prüfbar.** E1 bis E7 trennen; E2 und E3 fassen die beiden Zweige einzeln.
5. **Die Berührungen stimmen.**
   [slice-743](../plan/planning/in-progress/slice-743-freigabeschluessel-der-installation-uebernehmen.md) ändert
   in `soll.tsv` eine Zeile zu `Basiskomposition`.
   [slice-642](../plan/planning/open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und
   [slice-784](../plan/planning/in-progress/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) nennen
   slice-806 ihrerseits. Eine fachliche Überschneidung gibt es mit keinem, nur die gemeinsame Datei.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ausschluss von `decideInstallation` und Verbleib von `decide` | geprüft, ohne Befund |
| E7 und [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md) | geprüft; der Name trifft genau, seine Lambdas über den Zusatz mit `$` |
| Größe | klein, passt in einen Slice |
| Auslöser der E2E | keiner im Diff nach §3 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfung nur am Aufruf · Maßstab unvollständig · Beobachtungsort unvollständig

## Verdikt

**Frei:** ja. Kein Befund sperrt. Die Wortlaute zu F-1 bis F-3 kommen vor dem Start in den Plan; eine Nachschau ist
nicht nötig, wenn sie so übernommen werden. Der Start wartet weiter auf slice-743.
