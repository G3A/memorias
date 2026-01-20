Matar proceso en windows

1. netstat -aon | findstr :PORT_NUMBER

(Reemplace PORT_NUMBER con el número de puerto que desea, pero mantenga los dos puntos)

netstat -aon | findstr :8080

La última columna muestra el PID (identificador de proceso). Localice el PID del proceso que está utilizando el puerto que desea.

2. A continuación, ejecute el siguiente comando:

taskkill /PID PID /F

(Sin dos puntos esta vez)

taskkill /PID 15080 /F

Por último, puede verificar si la operación tuvo éxito o no volviendo a ejecutar el comando en el "Paso 1". Si tuvo éxito, no debería ver más resultados de búsqueda para ese número de puerto.