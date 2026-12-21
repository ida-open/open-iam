# Review-Report: slice-315 — 2026-12-21

**Review-Art:** Plan-Review gegen Spec, ADR und Hard Rules.

**Gegenstand:** Planpräzisierung auf `f767598ac`, Patch-SHA-256
`1b5824deb27a2125a27d86406b352e1aa3d7a46184676ad8e3fb2ed85b742e35`.

**Skill:** `.harness/skills/reviewer.md` · **Modell:** Codex · **Datum:** 2026-12-21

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

- Slice 315, feste Prüffassung und vorbereiteter Startabgleich. Operatorfreigabe nach Closure von 289.
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md).
- [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
- SPEC-125 g), SPEC-341 Nr. 1 c), SPEC-362 Nr. 5/6, SPEC-411, SPEC-428 Nr. 1/3/8,
  SPEC-441 Nr. 4 a), SPEC-542 Anm. 10 und Slice 558 §3 F77, Slice 564 §2/§3/§7.
- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, Reviewer-Skill,
  `v7.0.0` · `regelwerk/modul-10-review-harness.md`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Benennung des positiven READY-Falls in `ProvisioningModuleStartTest` legt noch nicht fest, dass die echte Freigabe am regulären Produktpfad beobachtet wird. Der heutige dortige `Composition.start()` endet bei `IdentityArchiveStartup.initialize(modules)` und erhält eine Registrierungsfreigabe, während erst `Basiskomposition` über `ModuleRegistry.start` den regulären Betrieb freigibt. | SPEC-428 Nr. 3 f)/h), [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) Nr. 4 und verbindliche READY-Zusage aus 564 | 315 §3 · „verbindlicher positiver READY-Fall am produktiven Initialisierungseinstieg“ | ja · regulärer `make test`-Fall mit beobachteter Wirkung und anschließender tatsächlicher Aufruffreigabe | Tragende Stelle ohne konkreten Nachweisweg |
| F-2 | MEDIUM | Der Wirkpfad ist noch nicht ausdrücklich an den aktiven transaktionsgebundenen Modulentscheid gekoppelt. `ReplaySubjectBinding.applicable` ist eine separate zurückrollende Bestandsprobe; die von 564 bereits bereitgestellte aktive Bindungsprüfung gehört zum tatsächlichen Anwendungspfad je Eintrag nach den bestehenden SPEC-125- und Modulverträgen. | SPEC-125 g) (7)/(8), SPEC-428 Nr. 8, [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) Nr. 4 | 315 §3 · „Vollständige registrierte Bindung nach 564“ | ja · regulärer Fach- und PG-Fall am tatsächlichen gebundenen Anwendungspfad, unabhängiger Abgleich der Transaktionsbindung | Tragende Stelle ohne konkreten Nachweisweg |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| 315 §1/§2/§3, SPEC-125 g), SPEC-362 Nr. 5/6 | Nach Replay, `replayDeletion`, `RemovalEffect`, `applyArchivedMarks`, `ClosedMark` und Wiederholung gesucht. Die drei Lieferpunkte, Urheber-/F77-Nachweise und Abgrenzung der weiteren W5-Fachwirkungen bleiben erhalten. Außer F-1/F-2 ohne Befund. |
| SPEC-428/564/0132/0147 | Nach Modulverzeichnis, Registrierung, Initialisierung und READY gesucht. Die bestehende Verzeichnis- und Modulbindung bleibt gültig. Volle FrameworkLifecycle-Port-Umsetzung hat ihren gesonderten Träger 522; F-1 betrifft die im aktuellen W4-Produktpfad tatsächlich beobachtbare Freigabe. |
| SPEC-411, Teststufen und Lastenheft | Bestehende Archiv- und Datenhaltungsbindung, Wiederholung, Mandantengrenze, Audit-/Outbox-/Job-Konsistenz, vollständige E2E-Pflichten und ausdrücklich gebundene Stempel. 490 §3 ordnet [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) dem produktiven Restore-Nachweis zu; der Entwurf erhält die übrigen Release- und weiteren Fachnachweise. Geprüft, ohne Befund. |
| 315 §3, bestehende Produkt-/Testpfade und `make`-Targets | Dateinamen und vorhandene reguläre Träger gelesen; ArchiveRestore ist der erwartete zu bauende Zwischenstand. Beide E2Es, Integrations- und Generator-Targets, Portsignatur- und Abdeckungsmatrix bleiben regulär gebunden. Geprüft, ohne weiteren Befund. |
| Starttrigger, 308/289/560/572 | 260, 300, 301 und 564 liegen in done. 289 ist zum Reviewzeitpunkt weiter in-progress. 308 und 315 haben getrennte produktive Pfade; konkrete gemeinsam genannte Kompositions-/Port-/Adapter-/DDL-Pfade von 572 müssen koordiniert werden. Die explizite Operatorreihenfolge bleibt verbindlich. Geprüft, ohne Befund. |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne konkreten Nachweisweg.

**Verdikt:** Zwei begrenzte Präzisierungen vor dem Anspruch sind erforderlich. Keine neue fachliche
Normentscheidung. Die bereits bestehenden fachlichen und besonderen Nachweispflichten gelten fort.
Der Claim erfolgt nach positiver Nachschau und tatsächlich nachgewiesener Closure von 289.

Reiner statischer Planreview und `git apply --check` auf main, Exit 0. Kein Build-/Testlauf,
keine Änderung am Repository.
