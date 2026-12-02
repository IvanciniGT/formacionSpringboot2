@echo off
rem Lanza la aplicacion ya empaquetada (mvnw package): buscarPalabra melon ES
java -jar "%~dp0target\diccionarios-app-consola-rest-1.0.0.jar" %*
