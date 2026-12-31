package com.github.stazxr.zblog.governance.domain.vo;

/** 日志归档文件 */
public class LogArchiveVo {
    /** 文件名 */
    private String name;

    /** 压缩字节数 */
    private long size;

    /** 创建时间戳 */
    private long time;

    /** @return 文件名 */
    public String getName() {
        return name;
    }

    /** @param name 文件名 */
    public void setName(String name) {
        this.name = name;
    }

    /** @return 压缩字节数 */
    public long getSize() {
        return size;
    }

    /** @param size 压缩字节数 */
    public void setSize(long size) {
        this.size = size;
    }

    /** @return 创建时间戳 */
    public long getTime() {
        return time;
    }

    /** @param time 创建时间戳 */
    public void setTime(long time) {
        this.time = time;
    }

    /** 对象备份状态 */
    private String remote;

    /** @return 对象备份状态 */
    public String getRemote() {
        return remote;
    }

    /** @param remote 对象备份状态 */
    public void setRemote(String remote) {
        this.remote = remote;
    }

    /** 归档节点 */
    private String node;

    /** @return 归档节点 */
    public String getNode() {
        return node;
    }

    /** @param node 归档节点 */
    public void setNode(String node) {
        this.node = node;
    }
}
