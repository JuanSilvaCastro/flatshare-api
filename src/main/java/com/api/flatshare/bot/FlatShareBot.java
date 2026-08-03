package com.api.flatshare.bot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import com.api.flatshare.service.*;

@Component
public class FlatShareBot extends TelegramLongPollingBot{
    private final String botUsername;
    private final FlatmateService flatmateService;

    public FlatShareBot(
            @Value("${telegram.bot.token}") String botToken,
            @Value("${telegram.bot.username}") String botUsername, FlatmateService flatmateService) {
        super(botToken);
        this.botUsername = botUsername;
        this.flatmateService = flatmateService;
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
            Long telegramId = update.getMessage().getFrom().getId();

            String[] parts = mensaje.split(" ");
            String comando = parts[0].toLowerCase();
            String texto;

            switch (comando) {

                case "/start":
                    responder(chatId, "klk manito");
                    break;

                case "/hello":
                    responder(chatId, "Hello perrrrrooo");
                    break;

                case "/register":
                    if (parts.length < 2) {
                        responder(chatId, "dame el nombre perro");
                    } else {
                        String nombre = parts[1];
                        texto = flatmateService.registerFlatmate(nombre);
                        responder(chatId, texto);
                    }
                    break;

                case "/link":
                    if (parts.length < 2) {
                        responder(chatId, "dame el nombre perro");
                    } else {
                        String nombre = parts[1];
                        texto = flatmateService.linkSecondaryId(nombre, telegramId);
                        responder(chatId, texto);
                    }
                    break;

                case "/expense":
                    if (parts.length < 3) {
                        responder(chatId, "escribe bien, gasto concepto");
                    } else {
                        try {
                            String cantidadString = parts[1].replace(",", ".");
                            Double cantidad = Double.parseDouble(cantidadString);

                            String concepto = String.join(" ", java.util.Arrays.copyOfRange(parts, 2, parts.length));

                            texto = flatmateService.addExpense(telegramId, cantidad, concepto);
                            responder(chatId, texto);

                        } catch (NumberFormatException e) {
                            responder(chatId, "La cantidad debe ser un número.");
                        }
                    }
                    break;

                case "/resume":
                    texto = flatmateService.showResume();
                    responder(chatId, texto);
                    break;

                case "/delete":
                    if (parts.length < 2) {
                        responder(chatId, "dame el nombre perro");
                    } else {
                        String nombre = parts[1];
                        texto = flatmateService.deleteFlatmate(nombre);
                        responder(chatId, texto);
                    }
                    break;

                default:
                    responder(chatId, "Lokete escribe bien");
                    break;
            }
        }
    }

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
