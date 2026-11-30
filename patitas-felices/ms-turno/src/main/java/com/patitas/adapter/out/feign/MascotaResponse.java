package com.patitas.adapter.out.feign;

import lombok.Data;

@Data
public class MascotaResponse {
    private Long id;
    private String nombre;
    private Long duenioId;
}
