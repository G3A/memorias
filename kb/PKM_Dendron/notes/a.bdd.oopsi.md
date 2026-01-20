---
id: vsyxlejahfhcfnh3aq05skz
title: Oopsi
desc: ''
updated: 1730986916460
created: 1730834504355
---
# OOPSI 

    OOPSI significa:
    - O: OUTCOME
    
    - O: OUTPUT

    - P: PROCESS

    - S: SCENARIO

    - I: INPUT
    
    ----------------------------------------------

    OOPSI obliga al Desarrollador, al QA y al Propietario del Producto/BA, a participar en la derivación de escenarios de BDD. OOPSI se asegura que el equipo analize y derivae escenarios que tienen el máximo impacto comercial. 

    OOPSI también ayuda al desarrollador a colaborar con el equipo y establecer el diagrama de flujo del proceso, para los escenarios BDD derivados, lo cual es bastante crucial para el proceso de desarrollo.

    OOPSI ayuda al QA a comprender los escenarios que necesita automatizar, la entrada requerida y la salida que debe verificarse.

    OOPSI ayuda al Product Owner/BA a conocer los diferentes escenarios que el equipo va a entregar en ese Sprint Ágil, cuáles son los escenarios que tendrían altos valores de negocio, las diversas entradas y salidas que se requieren para cada escenario.

Cuando más tarde aparezcan los errores, será más costosos poderlos arreglar.

![Costos](/assets/images/2024-11-05-14-26-19.png)

## Example OOPSI

Para comenzar con la técnica OOPSI, normalmente el analista de negocios o el propietario
del producto explicaría la historia de usuario y cuál debería ser el resultado del negocio.

El equipo tiene la oportunidad de discutir los valores del negocio, reducir los resultados y pueden dar sus propios resultados. Aportar, cuestionar cada resultado y de ser posible, mejorarlos. Incluso pueden proponer otros resultados para esa historia de usuario en los que la empresa podría no haber pensado.





### Description

As a user, I want to able to register as an alumni or a student successfully in my college portal.

### Business Outcomes

AC1: User should be able to register successfully when all mandatory fields; first name, last name, dat of birth, user type and current ear (for students) and year of passing (for Alumni) or successfully passed.

AC2: Error message should be shown if any of the mandatory fields are not completed.

AC3: Error shoud be shown if the user is already in de database.

### Outputs

Una vez que se definen los resultados, el equipo analiza los outputs requeridos para lograr cada resultado. Los outputs podrían ser cualquier cosa que sale de la aplicación o se muestra al usuario, incluido cualquier cosa que el evaluador necesite verificar, por ejemplo, valores en una base de datos.

Típicamente, el evaluador debe impulsar esta discusión, ya que está involucrado principalmente en probar el output mientras discute, asegúrese de que se tome cada output y analice qué outputs se requieren para lograr esos outcomes

### Process

Una vez se haya finalizado de definir los outputs, el equipo puede discutir el proceso que necesitan para lograr esos outputs. Esto es impulsado principalmente por el desarrollador, ya que conocerían los detalles de implementación. 

Este podría ser un proceso existente pero podría requerir modificaciones para implementar el output esperado o un proceso completamente nuevo.

Al definir este proceso, el desarrollador tiene muy claro la implementación desde el principio, ahorrando varias horas y cualquier ambiguedad cuando se trata de desarrollar el código.

![](/assets/images/2024-11-05-17-20-28.png)

### SCENARIOS

Una vez que se define el proceso, el equipo puede discutir diferentes escenarios, resultados ya definidos, salidas y diagramas de flujo del proceso que se utilizan como base. Entrada para definir los escenarios,
todo el equipo participa en esto y el analista de negocios, el propietario del producto, recopila los escenarios a medida que están más cerca del negocio y comprendan el impacto de cada escenario.

![](/assets/images/2024-11-05-17-26-41.png)

La clave para derivar escenarios es empoderar al equipo para que los proponga. Con tantos excenarios como sea posible y no restringir ni ignorar ningún escenario, dado que cuanto más se involucre al equipo, mejor será su comprensión de la historia de usuario. 

Una vez que se deriven los escenarios, el equipo dirigido por el analista de negocios o el propietario del producto puede aplicar MOSCOW para priorizar. Para ellos, este sería un proceso mucho más eficiente ya que se descuten todos los escenarios posibles y se priorizan aquellos que tendrían un impácto máximo en el negocio.


### INPUTS

Finalmente, el equipo analiza los inputs necesarios para cada escenario.
Los inputs podrían ser cualquier cosa que se requiera implementar o pruebe cada excenario, podría ser el nombre y el valor del elemento de la interfáz de usuario, o, si es una API, los detalles de cualquier API determinada, esto lo controla principalmente el tester ya que requiere toda esta información para implementar con éxito el escenario, por lo que al final de OOPSI, el equipo conocería los escenarios que proporcionarían máximo valores comerciales.



![](/assets/images/2024-11-05-17-38-11.png)


El output para cada escenario, el diagrama de flujo del proceso para ese output e input requerido para cada escenario.

El desarrollador sabe qué escenarios necesita implementar

- Valores de entrada

- Valores de salida

- Diagrama de flujo del proceso

El tester sabe qué escenarios necesita probar para cada escenario

- Valores de salida

- Valores de entrada

El analista de negocios o el propietario del producto sabe qué escenarios se entregarán como parte de la historia del usuario y estarán seguros de que la historia de usuario se comprenda bien por el equipo y que todos los posibles escenarios esperados por la empresa se abordarán cuando el equipo entregue la historia de usuario.

El gerente del proyecto o e scrum mater. Dado que la historia del usuario ahora está dividida en pequeños escenarios, el gerente del proyecto o el scrum master tendrán un control mucho mejor del seguimiento. Lo único que necesitan discutir en el stand up son los escenarios que se implementan, de modo que, por ejemplo, si una historia de usuario tiene 10 escenarios y el equipo ha completado solo uno después de tres días en un sprint de dos semanas, entonces el scrum master puede tener una visión más apmplia. Discusión significativa para ver si el equipo requiere ayuda adicional. Esto es mucho más efectivo que esperar hasta el final del sprint y descubrir que la historia de usuario no se completa.

Típicamente cuando no se sigue algo como  OOPSI, los equipos generalmente comienzan con inputs, cuando ese es el caso, el proceso se parece más a ISPOO, que es muy necesario evitar

![](/assets/images/2024-11-05-18-10-05.png)