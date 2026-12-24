# Review-Report: slice-722 — Verifikation — 2026-12-24

**Review-Art:** Verifikation (Modul 11) — gegen DoD und Spezifikation, dazu Plan gegen Code.

**Gegenstand:** Zweig `slice-722` @ `57beaa544`, Basis `765f7c23a`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Ergebnis:** Der Liefer-Punkt ist bestätigt, Code und Spezifikation stimmen überein. Es gibt keinen Befund am Code.
Ein DoD-Punkt (Satztabelle) ist nicht ganz erfüllt; das ist eine kleine Ergänzung im Plan vor der Closure (V-1).

Dieser Bericht liegt nur hier als Text. Im Arbeitsordner habe ich nichts geändert (`git status` leer). Für die DoD
muss er als Datei unter `docs/reviews/` abgelegt werden.

## Findings

| ID | Kategorie | Befund | Behebung |
|---|---|---|---|
| V-1 | LOW, vor der Closure beheben | Die Satztabelle in §3 ist nicht vollständig. **(a)** `SPEC-119` Nr. 3 d) endet mit „Prüfung: `SEC-18`, `PROV-E2E-003` und `LC-E2E-014`“; die Tabelle nennt nur `PROV-E2E-003`. `LC-E2E-014` steht in slice-660. `SEC-18` (Teilberechtigung bei der Sammel-Wiederaufnahme, je Connector) nennt unter `docs/plan/planning/` kein Slice, auch slice-512 nicht. Die Lücke bei `SEC-18` ist älter als dieser Slice. **(b)** `SPEC-483` Nr. 6 d) (eigene Person) und f) (Bedingung entscheidender Handlungen) fehlen als Zeile, obwohl `POR-SC-09` sie prüft. | Zeile „Prüfung“: `SEC-18` an slice-512 oder einen anderen Slice, dessen Plan es dann auch nennt; `LC-E2E-014` an slice-660. Die Zeile „Berechtigung, leere Menge …“ um „eigene Person, Bedingung (`POR-SC-08` bis `POR-SC-10`)“ ergänzen. |
| V-2 | INFO | Der Zustandsraum stand beim Beanspruchen noch als „vorläufig“ in §3. Die Matrix kam mit 370420cca, also nach dem Übergang nach `in-progress`, aber vor dem Code (5ed66b356). Die DoD verlangt sie vor dem Übergang. Der Slice ging außerdem direkt von `open/` nach `in-progress/`. | Keine Nacharbeit; in §7 nennen. |

F-1 des Code-Reviews (INFO) blockiert nicht.

## DoD-Punkte

**Kritikalität:** Der Liefer-Punkt ist sicherheits- und korrektheitskritisch. Geschützt ist, welche Aufträge eine
einzige Entscheidung freigibt. Eine zu weite Menge nähme Aufträge mit `PRIVILEGE_EXCEEDED` oder `SCOPE_VIOLATION`
wieder auf, ein überholter Auftrag stellte alten Zugang wieder her. Bei einer zu engen Menge bliebe ein Entzug liegen.
Der Bestand ist aus demselben Grund kritisch (Berechtigung, Vier-Augen). Die übrigen Punkte sind Nachweis- und
Pflegepflichten und für sich unkritisch.

| Punkt | Stand | Beleg |
|---|---|---|
| **Vertrag** (KDoc, WA-1 bis WA-3 grün, Mutationen rot) | **bestätigt** | KDoc in `ProvisioningOrders.kt` und `ResumeTargetScenarios.effect` nennen beide Gründe. `contract-test`: 599 Fälle PASS. Eigene Mutationen siehe unten. |
| Zustands- und Satztabelle | **teilweise** | V-1, V-2. Matrix und Zellen selbst sind vollständig. Der Plan zitiert keine ADR, deren Fitness Function diesen Slice trifft; [ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) überlässt die Frage ausdrücklich der Spezifikation. |
| Bestand | bestätigt | `POR-SC-08` bis `POR-SC-10`: im Diff allein ein Literal durch die Konstante ersetzt. `ViolationTests` selbst gefahren (JDK 21): 1615 Fälle, 0 Fehler. Umzugsbilanz: 4144 zu 4144 Fälle, 0 bilanzpflichtig. |
| Mutationen auf committetem Stand | bestätigt | `mut.log` des Implementers stimmt Zeile für Zeile mit der Tabelle in §3 überein; dazu die eigene Stichprobe. |
| Tags und Matrix | bestätigt für den Zweig | `@spec SPEC-299 Nr. 2 c)` am geänderten Fall; `POR-SC-07` kommt über den Vertragsbericht. `spec-abdeckung`: 0 Befunde, Matrix committet. Kommt `main` noch einmal in den Zweig, ist sie neu zu erzeugen. |
| `port-signaturen-check` | bestätigt | Prüfskript selbst gefahren, Exit 0. |
| `stempel-check` | bestätigt | `bash tools/repo/stempel.sh check` selbst gefahren: Exit 0, keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt. |
| E2E an der Closure | entfällt | Kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff (nichts unter `referenzanwendung*/`, `tools/repo/`, kein Gradle-Rahmen). |
| `make gates` | bestätigt | `gates.log` ist bis zum letzten Gate grün. Der Nachweis in `.harness/state` nennt 57beaa544, und sein Baum-Hash gleicht dem selbst berechneten. Nicht wiederholt. |
| Review und Verifikation | offen: Ablage | Der Plan-Review liegt im Repo. Code-Review und dieser Bericht fehlen noch unter `docs/reviews/`. |
| Doku-Update | bestätigt | `ziele-und-quellen.md` Schritt 3 und `architecture.md` (Diagramm und Text) nennen beide Gründe; der verlinkte Abschnitt existiert. |
| Closure-Notiz, Register, Risiko aus §6, Paarungen der Welle | offen | Sache der Closure bzw. der Welle. |

**Stempel zum Stand:** `check` rechnet nur die Hashes der Integrations- und Generator-Einheiten nach. Für die
Test-Einheiten ist der Beleg der `gates`-Lauf auf 57beaa544, der ihre Stempel nach Hash-Vergleich übernommen hat
(`spec-abdeckung` und `contract-test`: „53 von 53 stempelbaren Einheiten übernommen“).

## Bewusstes Brechen

Klon von 57beaa544, Mutationen am Double. Ohne Mutation war am Anfang und am Ende alles grün. Jede Mutation färbte
genau `POR-SC-07` rot, mit passender Meldung:

| Zelle | Mutation | Meldung |
|---|---|---|
| WA-1 | Vorzustand: nur `RETRIES_EXHAUSTED` zählt | Menge |
| WA-1 | allein bei `TRANSPORT_NOT_SECURED` bleiben beide Zähler, nur `readRetries` oder die Version unverändert (drei Läufe) | „Wirkung“ |
| WA-2 | alle Gründe außer `PRIVILEGE_EXCEEDED` und `SCOPE_VIOLATION` zählen | Menge |
| WA-2 | zusätzlich zählt `BINDING_VIOLATION` | Menge |
| WA-3 | der überholte Auftrag mit `TRANSPORT_NOT_SECURED` wird aufgenommen | „überholte Aufträge“ |
| WA-3 | er wird nicht genannt | Menge |
| WA-3 | er wird abgewiesen, aber geändert | „ändert den Auftrag“ |

Klon und Hilfsdateien sind gelöscht.

## Plan gegen Code

- **Dateitabelle:** Sie deckt sich mit dem Diff. Jede geänderte Datei steht darin, dazu der Plan selbst; keine
  genannte Datei fehlt.
- **Gründe:** Die zwölf übrigen Gründe in `OTHER_REASONS` und die elf in `PERMANENT` gleichen `SPEC-139`.
- **Katalog:** Die drei neuen Verletzungen stehen in `BatchDefect` und in `ProvisioningOrderCatalog.batches`, je mit
  genau `POR-SC-07`.
- **Verweise nach slice-512:** Sie haben dort einen Träger. SW-1 nennt `PROVISIONING_DECISION` mit `RESUMED` und
  `REJECTED`, `PROVISIONING_RESUME_REJECTED` und das Lesen zuerst, je mit Mutation. `PROV-E2E-003` steht dort
  vollständig in der DoD.
- **DoD gegen Abgrenzung:** Keine DoD-Zeile sagt etwas zu, das §1 ausschließt.
- **Commits:** Alle vier tragen eine Kennung.

## Offen bis zur Closure

1. V-1 im Plan ergänzen und `SEC-18` einem Slice zuordnen, der es nennt.
2. Code-Review und Verifikation unter `docs/reviews/` ablegen.
3. §7 schreiben (mit Lerneintrag und V-2), Beobachtungs-Register fortschreiben, Ausgang für das Risiko aus §6 („weiter
   offen“ bis slice-512 passt), DoD-Häkchen setzen, danach reiner `git mv` nach `done/`.

`main` stand bei der Prüfung noch auf der Basis. Bleiben es reine Doku-Änderungen, genügt danach `make
docs-check-host`. Eine Nachverifikation ist nicht nötig.
