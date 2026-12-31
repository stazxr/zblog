package com.github.stazxr.zblog.ai.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 小隅对话轮次表。 */
@TableName("ai_turn")
public class AiTurn implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 对话轮次id */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** 登录用户id */
    private Long userId;

    /** 会话id，同一会话的多轮对话共用 */
    private String sessionId;

    /** 用户提问内容 */
    private String question;

    /** 小隅回答内容 */
    private String answer;

    /** 是否为博客知识库问答（0：否，1：是） */
    private Integer knowledge;

    /** 回答引用的来源列表（JSON数组） */
    private String sources;

    /** 对话创建时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    /** @return 对话轮次id */
    public Long getId() {
        return id;
    }

    /** @param id 对话轮次id */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return 登录用户id */
    public Long getUserId() {
        return userId;
    }

    /** @param userId 登录用户id */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /** @return 会话id，同一会话的多轮对话共用 */
    public String getSessionId() {
        return sessionId;
    }

    /** @param sessionId 会话id，同一会话的多轮对话共用 */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    /** @return 用户提问内容 */
    public String getQuestion() {
        return question;
    }

    /** @param question 用户提问内容 */
    public void setQuestion(String question) {
        this.question = question;
    }

    /** @return 小隅回答内容 */
    public String getAnswer() {
        return answer;
    }

    /** @param answer 小隅回答内容 */
    public void setAnswer(String answer) {
        this.answer = answer;
    }

    /** @return 是否为博客知识库问答（0：否，1：是） */
    public Integer getKnowledge() {
        return knowledge;
    }

    /** @param knowledge 是否为博客知识库问答（0：否，1：是） */
    public void setKnowledge(Integer knowledge) {
        this.knowledge = knowledge;
    }

    /** @return 回答引用的来源列表（JSON数组） */
    public String getSources() {
        return sources;
    }

    /** @param sources 回答引用的来源列表（JSON数组） */
    public void setSources(String sources) {
        this.sources = sources;
    }

    /** @return 对话创建时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 对话创建时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
