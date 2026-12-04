package com.patitas.ms_auth.adapter.in.startup;

import com.patitas.ms_auth.domain.port.in.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInicialRunner implements CommandLineRunner {
    private final AuthService authService;

    @Value("${admin.username}") private String username;
    @Value("${admin.email}")    private String email;
    @Value("${admin.password}") private String password;

    @Override
    public void run(String... args) throws Exception {
        authService.CrearAdminSiNoExiste(username, email, password);
    }
}
