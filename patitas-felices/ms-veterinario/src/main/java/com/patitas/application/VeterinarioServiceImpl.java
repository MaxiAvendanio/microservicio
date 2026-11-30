package com.patitas.application;

import com.patitas.domain.exception.EspecialidadNotFoundException;
import com.patitas.domain.exception.VeterinarioNotFoundException;
import com.patitas.domain.model.Veterinario;
import com.patitas.domain.port.in.VeterinarioService;
import com.patitas.domain.port.out.VeterinarioRepositoryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VeterinarioServiceImpl implements VeterinarioService {

    private  final VeterinarioRepositoryPort veterinarioRepository;

    @Override
    public List<Veterinario> listarTodos() {
        return veterinarioRepository.buscarTodos();
    }

    @Override
    public Veterinario buscarPorId(Long id) {
        Veterinario veterinarioExistente = veterinarioRepository.buscarPorId(id);
        if(veterinarioExistente == null)
        {
            throw new VeterinarioNotFoundException(id);
        }
        return veterinarioExistente;
    }

    @Override
    public List<Veterinario> buscarPorEspecialidad(String especialidad) {
        List<Veterinario> veterinarioConEspecialidad = veterinarioRepository.buscarPorEspecialidad(especialidad);
        if(veterinarioConEspecialidad.isEmpty())
        {
            throw new EspecialidadNotFoundException(especialidad);
        }
        return veterinarioConEspecialidad;
    }

    @Override
    @Transactional
    public Veterinario guardar(Veterinario veterinario) {
        return veterinarioRepository.guardar(veterinario);
    }

    @Override
    @Transactional
    public Veterinario actualizar(Long id, Veterinario veterinario) {
        Veterinario veterinarioExistente = veterinarioRepository.buscarPorId(id);
        if(veterinarioExistente == null)
        {
            throw new VeterinarioNotFoundException(id);
        }

        veterinarioExistente.setNombre(veterinario.getNombre());
        veterinarioExistente.setApellido(veterinario.getApellido());
        veterinarioExistente.setMatricula(veterinario.getMatricula());
        veterinarioExistente.setEspecialidad(veterinario.getEspecialidad());
        veterinarioExistente.setEmail(veterinario.getEmail());

        return veterinarioRepository.guardar(veterinarioExistente);
    }

    @Override
    @Transactional
    public void eliminarPorId(Long id) {
        Veterinario veterinarioExistente = veterinarioRepository.buscarPorId(id);
        if(veterinarioExistente == null)
        {
            throw new VeterinarioNotFoundException(id);
        }

        veterinarioRepository.eliminarPorId(id);
    }
}
