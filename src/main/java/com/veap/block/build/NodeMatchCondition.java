package com.veap.block.build;

import com.github.javaparser.ast.Node;

public interface NodeMatchCondition {

    /**
     * 构造同一个NODE下不同参数绑定相同NODE类型的区分条件
     * 汇总当前待处理的act节点的属性信息
     *
     * 逻辑说明：
     * 1，如果当前节点为空，返回null；
     * 2，如果当前节点的上级节点不存在，返回节点的类名称；
     * 3，如果当前节点的上级节点存在，具体返回逻辑由对应实现类实现；
     *
     * 配置关键点：
     * 1，该实现类返回的匹配条件务必与BindUtil.buildCondition("scopeName", true, "scope","*")绑定配置conditions的key一致，否则将无法实现正确匹配
     * 举例：
     * fieldsJson.put("scope", "*");
     * BindUtil.buildCondition("scopeName", true, "scope","*") scope为conditions的条件key，在buildCondition中要在属于正确的属性时，传入条件参数：scope
     * 2，scope条件key为自定义的任意字符串，但请不要与内置关键字：type冲突
     *
     * @param node 待处理的act节点对象
     * @return null或节点类名称
     */
    public Object buildCondition(Node node);


}
