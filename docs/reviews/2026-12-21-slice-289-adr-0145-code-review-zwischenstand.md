# Review-Report: slice-289 — Produktzwischenstand — 2026-12-21

**Review-Art:** Code-Review gegen freigegebenen Plan, Spezifikation und Konventionen.

**Gegenstand:** `e09d3d123ef43e2476cfe780479b269060f3278f`, konstruktive Produktergänzung seit
`45e580ce1` einschließlich der integrierten Standwahl-Zusammenschaltung.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §3, angenommener konstruktiver Bauweg und R2b in `45e580ce1`.
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  SPEC-005 Nr. 7, SPEC-440 Nr. 6 g), SPEC-441 Nr. 3 a) (2), SPEC-282 Nr. 4, SPEC-082,
  SPEC-386 Nr. 6, SPEC-401 Nr. 4 f), SPEC-463, ARC-004 und ARC-025.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), AGENTS.md §§3–6.
- Gelesen über `git show`, `git diff` und eigenständige Kopie des angegebenen Commits. Die Implementer-Meldung nennt
  `make test` erfolgreich auf beiden JDKs. Dieses Review ist statisch. Die ergänzte Struktur-Fitness und die
  abschließenden Broker-/Restore-Träger werden im weiteren Verlauf desselben Reviews am eingefrorenen Stand gelesen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der neutrale neue Reentry-Fall beobachtet nach allen drei Erwerbsmodi den unveränderten Zählerstand. Er beobachtet den Erhalt der zuvor gehaltenen Ausschließlichkeit beim erneuten geteilten Erwerb noch nicht. | SPEC-441 Nr. 3 a) (2), [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Entscheidung 3 | `CounterStoreContract.sharedReentry` | ja — `make contract-test` mit neutralem Lock-Halterbeleg | Fehlendes Zustandsorakel einer Sperrzusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Katalog und Teilnahme | `CatalogPublicationProof` bezieht die Definitionen aller tatsächlich aktiven Fremdpakete, die exakt gebundenen historischen Zeugen und die einmal gelesenen unveränderlichen Deklarationen. `PublicationParticipation` hält den tatsächlichen Teilnehmer. `RegularPublication` führt Paketautorität, Stand, Zeitpunkt, Actor, Ursachen und Aufträge. Der gebundene Teilnehmer erhält auch Publikationen mit leeren Prozess- und Abbruchlisten. Die separate Modellaktivierung hält ihren bisherigen Pfad. |
| Persistenter Wirkbeginn und Festlegung | `ProcessActivation` prüft vollständige, nach Paket gebundene Vor- und Nachzustände über Seitengrenze, Schlüsselmenge und tatsächliche Zählung. `ProcessStateFacts` berechnet die erwarteten Wirkbeginne und je unterschiedlicher Abbruch-ID eine Festlegung. Der tatsächliche Ursprung wird gespeichert. Der Gruppenabschluss ändert das Abarbeitungsfeld, und das früheste passende Sequenzintervall bestimmt den tatsächlichen Abbruch-Actor. Der spätere Auditzeitpunkt wird getrennt von der Uhr gelesen. |
| Sequenz und Lesung | `RegularPackageStands.activatedSequence` liest tatsächliche Lifecycle- und Receipt-Werte mit vollständigem Schlüssel im Mandanten-Scope. Die pure Relation trennt die drei Ausgänge. Der neutrale neue RecordStore-Fall prüft die numerische offene Untergrenze mit Präfix, erste Zeile, nächste Seite und leeren Bereich. |
| Zustandsübergabe und Ausführung | `ProcessStart.NewStart` verwendet gebundenen Stand und Trigger mit Wirkbeginn. `ContinueProcess` hält gelesene Instanz, gebundene Definition, die konkrete Tx-Autorität und die erneut bestimmte Disposition. Schritte, wartende Fortschritte, Kandidatenausführung und Folgeinstanz konsumieren den jeweiligen Kontext. Die gebilligte vorgelagerte Inhaltslesung und der digestgebundene Inhaltscache sind beibehalten. Die normalen Wirkungseingänge und die spezialisierten Fehler-, Abbruch- und Versandfelder sind im Produkt getrennt. |
| Sperre und Brokerbindung | `PackageLockAuthority` hält die tatsächliche Tx, Mandanten- und Paketbindung nach dem erfolgreichen Zählererwerb. Die reguläre Aktivierung hält die exklusive Paketbindung, Schrittausführung und fällige Übernahme die geteilte. Die tatsächliche Referenzkomposition erwirbt die Rights-Sperre der Prozessrolle in `beforeTrace` vor der Nachrichtenprüfung und bindet im Prozesseingang dieselbe Tx erneut. Der statische Produktpfad entspricht der vorgesehenen Reihenfolge. F-1 betrifft das zusätzliche Portorakel. |
| Altbestandseinrichtung | `PostgresProcessActivationUpgrade` leitet die erwarteten Tabellen aus der eigenen Modulressource ab. Die geschlossene Java-Parserform vergleicht den vollständigen konsumierten Text mit dieser Struktur. `ProcessActivationInstallation` prüft und zählt den unter Sperre gelesenen Altbestand vor Erstellung und konsumiert den geprüften CREATE-Wert in derselben JDBC-Transaktion. Normale Stopplagen und Rollback sind im bestehenden JDBC-/PG-Träger beobachtbar. |
| Konventionen | Keine zusätzliche Abhängigkeitsfreigabe, Inline-Suppression oder Gate-Schwellenlockerung im geprüften Produktumfang festgestellt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlendes Zustandsorakel einer Sperrzusage.

## Verdikt

Zwischenstand des Code-Reviews. Kein fachlicher Produktfehler im geprüften Stand bestätigt. F-1 wurde an den
Implementer zur Ergänzung im selben Slice gemeldet. Die abschließende statische Beurteilung der Struktur-Fitness,
der noch ungeprüften abschließenden Träger und die unabhängige DoD-Verifikation stehen aus.
