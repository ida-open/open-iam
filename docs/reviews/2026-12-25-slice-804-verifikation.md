# Verifikations-Report: slice-804 — Listeneinträge ohne Treffer melden — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:**
[slice-804](../plan/planning/in-progress/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md) am
Stand `ee4271f14`, Diff gegen `main` (`05a0aa6de`). Dazu eine Probe mit `main` `2730793ad`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `make <target>` statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als Tag und Pfad in Inline-Code statt
> als Link. Die Kennungen sind auf Wunsch des Auftrags verlinkt.

**Eingangs-Kontext:**

- Plan von
  [slice-804](../plan/planning/in-progress/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md) §1
  bis §8, [Code-Review](2026-12-25-slice-804-review.md) (Stand `fe0339a1a`); F-1 und F-2 sind in `7c8413d2a` behoben,
  nach dem Review
- [SPEC-082](../../spec/specification.md#spec-082--negative-architecture-fixtures) (`PROCESS-STRUCTURE-06`,
  Auswahllisten)
- [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Befund: korrektheitskritisch.** Die gehaltenen Körper sichern Übergänge und Entscheidungen. Fällt einer still aus
  der Prüfung, kann ein Umbau sie unbemerkt verändern. Zur Laufzeit wirkt der Prüfer nicht.
- **Bestand: korrektheitskritisch**, aus demselben Grund. Betroffen war ein Eintrag.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Bestand gemessen und bereinigt | erfüllt | §3 nennt die Messung je Liste und JDK. `known` steht am Eintrag `RulePackageKt`; mit dem alten Eintrag meldet der Lauf ihn auf beiden JDKs. Heute trifft jeder Eintrag |
| Befund auf beiden JDKs, unabhängig von der Sollform | erfüllt | Echte Umbenennung im Kern, auch mit nachgezogener Sollform rot, siehe unten |
| Jede Zelle mit Fall und roter Mutation, Satztabelle | erfüllt | G1 bis G10 gelesen, jede hat ihren Fall. Acht eigene Mutationen, dazu die zwanzig des Reviews. Zu G2 siehe V-1. Die Satztabelle stimmt |
| `@spec`, Matrix | erfüllt | Keine neuen Kotlin-Fälle. `spec-abdeckung.sh` in der Kopie mit den Testberichten des Laufs: 0 Befunde, Matrix unverändert |
| `make stempel-check` | erfüllt auf `ee4271f14` | Selbst ohne Docker gefahren: gültig, keine Einheit genannt |
| E2E-Targets | entfällt | Der Diff ändert keinen Auslöser nach [SPEC-542](../../spec/specification.md) Anm. 10 Nr. 7 |
| `make gates` | erfüllt auf `ee4271f14` | Der Nachweis nennt Commit und Baum, der Arbeitsbaum ist sauber. Nach dem Einmischen neu |
| Review | erfüllt | F-1 und F-2 sind nach dem Vorschlag des Reviews behoben und hier gegengelesen |
| Closure-Notiz, Register, Risiken, Paarungen | offen | §7; zwei Risiken in §6 ohne Ausgang |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Bruchproben

**Echte Umbenennung.** In einer Wegwerfkopie von `ee4271f14` heißt `ProcessKernel.claimPlan` jetzt `planClaim`, und die
Klasse `ProcessClaimPlanner` heißt `ProcessClaimPlans`. Danach lief jeweils das ganze `make process-proof-check`.

| Lauf | JDK 21 und JDK 25, gleich |
|---|---|
| ohne Änderung | Exit 0, 3908 Formen, 0 Befunde |
| umbenannt, alte Sollform | rot: 2 Befunde `PROCESS-STRUCTURE-06`, daneben 10 Abweichungen der Sollform |
| umbenannt, Sollform aus dem Lauf nachgezogen | rot: dieselben 2 Befunde, keine Abweichung der Sollform |

Die beiden Befunde nennen `blf/process/ProcessClaimPlanner` als Klasse, ohne ihren Namen `plan`, und
`blf/process/ProcessKernel.claimPlan`. Der Anlass des Slice ist damit am echten Code belegt.

**Prüfer.** Mutiert in Kopien, gefahren gegen die gebauten Klassen des Arbeitsbaums, je auf beiden JDKs:

| Mutation | Ergebnis |
|---|---|
| Der Bericht des Laufs setzt leere Listen ein (F-1 des Reviews) | rot, Exit 2 am Neutralbeispiel |
| `check` ruft statt dieses Berichts die Fassung mit eigenen Listen und übergibt leere | **grün**, V-1 |
| beobachtete Aufrufe leer | rot, Exit 2 am Neutralbeispiel |
| Trefferprüfung allein auf JDK 21 | rot auf JDK 25 |
| `claimOne_alt` ergänzt | rot, genau ein Befund |
| `known` wieder an `RulePackageReader` | rot, genau ein Befund |
| Klasse ergänzt, die es nicht gibt | rot, genau ein Befund |
| Methode eines beobachteten Aufrufs, die es nicht gibt | rot, genau ein Befund |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | F-1 ist behoben: Der Lauf übergibt keine Listen mehr, und das Neutralbeispiel prüft den Bericht, den er ruft. Ungedeckt bleibt allein, dass `check` diesen Bericht ruft. Wer dort bewusst die andere Fassung mit leeren Listen ruft, bleibt grün. Ein versehentlicher Verlust ist so nicht mehr möglich; Handlungsbedarf besteht nicht. G2 nennt die Mutation aber „der Hauptlauf übergibt leere Listen“ | Plan §3 G2 | `ProcessProofFitness.java` | ja, Mutation | Bezeichnung der Mutation |
| V-2 | INFO | Außerhalb dieses Slice: [slice-762](../plan/planning/done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md) ändert die Entscheidung der Policy, und der Lauf meldet nichts, weil `decideForAuthorization` in keiner Liste steht. Gehalten ist `TenantModelPolicy.decide`, das seit 2026-12-08 nur dorthin weiterreicht, also schon vor Aufnahme in die Liste. Es ist kein Verlust durch einen Umbau, sondern eine Lücke der Auswahl | [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) | `ExpressionProofPolicy.java`, `TenantModelPolicy.kt` | ja, Probe mit `2730793ad` | Körper außerhalb der Auswahl |

**Vorschlag zu V-1:** In G2 „der Hauptlauf übergibt leere Listen“ ersetzen durch „der Bericht des Hauptlaufs setzt
leere Listen ein“.

**Vorschlag zu V-2:** Nicht hier, weil §1 die gehaltenen Körper unverändert lässt. In einem eigenen kleinen Slice
`decideForAuthorization` am Eintrag `TenantModelPolicy` ergänzen und die neuen Zeilen der Sollform fachlich lesen.

## Plan gegen Code

- Jede geänderte Datei steht in §3, jede Datei aus §3 ist geändert. Die Festlegung beim Bau (ein Feld ist kein Treffer)
  steht im Plan und in der Sensor-Beschreibung.
- [SPEC-082](../../spec/specification.md#spec-082--negative-architecture-fixtures) und
  [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md) Nr. 1 bis Nr. 6 sind umgesetzt: Kennung, Exit 1,
  Liste, Klasse und Name, ein Befund für eine fehlende Klasse, beide Listen, beobachtete Aufrufe, je JDK, neben den
  übrigen Befunden.
- `soll.tsv` gewinnt genau drei Zeilen zu `RulePackageKt`; keine entfällt.
- Eine Lockerung gibt es nicht. Ein Ortsbefund hält den Vergleich mit der Sollform nicht mehr zurück, das ist strenger.
- Sensor-Beschreibung und Zeile in `harness/README.md` stimmen mit dem Lauf überein und nennen die Grenze.

## Probe mit `main` `2730793ad`

`main` mit [slice-762](../plan/planning/done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md) mischt sich ohne
Konflikt ein. `make process-proof-check` endet auf dem gemischten Stand mit Exit 0: 3908 Formen, 0 Befunde auf JDK 21
und JDK 25. Die Sollform braucht keine Änderung. Den Grund nennt V-2.

## Verdikt

**Frei: ja.** Kein Befund sperrt.

## Ausstehend für die Closure

1. `main` einmischen, dann `make gates` neu; `make integration-test` nur, falls `make stempel-check` eine Einheit nennt.
2. Diesen Report unter `docs/reviews/` ablegen, V-1 im Plan nachziehen, über V-2 entscheiden.
3. §7 mit Lerneintrag und Register, Ausgang der beiden Risiken, Häkchen; danach `git mv` nach `done/` als eigener
   Commit.
