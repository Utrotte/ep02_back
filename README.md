# alumnos-app

Backend REST de la aplicacion **Alumnos**, construido con **Spring Boot 3.5** y **Java 21**. Expone una API para gestion de alumnos con soporte para CRUD, exportacion/importacion CSV y documentacion OpenAPI integrada.

---

## Tecnologias

| Tecnologia          | Version   | Uso                              |
| ------------------- | --------- | -------------------------------- |
| Java                | 21 (LTS)  | Lenguaje principal               |
| Spring Boot         | 3.5.3     | Framework de aplicacion          |
| Spring Data JPA     | 3.5.x     | Persistencia ORM                 |
| Spring Security     | 6.x       | Seguridad y CORS                 |
| PostgreSQL          | 16        | Base de datos (dev y prod)       |
| H2                  | -         | Base de datos en memoria (tests) |
| Gradle              | 8.13      | Build tool                       |
| Springdoc OpenAPI   | 2.8.17    | Documentacion Swagger/ReDoc      |
| Lombok              | -         | Reduccion de boilerplate         |
| Cucumber            | 7.20      | Tests de aceptacion (BDD)        |
| Spring Cloud Contract | 4.2.3   | Tests de contrato                |
| JaCoCo              | 0.8.13    | Cobertura de codigo              |
| SonarCloud          | -         | Analisis de calidad continuo     |
| PIT Mutation Testing | 1.19     | Pruebas de mutacion              |

---

## Estructura del proyecto

```
alumnos-app/
├── src/
│   ├── main/
│   │   ├── java/cl/duocuc/alumnos/
│   │   │   ├── application/          # Capa de servicio (casos de uso)
│   │   │   │   └── AlumnoService.java
│   │   │   ├── config/               # Seguridad y manejo de excepciones
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── domain/               # Modelo de dominio
│   │   │   │   └── Alumno.java
│   │   │   └── infrastructure/
│   │   │       ├── config/           # OpenAPI y CORS
│   │   │       ├── controller/       # AlumnoController (REST)
│   │   │       ├── entity/           # AlumnoEntity (JPA)
│   │   │       ├── mapper/           # AlumnoMapper (domain <-> entity)
│   │   │       └── repository/       # AlumnoRepository (JPA)
│   │   └── resources/
│   │       ├── application.yml       # Config base (H2 para tests)
│   │       ├── application-dev.yml   # Config desarrollo (PostgreSQL local)
│   │       └── application-prod.yml  # Config produccion (variables de entorno)
│   └── test/
│       ├── java/                     # Tests unitarios, contrato y BDD
│       └── resources/
│           ├── contracts/alumnos/    # Contratos Spring Cloud Contract
│           ├── features/             # Escenarios Cucumber
│           └── application-test.yml
├── config/pmd/                       # Reglas PMD personalizadas
├── Dockerfile                        # Build multi-etapa (Gradle + JRE 21)
├── docker-compose.yml                # Stack local: app + base de datos
├── build.gradle                      # Dependencias y plugins
├── pgdata/                           # Datos persistentes PostgreSQL (bind mount)
│   └── data/                         # Datos reales (en .gitignore)
└── README.md
```

---

## Requisitos

| Herramienta    | Version minima |
| -------------- | -------------- |
| Docker         | 20.10+         |
| Docker Compose | 2.0+           |
| Java           | 21+ (solo para desarrollo local sin Docker) |
| Gradle         | 8.13+ (o usar `./gradlew`) |

---

## Inicio rapido con Docker

### 1. Asegurarse que alumnos-datos esta corriendo

Este compose asume que `alumnos-datos` ya esta levantado. Si no lo esta:

```bash
cd ../alumnos-datos
docker compose up -d
```

Verificar que esta healthy:

```bash
docker ps --filter "name=alumnos-datos"
```

### 2. Construir y levantar la app

```bash
docker compose up -d --build
```

### 3. Verificar que la app esta corriendo

```bash
docker compose ps
```

Resultado esperado:

```
NAME          STATUS       PORTS
alumnos-app   Up X seconds 0.0.0.0:8080->8080/tcp
```

### 4. Verificar que la app responde

```bash
curl http://localhost:8080/alumnos
```

### 5. Detener la app

```bash
docker compose down
```

---

## Desarrollo local sin Docker

### 1. Compilar

```bash
./gradlew clean build -x test
```

### 2. Ejecutar con perfil dev (requiere PostgreSQL corriendo en localhost:5432)

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### 3. Ejecutar tests

```bash
./gradlew test
```

---

## API REST

Base URL: `http://localhost:8080`

| Metodo | Endpoint          | Descripcion                    |
| ------ | ----------------- | ------------------------------ |
| GET    | `/alumnos`        | Listar todos los alumnos       |
| POST   | `/alumnos`        | Crear un nuevo alumno          |
| PUT    | `/alumnos/{id}`   | Actualizar un alumno existente |
| DELETE | `/alumnos/{id}`   | Eliminar un alumno             |
| GET    | `/alumnos/export` | Exportar alumnos en formato CSV |
| POST   | `/alumnos/import` | Importar alumnos desde CSV     |

### Modelo de datos

```json
{
  "id": 1,
  "nombre": "Juan",
  "apellido": "Perez"
}
```

### Ejemplos de uso

**Listar alumnos**
```bash
curl http://localhost:8080/alumnos
```

**Crear alumno**
```bash
curl -X POST http://localhost:8080/alumnos \
  -H "Content-Type: application/json" \
  -d '{"nombre": "Laura", "apellido": "Vega"}'
```

**Actualizar alumno**
```bash
curl -X PUT http://localhost:8080/alumnos/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre": "Laura", "apellido": "Vega Soto"}'
```

**Eliminar alumno**
```bash
curl -X DELETE http://localhost:8080/alumnos/1
```

**Exportar CSV**
```bash
curl http://localhost:8080/alumnos/export
```

**Importar CSV**
```bash
curl -X POST http://localhost:8080/alumnos/import \
  -H "Content-Type: text/plain" \
  -d "Laura,Vega
Pedro,Soto
Ana,Lopez"
```

---

## Documentacion de la API

| Interfaz   | URL                                      |
| ---------- | ---------------------------------------- |
| Swagger UI | http://localhost:8080/swagger-ui.html    |
| ReDoc      | http://localhost:8080/redoc.html         |
| OpenAPI JSON | http://localhost:8080/v3/api-docs      |

---

## Configuracion

### Perfiles de Spring

| Perfil  | Base de datos          | DDL        | Uso                        |
| ------- | ---------------------- | ---------- | -------------------------- |
| (none)  | H2 en memoria          | create-drop | Tests sin perfil activo   |
| `dev`   | PostgreSQL local       | update     | Desarrollo con Docker      |
| `prod`  | PostgreSQL via env vars | validate  | Produccion en AWS          |

### Variables de entorno (perfil prod)

| Variable                    | Descripcion                        | Ejemplo                                    |
| --------------------------- | ---------------------------------- | ------------------------------------------ |
| `SPRING_PROFILES_ACTIVE`    | Perfil activo                      | `prod`                                     |
| `DB_URL`                    | JDBC URL de PostgreSQL             | `jdbc:postgresql://10.0.2.5:5432/alumnos`  |
| `DB_USERNAME`               | Usuario de la base de datos        | `alumnos_user`                             |
| `DB_PASSWORD`               | Contrasena de la base de datos     | `alumnos_pass`                             |
| `CORS_ORIGINS`              | Origenes permitidos para CORS      | `http://18.234.56.78`                      |

### Puertos

| Puerto host | Puerto contenedor | Servicio     |
| ----------- | ----------------- | ------------ |
| 8080        | 8080              | Spring Boot  |
| 5432        | 5432              | PostgreSQL   |

---

## Imagen Docker

| Propiedad    | Valor                 |
| ------------ | --------------------- |
| Base build   | `gradle:8.13.0-jdk21` |
| Base runtime | `eclipse-temurin:21-jre-jammy` |
| Imagen ECR   | `alumnos-app:latest`  |
| Puerto       | `8080`                |
| Usuario      | `appuser` (no-root)   |
| Healthcheck  | `GET /actuator/health` |

### Build multi-etapa

El Dockerfile usa dos etapas para minimizar el tamano de la imagen final:

1. **Build** — compila con Gradle y genera el JAR
2. **Runtime** — copia solo el JAR al JRE minimo, sin herramientas de build

### Construir la imagen manualmente

```bash
docker build -t alumnos-app:latest .
```

### Publicar en ECR

```bash
# Autenticarse en ECR
aws ecr get-login-password --region us-east-1 \
  | docker login --username AWS --password-stdin <ECR_REGISTRY>

# Tag y push
docker tag alumnos-app:latest <ECR_REGISTRY>/alumnos-app:latest
docker push <ECR_REGISTRY>/alumnos-app:latest
```

---

## Tests

### Ejecutar todos los tests

```bash
./gradlew test
```

### Reporte de cobertura (JaCoCo)

```bash
./gradlew jacocoTestReport
# Reporte en: build/reports/jacoco/test/html/index.html
```

Umbral minimo requerido: **80% instrucciones y 80% ramas**

### Tests de mutacion (PIT)

```bash
./gradlew pitest
# Reporte en: build/reports/pitest/index.html
```

### Tests de contrato (Spring Cloud Contract)

```bash
./gradlew contractTest
```

### Tests de aceptacion (Cucumber BDD)

Los escenarios estan en `src/test/resources/features/alumnos.feature` y se ejecutan como parte del ciclo normal de tests.

---

## Calidad de codigo

### Verificar formato (Spotless)

```bash
./gradlew spotlessCheck
```

### Aplicar formato automaticamente

```bash
./gradlew spotlessApply
```

### Analisis estatico (PMD)

```bash
./gradlew pmdMain
# Reporte en: build/reports/pmd/
```

### Refactoring automatico (OpenRewrite)

```bash
# Solo ver que cambiaria (sin modificar archivos)
./gradlew rewriteDryRun

# Aplicar cambios
./gradlew rewriteRun
```

### Ejecutar todos los checks de calidad

```bash
./gradlew codeQuality
```

---

## Contexto en la arquitectura

Esta imagen forma parte de la infraestructura de 3 capas del sistema Alumnos:

```
Internet
   |
EC2-Web   (alumnos-web:latest)    — Capa Web    — Puerto 80
   |
EC2-App   (alumnos-app:latest)    — Capa App    — Puerto 8080  <-- este servicio
   |
EC2-Datos (alumnos-datos:latest)  — Capa Datos  — Puerto 5432
```

- Desplegada en `Subnet-App` sin acceso a internet
- Solo accesible desde la capa Web (SG-App permite TCP 8080 unicamente desde SG-Web)
- Accede a PostgreSQL en `Subnet-Datos` por IP privada
- Acceso a ECR, SSM, CloudWatch Logs y STS por VPC Endpoints privados
- IPs resueltas en tiempo de despliegue desde SSM Parameter Store

---

## Notas de seguridad

- Las credenciales por defecto son solo para desarrollo local. En produccion se inyectan como variables de entorno desde el script `deploy-app.sh` via SSM Parameter Store.
- La aplicacion corre con usuario no-root (`appuser`) dentro del contenedor.
- CORS esta restringido en produccion al origen configurado en `CORS_ORIGINS`.
- Spring Security esta habilitado; ajustar `SecurityConfig.java` segun los requerimientos de autenticacion del proyecto.
