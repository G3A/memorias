# Cómo cambiar la extensión de todos los archivos que tenga una carpeta de forma recursiva

## Ubicarse en la carpeta en cuestión

cd ruta

## Verificar que los cambios se van a hacer correctamente pero sin ser efectuados

Get-ChildItem -Recurse -Filter *.txt -File | Rename-Item -NewName { $_.Name -replace '.txt','.sql' } -WhatIf

## Efectuar los cambios

Get-ChildItem -Recurse -Filter *.txt -File | Rename-Item -NewName { $_.Name -replace '.txt','.sql' }