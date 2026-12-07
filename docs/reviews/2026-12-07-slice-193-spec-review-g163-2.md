# Review-Report: slice-193, Spezifikation G-163-2 — 2026-12-07

**Review-Art:** Spec. Begrenzte Prüfung der Ausfallgrenzen.

**Gegenstand:** `slice-193`, Teilentscheidung G-163-2, Stand `5f8c70b0a46959fa5ed038c9b1a40793a065c909`.
Basis `cb759f22`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

**Eingangs-Kontext**

- `slice-193` §1, `slice-192` §3, Option C, und `slice-215` §1 und §4.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 1 und 8.
- [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 b) und 2.
- [SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 6 und 10.
- [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 2.
- [SPEC-387](../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 7 und 11 h).
- [SPEC-087](../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery) und
  [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Testkit-Regel entscheidet den gewöhnlichen Ausfall. Der Starttrigger von `slice-215` verlangt zusätzlich ein auf `main` belegtes Verdikt je Port und nennt „alle Driven Ports“. Gemischte Fälle wie die unerreichbare Schlüsselverwahrung zusammen mit einem fachlich fremden Schlüssel lassen weiter unterschiedliche Einengungen zu. Eine globale Änderung des gemeinsamen Helfers würde auch fachliche Abweisungen und beabsichtigte Transaktionsfehler treffen. | `slice-215` §1 und §4, `slice-193` §1, `SPEC-087` | `slice-215` §4 · „einschließlich des Verdikts je Port“ | Ja, am veröffentlichten Entscheid und am Abgleich gegen die konkret vom Plan erfassten Aufrufe. | Teilentscheidung deckt Starttrigger nicht ab |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lesesicht, Policy und Transaktion | Ein gewöhnlicher Ausfall beim Anlegen oder Lesen der Sicht fällt zusammen mit der Policy-Ausnahme in `FAILED/POLICY_UNAVAILABLE`. Das ist an nicht lesbarer Datenhaltung in `SPEC-385` gebunden. Ein tatsächlicher Fehler der umschließenden Transaktion folgt auch innerhalb von `work` den Regeln für Konflikt, Ausfall oder unbekannten Commit-Ausgang. `ScopeViolation` bleibt ein Programmfehler vor Datenzugriff. |
| Abfrage und Laufzeitabbruch | `SPEC-387` Nr. 11 h) bildet `FAILED` auf das dort definierte fachliche Ergebnis ab. Das macht einen `TransactionFailed` oder einen unverändert weitergereichten Laufzeitfehler nicht zum Policy-Entscheid. `SPEC-087` beschränkt `ERROR` auf den Adapteraufruf im Fall für einen gewöhnlichen Ausfall. Testaussagen bleiben `FAIL`, ausdrücklich geprüfte Weitergabe oder Transaktionssemantik behält ihr Orakel. Das entspricht Option C ohne Änderung des globalen Runners. |
| Katalog für den Einstieg in `slice-215` | Für `ERROR` bei gewöhnlichem Ausfall sind konkret zu erfassen: `LKP-CT-03` (`readableKeyIds` und `mac` bei unerreichbarer Verwahrung), `DLA-CT-02` und `DMA-CT-03` (je Schreibfehler in `append` und nicht lesbares `list`), `AKP-CT-03` (`keys` und `sign` je Mandant und Installation), `PKP-CT-03` (`keys`), `SPV-CT-03` (`resolve` bei nicht erreichbarer Verwahrung) und `PRC-CT-06` (`wake` und `cancel` bei nicht erreichbarer Engine). Fremde oder unbekannte Schlüssel und unbekannte Secret-Referenzen sind fachliche Zweige und der Ausfallregel nicht unterstellt. |
| Getrennte Folgearbeit | Die vorgesehene Policy-Gegenprobe muss den benötigten Lesezugriff in der Sicht tatsächlich ausführen. Die Fixture darf einen echten Transaktionsfehler oder `ScopeViolation` nicht als gewöhnlichen Policy-Ausfall akzeptieren. Schlüssel ohne Bestand und die Felder von `DENY` bleiben außerhalb dieser Teilprüfung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Teilentscheidung deckt Starttrigger nicht ab.

## Verdikt

**Merge-blockierend für die Spezifikation:** nein. Die Regeln gelten für die belegten Policy- und Ausfallgrenzen.

**Start von `slice-215`:** offen. Der veröffentlichte Entscheid braucht die Zuordnung der konkreten Aufrufe.
Der Plantrigger kann dafür auf die in §1 erfassten Ausfallstellen präzisiert werden. Fordert er weiter ein Verdikt
auch für fachliche Abweisungszweige oder alle Driven Ports, braucht er dazu eine ausdrückliche Entscheidung.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
