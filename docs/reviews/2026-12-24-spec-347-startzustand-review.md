# Review-Report: SPEC-347 — Startzustand wieder öffnen, Abweisungen und Ende — 2026-12-24

**Review-Art:** Spezifikation — ein Patch gegen Lastenheft und übrige Spezifikation.

**Gegenstand:** `s-347-folge-r1.patch` (SHA-256 beginnt mit `2273496f`) auf `main`, Commit `a50212474`
(SPEC-123 e), SPEC-347 Nr. 2, SPEC-349 Nr. 3 b), Tabelle der Fehlercodes).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) und n)
- SPEC-123, 268, 300 Nr. 3, 346, 347, 349, 364 Nr. 5, 442, 446 Nr. 3 c), `SEC-40`, `GOV-E2E-018`
- Code: `Audit.kt`, `AuditIdentityChanges.kt` (`checkPrincipalOpening`); Begründung des Architects

**Nicht gefahren.** Kein Test und keine Datenbank. `PrincipalBootstrapPort` ist noch nicht umgesetzt; die Rechnung am
Rand der 24 Stunden ist eine Herleitung, kein Lauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | **Zwei Stellen sagen Verschiedenes zum Lastenheft.** SPEC-123 e) reiht die abgewiesene Öffnung unter „wo das Lastenheft es verlangt“ ein. SPEC-347 Nr. 2 e) sagt, das Lastenheft nenne Abweisungen nicht. Die zweite Aussage stimmt. | [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h) | SPEC-123 e) · „Öffnung des Startzustands (SPEC-349 Nr. 3)“ | nein — Lesart am Text | Lesart nicht gekennzeichnet |
| F-2 | LOW | **Der Katalog prüft das Ereignis nur allgemein.** `GOV-E2E-018` erwartet bei unzulässigen Aufrufen allein den Code, `SEC-40` allein „Versuche auditiert“. Die ungültige `openingId` und das Ereignis ohne `principalOpening` nennt keiner. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) | `GOV-E2E-018` · „die unzulässigen Aufrufe“ | nein — Lesart am Katalog | Zusage ohne Fall im Katalog |

F-2 blockiert nicht: `SEC-40` verlangt die Erfassung schon, und der Plan von `slice-749` bekommt die Zellen O3 bis O6
und O8.

## Wortlaut

**F-1, SPEC-123 e):** „und der Öffnung des Startzustands“ an der eingefügten Stelle streichen; vor „; übrige Ablehnungen
protokolliert das Log“ einfügen:

> ; ebenso, als Lesart der Spezifikation, die der Öffnung des Startzustands (SPEC-347 Nr. 2 e))

**F-2, `GOV-E2E-018`:** im Aufbau nach „mit derselben `openingId` und anderem Ende,“ einfügen: „mit einer `openingId`
ohne die Form eines Bezeichners,“. In der Erwartung nach „ohne Wirkung“ einfügen:

> , je Aufruf mit `PRINCIPAL_OPENING_INVALID` ein Ereignis `REJECTED` mit diesem `reasonCode`, bei der ungültigen
> `openingId` ohne `principalOpening` und ohne ihren Wert, für die anderen beiden Codes keines

## Antworten auf die gestellten Fragen

| Frage | Antwort |
|---|---|
| Lesart zu [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h) | Trägt. Das Lastenheft verlangt die Erfassung von Öffnung samt Ende und Schließen; zu Abweisungen schweigt es. Mehr zu erfassen widerspricht dem nicht, und die Lesart ist gekennzeichnet. |
| Rand der 24 Stunden | Gewahrt. Maßgeblich ist das gespeicherte Ende, denn allein bis dahin wirkt die Öffnung (Nr. 4). Kürzen verschiebt es nur nach vorn. `now` + 24 h + 900 ns wird bei `now` auf ganzer Mikrosekunde zu `now` + 24 h und ist damit „höchstens 24 Stunden“. Trägt `now` selbst Nanosekunden, gilt dasselbe: Ein gekürztes `until` bis `now` + 24 h liegt auch höchstens 24 h nach dem gekürzten `openedAt`. |
| SPEC-300 Nr. 3 d) | Kein Widerspruch: `TENANT_UNKNOWN` und `TENANT_SUSPENDED` bleiben ohne Ereignis. Weil der Mandant zuerst geprüft wird, gibt es für jede erfasste Abweisung eine Kette. |
| SPEC-349 Nr. 3 b) | Kein Widerspruch: Der Satz „eine abgewiesene Öffnung trägt `REJECTED`“ stand schon da und ist jetzt ausgeführt. |
| SPEC-364 Nr. 5 | Gleiche Regel mit gleichem Bezug auf SPEC-446 Nr. 3 c). |
| SPEC-123 | Bis auf F-1 vereinbar. Die ungültige Kennung bleibt aus dem Ereignis, wie f) es verlangt; das Feld ist im Code optional, und seine Prüfung läuft nur, wenn es gesetzt ist. Der Jahresbereich entspricht dem für `DATETIME`. |
| Abweisung nicht erfassbar | `PERSISTENCE_UNAVAILABLE` nach SPEC-442 Nr. 3, ohne Wirkung. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Anwendbarkeit auf `a50212474` | `git apply --check` Exit 0 |
| Doku-Werkzeug auf dem gepatchten Stand | 0 Befunde |
| Decken-Regel | weder ADR noch Slice noch Welle, auch nicht in der Historie |
| Gemeinsamer Einbau | `s-347-folge-nach-issuer.patch` passt nach `s-issuer-folge-r1.patch` (`git apply --check` Exit 0) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Lesart nicht gekennzeichnet · Zusage ohne Fall im Katalog

## Verdikt

**Frei, nicht blockierend.** F-1 und F-2 sollten vor dem Einbau in denselben Patch; der Wortlaut steht oben,
eine weitere
Lesung ist dafür nicht nötig.

**Übergabe:** F-1 und F-2 an den Architect. Der Report ersetzt keine Verifikation.
