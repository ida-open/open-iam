# ADR-0237: Ein Eintrag der Auswahlliste ohne Treffer ist ein Befund

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0145](0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
[ADR-0149](0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) — bleiben, hier ergänzt

**Schärft:** [SPEC-082](../../../spec/specification.md#spec-082--negative-architecture-fixtures), Struktur-Fitness der
Prozesswirkung (`PROCESS-STRUCTURE-06`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`make process-proof-check` hält ausgewählte Methodenkörper gegen eine eingecheckte Sollform. Welche, sagen zwei Listen
von Namen im Prüfer: `JvmProofPolicy` für die Prozessübergänge, `ExpressionProofPolicy` für die Ausdrucksrelationen.

Wird eine Methode umbenannt oder verschoben, zeigt ihr Eintrag ins Leere. Der Lauf meldet dann allein fehlende Zeilen
der Sollform. Wer sie fortschreibt, macht das Gate grün, und der Körper ist ungeprüft. So fielen bei einem Umbau der
Übernahme fälliger Schritte 31 gehaltene Körper heraus; das Review fand es, das Gate nicht.

[ADR-0145](0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) verlangt, dass abweichende Brücken in die
geprüfte Form aufgenommen werden, sagt aber nichts über einen Eintrag ohne Treffer. Keiner der fünf Fälle in `SPEC-082`
passt.

**Bestand auf `main` `980d33274`,** aus dem Bericht des letzten Laufs, auf beiden JDKs gleich: Ein Eintrag trifft
nichts, `known` an `RulePackageReader`. Die Funktion weist unbekannte Felder eines Regelpakets ab. Ihr Körper war
gehalten, bis ein Umbau sie am 2026-12-24 aus dem Objekt auf die oberste Ebene der Datei zog; seither gehört sie in der
gebauten Form zur Klasse `RulePackageKt`. Die Zeile fiel aus der Sollform, und das Gate blieb grün.

## Entscheidung

Wir wählen **einen eigenen Befund je Eintrag, auf den in den gebauten Klassen nichts passt**.

1. **Befund:** `PROCESS-STRUCTURE-06`, Exit 1. Die Meldung nennt Liste, Klasse und Name. Fehlt die Klasse ganz, steht
   ein Befund für die Klasse.
2. **Maß:** Geprüft wird an den gelesenen Klassen und mit derselben Regel, die auswählt, nie an der Sollform. Ihr
   Fortschreiben behebt den Befund deshalb nicht. Er steht neben den übrigen Befunden des Laufs.
3. **Beide Listen:** Sie wählen auf dieselbe Weise aus und verlieren auf dieselbe Weise.
4. **Beobachtete Aufrufe** (`observedCall`): Diese Namen wählen keinen Körper aus. Ein Name ohne Aufruf ist kein Befund;
   `RecordStore.eraseTenant` steht dort, damit ein neuer Aufruf auffällt. Geprüft wird stattdessen, dass die genannte
   Klasse gelesen ist und die genannte Methode an ihr steht. Fehlt eines, ist das derselbe Befund.
5. **Je JDK einzeln:** Jeder Lauf prüft für sich, ohne Ausnahme für ein JDK. Beide lesen dieselben, einmal gebauten
   Klassen; trifft ein Eintrag nur auf einem, liest der Prüfer falsch, und das soll auffallen.
6. **Bestehendes `known`:** Der Eintrag wird auf `RulePackageKt` berichtigt, nicht gestrichen. Sein Körper kommt in die
   Sollform und wird dabei fachlich geprüft.

Es ist keine Lockerung: Jeder bisherige Befund bleibt. Das Gate bekommt keinen Stempel.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Allein das Review achtet darauf | Kein Aufwand | Der Verlust von `known` blieb so unbemerkt, der bei der Übernahme beinahe |
| B — Jede entfallene Zeile der Sollform verlangt eine Begründung im Plan | Meldet auch Code, der in eine neue Methode zieht | Trifft jeden gewöhnlichen Umbau und wird zur Formsache |
| C — Alle Körper der betroffenen Module halten, ohne Auswahl | Kein Name kann ins Leere zeigen | Jede Änderung im Modul verlangt eine neue Sollform; die wesentlichen gehen darin unter |
| **D — Befund je Eintrag ohne Treffer (gewählt)** | Findet Umbenennung und Verschiebung, kein Fehlalarm im Bestand | Trifft der alte Name weiter, bleibt ein Umzug unbemerkt |

## Konsequenzen

- Positiv: Wer einen gehaltenen Körper umbenennt oder verschiebt, muss die Liste im selben Zug nachziehen.
- Negativ, akzeptiert: Zieht Code in eine neue Methode und trifft der alte Name weiter, meldet das Gate nichts. Das hält
  das Review; die Sensor-Beschreibung nennt die Grenze.
- Folgepflicht: Eintrag `known` berichtigen, Neutralbeispiele, Sensor-Beschreibung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Neutralbeispiele des Prüfers | Eintrag ohne Treffer ergibt genau einen Befund mit seinem Namen, auch bei angepasster Sollform und neben anderen Befunden; fehlende Klasse; ein Name von mehreren; Treffer allein über `-` oder `$` ergibt keinen; beobachteter Name ohne Aufruf ergibt keinen, ohne Klasse oder ohne Methode je einen | `make process-proof-check` |
| Prüfer an den gebauten Klassen, je gepinntem JDK | kein Eintrag beider Listen ohne Treffer, kein beobachteter Name ohne Klasse oder Methode | `make process-proof-check` |

**Rote Mutationen:** Prüfung entfällt; Vergleich mit der Sollform statt mit den Klassen; Klasse gilt mit einem Treffer
als erfüllt; allein eine der beiden Listen; Exit 0 trotz Befund; Prüfung allein auf einem JDK; beobachtete Namen
ungeprüft; beobachteter Name verlangt einen Aufruf.

## Re-Evaluierungs-Trigger

- Die geprüften Module werden je JDK eigens übersetzt (Ort: der Task `prozessStrukturEingang`). Dann kann ein Körper zu
  Recht nur auf einem JDK entstehen, und Nr. 5 ist neu zu entscheiden.
- Die Beobachtung `BEO-ALL/waechter-verliert-gegenstand-beim-umbau` erhält einen neuen Beleg aus
  `make process-proof-check`, bei dem der alte Name weiter traf (Ort: `docs/plan/planning/observations/`). Dann ist
  Option B neu zu prüfen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-25 | Proposed | slice-804 |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen entstehen
als neue ADR mit `Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).
