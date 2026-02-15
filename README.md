# GPS Consumer

Microservicio consumidor que escucha coordenadas GPS desde una cola de RabbitMQ y las persiste en una base de datos Oracle Cloud Autonomous Database.

## Tecnologias

- Java 21
- Spring Boot 4.0.2
- Spring AMQP (RabbitMQ)
- Spring Data JPA
- Oracle Database (ojdbc11)
- Lombok
- Maven
- Docker

## Arquitectura

Este servicio forma parte de un patron productor-consumidor:

```
[GPS Producer] --> RabbitMQ --> [GPS Consumer] --> Oracle Autonomous DB
```

## Modelo de Datos

### Tabla: `LOG_GPS`

| Columna | Tipo | Descripcion |
|---------|------|-------------|
| id | Long | Identificador auto-generado |
| patente | String (10) | Patente del vehiculo |
| latitud | BigDecimal (10,6) | Latitud de la coordenada |
| longitud | BigDecimal (10,6) | Longitud de la coordenada |
| fecha | LocalDateTime | Fecha y hora de la coordenada (obligatorio) |

> La tabla se crea/actualiza automaticamente con `spring.jpa.hibernate.ddl-auto=update`.

## Configuracion RabbitMQ

| Propiedad | Valor |
|-----------|-------|
| Queue | `gps.coordenada.queue` |
| Exchange | `gps.exchange` (Topic) |
| Routing Key | `gps.coordenada` |
| Host | `rabbitmq` |
| Puerto | `5672` |

El consumidor incluye un `DefaultClassMapper` que mapea la clase del productor (`com.musabeli.gps_producer.dto.CoordenadaDTO`) a la clase local para la deserializacion correcta de los mensajes.

## Configuracion de Base de Datos

La conexion a Oracle se realiza mediante variables de entorno definidas en un archivo `.env`:

| Variable | Descripcion |
|----------|-------------|
| `CONNECTION_ALIAS` | Alias de conexion TNS de Oracle |
| `WALLET_PATH` | Ruta al directorio del Wallet de Oracle Cloud |
| `ORACLE_USERNAME` | Usuario de la base de datos |
| `ORACLE_PASSWORD` | Contrasena de la base de datos |
| `API_PORT` | Puerto del servicio (default: 8080) |

> El Wallet de Oracle Cloud es necesario para la autenticacion segura con la base de datos autonoma.

## Estructura del Proyecto

```
src/main/java/com/musabeli/gps_consumer/
├── GpsConsumerApplication.java       # Clase principal
├── config/
│   └── RabbitMQConfig.java           # Configuracion de colas y deserializacion
├── dto/
│   └── CoordenadaDTO.java            # Objeto de transferencia de datos
├── entities/
│   └── LogGPS.java                   # Entidad JPA
├── repositories/
│   └── LogGPSRepository.java         # Repositorio Spring Data
└── services/
    └── LogGPSService.java            # Listener RabbitMQ y logica de persistencia
```

## Ejecucion Local

### Prerrequisitos

- Java 21
- Maven 3.9+
- RabbitMQ ejecutandose en `localhost:5672`
- Oracle Cloud Autonomous Database con Wallet configurado
- Archivo `.env` con las variables de entorno

### Compilar y ejecutar

```bash
mvn clean package
java -jar target/gps-consumer-0.0.1-SNAPSHOT.jar
```

El servicio estara disponible en `http://localhost:8080`.

## Ejecucion con Docker

### Construir imagen

```bash
docker build -t gps-consumer .
```

### Ejecutar con Docker Compose

```bash
docker compose up -d
```

> Requiere que la red `app-network` exista previamente:
> ```bash
> docker network create app-network
> ```

> El directorio `wallet/` debe estar presente en la raiz del proyecto con los archivos del Wallet de Oracle Cloud.

## Flujo de Procesamiento

1. El servicio se conecta a la cola `gps.coordenada.queue` de RabbitMQ
2. Al recibir un mensaje, deserializa el JSON a `CoordenadaDTO`
3. Convierte el DTO a la entidad `LogGPS`
4. Persiste el registro en la tabla `LOG_GPS` de Oracle
5. Registra la operacion en los logs del sistema
