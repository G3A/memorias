@paulovictor9439
hace 1 mes
Derek, ¿cómo manejarías las reglas de negocio que están estrechamente acopladas a la interfaz de usuario? Me temo que estoy poniendo demasiado trabajo en mi frontend, lidiando con reglas de negocio en el frontend, lo cual es una mala señal.
1
CodeOpinion
Respondedor

CodeOpinion
·

1 respuesta
@CodeOpinion
@CodeOpinion
hace 1 mes
La interfaz de usuario basada en tareas guía al cliente, a menudo con hipermedia para controlar la interfaz de usuario. https://www.youtube.com/watch?v=OcWa0WJBF2U

__________________________________________________________________________________________________________________________________________________________________________________

gRPC es pensado para sistemas o servicios distribuidos (es muy buena), pero como dice Manuel, eso depende de cada caso

La comunicación entre micros depende de los requerimientos como tal. Hay una serie de consideraciones al ser sincronos, como la implementación de resiliencia. Si es asincrono hay otras consideraciones

De la pregunta que hicieron de hacer joins entre bbdd de micros diferentes, sería una violación al principio de diseño de los micros "Shared Nothing". Además se agrega un alto acoplamiento innecesario

Para hacer querys de datos que existan en varios micros, puedes utilizar patrones como API Composition o CQRS (depende)

es bueno usar mqtt para comunicar módulos?

el backend for frontend sería un microservicio que se encarga de llamar todos los microservicios necesarios para "moler" la información y que el frontend pinte o use esa información. podrías explicar