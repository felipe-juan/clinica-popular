#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf out_teste
mkdir out_teste
javac -encoding UTF-8 -cp ClinicaPopular.jar -d out_teste testes/TesteRegras.java
java -Dfile.encoding=UTF-8 -cp ClinicaPopular.jar:out_teste TesteRegras
rm -rf out_teste
