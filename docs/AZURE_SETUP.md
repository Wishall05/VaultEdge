# Azure & Developer Setup Guide

This document outlines the steps required to provision the Azure resources for the VaultEdge staging environment and to set up a local development environment.

---

## Part 1: Azure Manual Setup (Staging)

**Region for all resources:** `West Europe`

### 1.1. Create the Resource Group

The Resource Group is a container that holds all related resources for an application.

1.  Navigate to **Resource groups** in the Azure Portal.
2.  Click **+ Create**.
3.  **Subscription:** Select your Azure subscription.
4.  **Resource group:** `vaultedge-staging-rg`
5.  **Region:** `West Europe`
6.  Click **Review + create**, then **Create**.

### 1.2. Create the Storage Account

This resource will be used for both Blob Storage (for files) and Table Storage (for metadata).

1.  Navigate to **Storage accounts**.
2.  Click **+ Create**.
3.  **Basics Tab:**
    *   **Resource Group:** Select `vaultedge-staging-rg`.
    *   **Storage account name:** Enter a globally unique name (e.g., `vaultedgestaging[yourinitials]`).
    *   **Region:** `West Europe`.
    *   **Performance:** `Standard`.
    *   **Redundancy:** `Locally-redundant storage (LRS)`.
4.  Click **Review**, then **Create**.

### 1.3. Create the App Service Plan

The App Service Plan defines the underlying compute resources (VM, CPU, RAM).

> **Note:** New Azure accounts may have a quota of 0 for Free tier plans. If you encounter a `SubscriptionIsOverQuotaForSku` error, you must file a support request to increase the quota for the **F1 (Free)** SKU in **West Europe** from 0 to 1.

1.  Navigate to **App Service plans**.
2.  Click **+ Create**.
3.  **Basics Tab:**
    *   **Resource Group:** Select `vaultedge-staging-rg`.
    *   **App Service Plan name:** `vaultedge-staging-plan`.
    *   **Operating System:** `Linux`.
    *   **Region:** `West Europe`.
    *   **Pricing tier:** Select **Free F1**.
4.  Click **Review + create**, then **Create**.

### 1.4. Create the App Service (Web App)

This is the host for our actual Spring Boot application.

1.  Navigate to **App Services**.
2.  Click **+ Create**.
3.  **Basics Tab:**
    *   **Resource Group:** Select `vaultedge-staging-rg`.
    *   **Name:** Enter a globally unique name (e.g., `vaultedge-api-staging-service`).
    *   **Publish:** `Code`.
    *   **Runtime stack:** `Java 21`.
    *   **Java web server stack:** `Java SE (Embedded Web Server)`.
    *   **Operating System:** `Linux`.
    *   **Region:** `West Europe`.
    *   **App Service Plan:** Select the existing `vaultedge-staging-plan`.
4.  Click **Review + create**, then **Create**.

---

## Part 2: Local Developer Setup

This guide explains how to set up and run the project on your local machine.

### 2.1. Prerequisites

*   **Java 21:** Ensure you have a JDK for Java 21 installed.
*   **Maven:** The project uses Maven for dependency management and builds.
*   **IDE:** An IDE like IntelliJ IDEA or VS Code with Java extensions.
*   **Azure Storage Emulator (Optional):** For local development without connecting to Azure, you can use [Azurite](https://github.com/Azure/Azurite), which is an open-source Azure Storage emulator.

### 2.2. Building the Project

1.  **Clone the repository:**
    ```sh
    git clone <repository-url>
    cd VaultEdge
    ```
2.  **Build with Maven:**
    From the root of the project, run the following command. This will compile the code, run tests, and package the application.
    ```sh
    mvn clean install
    ```

### 2.3. Running the Application Locally

You can run the application directly from your IDE by finding the `SecureFileApiApplication.java` class and running its `main` method.

Alternatively, you can run it from the command line:
```sh
mvn spring-boot:run
```

By default, the application will start on `http://localhost:8080`.

### 2.4. Using Spring Profiles for Local Configuration

For local development, you can create a new file `src/main/resources/application-local.properties`. This file will be automatically used by Spring Boot when no other profile is active.

To connect to a local Azurite emulator, you could add the following to your `application-local.properties`:

```properties
# Example for connecting to a local Azurite storage emulator
azure.storage.connection-string=DefaultEndpointsProtocol=http;AccountName=devstoreaccount1;AccountKey=Eby8vdM02xNOcqFlqUwJPLlmEtlCDXJ1OUzFT50uSRZ6IFsuFq2UVErCz4I6tq/K1SZFPTOtr/KBHBeksoGMGw==;BlobEndpoint=http://127.0.0.1:10000/devstoreaccount1;TableEndpoint=http://122.0.0.1:10002/devstoreaccount1;
```
