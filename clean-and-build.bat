@echo off
echo ========================================
echo Nettoyage et compilation du projet
echo ========================================

echo.
echo 1. Nettoyage du projet...
call mvn clean

echo.
echo 2. Compilation du projet...
call mvn compile

echo.
echo 3. Installation des dépendances...
call mvn install -DskipTests

echo.
echo ========================================
echo Compilation terminee !
echo ========================================
echo.
echo Si vous voyez des erreurs, verifiez :
echo 1. Java 17 est installe
echo 2. Maven est installe
echo 3. Les dependances sont correctes
echo.
pause 