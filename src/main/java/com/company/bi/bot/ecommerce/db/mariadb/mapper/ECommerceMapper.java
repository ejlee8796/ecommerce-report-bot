package com.company.bi.bot.ecommerce.db.mariadb.mapper;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public interface ECommerceMapper {

    public List<Map<String, Object>> getECommerceTodayInfo(Map<String, Object> map);

    public int getECommerceTodayTransferCnt(Map<String, Object> map);

    public List<Map<String, Object>> getECommerceServiceTodayInfo(Map<String, Object> map);

    public int getECommerceServiceTodayTransferCnt(Map<String, Object> map);

    public List<Map<String, Object>> getECommercePriceTodayInfo(Map<String, Object> map);

    public List<Map<String, Object>> getECommerceSiteTodayInfo(Map<String, Object> map);

}
