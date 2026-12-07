# Deployment guide (no Docker)

## 1. Build one runnable file
On any computer with JDK 17 and Maven:

    mvn -DskipTests package

This creates `target/bloodlink-1.0.0.jar`. It contains everything except MySQL.

## 2. What the live server needs
- Java 17 (to run the jar)
- A MySQL 8 database that the app can reach (on the same machine or from the host's database service)

Check the current free-tier terms of any host before you rely on it for your demo.

## 3. Settings (environment variables)
| Variable | Meaning | Example |
|---|---|---|
| DB_URL | JDBC address of the database | jdbc:mysql://HOST:3306/bloodlink?createDatabaseIfNotExist=true&useSSL=true&serverTimezone=UTC |
| DB_USER | Database user | bloodlink_app |
| DB_PASSWORD | Database password | (a strong password) |
| PORT | Web port (many hosts set this for you) | 8080 |
| MAIL_ENABLED | `true` to send real e-mail | true |
| MAIL_HOST, MAIL_PORT | SMTP server | smtp.gmail.com, 587 |
| MAIL_USER, MAIL_PASSWORD | SMTP login (for Gmail use an app password) | you@gmail.com |

## 4. Start it

    export DB_URL='jdbc:mysql://HOST:3306/bloodlink?createDatabaseIfNotExist=true&useSSL=true&serverTimezone=UTC'
    export DB_USER='bloodlink_app'
    export DB_PASSWORD='...'
    java -jar target/bloodlink-1.0.0.jar

On first start the tables and the demo accounts are created. Log in as the demo admin and **change or delete the
demo accounts before you share the link**, because their passwords are in the README.

## 5. Backup and restore
The scripts use `mysqldump` and `mysql`, which come with MySQL.

    ./deployment/backup.sh                              # writes backups/bloodlink_DATE_TIME.sql, keeps the newest 14
    ./deployment/restore.sh backups/bloodlink_FILE.sql  # loads a backup into the database

They read DB_HOST, DB_PORT, DB_USER, DB_PASSWORD and DB_NAME (defaults: localhost, 3306, root, root, bloodlink).
Test one restore and keep a screenshot for the report.

Daily backup with cron (every day at 02:00):

    0 2 * * * cd /path/to/bloodlink && ./deployment/backup.sh

## 6. Test the e-mail alerts once
Set MAIL_ENABLED=true with a real app password, approve a request, and check the donor's inbox. Then set a wrong
password and approve another request: the approval must still succeed, and the log shows a warning
"Could not send email". That proves a mail failure never blocks the workflow.
