package com.api.flatshare.bot;

import com.api.flatshare.model.Expense;
import com.api.flatshare.model.Flatmate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import com.api.flatshare.service.*;

import java.util.List;
import java.util.Map;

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
                        try {
                            Flatmate registrado = flatmateService.registerFlatmate(parts[1]);
                            responder(chatId, "Flatmate " + registrado.getName() + " successfully created");
                        } catch (IllegalArgumentException e) {
                            responder(chatId, "⚠️ " + e.getMessage());
                        }
                    }
                    break;

                case "/link":
                    if (parts.length < 2) {
                        responder(chatId, "dame el nombre perro");
                    } else {
                        try {
                            String nombre = parts[1];
                            Flatmate vinculado = flatmateService.linkSecondaryId(flatmateService.getFlatmateByName(nombre).getId(), telegramId);
                            responder(chatId, "Account linked to " + vinculado.getName() + ".");
                        } catch (IllegalArgumentException e) {
                            responder(chatId, "⚠️ " + e.getMessage());
                        }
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
                            Expense gasto = flatmateService.addExpense(flatmateService.getFlatmateBySecondaryId(telegramId).getId(), cantidad, concepto);

                            List<Flatmate> flatmates = flatmateService.getFlatmates();
                            double splitAmount = Math.round((gasto.getAmount() / flatmates.size()) * 100.0) / 100.0;

                            String textoGasto = String.format("%s has paid %.2f€ for: %s\nEach one pays: %.2f€\n\n",
                                    gasto.getFlatmate().getName(), gasto.getAmount(), gasto.getDescription(), splitAmount);

                            String textoFinal = textoGasto + formatResume(flatmates);

                            responder(chatId, textoFinal);

                        } catch (NumberFormatException e) {
                            responder(chatId, "La cantidad debe ser un número.");
                        } catch (IllegalArgumentException e){
                            responder(chatId, e.getMessage());
                        }
                    }
                    break;

                case "/resume":
                    texto = formatResume(flatmateService.getFlatmates());
                    responder(chatId, texto);
                    break;

                case "/delete":
                    if (parts.length < 2) {
                        responder(chatId, "dame el nombre perro");
                    } else {
                        try{
                            String nombre = parts[1];
                            Flatmate eliminado = flatmateService.deleteFlatmate(flatmateService.getFlatmateByName(nombre).getId());
                            responder(chatId, "Compañero "+nombre+" eliminado");
                        }catch (IllegalArgumentException e){
                            responder(chatId, e.getMessage());
                        }
                    }
                    break;

                case "/closetab":
                    try {

                        List<Flatmate> flatmatesReseteados = flatmateService.closeTab();
                        String textoExito = "Tab closed.";
                        String textoFinal = textoExito + formatResume(flatmatesReseteados);
                        responder(chatId, textoFinal);
                    } catch (IllegalArgumentException e) {
                        responder(chatId, "⚠️ " + e.getMessage());
                    }
                    break;

                case "/debts":
                    List<Map<String, Object>> transactions = flatmateService.calculateDebts();

                    if (transactions.isEmpty()) {
                        responder(chatId, "There is no debt.");
                    } else {
                        StringBuilder sb = new StringBuilder("Debts:\n\n");
                        for (Map<String, Object> t : transactions) {
                            sb.append(String.format("➡️ %s owes %.2f€ to %s\n",
                                    t.get("from"), t.get("amount"), t.get("to")));
                        }
                        responder(chatId, sb.toString());
                    }
                    break;

                case "/pay":
                    try {
                        String nombreCobrador = parts[1];
                        Double cantidad = Double.parseDouble(parts[2].replace(",", "."));

                        Flatmate payer = flatmateService.getFlatmateBySecondaryId(telegramId);
                        Flatmate payee = flatmateService.getFlatmateByName(nombreCobrador);

                        Flatmate cobrador = flatmateService.payUser(payer.getId(), payee.getId(), cantidad);

                        String textoExito = String.format("Has pagado %.2f€ a %s.\n\n",
                                cantidad, cobrador.getName());

                        responder(chatId, textoExito + formatResume(flatmateService.getFlatmates()));

                    } catch (IllegalArgumentException e) {
                        responder(chatId, "⚠️ " + e.getMessage());
                    }
                    break;

                case "/help":
                    String helpText = "klk\n\n" +
                            "/register <nombre>** - Registra a un nuevo compañero.\n" +
                            "/link <nombre>** - Vincula tu cuenta de Telegram a un compañero (¡Obligatorio para añadir gastos!).\n" +
                            "/expense <cantidad> <concepto>** - Añade un gasto que hayas pagado tú. Ej: `/expense 24.50 Mercadona`\n" +
                            "/resume** - Muestra el balance actual de cada uno.\n" +
                            "/debts** - Calcula quién le debe hacer Bizum a quién (los mínimos posibles).\n" +
                            "/pay <nombre> <cantidad>** - Registra que le has devuelto dinero a alguien. Ej: `/pay Juan 15`\n" +
                            "/delete <nombre>** - Elimina a un compañero (solo si está a cero).\n" +
                            "/closetab** - ¡Botón nuclear! Pone todas las cuentas a 0.0€.\n";

                    responder(chatId, helpText);
                    break;

                default:
                    responder(chatId, "Lokete escribe bien o pon /help");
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

    private String formatResume(List<Flatmate> flatmates){
        if(flatmates.isEmpty()) {
            return "Flatmate list empty.";
        }

        StringBuilder result = new StringBuilder();
        result.append("Resume: \n");
        for (Flatmate f: flatmates){
            result.append(f.getName() + ": ");
            Double balance = f.getBalance();

            if(balance > 0.01){
                result.append("+" + balance + " (has paid " + balance + "€)\n");
            }
            else if(balance < -0.01){
                result.append(balance + " (owes " + Math.abs(balance) + "€)\n");
            }
            else{
                result.append("0.0 (it's up to date)\n");
            }
        }

        return result.toString();
    }
}
