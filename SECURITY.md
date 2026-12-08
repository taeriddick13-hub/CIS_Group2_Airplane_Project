# Azure Key Vault setup

The application uses Azure Key Vault for the MySQL credentials and for an RSA
key that encrypts SSNs. Account passwords are stored in the `users` table only
as PBKDF2 hashes; they must not be stored in Key Vault or logged.

## Create and configure the vault

1. Create an Azure Key Vault with RBAC authorization enabled.
2. In **Secrets**, create secrets named `db-user` and `db-password` using the
   Azure MySQL credentials. Do not put their values in source code or commit
   them in a local configuration file.
3. Create an RSA 2048 key named `ssn-encryption`.
4. Grant the identity that runs the app the **Key Vault Secrets User** and
   **Key Vault Crypto User** roles on this vault. Locally, sign in with
   `az login`; in Azure, use a managed identity.
5. The project defaults to this non-secret vault URL. Override it through the
   process environment only when using a different vault:

   ```powershell
   $env:AZURE_KEY_VAULT_URL = "https://cis-key-vault.vault.azure.net/"
   ```

   `DB_URL` can override the default Azure MySQL URL if needed.

## Encrypt existing SSNs

Back up the database first. The encrypted representation includes the Key Vault
key version and requires a wider column:

```sql
ALTER TABLE users MODIFY COLUMN ssn VARCHAR(512) NULL;
```

Run `DBPackage.SsnMigration` once from the IDE after setting
`AZURE_KEY_VAULT_URL` and signing in with `az login`. It encrypts only SSNs
that are not already encrypted. Do not run it before creating the vault key and
granting the identity key encrypt permissions. The app no longer loads SSNs
into user objects, and the decryptor fails closed if it encounters an
unencrypted value.

Existing account passwords must already use the application's PBKDF2 format.
If any legacy records contain plaintext passwords, require those users to reset
their passwords rather than retaining or migrating plaintext values.
