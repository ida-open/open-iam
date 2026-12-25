# Review-Report: SPEC-382 — ungültiger Principal im Audit, dritte Fassung — 2026-12-24

**Review-Art:** Spezifikation — ein Patch gegen Lastenheft, übrige Spezifikation und Code; dazu die Träger.

**Gegenstand:** `s-issuer-spec-r2.patch` auf `main`, Commit `3558851e8` (SPEC-042, 123, 336, 346, 382, 480, die
Fehlercodes, `SEC-01`, `SEC-36`, `SEC-47`, `SEC-52`). Vorlauf: `2026-12-24-spec-336-357-382-handelnder-review`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), j) und n),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)
- SPEC-042, 123, 300, 301, 308, 314, 336, 346 bis 349, 352, 357, 382, 440, 442, 463, 480, 554, 647, 649, 657, 679
- Code: `Audit.kt`, `AuditSourceAndTargetChanges.kt`, `AuditIdentityChanges.kt`, `DefaultAuthorizationStep.kt`,
  `RecordPrincipalIdentity.kt`
- Pläne: `slice-063`, `slice-446`, `slice-448`, `slice-511`, `slice-532`, `slice-538`

**Unabhängigkeit.** Der Verfasser hat Weg B aus dem vorigen Report dieses Reviewers übernommen. Insoweit prüft der
Report auch den eigenen Vorschlag; SPEC-123 h) stammt allein vom Verfasser.

**Nicht gefahren.** Kein Test und keine Datenbank. Die Suche nach Gegenbeispielen lief gezielt über Audit-Felder,
Fehlercodes und Formregeln. Sie ist keine vollständige Durchsicht aller Verträge.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **SPEC-123 h) trägt nicht als allgemeine Regel.** Sie widerspricht mindestens vier bestehenden Festlegungen (Tabelle unten), darunter der Abweisung am Aussteller, die das Lastenheft erfasst haben will. Einen Vorrang für den einzelnen Vertrag nennt sie nur in (3). Geprüft wird sie allein an `keyId`, `principal` und dem Sicherheitskontext; für „ein Text, den ein Aufrufer oder eine Konfiguration übergibt“ fehlt eine Prüfform. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), n); SPEC-300, 301, 357, 440 | SPEC-123 h) · „Bei einem Verstoß gilt“ | nein — Lesart am Text | Allgemeine Regel gegen einzelne Verträge |
| F-2 | LOW | **Zähler je Aussteller.** Ist allein `principalId` ungültig, zählt eine Abweisung der Mandantenverwaltung unter `system` statt unter dem gültigen Aussteller. Das Lastenheft sagt „je Aussteller“. Vertretbar, aber nicht als Lesart gekennzeichnet. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f); SPEC-352 Nr. 7 a) | SPEC-382 Nr. 4 · „ist der Aussteller dann `system`“ | nein — Lesart | Lesart nicht gekennzeichnet |
| F-3 | LOW | **Das verlangte Ereignis lässt sich im Code nicht überall bilden.** Bei einer Änderung aus einem Quellenlauf ist als Systemakteur allein `source-scheduler` zulässig, beim Ausnehmen und Aufheben eines Kontos keiner, auch bei `REJECTED`. **Szenario:** Ein ungültiger Principal will ein Konto ausnehmen; der Entwurf mit `invalid-principal` wirft `IllegalArgumentException`. | SPEC-382 Nr. 4 | `AuditSourceAndTargetChanges.kt` · `checkSource`, `checkExemptionActor` | ja — Einheitsfall | Zusage ohne Träger |
| F-4 | LOW | **Die neue Reihenfolge weicht vom Code ab.** Der Patch verlangt die Abweisung nach der Prüfung des Mandanten. `resolve` prüft den Aussteller davor. Bei `issuer = "system"` und gesperrtem Mandanten liefert der Code `ACCESS_DENIED` statt `TENANT_SUSPENDED`. Die Reihenfolge des Patches passt zu SPEC-300 Nr. 3 und ist richtig. | SPEC-300 Nr. 3 | `DefaultAuthorizationStep.kt` · `resolve` | ja — Einheitsfall | Zusage ohne Träger |
| F-5 | LOW | **`LINK` hat einen Code, aber keine Prüfform und keinen Träger.** `SEC-40` nennt den Fall nicht. `slice-532` schließt die schreibenden Operationen von `PrincipalLinkPort` aus; einen anderen Slice, der sie baut, hat die Suche in `open/` und `in-progress/` nicht ergeben. | SPEC-346 Nr. 4 a) | `SEC-40`; `slice-532` §1 | nein — Lesart am Plan | Zusage ohne Träger |

**Gegenbeispiele zu F-1:**

| Text | Bestehende Festlegung | Nach h) | Folge |
|---|---|---|---|
| `principalId` in `IssuerRejectionPort.record` | SPEC-300 Nr. 2 e): `ISSUER_TENANT_REJECTED`; nicht erfassbar: `PERSISTENCE_UNAVAILABLE` | (3): `SCHEMA_VALIDATION_FAILED`; (1) greift nicht, der Port nimmt keinen Sicherheitskontext | weder Ereignis noch Fehler der Datenhaltung, gegen n) |
| Kennung in `removedBindingIds` | SPEC-357 Nr. 2: andere Form „ist ungültig, auch wenn sie kein Ziel nennt“ (`OPERATOR_BINDING_INVALID`) | (2): wie unbekannt, und eine unbekannte ohne Ziel „bleibt ohne Wirkung“ | die Übergabe gelingt, der Fehler des Betreibers bleibt verdeckt |
| `typeId` bei `list`, `relationTypeId` bei `listRelations` | SPEC-440 Nr. 4 b): `SCHEMA_VALIDATION_FAILED` vor der Berechtigung | (2): wie ein unbekannter Typ, also nach der Berechtigung | zwei Codes und zwei Reihenfolgen für dieselbe Eingabe |
| ungültige `tenantId` in der Mandantenverwaltung | SPEC-301 Nr. 4: im Ereignis „als `invalid` genannt“ | (4): `objectRef.id` ist leer | zwei Formen desselben Ereignisses |

**Weitere Stellen, an denen h) den Ausgang offenlässt:**

- `accessId`, Subjekt und Ressource einer Entscheidungsanfrage (SPEC-647) sind externe Kennungen. „Bestehendes“ gibt es
  dort nicht, und eine Entscheidung `DENY` ist keine Abweisung.
- `signalId` (SPEC-649 Nr. 4): Die Prüfungen haben eine feste Reihenfolge; die Stelle dieser Prüfung fehlt.
- `owners` und `approvers` einer Rolle (SPEC-308 Nr. 1, im Ereignis nach SPEC-314 Nr. 4 c)): Ein Principal lässt sich
  unter (2) und unter (3) lesen.

## Wortlaut

**F-1: der kleinere Text ohne h).** Er trägt sofort und behält alles, was der Patch ausdrücklich nachzieht.

- SPEC-123 h) entfällt.
- SPEC-382 Nr. 4, zweiter Satz bis „ausschließt“:

> Ein `SecurityContext` mit `issuer = "system"` ist ungültig, ebenso einer, dessen `issuer` oder `principalId` ein
> Zeichen enthält, das SPEC-440 Nr. 6 d) aus einem Audit-Ereignis ausschließt, oder dessen `issuer` U+0000 enthält (für
> einen Principal ausgeschlossene Zeichen):

- SPEC-336 Nr. 1:

> `keyId` enthält kein Zeichen, das SPEC-440 Nr. 6 d) aus einem Audit-Ereignis ausschließt, und ein `principal` keines,
> das SPEC-382 Nr. 4 ausschließt.

- SPEC-042 a), SPEC-346 Nr. 4 a), SPEC-480 Nr. 1 b) und die Zeile `PRINCIPAL_LINK_INVALID`: „SPEC-382 Nr. 4“ statt
  „SPEC-123 h)“; Zeile `ALLOWLIST_INVALID`: „ein ausgeschlossenes Zeichen in `keyId` oder `principal`“ ohne „nach
  SPEC-123 h)“.
- Historienzeile, statt „Zeichen in Texten von außen: … auch bei `keyId` und `principal` der Freigeberschlüssel und bei
  `LINK`;“, und ohne „SPEC-123 h)“ in der Aufzählung:

> Zeichen, die ein Audit-Ereignis nicht führen kann, machen `keyId` und `principal` der Freigeberschlüssel, einen
> Eintrag `LINK` und den Aussteller in der Konfiguration des OIDC-Adapters ungültig;

**Die übrige Klasse** geht in einen Folge-Slice, der je Vertrag Code, Reihenfolge und Inhalt des Ereignisses festlegt.
Eingang sind die beiden Listen oben sowie `targetId`, `createdBy` der Vertrauenskonfiguration (SPEC-554) und die
Kennungen in Schreibanfragen der Objektports (SPEC-123 e)). Bis dahin gilt dort der heutige Ausgang nach SPEC-442 Nr. 3:
`PERSISTENCE_UNAVAILABLE`, ohne Wirkung.

**F-2**, nach „ist der Aussteller dann `system`“:

> (Lesart der Spezifikation: Ein ungültiger Sicherheitskontext nennt keinen Aussteller, auch wenn allein `principalId`
> ungültig ist)

**F-3 und F-4**, `slice-063`: §3 um `blf-api` (`AuditSourceAndTargetChanges.kt`: `invalid-principal` bei `REJECTED`
zulassen) und `RecordPrincipalIdentity` ergänzen. Dazu zwei Zellen:

> | ungültiger Principal, Mandant gesperrt | `TENANT_SUSPENDED`, kein Ereignis | rot unter „Aussteller vor Mandant
> geprüft“ |
> | ungültiger Principal nimmt ein Konto aus | `ACCESS_DENIED`, ein Ereignis `REJECTED` mit `invalid-principal` | rot
> unter „Akteur nicht zugelassen“ |

**F-5**, `SEC-40`: Angriff um „`LINK` mit einem Nichtzeichen in `issuer` und eines mit einem in `principalId`“,
Erwartung um „`PRINCIPAL_LINK_INVALID`“ ergänzen.

## Antworten zu den Fragen des Auftrags

1. **Ist F-1 des vorigen Reports behoben?** Ja. Verlangt ein Abschnitt ein Ereignis, entsteht es mit
   `invalid-principal`; lässt es sich nicht erfassen, gilt SPEC-442 Nr. 3. Das erfüllt j) und n). Auch der Widerspruch
   zu `SEC-47` und `SEC-52` ist gelöst.
2. **Verrät „wie unbekannte Kennung“ etwas?** Nein, solange die Prüfung an derselben Stelle steht wie die auf Existenz,
   also nach der Berechtigung. Eine solche Kennung kann es im Bestand nicht geben.
3. **Verschleiert es einen Fehler?** Bei Konfiguration und Betreiberübergaben ja (`removedBindingIds`). Dort gehört ein
   eigener Code hin, und das Log nennt das Feld ohne den Wert.
4. **Nachgezogene Codes:** `ALLOWLIST_INVALID`, `PRINCIPAL_LINK_INVALID` und `OIDC_CONFIGURATION_INVALID` (SPEC-480 Nr.
   1 b)) stimmen. Die abgewiesene Allowlist führt kein `allowlistChange`, ihr Ereignis bleibt also schreibbar.
5. **Prüfzeilen:** `SEC-01`, `SEC-36`, `SEC-47` und `SEC-52` stimmen mit dem Text überein. `SEC-01` (c) deckt jetzt die
   entscheidende Handlung ab.
6. **Braucht h) eine Bedrohungs- oder Matrixzeile?** Mit dem kleineren Text nicht: `SEC-01` und `SEC-36` hängen schon an
   THR-001 und THR-006, `LINK` kommt zu `SEC-40` an THR-041. Bliebe h), brauchte sie eine eigene `SEC`-Zeile mit
   einem Fall je Ausgang (2) bis (4) an Objektport, Betreiberübergabe und Aussteller.
7. **Träger:**
   - Sicherheitskontext: `slice-063`, mit F-3 und F-4.
   - `keyId` und `principal` der Freigeberschlüssel: `slice-446`, dessen Zelle Nr. 11 die Übergabe ohnehin ändert.
   - Aussteller des OIDC-Adapters: `slice-511` (`wave-006-adapter`), der den Adapter trägt.
   - `LINK`: der Slice, der die schreibenden Operationen von `PrincipalLinkPort` baut. Er fehlt; der Planner legt ihn in
     `wave-005-iam` an oder weitet `slice-532` aus.
   - Übrige Klasse: ein neuer Slice in `wave-014-nachtraege-am-kern`, erst Festlegung, dann Bau.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Anwendbarkeit auf `3558851e8` | `git apply --check` Exit 0 |
| Doku-Werkzeug auf dem gepatchten Stand | 0 Befunde |
| Decken-Regel | der Patch nennt weder ADR noch Slice noch Welle, auch nicht in der Historie |
| Historienzeile | Verweise allein auf das Lastenheft; Inhalt stimmt mit dem Patch überein |
| Aufrufe ohne gültigen Mandanten | bleiben ohne Ereignis, wie SPEC-300 Nr. 3 d) verlangt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Allgemeine Regel gegen einzelne Verträge · Lesart nicht gekennzeichnet · Zusage ohne
Träger

## Verdikt

**Blockiert durch F-1, allein wegen SPEC-123 h).** Mit dem kleineren Text ist der Patch frei; der Kern in SPEC-382 Nr. 4
ist richtig. F-2 bis F-5 blockieren nicht. Eine weitere volle Lesung ist nicht nötig: Es genügt der Abgleich mit dem
Wortlaut oben.

**Übergabe:** F-1 und F-2 an den Architect; F-3 bis F-5 und die Träger an den Planner. Der Report ersetzt keine
Verifikation.

## Nachtrag: Abgleich der vierten Fassung

**Gegenstand:** `s-issuer-spec-r3.patch` (SHA-256 beginnt mit `0bce3237`) auf `main`, Commit `7d3053aa0`. Kurzer
Abgleich mit dem Wortlaut oben, keine volle Lesung.

**Ergebnis: frei.** F-1 ist behoben: SPEC-123 h) ist entfallen, kein Verweis darauf ist übrig, und der kleinere Text
steht an allen genannten Stellen. F-2 ist als Lesart gekennzeichnet, `SEC-40` ergänzt (F-5, Prüfform). Offen bleiben
F-3, F-4 und der Träger zu F-5 beim Planner.

| Stelle | Urteil |
|---|---|
| SPEC-349 Nr. 3 a), „fehlen dabei `issuer` und `principalId`“ | Richtig und nötig: Beide Felder sind wahlfrei, auch in `AuditPrincipalLink.Change`. Ohne den Satz ließe sich das verlangte Ereignis `REJECTED` nicht schreiben. Der Grund steht im `reasonCode`. |
| `SEC-36`, „nennt weder `keyId` noch `principal` der Liste“ | Richtig: Das folgt aus SPEC-336 Nr. 1, wonach das Ereignis zu einer abgewiesenen Liste kein `allowlistChange` trägt. Der Handelnde aus `changedBy` bleibt davon unberührt. |

Anwendbarkeit: `git apply --check` Exit 0; Doku-Werkzeug auf dem gepatchten Stand: 0 Befunde.
