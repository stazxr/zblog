package com.github.stazxr.zblog.base.domain.dto;

import com.github.stazxr.zblog.foundation.mask.MaskType;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.*;
import java.io.Serializable;

/**
 * 邮件配置信息
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Getter
@Setter
@ApiModel("邮件配置DTO")
public class MailConfigDto implements Serializable {
    private static final long serialVersionUID = -3112431390866745514L;

    /**
     *
     */
    @ApiModelProperty("")
    private int version;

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
}
