
# Comandos para evaluar las amenazas en el código fuente



# Comandos para evaluar las amenazas en el código fuente


## Crear un archivo de configuración

namespace: myapp
output:
  file_path: /my-dir/Fluid-Attacks-Results.csv
  format: CSV 
working_dir: /my-dir/
language: EN
tracing_opt_out: True
sast:
  include:
    - .
  exclude:
    - glob(**/node_modules/**)
    - glob(**/test/**)
    - glob(target/**)
    - glob(web/.angular/**)
    - glob(web/dist/**)
    - glob(web/node/**)
    - glob(certificados/**)
    - glob(.mvn/**)
    - glob(**/Dockerfile)
    - glob(Dockerfile)

## Pegar el archivo anteriormente creado en la ruta /dir/to/scan

crear un archivo llamado config.yaml

## Ejecutar el análisis

docker run --rm -v /dir/to/scan:/my-dir fluidattacks/sast:latest sast scan /my-dir/config.yaml


## El reporte final será encontrado en la ruta /my-dir/ Fluid-Attacks-Results.csv
