package com.pas.apartment.filter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import org.springframework.web.util.HtmlUtils;

/**
 * XSS 防护：包装 HttpServletRequest，对请求参数进行 HTML 转义
 *
 * 工作原理：
 *   原始请求:  nickname=<script>alert('xss')</script>
 *   转义后:    nickname=&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;
 *   存入数据库和返回给前端时都是转义后的安全文本
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return clean(value);
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = clean(values[i]);
        }
        return result;
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        return clean(value);
    }

    /**
     * 对输入值进行 HTML 转义，防止 XSS 攻击
     * 使用 Spring 提供的 HtmlUtils，将特殊字符转为 HTML 实体：
     *   <  → &lt;
     *   >  → &gt;
     *   &  → &amp;
     *   "  → &quot;
     *   '  → &#39;
     */
    private String clean(String value) {
        if (value == null) {
            return null;
        }
        return HtmlUtils.htmlEscape(value);
    }
}
