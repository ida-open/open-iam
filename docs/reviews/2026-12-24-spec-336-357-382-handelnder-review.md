# Review-Report: SPEC-336, SPEC-357 und SPEC-382 — Handelnder im Audit — 2026-12-24

**Review-Art:** Spezifikation — drei Patches gegen Lastenheft, ADR, übrige Spezifikation und Code; dazu die
Planwortlaute für `slice-602`, `slice-446` und `slice-063`.

**Gegenstand:** nacheinander auf `main`, Commit `6d89b3191`: `s602-spec-r3.patch` (Patch 1: SPEC-357, SPEC-440),
`s336-spec-r2.patch` (Patch 2: SPEC-336, SPEC-128, `SEC-36`), `s-issuer-spec.patch` (Patch 3: SPEC-382, SPEC-042,
SPEC-480, `SEC-01`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), j) und n),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)
- [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)
- SPEC-042, 123, 128, 300, 301, 336, 346, 348, 349, 352, 357, 382, 440, 442, 443, 480, 548; `SEC-01`, `SEC-36`,
  `SEC-47`, `SEC-52`; Suche nach `changedBy`, `issuer`, `actor`, `Surrogat`, `U+0000`
- Code: `PostgresAuditLog.kt`, `PostgresCommandStore.kt`, `AuditJson.kt`, `DefaultAuthorizationStep.kt`,
  `TenantAllowlist.kt`, `ApprovalKeys.kt`, `AdoptOperatorBindings.kt`, `PrincipalRecords.kt`,
  `ChainedAuditWriterTest.kt`

**Unabhängigkeit.** Dieser Reviewer hat an den Texten nicht mitgewirkt. Er hat die Patches und die Begründung des
Architects zuerst gegen die Quellen gelesen, die beiden früheren Lesungen erst danach.

**Nicht gefahren.** Kein Test und keine Datenbank. Das Doku-Werkzeug lief in einer Wegwerfkopie.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **Patch 3 streicht ein zugesagtes Ereignis.** Er schließt es „auch bei einer Operation, deren Abweisungen sonst erfasst werden“ aus. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) verlangt für jede entscheidende Handlung eines Principals ohne zugeordnete Identität „abgewiesen und auditiert“. Kann das Ereignis nicht erfasst werden, verlangt n) eine Fehlerkennung der Datenhaltung statt der fachlichen. **Szenario:** Ein Principal mit U+FFFF in der Kennung will einen quarantänierten Auftrag entscheiden. Zugesagt sind Ereignis oder Fehler der Datenhaltung; der Patch liefert `ACCESS_DENIED` ohne beides. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), n); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (Negative zur Quarantäne) | Patch 3, SPEC-382 Nr. 4 · „Diese Abweisung erzeugt deshalb keines“ | nein — Lesart am Text | Spezifikation nimmt Zusage des Lastenhefts zurück |
| F-2 | LOW | **Zum Aussteller `system` widerspricht sich die Spezifikation schon heute, und Patch 3 knüpft mit „Dasselbe gilt“ daran an.** `SEC-47` und `SEC-52` erwarten für `issuer = "system"` an einem Driving Port „auditiert“. `slice-063` führt dieselbe Abweisung als eine ohne Ereignis. | `SEC-47`, `SEC-52` | Patch 3, SPEC-382 Nr. 4 | nein — Lesart | Widersprüchliche Erwartung im Bestand |
| F-3 | LOW | Patch 1 nennt Nichtzeichen in SPEC-440 Nr. 6 d) ausdrücklich. Der Code weist sie ab, der Fall in `ChainedAuditWriterTest.kt` prüft aber allein Surrogate. Die Satztabelle führt den Satz nicht. | SPEC-440 Nr. 6 d) | `ChainedAuditWriterTest.kt` · `issuer = "\uD800"` | ja — `make test` | Satz ohne Zelle |
| F-4 | LOW | **Zwei Lücken in den Zellen.** „Genau ein `WARN`“ hat keinen Fall mit wiederholter Transaktion; ein Eintrag je Versuch bliebe grün. Beim Entfernen eines Ziels prüft „Angabe (Unit)“ allein den Code, weder `actor` noch `WARN`, obwohl die Satztabelle für `WARN` auf sie verweist. | SPEC-357 Nr. 2, SPEC-336 Nr. 1 | Planwortlaute P9, „Angabe“, Nr. 11 | ja — Einheitsfall | Mutation ohne Zelle |
| F-5 | LOW | **`slice-446` passt als Träger, sein Plan aber noch nicht.** §1 schließt weitere Fälle aus, §3 führt `blf-catalog` als `read` und macht jeden roten Fall zur Planänderung. Die Installation hat keinen Slice: `wave-004-kern` führt „Installations-Allowlist der Freigabeschlüssel“ als Bedingung ohne Träger. | Hard Rule §6 (Plan vor Code) | `slice-446` §1, §3, §5; `wave-004-kern` | nein — Lesart am Plan | Zusage ohne Träger |
| F-6 | LOW | **Dieselbe Lücke besteht bei `keyId` der Freigeberschlüssel** (dritter Befund dieser Klasse). `ApprovalKeys.validAllowlist` prüft nur die Eindeutigkeit. **Szenario:** `keyId` mit U+FFFF: Die Liste gilt als gültig, `ALLOWLIST_CHANGE` ist nicht schreibbar, die Übergabe endet mit `PERSISTENCE_UNAVAILABLE`, und die Instanz sperrt Aktivierungen. Bestand, nicht aus den Patches. | SPEC-336 Nr. 1 und Nr. 5 | `ApprovalKeys.kt` · `validAllowlist` | ja — Einheitsfall | Randwert ohne Festlegung |

## Wortlaut

**F-1.** Zwei Wege; einer genügt. Empfohlen ist A: Ein Ereignis ohne Handelnden trägt wenig, und beim Eintritt steht die
Operation noch nicht fest. A ändert das Lastenheft und braucht deshalb die Freigabe des Auftraggebers.

*A — Lastenheft, [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n), am Ende, mit
neuer Version und Historienzeile:*

> Ebenso nicht zugesagt ist es für einen Aufruf, dessen Sicherheitskontext keinen zulässigen Principal nennt, weil er
> den Aussteller des Frameworks selbst nennt oder weil ein Audit-Ereignis seinen Aussteller oder seine Kennung nicht
> führen kann: Das Framework weist ihn mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ab, bevor es die
> Operation prüft, und protokolliert die Abweisung ohne diese Angaben.

Patch 3 bleibt dann unverändert und geht nach dieser Änderung auf `main`.

*B — allein Spezifikation, SPEC-382 Nr. 4, statt „Ein Audit-Ereignis führt einen solchen Principal nicht. Diese
Abweisung erzeugt deshalb keines, …; das Log nennt sie ohne die Werte (SPEC-128).“:*

> Ein Audit-Ereignis führt einen solchen Principal nicht. Verlangt ein Abschnitt für die abgewiesene Operation ein
> Ereignis (SPEC-442), trägt es als `actor` `{ issuer = "system", principalId = "invalid-principal" }`; sonst entsteht
> keines. Das Log nennt jede solche Abweisung ohne die Werte (SPEC-128).

`SEC-01`, Erwartung zu (c): „`ACCESS_DENIED`; verlangt die Operation ein Ereignis, genau eines mit `REJECTED` und dem
Akteur nach SPEC-382 Nr. 4, sonst keines; weder Ereignis noch Log nennt die Werte, die Gegenprobe gelingt; Objektzustand
unverändert, keine Outbox“. Der Schlusssatz „in allen drei Fällen …“ gilt dann allein für (a) und (b). In der
Historienzeile ersetzt „mit dem Systemakteur `invalid-principal`, wo ein Ereignis verlangt ist“ die Worte „ohne
Audit-Ereignis“. Die Zeile von `slice-063` folgt dem.

**F-2**, mit Weg A: `SEC-47` und `SEC-52`, Erwartung, nach „auditiert“:

> , außer `issuer = "system"`: `ACCESS_DENIED`, allein im Log (SPEC-382 Nr. 4)

**F-3**, Zeile der Satztabelle von `slice-602`:

> | „Zeichenketten aus gültigem Unicode ohne einzelnes Surrogat und ohne Nichtzeichen …“ | `SPEC-440` Nr. 6 d) |
> `ChainedAuditWriterTest`, ergänzt um U+FDD0, U+FDEF, U+FFFE und U+10FFFF, Gegenprobe U+FDCF und U+FDF0; rot unter
> „Nichtzeichen nicht geprüft“ |

**F-4**, P9 und Nr. 11, Klasse: „; dazu (d) wie (a), der erste Versuch endet mit einem Konflikt“, Erwartung: „(d) wie
(a), genau ein `WARN`“, rote Mutation: „`WARN` je Versuch“. „Angabe (Unit)“, an die Erwartung: „; das Ereignis
`REJECTED` trägt den Systemakteur, und bei einem mitgegebenen `changedBy` entsteht genau ein `WARN` ohne den Wert“.

**F-5**, `slice-446`:

- §1, erster Ausschluss: „Keine Fälle über die hinaus, die die Festlegung je Nummer oder die Zelle Nr. 11 nennt“.
- §3, Zeile der Hauptmodule: `blf-catalog` als eigene Zeile mit `update`, Begründung „Nr. 11: `actor` und `WARN`“; die
  übrigen Module bleiben `read`.
- §5: „Jede der elf Nummern“.
- `wave-004-kern`, Bedingung zur Installations-Allowlist: „, mit `actor` und `WARN` samt `scope` nach `SPEC-336` Nr. 1;
  Träger: der Slice, der `AllowlistPort` für `INSTALLATION` baut, vor der Closure der Welle zu benennen“.

**F-6**, SPEC-336 Nr. 1, nach „`keyId` ist eindeutig“, in einem Folge-Slice oder zusammen mit Patch 2:

> und enthält kein Zeichen, das SPEC-440 Nr. 6 d) aus einem Audit-Ereignis ausschließt

Der Verfasser prüft dabei die ganze Klasse: jede von außen übergebene Kennung, die in ein Audit-Ereignis eingeht, auch
`principal` eines Eintrags der Allowlist und die Einträge `LINK` (SPEC-346 Nr. 4).

## Antworten zu den Fragen des Auftrags

1. **Entscheidung zu Patch 1 und 2 richtig?** Ja.
   - [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) verlangt den
     Principal, „wenn die Anwendung ihn mitgibt, sonst … ‚System‘“. Eine Angabe ohne Aussteller
     oder Kennung nennt keinen Principal
     ([LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a)). Die Lesart ist
     gekennzeichnet.
   - Übergabe, Schlüssel bzw. Bindungen, Zeitpunkt und Ausgang bleiben im Ereignis. Verloren geht allein der Rohwert
     einer ungeprüften Angabe, und das Log meldet ihn mit `WARN`. Eine zugesagte Spur fehlt nicht.
   - [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 bleibt gewahrt: Beim
     Entfernen eines Ziels wird dieselbe Angabe abgewiesen. Der Patch erweitert
     „leer“ um Leerraum und nicht schreibbare Zeichen; auch damit steht kein Urheber fest.
2. **Verlangt [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) bei Patch 3 ein
   Ereignis?** Nicht allgemein. Das Negative zur fehlenden Schreibberechtigung
   verlangt „ohne geheime Nutzlast protokolliert“; dafür genügt das Log. Für entscheidende Handlungen und die übrigen
   Kriterien mit „abgewiesen und auditiert“ genügt es nicht (F-1). Ausgenommen sind nach
   [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) Aufrufe ohne
   gültigen Mandanten; für einen ungültigen Principal steht dort nichts. `SEC-01` (a) trägt die Ausnahme nicht: Es
   steht unter dem Lastenheft.
3. **U+0000 am Code:** bestätigt.
   - `PostgresAuditLog.kt` bindet `actor.issuer` roh an die Spalte `actor_issuer` (`text`). `principalId` und
     `objectRef.id` gehen bei U+0000 als JSON-Text mit `ids_are_json` hinein. In der Kette der Installation steht der
     Akteur im Textfeld `payload` als JSON; dort scheitert auch der Aussteller nicht. Die einheitliche Regel ist
     trotzdem richtig.
   - Die Gegenprobe mit U+0000 in `principalId` ist erreichbar: `PostgresCommandStore.kt` und `PrincipalRecords.kt`
     führen das Paar ebenfalls als JSON.
4. **Zeichenmenge vollständig?** Ja. Sie gleicht `AuditJson.isIJsonCharacter`: Surrogate, U+FDD0 bis U+FDEF und die
   letzten zwei Codepunkte jeder Ebene.
5. **Andere Stellen der Spezifikation:** ohne weiteren Widerspruch.
   - SPEC-346 Nr. 3 g) bleibt nötig, weil gespeicherte Principals nicht über einen Sicherheitskontext kommen.
   - Bei `IssuerRejectionPort` folgt `PERSISTENCE_UNAVAILABLE` aus SPEC-442 Nr. 3 und
     [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n).
6. **`slice-446` und `slice-063` als Träger:** plausibel. `slice-446` liegt in derselben Welle wie `slice-602`, und die
   Abhängigkeit bildet keinen Kreis. Beide Module nutzen `blf-model` schon. `slice-063` ändert
   `DefaultAuthorizationStep` ohnehin; Patch 3 eilt nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Anwendbarkeit | alle drei Patches nacheinander, `git apply --check` je Exit 0 |
| Doku-Werkzeug auf dem gepatchten Stand | 0 Befunde |
| Decken-Regel | kein Patch nennt ADR, Slice oder Welle, auch nicht in der Historie |
| Historienzeilen | drei, je mit Verweis allein auf das Lastenheft; Inhalt stimmt mit den Patches überein |
| Zellen P9, Nr. 11 und `slice-063` | bis auf F-3 und F-4 deckt jede rote Mutation mindestens eine Klasse |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 5 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Spezifikation nimmt Zusage des Lastenhefts zurück · Widersprüchliche Erwartung im
Bestand · Satz ohne Zelle · Mutation ohne Zelle · Zusage ohne Träger · Randwert ohne Festlegung

## Verdikt

- **Patch 1 (`s602-spec-r3.patch`): nicht blockiert.**
- **Patch 2 (`s336-spec-r2.patch`): nicht blockiert.**
- **Patch 3 (`s-issuer-spec.patch`): blockiert durch F-1**, bis Weg A freigegeben oder Weg B eingearbeitet ist. Bis
  dahin gilt der heutige Stand; Patch 1 und 2 hängen nicht davon ab.

F-2 bis F-6 blockieren nicht.

**Übergabe:** F-1, F-2 und F-6 an den Architect, die Wahl von Weg A an den Auftraggeber; F-3, F-4 und F-5 an den
Planner. Der Report ersetzt keine Verifikation.
