package org.example;

import io.github.cdimascio.dotenv.Dotenv;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;

import static org.example.Utils.getHeroIdByNameStream;

public class Bot extends TelegramLongPollingBot {
    private static final Dotenv dotenv = Dotenv.load();
    private static final String BOT_TOKEN = dotenv.get("TELEGRAM_BOT_TOKEN");

    MlbbApi mlbb_api = new MlbbApi();
    List<Map<String, Object>> heroIdList = mlbb_api.getHeroIdList();

    @Override
    public String getBotUsername() {
        return "MLBB_Angela_Bot";
    }

    @Override
    public String getBotToken() {
        return BOT_TOKEN;
    }

    public void sendText(Long chatId, Integer topicId, String content) {
        SendMessage sm = SendMessage.builder()
                .chatId(chatId.toString())
                .messageThreadId(topicId)
                .text(content)
                .build();
        try {
            execute(sm);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        var msg = update.getMessage();
        if (msg == null || !msg.hasText()) return;

        String text = msg.getText();
        Long chatId = msg.getChatId();
        Integer topicId = msg.getMessageThreadId();

        String botMention = "@" + getBotUsername();

        if (msg.isGroupMessage() || msg.isSuperGroupMessage()) {
            if (!text.contains(botMention)) {
                return;
            }
            text = text.replace(botMention, "").trim();
        }
        processUserMessage(chatId, topicId, text);
    }

    private void helpCommand(Long chatId, Integer topicId) {
        String helpMessage = """
                ⭐ MLBB Angela Bot Commands ⭐
                
                **1. Get Hero Details**
                *Command:* `/getHero <hero_name>`
                *Example:* `/getHero Balmond`
                
                **2. Get Hero Skills**
                *Command:* `/getHeroSkills <hero_name>`
                *Example:* `/getHeroSkills Angela`
                
                **3. Get Hero Rank/Stats**
                *Command:* `/getHeroRank <time_period> <rank_mode> <sort> <order>`
                
                *Parameters:*
                - **<time_period>**: `daily`, `recent` (3 days), `weekly`, `monthly`
                - **<rank_mode>**: `all`, `epic`, `legend`, `mythic`, `honor`, `glory`
                - **<sort>**: `pick_rate`, `ban_rate`, `win_rate`
                - **<order> (Optional)**: `asc` (Ascending) or `desc` (Descending, default is `asc`)
                
                *Example (Top 3 highest win rate in Mythic, weekly):*
                `/getHeroRank weekly mythic win_rate desc`
                
                **4. Keyboard Shortcuts**
                *Button:* `/bestMonthlyHeros` - Shows the top 3 highest Win Rate heroes in Mythic rank for the current month.
                
                **5. Other**
                *Command:* `/start` - Show the main menu keyboard.
                *Command:* `/help` - Show this message again.
                *Shortcut:* You can also simply type the hero's name (e.g., `Balmond`) to get its details.
                """;
        sendText(chatId, topicId, helpMessage);
    }

    public void getHeroCommand(Long chatId, Integer topicId, String text) {
        String[] parts = text.split(" ", 2);
        if (parts.length > 1) {
            String heroName = parts[1].trim();
            var heroId = getHeroIdByNameStream(heroIdList, heroName);
            if (heroId != null) {
                HeroImpl hero = mlbb_api.getHero(heroId);
                if (hero != null) {
                    sendText(chatId, topicId, hero.getString(heroIdList));
                    return;
                }
            }
            sendText(chatId, topicId, "Invalid hero.");
        } else {
            sendText(chatId, topicId, "Usage: /gethero <hero_name>");
        }
    }

    public void getHeroSkillsCommand(Long chatId, Integer topicId, String text) {
        String[] parts = text.split(" ", 2);
        if (parts.length > 1) {
            String heroName = parts[1].trim();
            var heroId = getHeroIdByNameStream(heroIdList, heroName);
            if (heroId != null) {
                HeroSkills hero = mlbb_api.getHeroSkills(heroId);
                if (hero != null) {
                    sendText(chatId, topicId, hero.getString());
                    return;
                }
            }
            sendText(chatId, topicId, "Invalid hero.");
        } else {
            sendText(chatId, topicId, "Usage: /getheroskills <hero_name>");
        }
    }

    public void getHeroRankCommand(Long chatId, Integer topicId, String text) {

        int DEFAULT_SIZE = 3;
        int DEFAULT_INDEX = 1;
        int days = 0;
        boolean isValidRankMode = false;
        boolean isValidSortType = false;
        boolean isValidOrderType = false;

        String[] parts = text.split(" ", 5);
        if (parts.length >= 4) { // Changed to >= 4 since 'order' is optional in the command
            String timePeriod = parts[1].trim();
            if (timePeriod.equalsIgnoreCase("daily")) {
                days = 1;
            } else if (timePeriod.equalsIgnoreCase("recent")) {
                days = 3;
            } else if (timePeriod.equalsIgnoreCase("weekly")) {
                days = 7;
            } else if (timePeriod.equalsIgnoreCase("monthly")) {
                days = 30;
            }

            String rankMode = parts[2].trim();
            isValidRankMode = switch (rankMode.toLowerCase()) {
                case "all", "epic", "legend", "mythic", "honor", "glory" -> true;
                default -> false;
            };

            String sortType = parts[3].trim();
            isValidSortType = switch (sortType.toLowerCase()) {
                case "pick_rate", "ban_rate", "win_rate" -> true;
                default -> false;
            };

            // Order type is optional (parts[4] might not exist). Default to 'asc'.
            String orderType = "asc";
            if (parts.length > 4) {
                orderType = parts[4].trim();
                isValidOrderType = switch (orderType.toLowerCase()) {
                    case "asc", "desc" -> true;
                    default -> false;
                };
            } else {
                isValidOrderType = true; // Default is always valid
            }

            if (days > 0 && isValidRankMode && isValidSortType && isValidOrderType) {
                List<HeroRankRecord> heroRecords = mlbb_api.getHeroRank(days, rankMode.toLowerCase(), sortType.toLowerCase(), orderType.toLowerCase(), DEFAULT_SIZE, DEFAULT_INDEX);
                if (heroRecords.isEmpty()) {
                    sendText(chatId, topicId, "No data available for the specified criteria.");
                } else {
                    for (HeroRankRecord heroRecord : heroRecords) {
                        sendText(chatId, topicId, heroRecord.getString(heroIdList));
                    }
                }
                return;
            }

        }
        sendText(chatId, topicId, "Usage: /getherorank <time_period: daily, recent, weekly, monthly> <rank_mode: all, epic, legend, mythic, honor, glory> <sort: pick_rate, ban_rate, win_rate> <order: asc, desc (optional)>");
    }

    public void processUserMessage(Long chatId, Integer topicId, String text) {
        // Clean up the text by removing the bot mention (already done in onUpdateReceived, but safe to re-run)
        String cleanedText = text.replaceAll("@" + getBotUsername(), "").trim();
        String[] command = cleanedText.split(" ", 2);

        switch (command[0].trim().toLowerCase()) {
            case "/start":
                sendStartMenu(chatId);
                break;
            case "/help":
                helpCommand(chatId, topicId);
                break;
            case "/gethero":
                getHeroCommand(chatId, topicId, cleanedText);
                break;
            case "/getherorank":
                getHeroRankCommand(chatId, topicId, cleanedText);
                break;
            case "/getheroskills":
                getHeroSkillsCommand(chatId, topicId, cleanedText);
                break;
            case "/bestmonthlyheros":
                // Handle the keyboard button press by running a default, useful rank query
                sendText(chatId, topicId, "Getting the best monthly heroes in Mythic...");
                String defaultRankQuery = "/getherorank monthly mythic win_rate desc";
                getHeroRankCommand(chatId, topicId, defaultRankQuery);
                break;
            default:
                sendText(chatId, topicId, "I didn't recognize that command or hero name. Type `/help` for a list of available commands.");
                break;
        }
    }

    public void sendStartMenu(Long chatId) {
        SendMessage sm = new SendMessage();
        sm.setChatId(chatId.toString());
        sm.setText("Welcome to MLBB Angela Bot! Use the commands below or type a hero name to get started.");

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setResizeKeyboard(true);
        keyboard.setOneTimeKeyboard(false);

        KeyboardRow row1 = new KeyboardRow();
        row1.add("/getHero");
        row1.add("/getHeroSkills"); // Added Skills command

        KeyboardRow row2 = new KeyboardRow();
        row2.add("/getHeroRank");
        row2.add("/bestMonthlyHeros"); // Button that runs a default rank query

        KeyboardRow row3 = new KeyboardRow();
        row3.add("/help");

        keyboard.setKeyboard(List.of(row1, row2, row3));
        sm.setReplyMarkup(keyboard);

        try {
            execute(sm);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}