package DAOPackage;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.azure.security.keyvault.secrets.models.KeyVaultSecret;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// for managing database connections and retrieving credentials from Azure Key Vault
public class DatabaseConnection {
    private static final String VAULT_URL_ENV = "AZURE_KEY_VAULT_URL";
    private static final String DEFAULT_VAULT_URL = "https://cis-key-vault.vault.azure.net/";
    private static final String SECRET_DB_URL = "db-url";
    private static final String SECRET_DB_USER = "db-user";
    private static final String SECRET_DB_PASSWORD = "db-password";

    private static volatile DbConfig cachedConfig;

    private static final class DbConfig {
        final String url;
        final String username;
        final String password;

        DbConfig(String url, String username, String password) {
            this.url = url;
            this.username = username;
            this.password = password;
        }
    }

    // Loads and caches database credentials from Azure Key Vault once per JVM lifecycle
    private static DbConfig loadConfig() throws SQLException {
        DbConfig current = cachedConfig;
        if (current != null) {
            return current;
        }

        synchronized (DatabaseConnection.class) {
            if (cachedConfig != null) {
                return cachedConfig;
            }

            String configuredVaultUrl = System.getenv(VAULT_URL_ENV);
            String vaultUrl = configuredVaultUrl == null || configuredVaultUrl.trim().isEmpty()
                    ? DEFAULT_VAULT_URL
                    : configuredVaultUrl.trim();

            try {
                // DefaultAzureCredential uses Azure CLI / VS Code login locally and
                // Managed Identity when deployed on Azure
                SecretClient secretClient = new SecretClientBuilder()
                        .vaultUrl(vaultUrl.trim())
                        .credential(new DefaultAzureCredentialBuilder().build())
                        .buildClient();

                String dbUrl = fetchSecretValue(secretClient, SECRET_DB_URL);
                String dbUser = fetchSecretValue(secretClient, SECRET_DB_USER);
                String dbPassword = fetchSecretValue(secretClient, SECRET_DB_PASSWORD);

                cachedConfig = new DbConfig(dbUrl, dbUser, dbPassword);
                return cachedConfig;
            } catch (RuntimeException e) {
                throw new SQLException("Failed to retrieve database secrets from Azure Key Vault: " + e.getMessage(), e);
            }
        }
    }

    private static String fetchSecretValue(SecretClient client, String secretName) throws SQLException {
        KeyVaultSecret secret = client.getSecret(secretName);
        if (secret == null || secret.getValue() == null || secret.getValue().trim().isEmpty()) {
            throw new SQLException("Key Vault secret is empty or missing: " + secretName);
        }
        return secret.getValue();
    }

    public static Connection getConnection() throws SQLException {
        DbConfig config = loadConfig();
        return DriverManager.getConnection(config.url, config.username, config.password);
    }
}