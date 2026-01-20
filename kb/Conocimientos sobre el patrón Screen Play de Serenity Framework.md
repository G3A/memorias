En el contexto de Serenity Framework se tiene:

1. Abilities (Habilidades):
En Serenity, las abilities son clases que encapsulan acciones específicas que un actor puede realizar. Representan capacidades discretas y reutilizables, como "Iniciar sesión" o "Buscar un producto".

2. Interactions (Interacciones):
Son clases que representan una serie de pasos que un actor realiza para lograr un objetivo específico. Las interacciones usan abilities y pueden componerse de múltiples tareas.

3. Models (Modelos):
En Serenity, los models son clases que representan objetos del dominio o datos utilizados en las pruebas. Por ejemplo, un modelo "Usuario" podría contener propiedades como nombre de usuario y contraseña.

4. Questions (Preguntas):
Son métodos que consultan el estado de la aplicación o interfaz de usuario para verificar resultados. Las questions no cambian el estado, solo lo observan y reportan.

5. Tasks (Tareas):
Las tasks son unidades de trabajo más grandes que las abilities, pero más pequeñas que las interactions. Representan acciones compuestas que un actor puede realizar, como "Agregar un artículo al carrito".

En el patrón Screenplay de Serenity, estos componentes trabajan juntos para crear pruebas legibles y mantenibles:

- Los Actors utilizan Abilities para realizar Tasks e Interactions.
- Las Interactions y Tasks pueden usar Models para representar datos.
- Los Actors pueden hacer Questions para verificar el estado resultante.

Esta estructura ayuda a crear pruebas más modulares y fáciles de entender, siguiendo los principios del Desarrollo Dirigido por Comportamiento (BDD).


Veamos un ejemplo:


Claro, aquí tienes un ejemplo en español con una habilidad personalizada. Imaginemos una aplicación de gestión de tareas para un equipo de desarrollo de software. Crearemos una habilidad llamada "ProgramarEnJava" que permitirá al actor realizar tareas relacionadas con la programación en Java.

1. Habilidad (Ability):

```java
public class ProgramarEnJava implements Ability {
    private IDE ide;

    private ProgramarEnJava(IDE ide) {
        this.ide = ide;
    }

    public static ProgramarEnJava conIDE(IDE ide) {
        return new ProgramarEnJava(ide);
    }

    public IDE getIDE() {
        return ide;
    }

    public static ProgramarEnJava como(Actor actor) {
        return actor.abilityTo(ProgramarEnJava.class);
    }
}
```

2. Interacción (Interaction):

```java
public class CrearClase implements Interaction {
    private String nombreClase;

    public CrearClase(String nombreClase) {
        this.nombreClase = nombreClase;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        IDE ide = ProgramarEnJava.como(actor).getIDE();
        ide.crearNuevaClase(nombreClase);
    }

    public static CrearClase llamada(String nombreClase) {
        return new CrearClase(nombreClase);
    }
}
```

3. Modelo (Model):

```java
public class TareaDesarrollo {
    private String descripcion;
    private int puntosDificultad;

    public TareaDesarrollo(String descripcion, int puntosDificultad) {
        this.descripcion = descripcion;
        this.puntosDificultad = puntosDificultad;
    }

    // Getters y setters
}
```

4. Pregunta (Question):

```java
public class CantidadDeLineasDeCodigo implements Question<Integer> {
    @Override
    public Integer answeredBy(Actor actor) {
        return ProgramarEnJava.como(actor).getIDE().contarLineasDeCodigo();
    }

    public static Question<Integer> valor() {
        return new CantidadDeLineasDeCodigo();
    }
}
```

5. Tarea (Task):

```java
public class ImplementarFuncionalidad implements Task {
    private TareaDesarrollo tarea;

    public ImplementarFuncionalidad(TareaDesarrollo tarea) {
        this.tarea = tarea;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
            CrearClase.llamada(tarea.getDescripcion() + "Implementacion"),
            EscribirCodigo.paraImplementar(tarea)
        );
    }

    public static ImplementarFuncionalidad deAcuerdoA(TareaDesarrollo tarea) {
        return new ImplementarFuncionalidad(tarea);
    }
}
```

Ahora, podemos combinar estos componentes en un escenario de prueba:

```java
@Test
public void desarrolladorPuedeImplementarNuevaFuncionalidad() {
    Actor carlos = Actor.named("Carlos")
                        .whoCan(ProgramarEnJava.conIDE(new EclipseIDE()));

    TareaDesarrollo nuevaFuncionalidad = new TareaDesarrollo("GestorDeTareas", 5);

    carlos.attemptsTo(
        ImplementarFuncionalidad.deAcuerdoA(nuevaFuncionalidad)
    );

    carlos.should(
        seeThat(CantidadDeLineasDeCodigo.valor(), greaterThan(50))
    );
}
```

En este ejemplo:

1. Creamos una Habilidad personalizada (ProgramarEnJava) que permite al actor interactuar con un IDE.
2. Definimos una Interacción (CrearClase) para crear una nueva clase en el IDE.
3. Usamos un Modelo (TareaDesarrollo) para representar una tarea de desarrollo.
4. Creamos una Pregunta (CantidadDeLineasDeCodigo) para verificar la cantidad de líneas de código escritas.
5. Definimos una Tarea (ImplementarFuncionalidad) que implementa una nueva funcionalidad.

En el escenario de prueba, combinamos todos estos elementos para crear una prueba legible y mantenible que verifica si un desarrollador puede implementar una nueva funcionalidad y escribir una cantidad significativa de código.

Este ejemplo demuestra cómo se puede crear una habilidad personalizada en español y cómo se integra con los otros componentes del patrón Screenplay en Serenity.