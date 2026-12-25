package com.github.stazxr.zblog.log.domain.vo;

/** 小时统计。 */
public class LogTrendVo {
    /** 小时 */
    private Integer hourNo;

    /** 请求次数 */
    private Long requests;

    /** 失败次数 */
    private Long errors;

    /** @return 小时 */
    public Integer getHourNo() {
        return hourNo;
    }

    /** @param hourNo 小时 */
    public void setHourNo(Integer hourNo) {
        this.hourNo = hourNo;
    }

    /** @return 请求次数 */
    public Long getRequests() {
        return requests;
    }

    /** @param requests 请求次数 */
    public void setRequests(Long requests) {
        this.requests = requests;
    }

    /** @return 失败次数 */
    public Long getErrors() {
        return errors;
    }

    /** @param errors 失败次数 */
    public void setErrors(Long errors) {
        this.errors = errors;
    }
}
