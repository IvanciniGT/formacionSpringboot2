# language: es
Característica: Documentación del API
  Como programador que va a usar el servicio de diccionarios
  quiero tener su documentación publicada en el propio servidor
  para saber cómo llamarlo y poder probarlo sin escribir código

  Escenario: La documentación OpenAPI está publicada
    Cuando pido la documentación del API
    Entonces la respuesta es un 200
    Y la documentación se titula "API de diccionarios"
    Y la documentación recoge la ruta "/api/v1/diccionarios/{idioma}/palabras/{palabra}"

  Escenario: Se puede probar el API desde el navegador
    Cuando abro la página de Swagger
    Entonces la respuesta es un 200
    Y la respuesta es una página web
