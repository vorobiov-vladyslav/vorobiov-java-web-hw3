package com.homework;

public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(long id) {
        super("Client not found: id=" + id);
    }
}
