#!/bin/bash

echo "Starting Spring Boot Grid07 Intern Assignment..."

if ! docker info > /dev/null 2>&1; then
    echo "Error: Docker is not running. Please start Docker first."
    exit 1
fi

echo "Starting PostgreSQL and Redis containers..."
docker-compose up -d

echo "Waiting for databases to be ready..."
sleep 10

echo "Starting Spring Boot application..."
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn spring-boot:run
