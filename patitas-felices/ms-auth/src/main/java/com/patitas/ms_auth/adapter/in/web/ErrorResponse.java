package com.patitas.ms_auth.adapter.in.web;


import java.time.LocalDateTime;

public record ErrorResponse (
        LocalDateTime timestap,
        int status,
        String error,
        String mensaje,
        String path
){
}
