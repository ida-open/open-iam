#!/bin/sh
# Läuft im Basis-Image: Distribution, Pakete der Paketverwaltung und Nennungen von GPL in ihren Lizenzdateien.
set -u
. /etc/os-release
echo "distribution: $PRETTY_NAME"
echo "pakete: $(dpkg-query -W -f='${Package}\n' | wc -l)"
total=0
gpl=0
for f in /usr/share/doc/*/copyright; do
  total=$((total + 1))
  grep -q -E '(^|[^L])GPL|GNU General Public License' "$f" && gpl=$((gpl + 1))
done
echo "lizenzdateien: $total"
echo "lizenzdateien mit nennung von GPL: $gpl"
for p in bash coreutils dpkg grep gzip tar sed findutils libc6; do
  f=/usr/share/doc/$p/copyright
  [ -f "$f" ] && echo "$p: $(grep -h -o -E 'L?GPL-?[0-9.]*\+?' "$f" | sort -u | tr '\n' ' ')"
done
echo "jvm ausserhalb der paketverwaltung: $(ls /opt/java/openjdk/legal/java.base/ 2>/dev/null | grep -E '^(LICENSE|ASSEMBLY_EXCEPTION)$' | tr '\n' ' ')"
