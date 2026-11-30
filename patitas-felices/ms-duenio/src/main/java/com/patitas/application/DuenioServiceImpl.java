package com.patitas.application;


import com.patitas.domain.exception.DuenioNotFoundException;
import com.patitas.domain.exception.DuplicatedCedulaException;
import com.patitas.domain.model.Duenio;
import com.patitas.domain.port.in.DuenioService;
import com.patitas.domain.port.out.DuenioRepositoryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DuenioServiceImpl implements DuenioService {
    @Autowired
    private final DuenioRepositoryPort duenioRepository;


    @Override
    public List<Duenio> listarTodos() {
        return duenioRepository.buscarTodos();
    }

    @Override
    @Transactional
    public Duenio guardar(Duenio duenio) {
        if(duenioRepository.existePorCedula(duenio.getCedula())){
            throw new DuplicatedCedulaException(duenio.getCedula());
        }
        return duenioRepository.guardar(duenio);
    }

    @Override
    @Transactional
    public Duenio actualizar(Long id, Duenio duenio) {
        Duenio duenioExistente = duenioRepository.buscarPorId(id);

        if (duenioExistente == null) throw new DuenioNotFoundException(id);

        duenioExistente.setNombre(duenio.getNombre());
        duenioExistente.setApellido(duenio.getApellido());
        duenioExistente.setTelefono(duenio.getTelefono());
        duenioExistente.setCedula(duenio.getCedula());
        duenioExistente.setEmail(duenio.getEmail());

        return duenioRepository.guardar(duenioExistente);
    }

    @Override
    @Transactional
    public void eliminarPorId(Long id) {
        Duenio duenioExistente = duenioRepository.buscarPorId(id);

        if (duenioExistente == null) throw new DuenioNotFoundException(id);

        duenioRepository.eliminarPorId(id);
    }

    @Override
    public Duenio buscarPorId(Long id) {
        Duenio duenioExistente = duenioRepository.buscarPorId(id);

        if (duenioExistente == null) throw new DuenioNotFoundException(id);

        return duenioExistente;
    }

    @Override
    public Optional<Duenio> buscarPorEmail(String email) {
        // Si no existe devuelve Optional vacio y el controller responde 404
        return duenioRepository.buscarPorEmail(email);
    }

    @Override
    public Optional<Duenio> buscarPorNombre(String name) {
        // Si no existe devuelve Optional vacio y el controller responde 404
        return duenioRepository.buscarPorNombre(name);
    }

    @Override
    public Optional<Duenio> buscarPorNombreYApellido(String name, String apellido) {
        // Si no existe devuelve Optional vacio y el controller responde 404
        return duenioRepository.buscarPorNombreYApellido(name, apellido);
    }

    @Override
    public boolean existePorEmail(String email) {
        return  duenioRepository.existePorEmail(email);
    }

    @Override
    public boolean existePorCedula(String cedula) {
        return duenioRepository.existePorCedula(cedula);
    }

}
