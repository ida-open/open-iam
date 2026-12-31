# Slice slice-818: Offene Szenarionachweise aus dem E2E-Bericht Trägern zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Der Abgleich endet mit einer prüfbaren Zuordnung der Befunde.

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 c) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f).

**Berührte Spec-Stellen:** `SPEC-054`, `SPEC-088`, `SPEC-089`, `SPEC-280`, `SPEC-283` Nr. 3 und 4,
`SPEC-542` Anm. 10 Nr. 6 a), `SPEC-545`, `ARC-037` und `ARC-040`.

**Verantwortlich:** —

**Autor:** OpenAI Codex (Planner). **Datum:** 2026-12-31.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Planner ordnet die offenen Szenarionachweise aus beiden Befundlisten von slice-816
konkreten Trägern zu und hält fest, welche Befunde nach der Korrektur der Methodenidentifikation
bereits geklärt sind.

**Anlass.** Im [ersten Vergleich](../../../reviews/2026-12-30-slice-816-befunde-erstvergleich.md)
auf `82cbf7f2b` erzeugte `make e2e-report` in beiden Betriebsarten dieselben 410 Befunde.
Die [Liste zum Abschlusslauf](../../../reviews/2026-12-31-slice-816-befunde-abschlusslauf.md)
auf `31455fdb3` enthält alle 410 und zwei weitere Meldungen aus `ProzessfortsetzungDurchstichTest`.
Die Zahlen gelten für diese beiden Prüfstände.

| Befund | Erster Vergleich | Abschlusslauf | Prüfung |
|---|---|---|---|
| `fehlend` | 43 von 63 Anforderungen | 43 von 63 Anforderungen | Funktion und Katalogeintrag nach `SPEC-280` je Anforderung ohne bestandenes Szenario |
| `ohne-szenario` | 361 Meldungen aus 80 Klassen | 363 Meldungen aus 81 Klassen | Ergebnisse, Fallliste und tatsächlich geprüfte Aussagen |
| `nicht-ausgefuehrt` | 6 Methoden | dieselben 6 Methoden | Ergebnis aus [slice-817](slice-817-parametrisierte-methoden-im-e2e-bericht-zuordnen.md) berücksichtigen |
| Gesamt | 410 | 412 | Ausgang je Befund und Liste |

Bei `ohne-szenario` entfallen 346 bzw. 348 Meldungen auf `durchstichTest`, jeweils 14 auf `keycloakTest`
und eine auf `ganzerWegTest`. Die 15 Instanzen der sechs Methoden erscheinen in beiden Listen unter
neun Anzeigenamen. Der Bericht fasst gleiche Anzeigen derselben Klasse zusammen.

Die beiden zusätzlichen Meldungen betreffen die Zählung eines Versuchs nach Schreibkonflikt und die
ausbleibende Vergabe an die weitere Person nach Neustart. Die Fälle tragen im Abschlussbericht jeweils
`PASS` und eine leere Liste `scenarioId`. Der Ausgang ihrer fachlichen Zuordnung ist offen.

**Abgrenzung**

- Die Methodenidentifikation liegt bei slice-817. Die fachliche Zuordnung setzt dessen Ergebnis voraus.
- Dieser Plan ordnet die Nachweise zu. Ergänzungen an Tests und Tags gehören zum jeweiligen Szenario,
  weil nur dessen fachliche Prüfungen eine Katalogkennung tragen können.
- Die Parität der Kompositionen und die Prüfung vor Veröffentlichung bleiben bei
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) und
  [slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md).

## 2. Definition of Done

- [ ] **Abgleich.** Die Tabelle in §3 nennt für jeden Befund beider Listen aus §1 den Ausgang am
      Prüfstand nach §4. Sie erfasst auch die dort hinzugekommenen Szenariolücken. Für jeden behobenen
      Befund nennt sie den Beleg und für jede offene Pflicht einen Träger mit der konkreten Prüfaussage
      im Ziel oder in der DoD. Das gilt auch für beide Fälle aus `ProzessfortsetzungDurchstichTest`.
- [ ] Für den reinen Dokumentenstand ist `make docs-check-host` nach `SPEC-054` grün.
- [ ] `make stempel-check` nennt keine Integrations- oder Generatoreinheit ohne gültigen Stempel.
      Andernfalls läuft `make integration-test` und die erzeugten Stempel werden eingecheckt
      (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 nennt den Lerneintrag, den Ausgang jedes Risikos und den Beleg im Register oder den Grund
      für den Verzicht auf einen Eintrag. Die nächste Wellen-Closure prüft Anker, Folge-Slices und Register.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Beide Befundlisten von slice-816 und Berichtsunterlagen nach §4 | lesen | Verglichene Stände, betroffene Anforderungen und Methoden |
| `spec/specification.md` und E2E-Fälle der Referenzanwendung | lesen | Katalog, erwartetes Ergebnis und tatsächliche Prüfung |
| Dieser Plan, §3 | ergänzen | Tabelle mit Befund, Ausgang, Beleg oder zuständigem Slice |
| `docs/plan/planning/open/` | bei Bedarf ergänzen | Noch ungetragene Pflichten erhalten einen konkreten Plan |

**Vorgehen.** Die Anlagen aus §1 enthalten die unveränderten sortierten Befundlisten. Die Prüfsummen
gelten für die Zeilen innerhalb des jeweiligen Codeblocks einschließlich des letzten Zeilenumbruchs.

| Prüfstand | SHA-256 |
|---|---|
| `82cbf7f2b` | `8549f5cd94d5973effdda56ad1a5f41650746c85809d5ae07657737330fdab1e` |
| `31455fdb3` | `34e96b625841b3dd4ceaedc9c0264f02ed88075a355d36a26d7593397bd3532c` |

Die Zuordnung führt den Ausgang je Liste. Bei identischem Befund und Ausgang genügt eine Zeile
mit beiden Herkunftsständen. Die zwei zusätzlichen Befunde erhalten jeweils eine eigene Zeile.
Jeder weitere Bericht gehört zur Fallliste und zu den Ergebnissen desselben Stands.

| Gegenstand | Prüfung der Zuordnung | Gegenprobe im Review |
|---|---|---|
| Befundlisten | Jede der beiden Listen und den Bericht nach §4 einzeln gegen die Zuordnung in beiden Richtungen prüfen. Aufgeteilte und weggefallene Einträge erläutern | Gleiche Gesamtzahl bei ausgetauschtem Befund oder eine der zusätzlichen Meldungen fehlt |
| Fehlendes Szenario | Anforderung und Komposition gegen Katalog, Matrix und Szenarioziel des Trägers lesen | Der genannte Slice belegt nur eine andere Komposition |
| Fall ohne Szenariokennung | Fall, Methode und Orakel lesen. Bei einer technischen Teilprüfung den noch offenen Nachweis benennen | Eine Teilprüfung gilt allein als vollständiges Szenario |
| Träger | Die Zuständigkeit am Wortlaut des Zielplans prüfen und einen fehlenden Träger anlegen | Eine Wellenkennung ohne Übernahme des Falls bleibt stehen |

Beispielsweise benennt die [Verifikation zu slice-809](../../../reviews/2026-12-27-slice-809-verifikation.md)
für die Provisionierung [slice-710](slice-710-policy-und-provisionierung-im-e2e-belegen.md) und für
Teile von SEC-13 [slice-766](slice-766-angriffe-auf-audit-kette-und-berechtigungsabfragen-belegen.md).
Die jeweilige DoD entscheidet, welche Teilfälle sie tatsächlich abdeckt.

## 4. Trigger

**Start** (`next` → `in-progress`). Beide Befundlisten aus §1 liegen mit den Prüfsummen aus §3 vor.
Für einen Stand mit der Korrektur aus slice-817 gibt es einen am Bestand erzeugten Bericht
einschließlich Fallliste, Laufnachweisen und Ergebnissen desselben sauberen Commits. Gab es in
slice-817 keinen E2E-Auslöser, liefert der nächste reguläre Lauf mit der Korrektur diesen Eingang.
Die gestellten Läufe des Selbsttests liefern keine Befundliste des Bestands.

- `in-progress` → `next`, wenn die Zuordnung mehrere unabhängig zu prüfende Teilbestände erfordert.
- `in-progress` → `open`, wenn die Zuordnung eine ausstehende Entscheidung zum Szenariokatalog erfordert.

## 5. Closure-Trigger

Die Tabelle deckt die verglichenen Listen in beiden Richtungen. Review und Verifikation bestätigen die
Belege und den Wortlaut der übernehmenden Aufträge. §7 nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Befund kann mehrere Methoden betreffen. Beim Abgleich die Methoden aus der Fallliste einzeln verfolgen.
- Ein Träger kann lediglich eine Vorbedingung oder einen Teilfall liefern. Die Prüfung umfasst den
  noch fehlenden Teil der Aussage und den dafür zuständigen Slice.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Sub-Area.** Die Zuordnung betrifft die Planungsdateien unter `docs/plan/planning/`, die dort
festgelegten Zuständigkeiten und die gegen den Bericht prüfbaren Zieltexte.

**Register.** Auf dem Stand der [Sichtung](../observations/README.md) vor der Closure von slice-816 liegt
zu `BEO-ALL/traeger-macht-die-stelle-nicht-zuletzt-fertig` und
`BEO-ALL/soll-menge-groeber-als-ihre-festlegung` je ein Beleg vor. §3 und §6 greifen beide auf.

Alle berührten Sub-Areas GF nach den [Konventionen](../../../../harness/conventions.md).
