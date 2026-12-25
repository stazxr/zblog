package com.github.stazxr.zblog.log.domain.vo;

/** 按权限加载的日志详情。 */
public class LogDetailVo {
    /** 请求参数 */
    private String requestParam;

    /** 响应内容 */
    private String requestResult;

    /** 执行消息 */
    private String message;

    /** 异常堆栈 */
    private String stack;

    /** @return 请求参数 */
    public String getRequestParam() {
        return requestParam;
    }

    /** @param requestParam 请求参数 */
    public void setRequestParam(String requestParam) {
        this.requestParam = requestParam;
    }

    /** @return 响应内容 */
    public String getRequestResult() {
        return requestResult;
    }

    /** @param requestResult 响应内容 */
    public void setRequestResult(String requestResult) {
        this.requestResult = requestResult;
    }

    /** @return 执行消息 */
    public String getMessage() {
        return message;
    }

    /** @param message 执行消息 */
    public void setMessage(String message) {
        this.message = message;
    }

    /** @return 异常堆栈 */
    public String getStack() {
        return stack;
    }

    /** @param stack 异常堆栈 */
    public void setStack(String stack) {
        this.stack = stack;
    }
}
