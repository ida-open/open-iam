# Review-Report: slice-819 — 2026-12-31

**Review-Art:** Plan-Review gegen Lastenheft, Spezifikation und Entscheidungen.

**Gegenstand:** slice-819, Entwurf vom 2026-12-31 vor der Closure von slice-572.
SHA-256 des Entwurfs `239eb79d41111ff7296fa00f60c7c376acea402b333b5de88ffc64162ee55bfe`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-31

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

- Entwurf `slice-819-skalierung-der-neuberechnung-mit-bestaetigter-modulbindung-eingrenzen.md`,
  Planungshinweise und Neubewertung des Architects zu slice-572. Vergleich mit slice-572 §§2–4 und 6
  und dem Auftrag von slice-513. Überlappungen an ARC-103 mit slice-534 und slice-656 geprüft.
- [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
  SPEC-188, SPEC-190, SPEC-203 Nr. 2, 3 und 8, SPEC-428 Nr. 8, SPEC-441 Nr. 2 h) und i), SPEC-514 und ARC-103.
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1–3, Konsequenzen und Trigger,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).
  ARC-103 abgeglichen mit [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0082](../plan/adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [ADR-0159](../plan/adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) und
  [ADR-0168](../plan/adr/0168-fehlender-connector-einer-nicht-iam-bindung.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `make skalierungsmessung`, Ablageregeln der ADR-Belege.
  Frühere Reviews zu slice-572 am 25. und 30.12., Plan- und Code-Review zu slice-785 und Review zu slice-738.
- Lesende Prüfung des Messwegs im Arbeitsbaum von slice-572. Suchbegriffe umfassten
  `SPEC-190`, `SPEC-203`, `SCALING_MIN_SPEEDUP`, `ModuleUseStore`, `Modulbindung`,
  `pg_try_advisory_xact_lock_shared`, `schreib_tx_summe` und `isValid`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | INFO | Die Zeitmessung von `isValid` beginnt innerhalb der synchronisierten Prüfung. Die beiden Replikate nutzen eigene Sitzungen, daher bleibt das Warten konkurrierender Schreiber auf dieselbe Sitzung auch bei erreichter Quote ungeklärt. | [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md), Konsequenzen · slice-572 §6 | Entwurf slice-819 §1 · „Ein Versuch mit mehreren Fäden je Sitzung ändert das Profil.“ | nein, Grenze des Messprofils | Aussagegrenze bei getrennter Bindung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` und `docs/plan/adr/` | Geprüft, ohne Befund. Schutzfolge, Quotenziel nur für A und die beiden unabhängigen Auslöser von [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) bleiben erhalten. |
| `docs/plan/planning/` | Geprüft, ohne Befund. Die Wiederholung aus §1 trägt der erste Lieferpunkt. Die Aufteilung der Schreibzeit tragen Diagnose und Ausgang. Der dritte Punkt unterscheidet Zielerreichung, erneute Verfehlung mit belegter Ursache und offene Ursache. |
| `docs/plan/planning/observations/` und `docs/plan/adr/belege/` | Geprüft, ohne Befund. Der Entwurf datiert die Sichtung vor der Closure. Er trennt Fremdlast, zusätzlichen Messaufwand und beobachtete Zeitanteile. |
| `harness/sensors/` und `tools/repo/` | Geprüft, ohne Befund. Das reguläre Raster liefert fünf Läufe je Profil und Replikatzahl. Der vorhandene Diagnosemodus deckt in A allein zwei Replikate ab. Der Plan verlangt eigene Paare für beide Konfigurationen in einer Wegwerfkopie. |
| `referenzanwendung/src/messung/` und `blf/adapters/driven/blf-persistence-postgresql/` | Geprüft, ohne Befund an der Messbarkeit. Die Arbeitsverbindung sieht die Sperranfragen, die ursprüngliche Sitzung die Bestätigung. Das Schreibfenster reicht von `erhalten` bis `commitEnde`. Die verlangten Gegenproben betreffen fehlende und falsch zugeordnete Zeitmarken. |
| `docs/reviews/` | Geprüft, ohne Befund. Keine Übernahme eines Versprechens zum gesamten Lebenszyklus oder zu allen Transaktionseinstiegen in die Diagnose. |

**Nachrechnung.** Je fünf Dauern aus den A-Zeilen von `vor-stats.tsv` und `nach1-stats.tsv`, getrennt
nach einem und zwei Replikaten. Die Medianquotienten betragen 199789685138 / 130190705242 = 1,53459254
und 165820648267 / 123027169109 = 1,34783763. Je 10.000 × 10⁹ geteilt durch den Median in Nanosekunden
ergibt gerundet die vier Durchsätze aus §1. Die Werte allein belegen keine Ursache.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Aussagegrenze bei getrennter Bindung

## Verdikt

**Merge-blockierend:** nein. F-1 ist im Entwurf ausdrücklich abgegrenzt. Der Schutz bleibt aktiv.
Die unveränderte Messung liefert die Quote. Die Release-Prüfung mit Provisionierungsdauer und
verbindlichen Gegenproben verbleibt bei slice-513.

**Übergabe:** Der Planner erhält den Bericht zur Vorbereitung von slice-572. Dessen vollständiger
Nachlauf einschließlich Profil B und der Abschlussstatus lagen außerhalb des Planreviews.
Der Start von slice-819 setzt die in §4 benannten Belege und die Closure von slice-572 voraus.
Keine Ausführung von Gates oder Messungen. Die Verifikation erfolgt separat.
