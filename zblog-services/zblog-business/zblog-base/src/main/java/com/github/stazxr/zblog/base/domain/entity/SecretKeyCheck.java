package com.github.stazxr.zblog.base.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 系统主密钥校验表。 */
@TableName("secret_key_check")
public class SecretKeyCheck implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 系统主密钥校验记录编号，固定为1 */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private Integer id;

    /** 主密钥一致性校验密文 */
    private String verifier;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    /** @return 系统主密钥校验记录编号，固定为1 */
    public Integer getId() {
        return id;
    }

    /** @param id 系统主密钥校验记录编号，固定为1 */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return 主密钥一致性校验密文 */
    public String getVerifier() {
        return verifier;
    }

    /** @param verifier 主密钥一致性校验密文 */
    public void setVerifier(String verifier) {
        this.verifier = verifier;
    }

    /** @return 创建时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 创建时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
