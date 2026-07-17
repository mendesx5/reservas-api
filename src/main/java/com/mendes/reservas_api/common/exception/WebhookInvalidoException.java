package com.mendes.reservas_api.common.exception;

public class WebhookInvalidoException extends RuntimeException {

    public WebhookInvalidoException(String message) {
        super(message);
    }
}
