package com.patitas.adapter.in.web.dto;


import com.patitas.domain.model.Veterinario;

public final class VeterinarioMapper {

    private VeterinarioMapper() {
    }

    public static Veterinario toEntity(VeterinarioRequestDTO veterinarioDto) {
        Veterinario veterinario = new Veterinario();
        veterinario.setNombre(veterinarioDto.getNombre());
        veterinario.setApellido(veterinarioDto.getApellido());
        veterinario.setEmail(veterinarioDto.getEmail());
        veterinario.setMatricula(veterinarioDto.getMatricula());
        veterinario.setEspecialidad(veterinarioDto.getEspecialidad());
        return veterinario;
    }


    public static VeterinarioResponseDTO toResponse(Veterinario veterinario) {
        return new VeterinarioResponseDTO(
                veterinario.getId(),
                veterinario.getNombre(),
                veterinario.getApellido(),
                veterinario.getEmail(),
                veterinario.getMatricula(),
                veterinario.getEspecialidad()
        );
    }
}
