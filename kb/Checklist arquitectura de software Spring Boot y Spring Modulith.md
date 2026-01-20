# Roadmap - Arquitectura de Software

## 1. Patrón arquitectónico principal

- [ ] Crear el **arquetipo** de arquitectura de software utilizando Spring Modulith, el patrón CQRS y Vertical Slice.
      La estructura deberá seguir la siguiente convención:
```  
  codebase.[nombremódulo/feature].internal.[command/query].[PBI/nombreverticalslice].[nombrecomponente/task]
```  

  Descripción: Crear una base consistente de la estructura de la aplicación para respetar los límites y reglas de la solución,
               separando las operaciones de lectura y consulta para optimizar el rendimiento general de la aplicación a través
			   del patrón CQRS para diferenciar los comandos (operaciones de escritura) de las consultas y tener modelos independientes
			   de lectura y escritura desde la misma base de datos. Cada command/query tendrá un conjunto de vertical slice correspondientes
			   a las historias de usuario o casos de uso que se requieren implementar en la aplicación registrados como Product Backlog Item
			   desde la plataforma de Azure DevOps.
			   
			   



## 2. Persistencia

- [ ] Compartir entidades JPA y repositorios a nivel del módulo/feature dentro del paquete internal.
	- [ ] Crear un paquete java llamado data
		- [ ] Crear interface Spring Data de acceso a datos: I[NombreRepositorio]Repository	    
		- [ ] Crear clase entidad de JPA: [NombreEntidad]Entity
- [ ] Habilitar persistencia de eventos por medio de las siguientes propiedades de Spring Modulith:
```
spring:
    modulith:
        events:
            completion-mode: archive
            republish-outstanding-events-on-restart: true
```
## 3. Core DDD

- [ ] Compartir value objects a nivel del módulo/feature dentro del paquete internal.
     - [ ] Crear un paquete java llamado domain.vo
	     - [ ] Crear clase que represente el value object: [NombreObjetoDeValor]
		 - [ ] Crear clase que represente la definición de error que pueda arrojar el value object: [NombreObjetoDeValor]Error
	

## 4. Commands de CQRS

- [ ] Crear un paquete java que represente el vertical slice
	- [ ] Crear una clase con postfijo Command como el tipo de dato que transporta la información de la acción al endpoint del caso de uso. Esta clase se encargará de encapsular los datos necesarios para poder ejecutar una acción de inserción, actualización o eliminación en el sistema.
	- [ ] Crear una clase con postfijo Controller como API REST. Esta clase se encargará de exponer el endpoint específico que llamará al caso de uso de escritura.
	- [ ] Crear una clase con postfijo UseCase como servicio de aplicación. Esta clase se encargará de gestionar la transaccionalidad y el flujo de trabajo para un caso de uso específico.
	- [ ] Crear una clase con postfijo Service como servicio de negocio. Esta clase se encargará de implementar cada una de las funciones/métodos correspondiente a cada paso del caso de uso.
	- [ ] Crear el paquete error y dentro de el las clases con postfijo: Error y ApiErrorResponseBuilder
	- [ ] Crear el paquete event y dentro de el las clases con postfijo: event
	- [ ] Crear el paquete mapper y dentro de el las clases con prefijo y postfijo: [Tipo1]ErrorTo[Tipo2]ErrorMapper
 
## 5. Queries de CQRS

- [ ] Crear un paquete java que represente el vertical slice
    - [ ] Crear una clase con postfijo ViewController como API REST. Esta clase se encargará de exponer el endpoint específico que llamará al caso de uso de lectura.
	- [ ] Crear una clase con postfijo Listener. Esta clase se encargará de sincronizar el modelo de escritura con el de lectura a través de eventos de dominio.
	- [ ] Crear una clase con postfijo View. Esta clase se encargará de realizar precalculos en caso de ser necesario.
	- [ ] Optimizar las consultas de CQRS para que estén desnormalizadas y solo dependan de las primary keys o filtros específicos en sus columnas. No hacer consultas con joins o wheres a otras tablas.			   
	- [ ] Realizar las operaciones de valores precalculados  directamente en los listeners donde se reciben los eventos para poder escribirlos en la base de datos de lectura
	- [ ] Utilizar directamente dentro de los controladores los repositorios que retornan las vistas de información, ya que los queries no deberían tener lógica de negocio y evitamos un acoplamiento a una capa service inecesaria.

## 6. Perfiles según el ambiente

- [ ] Crear el archivo application-dev.properties/yml para tener allí todo lo relacionado al ambiente de desarrollo
- [ ] Crear el archivo application-stage.properties/yml para tener allí todo lo relacionado al ambiente de pruebas
- [ ] Crear el archivo application-prod.properties/yml para tener allí todo lo relacionado al ambiente de producción
- [ ] Configurar cuatro perfiles desde el archivo pom.xml: dev (activa el archivo application-dev), dev-azure(activa el archivo application-dev), stage(activa el archivo application-stage) y main(activa el archivo application-prod)
- [ ] Ajustar el archivo application.properties/yml para tener allí la configuración común para todos los ambientes y para poder activar el perfil seteado desde el archivo pom.xml.

## 7. Cache
			   
- [ ] Configurar caché a los servicios que retornan listas de información que mantienen sus valores constantes durante mucho tiempo.

  Descripción: Implementar caché mediante la librería caffeine y la fachada de cache que provee Spring Boot.
  
  
## 8. Virtual Threads

- [ ] Habilitar virtual threads a nivel de properties/yml.
```
spring:
    application:
        threads:
            virtual:
                enabled: true
```				
- [ ] Configurar tomcat para optimizarse con hilos virtuales (TomcatProtocolHandlerCustomizer)
```
    @Bean
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutorCustomizer() {
        return protocolHandler -> {
            protocolHandler.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        };
    }
```
## 9. Manejo de errores (shared.errorhandling)

- [ ] Usar librería para el manejo de errores utilizando el patrón Result (Railway oriented programming)
     
	 Descripción: Lanzar excepciones por causa de un error de negocio golpea el rendimiento de la aplicación, en cambio tenemos una forma de
	 crear un tipo de error personalizado y sacar el detalle de una forma más rápida sin afectar el rendimiento.

- [ ] Crear clase ApiErrorResponse que defina los siguientes campos a mostrar al cliente cuando ocurre un error:

```
    Instant timestamp,
    String level,
    String message,
    String traceId,
    String spanId,
    String userId,
    String sessionId,
    String environment,
    String service,
    int status,
    String path,
    List<ErrorDetail> errors
```
- [ ] Crear la clase ApiErrorResponseBuilder encargado de crear instancias de la clase ApiErrorResponse
- [ ] Crear la clase GenericApiErrorResponder utilizada como fachada entre la clase ApiErrorResponseBuilder y las clases consumidoras.
- [ ] Crear la clase MultipleErrorDefinition para recolectar varios errores en una lista de errores.
- [ ] Crear la clase Constantes con: 

```
    public static final String LEVEL_ERROR = "ERROR";
    public static final String GENERIC_ERROR_MESSAGE="Ocurrió un error en la solicitud";
    public static final String SERVICE_NOT_DEFINED="Servicio no definido";
    public static final String DEFAULT_ENVIRONMENT="Servicio no definido";
```
-[ ] Crear la interfáz AppErrorDefinition como tipo abstracto, permitiendo que otras clases se declaren como implementando la interfaz, 
     sin importar que esta interfaz contenga métodos/funciones o no.
	 
- [ ] Configurar la utilidad DeadEnd de la librería functional-rop para ser usado en operaciones propensas a cambiar el estado del sistema.(UPDATES, INSERTS, DELETES)	 

## 10. Manejo de excepciones (shared.exceptionhandling)

- [ ] Crear la clase GlobalExceptionHandler para capturar todas las excepciones que no fueron capturadas por el desarrollador y los errores que ocurren por validaciones incorrectas por medio de la anotación @Valid.

  Descripción: Lastimosamente en java se utilizan excepciones por diseño. Se tendrá un GlobalExceptionHandler para capturar errores no capturadas por el desarrollador.
  
	 
## 11. Auditoría 

- [ ] Crea la clase BaseEntidadAuditada (infraestructure.jpa) con el fin de que todas las clases Entity de JPA puedan extender de ella y heredar  	
     las propiedades siguientes:
```
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant creadoEn;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String creadoPor;

    @LastModifiedDate
    @Column
    private Instant actualizadoEn;

    @LastModifiedBy
    @Column
    private String actualizadoPor;
```
- [ ] Implementar borrado suave (Soft Delete) para fines de auditoría con Spring Data e Hibernate.	 

## 12. Bitácoras

- [ ] Crear el archivo logback-spring.xml (resources) con los perfiles: dev, stage y prod, separar los eventos de errores y de información en archivos de logs independientes

- [ ] Utilizar @Slf4j para poder utilizar la palabra log en las clases y consecuentemente registrar las bitácoras requeridas.
      utilizando los siguientes criterios aplicados:
	  
	- Emojis como indicadores visuales (`🚀`, `✔️`, `❌`) para identificar el estado.
	- Mensajes **formales** y **descriptivos** sin sacrificar claridad.
	- Logs en niveles adecuados (`info`, `error`, `warn`).
	- Preservación de trazabilidad técnica y utilidad para debugging.

- [ ] Utilizar - Emojis como indicadores visuales para identificar el estado inicial y final perteneciente a una operación o paso de un caso de uso:
   - `🚀` para inicio de procesos. Utilizando log.info
   - `✔️` para operaciones exitosas. Utilizando log.info
   - `❌` para errores. Utilizando log.error
   - `📧` para envío de correos. Utilizando log.info
   - `🔑` para generación de códigos. Utilizando log.info
   - `⚠️` para advertencias/interrupciones. Utilizando log.warn
   
- [ ] Configurar un AuditorAware para poder interceptar cuál es el usuario que originó o disparó una acción de auditoría: INSERTS, UPDATES y DELETES   
   
## 13. Propagación de contexto entre hilos virtuales para MDC y Sf4j

MDC= Contexto de diagnóstico asignado

- [ ] Configurar un TaskExecutor para propagar el contexto entre hilos virtuales al pasar el TraceID y SpanID en los logs.
- [ ] Configurar un SimpleApplicationEventMulticaster para propagar el contexto entre los eventos del sistema al pasar el TraceID y SpanID en los logs.
   
   
## 14. Observabilidad

- [ ] Configurar Jaeguer como herramienta de rastreabilidad.
  Descripción: Jaeger es actualmente la herramienta de análisis de rastreo más popular,
              pero hay opciones alternativas disponibles, como Zipkin. En comparación con Zipkin, Jaeger cuenta con modularidad, mejor rendimiento y una comunidad más grande. 
			  Además, mientras que Zipkin es un proyecto más antiguo (iniciado en 2012 en Twitter) escrito en Java, Jaeger es un proyecto más nuevo (iniciado en 2017 en Uber) desarrollado en Go.

- [ ] Configurar otlpHttpSpanExporter para exportar datos de trazas (es decir, spans) a un backend de observabilidad utilizando el protocolo gRPC y el formato OTLP (OpenTelemetry Protocol). 
  Descripción: Es una forma eficiente y estándar de enviar datos de trazas a sistemas como Jaeger, Grafana, Elastic, etc., que soportan gRPC   
      
- [ ]  Configurar micrometer con solo poner la dependencia maven micrometer-tracing-bridge-otel en el archivo pom.xml
  para enviar los seguimientos de cada workflow de la aplicación, por medio de TraceId y SpanId de forma implicita y automática.
  Descripción: Spring Cloud Sleuth ha sido descontinuado en Spring Boot 3.x, y solo se puede usar hasta el final de Spring Boot 2. Para enviar tus seguimientos a Jaeger, debes migrar a la biblioteca.Micrometer
  Alternativamente, puedes usar OpenTelemetry , pero no lo recomiendo debido a los posibles problemas de seguridad que un agente Java puede introducir en su código. Además, puede causar problemas de rendimiento, 
  ya que puede inyectar interceptores antes y después de cada llamada al método dentro de la aplicación.OpenTelemetry Java Agent Instrumentor.
  Por lo tanto, recomiendo usar como una alternativa superior a o el .MicrometerSleuthOpenTelemetry Java Agent.

- [ ] Agregar las dependencias maven para soportar la observabilidad:

```
        <!--Dependencias para observabilidad-->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-aop</artifactId>
        </dependency>
        
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-tracing-bridge-otel</artifactId>
        </dependency>
        
        <dependency>
            <groupId>io.opentelemetry</groupId>
            <artifactId>opentelemetry-exporter-otlp</artifactId>
        </dependency>
```	
	
- [ ] Agregar las siguientes propiedades al archivo application.yml

```	
management:
    endpoint:
        health:
            group:
                liveness:
                    include: livenessState
            probes:
                enabled: true
    health:
        livenessState:
            enabled: true
        readinessState:
            enabled: true
    tracing:
        sampling:
            probability: 1.0
tracing:
    url: http://127.0.0.1:4317
```	   

El puerto 4317 está usando el protocolo gRPC que es más ligero que el protocolo HTTP.

- [ ] Poner la anotación @Observed en las funciones/métodos públicos a los que queremos tener observabilidad.

Por ejemplo si tenemos la función: 
```
 
    CompletionStage<ResponseEntity<?>> actualizarPerfilUsuario(
            @RequestBody @Valid ActualizarPerfilUsuarioController.ActualizarPerfilUsuarioRequest request,
            HttpServletRequest httpRequest
    ) 
```	
	
la anotación más la función anterior quedarían de la siguiente forma:

```	
	@PutMapping("/perfil")
    @Observed(name = "actualizar.perfil.usuario.request", contextualName = "actualizar-perfil-usuario-request")
	CompletionStage<ResponseEntity<?>> actualizarPerfilUsuario(
            @RequestBody @Valid ActualizarPerfilUsuarioController.ActualizarPerfilUsuarioRequest request,
            HttpServletRequest httpRequest
    ) 
```	
	la palabra request que aparece al final de los valores seteados en los atributos name y contextualName hace alusión a un endpoint (usarla solo dentro de las clases Controller).


	
