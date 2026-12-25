# Review-Report: Planreview slice-316 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, Entscheidungen und den Code, auf dem der Slice aufsetzt.

**Gegenstand:** `slice-316-explizite-archivabschaltung-anbinden`, Plan auf `main` `9ad47a77f`; Code auf dem Zweig
slice-296, `a58d6f805`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- SPEC-411 Nr. 2, 8 und 10, SPEC-428 Nr. 3 bis 5, SPEC-362 Nr. 5, SPEC-222 Nr. 5, SPEC-057 (SEC-70), SPEC-085 (E2E-029,
  E2E-043)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Ablage abgeschaltet),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
- Pläne slice-073, 280, 512, 518, 522, 534, 572, 615, 763; `AGENTS.md` (Hard Rules)

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Zwei Haken verlangen E2E-043 und SEC-70 „vollständig“, beides ist hier nicht baubar. E2E-043 braucht einen Kern auf Persistenz-Ports im Speicher, der selbst initialisiert; `FrameworkLifecycle` hat keine Umsetzung in `src/main`, und beide Kompositionen sind an PostgreSQL gebunden. SEC-70 greift vor und während der Initialisierung zu; die `Basiskomposition` initialisiert im Konstruktor, ein Aufrufer hat vorher kein Objekt. Den Lebenszyklus baut slice-522. | SPEC-057, SPEC-085; Plan §1 „Kein `FrameworkLifecycle.initialize`“ | Plan §2 · „`E2E-043` läuft vollständig“, „`SEC-70` (`SPEC-057`) läuft vollständig“; `Basiskomposition.kt` · „val prepared = identityArchiveStartup.initialize“ | ja — kein solcher Lauf möglich | DoD sagt mehr zu als der Plan baut |
| F-2 | MEDIUM | Der Plan nennt den Start mit Abschaltung **und** Restore-Angabe nicht. Hängt der Bau das Ereignis `ARCHIVE_DISABLED` vor die Restore-Schritte, steht es in der Kette der Installation vor `AUDIT_RESTORE`; überspringt er mit dem Anwenden auch die Restore-Schritte, fehlen Lücke, Prüfpunkt und das Zurücksetzen der Bindungen. | SPEC-428 Nr. 3 d) „vor jedem anderen Schreiben“, e), g) | `IdentityArchiveStartup.kt` · „val recorded = restore?.record()“ | ja — Zellen R1, R2 | Zustandskombination nicht betrachtet |
| F-3 | MEDIUM | Für das Wiedereinschalten fehlt der Fall mit Datenbezug über die Abschaltung hinweg: Ein Vermerk steht schon in der Ablage und endet während der Abschaltung. Beim Wiedereinschalten wird erst angewandt und dann übertragen; prüft der Bau `ClosedMark` nicht, lebt die beendete Sperre wieder auf. E2E-029 setzt und beendet erst nach der Abschaltung und merkt das nicht. | SPEC-411 Nr. 10 d), e); SPEC-362 Nr. 5 | Plan §3 · B1, T4 | ja — Zellen W1, W2 | Zustandskombination nicht betrachtet |
| F-4 | MEDIUM | Mehrere Instanzen kommen in keiner Zelle vor. Zwei gleichzeitig abgeschaltete Starts schreiben dieselbe Zeile; eine Eindeutigkeitsverletzung ließe den zweiten scheitern. Zwei gleichzeitige Starts mit Ablage können beide `reenabled` melden. | SPEC-428 Nr. 5; SPEC-411 Nr. 10 e) | Plan §3 · T1 bis T6 | ja — Zellen M1, M2 | Nebenläufigkeit ohne Fall |
| F-5 | MEDIUM | Scheitert der Start mit Ablage erst beim Anwenden, ist die Zeile schon entfernt. Der nächste Start meldet `reenabled = false`. Das folgt aus der Spezifikation; ungeprüft bleibt, dass der Rückstand dabei erhalten bleibt und nachgeholt wird. | SPEC-428 Nr. 4; SPEC-411 Nr. 10 e) | Plan §3 · T4 | ja — Zelle W3 | Abbruch zwischen zwei Schritten ohne Fall |
| F-6 | LOW | A6 verlangt eine Abweisung bei angebundener `ArchiveDatabaseConfiguration`. Die `Basiskomposition` nimmt keine entgegen, sie erhält fertige `PostgresArchive`. | SPEC-411 Nr. 10 a) | Plan §3 · A6; `Basiskomposition.kt` · „identityDeletionArchive: PostgresArchive?“ | ja — `make test` | Zelle an der Stelle nicht herstellbar |
| F-7 | LOW | Überholt: §4 und die Tabelle „Überschneidungen“ nennen allein abgeschlossene Slices; `Verantwortlich` nennt einen Zweig, obwohl der Slice in `open/` liegt; die Reihenfolge zu 073, 280, 572 und 615 fehlt. | Plan §4 | Plan-Kopf · „Zweig slice-316“; §3 · „Überschneidungen“ | nein — Review | Ist-Stand im Plan überholt |

## Wortlaute

### §2 (F-1)

Den Haken „E2E-Szenarien“ streichen und nach slice-522 übernehmen, dort mit dem Zusatz:

> `E2E-043` läuft auf den Persistenz-Ports im Speicher aus dem Testkit, mit der Abschaltung aus slice-316 und
> gesperrten Netzverbindungen.

Den Haken „Security-Fall“ ersetzen:

> - [ ] **Security-Fall:** Aus `SEC-70` (`SPEC-057`) laufen in `make e2e-embedded` die Teile „Ablage ohne Begründung,
>       still oder zur Laufzeit abschalten“, „Restore ohne Angabe“ und „Datenbank der Datenhaltung als Ablage“ (S1 bis
>       S4), je mit roter Mutation und `@spec`-Tag, der den Teil nennt. „Vor und während der Initialisierung zugreifen“
>       trägt slice-522 mit dem Lebenszyklus, den Lauf in der weiteren Komposition slice-512.

In slice-522, Haken „Security-Fall“, `SEC-70` Teil „vor und während der Initialisierung zugreifen“ ergänzen. slice-763
verweist für diesen Teil dann auf slice-522.

### §3, neue Zellen (F-1 bis F-5)

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| R1 | abgeschaltet, mit Restore-Angabe, Kette der Installation vorhanden | `AUDIT_RESTORE` und Prüfpunkt stehen vor `ARCHIVE_DISABLED`; `applyRestore` lief; `auditVerification` je Kette | Zustand der Ablage vor den Restore-Schritten geschrieben | U, E |
| R2 | wie R1, danach mit Ablage und derselben Angabe | kein zweites `AUDIT_RESTORE`; `reenabled`; Anwenden nach den Restore-Schritten | Abschaltung überspringt die Restore-Schritte | U |
| W1 | Sperrvermerk mit Ablage gesetzt und übertragen; abgeschaltet beendet; wieder mit Ablage gestartet, zweimal | Vermerk bleibt beendet, `ClosedMark` steht; das `CLEAR` steht genau einmal in der Ablage | Anwenden fragt `ClosedMark` nicht | E |
| W2 | Objekt abgeschaltet gelöscht, Start mit Ablage, danach allein die Datenhaltung auf den Stand vor der Löschung zurücksetzen und starten | Löschung wieder angewandt | ausstehender Eintrag beim Wiedereinschalten verworfen | E (Teil von E2E-029) |
| W3 | Zeile vorhanden, Ablage gebunden und erreichbar, Lesen beim Anwenden scheitert; danach erneuter Start | erster Start `ARCHIVE_UNAVAILABLE` mit `WARN`, kein Transport, Rückstand unverändert; zweiter wendet an und überträgt, `reenabled = false` | Rückstand mit der Zeile entfernt | U |
| M1 | zwei Instanzen starten gleichzeitig abgeschaltet | beide gelingen; eine Zeile; je Instanz ein `ARCHIVE_DISABLED` | Einfügen ohne Rücksicht auf eine vorhandene Zeile | E |
| M2 | zwei Instanzen starten gleichzeitig mit Ablage, Zeile vorhanden | beide gelingen; genau eine meldet `reenabled` und `WARN` | Lesen und Entfernen ohne Sperre | E |
| S1 | weder Ablage noch Abschaltung; Abschaltung ohne Begründung | A1, A2 | siehe dort | E |
| S2 | nach dem Start fällt die Ablage aus | Löschen gelingt, Eintrag steht aus, `blf.archive.pending.age` bleibt gemeldet; keine Zeile, kein `ARCHIVE_DISABLED` | Ausfall schaltet ab | E |
| S3 | Ablage zeigt auf die Datenbank der Datenhaltung | `ARCHIVE_CONFIGURATION_INVALID`, nichts geschrieben | Prüfung auf `blf_tenant` entfernt | E |
| S4 | gelöschtes Objekt und beendete Sperre in der Ablage, Datenhaltung zurückgesetzt, Start ohne Restore-Angabe | beides wirkt vor der ersten Anfrage | Anwenden nur mit Angabe | E, soweit nicht belegt |

W1 setzt und beendet Vermerke über `durableMarkLedger` der Komposition samt fachlichem Datensatz; einen Driving Port
dafür gibt es in Welle 004 nicht.

A6 (F-6), Aufbau ersetzen:

> abgeschaltet und gebunden: Löschprotokoll, Vermerke, je allein an der Komposition; `ArchiveDatabaseConfiguration` an
> der Prüfung im Kern, die als Eingang nennt, welche Bindungen vorliegen

### §3, Satztabelle, neue Zeilen

| Satz | Träger |
|---|---|
| SPEC-428 Nr. 3 d) vor e), g) bei abgeschalteter Ablage | R1, R2 |
| SPEC-428 Nr. 5, mehrere Instanzen | M1, M2; verschiedene Einstellungen Ausnahme: Grenze nach SPEC-411 Nr. 10 f), Anleitung |
| SPEC-362 Nr. 5, `ClosedMark` auch bei abgeschalteter Ablage | W1 |
| SEC-70, je Teil | S1 bis S4; „vor und während“ Ausnahme: slice-522 |
| E2E-043 | Ausnahme: slice-522 |

### §3, Festlegung zum Ort (F-2)

> `IdentityArchiveStartup.initialize` behält eine Reihenfolge für beide Betriebsarten: Ablage erreichbar (nur
> gebunden), Module eintragen, Restore-Schritte, Zustand der Ablage mit Ereignis in **einer** Transaktion der
> Installation, Anwenden (nur gebunden), Prüfung der Ketten. Die Zeile wird unter ausschließlicher Sperre gelesen und
> geschrieben oder entfernt.

### §4, Start (F-7)

> **Start:** slice-296 liegt auf `main`, und kein anderer Slice ändert zugleich `Basiskomposition.kt`. Reihenfolge an
> dieser Datei: slice-280 (sein letzter Schritt), slice-073, slice-615, dieser Slice, danach der Teil von slice-572, der
> die Kompositionen bindet. slice-073 und slice-615 dürfen tauschen; dieser Slice liegt in jedem Fall vor slice-572,
> weil dessen Bindung den hier geordneten Startweg umhüllt.

Die Tabelle „Überschneidungen“ führt dieselben Slices; `Verantwortlich` wird „—“.

## Datenverlust und Löschregeln

| Frage | Ergebnis |
|---|---|
| Löschungen während der Abschaltung | bleiben als ausstehende Einträge; Verlust nur durch ein Zurücksetzen in dieser Zeit. Die Spezifikation nennt das als Grenze, die Anleitung sagt es dem Betreiber |
| Wiedereinschalten | Rückstand bleibt bis zum bestätigten Schreiben; ungeprüft waren W1 und W3 |
| [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | kein Widerspruch: Die Abschaltung ist ausdrücklich, begründet und auditiert; den Schutz nach einem Restore stellt dann der Betreiber sicher |
| [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) | hier nicht berührt; das Einschränkungsprotokoll baut slice-534 und muss die Abschaltung dann selbst behandeln |
| Verschiedene Einstellungen je Instanz | als Grenze benannt; keine Verfälschung: Eine Instanz mit Ablage überträgt auch die Einträge der anderen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ist-Angaben zu slice-315 (`ArchiveReport`, `pendingArchiveEntries`, `ARCHIVE_DISABLED` im Audit-Modell) | stimmen; einen Erzeuger des Ereignisses gibt es noch nicht |
| Zellen A1 bis A11, T1 bis T6, B1 bis B4 | geprüft; bis auf A6 ohne Befund |
| Tabelle `blf_installation_archive_state` | Ablageort passt zu SPEC-446 Nr. 5 |
| Zählung ohne Transport | nötig und geplant; heute hängt sie am `ArchiveTransport` mit gebundener Ablage |
| Abgrenzung zu slice-458, 512, 534 und 590 | geprüft, ohne Befund |
| Anwenderdokumentation | Abschalten, Wiedereinschalten, Folgen und Grenzen stehen schon in `betrieb-restore.md`; nur noch gegen den Bau abgleichen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD sagt mehr zu als der Plan baut · Zustandskombination nicht betrachtet ·
Nebenläufigkeit ohne Fall · Abbruch zwischen zwei Schritten ohne Fall · Zelle an der Stelle nicht herstellbar ·
Ist-Stand im Plan überholt

## Verdikt

**Baubar:** ja, sobald die Wortlaute eingearbeitet sind; vorher nein wegen F-1. Die Größe passt danach in einen Slice,
ein Schnitt ist nicht nötig. Eine Nachschau genügt auf §2 bis §4.

**Übergabe:** an den Planner; er zieht slice-522 und slice-763 mit.

## Nachtrag: Nachschau

**Review-Art:** Plan, Nachschau auf §2 bis §4 · **Gegenstand:** slice-316 auf `plan-start` `9df6f07e6`; Code auf
slice-296 `a58d6f805` · **Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

Nur gelesen: kein Gate, kein Testlauf. Grundlage ist der Bericht `2026-12-25-slice-316-plan-review.md`.

| Befund | Ausgang |
|---|---|
| F-1 (E2E-043, SEC-70) | behoben; slice-522 trägt E2E-043 und den Teil „vor und während“, slice-763 verweist dorthin |
| F-2 (Abschaltung mit Restore-Angabe) | behoben; R1, R2 und die Reihenfolge des Starts |
| F-3 (Vermerk über die Abschaltung hinweg) | behoben; W1, W2 |
| F-4 (mehrere Instanzen) | behoben; M1, M2 |
| F-5 (Abbruch beim Anwenden) | behoben; W3 |
| F-6, F-7 (A6, Ist-Angaben) | behoben |

Neue Befunde: keine. In §4 entfällt der Satz „eine kurze Nachschau auf §2 bis §4 steht aus“.

**Verdikt:** baubar. Der Start folgt der Reihenfolge an `Basiskomposition.kt` in §4: nach slice-296, dem letzten Schritt
von slice-280, slice-073 und slice-615. Allein slice-296 genügt also nicht.
