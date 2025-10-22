@echo off
title Sistema de Gestion de Tareas - Java

echo === SISTEMA DE GESTION DE TAREAS ===
echo.

REM --- Paso 1: Crear un directorio para los archivos compilados (.class)
if not exist bin (
    echo Creando directorio 'bin' para los .class...
    mkdir bin
)

echo === Compilando archivos Java... ===
REM --- Paso 2: Compilar todo.
REM -d bin      -> Guarda los .class en la carpeta 'bin'
REM -sourcepath src -> Le dice dónde encontrar los .java
REM -encoding UTF-8 -> Asegura que lea tildes y caracteres especiales
REM Apunta al archivo .java principal; el compilador encontrará los demás.
javac -d bin -sourcepath src -encoding UTF-8 src/com/gestortareas/MainApp.java

REM --- Paso 3: Verificar si la compilacion fue exitosa
if %errorlevel% == 0 (
    echo.
    echo === Compilacion exitosa ===
    echo Ejecutando aplicacion...
    echo ========================================
    echo.

    REM --- Paso 4: Ejecutar la aplicacion
    REM -cp bin      -> Le dice a Java que busque los .class en la carpeta 'bin'
    REM com.gestortareas.MainApp -> Es el nombre COMPLETO de tu clase principal
    java -cp bin com.gestortareas.MainApp

) else (
    echo.
    echo XXX Error en la compilacion XXX
    echo Verifique que Java este instalado y los archivos .java sean validos.
)

echo.
echo ========================================
echo ¡Gracias por usar el Sistema de Gestion de Tareas!
pause