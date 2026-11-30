package com.patitas.adapter.in.web;

import com.patitas.adapter.in.web.dto.TurnoMapper;
import com.patitas.adapter.in.web.dto.TurnoRequestDTO;
import com.patitas.adapter.in.web.dto.TurnoResponseDTO;
import com.patitas.domain.model.Turno;
import com.patitas.domain.port.in.TurnoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Turnos", description = "CRUD - clinica veterinaria-Turno")
@RestController
@RequestMapping("/api/turnos")
@RequiredArgsConstructor
public class TurnoController {

    private final TurnoService turnoService;

    @Operation(
            summary = "Registro de nuevos turnos",
            description = "Crea un nuevo turno. El horario debe estar entre las 08:00 y las 18:00, en punto o y media, y no puede superponerse con otro turno del mismo veterinario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Turno creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Los datos son invalidos o el horario no es valido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No existe la mascota o el veterinario indicado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El veterinario ya tiene un turno asignado en ese horario",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<TurnoResponseDTO> guardarTurno(@Valid @RequestBody TurnoRequestDTO turnoRequestDto) {
        Turno turno = turnoService.guardar(TurnoMapper.toEntity(turnoRequestDto));
        return ResponseEntity.status(HttpStatus.CREATED).body(TurnoMapper.toResponse(turno));
    }

    @Operation(summary = "Busca turno por ID", description = "Devuelve los datos del turno con el ID indicado; sino existe devuelve 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turno encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe turno con ese ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<TurnoResponseDTO> buscarPorId(@Parameter(description = "ID del turno", example = "1") @PathVariable Long id) {
        Turno turno = turnoService.buscarPorId(id);
        return ResponseEntity.ok(TurnoMapper.toResponse(turno));
    }

    @Operation(summary = "Lista todos los turnos", description = "Devuelve la lista completa de turnos registrados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido (puede estar vacio)")
    })
    @GetMapping
    public ResponseEntity<List<TurnoResponseDTO>> listarTodos() {
        List<TurnoResponseDTO> response = turnoService.listarTodos().stream()
                .map(TurnoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Lista turnos de una mascota", description = "Devuelve el historial de turnos de la mascota indicada, ordenado por fecha descendente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial obtenido (vacio si la mascota no tiene turnos)")
    })
    @GetMapping("/mascota/{idMascota}")
    public ResponseEntity<List<TurnoResponseDTO>> listarPorMascota(@Parameter(description = "ID de la mascota", example = "1") @PathVariable Long idMascota) {
        List<TurnoResponseDTO> response = turnoService.buscarPorMascotaId(idMascota).stream()
                .map(TurnoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Lista turnos de un veterinario en una fecha", description = "Devuelve la agenda del veterinario indicado para la fecha especificada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agenda obtenida (vacia si no tiene turnos ese dia)"),
            @ApiResponse(responseCode = "400", description = "Formato de fecha invalido (usar yyyy-MM-dd)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/veterinario/{idVeterinario}")
    public ResponseEntity<List<TurnoResponseDTO>> listarPorVeterinarioYFecha(
            @Parameter(description = "ID del veterinario", example = "1") @PathVariable Long idVeterinario,
            @Parameter(description = "Dia de la agenda", example = "2026-09-25") @RequestParam LocalDate fecha) {
        List<TurnoResponseDTO> response = turnoService.buscarPorVeterinarioIdYFecha(idVeterinario, fecha).stream()
                .map(TurnoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Modifica un turno existente", description = "Actualiza los datos del turno con el ID indicado; aplica las mismas validaciones de horario que al crear")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turno modificado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Los datos son invalidos o el horario no es valido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No existe turno, mascota o veterinario con ese ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El veterinario ya tiene un turno asignado en ese horario",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<TurnoResponseDTO> modificarTurno(@Parameter(description = "ID del turno", example = "1") @PathVariable Long id,
                                                           @Valid @RequestBody TurnoRequestDTO turnoRequestDto) {
        Turno turnoActualizado = turnoService.actualizar(id, TurnoMapper.toEntity(turnoRequestDto));
        return ResponseEntity.ok(TurnoMapper.toResponse(turnoActualizado));
    }

    @Operation(summary = "Cancela un turno", description = "Cambia el estado del turno a CANCELADO; el turno se conserva en el historial")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turno cancelado exitosamente"),
            @ApiResponse(responseCode = "404", description = "No existe turno con ese ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El turno ya estaba cancelado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<TurnoResponseDTO> cancelar(@Parameter(description = "ID del turno", example = "1") @PathVariable Long id) {
        Turno turnoCancelado = turnoService.cancelar(id);
        return ResponseEntity.ok(TurnoMapper.toResponse(turnoCancelado));
    }
}
