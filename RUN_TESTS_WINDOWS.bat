@echo off
setlocal

if exist bin rmdir /s /q bin
mkdir bin

dir /s /b src\*.java > sources.txt
javac -cp "lib\junit-platform-console-standalone-1.7.2.jar" -d bin @sources.txt
if errorlevel 1 goto :cleanup

java -jar lib\junit-platform-console-standalone-1.7.2.jar -cp bin --scan-class-path

:cleanup
if exist sources.txt del sources.txt
endlocal
