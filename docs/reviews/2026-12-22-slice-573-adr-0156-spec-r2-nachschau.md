# Review-Report: slice-573 — 2026-12-22

**Review-Art:** gemeinsames Spec-Review nach MR-005 (ADR mit Spec-Entwurf), gezielte unabhängige Nachschau R2 zu F-1
bis F-4 des [R1-Berichts](2026-12-22-slice-573-adr-0156-spec-r1-review.md), dazu die R2-Änderungen auf neue Fehler.

**Gegenstand:** R2 `75f2f502c`, Differenz zu `a7b4f2153` (Patch SHA-256
`60c2a958830cf922042a2520697ba799d5877fad9d33aefb7a9711815d6c5d61`, deckungsgleich mit dem git-Diff), Gesamtentwurf
gegen `0ab251826`.

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan `slice-573`, Bauanschluss in `slice-541`, Prüfübergabe des Verfassers zu R2 und R1-Bericht.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) (Proposed).
- [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore).
- Spezifikation: SPEC-119, 138, 139, 451, 531, 674–682 und 988; SPEC-225, 365, 408, 428 und 441 in den
  einschlägigen Teilen. Sicht: ARC-222 und ihre Sequenz.
- `AGENTS.md` (Hard Rules), `harness/README.md`.

---

## Findings

Ausgang der R1-Befunde:

| R1 | Ausgang | Beleg |
|---|---|---|
| F-1 HIGH | **behoben** | SPEC-675 Nr. 5 c) (1)–(3) und d), `PRV-CT-58`. Ohne neue öffentliche Portform umsetzbar, siehe unten. |
| F-2 HIGH | **teilweise behoben** | SPEC-676 Nr. 1 a)–c), SPEC-679 Nr. 3, `PRV-CT-48`: Für Nicht-IAM-Fachdomänen ist der Belegfluss bestimmt (Ursprung aus der Kompositionsbindung, Mengenvergleich, dieselbe Transaktion). Für `iam` fehlt er (N-2), die Restore-Regel widerspricht einer Zusage (N-1). |
| F-3 HIGH | **behoben** | SPEC-677 Nr. 2 e) (1)–(3) stimmt mit SPEC-138 Nr. 3/8, SPEC-139, SPEC-365 Nr. 2 und SPEC-119 Nr. 3 überein; `PRV-CT-42`, `-44`, `-60`, `-62`. Restunschärfe N-4. |
| F-4 MEDIUM | **behoben** | SPEC-676 Nr. 3 letzter Satz, SPEC-677 Nr. 2 e) „Jede nach SPEC-676 Nr. 3 fachlich autorisierte Schutzmaßnahme“, auch bei Vorsperre nach d); beobachtet in `PRV-CT-42`, `-44`, `-48`, `-60`, `-62`. |

**F-1, Umsetzbarkeit ohne neue Portform:** Der Weg trägt mit den vorhandenen Eingaben.

- `adopt` liefert `ResourceRef`, `managedFields` und `managedMembers`.
- `OrderStore.create` liefert den ganzen `ProvisioningOrder` mit `desiredVersion`, `bindingId` und je `WriteOperation`
  Ressource, Felder und Mitglieder.
- Die `resourceId` kennt die Fachdomäne aus `RecordResult.resources` und `resource(...)`, auch bei leerer
  Operationsliste.
- Die Bindungsrevision kennt sie aus den Rückgaben von `proposeBinding` und `approveBinding`; eine beim Start gesperrte
  Bindung schreibt ohnehin nicht.

Voraussetzung ist, dass `ResourceRef.externalKey` im Zielvertrag die stabile Identität trägt. Sonst ist die generische
Erstübernahme ausgeschlossen; das ist ausdrücklich benannt.

Neue Befunde der Nachschau:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | R2 setzt bei jedem Restore die Vollständigkeitsbelege des Mandanten zurück. Bis zum vollständigen Wiederaufbau, der erst nach der Arbeitsaufnahme läuft, sind Entfernungen gesperrt. Lastenheft und SPEC-680 sagen dagegen zu, dass ein Entzug auf eine eigene Ressource nach dem Restore sofort läuft; keine Stelle regelt den Vorrang. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) und Kriterium „Entzug ohne Einträge in der Ablage“ | `spec/specification.md` SPEC-676 Nr. 1 c) „Bei Restore setzt der bestehende“ (Z. 29786) mit SPEC-675 Nr. 2 a) „bleibt die Ressource für Entfernungen gesperrt“ (Z. 29446), gegen SPEC-680 Nr. 2 „auf eine Ressource mit Eigentumsnachweis läuft sofort“ (Z. 30136), `PRV-CT-09`, `PRV-CT-25`, `PRV-CT-35` | ja, `PRV-CT-09` nach dem Bau | Zwei Stellen derselben Festlegung ohne Abgleich |
| N-2 | HIGH | Für `iam` erzeugt kein genannter Weg den verlangten Vollständigkeitsbeleg. SPEC-676 a) verlangt den ganzen Bestand des Mandanten in einer Transaktion. Die genannten Grundlagen sind Einzeländerungen (SPEC-225, SPEC-451 Nr. 6) oder eine Neuableitung je Ziel, nur nach Freigabe, in Gruppen von 500 Paaren je Transaktion (SPEC-408 Nr. 7 d), SPEC-409); SPEC-531 führt keine Arbeit für den Aufbau. Übernommene Paare zählen ausdrücklich nicht. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e), Rest von F-2 | `spec/specification.md` SPEC-676 Nr. 1 „Für `iam` bleibt die fachdomäneninterne autoritative Erfassung“ (Z. 29805–29811) und „Eine Erstaufnahme“ (Z. 29785), gegen SPEC-674 Nr. 4 d) „provisioniert ohne Unterbrechung weiter“ (Z. 29383), `PRV-CT-27` | nein, der Weg ist erst festzulegen; `PRV-CT-48` ist im Plan 541 nur „B“, nicht „I“ | Zugesagte Entscheidung ohne gesicherten Eingangsbeleg |
| N-3 | MEDIUM | Eine einzige unvollständige Erfassung entzieht den Beleg für den ganzen Mandanten und die ganze Fachdomäne, und allein ein Vollaufbau stellt ihn her. [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) sperrt „die Ressource“, deren Bedarf unvollständig ermittelt ist. Unbeteiligte Ressourcen verlieren damit ihre Entfernungen. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) | `spec/specification.md` SPEC-676 Nr. 1 c) „des betreffenden Mandanten und der Fachdomäne in derselben Transaktion entfallen“ (Z. 29780) | nein | Sperre reicht weiter als ihr Anlass |
| N-4 | MEDIUM | Für `iam` ist der Ausgang eines weiteren Auftrags auf einer schon wegen Mehrdeutigkeit gesperrten Ressource zweideutig: SPEC-677 Nr. 2 d) weist zuerst mit `WRITE_LOCKED` ohne genannten Zustand ab, e) (1) verlangt `MATCH_AMBIGUOUS` in `QUARANTINED`. `PRV-CT-42` prüft diesen Folgeauftrag nicht ausdrücklich. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), Rest von F-3 | `spec/specification.md` SPEC-677 Nr. 2 d) „Situationssperre aus einem mehrdeutigen Befund“ (Z. 29879) gegen e) (1) (Z. 29895) | ja, IAM-Fall mit zweitem Auftrag | Zwei Stellen derselben Festlegung ohne Abgleich |

N-1 und N-2 blockieren die Vorlage. N-3 und N-4 blockieren nicht; N-3 betrifft dieselbe Festlegung wie N-1 und N-2.

**Failure-Szenario N-1:** Eine Fachdomäne ohne IAM hat im Sicherungsstand einen offenen Auftrag, der ein Mitglied aus
einer eigenen Gruppe entfernt. Der Betreiber initialisiert mit Restore-Angabe, der Beleg entfällt. Der Worker weist die
Entfernung wegen unvollständigen Bedarfs ab, der Zugriff bleibt im Ziel bestehen. Das Kriterium im Lastenheft verlangt
an genau dieser Stelle „Läuft der Entzug sofort“.

**Failure-Szenario N-2:** Ein IAM-Bestand wird auf die Bibliothek umgestellt und beginnt ohne Beleg. Ein Entzug, der auf
der Vollständigkeit beruht, geht nach SPEC-677 Nr. 2 e) (3) in `RETRYABLE` und nach 8 lesenden Wiederholungen (SPEC-210)
in `QUARANTINED` mit `RETRIES_EXHAUSTED`. Weil kein Weg den Beleg herstellt, scheitert auch die Wiederaufnahme.

**Einordnung zu N-1 und N-2:** Welche IAM-Entzüge betroffen sind, hängt daran, ob ein Paar mit Sollzustand `DISABLED`
als lebender Bedarf zählt; der Entwurf sagt es nicht. Für entfallene Bedarfe und entfernte Mitglieder generischer
Fachdomänen ist die Sperre eindeutig.

**Klasse wiederholt:** N-2 gehört zur R1-Klasse „Zugesagte Entscheidung ohne gesicherten Eingangsbeleg“ (F-1, F-2), N-1
und N-4 zur Klasse „Zwei Stellen derselben Festlegung ohne Abgleich“ (F-3). Verlangt ist deshalb die vollständige
Abdeckung statt einer Einzelkorrektur: jeder Vorgang, der den Vollständigkeitsbeleg herstellt, erhält oder entzieht
(Erstaufnahme, Upgrade, reguläre Änderung, unvollständige Erfassung, Restore), je für `iam` und andere Fachdomänen,
gegen jede Zusage zu Entzug, Restore und Upgrade.

### Abgleich mit dem Lastenheft

`spec/lastenheft.md` ist gegenüber `0ab251826` unverändert. In den R2-Änderungen ist keine Erweiterung von
[LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
gefunden. Der Ausschluss der generischen Erstübernahme ohne belegte Freigabe präzisiert d) und
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i). Abgeschwächt
wird [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) durch N-1; N-3 sperrt
weiter, als [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) es verlangt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md`, Freigabebeleg und Übernahme (SPEC-674 Nr. 3, SPEC-675 Nr. 5) | geprüft, ohne Befund |
| `spec/specification.md`, IAM-Fehlerabbildung (SPEC-119, SPEC-138, SPEC-139, SPEC-365 gegen SPEC-677 Nr. 2 e)) | geprüft, allein N-4 |
| `spec/specification.md`, Sicherheitsmeldung (SPEC-676 Nr. 3, SPEC-677 Nr. 2, SPEC-679, SPEC-681) | geprüft, ohne Befund |
| Öffentliche Portdeklarationen | Vergleichsauszüge des Verfassers bytegleich; der R1-R2-Diff ändert keinen Deklarationsblock |
| `spec/architecture.md` (ARC-222, Sequenz) | geprüft, ohne eigenen Befund; keine ADR- oder Slice-Nennung in den neuen Spec-Zeilen |
| `docs/plan/adr/` ([ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md), Proposed) | geprüft; Nr. 2 trägt dieselbe Restore-Regel wie N-1, sonst ohne Befund. `Schärft:` nennt SPEC-676 Nr. 3 jetzt mit |
| `docs/plan/planning/` (Pläne 573 und 541, R2-Zeilen) | geprüft; `PRV-CT-48` ohne IAM-Anschluss, siehe N-2 |

**Suchausdrücke:** `Bedarfsermittlung`, `Bedarfsvollst`, `Vollständigkeitsbeleg`, `DesiredStateRecorder`, `OrderStore`,
`WRITE_LOCKED`, `MATCH_AMBIGUOUS`, `laufen sofort`, `TARGET_DERIVATION_BATCH_SIZE`; gelesen wurden dazu SPEC-119, 138,
139, 225, 365, 408, 428, 441, 451, 531, 674–682 und 988 (225, 365, 408, 428 und 441 in den einschlägigen Teilen) sowie
[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore), 62 und 63.

**Nicht geprüft:** unveränderte R1-Teile, Gates und Produktläufe. Den Doku-Lauf des Verfassers
(0 Befunde) habe ich nur gelesen.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich · Zugesagte Entscheidung ohne
gesicherten Eingangsbeleg · Sperre reicht weiter als ihr Anlass.

## Verdikt

**Merge-blockierend:** ja — noch nicht zur Annahme vorlegen. F-1, F-3 und F-4 sind behoben, F-2 nur für
Nicht-IAM-Fachdomänen. R2 bringt einen neuen HIGH-Widerspruch (N-1); der Rest von F-2 ist als N-2 geführt. N-3 und N-4
sind MEDIUM und blockieren nicht: Der Prüfauftrag lässt nur echte Fehler blockieren, und beide lassen keine
Schutzwirkung still ausfallen.

**Übergabe:** Die Findings gehen an den Verfasser des Entwurfs (Architect), die Finding-Klassen zusätzlich in die
Closure von `slice-573`. Der Report ersetzt keine Verifikation.
