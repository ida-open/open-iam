# ADR-0220: Der Rückruf zu einer Abweichung darf eigene Datensätze des Moduls schreiben

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md), allein in Nr. 4 der Entscheidung die Sätze
„Rückrufe der Bibliothek lesen eigene Datensätze ohne Sperre. Die einzige Ausnahme ist ein eigener `OrderStore`; er muss
bei der Erstübernahme schreiben.“ Alles Übrige gilt fort, soweit
[ADR-0215](0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) es nicht abgelöst hat.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md) — bleibt; legt die Antworten auf eine Abweichung fest

**Schärft:** [SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 7 b) und d),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PRV-CT-210`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Findet die Bibliothek eine Abweichung im Ziel, fragt sie die Fachdomäne über `DriftHandler.decide` und führt deren
Antwort aus. Der Rückruf erhält die Transaktion der Vorlage. Schreiben darf er darin nicht.

Eine Fachdomäne, die zu jeder Abweichung einen Befund mit ihrer Antwort führt, muss ihn deshalb danach in einer eigenen
Transaktion schreiben. Endet der Prozess dazwischen, wirkt die Antwort, und der Befund fehlt. Nach `RESTORE` ist die
Abweichung behoben, sie wird nicht erneut vorgelegt, und der Befund fehlt dauerhaft.

Daneben widersprechen sich zwei Sätze: Rückrufe lesen „ohne Sperre“, `RestoreHold.state` aber mit geteilter Sperre.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) überlässt die Entscheidung
über Abweichungen der Fachdomäne. Wie sie ihren Befund festhält, sagt es nicht.

**Bedrohung:** Ein Befund behauptet eine Antwort, die nicht gilt, oder eine ausgeführte Rückführung hat keinen Beleg bei
der Fachdomäne.

## Entscheidung

Wir wählen: **`DriftHandler.decide` darf in der übergebenen Transaktion eigene Datensätze lesen und schreiben. Befund,
Antwort und die Aufträge daraus entstehen gemeinsam oder gar nicht.**

1. **Reihenfolge:** Die Ressource ist schon gesperrt. Eigene Datensätze folgen danach, aufsteigend nach Tabelle und
   Schlüssel. Das ist dieselbe Ausnahme von der Sperrreihenfolge wie bei `OrderStore`.
2. **Konflikt:** Ein Deadlock ist `CONFLICT`. Die Bibliothek wiederholt die Transaktion samt Rückfrage, auch wenn
   `decide` den Fehler abgefangen hat.
3. **Fehler:** Wirft `decide` etwas anderes oder kehrt es nach einer Verletzung zurück, die die Transaktion abgebrochen
   hat, gilt `REPORT_ONLY`, und nichts, was es geschrieben hat, besteht. Erschöpfte Wiederholungen und ein Ausfall der
   Datenhaltung sind keine Antwort; die Abweichung wird erneut vorgelegt.
4. **Verboten** bleiben im Rückruf `execute`, `DesiredStateRecorder.record` und der Aufruf eines anderen Systems.
5. **Übrige Rückrufe** lesen allein. Ohne Sperre lesen alle außer `RestoreHold.state`.

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Prozess endet nach `decide`, vor dem Commit | weder Befund noch Antwort noch Auftrag; erneute Vorlage | `PRV-CT-210` |
| `decide` schreibt und wirft danach | kein Befund, `REPORT_ONLY`, auditiert | `PRV-CT-210` |
| Gleichzeitiges `execute` hält den Datensatz und wartet auf die Ressource | eine Seite wiederholt, genau ein Befund | `PRV-CT-210` |
| Wiederholungen erschöpft | keine Antwort, kein Befund, erneute Vorlage | `PRV-CT-210` |
| `decide` fängt eine Schlüsselverletzung ab und kehrt zurück | Transaktion abgebrochen: `REPORT_ONLY`, nichts aus `decide` besteht | `PRV-CT-210` |
| Ausgang des Commits unbekannt, er war gelungen | erneute Vorlage möglich; das Modul erkennt seinen Befund an `resourceId`, `desiredVersion` und dem Inhalt von `Drift`. Diese Angaben unterscheiden eine Wiederholung nicht sicher von einer neuen, gleichen Abweichung; ein doppelter Befund ist unschädlich, und `decide` antwortet jedes Mal nach dem aktuellen Stand | `PRV-CT-210` |

## Zur Annahme durch den Operator

Weicht das Ziel ab, fragt die Bibliothek die Fachdomäne, was geschehen soll. Darf die Fachdomäne ihren eigenen Vermerk
im selben Schritt speichern, in dem ihre Antwort gilt?

- **Ja (Empfehlung):** Dann gibt es nie eine Antwort ohne Vermerk. Preis: Bei gleichzeitigen Änderungen wird der Schritt
  wiederholt, und bei dauerndem Konflikt kommt die Frage später noch einmal.
- **Nein:** Die Fachdomäne speichert ihren Vermerk danach. Endet der Prozess dazwischen, wirkt die Antwort, und der
  Vermerk fehlt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Lesen, Befund danach in eigener Transaktion | Keine Ausnahme, kein Deadlock durch den Rückruf | Nach einem Abbruch fehlt der Befund, bei `RESTORE` dauerhaft |
| B — Fachdomäne leitet den Befund aus dem Audit ab | Nichts zu bauen | Das Audit nennt weder Mitglieder noch Felder der Abweichung |
| C — Zweiter Rückruf nach dem Commit | Reihenfolge bleibt | Hat dieselbe Lücke, wenn der Prozess dazwischen endet |
| **D — Schreiben in der Transaktion der Vorlage (gewählt)** | Befund und Antwort in einem Commit; Muster von `OrderStore` | Deadlock mit einem gleichzeitigen `execute` möglich |

## Konsequenzen

- Positiv: Zu jeder wirksamen Antwort besteht der Befund, den `decide` geschrieben hat.
- Negativ, akzeptiert: Ein langsames `decide` hält die Ressource länger gesperrt, auch für einen Entzug. Das gilt schon
  heute beim Lesen.
- Negativ, akzeptiert: Der Befund nennt die Antwort, nicht ihre Wirkung.
- Negativ, akzeptiert: Bei dauerndem Konflikt bleibt die Abweichung bis zur nächsten Vorlage unbeantwortet, nach einem
  schon verifizierten Auftrag bis zur nächsten Bestandsaufnahme.
- Folgepflicht: `PRV-CT-210` läuft auch an PostgreSQL, weil das Double keine echte Verklemmung zeigt.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Antwort wird vor der Transaktion des Befunds festgeschrieben | `PRV-CT-210`, Abbruch vor dem Commit | `make contract-test` |
| Nach einem Wurf bleibt der Datensatz bestehen | `PRV-CT-210`, Wurf nach dem Schreiben | `make contract-test` |
| Abgefangener `CONFLICT` gilt als Antwort | `PRV-CT-210`, abgefangen | `make contract-test` |
| Abgefangene Verletzung gilt als Antwort | `PRV-CT-210`, abgefangene Verletzung | `make contract-test` |
| Erschöpfte Wiederholungen gelten als `REPORT_ONLY` | `PRV-CT-210`, Deadlock | `make contract-test` |
| `RestoreHold.state` liest ohne Sperre | `PRV-CT-210`, `RestoreHold.state` | `make e2e-embedded` |
| `CONFLICT` führt ohne Wiederholung zu `REPORT_ONLY` | `PRV-CT-210`, Deadlock | `make e2e-embedded` |
| Ressource erst nach `decide` gesperrt | `PRV-CT-210`, gleichzeitige Sollversion | `make contract-test` |

## Re-Evaluierungs-Trigger

- Ein Betreiber oder eine Fachdomäne meldet, dass Vorlagen wegen erschöpfter Wiederholungen ausfallen.
- Eine Fachdomäne will in einem weiteren Rückruf der Bibliothek schreiben.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Entwurf der Spezifikation

Bis zur Annahme allein Entwurf; danach ist der Text der Spezifikation maßgeblich.

**SPEC-446 Nr. 7 b),** letzter Satz neu:

> `records` und `lastRestoreId` nehmen auch die Transaktion, die `MutationGuard`, `MutationParticipant`, die Verträge
> der Provisionierungsbibliothek nach SPEC-674 Nr. 3 und `DriftHandler` (SPEC-679 Nr. 1) übergeben.

**SPEC-446 Nr. 7 d),** ab dem zweiten Satz neu:

> Ein Rückruf der Provisionierungsbibliothek liest eigene Datensätze ohne Sperre und schreibt nicht. Ausgenommen sind
> `RestoreHold.state`, das geteilt sperrt (SPEC-674 Nr. 3 d)), und zwei Verträge, die in der übergebenen Transaktion
> nach den Datensätzen der Bibliothek schreiben, aufsteigend nach Tabelle und Schlüssel: Ein `OrderStore` der Fachdomäne
> (SPEC-675 Nr. 5 c)) schreibt den Bezug des Auftrags zur Freigabe und, wo er die Aufträge selbst hält (SPEC-674 Nr. 3
> a)), diese; `DriftHandler` schreibt, was die Fachdomäne zur Abweichung und ihrer Antwort festhält. Ein Deadlock ist
> dort ein `CONFLICT` und wird wiederholt. `DriftHandler` ruft weder `execute` noch `DesiredStateRecorder.record` noch
> ein anderes System auf.

**SPEC-386 Nr. 6,** Klammer zu den Datensätzen eines externen Moduls:

> (aufsteigend nach Tabelle und Schlüssel; ausgenommen die eines `OrderStore` der Fachdomäne und eines `DriftHandler`,
> die sie nach denen der Bibliothek schreiben, SPEC-446 Nr. 7 d))

**SPEC-679 Nr. 1,** ersetzt „Scheitert sie oder fehlt eine Umsetzung, gilt `REPORT_ONLY`.“:

> In derselben Transaktion entstehen das Audit-Ereignis mit der Antwort, die Stände und Aufträge, die sie auslöst, und
> was `decide` in eigene Datensätze schreibt (SPEC-446 Nr. 7 d)); gelingt eines nicht, gilt nichts davon. Bei `CONFLICT`
> wiederholt die Bibliothek die Transaktion samt Rückfrage (SPEC-441 Nr. 2 e)), auch wenn `decide` ihn abgefangen hat;
> `decide` hat deshalb keine Wirkung außerhalb der Transaktion. Wirft `decide` etwas anderes, kehrt es nach einer
> Verletzung zurück, die die Transaktion abgebrochen hat (SPEC-441 Nr. 2 a)), scheitert das Anlegen eines Auftrags aus
> einem anderen Grund oder fehlt eine Umsetzung, gilt `REPORT_ONLY`, erfasst in eigener Transaktion; ein Datensatz aus
> `decide` besteht dann nicht. Erschöpfte Wiederholungen, `UNAVAILABLE` und `OUTCOME_UNKNOWN` sind keine Antwort: Der
> Lauf oder Auftrag endet wie bei jedem Ausfall der Datenhaltung, und die Abweichung wird erneut vorgelegt; war der
> Auftrag schon `VERIFIED`, mit der nächsten Bestandsaufnahme.

**SPEC-682, Einleitung:**

> `PRV-CT-104`, `PRV-CT-135` bis `PRV-CT-140` und `PRV-CT-210` laufen auch an PostgreSQL.

**SPEC-682,** neue Zeile (Kennung · Kriterium · Fall und Orakel):

> `PRV-CT-210` · h), j) · `DriftHandler` liest und schreibt in der übergebenen Transaktion je Vorlage einen Befund mit
> der Antwort. **Gemeinsam:** `RESTORE`: Befund, Audit und Auftrag bestehen; Abbruch nach `decide`, vor dem Commit:
> nichts davon, der nächste Lauf legt erneut vor. **Wurf** nach dem Schreiben: kein Befund, `REPORT_ONLY`, auditiert.
> Ebenso, wenn das Anlegen des Auftrags aus einem anderen Grund als `CONFLICT` scheitert. **Abgefangene Verletzung:**
> `decide` legt einen vorhandenen Schlüssel erneut an und fängt den Fehler: `REPORT_ONLY`, nichts aus `decide` besteht.
> **Deadlock:** Ein gleichzeitiges `execute` hält den Datensatz und wartet auf die Ressource: beide Vorgänge
> vollständig, genau ein Befund, auch wenn `decide` den Fehler abfängt; bei erschöpften Wiederholungen weder Antwort
> noch Befund, kein Audit-Ereignis mit `REPORT_ONLY`, danach erneute Vorlage. **Unbekannter Ausgang** des Commits, der
> gelungen war: kein Audit-Ereignis mit `REPORT_ONLY`; bei erneuter Vorlage findet `decide` seinen Befund. **Zweite
> Abweichung** in derselben `desiredVersion`: eigene Vorlage, eigener Befund. Eine neue Sollversion gleichzeitig mit
> `decide` entsteht erst nach dem Commit. **`RestoreHold.state`** hält die gelesene Zeile geteilt bis zum Ende der
> Transaktion

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed, Anlass ist eine Frage von Open NET | — |
| 2026-12-24 | Nach Review ergänzt: erschöpfte Wiederholungen und abgefangene Verletzung, Wiedererkennen eines Befunds, Fälle an PostgreSQL | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator; Index führt ADR-0179 als teils abgelöst durch 0215 und 0220 | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0220`.
