package ec.grupoa.core.springcafeteria.config;

import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {
    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(EmpleadoRepository empleadoRepository, PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (empleadoRepository.count() == 0) {
            Empleado admin = new Empleado();
            admin.setNombre("Administrador");
            admin.setUsername("admin");
            admin.setEmail("admin@cafeteria.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRol("ADMIN");
            admin.setFechaIngreso(LocalDate.now());
            admin.setEstado(true);

            empleadoRepository.save(admin);
            System.out.println("Usuario 'admin' creado exitosamente con contraseña 'admin123'");
        }
    }
}
