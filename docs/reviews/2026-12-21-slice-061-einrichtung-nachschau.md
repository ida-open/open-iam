# Nachschau: slice-061, Einrichtung — 2026-12-21

**Rolle:** Reviewer · **Prüfstand:** `8e3acadc7` · **Gegenstand:** E-1 bis E-3 aus dem Einrichtungs-Code-Review.
**Norm:** SPEC-402 Nr. 7 j), SPEC-441 Nr. 4 g), SPEC-256 Nr. 1 b) und Nr. 2 b), SPEC-455 Nr. 2/4/5,
slice-061 §3 (Einrichtung und Wiederkehr), die unabhängige Einrichtungs-Auslegung des Architects. Geprüft wurde
allein der feste Commitstand. Eigene Läufe oder Änderungen wurden nicht vorgenommen.

## Befunde

| Befund | Ausgang | Auflösbarer Beleg |
|---|---|---|
| E-1, unvollständiges Standardprofil `legacy` | Der konkrete Legacy-Fehler ist geschlossen. Eine Gegenrichtung des vollständigen Profilabgleichs bei fortbestehenden historischen Layouts bleibt zu klären, siehe E-1a. | `LegacyStandCauseSetup.types`, `Referenzschema.standCauseProfile`, `StandCauseUpgradePlan.setupTypes`, `StandCauseUpgrade.install`; alle am Prüfcommit. |
| E-2, Wiederkehr mit unvollständigem Ziellayout | geschlossen | `PostgresStandCauseUpgrade.prepare`, `checkExtension`, `StandCauseUpgradePlan.prepare`/`binding`, `StandCauseUpgradeIntegrationTest` · `Einrichtung und Abschluss teilen den Commit und Wiederholung erhält spätere Mandanten`. |
| E-3, unzutreffende Rückgabe im KDoc | geschlossen | `PostgresStandCauseUpgrade.install` · `Liefert die Zahl neu kennzeichnender Mandanten, beim gebundenen Abschluss 0`. |

### E-1: vollständige Legacy-Registrierung

`LegacyStandCauseSetup` führt die drei tatsächlichen historischen Objektarten `identity`, `role` und `account`,
deren physische Spalten, die belegten fachlichen Aliasnamen und die drei Relationsarten mit der jeweiligen Quelle.
`LegacyStandCauseSetup.types` gleicht die Layoutinventur vollständig ab und prüft die neutralen Objektspalten sowie
die deklarierte Relationsquelle. Das Legacy-Profil verwendet `PostgresObjectStore`. Die Einrichtungsoperation
verwendet jetzt `plan.setupTypes`, die unabhängig von der aktuellen Prozess-Registry für diese drei Typen gebildet
und einschließlich der Mitgliedsmenge im Upgradeauftrag gebunden werden. Damit erreichen die geschuldeten
Typen und ihre Positionen die tatsächlichen Einrichtungsoperationen.

Der reguläre Durchstich `StandCauseUpgradePostgresTest` enthält nun den neuen Legacy-Altbestand und verwendet
`Referenzschema.prepareStandCauses` und `installStandCauses` am normalen Profileinstieg. Sein Orakel hält die drei
Setup-Datensätze sowie je Typ den unveränderten Fachwert und die Version, den `$id`-Träger, die bekannte
Attributposition, die alte Kantenmenge und den abweichenden Stand eines später hinzugekommenen Mitglieds fest.
Das Orakel für die spätere Position setzt den tatsächlich markierten Einrichtungsstand voraus. Die frühere alleinige
Identity-Registry würde diesen fachlichen Vertrag verfehlen. Ein erneuter regulärer Aufruf muss 0 ergeben.

**E-1a (MEDIUM, neue Gegenrichtung der Typmengenprüfung):** Der nachgezogene allgemeine Abgleich in
`PostgresStandCauseUpgrade.prepare` verlangt `expected.objects.keys == snapshotTypes`. §3 des Plans bindet
hingegen die vollständige physische Inventur einschließlich fortbestehender historischer Layouts und eigens den
Einrichtungssnapshot. Die schon geprüfte Auslegung des Architects unterscheidet diese beiden Mengen ebenfalls.
Bei einem korrekt dokumentierten Registry-Altbestand mit einem weiterhin installierten Layout eines früher
registrierten Typs umfasst das vollständige Layoutinventar mehr Typen als der aktuelle Snapshot. Die neue
Gleichheitsbedingung lehnt diesen im Plan berücksichtigten Bestand ab. Die Prüfung der vollständigen aktiven
Profilbindung und der historischen Inventur bleibt geschuldet. Der konkrete Legacy-Fehler ist behoben; die
Gegenrichtung wurde dem koordinierenden Agenten und Implementer zur fachlichen Klärung übergeben.

### E-2: gültiger Abschluss mit fortbestehender Trägerschemabindung

`StandCauseUpgradeBinding` enthält zusätzlich die unabhängig vorbereitete Erweiterungskatalogform. Diese wird
im Abschlussbeleg gebunden. `checkExtension` prüft die Vollständigkeit des Erweiterungskatalogs und dessen
physischen Digest. Der Wiederkehrpfad prüft zuerst den gebundenen Abschlussbeleg und danach diesen fortbestehenden
Katalog. Damit bleiben normale spätere Typ-/Mandantenanlagen möglich und die zugesagte Erweiterung wird weiterhin
geprüft. `complete` hält dieselbe Bindung bereits vor dem ersten Commit. Der tatsächliche PG-Integrationsfall
beobachtet die wirkungslose Wiederkehr, einen später angelegten Mandanten, die frische Zielinstallation, den
unvollständig wiederhergestellten Erweiterungsbestand und die unveränderte Schemafassung beim Abbruch.

### E-3: KDoc

Die deklarierte Resultatform stimmt nun mit der tatsächlichen Signatur `Int` und dem Verhalten `0` bei gültigem
Abschluss überein. Kein weiterer Befund an dieser Korrektur.

## Laufbelege

- `/tmp/061-setup-removal-final-r2.log` Zeile 550 belegt die tatsächliche Übersetzung des Durchstichquellsatzes,
  Zeile 720 den erfolgreichen Build. Der neue reguläre Legacy-Durchstich wird bei seiner vorgesehenen E2E-Closure
  ausgeführt. Eine ausgeführte Legacy-E2E-Abnahme ist durch diesen Lauf noch nicht belegt.
- `/tmp/061-setup-removal-form-review-r4.log` Zeilen 775, 833, 836–837 belegen die beiden grünen DDL-/PG-
  Integrationseinheiten. Der auf dem Prüfcommit eingecheckte Integrationsstempel trägt denselben beobachteten
  Hash `ca31f2e89af01639af7843c9699f083e36f21975b2441df9d03562abdfaf5f8f` und `PASS`. Damit ist auch der
  erweiterte gemeinsame Einrichtung-/Wiederkehr-/Rollback-Integrationsbestand tatsächlich gelaufen.
- Die nachfolgende Formprüfung desselben Protokolls hält die noch offen geführte Erweiterung der konkreten
  Erasure-Form fest. Diese wird im gesonderten Formreview beurteilt.

**Verdikt:** Die drei konkreten früheren Fehler sind behoben. E-1a hält die bereits zugesagte Behandlung
fortbestehender historischer Layouts im vollständigen Einrichtungsweg offen. Die spätere E2E-Abnahme bleibt
entsprechend der bisherigen Closure-Regel Bestandteil des Liefernachweises. Keine Produktänderung aus dieser
Nachschau.
