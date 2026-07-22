package ec.grupoa.core.springcafeteria.config;

import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(EmpleadoRepository empleadoRepository, PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            for (Empleado empleado : empleadoRepository.findAll()) {
                String password = empleado.getPassword();
                // Si la contraseña no empieza con $2a$ (formato BCrypt), la codificamos
                if (password != null && !password.startsWith("$2a$") && !password.startsWith("$2b$") && !password.startsWith("$2y$")) {
                    empleado.setPassword(passwordEncoder.encode(password));
                    empleadoRepository.save(empleado);
                    System.out.println("Contraseña de " + empleado.getUsername() + " migrada a BCrypt");
                }
            }
        } catch (Exception e) {
            System.out.println("Migración de contraseñas saltada o completada: " + e.getMessage());
        }
    }
}
