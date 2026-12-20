# Review-Report: Welle 004, Modulverzeichnis und Abnahme der Löschpfade — 2026-12-20

**Review-Art:** Plan-Review gegen Lastenheft, Spezifikation und ADR.

**Gegenstand:** Basis `f0cbd40fe`, Teilpatch `564-510-zuordnung.patch` und Entwurf `564-gesamt-mit-start.patch`.
SHA-256 des Teilpatches: `b0c052cdfb69edeb57771693014aa9be8a0de0871d600a09afef190497a822f7`.
SHA-256 des Gesamtentwurfs: `9a6154f85b15425bba2088dc6f249f8d1a02522f045d10ac06b75db534228191`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-20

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

- `slice-564`, `slice-510`, `slice-315`, `slice-458`, `slice-558` §3 F01c, W004 §5, Roadmap W005.
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene).
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  Nr. 3, 6 und 7 samt Fitness Functions,
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 7.
- [AGENTS.md](../../AGENTS.md) §§3, 4 und 6, [Architektur](../../spec/architecture.md#arc-060),
  [Verifikation von 558](2026-12-19-slice-558-verifikation.md), insbesondere V-3.
- Suchausdrücke: `blf_installation_module`, `ModuleRegistry.deregister`, `iam.tenant.erasure.pending`,
  `erasureStartedAt`, `requiredPorts`, `replayDeletion`. Gelesen: SPEC-125 g) (8)/(9), SPEC-301 Nr. 5 b)/f),
  SPEC-341 Nr. 1 i), SPEC-428 Nr. 8, SPEC-446 Nr. 5 und TEN-E2E-004.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Nach dem Austragen darf die Probe das ausgetragene Modul weiterhin binden. Damit bleibt ein Worker grün, der nur in der ursprünglichen Vollkomposition löscht. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness „Austragen“ | `slice-510` §2 · „Austragen eines leeren Moduls endet der produktive Lauf jeweils mit“ | ja, `make test` mit einem Lauf in der kleineren Komposition nach dem Austragen | Positive Gegenprobe ohne unterscheidende Eingabe |
| F-2 | MEDIUM | Eine Metrik allein beim Aufruf des Workers, auch mit konstantem Wert, erfüllt die DoD. Bei ausgebliebenem Lauf fehlt dann die Zeit seit Fälligkeit bzw. seit Löschbeginn für den wartenden Mandanten. | SPEC-301 Nr. 5 f), `slice-558` §3 F01c | `slice-510` §2 · „meldet den Mandanten“ | ja, Fall mit steuerbarer Uhr und Metrikabfrage bei ruhendem Löschlauf, vor und nach gesetztem `erasureStartedAt` | Signal nur beim Aufruf belegt |
| F-3 | MEDIUM | Die neue Zuweisung benennt für die produktiven Worker-Fälle und die positive Initialisierungsprobe keine Teststufe. Fälle ausschließlich im Durchstich ließen die Pläne schließen, obwohl die zugehörigen Fitnessfälle bei einem isolierten Lauf von `make test` fehlen. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness „Löschlauf, Verzeichnis“, „Austragen“ und „Initialisierungsfall, Bindung“ | `slice-510` §2 · „Der produktive Worker“ und Gesamtentwurf `slice-315` §2 · „Für die positive Gegenprobe“ | ja, Zuordnung der Fälle zu den Quellsätzen von `make test` | Abnahmetarget bei Übertragung offen |

| F-4 | MEDIUM | Die Matrix prüft die Austragung ausschließlich mit gebundenem Modul. Ohne Modul kennt die lokale Bindung dessen Tabellen nicht, und ein Prüfer mit leerer Tabellenliste könnte den Eintrag entfernen. | SPEC-428 Nr. 8 b), [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7 | Gesamtentwurf `slice-564` §3 · „Werkzeug mit gebundenem Modul“ | ja, ungebundener Aufrufer kann keine Modulzeile entfernen | Wächter-Rand |
| F-5 | MEDIUM | Beim offenen Archiveintrag wirft der bestehende Einstieg auch ohne Prüfung des Verzeichnisses den Code PORT_NOT_CONFIGURED mit dem Port ArchiveRestore. Code und ausbleibendes Fachschreiben unterscheiden dies nicht von der verlangten frühen Modulabweisung mit Vertragsnamen und Mandant. | SPEC-125 g) (8), [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 | Gesamtentwurf `slice-564` §3 · „vor dem ersten Anwenden ohne Fachschreiben“; `IdentityArchiveStartup.kt` · „port = "ArchiveRestore"“ | ja, `make test` mit Prüfung des Ursprungs der Abweisung und der zugehörigen Fehlerdaten | Gegenprobe besteht an fremder Abweisung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| W004, Roadmap und `slice-510` §4 | Geprüft, ohne Befund zur Reihenfolge. W005 beginnt nach abgeschlossener W004. Bei Zerlegung gehen Bindung und Zustands- und Signalnachweise an den Teil mit dem Worker. |
| `slice-564` §§1–3, Kernentscheid | Geprüft, ohne Befund zur Aufteilung. Vollständigkeit, fehlende Artefakte, Lesefehler, schreibfreier Entscheid vor und nach Austragen bleiben auf Kernebene beobachtbar. |
| `slice-564` §3, Fallmatrix | Geprüft, ohne Befund zum Tabellenumfang. Modul- und Typtabellen, weitere Mandanten, Lesefehler, Sperre und Transaktion, INFO, erneutes Eintragen sowie die Porttabelle außerhalb der 565 zugewiesenen Zeilen sind erfasst. |
| `slice-315` §§2/4, Gesamtentwurf | Geprüft, ohne Befund zur Ausführbarkeit in der aktuellen Aufteilung. Start nach 564. Bei gleichem offenem Eintrag ist die kleinere Komposition vollständig, die Anwendung wirkt vor READY. |
| `slice-458` und Architektur | Geprüft, ohne Befund. Der E2E-Fall beginnt mit gebundenem Worker und Verwaltungsport. Der Worker des Identity-Moduls ist der in der Sicht benannte Aufrufer. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Positive Gegenprobe ohne unterscheidende Eingabe · Signal nur beim Aufruf belegt ·
Abnahmetarget bei Übertragung offen · Wächter-Rand · Gegenprobe besteht an fremder Abweisung.

## Verdikt

**Merge-blockierend:** ja. Beim Teilpatch 564/510 betreffen F-1 und F-2 die Eingaben und das Orakel,
F-3 die Prüfstufe. Die Zuständigkeit für den produktiven Worker bei 510 ist fachlich tragfähig.
Der volle Nachweis der Worker-Fitness wird in W005 fällig. Die W004-Closure kann nur den Kernentscheid belegen.

**Getrennte Entscheidung zu 315:** Der Teilpatch belässt die erfolgreiche Initialisierung bei 564.
Der Gesamtentwurf verschiebt ihre Abnahme bei offenem Eintrag zu 315. Bis dahin kann die Verzeichnisprüfung
den Weg zur Anwendung freigeben. Der heutige produktive Archiveinstieg weist vorhandene Daten zurück.
Eine Initialisierung ohne offenen Eintrag belegt diese positive ADR-Gegenprobe nicht.
Der Operator hat diese Abnahmeverschiebung gesondert freigegeben. F-3 gilt auch für die Probe bei 315.
F-4 und F-5 betreffen zusätzlich den §3-Startplan von 564.
Bei einer späteren Rückführung von 315 nach §4 muss der Träger der positiven Gegenprobe weiter feststehen.

**Übergabe:** Befunde und Freigabegrenze an den Planner. Dies ist ein Plan-Review. Produktcode und Gates waren
kein Gegenstand dieses Laufs.
