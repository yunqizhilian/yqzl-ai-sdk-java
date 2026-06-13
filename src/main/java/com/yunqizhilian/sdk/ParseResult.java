package com.yunqizhilian.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 单页解析结果。
 *
 * <p>表示文档中某一页的解析数据，包含页码索引及该页中识别出的所有字段数据。</p>
 *
 * <p>JSON 结构示例：</p>
 * <pre>{@code
 * {
 *   "page_index": 1,
 *   "page_data": [
 *     { "field_name": "付款人", "field_value": "张三", ... },
 *     { "field_name": "金额",   "field_value": "1000.00", ... }
 *   ]
 * }
 * }</pre>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParseResult {

    @JsonProperty("page_index")
    private int pageIndex;

    @JsonProperty("page_data")
    private List<PageData> pageData;

    /**
     * 默认构造函数（Jackson 反序列化使用）。
     */
    public ParseResult() {
    }

    /**
     * 获取页码索引（从 1 开始）。
     *
     * @return 页码索引
     */
    public int getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    /**
     * 获取该页识别出的所有字段数据列表。
     *
     * @return 字段数据列表
     */
    public List<PageData> getPageData() {
        return pageData;
    }

    public void setPageData(List<PageData> pageData) {
        this.pageData = pageData;
    }

    /**
     * 获取该页中字段数据的数量。
     *
     * @return 字段数量，若 pageData 为 null 则返回 0
     */
    public int getFieldCount() {
        return pageData != null ? pageData.size() : 0;
    }

    @Override
    public String toString() {
        return "ParseResult{" +
                "pageIndex=" + pageIndex +
                ", fieldCount=" + getFieldCount() +
                ", pageData=" + pageData +
                '}';
    }
}
