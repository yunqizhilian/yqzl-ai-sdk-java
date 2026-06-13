package com.yunqizhilian.sdk;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 页面字段数据。
 *
 * <p>表示文档页面中识别出的单个字段或字段集合。由于不同文档类型
 * （银行回单、对账单、发票等）的字段结构不同，此类使用动态属性
 * 映射来兼容所有文档类型。</p>
 *
 * <p>可通过 {@link #get(String)} 方法按字段名获取值，或通过
 * {@link #getAllFields()} 获取所有字段。</p>
 *
 * <p>使用示例：</p>
 * <pre>{@code
 * PageData field = ...;
 * String payerName = field.getAsString("付款人名称");
 * String amount = field.getAsString("金额");
 *
 * // 遍历所有字段
 * for (Map.Entry<String, Object> entry : field.getAllFields().entrySet()) {
 *     System.out.println(entry.getKey() + " = " + entry.getValue());
 * }
 * }</pre>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageData {

    /**
     * 动态字段映射，存储所有识别出的字段名及对应的值。
     */
    private final Map<String, Object> fields = new LinkedHashMap<>();

    /**
     * 默认构造函数。
     */
    public PageData() {
    }

    /**
     * 动态属性的 setter，Jackson 反序列化时自动调用。
     *
     * @param key   字段名
     * @param value 字段值
     */
    @JsonAnySetter
    public void setField(String key, Object value) {
        fields.put(key, value);
    }

    /**
     * 动态属性的 getter，Jackson 序列化时自动调用。
     *
     * @return 所有字段的映射
     */
    @JsonAnyGetter
    public Map<String, Object> getAllFields() {
        return fields;
    }

    /**
     * 按字段名获取值。
     *
     * @param fieldName 字段名（如 "付款人名称"、"金额" 等）
     * @return 字段值，不存在时返回 null
     */
    public Object get(String fieldName) {
        return fields.get(fieldName);
    }

    /**
     * 按字段名获取字符串值。
     *
     * <p>若字段值为 null，返回 null；否则调用 {@code toString()} 转换。</p>
     *
     * @param fieldName 字段名
     * @return 字段字符串值，不存在或为 null 时返回 null
     */
    public String getAsString(String fieldName) {
        Object value = fields.get(fieldName);
        return value != null ? value.toString() : null;
    }

    /**
     * 判断是否包含指定字段。
     *
     * @param fieldName 字段名
     * @return 存在该字段时返回 true
     */
    public boolean containsField(String fieldName) {
        return fields.containsKey(fieldName);
    }

    /**
     * 获取字段总数。
     *
     * @return 字段数量
     */
    public int size() {
        return fields.size();
    }

    /**
     * 判断字段集合是否为空。
     *
     * @return 无字段时返回 true
     */
    public boolean isEmpty() {
        return fields.isEmpty();
    }

    @Override
    public String toString() {
        return "PageData{" +
                "fields=" + fields +
                '}';
    }
}
