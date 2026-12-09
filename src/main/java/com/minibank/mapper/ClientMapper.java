package com.minibank.mapper;

import com.minibank.domain.Client;
import com.minibank.dto.response.ClientResponse;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {
    public ClientResponse toResponse(Client client) {
        if (client == null) return null;
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getEmail()
        );
    }
}
