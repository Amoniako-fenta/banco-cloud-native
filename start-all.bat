@echo off
title Banco Cloud - Inicio General

echo ============================================
echo   Levantando Banco Cloud (todo en un click)
echo ============================================

echo.
echo [1/11] Levantando Keycloak (Docker)...
cd /d "%~dp0keycloak"
if not exist ".env" (
    echo No existe keycloak\.env.
    copy ".env.example" ".env" >nul
    echo Se creo keycloak\.env desde .env.example.
    echo Edita ese archivo y reemplaza las claves de ejemplo antes de continuar.
    pause
    exit /b 1
)
docker compose up -d

echo.
echo [2/11] Levantando base de datos PostgreSQL (Docker)...
cd /d "%~dp0db"
docker compose up -d

echo.
echo [3/11] Levantando RabbitMQ en cluster de 2 nodos (Docker)...
cd /d "%~dp0rabbitmq"
REM Quitar el contenedor antiguo de un solo nodo si existe y ocupa el puerto 5672.
docker rm -f banco-cloud-rabbitmq >nul 2>&1
docker compose up -d

echo.
echo Esperando a que RabbitMQ forme el cluster...
set "RABBIT_READY=0"
for /L %%I in (1,1,30) do (
    docker exec banco-cloud-rabbitmq-1 rabbitmqctl cluster_status 2>nul | findstr /C:"rabbit@rabbitmq2" >nul
    if not errorlevel 1 (
        set "RABBIT_READY=1"
        goto RABBIT_LISTO
    )
    echo Esperando nodos RabbitMQ... intento %%I/30
    timeout /t 2 /nobreak >nul
)
:RABBIT_LISTO
if "%RABBIT_READY%"=="0" (
    echo ERROR: RabbitMQ no formo el cluster de dos nodos.
    echo Revisa docker compose logs rabbitmq1 rabbitmq2 desde la carpeta rabbitmq.
    pause
    exit /b 1
)
echo Cluster RabbitMQ de dos nodos disponible.

echo.
echo [4/11] Levantando Kafka y Zookeeper (Docker)...
cd /d "%~dp0kafka"
docker compose up -d

echo.
echo [5/11] Levantando Kafka UI (Docker)...
cd /d "%~dp0kafka-ui"
docker compose up -d

echo.
echo Esperando a que Kafka y sus brokers esten disponibles...

set "KAFKA_READY=0"

for /L %%I in (1,1,30) do (

    docker exec banco-kafka-1 kafka-broker-api-versions --bootstrap-server kafka-1:29092 >nul 2>&1

    if not errorlevel 1 (

        docker exec banco-kafka-2 kafka-broker-api-versions --bootstrap-server kafka-2:29093 >nul 2>&1

        if not errorlevel 1 (
            docker exec banco-kafka-3 kafka-broker-api-versions --bootstrap-server kafka-3:29094 >nul 2>&1
            if not errorlevel 1 (
                set "KAFKA_READY=1"
                goto KAFKA_LISTO
            )
        )

    )

    echo Esperando brokers Kafka... intento %%I/30
    timeout /t 2 /nobreak >nul
)

:KAFKA_LISTO

if "%KAFKA_READY%"=="0" (
    echo ERROR: Kafka no inicio correctamente.
    echo Revisa Docker Desktop y los contenedores.
    pause
    exit /b 1
)

echo Kafka y los tres brokers estan disponibles.

echo.
echo Esperando a que PostgreSQL, RabbitMQ y Keycloak terminen de iniciar...
timeout /t 25 /nobreak >nul

echo.
echo [6/11] Levantando banco-cloud-usuarios...
start "usuarios" /D "%~dp0banco-cloud-usuarios" cmd /k "mvnw.cmd spring-boot:run"

echo.
echo [7/11] Levantando banco-cloud-sucursales...
start "sucursales" /D "%~dp0banco-cloud-sucursales" cmd /k "mvnw.cmd spring-boot:run"

echo.
echo [8/11] Levantando banco-cloud-cajeros...
start "cajeros" /D "%~dp0banco-cloud-cajeros" cmd /k "mvnw.cmd spring-boot:run"

echo.
echo Esperando 5 segundos antes de iniciar el BFF...
timeout /t 5 /nobreak >nul

echo.
echo [9/11] Levantando banco-cloud-bff...
start "bff" /D "%~dp0banco-cloud-bff" cmd /k "set KEYCLOAK_AUDIENCE=banco-cloud-frontend && mvnw.cmd spring-boot:run"

echo.
echo [10/11] Levantando banco-cloud-rabbit-admin...
start "rabbit-admin" /D "%~dp0banco-cloud-rabbit-admin" cmd /k "mvnw.cmd spring-boot:run"

echo.
echo [11/11] Levantando banco-cloud-kafka-admin...
start "kafka-admin" /D "%~dp0banco-cloud-kafka-admin" cmd /k "mvnw.cmd spring-boot:run"

echo.
echo Levantando frontend Angular...

if not exist "%~dp0banco-cloud-frontend\node_modules" (
    echo.
    echo node_modules no existe.
    echo Instalando dependencias Angular...
    cd /d "%~dp0banco-cloud-frontend"
    call npm install
)

start "frontend" /D "%~dp0banco-cloud-frontend" cmd /k "npm start"

echo.
echo ============================================
echo Banco Cloud iniciado.
echo ============================================
echo.
echo Servicios esperados:
echo.
echo Usuarios:        http://localhost:8081
echo Sucursales:      http://localhost:8082
echo Cajeros:         http://localhost:8083
echo BFF:             http://localhost:8084
echo Rabbit Admin:    http://localhost:8085
echo Kafka Admin:     http://localhost:8086
echo Frontend:        http://localhost:4200
echo RabbitMQ Admin:  http://localhost:15672
echo Kafka UI:        http://localhost:8088
echo RabbitMQ nodo 2:  http://localhost:15673
echo Keycloak:        http://localhost:8180
echo.
echo ============================================
echo Verificaciones:
echo.
echo Usuarios debe mostrar:
echo Started BancoCloudUsuariosApplication
echo.
echo Sucursales debe mostrar:
echo Started BancoCloudSucursalesApplication
echo.
echo Cajeros debe mostrar:
echo Started BancoCloudCajerosApplication
echo.
echo BFF debe mostrar:
echo Started BancoCloudBffApplication
echo.
echo Rabbit Admin debe mostrar:
echo Started RabbitAdminApplication
echo.
echo Kafka Admin debe mostrar:
echo Started KafkaAdminApplication
echo.
echo Angular debe estar disponible en:
echo http://localhost:4200
echo.
echo RabbitMQ:
echo http://localhost:15672
echo.
echo Kafka UI:
echo http://localhost:8088
echo.
echo Keycloak:
echo http://localhost:8180
echo ============================================

pause