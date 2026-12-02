# Review-Report: ADR-Nachzüge IAM-Paket (0016, 0018, 0026, 0051) — 2026-12-02

**Review-Art:** Design — Nachzüge von vier `Proposed`-ADRs gegen die Pflichtpunkte der Entscheidungsvorlage
[`2026-12-02-adr-annahme-wave-002.md`](2026-12-02-adr-annahme-wave-002.md) §3.3, gegen Spezifikation, Lastenheft, Sicht
und die ADRs [0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7,
[0021](../plan/adr/0021-workflow-engine.md) Nr. 5, [0067](../plan/adr/0067-port-module-und-domain-modelle.md),
[0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) und
[0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), und gegen die Form nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md`. Nicht geprüft wird gegen die DoD (Verifier).

**Gegenstand:** `ebf4963` ([ADR-0016](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md)),
`2cf8bf2` ([ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md)), `c53d3ac`
([ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md)), `d1cabba`
([ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md)); Stand `d1cabba`. Gelesen zum Maßstab: die
Berichte `2026-12-02-adr-paket-kern.md` und `2026-12-02-adr-paket-persistenz.md` (`origin/main`) und
`2026-12-02-adr-0073.md`, besonders F-9.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Der Auftraggeber (w3) hat keine der vier ADRs und keinen der Nachzüge geschrieben. Er hat `slice-054`
gebaut, das das Keycloak-Ziel berührt
([ADR-0016](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md)). Der Bericht prüft deshalb auch, ob 0016
zu dem gebauten Trust-Manager des Keycloak-Ziels etwas sagt, das ihm widerspricht (I-1).

**Eingangs-Kontext:**

- die vier Diffs (`git show <hash>`), die Vorlage §3.3 und §5 Querbefunde
- `Schärft:` je ADR (alle `SPEC-*`- und `ARC-*`-Kennungen maschinell gegen `spec/specification.md` und
  `spec/architecture.md` gelesen); `SPEC-106`, `SPEC-109`, `SPEC-117`, `SPEC-125`, `SPEC-141`, `SPEC-150`, `SPEC-155`,
  `SPEC-224`, `SPEC-225`, `SPEC-267`, `SPEC-279`, `SPEC-501`, `SPEC-508`, `SPEC-531`
- [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)
- [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (Proposed), Index `docs/plan/adr/README.md`
- `AGENTS.md` §3; Skill Version 8

---

## Maßstab und Ergebnis je Frage

1. **Präzisiert oder verschiebt?** Keiner der vier Nachzüge verschiebt eine Entscheidung. 0016 und 0026 (Trigger) fügen
   Bedingungen hinzu; 0026 Nr. 2 verlegt allein den Zweck-Satz an den Wechsel, an dem ihn das Lastenheft führt; 0018
   ändert Zählung, Verweis und Trigger; 0051 gleicht Titel und Kernsatz an Nr. 1 und
   [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) an, die schon
   „zwei Adapter“ sagen. Die Entscheidung von 0051 ist dieselbe.
2. **Pflichtpunkte der Vorlage:**

| ADR | Pflichtpunkt der Vorlage | Stand |
|---|---|---|
| 0016 | Trigger zu Nr. 6 (Zuschnitt, BOM) | geschlossen; `SPEC-106` und `SPEC-109` tragen die Messgröße |
| 0016 | Trigger zu Nr. 8 (Testinstanz, Proxy, testeigener Issuer) | geschlossen; Bezug `SPEC-117` stimmt |
| 0016 | Kopf-Datum und Geschichte angleichen | geschlossen (Datum = letzte Zeile) |
| 0018 | Nr. 27 auf „deklariert in `open-iam-api`, umgesetzt in `open-iam-provisioning`“ | geschlossen am Wortlaut; Rest L-3 |
| 0018 | SAP SuccessFactors als Ziel nennen (Kontext, Zählung) | teilweise: Kontext, Zählung und Option D tragen es, Nr. 2, Fitness Function und erster Trigger nicht (L-1) |
| 0018 | Werkzeugverweis [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) → [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) (zwei Stellen) | geschlossen |
| 0018 | Sammeltrigger Nr. 8, 9, 11, 12, 22, 27, 28, 30, 31 | geschlossen als Form; zwei Klauseln für `successfactors` schon erfüllt (F-1) |
| 0018 | Geschichte um die Nachträge Nr. 20–31 | geschlossen |
| 0026 | Zweck-Satz Nr. 2 an `SECURITY_HOLD` → `LEFT` | geschlossen (stimmt mit dem Lastenheft überein) |
| 0026 | Trigger Nr. 3 | geschlossen |
| 0026 | Trigger Nr. 8 über den Restore-Fall hinaus | geschlossen als Form; erste Klausel für `successfactors` schon erfüllt (F-1) |
| 0051 | Titel, Kernsatz, Option A, positive Konsequenz, erster Trigger auf CSV und SuccessFactors | geschlossen; Index trägt den Titel gleichlautend |
| 0051 | Trigger Nr. 5 und Nr. 6 | geschlossen |

3. **Neue Fehler:** keiner gegen Spezifikation, Lastenheft oder eine Accepted-ADR.
   - Alle `Schärft:`-Kennungen der vier ADRs lösen auf eine vorhandene Section oder Zeile auf (maschinell geprüft,
     `make docs-check` löst die Anker). Die neuen Trigger von 0016 nennen `SPEC-106`, `SPEC-109` und `SPEC-117`; alle
     stehen in `Schärft:`.
   - 0018 Nr. 27 stimmt mit `SPEC-501` Nr. 1 (`TargetReferencePort … Driving Port, open-iam-api; Umsetzung
     open-iam-provisioning`) und `SPEC-279` überein. [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
     Nr. 7 (`IamBackgroundWorkPort`, `SPEC-531`) betrifft Worker, nicht diesen Port; kein Widerspruch.
   - 0051 Nr. 5 („Worker der Module führen Läufe aus“) und der neue Trigger berühren 0060 Nr. 7 und 0021 Nr. 5 nicht.
   - Werkzeugverweis auf 0069: Der abgelöste Teil von
     [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) ist die Prüftechnik; 0018 nennt jetzt 0069
     (`ARCH-NEG-10` steht in `SPEC-082` und im Sensor).
4. **Form nach Modul 4:** Trigger je Teilentscheidung in 0016, 0026 und 0051 vorhanden, in 0018 je Nummer mit
   Messgröße „ein Fall“. Historie-Zeile mit Verfallsvermerk bei allen vier. Kein `slice-`/`wave-`-Kennzeichen im
   ADR-Text; allein der Dateiname des Berichts in der Historie-Zeile trägt `wave-002`, wie in den früheren Paketen.
   Kopf-Datum und letzte Historie-Zeile gleich.
5. **Fitness Function:** siehe L-1, L-2 und I-2.

### Der Sammeltrigger von 0018 — beobachtbar oder Absichtserklärung?

Beobachtbar. Jede der neun Zeilen nennt eine Bedingung, die an einem Fall festzustellen ist (ein Zugriff ohne
`provisioning.order.read`, ein Auftrag, der nach dem Entfernen stehen bleibt, ein `system:`-Name als Benutzer, ein
Ereignis mit Klartext-Namen), und deckt sich mit dem Wortlaut der Nummer. Zwei Einschränkungen: F-1 (für
`successfactors` erfüllt) und I-3 (die Zeilen zu Nr. 8, 9, 12, 27 und 30 beschreiben einen Verstoß gegen die
Entscheidung, nicht eine kippende Annahme; wer den Fall bemerkt, nennt der Trigger nicht).

### Zu den Besonderheiten laut w1

- **0018 Nr. 27 gegen 0060 Nr. 7 und `SPEC-531`:** passt; der Port der Verweisfunktionen ist ein anderer als der
  Hintergrundarbeits-Port. Rest L-3.
- **0026 Zweck-Satz:** `lastenheft.md` führt den Zweck „damit zwischen Sperre und Austritt kein Konto aktiv wird“ am
  Wechsel `SECURITY_HOLD` → `LEFT`; die ADR nennt jetzt dasselbe, samt „ohne Reaktivierung dazwischen“ (so auch
  `SPEC-224`, Zeile `CHANGE_REASON`).
- **0051 Titel und Index:** gleichlautend, nur diese Zeile des Index geändert.
- **0016 und Trust-Manager von `slice-054`:** I-1.
- **[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) gegen 0018 Nr. 1 und Nr. 31:** I-4.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Zwei neue Trigger-Klauseln sind für das Ziel `successfactors` nach der Spezifikation und dem Lastenheft schon erfüllt, ohne dass etwas versagt hat: 0026 „eine Identität wird gelöscht, obwohl ein verwaltetes Konto in einem Ziel besteht, das weder gelöscht oder deaktiviert noch ausdrücklich freigegeben ist“ trifft jedes Löschen mit SuccessFactors-Konto (`SPEC-125` i) (4): „hindert in keinem Fall“); 0018 Nr. 31 „ein zurückgenommener Wert trägt im Ziel weiter eine Anmeldung oder ein Recht“ trifft ein Ziel, in dem das System nie einen Wert entfernt ([`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung): „Nicht erfasst ist das Entfernen eines Werts in SAP SuccessFactors“). Das Trigger-Audit der Welle-Closure meldet beide beim ersten SuccessFactors-Lauf als eingetreten; entweder wird bei jedem Fall neu geprüft oder der Trigger als Rauschen übergangen. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee (Re-Evaluierungs-Trigger als beobachtbare Bedingung); [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) Nr. 8; [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 31 | `docs/plan/adr/0026-lebenszyklus-der-identitaet.md` · „eine Identität wird gelöscht, obwohl ein verwaltetes Konto in einem Ziel besteht“; `docs/plan/adr/0018-provisionierungsziele-connector-vertrag.md` · „ein zurückgenommener Wert trägt im Ziel weiter eine Anmeldung“ | nein | Trigger-Bedingung durch eine Ausnahme der Spezifikation für ein Ziel schon erfüllt |
| L-1 | LOW | 0018 zählt jetzt sieben Zielfamilien (Kontext, „Entscheidungsdruck“, Option D „sieben Adapter“), die Entscheidung Nr. 2 („Ein Connector-Adapter je Zielfamilie“) führt SCIM, LDAP, Cloud, JDBC, Active Directory und Keycloak, nicht SuccessFactors; die Zeile „Integrations-E2E je Familie“ der Fitness Function nennt vier Make-Target-Paare ohne `make successfactors-e2e-embedded` (`SPEC-155`), und der erste Trigger nennt `SPEC-151` bis `SPEC-154` ohne `SPEC-508`. Die Vorlage forderte Kontext und Zählung; die Nachzüge stehen dort allein. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Ziel-Form: ADR (Fitness Function je Entscheidung) | `docs/plan/adr/0018-provisionierungsziele-connector-vertrag.md` · „Integrations-E2E je Familie“ | nein | Zählung im Kontext nachgezogen, Entscheidung und Fitness Function nicht |
| L-2 | LOW | 0051 nennt in Kernsatz und positiver Konsequenz den Nachweis „mit einer Emulation der Schnittstelle von SAP SuccessFactors“; die Fitness Function führt „E2E mit CSV-Fixtures und Fake-Zielsystem“ und „`IdentitySource` mit den CSV-Fällen“ ohne den SuccessFactors-Nachweis (`SPEC-508`). Der `Bezug:` im Kopf nennt weder [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) noch [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md), die Nr. 1 tragen. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Ziel-Form: ADR | `docs/plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md` · „E2E mit CSV-Fixtures und Fake-Zielsystem“ | nein | Aussage um SuccessFactors erweitert, Fitness Function und Bezug nicht |
| L-3 | LOW | 0018 Nr. 27 sagt „Der Port ist in `open-iam-api` deklariert und in `open-iam-provisioning` umgesetzt … nicht im Connector“, ohne den Port zu nennen. `SPEC-501` Nr. 1 führt zwei: `TargetReferencePort` (Driving, umgesetzt in `open-iam-provisioning`) und `TargetReferences` (Driven, umgesetzt vom Connector `open-iam-connector-ldap`). Die Aussage trifft nur den ersten; [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 1 nennt den zweiten. | `SPEC-501` Nr. 1 | `docs/plan/adr/0018-provisionierungsziele-connector-vertrag.md` · „Der Port ist in `open-iam-api` deklariert und in `open-iam-provisioning`“ | nein | Aussage über „den Port“, wo die Spezifikation zwei führt |
| I-1 | INFO | Kein Widerspruch zum Trust-Manager von `slice-054`: 0016 sagt nichts zur Zertifikatsprüfung. Nr. 4 nennt den JDK-eigenen HTTP-Client als Kandidaten und fordert vom Transport die Timeout-Budgets; die Transportabsicherung (Kette, Servername, `PKIX`) tragen `SPEC-141` Nr. 3 und `SPEC-267` Nr. 7, die 0016 in Nr. 5 allein für die Zugangsdaten (`SPEC-141` Nr. 4) zitiert. `KeycloakTarget` baut den Kontext aus Vertrauensankern mit `PKIX` über den JDK-Client, was Nr. 4 offenlässt. Zuständig: Architect, falls 0016 die Kante nennen soll. | `SPEC-141` Nr. 3 b), `SPEC-267` Nr. 7 | `docs/plan/adr/0016-identity-provider-und-provisioning-connector-integration.md` · „Als HTTP-Transport ist der“ | nein | ADR schweigt zu einer Eigenschaft, die die Spezifikation für den Connector verlangt |
| I-2 | INFO | Die Fitness-Function-Zeilen von 0016 („Werkzeugklassen: [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md)“) und 0026 („Architekturtest ([ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md))“) verweisen weiter auf [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) für die Architekturprüfung, deren Prüftechnik 0069 teilweise ablöst; die Vorlage nannte das nur für 0018 und 0040. Reiner Verweis, keine behauptete Technik, die es nicht mehr gibt. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee | `docs/plan/adr/0016-identity-provider-und-provisioning-connector-integration.md` · „Architekturtest (Werkzeugklassen:“ | nein | Werkzeugverweis auf teilweise abgelösten Teil |
| I-3 | INFO | Die Trigger von 0016 zu Nr. 8 nennen `make oidc-security-check`, `KC-E2E-001` und `KC-E2E-002`; ein Make-Target dieses Namens kennt das Makefile noch nicht (Spalte „Soll“ der Fitness Function). Der Trigger kann erst feuern, wenn das Gate besteht. In 0018 beschreiben die Zeilen zu Nr. 8, 9, 12, 27 und 30 einen Verstoß gegen die Entscheidung; welcher Fall ihn aufdeckt, nennt der Trigger nicht. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee | `docs/plan/adr/0016-identity-provider-und-provisioning-connector-integration.md` · „ein Token, das `make oidc-security-check` am testeigenen Issuer“ | nein | Trigger hängt an einem Soll-Gate |
| I-4 | INFO | Bei der Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) ist die Ablösung eine Folgepflicht dieser ADR, kein Befund gegen 0018 jetzt: 0018 sagt im Kontext, dass die Ausnahmen für SuccessFactors 0066 festlegt, und trifft sie nicht. Nr. 1 („ein Vertrag für alle Familien“) und Nr. 31 bleiben allgemein. 0066 Nr. 4 und Nr. 5 berühren zusätzlich 0026 (Nr. 2 und Nr. 4: Gründe wirken im Ziel nicht; Nr. 8: Konten hindern das Löschen nicht, `SPEC-125` i) (4)). Wird 0018 vor 0066 `Accepted`, ist die Qualifikation von Nr. 1 und Nr. 31 nur noch per Folge-ADR möglich; zuständig: Architect. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Hard Rule für Accepted-ADRs | `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` · „Ausnahmen in den Zusagen“ | nein | Folgepflicht der abhängigen ADR bei der Annahme |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| 0016: Trigger Nr. 6 und Nr. 8 gegen den Wortlaut der Nummern und `SPEC-106`, `SPEC-109`, `SPEC-117` | geprüft, ohne Befund |
| 0016: Kopf-Datum und Geschichte; Abhängigkeit von [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) (inzwischen `Accepted`) | geprüft, ohne Befund |
| 0018: Nr. 27 gegen `SPEC-501`, `SPEC-279`, [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7, [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 1 (siehe L-3) | geprüft, bis auf L-3 ohne Befund |
| 0018: Werkzeugverweis auf [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) an beiden Stellen; `ARCH-NEG-10` in `SPEC-082` und Sensor | geprüft, ohne Befund |
| 0018: Sammeltrigger je Nummer gegen den Wortlaut der Nummern 8, 9, 11, 12, 22, 27, 28, 30, 31 | geprüft, ohne Befund (F-1 für Nr. 31) |
| 0018: Geschichte (Zeile 2026-11-30 gegen Nr. 20–31) | geprüft, ohne Befund |
| 0026: Zweck-Satz Nr. 2 gegen [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und `SPEC-224`; Trigger Nr. 3 gegen Nr. 3 | geprüft, ohne Befund |
| 0051: Titel, Kernsatz, Option A, Konsequenz, erster Trigger, Index; Trigger Nr. 5 und Nr. 6 gegen die Nummern | geprüft, ohne Befund (siehe L-2) |
| Decken-Regel: `spec/` im Diff unverändert, kein Spec-Dokument nennt eine ADR | geprüft, ohne Befund |
| Hard Rule `AGENTS.md` §3.5: alle vier `Proposed`, keine Accepted-ADR im Diff berührt | geprüft, ohne Befund |
| Zeilen und Verweise: `make docs-check` auf `d1cabba` mit diesem Bericht | grün, Exit 0 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Trigger-Bedingung durch eine Ausnahme der Spezifikation für ein Ziel schon erfüllt ·
Zählung im Kontext nachgezogen, Entscheidung und Fitness Function nicht · Aussage um SuccessFactors erweitert,
Fitness Function und Bezug nicht · Aussage über „den Port“, wo die Spezifikation zwei führt · ADR schweigt zu einer
Eigenschaft, die die Spezifikation verlangt · Werkzeugverweis auf teilweise abgelösten Teil · Trigger hängt an einem
Soll-Gate · Folgepflicht der abhängigen ADR bei der Annahme

## Verdikt je ADR

| ADR | Verdikt |
|---|---|
| 0016 | annehmbar (I-1 bis I-3 blockieren nicht) |
| 0018 | mit Nachzug: die Klausel zu Nr. 31 für `successfactors` (F-1); L-1 und L-3 blockieren nicht |
| 0026 | mit Nachzug: die erste Klausel des Triggers zu Nr. 8 für `successfactors` (F-1) |
| 0051 | annehmbar (L-2 blockiert nicht) |

**HIGH:** keines. **Annahme-blockierend:** F-1, je ein Satz in 0026 und 0018.

**Übergabe:** Die Findings gehen an den Architect. Dieser Report ersetzt keine Verifikation.
