# ADR-0091: Signaturstand der Ports als Textstand aus dem Quelltext

**Status:** Accepted

**Datum:** 2026-12-03

**Autor:** Claude Code (Architect, w1)

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[ADR-0067](0067-port-module-und-domain-modelle.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-532`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) verlangt, dass jeder Port,
Driving wie Driven, öffentlich, dokumentiert und versioniert ist, damit ein Anwender einen eigenen Adapter gegen ihn
baut. [`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) vergleicht die
öffentlichen APIs „gegen die letzte freigegebene Version“. Eine noch nicht freigegebene Erstversion hat keine solche
Referenz, und die Spezifikation nennt keine fiktive
([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)). Dazwischen liegt die Zeit, in
der Adapter parallel gegen die Ports bauen, die [ADR-0067](0067-port-module-und-domain-modelle.md) in `blf-api` und
`open-iam-api` ablegt: Ändert sich dort eine Signatur, merkt es der Adapter-Bau erst am Übersetzen, und das Review sieht
die Änderung nur, wenn es die Quelle liest.

Ein abgelegter Signaturstand der Ports hatte in der Spezifikation weder Form, Ort und Ableitung noch eine Prüfung
gegen den Quelltext. Er ersetzt nicht, was
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) zusagen
(Versionierung, Kompatibilität); er macht allein die Änderung eines Ports im Diff sichtbar, bis der ABI-Vergleich eine
Referenz hat.

Annahmen: Die Port-Module sind klein (Deklarationen, kaum Umsetzung), ein Lauf über ihre Quellen kostet Millisekunden;
das Repository setzt für Skripte allein Werkzeuge der Inventare voraus (`awk`, `sed`, `sort`, `diff`); eine Entscheidung
über ein ABI-Werkzeug für das Release ist nicht Gegenstand (sie folgt mit dem Release-Gate).

## Entscheidung

Wir wählen **einen Textstand, den ein Skript aus dem Quelltext der beiden Port-Module ableitet** (Option E):

1. **Ort und Inhalt:** Die Datei `tools/repo/ports/signaturstand.txt` trägt den normalisierten Text der Hauptquellen von
   `blf-api` und `open-iam-api`: ohne Kommentare, nicht öffentliche Deklarationen und Funktionsrümpfe, mit Importen,
   Annotationen, allen öffentlichen Deklarationen, ihren Operationen und den Typen ihrer Signaturen
   ([`SPEC-532`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Nr. 2 und 3).
2. **Erzeugung:** Ein Skript des Repositories leitet sie ab, ohne Compiler, Docker und Netz; von Hand wird sie nicht
   geschrieben (`SPEC-532` Nr. 4).
3. **Prüfung:** `make port-signaturen-check` leitet den Stand neu ab und vergleicht ihn Byte für Byte; Exit `0`, `1`
   bei Abweichung, `2` bei Werkzeugfehler. Er läuft in `make gates`, ohne Stempel, und fährt vorher eine Selbstprobe mit
   den Fällen `SIG-01` bis `SIG-08` (`SPEC-532` Nr. 5 und 8).
4. **Nachziehen:** `make port-signaturen-schreiben` schreibt den Stand; ein Commit, der einen Port ändert, enthält die
   geänderte Datei (`SPEC-532` Nr. 6). Der Diff der Datei ist, was das Review am Port liest.
5. **Grenze:** Der Stand ist keine Referenzversion im Sinn von `SPEC-079`, keine Kompatibilitätsaussage und kein Ersatz
   für den ABI-Vergleich des Release-Gates. Eine Ausnahme gibt es nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ablegen; die Referenz entsteht mit dem ersten Release | Keine Arbeit; kein zweiter Vergleich neben `SPEC-079` | Adapter bauen gegen Ports, deren Änderung niemand im Diff sieht; die Bedingung des Meilensteins entfällt ohne Ersatz |
| B — Binary-Compatibility-Validator (Gradle-Plugin, `.api`-Dateien je Modul) | Binärform, Kotlin-Metadaten; derselbe Weg wie später der ABI-Vergleich | Neue Abhängigkeit mit Prüfsumme und Herkunft ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)); das Gate hängt an der Übersetzung; nimmt die Wahl des ABI-Werkzeugs für das Release vorweg |
| C — `javap`-Abzug der übersetzten Klassen | JDK ist gepinnt; keine neue Abhängigkeit | Braucht Übersetzung; Kotlin-Nullbarkeit und Standardwerte fehlen im Abzug; Ausgabe hängt an der JDK-Version |
| D — Reflexionstest in `make test`, Stand als Testressource | Die Stempel je Test-Task greifen | Schreiben des Standes aus dem Test heraus ist im leeren Arbeitsverzeichnis des Laufs nicht vorgesehen; Kotlin-Nullbarkeit fehlt wie bei C |
| **E — Textstand aus dem Quelltext, Skript mit Selbstprobe (gewählt)** | Kein Build, kein Netz, Millisekunden; Kotlin-getreu (Nullbarkeit, Standardwerte, `suspend`); jede Änderung eines Ports steht als Zeile im Diff | Textverfahren, kein Parser: Fehlalarm bei geändertem Ausdruck oder umgeordneten Operationen; Binärform und Metadaten sieht er nicht |

## Konsequenzen

- Positiv: Adapter-Sessions bauen gegen einen sichtbaren Stand; eine Änderung an einem Port ohne Nachziehen färbt
  `make gates` rot, und das Review liest den Diff statt die Quelle.
- Positiv: Der Stand bindet kein Werkzeug des Release-Gates; die Wahl des ABI-Werkzeugs bleibt offen.
- Negativ: Ein Fehlalarm (Umbruch, neuer Import, geänderter Ausdruck nach `=`, umgeordnete Operationen) kostet einen
  Lauf von `make port-signaturen-schreiben`. Akzeptiert: Er ist billiger als ein Parser; Trigger: der dritte
  Fehlalarm, der ein Review beschäftigt hat.
- Negativ: Der Stand sieht Binärform und Kotlin-Metadaten nicht, und nicht, wohin ein Name zeigt (ein umgelenkter Import
  steht als Zeile im Stand, der Inhalt des Typs dahinter nicht). Akzeptiert: Das prüft ab dem ersten Release der
  ABI-Vergleich (`SPEC-079`); davor trägt ein Adapter-Bau diesen Mangel nicht, weil er aus dem Quelltext übersetzt.
- Negativ: Die Pflichtfälle `SIG-01` bis `SIG-08` sind die Selbstprobe des Skripts und laufen bei jedem Aufruf, nicht
  als Fixture-Satz mit Stempel. [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) machte ihn zur
  Einheit; die Abweichung ist gewollt, wie bei der Selbstprobe der Hash-Funktion (ADR-0070 Nr. 5). Akzeptiert: Der Lauf
  kostet Millisekunden, eine Einheit brächte Stempel, Eintrag in `SPEC-513` Anm. 6 und ein Target für nichts.
  Trigger: Die Selbstprobe braucht mehr als eine Sekunde; dann wird sie Fixture-Satz nach ADR-0070.
- Folgepflicht: Das Skript, die Targets in `repo.mk`, die Zeile in `harness/README.md` §Sensors und die Einträge der
  Inventare (`diff`, `awk`, `sed`, `sort` nennen das Skript als Kontext) im selben Commit wie der erste Stand.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Skript mit `awk` und `diff` | Der Stand gleicht der Ableitung aus dem Quelltext der Port-Module; die Pflichtfälle `SIG-01` bis `SIG-08` bestehen | `make port-signaturen-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der ABI-Vergleich des Release-Gates beide Port-Module erfasst und ein erstes Release vorliegt: bestätigen, dass der
  Stand als Review-Hilfe bleibt, oder ihn ablösen (Messgröße: das erste Release);
- eine Änderung an einem Port den Stand nicht berührt hat und einen Adapter-Bau gebrochen hat (Messgröße: ein Fall);
- der dritte Fehlalarm ein Review beschäftigt hat.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |
| 2026-12-03 | Proposed, überarbeitet nach dem Zweitlesen (Form des Stands, Selbstprobe, Bezug) | — |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
