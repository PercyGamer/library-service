# library-service

API de biblioteca con Java 21, Spring Boot 3.5.16 y Maven 3.9+. Los datos viven en memoria. Cada reinicio recupera cuatro libros, tres socios y cero préstamos.

## Ejecutar en Windows

Abre `iniciar.cmd` desde el Explorador. El script usa el JDK 21 instalado en este equipo solo durante la ejecución. Espera a que aparezca `Started LibraryServiceApplication` y abre [la comprobación de salud](http://localhost:8090/actuator/health). Detén el servicio con Ctrl+C.

En IntelliJ IDEA abre esta carpeta como proyecto Maven y selecciona JDK 21 para el proyecto y el ejecutor de Maven. También puedes ejecutar `LibraryServiceApplication` directamente.

## Verificar en PowerShell

Desde la carpeta que contiene el archivo pom.xml ejecuta

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
mvn clean verify
```

Se ejecutan 6 pruebas del dominio, 12 de la API con MockMvc y 1 del servicio con reloj fijo. La última comprueba que un préstamo del 1 de diciembre con vencimiento el 15 genera S/ 4.50 al devolverlo el 18.

## Probar la API

### Capturas de la práctica

Abre `iniciar.cmd` y deja esa consola abierta hasta terminar. Ejecuta una copia del JAR fuera de `target` para poder limpiar y verificar el proyecto sin interrumpir los préstamos. Importa [la colección de Postman](library-service.postman_collection.json) con **Import**. No requiere configurar variables. Envía las peticiones una a una en el orden indicado. En cada captura de Postman incluye el método, la URL, el estado HTTP y la respuesta. En los POST abre **Body → raw** para mostrar también el JSON.

| Archivo | Acción | Evidencia |
|---|---|---|
| checkpoint-0.png | Postman 0 | 200 y UP |
| checkpoint-1.png | Abre checkpoint-1.cmd | LoanTest, 6 pruebas y BUILD SUCCESS |
| checkpoint-2.png | Postman 2 | 200 y library-service. Deja visible al lado la línea Started LibraryServiceApplication de la consola de inicio. |
| checkpoint-3.png | Postman 3 | 200 y los cuatro títulos ordenados |
| checkpoint-4.png | Postman 4, una vez | 201 y Percy Muñuico como autor |
| checkpoint-5.png | Postman 5 | El mismo libro en Body y 409 Libro duplicado en la respuesta |
| checkpoint-6.png | Postman 6, una vez | 201, título Java en la biblioteca, ISBN y estado ACTIVE. Puedes consultar 6b para ver el autor y una copia disponible. |
| checkpoint-7.png | Abre checkpoint-7.cmd | Resultado de Maven y consulta del mismo libro en consola |

Si reinicias el servidor después de crear el libro, vuelve a ejecutar 4, 5 y 6 en orden. Repetir 6 presta otra copia. El paso 6b solo consulta. La prueba adicional con reloj fijo eleva el total de 18 a 19.

### Secuencia independiente para el cliente HTTP de IntelliJ

Ejecuta [requests.http](requests.http) en orden con el servicio recién iniciado. Cada encabezado indica el estado HTTP esperado. Las respuestas 400, 404 y 409 son intencionales. Las solicitudes de consulta y devolución reutilizan el identificador de la petición llamada `prestamo`.

Los estudiantes pueden tener 3 préstamos activos por 14 días y los docentes 5 por 30 días. La tarifa diaria se configura en `library.fine-per-day` en [application.yml](src/main/resources/application.yml). El vencimiento se consulta en `GET /loans/overdue`. El día límite todavía se considera válido.
