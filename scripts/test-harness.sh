
#!/bin/bash

set -Eeuo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_DIR"

echo "======================================"
echo " ORDER MANAGEMENT TEST HARNESS"
echo "======================================"

# Load environment variables

if [ ! -f .env ]; then
    echo "ERROR: .env file not found."
    exit 1
fi

set -a
source .env
set +a

# Validate required environment variables

if [ -z "${DB_PASSWORD:-}" ]; then
    echo "ERROR: DB_PASSWORD is missing."
    exit 1
fi

if [ -z "${JWT_SECRET:-}" ]; then
    echo "ERROR: JWT_SECRET is missing."
    exit 1
fi

# Use the test database

export SPRING_PROFILES_ACTIVE=test
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/order_management_test"
export SPRING_DATASOURCE_USERNAME="postgres"

# Check PostgreSQL

echo ""
echo "[1/4] Checking PostgreSQL..."

PGPASSWORD="$DB_PASSWORD" psql \
    -h localhost \
    -U postgres \
    -d order_management_test \
    -c "SELECT 1;" > /dev/null

echo "PostgreSQL is available."

# Run unit tests

echo ""
echo "[2/4] Running unit tests..."

./mvnw -Dtest=OrderServiceTest,AuthServiceTest test

echo "Unit tests passed."

# Run PostgreSQL integration test

echo ""
echo "[3/4] Running PostgreSQL integration test..."

./mvnw -Dtest=OrderManagementPostgresIT test

echo "PostgreSQL integration test passed."

# Prepare browser testing environment

echo ""
echo "[4/4] Preparing browser test..."

if [ ! -d ".browser-venv" ]; then
    python3 -m venv .browser-venv
fi

source .browser-venv/bin/activate

python -m pip install -q -r scripts/browser/requirements.txt

python -m playwright install chromium

# Check port 8080

echo ""
echo "Checking port 8080..."

if lsof -i :8080 -t >/dev/null 2>&1; then
    echo "ERROR: Port 8080 is already occupied."
    echo "Stop the existing application and rerun the harness."
    exit 1
fi

# Start Spring Boot application

echo ""
echo "Starting application with test profile..."

./mvnw spring-boot:run > /tmp/order-management-browser.log 2>&1 &

APP_PID=$!

cleanup() {
    echo ""
    echo "Cleaning up application..."

    if kill -0 "$APP_PID" 2>/dev/null; then
        pkill -TERM -P "$APP_PID" 2>/dev/null || true
        kill "$APP_PID" 2>/dev/null || true
        wait "$APP_PID" 2>/dev/null || true
    fi
}

trap cleanup EXIT

# Wait for application readiness

echo "Waiting for application..."

STATUS="000"

for i in $(seq 1 60); do

    if ! kill -0 "$APP_PID" 2>/dev/null; then
        echo "ERROR: Spring Boot process stopped."
        cat /tmp/order-management-browser.log
        exit 1
    fi

    STATUS=$(curl -s -o /dev/null -w "%{http_code}" \
        http://localhost:8080/ || true)

    if [ "$STATUS" != "000" ]; then
        break
    fi

    sleep 2
done

if [ "$STATUS" = "000" ]; then
    echo "ERROR: Application failed to start."
    cat /tmp/order-management-browser.log
    exit 1
fi

echo "Application is ready."

# Run browser-to-database test

echo ""
echo "Running browser-to-database test..."

python scripts/browser/test_browser_to_db.py

echo ""
echo "======================================"
echo " ALL TEST LEVELS PASSED"
echo "======================================"