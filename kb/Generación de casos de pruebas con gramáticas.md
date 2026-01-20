
#Diagramador de gramaticas libres de contexto con notación  EBNF
https://github.com/GuntherRademacher/rr


#Una lista curada de impresionantes recursos de ejecución simbólica que incluyen trabajos de investigación esenciales, conferencias, videos y herramientas.
https://github.com/ksluckow/awesome-symbolic-execution/blob/master/README.md


#Repositorio de GramTest
https://github.com/codelion/gramtest

#¿Cómo funciona la generación de casos de prueba basados en la gramática?
https://www.veracode.com/blog/managing-appsec/how-does-grammar-based-test-case-generation-work

#Consejos prácticos para implementar la generación de casos de prueba basados en la gramática
https://www.veracode.com/blog/secure-development/practical-tips-implementing-grammar-based-test-case-generation

#Fuzzing continuo de proyectos Java con GramTest
https://lambdasec.github.io/Fuzzing-Java-Libraries-with-GramTest/

#Otras alternativas para generación de casos
https://github.com/synesthesiam/jsgf-gen

#¿Herramientas para generar una gramática usando ejemplos?
https://stackoverflow.com/questions/5475408/tools-to-generating-a-grammar-using-examples
https://www.nltk.org/
https://www.nltk.org/howto/generate.html
https://www.nltk.org/book/

Una herramienta que hace esto es NLTK. Lo recomiendo encarecidamente, y el libro de O'Reilly que lo cubre está disponible gratis en línea. Existen herramientas para analizar, aprender gramáticas, etc... El único inconveniente es que es principalmente una herramienta de investigación en lugar de una herramienta de producción, por lo que el énfasis no está en el rendimiento.

NLTK es capaz de construir gramática a partir de muestras de entrenamiento etiquetadas, que es exactamente lo que está pidiendo. Echa un vistazo a los grandes documentos y al libro. (Mi última experiencia con él también lo hizo trabajar en la JVM a través de Jython sin ningún problema).

# Lenguaje generado por una gramática
https://www.youtube.com/watch?v=phoEmFWKs7g

# Diferencias entre sintáxis y gramática
https://keydifferences.com/difference-between-syntax-and-grammar.html

Muchos piensan que la sintaxis y la gramática son una y la misma cosa, pero el hecho es que la sintaxis es solo una parte de la gramática. En contra, la gramática es todo el sistema de reglas que permite a las personas formar e interpretar palabras, cláusulas, frases y oraciones, en su idioma.

# Tipos de gramáticas
https://www.tutorialspoint.com/automata_theory/chomsky_classification_of_grammars.htm
Tipo de gramática	Gramática aceptada	Idioma aceptado	Autómata
Tipo 0	Gramática sin restricciones	Lenguaje enumerable recursivamente	Máquina de Turing
Tipo 1	Gramática sensible al contexto	Lenguaje sensible al contexto	Autómata acotado lineal
Tipo 2	Gramática libre de contexto	Lenguaje libre de contexto	Autómata Pushdown
Tipo 3	Gramática regular	Lenguaje regular	Autómata de estado finito

