@echo off
rem Usage: run_demo.bat N   (N = 1..20, defense item number)
cd /d "%~dp0"
if "%~1"=="" (
  echo Usage: run_demo.bat N   where N = 1..20
  dir /b demo\ru\edu\pr10
  exit /b 1
)
set N=%~1
if "%N:~1%"=="" set N=0%N%
set CLS=
for %%f in (demo\ru\edu\pr10\Demo%N%_*.java) do set CLS=%%~nf
if "%CLS%"=="" (
  echo Demo %N% not found in demo\ru\edu\pr10
  exit /b 1
)
if exist out rmdir /s /q out
mkdir out
for /r src %%f in (*.java) do echo %%f>>sources.txt
for /r demo %%f in (*.java) do echo %%f>>sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
java -cp out ru.edu.pr10.%CLS%
