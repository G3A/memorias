# Poner un index al principio del nombre de cada archivo .sql desde el index 50

Si los archivos ya tienen la extensión .sql y lo que necesitas es agregar un índice al principio del nombre de cada archivo, debes modificar el script de PowerShell para que no intente cambiar la extensión sino que simplemente añada el índice al inicio del nombre del archivo. Aquí te dejo el script modificado:

$index = 50
Get-ChildItem -Recurse -Filter *.sql -File | ForEach-Object {
    $newName = "{0:D2}_{1}" -f $index, $_.Name
    Rename-Item $_.FullName -NewName $newName
    $index++
}

Explicación del script:

    $index = 50: Estableces el índice inicial en 50.

    Get-ChildItem -Recurse -Filter *.sql -File: Encuentras todos los archivos .sql en la carpeta y subcarpetas.

    ForEach-Object: Para cada archivo encontrado, ejecutas las siguientes acciones dentro del bloque de script.

    $newName = "{0:D2}_{1}" -f $index, $_.Name: Formateas el nuevo nombre del archivo utilizando el índice actual y el nombre original del archivo. {0:D2} asegura que el índice tenga al menos dos dígitos, rellenando con ceros si es necesario.

    Rename-Item $_.FullName -NewName $newName: Renombras el archivo utilizando su ruta completa y el nuevo nombre que has generado.

    $index++: Incrementas el índice para el siguiente archivo.

Como siempre, es una buena práctica hacer una copia de seguridad de tus archivos antes de realizar operaciones masivas. Además, puedes simular la operación con -WhatIf para verificar que el script hará lo que esperas:

$index = 50
Get-ChildItem -Recurse -Filter *.sql -File | ForEach-Object {
    $newName = "{0:D2}_{1}" -f $index, $_.Name
    Rename-Item $_.FullName -NewName $newName -WhatIf
    $index++
}

Elimina la opción -WhatIf cuando estés seguro de que el script hace exactamente lo que necesitas y estés listo para aplicar los cambios.

## Comprobar que los cambios sean correctos antes de efectuarlos.

$index = 50
Get-ChildItem -Recurse -Filter *.sql -File | ForEach-Object {
    $newName = "{0:D2}_{1}" -f $index, $_.Name
    Rename-Item $_.FullName -NewName $newName -WhatIf
    $index++
}

## Efectuar el cambio

$index = 50
Get-ChildItem -Recurse -Filter *.sql -File | ForEach-Object {
    $newName = "{0:D2}_{1}" -f $index, $_.Name
    Rename-Item $_.FullName -NewName $newName 
    $index++
}