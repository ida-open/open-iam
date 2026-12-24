# Review-Report: slice-739 und slice-740 — Läufe der Pseudonymisierung ausführen, Tresor umstellen — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Lastenheft, Spezifikation, ADRs und den Code, auf dem er baut.

**Gegenstand:** Pläne von `slice-739` (Teil B) und `slice-740` (Teil C), Commit `0b37ca631`, Diff gegen `f1f59b81a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Pläne von `slice-280`, `slice-168`, `slice-279`, `slice-304`, `slice-463`, `slice-524`, `slice-567`, `slice-636`
- Die angenommene Spezifikation zu SPEC-236, SPEC-241 und SPEC-484 auf `main`, Commit `05424ecad`
- SPEC-236 bis SPEC-242, SPEC-248, SPEC-484, SPEC-486, SPEC-057 (SEC-116)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- Code: `blf-security` · `security/pseudonym/`, `Reidentification.kt`, `BackgroundWorkScenarios.kt`

**Nicht gefahren.** Dieses Review liest allein. Aussagen über rote oder grüne Mutationen sind hergeleitet, nicht durch
einen Lauf belegt. Drei Fragen liegen beim Architect; sie sind hier kein Befund.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **`slice-740` setzt das Öffnen eines Tresoreintrags voraus, das es nicht gibt.** §1 und C11 nennen `Pseudonymizer.reidentify`. Kein Hauptcode führt diese Funktion, und keiner ruft `PseudonymKeyProvider.open`; `blf-security` siegelt bisher allein. Die Dateitabelle nennt die Siegelung als gebaut und nur zu lesen. `slice-279`, der dieselbe Funktion braucht, ist kein Vorgänger und nennt sie auch nicht. **Fehlerszenario:** Beide Slices bauen das Öffnen getrennt, oder C11 öffnet mit dem Test-Provider und belegt den Produktweg nicht. | SPEC-237 Nr. 5, SPEC-239 Nr. 7 | `slice-740` §1, §3 Dateitabelle, C11 | ja — Suche nach `reidentify` und `.open(` in den Hauptquellen | Voraussetzung ohne Träger |
| F-2 | LOW | **Die Satztabelle nennt Teilfälle, die ihre Zelle nicht führt.** `slice-739`: „B4 mit ausgefallenem Provider“, B4 sagt davon nichts. `slice-740`: die Siegelungsgrenze als Teilfall von M2 (b), M2 sagt davon nichts; und aus `PSEUDO-E2E-014`, dass kein Eintrag einen Suchschlüssel unter einem nicht vernichteten Schlüssel verliert, prüft im E2E keine Zelle. | SPEC-241 Nr. 2 b) und d), SPEC-242 | `slice-739` B4; `slice-740` M2, C10 | nein — Lesart am Plan | Satztabelle weiter als die Zelle |
| F-3 | LOW | C1 beschreibt die Reihenfolge ungenau: Hält die Gruppe den Eintrag, wartet die andere Transaktion, nicht der Lauf. Die Mutation `get` statt `getForUpdate` zeigt sich in beiden Reihenfolgen. | SPEC-236 Nr. 8 j), [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) | `slice-740` C1 | ja — E2E mit zwei Verbindungen | Reihenfolge nicht bestimmt |
| F-4 | LOW | B9 belegt das Ruhen der Läufe auch für `PSEUDO-E2E-015` und SPEC-236 Nr. 4 a); `slice-280` kann es nicht belegen. Der Plan nennt das nicht. | SPEC-236 Nr. 4 a) | `slice-739` Satztabelle | nein — Lesart am Plan | Träger nicht genannt |

## Wortlaut für den Plan

**Zu F-1**, `slice-740`, Dateitabelle, neue Zeile:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `…/security/pseudonym/`, Öffnen eines Tresoreintrags (`reidentify`, SPEC-237 Nr. 5) | neu, wenn slice-279 es noch nicht gebaut hat | Der Lauf und C11 öffnen über dieselbe Funktion; slice-279 nutzt sie danach mit. Wer zuerst baut, legt sie an |

`slice-279` bekommt denselben Satz in seiner Dateitabelle mit `slice-740` als Gegenüber. Ein Vorgänger wird keiner von
beiden.

**Zu F-2:**

- `slice-739`, B4, Klasse, anfügen: „; der Provider fällt nach der Anlage des Laufs aus“. Erwartung, anfügen: „;
  der Lauf endet trotzdem `COMPLETED`“. Mutation, anfügen: „; der Lauf liest `keys`“.
- `slice-740`, M2 (b): „der Provider ist jedes Mal nicht verfügbar, je eigener Lauf mit ausgefallenem Aufruf und mit
  erreichter Siegelungsgrenze (SPEC-246)“.
- `slice-740`, C10, Erwartung, anfügen: „; kein Tresoreintrag verliert einen Suchschlüssel unter einem nicht
  vernichteten Schlüssel“.

**Zu F-3**, C1:

> Klasse: gebundene Lesung in beiden Reihenfolgen: (a) eine andere Transaktion hält den Eintrag mit geänderter Referenz,
> dann bindet ihn die Gruppe; (b) die Gruppe hält ihn, dann will ihn die andere ändern. Erwartung: Der jeweils Zweite
> wartet und arbeitet auf dem festgeschriebenen Stand; am Ende neue Siegelung, vollständige Suchschlüssel und die Zahl
> der Referenzen beider Wirkungen.

**Zu F-4**, `slice-739`, Satztabelle, neue Zeile: „`SPEC-236` Nr. 4 a) und `PSEUDO-E2E-015`: angelegte Läufe gesperrter
und vorgemerkter Mandanten ruhen | B9“.

## Zellen, die von den offenen Fragen abhängen

| Frage an den Architect | `slice-280` | `slice-739` | `slice-740` |
|---|---|---|---|
| Erkennen zurückgekehrter Formen nach einem Restore | keine | B13, zweiter Teil („ohne Formen entsteht keiner“). Eine neue Operation am Port verlangt einen Slice davor, wie §4 sagt | keine |
| `total` bei `REKEY_VAULT` | A3, Feld in A15 | B11, und B8, soweit `list` offene Läufe `REKEY_VAULT` zeigt | C3, C7, M1 (Fortschritt nach dem Scheitern) |
| Eintrag mit vernichtetem Tresorschlüssel | keine | keine | C4. Übergeht der Lauf den Eintrag, auch C7: `objectCount` zählt allein geöffnete. Endet er in der Quarantäne, auch M2 mit dem Code dazu |

Alle anderen Zellen stehen unabhängig davon.

## Träger der Szenarien

| Szenario | Träger | Ergebnis |
|---|---|---|
| `PSEUDO-E2E-008` | `slice-739`, B14 | vollständig |
| `PSEUDO-E2E-014` | `slice-740`, C8 bis C10; Regel in `slice-636`, E2; Auswahl in `slice-304` oder `slice-740`, wer später schließt | vollständig mit F-2 |
| `PSEUDO-E2E-015` | `slice-280`, A9; Regel in `slice-636`, E11; Auswahl in `slice-304` oder `slice-280`; Ruhen der Läufe in `slice-739`, B9 | vollständig mit F-4 |
| `PSEUDO-E2E-020` | `slice-740`, C11; Rückführung über den Port in `slice-168` | vollständig |
| SEC-116 | `slice-740`, C11 | vollständig; der Lauf `PURGE_KEY_FORMS` aus (g) kommt aus `slice-739` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Schnitt | geprüft, ohne Befund: je drei Liefer-Punkte; B ist ohne C auf `main` tragbar, weil B8 die Läufe `REKEY_VAULT` liegen lässt |
| Grenze in B zur Vernichtung | geprüft, ohne Befund: Allein ein Mandant ohne rückführbares Attribut braucht vor dem Vernichten eines `MAC`-Schlüssels keinen Lauf `REKEY_VAULT` |
| B1 bis B3, B6 | geprüft, ohne Befund: folgen SPEC-241 Nr. 2 d); `removeForms` zählt über beide Ablagen |
| B5, B7, B10 bis B12 | geprüft, ohne Befund gegen SPEC-004 und SPEC-484 |
| B15 | geprüft, ohne Befund: `BGW-SC` hier, `PSEUDO-E2E-009.*` in `slice-168`; jedes hat genau einen Träger |
| C2, C5, C6, C8, C9 | geprüft, ohne Befund gegen SPEC-241 Nr. 2 b) |
| C7 | geprüft, ohne Befund: Auch ein Lauf ohne committete Gruppe hat genau ein Ereignis, mit `objectCount` 0 |
| M1 | geprüft, ohne Befund: Vorbedingung und Vorrang des fehlenden Schlüssels sind richtig |
| M2 | geprüft, ohne Befund außer F-2; (b) gehört hierher, weil `PURGE_KEY_FORMS` den Provider nicht ruft |
| Abhängigkeiten | geprüft, ohne Befund: 280, 739, 740 in dieser Folge; `slice-636` wartet auf 739, `slice-168` und `slice-524` auf 740 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Voraussetzung ohne Träger · Satztabelle weiter als die Zelle · Reihenfolge nicht
bestimmt · Träger nicht genannt

## Verdikt

**`slice-739`:** **Start blockiert:** nein durch Befunde am Plan. Es gelten die Startbedingungen aus §4: `slice-280` in
`done/` und die Antwort zum Restore; danach bekommt B13 seine Erwartung.

**`slice-740`:** **Start blockiert:** nein durch Befunde am Plan. F-1 gehört vor dem Beanspruchen in die Dateitabelle.
Es gelten die Startbedingungen aus §4; danach bekommen C3, C4 und C7 ihre Erwartung.

Eine Nachschau braucht es nur, wenn eine Antwort des Architects den Schnitt ändert.

**Übergabe:** Die Findings gehen an den Planner. Der Report ersetzt keine Verifikation.

---

## Nachschau slice-740 — 2026-12-24

**Gegenstand:** `slice-740` in Commit `b0cf81a0f`: die mit (P) markierten Teile von C4, C6, C7, C13 und C14 (b), die
Portzeilen in §3; dazu B13b in `slice-739`. Maßstab ist die Spezifikation auf `main` seit `ec4b71bff`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

**Nicht gefahren.** Kein Build, kein Test, keine Mutation; gelesen sind Plan, Spezifikation und der heutige Code.

### Geprüfte Punkte des Auftrags

| Punkt | Ergebnis | Beleg |
|---|---|---|
| C4 | trägt | O1 und O3 haben Einträge unter V0: `unreadable` 2 je Objekt, 3 je Eintrag; geöffnet sind O2 und O3, `objectCount` 2. Beide Quellen der Vernichtung nennt `SPEC-241` Nr. 2 f) |
| C6 | trägt | Gezählt wird erst, wenn die Voraussetzungen der Gruppe erfüllt sind (`SPEC-241` Nr. 2 e)); die Mutation trifft das |
| C7 | falsch für einen der drei Fälle | N-1 |
| C13 | Erwartung trägt, der neue Teil hat keine rote Mutation | N-2 |
| C14 (b) | trägt | Scheitert der Versuch vor der ersten Gruppe, zählt der nächste erneut (`SPEC-241` Nr. 2 e)) |
| Sicht und Ereignis | trägt | `total?` und `unreadable?` in `SPEC-484` und `SPEC-123`; `total` macht slice-739 fehlbar; der Leser hat `optionalNumber` für frühere Ereignisse |
| Signaturstand | trägt | Beide Typen stehen im Stand; `make port-signaturen-schreiben` schreibt ihn neu. Kein Driven Port ändert sich |
| Spalte `unreadable` | trägt, Zeile unvollständig | N-3 |
| B13b (`slice-739`) | trägt | Der Lauf entsteht auch mit dem ersten Datensatz des Schlüssels (`SPEC-241` Nr. 2 a), `SPEC-240` Nr. 2); ohne Formen endet er mit `processed` 0. Mutation: N-4 |

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| N-1 | MEDIUM | C7 verlangt für das Laufereignis am Ende `total` und `unreadable`, führt aber auch den Fall „Quarantäne ohne Gruppe“. Dort fehlen beide, wie M1 richtig sagt. **Fehlerszenario:** Der Test zu C7 verlangt am Ende eine Zahl; der Code schreibt dafür 0 statt nichts, und das Audit meldet einen leeren Bestand. Außerdem ist „Objektzahl“ mehrdeutig: Die Summe ist die Zahl der geöffneten Objekte, nicht `total`. | `SPEC-241` Nr. 2, e) und f) | `slice-740` §5, C7 |
| N-2 | LOW | Beim Objekt vor dem `cursor` bleibt „`total` bleibt starr“ grün: `total` zählt es nicht, und der Lauf kommt nicht daran vorbei. **Fehlerszenario:** Ein Lauf, der ohne `cursor` von vorn liest, wird von diesem Teil nicht nachweislich gefunden. | `SPEC-241` Nr. 2 e) | `slice-740` §5, C13 |
| N-3 | LOW | Legt slice-740 die Spalte selbst an, fehlen in §3 die Stände der Persistenz und die Anleitung zum Nachrüsten, die slice-280 für seine Tabelle nennt. Der Text steht seit `ec4b71bff` fest; einfacher legt slice-280 die Spalte gleich mit an. | `slice-280` §3 | `slice-740` §3 |
| N-4 | LOW | Die Mutation in B13b trifft beide Fälle zugleich. Ob der Lauf auch beim ersten Datensatz entsteht, belegt keine eigene. | `SPEC-241` Nr. 2 a) | `slice-739` §5, B13b |

### Wortlaut

**N-1**, C7, Erwartung ab „Summe“:

> Summe gleich der Zahl der geöffneten Objekte; ohne Klartext und Pseudonym; jedes Laufereignis nennt `processed`;
> `total` und `unreadable` nennt es, sobald die erste Gruppe festgeschrieben ist, also am Ende nach mindestens einer
> Gruppe und bei der Wiederaufnahme danach; am Anfang und am Ende der Quarantäne ohne Gruppe fehlen beide (P)

Mutation: „`total` 0 am Anfang“ wird „`total` 0 am Anfang oder bei Quarantäne ohne Gruppe“.

**N-2**, C13, Mutation: „`total` bleibt starr; der Lauf liest nach Gruppe 1 ohne `cursor` von vorn“.

**N-3**, `slice-280` §3, Zeile `blf-security.yaml`: „`total`, `unreadable` und `cursor` nullbar“. Bleibt die Spalte bei
slice-740, ergänzt dessen Zeile `DdlFixtureQuellen.kt`, `src/integration/fixtures/ddl/` und
`docs/referenzanwendung/registry-text-upgrade.md`.

**N-4**, B13b, Mutation zusätzlich: „der Lauf entsteht allein bei der Fortschreibung eines Datensatzes, nicht bei
seinem ersten“.

### Verdikt der Nachschau

**Start blockiert:** nein. N-1 gehört vor dem Test zu C7 in den Plan; N-2 bis N-4 übernimmt der Planner beim nächsten
Anfassen. Die Startbedingung „slice-739 in `done/`“ bleibt. Eine weitere Nachschau braucht es nicht.
