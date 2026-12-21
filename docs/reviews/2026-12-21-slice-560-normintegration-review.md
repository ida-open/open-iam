# Review-Report: slice-560 und slice-572 — Normintegration, 2026-12-21

**Review-Art:** Design und Plan (Normabgleich zweier angenommener Entscheidungen).

**Gegenstand:** Patch auf `f767598ac`, SHA-256
`22ef65ef7937e20b4e9be70346e5648ad457068a0bae9345e464d0b090c60688`, gegen den angenommenen R2-Stand
`367d32777` und den integrierten Lieferstand von slice-564.

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- Angenommene [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md), R2 samt
  Design- und Planreview sowie Nachschau vom 2026-12-20.
- Angenommene [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) und die Abschlussverifikation von
  slice-564 vom 2026-12-21.
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Plan slice-560, der angenommene getrennte Plan slice-572, Welle 004 und Roadmap.
- `AGENTS.md`, `harness/conventions.md`, `harness/README.md` und Baseline v7.0.0, Modul 10.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad · Anker | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Bei leerer Modulmenge entfällt der Registrierungscommit nach a). Der unqualifizierte Satz e) verlangt für nachfolgende Startempfänger dennoch eine Freigabe über den Wert nach bestätigtem Registrierungscommit. Die ausdrücklich zulässige leere Initialisierung besitzt unter dieser Lesart keine solche Startfreigabe. | [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1 und Fitness Lebenszyklus, [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) | `spec/specification.md` · SPEC-428 Nr. 8 e) „Die nachfolgenden Startempfänger und freizugebenden Driving Ports, Worker und Consumer erhalten ihre produktive Freigabe über diesen Wert.“ | ja, statischer Abgleich der zusammenzuführenden Festlegungen und im Bau der bereits zugesagte leere Start | zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | LOW | Die beim Lifecycle nachgezogene Abgrenzungszeile im Bauplan enthält 127 Zeichen über mehreren Wörtern. | Doku-Gate Zeilenlängengrenze | slice-572 §1 · „Abgrenzung“ | ja, `make docs-check-host` | Zu lange Dokumentationszeile |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) | Geprüft, ohne Befund. Vergleich mit `367d32777`: ausschließlich Lifecycle-Link in der Historie geändert. Annahme, Gegenstand, Alternativen, Regelumfang und Fitness bleiben erhalten. |
| SPEC-441 Nr. 2 i) und 9, SPEC-299 Nr. 6 | Geprüft, ohne Befund. Neuer Portvertrag, Sitzungs- und Transaktionsbindung, Fehler- und Scope-Verträge, Testkit-Aufbau und PERS-CT-30 vollständig erhalten. PERS-CT-31 bis -33 aus der aktuellen Fassung ebenfalls vollständig. |
| SPEC-428 Nr. 8 b), c), d), f), g), SPEC-446 Nr. 5 | Geprüft, ohne Befund. Ausschluss, Herkunftsnachweis und vollständiger aktiver Nachweis des aktuellen Layouts sind kumulativ geschuldet. Der gemeinsame installationsweite Verzeichnissperrpunkt steht vor dem individuellen Zeilenzugriff. Reguläre Lösch-/Restore-/Restriktions- und E2E-Pflichten bleiben vollständig. |
| SPEC-256 Nr. 1, SPEC-386 Nr. 6, SPEC-101, SPEC-514 und SPEC-279 Nr. 1 | Geprüft, ohne Befund. Der angenommene Umfang der Schemaherkunft, fachlichen Sperrreihenfolge, Betreiberanleitung, Verbindungskosten und Portzuordnung bleibt bestehen. |
| spec/architecture.md | Geprüft, ohne Befund. Port-, Zustands-, Ablauf- und Komponentensicht übernehmen R2 bei unveränderten sonstigen aktuellen Sichtzusagen. |
| Roadmap, Welle, ADR-Index und Pläne | Abgesehen vom Formbefund F-2 geprüft, ohne Befund. Festlegung und Bau sowie ihre Startreihenfolge sind getrennt. Der Bau übernimmt Port-, Adapter-, Historien-, Kompositions-, Mess- und E2E-Nachweis sowie die bereits angenommene konstruktive Fitness zusätzlich. |

Die Normstellen wurden durch Vergleich beider Ausgangsfassungen mit der integrierten Fassung und durch Suchen nach
`ModuleUseStore`, `InstallationManifestStore`, `ModuleRegistry`, `Modulverzeichnis`, `keeps_restriction_log`,
`keepsRestrictionLog`, `Austragen`, `austragen`, `Registrierungsfreigabe`, `nichtleere Modulmenge`, `Menge leer`,
`PERS-CT-30`, `PERS-CT-31` bis `PERS-CT-33`, `Sperrreihenfolge`, `Transaktionseingang`, `erste Anweisung` und
`Rücknahmen` abgeglichen. Die übrigen Fundstellen zur fachlichen Sperrreihenfolge verweisen auf SPEC-386 Nr. 6,
dessen R2-Erweiterung den technischen Transaktionsschutz vor der Facharbeit verbindlich einordnet.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** zwei Stellen derselben Festlegung ohne Abgleich · Zu lange Dokumentationszeile.

## Verdikt

**Merge-blockierend:** ja, bis zum Abgleich des Geltungsbereichs in F-1. Die Änderung dient der gemeinsamen
Geltung der bereits angenommenen Entscheidungen. Sie braucht keine neue fachliche Entscheidung des Operators,
wenn sie den vorhandenen R2-Leerfall und den bestehenden konstruktiven Nachweis vollständig erhält.

**Übergabe:** Planner und Hauptagent erhielten F-1 und F-2 unmittelbar. Die gezielte Nachschau folgt am festen
korrigierten Integrationsstand. Dieser statische Review hat keine Gates und keine Ausführung der späteren
Produktnachweise ausgelöst. Die Festlegungs-Closure hält die tatsächlichen Gate- und Verifikationsbelege separat.
