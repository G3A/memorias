package com.example.acceptance.infrastructure;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Contenedor Mailhog para capturar emails en tests.
 * Mailhog expone una API HTTP para verificar emails recibidos.
 */
public class MailhogContainer extends GenericContainer<MailhogContainer> {

    private static final int SMTP_PORT = 1025;
    private static final int HTTP_PORT = 8025;

    public MailhogContainer() {
        super(DockerImageName.parse("mailhog/mailhog:v1.0.1"));
        withExposedPorts(SMTP_PORT, HTTP_PORT);
    }

    public String getSmtpHost() {
        return getHost();
    }

    public int getSmtpPort() {
        return getMappedPort(SMTP_PORT);
    }

    public String getHttpEndpoint() {
        return String.format("http://%s:%d", getHost(), getMappedPort(HTTP_PORT));
    }
}
