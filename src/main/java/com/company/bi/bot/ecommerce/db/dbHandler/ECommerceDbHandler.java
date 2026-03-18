package com.company.bi.bot.ecommerce.db.dbHandler;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;

import com.company.bi.bot.ecommerce.db.mariadb.mapper.ECommerceMapper;

import java.util.*;

import javax.annotation.Resource;

@Repository
public class ECommerceDbHandler {
	private Logger logger = LogManager.getLogger(getClass().getName());

    @Resource private ECommerceMapper mapper;

    public List<Map<String, Object>> getECommerceTodayInfo(Map<String, Object> map) {
		return mapper.getECommerceTodayInfo(map);
	}

    public int getECommerceTodayTransferCnt(Map<String, Object> map) {
		return mapper.getECommerceTodayTransferCnt(map);
	}

    public List<Map<String, Object>> getECommerceServiceTodayInfo(Map<String, Object> map) {
		return mapper.getECommerceServiceTodayInfo(map);
	}

    public int getECommerceServiceTodayTransferCnt(Map<String, Object> map) {
		return mapper.getECommerceServiceTodayTransferCnt(map);
	}

    public List<Map<String, Object>> getECommercePriceTodayInfo(Map<String, Object> map) {
		return mapper.getECommercePriceTodayInfo(map);
	}

    public List<Map<String, Object>> getECommerceSiteTodayInfo(Map<String, Object> map) {
		return mapper.getECommerceSiteTodayInfo(map);
	}

}
