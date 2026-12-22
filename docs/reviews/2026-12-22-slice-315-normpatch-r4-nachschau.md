# Review-Report: slice-315 — 2026-12-22 (Nachschau des Normpatches C, Fassung r4) <!-- d-check:ignore -->

**Review-Art:** gezielte Nachschau eines Spezifikations-Entwurfs gegen Lastenheft, ADRs und die übrige Spezifikation
(MR-005, Modul 10). <!-- d-check:ignore -->

**Gegenstand:** `315-norm-c.patch` r4, SHA-256 `18444de44bec797f244eb448b04406c2f12c66a0da24a256fa114ee6ea2e9b57`
(nachgerechnet), anwendbar auf `d1e27f64c` (Zweig slice-315, nicht auf dem Hauptzweig). <!-- d-check:ignore -->
Der Patch ändert allein `spec/specification.md`.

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

- [R3-Bericht](2026-12-22-slice-315-normpatch-r3-nachschau.md) mit N-1 und N-2.
- Lastenheft-Entwurf 0.114.0 (`f6d9da06d`, Zweig lh-loeschumfang, nicht auf dem Hauptzweig, noch nicht übernommen):
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d), k) und p),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- Spezifikation: SPEC-119 Nr. 3, 125 e), 137 Nr. 10, 138, 146 Nr. 11 und 12, 206, 225 Nr. 3 und 7, 319 Nr. 6, 365 Nr. 3,
  386 Nr. 6, 408 Nr. 5 e) und 7, 441 Nr. 2, 450 Nr. 2 und 3, 451, 452 Nr. 2 und 3, 483 Nr. 2, 988 Nr. 5.
- Plan slice-315; Code allein zur Frage, was der Slice liefert. <!-- d-check:ignore -->
- Suchausdrücke: `identifyingFields`, `sameGrant`, `verification.assignments`, `desired.assignments`, `deliveredId`,
  `recordDelivered`, `activationPending`, `iam_target_mapping`, `Gruppenklasse`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in einer eigenen Kopie angewandt.

---

## Ausgang der R3-Findings

| R3 | Ausgang | Fundstelle |
|---|---|---|
| N-1 | **behoben** | SPEC-119 Nr. 3 nimmt die gelieferte Kennung und `activationPending` vom Fencing aus, solange das Quellobjekt besteht. SPEC-365 Nr. 3 a) sagt dasselbe und nennt, wann das Schreiben ohne Wirkung bleibt. SPEC-319 Nr. 6 und SPEC-125 e) (4) verweisen darauf. Prüfform: `PROV-E2E-004`, dritter Fall. |
| N-2 | unverändert, INFO | Nicht Gegenstand von r4. |

Die in R3 verlangte Abdeckung der Klasse ist erfüllt: Vorab gewählte Kennung und Kennzeichen speichert der Worker vor
dem Senden, Paar und `account` mit dem Abschluss des Auftrags, beides mit gültiger Lease. Allein die
Antwort auf eine Anlage kann nach der Übernahme eintreffen, und sie ist ausgenommen.

## SPEC-451 Nr. 8: Aufträge anderer Objekte

- **Entzug bleibt ausführbar: ja.** Der Connector entzieht jede Zuordnung der Positivliste, die der Auftrag nicht
  verlangt (SPEC-450 Nr. 2 c)). Er braucht dafür keine Kennung im Auftrag. Alle vier Läufe des neuen Kriteriums in
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) gehen damit auf.
  Wer Mitglied bleiben soll, bleibt es über `grantRefs`.
- **Laufender Worker:** trägt die Kennung nicht wieder ein. Nr. 8 d) verbietet das Zurückschreiben, und `VERIFIED` liest
  die Markierungen unter Sperre.
- **Sperrreihenfolge:** offen, siehe R4-2.
- **Google und Vault:** Dort nennt die Zuordnung E-Mail-Adresse bzw. Name, die externe Kennung ist eine andere. Nr. 8 a)
  trifft sie über Abgleichswert oder `identifyingFields`; SPEC-450 Nr. 3 verlangt dort jedes Feld, das den Namen eines
  Zielobjekts bildet. `PROV-E2E-011`, zweiter Fall, deckt ein Fehlen je Ziel auf. Grenze: R4-3.
- **Gleiche Kennung in einem anderen System:** unschädlich. Eine falsche Markierung ersetzt den Namen durch die Stelle
  in der Abbildung, die verlangten Zuordnungen bleiben gleich. Verloren geht allein ein Eintrag in
  `verification.assignments`; ihn wertet nur SPEC-408 Nr. 5 e) aus, und dort allein für `CLIENT_ROLE`.
- **Abbildung nennt die Gruppe weiter:** kein Widerspruch.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nennen Aufträge,
  nicht die Abbildung.
- **Positivliste nennt die Gruppe nicht mehr:** Die Mitgliedschaft bleibt und wird gemeldet.
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nimmt Objekte
  außerhalb der Abbildung aus.

## Einfachere Festlegung

Ja. Ein Auftrag führt seine Zuordnungen **immer** als Stellen in der Abbildung `mappingVersion`, in `desired` und in
`verification`, nicht erst nach dem Löschen. Dann steht nie eine Kennung eines anderen Objekts in einem Auftrag. Es
entfallen Erkennen, Markieren, Entfernen, die Sperre der Abbildungsversionen und die Grenze f), mit ihnen R4-1 bis R4-4.
Es bleiben Nr. 8 d) und e) und der Satz, dass eine Version gespeichert bleibt, solange ein Auftrag sie nennt. Jede
Zuordnung hat eine Stelle: verlangte kommen aus `entitlements`, gelesene aus der Positivliste. Nach außen ändert sich
nichts, die Auftragssicht führt keine Zuordnungen (SPEC-483 Nr. 2). Preis: Wer Zuordnungen zweier Aufträge vergleicht,
liest zuvor die Abbildung.

## Trennbarkeit

Nr. 8 ist trennbar. Zu ihm gehören SPEC-125 e) (5), der Zusatz in SPEC-408 Nr. 7 a), `grantRefs` und die Verweise in
SPEC-451 Nr. 1, 3 und 7, `retired_grants` in der Tabellenliste, der zweite Fall in `PROV-E2E-011` und ein Satz der
Historie. Der Zusatz zum Neustellen in SPEC-119 Nr. 3 f) gilt auch ohne ihn.

slice-315 bricht ohne Nr. 8 keine Zusage. <!-- d-check:ignore -->
Gebaut ist allein der Connector für Keycloak. Seine einzige Objektklasse ist `user` (SPEC-452 Nr. 3), und Aufträge
entstehen im Code allein für Identitäten. Ein Quellobjekt, das im Ziel eine Gruppe ist, gibt es dort nicht. Die Zusage
von [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) gilt für das Release;
sie braucht einen benannten Träger, bevor der erste Connector mit Gruppenklasse
fertig ist (R4-5).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R4-1 | MEDIUM | Nr. 8 a) sucht die Kennung der Gruppe im Paar und in den Aufträgen, nicht in `AccountCreation`. Das Paar führt sie erst ab dem ersten `VERIFIED`. Szenario: Eine SCIM-Gruppe ist angelegt, ihr Auftrag steht in `QUARANTINED`; die Abbildung nennt ihre `id`, und ein Auftrag zu I trägt sie. O wird gelöscht. Steht die `id` allein in `deliveredId`, erkennt die Löschung sie nicht, und der Auftrag zu I behält sie. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „externen Kennungen … in Aufträgen jedes Zustands“ | `spec/specification.md` · SPEC-451 Nr. 8 a), Nr. 4; SPEC-365 Nr. 3 | nein, `PROV-E2E-011` beginnt mit verifizierter Gruppe | Aufzählung ohne vollständige Fundorte |
| R4-2 | MEDIUM | Nr. 8 sperrt Abbildungsversionen und ändert fremde Aufträge. SPEC-386 Nr. 6 legt die Reihenfolge „jeder Transaktion“ fest und nennt beide nicht. Szenario: Die Löschung hält die Abbildung und wartet auf den Auftrag zu I; dessen Worker hält den Auftrag und wartet beim Abschluss auf die Abbildung. Eine Transaktion bricht mit `CONFLICT` ab und wird wiederholt; Daten gehen nicht verloren. | SPEC-386 Nr. 6, SPEC-441 Nr. 2 d) | `spec/specification.md` · SPEC-451 Nr. 8 b) und c) | nein | Neue Sperre ohne Platz in der Reihenfolge |
| R4-3 | LOW | Ohne gebundenen Connector vergleicht Nr. 8 a) die Zeichenfolge. Ein anders geschriebener Distinguished Name oder Vault-Name bleibt dann in den Aufträgen eines entfernten Ziels stehen. f) nennt diese Grenze nicht. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/specification.md` · SPEC-451 Nr. 8 a) und f) | nein | Grenze nicht benannt |
| R4-4 | LOW | Die Markierung hängt an Einträgen, die beim Löschen in einer Abbildung stehen. Nimmt eine Freigabe die Gruppe heraus und eine spätere sie wieder auf, nennen neue Aufträge sie wieder. Der Einleitungssatz „nennt kein Auftrag sie mehr“ stimmt dann nicht. Auch das Entfallen der Markierung durch ein anderes Quellobjekt hat keinen Fall. | SPEC-451 Nr. 8 | `spec/specification.md` · SPEC-451 Nr. 8 b) | nein | Zusage weiter als die Regel |
| R4-5 | LOW | Kein offener Slice nennt das Löschen eines Quellobjekts, das im Ziel eine Gruppe ist. slice-501, slice-502, slice-503 und slice-507 bauen Gruppenklassen bzw. gespeicherte Abbildungen, ohne es zu nennen. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Planung, Suchausdruck „Quellobjekt“, „Gruppe“ in diesen Plänen | ja | Zusage ohne Träger | <!-- d-check:ignore -->
| R4-6 | INFO | Active Directory: Hat ein zweiter Worker das Konto über das Kennzeichen gefunden und `VERIFIED` abgeschlossen, bleibt das späte Schreiben des ersten ohne Wirkung. Wer dann `activationPending` setzt, sagt der Text nicht ausdrücklich. Dieselbe Frage bestand schon bei verlorener Antwort. | SPEC-319 Nr. 6 | `spec/specification.md` · SPEC-365 Nr. 3 a) | nein | Vorbestehend |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in allen hinzugefügten Zeilen | geprüft, ohne Befund |
| Zeilenlänge neuer Prosazeilen (120 Zeichen) | geprüft, ohne Befund |
| Herleitung aus Codestand oder Umbauaufwand | geprüft, ohne Befund |
| SPEC-125 d) und e), 119 Nr. 3, 225 Nr. 7, 240, 319, 365 gegen den Entwurf 0.114.0 | geprüft, ohne Befund |
| `held` nach SPEC-988 Nr. 5 als weiterer Ort einer Kennung | geprüft, ohne Befund (trägt keine) |
| Lastenheft-Entwurf selbst, Code und Tests | nicht geprüft, nicht Gegenstand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Aufzählung ohne vollständige Fundorte · Neue Sperre ohne Platz in der Reihenfolge ·
Grenze nicht benannt · Zusage weiter als die Regel · Zusage ohne Träger

## Verdikt

**Teile zum gelöschten Objekt:** nicht blockiert. Einbaufähig, sobald das Lastenheft 0.114.0 übernommen ist.

**SPEC-451 Nr. 8:** in dieser Fassung blockiert, allein wegen R4-1 (Widerspruch zu
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) in einem Randfall). Der Teil
lässt sich herauslösen; er hält slice-315 nicht auf. <!-- d-check:ignore -->

**Übergabe:** R4-1 bis R4-4 und die einfachere Festlegung gehen an den Architect, R4-5 an den Planner; R4-6 ist INFO.
Der Report ersetzt keine Verifikation.
