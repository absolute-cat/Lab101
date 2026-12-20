#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -d out src/*.java || exit 1
cp -r resources/location out/
echo "1 - Main (меню: лаба 5 + логування + вибір мови)"
echo "2 - ReflectionDemo (рефлексія)"
printf "Ваш вибір: "; read choice
if [ "$choice" = "2" ]; then
  java -Dfile.encoding=UTF-8 -cp out ReflectionDemo
else
  java -Dfile.encoding=UTF-8 -cp out Main
fi
