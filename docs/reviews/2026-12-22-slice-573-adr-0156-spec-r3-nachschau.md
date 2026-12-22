# Review-Report: slice-573 — 2026-12-22

**Review-Art:** gemeinsames Spec-Review nach MR-005 (ADR mit Spec-Entwurf), gezielte unabhängige Nachschau R3 zu N-1
bis N-4 des [R2-Berichts](2026-12-22-slice-573-adr-0156-spec-r2-nachschau.md), dazu die R3-Änderungen auf neue Fehler.

**Gegenstand:** R3 `372fdb473`, Differenz zu R2 `75f2f502c` (Patch SHA-256
`9dc47ca6b72ed43bfbe4b425e5dc7eb559d08468ad94998e13307fc9e14b7ea9`).

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan `slice-573`, Bauanschluss in `slice-541`, Prüfübergabe des Verfassers zu R3, R1- und R2-Bericht.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md)
  (Proposed).
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung).
- Spezifikation: SPEC-119, 137, 138, 139, 225, 363, 365, 408, 428, 441, 450–452, 674–682, 984 und 988, außer
  674–677 und 680 nur in den einschlägigen Teilen. Sicht: ARC-222.
- `AGENTS.md` (Hard Rules), `harness/README.md`, MR-005.

---

## Findings

Ausgang der R2-Befunde:

| R2 | Ausgang | Beleg |
|---|---|---|
| N-1 HIGH | **behoben** | SPEC-676 Nr. 1 d) „entzieht keinen Beleg“, SPEC-680 Nr. 2, `PRV-CT-48` „ohne Aufbau“; die Rücksetzung in `applyRestore` ist im Plan 541 als rote Mutation geführt. |
| N-2 HIGH | **behoben** | SPEC-676 Nr. 1 f): Der Beleg ist der Auftrag zur aktuellen `desiredVersion` des Paars. SPEC-674 Nr. 4 d), SPEC-679 Nr. 3; `PRV-CT-48` hat im Plan 541 jetzt die Träger B und I. |
| N-3 MEDIUM | **behoben** | SPEC-676 Nr. 1 c) (1) bis (3) und a) (2): Entzug des Belegs je Ressource, für die ganze Fachdomäne nur bei nicht bestimmbarem Kreis oder Neuaufbau im Ganzen. |
| N-4 MEDIUM | **behoben** | SPEC-677 Nr. 2 d) weist eine Situationssperre nicht mehr vorab ab, e) (1) gilt „für jeden Auftrag“; `PRV-CT-42` prüft den zweiten Auftrag mit `MATCH_AMBIGUOUS`. |

Neue Befunde der Nachschau:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| P-1 | MEDIUM | Für dasselbe Löschen ohne Vollständigkeitsbeleg nennt die Spezifikation zwei Codes. Der neue Satz verlangt `WRITE_LOCKED`; SPEC-675 Nr. 2 b) und die Codetabelle SPEC-681 verlangen `REMOVAL_NOT_AUTHORIZED`. `PRV-CT-48` nennt keinen Code. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) | `spec/specification.md` · SPEC-676 Nr. 1 e) (3) „Ein so gesperrter Auftrag ist“, gegen SPEC-675 Nr. 2 b) „vollständiger Bedarfsermittlung und einem Eigentumsnachweis“ und SPEC-681 „oder vollständige Bedarfsgrundlage“ | ja, `PRV-CT-48` nach dem Bau, sobald der Code feststeht | Zwei Stellen derselben Festlegung ohne Abgleich |
| P-2 | INFO | Beim Aufbau der Fachdomäne vergleicht der Fließtext die ganze Menge des Mandanten; eine einzige Abweichung lässt alle Ressourcen ohne Beleg. Tabellenzeile 3 sagt „entsteht je Ressource bei Übereinstimmung“ und lässt sich als Vergleich je Ressource lesen. | Maintainability | `spec/specification.md` · SPEC-676 Nr. 1 a) (1) „Stimmt die danach geführte Menge“ und g) Zeile 3 | nein | Tabelle und Fließtext verschieden genau |
| P-3 | INFO | „genau einen Bedarf“ ist für Ziele mit eigenen Konten durch SPEC-365 Nr. 2 d) und e) getragen. Für Kubernetes und Azure RBAC, wo das Subjekt nur ein Name ist, habe ich keine Stelle gefunden, die zwei Paare mit demselben Subjekt ausschließt. Das ist Bestand der IAM-Provisionierung, nicht durch R3 entstanden. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) | `spec/specification.md` · SPEC-676 Nr. 1 f) „hat genau einen Bedarf, den dieses Paars“, SPEC-365 Nr. 2 „In Zielen ohne eigene Konten“ | nein | Annahme ohne genannte Grundlage |

**Failure-Szenario P-1:** Eine Ressource mit lebendem Bedarf, der Abwesenheit verlangt, verliert vor dem Schreibaufruf
ihren Beleg. Eine Umsetzung nach SPEC-676 meldet `WRITE_LOCKED`, eine nach SPEC-681 `REMOVAL_NOT_AUTHORIZED`. Der
Betreiber liest im zweiten Fall eine fehlende Löschfreigabe statt eines fehlenden Bedarfsbelegs. Geschrieben wird in
beiden Fällen nicht, deshalb MEDIUM und nicht HIGH.

**Klasse wiederholt:** P-1 gehört zur Klasse von F-3, N-1 und N-4. Verlangt ist die vollständige Abdeckung statt einer
Einzelkorrektur: jede Stelle, die einem Entzug oder Löschen ohne Vollständigkeitsbeleg einen Code gibt (SPEC-675 Nr. 2,
SPEC-676 Nr. 1 e), SPEC-677 Nr. 2 e), SPEC-681, `PRV-CT-48`), gegeneinander.

### Antworten zu den Prüffragen

1. **Restore entzieht keinen Beleg: sicher.** Der Beleg setzt nach SPEC-676 Nr. 1 a) einen autoritativen Bestand „in
   derselben Datenhaltung“ voraus. SPEC-441 Nr. 1 und Nr. 2 tragen das für jede Fachdomäne: Ein Adapter setzt alle
   Speicher einer Installation um, und `record` sowie `OrderStore` laufen in der Transaktion des Aufrufers. Liegt der
   Bestand einer Fachdomäne außerhalb, entsteht kein Beleg, und gefolgerte Entfernungen bleiben zurückgehalten. Dass
   ein Bedarf aus dem Verlustfenster fehlt, heilt auch ein erneuter Aufbau nicht, weil er denselben Stand läse; den
   sofortigen Entzug in diesem Fall sagt das Lastenheft ausdrücklich zu.
2. **Ableitung je Paar trägt den Beleg für `iam`.** Eine Zuordnung, etwa eine Gruppenmitgliedschaft, gehört dem Paar
   ihres Kontos; Änderungen am gemeinsamen Zielobjekt ordnet SPEC-137 Nr. 12. Ein Konto, das für ein anderes Paar
   verwaltet ist, weist SPEC-365 Nr. 2 mit `SCOPE_VIOLATION` ab. Rest: P-3. Aufträge von vor dem Upgrade tragen nach
   SPEC-451 Nr. 1 schon die ganze Zielvorgabe ihrer `desiredVersion`; die Regel trifft auf sie ebenso zu.
3. **Tabelle SPEC-676 Nr. 1 g):** Ich habe keinen Vorgang gefunden, der den Beleg herstellt, erhält oder entzieht und
   fehlt. Zum Fließtext gibt es keinen Widerspruch, nur die Unschärfe P-2. `PRV-CT-48` verlangt jede Zeile für beide
   Fachdomänen; der Wortlaut in Spezifikation und Plan 541 ist gleich.
4. **Mehrdeutiges Ziel wird nicht beschrieben.** Jeder Auftrag liest vor dem Schreiben selbst, und bei mehrdeutig gilt
   die Mindestaktion ohne Schreibzugriff. Findet ein paralleler Lauf nach dem Lesen Mehrdeutigkeit, verlangt e) „neuen
   Abgleich vor Versand“. Die Reihenfolge nach SPEC-677 Nr. 1 hält einen erweiternden Auftrag weiter zurück, solange
   der einschränkende in Quarantäne steht.
5. **Kein Konflikt im Lastenheft, der eine Änderung verlangt.** Der Wortlaut überschneidet sich, ergibt aber eine
   Antwort:
   - [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) beschreibt die
     Restore-Sperre: „Gesperrt sind allein Änderungen, die eine Berechtigung oder einen Zugang herstellen oder
     erweitern […]; ein Entzug, ein Deaktivieren und ein Löschen einer Ressource, deren Eigentum nachgewiesen ist,
     laufen sofort.“ Der Folgesatz „Aufgelöst wird die Sperre durch eine berechtigte, auditierte Freigabe“ zeigt den
     Gegenstand. „Sofort“ heißt: ohne auf diese Freigabe zu warten. Andere Sperren hebt j) nicht auf.
   - [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) gilt bei jedem
     Abgleich und regelt genau diesen Fall: „Bei unvollständiger Bedarfsermittlung bleibt die Ressource für
     Entfernungen gesperrt“. Das Kriterium sagt ohne Restore-Ausnahme: „Dann: erfolgt keine Verwaist-Einstufung oder
     Entfernung.“ und ohne lebenden Bedarf „gilt mehrdeutig, der Auftrag wird gesperrt und gemeldet und ein
     Schreibzugriff erfolgt nicht.“
   - Das Kriterium „Entzug ohne Einträge in der Ablage“ („Läuft der Entzug sofort“) setzt keinen unvollständigen
     Bedarf voraus. Die Sperre bestand schon vor dem Restore; er verschärft nichts.

   Die gewählte Fassung (gesperrt und gemeldet) ist mit beiden vereinbar. Der Preis: Ein Zugriff kann im Ziel bestehen
   bleiben, bis die Fachdomäne den Bedarf nachermittelt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md`, SPEC-676 Nr. 1 a) bis g) | geprüft, allein P-1 bis P-3 |
| `spec/specification.md`, SPEC-677 Nr. 2 d) und e) gegen SPEC-119, 138, 139, 225 Nr. 3 | geprüft, ohne Befund |
| `spec/specification.md`, SPEC-674 Nr. 4 d), SPEC-679 Nr. 3, SPEC-680 Nr. 2, SPEC-988 | geprüft, ohne Befund |
| Belegter Entzug nach Verlust des Belegs (SPEC-676 Nr. 1 e) (2)) | geprüft, ohne Befund: Das Lastenheft sperrt „Entfernungen“ der Ressource und solche aus unvollständiger Ermittlung, nicht einen vorher belegten Entzug von Inhalten |
| Öffentliche Deklarationsblöcke SPEC-674 bis 682 | gegen R2 unverändert (eigener Hash-Vergleich) |
| `spec/architecture.md` (ARC-222) | geprüft, ohne Befund |
| Decken-Regel in den neuen Spec-Zeilen | geprüft, keine ADR-, Slice- oder Wellen-Nennung |
| `spec/lastenheft.md` | gegenüber `0ab251826` unverändert |
| `docs/plan/adr/` ([ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md)) | geprüft, ohne Befund; `Schärft:` nennt SPEC-674 Nr. 4 und SPEC-680 Nr. 2 |
| `docs/plan/planning/` (Pläne 573 und 541, R3-Zeilen) | geprüft, ohne Befund |

**Suchausdrücke:** `Vollständigkeitsbel`, `Bedarfsermittl`, `Bedarfsvollst`, `Situationssperre`, `gefolgert`,
`Nachermittlung`, `REMOVAL_NOT_AUTHORIZED`, `WRITE_LOCKED`, `TargetPair`, `Mehrnutzerklasse`, `anderes Paar`,
`derselben Datenhaltung`.

**Nicht geprüft:** unveränderte R2-Teile, Gates und Produktläufe. Den Doku-Lauf des Verfassers habe ich nicht
wiederholt.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich · Tabelle und Fließtext verschieden
genau · Annahme ohne genannte Grundlage.

## Verdikt

**Merge-blockierend:** nein — ADR und Spec-Entwurf können dem Operator vorgelegt werden. N-1 bis N-4 sind behoben. P-1
ist MEDIUM und blockiert abweichend vom Regelfall nicht: Der Widerspruch betrifft allein den gemeldeten Code, beide
Lesarten schreiben nicht, und die ADR nennt den Code nicht. Er ist vor dem Bau in `slice-541` aufzulösen.

**Übergabe:** Die Findings gehen an den Verfasser des Entwurfs (Architect), die Finding-Klassen zusätzlich in die
Closure von `slice-573`. Der Report ersetzt keine Verifikation.
