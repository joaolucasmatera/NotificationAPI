@echo off
setlocal enabledelayedexpansion

REM Configurar variáveis de ambiente
set JAVA_HOME=C:\Program Files\Java\jdk-26
set MAVEN_HOME=C:\Tools\apache-maven-3.9.4
set PATH=%MAVEN_HOME%\bin;%JAVA_HOME%\bin;%PATH%

REM Suprimir warnings do Java 26 que não afetam o código
set MAVEN_OPTS=--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED -XX:+IgnoreUnrecognizedVMOptions

REM Mudar para o diretório do projeto
cd /d C:\Users\lucas\IdeaProjects\NotificationAPI

REM Compilar
echo ============================================================
echo Compilando projeto SmartGrid Invoice Service...
echo ============================================================
call mvn.cmd clean compile -DskipTests -q

REM Verificar resultado da compilação
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================================
    echo [OK] Compilação bem-sucedida!
    echo ============================================================
    echo.
    echo Empacotando aplicação...
    call mvn.cmd package -DskipTests -q

    if %ERRORLEVEL% EQU 0 (
        echo.
        echo ============================================================
        echo [OK] Empacotamento bem-sucedido!
        echo ============================================================
        echo.
        echo JAR criado em: target\invoice-service-1.0-SNAPSHOT.jar
        echo.
        echo Para executar a aplicação:
        echo   java -jar target\invoice-service-1.0-SNAPSHOT.jar
        echo.
        echo Endpoints disponíveis:
        echo   POST   http://localhost:8080/api/invoices
        echo   GET    http://localhost:8080/api/invoices/{id}
        echo   PATCH  http://localhost:8080/api/invoices/{id}/status
        echo.
    ) else (
        echo.
        echo [ERRO] Falha no empacotamento!
        exit /b 1
    )
) else (
    echo.
    echo ============================================================
    echo [ERRO] Falha na compilação!
    echo ============================================================
    exit /b 1
)

pause



