# Global EdTech Platform

Hybrid infrastructure and DevOps reference implementation for an educational technology platform. The project combines a modern Java/Spring Boot backend, a cross-compiled legacy C/C++ grading engine, reproducible local environments, containerized staging with high-availability MySQL, AWS Infrastructure as Code, and automated CI/CD pipelines.

## Architecture Overview

* **Backend API (`services/edtech-api`):** 12-Factor REST API (Java 21, Spring Boot 3, Maven) managing students and lab submissions, backed by MySQL and S3-compatible object storage, with OpenAPI 3 / Swagger documentation, HikariCP connection pooling, graceful shutdown, and Actuator health probes.
* **Legacy Grader (`services/legacy-grader`):** Standalone C++17 console utility built with CMake/CTest for evaluating student submissions, cross-compiled for `linux/amd64`, `linux/arm64`, and `windows/amd64`.
* **Cloud Infrastructure (`infra/`):** Modular Terraform configuration for AWS (3-tier VPC across 2 AZs, EC2 with IMDSv2, private RDS MySQL, S3 with versioning/encryption, and least-privilege IAM roles), validated locally against an AWS API emulator.
* **Staging & HA Database:** Docker Compose staging topology with network isolation, Nginx reverse proxy, and MySQL Primary–Replica GTID replication with automated S3 backups.
* **Reproducible Dev & OS Automation (`scripts/`):** Multi-VM Vagrant + VirtualBox lab environment provisioned with idempotent Linux hardening Bash scripts (SSH, UFW, Fail2Ban, sysctl) and PowerShell scripts for Windows IAM, NTFS ACLs, and Firewall automation.

## Tech Stack

| Domain | Technologies |
| :--- | :--- |
| **Applications & Build** | Java 21, Spring Boot 3, Maven, JUnit 5, Swagger/OpenAPI 3, C++17, CMake, CTest |
| **Cloud & IaC** | AWS (VPC, EC2, RDS, S3, IAM), Terraform, Floci / Moto (local emulation) |
| **Containers & DB** | Docker, Docker Compose, Nginx, MySQL 8.4 (GTID Replication) |
| **Virtualization & OS** | Vagrant, VirtualBox, Linux (Ubuntu), Bash, Windows Server, PowerShell |
| **CI/CD & Docs** | GitHub Actions, GitHub Container Registry (`ghcr.io`), QEMU, MinGW-w64, Confluence |

## Repository Structure

```text
.
├── .github/
│   ├── workflows/              # CI/CD pipelines (Java, C++ cross-compile, Terraform, Docs)
│   ├── CODEOWNERS              # Infrastructure & CI review ownership
│   └── pull_request_template.md
├── infra/                      # Terraform AWS modules & Docker Compose staging manifests
├── scripts/                    # Linux hardening (Bash), Windows IAM (PowerShell), backup scripts
├── services/
│   ├── edtech-api/             # Java / Spring Boot REST API
│   └── legacy-grader/          # Legacy C++17 submission grader
└── Vagrantfile                 # Reproducible multi-VM local environment

```

## Quick Start

### Prerequisites

* Java 21, Maven 3.9+, Docker Engine & Docker Compose
* CMake 3.16+, `g++`
* Vagrant & VirtualBox (for VM lab)
* Terraform 1.7+ (for IaC)

### Run Java API Tests

```bash
cd services/edtech-api
mvn test

```

### Build & Test Legacy C++ Grader

```bash
cd services/legacy-grader
cmake -S . -B build -DCMAKE_BUILD_TYPE=Release
cmake --build build
ctest --test-dir build --output-on-failure

```

### Launch Staging Environment

```bash
docker compose -f infra/docker-compose.staging.yml up -d

```

### Launch Local Dev VMs

```bash
vagrant up

```

## CI/CD & Operational Documentation

* **Branching & Quality Gates:** Protected `main` branch (PR-only, Conventional Commits). Path-filtered GitHub Actions workflows run unit/integration tests, OpenAPI validation, multi-arch C++ builds (with `qemu-aarch64-static` verification), and IaC linting/security scans.
* **Artifacts:** Immutable Docker images tagged by commit SHA and SemVer published to `ghcr.io`; cross-compiled C++ binaries published with SHA-256 checksums.
* **Runbooks & ADRs:** Architecture Decision Records (ADRs), network diagrams, and incident runbooks (MySQL failover, API rollback, Windows IAM audit) are maintained in Confluence and synced via Docs-as-Code workflows.
