package com.github.stazxr.zblog.log.domain.vo;

/** 分区统计。 */
public class LogPartitionVo {
    /** 分区名称 */
    private String part;

    /** 估算行数 */
    private Long estimate;

    /** @return 分区名称 */
    public String getPart() {
        return part;
    }

    /** @param part 分区名称 */
    public void setPart(String part) {
        this.part = part;
    }

    /** @return 估算行数 */
    public Long getEstimate() {
        return estimate;
    }

    /** @param estimate 估算行数 */
    public void setEstimate(Long estimate) {
        this.estimate = estimate;
    }
}
