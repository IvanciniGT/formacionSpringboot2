# language: es
Característica: Consultar palabras en el servicio de diccionarios
  Como programa que necesita saber qué significa una palabra
  quiero preguntárselo al servicio de diccionarios por HTTP
  para no tener que llevar los diccionarios conmigo

  Antecedentes:
    Dado el servicio de diccionarios arrancado con los diccionarios de español e inglés

  Escenario: Saber qué diccionarios hay
    Cuando pido la lista de diccionarios
    Entonces la respuesta es un 200
    Y la lista contiene los idiomas:
      | ES |
      | EN |

  Escenario: Consultar un diccionario que hay
    Cuando pido el diccionario "ES"
    Entonces la respuesta es un 200
    Y el diccionario es el de "ES"

  Escenario: Consultar un diccionario que no hay
    Cuando pido el diccionario "ELF"
    Entonces la respuesta es un 404
    Y el código de error es "IDIOMA_NO_SOPORTADO"

  Esquema del escenario: Buscar una palabra que está en el diccionario
    Cuando busco la palabra "<palabra>" en el diccionario "<idioma>"
    Entonces la respuesta es un 200
    Y la palabra encontrada es "<palabra>" en "<idioma>"
    Y alguno de sus significados contiene "<texto>"

    Ejemplos: Palabras de cada idioma
      | palabra | idioma | texto     |
      | melón   | ES     | fruto     |
      | manzana | ES     | edificios |
      | apple   | EN     | fruit     |

    Ejemplos: Una misma palabra tiene en cada idioma sus propios significados
      | palabra | idioma | texto  |
      | pie     | ES     | pierna |
      | pie     | EN     | pastry |

  Esquema del escenario: Buscar una palabra que no se puede encontrar
    Cuando busco la palabra "<palabra>" en el diccionario "<idioma>"
    Entonces la respuesta es un 404
    Y el código de error es "<código>"

    Ejemplos: Palabras que no están en el diccionario
      | palabra     | idioma | código                |
      | archilococo | ES     | PALABRA_NO_ENCONTRADA |
      | melón       | EN     | PALABRA_NO_ENCONTRADA |

    Ejemplos: La búsqueda es exacta: distingue acentos y mayúsculas
      | palabra | idioma | código                |
      | melon   | ES     | PALABRA_NO_ENCONTRADA |
      | MELÓN   | ES     | PALABRA_NO_ENCONTRADA |

    Ejemplos: Idiomas de los que no hay diccionario
      | palabra | idioma | código              |
      | melón   | ELF    | IDIOMA_NO_SOPORTADO |
      | melón   | es     | IDIOMA_NO_SOPORTADO |
