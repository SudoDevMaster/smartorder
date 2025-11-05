# SmartOrder - Sistema de Gestión de Productos e Inventario

## 📝 Nota del Desarrollador

**Estimado equipo de LinkTic,**

Primero, me disculpo por el tiempo que tomó completar esta prueba técnica. Mi intención era entregar algo funcional y bien documentado, aunque reconozco que algunas implementaciones pudieron haberse simplificado para los propósitos de evaluación.

### ⚠️ Consideraciones y Disculpas:

1. **⏰ Tiempo de desarrollo**: Me extendí más de lo esperado tratando de crear un sistema completo con Docker, configuraciones por ambiente y documentación exhaustiva.

2. **🔧 Complejidad innecesaria**: Algunas configuraciones (como múltiples perfiles de Spring, variables de entorno extensas) pudieron haberse simplificado para una prueba técnica.

3. **📚 Documentación extensa**: El README resultó más largo de lo necesario. Quise mostrar conocimiento de mejores prácticas pero quizás era excesivo para la evaluación.

4. **🌿 Git Workflow OLVIDADO**: Me disculpo especialmente por no implementar una estrategia de Git adecuada. Prioricé el desarrollo funcional pero debí haber usado:
   - **Ramas por ambiente**: `dev`, `qa`, `prep`, `main`
   - **Feature branches**: Para cada funcionalidad específica
   - **Monorepo strategy**: `feature/backend-productos`, `feature/frontend-inventory`, `hotfix/docker-config`
   - **Pull Requests**: Para review de código entre ramas

### 💻 Lo que SÍ funciona:
- ✅ Microservicios comunicándose correctamente
- ✅ Docker Compose funcional 
- ✅ Frontend Angular conectado a APIs
- ✅ Base de datos con datos de prueba
- ✅ Health checks y configuración por ambientes

**Espero que a pesar de estas observaciones, el proyecto demuestre las competencias técnicas requeridas.**

Saludos cordiales,  
**[Tu nombre]**

---

## 🏗️ Arquitectura Simple

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Angular UI    │    │  Productos MS   │    │  Inventario MS  │
│     :4200       │───▶│     :9091       │◀──▶│     :9092       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │                        │
                                └──────────┬─────────────┘
                                           │
                                   ┌───────▼────────┐
                                   │   MongoDB      │
                                   │     :27017     │
                                   └────────────────┘
```

## 🔄 Flujo Básico

```
Usuario → Frontend → Productos MS → MongoDB
                 └─→ Inventario MS → MongoDB
                                 └─→ Consulta Productos MS
```

**Descripción**: Sistema de microservicios para gestión de productos e inventario con frontend Angular y backend Spring Boot.

## 🚀 Componentes del Sistema

- **Frontend**: Angular (Puerto 4200)
- **Productos MS**: Spring Boot (Puerto 9091)  
- **Inventario MS**: Spring Boot (Puerto 9092)
- **Base de Datos**: MongoDB (Puerto 27017)

## 🌿 Git Workflow (Recomendado para Implementación)

**NOTA**: Para esta prueba técnica se trabajó en una sola rama, pero en un entorno real se implementaría:

### Estrategia de Ramas
```
main (producción)
├── prep (pre-producción)
├── qa (testing)
└── dev (desarrollo)
    ├── feature/backend-productos-api
    ├── feature/backend-inventario-api  
    ├── feature/frontend-product-management
    ├── feature/frontend-inventory-ui
    ├── feature/docker-configuration
    └── hotfix/mongodb-connection
```

### Flujo Recomendado
1. **Feature branches**: Una rama por funcionalidad
2. **Pull Requests**: Review obligatorio antes de merge
3. **Monorepo approach**: Backend y Frontend en mismo repositorio
4. **Conventional commits**: `feat:`, `fix:`, `docs:`
5. **CI/CD**: Tests automáticos en cada PR

### Comandos Típicos
```bash
# Crear feature branch
git checkout -b feature/backend-productos-api

# Trabajo en la feature...
git add .
git commit -m "feat(productos): add CRUD endpoints"

# Push y crear PR
git push origin feature/backend-productos-api
```

### .gitignore Configurados
El proyecto incluye archivos .gitignore específicos para cada componente:

- **📁 Raíz**: `.gitignore` - Docker, logs, secrets, archivos temporales
- **☕ Backend**: `.gitignore` - Gradle build, target, IDE files, logs
- **🅰️ Frontend**: `.gitignore` - node_modules, dist, coverage, Angular cache

**Archivos excluidos importantes:**
- `node_modules/`, `build/`, `target/`, `dist/`
- `.env`, secrets, certificados
- Logs, archivos temporales, caches de IDE
- Datos de Docker volumes, backups

---

## 📋 Prerrequisitos

## 🔄 Flujo de Comunicación

```mermaid
sequenceDiagram
## 📋 Prerrequisitos

- Docker y Docker Compose
- Java 17+ (para desarrollo local con IntelliJ)
- Node.js 18+ y Angular CLI (para desarrollo del frontend)

## 🐳 Ejecutar con Docker Compose

### 1. Configurar variables de entorno
```bash
# Copiar archivo de ejemplo
cp .env.example .env

# Editar variables según el entorno
nano .env
```

### 2. Levantar todo el sistema
```bash
docker-compose up --build
```

### 3. Verificar servicios
- **Frontend**: http://localhost:4200
- **Productos API**: http://localhost:9091/api/v1/swagger-ui.html
- **Inventario API**: http://localhost:9092/api/v1/swagger-ui.html
- **MongoDB**: localhost:27017

### 4. Health Checks
- **Productos**: http://localhost:9091/api/v1/actuator/health
- **Inventario**: http://localhost:9092/api/v1/actuator/health

## 💻 Desarrollo Local con IntelliJ

### 1. Levantar solo MongoDB
```bash
docker-compose up mongodb
```

### 2. Configurar IntelliJ

#### Para Productos MS:
- **Perfil activo**: `default` (usa application.yml)
- **Puerto**: 9091
- **MongoDB**: localhost:27017

#### Para Inventario MS:
- **Perfil activo**: `default` (usa application.yml)
- **Puerto**: 9092
- **MongoDB**: localhost:27017
- **URL Productos**: http://localhost:9091/api/v1/product

### 3. Ejecutar en IntelliJ
1. Abrir proyecto `productos-ms` en IntelliJ
2. Ejecutar `SmartProductApplication.java`
3. Abrir proyecto `inventario-ms` en IntelliJ
4. Ejecutar `SmartInventoryApplication.java`

## 📁 Estructura de Configuración

### Perfiles de Spring Boot

El sistema utiliza perfiles de Spring Boot para diferentes entornos:

#### Perfil `default` (Desarrollo Local)
- **Archivo**: `application.yml`
- **MongoDB**: localhost:27017
- **Productos MS**: localhost:9091
- **Uso**: Desarrollo en IntelliJ/Eclipse

#### Perfil `docker` (Contenedores)
- **Archivo**: `application-docker.yml`  
- **MongoDB**: mongodb:27017 (container)
- **Productos MS**: productos-ms:9091 (container)
- **Uso**: Docker Compose

### Archivos de Configuración por Microservicio

#### Productos MS:
- `application.yml` - Desarrollo local
- `application-docker.yml` - Docker (variables de entorno)

#### Inventario MS:
- `application.yml` - Desarrollo local  
- `application-docker.yml` - Docker (variables de entorno)

### Variables de Entorno (Docker)

Las configuraciones sensibles se manejan mediante variables de entorno:

```bash
# Seguridad
API_SECRET=SuperSecretKey2024!
LOGGING_LEVEL=info

# Base de datos
SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@mongodb:27017/...
MONGODB_DATABASE=smart_product|smart_inventory

# URLs de servicios
PRODUCT_SERVICE_URL=http://productos-ms:9091/api/v1/product

# Configuraciones adicionales
SWAGGER_UI_ENABLED=true
HEALTH_SHOW_DETAILS=always
```

### Activación de Perfiles

#### Docker Compose:
```yaml
environment:
  SPRING_PROFILES_ACTIVE: docker
```

#### IntelliJ/Local:
```bash
# Automático (perfil default)
# O explícito:
-Dspring.profiles.active=default
```

## 🔧 Comandos Útiles

### Docker
```bash
# Levantar servicios en segundo plano
docker-compose up -d

# Ver logs de un servicio específico
docker-compose logs -f productos-ms

# Rebuilder un servicio específico
docker-compose up --build productos-ms

# Parar todos los servicios
docker-compose down

# Limpiar volúmenes (borra datos de BD)
docker-compose down -v
```

### Gradle (en cada microservicio)
```bash
# Compilar
./gradlew build

# Ejecutar tests
./gradlew test

# Ejecutar aplicación
./gradlew bootRun
```

## 🌐 URLs de Desarrollo

### Desarrollo Local
- **Frontend**: http://localhost:4200
- **Productos Swagger**: http://localhost:9091/api/v1/swagger-ui.html
- **Inventario Swagger**: http://localhost:9092/api/v1/swagger-ui.html

### Docker Compose
- **Frontend**: http://localhost:4200
- **Productos Swagger**: http://localhost:9091/api/v1/swagger-ui.html
- **Inventario Swagger**: http://localhost:9092/api/v1/swagger-ui.html

## 📊 Base de Datos

### Esquema MongoDB

#### smart_product
- Colección: `product`
- Usuario: `admin` / Contraseña: `admin123`

#### smart_inventory  
- Colección: `inventory`
- Usuario: `admin` / Contraseña: `admin123`

### Datos de Prueba
El archivo `mongo-init.js` inicializa automáticamente la base de datos con:

#### 📦 Productos (7 productos)
1. **Teclado Mecánico RGB Gaming** - $129.99 (ELECTRONICS)
2. **Mouse Inalámbrico Ergonómico** - $45.99 (ELECTRONICS)
3. **Monitor Curvo 27'' QHD** - $349.99 (ELECTRONICS)
4. **Audífonos Bluetooth Premium** - $89.99 (ELECTRONICS)
5. **Webcam HD 1080p** - $59.99 (ELECTRONICS)
6. **SSD Interno 1TB NVMe** - $149.99 (HARDWARE)
7. **Silla Gaming Ergonómica** - $299.99 (FURNITURE)

#### 📊 Inventario (7 registros)
- **Almacenes**: ALMACEN_PRINCIPAL, ALMACEN_SECUNDARIO, ALMACEN_TECNOLOGIA, ALMACEN_MUEBLES
- **Categorías**: ELECTRONICS, HARDWARE, FURNITURE
- **Estados**: Todos los inventarios en estado ACTIVE
- **Stock**: Cantidades variables con reservas asignadas

#### 🔗 Relaciones
Cada producto tiene su registro de inventario correspondiente con el mismo `product_uuid`.

#### 🧪 UUIDs de Prueba
Para testing directo en APIs:
- **Teclado Gaming**: `550e8400-e29b-41d4-a716-446655440001`
- **Mouse Inalámbrico**: `550e8400-e29b-41d4-a716-446655440002`
- **Monitor Curvo**: `550e8400-e29b-41d4-a716-446655440003`
- **Audífonos**: `550e8400-e29b-41d4-a716-446655440004`
- **Webcam**: `550e8400-e29b-41d4-a716-446655440005`
- **SSD**: `550e8400-e29b-41d4-a716-446655440006`
- **Silla Gaming**: `550e8400-e29b-41d4-a716-446655440007`

## � Configuración de Seguridad

### Variables Sensibles

⚠️ **IMPORTANTE**: Nunca commitear información sensible

#### Archivo .env (Docker)
```bash
# Crear archivo .env desde el ejemplo
cp .env.example .env

# Personalizar valores
API_SECRET=TuClaveSecretaMuySegura2024!
MONGO_ROOT_PASSWORD=TuPasswordDeRootMongoDB
MONGO_APP_PASSWORD=TuPasswordDeAplicacion
```

#### Buenas Prácticas
- ✅ Usar `.env` para desarrollo local
- ✅ Variables de entorno del sistema para producción
- ✅ Rotar secretos regularmente
- ✅ Usar secretos diferentes por entorno
- ❌ No commitear archivos `.env`
- ❌ No usar valores por defecto en producción

### Configuración por Entorno

#### Desarrollo Local
```bash
# Solo MongoDB en Docker
docker-compose up mongodb

# Configurar variables de entorno locales
export API_SECRET=LocalDevelopmentSecret
export LOGGING_LEVEL=debug
```

#### Producción (Docker)
```bash
# Variables desde sistema o archivo .env
export API_SECRET=ProductionSecretKey
export LOGGING_LEVEL=warn
export SWAGGER_UI_ENABLED=false
```

## 📝 Notas Importantes

- Los microservicios usan diferentes perfiles (`default` para local, `docker` para contenedores)
- El inventario-ms depende del productos-ms para funcionar correctamente
- Los health checks están configurados para mejorar la confiabilidad del sistema
## 🔍 Troubleshooting

### Problemas Comunes

#### Error de conexión a MongoDB
```bash
# Verificar estado de contenedores
docker-compose ps

# Ver logs de MongoDB
docker-compose logs mongodb

# Reiniciar solo MongoDB
docker-compose restart mongodb
```

#### Error de comunicación entre microservicios
```bash
# Verificar orden de inicio
docker-compose logs productos-ms
docker-compose logs inventario-ms

# Verificar conectividad de red
docker-compose exec inventario-ms ping productos-ms
```

#### Problemas de health checks
```bash
# Verificar health checks manualmente
curl http://localhost:9091/api/v1/actuator/health
curl http://localhost:9092/api/v1/actuator/health

# Ver logs de health checks
docker-compose logs --tail=50 productos-ms
```

#### Variables de entorno no aplicadas
```bash
# Verificar variables en contenedor
docker-compose exec productos-ms env | grep SPRING
docker-compose exec inventario-ms env | grep API_SECRET

# Rebuild con nuevas variables
docker-compose down
docker-compose up --build
```

#### Perfil de Spring incorrecto
```bash
# Verificar perfil activo en logs
docker-compose logs productos-ms | grep "Active profiles"

# Para desarrollo local, asegurarse de NO tener SPRING_PROFILES_ACTIVE
unset SPRING_PROFILES_ACTIVE
```

### Comandos de Diagnóstico

```bash
# Estado completo del sistema
docker-compose ps
docker-compose logs --tail=20

# Verificar conectividad de red
docker network ls
docker network inspect "$(basename $(pwd))_backend-net"

# Limpiar sistema completamente
docker-compose down -v
docker system prune -f
docker-compose up --build
```

## 📝 Notas Importantes

### Configuración de Perfiles
- **Desarrollo Local**: Perfil `default` automático, conexión a localhost
- **Docker Compose**: Perfil `docker` explícito, conexión entre contenedores
- **Variables**: Configuración flexible mediante environment variables

### Seguridad
- 🔐 Secrets externalizados en variables de entorno
- 🔒 Archivo `.env.example` como plantilla
- 🚫 Swagger deshabilitado en producción (variable `SWAGGER_UI_ENABLED`)
- 🔑 API secrets únicos por entorno

### Datos de Prueba
- 📦 7 productos predefinidos con datos realistas
- 📊 7 registros de inventario correspondientes
- 🏪 4 almacenes configurados
- 🔗 Relaciones consistentes entre productos e inventarios

### URLs Principales
- **Frontend**: http://localhost:4200
- **Productos API**: http://localhost:9091/api/v1/swagger-ui.html
- **Inventario API**: http://localhost:9092/api/v1/swagger-ui.html
- **Health Checks**: `/actuator/health` en cada microservicio

---

## 🎯 Quick Start

```bash
# 1. Clonar repositorio
git clone <repository-url>
cd smartorder

# 2. Configurar entorno
cp .env.example .env
# Editar .env con valores seguros

# 3. Levantar sistema completo
docker-compose up --build

# 4. Verificar en navegador
open http://localhost:4200
```

¡El sistema estará listo con datos de prueba! 🚀

---

## 🚀 Mejoras Futuras - Evolución Paso a Paso

### 🔐 Autenticación JWT Básica
```yaml
# Próxima implementación: JWT simple
productos-ms:
  environment:
    JWT_SECRET: ${JWT_SECRET}
    JWT_EXPIRATION: 24h
```
**Objetivo**: Agregar autenticación con tokens JWT a los endpoints existentes, manteniendo la arquitectura actual.

### 📊 Monitoreo con Prometheus
```yaml
# docker-compose.monitoring.yml
prometheus:
  image: prom/prometheus:latest
  ports: ["9090:9090"]
  volumes:
    - ./prometheus.yml:/etc/prometheus/prometheus.yml
```
**Objetivo**: Añadir métricas básicas de aplicación (requests, errores, latencia) sin cambiar la infraestructura.

### 🏗️ Cache con Redis
```yaml
# Agregar al docker-compose.yml existente
redis:
  image: redis:7-alpine
  ports: ["6379:6379"]
  command: redis-server --appendonly yes
```
**Objetivo**: Implementar cache simple para consultas frecuentes de productos, reduciendo carga en MongoDB.

### � Módulo de Órdenes
```java
// Nueva entidad simple
@Document(collection = "orders")
public class OrderEntity {
    private String id;
    private String customerEmail;
    private List<OrderItemEntity> items;
    private OrderStatus status;
    private Double total;
}
```
**Objetivo**: Crear un tercer microservicio básico para órdenes, reutilizando la infraestructura actual.

### � Health Checks Mejorados
```yaml
# Actualización gradual de health checks
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:9091/api/v1/actuator/health/detailed"]
  interval: 15s
  timeout: 5s
  retries: 3
  start_period: 40s
```
**Objetivo**: Mejorar los health checks existentes con más detalle y mejor configuración.

### � API REST Versionada
```java
// Versionado simple de APIs
@RestController
@RequestMapping("/api/v2/product")
public class ProductV2Controller {
    // Nuevas funcionalidades manteniendo compatibilidad con v1
}
```
**Objetivo**: Implementar versionado de API para evolución sin romper clientes existentes.

### � Backup Automatizado
```yaml
# Backup job simple
mongodb-backup:
  image: mongo:7.0
  command: |
    sh -c "mongodump --host mongodb:27017 --out /backup/$(date +%Y%m%d_%H%M%S)"
  volumes:
    - ./backups:/backup
  depends_on: [mongodb]
```
**Objetivo**: Agregar backup automático de MongoDB sin cambiar la arquitectura de datos.

### 📧 Notificaciones por Email
```java
// Servicio simple de email
@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    
    public void sendInventoryAlert(String productId, Integer quantity) {
        // Envío simple de emails para alertas de inventario bajo
    }
}
```
**Objetivo**: Implementar notificaciones básicas por email para eventos importantes.

### 🔍 Búsqueda Mejorada
```java
// Agregar a ProductRepository
@Query("{ $or: [ {'name': {$regex: ?0, $options: 'i'}}, {'category': {$regex: ?0, $options: 'i'}} ] }")
List<ProductEntity> findByNameOrCategoryContaining(String searchTerm);
```
**Objetivo**: Mejorar la búsqueda de productos con filtros básicos sin cambiar la base de datos.

### � Dashboard Simple
```typescript
// Componente Angular básico
@Component({
  selector: 'app-dashboard',
  template: `
    <div class="dashboard">
      <mat-card>Total Productos: {{totalProducts}}</mat-card>
      <mat-card>Inventario Bajo: {{lowStock}}</mat-card>
      <mat-card>Valor Total: {{totalValue | currency}}</mat-card>
    </div>
  `
})
export class DashboardComponent { }
```
**Objetivo**: Crear un dashboard básico con estadísticas simples usando los datos existentes.

---

## 📋 Plan de Implementación Realista

### Mes 1: Seguridad Básica
- [ ] Implementar JWT en productos-ms
- [ ] Extender JWT a inventario-ms
- [ ] Actualizar frontend para manejar tokens

### Mes 2: Observabilidad
- [ ] Agregar Prometheus + métricas básicas
- [ ] Configurar alertas simples
- [ ] Dashboard de monitoreo básico

### Mes 3: Performance
- [ ] Implementar Redis cache
- [ ] Optimizar consultas frecuentes
- [ ] Métricas de performance

### Mes 4: Nuevas Funcionalidades
- [ ] Crear microservicio de órdenes
- [ ] Integrar con productos e inventario
- [ ] Frontend básico para órdenes

### Mes 5: Operaciones
- [ ] Backup automatizado
- [ ] Health checks mejorados
- [ ] Notificaciones por email

### Mes 6: UX/UI
- [ ] Dashboard de estadísticas
- [ ] Búsqueda mejorada
- [ ] Versionado de API

---

## 🎯 Principios de Evolución

### 📈 **Incremental**
Cada mejora debe ser independiente y no requerir cambios masivos en la arquitectura existente.

### 🔄 **Backward Compatible**
Mantener compatibilidad con versiones anteriores para no romper funcionalidad existente.

### 🧪 **Testeable**
Cada nueva característica debe incluir tests unitarios y de integración básicos.

### 📊 **Medible**
Implementar métricas simples para evaluar el impacto de cada mejora.

### 🛠️ **Reutilizable**
Aprovechar la infraestructura existente (Docker, MongoDB, Spring Boot) sin agregar complejidad.

---

## 🤝 Criterios de Priorización Simple

1. **🔒 Seguridad**: JWT antes que nuevas funcionalidades
2. **� Visibilidad**: Monitoreo antes que optimizaciones
3. **⚡ Performance**: Cache antes que nuevos servicios
4. **🆕 Funcionalidad**: Órdenes como siguiente dominio lógico
5. **�️ Resiliencia**: Backup y health checks para estabilidad