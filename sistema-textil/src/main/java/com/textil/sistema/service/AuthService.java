package com.textil.sistema.service;

import com.textil.sistema.dto.LoginRequest;
import com.textil.sistema.dto.LoginResponse;
import com.textil.sistema.model.Administrador;
import com.textil.sistema.model.Operario;
import com.textil.sistema.model.Persona;
import com.textil.sistema.repository.AdministradorRepository;
import com.textil.sistema.repository.OperarioRepository;
import com.textil.sistema.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * Servicio de autenticación (RF-01)
 * Valida el ingreso mediante número de cédula
 */
@Service
public class AuthService {
    
    @Autowired
    private PersonaRepository personaRepository;
    
    @Autowired
    private AdministradorRepository administradorRepository;
    
    @Autowired
    private OperarioRepository operarioRepository;
    
    /**
     * Valida la cédula en la base de datos
     * @param cedula Número de cédula
     * @return true si existe y está activo
     */
    public boolean validarCedula(Integer cedula) {
        Optional<Persona> persona = personaRepository.findByCedula(cedula);
        return persona.isPresent() && persona.get().getEstado();
    }
    
    /**
     * Realiza el login con la cédula
     * @param request Datos de login
     * @return Respuesta con información del usuario
     */
    public LoginResponse login(LoginRequest request) {
        if (!validarCedula(request.getCedula())) {
            throw new RuntimeException("Cédula no válida o usuario inactivo");
        }
        
        // Verificar si es administrador
        Optional<Administrador> admin = administradorRepository.findByCedula(request.getCedula());
        if (admin.isPresent()) {
            return new LoginResponse(
                admin.get().getCedula(),
                admin.get().getNombre(),
                "ADMINISTRADOR",
                true,
                "Inicio de sesión exitoso"
            );
        }
        
        // Verificar si es operario
        Optional<Operario> operario = operarioRepository.findByCedula(request.getCedula());
        if (operario.isPresent()) {
            return new LoginResponse(
                operario.get().getCedula(),
                operario.get().getNombre(),
                "OPERARIO",
                true,
                "Inicio de sesión exitoso"
            );
        }
        
        throw new RuntimeException("Usuario no encontrado");
    }
    
    /**
     * Verifica si una persona está activa
     * @param cedula Cédula de la persona
     * @return true si está activa
     */
    public boolean estaActivo(Integer cedula) {
        Optional<Persona> persona = personaRepository.findByCedula(cedula);
        return persona.isPresent() && persona.get().getEstado();
    }
}