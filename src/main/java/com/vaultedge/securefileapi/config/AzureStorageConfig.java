package com.vaultedge.securefileapi.config;

import com.azure.data.tables.TableClient;
import com.azure.data.tables.TableClientBuilder;
import com.azure.data.tables.models.TableErrorCode;
import com.azure.data.tables.models.TableServiceException;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobContainerClientBuilder;
import com.azure.storage.common.policy.RequestRetryOptions;
import com.azure.storage.common.policy.RetryPolicyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Spring Configuration class for setting up Azure Storage clients.
 * This class provides the necessary beans for the application to connect to Azure.
 */
@Configuration
public class AzureStorageConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(AzureStorageConfig.class);

    @Value("${azure.storage.connection-string}")
    private String connectionString;

    @Value("${azure.storage.blob-container-name}")
    private String blobContainerName;

    @Value("${azure.storage.table-name}")
    private String tableName;

    @Bean
    public BlobContainerClient blobContainerClient() {
        // Define retry options: Exponential backoff, max 3 tries, 4s delay, max 120s delay
        RequestRetryOptions retryOptions = new RequestRetryOptions(
                RetryPolicyType.EXPONENTIAL,
                3,
                Duration.ofSeconds(30),
                Duration.ofSeconds(4),
                Duration.ofSeconds(120),
                null
        );

        BlobContainerClient client = new BlobContainerClientBuilder()
                .connectionString(connectionString)
                .containerName(blobContainerName)
                .retryOptions(retryOptions)
                .buildClient();
        
        client.createIfNotExists();
        return client;
    }

    @Bean
    public TableClient tableClient() {
        TableClient client = new TableClientBuilder()
                .connectionString(connectionString)
                .tableName(tableName)
                .buildClient();

        try {
            LOGGER.info("Attempting to create table '{}'...", tableName);
            client.createTable();
            LOGGER.info("Table '{}' created successfully.", tableName);
        } catch (TableServiceException e) {
            // Check if the exception is because the table already exists, which is an expected case.
            if (e.getValue().getErrorCode().equals(TableErrorCode.TABLE_ALREADY_EXISTS)) {
                LOGGER.info("Table '{}' already exists. No action needed.", tableName);
            } else {
                // If it's any other error, it's unexpected and should be re-thrown to fail startup.
                LOGGER.error("Failed to create table '{}' due to an unexpected service exception.", tableName, e);
                throw e;
            }
        }

        return client;
    }
}
