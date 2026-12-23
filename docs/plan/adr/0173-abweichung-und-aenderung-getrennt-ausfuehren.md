# ADR-0173: Abweichung und gewollte Änderung getrennt ausführen

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i), j),
l), [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, kein Teil davon abgelöst: Sie legt nicht
fest, woraus ein Auftrag seine Operationen bildet

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5 und Nr. 7,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) neu Nr. 7,
Nr. 1, Nr. 3 und Nr. 4, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1 bis
3, [SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die Fachdomäne verlangt für eine Gruppe die Mitglieder a, b und c. Jemand entfernt b unmittelbar im Ziel, und die
Fachdomäne entscheidet, das nur zu melden. Danach entzieht sie a. Was geschieht mit b? Die Spezifikation sagt es nicht:

- `SPEC-677` Nr. 1 teilt Operationen nach ihrer Wirkung, nennt aber nicht, womit das Soll verglichen wird, mit dem
  vorigen Soll oder mit dem Ziel. Beim Vergleich mit dem Ziel käme b ohne Entscheidung zurück.
- `SPEC-677` Nr. 4 verlangt für `VERIFIED` das Lesen „des vollständigen freigegebenen Sollzustands“. Der Entzug von a
  wäre nie erfüllt, solange b fehlt. Wörtlich genommen blockiert das auch den Normalfall: Der erweiternde Auftrag wartet
  nach Nr. 1, bis der einschränkende `VERIFIED` ist, und bis dahin fehlt, was er hinzufügen soll.
- `Drift` nennt nur, dass Mitglieder abweichen, nicht welche und in welche Richtung.

Anlass ist ein Anliegen der externen Fachdomäne Open PAM, Material eines Dritten. Für `iam` ist der Fall geregelt:
`SPEC-138` Nr. 3 schreibt „die Differenz zum Sollzustand“. Das bleibt; auch dort stellt der nächste Auftrag nach
`REPORT_ONLY` den ganzen Sollzustand her.

**Technik oder Zusage:** Technik, mit einer Auslegung.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) sagt: „Die Fachdomäne
entscheidet über die Behandlung von Abweichungen.“ Ein Auftrag, der eine Abweichung nebenbei beseitigt, nähme ihr die
Entscheidung. f) sagt: „Erfolg setzt die vollständige Verifikation des freigegebenen Sollzustands voraus.“ Unsere
Auslegung: Der Satz gilt für den Erfolg des Sollzustands. Ein Auftrag trägt einen Teil davon und ist erfüllt, wenn
dieser Teil durch Lesen bestätigt ist. Solange etwas abweicht, meldet die Bibliothek die Ressource nicht als
übereinstimmend. Das Lastenheft muss sich dafür nicht ändern. Die Auslegung wirkt aber auf die Abnahme; deshalb
bestätigt der Operator sie ausdrücklich.

## Entscheidung

Wir wählen **je Inhalt einer Ressource einen von der Bibliothek geführten Stand. Ein Auftrag führt aus, was die
Fachdomäne geändert hat. Was einmal im Ziel bestätigt war und dort fehlt oder ohne Verlangen dort steht, ist eine
Abweichung, und über sie entscheidet allein die Fachdomäne**.

1. **Drei Stände.** Ein Inhalt ist *hinzuzufügen* (verlangt, seither nie im Ziel gelesen), *bestätigt* (verlangt und
   gelesen) oder *zu entfernen* (nicht mehr verlangt, Entzug noch nicht verifiziert). So unterscheidet die Bibliothek
   „nie hinzugefügt“ von „im Ziel entfernt“. Der Stand überdauert Sollversionen: Ein gescheiterter Entzug bleibt
   geschuldet.
2. **Aufträge** entstehen nur für das Hinzuzufügende und das zu Entfernende. Fehlt Bestätigtes, fügt kein Auftrag es
   hinzu. Steht Unverlangtes im Ziel, entfernt kein Auftrag es.
3. **Abweichungen** legt die Bibliothek dem `DriftHandler` vor, gleich ob eine Bestandsaufnahme oder ein Auftrag sie
   liest. Er kennt eine dritte Antwort: nur den einschränkenden Teil zurückführen.
4. **Geltung der Antwort.** `RESTORE` macht Fehlendes zu Hinzuzufügendem und Unverlangtes zu Entfernendem; das gilt, bis
   es ausgeführt ist, auch über eine neue Sollversion hinweg. `REPORT_ONLY` ändert nichts und gilt für diese Abweichung
   in dieser Sollversion. Die nächste Sollversion oder Bestandsaufnahme fragt erneut. Eine neue Sollversion fügt ihr
   Neues hinzu, nicht das Fehlende.
5. **Verifikation.** Jeder Auftrag wird an seinem Teil gemessen, gelesen im Ziel. Die Ressource stimmt erst überein,
   wenn der ganze Sollzustand gelesen ist.
6. **Ganze Listen.** Kann ein Ziel nur die ganze Liste schreiben, wird sie aus dem gelesenen Istzustand gebildet, nie
   aus dem Soll. Ein fehlendes Mitglied kommt so nicht wieder hinein.
7. **Entzug geht vor.** Ein Entzug wartet auf keine Antwort. Einzige Ausnahme: Er selbst öffnete einen Zugang für alle,
   weil im Ziel ein verlangter Eintrag fehlt und die Liste sonst leer wäre. Solange eine Schutzmaßnahme lebt, ist ihr
   Inhalt nie eine Abweichung; erscheint er erneut im Ziel, wird er wieder entfernt.
8. **`iam`** ändert sich nicht.

**Geprüfte Abläufe** — gesucht nach einem Entzug, der hängen bleibt, und einem Zugang, der ohne Freigabe entsteht:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| b fehlt, `REPORT_ONLY`, a wird entzogen | a entfernt, `VERIFIED`; b bleibt weg | `PRV-CT-98` |
| b fehlt, noch nicht gemeldet, a wird entzogen | wie zuvor; b wird danach vorgelegt | `PRV-CT-98` |
| Danach kommt d neu hinzu | d hinzugefügt; b erneut vorgelegt | `PRV-CT-98` |
| b wurde verlangt, aber nie im Ziel gelesen | keine Abweichung; b wird hinzugefügt | `PRV-CT-99` |
| Entzug von a scheitert, dann neue Sollversion | die neue Version schuldet ihn weiter | `PRV-CT-99` |
| a ist entzogen und bestätigt weg, jemand fügt a wieder ein | Abweichung, vorgelegt | `PRV-CT-100` |
| Das Hinzufügen von a hat unbekannten Ausgang, a entfällt, ein Lesen zeigt a nicht, danach wirkt der erste Aufruf | a bleibt bis zum verifizierten Entzug geschuldet und wird entfernt | `PRV-CT-99` |
| Der letzte Bedarf entfällt, Behandlung `DISABLE` | genau ein `DISABLE`; von Hand wieder aktiviert ist eine Abweichung | `PRV-CT-102` |
| Der letzte Bedarf entfällt, Behandlung `RETAIN` | bestätigter Inhalt bleibt stehen, die Bindung ist stilllegbar | `PRV-CT-102` |
| `RESTORE`, vor dem Schreiben entsteht eine neue Sollversion | Rückführung geht nicht verloren; was die neue Version nicht mehr verlangt, kommt nicht zurück | `PRV-CT-100` |
| Ziel schreibt nur ganze Listen; b fehlt | geschriebene Liste enthält b nicht | `PRV-CT-101`, `PTC-CT-12` |
| Unbekannter Ausgang, dann ändert sich das Ziel | neuer Aufruf aus neu gelesenem Istzustand, nie die alte Liste | `PRV-CT-101` |
| Schutzmaßnahme gegen ein von Hand eingefügtes Mitglied, auch nach ihrer Ausführung erneut eingefügt | wird jedes Mal entfernt, ohne Vorlage | `PRV-CT-102` |
| Im Ziel steht `ALLOW`, verlangt ist `DENY`, Antwort `RESTRICT` | ein Aufruf mit `DENY`, nie ein leeres Feld | `PRV-CT-100` |
| Ein Entzug wurde mit `DISCARD` verworfen, danach Stilllegung der Bindung | `BINDING_IN_USE`, der Entzug bleibt geschuldet | `PRV-CT-102` |
| Restore; die Sicherung führt a noch als bestätigt, im Ziel ist a entzogen | a kommt nicht von selbst zurück; auch nach `RESTORE` erst mit der Freigabe | `PRV-CT-102` |
| `DriftHandler` scheitert | nichts wird zurückgeführt, der Auftrag läuft weiter | `PRV-CT-100` |
| Die Ressource selbst fehlt | Entzug erfüllt; keine Neuanlage ohne `RESTORE` | `PRV-CT-99` |
| Entzug von a ließe wegen des fehlenden b eine Liste leer, die leer alle zulässt | nicht gesendet, gemeldet; nach `RESTORE` in einem Aufruf ersetzt | `PRV-CT-99` |
| Die Ressource wird gelöscht und trägt ein von Hand eingefügtes Mitglied | es wird beim Leeren mit entfernt, ohne Vorlage | `PRV-CT-102` |

**Durchdacht:**

- **Gleichzeitige Aufträge:** Reihenfolge je Sollversion und Schreibsperre bleiben. Der Stand je Inhalt ändert sich in
  der Transaktion, die das Leseergebnis des Auftrags festhält.
- **Gefolgerte Entfernung:** Unverlangtes ohne vollständig ermittelten Bedarf wird auch bei `RESTORE` nicht entfernt
  (`SPEC-676` Nr. 1 e)).
- **Wechsel der Zugangsdaten** nach [ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md): Sieht ein
  neues Konto weniger, erscheint Bestätigtes als fehlend. Es wird gemeldet, nicht wieder angelegt. Unsichtbares erfüllt
  keinen Entzug; die Regel jener ADR geht vor.
- **Öffnendes Entfernen** nach [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md): Einstufung und Reihenfolge
  bleiben. Verglichen wird das Ziel nicht mit dem Soll, sondern mit dem, was der Auftrag erreichen darf. Dabei entsteht
  ein neuer Fall: Das Soll `{a, b}` wird `{b}`, b fehlt im Ziel, und eine leere Liste heißt „alle“. Der Entzug von a
  öffnete alles, obwohl die Fachdomäne eine nicht leere Liste verlangt. Er wird deshalb nicht gesendet, sondern
  gemeldet; nach `RESTORE` läuft beides in einem Aufruf.
- **Ablösung einer Bindung** nach [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md): Der Stand gehört zur
  Ressource, geht mit ihr über und folgt umbenannten Feldern. Solange etwas zu entfernen ist, ist die Ressource offen,
  und die Bindung lässt sich nicht stilllegen.
- **Daten:** Namen der Mitglieder gehen allein an den `DriftHandler` der Fachdomäne. Fehlende führt sie schon.
  Zusätzliche können Personen sein, die sie nicht kennt; sie zu nennen ist nötig, damit sie entscheiden kann, und
  zulässig, weil sie im verwalteten Umfang der Ressource stehen. Audit, Log, Metrik und Lesesicht nennen sie nicht.
  Feldwerte erhält auch er nicht.

## Fragen an den Operator

Beide beantwortet am 2026-12-23: Die Lesart ist bestätigt, und der Satz steht im Lastenheft 0.120.0. Vorgelegt war:

Eine: Bestätigt er eine Lesart von
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), die auf die Abnahme wirkt?
Der Wortlaut knüpft den Erfolg bisher an den ganzen Sollzustand: „Erfolg setzt die vollständige Verifikation des
freigegebenen Sollzustands voraus.“ Nach unserer Lesart gilt das für den Sollzustand. Ein einzelner Auftrag ist schon
erfüllt und wird so abgenommen, wenn sein Teil durch Lesen bestätigt ist, auch wenn das Ziel daneben an anderer Stelle
abweicht. Der Sollzustand gilt weiter erst nach vollständiger Verifikation als erreicht, und eine Schreibbestätigung
genügt weiter nicht. Empfehlung: ja. Ohne diese Lesart wäre ein Entzug neben einer nur gemeldeten Abweichung nie
erfolgreich, und h) liefe leer.

Getrennt davon, keine Voraussetzung: Will der Operator die Lesart im Lastenheft stehen haben, käme in f) nach dem Satz
zum Erfolg hinzu: „Weicht das Ziel in anderen Teilen ab, über deren Behandlung die Fachdomäne nach h) entscheidet, ist
eine einzelne Änderung mit der Verifikation ihres Teils ausgeführt; der Sollzustand gilt damit nicht als erreicht.“ Das
wäre eine eigene Änderung am Lastenheft.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Jeder Auftrag stellt den ganzen Sollzustand her, wie bei `iam` | Einfach, konvergiert | Beseitigt Abweichungen ohne Entscheidung der Fachdomäne; ein Entzug gibt an anderer Stelle Zugang zurück |
| B — Operationen allein aus dem Unterschied zweier Sollversionen | Kein Stand je Inhalt | Nach einem gescheiterten Auftrag weiß die nächste Version nicht, was noch geschuldet ist; ein Entzug ginge verloren |
| C — Die Fachdomäne nimmt fehlende Mitglieder selbst aus dem Soll | Keine Änderung der Bibliothek | Ihr Bestand sagte dann etwas anderes als ihre Entscheidung, und ohne Namen in `Drift` kann sie es nicht |
| D — `REPORT_ONLY` dauerhaft je Inhalt speichern, sonst A | Klein | Was noch nicht gemeldet ist, käme weiter unbemerkt zurück; eine vergessene Antwort wirkte unbegrenzt |
| **E — Stand je Inhalt; Abweichungen allein über den `DriftHandler` (gewählt)** | Geschuldetes geht nicht verloren, Abweichendes ändert sich nur auf Entscheidung | Ein Stand je Inhalt; die Fachdomäne wird je Sollversion erneut gefragt |

## Konsequenzen

- Positiv: Ein Entzug ist für sich ausführbar und nachweisbar.
- Negativ: Ein von Hand geändertes Ziel nähert sich dem Soll nicht mehr von selbst, wenn eine andere Änderung läuft. Wer
  das will, antwortet mit `RESTORE`.
- Negativ, akzeptiert: Kann ein Ziel weder einzelne Mitglieder noch bedingt schreiben, kann ein gleichzeitiges Entfernen
  durch einen Dritten verloren gehen. Das Fenster liegt zwischen Lesen und Schreiben innerhalb eines Versuchs. Ein
  Verbot solcher Ziele hielte auch ihre Entzüge an.
- Negativ, akzeptiert: Entfernt ein Dritter einen Inhalt, bevor die Bibliothek ihn je gelesen hat, gilt er weiter als
  hinzuzufügen.
- Negativ, akzeptiert: Ein Entzug aus einem Feld mit `UNION`, `secret` und `grants` wartet unter einer Sperre für
  Erweiterungen und wird als Sicherheitsproblem gemeldet.
- Folgepflicht: Typen im ersten Signaturstand von `blf-provisioning-api`, Fälle `PRV-CT-98` bis `PRV-CT-102` und
  `PTC-CT-12`, Anwenderdokumentation.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-98` bis `PRV-CT-102`, `PTC-CT-12`; `PRV-CT-05`, `PRV-CT-07`, `PRV-CT-18` und `PRV-CT-26` bleiben | `make test` |
| Signaturstand | `Drift`, `FieldDrift`, `DriftDirection`, `DriftDecision`, `ResourceView.inSync` in `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Dabei angepasst: In `SPEC-679` Nr. 3
stehen die zu führenden Inhalte am Satzende, und das Ablaufbild zu
[ARC-222](../../../spec/architecture.md#arc-222) nennt für `VERIFIED` den Teil des Auftrags, für `iam` den ganzen
Sollzustand.

**SPEC-677 Nr. 7,** neu:

> 7. **Stand je Inhalt,** außer für `iam`: Inhalt ist die Anwesenheit der Ressource, bei einer Klasse mit `DISABLE`
>    auch, dass sie aktiv ist, jedes verwaltete Mitglied, jeder Eintrag eines Felds mit `UNION` und der Wert jedes
>    anderen verwalteten Felds. Aktiv zu sein ist verlangt, solange die Ressource anwesend sein soll und weder eine
>    Behandlung nach SPEC-675 Nr. 2 b) noch eine Schutzmaßnahme sie deaktiviert.
>    - a) **Stände:** Die Bibliothek führt einen Inhalt als **hinzuzufügen**, wenn der Sollzustand ihn verlangt und kein
>      Lesen ihn seither gezeigt hat; als **bestätigt**, sobald ein Lesen ihn zeigt; als **zu entfernen**, wenn er
>      entfallen ist, bis ein Auftrag, der ihn trägt, `VERIFIED` ist. Nr. 4, letzter Absatz, geht vor: Nach einem
>      Wechsel des Zugangs erfüllt ein unsichtbarer Inhalt keinen Entzug, auch nicht nach e). Solange der Ausgang eines
>      Schreibaufrufs an der Ressource unbekannt ist (Nr. 3), ändert kein Lesen einen Stand. Ein Bestandslauf beendet
>      „zu entfernen“ nie. Entfällt ein Inhalt, ist er zu entfernen, gleich ob er hinzuzufügen oder bestätigt war.
>      Verlangt eine neue Sollversion einen zu entfernenden Inhalt wieder, ist er hinzuzufügen. Ein neuer Wert eines
>      Felds ohne `UNION` ersetzt den bisherigen; entfällt der Wert, ist zu entfernen, was das Ziel in diesem Feld
>      führt. Ein Feld mit `secret` ist als Ganzes ein Inhalt, auch mit `UNION`: Ändert sich sein Sollwert, wird der
>      ganze neue Sollwert geschrieben. Bei einem solchen Feld mit `UNION` und `grants` ist nicht unterscheidbar, ob die
>      Änderung auch einen Eintrag entzieht. Hält eine Sperre für Erweiterungen (Nr. 6, SPEC-676 Nr. 3, SPEC-680) sie
>      zurück, meldet die Bibliothek das deshalb je `desiredVersion` einmal als `PROTECTIVE_MEASURE_BLOCKED`, auch ohne
>      Schutzmaßnahme. Entfällt der letzte
>      Bedarf, gelten bestätigte Inhalte weiter als verlangt, bis eine Behandlung nach SPEC-675 Nr. 2 b) sie ändert oder
>      ein neuer Bedarf entsteht; dann ist zu entfernen, was der neue Sollzustand nicht verlangt (SPEC-676 Nr. 1 e)).
>      Hinzuzufügende Mitglieder und Feldwerte sind zu entfernen. Anwesenheit und Aktivsein sind nicht mehr
>      hinzuzufügen; für ihr Ende gilt allein SPEC-675 Nr. 2 b). Wird die Ressource gelöscht oder nach Nr. 1 g) geleert,
>      ist jeder Inhalt ihres verwalteten Umfangs zu entfernen, auch ein nie verlangter. Der Stand bleibt über
>      Sollversionen, verworfene und gescheiterte Aufträge bestehen. Bei einer Erstübernahme (SPEC-675 Nr. 5 c)) sind
>      auch die Inhalte zu entfernen, deren Entfall die Freigabe ausweist.
>    - b) **Aufträge:** Eine Sollversion erhält einen Auftrag je Art, für die etwas hinzuzufügen oder zu entfernen ist.
>      **Schreibziel** ist der im Vorab-Abgleich gelesene Istzustand ohne das zu Entfernende und mit dem
>      Hinzuzufügenden. Operationen und ihre Art folgen aus dem Unterschied zwischen Istzustand und Schreibziel. Ein
>      Feld mit `UNION` ohne `secret` und eine Mitgliedermenge, die das Ziel nur ganz schreibt, werden auf diesen Wert
>      gesetzt, im einschränkenden Auftrag ohne das Hinzuzufügende; nie wird dafür der Sollzustand geschrieben. Eine
>      Anlage schreibt den ganzen Sollzustand.
>    - c) **Abweichung:** Ein bestätigter Inhalt, der fehlt, und ein Inhalt, der im verwalteten Umfang steht, ohne
>      verlangt oder zu entfernen zu sein, sind eine Abweichung. Kein Auftrag ändert sie. Nach SPEC-676 Nr. 1 e)
>      zurückgehaltene Inhalte sind keine. Zeigt ein Auftrag oder eine Bestandsaufnahme eine Abweichung, legt die
>      Bibliothek sie dem `DriftHandler` vor (SPEC-679 Nr. 1): ein einschränkender Auftrag nach seiner Verifikation,
>      jeder andere vor seinem ersten Schreibaufruf und bei einer erst danach gelesenen nach seiner Verifikation. Ein
>      Auftrag fragt je `desiredVersion` einmal zu derselben Abweichung; zeigt ein Lesen sie nicht mehr, ist eine
>      spätere eine neue.
>    - d) **Rückführung:** `RESTORE` führt fehlende Inhalte als hinzuzufügen und die übrigen als zu entfernen,
>      `RESTRICT` allein die übrigen. Die Bibliothek legt die fehlenden Aufträge zur aktuellen `desiredVersion` an. Bei
>      einem Feld ohne `UNION` ist der abweichende Wert eine einzige Abweichung: `RESTORE` setzt den verlangten Wert,
>      `RESTRICT` allein dann, wenn der Wechsel nach Nr. 1 a) einschränkend ist; sonst ändert `RESTRICT` das Feld nicht.
>      Ist kein Wert verlangt, entfernt beides den vorhandenen.
>    - e) **Fehlende Ressource:** Fehlt eine bestätigte Ressource nachweislich (SPEC-675 Nr. 6), gilt jeder zu
>      entfernende Inhalt beim Lesen des Auftrags als abwesend. Angelegt wird sie allein nach `RESTORE`; bis dahin endet
>      ein Auftrag, der ihr etwas hinzufügen soll, ohne Schreibaufruf in `QUARANTINED` mit `DRIFT_DETECTED`. `RESTORE`
>      ersetzt ihn.
>    - f) **Schutzmaßnahme:** Solange sie lebt, ist der Inhalt, dessen Abwesenheit sie verlangt, nie eine Abweichung.
>      Zeigt ein Lesen ihn im Ziel, ist er zu entfernen, und die Bibliothek legt ohne Vorlage einen einschränkenden
>      Auftrag zur aktuellen `desiredVersion` an, wenn keiner offen ist. SPEC-676 Nr. 1 e) (4) und Nr. 3 gehen vor.
>    - g) **Leerer Rest:** Ließe eine erweiternde Entfernung einen Inhalt mit `LAST` leer, obwohl der Sollzustand
>      Einträge verlangt, wird sie nicht gesendet: Der Auftrag endet wie nach e) in `QUARANTINED` mit `DRIFT_DETECTED`,
>      eine Schutzmaßnahme ist zusätzlich `PROTECTIVE_MEASURE_BLOCKED`. `RESTORE` ersetzt ihn.

**SPEC-677 Nr. 3,** nach c):

> Bei einer Fachdomäne außer `iam` ist der vollständige freigegebene Sollzustand im Absatz vor a) und das freigegebene
> Soll in a) bis c) der Teil des Auftrags nach Nr. 4. Ein erneuter Aufruf entsteht aus dem neu gelesenen Istzustand (Nr.
> 7 b)). Unterscheidet sich sein Inhalt vom ersten, ist er ein eigener Aufruf mit eigenem Schlüssel und beginnt erst,
> wenn der Ausgang des ersten feststeht.

**SPEC-677 Nr. 4,** statt des ersten Satzes:

> Erfolg ist allein `VERIFIED` nach Lesen; eine Schreibbestätigung genügt nicht. Für `iam` ist es das Lesen des
> vollständigen freigegebenen Sollzustands. Bei jeder anderen Fachdomäne liest der Auftrag den ganzen verwalteten Umfang
> und ist `VERIFIED`, wenn dieses Lesen seinen Teil bestätigt: Alles zu Entfernende, das er trägt, fehlt, und alles
> Hinzuzufügende, das er trägt, ist da. Die Regel zu einem Entzug, dessen Inhalt nach einem Wechsel des Zugangs
> unsichtbar ist, gilt weiter. Eine Abweichung nach Nr. 7 c) hindert das nicht; sie wird vorgelegt. Der **Sollzustand**
> ist erst erreicht, wenn ein Lesen ihn vollständig und ohne Abweichung zeigt und nichts offen ist; allein dann ist
> `ResourceView.inSync` wahr.

**SPEC-678 Nr. 1,** im Absatz nach dem Typblock:

> `members` nennt bei `CREATE` alle Mitglieder, bei `ADD_MEMBER` und `REMOVE_MEMBER` allein die hinzuzufügenden bzw. zu
> entfernenden, sonst keine. `fields` nennt je Feld den ganzen zu schreibenden Wert. Schreibt das Ziel Mitglieder nur
> als ganze Liste, bildet der Connector sie aus einem Lesen im selben `apply` und schreibt mit nachgewiesenem
> `VERSION_TAG` bedingt; ein Mitglied, das dieses Lesen nicht zeigt und die Operation nicht hinzufügt, schreibt er
> nicht.

**SPEC-679 Nr. 1,** statt `DriftHandler` und `Drift`:

```text
DriftHandler { decide(tx: Transaction, tenantId: TenantId, drift: Drift): DriftDecision }
DriftDecision = RESTORE | RESTRICT | REPORT_ONLY
Drift { resourceId: UUID, desiredVersion: Long, fields: List<FieldDrift>, missingMembers: Set<Text>,
        additionalMembers: Set<Text>, presenceDiffers: Boolean, activeDiffers: Boolean }
FieldDrift { field: Text, direction: DriftDirection }
DriftDirection = LESS | MORE | BOTH | UNKNOWN
```

Statt des letzten Absatzes; die Einstufung einer Rückführung folgt aus SPEC-677 Nr. 1 f) und Nr. 7 b):

> `missingMembers` nennt bestätigte Mitglieder, die im Ziel fehlen, `additionalMembers` solche, die dort ohne Verlangen
> stehen. `direction` ist bei `UNION` `LESS`, wenn dem Ziel Einträge fehlen, `MORE`, wenn es zusätzliche hat, `BOTH` bei
> beidem. Bei einem Feld mit `narrowToWide`, das beide Werte führt, ist sie `LESS`, wenn der Wert im Ziel vor dem
> verlangten steht, sonst `MORE`. In jedem anderen Fall und für ein Feld mit `secret` ist sie `UNKNOWN`. Ob mehr
> Einträge mehr Zugang bedeuten, sagt die Deklaration der Klasse. `Drift` nennt keine Feldwerte. Fehlt die Ressource,
> ist `presenceDiffers` wahr, und die übrigen Angaben sind leer. `activeDiffers` ist wahr, wenn die Ressource besteht
> und ihr Aktivsein abweicht; die übrigen Angaben bleiben dann gefüllt. Namen von Mitgliedern stehen in keinem
> Audit-Ereignis, Fehler, Log, Trace, Metrikwert und keiner Lesesicht. Die Antworten wirken nach SPEC-677 Nr. 7 d),
> unter der Erweiterungssperre (SPEC-676 Nr. 3) allein mit einem einschränkenden Auftrag. `REPORT_ONLY` ändert nichts
> und gilt für die vorgelegte Abweichung in ihrer `desiredVersion`; jede Bestandsaufnahme fragt erneut. Die Vorlage
> läuft in eigener Transaktion mit der Ressource gesperrt und nennt allein, was nach dem dann geltenden Stand noch eine
> Abweichung ist. Scheitert sie oder fehlt eine Umsetzung, gilt `REPORT_ONLY`.

**SPEC-679 Nr. 2,** erfasst werden zusätzlich „jede vorgelegte Abweichung mit der Antwort als `transition` und
`DRIFT_DETECTED` als `code`, auch wenn die Vorlage scheiterte“. **Nr. 3,** nach „die Nachweise der aktuellen
Bedarfsvollständigkeit“: „, die hinzuzufügenden und die zu entfernenden Inhalte nach SPEC-677 Nr. 7, von einem Feld mit
`secret` ohne Wert; ein verlangter Inhalt ohne solchen Eintrag ist bestätigt,“.

**SPEC-675 Nr. 5,** `ResourceView` zusätzlich `inSync: Boolean`; in den Regeln zum Lesen: „`inSync` sagt, ob der
Sollzustand zuletzt vollständig gelesen wurde (SPEC-677 Nr. 4). Mit `openOnly` steht auch eine Ressource in der Liste,
bei der es falsch ist.“

**SPEC-675 Nr. 7,** in „**Offen** ist eine Ressource mit“ nach „nicht abgeschlossenem Auftrag“: „, zu entfernendem
Inhalt (SPEC-677 Nr. 7), auch ohne Auftrag“. In c) nach „Vollständigkeitsbeleg, `RemovalRelease` und alle Sperren
bleiben.“:

> Der Stand je Inhalt (SPEC-677 Nr. 7) bleibt und folgt den Umbenennungen der Felder.

**SPEC-677 Nr. 1,** statt „Je Art entsteht höchstens ein Auftrag.“: „Je Art ist höchstens ein Auftrag offen.“ Nr. 1 f)
lautet danach ganz:

> - f) **Maßstab:** Die Art einer Operation folgt aus dem Unterschied zwischen dem im Vorab-Abgleich gelesenen
>   Istzustand und dem Schreibziel nach Nr. 7 b). Felder mit `UNION` ohne `secret` und Mitglieder werden je Eintrag
>   verglichen: Der einschränkende Auftrag setzt ein Feld auf die gemeinsamen Einträge von Istzustand und Schreibziel,
>   danach setzt der andere das Schreibziel. Bliebe bei `LAST` dazwischen kein Eintrag, lässt der einschränkende Schritt
>   genau einen der gelesenen Einträge stehen, vorzugsweise einen, den keine Schutzmaßnahme entfernt, sonst den in der
>   Zeichenfolge kleinsten; gibt es nur einen, entfällt der Schritt. Den letzten Eintrag entfernt erst der erweiternde
>   Auftrag, bei einem Feld in dem Aufruf, der das Schreibziel setzt. Bei `ALWAYS` kommt zuerst die Vereinigung von
>   Istzustand und Schreibziel, dann das Schreibziel. Ein Auftrag sendet allein Operationen seiner Art. Verlangt der
>   Unterschied eine Operation einer Art, für die in dieser `desiredVersion` kein offener Auftrag besteht, legt die
>   Bibliothek ihn an, unter der Erweiterungssperre (SPEC-676 Nr. 3) allein einen einschränkenden. Dieser Buchstabe gilt
>   nicht für `iam` (d)).

**SPEC-681,** Zeile `PROTECTIVE_MEASURE_BLOCKED`, am Ende: „; zurückgehaltene Änderung eines geheimen Listenfelds, die
einen Eintrag entziehen kann (SPEC-677 Nr. 7 a))“.

**SPEC-682 Nr. 1,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-98` | f), h) | Soll `{a, b, c}` bestätigt; der Test entfernt b im Ziel. (1) Bestandsaufnahme, Antwort `REPORT_ONLY`, danach Soll `{b, c}`: Journal zeigt genau `REMOVE_MEMBER` a, Auftrag `VERIFIED`, b fehlt, `inSync` falsch; `DriftHandler` erhält zur neuen `desiredVersion` `missingMembers` `{b}`, `additionalMembers` leer. (2) Ohne Bestandsaufnahme davor: ebenso. (3) Danach Soll `{b, c, d}`: genau `ADD_MEMBER` d, `VERIFIED`, b erneut vorgelegt. (4) Dasselbe an einem Feld mit `UNION`: geschrieben werden `{c}` und `{c, d}`, nie b. Bei jedem gilt: b kommt erst nach `RESTORE` zurück, danach ist `inSync` wahr |
| `PRV-CT-99` | e), f) | Hinzufügen von b scheitert, `QUARANTINED`; neues Soll ohne a, mit b: a entfernt und `VERIFIED`, b hinzugefügt, keine Vorlage zu b. Entzug von a scheitert, neues Soll mit d: `REMOVE_MEMBER` a vor `ADD_MEMBER` d. a entfällt, bevor es bestätigt ist, und steht nach verspäteter Wirkung im Ziel: wird entfernt. Hinzufügen von a mit unbekanntem Ausgang, a entfällt, erstes Lesen zeigt a nicht, danach wirkt der Aufruf: a wird ohne Vorlage entfernt. Entzug von a und c, a gelesen weg, c vorübergehend gescheitert, der Test fügt a wieder ein: Der nächste Versuch entfernt a. Ressource im Ziel gelöscht: Entzug `VERIFIED` ohne Schreibaufruf, neues Mitglied `QUARANTINED` mit `DRIFT_DETECTED`, keine Anlage; nach `RESTORE` Anlage mit ganzem Soll. Feld und Mitglieder mit `LAST`, Soll `{a, b}` nach `{b}`, b fehlt im Ziel: kein Aufruf, `QUARANTINED` mit `DRIFT_DETECTED`; nach `RESTORE` beim Feld ein Aufruf mit `{b}`, bei Mitgliedern `ADD_MEMBER` b vor `REMOVE_MEMBER` a; Soll leer: a wird entfernt. Feld ohne `UNION` im Ziel von Hand geändert, dann entfallen: leer |
| `PRV-CT-100` | h) | b fehlt, x steht zusätzlich im Ziel: `missingMembers` `{b}`, `additionalMembers` `{x}`. `RESTORE`: x entfernt, dann b hinzugefügt; `RESTRICT`: allein x entfernt; `REPORT_ONLY`: kein Auftrag. x war früher verlangt und bestätigt entfernt: ebenso eine Abweichung. `RESTORE`, vor dem Schreiben neues Soll mit d: b und d; neues Soll ohne b: b nicht. `decide` wirft bzw. ist nicht umgesetzt: wie `REPORT_ONLY`, der laufende Auftrag `VERIFIED`. Ohne Vollständigkeitsbeleg bleibt x auch bei `RESTORE`. Felder mit `UNION`: `LESS`, `MORE`, `BOTH`; Feld mit `EXCLUSIVE` ohne Rangfolge und Feld mit `secret`: `UNKNOWN`. Feld mit Rangfolge `[DENY, ALLOW]`, Soll `DENY`, im Ziel `ALLOW`, `RESTRICT`: ein Aufruf mit `DENY`; Soll `ALLOW`, im Ziel `DENY`, und Feld ohne Rangfolge: kein Aufruf. Feld mit `UNION` und `secret`, ein Eintrag entfällt: Der geschriebene Wert enthält ihn nicht. Suche nach b, x und den Feldwerten in Audit, Log, Metrik und Lesesicht: kein Treffer |
| `PRV-CT-101` | f) | Je `CONVERGENT_SET`, `IDEMPOTENCY_KEY`, `CONDITIONAL_WRITE`: Schreiben eines ganzen Felds ohne a endet mit `UNKNOWN`, danach entfernt der Test b im Ziel. Nach nachgewiesener Fortsetzung: Ist a weg, `VERIFIED` ohne weiteren Aufruf; steht a noch, enthält der nächste Aufruf weder a noch b. Bei `IDEMPOTENCY_KEY` trägt er einen neuen Schlüssel und beginnt erst, wenn der erste Ausgang feststeht |
| `PRV-CT-102` | e), j), l) | Schutzmaßnahme gegen das von Hand eingefügte x: entfernt ohne Vorlage, b bleibt weg. x entfernt und `VERIFIED`, der Test fügt x erneut ein, Bestandsaufnahme: x ohne Vorlage entfernt; nach dem Ende der Schutzmaßnahme: Abweichung. Entzug der Schutzmaßnahme `VERIFIED`, sie lebt weiter, sonst keine Abweichung: `inSync` wahr, und eine Ablösung mit geänderter Klasse gelingt. `onLastDemand = DISABLE` und eine Schutzmaßnahme mit `DISABLE`: je genau ein `DISABLE`, `VERIFIED`; von Hand wieder aktiviert nach dem letzten Bedarf: Abweichung mit `activeDiffers` und ohne `presenceDiffers`; Ressource gelöscht: umgekehrt. Feld mit `UNION`, `secret` und `grants` unter der Sperre der Bindung, ein Eintrag entfällt: `HELD`, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` ohne Wert, nach dem Ende geschrieben. Bestätigtes Mitglied entfällt nach einem Wechsel des Zugangs und ist unsichtbar: ein Aufruf, erst danach `VERIFIED`. `RETAIN`, letzter Bedarf entfällt, alles bestätigt: kein Aufruf, `retireBinding` gelingt. `RETAIN`, letzter Bedarf entfällt, a und b bestätigt, danach neuer Bedarf allein mit b, mit Vollständigkeitsbeleg: a entfernt ohne Vorlage. Anlage dauerhaft gescheitert und verworfen, letzter Bedarf entfällt bei `RETAIN`: kein Löschauftrag, `retireBinding` gelingt. Ablösung mit umbenanntem Feld, ein bestätigter Eintrag fehlt im Ziel: Abweichung, kein Aufruf. Entzug mit `DISCARD` verworfen: `retireBinding` `BINDING_IN_USE`. Löschen einer Klasse mit `absenceGrants`, x von Hand eingefügt: x beim Leeren entfernt. Unter der Erweiterungssperre und `RESTORE`: x entfernt, b erst danach. Restore mit Angabe, Sicherung führt a als bestätigt, im Ziel fehlt es: kein Aufruf für a; nach `RESTORE` `HELD` bis zur Freigabe; ein Entzug läuft sofort. `iam` mit `REPORT_ONLY` und neuem Auftrag: Differenz zum ganzen Soll wie bisher |

**SPEC-682 Nr. 2,** neuer Fall:

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-12` | `REMOVE_MEMBER` und `ADD_MEMBER` für je ein Mitglied, während im Ziel ein anderes früheres Mitglied fehlt und ein fremdes zusätzlich steht; mit `VERSION_TAG` außerdem eine Änderung zwischen Lesen und Schreiben | Allein das genannte Mitglied ändert sich. Bei der zwischenzeitlichen Änderung wird nicht geschrieben oder neu gelesen; das inzwischen entfernte Mitglied kehrt nicht zurück |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Ablauf, zwei Sätze: „Ein Auftrag führt allein aus, was die
Fachdomäne geändert hat; was im Ziel davon unabhängig abweicht, legt die Bibliothek ihr zur Entscheidung vor. Für die
Fachdomäne `iam` stellt jeder Auftrag den ganzen Sollzustand her.“

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Keine stille Rückkehr | Operationen aus Soll gegen Istzustand | `PRV-CT-98` |
| Ganze Werte | geschrieben wird das Soll; geschrieben wird die Schnittmenge von Ist und Soll, sodass x verschwindet | `PRV-CT-98`, `PRV-CT-100` |
| Verifikation des Teils | einschränkender Auftrag verlangt das ganze Soll; Teil ungeprüft `VERIFIED`; `inSync` trotz Abweichung | `PRV-CT-98` |
| Geschuldetes bleibt | Operationen allein aus zwei Sollversionen; Stand mit dem Auftrag verworfen | `PRV-CT-99` |
| Ende des Entzugs | ein Lesen unter der Schreibsperre ändert den Stand; „zu entfernen“ endet mit dem ersten Lesen | `PRV-CT-99` |
| Nie bestätigt | Fehlendes immer als Abweichung | `PRV-CT-99` |
| Aktivsein | wird nicht geführt; steht als `presenceDiffers` | `PRV-CT-102` |
| Einzelwert | `RESTRICT` schreibt ein leeres Feld | `PRV-CT-100` |
| Geheimes Listenfeld | kein Auftrag beim Entfall eines Eintrags; unter einer Sperre ohne Meldung | `PRV-CT-100`, `PRV-CT-102` |
| Wechsel des Zugangs | unsichtbarer Inhalt beendet „zu entfernen“ | `PRV-CT-102` |
| Eine Rückführung unter der Erweiterungssperre | legt einen erweiternden Auftrag an | `PRV-CT-102` |
| Letzter Bedarf mit `RETAIN` | bestätigte Inhalte gelten als entfallen; Bestätigtes gilt auch nach einem neuen Bedarf als verlangt; die nie hergestellte Anwesenheit ist zu entfernen | `PRV-CT-102` |
| Lebende Schutzmaßnahme | der Inhalt bleibt nach `VERIFIED` zu entfernen | `PRV-CT-102` |
| Ablösung und Stilllegung | Stand unter dem alten Feldnamen verloren; Stilllegung trotz zu entfernendem Inhalt | `PRV-CT-102` |
| Fehlende Ressource | Anlage durch einen Auftrag ohne `RESTORE` | `PRV-CT-99` |
| Leerer Rest | letzter Eintrag entfernt, obwohl das Soll nicht leer ist; auch bei leerem Soll nicht entfernt | `PRV-CT-99` |
| Ganzer Entfall | von Hand Geändertes oder Eingefügtes bleibt stehen | `PRV-CT-99`, `PRV-CT-102` |
| Antworten | `RESTRICT` wie `RESTORE`; `RESTORE` geht mit neuer Sollversion verloren; `REPORT_ONLY` gilt über die Sollversion hinaus | `PRV-CT-98`, `PRV-CT-100` |
| Scheitern der Vorlage | Auftrag bricht ab; gilt als `RESTORE` | `PRV-CT-100` |
| Angaben | fehlend und zusätzlich vertauscht; Richtung statt `UNKNOWN` geraten; Name im Audit | `PRV-CT-100` |
| Unbekannter Ausgang | alter Inhalt erneut gesendet; neuer Inhalt mit altem Schlüssel | `PRV-CT-101` |
| Schutz und Restore | Schutzmaßnahme wartet auf Antwort; die Maßnahme wirkt nur in ihrer ersten Sollversion; Rückführung unter der Restore-Sperre läuft | `PRV-CT-102` |
| `iam` | neue Regel gilt auch dort | `PRV-CT-102` |
| Connector | schreibt eine gemerkte Liste; schreibt trotz geändertem Stand | `PTC-CT-12` |

**Gesucht nach** `Drift`, `DriftHandler`, `REPORT_ONLY`, `RESTORE`, `DRIFT_DETECTED`, `VERIFIED`,
`VERIFICATION_MISMATCH`, „vollständigen freigegebenen Sollzustand“, „Differenz zum Sollzustand“, `ADD_MEMBER`,
`WriteOperation`. Gelesen und mit ihrem Ausgang: `SPEC-675` Nr. 5 und 7, `SPEC-677` Nr. 1 (Satz zu den Aufträgen je Art
und f)), Nr. 3 und 4, `SPEC-678` Nr. 1, `SPEC-679` Nr. 1 bis 3, `SPEC-682` — geändert; `SPEC-675` Nr. 2 b) — bleibt, Nr.
7 a) sagt, was nach dem letzten Bedarf gilt; `SPEC-677` Nr. 1 a) bis e) — bleiben, Nr. 7 b) sagt, woraus die Operationen
folgen; `SPEC-677` Nr. 2 e), letzter Teil zur nachgewiesenen Abwesenheit — bleibt, dort ist der Sollzustand vollständig
erfüllt; `SPEC-676` Nr. 1 e) — bleibt, „sein Fehlen ist keine Abweichung“ gilt weiter für Zurückgehaltenes; `SPEC-676`
Nr. 3 und `SPEC-680` — bleiben; `SPEC-681` — Zeile `PROTECTIVE_MEASURE_BLOCKED` ergänzt, `DRIFT_DETECTED` besteht;
`SPEC-138` Nr. 3 bis 7, `SPEC-182`, `SPEC-450` Nr. 8 und `SPEC-988` — bleiben, sie gelten `iam`.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet, dass sie dieselbe Antwort je Sollversion immer wieder geben muss und das stört, oder
ein Zugang kehrte ohne `RESTORE` in ein Ziel zurück, jeweils festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open PAM | — |
| 2026-12-23 | Review eingearbeitet (F-1 bis F-9) und an die übernommenen Entscheidungen angeglichen. Vom Wortlaut des Berichts weichen ab: F-1 (Vorrang der Regel zum Wechsel des Zugangs), F-2 (`activeDiffers`), F-5 (Einschränkung auf Felder ohne `secret`, Meldung unter einer Sperre), F-6 („auch ohne Auftrag“), F-8 (Fortbestand bestätigter Inhalte nach dem letzten Bedarf) | [Bericht](../../reviews/2026-12-23-adr-0173-review.md) |
| 2026-12-23 | F-10 bis F-12 der Nachschau im Wortlaut übernommen; Frage an den Operator nennt die Wirkung auf die Abnahme | [Bericht](../../reviews/2026-12-23-adr-0173-review.md) |
| 2026-12-23 | Accepted durch den Operator, samt der vorgelegten Lesart | „Entscheidung“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
