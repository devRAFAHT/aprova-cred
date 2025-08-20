package com.github.devrafaht.msclientes.application;

import com.github.devrafaht.msclientes.domain.Cliente;
import com.github.devrafaht.msclientes.infra.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ClienteService {

    private final ClienteRepository repository;

    @Transactional
    public Cliente save(Cliente cliente){
        return repository.save(cliente);
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> getByCpf(String cpf){
        return repository.findByCpf(cpf);
    }

}
