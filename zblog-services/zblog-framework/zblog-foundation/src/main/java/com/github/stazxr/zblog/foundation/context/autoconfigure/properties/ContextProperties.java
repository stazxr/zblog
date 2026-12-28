package com.github.stazxr.zblog.foundation.context.autoconfigure.properties;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.context.exception.ContextErrorCode;
import com.github.stazxr.zblog.foundation.context.exception.ContextException;
import com.github.stazxr.zblog.foundation.context.util.HeaderContextHolder;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.net.LocalHostUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.InputStream;
import java.io.Serializable;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Configuration properties for ZBLOG context tags.
 *
 * <p>
 * Loads default tags from a YAML file and merges with user-defined tags.
 * Default tags cannot be overridden by custom tags.
 * </p>
 *
 * <p>
 * Provides lifecycle initialization via {@link InitializingBean}.
 * </p>
 *
 * @author SunTao
 * @since 2024-05-05
 */
@ConfigurationProperties(prefix = ContextProperties.CONFIG_PREFIX)
public class ContextProperties implements Serializable, InitializingBean {
    private static final long serialVersionUID = 1761392456056935111L;

    private static final Logger log = LoggerFactory.getLogger(ContextProperties.class);

    /** Configuration prefix */
    public static final String CONFIG_PREFIX = "zblog.base.context";

    /** Default YAML file containing framework default tags */
    private static final String DEFAULT_MUSES_TAGS_FILE = "/default-tags.yml";

    /** JVM deployment area property. */
    private static final String JVM_DEPLOY_AREA = "zblog.bas.deploy.area";

    /** JVM deployment center property. */
    private static final String JVM_DEPLOY_CENTER = "zblog.bas.deploy.center";

    /** JVM deployment unit property. */
    private static final String JVM_DEPLOY_UNIT = "zblog.bas.deploy.unit";

    /** JVM deployment IP property. */
    private static final String JVM_DEPLOY_IP = "zblog.bas.deploy.ip";

    /** Caller system code (required) */
    private String sysCode;

    /** Caller application code, defaults to spring.application.name */
    private String appCode;

    /** Deployment information */
    private ContextProperties.Deploy deploy = new ContextProperties.Deploy();

    /** List of all context tags */
    private List<ContextTag> tags = new ArrayList<>();

    /** 全部上下文标签，包含系统标签与自定义标签。 */
    private Set<String> allowedTags;

    /** 仅允许自定义标签从客户端请求头取值。 */
    private Set<String> allowedHeaders = Collections.emptySet();

    // ====================== Getters / Setters ======================

    public String getSysCode() {
        return sysCode;
    }

    public void setSysCode(String sysCode) {
        this.sysCode = sysCode;
    }

    public String getAppCode() {
        return appCode;
    }

    public void setAppCode(String appCode) {
        this.appCode = appCode;
    }

    public ContextProperties.Deploy getDeploy() {
        return deploy;
    }

    public void setDeploy(ContextProperties.Deploy deploy) {
        this.deploy = deploy;
    }

    public List<ContextTag> getTags() {
        return tags;
    }

    public void setTags(List<ContextTag> tags) {
        this.tags = tags;
    }

    /**
     * 获取按配置顺序排列的标签名称。
     *
     * @return 全部上下文标签名称
     */
    public List<String> getTagNames() {
        return new ArrayList<>(getAllowedTags());
    }

    /**
     * 获取允许写入上下文的标签集合，初始化前仅反映当前已绑定的配置。
     *
     * @return 小写、只读的上下文标签集合
     */
    public Set<String> getAllowedTags() {
        if (allowedTags != null) {
            return allowedTags;
        }
        Set<String> names = new LinkedHashSet<>();
        if (tags != null) {
            for (ContextTag tag : tags) {
                names.add(normalizeName(tag));
            }
        }
        return Collections.unmodifiableSet(names);
    }

    /**
     * 获取允许从客户端请求头读取的标签，初始化前不接受任何请求头。
     *
     * @return 小写、只读的自定义请求头集合
     */
    public Set<String> getAllowedHeaders() {
        return allowedHeaders;
    }

    /**
     * 校验上下文配置，完成标签加载后再发布系统信息。
     *
     * @throws SocketException 获取本机网络信息失败
     * @throws UnknownHostException 无法解析本机地址
     * @throws IllegalArgumentException 缺少系统或应用编码
     * @throws ContextException 标签配置加载失败
     */
    @Override
    public void afterPropertiesSet() throws SocketException, UnknownHostException {
        // Validate mandatory sysCode.
        if (StringUtils.isBlank(sysCode)) {
            throw new IllegalArgumentException("Properties [" + CONFIG_PREFIX + ".sysCode] must be set.");
        }

        if (StringUtils.isBlank(appCode)) {
            throw new IllegalArgumentException("Properties [" + CONFIG_PREFIX + ".appCode] must be set.");
        }

        // Initialize deployment information.
        initializeDeploy();

        initializeTags();
        HeaderContextHolder.init(this);
    }

    /**
     * 加载系统标签并合并自定义配置，系统标签优先，同名自定义标签只保留第一项。
     *
     * @throws ContextException 默认标签文件缺失、为空或标签配置无效
     */
    void initializeTags() {
        try (InputStream input = ContextProperties.class.getResourceAsStream(DEFAULT_MUSES_TAGS_FILE)) {
            if (input == null) {
                throw new IllegalStateException("缺少系统标签文件 " + DEFAULT_MUSES_TAGS_FILE);
            }
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            ContextProperties defaults = mapper.readValue(input, ContextProperties.class);
            Set<String> system = defaults.getAllowedTags();
            if (system.isEmpty()) {
                throw new IllegalStateException("系统标签不能为空");
            }

            Set<String> all = new LinkedHashSet<>(system);
            Set<String> headers = new LinkedHashSet<>();
            List<ContextTag> merged = new ArrayList<>();
            for (String name : system) {
                merged.add(new ContextTag(name, null));
            }
            if (tags != null) {
                for (ContextTag tag : tags) {
                    String name = normalizeName(tag);
                    if (system.contains(name)) {
                        log.warn("自定义标签与系统标签重名，已忽略请求头配置 {}", name);
                    } else if (all.add(name)) {
                        headers.add(name);
                        merged.add(new ContextTag(name, tag.getTagValue()));
                    }
                }
            }
            tags = merged;
            allowedTags = Collections.unmodifiableSet(all);
            allowedHeaders = Collections.unmodifiableSet(headers);
            log.info("上下文标签初始化完成，系统标签 {}，自定义请求头 {}", system, headers);
        } catch (Exception ex) {
            throw new ContextException(ContextErrorCode.ZCXT001, ex);
        }
    }

    /**
     * 去除标签名两端空白并统一为小写。
     *
     * @param tag 上下文标签
     * @return 规范化后的标签名
     * @throws IllegalArgumentException 标签或标签名为空
     */
    private static String normalizeName(ContextTag tag) {
        if (tag == null || StringUtils.isBlank(tag.getTagName())) {
            throw new IllegalArgumentException("上下文标签名不能为空");
        }
        return tag.getTagName().trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Initializes deployment information.
     *
     * @throws SocketException if local IP lookup fails
     * @throws UnknownHostException if local IP lookup fails
     */
    private void initializeDeploy() throws SocketException, UnknownHostException {
        // JVM parameters have the highest priority.
        String deployArea = System.getProperty(JVM_DEPLOY_AREA);
        if (StringUtils.isNotBlank(deployArea)) {
            deploy.setDeployArea(deployArea);
        }

        String deployCenter = System.getProperty(JVM_DEPLOY_CENTER);
        if (StringUtils.isNotBlank(deployCenter)) {
            deploy.setDeployCenter(deployCenter);
        }

        String deployUnit = System.getProperty(JVM_DEPLOY_UNIT);
        if (StringUtils.isNotBlank(deployUnit)) {
            try {
                deploy.setDeployUnit(Integer.parseInt(deployUnit));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "JVM property [" + JVM_DEPLOY_UNIT + "] must be an integer: " + deployUnit, e);
            }
        }

        String deployIp = System.getProperty(JVM_DEPLOY_IP);
        if (StringUtils.isNotBlank(deployIp)) {
            deploy.setDeployIp(deployIp);
        }

        // If no JVM IP is configured, automatically obtain the local IP.
        if (StringUtils.isBlank(deploy.getDeployIp())) {
            String localIp = LocalHostUtils.getLocalIp();
            if (StringUtils.isBlank(localIp)) {
                throw new IllegalStateException("Cannot determine local deploy IP.");
            }
            deploy.setDeployIp(localIp);
        }
    }

    /**
     * Deployment information holder.
     */
    public static class Deploy {

        /** Deployment region */
        private String deployArea;

        /** Deployment center / room */
        private String deployCenter;

        /** Deployment server IP */
        private String deployIp;

        /** Deployment unit [0, 17] */
        private int deployUnit = 0;

        public String getDeployArea() {
            return deployArea;
        }

        public void setDeployArea(String deployArea) {
            this.deployArea = deployArea;
        }

        public String getDeployCenter() {
            return deployCenter;
        }

        public void setDeployCenter(String deployCenter) {
            this.deployCenter = deployCenter;
        }

        public String getDeployIp() {
            return deployIp;
        }

        public void setDeployIp(String deployIp) {
            this.deployIp = deployIp;
        }

        public int getDeployUnit() {
            return deployUnit;
        }

        /**
         * Sets deployment unit.
         *
         * @param deployUnit must be in range [0, 17]
         */
        public void setDeployUnit(int deployUnit) {
            final int maxIpCount = 17;
            if (deployUnit < 0 || deployUnit > maxIpCount) {
                throw new IllegalArgumentException("Deploy unit out of range [0, 17]: " + deployUnit);
            }
            this.deployUnit = deployUnit;
        }
    }
}
