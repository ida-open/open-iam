# Review-Report: slice-564 — Nachschau zum Messprofil A — 2026-12-20

**Review-Art:** Nachschau des Plan- und Design-Reviews zu F-1 bis F-4.

**Gegenstand:** R2 des Abschnitts „Betreiberports der Skalierungsmessung“ im Plan von `slice-564`.
Hauptzweigbasis `98d91439a`, darauf der Slice-Plan und die drei Betreiberargumente in `Basiskomposition.kt`.
Der geprüfte Patch hat SHA-256 `4099c8b9c7c9ea17f3cedf17a7cb75c47e36da84f2db244592814202a726c7d6`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

- [Erstes Planreview](2026-12-20-slice-564-messprofil-a-planreview.md),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework).
- [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  SPEC-203 Nr. 2, SPEC-411 Nr. 6 und 7 sowie SPEC-267.
- `git apply --check --whitespace=error-all` war auf dem separaten Archiv und der WIP-Kopie erfolgreich.
  Der im Archiv angewandte Abschnitt stimmt mit der vorgelegten Lesefassung überein.

## Nachschau der Findings

**F-1 · Überschneidende Belegziele · im Plan geschlossen.**
Der Launcher reserviert vor dem ersten Ausgabezugriff die vier Dateipfade des Skripts und den Diagnose-Unterbaum.
Der Anspruch gilt auch noch beim TSV-Export im Abbau. Die Reservierung ist je Nutzer checkoutübergreifend.
Beim Test überlappt das zweite Hauptziel mit der Rechte-CSV oder einem Pfad im Diagnose-Unterbaum.
Beide Startreihenfolgen, ein Alias und der disjunkte Erfolgsfall unterscheiden eine wirksame Sperre von einer,
die nur gleiche Protokollnamen erkennt. Ausstehend sind Exit 2 vor der ersten Änderung, unveränderte Belege und
gleichzeitige Bereitschaft der disjunkten Läufe am Launcher.

**F-2 · Tragende Stelle ohne Fall · im Plan geschlossen.**
`checkDatabase` öffnet den Writer. R2 fordert zusätzlich den produktiven Purge mit einer zuvor gelesenen Marke.
Nach erfolgreichem Purge muss sie in einer frischen Sitzung fehlen. Bei falschem Purger-Secret muss sie erhalten
bleiben. Die Katalogprüfung umfasst die effektiven Tabellen- und Schemarechte, Eigentum und erreichbare Rollen.
Eine zusätzliche UPDATE-Erlaubnis muss auffallen. Beide Zugänge und die Rechte am installierten Schema sind beim
Lauf außerhalb des Messfensters zu belegen.

**F-3 · Positive Gegenprobe ohne unterscheidende Eingabe · im Plan geschlossen.**
`TestPki.answered` zeichnet Ausstellerindex, Seriennummer und Status einer OCSP-Antwort auf. R2 ordnet die
Antworten zu Blatt und Zwischenzertifikat einer einzelnen frischen A-Verbindung in einem eigenen Zeitfenster zu.
Ein fehlender Rückruf führt selbst bei erfolgreicher SQL-Verbindung zum Befund. Ob die A-JVM über den gemeinsamen
Namensraum beide erwarteten Antworten erhält, ist am realen Compose-Einstieg zu belegen.

**F-4 · Tragende Stelle ohne Fall · im Plan geschlossen.**
Die Laufprobe prüft Mounts, effektive Nutzer und Zugriffe bei laufenden Diensten. Sie erfasst die lokale Kopie
des Serverschlüssels im privaten tmpfs des Archivcontainers sowie den fehlenden Secret-Mount beim B-Client.
Schreibbarer Client-Mount und zu weit lesbare Serverkopie haben eigene Fehlerkriterien. Ein definierter SQL-Fehler
macht auch die Ausgabepfade der Einrichtung prüfbar. Der Abgleich verwendet frisches Testmaterial und meldet nur
Prüfort und Treffer. Ein eingesetzter synthetischer Marker muss erkannt werden. Die wirksamen Rechte, temporären
Ausgaben, Prozessdaten, Container- und Datenbanklogs und erhaltenen Belege sind am laufenden Aufbau zu prüfen.

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 sind im korrigierten Plan geschlossen.
Für die temporäre Messumgebung ist keine weitere normative Entscheidung erforderlich.

**Übergabe:** Der freigegebene R2-Abschnitt kann in `slice-564` übernommen werden. Die Nachschau war statisch.
Die Implementierung schuldet die genannten Laufzeitbelege sowie den vollständigen Messlauf für A und B.
