# Getting Started

## 1.  Configurar ambiente de desarrollo

### 1.1. Configuraciones Spring Boot

#### 1.1.1. Web Server Graceful shutdown y terminar las pérdidas de procesos por caída de servicios !!

- https://www.baeldung.com/spring-boot-web-server-shutdown

Básicamente poner las siguientes propiedades en el archivo application.properties

```
# Web Server Graceful shutdown y terminar las perdidas de procesos por caida de servicios
server.shutdown=graceful
spring.lifecycle.timeout-per-shutdown-phase=1m
```

#### 1.1.2. Live reload con la librería spring-boot-devtools

- https://www.youtube.com/watch?v=Kxg2UOvb05Y

Cuando se usa IntelliJ toca realizar un proceso de configuración para que sirva el hot deploy de la siguiente forma:

1. Agregar la dependencia spring-boot-devtools dentro del pom.xml

```
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

2. Si estas usando Thymeleaf agrega la siguiente propiedad al application.properties

```
spring.thymeleaf.cache=false
```
3. Habilita automatic Project Build in Settings
```
Ir a:
 
-> File
-> Settings...
-> Build, Excecution, Deployment
-> Compiler
-> Marcar el checkbox llamado: Build project automatically
```

```
Luego ir a:

-> Advanced Settings
-> Verificar que desde el apartado Compiler esté marcado el checkbox llamado:
Allow auto-make to start even if developed application is currently running

         En caso de que no esté marcado, proceder a marcarlo	
```

```
Por último dar click en el botón
-> Ok
```
El modo de uso es:
1. Hacer un cambio en nuestro código
2. Forzar el live reload con la combinación de teclas (Ctrol + S) para que entre 5 a 7 segundo tome los cambios
ó Proceder a refrescar el navegador hasta que aparezcan los cambios (Los cambios no son instantaneos! 
te toca tener paciencia!)


#### 1.1.2. Configuración de hilos virtuales en Spring Boot

+ https://www.youtube.com/watch?v=ULV2rcDYBws

Antes de la llegada de los hilos virtuales, existían los hilos de plataforma y existía un mapeo uno a uno entre
un hilo de plataforma y un hilo del sistema operativo.

Dado que el tamaño de un hilo por defecto es de 1MB, 1000 Threads => 1GB 

Poner en el application.properties
```
# Habilitar hilos virtuales en Spring Boot
spring.threads.virtual.enabled=true
```
Este escenario funciona tanto para el Tomcat y Jetty incrustado.


#### 1.1.3. Configuración de cache en Spring Boot

1. Agregar la siguiente dependencia en el pom.xml

```
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

2. Seguido de esto, es necesario habilitar la caché en nuestra aplicación,
con lo cual haremos uso de la anotación @EnableCache. Esta anotación, debido a que estamos
utilizando el proveedor por defecto, la podemos agregar a la clase principal de nuestra aplicación.

```
@EnableCaching
@SpringBootApplication
public class OnboardingSpringbootApplication {
  public static void main(String[] args) {
    SpringApplication.run(OnboardingSpringbootApplication.class, args);
  }
}
```

Ahora nuestra aplicación va a inspeccionar cada bean existente, buscando en métodos públicos aquellas anotaciones
relacionadas con la caché.

3. Uso de la Cache

Una vez configurado y habilitado el proveedor de caché, podemos pasar a utilizar las siguientes anotaciones para
administrar la caché y mejorar el rendimiento de nuestra aplicación.

``` java
    @Cacheable: Es utilizado para almacenar el resultado de la llamada al método en la caché.
    @CacheEvict: Es utilizado para eliminar uno o más elementos obsoletos de la caché.
    @CachePut: Es utilizado para actualizar uno o más elementos de la caché.
    @Caching: Es utilizado para agrupar las anotaciones anteriores, simplificando la configuración.
``` 

Ejemplo

``` java
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Cacheable(value = "products")
    public List<Product> getAllProducts() { ... }

    @Cacheable(value = "product", key = "#id")
    public Product findProductById(Long id) { ... }

    @CachePut(value = "product", key = "#id")
    public Product updateProductNameById(Long id, String name) { ... }

    @CacheEvict(value = "product", key = "#id")
    public void deleteProductById(Long id) { ... }

}
``` 

Como pueden apreciar, utilizamos las anotaciones vistas anteriormente en cada uno de los métodos públicos de la clase.
Con esto logramos que cada vez que llamemos a findProductById() el producto obtenido se guarde en caché. Y lo mismo con
getAllProducts() solo que en este caso se guardaría la lista completa. Por lo que posteriores consultas retornarían él
o los productos almacenados en caché, sin tener que buscarlo en la base de datos.

Por otro lado al llamar a updateProductById() lo que estamos haciendo es actualizar el producto en caché al mismo tiempo
que lo actualizamos en la base de datos.

Y finalmente, tenemos a deleteProductById() que al llamarlo, además de eliminar el producto de la base de datos,
lo estamos eliminando también de la caché.

4. TIP:

	Spring recomienda que solo anotéis clases concretas (y métodos de clases concretas) con la @Cache*anotaciones,
    a diferencia de anotar interfaces. Ciertamente puedes colocar una anotación @Cache* en una interfaz
    (o una interfaz método), pero esto funciona sólo si se utiliza el modo proxy (mode="proxy"). Si usas el aspecto
    basado en el tejido (mode="aspectj"), los ajustes de caché no se reconocen en declaraciones a nivel de interfaz
    por parte de la infraestructura de tejiendo. 


#### 1.1.4. Configuración de paginación de datos en Spring Boot

1. Agregar la siguiente dependencia en el pom.xml

```
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

### Reference Documentation
For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/3.3.5/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/3.3.5/maven-plugin/build-image.html)
* [Spring Web](https://docs.spring.io/spring-boot/3.3.5/reference/web/servlet.html)
* [Spring Boot DevTools](https://docs.spring.io/spring-boot/3.3.5/reference/using/devtools.html)
* [Spring Cache Abstraction](https://docs.spring.io/spring-boot/3.3.5/reference/io/caching.html)

### Guides
The following guides illustrate how to use some features concretely:

* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
* [Caching Data with Spring](https://spring.io/guides/gs/caching/)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

