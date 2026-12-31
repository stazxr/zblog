package com.github.stazxr.zblog.governance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 按规则及对象隔离告警冷却期。 */
@TableName("log_alarm_state")
public class LogAlarmState implements Serializable {
    private static final long serialVersionUID = 1L;

    /** RULE_KEY */
    @com.baomidou.mybatisplus.annotation.TableId(value = "RULE_KEY", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String ruleKey;

    /** LAST_SENT */
    private java.time.LocalDateTime lastSent;

    /** @return RULE_KEY */
    public String getRuleKey() {
        return ruleKey;
    }

    /** @param ruleKey RULE_KEY */
    public void setRuleKey(String ruleKey) {
        this.ruleKey = ruleKey;
    }

    /** @return LAST_SENT */
    public java.time.LocalDateTime getLastSent() {
        return lastSent;
    }

    /** @param lastSent LAST_SENT */
    public void setLastSent(java.time.LocalDateTime lastSent) {
        this.lastSent = lastSent;
    }
}
