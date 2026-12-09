package com.minibank.mapper;

import com.minibank.domain.Client;
import com.minibank.dto.response.ClientResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientMapperTest {
    private final ClientMapper mapper = new ClientMapper();

    @Test
    void toResponseMapCorrectly() {
        Client client = new Client("Ivan", "ivan@test.com");

        ClientResponse response = mapper.toResponse(client);

        assertEquals("Ivan", response.name());
        assertEquals("ivan@test.com", response.email());
    }

    @Test
    void toResponseReturnNullWhenClientIsNull() {
        assertNull(mapper.toResponse(null));
    }
}
