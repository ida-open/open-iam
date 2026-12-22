# Review-Report: slice-315 — 2026-12-22 (Nachschau des geteilten Normpatches R3) <!-- d-check:ignore -->

**Review-Art:** gezielte Nachschau eines Spezifikations-Entwurfs gegen Lastenheft, ADRs und die übrige Spezifikation
(MR-005, Modul 10). <!-- d-check:ignore -->

**Gegenstand:** zwei Patches, die allein `spec/specification.md` ändern; Prüfsummen (SHA-256) nachgerechnet, beide
anwendbar.

- ABDE: `315-norm-abde.patch`, `a3e0aa21f1fab963e5148ccb804e0ec95f720b46f48c4d754aa2f24e1a5145ff`, auf `611c16baf`
  (Stand des Zweigs slice-315, nicht auf dem Hauptzweig). <!-- d-check:ignore -->
- C: `315-norm-c.patch`, `b3837aba18656c60b1ba4a4cde18b3f0682d47607e5f85095e17a6342545f8a0`, auf ABDE.

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [R2-Bericht](2026-12-22-slice-315-normpatch-r2-review.md) mit F-1 bis F-9.
- Lastenheft: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); dazu der Entwurf 0.114.0 zum
  Löschumfang (eigener Zweig, nicht auf dem Hauptzweig), hier nur als Maßstab gelesen.
- [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md),
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md).
- Spezifikation: SPEC-119 Nr. 3, 125, 300 Nr. 3, 301 Nr. 2 und 6, 361 bis 366, 386 Nr. 6, 411, 450 Nr. 6, 451, 674, 679.
- `AGENTS.md` (Hard Rules).
- Suchausdrücke: `leaseVersion`, `Fencing`, `AccountCreation`, `recordDelivered`, „gelieferte Kennung“,
  „Mandantensatz“, `blf_prov_order`, `SOURCE_LINK_CHANGE`, `QUE-E2E-053`, `BES-E2E-053`.
- Keine Gates, keine Testläufe. Die Patches wurden nur in einer eigenen Kopie angewandt.

---

## Ausgang der R2-Findings

| R2 | Ausgang | Fundstelle |
|---|---|---|
| F-1 | **behoben** | SPEC-364 Nr. 7 e): im gesperrten Mandanten entsteht kein `EXPIRED`; Fall in `BES-E2E-054`. |
| F-2 | **behoben** | SPEC-362 Nr. 6 d) nennt die drei Kategorien mit ihrem Modul und [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i). |
| F-3 | **behoben** | SPEC-362 Nr. 6 d) (2): ohne den Port entfällt der Logeintrag. |
| F-4 | **behoben** | SPEC-411 Nr. 2: Vermerke der Installation zählen für sich; Fall in `E2E-026`. |
| F-5 | **behoben** | `QUE-E2E-054`; `BES-E2E-054` erwartet jetzt „kein `INVENTORY_ACTION`“. |
| F-9 | **behoben**, die neue Regel erzeugt N-1 | SPEC-125 e) und SPEC-119 Nr. 3 verwerfen in derselben Transaktion. |

## Neue Regeln in ABDE

- **Geteilte Sperre des Mandantensatzes:** keine Verklemmung erkennbar. SPEC-386 Nr. 6 ordnet Rechtezähler vor
  Mandantensatz für jede Transaktion, und die Übergänge des Mandanten nehmen beide in derselben Folge (SPEC-301 Nr. 2).
  Jeder Anwendungsfall sperrt den Satz schon heute so (SPEC-300 Nr. 3 e)). Ein Sperren des Mandanten wartet höchstens
  auf die Transaktion eines Eintrags; der Start liest je Eintrag eine Zeile mehr.
- **Abgelaufene Ausnehmung bleibt `ACTIVE`:** folgt [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)
  b). Bis zum Aufheben der Sperre schützt sie weiter und
  gibt kein Konto frei.
- **`QUE-E2E-054`:** Erwartungen decken sich mit SPEC-362 Nr. 6 und SPEC-366 Nr. 3; in SPEC-280 nachgezogen.
- **Inhalt von C:** nicht enthalten. SPEC-125, SPEC-240, SPEC-451, `PROV-E2E-011` und die Zeile zu DSGVO Art. 17 sind
  gegenüber der Basis unverändert, und die Historie-Zeile nennt das Löschen nicht.

## Neue Regeln in C

- **`verification.assignments` entfällt:** richtig. Der Entwurf 0.114.0 lässt am Auftrag „interne Kennungen, Status und
  Zeitpunkte“ zu. Wer die Zuordnungen liest, liest je Paar, und das Paar entfällt mit.
- **`leaseVersion` steigt bei der Löschung:** schließt F-9. Der Worker verliert jeden späteren Compare-and-Set.
- **Fencing für Paar, `account` und `AccountCreation`:** richtig für das gelöschte Quellobjekt, falsch für die
  gewöhnliche Übernahme durch einen anderen Worker (N-1).
- **ADR:** Keine Folge-ADR nötig. [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) sagt,
  dass *ihre* Entscheidung das Fencing sonst nicht ändert; sie legt es
  nicht fest. [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) nennt Fencing und
  Eigentumsnachweis ohne diese Einzelheit.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | C verbietet jedes Schreiben am Paar und an `AccountCreation` mit veralteter `leaseVersion`. SPEC-365 Nr. 3 a) verlangt das Gegenteil für die gelieferte Kennung: Sie wird gespeichert, „auch wenn seine Lease inzwischen abgelaufen ist“. Szenario: Das Ziel legt ein Konto an, die Antwort kommt nach Übernahme durch einen anderen Worker; die Kennung geht verloren, und wo sie der einzige Nachweis ist, gilt das eigene Konto als fremd. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k) „Kennung, die das Ziel bei der Anlage geliefert hat“ | `spec/specification.md` · SPEC-119 Nr. 3 „stimmt sie nicht, schreibt sie nichts“ gegen SPEC-365 Nr. 3 a) | nein — kein Fall mit Antwort nach der Übernahme | Zwei Stellen derselben Festlegung ohne Abgleich |
| N-2 | INFO | Die Bibliothek `blf-provisioning` führt für andere Fachdomänen eigene Aufträge mit Feldwerten (`blf_prov_order`). Was beim Löschen eines Objekts mit ihnen geschieht, sagt die Spezifikation nicht; C nennt allein SPEC-451. Vorbestehend. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) | `spec/specification.md` · SPEC-674 Nr. 3, SPEC-679 Nr. 3 | nein | Gleicher Gegenstand an anderer Stelle |

N-1 ist zum zweiten Mal die Klasse „Zwei Stellen derselben Festlegung ohne Abgleich“ am Worker (zuvor F-9). Der Report
verlangt deshalb die vollständige Abdeckung: alle Stellen, an denen ein Worker außerhalb des Auftrags schreibt, gegen
die neue Fencing-Regel, nicht allein SPEC-365 Nr. 3 a).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in allen hinzugefügten Zeilen beider Patches | geprüft, ohne Befund |
| Zeilenlänge neuer Prosazeilen (120 Zeichen) | geprüft, ohne Befund |
| Herleitung aus Codestand oder Umbauaufwand | geprüft, ohne Befund |
| Übereinstimmung von C mit dem Entwurf 0.114.0 ([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)) | geprüft, ohne Befund |
| `PROV-E2E-011` mit laufendem Worker und Restore | geprüft, ohne Befund |
| Der Entwurf 0.114.0 selbst, Code und Tests | nicht geprüft, nicht Gegenstand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich · Gleicher Gegenstand an anderer
Stelle

## Verdikt

**Merge-blockierend:** ABDE nein, einbaufähig. C ja, wegen N-1; der Einbau wartet ohnehin auf das Lastenheft.

**Übergabe:** N-1 geht an den Verfasser des Normpatches, N-2 zur Kenntnis an den Operator, die Finding-Klassen in die
Closure des Slice. Der Report ersetzt keine Verifikation.
