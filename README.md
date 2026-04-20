# Openway Internship Technical Test

The test is to see if we could add an item to Periplus cart by automated testing with TestNG.

The setup for running this is 
1. Rename `.env.example` to `.env`
2. Replace the `PERIPLUS_EMAIL` and `PERIPLUS_PASSWORD` in `.env` to a valid Periplus account 
    ```bash
    PERIPLUS_EMAIL=your_email@example.com
    PERIPLUS_PASSWORD=your_secure_password
    ```
3. Run the test
    ```bash
   ./gradlew test
   ```