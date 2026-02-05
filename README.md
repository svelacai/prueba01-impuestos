# Sistema de Gestión de Impuestos - Spring Boot

##  Tecnologías

- **Backend**: Java 17 + Spring Boot 3.2.0
- **Base de datos**: PostgreSQL
- **Persistencia**: Spring Data JPA
- **Carga CSV**: OpenCSV
- **Exportar Excel**: Apache POI
- **Documentación API**: Swagger/OpenAPI
- **Testing**: JUnit 5 + Mockito


##  Configuración

```

##  Compilar y Ejecutar

```bash
# Compilar
mvn clean install

# Ejecutar
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

##  Documentación API (Swagger)

Acceder a: `http://localhost:8080/swagger-ui.html`

##  Endpoints

### 1. Cargar CSV
```
POST /api/impuestos/cargar
Content-Type: multipart/form-data
Body: file (CSV)
```

### 2. Consultar por Fecha
```
GET /api/impuestos/fecha/2023-05-12
```

### 3. Consolidado por Horario
```
GET /api/impuestos/consolidado/A
GET /api/impuestos/consolidado/N
```

### 4. Consultar por Sticker
```
GET /api/impuestos/sticker/1095050510999
```

### 5. Exportar a Excel
```
GET /api/impuestos/exportar/2025-03-10
```

##  Ejecutar Tests

```bash
mvn test
```

