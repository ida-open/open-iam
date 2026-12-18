# Review-Report: slice-551 Teil B (Code, Nachschau) — 2026-12-18

**Review-Art:** Code — Nachschau zum Code-Review `docs/reviews/2026-12-18-slice-551-code.md` (Stand `f444e0df4`), gegen
Plan, Spezifikation und Konventionen (Modul 10 §Drei Review-Arten). Geprüft wird allein, ob die Befunde geschlossen
sind und die Nacharbeit keinen neuen echten Fehler bringt.

**Gegenstand:** Zweig `slice-551`, Nacharbeit `f77194993..982c5cf6b` (`61b01d653` F-1, F-6, V-3-Fall, Fall zur
Lösch-Grenze; `55fa8e06b` Anlage-Rumpf; `1ea139441` Betreiber-Doku; `2c6f3f09f` Plan; `982c5cf6b` Stempel und Matrix).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

- Code-Review slice-551 Teil B (`docs/reviews/2026-12-18-slice-551-code.md`, F-1 bis F-6)
- slice-551 §3 am Stand `982c5cf6b`: „readState vor dem Token“, Zustandsraum, Satztabelle, Mutationen, „Lesung der
  Betreiber-Doku gegen die Grenze“, „Ohne Träger“
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel); `SPEC-220` Nr. 5, Nr. 8 e) und g),
  Nr. 9 a), f) bis h)
- `KeycloakTarget.kt` (Klassen-KDoc, `readState`, `apply`, `find`, `planCreation`, `create`, `Call.selfTest`,
  `idSegment`), `DesiredStateRecorder.kt` und `Revocations.kt` (für die Frage, ob ein Löschauftrag entsteht)
- `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` (geänderte Stellen und ihre Abschnitte)
- `AGENTS.md` §3.2, §3.3, §3.7, §3.8; Reviewer-Skill: Zeilen in `src/main` höchstens 120 Zeichen

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

**Ausgang je Befund des ersten Reviews:**

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 (MEDIUM) | geschlossen | `selfTest` bildet `idSegment` des Funds aus (1) vor dem Aufruf (2) und des Funds aus (2) vor (3); der Fall erwartet für (1) ohne lesbare Kennung jetzt `upToClients`, der Fall zu leer, `.`, `..` in (1) endet nach `TOKEN, clients`; KDoc von `selfTest` und Test-KDoc sagen dasselbe. Mutation im Plan („`idSegment(client)` erst beim Pfad für (3)“) mit zwei roten Fällen |
| F-2 (MEDIUM) | geschlossen | Beide Dokumente nennen die Grenze für Bestandsaufnahme, Verwaltungsrechte, Rolle aus `realm-management`, Attribute und Löschen; „Bestandsaufnahmen scheitern“ gestrichen; `PRIVILEGE_EXCEEDED` und die Grenze „Erhält ein zugeordneter Service-Account …“ an das Erkennen gebunden. Klassenabdeckung: Die Lesetabelle im Plan geht jede Aussage beider Dokumente zu Attributen, Löschen und Konten von Programmen durch. Gegen den Code gelesen: kein `listAccounts`, kein `administrativeRights` im Connector; Anlage-Rumpf genau `username`, `enabled`, `attributes` mit allein dem Kennzeichen (Fall in `55fa8e06b`); `isOwnAccount` und `planCreation` tragen die beiden Sätze „Heute hält er“. Rest siehe N-1 |
| F-3 (LOW) | geschlossen | Plan nennt `SPEC-513` Anm. 6 Satz 3 |
| F-4 (INFO) | offen bis Closure | Ausgang an der Welle-Closure, unverändert |
| F-5 (INFO) | unverändert | keine Aktion erwartet |
| F-6 (INFO) | geschlossen | `readState` endet ohne `externalId` und ohne Text als Abgleichswert vor dem Token; Fall mit Zahl, Wahrheitswert, `null` und `tokens == 0`, Gegenfall mit `externalId`; KDoc der Klasse stimmt (`apply` endet ebenso über `planCreation`) |

**Neue Befunde:**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Der neue Punkt „Löschen“ beschreibt „Ein Auftrag zum Löschen … wird nicht deaktiviert“. Das Framework stellt keinen Löschauftrag: `DesiredStateRecorder` macht aus `DELETED` `DISABLED` ohne Zuordnung, und der Connector deaktiviert das Konto dann. Ein Betreiber kann den Satz als „nach dem Löschen einer Person bleibt das Konto aktiv“ lesen. Das unterschätzt die Schutzwirkung, es überschätzt sie nicht. | `AGENTS.md` §3.7 sinngemäß (Doku sagt, was da ist) | `docs/user/betrieb-rechte-im-ziel.md` · „das Konto bleibt bestehen und wird nicht deaktiviert“; ebenso `docs/user/ziele-und-quellen.md` · „Ein Auftrag zum Löschen entzieht allein die Zuordnungen der Positivliste“ | nein | Betreiber-Doku beschreibt einen Eingang, den das Framework nicht erzeugt |
| N-2 | INFO | Der Plan führt unter „Ohne Träger in `open/` oder `next/`“ die Abweisung einer Rolle aus `realm-management` und das Zurückhalten bei Verwaltungsrechten in `apply` (`SPEC-220` Nr. 8 g)), Attribute und Löschen (Nr. 5, Nr. 8 e)). Die Doku nennt sie als Grenze, aber kein Slice trägt sie. An den Koordinator: vor der Closure einen Träger in `open/` anlegen. | `SPEC-220` Nr. 8 g) | Plan slice-551 §3 · „Ohne Träger in `open/` oder `next/`“ | nein | Zugesagte Abweisung ohne Träger-Slice |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `KeycloakTarget.kt`: neue Prüfung in `readState` vor `selfTest`, Umbau von `selfTest` (Reihenfolge `single` → `idSegment` → nächster Aufruf), KDoc von Klasse und `selfTest` gegen den Code (`AGENTS.md` §3.7) | geprüft, ohne Befund |
| `apply` mit `externalId` und ohne Text als Abgleichswert: kein neuer Abbruch, Verhalten wie vorher | geprüft, ohne Befund (h) verlangt hier nichts, die Suche über die Kennung entscheidet) |
| `TargetTestBase`: `DROP` schließt ohne Antwort, `trace` führt den Aufruf einmal trotz Wiederholung des JDK-Clients; `calls` ohne ihn; bestehende Pfade unberührt | geprüft, ohne Befund |
| Neue Fälle in `KeycloakTargetSelbsttestTest` (Verbindungsabbruch, `readState` vor dem Token, Lösch-Grenze): KDoc und `@spec`-Tag gegen den Rumpf | geprüft, ohne Befund |
| `KeycloakTargetOwnershipTest`: Rumpf der Anlage genau drei Schlüssel, Attribute genau das Kennzeichen | geprüft, ohne Befund |
| `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md`: jede geänderte Aussage gegen den Code; keine Zusage für Ungebautes, „Heute hält er“ deckt sich mit `isOwnAccount` und `planCreation` | geprüft; Befund allein N-1 |
| Plan §3: Zustandsraum, Satztabelle, Mutationen, Lesetabelle | geprüft; Befund allein N-2 |
| `stempel/`: allein Einheiten von `open-iam-connector-keycloak` und `referenzanwendung` (hängt am Connector) | geprüft, ohne Befund (Inhalt nicht nachgerechnet) |
| `AGENTS.md` §3.2 (kein `@Suppress`), §3.3 (kein Umbenennen), Zeilen in `src/main` über 120 Zeichen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Betreiber-Doku beschreibt einen Eingang, den das Framework nicht erzeugt · Zugesagte
Abweisung ohne Träger-Slice

## Verdikt

**Merge-blockierend:** nein. F-1, F-2, F-3 und F-6 sind geschlossen; die Klasse aus F-2 ist in beiden Dokumenten
vollständig gelesen. N-1 ist eine ungenaue Formulierung ohne überschätzte Schutzwirkung, N-2 eine Aufgabe für die
Closure. Wie vereinbart gibt es keine weitere Nachschau.

**Übergabe:** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieser Skill, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht. Der Report ersetzt keine
Verifikation — DoD-/Spec-Konformität prüft der Verifier separat
(Modul 11; anderes Prüf-Artefakt, anderer Eingabe-Kontext).
