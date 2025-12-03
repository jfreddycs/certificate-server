#!/bin/bash

echo "Creating certificates directory..."
mkdir -p certificates
cd certificates

echo "Generating Root CA..."
openssl genrsa -out rootCA.key 4096
openssl req -x509 -new -nodes -key rootCA.key -sha256 -days 3650 -out rootCA.crt -subj "/C=US/ST=California/L=San Francisco/O=MyOrg/CN=RootCA"

echo "Generating Server Certificate..."
openssl genrsa -out server.key 2048
openssl req -new -key server.key -out server.csr -subj "/C=US/ST=California/L=San Francisco/O=MyOrg/CN=localhost"
openssl x509 -req -in server.csr -CA rootCA.crt -CAkey rootCA.key -CAcreateserial -out server.crt -days 1825 -sha256

echo "Generating Client Certificate..."
openssl genrsa -out client.key 2048
openssl req -new -key client.key -out client.csr -subj "/C=US/ST=California/L=San Francisco/O=MyOrg/CN=MyClientApp"
openssl x509 -req -in client.csr -CA rootCA.crt -CAkey rootCA.key -CAcreateserial -out client.crt -days 1825 -sha256

echo "Creating PKCS12 keystores..."
openssl pkcs12 -export -in server.crt -inkey server.key -out server.p12 -name server -password pass:server123
openssl pkcs12 -export -in client.crt -inkey client.key -out client.p12 -name client -password pass:client123

echo "Creating JKS truststores..."
keytool -import -trustcacerts -alias rootCA -file rootCA.crt -keystore server-truststore.jks -storepass trustpass -noprompt
keytool -import -trustcacerts -alias rootCA -file rootCA.crt -keystore client-truststore.jks -storepass trustpass -noprompt
keytool -import -trustcacerts -alias server -file server.crt -keystore client-truststore.jks -storepass trustpass -noprompt

echo "Creating PEM files..."
cat server.crt server.key > server.pem
cat client.crt client.key > client.pem

echo "Creating certificate folders for projects..."
mkdir -p ../server-app/src/main/resources/certs
mkdir -p ../client-app/src/main/resources/certs

echo "Copying certificates to projects..."
cp server.p12 ../server-app/src/main/resources/certs/
cp server-truststore.jks ../server-app/src/main/resources/certs/
cp client.p12 ../client-app/src/main/resources/certs/
cp client-truststore.jks ../client-app/src/main/resources/certs/
cp rootCA.crt ../server-app/src/main/resources/certs/
cp rootCA.crt ../client-app/src/main/resources/certs/

echo
echo "============================================"
echo "Certificates generated successfully!"
echo "============================================"
echo "Server keystore password: server123"
echo "Client keystore password: client123"
echo "Truststore password: trustpass"
echo "============================================"
echo
read -p "Press Enter to continue..."