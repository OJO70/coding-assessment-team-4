#!/bin/bash

# This will destroy any data already in the database exept for the sql files in:
# src/main/java/com/teamburnout/db
docker compose down -v

set -e

# Navigate to repository root
cd "$(dirname "$0")"

# Load environment variables
set -a
source .env
set +a

echo "Starting PostgreSQL..."
docker compose up -d --wait

# Added sleep for 5 seconds because the container does not come up in time for the script to carry on going.
#sleep 5

# Creates the database and then inputs the data from the sql files made by Abdul.
echo "Creating database tables..."
docker exec -i rental_db psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" \
    < src/main/java/com/teamburnout/db/CarRentalDB.sql

echo "Inserting seed data..."
docker exec -i rental_db psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" \
    < src/main/java/com/teamburnout/db/seedData.sql

mvn clean install

# Launch Java application using Maven
mvn compile exec:java -Dexec.mainClass="com.teamburnout.App"