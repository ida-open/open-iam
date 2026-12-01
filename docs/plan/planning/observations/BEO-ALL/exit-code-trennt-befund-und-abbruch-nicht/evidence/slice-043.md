**Vorgang:** slice-043
**Fund:** Mit `set +e` vor der Pipe endete eine gescheiterte Auswertung mit Exit 0 und eine nicht ausführbare
Gegenprobe mit Exit 1 (Review F-7, korrigiert in `cf76d24`); `make skalierungsmessung` endet bei Befund und Abbruch
gleich mit Exit 2 von `make` (Verifikation V-3).
