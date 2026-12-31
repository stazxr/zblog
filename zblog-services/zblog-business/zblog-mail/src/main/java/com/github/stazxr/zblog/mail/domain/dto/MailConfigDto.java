package com.github.stazxr.zblog.mail.domain.dto;

import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.github.stazxr.zblog.foundation.mask.MaskType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import javax.validation.constraints.*;

/**
 * 邮件配置信息
 *
 * @author SunTao
 * @since 2026-12-20
 */
@ApiModel("邮件配置DTO")
public class MailConfigDto implements Serializable {
    private static final long serialVersionUID = -3112431390866745514L;

    /** 保存邮件配置时校验版本，重试投递只需要投递编号。 */
    public interface Save { }

    @NotNull(groups = Save.class, message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 0, message = "{CONFIG_VERSION_INVALID}")
    @ApiModelProperty("邮件配置版本号，首次保存传 0")
    private Integer version;

    /**
     *
     */
    @ApiModelProperty("")
    private boolean enabled = true;

    /**
     *
     */
    @ApiModelProperty("")
    private boolean auth = true;

    /**
     *
     */
    @Size(max = 253)
    @ApiModelProperty("")
    private String host;

    /**
     *
     */
    @ApiModelProperty("")
    private int port = 465;

    /**
     *
     */
    @ApiModelProperty("")
    private String mode = "SSL";

    /**
     *
     */
    @Size(max = 254)
    @ApiModelProperty("")
    private String username;

    /**
     *
     */
    @Size(max = 512)
    @FieldMask(type = MaskType.PASSWORD)
    @ApiModelProperty("")
    private String password;

    /**
     *
     */
    @Size(max = 100)
    @ApiModelProperty("")
    private String name;

    /**
     *
     */
    @Size(max = 254)
    @ApiModelProperty("")
    private String address;

    /**
     *
     */
    @Size(max = 254)
    @ApiModelProperty("")
    private String recipient;

    /**
     *
     */
    @Min(1000)
    @Max(30000)
    @ApiModelProperty("")
    private int connect = 5000;

    /**
     *
     */
    @Min(1000)
    @Max(60000)
    @ApiModelProperty("")
    private int read = 10000;

    /**
     *
     */
    @Min(1000)
    @Max(60000)
    @ApiModelProperty("")
    private int write = 10000;

    /**
     *
     */
    @ApiModelProperty("")
    private Long id;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAuth() {
        return auth;
    }

    public void setAuth(boolean auth) {
        this.auth = auth;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public int getConnect() {
        return connect;
    }

    public void setConnect(int connect) {
        this.connect = connect;
    }

    public int getRead() {
        return read;
    }

    public void setRead(int read) {
        this.read = read;
    }

    public int getWrite() {
        return write;
    }

    public void setWrite(int write) {
        this.write = write;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
