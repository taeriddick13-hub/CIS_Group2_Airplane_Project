package DBPackage;

import com.azure.identity.DefaultAzureCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.keys.KeyClient;
import com.azure.security.keyvault.keys.KeyClientBuilder;
import com.azure.security.keyvault.keys.cryptography.CryptographyClient;
import com.azure.security.keyvault.keys.cryptography.CryptographyClientBuilder;
import com.azure.security.keyvault.keys.cryptography.models.DecryptResult;
import com.azure.security.keyvault.keys.cryptography.models.EncryptResult;
import com.azure.security.keyvault.keys.cryptography.models.EncryptionAlgorithm;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Base64;

public final class AzureVault {
    private static final String VAULT_URL = System.getenv().getOrDefault(
            "AZURE_KEY_VAULT_URL", "https://cis-key-vault.vault.azure.net/");
    private static final String SSN_KEY_NAME = "ssn-encryption";
    private static final String SSN_PREFIX = "kv1|";
    private static final DefaultAzureCredential CREDENTIAL =
            new DefaultAzureCredentialBuilder().build();

    private AzureVault() {
    }

    public static String getSecret(String name) throws SQLException {
        try {
            String value = secretClient().getSecret(name).getValue();
            if (value == null || value.isBlank()) {
                throw new SQLException("Required Key Vault secret is empty: " + name);
            }
            return value;
        } catch (SQLException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new SQLException("Unable to retrieve required secret from Azure Key Vault: " + name, e);
        }
    }

    public static String encryptSsn(String ssn) throws SQLException {
        if (ssn == null || ssn.isBlank()) {
            return null;
        }
        try {
            KeyClient keyClient = new KeyClientBuilder()
                    .vaultUrl(requireVaultUrl())
                    .credential(CREDENTIAL)
                    .buildClient();
            String keyId = keyClient.getKey(SSN_KEY_NAME).getId();
            EncryptResult encrypted = cryptoClient(keyId).encrypt(
                    EncryptionAlgorithm.RSA_OAEP_256, ssn.getBytes(StandardCharsets.UTF_8));
            return SSN_PREFIX + encrypted.getKeyId() + "|"
                    + Base64.getEncoder().encodeToString(encrypted.getCipherText());
        } catch (RuntimeException e) {
            throw new SQLException("Unable to encrypt SSN with Azure Key Vault.", e);
        }
    }

    public static String decryptSsn(String storedValue) throws SQLException {
        if (storedValue == null || storedValue.isBlank()) {
            return storedValue;
        }
        if (!storedValue.startsWith(SSN_PREFIX)) {
            throw new SQLException("A plaintext SSN was found; run the SSN migration before using it.");
        }
        try {
            String[] parts = storedValue.split("\\|", 3);
            if (parts.length != 3 || parts[1].isBlank()) {
                throw new SQLException("Stored encrypted SSN has an invalid format.");
            }
            byte[] ciphertext = Base64.getDecoder().decode(parts[2]);
            DecryptResult decrypted = cryptoClient(parts[1]).decrypt(
                    EncryptionAlgorithm.RSA_OAEP_256, ciphertext);
            return new String(decrypted.getPlainText(), StandardCharsets.UTF_8);
        } catch (SQLException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new SQLException("Unable to decrypt SSN with Azure Key Vault.", e);
        }
    }

    private static SecretClient secretClient() throws SQLException {
        return new SecretClientBuilder()
                .vaultUrl(requireVaultUrl())
                .credential(CREDENTIAL)
                .buildClient();
    }

    private static CryptographyClient cryptoClient(String keyId) {
        return new CryptographyClientBuilder()
                .keyIdentifier(keyId)
                .credential(CREDENTIAL)
                .buildClient();
    }

    private static String requireVaultUrl() throws SQLException {
        if (VAULT_URL == null || VAULT_URL.isBlank()) {
            throw new SQLException("Set AZURE_KEY_VAULT_URL to the Azure Key Vault URL.");
        }
        return VAULT_URL;
    }
}
