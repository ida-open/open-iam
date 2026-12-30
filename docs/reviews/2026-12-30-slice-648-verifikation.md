# Verifikation von slice-648 am 30.12.2026

**Review-Art:** Unabhängige Prüfung der DoD, der Entscheidungen und des gebauten Umfangs.

**Gegenstand:** Eigener Archivabzug des Zweigs `slice-648` mit Git-Baum
`64a22ea18f12dfa92672b1b4175b8157e3adf5e9` gegen `f83995433` auf `main`.
Seit der vierten Nachschau enthält der Merge nur drei Dokumentänderungen zu slice-304.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Plan von slice-648, Planreview, Grenzen von slice-641, slice-651, slice-787 und slice-312,
  Übergabe und vier Ergänzungen, Code-Review und vier Nachschauen, Git-Diff, Laufprotokolle,
  Gegenproben, JUnit-Berichte, Stempel und Fallliste.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-004, ARC-086, ARC-087,
  SPEC-123, SPEC-124, SPEC-401 Nr. 1 a), 3 und 4, SPEC-402 Nr. 7 d) und e), SPEC-441 Nr. 4 f),
  SPEC-457 Nr. 5 und 6, SPEC-462 Nr. 3 und 4, SPEC-542 Anm. 10.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md), für die Belege
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
  AGENTS.md §§3–6, `harness/README.md`, `.claude/commands/implement-slice.md` Schritte 17 bis 22.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Z5 setzt als Rollenkennung die offene Kopie des Maximums ein. Der Mutant liest dafür am gesperrten Stand den Text „6“ und erreicht im Double die Vorbereitung, obwohl das Befehlsfeld eine UUID verlangt. | SPEC-401 Nr. 1 a), Nr. 4 a) (5), SPEC-462 Nr. 4, Implementierung Schritt 18 | `ProcessRevocationTest.kt` · „die Rolle des Entzugs darf nicht aus einer offenen Position stammen“ | nein, das Double wertet die Identität aus und prüft die Rollenkennung nicht | Pflichtfall mit unzulässigem Feldwert |
| V-2 | LOW | Die Dateitabelle führt die neu angelegte Datei unter `update`. | Implementierung Schritt 17 | Plan slice-648 §3 · „OpenRoutes.kt“, „OpenRevocations.kt“ | nein, Abgleich mit dem Dateistatus im Diff | Änderungsart im Plan abweichend |

## Abgleich mit Plan und DoD

**Entzug.** Die Auswahl in `ProcessStandwahl.chooseOpen` prüft N vor der Suche nach einem
vorzubereitenden Entzug. Die Suche läuft einmal in der Reihenfolge des Graphen. `OpenRevocations` führt
die erreichbaren Wege und die Teilmenge ohne ausstehende Wirkung getrennt. Der erste passende Weg je Ziel
folgt der Reihenfolge der Verzweigungen. `ProcessCommandStep.revoke` prüft die Bindung der Vorbereitung an
Schritt, Instanz und Transaktion. Bei `NO_EFFECT` folgt der nächste Entzug. Eine Abweisung beendet die Suche.
Beim Wegwechsel bleiben die vorbereiteten Befehle ohne Wirkung. Der fällige Aufruf wählt neu.
Die Auswahl schließt Befehle mit offenen Feldern aus. Für diese Grenze bleibt der Nachweis V-1 offen.

**Audit bestätigt.** Wahl und Ausführung verwenden `REVOKED_IN_DOUBT` mit O. Die Folgekennung
steht allein bei der Anlage. Der Fehlerabschluss mit Abweisung hält die beiden Ereignisse getrennt.
Das Auswahlobjekt enthält allein die technischen Angaben. Die Probe auf ein zusätzliches Wertfeld,
der geänderte bisherige Hash und ein nachrangiger Auswahlgrund verfehlen je ihr Orakel.

**Schnitt.** §1 und die Satztabelle begrenzen beide Lieferpunkte auf offene direkte Eingaben.
Z10 bis Z12 liegen nach dem Planreview in slice-790. Das umfasst auch die ältere Zuordnung von Z11
aus slice-651. Die Prüfung hinter `INVOKE_ACTIVITY` liegt in slice-297. Offene berechnete Attribute
und das Weiterlaufen bei einem gescheiterten Schritt bleiben bei slice-643 und slice-699.
Die Vergleiche pseudonymisierter Werte folgen slice-787. Die Anpassungen der Tests zu slice-312 und
slice-787 trennen den möglichen Entzug von der weiterhin ausbleibenden Schreibung.
Die Dateien und Module der Lieferung sind in §3 erfasst. Zur Änderungsart siehe V-2.

### Matrix und Gegenproben

| Zelle | Bestätigtes Verhalten und beobachteter Bruch |
|---|---|
| Z1 | Nach Löschung des Pfadziels und Änderung durch U zunächst Wegwechsel mit einer Folgeinstanz und dann genau ein Entzug. Der Abbruch vor dem Entzug liefert im Kern `FAILED` und im fokussierten Durchstich `FAILED, RUNNING` statt zweimal `RUNNING`. |
| Z2 | Vor dem Warteereignis fehlt jede Wirkung. Das Ergebnis hat Urheber, keine Entscheidungskennung und keine Grundlage. Nach dem Konsum zählt der weitere Urheber. Die Gegenproben treffen den Warteweg, den zweiten Auditgrund, beide fehlenden Felder und die Belege. `NOT_EVALUATED` prüft der Fall direkt am festgehaltenen Ergebnis. Der nachfolgende Schreibversuch wählt neu und scheitert. |
| Z3 | Beide Entzugsarten können zuerst wirken. Ohne erstes Ziel folgt das zweite. Vorzeitiges Anwenden, falsche Reihenfolge und ausgelassene Zielprüfung fallen auf. Bei gleichem erstem Sprungziel kehrt die später gebundene Antwort die Reihenfolge von Relation und Zuweisung um. |
| Z4 | Zwei wirkungslose Vorbereitungen führen zu `FAILED` mit `PROVENANCE_MISSING` und Folgekennung. Annahme eines fehlenden Ziels ergibt `STEPPED`. |
| Z5 | Die Kontrolle endet ohne Vorbereitung. Der Zugriff auf den heutigen Wert führt zu `STEPPED`. Seine konkrete Rollenkennung lässt den fachlichen Nachweis offen, siehe V-1. |
| Z6 | Kein vorbereiteter Schreibbefehl, auch nach abgewiesener Vergabe. Die Zulassung des Schreibbefehls fällt am Aufruf und beim dritten Urheber am Zustand auf. |
| Z7 | Feste Bedingungen bleiben fest, die erste offene Antwort bindet Wiederholungen. Die Gegenproben erreichen einen unzulässigen Entzug. |
| Z8 | Urheber allein von O oder N verhindern den eigenen Vorteil samt Abweisung im Audit. Ohne ihren Beitrag entsteht `STEPPED`. Fortsetzen nach Abweisung bereitet die Relation zusätzlich vor. Die Proben zur Engine unterscheiden direkte Lesung, Kante und Ziel vor und nach der offenen Eingabe. |
| Z9 | Auswahlgrund, Kandidat, geschlossene Feldmenge und alter Hash sind geprüft. Die drei Gegenproben treffen jeweils die zugehörige Prüfung. |
| Z13 | Eine ausstehende Meldung schließt den Entzug aus. Die Gegenprobe erreicht `STEPPED`. |
| Z14 und Z15 | Bei Abweisung oder Rückwechselsperre wirkt allein der mögliche Entzug. Ohne ihn scheitert die Instanz. Der unbeteiligte Dritte erzeugt kein Kind. Übergang ohne Rückgriff, übergangene Sperre, zusätzliches Kind und verlangte Betroffenheit fallen getrennt auf. |
| Z16 | Gleiche Werte bleiben bestimmt. Pauschales Öffnen verliert Version 4. Wiederholte Auswertung liefert 43 statt 33 Aufrufe. Die vorherige Auswahl besucht die bestätigte Wirkung 74-mal, den Schritt vor dem Widerspruch 258-mal. |
| Z17 | Ein direkter Weg genügt neben der Meldung. Zwei Wege über Meldungen genügen nicht. Eingeschränkte Ankünfte verlieren den gültigen Weg. Die direkte Ausführung prüft 32 Varianten samt sichtbaren Resultaten. |

### Nachschauen und Belege

F-1 bis F-3 und F-9 sind im geprüften Stand geschlossen. Die Auswahl hält den ausgeführten Anfang
vor Schreibung und Meldung fest. Sie nimmt bei fehlender Auswertung `otherwise` und bindet eine
offene Antwort auch bei gleichem Ziel. Das Ergebnis eines getrennten Zweigs bleibt dort.
Die letzte Gegenprobe weist zwölf rote Fälle und 38 grüne Kontrollen aus. Der zusätzliche Vergleich
über 2048 Graphen gehört nur zur Probe. F-7 ist für die wiederholten Zusammenläufe geschlossen.
Das Entscheidungsdiagramm gibt keine allgemeine lineare Speichergrenze vor.

F-4 und F-8 sind geschlossen. `OpenConditionReads` erhält die gelesenen Träger im selben Aufruf.
Die Kandidatenprüfung deckt die Lesereihenfolgen ab. Das Klassen-KDoc grenzt ihren Umfang ein.
F-5 ist in der Fallliste mit den beiden Anforderungen und den beiden technischen Kennungen zu Z1
bestätigt. F-6 ist nach Zählung der geänderten Hauptquellzeilen und `git diff --check` geschlossen.

Geprüft sind die JUnit-Ausgaben der Serien `648-mut-results`, `648-mut2-results`,
`648-reviewmutation.xml`, `648-second-mutations`, `648-second-path-mutations`,
`648-third-mutations` und `648-fourthfinal-mutations` sowie die roten Vorläufe.
Die regulären Berichte zu `ProcessRevocationTest` zeigen je JDK 37 grüne Fälle.

`648-fourthmerge.log` vom 30.12.2026, 12.19 bis 12.23 Uhr MEZ, endet mit Exit 0 für
`make -k docs-check-host test contract-test integration-test spec-abdeckung stempel-check gates`.
53 Einheiten wurden übernommen. 637 Vertragsfälle bestanden. Die drei Integrations- und zwei
Generatorstempel des Abzugs stimmen einzeln mit den fünf PASS-Hashes überein.
`make stempel-check` nennt keine Einheit ohne gültigen Stempel. Je JDK sind 3968 Formen ohne Befund.
Alle 23 Module erreichen die Untergrenze. Die Matrix enthält 4871 Fälle mit Kennung, 576 Festlegungen
ohne Nachweis und keinen Befund. Diese Verifikation nutzt die vorliegenden Laufbelege.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process` · Hauptquellen | Auswahl, Vorbereitung, Sperrbindung, Wegwechsel und Fehlerabschluss geprüft, ohne Befund |
| `blf/core/blf-engine`, `blf/ports/blf-api` | Übergabe der Urheber und Auditgrund geprüft, ohne Befund |
| `blf/testing`, `referenzanwendung` | Testkit und fokussierter Datenbankfall geprüft, ohne Befund |
| `tools/repo`, `harness`, `stempel` | Signaturen, Erweiterung der JVM-Prüfung, Sensoren und Laufbelege geprüft, ohne Befund |
| `docs/user`, `docs/developer` | Bedeutung des Grunds, Folgeinstanz und Matrix geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Pflichtfall mit unzulässigem Feldwert · Änderungsart im Plan abweichend

## Verdikt

**Merge-blockierend:** ja, V-1. Die fachliche Auswahl und das Audit sind nachvollziehbar.
Zur vollständigen Bestätigung der Matrix fehlt der typgerechte Gegenfall zu Z5.

**Übergabe:** V-1 und V-2 an den Implementer zur Korrektur und Nachverifikation.
Die vollständigen Läufe von `make e2e-embedded` und `make keycloak-e2e-embedded` stehen an der
Closure aus. Die fokussierte Datenbankprobe ist gesondert belegt. Die Berichte, der Gate-Lauf auf
`main`, die Notiz mit Lerneintrag, das Beobachtungsregister und der offene Risikoausgang bleiben
der Closure zugeordnet. Die drei Paarungen prüft die Wellen-Closure.
