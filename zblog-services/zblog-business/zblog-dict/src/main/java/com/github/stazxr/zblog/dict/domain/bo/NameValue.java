package com.github.stazxr.zblog.dict.domain.bo;


import java.io.Serializable;

/**
 * 基于 {name: '', value: ''} 的数据格式
 *
 * @author SunTao
 * @since 2023-05-30
 */
public class NameValue implements Serializable {
    private static final long serialVersionUID = -2230068059662445016L;

    private String name;

    private Object value;

    public Object getValue() {
        if (Boolean.TRUE.toString().equals(value) || Boolean.FALSE.toString().equals(value)) {
            // boolean 适配
            return Boolean.valueOf((String) value);
        }
        try {
            // int 适配
            return Integer.valueOf((String) value);
        } catch (Exception ignored) { }
        try {
            // long 适配
            return Long.valueOf((String) value);
        } catch (Exception ignored) { }
        return String.valueOf(value);
    }

    @Override
    public String toString() {
        return "{'name': '" + name + "', value: '" + value.toString() + "'}";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public void setValue(Object value) {
        this.value = value;
    }
}
