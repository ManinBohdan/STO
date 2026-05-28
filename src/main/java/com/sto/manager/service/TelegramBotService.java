package com.sto.manager.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class TelegramBotService extends TelegramLongPollingBot {

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Value("${telegram.bot.token}")
    private String botToken;

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            if (messageText.equals("/start")) {
                String responseText = "Вітаємо на нашому СТО!\n\n" +
                        "Щоб отримувати повідомлення про статус вашого замовлення, " +
                        "передайте майстру ваш Telegram Chat ID:\n\n" +
                        "Код: " + chatId;

                sendMessage(chatId, responseText);
            }
        }
    }

    public void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        try {
            execute(message); // Физическая отправка сообщения через сервера Telegram
        } catch (TelegramApiException e) {
            System.err.println("Помилка відправки повідомлення в Telegram: " + e.getMessage());
        }
    }

    public void sendRepairStartedNotification(String rawChatId, String clientName, String description, double price) {
        if (rawChatId == null || rawChatId.trim().isEmpty()) {
            return;
        }
        try {
            long chatId = Long.parseLong(rawChatId.trim());
            String message = "🔧 **СТО МЕНЕДЖЕР**\n\n" +
                    "Шановний " + clientName + "!\n" +
                    "Ваш автомобіль прийнято в роботу. Додано нове завдання:\n" +
                    "📝 **Ремонт:** " + description + "\n" +
                    "💰 **Попередня вартість:** " + price + " грн.\n\n" +
                    "Ми надішлемо вам повідомлення, коли ремонт буде завершено! 👍";

            sendMessage(chatId, message);
        } catch (NumberFormatException e) {
            System.err.println("🔴 Некоректний формат Telegram ID: " + rawChatId);
        }
    }

    // ✅ Вызовешь этот метод там, где у тебя ремонт завершается (статус "Замовлення завершено")
    public void sendRepairFinishedNotification(String rawChatId, String clientName, String description) {
        if (rawChatId == null || rawChatId.trim().isEmpty()) {
            return;
        }
        try {
            long chatId = Long.parseLong(rawChatId.trim());
            String message = "✅ **СТО МЕНЕДЖЕР**\n\n" +
                    "Шановний " + clientName + "!\n" +
                    "Поспішаємо повідомити, що завдання \"" + description + "\" успішно виконано! 🎉\n\n" +
                    "Ваш автомобіль готовий, ви можете його забирати.";

            sendMessage(chatId, message);
        } catch (NumberFormatException e) {
            System.err.println("🔴 Некоректний формат Telegram ID: " + rawChatId);
        }
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }
}
