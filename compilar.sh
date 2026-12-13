#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out/fontes
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d out testes/TesteRegras.java
for f in $(find src -name '*.java'); do cp "$f" out/fontes/; done
printf 'Main-Class: clinicapopular.Main\n' > out/MANIFEST.MF
jar cfm ClinicaPopular.jar out/MANIFEST.MF -C out clinicapopular -C out fontes -C out TesteRegras.class
rm -rf out
echo "ClinicaPopular.jar gerado. Execute com: java -jar ClinicaPopular.jar"
