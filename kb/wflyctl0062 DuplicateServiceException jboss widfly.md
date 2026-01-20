Error:

Caused by: org.jboss.msc.service.DuplicateServiceException: Service jboss.undertow.deployment.default-server.default-host./.session is already registered

Solución: 

La solución fué especificar un Context-Root único y diferente al caracter /