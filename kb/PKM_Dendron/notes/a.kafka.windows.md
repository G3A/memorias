---
id: 4xcck58xjdzxe2569y4m8vx
title: Windows
desc: ''
updated: 1731078686711
created: 1731020434532
---

## ¿Cómo instalar Apache Kafka en Windows?

Los pasos son los siguientes:

+ Descargar los binarios de Apache Kafka desde la web oficial. En el momento de esta artículo la última versión estable es la 3.1.0.

+ Descomprimir el archivo.

+ Importante: Mover la carpeta descomprimida a la raíz de la unidad o cercano, evitar caminos largos hasta la carpeta de kafka.

+ En la carpeta \config están los archivos de configuración más importantes el zookeeper.properties y server.properties.

+ Cree una carpeta en algún lugar cercano a la raíz del sistema de archivos, por ejemplo: C:/kafka

+ Abra ambos archivos y settea en las propiedades correspondientes la carpeta creada en el punto anterior:

En el server.properties:
# A comma separated list of directories under which to store log files
log.dirs=C:/kafka/kafka-logs

En el zookeeper.properties:
# the directory where the snapshot is stored.
dataDir=C:/kafka/zookeeper

## Iniciar Kafka en windows

bin\windows> .\zookeeper-server-start.bat ..\..\config\zookeeper.properties
bin\windows> .\kafka-server-start.bat ..\..\config\server.properties