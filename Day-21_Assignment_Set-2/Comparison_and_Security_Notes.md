# Set 2 – Comparison and Security Notes

## 2. AWS and Azure managed MySQL comparison

| Feature | AWS | Microsoft Azure |
|---|---|---|
| Managed service | Amazon RDS for MySQL | Azure Database for MySQL – Flexible Server |
| MySQL version | MySQL 8.4 LTS (confirm engine version availability in selected region) | MySQL 8.4 LTS (confirm version availability in selected region) |
| Private networking | Amazon VPC / private DB subnet | Azure Virtual Network private access |
| Encryption at rest | AWS KMS integration | Azure-managed keys or customer-managed keys |
| Secret storage | AWS Secrets Manager | Azure Key Vault |
| Application entry point | Application Load Balancer | Azure Application Gateway |

### AWS – Amazon RDS for MySQL

Advantages:
1. Managed backups, maintenance and database patching reduce routine administration.
2. Integrates with VPC networking, encryption through AWS KMS and Multi-AZ high availability.

Limitations:
1. The customer does not get unrestricted access to the database host operating system.
2. Some server-level settings and administrative operations are restricted compared with self-managed MySQL.

### Azure – Azure Database for MySQL Flexible Server

Advantages:
1. Supports private network access through Azure Virtual Network integration.
2. Provides managed backups, encryption and configurable high availability.

Limitations:
1. The customer cannot administer the underlying database host operating system.
2. Some server-level settings and administrative operations are restricted compared with self-managed MySQL.

### Recommendation
Either service can support the proposed architecture. Choose AWS RDS when the bank's surrounding infrastructure uses AWS services such as VPC, IAM, Secrets Manager and Application Load Balancer. Choose Azure Flexible Server when the bank primarily uses Azure networking, identity and Key Vault. Verify the exact MySQL 8.4 engine availability, supported region, instance class and feature limitations before deployment.

## 3. Shared responsibility model

### Cloud provider responsibilities
- Physical security of data centres.
- Physical servers, storage and underlying network infrastructure.
- Maintenance of the managed database service infrastructure.
- Availability and security of the cloud platform.

### Bank responsibilities
- Secure Java application code and third-party dependencies.
- Customer authentication, authorisation and session management.
- Database schema, users, roles and least-privilege permissions.
- Network rules, private subnet configuration and public exposure controls.
- Configuration of encryption, key policies and secret access.
- Container image scanning, patching and deployment.
- Customer data classification, privacy, compliance and retention.
- Application monitoring, audit review, incident response and recovery tests.
- Backup retention settings and periodic restore testing.

The exact division depends on the selected service and configuration. A managed database reduces infrastructure administration but does not make the bank's data, identities, application or access policies the provider's responsibility.

## 5. Supplying secrets without storing them in the image

Do not put database usernames, passwords, connection strings, API keys or encryption keys in the Dockerfile, source code, build arguments or image layers.

Recommended process:
1. Store secrets in AWS Secrets Manager or Azure Key Vault.
2. Give the deployed workload a dedicated IAM role or managed identity.
3. Grant that identity permission to read only the required secret.
4. At runtime, retrieve the secret using the cloud SDK or a supported secrets integration.
5. Supply the secret to the application as a runtime environment variable or mounted secret file.
6. Rotate credentials and restrict access; never print secret values in logs.

For local development, use an untracked `.env` file or local secret store and ensure `.env` is included in `.gitignore`. Do not copy it into the image. In production, prefer workload identity and a managed secrets service over manually maintained environment files.
