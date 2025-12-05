package com.sap.tps.bo;

import com.sap.tps.rules.RuleDefn;

import java.io.Serializable;

public class TimeTemplateRule implements Serializable {
    private static final long serialVersionUID = 1L;

    private RuleDefn ruleDefn;
    private String ruleName;
    private String ruleType;
    private int sequence;

    public TimeTemplateRule() {
    }

    public TimeTemplateRule(RuleDefn ruleDefn, String ruleName, String ruleType, int sequence) {
        this.ruleDefn = ruleDefn;
        this.ruleName = ruleName;
        this.ruleType = ruleType;
        this.sequence = sequence;
    }

    public RuleDefn getRuleDefn() {
        return ruleDefn;
    }

    public void setRuleDefn(RuleDefn ruleDefn) {
        this.ruleDefn = ruleDefn;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public int getSequence() {
        return sequence;
    }

    public void setSequence(int sequence) {
        this.sequence = sequence;
    }

}
