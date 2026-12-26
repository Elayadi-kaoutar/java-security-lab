@echo off
rem Definir d'abord : set LAB_KEYSTORE_PASSWORD=...   puis lancer depuis la racine du projet
if "%LAB_KEYSTORE_PASSWORD%"=="" (echo Definissez LAB_KEYSTORE_PASSWORD & exit /b 1)
set D=data\tls
if not exist %D% mkdir %D%
del /q %D%\*.p12 %D%\*.cer 2>nul
set OPT=-storetype PKCS12 -storepass:env LAB_KEYSTORE_PASSWORD
set GEN=-keyalg RSA -keysize 2048 -sigalg SHA256withRSA -validity 365 -ext SAN=dns:localhost,ip:127.0.0.1
keytool -genkeypair -alias server %GEN% -dname "CN=localhost, OU=Java Security Lab, O=Universite, C=MA" -keystore %D%\server-keystore.p12 %OPT%
keytool -exportcert -rfc -alias server -keystore %D%\server-keystore.p12 -file %D%\server.cer %OPT%
keytool -importcert -noprompt -alias server -file %D%\server.cer -keystore %D%\client-truststore.p12 %OPT%
keytool -genkeypair -alias other %GEN% -dname "CN=Autorite Inconnue, C=MA" -keystore %D%\other.p12 %OPT%
keytool -exportcert -rfc -alias other -keystore %D%\other.p12 -file %D%\other.cer %OPT%
keytool -importcert -noprompt -alias other -file %D%\other.cer -keystore %D%\untrusted-truststore.p12 %OPT%
del %D%\other.p12
