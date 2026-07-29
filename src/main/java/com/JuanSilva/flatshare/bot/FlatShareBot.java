package com.JuanSilva.flatshare.bot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class FlatShareBot extends TelegramLongPollingBot{
    private final String botUsername;

    public FlatShareBot(
            @Value("${telegram.bot.token}") String botToken,
            @Value("${telegram.bot.username}") String botUsername) {
        super(botToken);
        this.botUsername = botUsername;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String mensaje = update.getMessage().getText();
            String chatId = update.getMessage().getChatId().toString();

            if (mensaje.startsWith("/hello")) {
                responder(chatId, "Hello perrrrrooo");
            }
            else if (mensaje.startsWith("/expense")) {
                responder(chatId, "Vamos a gastar");
            }
            else {
                responder(chatId, "Lokete escribe bien");
            }
        }
    }

    // Método para enviar mensajes de vuelta al móvil
    private void responder(String chatId, String texto) {
        SendMessage mensaje = new SendMessage();
        mensaje.setChatId(chatId);
        mensaje.setText(texto);
        try {
            execute(mensaje);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
