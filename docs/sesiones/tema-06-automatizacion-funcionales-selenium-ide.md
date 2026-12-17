# Tema 06 - Automatizacion de pruebas funcionales con Selenium IDE

**Objetivo:** grabar y reproducir un flujo funcional de biblio-iv con Selenium IDE, dejando un archivo `.side` versionado.

## 1. Flujo automatizado

1. Abrir `http://localhost:8080/`.
2. Esperar a que se muestre la seccion de sesiones (`#sesiones`).
3. Verificar el titulo "Ruta de aprendizaje".
4. Comprobar que existen 16 tarjetas (`.tarjeta`).
5. Hacer clic en la primera tarjeta para abrir el modal de detalle.
6. Verificar que el modal muestra la sesion 01.

## 2. Archivo del proyecto Selenium IDE

El flujo esta guardado en `selenium/tema-06-biblio.side`. Para usarlo:

1. Instalar la extension Selenium IDE en Chrome, Firefox o Edge.
2. Abrir Selenium IDE y elegir **Open an existing project**.
3. Seleccionar `selenium/tema-06-biblio.side`.
4. Iniciar la aplicacion con `.\mvnw.cmd spring-boot:run`.
5. Ejecutar el test **Panel del silabo - abrir y verificar sesiones**.

## 3. Comandos utilizados

| Comando | Uso |
|---|---|
| `open` | Navega a la URL base |
| `waitForElementPresent` | Espera a que el elemento exista |
| `assertText` | Verifica el texto visible |
| `assertElementPresent` | Comprueba la presencia de un elemento |
| `click` | Realiza clic sobre una tarjeta |
| `assertVisible` | Verifica que el modal sea visible |

## 4. Exportacion

Selenium IDE permite exportar el caso a Java/JUnit. Esa exportacion sirve como base para los temas 07 en adelante, donde se migra a Selenium WebDriver con Page Object Model.