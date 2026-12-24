# Review-Report: SPEC-336 und SPEC-357 — Handelnder im Audit der Übergaben — 2026-12-24

**Review-Art:** Spezifikation — zwei Patches gegen Lastenheft, übrige Spezifikation, ADR und Code; dazu die
Entscheidung selbst und ein Nebenbefund zu U+0000 im Aussteller.

**Gegenstand:** `s602-spec-r2.patch` (SPEC-357 Nr. 2 und Nr. 3) und `s336-spec.patch` (SPEC-336 Nr. 1 und Nr. 3,
`SEC-36`), nacheinander auf `main`, Commit `6d89b3191`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Freigabeschlüssel)
- [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)
- SPEC-123, SPEC-300 Nr. 2 und Nr. 3, SPEC-336, SPEC-357, SPEC-382 Nr. 4, SPEC-402 Nr. 2 samt `CAU-E2E-21`,
  SPEC-440 Nr. 6 d), `SEC-36`
- Code: `PostgresAuditLog.kt`, `PostgresAuditRows.kt`, `AuditJson.kt`, `TenantAllowlist.kt`, `AdoptOperatorBindings.kt`,
  `AllowlistScenarios.kt`
- Suche in Spezifikation, Lastenheft und Code: `changedBy`, `issuer = "system"`, `Surrogat`, `Leerraum`, `I-JSON`,
  `SEC-36`, `ids_are_json`, `actor_issuer`, `u0000`, `SecurityContext(`

**Unabhängigkeit: nicht gegeben.** Der Auftrag verlangt eine Lesung durch einen anderen Reviewer. Dieser Report stammt
aus demselben Kontext, der die Regel empfohlen und die erste Lesung geschrieben hat. Er prüft die Entscheidung erstmals
gegen ihre Quellen, ersetzt aber keine unabhängige Lesung.

**Nicht gefahren.** Kein Test und keine Datenbank. Die Aussagen zu U+0000 folgen aus dem Code und daraus, dass
PostgreSQL dieses Zeichen in `TEXT` nicht annimmt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **Die neue Regel in SPEC-336 hat keinen Fall.** `SEC-36` prüft weiter allein „mit und ohne `changedBy`“ und den Akteur nur bei der Übernahme. Eine Angabe, die keinen Principal nennt, kommt nirgends vor, und kein Slice trägt sie. Für SPEC-357 ist die Zelle P9 zu `slice-602` vorgesehen. **Szenario:** `TenantAllowlist.kt` bleibt bei `changedBy ?: SYSTEM`; `{ system, bootstrap }` steht im Audit, und jeder Fall ist grün. | SPEC-336 Nr. 1 (neu) | `s336-spec.patch`, `SEC-36` | ja — `make contract-test` | Zusage ohne Prüfform |
| F-2 | LOW | **Die Menge der nicht schreibbaren Angaben ist unvollständig.** Das Surrogat ist geregelt. Nichtzeichen (etwa U+FFFF) weist `AuditJson.requireAppendable` ebenso ab, und U+0000 im Aussteller scheitert in der Kette eines Mandanten (F-3). **Szenario:** gültige Liste, `principalId` mit U+FFFF: `PERSISTENCE_UNAVAILABLE`, danach sperrt die Instanz Aktivierungen bzw. Zielaufrufe, bis eine Übergabe gelingt. Zweiter Befund dieser Klasse nach dem Surrogat, deshalb als ganze Menge zu regeln. | SPEC-440 Nr. 6 d), SPEC-336 Nr. 5, SPEC-357 Nr. 3 | `s602-spec-r2.patch`, Nr. 2 | ja — Einheitsfall | Randwert ohne Festlegung |
| F-3 | LOW | **U+0000 im Aussteller: Der Architect hat recht.** `PostgresAuditLog.tenantValues` kodiert `principalId` und `objectRef.id`; `actor.issuer` geht roh in die Spalte `actor_issuer`. Die Kette der Installation ist nicht betroffen, dort steht der Akteur als JSON im Textfeld `payload`. Bestand vor den Patches. | SPEC-440 Nr. 6 d) | `PostgresAuditLog.kt` · `tenantValues`, `insertTenant` | ja — Integrationsfall | Randwert ohne Festlegung |
| F-4 | LOW | Das Lastenheft sagt zu dieser Angabe: „diese Angabe prüft das Framework nicht“. Der Patch liest das als „ob sie zutrifft“ und prüft die Form. Das ist vertretbar, aber eine Lesart und nicht als solche gekennzeichnet. | [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | `s336-spec.patch`, Nr. 1 | nein — Lesart | Lesart ohne Kennzeichnung |
| F-5 | LOW | **Eine verworfene Angabe bleibt unbemerkt.** Die Übergabe gelingt, und das Audit nennt „System“. **Szenario:** Eine Anwendung füllt `principalId` durch einen Fehler mit Leerraum; dauerhaft steht bei jeder Schlüsseländerung „System“, und niemand erfährt es. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | beide Patches | ja — Einheitsfall am Log | Stille Ersetzung |

## Wortlaut

**F-1**, `SEC-36`, Eingabe, nach „mit und ohne `changedBy` übergeben, dieselbe noch einmal;“:

> eine geänderte und eine ungültige Liste, je ohne `changedBy`, mit einem Principal und mit einer Angabe, die keinen
> nennt (SPEC-357 Nr. 2: `issuer` leer, `principalId` allein aus Leerraum, `issuer` `system`);

`SEC-36`, Erwartung, statt „und dem Akteur nach SPEC-336 Nr. 1, sonst keines“:

> und dem Akteur nach SPEC-336 Nr. 1, auch bei `REJECTED`, sonst keines; eine Angabe, die keinen Principal nennt, steht
> in keinem Ereignis und macht die Liste nicht ungültig

Der Umbau von `TenantAllowlist.kt`, `MemoryAllowlist.kt`, `AllowlistScenarios.kt` und des KDoc in `Allowlist.kt` („auch
`changedBy` nicht“) braucht einen Träger. `slice-602` soll es nach dem Architect nicht sein, weil es `blf-catalog`
nicht ändert. `slice-715` ändert `TenantAllowlist.kt` und ist der nächstliegende. Die Prüfung der Angabe liegt am besten
an einer Stelle, die `blf-catalog` und `blf-security` nutzen.

**F-2**, SPEC-357 Nr. 2, statt „`issuer` oder `principalId` in `changedBy` nennt mit einem einzelnen Surrogat nichts“:

> `issuer` oder `principalId` in `changedBy` nennt nichts, wenn der Wert ein einzelnes Surrogat, ein Nichtzeichen
> (U+FDD0 bis U+FDEF und jeder Codepunkt, dessen letzte 16 Bit FFFE oder FFFF sind) oder U+0000 enthält

Beide Historienzeilen nennen dann statt „eine mit einem einzelnen Surrogat“ „eine mit einem dort ausgeschlossenen
Zeichen“.

**F-4**, SPEC-336 Nr. 1, nach „macht die Liste nicht ungültig.“:

> Lesart zu [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete): Nicht
> geprüft wird, ob die Angabe zutrifft; eine Angabe, die keinen Principal nennt, gilt als nicht mitgegeben.

**F-5**, an SPEC-357 Nr. 2 und SPEC-336 Nr. 1, je nach dem Satz zur Angabe im Ereignis:

> Das Log nennt mit `WARN`, dass eine Angabe zu `changedBy` keinen Principal nennt, ohne ihren Wert.

`docs/user/autorisierung-einrichten.md` nennt dazu, wann statt der Person „System“ im Audit steht.

## Antworten zu den Fragen des Auftrags

1. **Ist die Entscheidung richtig?** Ja.
   - [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) verlangt den
     Principal, „wenn die Anwendung ihn mitgibt, sonst … ‚System‘“. Eine leere Angabe nennt keinen Principal.
   - Der Aussteller `system` gehört dem Framework (SPEC-300 Nr. 2 d), SPEC-382 Nr. 4). Übernähme das Audit ihn aus einer
     Übergabe, sähe eine Handlung des Betreibers aus wie eine des Frameworks, etwa `{ system, bootstrap }`.
   - Eine Abweisung wäre bei den Freigabeschlüsseln schlechter: Eine fehlerhafte freiwillige Angabe hielte das Entfernen
     eines kompromittierten Schlüssels auf.
   - [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 bleibt unberührt: Beim
     Entfernen eines Ziels wird dieselbe Angabe abgewiesen, denn dort braucht das Framework den Urheber.
2. **Geht eine wichtige Spur verloren?** Keine geprüfte. Verloren geht der Rohwert einer unvollständigen Angabe, etwa
   der Name in `{ system, anna }`. Er ist unbestätigt; Gegenstand, Schlüssel, Zeitpunkt und Ausgang bleiben im Ereignis.
   Den Wert ins Ereignis oder Log zu schreiben, brächte ungeprüften Text dorthin; der Hinweis nach F-5 genügt.
3. **Widersprüche?** Keine gefunden. `CAU-E2E-21` b) und SPEC-402 Nr. 2 („`changedBy`, wo einer bekannt ist“) passen.
4. **Vollständig?** Bis auf F-1, F-2 und F-4.
5. **Decken-Regel?** Eingehalten: Beide Patches nennen weder ADR noch Slice.
6. **Wer kann U+0000 im Aussteller von außen setzen?**
   - Der Betreiber bzw. die Anwendung über `changedBy` an `AllowlistPort` und `OperatorBindingPort`; `Actor` prüft
     nichts. Folge ist F-2.
   - Ein eigener Driving Adapter oder eine Anwendung, die den `SecurityContext` selbst bildet. Dann scheitert jeder
     Aufruf, der ein Ereignis in der Kette eines Mandanten anfügt; es wird nichts ohne Audit wirksam.
   - Ein Endnutzer nach dem heutigen Code nicht: Der OIDC-Adapter besteht erst als Build-Datei. Nach der Spezifikation
     stammt der Aussteller dort aus der Konfiguration.
7. **Fall und Korrektur nötig?** Ja, klein und nicht dringend.
   - Für `changedBy` genügt F-2 mit einem Einheitsfall je Übergabe.
   - Für `SecurityContext` ist zu entscheiden, ob ein Aussteller mit U+0000 zulässig ist. Empfehlung: nein, Abweisung
     beim Eintritt wie beim Aussteller `system`. Das braucht keine Schemaänderung.
   - Wird stattdessen kodiert, darf `ids_are_json` nicht einfach auch für `actor_issuer` gelten: Bestehende Zeilen mit
     diesem Kennzeichen führen den Aussteller roh, und `PostgresAuditRows.kt` könnte sie nicht mehr lesen. Nötig wären
     ein eigenes Kennzeichen, eine Schemaergänzung und ein Integrationsfall, der schreibt, liest und den Hash prüft.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen:** Zusage ohne Prüfform · Randwert ohne Festlegung (zweimal) · Lesart ohne Kennzeichnung · Stille
Ersetzung.

**Geprüft ohne Befund:** Anwendbarkeit beider Patches nacheinander (`git apply --check`, Exit 0); das Doku-Werkzeug
meldet auf dem gepatchten Stand 0 Befunde; Verweise zwischen SPEC-336 Nr. 1 und Nr. 3, SPEC-357 Nr. 2 und Nr. 3 und
`SEC-36`.

## Verdikt

- **SPEC-357 (`s602-spec-r2.patch`): nicht blockiert.** F-2 und F-5 gehen an den Verfasser.
- **SPEC-336 (`s336-spec.patch`): blockiert bis zur Ergänzung von `SEC-36` nach F-1.** Mit dem Wortlaut oben ist der
  Befund behoben, eine Nachschau ist nicht nötig. F-4 und F-5 blockieren nicht.
- F-3 blockiert keinen der Patches.

**Übergabe:** an den Architect (F-1, F-2, F-4, F-5) und an den Planner (Träger für SPEC-336, Entscheidung zu F-3). Ob
wegen der fehlenden Unabhängigkeit ein anderer Reviewer die Entscheidung liest, entscheidet der Koordinator.
