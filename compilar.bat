@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
mkdir out\fontes
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
if errorlevel 1 goto erro
javac -encoding UTF-8 -cp out -d out testes\TesteRegras.java
if errorlevel 1 goto erro
for /r src %%f in (*.java) do copy /y "%%f" out\fontes\ > nul
del fontes.txt
echo Main-Class: clinicapopular.Main> out\MANIFEST.MF
jar cfm ClinicaPopular.jar out\MANIFEST.MF -C out clinicapopular -C out fontes -C out TesteRegras.class
rmdir /s /q out
echo ClinicaPopular.jar gerado. Execute com: java -jar ClinicaPopular.jar
goto fim
:erro
echo Erro na compilacao.
:fim
pause
