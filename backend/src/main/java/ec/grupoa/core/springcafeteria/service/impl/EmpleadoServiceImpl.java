package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.dto.EmpleadoCreateRequest;
import ec.grupoa.core.springcafeteria.dto.EmpleadoResponse;
import ec.grupoa.core.springcafeteria.dto.EmpleadoUpdateRequest;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import ec.grupoa.core.springcafeteria.service.EmpleadoService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmpleadoServiceImpl implements EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public EmpleadoServiceImpl(EmpleadoRepository empleadoRepository, PasswordEncoder passwordEncoder){
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public EmpleadoResponse crear(EmpleadoCreateRequest request){
        if(empleadoRepository.existsEmpleadoByUsername(request.getUsername())){
            throw new RuntimeException("El username ya está registrado");
        }
        if(empleadoRepository.existsEmpleadoByEmail(request.getEmail())){
            throw new RuntimeException("El email ya está registrado");
        }

        Empleado empleado = new Empleado();
        empleado.setNombre(request.getNombre());
        empleado.setUsername(request.getUsername());
        empleado.setEmail(request.getEmail());
        empleado.setRol(request.getRol());
        empleado.setPassword(passwordEncoder.encode(request.getPassword()));
        empleado.setFechaIngreso(LocalDate.now());
        empleado.setEstado(true);

        Empleado saved = empleadoRepository.save(empleado);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmpleadoResponse buscarPorId(Long id){
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        return toResponse(empleado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResponse> listarTodos(){
        return empleadoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmpleadoResponse desactivar(Long id){
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        empleado.setEstado(false);
        return toResponse(empleadoRepository.save(empleado));
    }

    @Override
    @Transactional
    public EmpleadoResponse reactivar(Long id){
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        empleado.setEstado(true);
        return toResponse(empleadoRepository.save(empleado));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResponse> listarPorRol(String rol){
        return empleadoRepository.findByRolContainingIgnoreCase(rol)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        empleado.setEstado(false);
        empleadoRepository.save(empleado);
    }

    @Override
    @Transactional
    public EmpleadoResponse actualizar(Long id, EmpleadoUpdateRequest request) {
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        if (!empleado.getUsername().equals(request.getUsername()) &&
            empleadoRepository.existsEmpleadoByUsername(request.getUsername())) {
            throw new RuntimeException("El username ya está registrado por otro empleado");
        }
        if (!empleado.getEmail().equals(request.getEmail()) &&
            empleadoRepository.existsEmpleadoByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado por otro empleado");
        }

        empleado.setNombre(request.getNombre());
        empleado.setUsername(request.getUsername());
        empleado.setEmail(request.getEmail());
        empleado.setRol(request.getRol());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            empleado.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(empleadoRepository.save(empleado));
    }

    private EmpleadoResponse toResponse(Empleado empleado){
        EmpleadoResponse r = new EmpleadoResponse();
        r.setId(empleado.getId());
        r.setNombre(empleado.getNombre());
        r.setUsername(empleado.getUsername());
        r.setEmail(empleado.getEmail());
        r.setRol(empleado.getRol());
        r.setFechaIngreso(empleado.getFechaIngreso());
        r.setEstado(empleado.getEstado());
        return r;
    }
}
