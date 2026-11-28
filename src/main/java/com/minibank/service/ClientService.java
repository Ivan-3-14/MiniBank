package com.minibank.service;

import com.minibank.domain.Client;
import com.minibank.dto.response.ClientResponse;
import com.minibank.mapper.ClientMapper;
import com.minibank.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class ClientService {
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    public ClientResponse registerClient(String name, String email) {
        Client client = new Client(name, email);
        Client savedClient = clientRepository.save(client);
        return clientMapper.toResponse(savedClient);
    }
}
