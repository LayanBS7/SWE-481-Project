# HTTPS Local Development Setup

We use HTTPS locally for both the Spring Boot backend and Angular frontend.

---

# Windows Setup

## Step 1 — Install Required Tools

Open **PowerShell as Administrator** and run:

```powershell
choco install mkcert
mkcert -install
choco install openssl
```

This installs:

* `mkcert` → generates trusted local HTTPS certificates
* `OpenSSL` → converts certificates into a Java keystore for Spring Boot

---

## Step 2 — Generate Local Certificates

Navigate to the backend directory:

```powershell
cd C:\SWE481\SWE-481-Project\src\backend
```

Generate certificates:

```powershell
mkcert localhost 127.0.0.1 ::1
```

This creates:

```plaintext
localhost+2.pem
localhost+2-key.pem
```

---

## Step 3 — Generate Spring Boot Keystore

Run:

```powershell
& "C:\Program Files\OpenSSL-Win64\bin\openssl.exe" pkcs12 -export -in localhost+2.pem -inkey localhost+2-key.pem -out keystore.p12 -name tomcat
```

When prompted for a password, use any password and store it in your `.env` as shown in `.env_example`:

```plaintext
change_me
```

---

## Step 4 — Move the Keystore

Move:

```plaintext
keystore.p12
```

to:

```plaintext
src/backend/app/src/main/resources
```

---

## Step 5 — Configure Frontend Certificates

Copy these files:

```plaintext
localhost+2.pem
localhost+2-key.pem
```

into the frontend root directory:

```plaintext
src/frontend
```

---

# macOS Setup

## Step 1 — Install Required Tools

Install Homebrew if you do not already have it:

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

Then install mkcert and OpenSSL:

```bash
brew install mkcert
brew install openssl
mkcert -install
```

---

## Step 2 — Generate Local Certificates

Navigate to the backend directory:

```bash
cd /path/to/SWE-481-Project/src/backend
```

Generate certificates:

```bash
mkcert localhost 127.0.0.1 ::1
```

This creates:

```plaintext
localhost+2.pem
localhost+2-key.pem
```

---

## Step 3 — Generate Spring Boot Keystore

Run:

```bash
openssl pkcs12 -export -in localhost+2.pem -inkey localhost+2-key.pem -out keystore.p12 -name tomcat
```

When prompted for a password, use any password and store it in your `.env` as shown in `.env_example`.

---

## Step 4 — Move the Keystore

Move:

```plaintext
keystore.p12
```

to:

```plaintext
src/backend/app/src/main/resources
```

---

## Step 5 — Configure Frontend Certificates

Copy:

```plaintext
localhost+2.pem
localhost+2-key.pem
```

into:

```plaintext
src/frontend
```

---

# Notes

* Certificate files (`.pem`, `.p12`) should NOT be committed to GitHub, and they are already added to `.gitignore`.
* Each developer should generate their own local certificates.
* These certificates are for local development only.
