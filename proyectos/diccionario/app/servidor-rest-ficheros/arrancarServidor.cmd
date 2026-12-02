@echo off
rem Arranca el servidor ya empaquetado (mvnw package). Lo que se le pase va a Spring: arrancarServidor --server.port=9090
java -jar "%~dp0target\diccionarios-app-servidor-rest-ficheros-1.0.0.jar" %*
