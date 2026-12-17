# Set 2 – Banking Application: Secure Cloud Hosting
## 1. Architecture sketch

```mermaid
flowchart TD
    C[Bank customers] -->|HTTPS| WAF[WAF / Application Gateway or Load Balancer]
    WAF --> PUB[Public subnet]
    PUB --> APP[Private application subnet]
    APP --> J1[Java Docker container 1]
    APP --> J2[Java Docker container 2]
    J1 -->|Private connection TLS| DB[(Managed MySQL 8.4 LTS)]
    J2 -->|Private connection TLS| DB
    APP --> SEC[Secrets Manager / Azure Key Vault]
    DB --> ENC[Encrypted storage and automated backups]
    MON[Monitoring and audit logs] --- APP
    MON --- DB
```

### Network and security design
- Public subnet: contains only the internet-facing load balancer/application gateway. Allow HTTPS (TCP 443) from customers.
- Private application subnet: hosts Java containers. Do not assign public IP addresses to application containers.
- Private database subnet: hosts managed MySQL 8.4 LTS with public access disabled.
- Allow database traffic only from the application security group/network security group on TCP 3306.
- Use TLS for connections between the application and database.
- Encrypt database storage and backups using the cloud provider's key-management service.
- Store credentials and keys in AWS Secrets Manager or Azure Key Vault.
- Enable monitoring, audit logging, automated backups and restore testing.

The public load balancer forwards approved HTTPS requests to the Java application. The application accesses MySQL over the private network. The database is never directly exposed to the internet.
