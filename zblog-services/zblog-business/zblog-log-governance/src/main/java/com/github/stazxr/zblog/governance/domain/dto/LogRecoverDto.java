package com.github.stazxr.zblog.governance.domain.dto;

/** 归档恢复或补偿操作 */
public class LogRecoverDto {
    /** 文件名 */
    private String name;

    /** 开始日期 */
    private String start;

    /** 结束日期 */
    private String end;

    /** 节点标识 */
    private String node;

    /** @return 文件名 */
    public String getName() {
        return name;
    }

    /** @param name 文件名 */
    public void setName(String name) {
        this.name = name;
    }

    /** @return 开始日期 */
    public String getStart() {
        return start;
    }

    /** @param start 开始日期 */
    public void setStart(String start) {
        this.start = start;
    }

    /** @return 结束日期 */
    public String getEnd() {
        return end;
    }

    /** @param end 结束日期 */
    public void setEnd(String end) {
        this.end = end;
    }

    /** @return 节点标识 */
    public String getNode() {
        return node;
    }

    /** @param node 节点标识 */
    public void setNode(String node) {
        this.node = node;
    }

    /** 是否读取远端副本 */
    private boolean remote;

    /** @return 是否读取远端副本 */
    public boolean getRemote() {
        return remote;
    }

    /** @param remote 是否读取远端副本 */
    public void setRemote(boolean remote) {
        this.remote = remote;
    }
}
