Error:


Failed to collect dependencies at net.sf.jasperreports:jasperreports:jar:6.11.0 -> com.lowagie:itext:jar:2.1.7.js7: Failed to read artifact descriptor for com.lowagie:itext:jar:2.1.7.js7

Solución:

Agregar una exclusión en la dependencia jasperreports tal como se muestra a continuación:

<exclusion>
     <groupId>com.lowagie</groupId>
     <artifactId>itext</artifactId>
</exclusion>

Y adicionar la siguiente dependencia al mismo pom.xml donde agregaste la exclusión anterior:

<dependency>
     <groupId>com.lowagie</groupId>
     <artifactId>itext</artifactId>
     <version>2.1.7</version>
</dependency>