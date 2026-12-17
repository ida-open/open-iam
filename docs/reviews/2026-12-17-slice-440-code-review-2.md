# Review-Report: slice-440 — 2026-12-17 (Nachschau zum Code-Review)

**Review-Art:** Code (gezielte Nachschau, einzige)

**Gegenstand:** Zweig `slice-440`, Commits `295ca99b0` (Plan), `82995a22a` (Fälle, Sensorbeschreibung), `db29d4014`
(Gegenproben je Zweig), `3bc389b39` (Stempel, Matrix), `4f57b2a8d` (Zeile von `make test`) und `8c608286b` (Stempel
der Integration), gegen `be76f742c` (Code-Review). Geprüft werden allein die Befunde F-1 bis F-7 des Code-Reviews und
ihre Klasse. F-8 hat der Koordinator entschieden (einmal `make keycloak-e2e-embedded` an der Closure); F-9 verlangte
nichts.

**Skill:** `.harness/skills/reviewer.md` @ 12 · <!-- d-check:ignore (Repo-Skill) -->
**Modell:** Claude Opus 5.5 · **Datum:** 2026-12-17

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

- Code-Review zu slice-440 (F-1 bis F-9, Klasse „Zweig einer Sicherung ohne roten Fall“).
- Diff `be76f742c..8c608286b` ohne `stempel/`; die Mutationsbelege des Implementers (F1, M3a, M6b, M7, M8, M9a bis M9c,
  J1 bis J10, je rot).
- `SPEC-220` Nr. 1 a) und Nr. 6 a) und b), `SPEC-104`;
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e);
  `AGENTS.md` §3.7 und §4.

---

## Ausgang je Finding

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 MEDIUM | geschlossen | Neuer Fall in `KeycloakTargetKindsTest` „liefert das Ziel zum Pfad eine Gruppe in anderer Schreibweise, wird sie nicht zugeordnet“. `group-by-path` liefert `/Team/A`, verlangt ist `/team/a`. Geprüft werden `PERMANENT`, `TARGET_DEFINITION_MISSING` und dass kein `PUT` oder `POST` folgt. Mutation F1 ist rot. Die Zelle steht im Zustandsraum des Plans. |
| F-2 MEDIUM | geschlossen | `GestellteListenrueckgabe` (`List<GestellterWert>` als Rückgabe, Name unverändert) ergibt genau den Befund „Rückgabe“. J4 ist rot. |
| F-3 LOW | geschlossen mit Rest | N-2 steht in §6 mit Ausgang „akzeptiert“; zur Begründung siehe N-1 unten. |
| F-4 LOW | geschlossen | `harness/sensors/test.md` §Testbindung der Java-Nutzbarkeit von `open-iam-api`. Gelesen gegen `JavaCallersTest`: Gegenstand (eigene Operationen jedes öffentlichen Interfaces aus Klassenverzeichnis oder Archiv), Merkmale und Gegenprobe je Zweig stimmen. Keine Zahl aus dem Bestand. |
| F-5 LOW | geschlossen | Der KDoc von `UserGrants` ist neu umbrochen; keine Zeile in `src/main` des Connectors über 120 Zeichen (gezählt in Zeichen). |
| F-6 LOW | geschlossen | `apply` läuft im Unit-Fall und im Integrationsfall je mit `master`, `Master` und `MASTER`. KDoc, Tag und Zustandsraum nennen dieselben drei. Mutation M6b (nur Kleinschreibung) ist rot. Der Stempel der Integrationseinheit ist nachgezogen (`8c608286b`). |
| F-7 LOW | geschlossen | Der Fall zur `clientId` prüft `ErrorClass.PERMANENT`. |

## Klasse „Zweig einer Sicherung ohne roten Fall“

| Stelle | Mutation | Ergebnis |
|---|---|---|
| `SPEC-220` Nr. 6 b) — `key`, Rollen | M7 | rot |
| — `key`, Client | M9b | rot |
| — `key`, Gruppenpfad | M9c | rot |
| — `rolesWrite` | M8 | rot |
| — `clientUuid` | M9a | rot |
| — `groupId` | F1 | rot |
| — `standardRole` (Nr. 6 a), genauer Name) | M3a | rot |
| `javaUnreachable` — Name, `suspend`, Parameter, Rückgabe | J1, J2, J3, J4 | rot |
| `inline` — Feld, Rohtyp, Typargument, Platzhalter oben und unten, generisches Feld | J5 bis J10 | rot |

Die Klasse ist vollständig abgedeckt. `javaUnreachable` und `inline` führen neun Bedingungen. Acht erzeugen einen
Befund oder führen zu einem, und jede hat ihre Mutation. Die neunte überspringt synthetische Methoden und erzeugt
keinen Befund. Die Prüfung der Annotation am Rohtyp tragen alle Gegenproben über Typargument und Feld mit. Den Rest
nennt der KDoc als Grenze („Typvariable mit der Value Class als Schranke“).

## Neue Tags gegen den Rumpf

| Fall | Ergebnis |
|---|---|
| `KeycloakTargetKindsTest` „liefert das Ziel zum Pfad eine Gruppe in anderer Schreibweise …“, Tag `SPEC-220` Nr. 6 b) | gelesen, deckungsgleich: genaues Auflösen, `TARGET_DEFINITION_MISSING`, keine Zuordnung |
| `KeycloakTargetTest` „Realm master ist kein Ziel“, Tag `SPEC-220` Nr. 1 a) | gelesen, deckungsgleich: `readState` und `apply` je in drei Schreibweisen, ohne Aufruf, ohne Token |
| `KeycloakIntegrationTest` „der Realm master wird in jeder Schreibweise …“ | gelesen, deckungsgleich |
| `JavaCallersTest` `diePruefungErkenntJedesMerkmalAnEinemGestelltenInterface`, Tag `SPEC-104` | gelesen. Der Tag nennt Parameter, Rückgabe, Typargument und `suspend`, und der Rumpf prüft mehr. Der KDoc zählt die gestellten Formen auf, „Feld“ steht für `Array`. Die Typformen prüft der Fall als genaue Menge der Methoden mit Befund „Parameter“. |

## Zeile von `make test` in `harness/README.md`

Die Zelle führt dieselben Gebiete wie zuvor, teils mit `/` zusammengezogen, dazu „Java“. Jedes Gebiet hat seinen
Abschnitt in `harness/sensors/test.md`, „Java“ den neuen. Die Zeile ist wahr und nennt keine Zahl aus dem Bestand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Die Begründung von „akzeptiert“ deckt allein den Fall, dass die Positivliste die Standard-Rolle nicht nennt. Übernimmt der Betreiber den Namen, den Keycloak unter türkischer Sprachumgebung bildet (`default-roles-kundeı`), in die Positivliste, erkennt der Connector ihn nicht als Standard-Rolle. Er kann sie dann zuordnen und entziehen. Das widerspricht `SPEC-220` Nr. 6 a) und [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e). Den Fall setzt eine Fehlkonfiguration in einer seltenen Umgebung voraus. „akzeptiert“ ist zudem kein Ausgang eines Slice-Risikos (eingetreten, entfallen, weiter offen); die Closure muss einen davon wählen. | Baseline `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst; `SPEC-220` Nr. 6 a) | slice-440 §6 · „sichtbar und außerhalb der Positivliste nie entzogen, kein Schutzverlust“ | nein | Begründung einer Annahme deckt einen Zweig nicht |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `open-iam-connector-keycloak/src/main` | geprüft, ohne Befund; allein der KDoc-Umbruch geändert |
| `open-iam-connector-keycloak/src/test`, `src/integration` | geprüft, ohne Befund |
| `open-iam-api/src/test` | geprüft, ohne Befund; `javaUnreachable` und `inline` unverändert, nur Gegenproben ergänzt |
| `harness/sensors/test.md`, `harness/README.md` | geprüft, ohne Befund |
| Plan §3 und §6 | geprüft; N-1 |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund; Indikativ, Grenze mit Träger |
| `stempel/`, `docs/developer/spec-abdeckung.md` | gelesen, nicht nachgerechnet; Sache des Verifiers |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

## Verdikt

F-1 bis F-7 sind geschlossen, die Klasse ist vollständig abgedeckt. **Merge-blockierend:** nein. N-1 löst die Closure
bei der Wahl des Ausgangs für N-2 oder ein Folge-Slice. Nach dieser Nachschau wird nichts mehr korrigiert; der Slice
geht an den Verifier.
