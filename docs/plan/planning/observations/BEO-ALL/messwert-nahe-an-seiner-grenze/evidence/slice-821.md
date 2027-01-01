**Vorgang:** slice-821
**Fund:** Die vollständige Übersetzung in einem frischen Arbeitsbaum füllt den Gradle-Scope bis zur Grenze von 3 GiB.
Nach `anon` und `kernel` bleiben rund 300 MiB, `oom_kill` war 0. Wächst der Quelltext, kann ein solcher Lauf am
Speicher scheitern. Mit zwei Gruppen erlischt dann die Freigabe. §3 C des Plans nennt die nächsten Schritte.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-31-slice-821-verifikation.md) V-3 und
[Messbericht](../../../../../adr/belege/0241/messbericht.md).
