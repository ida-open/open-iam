# Eingabe: Zeilen "<Knoten> <pid> <Zeit> <Aufruf>" aller Knoten, nach Zeit sortiert.
# Ausgabe: ab dem ersten Schreiben der Marke jedes Schreiben der Marke, jedes fsync/fdatasync und die Antwort PubAck.
function datei(z,   a) {
  if (match(z, /<\/data\/[^>]*>/)) { a = substr(z, RSTART + 1, RLENGTH - 2); sub(/\/data\/jetstream\//, "", a); return a }
  return ""
}
index($0, marke) && /write/ {
  an = 1
  if (datei($0) != "") print $1, $3, "schreibt Marke in", datei($0); else print $1, $3, "sendet Marke ins Netz"
  next
}
!an { next }
/ (fsync|fdatasync)\(/ {
  art = (/fdatasync\(/) ? "fdatasync" : "fsync"
  if (/unfinished/) { offen[$1 " " $2] = datei($0); print $1, $3, art, "beginnt", datei($0) }
  else print $1, $3, art, "fertig ", datei($0)
  next
}
/<\.\.\. (fsync|fdatasync) resumed/ { print $1, $3, "sync   fertig ", offen[$1 " " $2]; next }
/EREIGNISSE.{1,6}seq/ && /write/ && !/\/data\// { print $1, $3, "sendet PubAck"; ack = 1; exit }
END { if (!ack) print "(kein PubAck in der Aufzeichnung gefunden)" }
