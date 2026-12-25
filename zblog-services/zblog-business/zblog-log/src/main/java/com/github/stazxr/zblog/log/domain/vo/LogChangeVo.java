package com.github.stazxr.zblog.log.domain.vo;

/** 配置保存或清理操作的执行结果。 */
public class LogChangeVo {
    /** 策略版本 */
    private Integer version;

    /** 实际清理条数 */
    private Integer removed;

    /** @return 策略版本 */
    public Integer getVersion() {
        return version;
    }

    /** @param version 策略版本 */
    public void setVersion(Integer version) {
        this.version = version;
    }

    /** @return 实际清理条数 */
    public Integer getRemoved() {
        return removed;
    }

    /** @param removed 实际清理条数 */
    public void setRemoved(Integer removed) {
        this.removed = removed;
    }

    /** 恢复条数 */
    private Integer restored;

    /** @return 恢复条数 */
    public Integer getRestored() {
        return restored;
    }

    /** @param restored 恢复条数 */
    public void setRestored(Integer restored) {
        this.restored = restored;
    }

    /** 重复跳过条数 */
    private Integer skipped;

    /** @return 重复跳过条数 */
    public Integer getSkipped() {
        return skipped;
    }

    /** @param skipped 重复跳过条数 */
    public void setSkipped(Integer skipped) {
        this.skipped = skipped;
    }
}
