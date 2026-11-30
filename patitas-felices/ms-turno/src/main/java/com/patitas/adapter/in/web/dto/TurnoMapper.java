package com.patitas.adapter.in.web.dto;


import com.patitas.domain.model.Turno;

public final class TurnoMapper {
    private TurnoMapper(){

    }

    public static Turno toEntity(TurnoRequestDTO turnoDTO) {
        Turno turno = new Turno();
        turno.setFecha(turnoDTO.getFecha());
        turno.setMascotaId(turnoDTO.getIdMascota());
        turno.setVeterinarioId(turnoDTO.getIdVeterinario());
        turno.setMotivo(turnoDTO.getMotivo());
        return turno;
    }


    public static TurnoResponseDTO toResponse(Turno turno) {
        return new TurnoResponseDTO(
                turno.getId(),
                turno.getFecha(),
                turno.getMotivo(),
                turno.getEstado(),
                null, // nombreMascota: lo resuelve el front
                turno.getMascotaId(),
                turno.getVeterinarioId(),
                null // nombreVeterinario: lo resuelve el front
        );
    }
}
