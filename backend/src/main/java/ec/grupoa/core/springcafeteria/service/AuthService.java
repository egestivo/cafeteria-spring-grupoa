package ec.grupoa.core.springcafeteria.service;

import ec.grupoa.core.springcafeteria.dto.auth.LoginRequest;
import ec.grupoa.core.springcafeteria.dto.auth.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
