# Nachverifikation zu V-3 von slice-377 am 2026-12-20

**Prüfstand:** Hauptzweig-Vorgänger `98d91439a`, Änderungen von slice-377 bis `e4a8f3b1f`.
Für V-3 ändert die Nacharbeit `ModelRuleReadingTest.kt` und die Sensorbeschreibung.
Verifier, GPT-6. Prüfung vorhandener Artefakte nach `v7.0.0` · `regelwerk/modul-11-verification.md`.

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

**Eingangs-Kontext.** Slice-377 §§2–3, [Erstverifikation](2026-12-20-slice-377-verifikation.md),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
[SPEC-387](../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 9 b) (4).

## Richtungsnachweis

Der Lieferstand wählt das Anfangsende anhand von `direction`. Der Test prüft den Regelpfad mit
`document_owner` in Vorwärtsrichtung und den Zielpfad mit `identity_unit` in Rückwärtsrichtung.
Beide gültigen Pfade erwarten eine leere Fehlerliste. Auf JDK 21 und 25 bestehen alle 18 Fälle der Testklasse.

In der Wegwerfkopie desselben Stands verlangt der gemeinsame Modellleser für jede gültige Richtung, dass beide
Relationsenden zu den zulässigen Starttypen gehören. Der Abgleich des Anfangsendes ist damit richtungsunabhängig.
Durch `assertAll` erscheinen die Abweichungen für beide Pfade im selben Fall. Auf jedem JDK meldet der Fall
zwei unerwartete Verstöße des Typs `RULE_PACKAGE_REJECTED` an den vollständigen Feldpfaden:

- `$.policyModel.rules[1].path[0].relation`
- `$.policyModel.rules[1].target.path[0].relation`

Die Vergleichsberichte der Testklasse nennen auf jedem JDK insgesamt fünf fehlgeschlagene Testmethoden.
Der Nachweis stützt sich auf die beiden Assertions der benannten Methode.
Die Artefakte liegen unter `open-iam-377-richtungsprobe.g6AFrY0k`: Lieferstand-XML beider JDKs,
`lieferstand-test.log`, `modellleser.diff`, `zweites-ende-test.log` und beide Abweichungs-XMLs.

## Verdikt

**V-3 geschlossen.** Die neue Gegenprobe belegt die in §3 benannte ignorierte Richtung für beide gültigen Pfade.
Die Erstverifikation belegt die gesonderten Rotläufe für fehlerhaftes `repeat` und das zusätzliche Feld.
Zusammen decken die Nachweise alle drei in §2 geforderten Felder ab. **V-2 bleibt offen und blockiert die Closure.**
