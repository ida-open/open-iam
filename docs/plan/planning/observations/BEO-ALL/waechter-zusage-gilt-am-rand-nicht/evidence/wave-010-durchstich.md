**Vorgang:** wave-010-durchstich
**Fund:** Der `commit-msg`-Hook nahm jeden Betreff mit „Merge “ oder „Revert “ aus, nicht nur die, die git bildet, und
erkannte die Schnittlinie von `git commit -v` mit CRLF nicht (Review der Closure F-6).
