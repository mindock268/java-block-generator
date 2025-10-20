package com.veap.block.utils;

import com.alibaba.fastjson2.JSONObject;

import java.util.Map;

public class JSONMergeUtil {

    /**
     * 将2个JSONOBJECT对象合并
     * @param source
     * @param target
     * @return
     */
    public static JSONObject merge(JSONObject source, JSONObject target) {
        if (source == null) return target;
        if (target == null) return source;

        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof JSONObject && target.get(key) instanceof JSONObject) {
                // 递归合并嵌套的 JSONObject
                target.put(key, merge((JSONObject) value, (JSONObject) target.get(key)));
            } else {
                // 覆盖或新增字段
                target.put(key, value);
            }
        }
        return target;
    }




}
