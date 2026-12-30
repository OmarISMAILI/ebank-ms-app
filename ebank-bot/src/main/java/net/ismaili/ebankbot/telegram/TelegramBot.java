package net.ismaili.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import net.ismaili.ebankbot.agents.EbankAIAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TelegramBot extends TelegramLongPollingBot {
    @Value("${telegram.token}")
    private String telegramBotToken;
    private EbankAIAgent ebankAIAgent;

    public TelegramBot(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;}

    @PostConstruct
    public void registerTelegramBot(){
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        }catch (TelegramApiException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onUpdateReceived(Update telegramRequest) {
        try {
            if (!telegramRequest.hasMessage() || !telegramRequest.getMessage().hasText()) return;

            String query = telegramRequest.getMessage().getText();
            Long chatId = telegramRequest.getMessage().getChatId();

            String conversationId = "telegram-"
                    + telegramRequest.getMessage().getFrom().getId()
                    + "-" + chatId;

            sendTypingQuestion(chatId);

            String answer = ebankAIAgent.chat(query, conversationId);

            sendTextMessage(chatId, answer);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBotUsername() {
         return "EbankApp1bot";
    }
    @Override
    public String getBotToken(){
        return telegramBotToken;
    }

    public void sendTextMessage(long chatId, String text)throws TelegramApiException{
        SendMessage sendMessage = new SendMessage(String.valueOf(chatId), text);
        execute(sendMessage);
    }
    private void sendTypingQuestion(long chatId) throws TelegramApiException {
        SendChatAction sendChatAction = new SendChatAction();
        sendChatAction.setChatId(String.valueOf(chatId));
        sendChatAction.setAction(ActionType.TYPING);
        execute(sendChatAction);
    }
}
