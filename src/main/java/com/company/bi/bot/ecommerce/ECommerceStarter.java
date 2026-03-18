package com.company.bi.bot.ecommerce;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.bi.bot.common.utils.ExcelUtils;
import com.company.bi.bot.ecommerce.db.dbHandler.ECommerceDbHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendDocument;
import com.pengrad.telegrambot.request.SendMessage;

@Component
public class ECommerceStarter {

    private Logger logger = LogManager.getLogger(getClass().getName());

    @Autowired
    ECommerceDbHandler dbHandler;

    public static String format = "yyyyMMdd";

    public void start(int serviceId) throws Exception {
        // 기준일 설정: 데이터 수집이 실시간으로 이루어지므로, 완전한 통계를 위해 며칠 전 날짜를 기준으로 사용합니다.
        // 원하는 기준일에 맞게 minusDays(N) 값을 조정하세요. (기본값: 2일 전)
        String today = LocalDateTime.now().minusDays(2).format(DateTimeFormatter.ofPattern(format));
        Map<String, Object> map = new HashMap<>();
        map.put("date", today);

        TelegramBot bot = new TelegramBot("{token}");

        // 기본
        sendMessage(bot, "ECOMMERCE", dbHandler.getECommerceTodayInfo(map), dbHandler.getECommerceTodayTransferCnt(map));

        // 서비스별
        map.put("serviceId", serviceId);
        sendMessage(bot, "ECOMMERCE SERVICE", dbHandler.getECommerceServiceTodayInfo(map), dbHandler.getECommerceServiceTodayTransferCnt(map));

        // 가격 포함 - 엑셀 리포트로 발송하므로 텍스트 메시지 발송 생략
        map.remove("serviceId");
        List<Map<String, Object>> priceList = dbHandler.getECommercePriceTodayInfo(map);

        // 사이트 JOIN
        sendMessage(bot, "ECOMMERCE SITE", dbHandler.getECommerceSiteTodayInfo(map), null);

        // 엑셀 리포트 발송 (getECommercePriceTodayInfo 쿼리 결과 기반)
        byte[] excel = ExcelUtils.createReport(today, priceList);
        SendDocument sendDocument = new SendDocument({chatId}, excel).fileName("ecommerce_" + today + ".xlsx");
        bot.execute(sendDocument);
    }

    private void sendMessage(TelegramBot bot, String serviceName, List<Map<String, Object>> list, Integer totalCnt) throws Exception {
        boolean first = true;
        String sendMsg = "";

        for (Map<String, Object> item : list) {

			if (first) {
                String date = String.valueOf(item.get("date"));
                sendMsg = "<strong>" + serviceName + " | DATE : " + date + (totalCnt != null ? " | TOTAL COUNT : " + totalCnt : "") + "</strong>";
                first = false;
            }

            String siteName = String.valueOf(item.get("siteName"));
            String cnt = String.valueOf(item.get("cnt"));
            String sellAmt = String.valueOf(item.get("sellAmt"));
            sendMsg += "\nSITE : " + siteName + " | CNT : " + cnt + " | SELL AMOUNT : " + sellAmt;
            if (item.containsKey("sellPrice")) {
                sendMsg += " | SELL PRICE : " + item.get("sellPrice");
            }
        }

        if (sendMsg.isEmpty()) return;

        SendMessage request = new SendMessage({chatId}, sendMsg)
                .parseMode(ParseMode.HTML)
                .disableWebPagePreview(true)
                .disableNotification(false);
        bot.execute(request);

    }

}