@echo off
cd /d "%~dp0"
if not exist "lib\*.jar" (
 echo Falta MySQL Connector/J. Consulte README.md y coloque el JAR en lib.
 pause
 exit /b 1
)
if not exist bin mkdir bin
(for /r src %%f in (*.java) do @echo "%%f") > fuentes.tmp
javac -encoding UTF-8 -cp "lib/*" -d bin @fuentes.tmp
if errorlevel 1 (
 del fuentes.tmp
 pause
 exit /b 1
)
del fuentes.tmp
java -cp "bin;lib/*" vista.Main
pause
