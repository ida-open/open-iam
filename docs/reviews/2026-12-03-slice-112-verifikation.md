# Verifikations-Report: slice-112 — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — gegen Plan, DoD, Spec und Entscheidungen. Der Code-Review ist
[`2026-12-03-slice-112.md`](2026-12-03-slice-112.md).

**Vorbehalt:** gleiche Maschine (open-iam-w1), anderer Kontext. Der Verifier hat weder den Diff noch den Plan
geschrieben. Die Zeilen der Befehle-Tabelle in Plan §3 sind Aussage des Implementers und nicht übernommen; alle vier
Läufe sind unten selbst gefahren.

**Verifizierter Stand:** `origin/main` = `44e566e1`, eigener Arbeitsbaum (detached), davor sauber. Er enthält alle
Commits des Slice: `26e73063` (KDoc), `40d54091` (Spec, Nachzug zu F-1), `98ed4110`/`7ea68b40` (Stempel), `927e223f`
(Plan), `b39819a2` (Review). Er enthält zugleich Kotlin-Änderungen anderer Slices (`Revocations.kt` u. a.); die Läufe
decken den ganzen Stand.

**Gegenstand:** `slice-112` (`docs/plan/planning/in-progress/`),
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

---

## 1. Belege der Läufe (selbst gefahren)

Docker vor jedem Lauf ohne Container (`docker ps -q` = 0); keine fremden Container berührt.

| Befehl | Exit | Dauer | Anmerkung |
|---|---|---|---|
| `make gates` | 0 | 1 min 8 s | `solid-check`: 7 Befunde, 0 FAIL (`AUS-001` bis `AUS-007`); `stempel-check`: „Selbstprobe und Stempel gueltig“; Arbeitsbaum danach unverändert (keine neuen Stempel) |
| `make durchstich` | 0 | 26 s | `BUILD SUCCESSFUL` |
| `make durchstich-keycloak` | 0 | 58 s | `BUILD SUCCESSFUL` |
| `make durchstich-ganzer-weg` | 0 | 39 s | `BUILD SUCCESSFUL` |

Die drei Durchstiche sind nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und dem Verifier-Typ Pflicht:
`Rules.kt` liegt außerhalb von
`docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und ist keine Markdown-Datei; eine Ausnahme „nur Kommentare“
nennen beide Texte nicht. Die Pflicht ist erfüllt.

## 2. DoD Zeile für Zeile

| DoD-Zeile | Urteil | Beleg |
|---|---|---|
| (1) KDoc der Kodierung: Wortlaut und Verweis; Diff nur Kommentare | **bestätigt** | `PackageSignature` nennt „Base64 mit Auffüllzeichen nach RFC 4648 Abschnitt 4 … kanonisch: der Wert gleicht dem erneut kodierten dekodierten Wert (SPEC-463 Nr. 6 c))“; `AllowlistEntry` dasselbe mit `SPEC-336 Nr. 1, SPEC-463 Nr. 6 c)`. Diff `26e73063~1..44e566e1` in `blf`: eine Datei, 10 Zeilen hinzu, 3 weg; Filter auf Zeilen außerhalb von `/** … */` leer. |
| `make gates` grün | **bestätigt** | Exit 0, §1 |
| drei Durchstiche je Exit 0 auf dem verifizierten Stand | **bestätigt** | Exit 0 je Lauf, §1 |
| Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review | **bestätigt, mit V-2** | Report liegt (`b39819a2`), Reviewer-Kontext ≠ Implementer; sein Verdikt „merge-blockierend: ja“ ist nirgends als aufgelöst festgehalten |
| Closure-Notiz mit Steering-Loop-Lerneintrag | **offen (erwartungsgemäß)** | §7 des Plans trägt „offen bis zur Closure“; die Closure steht nach dieser Verifikation aus. Kein Befund. |
| Jedes Risiko aus §6 trägt einen Ausgang | **offen (erwartungsgemäß)** | beide Risiken „bei Closure“. Risiko 1 (mehr als Kommentare im Diff) ist durch §2 (1) und Review Prüfpunkt 1 sowie diese Verifikation „nicht eingetreten“; Eintrag setzt die Closure. |

## 3. Review F-1: KDoc und Spec stimmen überein

- F-1 (MEDIUM): Die KDoc von `signature` zeigte auf `SPEC-463` Nr. 6 c), das die Kanonik nur implizit durch „Base64
  mit Auffüllzeichen“ trug. Behoben durch `40d54091`: `SPEC-463` Nr. 6 c) sagt jetzt „Beide sind kanonisch kodiert:
  Der Wert gleicht dem erneut kodierten dekodierten Wert. Eine `signature` in anderer Form ist eine ungültige
  Unterschrift; für `publicKey` gilt SPEC-336 Nr. 1“; `SPEC-336` Nr. 1 trägt die Regel für `publicKey` (Wortlaut
  „kanonischer Form … der Wert gleicht dem erneut kodierten dekodierten Wert“).
- Gegen den Code: `PackageApprovals.decode` dekodiert mit `Base64.getDecoder()` und verlangt
  `getEncoder().encodeToString(bytes) == base64`; sonst `IllegalArgumentException`, in `verify` als ungültige
  Unterschrift gefangen (Review Prüfpunkt 2, hier gegengelesen).
- Ergebnis: KDoc ↔ `SPEC-463` Nr. 6 c) / `SPEC-336` Nr. 1 ↔ Code **stimmen überein**. Die Spec-Historie trägt die
  Zeile; weder Spec noch Historie nennen ADR oder Slice (Decken-Regel gewahrt).
- F-2 (INFO, Zeiger auf Spec-Verhalten `ALLOWLIST_INVALID` ohne Code): unverändert, gewollt und im Plan benannt.
- Rückführungs-Trigger Plan §4 („Aussage, die weder `SPEC-463` noch `SPEC-336` trägt — Spec-Lücke, eigener Slice
  zuerst“): **eingetreten** (das war F-1), faktisch aufgelöst durch `40d54091` im selben Slice statt über `open`. Der
  Plan hält weder den Eintritt noch diese Abweichung fest, siehe V-1.

## 4. Entscheidungs-Konformität

| ADR | Urteil | Beleg |
|---|---|---|
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) (gepinnte Werkzeuge) | konform | Kein Pin, kein Inventar, keine Build-Konfiguration, kein Compose im Diff; `make gates` (inkl. `environment-check`, `build-tools-verify`, `compose-pin-check`) grün. |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel) | konform | `make gates` auf dem Stand schreibt nichts nach `stempel/` (Arbeitsbaum danach sauber), `stempel-check` grün; die Stempel-Commits `98ed4110`/`7ea68b40` ändern laut Review nur `hash`. Von-Hand-Stempel mit passendem Hash bleibt prinzipiell Sache der Stichprobe von `make test` (AGENTS.md §3.8), kein Hinweis darauf. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | konform | drei Durchstiche Exit 0, §1 |
| AGENTS.md §3.2 / §3.6 | konform | Kein `@Suppress`, `ausnahmen.txt` und `.a-check.yml` unverändert |
| AGENTS.md §3.7 | konform nach `40d54091` | Rang-Zeiger der KDoc tragen die Aussage |

## 5. Plan-vs-Code-Diff

| Plan §3 | Stand |
|---|---|
| `Rules.kt` update, nur KDoc | geliefert, nur Kommentare |
| Review-Report neu | geliefert |
| (nicht im Plan) `spec/specification.md` `SPEC-463` Nr. 6 c) + Historie | geliefert durch `40d54091`; Plan nennt es nicht, §1 schließt „Spezifikation und Lastenheft“ aus, die Kopfzeile „Berührte Spec-Stellen“ sagt „nur gelesen, nicht geändert“ |
| (nicht im Plan) Stempel-Commits | zwei statt „eigener Commit“, ohne Wirkung |

Schärfere Abweichung zwischen Plan und Stand: allein der Spec-Nachzug (V-1). Sonst Plan = Code.

## Findings

| ID | Kategorie | Befund | Pfad | Klasse |
|---|---|---|---|---|
| V-1 | MEDIUM | Der Plan ist gegen den Stand veraltet. Kopfzeile „Berührte Spec-Stellen: … nur gelesen, nicht geändert“ stimmt nicht mehr (`SPEC-463` Nr. 6 c) wurde geändert); §1 „Spezifikation … sagen die Form schon“ stimmt für `signature` nicht (das war F-1); §3 „Kopf gegen Diff“ behauptet, die Aussage stehe in beiden Spec-Stellen, ohne F-1 und den Nachzug; §4 Rückführungs-Trigger ist eingetreten, aber weder als eingetreten noch als im Slice aufgelöst festgehalten (statt `open` plus eigener Spec-Slice). Eine Plan-Aussage, die der Stand widerlegt, ist an der DoD/Plan-Seite zu führen, nicht am Code. | `docs/plan/planning/in-progress/slice-112-…md` (Kopf, §1, §3, §4) | Plan trägt den Stand nicht |
| V-2 | LOW | Der Review-Report trägt weiter „Merge-blockierend: ja“ (F-1); `40d54091` (Spec-Nachzug) wurde nicht gegengelesen oder im Report als behoben vermerkt. Der Nachzug ist klein und hier gegen Code und `SPEC-336` Nr. 1 geprüft (§3), gelesen wurde er aber von keiner Review-Rolle. Die Closure-Notiz nimmt den Ausgang von F-1 mit auf. | `docs/reviews/2026-12-03-slice-112.md` | Verdikt ohne Ausgang |
| V-3 | INFO | Die letzte KDoc-Zeile von `AllowlistEntry` hat 132 Zeichen (übrige ≤ 120). Kein Gate, keine Konvention greift auf Kotlin; `make gates` grün. Wie im Review: kein Befund mit Anker. | `Rules.kt:39` | — |
| V-4 | INFO | Verifizierter Stand enthält Kotlin-Änderungen anderer Slices; Läufe belegen den Gesamtstand, nicht den isolierten Slice-Diff. Der Slice-Diff ist getrennt als Kommentar-only belegt (§2). | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `Rules.kt` Nicht-Kommentar-Zeilen im Slice-Diff | geprüft, keine |
| `PackageApprovals.decode` gegen KDoc und Spec | geprüft, ohne Befund |
| `SPEC-463` Nr. 6 c) / `SPEC-336` Nr. 1 / Spec-Historie | geprüft; keine ADR-/Slice-Nennung, ohne Befund |
| `stempel/` nach `make gates` | unverändert, ohne Befund |
| Pins, Compose, Inventare, `ausnahmen.txt`, `.a-check.yml` | im Diff nicht berührt, ohne Befund |
| Suppression | keine, ohne Befund |
| Durchstiche (drei) | Exit 0, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 2 |

## Verdikt

**DoD:** alle prüfbaren Zeilen erfüllt (Punkt 1, `make gates`, drei Durchstiche, Review); Closure-Notiz und
§6-Ausgänge stehen planmäßig bei der Closure aus.

**Übergabe an den Planner:** V-1 — Plan nachführen (Kopfzeile „Berührte Spec-Stellen“, §1, §3 „Kopf gegen Diff“, §4
Trigger-Eintritt und Auflösung durch `40d54091`) vor der Closure; V-2 — F-1-Ausgang in die Closure-Notiz, gegebenenfalls
Nachlese von `40d54091` durch den Reviewer. Kein HIGH; kein Code-Befund. Der Report ersetzt keine Closure.
