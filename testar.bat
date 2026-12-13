@echo off
cd /d "%~dp0"
if exist out_teste rmdir /s /q out_teste
mkdir out_teste
javac -encoding UTF-8 -cp ClinicaPopular.jar -d out_teste testes\TesteRegras.java
java -Dfile.encoding=UTF-8 -cp ClinicaPopular.jar;out_teste TesteRegras
rmdir /s /q out_teste
pause
