#!/bin/bash
cd "$(dirname "$0")"

echo "Building Server Application..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo
echo "Starting Server Application..."
echo "========================================"
echo "Server will be available at:"
echo "Main: https://localhost:8443/api"
echo "Actuator: http://localhost:8444/manage"
echo "Swagger: https://localhost:8443/api/swagger-ui.html"
echo "========================================"
echo

java -jar target/server-app-1.0.0.jar