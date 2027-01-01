# Review-Report: slice-791 — 2026-12-31 · Verifikation

**Review-Art:** Verifikation gegen DoD, Plan und Spezifikation nach Modul 11

**Gegenstand:** `slice-791`, Stand `693f69653`, Diff ab `7dfc922c7`

**Skill:** `.claude/agents/verifier.md` @ `693f69653` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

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

**Eingangs-Kontext:**

- Plan von `slice-791` §§1 bis 8, Review-Report vom 2026-12-31 mit F-1
- SPEC-300 Nr. 5 bis 7, SPEC-441 Nr. 1, 4, 7 a) und 8, SPEC-443 Nr. 2, SPEC-480 Nr. 6 f), SPEC-542 Anm. 10 Nr. 6 und 7
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- Protokolle des Implementers zu `make gates` und `make integration-test`

F-1 schließt der Implementer nach diesem Stand. Der Punkt ist hier nicht erneut gemessen.

---

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Eine Prüfung (H1, H2) | bestätigt | `CheckedStores.kt` liegt in `blf-model`, die Engine nutzt es allein über Importe. Eigene Mutationen an beiden Zellen rot. |
| Prozess und Sicherheit (V1 bis V4, S1 bis S4) | bestätigt | Jede Lesung aus der Aufruferliste führt über die Prüfung oder steht als Ausnahme im Plan. Rote Belege unten. |
| Jede Zelle mit Fall und roter Mutation | bestätigt bis auf F-1 | Tabelle unten. Offen ist der Vergleich von Text und Ursache bei S1 und S2. |
| Satztabelle | bestätigt mit V-1 | Jeder genannte Ausgang hat seinen Fall. |
| `@spec` und Matrix | bestätigt | Die Zuwächse der Matrix stimmen mit den neuen Tags überein: SPEC-300 13, SPEC-441 17, SPEC-480 11. |
| `make stempel-check` | bestätigt für `693f69653` | Hashes der drei Integrations- und zwei Generator-Einheiten nachgerechnet, alle gleich ihrem Stempel. `stempel.sh check` mit den Klassenlisten des Laufs: Exit 0. Nach F-1 erneut nötig (V-2). |
| E2E bei Auslöser, Angaben je Lauf | entfällt | Kein Auslöser, siehe unten. |
| `make gates` | bestätigt für `693f69653` | Protokoll mit Exit 0. Der Nachweis nennt den Commit und denselben Tree. Nach F-1 erneut nötig. |
| Review | bestätigt | Report vom 2026-12-31, kein blockierender Befund |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure. Die Paarungen prüft die Wellen-Closure. |

**Einstufung.** Beide Liefer-Punkte sind sicherheitskritisch: Geschützt ist die Trennung der Mandanten, ihre Verletzung
gäbe fremde Werte oder Wiedergaben preis oder bestätigte einen fremden Schlüsselnachweis. Die Verifikation hat die
Rot-Belege deshalb um eigene ergänzt.

## Eigene Proben

Wegwerfkopie von `693f69653`, gezielte Klassen auf JDK 21, je Lauf höchstens 6 GiB. Ohne Änderung waren alle grün.

| Zelle | Änderung | Rot |
|---|---|---|
| H1 | Versionsherkunft reicht fremde Versionen durch | Fall zur fremden Version neben eigenen |
| H2 | Relation nach Kennung ungeprüft | Fall zur fremden Relation in `StoreAnswersTest` |
| V1 | fremdes gesperrtes Objekt endet als Portausfall statt wie ein fehlendes | Fall zur Sperre, am Text der Abweisung |
| V4 | `aggregateVersion` aus der ungeprüften Zeile | Fall zum fremden Objekt, 77 statt 1 |
| S1, S1a | Prozess erhält die Aufzeichnung ungeprüft | Fälle zu fremder und zu falscher Aufzeichnung |
| S1a | Digest auch beim Systemaufrufer verlangt | Fall zum wertgleichen Schlüssel |
| S1a | Schlüssel nach Referenz verglichen | Fall zum wertgleichen Schlüssel |
| S2 | gefilterte Länge entscheidet über das Ende | Fall zu gemischter und fremder Seite, vier weitere |
| S2b, S2c | weder Seitengrenze noch Fortschritt geprüft | Fälle zur Wiederkehr, zum Treffer vor dem Cursor und zur Überlänge |
| S2d | Treffer vor der Prüfung auf Wiederholung | alle vier Fälle zu wiederholten Kennungen |
| S3, S3a | allein `read` ungeprüft | beide Fälle der Rückführung, je an `read` |
| S4 | mit einer fremden Version fallen auch eigene weg | Fall zur Zählung, an der Lage neben eigenen |

V2, V3, V1a bis V4a und S4a tragen die roten Läufe des Reviews. S1b und S2a gehören zu F-1. Dass eine fehlende oder
geänderte Meldung rot wird, ist am Code der Fälle gelesen, nicht gemessen.

## Lesungen gegen Spezifikation

- **Vollständigkeit:** Die Suche nach Speicheraufrufen in `blf-process` und `blf-security` ergibt keinen Aufrufer, der
  im Plan fehlt. Ohne Mandanten bleiben `typeOf`, `ObjectEntry` und `Record`; das ist die Grenze aus SPEC-300 Nr. 5.
- **`EMIT_EVENT` ohne festen Typ:** `typeOf` kann den Typ eines fremden Objekts nennen. Die folgende Lesung verwirft das
  Objekt, das Ereignis trägt weder Typ noch Version. Der Fall belegt beide Wege.
- **Wie eine unbenutzte Kennung:** V1 bis V4, S3 und S4 vergleichen mit der Antwort bei fehlender Zeile, nicht mit einem
  festen Wert allein.
- **Vertragswidrig:** Der Mandant wird vor Kennung, Typ und Folge geprüft. Eine fremde Zeile mit falscher Kennung ist
  damit verworfen und kein Portausfall, wie SPEC-441 Nr. 1 a) es trennt.
- **Schlüsselnachweis:** Kein Lesefehler ergibt „aufgezeichnet“. Das hält SPEC-480 Nr. 6 f) (2).

## Auslöser der E2E

Keiner. Der Diff ändert allein Kotlin-Dateien unter `blf/`, `docs/`, `harness/` und `stempel/`. Er berührt weder
`referenzanwendung/` noch `referenzanwendung-typen/`, keine Build-Datei und kein Skript unter `tools/repo/`. Nach
SPEC-542 Anm. 10 Nr. 6 b) fährt die Closure kein E2E-Target. Auch der Zusatzlauf vor dem Review war nicht verlangt.

## Plan gegen Diff

| Teil | Ergebnis |
|---|---|
| Move `dc692439b` | rein: eine Datei, Ähnlichkeit 100 %, keine Zeile geändert |
| Dateitabellen A und B | alle Hauptcode-Dateien im Diff und umgekehrt; `soll.tsv` unverändert, wie der Plan sagt |
| Out-of-Scope | eingehalten: kein IAM-Modul, keine Lesesicht der Policy, keine Neuberechnung, keine Prüfung der Kette. In `blf-policy` ändert sich allein der Loggername eines Testhelfers. |
| DoD gegen Out-of-Scope | Keine Zeile sagt zu, was §1 oder ein Vorgänger ausschließt. |
| Sensorangaben | `harness/README.md` und `harness/sensors/test.md` beschreiben die gebauten Fälle. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Neue Fälle tragen Tags zu SPEC-401 Nr. 4 a) (5) und g), SPEC-465 Nr. 4, SPEC-241 Nr. 2 b) und SPEC-441 Nr. 4 f) (1). Die Satztabelle führt keinen dieser Sätze, der Kopf die ersten drei Abschnitte nicht. | Plan §2, Zeile zur Satztabelle | Plan von `slice-791` · „**Satztabelle:**“ | nein | Satz mit Fall fehlt in der Satztabelle |
| V-2 | INFO | Die Stempel der drei Integrationseinheiten hängen an den Testquellen von `blf-testing`. Eine Änderung an `ForeignCommandRecordTest.kt` macht alle drei ungültig (nachgerechnet). Mit dem Commit zu F-1 gelten sie nicht mehr. | SPEC-542 Anm. 10 Nr. 6 a) | `stempel/` · „einheit integration-blf-persistence-postgresql-jdk21“ | ja — `make stempel-check` | Stempel nach Nacharbeit ungültig |

`die Huelle entsteht einmal und reicht record durch` trägt keinen Tag. Das ist kein Befund: Der Fall prüft den Aufbau
der Hülle, keine Festlegung, und bekommt dann keinen
([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5).

## Offen bis zur Closure

- Commit zu F-1 und Übernahme beider Reports; V-1 im Plan nachziehen.
- Danach `make integration-test`, `make spec-abdeckung`, die Stempel und `make gates` am Stand für `main`.
  `make stempel-check` darf keine Integrations- oder Generator-Einheit nennen; das ist dort neu zu bestätigen.
- §7 mit Lerneintrag, Finding-Klassen und Register, Vermerk „kein Auslöser“ zu den beiden E2E-Zeilen, Ausgang beider
  Risiken aus §6, Häkchen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Satz mit Fall fehlt in der Satztabelle · Stempel nach Nacharbeit ungültig

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte sind erfüllt. Der Slice ist erst mit F-1 und den offenen Zeilen fertig.

**Übergabe:** V-1 und V-2 gehen an den Implementer, die Klassen in §7.
