# FarmaControl - Automatización de pruebas

Proyecto Java desarrollado para el examen de Automatización de Pruebas, la aplicación expone una página de inicio, una ruta de estado y un listado de medicamentos, mientras que el proyecto Maven incluye JUnit 5 y Selenium para las pruebas automatizadas.

## Estrategia de pruebas

Las pruebas se separaron en tres niveles, las unitarias revisan la lógica del inventario sin levantar el servidor y por esto son las más rápidas, las de integración levantan el servidor en un puerto libre y comprueban las respuestas HTTP, y las de aceptación se ejecutan contra la versión ya desplegada en el ambiente de prueba, por lo cual confirman que lo que se instaló realmente funciona.

Selenium quedó incluido en el `pom.xml` para cuando la aplicación tenga formularios, sin embargo actualmente la página principal es estática y el resto de las rutas entrega JSON, por esto es que las pruebas utilizan `HttpClient`.

## Requisitos

- Java 17 o superior.
- Maven 3.9 o superior.

## Compilación y ejecución

Para compilar el proyecto y ejecutar las pruebas configuradas se utiliza:

```bash
mvn clean package
```

Después de la compilación se puede iniciar la aplicación con:

```bash
java -jar target/farma-control-automatizacion-0.1.2.jar
```

El servicio utiliza el puerto `8080` de forma predeterminada, también se puede indicar otro puerto mediante la variable de entorno `PORT`, la página principal queda disponible en `http://localhost:8080`, la comprobación de estado en `http://localhost:8080/estado` y el listado de medicamentos en `http://localhost:8080/inventario`.

## Pruebas automatizadas

Las pruebas unitarias se encuentran en `src/test/java` y revisan el registro de medicamentos, la suma de stock, el descuento después de una venta, el rechazo de ventas con stock insuficiente y la validación de cantidades negativas o en cero, para ejecutarlas se utiliza:

```bash
mvn test
```

Las pruebas de integración tienen el sufijo `IT`, inician el servidor en un puerto disponible y realizan solicitudes HTTP a la página principal, a la ruta de estado y al inventario, se ejecutan junto con las pruebas unitarias mediante:

```bash
mvn clean verify
```

El workflow `.github/workflows/ci.yml` define el pipeline de integración continua en GitHub Actions, contiene etapas de compilación, pruebas unitarias y pruebas de integración, y se ejecuta con cambios en `main` o `develop`, además de las solicitudes de integración dirigidas a esas ramas.

## Despliegue y rollback

El workflow `.github/workflows/despliegue.yml` se ejecuta con cambios en `develop` y también puede iniciarse de forma manual, el pipeline compila el proyecto, copia el JAR a un ambiente de prueba, comprueba la ruta de estado y ejecuta las pruebas de aceptación contra `http://127.0.0.1:8081`.

El script `scripts/entorno_prueba.py` conserva una copia del JAR anterior antes de cada despliegue, si la comprobación de estado falla se detiene el proceso, se restaura esa copia y se vuelve a comprobar el servicio, para probar este comportamiento se utiliza la opción `--simular-fallo`, que instala un archivo inválido y obliga a ejecutar el rollback.

La secuencia local se ejecuta con los siguientes comandos:

```bash
mvn clean package
python scripts/entorno_prueba.py desplegar
URL_BASE=http://127.0.0.1:8081 mvn -Dit.test=AceptacionIT verify
python scripts/entorno_prueba.py desplegar --simular-fallo
URL_BASE=http://127.0.0.1:8081 mvn -Dit.test=AceptacionIT verify
python scripts/entorno_prueba.py detener
```

El ambiente utiliza el puerto `8081`, se puede cambiar mediante la variable `PUERTO_PRUEBA` y los archivos generados se guardan en la carpeta temporal del sistema, fuera del repositorio.

## Evidencias de ejecución

La ejecución del pipeline de integración continua asociada a la primera solicitud de integración terminó con las etapas de compilación y pruebas aprobadas, se puede revisar en [CI FarmaControl, ejecución 46333377395](https://github.com/jackThend/farma-control-automatizacion/actions/runs/46333377395).

![Ejecución del pipeline de integración continua](evidencias/ci.png)

El pipeline de despliegue también terminó correctamente, incluyendo las pruebas de aceptación, la comprobación del rollback y las pruebas posteriores, la ejecución está disponible en [Despliegue FarmaControl, ejecución 46520543322](https://github.com/jackThend/farma-control-automatizacion/actions/runs/46520543322).

![Ejecución del despliegue en GitHub Actions](evidencias/despliegue.png)

La misma secuencia también se ejecutó de forma local con PowerShell para revisar el rollback paso a paso, comenzando con el despliegue normal y las pruebas de aceptación, después el despliegue con `--simular-fallo` y la restauración de la versión anterior, y al final nuevamente las pruebas.

![Despliegue y rollback ejecutados en local](evidencias/rollback.png)

En Windows la variable se define con `$env:URL_BASE="http://127.0.0.1:8081"` antes de ejecutar Maven.

## Flujo de ramas

El repositorio utiliza GitFlow, la rama `main` contiene las versiones estables y `develop` reúne el desarrollo integrado, cada funcionalidad se trabaja en una rama `feature/` y se incorpora a `develop` después de revisar que compile y que las pruebas terminen correctamente, por su parte las versiones de entrega se preparan en ramas `release/`, por ejemplo la versión 0.1.0 salió desde `release/0.1.0`, la 0.1.1, que agrega comentarios al código, desde `release/0.1.1` y la 0.1.2, que suma las pruebas de cantidades, desde `release/0.1.2`, todas se fusionaron en `main` con su etiqueta y luego se devolvieron a `develop`, y en caso de aparecer un error en `main` se corrige en una rama `hotfix/`.
