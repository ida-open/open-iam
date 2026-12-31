# Nachvalidierung für den Planner · Slice 699 · D-1

**D-1 ist geschlossen. Der E2E-Abschluss kann beginnen.** Die Anleitung erklärt, wann eine abgewiesene Vergabe den
Prozess beendet und wann der Entzug trotzdem folgt. Der fachliche Befund aus `/tmp/699-validierung.md` bleibt im dort
abgegrenzten Umfang grün. Es bleibt kein offener Validierungsbefund.

**Grundlage.** Eigenes Teilarchiv von `09861104318d71ce16fed75e9fb27336575ce54e` mit Lastenheft, Spezifikation und den
drei Nutzeranleitungen. Die Nachverifikation `/tmp/699-verifikation-d1.md` bestätigt die unveränderten
Prozesswirkungen und die erfolgreiche Dokumentationsprüfung. Maßstab sind
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) samt Grenzfall der späteren Änderung und
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).

## Was Regelautoren und Betrieb jetzt entscheiden können

- **Versetzung mit ausstehendem Entzug.** Die endgültig abgewiesene Zuweisung kann bei `ObjectChanged.v2` ausfallen.
  Die betroffene Person erhält die neue Rolle nicht, die alte kann ohne Fehlversuch enden. Die Abweisung auf dem
  Ereignisstand bleibt im Audit. Bei `COMPLETED` prüft der Betrieb über `omitted` und die Schrittkennung, welche
  Arbeit ausblieb und heute noch nötig ist.
- **Dieselbe abgewiesene Zuweisung ohne ausstehenden Entzug.** Bleibt der eigene Vorteil der maßgebliche Fehler, endet
  die Instanz unmittelbar in `FAILED`. Auch `CAUSES_MISSING` erlaubt keine Fortsetzung nach dieser Ausnahme. Eine
  maßgebliche Verletzung einer Validierung unterliegt der Wiederholungsregel.
- **Letzte Ersetzung mit zwei Abweisungen.** Bei `RELATION_INVALID` am aktuellen Stand und einem zusätzlich
  auditierten eigenen Vorteil am Ereignisstand zählt der Versuch wegen `RELATION_INVALID`. Wer im Audit die Abweisung
  sieht, kann damit zwischen Wiederholung, Auslassen und endgültigem Abbruch unterscheiden.

Die Schlussfolgerungen aus `docs/user/regelpakete.md` Z. 266–289, 487–492 und 609–640 stimmen mit
`docs/user/auftraege-und-warteschlangen.md` Z. 330–339 und `docs/user/betrieb-audit.md` Z. 181–194 überein. Sie passen
zu SPEC-401 Nr. 4 k) (1), (2) und (6) und den drei erfolgreichen Fällen in `ProcessRejectionTest` zur abgewiesenen
Vergabe mit und ohne Entzug und zum letzten Entzug mit zweitem Fehler. Die XML-Ergebnisse liegen unter
`/tmp/699-live-evidence/core/blf/core/blf-process/build/test-results/test`.

Die Nachvalidierung nutzt bestehende Ergebnisse. Sie umfasst keinen neuen Build oder E2E-Lauf. Die Grenzen des
Vorlaufs aus der Erstvalidierung gelten fort.
