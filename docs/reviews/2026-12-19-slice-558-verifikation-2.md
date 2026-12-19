# Verifikation für Slice 558 vom 2026-12-19, Nachrunde

**Review-Art:** Verifikation, Nachrunde zu den Befunden V-1 bis V-7 der ersten Runde
(`docs/reviews/2026-12-19-slice-558-verifikation.md`, Commit `19f6d8469`), gegen DoD, Plan und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `8d9d10894` auf Zweig `slice-558`; geprüft sind die fünf Korrektur-Commits `f6a1bd947`, `006b5122d`,
`4899d3080`, `ed4782382` und `8d9d10894` und die Frage, ob sie neue Lücken öffnen. Die Spezifikation und die Sicht
ändern sich seit `55e574748` nicht (`git diff --stat 55e574748..HEAD -- spec/` nennt allein `spec/lastenheft.md`).

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-19.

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

- Der Bericht der ersten Runde mit V-1 bis V-9 und seinen Belegdateien (Zeilen-Abschnitts-Zuordnung der geänderten
  Spezifikation, Menge der geänderten `SPEC-*`).
- Die Diffs der fünf Korrektur-Commits; slice-558 §1 bis §7 am Stand `8d9d10894`.
- Die ADRs mit Referenz-Nachzug:
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md).
- Die 17 Pläne in `docs/plan/planning/open/`, die `006b5122d` ändert, und die übrigen Pläne in `open/`.
- `AGENTS.md` §3.5, §3.7, §6.

## Laufbelege

| Sensor | Stand | Ergebnis | Herkunft |
|---|---|---|---|
| `make gates` | `ed4782382` | grün | Meldung des Koordinators; `.harness/state/gates-passed.head` nennt `ed4782382`. Der Lauf auf `8d9d10894` lief beim Schreiben noch; nicht selbst gefahren, auf Anweisung. `8d9d10894` ändert allein eine Zelle in `spec/lastenheft.md`. |
| `make stempel-check` | `8d9d10894` | Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt | selbst gefahren, ohne Docker, unter `systemd-run -p MemoryMax=3G`; Arbeitsbaum danach unverändert |
| E2E-Targets | — | nicht gefahren | kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff |
| `make docs-check-host` | dieser Bericht | Exit 0, 0 Befunde | selbst gefahren |

## Abgleich je Befund der ersten Runde

| Befund | Korrektur | Prüfung | Ergebnis |
|---|---|---|---|
| V-1 Nachzug der Herkunfts-Slices | `006b5122d` | Suche nach „Architect“, „Lesart“, „bedingt“, „falls“, „nach dem Merge von“ in §1 bis §4 der 17 geänderten Pläne; Gegenprobe der in V-1 genannten Stellen in slice-375, slice-377, slice-378, slice-436, slice-446, slice-545; slice-378 nennt jetzt `SPEC-382` Nr. 1 c), h) und Nr. 8 statt einer Festlegung nach dem Merge | geschlossen in §1 bis §4; Rest im Kopf von slice-435 und in §6 von drei Plänen (V2-2) |
| V-2 DoD-Zeile „Lastenheft“ | `4899d3080` | Die Zeile nennt den Lastenheft-Commit, die Version 0.110.0 und die Freigabe; §7 nennt den Ort der Planänderung | geschlossen auf `4899d3080`; durch `8d9d10894` wieder unvollständig (V2-1) |
| V-3 `Schärft:` | `f6a1bd947` | Vereinigung der `Schärft:`-Felder neu gegen die geänderten Abschnitte: `SPEC-107`, `SPEC-222`, `SPEC-280`, `SPEC-299` neu gedeckt; `SPEC-312`, `SPEC-315` nicht mehr genannt; `SPEC-446` Nr. 1 in den Feldern zu F01 und F01c, `SPEC-301` Nr. 5 f) im Feld zu F01c; `SPEC-125` g) (2) wandert zur Entscheidung, die die Zeile bewegt, (3) und (4) ändert der Diff nicht. Je ADR eine Zeile „Referenz-Nachzug“ in der Geschichte mit „Entscheidung unverändert“; keine der fünf ADRs liegt auf `main` | geschlossen |
| V-4 Kopf und Datei-Tabelle | `4899d3080` | Kopf nennt `SPEC-532` Anm. 7 Nr. 1, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) m); die Sicht nennt nur noch Kennungen mit geänderter Zeile; slice-534 und die nachgezogenen Pläne stehen in §3 | geschlossen |
| V-5 Satztabellen | `ed4782382` | Zeilen zu `SPEC-107`, `SPEC-222` Nr. 1 b), `SPEC-399` c), `SPEC-280` Nr. 3, `SPEC-299` Nr. 6, `SPEC-994` (Kopf); die Zeile zu F01b nennt `SPEC-312` und `SPEC-315` nicht mehr. Gegenprobe: jede geänderte `SPEC-*` steht im Plan (leere Differenzmenge) | geschlossen |
| V-6 §7 | `4899d3080` | 77 Fragen; Zählung je Gebiet aus der Fragentabelle nachgezählt: PK 31, PM 12, PI 8, PAA 22, SO 4, zusammen 77; Liefer-Punkte 31, 20, 26; der offene Punkt zur Satztabelle F01 ist entfernt | geschlossen |
| V-7 Historie 0.110.0 | `8d9d10894` | Wortdiff: allein die Verweis-Zelle wechselt von der Beschreibung auf „—“; laut Commit vom Operator freigegeben | geschlossen |
| V-9 Einordnungsbericht | `4899d3080` | liegt als `docs/reviews/2026-12-19-slice-558-einordnung-wave-004.md`, §7 verlinkt ihn; sein Commit `ec66b45dd` ist Vorfahr von `HEAD` | geschlossen |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V2-1 | LOW | Die DoD-Zeile „Lastenheft“ sagt, der Diff ändere `spec/lastenheft.md` „allein im Commit `cd577baff`“. `8d9d10894` ändert die Datei ein zweites Mal (Verweis-Zelle der Historie 0.110.0). Dieselbe Angabe steht in §1 (Planänderung) und im Entwurf der Closure-Notiz. Die Freigabe durch den Operator deckt beide Commits; falsch ist allein die Ausschließlichkeit. | slice-558 §2, DoD „Lastenheft“ | `docs/plan/planning/in-progress/slice-558-…` Z. 125, 171, 1299 | ja: `git log --oneline main..HEAD -- spec/lastenheft.md` | DoD-Zeile widerspricht dem Diff (wie V-2) |
| V2-2 | LOW | Nachzug der Herkunfts-Slices außerhalb von §1 bis §4 unvollständig: slice-435 Kopf „Berührte Spec-Stellen“ nennt noch „je nach Lesart `SPEC-451`“ und nicht `SPEC-119` Nr. 3, obwohl seine Planänderung sagt, die Lesarten und die von ihnen abhängigen Zeilen entfallen. §6 von slice-446 (Z. 283, 285), slice-448 (Z. 415) und slice-452 (Z. 135) nennt Risiken „Lesart A mit anderem Verhalten“ bzw. „Lesart A oder B“, obwohl die Lesart festgelegt ist. | slice-558 §2 Liefer-Punkte, §5 | `docs/plan/planning/open/slice-435-…` Z. 18; `slice-446-…`, `slice-448-…`, `slice-452-…` §6 | ja: Suche nach „Lesart“ im Kopf und in §6 dieser Pläne | Nachzug der Herkunfts-Slices unvollständig (wie V-1) |

## Negativbefunde

- Kein Korrektur-Commit ändert die Spezifikation oder die Sicht; die Decken-Regel der ersten Runde gilt unverändert.
- Die Referenz-Nachzüge in den fünf ADRs ändern keine Entscheidung, keinen Status und keine Alternative; geändert sind
  allein `Schärft:` und je eine Zeile der Geschichte.
- Keine Planänderung in `006b5122d` weitet einen Herkunfts-Slice: Die geänderten Pläne nennen die festgelegten Stellen
  und lassen Code und Lifecycle unberührt. slice-412 behält „add (bedingt)“ für seine eigene offene Frage Q2, die
  slice-558 ausdrücklich nicht entscheidet; slice-523 nennt eine Spec-Änderung als eigenen Schritt des Architects,
  ohne Frage an slice-558.
- Die Ausnahme von slice-560 in §5 ist begründet: Er trägt die neue Frage N-3 und ist kein Herkunfts-Slice.
- `spec/lastenheft.md` ändert sich in `8d9d10894` allein in der Verweis-Zelle; Version, Datum und Änderungstext der
  Zeile 0.110.0 bleiben.

## Summary

Die Korrekturen schließen V-1 bis V-7 und V-9 in dem Umfang, den die erste Runde verlangt hat. Zwei Reste, beide aus
einer Klasse der ersten Runde: Die DoD-Zeile „Lastenheft“ ist durch den Commit zu V-7 wieder unvollständig (V2-1),
und der Nachzug der Herkunfts-Slices hat im Kopf von slice-435 und in §6 dreier Pläne die alte Wahl stehen lassen
(V2-2). Beide ändern keine Zusage und keine Festlegung; sie betreffen die Beschreibung des Stands.

**Finding-Klassen dieses Laufs:** DoD-Zeile widerspricht dem Diff (zweites Mal, nach V-2) · Nachzug der
Herkunfts-Slices unvollständig (zweites Mal, nach V-1). Nach der Regel für wiederkehrende Klassen verlangt dieser
Bericht die vollständige Abdeckung je Klasse statt der Einzelkorrektur:

- DoD-Klasse: jede Stelle des Plans, die Lastenheft-Commits nennt (§1, DoD „Lastenheft“, §7), nennt beide Commits
  oder keinen, und jede andere DoD-Zeile mit Commit- oder Zahlangabe wird gegen `git log main..HEAD` gehalten.
- Nachzugs-Klasse: Kopf, §1 bis §4 und §6 jedes in §3 genannten Herkunfts-Slice ohne „Lesart“, „je nach“ und
  „bedingt“, soweit sie eine von slice-558 entschiedene Frage betreffen.

## Verdikt

**BESTÄTIGT.** V-1 bis V-7 sind geschlossen, die DoD ist in der Sache erfüllt, und die Korrekturen öffnen keine Lücke
an einer Zusage, Festlegung oder Entscheidung. V2-1 und V2-2 sind LOW und blockieren nicht; sie sind vor der Closure
im Umfang der Abdeckung oben zu korrigieren, ohne weitere Verifikationsrunde.
Offen für die Closure bleibt `make gates` auf dem Stand, der nach `main` geht.

**E2E an der Closure:** nein — der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Übergabe:** V2-1 an den Planner (slice-558 §1, §2, §7), V2-2 an den Planner (Pläne von slice-435, slice-446,
slice-448, slice-452).
