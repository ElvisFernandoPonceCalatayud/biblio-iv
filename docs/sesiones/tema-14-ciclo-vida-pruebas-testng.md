# Tema 14 - Ciclo de vida de pruebas con TestNG y DataProvider

**Objetivo:** organizar la suite con TestNG, comprender sus anotaciones y ejecutar pruebas parametrizadas con DataProvider.

## 1. Dependencia Maven sugerida

```xml
<dependency>
    <groupId>org.testng</groupId>
    <artifactId>testng</artifactId>
    <version>7.11.0</version>
    <scope>test</scope>
</dependency>
```

## 2. Ciclo de vida

| Anotacion | Momento de ejecucion |
|---|---|
| `@BeforeSuite` | Una vez antes de toda la suite |
| `@BeforeTest` | Antes de cada bloque `<test>` |
| `@BeforeClass` | Una vez antes de la primera prueba de la clase |
| `@BeforeMethod` | Antes de cada metodo `@Test` |
| `@Test` | Ejecuta la prueba |
| `@AfterMethod` | Despues de cada metodo `@Test` |
| `@AfterClass` | Una vez despues de todas las pruebas de la clase |
| `@AfterSuite` | Una vez al finalizar la suite |

## 3. DataProvider

`@DataProvider` permite inyectar filas de datos en un metodo `@Test`:

```java
@DataProvider(name = "prestamos")
public Object[][] datosPrestamo() {
    return new Object[][] {
        { 0, true, 0, false },
        { 1, false, 0, false },
        { 1, true, 2, true }
    };
}
```

## 4. Suite XML

El archivo `docs/sesiones/codigo/testng-tema14.xml` define la suite con grupos y parametros. Se ejecuta con:

```powershell
.\mvnw.cmd test -Dtest=Tema14CicloVidaTestNGTest
```

o mediante el plugin de TestNG segun la configuracion del proyecto.

## 5. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema14CicloVidaTestNGTest.java`.