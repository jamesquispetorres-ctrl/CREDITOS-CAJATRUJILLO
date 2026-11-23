package pe.cajatrujillo.creditos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/** Punto de entrada del backend del Sistema de Gestión y Seguimiento de Solicitudes de Crédito. */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class) // la autenticación es propia (JWT + BD)
public class CreditosApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditosApplication.class, args);
    }
}
