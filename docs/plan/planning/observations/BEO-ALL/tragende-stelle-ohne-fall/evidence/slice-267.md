# slice-267

Beim Lesen eines zulässig nur vom Autor unterzeichneten Modellstands braucht der Compiler
die Integritätsprüfung des gespeicherten Freigabenachweises. Die PostgreSQL-Gegenprobe
verändert die historischen Signaturbytes bei unverändertem Digest. Der Compiler
weist den Stand ab und verwendet seine Prüffälle erst nach der Signaturprüfung.

[Review](../../../../../../reviews/2026-12-08-slice-267-r4.md).
