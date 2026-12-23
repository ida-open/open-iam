#!/usr/bin/env bash
# doku-weg.sh — Pruefung, ob HEAD gegenueber einer Basis allein Dokumentation aendert (LH-QA-19). Zum Einbinden:
# .githooks/pre-push und .claude/hooks/stop-require-gates.sh rufen dieselben Funktionen; welche Basen gelten und in
# welcher Reihenfolge, sagt der Hook.
#
# MENGE. Dokumentation sind Markdown-Dateien (Endung .md) unter docs/ oder spec/ und Markdown-Dateien der Wurzel
# (README.md, AGENTS.md). Jede andere Datei unter docs/ oder spec/ (eine compose-Datei, ein Beleg-Skript, eine .kt)
# liest ein Gate aus `make gates`; ebenso eine Markdown-Datei in einem anderen Verzeichnis (harness/, tools/,
# stempel/, .claude/, .harness/, ein Projektverzeichnis): ein Test oder ein Stempel kann sie lesen.
#
# BASIS ist ein Commit oder ein Tree. Verglichen wird mit HEAD, nicht mit dem Arbeitsbaum. Der Vergleich ist ein
# Baumvergleich (`--no-renames`: eine Verschiebung nennt beide Pfade) und gilt auch nach einem Rebase.
#
# FEHLER. Kann git die Basis nicht vergleichen (sie fehlt, ist leer oder unlesbar), ist die Rueckgabe 1. Die Funktionen
# pruefen das selbst: In einer Bedingung des Aufrufers wirkt `set -e` in ihnen nicht.
#
# GRENZE. `make stempel-check` und `make umzugsbilanz` lesen auch Markdown unter spec/ und docs/; einen Fehler dort
# meldet erst der naechste Lauf von `make gates`.

# modus_grund <Basis> <Name> — setzt MODUS_TEXT auf den Grund, wenn `git diff --raw` zwischen Basis und HEAD einen
# Gitlink (160000), einen Symlink (120000) oder einen Wechsel zwischen zwei Modi nennt; sonst auf leer. Der Hash des
# Nachweises sieht keinen Modus. Eine Funktion in `$(...)` liefe ohne set -e: darum ein globaler Rueckgabewert.
modus_grund() {
  local raw alt neu rest
  MODUS_TEXT=""
  raw="$(git diff --raw --no-renames --no-abbrev "$1" HEAD --)" || return 1
  while read -r alt neu rest; do
    alt="${alt#:}"
    case "$alt $neu" in
      "160000 "*|*" 160000"|"120000 "*|*" 120000")
        MODUS_TEXT="seit $2 ${1:0:12} ist ein Gitlink oder Symlink hinzugekommen, entfallen oder geaendert (${rest#*$'\t'}); der Hash sieht ihn nicht."
        return 0 ;;
      "000000 "*|*" 000000") ;;
      *)
        if [ "$alt" != "$neu" ]; then
          MODUS_TEXT="seit $2 ${1:0:12} hat sich ein Dateimodus geaendert ($alt nach $neu: ${rest#*$'\t'}); der Hash sieht ihn nicht."
          return 0
        fi ;;
    esac
  done <<<"$raw"
}

# basis_versuch <Basis> <Name> <leer_ok> — Rueckgabe 0, wenn seit der Basis allein Doku geaendert ist: kein Modus-,
# Symlink- oder Gitlink-Wechsel, und jeder Pfad liegt in der Menge oben. Ein leerer Unterschied gilt nur mit leer_ok=1.
# Rueckgabe 1 setzt VERSUCH_GRUND.
basis_versuch() {
  local pfad
  local pfade=() fremd=()
  VERSUCH_GRUND=""
  if ! modus_grund "$1" "$2"; then
    VERSUCH_GRUND="git kann HEAD nicht mit $2 '${1:0:12}' vergleichen."
    return 1
  fi
  if [ -n "$MODUS_TEXT" ]; then
    VERSUCH_GRUND="$MODUS_TEXT"
    return 1
  fi
  mapfile -d '' -t pfade < <(git diff --name-only -z --no-renames "$1" HEAD --)
  if ! wait "$!"; then
    VERSUCH_GRUND="git kann HEAD nicht mit $2 '${1:0:12}' vergleichen."
    return 1
  fi
  if [ "${#pfade[@]}" -eq 0 ]; then
    [ "$3" -eq 1 ] && return 0
    VERSUCH_GRUND="der Nachweis deckt einen Inhalt, den HEAD nicht traegt: seit $2 ${1:0:12} hat sich nichts geaendert, und der Hash weicht doch ab."
    return 1
  fi
  for pfad in "${pfade[@]}"; do
    case "$pfad" in
      docs/*.md|spec/*.md) ;;
      */*) fremd+=("$pfad") ;;
      *.md) ;;
      *) fremd+=("$pfad") ;;
    esac
  done
  if [ "${#fremd[@]}" -gt 0 ]; then
    VERSUCH_GRUND="seit $2 ${1:0:12} hat sich ausserhalb des Doku-Wegs etwas geaendert (${#fremd[@]} Pfad(e), zuerst ${fremd[0]})."
    return 1
  fi
}
