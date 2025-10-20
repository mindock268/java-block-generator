package com.veap.block.utils;

import com.alibaba.fastjson2.JSONObject;
import org.codehaus.plexus.util.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlocklyGenerator {
    private static final Logger log = LoggerFactory.getLogger(BlocklyGenerator.class);

    public static String blockToCode(JSONObject code) {
        // 封装主请求 JSON
        JSONObject requestBody = new JSONObject();
        requestBody.put("blockJson", code);
        // 创建 HttpClient 实例
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 创建 POST 请求对象
            HttpPost httpPost = new HttpPost("http://localhost:3000/generate");
            // 设置请求头
            httpPost.setHeader("Content-Type", "application/json");
            // 设置请求体（转换为字符串）
            StringEntity requestEntity = new StringEntity(requestBody.toString(), "UTF-8");
            httpPost.setEntity(requestEntity);
            // 执行请求并获取响应
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                // 获取响应状态码
                int statusCode = response.getStatusLine().getStatusCode();
                log.info(String.format("积木json生成代码运行状态：{}", statusCode));
                // 提取响应内容
                HttpEntity responseEntity = response.getEntity();
                if (responseEntity != null) {
                    String codeJson = EntityUtils.toString(responseEntity, "UTF-8");
                    JSONObject jsonObject = JSONObject.parseObject(codeJson);
                    return jsonObject.getString("code");
                }
            }
        } catch (Exception e) {
            log.error(String.format("积木json生成代码失败，积木源码：\r\n{}", JSONObject.toJSONString(code)), e);
        }
        return null;
    }
}
