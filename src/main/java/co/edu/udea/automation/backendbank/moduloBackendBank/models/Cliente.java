package co.edu.udea.automation.backendbank.moduloBackendBank.models;

import java.util.UUID;

public record Cliente(
        String nombreComercial,
        String razonSocial,
        String nitDocumento,
        String email,
        String usuario,
        String contrasena,
        String telefono) {

    public static Cliente aleatorio() {
        String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        return new Cliente(
                "Tienda " + sufijo,
                "Tienda " + sufijo + " S.A.S.",
                "9" + sufijo,
                "cliente" + sufijo + "@prueba.com",
                "usuario" + sufijo,
                "Clave1234",
                "3001234567");
    }

    public String comoJson() {
        return """
                {
                  "nombreComercial": "%s",
                  "razonSocial": "%s",
                  "nitDocumento": "%s",
                  "email": "%s",
                  "usuario": "%s",
                  "contrasena": "%s",
                  "telefono": "%s"
                }
                """.formatted(nombreComercial, razonSocial, nitDocumento, email, usuario, contrasena, telefono);
    }
}