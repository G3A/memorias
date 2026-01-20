Error:

wflyprt0023 the connection timed out 

Solución:

Poner un valor mayor a  5000ms (5  segundos) en la propiedad --timeout como parte del comando jobss-cli.sh.

Ejemplo: 30000ms (30 segundos)


./jobss-cli.sh  --timeout=3000