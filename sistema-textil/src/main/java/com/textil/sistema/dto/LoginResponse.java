package com.textil.sistema.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private Integer cedula;
    private String nombre;
    private String rol;
    private Boolean exitoso;
    private String mensaje;
}
