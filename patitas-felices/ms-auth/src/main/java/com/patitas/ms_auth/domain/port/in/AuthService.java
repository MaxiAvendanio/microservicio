package com.patitas.ms_auth.domain.port.in;

import com.patitas.ms_auth.adapter.in.web.dto.AuthResponse;
import com.patitas.ms_auth.adapter.in.web.dto.LoginRequest;
import com.patitas.ms_auth.adapter.in.web.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void CrearAdminSiNoExiste(String username, String email, String password);
}
