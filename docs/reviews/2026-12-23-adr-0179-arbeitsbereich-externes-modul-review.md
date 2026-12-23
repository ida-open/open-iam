# Review-Report: ADR-0179 (Arbeitsbereich eines externen Moduls) — 2026-12-23

**Review-Art:** Design — Entwurf gegen Lastenheft, Spezifikation und die angenommenen Nachbar-ADRs.

**Gegenstand:** [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) in `c6c01c743` auf dem Zweig
`plan-start`. Sie übernimmt Punkt 3 aus
[ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in Version 0.120.0
- SPEC-123, SPEC-222 Nr. 5, SPEC-301 Nr. 5, SPEC-386 Nr. 6, SPEC-428, SPEC-441, SPEC-446, SPEC-674 Nr. 3, SPEC-675
  Nr. 5 c), SPEC-676 Nr. 1, SPEC-680
- [Erster Bericht zu Punkt 3](2026-12-23-adr-0174-externe-fachdomaenen-review.md), dort F-6 und F-11

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## A. Findings

„Blockiert“ heißt: vor der Vorlage an den Operator einarbeiten. Die übrigen Befunde kann der Verfasser mitnehmen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | `execute` läuft auch vor `READY`. SPEC-428 Nr. 2 sperrt allein Driving Ports, und der Entwurf sagt ausdrücklich, dass `ModuleWorkspace` kein Port ist. Ablauf: Restore mit Angabe, die Initialisierung läuft. Die eigene Schnittstelle der Fachdomäne nimmt schon Aufrufe an. Bevor Schritt d) den Restore in `blf_restore` erfasst, verbraucht ein Aufruf eine alte Genehmigung: `lastRestoreId` nennt noch den alten Wert, der Vergleich gelingt. Außerdem schreibt das Modul so vor `AUDIT_RESTORE`, vor dem Löschprotokoll und vor der Modulbindung. | SPEC-428 Nr. 2, Nr. 3 d) und Nr. 8 a) | [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) · „`execute` öffnet eine Transaktion des Mandanten“ | ja, `E2E-067` (b) erweitert | Neuer Eingang ohne bestehende Schranke |
| F-2 | MEDIUM | Offen ist, wann die Zeile in `blf_restore` entsteht. Ihre `sequence` steht erst mit dem Prüfpunkt fest. Entsteht sie in einer anderen Transaktion, kann nach einem Abbruch eine Zeile ohne Prüfpunkt bestehen. Dann ist die Ordnung nach `sequence` nicht mehr gesichert. | SPEC-222 Nr. 5 (d) | [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) · „je mit der `sequence` des Prüfpunkts“ | nein | Schreibzeitpunkt offen |
| F-3 | MEDIUM | Die Mutation „`audit` schreibt in eigener Transaktion“ wird nur rot, wenn `audit` vor dem Fehler gerufen wurde. Das sagen die Fälle nicht. Schreibt der Mutant erst nach `work`, bleiben beide Fälle grün. | Tabelle „Rote Mutationen“ | [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) · „Ausnahme in `work`: kein Datensatz, kein Audit“ | ja | Mutation kann grün bleiben |
| F-4 | LOW | Vier kleinere Ergänzungen, siehe Abschnitt B. | — | — | nein | Unvollständige Folgestellen |

## B. Wortlaut zu den Befunden

**F-1,** SPEC-446 Nr. 7 a), als erster Satz:

> Solange `state` nicht `READY` ist, weist `execute` mit `NOT_INITIALIZED` ab, vor jedem Zugriff auf die Datenhaltung
> (SPEC-428 Nr. 2 a)). Ausgenommen ist ein Aufruf in SPEC-428 Nr. 3 f), mit dem ein Teilnehmer der Fachdomäne die
> Ablage auf ihren Bestand anwendet (SPEC-676 Nr. 1 d)).

`E2E-067` (b) zusätzlich: „vor `initialize`, während Schritt d) mit `RestoreNotice` und nach `shutdown`:
`NOT_INITIALIZED`, `work` läuft nicht“. Rote Mutation: „`execute` prüft den Zustand des Frameworks nicht“, rot in
`E2E-067` (b).

**F-2,** SPEC-446 Nr. 5, Zeile `blf_restore`, am Ende der Klammer: „geschrieben in der Transaktion dieses Prüfpunkts“.

**F-3,** `E2E-067` (b), statt „Ausnahme in `work`: kein Datensatz, kein Audit“:

> Ausnahme in `work` nach `audit`: kein Datensatz, kein Audit; das Anhängen des Ereignisses scheitert: kein Datensatz;
> der Commit scheitert: kein Audit

`PRV-CT-103`: „Fehler nach `audit` und `record`: nichts davon“.

**F-4,** kleinere Ergänzungen:

- Wiederverwendete `restoreId`: Enthält die Sicherung die Kennung schon, wirkt Schritt d) nach SPEC-428 Nr. 6 nicht.
  Damit fehlen auch Restore-Sperre und Audit-Lücke. Das besteht heute schon und ist kein Fehler dieses Entwurfs. Ein
  Satz in den Konsequenzen und in der Betriebsdokumentation genügt: „Jeder Restore braucht eine neue `restoreId`.“
- Wird ein Objekt gelöscht, entfernt niemand die eigenen Datensätze dazu. Ergänzung in Nr. 7 b): „Datensätze zu einem
  gelöschten Objekt entfernt das Modul in `applied`, beim Löschprotokoll in `replayDeletion`.“
- SPEC-123 e) nennt die erfassten Abweisungen. Dort fehlt „die eines externen Moduls (SPEC-446 Nr. 7 c))“.
- Bestehende Abweichung, nicht aus diesem Entwurf: `RestoreNotice.restoreId` ist Text aus 1 bis 64 Zeichen,
  `ProvisioningRestoreLock.restoreId` in SPEC-680 ist `UUID`. `lastRestoreId: Text?` ist richtig; SPEC-680 ist gesondert
  zu berichtigen.

## C. Antworten auf die gestellten Fragen

**1, Restore über `lastRestoreId`.** Der Weg trägt und ist besser als `applyRestore`, sobald F-1 behoben ist.

| Lage | Ergebnis |
|---|---|
| Zweiter Restore, Sicherung enthält den ersten | Der neue Prüfpunkt liegt immer über dem jüngsten der Sicherung, auch bei früherer Uhrzeit oder zu kleiner Angabe des Betreibers. `sequence` ordnet richtig. |
| Zweiter Restore, Sicherung ist älter als der erste | Nur die neue Zeile besteht; Genehmigungen der Sicherung tragen einen anderen oder keinen Wert. |
| Ohne `RestoreNotice` | Der Wert bleibt, alte Genehmigungen gelten. Das entspricht den übrigen Folgen nach SPEC-428 Nr. 6 und steht offen in den Konsequenzen. |
| Gleiche `restoreId` erneut | Siehe F-4; dann fehlt jede Folge des Restores, nicht nur diese. |
| Erteilung oder Verbrauch während der Initialisierung | Lücke, siehe F-1. Mit der Schranke gibt es beides nicht. |
| Mehrere Instanzen | Mit derselben Angabe wird keine `READY`, bevor jeder Mandant erfasst ist. Eine Instanz ohne die Angabe kann vorher bedienen; das führt SPEC-428 Nr. 6 schon als Grenze. |
| Mandant gesperrt | Schritt d) erfasst jeden Mandanten des Mandantensatzes, auch gesperrte. |

Vergisst das Modul den Vergleich, gilt eine alte, vielleicht widerrufene oder verbrauchte Genehmigung wieder. Die
erweiternden Aufträge daraus hält die Restore-Sperre zurück, bis eine Person sie freigibt; danach laufen sie. Das
Framework kann es nicht erzwingen. Die Konsequenz nennt der Entwurf offen, die Pflicht in der Anwenderdokumentation
genügt.

Die Spalte `sequence` passt zur Tabelle. `blf_restore` ist noch nicht gebaut, eine Umstellung entfällt. Offen ist
allein F-2.

**2, `OrderStore`.** Der zweite Zusatz ist richtig und weicht die Schreibgrenze nicht auf. SPEC-674 Nr. 3 a) lässt eine
Fachdomäne ihre Aufträge selbst halten. Sie schreibt sie über `records` allein in eigene Tabellen; `blf_prov_order`
bleibt unerreichbar. Hält die Bibliothek die Aufträge, schreibt ihr Speicher sie und die Fachdomäne nur den Bezug, in
derselben Transaktion. Die umgekehrte Sperrfolge kann einen Deadlock ergeben; er ist `CONFLICT` mit Wiederholung und
hinterlässt nichts. Wird eine Freigabe neben dem ungesperrten Lesen widerrufen, hält `ReleaseCheck` den Auftrag vor dem
Schreibaufruf an.

**3, Fälle.** `PERS-CT-37` darf entfallen, `E2E-067` deckt dessen Inhalt. Jede genannte Mutation wird rot, die zum
Audit erst sicher mit F-3. Mit F-1 kommt eine hinzu. Die Fallnummern sind frei.

**4, `moduleId`.** Kein Widerspruch. Der Name kommt in der Spezifikation sonst nicht vor, und ein Modul ist nicht
dasselbe wie eine Fachdomäne der Provisionierung. Dass er das Kürzel und nicht den Artefaktnamen trägt, sagt der Text.

**Weitere Fragen.**

- Mandantentrennung: ohne Befund. Tabellen ohne Mandant sind ausgeschlossen, `RecordStore` prüft den Mandanten gegen die
  Transaktion.
- Datensätze anderer Module: `records` weist sie ab. Gleiche Kürzel in getrennten Prozessen bleiben unerkannt; das ist
  offen als Grenze genannt.
- Löschlauf und Austragen: ohne Befund. `eraseTenant` erreicht jede deklarierte Tabelle, und den Lauf führt nur ein
  Prozess mit allen eingetragenen Modulen.
- Lastenheft: Keine Änderung nötig. Der Entwurf führt b), g) und i) technisch aus und sagt nichts Neues zu.

## D. Negativbefunde

- Kein Verstoß gegen die Decken-Regel im Entwurf der Spezifikation.
- Sperrreihenfolge: eigene Datensätze, Bibliothek, Kettenkopf. Da `record` zuletzt kommt, folgt nach dem Kettenkopf
  keine weitere Sperre.
- F-6 aus dem ersten Bericht ist eingearbeitet.

## E. Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 (F-1) |
| MEDIUM | 2 (F-2, F-3) |
| LOW | 1 (F-4) |
| INFO | 0 |

**Verdikt:** nicht vorlagereif, bis F-1 eingearbeitet ist. Es ist ein Satz mit Teilfall und Mutation. Wird er wörtlich
übernommen, ist kein weiteres Gegenlesen nötig.

## F. Nachtrag 2026-12-23: Gegenlesen der Einarbeitung

**Gegenstand:** `6034acb3f`, gelesen von einem anderen Reviewer. Nichts ausgeführt. F-2 bis F-4 sind eingearbeitet.
Die Abweichung bei F-1 ist richtig gewählt, eine Lücke darin blockiert.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-5 | HIGH, blockiert | Die Ausnahme beim Anwenden der Ablage nennt nur `SUSPENDED`. Die Initialisierung ruft `applyRestrictionLog` und `applyArchivedMarks` aber auch für einen Mandanten in `DELETION_PENDING`. Dort weist `execute` mit `TENANT_SUSPENDED` ab: Entweder scheitert die Initialisierung der ganzen Installation, oder das Modul übergeht den Eintrag. Mit `CANCEL_DELETION` wird der Mandant wieder `ACTIVE`; nach einem Übergehen gälte die Einschränkung bis zur nächsten Initialisierung nicht. | SPEC-984 Nr. 1 und Nr. 4; SPEC-428 Nr. 1; SPEC-301 Nr. 1 b) und Nr. 2 | [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) · „er gelingt auch, wenn dieser `SUSPENDED` ist“ | ja, `E2E-067` (b) erweitert | Zustandsmenge unvollständig |

**F-5,** SPEC-446 Nr. 7 a), statt „er gelingt auch, wenn dieser `SUSPENDED` ist“:

> er gelingt in jedem Zustand, in dem die Initialisierung den Teilnehmer für diesen Mandanten ruft, auch in `SUSPENDED`
> und `DELETION_PENDING`

`E2E-067` (b), statt „je in einem aktiven und einem gesperrten Mandanten“: „je in einem Mandanten in `ACTIVE`,
`SUSPENDED` und `DELETION_PENDING`; nach `CANCEL_DELETION` gilt die Einschränkung“. Rote Mutation zusätzlich: „Die
Ausnahme gilt allein in `SUSPENDED`“.

**Antworten.**

- **SPEC-428 Nr. 2 und Nr. 3 f), SPEC-984 Nr. 4:** Bis auf F-5 trägt die Regel. Der Vertrag bleibt vor `READY`
  geschlossen, und das Anwenden gilt auch im gesperrten Mandanten. Die Aufträge daraus ruhen dort (SPEC-301 Nr. 6 a)).
- **Alte Genehmigung:** Kein Weg gefunden. Schritt d) schreibt die Zeile in `blf_restore` für jeden Mandanten, bevor
  Schritt f) beginnt. Ein Aufruf in f) liest deshalb schon die neue Kennung. Vor d) und in d) selbst ist `execute`
  geschlossen, auch in `applyRestore`. Thread und Mandant begrenzen die Ausnahme auf den gerufenen Teilnehmer. Dass er
  dort keine Genehmigung ohne Vergleich verbraucht, bleibt wie überall Pflicht des Moduls. Die Grenze einer Instanz ohne
  Restore-Angabe besteht unverändert.
- **Fälle und Mutationen:** Jede der vier neuen Mutationen wird im genannten Fall rot. Der Aufruf vom zweiten Thread und
  der für einen anderen Mandanten treffen je einen eigenen Fehler. Der Abbruch zwischen Restore-Zeile und Commit
  unterscheidet eine gemeinsame von zwei Transaktionen.

**Verdikt zum Nachtrag:** nicht vorlagereif, bis F-5 eingearbeitet ist. Bei wörtlicher Übernahme samt Fall und Mutation
ist die ADR vorlagereif, ohne weiteres Gegenlesen.
