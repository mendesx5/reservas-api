package com.mendes.reservas_api.common.exception;

public class HorarioIndisponivelException extends RuntimeException {

    public HorarioIndisponivelException(String message) {
        super(message);
    }
}
