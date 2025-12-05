package com.sap.tps.service;

import com.sap.tps.bo.TimeObject;

import java.util.HashMap;
import java.util.Map;

public class DBQueries {

	@SuppressWarnings("rawtypes")
	private static Map<String, TimeObjectService> timeObjectMap = new HashMap<>();

	public static void initialize(TimeObjectService<?> timeObjectService) {
		timeObjectMap.put(timeObjectService.getTimeObjectName(), timeObjectService);
	}

	@SuppressWarnings("unchecked")
	public static <T extends TimeObject> TimeObjectService<T> lookup(String timeObjectName) {
		return timeObjectMap.get(timeObjectName);
	}

	public static void init() {

	}
}
