# Verifikation zu Slice 471 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-471`, veröffentlichte Anspruchsbasis `c8d9cc8703c8d093b3e02b26bf9cd98d552164dc`,
technischer Prüfstand `fdfdb0f684028727255b243421823710f818cd97`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 471 §1–3 und §5–7, Welle 011 §3 und §5. `SPEC-009` zum Versionskonflikt, `SPEC-126` zur
  Berechtigungsreihenfolge, `SPEC-249` zur Auditkette, `SPEC-542` Anm. 10 Nr. 6 und 7 und
  `SPEC-545` Anm. 12 zur Fallmatrix.
- Das Happy-Kriterium aus
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).
- Stempel, Abdeckung, Kennungen und Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Regulärer Unit-Konflikt.** Der berechtigte Aufrufer legt das Objekt als Version 1 an und
  erreicht mit einer regulären Änderung Version 2. Der folgende Aufruf mit erwarteter Version 1
  liefert `OBJECT_VERSION_CONFLICT`. Die protokollierte Frage bindet genau `object.update`
  und dieselbe Objektressource. Der unveränderte Produktpfad autorisiert die Frage vor der
  Versionsprüfung. Der Test vergleicht den vollständigen Geschäftszustand einschließlich Objekt,
  Historie, Befehlsbestand, Teilnehmerwirkung und Outbox. Der Outbox-Abgleich erfasst auch
  Mandant, Ereignis-ID, Digest, Bodybytes, Header, Trace, Ursachen und Bearbeitungszeitpunkt.
- **Native Änderung.** Der Quellabgleich bestätigt die Assertions für autoritatives Lesen von
  Version 5 mit dem gespeicherten Wert, Änderung mit erwarteter Version 5 und Rückgabe derselben
  Kennung mit Version 6. Ein weiterer Leseaufruf prüft Version 6 und das neue Attribut. Die
  PostgreSQL-Orakel im selben Test halten die Historie 1 bis 6, sechs Outbox-Digests, eine
  erfolgreiche Anlage und fünf erfolgreiche Änderungen in der Auditfolge, Wurzel, Kette
  und Hash sowie den unveränderten Identitätslebenszyklus fest. Der unveränderte Abbruchfall
  belegt Rollback bei einer Anlage im gemeinsamen Transaktionsrahmen. Die Laufbelege für die
  aktualisierte native Methode entstehen an der Closure.
- **Matrix.** Die Fallliste führt den Unit-Fall unter `SPEC-009` mit `PASS`. Die Zeile
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) `Happy`
  trägt die E2E-Zuordnung und `nicht bewertet`. Das tatsächliche Ergebnis der nativen
  Zuordnung kommt aus der konkreten JUnit-Methode und dem sauberen Laufzettel.
- **Unit-Läufe und Sensoren.** Beide JDKs führen die Konfliktmethode regulär aus. Sensorindex
  sowie die Beschreibungen für Unit und Durchstich nennen genau den beobachteten Bereich.
  Die geschärfte Durchstichbeschreibung führt Version 6 bei Rückgabe, Rücklesen und Historie.
  Auditfolge, Kette und Outbox-Digests nennt sie als eigene Orakel.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **Slice-E2E.** Der Diff unter `referenzanwendung/src/durchstich/` trifft den geschlossenen
  Auslöser. Die Closure fährt `make e2e-embedded` und `make keycloak-e2e-embedded`
  nacheinander nach dem Hauptstandsabgleich. Für `durchstichTest` gehören die aktuelle konkrete
  bestandene Methode `Identitaet anlegen und aendern bis zur Datenbank` aus
  `TEST-io.github.pt9912.openiam.referenzanwendung.DurchstichTest.xml` und der dazugehörige
  Laufzettel mit sauberem Stand, Commit und Exit 0 in §7.
- **Berichte und Closure.** Reviewer und Verifier prüfen getrennt. §7 verankert die beiden
  Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge. Die drei Paarungen prüft
  die Wellen-Closure.

Konkurrenz, Relations- und Löschfälle bleiben bei ihren eigenen Kriterien. Der separat geführte
Abweisungsfall trägt seinen Audit-Nachweis. Beide geprüften Änderungen liegen im Testquellsatz.
Die Produktpfade sind zum Anspruchsstand bytegleich.

## Messung und Laufbelege

- Der isolierte Vorablauf auf `c85b34431` endete um 14:48:27 MEZ mit Exit 0. Die offizielle reguläre
  Messung auf `e0b716bb1613bac7ca284b79d76273d8b5e780ee` endete um 14:50:55 MEZ mit Exit 0.
  Die beiden offiziellen XML-Suiten zu `ObjectComponentTest` belegen je 33 Fälle einschließlich
  der Konfliktmethode ohne Fehler, Fehlschläge oder Auslassungen.
- Auf dem offiziellen Quellstand laufen die Unit-Einheiten von `blf-engine`, `blf-policy`,
  `blf-testing` und `referenzanwendung` auf beiden JDKs tatsächlich und melden jeweils
  `PASS`. Der Kandidat enthält die acht Unit-Stempel und vier zugehörige Messdateien.
  `1ed3543d6` schärft genau eine Sensordatei. Die Unit- und Durchstichquellen bleiben bis zum
  Kandidaten bytegleich zum Quellstand.
- Das offizielle Coverage-Gate bestätigt 3.027/3.191 gedeckte Unit-Zeilen für `blf-engine`
  bei 90 % Untergrenze und 982/1.218 für `referenzanwendung` bei 80 % Untergrenze.
- Die offiziellen Vorher-/Nachher-Dateien sind bytegleich mit den Git-Matrixständen auf
  `c8d9cc870` und `fdfdb0f68`. Ein unabhängiger Zeilenvergleich des Blocks *Ohne Nachweis*
  bestätigt 502 vor und 500 nach dem Lauf. Genau `SPEC-009` und
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) `Happy`
  sind abgegangen. Die Matrix nennt 2.354 getaggte Fälle und null Formbefunde.
- Das Vollgate lief am 16. Dezember von 14:51:19 bis 14:55:58 MEZ auf dem sauberen Stand
  `fdfdb0f68` und endete mit Exit 0. Das Doku-Gate prüfte 2.802 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `61c60bb4c4c0a20982190a5e162115a1f42c81fc9057a2c930019bb7cfc29ce0`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Die drei Integrationsstempel und die zwei
  DDL-Stempel sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `fdfdb0f68`. Sie ergänzt zwei Varianten ausschließlich mit
abweichenden erwarteten Werten. Die Aufrufe, Berechtigungen und tatsächliche Ressource sind
dieselben wie im regulären Unit-Fall. `make test` endete um 14:58:19 MEZ mit dem erwarteten Exit 2.
Die archivierten XML-Suiten belegen je JDK genau zwei gezielte `org.opentest4j.AssertionFailedError`
und dieselben 33 regulären Fälle der Suite `ObjectComponentTest` als bestanden. Beide JDKs
melden dort null Laufzeitfehler und null Auslassungen.

- **Geschäftsversion.** Der Vergleich in Zeile 688 der Prüfkopie erwartet nach dem Konflikt
  Version 3. Der tatsächlich gespeicherte Geschäftsstand führt weiter Version 2. Objektkennung,
  Mandant, Typ und Attributwerte stimmen überein.
- **Objektfrage.** Der Vergleich in Zeile 724 erwartet `object.read`. Der reguläre
  Konfliktaufruf protokolliert `object.update` an derselben Ressource. Beide XML zeigen genau
  die abweichende Aktion bei übereinstimmender Ressourcenkennung.

## Verdikt

**Verdikt.** Die technische DoD und der reguläre Unit-Konflikt sind bestätigt.
Der unabhängige Code-Review prüfte denselben technischen Stand. Der Abschluss verlangt die
aktuelle native Quittung der Happy-Methode, die E2E-Laufzettel und das Vollgate auf dem
Liefercommit. Die Closure verankert die beiden Berichte, den Lerneintrag und die Risikoausgänge.
Den E2E-Träger bestimmt
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
