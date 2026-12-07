# Review-Report: slice-172, Vertrag der Initialisierungsteilnehmer — 2026-12-07

**Review-Art:** Spec. Prüfung des Entscheids zu `InitializationParticipant`.

**Gegenstand:** `slice-172`, Diff `cc8373c4..6adc6432`, Stand `6adc6432ce5362de978cc857a19136f22618ffb2`.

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

- `slice-172` §1 und §3, Lücke G-1 aus `slice-140`, [AGENTS.md](../../AGENTS.md).
- [SPEC-362, SPEC-411, SPEC-428 und SPEC-480](../../spec/specification.md),
  [ARC-103](../../spec/architecture.md#arc-103).
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
- [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Aufnahmestopp ist ein späteres Signal an „zuvor gestartete“ Worker. Schaltet die Komposition zwischen dem Setzen von `READY` und einem ausstehenden `startWorkers` ab, kann der Aufnahmestopp diesen Teilnehmer auslassen und der verspätete Rückruf Arbeit nach `SHUTTING_DOWN` freigeben. | `SPEC-428` Nr. 2, 3 h) und 7, [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) Nr. 1–2 | [`spec/specification.md`](../../spec/specification.md) · „die lokale Aufnahme neuer Arbeit der zuvor gestarteten Worker“ | ja — Vertragsfall mit gehaltenem Startsignal und gleichzeitigem `shutdown`; keine neue Arbeitsaufnahme | Startsignal kann Aufnahmestopp überholen |
| F-2 | MEDIUM | Die Rückrufe nach der Zustandsfreigabe schließen nur fachliche Initialisierungsfehler aus. Wirft ein Teilnehmer eine gewöhnliche Laufzeitausnahme beim Startsignal oder bei der OIDC-Quittierung, bleibt offen, wie `initialize` nach sichtbarem `READY` endet, obwohl Nr. 3 h) den vorausgehenden Schritt als letzten möglichen Fehler festlegt. | `SPEC-428` Nr. 3 h), 4, 5 und 7, [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) Nr. 4 | [`spec/specification.md`](../../spec/specification.md) · „Sie erzeugen keinen fachlichen Initialisierungsfehler“ | ja — Vertragsfall am Signalrand bei festgelegter Ausnahmegrenze | Fehlergrenze nach Zustandsfreigabe unklar |
| F-3 | HIGH | Die Teilnehmer-API erreicht die verbindliche Wiederanwendung der IAM-Vermerke in Nr. 3 f) nicht. `applyRestore` ist an Nr. 3 d) und `RestoreNotice` gebunden, während Vermerke bei jeder Initialisierung nach dem Löschprotokoll anzuwenden sind; der Speichervertrag `DurableMarkLedger` trägt nur `record` und `closed`. Ohne einen neutralen Aufrufweg in f) kann eine Instanz mit verworfenen Sperr- oder Zurückhaltungsvermerken `READY` werden. | `SPEC-362` Nr. 5 a) und 6, `SPEC-411` Nr. 8, `SPEC-428` Nr. 3 f), [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) Nr. 2 | [`spec/specification.md`](../../spec/specification.md) · `applyRestore(restore: RestoreNotice): Unit`, „Mit `RestoreNotice` wendet `applyRestore` in Nr. 3 d)“ | ja — `E2E-025` bzw. `SEC-70` mit Vermerken und Start ohne `RestoreNotice` | Pflichtphase ohne Teilnehmer-Aufrufweg |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Phasen a), c), d), e) | Die Hooks liegen bei der bestehenden Konfigurationsprüfung, der Bestandsprüfung nach den nötigen Verbindungen, den zugewiesenen Restore-Schritten nach dem Audit-Restore und der Erfassung der Installationseinstellungen. Die Bindungsreihenfolge greift laut Text nur bei einer innerhalb der Phase ungeregelten Teilnehmerfolge. |
| OIDC und Abhängigkeitsrichtung | Die einmal je Versuch gelesene Konfigurationssicht trägt Prüfung und Erfassung. Die Quittierung setzt erfolgreiche Auditierung voraus. Der einzelne Mandant braucht weiterhin seine belegte Abweichung nach `SPEC-480` Nr. 6 f). `IssuerKeyPolicy`, `PermittedTenants` und der Teilnehmervertrag liegen in `blf-api`; die Komposition bindet die Implementierungen. |
| Fehler vor `READY` | Für fachliche Fehler bleiben der vorgesehene Code, der betroffene Gegenstand und der bereits festgelegte Wiederholungsweg maßgeblich. Eine Serververbindung ist für die beiden Konfigurations-Hooks nicht vorgesehen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Startsignal kann Aufnahmestopp überholen ·
Fehlergrenze nach Zustandsfreigabe unklar · Pflichtphase ohne Teilnehmer-Aufrufweg.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-3 betreffen zugesagte Reihenfolge, Aufnahme und Wiederherstellung.

**Übergabe:** Lokal an den Architect. Die Prüfung war statisch.
