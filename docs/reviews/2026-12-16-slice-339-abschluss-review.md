# Review-Report: slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken — 2026-12-16

**Review-Art:** Code-Review mit gezielter Nachschau.

**Gegenstand:** `slice-339`. Markerschnitt `960716482` und `f65fcc1ff`, Codec `4ee7128dc`,
Nachschau auf `59b5043e4` und `5aab782c3`. Lieferdiff `aa37f7574..fd15ee96b`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-339` §1 und §3, [Spezifikation](../../spec/specification.md) mit `SPEC-001`, `SPEC-004`, `SPEC-254`,
  `SPEC-300`, `SPEC-441`, `SPEC-539` und `SPEC-542`. [Architektur](../../spec/architecture.md) `ARC-009` und `ARC-072`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 6,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- `AGENTS.md` §3.7, §3.8, §3.9 und §4. Vorherige Review-Befunde aus `slice-338` und `slice-349`.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Neutrale Meldung dem Fake zugeschrieben | §3 | Satztabelle zum Geltungsraum | ja | Trägerzuordnung |
| F-2 | MEDIUM | Ungekürzter DATETIME im Portbeleg | `SPEC-001` | Codec-Positivfall | ja | Fall schreibt Ist fest |
| F-3 | LOW | Codec-Tag nennt interne Fehlerformen | `SPEC-441` Nr. 6 i) | Codec-Fehlerfall | ja | Tag-Reichweite |

**F-1.** Im Markerstand `f65fcc1ff` führte die Unit-Spalte zu `SPEC-441` Nr. 2 g) die neutrale Fehlermeldung.
`PostgresRecalculationStandsTest` beobachtet den Bindungsauftrag, `ScopeViolation` und den leeren Mitschnitt.
`PERS-CT-18` prüft die tatsächlichen Geltungsräume und die Meldung ohne fremde Kennung.

**F-2.** `RecalculationBaselineJsonTest`, „Portable Ausgangswerte erhalten Typ Reihenfolge und leere Listen“,
band den Zeitpunkt `.123456789Z` unverändert an `SPEC-441` Nr. 6 i). Diese Stelle verweist für bestimmte
Werte auf `SPEC-001`, das für den Persistenz-Port DATETIME auf Mikrosekunden begrenzt.

**F-3.** Der Tag zu `SPEC-441` Nr. 6 i) am Fall „Ungültige Kennung Feldform und Listenelemente werden getrennt
abgewiesen“ beanspruchte die Behandlung beschädigter interner JSON-Formen als eigene Portzusage. Die Festlegung
nennt den Fehler des skalaren Ports bei einem gültigen portablen Wert.

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben in `59b5043e4`. | §3 weist Geltungsraum und neutrale Meldung dem nativen Vertrag zu. |
| F-2 | Behoben in `5aab782c3`. | Der positive Zeitpunkt verwendet `.123456Z`. |
| F-3 | Behoben in `5aab782c3`. | §3 und KDoc führen den Fall als technische Bestandsprobe. |

## Geltung der Belege

- **Berechnungsstände.** Der gebundene Modulzugriff erhält Mandant, Objekt und Paket. Die Testfälle beobachten
  Attributfolgen, leere Änderung und Konflikt bei unvollständiger Fortschreibung. `PERS-CT-25` trägt reale
  Fälle zur Wiederholung, zur Trennung der Schlüssel und zum Konflikt ohne festgeschriebene Teilwirkung.
- **Objekttilgung.** `RegistryObjectPortIntegrationTest` liest nach einem begrenzten Tilgungsschritt die
  tatsächlich entfernte Kennung. Der zugehörige Marker fehlt, der Marker des verbleibenden Objekts des ersten
  Mandanten und beide Marker des anderen Mandanten bleiben lesbar. Das Orakel setzt keine Auswahlreihenfolge
  voraus. Die Testdaten erfüllen die vorhandene Pflichtspalte des DDL-Paars `referenzschema`.
- **Codec.** Unabhängige gespeicherte Formen und Rundwege decken skalare und portable Werte ab. Zwei zulässige
  Dezimalskalierungen bleiben fachlich gleich. Position, Länge und Wiederholungen in Listen bleiben sichtbar.
  Gültiger Unicode einschließlich U+0000 und Zeichen der Zusatzebene bleibt erhalten. Unbestimmte und
  ungültige Werte haben eigene reguläre Abweisungsproben. Produktionscode und Format des Codecs sind gleich.
- **Zähler.** Die Unit-Fälle beobachten gebundene Rechte- und Paketschlüssel, Sperrmodus, Reihenfolge, Vergleich
  mit altem Stand, neue Folge und Rückgabestand. Die PostgreSQL-Verträge bleiben der Beleg für Sperrwirkung,
  Konkurrenz und physische Bereinigung. Der bestehende JDBC-Pfad bindet die aufrufende Transaktion vor jeder
  Operation. Alleinig der geteilte Rechtezugriff verwendet die bereits gehaltene Vorabsperre. Der Sitzungsweg
  in `withSharedRights` nutzt weiterhin dieselbe Verbindung und gibt die Vorabsperre frei.

Die Bereinigung behält die Mandantenbindung und reicht der zweiten Datensatzart nur das Restbudget. Die
Überlaufprobe prüft das Ausbleiben des Schreibauftrags. Der genaue Fehlertyp des Überlaufs und die technischen
Wächter des Schemaübergangs bleiben die abgegrenzten Bestandsfälle aus §3. Alle JDBC-Klassen der Persistenz
bleiben im Nenner. Die bestehende Archivausnahme und die übrigen Untergrenzen bleiben erhalten.

## Laufbelege

- 19 reguläre Unit-Methoden auf JDK 21 und 25. `make contract-test` meldet 558 PASS. Die Matrix meldet
  2240 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0 Befunde. Sie führt die native Persistenz-
  prüfung als `Einheit PASS` mit ihrem gültigen Stempel.
- `make integration-test` endete auf `d56dd991b` um 06:43 MEZ mit Exit 0. Die PostgreSQL-Stichprobe
  meldet 143 Tests in 30 Suiten ohne Fehler, Fehlschläge oder übersprungene Tests. Der Tilgungsfall ist
  namentlich grün. Der Laufhash stimmt mit dem ab `912987659` committeten Stempel überein. Alle fünf
  Integrations- und DDL-Einheiten meldeten PASS.
- `make coverage-check` misst 63,3 % Zeilen (1985/3133) und 63,6 % Zweige (1258/1976). Die bestehende
  Untergrenze der Persistenz beträgt 60 %. Der Plan auf `fd15ee96b` verlangt noch eine Anhebung. Beim
  aktuellen Nenner braucht ein Wert oberhalb von 65 % 52 zusätzlich gedeckte Zeilen. Die übrigen technischen
  Pfade halten die regulären Integrationsträger aus §3.
- `fd15ee96b` hält die beiden technischen Bestandsproben in §2 und §3 getrennt von normativen Tags. Seit
  `d56dd991b` änderten sich ausschließlich Plan, erzeugte Matrix und der frische Integrationsstempel.

Der Lieferdiff berührt keinen der E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --check` ist grün.

## Planauflage für die Closure

Der Operator hat 63,3 % bei der regelkonformen Untergrenze von 60 % für diesen Slice bestätigt. Die Formulierungen
zur Anhebung in §1, §2 und §5 auf `fd15ee96b` brauchen den bestätigten Messwert und die nächste Anhebung in der
Persistenzfolge als Träger. Die Folgerung gehört auch in die Tabellenzeile der Welle. Die Regel zur Untergrenze,
der volle Persistenznenner und das Ziel von 80 % gelten weiter. Die Planner-Closure verkörpert die Entscheidung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| PostgreSQL-Adapter · Hauptcode und Nähte | Geprüft, ohne offenen Befund. |
| Unit- und Integrationsquellen | Geprüft, ohne offenen Befund. |
| Plan, Sensoren und DDL-Träger | Geprüft, ohne offenen Befund. |
| Port- und Zusammensetzungsgrenzen | Geprüft, ohne Befund. |

## Summary

| Kategorie | Gefunden | Offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 2 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Trägerzuordnung · Fall schreibt Ist fest · Tag-Reichweite.

**Review-Urteil:** Der technische Lieferstand `fd15ee96b` ist konform. `make gates` endete um 06:52:55 MEZ
mit Exit 0. Gate-HEAD und Inhalts-Hash decken den sauberen Stand. Die Doku-Prüfung meldet 2747 Dateien und
0 Befunde. Die Stempelprüfung ist grün.

Die bestätigte Plananpassung gehört zur Planner-Closure. Die Bestätigung der DoD liegt beim unabhängigen Verifier.
