# Verifikation von slice-563 am 29.12.2026

**Ergebnis.** Die drei Lieferpunkte sind auf dem Zweig `slice-563` nach der
[Nachschau](2026-12-29-slice-563-nachschau.md) belegt. Kein offener Verifikationsbefund.
Geprüft wurde der Diff ab `263fa5dc8` auf `main` bis einschließlich dieser Nachschau.
Die Verifikation nach Modul 11 umfasst den Plan §§1 bis 8, die Übergabe, die Laufprotokolle,
die Mutationen und die Grenzen der Vorgänger.

## Plan, Entscheidungen und Umsetzung

[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
Nr. 1 b), 2 b) und c) konkretisiert hier
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) sowie
[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte).
Die Satztabelle passt zu den drei Änderungen nach [ARC-004](../../spec/architecture.md#arc-004).

- **S1 bis S4.** `StandKey.Protection` trennt Typ und Mitglied. Beide Adapter führen den Schlüssel
  mandantengebunden ohne Objektbezug. Die Einrichtung erzeugt keinen Träger, die Ersatzmenge enthält allein
  `OPERATION`. Der gemeinsame Vertrag `PERS-CT-29` prüft auch Löschen, Tilgung und die erste konkurrierende
  Vereinigung. Der Teilvermerk nennt allein die Bestätigung aus slice-562. Die Signatur enthält die neue Art.
  Die vorhandene Schlüsselspalte genügt nach SPEC-441 Nr. 4 g) und Nr. 9.
- **P1 bis P4 und P7.** Beide Befehle übergeben die verlangten Mitglieder an `ProcessCommandChecks.guarded`.
  Der erste Wächter erhält die vereinigten Urheber auch bei unveränderten Werten und Kanten. Die zweite
  Lesung umfasst dieselben Schutzlagen. `ProcessProtectionTest` prüft die Abweisung des eigenen Vorteils,
  die Gegenprobe, die drei Relationsbefehle, beide unveränderten Positionen, den Entzug mit `unknown`
  und den Konflikt vor der Wiederholung. `ProcessValidationTest` prüft die Ersatzmenge bei Anlage auch an
  `$id` (SPEC-402 Nr. 7 und 8, SPEC-366 Nr. 1 a)).
- **P5 und P6.** Vor dem ersten Objektzugriff nennt der Relationsbefehl den deklarierten Quelltyp.
  Der Identitätsteilnehmer hält die geteilte Quellsperre. `IdentityMutationGuard` nennt die Verknüpfung
  der Identität als Quelle. Der Unit-Fall prüft auch Hinzufügen und Entfernen ohne Delta.
  `RelationStandPostgresTest` beobachtet beide Sperrfolgen am blockierten Datenbankprozess und prüft nach
  den Commits die Kantenmenge sowie die Gegenprobe mit der Identität allein als Ziel (SPEC-440 Nr. 5 d)).
- **A1 bis A3.** `AccessMutationParticipant.replayDeletion` liest das gesperrte Angebot und vereinigt im selben
  Transaktionskontext in jede verschiedene genannte Art. Den Fall mit zweitem Angebot und gemeinsamer Art prüfen
  der Archivstart im Speicher und der Neustart mit PostgreSQL. `ProvisioningModuleStartTest` prüft auch
  eine andere Objektart, die optionale zweite Art, die Zahl der Schreibaufrufe bei erneutem Start sowie
  den Abbruch mit unverändertem Objekt und Stand (SPEC-423 Nr. 4 b), SPEC-125 g)).

Die Basiskomposition bindet die Quelltypabfrage am Katalog und den Objektspeicher am Zugriffsteilnehmer.
In der Solltabelle ändert sich nur der Hauptkonstruktor. P1 verwendet bei Anlage den steuerbaren
Rechtevergleich. Der Durchstich belegt die Urheber der neuen Position und beide Ausgänge bei Änderung
einer bestehenden Identität. P5 und P6 nutzen eine eigene frei schreibbare Beziehung des Testtyps.

## Gegenproben und Laufbelege

Die Patches, Testausgaben und archivierten JUnit-Meldungen der Mutationen belegen die Ursachen der roten
Fälle. Geprüft wurden die Läufe `563redunit`, `563redextra`, `563redpg` und `563rede`.

| Zellen | Beobachtete Folge des Eingriffs |
|---|---|
| S1 bis S3 | Ohne Typ oder Mitglied stimmt die Attributmenge nicht. Die falsche Ersatzmenge fällt vor der Einrichtung auf. Ohne Mandantentrennung erscheint die Menge im anderen Mandanten. Beim Mitlöschen fehlt sie nach der Objektlöschung. |
| S4 | Ohne Sperre wartet die zweite Transaktion im Speicher nicht. In PostgreSQL fehlt nach den Commits ein Urheber. |
| P1 bis P3 | Ohne Lesung oder bei Bindung an einen Wächter bleibt die Abweisung aus. Bei Beschränkung auf Änderungen fehlt U an der unveränderten Kante oder beim ersten Wächter. Dort fehlt U auch bei Lesung allein des ersten Attributs. |
| P4 und P7 | Ohne unbekannte Urheber gelingt das Schreiben. Eine pauschale Sperre weist auch den Entzug ab. Ohne zweiten Blick bleibt der Konflikt aus. |
| P5 und P6 | Ohne Quelle fehlt `Link`. Das Lesen des Ziels fügt der Kante einen fremden Urheber hinzu. Ohne Sperre läuft die zweite Transaktion in beiden Reihenfolgen durch, bei verfrühter Lesung folgt `CONFLICT`. |
| A1 bis A3 | Ohne Vereinigung oder bei Beschränkung auf die erste Art fehlen `DELETION` und `unknown`. Die Zusatzproben zeigen einen Eintrag bei der Identitätslöschung und doppelte Schreibaufrufe. Bei eigener Transaktion bleibt die Lage trotz Abbruch geschrieben. |

Der [Erstbericht](2026-12-29-slice-563.md) und die Nachschau liegen vor. F-1 ist durch die Bedingung
und die Ausnahmen in der [Anleitung](../user/regelpakete.md#nachschlagen-befehle-eines-prozesses)
geschlossen. Für F-2 enthält die Fallliste je neuem Durchstich einen Anforderungstag neben dem SPEC-Tag,
davon einmal Boundary. Das entspricht den Teilzusagen nach
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
Die vollständigen Szenarien SEC-53 (l) und (m) bleiben bei slice-750 und slice-510.

Der Lauf vor dem Review ist in `563full.log` und `lauf.tsv` von `make e2e-embedded` mit sauberem Stand
der Konstruktoranpassung und Exit 0 belegt. Die 81 JUnit-Berichte enthalten 404 bestandene Fälle ohne
Auslassung. Seitdem ändern sich in den beiden Kotlin-Dateien des Durchstichs ausschließlich KDoc-Texte.
Der korrigierte Lauf von `make test contract-test integration-test spec-abdeckung stempel-check gates`
endete laut Übergabe mit Exit 0. `563reviewfix2.log` belegt 602 bestandene Vertragsfälle, 4579 Fälle mit
Kennung, keine Formbefunde, 3955 Prozessformen je JDK ohne Befund und kein Modul unter der Untergrenze.

Alle fünf Integrations- und Generatorstempel stimmen mit den PASS-Eingängen des Protokolls überein.
Der eigene Aufruf von `make stempel-check` traf im Testvorlauf auf einen schreibgeschützten Berichtspfad.
Die anschließende separate Stempelprüfung mit den bereits gelaufenen Tests und Fixtures bestätigte
ohne Build und Docker die Selbstprobe und alle Stempel. `git diff --check` blieb ohne Befund.

## Übergabe zur Closure

Die Grenzen von slice-315, slice-434, slice-561 und slice-564 bleiben gewahrt. Produktive Schreibwege der
Schutzlage, Zielentfernung und Quellen folgen in slice-786, slice-603 und slice-510. Die Bestätigung und die
Wirkung der Angebotslage an der Zugriffsschranke liegen außerhalb der drei Lieferpunkte.

Auf dem integrierten Stand stehen die Gates und die E2E-Läufe nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) aus.
Zur Closure gehören außerdem das Risiko des fehlenden Schreibwegs aus §6, die Notiz mit Lerneintrag,
der Registerausgang und die Folge-Slices. Die Wellen-Closure prüft die drei Paarungen.
