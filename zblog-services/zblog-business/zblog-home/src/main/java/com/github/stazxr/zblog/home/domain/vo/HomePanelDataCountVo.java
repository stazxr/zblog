package com.github.stazxr.zblog.home.domain.vo;


/**
 * 首页面板数量统计（访问量，评论数等）
 *
 * @author SunTao
 * @since 2022-07-19
 */
public class HomePanelDataCountVo {
    /**
     * 浏览量，当用户打开一个网页并加载完成时，会被计为一个页面浏览量
     */
    private int pv;

    /**
     * 独立访客，访问网站的唯一用户数量，每个用户只被计为一个独立访客。
     */
    private int uv;

    /**
     * 用户数，注册的系统用户数
     */
    private int uu;

    /**
     * 阅读量，文章访问量
     */
    private int av;

    public int getPv() {
        return pv;
    }

    public void setPv(int pv) {
        this.pv = pv;
    }

    public int getUv() {
        return uv;
    }

    public void setUv(int uv) {
        this.uv = uv;
    }

    public int getUu() {
        return uu;
    }

    public void setUu(int uu) {
        this.uu = uu;
    }

    public int getAv() {
        return av;
    }

    public void setAv(int av) {
        this.av = av;
    }
}
