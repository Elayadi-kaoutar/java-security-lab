#!/usr/bin/env sh
# Usage : LAB_KEYSTORE_PASSWORD=... sh scripts/generate-certs.sh   (depuis la racine du projet)
set -e
: "${LAB_KEYSTORE_PASSWORD:?Définissez LAB_KEYSTORE_PASSWORD (6 caractères minimum)}"
D=data/tls; mkdir -p "$D"
rm -f "$D"/*.p12 "$D"/*.cer
kt() { keytool "$@" -storetype PKCS12 -storepass:env LAB_KEYSTORE_PASSWORD; }
make_identity() { # store alias dname certificat truststore
  kt -genkeypair -alias "$2" -keyalg RSA -keysize 2048 -sigalg SHA256withRSA -validity 365 \
     -dname "$3" -ext SAN=dns:localhost,ip:127.0.0.1 -keystore "$D/$1"
  kt -exportcert -rfc -alias "$2" -keystore "$D/$1" -file "$D/$4"
  kt -importcert -noprompt -alias "$2" -file "$D/$4" -keystore "$D/$5"
}
make_identity server-keystore.p12 server "CN=localhost, OU=Java Security Lab, O=Universite, C=MA" server.cer client-truststore.p12
make_identity other.p12 other "CN=Autorite Inconnue, C=MA" other.cer untrusted-truststore.p12
rm "$D/other.p12"
