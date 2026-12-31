package com.github.stazxr.zblog.monitor.domain.bo;


import java.io.Serializable;
import java.util.List;

/**
 * 主机信息
 *
 * @author SunTao
 * @since 2021-09-05
 */
public class HostData implements Serializable {
    private static final long serialVersionUID = -1604581414339962607L;

    /**
     * 系统信息
     */
    private Sys sys;

    /**
     * 处理器信息
     */
    private Cpu cpu;

    /**
     * 内存信息
     */
    private Memory memory;

    /**
     * JVM信息
     */
    private Jvm jvm;

    /**
     * 交换区信息
     */
    private Swap swap;

    /**
     * 文件系统
     */
    private List<SysFile> sysFiles;

    /**
     * 数据产生时间
     */
    private String time;

    public static class Sys {
        /**
         * 操作系统
         */
        private String os;

        /**
         * 运行时间
         */
        private String runtime;

        /**
         * 服务器IP
         */
        private String serverIp;

        public String getOs() {
            return os;
        }

        public void setOs(String os) {
            this.os = os;
        }

        public String getRuntime() {
            return runtime;
        }

        public void setRuntime(String runtime) {
            this.runtime = runtime;
        }

        public String getServerIp() {
            return serverIp;
        }

        public void setServerIp(String serverIp) {
            this.serverIp = serverIp;
        }
    }

    public static class Cpu {
        /**
         * 名称
         */
        private String name;

        /**
         * 物理CPU
         */
        private int packageNum;

        /**
         * 物理核
         */
        private int coreNum;

        /**
         * 逻辑CPU
         */
        private int logicNum;

        /**
         * CPU使用率
         */
        private String used;

        /**
         * CPU空闲率
         */
        private String free;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getPackageNum() {
            return packageNum;
        }

        public void setPackageNum(int packageNum) {
            this.packageNum = packageNum;
        }

        public int getCoreNum() {
            return coreNum;
        }

        public void setCoreNum(int coreNum) {
            this.coreNum = coreNum;
        }

        public int getLogicNum() {
            return logicNum;
        }

        public void setLogicNum(int logicNum) {
            this.logicNum = logicNum;
        }

        public String getUsed() {
            return used;
        }

        public void setUsed(String used) {
            this.used = used;
        }

        public String getFree() {
            return free;
        }

        public void setFree(String free) {
            this.free = free;
        }
    }

    public static class Memory {
        /**
         * 内存总量
         */
        private String total;

        /**
         * 剩余内存
         */
        private String available;

        /**
         * 已用内存
         */
        private String used;

        /**
         * 使用率
         */
        private String usageRate;

        public String getTotal() {
            return total;
        }

        public void setTotal(String total) {
            this.total = total;
        }

        public String getAvailable() {
            return available;
        }

        public void setAvailable(String available) {
            this.available = available;
        }

        public String getUsed() {
            return used;
        }

        public void setUsed(String used) {
            this.used = used;
        }

        public String getUsageRate() {
            return usageRate;
        }

        public void setUsageRate(String usageRate) {
            this.usageRate = usageRate;
        }
    }

    public static class Jvm {
        /**
         * 最大内存
         */
        private String max;

        /**
         * 内存总量
         */
        private String total;

        /**
         * 剩余内存
         */
        private String available;

        /**
         * 已用内存
         */
        private String used;

        /**
         * 使用率
         */
        private String usageRate;

        public String getMax() {
            return max;
        }

        public void setMax(String max) {
            this.max = max;
        }

        public String getTotal() {
            return total;
        }

        public void setTotal(String total) {
            this.total = total;
        }

        public String getAvailable() {
            return available;
        }

        public void setAvailable(String available) {
            this.available = available;
        }

        public String getUsed() {
            return used;
        }

        public void setUsed(String used) {
            this.used = used;
        }

        public String getUsageRate() {
            return usageRate;
        }

        public void setUsageRate(String usageRate) {
            this.usageRate = usageRate;
        }
    }

    public static class Swap {
        /**
         * 内存总量
         */
        private String total;

        /**
         * 剩余内存
         */
        private String available;

        /**
         * 已用内存
         */
        private String used;

        /**
         * 使用率
         */
        private String usageRate;

        public String getTotal() {
            return total;
        }

        public void setTotal(String total) {
            this.total = total;
        }

        public String getAvailable() {
            return available;
        }

        public void setAvailable(String available) {
            this.available = available;
        }

        public String getUsed() {
            return used;
        }

        public void setUsed(String used) {
            this.used = used;
        }

        public String getUsageRate() {
            return usageRate;
        }

        public void setUsageRate(String usageRate) {
            this.usageRate = usageRate;
        }
    }

    public static class SysFile {
        /**
         * 盘符路径
         */
        private String dirName;

        /**
         * 盘符类型
         */
        private String sysTypeName;

        /**
         * 文件类型
         */
        private String typeName;

        /**
         * 总大小
         */
        private String total;

        /**
         * 剩余大小
         */
        private String free;

        /**
         * 已经使用量
         */
        private String used;

        /**
         * 资源的使用率
         */
        private String usage;

        public String getDirName() {
            return dirName;
        }

        public void setDirName(String dirName) {
            this.dirName = dirName;
        }

        public String getSysTypeName() {
            return sysTypeName;
        }

        public void setSysTypeName(String sysTypeName) {
            this.sysTypeName = sysTypeName;
        }

        public String getTypeName() {
            return typeName;
        }

        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }

        public String getTotal() {
            return total;
        }

        public void setTotal(String total) {
            this.total = total;
        }

        public String getFree() {
            return free;
        }

        public void setFree(String free) {
            this.free = free;
        }

        public String getUsed() {
            return used;
        }

        public void setUsed(String used) {
            this.used = used;
        }

        public String getUsage() {
            return usage;
        }

        public void setUsage(String usage) {
            this.usage = usage;
        }
    }

    public Sys getSys() {
        return sys;
    }

    public void setSys(Sys sys) {
        this.sys = sys;
    }

    public Cpu getCpu() {
        return cpu;
    }

    public void setCpu(Cpu cpu) {
        this.cpu = cpu;
    }

    public Memory getMemory() {
        return memory;
    }

    public void setMemory(Memory memory) {
        this.memory = memory;
    }

    public Jvm getJvm() {
        return jvm;
    }

    public void setJvm(Jvm jvm) {
        this.jvm = jvm;
    }

    public Swap getSwap() {
        return swap;
    }

    public void setSwap(Swap swap) {
        this.swap = swap;
    }

    public List<SysFile> getSysFiles() {
        return sysFiles;
    }

    public void setSysFiles(List<SysFile> sysFiles) {
        this.sysFiles = sysFiles;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
