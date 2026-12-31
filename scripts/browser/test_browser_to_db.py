import os
import uuid

import psycopg
from playwright.sync_api import sync_playwright


BASE_URL = "http://localhost:8080"

username = "browser_" + uuid.uuid4().hex[:8]
password = "password123"
product_name = "Browser-Test-" + uuid.uuid4().hex[:8]


def main():

    with sync_playwright() as playwright:

        browser = playwright.chromium.launch(headless=True)

        page = browser.new_page()

        # Open the application in a real browser.
        # The root URL may return 401 or 404; the browser
        # still has the application's origin for same-origin fetches.

        page.goto(BASE_URL, wait_until="domcontentloaded")

        # Register and login through browser HTTP requests.

        result = page.evaluate(
            """async ({username, password}) => {

                const register = await fetch('/api/auth/register', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({name: username, password})
                });

                if (!register.ok) {
                    throw new Error('Registration failed: ' + register.status);
                }

                const login = await fetch('/api/auth/login', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({name: username, password})
                });

                if (!login.ok) {
                    throw new Error('Login failed: ' + login.status);
                }

                return await login.json();
            }""",
            {"username": username, "password": password}
        )

        token = result["token"]

        # Create an order through the browser.

        order_result = page.evaluate(
            """async ({token, productName}) => {

                const response = await fetch('/api/orders', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': 'Bearer ' + token
                    },
                    body: JSON.stringify({
                        productName: productName,
                        quantity: 3
                    })
                });

                if (response.status !== 201) {
                    throw new Error('Order creation failed: ' + response.status);
                }

                return await response.json();
            }""",
            {"token": token, "productName": product_name}
        )

        assert order_result["productName"] == product_name
        assert order_result["quantity"] == 3

        browser.close()

    # Verify that the browser-created order exists in PostgreSQL.

    with psycopg.connect(
        host="localhost",
        dbname="order_management_test",
        user="postgres",
        password=os.environ["DB_PASSWORD"]
    ) as connection:

        with connection.cursor() as cursor:

            cursor.execute(
                """
                SELECT COUNT(*)
                FROM orders o
                JOIN users u ON o.user_id = u.id
                WHERE u.name = %s
                  AND o.product_name = %s
                  AND o.quantity = 3
                """,
                (username, product_name)
            )

            count = cursor.fetchone()[0]

            assert count == 1, "Order was not persisted in PostgreSQL"

    print("Browser-to-database test passed!")


if __name__ == "__main__":
    main()
