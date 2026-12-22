# Review-Report: slice-315 — 2026-12-22 (Nachschau der Normpatches C1 und C2, Fassung r5) <!-- d-check:ignore -->

**Review-Art:** gezielte Nachschau eines Spezifikations-Entwurfs gegen Lastenheft, ADRs und die übrige Spezifikation
(MR-005, Modul 10). <!-- d-check:ignore -->

**Gegenstand:** zwei Patches, die allein `spec/specification.md` ändern; Prüfsummen (SHA-256) nachgerechnet, beide
anwendbar.

- C1: `315-norm-c1.patch`, `1c2bdb27ea1e3966c43a6aeacf8bb521be1a4cf7f6265dae214be16165668856`, auf `d1e27f64c`
  (Zweig slice-315, nicht auf dem Hauptzweig). <!-- d-check:ignore -->
- C2: `315-norm-c2.patch`, `a38f20bfb40801f5cbc08fde4f518f9b4b0db728599204567637bb5122bd0e2a`, auf C1.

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

- [R4-Bericht](2026-12-22-slice-315-normpatch-r4-nachschau.md) mit R4-1 bis R4-6.
- Lastenheft-Entwurf 0.114.0 (`0ab4f2066`, Zweig lh-loeschumfang, nicht auf dem Hauptzweig, Freigabe steht aus):
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d), k) und p).
- Spezifikation: SPEC-119 Nr. 3, 125 e), 138 Nr. 7, 220 Nr. 6, 225 Nr. 7, 319 Nr. 6, 357 Nr. 4, 365 Nr. 3, 408 Nr. 5 e)
  und Nr. 7, 450 Nr. 2, 451, 452 Nr. 2 e).
- C1 wurde Zeile für Zeile mit dem in r4 geprüften Stand verglichen, C2 mit C1.
- Suchausdrücke: `Nr. 8`, `grantRefs`, `retired`, `mappingVersion`, `removedVersion`, `sameGrant`, `assignments`,
  `activationPending`.
- Keine Gates, keine Testläufe. Die Patches wurden nur in einer eigenen Kopie angewandt.

---

## Ausgang der R4-Findings

| R4 | Ausgang | Fundstelle |
|---|---|---|
| R4-1 bis R4-4 | **entfallen** | C2 kennt weder Erkennen noch Markieren, Entfernen oder eine neue Sperre. Kein Auftrag führt den Namen einer Zuordnung. |
| R4-5 | offen, Planung | Nicht Gegenstand der Patches. |
| R4-6 | **behoben** | C1, SPEC-319 Nr. 6: Der Worker, der das Konto über das Kennzeichen findet, hält `activationPending` fest. Prüfform: `AD-E2E-004`. |

## C1

- **Umfang:** entspricht den in r4 freigegebenen Teilen. Von SPEC-451 Nr. 8 ist nichts zurückgeblieben.
- **SPEC-319 Nr. 6 neu:** stimmig. Der Satz greift nur, solange der Nachweis der Anlage besteht (SPEC-365 Nr. 3). Ein
  übernommenes Konto trägt das Merkmal weiter nicht (c)), und ein beendetes Merkmal kehrt nicht zurück.
- **`AD-E2E-004`:** prüft beide Seiten, das nachgewiesene Konto mit und das vorhandene ohne Merkmal.
- **SPEC-225 Nr. 7 c):** „erzeugt für es keinen“ meint nun eindeutig das gelöschte Quellobjekt.

## C2

- **Jede Zuordnung hat eine Stelle:** ja. Verlangte stammen aus `entitlements` (SPEC-452 Nr. 2 e)), auch eine außerhalb
  der Positivliste. Gelesene stehen in `verification` nur innerhalb der Positivliste.
- **Die vier Läufe des Kriteriums in**
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) gehen auf: offener Auftrag (J),
  Restore (zweiter Lauf), Auftrag nach dem Löschen (L), verworfen und neu gestellt (M). Kein Auftrag trägt die Kennung,
  weder vor noch nach dem Löschen. K belegt, dass das Löschen niemandem die Mitgliedschaft nimmt.
- **Aufbewahrung:** stimmig. Eine Version bleibt, solange ein Auftrag sie nennt. Das Entfernen eines Ziels zählt die
  Version weiter und löscht keine frühere (SPEC-357 Nr. 4 a)). SPEC-408 Nr. 5 e) kann damit auch nach dem Entfernen
  vergleichen.
- **Vergleich über `sameGrant`:** stimmig mit SPEC-138 Nr. 7. Die Freigabe in `PROV-E2E-011` stellt die Einträge der
  Positivliste um und verlangt, dass für J, L und M kein Auftrag entsteht. Ein Vergleich der Stellen fiele dort auf.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R5-1 | INFO | Allein mit C1 sagt die Spezifikation nichts dazu, dass Aufträge anderer Objekte die Kennung einer gelöschten Gruppe tragen. Erst C2 deckt das neue Kriterium. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary „Löschumfang, Auftrag zu einem anderen Objekt“ | `spec/specification.md` · SPEC-125 e), SPEC-451 | ja | Zusage ohne Träger |
| R5-2 | INFO | C2 ändert die Form gespeicherter Aufträge für jedes Ziel, auch Keycloak. Vorhandene Aufträge führen Namen; wie sie gelesen oder umgestellt werden, sagt der Text nicht. Der Slice, der C2 baut, muss das festlegen. | SPEC-451 Nr. 8 | `spec/specification.md` · SPEC-451 Nr. 8 | nein | Formwechsel ohne Bestand |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in allen hinzugefügten Zeilen beider Patches | geprüft, ohne Befund |
| Zeilenlänge neuer Prosazeilen (120 Zeichen) | geprüft, ohne Befund |
| Herleitung aus Codestand oder Umbauaufwand | geprüft, ohne Befund |
| Historie-Zeilen beider Patches gegen die geänderten Stellen | geprüft, ohne Befund |
| Lastenheft-Entwurf selbst, Code und Tests | nicht geprüft, nicht Gegenstand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage ohne Träger · Formwechsel ohne Bestand

## Verdikt

**C1:** nicht blockiert, einbaufähig nach der Freigabe des Lastenhefts 0.114.0.

**C2:** nicht blockiert, einbaufähig nach C1 und derselben Freigabe.

**Übergabe:** R5-1 und R5-2 gehen an den Planner, zusammen mit R4-5. Der Report ersetzt keine Verifikation.
