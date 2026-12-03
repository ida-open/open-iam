# Slice slice-112: KDoc der Kodierung von publicKey und signature

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).
Herkunft: Verifikation und Closure von [slice-110](../done/slice-110-kanonische-base64-form-im-freigabenachweis.md).

**Berührte Spec-Stellen:** `SPEC-463` Nr. 6 c) · `SPEC-336` Nr. 1 — beide nur gelesen, nicht geändert.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-112.

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die KDoc der beiden Felder nennt die Kodierung, die die Spezifikation verlangt. `AllowlistEntry.publicKey`
(„DER `SubjectPublicKeyInfo` in Base64“) und `signature` von `PackageSignature` (`signature` Base64) stehen in
`blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Rules.kt`; Verifikation und Closure von `slice-110`
nennen die zweite Stelle `SignatureApproval`, im Code heißt der Typ `PackageSignature`. Verlangt ist die kanonische
Form: Base64 mit Auffüllzeichen nach RFC 4648 Abschnitt 4; der Wert gleicht dem erneut kodierten dekodierten Wert
(`SPEC-463` Nr. 6 c), `SPEC-336` Nr. 1). Ohne den Wortlaut liest ein Aufrufer des Ports „Base64“ als jede Form, die ein
Dekoder annimmt, und baut Einträge, die `slice-110` abweist.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Verhalten** — die Prüfung der kanonischen Form liegt in `PackageApprovals.decode` (`blf-catalog`) seit `slice-110`;
  dieser Slice ändert allein Kommentare (KDoc), keine Zeile Code.
- **Spezifikation und Lastenheft** — beide sagen die Form schon; der Slice zieht den Kommentar nach, nicht die Quelle.
- **Nutzerdoku (V-3 der Verifikation)** — `docs/user/autorisierung-einrichten.md` ist ein Markdown-Text und gehört in
  einen Doku-Slice; hier steht allein die KDoc.
- **Mutationsbeleg** — entfällt: Der Slice liefert weder einen Wächter noch Verhalten, es gibt nichts zu mutieren.
- **Weitere KDoc in `blf-api`** — andere Felder tragen keine Kodierungsaussage, die gegen die Spezifikation steht.

## 2. Definition of Done

Ein Liefer-Punkt:

- [ ] **(1) KDoc der Kodierung:** Die KDoc von `AllowlistEntry.publicKey` und von `PackageSignature.signature` nennt
      „Base64 mit Auffüllzeichen nach RFC 4648 Abschnitt 4, kanonisch: der Wert gleicht dem erneut kodierten
      dekodierten Wert“ und verweist auf `SPEC-463` Nr. 6 c) bzw. `SPEC-336` Nr. 1. Der Diff ändert nur Kommentare.
- [ ] `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation. Die Pflicht ist ausgelöst:
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und der
      Verifier-Typ („In diesem Repo“) nehmen allein Dateien unter `docs/`, `spec/`, `stempel/`, `.claude/`,
      `.harness/` und Markdown-Dateien aus; `Rules.kt` ist keine davon, und eine Ausnahme für „nur
      Kommentare“ nennen beide Texte nicht.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Rules.kt` | update | Punkt 1: nur KDoc |
| `docs/reviews/<datum>-slice-112-….md` | neu | Review-Report |

Test: kein neuer. Der engste Sensor ist `make solid-check`, dann `make gates`; die drei Durchstiche laufen an der
Closure.

**Stand (Implementer):** Punkt 1 umgesetzt; DoD-Kästchen setzt die Closure.

| Befehl | Exit | Dauer |
|---|---|---|
| `make gates` | 0 | 2 min 48 s |
| `make durchstich` | 0 | 22 s |
| `make durchstich-keycloak` | 0 | 64 s |
| `make durchstich-ganzer-weg` | 0 | 42 s |

Docker war vor und nach den Läufen ohne Container. `make solid-check`: 7 Befunde, 0 FAIL, alle durch bestehende
Ausnahmen gedeckt, keine neue. `make gates` schrieb die Stempel unter `stempel/` neu (eigener Commit).

**Kopf gegen Diff:** Der Diff in `Rules.kt` ändert allein KDoc-Zeilen (`PackageSignature`, `AllowlistEntry`); die
Aussage der KDoc (Base64 mit Auffüllzeichen nach RFC 4648 Abschnitt 4, Standard-Alphabet, ohne Zeilenumbrüche,
kanonisch) steht in `SPEC-463` Nr. 6 c) und `SPEC-336` Nr. 1; die Prüfung, die sie beschreibt, ist `decode` und
`verify` in `PackageApprovals`: Eine nicht kanonische Form gilt dort als ungültige Unterschrift. Dass die
Übernahme der Allowlist `ALLOWLIST_INVALID` meldet (`SPEC-336` Nr. 1), nennt die KDoc nicht — im Code liegt dafür
keine Prüfung.

**Gelesen wurden:** dieser Plan, `AGENTS.md`, `harness/README.md`, `harness/conventions.md`,
`.claude/commands/implement-slice.md`,
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3,
`SPEC-463` Nr. 6 c), `SPEC-336` Nr. 1, `Rules.kt`, `PackageApprovals.kt`.

**Gegenprobe:** keine Mutation (§1); ein Wächter fehlt, weil der Diff nur Kommentare ändert.

## 4. Trigger

**Start** (`next` → `in-progress`): frei.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Die KDoc braucht eine Aussage, die weder `SPEC-463` noch `SPEC-336` trägt — das
  wäre eine Spec-Lücke und ein eigener Slice zuerst.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Diff berührt mehr als Kommentare (Code, Signatur, Import) — **Ausgang:** bei Closure; der Review liest den Diff
  auf Nicht-Kommentar-Zeilen, eine solche Zeile ist ein Befund.
- Die Durchstiche brauchen Docker und beim ersten Lauf Netz — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer für `Rules.kt` oder die Kodierung
von `publicKey` und `signature`.

Alle berührten Sub-Areas GF.
