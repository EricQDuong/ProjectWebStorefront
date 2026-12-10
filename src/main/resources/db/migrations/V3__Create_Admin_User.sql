/**
 * Project: ProjectWebStorefront
 * Purpose Details: Flyway migration V3 - creates the ADMIN_USER table used by the admin web login and adds
 *                  the starter account (username admin, password admin123). Only a salted PBKDF2 hash of
 *                  the password is stored; core.PasswordHasher creates hashes for new accounts.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
CREATE TABLE admin_user (
    admin_id      INT GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1) PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_salt VARCHAR(64)  NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO admin_user (username, password_salt, password_hash) VALUES
    ('admin', 'bcc3500a93967a5273e001c26e0c7e88', '5d16f7de36cc2ed964a7f50c8a4b89d4f22ca4e3b1671c950c32d07e38c2a7fc');
