# Lo Que Ves Es Lo Que Hace: Un Patrón Estructural para Software Legible

Onward! '25, 12–18 de octubre de 2025, Singapur, Singapur

• El motor de sincronización: un servicio que permite registrar sincronizaciones, acepta completaciones y registra invocaciones de acciones para las acciones a realizar.

El motor de sincronización puede considerarse como una base de datos reactiva que almacena registros de invocación y completación de acciones, con las completaciones disparando acciones dentro de conceptos que se ejecutan de forma independiente. En nuestra implementación, los conceptos se implementan como módulos que se ejecutan en el mismo hilo que el motor, con el motor llamando directamente a las acciones de los conceptos. Otros esquemas son posibles: los conceptos podrían ejecutarse como procesos separados, y se podrían usar diversos marcos de trabajo de eventos push/pull para vincular el motor y los conceptos, permitiendo equilibrar latencia y consistencia de diferentes maneras.

Para lograr legibilidad, donde "lo que ves" realmente es "lo que hace", un esquema de implementación debe satisfacer algunas propiedades esenciales, que enumeramos en las secciones siguientes junto con las soluciones que adoptamos.

## 6.1 Nomenclatura

Los nombres son frecuentemente una fuente de confusión e ilegibilidad: ¿user se refiere a una clase, un argumento o un identificador? ¿Qué pasa con los nombres asociados a diferentes versiones, entornos y aplicaciones? Cada nombre debe tener un mapeo directo a un identificador único.

Un enfoque es usar el Marco de Descripción de Recursos (Resource Description Framework) [7] para mapear nombres en especificaciones de conceptos a Identificadores Uniformes de Recursos (URIs). Por ejemplo, el argumento password de la acción set del concepto Password podría ser:

```
https://essenceofsoftware.com/
concepts/0.1/Password/set/password
```

Los últimos tres elementos del URI corresponden a los tres niveles de nombres en las especificaciones de conceptos: concepto, acción y argumento. Las sincronizaciones también reciben nombres, los cuales resultan esenciales para auditoría y depuración.

Para el caso de estudio, usamos un almacén de grafos basado en RDF para representar los estados de los conceptos, lo que permite que los predicados (relaciones en la especificación del concepto) sean nombres completamente cualificados. En un entorno más tradicional, digamos de una base de datos relacional, podrían necesitarse mapeos, por ejemplo, de un nombre de columna en una tabla a su nombre completamente cualificado.

Las convenciones de orden de argumentos para llamar APIs pueden reducir la legibilidad para desarrolladores no familiarizados o LLMs. Para evitar esto, usamos argumentos nombrados para las acciones, que se implementan fácilmente con funciones que toman y devuelven un objeto de diccionario. Como se explicó anteriormente, los argumentos nombrados son esenciales también para la coincidencia parcial de patrones.

## 6.2 Versionado y Documentación Causal

Cada registro en el estado de una aplicación en ejecución está asociado implícitamente con una versión particular de los conceptos y sincronizaciones que lo produjeron. Esto puede hacerse explícito, incluyendo en cada registro una referencia a la versión de la aplicación, estableciendo así un vínculo causal entre el registro de estado y la documentación que lo explica.

En nuestra implementación del caso de estudio, aprovechamos la capacidad incorporada de los almacenes de quads RDF (sujeto, predicado, objeto, grafo) y utilizamos el identificador de grafo para este propósito, lo que permite que los estados de múltiples versiones de la aplicación en ejecución coexistan en la base de datos sin confusión. Este enfoque facilita las transiciones entre entornos de staging y producción y ofrece un camino hacia la multi-tenencia (más detalles en el Apéndice A.2).

## 6.3 Alcance mediante Flujos

Los manejadores de rutas tradicionales son a menudo difíciles de manejar, con estructuras de control para manejar diferentes variantes de solicitudes, condiciones y errores. Esto daña la legibilidad y dificulta tanto a LLMs como a codificadores humanos ajustar o aumentar el comportamiento asociado con una solicitud web. Las sincronizaciones reducen esta complejidad y mejoran la legibilidad, reemplazando código imperativo elaborado con reglas granulares y declarativas.

Sin embargo, las rutas tradicionales tienen una ventaja: el alcance de cada prueba y acción está claramente vinculado a una única solicitud web. En nuestro esquema, este alcance es implícito, y se logra asociando un token de flujo con todos los registros de acciones (ver Apéndice A.3.2 para detalles de implementación), y propagando el token a través de las sincronizaciones. Todos los registros de acciones coincidentes en la cláusula when de una sincronización deben llevar el mismo token de flujo, y si la sincronización tiene éxito, todas las invocaciones en la cláusula then recibirán el mismo token. En consecuencia, dada una acción inicial, todas las sincronizaciones en cascada resultarán en un conjunto de acciones causalmente relacionadas asociadas con el mismo token.

## 6.4 Modularidad del Estado

La modularidad de los conceptos puede verse comprometida de (al menos) dos maneras. Una es la proliferación de "getters" impulsada por las necesidades de consulta de los clientes y por tanto acoplando conceptos a sincronizaciones. Nuestra solución a esto es simplemente no tener getters. Las lecturas y escrituras están estrictamente separadas: las lecturas son manejadas por capacidades de consulta dirigidas por el cliente como GraphQL [15] y las escrituras son manejadas directamente por la API de acciones. En nuestro caso de estudio, explotamos el ecosistema RDF, usando un motor de consultas SPARQL [16] (la biblioteca Comunica [32]) para proporcionar acceso de lectura federado a los estados de los conceptos.

La otra es la tentación de incluir en el esquema—del estado de un concepto—referencias a componentes de esquema de otros conceptos (por ejemplo, a través de una clave foránea). Evitamos esto representando todas las referencias externas con UUIDs. Desafortunadamente, la falta de soporte para polimorfismo en los esquemas de bases de datos (al menos en las plataformas con las que estamos familiarizados) significa que la verificación estática aún no puede asegurar que tales referencias se usen de manera consistente.

## 6.5 Implementación de la Cláusula Where

Las lecturas y escrituras están separadas en una interfaz de concepto, con las lecturas implementadas como consultas a la base de datos y las escrituras como acciones. Los conceptos no consultan los estados de otros conceptos, pero las sincronizaciones pueden consultarlos, a menudo a través de múltiples conceptos (otra razón importante para preferir consultas sobre getters). Una implementación debe por tanto traducir los patrones declarativos de la cláusula where de la sincronización a las consultas que sean adecuadas para las implementaciones de los conceptos.

La cláusula where recibe una semántica uniforme como una función de un único enlace a un conjunto de enlaces (cada enlace comprendiendo valores para un conjunto dado de variables). El enlace entrante contendrá los valores de las variables enlazadas en la cláusula when; los enlaces salientes contendrán los valores de las variables que resultaron de las consultas a la base de datos, y se usarán en la cláusula then, con una invocación de la cláusula por cada enlace resultante. Por ejemplo, en una sincronización que propaga en cascada la eliminación de una publicación a la eliminación de todos sus comentarios, la consulta podría mapear un único enlace con una referencia a la publicación a múltiples enlaces, uno por cada comentario asociado con ella, permitiendo una especificación declarativa simple sin necesidad de iteración explícita.

En la implementación del caso de estudio, todas las bases de datos de conceptos son almacenes de grafos compatibles con RDF, y por tanto un motor SPARQL [16] proporciona esto de forma nativa (dado algo de código que expande los nombres de conceptos y acciones en contexto a sus formas completamente cualificadas como patrones de grafo nombrados).

## 6.6 Procedencia y Consistencia de Disparo

El motor de sincronización puede fallar durante el procesamiento de sincronizaciones, pero debería poder recuperarse y reanudar la ejecución sin problemas. Para asegurar tanto la atomicidad como la idempotencia de las sincronizaciones, previniendo invocaciones duplicadas, una implementación debe registrar de forma durable la evaluación de la sincronización en sí y proporcionar un mecanismo para determinar qué ya ha ocurrido.

Una solución es aumentar el estado del motor con aristas de sincronización que conecten cada ocurrencia de acción de vuelta a cada una de las acciones que la precipitaron, etiquetadas con el nombre de la sincronización (ver Apéndice A.3.2 para detalles de implementación). Una sincronización entonces se activa solo para una completación de acción particular si no existe ninguna arista saliente (hacia alguna invocación) desde esa completación, etiquetada con el identificador único de la sincronización.

Esta estrategia permite que todos los registros sean reevaluados al reiniciar durante una falla para reanudar la ejecución. Junto con los tokens de flujo, esto permite el seguimiento de procedencia en el cual cada ocurrencia de acción puede rastrearse de vuelta tanto a sus predecesores causales en tiempo de ejecución como a las sincronizaciones que la produjeron.

## 6.7 Arranque: El Concepto Web

Para que el esquema del motor funcione, necesitan existir acciones raíz que correspondan a estímulos externos. Estas acciones se tratan como las acciones de un concepto de arranque especial. En nuestra implementación del caso de estudio, dado que estas acciones se originan como solicitudes HTTP, el concepto Web encapsula los detalles de las estructuras de solicitud y respuesta HTTP.

Al mismo tiempo, este concepto puede verse como un proxy para las acciones realizadas en el mundo que conectan la aplicación con él. Estas acciones siempre pueden identificarse fácilmente en el conjunto de sincronizaciones, ya que son las únicas que tienen completaciones pero no invocaciones. Este concepto de arranque es por tanto el punto de entrada al sistema, y encapsula varias preocupaciones de configuración y operación.

## 7 Caso de Estudio RealWorld

RealWorld [14] es un benchmark para comparar plataformas para aplicaciones web. Fue inspirado por el éxito de TodoMVC, un sitio que mostraba implementaciones de una simple aplicación de tareas pendientes, pero que estaba limitado a frameworks de frontend. RealWorld especifica una API de servicio común, e incluye implementaciones tanto de frontend como de backend, que pueden (al menos en teoría) ser probadas en combinaciones arbitrarias. La aplicación de benchmark es Conduit, una plataforma de blogs similar a Medium en la que los autores publican artículos, y los lectores pueden comentar, etiquetar y marcar artículos como favoritos, seguir a otros usuarios, y demás. RealWorld aspira a ser la "madre de todas las aplicaciones demo", y actualmente se incluyen más de 100 implementaciones.

La API de RealWorld está documentada solo mínimamente, y consiste principalmente en una colección de declaraciones JSON que especifican el formato de las respuestas esperadas. En términos de diseño de conceptos, la API confunde preocupaciones que podrían separarse en conceptos distintos y llamadas API distintas. Por ejemplo, la llamada API para dejar de seguir a un usuario devuelve el perfil de ese usuario (incluyendo su biografía); de manera similar, las llamadas para obtener artículos devuelven, junto con el nombre de usuario del autor del artículo, todos los campos del perfil del autor, si el autor está siendo seguido o no, y cuántas veces el artículo ha sido marcado como favorito. Estas complicaciones proporcionan un desafío útil, ya que la capacidad de cumplir con esta especificación implicaría que una API más limpiamente organizada sería aún más fácilmente entregada.

Los objetivos clave del caso de estudio fueron determinar (a) si la aplicación de benchmark podía programarse de manera directa usando conceptos y sincronizaciones; (b) cuán fácilmente los conceptos y sincronizaciones del backend podían ser generados por un LLM; (c) y qué sorpresas podría traer programar en este estilo.

## 7.1 Generación de Especificaciones y Código

Para demostrar viabilidad y expresividad, primero construimos una implementación completa del backend de RealWorld de Conduit con conceptos y sincronizaciones escritos a mano, y verificamos que pasara la suite de pruebas automatizadas de Postman proporcionada.

Luego usamos un LLM para generar una segunda versión completa del código base. Para cada concepto, generamos una especificación a partir de un prompt breve (ver el Apéndice para ejemplos), y luego generamos código a partir de la especificación del concepto. Importantemente, el contexto del LLM para la generación tanto de especificaciones de conceptos como de código está limitado al concepto en cuestión. Estos pasos de generación casi todos se completaron exitosamente en un solo intento.

Luego generamos las sincronizaciones. Aquí el contexto incluyó solo especificaciones de conceptos y ningún código. Los prompts incluyeron (a) algunas solicitudes generales y bastante vagas para generar sincronizaciones típicas para estos conceptos; (b) algunas pistas para casos especiales (por ejemplo, que un perfil por defecto debería crearse al registrarse); y (c) los formatos de respuesta JSON de los endpoints especificados en el benchmark RealWorld (para dar cuenta del empaquetamiento idiosincrático de resultados).

Generar las sincronizaciones requirió algo de iteración. Después de que las sincronizaciones fueron generadas, ejecutamos la suite de pruebas de Postman que a veces reveló errores sugiriendo sincronizaciones adicionales. También ejecutamos algunas pruebas ad hoc que señalaron más sincronizaciones faltantes (por ejemplo, asegurar que el usuario que elimina un comentario es el autor, un requisito que la suite de pruebas estándar no impone).

A lo largo de este proceso de generación, buscamos alinear el conocimiento del LLM sobre el framework con documentación destinada al consumo humano. Para generar las sincronizaciones, por ejemplo, usamos (una versión anterior de) la Sección 5 como prompt de sistema. Esto resultó útil cuando los fallos tempranos de la generación del LLM expusieron defectos en nuestra explicación.

## 7.2 Reglas de Diseño

Aún no hemos realizado una comparación sistemática de las implementaciones de benchmark existentes con la nuestra. Pero un análisis inicial ilustra algunos de los aspectos en los que nuestro enfoque puede ofrecer modularidad y legibilidad mejoradas.

Un programador que busca cambiar o extender el comportamiento de una aplicación se basa en reglas de diseño que confinan los cambios dentro de un alcance limitado. Estas reglas de diseño, a menudo implícitas, pueden surgir de un framework que dicta la estructura del código, de patrones de diseño comunes o estilos de programación, o de decisiones de diseño tomadas por el programador.

Por ejemplo, la mayoría de las implementaciones de RealWorld tienen tres capas separadas: una capa de enrutamiento que gestiona las estructuras de URL y solicitudes; una capa de controlador que maneja la lógica de negocio; y una capa de datos o modelo que persiste los datos. Cada capa está destinada no solo a separar preocupaciones (por ejemplo, separar el uso de datos en la capa del controlador de la representación de datos en la capa del modelo), sino también a encapsular dependencias tecnológicas (por ejemplo, de HTTP en la capa del enrutador y de la base de datos particular en la capa del modelo).

Cada capa, además, está dividida en módulos, usualmente siguiendo líneas orientadas a objetos, con un archivo para cada entidad. Las implementaciones de RealWorld, por ejemplo, típicamente tendrán módulos de enrutamiento, controlador y modelo para artículos, usuarios, etiquetas, etc.

Las reglas de diseño determinan no solo estos principios organizacionales, sino que también restringen las dependencias. Los módulos dentro de una capa típicamente no pueden llamarse entre sí: así los módulos de enrutamiento llaman solo a módulos de controlador, que a su vez solo llaman a módulos de modelo, y solo los módulos de modelo se espera que hagan llamadas a la base de datos. Las dependencias también están confinadas dentro de las entidades: así se espera que el enrutador de artículos llame a funciones solo en el controlador de artículos, que luego se espera que use solo el modelo de artículos.

Finalmente, una regla de diseño más informal mapea la funcionalidad a las entidades. Las funciones asociadas con artículos, por ejemplo, se espera que estén dentro de los módulos de artículos.

Examinando algunas implementaciones de RealWorld, encontramos que sus reglas de diseño son frecuentemente violadas³:

• Los controladores incluyen accesos a la base de datos que eluden la capa de modelo [a];
• Los controladores acceden a los modelos de otros controladores (article accede a user [a,b,c]; article accede a tag [a,b]; tag accede a article [b]);
• Los enrutadores no siempre están limitados a sus controladores (el enrutador de article llama al controlador de comment [a]).

El mapeo de funcionalidad a entidades es a menudo incierto, porque varias áreas de funcionalidad no están contenidas ordenadamente dentro de las entidades. Diferentes aspectos de favoritos, por ejemplo, son actualizados por funciones tanto en los esquemas de article como de user [a], y el etiquetado es manejado por controladores tanto de articles como de tags [a].

Nuestro enfoque, igualmente, impone reglas de diseño:

• Las acciones de los conceptos no llaman acciones ni acceden al estado de otros conceptos;
• Las declaraciones de estado en un concepto no tienen dependencias de declaraciones de estado en otro;
• Las sincronizaciones solo acceden a estados y acciones de conceptos;
• Solo un único concepto de arranque puede iniciar acciones, y encapsula los compromisos del frontend (como el uso de HTTP).

Nuestra implementación respeta estas reglas de diseño por construcción: el proceso de generación aísla los conceptos unos de otros, y las sincronizaciones de conocer la estructura del código. Las sincronizaciones confinan las lecturas de registros de acciones a la cláusula when y las lecturas del estado del concepto a la cláusula where. El concepto de arranque está predefinido y es independiente de cualquier código específico del dominio, por lo que sus propiedades se preservan fácilmente.

El mapeo de funcionalidad a conceptos es directo, ya que los conceptos (a diferencia de las entidades) acomodan naturalmente los aspectos relacionales. Nuestra implementación así encapsula los comportamientos relacionados con favoritos y etiquetas en los dos conceptos correspondientes. En contraste, ninguna de las implementaciones estándar que examinamos tiene un modelo para favoritos, que queda exprimido inconsistentemente en el modelo de user o article, y puede incluso aparecer en ambos [c]. Incluso una implementación que incluye un modelo de tag no lo usa para contener toda la funcionalidad relacionada con etiquetas [c], quizás debido a una tendencia orientada a objetos de considerar las etiquetas como propiedades de los artículos. Nuestra implementación encapsula la traducción de nombres de usuario a ids de usuario en un único concepto; una implementación convencional lo encapsula con following en un servicio de perfil [b]; una lo encapsula en una función de utilidad independiente [a]; y otra no lo encapsula en absoluto [c].

---
³Las implementaciones citadas aquí son:
a. https://github.com/SeuRonao/realworld-express-prisma
b. https://github.com/gearhead041/realworld-nestjs-prisma-mongodb
c. https://github.com/winterrrrrff/realWorld-server

---

## 7.3 Reflexiones del Caso de Estudio

En el lado positivo, los conceptos y sincronizaciones habilitaron un estilo de desarrollo muy granular e incremental. Como se ilustra en la Sección 5, las sincronizaciones para aspectos de gestión de usuarios, actualizaciones de perfil y autenticación pudieron completarse de forma independiente y paso a paso. Notablemente, cada sincronización implementó directamente la funcionalidad especificada, sin requerir que un alcance mayor de código (como el resto de una "ruta") se completara. Por ejemplo, después de escribir las sincronizaciones para iniciar un User/registration cuando ocurre un Web/request, ejecutar una solicitud HTTP contra la aplicación resulta en un registro, lo cual puede confirmarse independientemente en la base de datos de User, incluso sin una sincronización que produzca una respuesta web.

Mientras se interactuaba con un LLM, el lenguaje de especificación intermedio fue un sustrato útil para transmitir cambios específicos o elecciones de diseño. Por ejemplo, la generación de primera pasada para un concepto Password, con el prompt genérico "Create a Password concept", resultó en un diseño que incorporaba las acciones adicionales de reset y completeReset que manejaban un restablecimiento seguro de contraseña con un token de restablecimiento temporal en el estado. Aunque esta es una elección viable, este comportamiento de restablecimiento puede manejarse de una manera más modular, mediante sincronización con un concepto como JWT. Dado que el prompt para la implementación es exactamente la especificación del diseño del concepto, simplemente eliminar estas dos acciones y el único componente de estado (resultando en el ejemplo de la Sección 4) generó la implementación final funcional en una sola pasada.

En general, trabajar sobre el lenguaje de especificación permitió una manipulación más directa y confiable del código de lo que habría sido emitir prompts en términos del código. Al trabajar en el concepto Profile, agregar una imagen de miniatura de usuario se logró dentro de la especificación: el LLM propuso agregar un estado image y dos sobrecargas de la acción update, y generó una versión funcional con la implementación adecuada. A lo largo del proceso general, los pasos conversacionales fueron mayormente presupuestados hacia clarificaciones y elecciones sobre diseño en la capa de especificación, con menos gastados en implementación y generación de código.

En el lado negativo, la granularidad extrema de las sincronizaciones, y la fragmentación de las condiciones bajo las cuales se invoca una acción, hicieron más difícil entender el contexto completo de una serie de acciones de un vistazo. Una compensación, sin embargo, es que el comportamiento que se replicaría a través de múltiples endpoints en una implementación tradicional fue a menudo factorizado en una única sincronización.

Al generar especificaciones, los LLMs pueden ser demasiado entusiastas (como ilustra el ejemplo del restablecimiento de contraseña arriba). El prompt de sistema no proporciona una guía extensa sobre el diseño adecuado de conceptos, y la abundancia de enfoques orientados a objetos en el material de entrenamiento para muchos modelos hoy en día puede resultar en diseños que aún no capitalizan completamente la modularidad que los conceptos y sincronizaciones hacen posible.

## 7.4 Una Historia de Corrección de Errores

Las propiedades de nuestro framework se ilustran no solo cuando la generación tiene éxito (especialmente en la dramática reducción del contexto del LLM que permite) sino también cuando falla.

El siguiente ejemplo muestra cómo explotamos las propiedades de procedencia al depurar una sincronización defectuosa:

• Al consultar el grafo de acciones ejecutadas para un único flujo, pudimos ver los vínculos causales entre acciones y rastrear hasta la acción iniciadora.
• Dado que todas las ocurrencias de acciones están etiquetadas por la sincronización responsable de ellas, pudimos encontrar fácilmente el código responsable de acciones indeseables.

El error en cuestión involucra el flujo de registro de usuario presentado en la Sección 7, que en realidad exhibe un comportamiento indeseable. Después de que un usuario intenta un registro con una contraseña incorrecta, un intento de registro posterior con el mismo nombre de usuario o correo electrónico fallará.

Las propiedades de procedencia ofrecen una estrategia general para depuración: (1) emitir una consulta identificando el flujo del comportamiento indeseable, y (2) proporcionar las sincronizaciones identificadas al LLM para razonar sobre ellas. En este caso, dado el request-id para un cliente experimentando el error, consultamos sobre las acciones Web/request vinculadas a ese id específico, y descubrimos el flujo relevante y las sincronizaciones asociadas.

El subconjunto de sincronizaciones fue dado a un LLM, junto con el siguiente prompt: "With these syncs, when I register with a bad password, the next time I try with a good one the system complains that a user already exists. How can I fix this?". En respuesta, el LLM identificó correctamente el problema:

> El problema está ocurriendo porque tu flujo de sincronización actual está creando el usuario antes de validar la contraseña. Cuando un usuario intenta registrarse con una contraseña inválida:
> 1. El usuario se crea en la base de datos vía 'User/register'
> 2. Luego 'Password/set' falla con error de validación
> 3. Cuando intentan de nuevo con una contraseña válida, el sistema lo rechaza porque el nombre de usuario/correo ya existe.
>
> Para arreglar esto, necesitamos validar la contraseña antes de crear el usuario. Aquí está cómo modificar tus sincronizaciones...

El LLM propuso realinear el Web/request con Password/validate en su lugar añadiendo una nueva sincronización, y modificando el Registration existente para condicionar sobre validación exitosa:

```
sync ValidateRegistrationPassword
when {
  Web/request: [
    method: "register" ;
    password: ?password ]
  => [ request: ?request ]}
then { Password/validate: [ password: ?password ] }

# Solo registrar usuario si la contraseña es válida
sync Registration
when {
  Web/request: [
    method: "register" ;
    username: ?username ;
    email: ?email ;
    password: ?password ] => []
  Password/validate: [ password: ?password ]
  => [ valid: true ] }
where { bind ( uuid() as ?user) }
then {
  User/register: [
    user: ?user ;
    name: ?username ;
    email: ?email ] }
```

Estas sincronizaciones, junto con una sincronización adicional generada para ahora responder ante validación fallida, resolvieron exitosamente el problema sin afectar ningún otro comportamiento existente. En total, se añadieron dos sincronizaciones, una fue alterada (Registration), mientras que los comportamientos existentes de creación de perfil por defecto, token de login al registrarse, y formato de respuesta continuaron funcionando como antes.

Este ejemplo resalta la posibilidad de instrumentación futura que:

1. ante un usuario marcando una acción indeseable, automáticamente marque todas las acciones relacionadas en el flujo;
2. recopile las sincronizaciones responsables a través de procedencia del código;
3. genere una explicación semántica del problema y posible solución;
4. bifurque un grafo de acciones separado para probar la solución y proporcionar el comportamiento actualizado reproduciendo las mismas entradas/salidas del flujo identificado.

## 8 Trabajo Relacionado

Mejorar la modularidad (e intentar explicar exactamente qué significa) ha sido un foco desde los primeros días de la programación. David Parnas [26] acuñó el término "ocultamiento de información" para el criterio de que cada módulo debería estar "caracterizado por el conocimiento de una decisión de diseño". Como ejemplo, recomendó encapsular la definición de una estructura de datos y sus métodos de acceso, lo que eventualmente llevó a la noción de abstracción de datos e independencia de representación.

Unos años después, y aparentemente sin conocer el trabajo anterior de Parnas, Stevens, Myers y Constantine propusieron "acoplamiento y cohesión" como principios generales para la modularización [30], lo cual se convirtió en una parte clave del diseño estructurado de Yourdon y Constantine [34]. Los conceptos pueden verse como un intento no solo de minimizar el acoplamiento (al no permitir todas las referencias entre conceptos) sino también de maximizar la cohesión, colocando juntas las funciones asociadas con un propósito en el mundo. En el diseño estructurado en sí, la cohesión se determinaba en cambio por patrones de flujo de control y datos en el código.

Parnas posteriormente clarificó la idea de acoplamiento articulando la idea de dependencias de módulos (lo que él llamó la "relación de uso") [27], y formuló un principio poderoso: que un módulo A solo debería usar un módulo B si al hacerlo A es más fácil de implementar, y no hay ningún subconjunto útil que contenga A pero no B. Como se señala en el libro de Jackson [22] (pp. 274–276), este principio es sistemáticamente violado por las prácticas de programación orientada a objetos más comunes.

La modularidad ha sido proclamada como la clave para el diseño en otras disciplinas también, notablemente en el uso de la matriz de estructura de diseño para optimizar procesos [10] y en argumentos de que la modularidad trae ventajas económicas como opciones que pueden ejercerse a medida que los diseños evolucionan [3].

Los conceptos son similares a los microservicios [13] en espíritu aunque en la práctica los microservicios no se mantienen independientes y a menudo terminan en una maraña de dependencias. Los "agregados" del diseño dirigido por el dominio [11] también comparten el objetivo de abarcar la funcionalidad relevante para un propósito, pero usualmente no forman módulos.

Muchos esquemas de modularidad pueden verse como intentos de realizar la noción de "separación de preocupaciones" de Dijkstra [9]. Las vistas y puntos de vista ofrecieron una separación de preocupaciones en las especificaciones [1, 8, 12, 20]. La tendencia de la programación orientada a objetos de confundir preocupaciones ha sido ampliamente reconocida, y se han propuesto muchos remedios [17, 25, 29]. Los aspectos de la programación orientada a aspectos (AOP) son quizás los más cercanos a los conceptos, pero los aspectos son aumentos de un programa base en lugar de módulos independientes. Además, los aspectos no se usan para encapsular todas las preocupaciones, sino solo aquellas que son "transversales", lo que significa que no se encapsulan fácilmente mediante mecanismos estándar orientados a objetos.

Una sincronización es un tipo de mediador [31], un mecanismo que permite que las unidades funcionales estén completamente desacopladas unas de otras, a pesar de los flujos de datos y control entre ellas en tiempo de ejecución. En el esquema de Sullivan [31], las funciones que forman la API de una unidad funcional son distintas de los eventos que puede señalar; el mediador llama a funciones en respuesta a ocurrencias de eventos. Los conceptos, en contraste, solo tienen acciones, que actúan tanto como funciones API como eventos.

## 9 Perspectivas Futuras

Al estructurar el código con conceptos y sincronizaciones, las herramientas basadas en LLM pueden ofrecer más que "vibe coding" en el que los resultados son impredecibles, los límites de complejidad se alcanzan fácilmente, y cada nuevo paso de codificación arriesga socavar los anteriores.

Hemos visto que las sincronizaciones pueden usarse para factorizar el manejo de errores y también la presentación/empaquetado de datos de respuesta. Otra posibilidad (que los autores han prototipado exitosamente) es factorizar la elección del almacenamiento persistente. Las acciones de cada concepto toman un argumento adicional y un resultado correspondiente al estado antes y después de la ejecución, y se convierten en funciones puras. Un concepto de base de datos que es responsable de almacenar el estado de forma persistente, y que oculta el secreto de diseño de la elección del sistema de base de datos, puede entonces sincronizarse con estos conceptos funcionales. Las acciones de un concepto incluso pueden escribirse usando actualizaciones en objetos JavaScript convencionales como si fueran mutables, usando un framework como Immer.js [28].

Las implementaciones distribuidas podrían lograrse permitiendo que las instancias de conceptos se ejecuten en diferentes servidores, con sincronizaciones como el mecanismo para mantener los servidores sincronizados. Un debilitamiento de la semántica de sincronización podría permitir consistencia eventual. El sharding podría manejarse mediante múltiples instancias de un concepto, cada una cubriendo un conjunto de objetos del dominio (conteniendo, por ejemplo, las contraseñas de un subconjunto de usuarios) con sincronizaciones usadas para determinar a qué instancia del concepto fragmentado enviar una acción.

Un avance menos técnicamente (pero más socialmente) desafiante que podría alterar radicalmente el desarrollo de software sería el desarrollo de catálogos de conceptos: bibliotecas de diseños e implementaciones de conceptos para dominios particulares. Los conceptos dentro del catálogo podrían ser revisados o incluso verificados para corrección, de modo que el desarrollo de aplicaciones se convierta principalmente en la creación de sincronizaciones adecuadas para conceptos existentes. En este mundo, los conceptos forman un nuevo tipo de lenguaje de programación de alto nivel, con sus acciones como operaciones; las sincronizaciones son entonces los programas escritos en este lenguaje.

## Agradecimientos

Esta investigación se benefició enormemente del trabajo previo de Abutalib Namazov, quien construyó el primer prototipo de esquema para generar código usando conceptos con un LLM; de experimentos de codificación de conceptos por Jennifer Lawrence; de muy útil orientación sobre el encuadre y claridad por parte de los revisores anónimos; y de discusiones con Geoffrey Litt, Kevin Sullivan, Nick Phair y John David Nurme.

Este trabajo fue parcialmente financiado por la Iniciativa de Aplicaciones de Aprendizaje Automático (MLA) de CSAIL Alliances gestionada por el Laboratorio de Ciencias de la Computación e Inteligencia Artificial del MIT. El consejo de la iniciativa en el momento de la financiación consistía en British Telecom, Cisco y Ernst and Young.

## Referencias

[1] M. Ainsworth, A. H. Cktumcsmmm, L. J. Groves, and P. J. L. Wallis. 1994. Viewpoint Specification and Z. Information and Software Technology 36, 1 (1994), 43–51. doi:10.1016/0950-5849(94)90007-8

[2] Reem Aleithan, Haoran Xue, Mohammad Mahdi Mohajer, Elijah Nnorom, Gias Uddin, and Song Wang. 2024. SWE-Bench+: Enhanced Coding Benchmark for LLMs. doi:10.48550/arXiv.2410.06992 arXiv:2410.06992 [cs.SE]

[3] Carliss Baldwin and Kim B. Clark. 2000. Design Rules, Vol. 1: The Power of Modularity. MIT Press. doi:10.7551/mitpress/2366.001.0001

[4] David Beckett, Tim Berners-Lee, Eric Prud'hommeaux, and Gavin Carothers. 2014. RDF 1.1 Turtle: Terse RDF Triple Language. W3C Recommendation. World Wide Web Consortium (W3C). https://www.w3.org/TR/turtle/

[5] Tim Berners-Lee. 2006. Linked Data. Design Issues, W3C. https://www.w3.org/DesignIssues/LinkedData.html Updated 2009.

[6] Tim Berners-Lee, James Hendler, and Ora Lassila. 2001. The Semantic Web. Scientific American 284, 5 (May 2001), 34–43. doi:10.1038/scientificamerican0501-34

[7] Richard Cyganiak, David Wood, and Markus Lanthaler. 2014. RDF 1.1 Concepts and Abstract Syntax. W3C Recommendation. World Wide Web Consortium (W3C). https://www.w3.org/TR/rdf11-concepts/

[8] J. Derrick, H. Bowman, and M. Stetsen. 1995. Maintaining cross-viewpoint consistency using Z. In IFIP International Conference on Open Distributed Processing. Chapman and Hall, 395–406. doi:10.1007/978-0-387-34882-7_32

[9] Edsger W. Dijkstra. 1974. On the role of scientific thought (EWD 447). http://www.cs.utexas.edu/users/EWD/ewd04xx/EWD447.PDF.

[10] Steven D. Eppinger and Tyson R. Browning. 2012. Design Structure Matrix Methods and Applications. MIT Press. doi:10.7551/mitpress/8896.001.0001

[11] Eric Evans. 2003. Domain-Driven Design: Tackling Complexity in the Heart of Software. Addison-Wesley.

[12] A. Finkelstein, J. Kramer, B. Nuseibeh, L. Finkelstein, and M. Goedicke. 1992. Viewpoints: A Framework for Integrating Multiple Perspectives in System Development. International Journal of Software Engineering and Knowledge Engineering 2, 1 (1992), 31–57. doi:10.1142/S0218194092000038

[13] Martin Fowler. [n. d.]. Microservices. https://martinfowler.com/articles/microservices.html. Accessed: 2025-04-24.

[14] Gothinkster. 2023. RealWorld: The mother of all demo apps. https://github.com/gothinkster/realworld. Accessed: 2025-04-24.

[15] GraphQL Foundation. 2021. GraphQL Specification. GraphQL Specification. https://spec.graphql.org/October2021/ Version: October 2021.

[16] Steve Harris and Andy Seaborne. 2013. SPARQL 1.1 Query Language. W3C Recommendation. World Wide Web Consortium (W3C). https://www.w3.org/TR/sparql11-query/

[17] William Harrison and Harold Ossher. 1993. Subject-Oriented Programming (A Critique of Pure Objects). In Proceedings of the Conference on Object-Oriented Programming Systems, Languages, and Applications (OOPSLA). doi:10.1145/165854.165932

[18] Carl Hewitt. 2015. Actor Model of Computation: Scalable Robust Information Systems. doi:10.48550/arXiv.1008.1459 arXiv:1008.1459 [cs.PL]

[19] C.A.R. Hoare. 1985. Communicating Sequential Processes. Prentice Hall. http://www.usingcsp.com/cspbook.pdf

[20] Daniel Jackson. 1995. Structuring Z Specifications with Views. ACM Transactions on Software Engineering and Methodology (1995). doi:10.1145/226241.226249 TOSEM.

[21] Daniel Jackson. 2006. Software Abstractions: Logic, Language, and Analysis. MIT Press.

[22] Daniel Jackson. 2021. The Essence of Software: Why Concepts Matter for Great Design. Princeton University Press. doi:10.2307/j.ctv1nj340p

[23] Carlos E. Jimenez, John Yang, Alexander Wettig, Shunyu Yao, Kexin Pei, Ofir Press, and Karthik Narasimhan. 2024. SWE-bench: Can Language Models Resolve Real-World GitHub Issues? doi:10.48550/arXiv.2310.06770 arXiv:2310.06770 [cs.CL]

[24] Elizabeth Barnes Joel Becker, Nate Rush and David Rein. 2025. Measuring the Impact of Early-2025 AI on Experienced Open-Source Developer Productivity. arXiv preprint (2025). doi:10.48550/arXiv.2507.09089 arXiv:2507.09089 [cs.SE]

[25] Gregor Kiczales, John Lamping, Anurag Mendhekar, Chris Maeda, Cristina Videira Lopes, Jean-Marc Loingtier, and John Irwin. 1997. Aspect-Oriented Programming. In Proceedings of the European Conference on Object-Oriented Programming (ECOOP). doi:10.1007/BFb0053381

[26] David Parnas. 1972. On the criteria to be used in decomposing systems into modules. Commun. ACM 15, 12 (1972), 1053–1058. doi:10.1145/361598.361623

[27] David Parnas. 1979. Designing Software for Ease of Extension and Contraction. IEEE Transactions on Software Engineering SE-5, 2 (April 1979), 128–138. doi:10.1109/TSE.1979.234169

[28] Michel Rauch and Immer.js contributors. 2023. Immer: Create the next immutable state by mutating the current one. https://github.com/immerjs/immer. Accessed: 2025-04-21.

[29] Trygve Reenskaug, Per Wold, and Odd Arild Lehne. 1996. Working with Objects: The OOram Software Engineering Method. Manning/Prentice Hall. doi:10.17632/8tj2d5gh7b.1

[30] W. P. Stevens, G. J. Myers, and L. L. Constantine. 1999. Structured Design. IBM Systems Journal 38, 2&3 (1999). doi:10.1147/sj.132.0115

[31] Kevin Sullivan and David Notkin. 1992. Reconciling environment integration and software evolution. ACM Transactions on Software Engineering and Methodology 1, 4 (July 1992), 229–286. doi:10.1145/131736.131744

[32] Ruben Taelman, Joachim Van Herwegen, Miel Vander Sande, and Ruben Verborgh. 2018. Comunica: a Modular SPARQL Query Engine for the Web. In Proceedings of the 17th International Semantic Web Conference. doi:10.1007/978-3-030-00668-6_15

[33] Ruben Verborgh and RubenVerborgh/N3.js contributors. 2023. N3.js: Lightning fast, spec-compliant, streaming RDF for JavaScript. https://github.com/rdfjs/N3.js. Accessed: 2025-04-24.

[34] Edward Yourdon and Larry Constantine. 1979. Structured Design: Fundamentals of a Discipline of Computer Program and Systems Design. Prentice Hall.

---

# A Detalles Adicionales de Implementación

## A.1 Acciones como Estado

En el corazón de la arquitectura está la idea de que un sistema se compone de nada más que datos y agentes. Esto significa que además de los datos que representan el estado, todas las acciones asociadas con cambios en el estado también están completamente reificadas como datos. Para proporcionar máxima compatibilidad y aprovechar herramientas existentes, nuestra implementación cumple con los estándares de Web Semántica [6] y Datos Enlazados [5], y todos los datos se representan en términos de RDF [7]. Por ejemplo, la construcción de un nodo de acción completo que representa una completación puede usar la siguiente plantilla de JavaScript:

```javascript
`PREFIX : <${actionSchemaIRI}>
<${action}>
  :actions <${action}> ;
  :concept <${conceptIRI}> ;
  :name "${name}" ;
  :input ${input} ;
  :output ${output} ;
  :flow ${flow} . `
```

Esto está formateado como Turtle (1.1) [4], donde los parámetros de plantilla ${} insertan programáticamente los enlaces correspondientes en el código como name para el nombre de la acción e input para una representación en cadena de todos los argumentos de entrada (usando sintaxis de nodo en blanco para anidamiento).

En Turtle, las tripletas que terminan con un punto . representan una arista (propiedad) entre dos nodos (un sujeto y un objeto), mientras que el punto y coma ; es una abreviatura para describir múltiples propiedades del mismo sujeto. Esto dice que cada instancia de una acción está asociada con un concepto, su nombre, y más datos en el grafo sobre sus entradas y salidas, con el parámetro :flow proporcionando procedencia en tiempo de ejecución como se describe en la Sección 6.3.

## A.2 Estado e Información

Cada concepto está asociado con su propio grafo nombrado, un identificador único para una agrupación lógica de datos, que puede tanto versionarse como compartirse para describir una instancia particular para una aplicación dada. Cada aplicación y su historial completo de acciones se representan entonces como otro grafo nombrado, que también puede versionarse y desplegarse en staging: al referenciar `<http://example.com/App/dev>` en oposición a `<http://example.com/App/stage>`, por ejemplo, un entorno de ejecución completo puede separarse limpiamente a nivel de almacenamiento.

El estado del sistema puede almacenarse en cualquier medio basado en grafos, lo cual incluye bases de datos relacionales/SQL tradicionales y almacenes de documentos además de bases de datos de grafos dedicadas, cada una con sus propias características de rendimiento. Para nuestra implementación, elegimos la biblioteca de bajo nivel N3.js [33] para un almacén de grafos en memoria compatible con RDF, y el motor de consultas SPARQL Comunica [32] para realizar consultas.

## A.3 Agentes Computacionales

Tanto los conceptos como las sincronizaciones están representados uniformemente en nuestra implementación por agentes computacionales (similares a los actores [18], pero más simples en el sentido de que no pueden generar otros agentes ni pasar mensajes entre sí).

### A.3.1 Agentes de Concepto

Un concepto se implementa mediante un almacenamiento físico de datos tipo grafo, y un agente computacional responsable de implementar su comportamiento, que se describe mediante una consulta SPARQL con esta plantilla:

```sparql
`PREFIX : <${actionSchemaIRI}>
CONSTRUCT {
  ?_action :input ${input}
}
FROM <${actionGraphIRI}>
WHERE {
  ?_action
    :actions ?_action ;
    :concept <${conceptIRI}> ;
    :name "${name}" ;
    :input ${input} .
  FILTER NOT EXISTS { ?_action :output [] }
}`
```

La palabra clave CONSTRUCT especifica que la consulta debe devolver el grafo especificado, que en este caso incluye cualquier forma de nodos arbitrariamente anidada descrita por el parámetro de plantilla ${input}, y que también está completamente especificada en la firma de acción del concepto asociado. Esta consulta dice simplemente encontrar todas las acciones que aún no tienen una salida y capturar todas las entradas para procesamiento.

El comportamiento de un agente de concepto involucra así estos pasos:

1. Consultar el grafo de acciones (como arriba) para acciones pendientes asociadas con el concepto;
2. Realizar cada acción y calcular los cambios de estado a insertar en el grafo de estado del concepto;
3. Insertar el registro de completación con la salida en el grafo de acciones.

El comportamiento de un agente de concepto incluso podría pensarse como una especie de sincronización inversa que va de invocación a completación, con ACTION() representando la función computacional arbitraria del agente:

```
when { Concept/action [ :input ?input ] }
where { bind ( ACTION(?input) as ?output) }
then { Concept/action [ :input ?input ]
       => [ :output ?output ] }
```

### A.3.2 Agentes de Sincronización

Los agentes de sincronización funcionan de manera similar: miran las completaciones de acciones pendientes que aún no han sido sincronizadas según la especificación, e insertan invocaciones con las entradas apropiadamente enlazadas. Su comportamiento puede caracterizarse completamente por una consulta de actualización transaccional de la forma:

```sparql
`...prefixes...
INSERT {
  ?_then_1
    :actions ?_then_1 ;
    ...properties... ;
    :flow ?_flow .
  ...thens...
  ?_when_1 :${syncName} ?_then_1 .
  ...synced...
}
WHERE {
  ...wheres...
  ?_when_1
    :actions ?_when_1 ;
    ...properties... ;
    :flow ?_flow .
  ...whens...
  FILTER NOT EXISTS { ?_when_1 :${syncName} [] }
  ...filters...
}`
```

Los puntos suspensivos ...thens... indican repeticiones omitidas de (por ejemplo) otras posibles acciones especificadas en la cláusula then. El token compartido ?_flow y FILTER NOT EXISTS para la arista de sincronización representan las implementaciones para estas ideas descritas en las Secciones 6.3 y 6.6.

---

# B Ejemplos de Especificación de Conceptos

Cada especificación de concepto fue generada usando un prompt de sistema que explicaba el patrón general y los detalles del lenguaje de especificación. La especificación del concepto User a continuación fue dada como ejemplo.

## B.1 User: especificación de ejemplo usada en el prompt

```
concept User [U]
purpose
  to associate identifying information with users

state
  users: set U
  name: U -> string
  email: U -> string

actions
  register [
    user: U ;
    name: string ;
    email: string ] => [ user: U ]
      associate user with users
      associate name and email unique + valid
      return the user reference
  register [
    user: U ;
    name: string ;
    email: string ] => [ error: string ]
      if either name/email is invalid or !unique
      return the error description
  update [ user: U ; name: string ] => [ user: U ]
      if name is unique, update user's name
      return the user reference
  update [ user: U ; name: string ]
    => [ error: string ]
      if name is not-unique, describe error
      return the error description
  update [ user: U ; email: string ]
    => [ user: U ]
      if email is unique + valid, update id's email
      return the user reference
  update [ user: U ; email: string ]
    => [ error: string ]
      if email is not-unique or invalid
      return the error description

operational principle
  after register [] => [ user: x ]
  and update [ name: "xavier" ] => [ user: x ]
  for any ?u such that ?u.name = "xavier", ?u = x
```

## B.2 Profile: un concepto generado

El prompt para el concepto Profile fue:

> Create a concept for Profile, where the purpose is to associate descriptive information with an individual. A profile consists of a bio and an image (can be a string storing a URL).

lo cual generó la siguiente especificación:

```
concept Profile [P, U]
purpose
  to associate descriptive information with users

state
  profiles: set P
  profile: U -> P
  bio: P -> string
  image: P -> string

actions
  register [ profile: P ; user: U ]
    => [ profile: P ]
      add profile to profiles
      associate user with profile
      add a default blank bio and image to profile
      return profile
  update [ profile: P ; bio: string ]
    => [ profile: P ]
      update profile with bio
      return profile
  update [ profile: P ; image: string ]
    => [ profile: P ]
      if image is valid (URL, base64, etc.)
      update profile with image
      return profile
  update [ profile: P ; image: string ]
    => [ error: string ]
      if image is invalid, describe error
      return error

operational principle
  after register [ profile: p ; user: u ]
    => [ profile: p ]
  and update [ profile: p ; bio: "Hello world" ]
    => [ profile: p ]
  and update [ profile: p ; image: "pic.jpg" ]
    => [ profile: p ]
  the profile p contains both the updated bio
    "Hello world" and original image "pic.jpg"
```

---

# C Generación de Sincronizaciones

La estructura general de un prompt de sincronización incluyó (1) un prompt de sistema explicando las ideas clave (una versión anterior de la Sección 5), (2) el conjunto de conceptos relevantes solo en su forma de especificación (sin código), y (3) un prompt de usuario describiendo el comportamiento deseado. El siguiente ejemplo muestra cómo se añadieron sincronizaciones para acomodar nuevos conceptos.

Después de generar el concepto Article, se emitió este prompt (junto con documentación de RealWorld copiada y pegada para los formatos de endpoints, para soportar la sincronización de respuesta ad hoc):

> Given the RealWorld specification, create a set of syncs for basic article management. You may propose a Tag concept and Favorite concept to help.

El LLM respondió con las especificaciones de los conceptos Tag y Favorite, que podrían luego tener implementaciones generadas. Estas especificaciones de conceptos no presentaron problemas y fueron generadas en un solo intento, y las implementaciones generadas fueron suficientes para los propósitos de sincronización con Article. Además, el siguiente es un extracto de las sincronizaciones generadas para la creación de artículos, junto con algunas demostraciones de manejo de errores, autenticación y asociación de etiquetas.

```
sync CreateArticle
when {
  Web/request: [
    method: "create_article" ;
    title: ?title ;
    description: ?description ;
    body: ?body ;
    token: ?token ]
  => [ request: ?request ] }
then {
  JWT/verify: [
    token: ?token ] }

sync HandleCreateArticleAuth
when {
  Web/request: [
    method: "create_article" ]
  => [ request: ?request ]
  JWT/verify: []
  => [ error: ?error ] }
then {
  Web/respond: [
    request: ?request ;
    error: ?error ;
    code: 401 ] }

sync PerformCreateArticle
when {
  Web/request: [
    method: "create_article" ;
    title: ?title ;
    description: ?description ;
    body: ?body ]
  => []
  JWT/verify: []
  => [ user: ?user ] }
where {
  BIND ( UUID() as ?article ) }
then {
  Article/create: [
    article: ?article ;
    title: ?title ;
    description: ?description ;
    body: ?body ;
    author: ?user ] }

sync HandleCreateArticleError
when {
  Web/request: [
    method: "create_article" ]
  => [ request: ?request ]
  Article/create: []
  => [ error: ?error ] }
then {
  Web/respond: [
    request: ?request ;
    error: ?error ;
    code: 422 ] }

sync CreateArticleFormat
when {
  Web/request: [
    method: "create_article" ]
  => [ request: ?request ]
  Article/create: []
  => [ article: ?article ]
  JWT/verify: []
  => [ user: ?currentUser ] }
then {
  Web/format: [
    type: "article_auth" ;
    article: ?article ;
    currentUser: ?currentUser ;
    request: ?request ] }

sync AddTagsToArticle
when {
  Web/request: [
    method: "create_article" ;
    tagList: ?tag ]
  => []
  Article/create: []
  => [ slug: ?slug ] }
then {
  Tag/add: [ target: ?slug ; tag: ?tag ] }
```

## C.1 Formateo de Respuestas

La acción Web/format llamada por las sincronizaciones anteriores factoriza los detalles de formateo específicos de la aplicación. En RealWorld, las respuestas web están altamente entrelazadas, involucrando información de múltiples conceptos. El siguiente ejemplo de una respuesta de artículo formateada muestra cómo el lenguaje maneja esta complejidad, aprovechando los built-ins de SPARQL como las uniones de grafo OPTIONAL para incluir condicionalmente información de otros conceptos.

Como se explica en la Sección 6.5, la cláusula where es una consulta declarativa (similar a un SPARQL SELECT) cuyo resultado es un conjunto de "marcos" (cada uno comprendiendo un conjunto de enlaces de variables a valores). Esto significa que un artículo con múltiples etiquetas resultaría en un marco separado para cada etiqueta. Para agregar estos por artículo, invocando la cláusula then una vez por cada artículo y los valores asociados para otras variables, usamos una variable especial ?_eachthen. Este mecanismo funciona idénticamente al GROUP BY de SPARQL para los propósitos de especificar valores sobre los cuales agregar (por ejemplo, permitiendo agrupar por claves compuestas), pero elude la restricción de que las selecciones deben limitarse a agregados y constantes.

```
sync FormatArticle
when {
  Web/format: [
    type: "article" ;
    article: ?article ;
    request: ?request ]
  => [] }
where {
  Article: {
    ?article title: ?title ;
             description: ?description ;
             body: ?body ;
             slug: ?slug ;
             createdAt: ?createdAt ;
             updatedAt: ?updatedAt ;
             author: ?author }
  User: { ?author name: ?authorName }
  Profile: {
    ?author profile: ?profile .
    ?profile bio: ?authorBio ;
             image: ?authorImage }
  # Get tags for this article if they exist
  OPTIONAL {
    Tag: { ?article tag: ?tag } }
  # Get favorites count if it exists
  OPTIONAL {
    Favorite: { ?article count: ?count } }
  # Aggregate all results by unique article ID
  BIND ( ?article AS ?_eachthen ) }
then {
  Web/respond: [
    request: ?request ;
    body: [
      article: [
        slug: ?slug ;
        title: ?title ;
        description: ?description ;
        body: ?body ;
        tagList: ?tag ;
        createdAt: ?createdAt ;
        updatedAt: ?updatedAt ;
        favorited: false ;
        favoritesCount: ?count ;
        author: [
          username: ?authorName ;
          bio: ?authorBio ;
          image: ?authorImage ;
          following: false ] ] ] ] }
```

Una complicación final: si el artículo no tiene etiqueta, el campo tagList no aparecería en el objeto de respuesta en absoluto, pero la API de RealWorld requeriría un campo con una lista vacía. Para arreglar esto, podemos enlazar el campo a una variable ?tagList con:

```
BIND ( COALESCE( ?tag , rdf:nil ) AS ?tagList )
```

---

Recibido 2025-04-25; aceptado 2025-08-11