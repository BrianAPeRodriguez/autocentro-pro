package com.autocentro.service.mail;

public interface EnviadorMail {
    void enviar(String destinatario, String asunto, String cuerpo);
}