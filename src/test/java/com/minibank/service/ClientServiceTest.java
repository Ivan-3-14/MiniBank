package com.minibank.service;

import com.minibank.domain.Client;
import com.minibank.dto.response.ClientResponse;
import com.minibank.mapper.ClientMapper;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientService clientService;

    @Test
    void registerClientSuccess() {
        String name = "Ivan Petrov";
        String email = "ivan@test.com";
        Client savedClient = new Client(name, email);
        ClientResponse expectedResponse = new ClientResponse(1L, name, email);

        when(clientRepository.save(any(Client.class))).thenReturn(savedClient);
        when(clientMapper.toResponse(savedClient)).thenReturn(expectedResponse);

        ClientResponse actualResponse = clientService.registerClient(name, email);

        assertNotNull(actualResponse);
        assertEquals(name, actualResponse.name());
        assertEquals(email, actualResponse.email());
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void registerClientThrowsExceptionWhenEmailAlreadyExists() {
        String name = "Duplicate";
        String email = "existing@test.com";
        when(clientRepository.findByEmail(email))
                .thenReturn(Optional.of(new Client("Existing", email)));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
            clientService.registerClient(name, email)
        );

        assertTrue(exception.getMessage().contains("already exists"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void registerClientOnlyInteractWithClientRepository() {
        String name = "Ivan";
        String email = "ivan@test.com";
        Client savedClient = new Client(name, email);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenReturn(savedClient);
        when(clientMapper.toResponse(any(Client.class))).thenReturn(new ClientResponse(1L, name, email));

        clientService.registerClient(name, email);

        verify(clientRepository).findByEmail(email);
        verify(clientRepository).save(any(Client.class));
        verify(clientMapper).toResponse(any(Client.class));
        verifyNoMoreInteractions(clientRepository);
    }
}
