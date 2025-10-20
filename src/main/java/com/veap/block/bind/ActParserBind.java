package com.veap.block.bind;

/**
 * act节点与block实例类映射关系注册中心
 * 1，根据act节点查找映射的block实例类；
 * 2，获取act节点绑定的block的属性清单、子积木清单；
 * 3，校验属性为积木的属性，还是子积木；
 */
public interface ActParserBind {

    /**
     * 常量初始化act节点与block积木编码的映射关系
     * 初始化说明：
     * 1，JsonObject对象的key为act节点类的名称；
     * 2，JsonObject对象的值的结构为：
     * value=实例化积木类的名称；
     * param=积木作为参数注入上级的参数名称；
     * <p>
     * fields=act节点类属性名称  =  block积木的参数名称；
     * statements=act节点类名称  =  block积木的参数名称；
     *
     * 映射关系说明：
     * 1，存在多个act节点类，映射为一个积木；
     * 2，存在一个act节点类，需根据条件不同，映射为不同积木；
     * 解决说明：
     * 1，每一个act节点类独立映射为一个积木类；
     * 2，act节点类映射的积木配置为数组；
     *
     */
    public void bind();

}
