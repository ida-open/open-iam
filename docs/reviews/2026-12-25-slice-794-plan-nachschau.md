# Review-Report: slice-794, Nachschau — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-794 (fremde Zeilen in den IAM-Modulen verwerfen), Commit `b934b38f6`; dazu die Entwürfe
`s-794-sperre.patch` (SPEC-225 Nr. 2, SPEC-441 Nr. 1 b)) und `slice-794-planwortlaut.md` (I8 c), I9 bis I12).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-225 Nr. 1 bis 6; SPEC-441 Nr. 1 b); SPEC-450 Nr. 2 c); SPEC-220 Nr. 5; `TGT-CT-03`;
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p)
- `DesiredStateRecorder`, `ProvisioningMutationParticipant`, `OrderProcessor`, `Revocations`, `TargetObjectJson`,
  `AssignmentGate`, `IdentityLifecycleRecorder`, `KeycloakTarget` mit `UserGrants`, `ProvisioningTargetContract`
- Plan zu slice-623

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | I10 c) und der „Weg für den Betrieb“ entfernen die Zuweisung zu einer fehlenden Rolle. `END_ASSIGNMENT` endet dann mit `OBJECT_NOT_FOUND`, auf `main` (`checkedEnding` liest die Rolle) und nach I1 auch künftig. Der genannte Weg besteht nicht; I1 und I10 c) widersprechen sich, wenn I10 c) über den Befehl läuft | I1; SPEC-441 Nr. 1 b) | `slice-794-planwortlaut.md` §3, §4 und §6; `AssignmentGate.kt` | ja, am Code | Weg ohne Umsetzung |
| F-2 | MEDIUM | Der neue Satz sagt, das Abschalten scheitere nie daran, dass sich `E` nicht bestimmen lässt. Eine dritte Stelle fehlt neben fehlender Rolle und Höchstzahl: `permissions` ist keine Liste von Texten, auch `UndeterminedValue` eines berechneten Attributs. `permissions()` bricht dort mit `error`, auch bei `SECURITY_HOLD` | SPEC-225 Nr. 2 im Entwurf | `slice-794-planwortlaut.md` §3; `DesiredStateRecorder.kt` | ja, am Code; Fälle bestehen für `ACTIVE` in `FehlerwegeKontoTest` | Abschalten scheitert an `E` |
| F-3 | MEDIUM | „Dass ein Connector ein fehlendes Feld nicht ändert, belegt schon `TGT-CT-03`“ trifft für die neue Vorgabe nicht zu. Der Fall prüft das fehlende `assignments` allein mit `ACTIVE`. Ein Connector, der beim Deaktivieren alle Zuordnungen entzieht, besteht ihn. Bisher sendet das System nie eine Vorgabe ohne `assignments` | SPEC-450 Nr. 2 c); `TGT-CT-03` | `slice-794-planwortlaut.md` §3; `ProvisioningTargetContract.kt` | ja, am Code | Beleg deckt den Fall nicht |
| F-4 | LOW | „Leitet danach neu ab“ stimmt nicht: Sieht die Sperre die Rolle nicht mehr, ist deren Löschung schon committet und ihre Ableitung vorbei. Der Auftrag der Sperre überholt den der Löschung. R1 bleibt im Ziel bis zur nächsten Ableitung, spätestens bis zum Aufheben. Die Wirkung deckt SPEC-225 Nr. 2 im Entwurf | SPEC-225 Nr. 3 a) | `slice-794-planwortlaut.md` §1 | ja, am Code | Begründung falsch |
| F-5 | LOW | I8 b) und c) unterscheiden sich allein im `ProvisioningMutationParticipant`; `DesiredStateRecorder.changed` erhält eine gemeinsame Liste von Kennungen. Der Teilnehmer hat keinen `ObjectStore`. Ein neuer Parameter ändert `Basiskomposition.kt` und zwei Tests, die §3 nicht nennt | I8 b) und c) | Plan §3, Dateitabelle | ja, am Code | unvollständige Liste |

F-2 und I12 sind dieselbe Klasse. Der Wortlaut unten deckt sie vollständig: Zu `E` führen in `entitlements` allein
Höchstzahl, fehlende Rolle und Wert von `permissions`.

## Antworten auf die Fragen

**I12: bestätigt, heute nicht regulär erreichbar.**

- **Am Code:** `changed` bildet `entitlements` vor der Auswertung des Zustands. Ab 1000 Zuweisungen bricht `check` die
  Transaktion des Aufrufers, auch bei `SECURITY_HOLD`, `LEFT` und `DELETED`.
- **Kein Übergang auf `main`:** `IdentityLifecycleRecorder` legt Identitäten allein als `ACTIVE` an, und kein
  Hauptcode ändert den Zustand. Sperre, Abwesenheit und Austritt baut erst slice-623.
- **Keine 1000 Zuweisungen auf dem gewöhnlichen Weg:** Mit gebundener Provisionierung scheitert schon die 1000. im
  selben Aufruf. Mehr entstehen nur, solange das Modul nicht gebunden ist, oder am Framework vorbei.
- **Kein eigener Slice, kein Vorziehen:** slice-794 liegt vor dem Ende von `wave-004-kern` in `done/`, slice-623
  startet erst danach in `wave-005-iam`. Die Sperre gibt es also nie ohne I12. slice-623 deckt den neuen Satz am echten
  Übergang über seine Satztabelle zu SPEC-225.

**Fehlendes Feld heißt nicht ändern: ja, auf jedem Weg im Code.**

| Weg | Verhalten bei fehlendem `assignments` |
|---|---|
| Speichern und Lesen des Auftrags (`TargetObjectJson`) | bleibt `null`, nicht leere Liste; der Vergleich mit dem letzten Auftrag unterscheidet beides |
| `OrderProcessor`: Rechtegrenze, `permitted` | keine verbotene Zuordnung; das Feld bleibt `null` |
| Entzüge neben einer Ausnehmung (`Revocations.goal`) | bleibt `null`, `DISABLED` wird gesendet; Fall in `RevocationsTest` |
| Anlegen | entfällt, `needsAccount` verlangt `ACTIVE` |
| Keycloak (`UserGrants.plan`) | keine Entzüge, keine Zuordnungen, keine Differenz; `VERIFIED` nach dem Deaktivieren |
| übrige Connectoren | auf `main` ohne Code; sie bindet erst `TGT-CT-03`, siehe F-3 |

**Ausstehender Entzug: bleibt liegen, wirkt aber nicht nach dem Aufheben.** Der Auftrag der Sperre überholt den mit dem
Entzug, und die Zuordnung bleibt am deaktivierten Konto. Das Aufheben leitet `E` vollständig ab oder endet als
`CONFLICT`. Sein Auftrag nennt die vollständige Menge. Keycloak entzieht zuerst und aktiviert erst, wenn jeder Entzug
gelungen ist. Ein Fenster mit aktivem Konto und altem Recht besteht nicht. `LEFT` und `DELETED` verlangen die leere
Menge und entziehen alles. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nimmt überholte Aufträge
aus; ein Widerspruch besteht nicht.

## Wortlaut

**F-1.** In §3 lautet I10 c), Ausgangslage: „c) die Relation der Zuweisung zu R1 wird im Speicher entfernt und die
Änderung gemeldet, die Sperre besteht“. Die Erwartung bleibt. Das Risiko in §6 lautet:

> - **Bereinigen bei fehlender Rolle:** `END_ASSIGNMENT` für die Zuweisung zur fehlenden Rolle endet als
>   `OBJECT_NOT_FOUND` (I1). Bereinigt wird im Speicher, durch Entfernen der Zuweisung oder Wiederherstellen der Rolle.
>   Bis dahin scheitert bei einer aktiven Identität auch der Entzug ihrer übrigen Rollen. Ist sie gesperrt, gelingt er
>   im System (I10 b)); im Ziel wirkt er spätestens mit dem Aufheben. — **Ausgang:** bei der Closure.

**F-2.** I12 lautet:

| I12 | `E` nicht bestimmbar, je allein: a) so viele eigene Zuweisungen, wie `DesiredStateRecorder` höchstens liest; b) `permissions` einer zugewiesenen Rolle ist keine Liste von Texten, darunter `UndeterminedValue`; je Übergang nach `SECURITY_HOLD`, `TEMPORARY_ABSENCE` und `LEFT` | bei den ersten beiden wie I9; bei `LEFT` ein Auftrag ohne Zuordnung; das Konto ist jeweils deaktiviert; bei `ACTIVE` bricht die Änderung weiter ab | Unit | die Grenze bricht die Sperre ab; der Wert von `permissions` bricht die Sperre ab; ein solcher Wert gilt als leere Liste |

Der Satz nach der Tabelle lautet: „I12 gehört zur selben Klasse: Höchstzahl und Wert von `permissions` brechen heute
jede Meldung, auch die einer Sicherheitssperre. Bei `ACTIVE` bleibt der Abbruch.“

**F-3.** Der Satz zu `TGT-CT-03` wird ersetzt:

> `TGT-CT-03` prüft das fehlende `assignments` bisher allein mit `ACTIVE`. Dieser Slice ergänzt den Schritt `DISABLED`
> ohne `assignments` an einem aktiven Konto mit Zuordnungen: Es ist deaktiviert, die Zuordnungen bestehen.

| I13 | `TGT-CT-03`, neuer Schritt: aktives Konto mit einer Zuordnung der Positivliste und einer fremden; Vorgabe `DISABLED` ohne `assignments` | Konto deaktiviert, beide Zuordnungen bestehen, keine Differenz | Unit (Double), Integration (Keycloak) | neuer Defekt im Double: `DISABLED` ohne `assignments` entzieht alles |

Dateitabelle, dazu:

| `ProvisioningTargetContract.kt`, `MemoryProvisioningTarget.kt`, `TargetCatalog.kt` (`open-iam-testing`) | update | Schritt und Defekt zu `TGT-CT-03` (I13) |

Closure, dazu: „`make integration-test-open-iam-connector-keycloak` ist gefahren, sein Stempel committet.“ DoD und
Satztabelle nennen „I9 bis I13“, der Satz SPEC-450 Nr. 2 c) (fehlendes Feld) erhält I9 und I13.

**F-4.** Der Punkt „Sofort, ohne Wiederholung“ lautet:

> - **Sofort, ohne Wiederholung:** Fehlt die Rolle wegen einer gleichzeitigen Löschung, ist diese schon committet, und
>   der Auftrag der Sperre überholt ihren. Die Zuordnung bleibt am deaktivierten Konto bis zur nächsten Ableitung,
>   spätestens bis zum Aufheben, das sie vor dem Aktivieren entzieht.

**F-5.** In §3 unter der Matrix:

> Welche Kennung aus einer entfernten Zuweisung stammt (I8 c)) und welche aus einer geänderten Rolle (I8 b)),
> entscheidet `ProvisioningMutationParticipant`: Er übergeht die fehlende Identität einer entfernten Zuweisung; der
> Recorder weist jede andere fehlende mit `CONFLICT` ab.

| `Basiskomposition.kt`, `ProvisioningModuleStartTest.kt` (`referenzanwendung`), `AuftragLoeschungTest.kt` | update | Objektspeicher am `ProvisioningMutationParticipant` |

**Hinweis zu I9 bis I12, kein Befund:** Auf `main` gibt es keinen Übergang nach `DISABLED`. Die Fälle stellen den
Zustand im Verzeichnis-Double um und rufen `changed` in derselben Transaktion; „Zustand unverändert“ in I10 a) belegt
hier allein, dass die Ausnahme den Aufrufer erreicht und kein Auftrag entsteht.

## Negativbefunde

- **Nachschau zum Planreview:** I7 a) bis d), I8 a) und b) und die Satztabelle tragen die verlangten Wortlaute.
- **`s-794-sperre.patch`:** kein Widerspruch zu ADR oder Lastenheft, kein Verstoß gegen die Decken-Regel; jeder neue
  Satz hat mit F-2 und F-3 eine Zelle oder eine benannte Ausnahme. Er lässt sich auf `b934b38f6` anwenden.
- **Allein die vorhandenen Rollen nennen:** zu Recht verworfen; SPEC-450 Nr. 2 c) macht jede genannte Menge vollständig.
- **Löschung:** `replayDeletion` verwirft die Aufträge, und `applied` meldet die gelöschte Identität nicht.
- **Gleicher Sollzustand:** Eine zweite Änderung bei weiter fehlender Rolle erzeugt keinen weiteren Auftrag (I10 b)).

## Summary

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 3 | 2 | 0 |

**Finding-Klassen:** Weg ohne Umsetzung, Abschalten scheitert an `E`, Beleg deckt den Fall nicht, Begründung falsch,
unvollständige Liste.

## Verdikt

**Spezifikation frei:** Der Patch kann ohne Änderung nach `main`. **slice-794 frei nach Übernahme von F-1 bis F-3**;
F-4 und F-5 gehen im selben Zug mit. Eine weitere Nachschau ist nicht nötig, wenn die Wortlaute übernommen sind.
**I12 bestätigt**, ohne eigenen Slice.

**Übergabe:** an den Planner (Plan) und den Architect (F-1, F-4 in seinem Wortlaut).
