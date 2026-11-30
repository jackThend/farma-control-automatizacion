# FarmaControl - Automatización de pruebas

Proyecto Java desarrollado para el examen de Automatización de Pruebas, la aplicación expone una página de inicio y una ruta de estado para comprobar que el servicio está funcionando, mientras que el proyecto Maven incluye JUnit 5 y Selenium para las pruebas automatizadas.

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
java -jar target/farma-control-automatizacion-0.1.0.jar
```

El servicio utiliza el puerto `8080` de forma predeterminada, también se puede indicar otro puerto mediante la variable de entorno `PORT`, la página principal queda disponible en `http://localhost:8080`, la comprobación de estado en `http://localhost:8080/estado` y el listado de medicamentos en `http://localhost:8080/inventario`.

## Pruebas automatizadas

Las pruebas unitarias se encuentran en `src/test/java` y revisan el registro de medicamentos, la suma de stock, el descuento después de una venta y el rechazo de ventas con stock insuficiente, para ejecutarlas se utiliza:

```bash
mvn test
```

Las pruebas de integración tienen el sufijo `IT`, inician el servidor en un puerto disponible y realizan solicitudes HTTP a la página principal, a la ruta de estado y al inventario, se ejecutan junto con las pruebas unitarias mediante:

```bash
mvn clean verify
```

El workflow `.github/workflows/ci.yml` define el pipeline de integración continua en GitHub Actions, contiene etapas de compilación, pruebas unitarias y pruebas de integración, y se ejecuta con cambios en `main` o `develop`, además de las solicitudes de integración dirigidas a esas ramas.

## Flujo de ramas

El repositorio utiliza GitFlow, la rama `main` contiene las versiones estables y `develop` reúne el desarrollo integrado, cada funcionalidad se trabaja en una rama `feature/` y se incorpora a `develop` después de revisar que compile y que las pruebas terminen correctamente, las versiones de entrega se preparan en ramas `release/` y las correcciones urgentes se realizan en ramas `hotfix/`.
