package com.company.bi.bot.common.utils;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ExcelUtils {

    // getECommercePriceTodayInfo 쿼리 결과를 기반으로 엑셀 리포트를 생성합니다.
    // 전체 사이트 기준 일별 판매 건수, 판매 금액, 판매 가격을 포함합니다.
    public static byte[] createReport(String date, List<Map<String, Object>> list) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("ECOMMERCE PRICE");

            // 헤더
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("DATE");
            headerRow.createCell(1).setCellValue("SITE");
            headerRow.createCell(2).setCellValue("CNT");
            headerRow.createCell(3).setCellValue("SELL AMOUNT");
            headerRow.createCell(4).setCellValue("SELL PRICE");

            // 데이터
            int rowNum = 1;
            for (Map<String, Object> item : list) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(String.valueOf(item.get("date")));
                row.createCell(1).setCellValue(String.valueOf(item.get("siteName")));
                row.createCell(2).setCellValue(String.valueOf(item.get("cnt")));
                row.createCell(3).setCellValue(String.valueOf(item.get("sellAmt")));
                row.createCell(4).setCellValue(String.valueOf(item.get("sellPrice")));
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        }
    }
}
