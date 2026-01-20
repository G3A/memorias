$destino = "D:\ruta\archivo.txt"

# Limpia el archivo destino si existe
if (Test-Path $destino) { Remove-Item $destino }

$extensionesValidas = @(".java", ".xml", ".properties", ".md", ".json", ".fs", ".fsi")

# Lista negra - archivos que quieres excluir
$listaNegra = @(
    "package-info.java",
    "module-info.java",
    "compiler.xml",
    "encodings.xml",
    "jarRepositories.xml",
	"jpa-buddy.xml",
	"misc.xml",
	"uiDesigner.xml",
	"vcs.xml",
	"workspace.xml",
	"maven-wrapper.properties"
    # Puedes agregar más archivos a excluir aquí
)

Get-ChildItem -Path "D:\ruta\repo\src\FsRopExample" -Recurse | 
    Where-Object { 
        $extensionesValidas -contains $_.Extension -and 
        $listaNegra -notcontains $_.Name 
    } | 
    ForEach-Object {
        $extension = $_.Extension.TrimStart('.')
        $nombreArchivo = $_.Name
        
        # Obtener todo el contenido del archivo
        $contenido = Get-Content $_.FullName -Encoding utf8 -Raw
        
        # Eliminar espacios en blanco y líneas en blanco
        $contenidoComprimido = $contenido -replace '[\r\n\s]+', ' ' -replace '^\s+|\s+$', ''
        
        # Usar comillas simples para evitar interpretación de backticks
        '## ' + $nombreArchivo | Out-File -FilePath $destino -Encoding utf8 -Append
        "`n" | Out-File -FilePath $destino -Encoding utf8 -Append
        
        # Los backticks escapados con comillas simples
        '```' + $extension | Out-File -FilePath $destino -Encoding utf8 -Append
        "   $contenidoComprimido" | Out-File -FilePath $destino -Encoding utf8 -Append
        '```' | Out-File -FilePath $destino -Encoding utf8 -Append
        "`n" | Out-File -FilePath $destino -Encoding utf8 -Append
    }