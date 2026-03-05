<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.0.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 4.0.3"/>
  <img src="https://img.shields.io/badge/Gradle-8.x-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle"/>
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/badge/AWS-ECS%20%7C%20ECR%20%7C%20RDS-FF9900?style=for-the-badge&logo=amazonaws&logoColor=white" alt="AWS"/>
</p>

# Nexora System

Microservicio centralizado de usuarios diseñado para ser consumido por todos los sistemas del ecosistema Nexora. Construido con arquitectura hexagonal (Ports & Adapters) para garantizar desacoplamiento, testabilidad y escalabilidad.

---

## Tabla de Contenidos

- [Arquitectura](#arquitectura)
- [Tech Stack](#tech-stack)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Requisitos Previos](#requisitos-previos)
- [Configuración Local](#configuración-local)
- [Variables de Entorno](#variables-de-entorno)
- [Ejecución](#ejecución)
- [Infraestructura AWS](#infraestructura-aws)
- [CI/CD Pipeline](#cicd-pipeline)
- [Perfiles de Entorno](#perfiles-de-entorno)
- [Contribución](#contribución)
- [Licencia](#licencia)

---

## Arquitectura

El proyecto sigue una **Arquitectura Hexagonal** organizada en tres capas principales:

```
┌─────────────────────────────────────────────────────┐
│                   INFRASTRUCTURE                     │
│  ┌──────────────────┐    ┌────────────────────────┐ │
│  │   Entrypoints    │    │       Adapters         │ │
│  │  (REST Handlers) │    │  (Postgres Persistence)│ │
│  └────────┬─────────┘    └───────────┬────────────┘ │
│           │                          │               │
├───────────┼──────────────────────────┼───────────────┤
│           ▼        DOMAIN            ▼               │
│  ┌─────────────┐  ┌──────────┐  ┌─────────────┐    │
│  │     API     │  │ Use Cases│  │     SPI     │    │
│  │   (Ports)   │  │ (Logic)  │  │   (Ports)   │    │
│  └─────────────┘  └──────────┘  └─────────────┘    │
│           │                          │               │
├───────────┼──────────────────────────┼───────────────┤
│           ▼      APPLICATION         ▼               │
│              ┌──────────────┐                        │
│              │    Config    │                        │
│              │  (Bean Wiring)│                        │
│              └──────────────┘                        │
└─────────────────────────────────────────────────────┘
```


---

## Tech Stack

| Capa | Tecnología |
|------|-----------|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.0.3 (WebFlux / Reactivo) |
| Build Tool | Gradle 8.x |
| Base de Datos | PostgreSQL 16 (vía Amazon RDS) |
| Contenedores | Docker |
| Registry | Amazon ECR |
| Orquestación | Amazon ECS (Fargate) |
| API Gateway | Amazon API Gateway |
| Monitoreo | Amazon CloudWatch |
| CI/CD | GitHub Actions |

---

## Estructura del Proyecto

```
nexorasystem/
├── src/main/java/com/stevenquintana/nexorasystem/
│   ├── application/
│   │   └── config/              # Configuración de beans y wiring
│   ├── domain/
│   │   ├── api/                 # Puertos de entrada (interfaces)
│   │   ├── enums/               # Enumeraciones del dominio
│   │   ├── exceptions/          # Excepciones personalizadas
│   │   ├── model/               # Entidades y objetos de dominio
│   │   ├── spi/                 # Puertos de salida (interfaces)
│   │   ├── usecase/             # Casos de uso (lógica de negocio)
│   │   └── util/                # Utilidades del dominio
│   ├── infrastructure/
│   │   ├── adapters/
│   │   │   └── persistenceadapter/
│   │   │       └── postgres/
│   │   │           ├── adapter/     # Implementación de puertos SPI
│   │   │           ├── entity/      # Entidades JPA/R2DBC
│   │   │           ├── mapper/      # Mappers entidad ↔ modelo
│   │   │           └── repository/  # Repositorios Spring Data
│   │   └── entrypoints/
│   │       ├── dto/             # Data Transfer Objects
│   │       ├── handler/         # Handlers reactivos (controllers)
│   │       ├── mapper/          # Mappers DTO ↔ modelo
│   │       ├── router/          # Definición de rutas WebFlux
│   │       └── util/            # Utilidades de infraestructura
│   └── NexorasystemApplication.java
├── src/main/resources/
│   ├── application.yaml         # Configuración base
│   ├── application-dev.yml      # Perfil desarrollo
│   ├── application-stage.yml    # Perfil staging
│   └── application-prod.yml     # Perfil producción
├── build.gradle
├── settings.gradle
├── Dockerfile                   # (por crear)
├── docker-compose.yml           # (por crear)
└── .github/workflows/           # (por crear)
```

---

## Requisitos Previos

- **Java 21** — [Descargar](https://adoptium.net/)
- **Gradle 8.x** (o usar el wrapper incluido `./gradlew`)
- **Docker** y **Docker Compose** — [Instalar](https://docs.docker.com/get-docker/)
- **AWS CLI v2** — [Instalar](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)
- **PostgreSQL 16** (local o vía Docker)

---

## Configuración Local

1. Clonar el repositorio:
```bash
git clone https://github.com/stevenquintana/nexorasystem.git
cd nexorasystem
```

2. Copiar las variables de entorno:
```bash
cp .env.example .env
```

3. Editar `.env` con tus credenciales locales:
```env
DB_URL=r2dbc:postgresql://localhost:5432/nexoradb
DB_USERNAME=postgres
DB_PASSWORD=your_password
```

4. Levantar la base de datos con Docker (opcional):
```bash
docker compose up -d postgres
```

5. Ejecutar la aplicación:
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

---

## Variables de Entorno

| Variable | Descripción | Ejemplo |
|----------|-------------|---------|
| `DB_URL` | URL de conexión R2DBC a PostgreSQL | `r2dbc:postgresql://localhost:5432/nexoradb` |
| `DB_USERNAME` | Usuario de la base de datos | `postgres` |
| `DB_PASSWORD` | Contraseña de la base de datos | `your_password` |



## Ejecución

### Desarrollo local
```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

### Build del JAR
```bash
./gradlew clean build
```

### Ejecutar tests
```bash
./gradlew test
```

### Docker
```bash
# Build de la imagen
docker build -t nexorasystem:latest .

# Ejecutar contenedor
docker run -p 8080:8080 --env-file .env nexorasystem:latest
```

---

## Infraestructura AWS

El despliegue en AWS sigue esta arquitectura:

```
                    ┌──────────────────┐
                    │   API Gateway    │
                    └────────┬─────────┘
                             │
                    ┌────────▼─────────┐
                    │    ECS Fargate    │
                    │  ┌─────────────┐ │
                    │  │ Nexora Task │ │
                    │  └──────┬──────┘ │
                    └─────────┼────────┘
                              │
                    ┌─────────▼────────┐
                    │   Amazon RDS     │
                    │  (PostgreSQL 16) │
                    └──────────────────┘

        ECR ──► Almacena imágenes Docker
        CloudWatch ──► Logs y métricas
```

| Servicio | Propósito |
|----------|-----------|
| **Amazon RDS** | Base de datos PostgreSQL 16 gestionada |
| **Amazon ECR** | Registro privado de imágenes Docker |
| **Amazon ECS (Fargate)** | Orquestación serverless de contenedores |
| **API Gateway** | Punto de entrada HTTP, throttling y autenticación |
| **CloudWatch** | Centralización de logs, métricas y alarmas |

---

## CI/CD Pipeline

El pipeline de GitHub Actions automatiza el flujo completo:

```
Push/PR ──► Build & Test ──► Docker Build ──► Push ECR ──► Deploy ECS
   │                                                          │
   └──── CloudWatch Monitoring ◄──────────────────────────────┘
```

### Flujo del pipeline

1. **Build & Test** — Compila con Gradle y ejecuta tests unitarios
2. **Docker Build** — Construye la imagen del contenedor
3. **Push to ECR** — Sube la imagen al registro privado de AWS
4. **Deploy to ECS** — Actualiza el servicio en ECS Fargate
5. **Health Check** — Verifica que el despliegue fue exitoso

### Secrets requeridos en GitHub

| Secret | Descripción |
|--------|-------------|
| `AWS_ACCESS_KEY_ID` | Access key de IAM |
| `AWS_SECRET_ACCESS_KEY` | Secret key de IAM |
| `AWS_REGION` | Región AWS (ej: `us-east-1`) |
| `ECR_REPOSITORY` | URI del repositorio ECR |
| `ECS_CLUSTER` | Nombre del cluster ECS |
| `ECS_SERVICE` | Nombre del servicio ECS |

---

## Perfiles de Entorno

| Perfil | Archivo | Uso |
|--------|---------|-----|
| `local` | `application-local.yml` | Pruebas locales con servicios simulados y PostgreSQL en Docker |
| `dev` | `application-dev.yml` | Desarrollo contra infraestructura compartida |
| `stage` | `application-stage.yml` | Entorno de pruebas/staging |
| `prod` | `application-prod.yml` | Producción |

### Perfil `local`

Pensado para trabajar 100% offline con dependencias levantadas en Docker (PostgreSQL, etc.) sin depender de servicios externos ni de AWS.

```bash
# 1. Levantar los servicios locales
docker compose up -d

# 2. Ejecutar la app con perfil local
./gradlew bootRun --args='--spring.profiles.active=local'
```

Activar un perfil:
```bash
# Via Gradle (local con Docker)
./gradlew bootRun --args='--spring.profiles.active=local'

# Via Gradle (dev)
./gradlew bootRun --args='--spring.profiles.active=dev'

# Via JAR
java -jar build/libs/nexorasystem-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

# Via Docker
docker run -e SPRING_PROFILES_ACTIVE=prod --env-file .env nexorasystem:latest
```

---

## Contribución

1. Fork del repositorio
2. Crear una rama feature: `git checkout -b feature/nueva-funcionalidad`
3. Commit de cambios: `git commit -m 'feat: agregar nueva funcionalidad'`
4. Push a la rama: `git push origin feature/nueva-funcionalidad`
5. Abrir un Pull Request

> Se recomienda seguir [Conventional Commits](https://www.conventionalcommits.org/) para los mensajes de commit.

---


<p align="center">
  Desarrollado con ☕ por <a href="https://github.com/stevenquintana">Steven Quintana</a>
</p>
