package com.textil.sistema.controller;

import com.textil.sistema.dto.LoginRequest;
import com.textil.sistema.dto.LoginResponse;
import com.textil.sistema.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new LoginResponse(null, null, null, false, e.getMessage()));
        }
    }
    
    @GetMapping("/validar/{cedula}")
    public ResponseEntity<Boolean> validarCedula(@PathVariable Integer cedula) {
        return ResponseEntity.ok(authService.validarCedula(cedula));
    }
}
