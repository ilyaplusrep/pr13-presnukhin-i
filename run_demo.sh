#!/usr/bin/env bash
# Usage: ./run_demo.sh N   (N = 1..20, defense item number)
set -e
cd "$(dirname "$0")"
N=$(printf "%02d" "$((10#${1:?Usage: ./run_demo.sh N  where N = 1..20}))")
FILE=$(ls demo/ru/edu/pr10/Demo${N}_*.java 2>/dev/null | head -1)
[ -n "$FILE" ] || { echo "Demo $N not found"; exit 1; }
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out $(find src demo -name "*.java")
java -cp out ru.edu.pr10.$(basename "$FILE" .java)
