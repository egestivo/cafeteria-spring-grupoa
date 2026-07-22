package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.dto.auth.LoginRequest;
import ec.grupoa.core.springcafeteria.dto.auth.LoginResponse;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import ec.grupoa.core.springcafeteria.service.AuthService;
import ec.grupoa.core.springcafeteria.web.advice.NotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(EmpleadoRepository empleadoRepository, PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Empleado empleado = empleadoRepository.findEmpleadoByUsername(request.getUsername())
                .orElseThrow(() -> new NotFoundException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.getPassword(), empleado.getPassword())) {
            throw new NotFoundException("Credenciales inválidas");
        }

        if (empleado.getEstado() == null || !empleado.getEstado()) {
            throw new NotFoundException("El empleado está inactivo");
        }

        String token = UUID.randomUUID().toString();

        return new LoginResponse(
                token,
                empleado.getId(),
                empleado.getNombre(),
                empleado.getUsername(),
                empleado.getRol(),
                empleado.getEstado()
        );
    }
}
