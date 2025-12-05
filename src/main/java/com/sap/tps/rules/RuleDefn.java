package com.sap.tps.rules;

import java.util.Map;

/**
 * @author rjaywant
 *
 */
public interface RuleDefn {
	
	String getRuleId();

	Map<String, Object> execute(Map<String, Object> params);

}
