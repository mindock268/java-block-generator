package com.veap.block.body;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.expr.Name;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PackageBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(PackageBlockDef.class);

    public PackageBlockDef() {
        super();
        super.setType("packageBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown", "annotationCode"),
                new BlockCom("field_input", "annotationValue"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(PackageDeclaration.class.getSimpleName(), PackageBlockDef.class.getName(), null, null, null);

    }


    @Override
    public JSONObject buildFields(Node node) {
        if (node instanceof PackageDeclaration) {
            JSONObject blockFields = new JSONObject();
            PackageDeclaration packageDeclaration = (PackageDeclaration) node;
            blockFields.put("name", packageDeclaration.getName().asString());
            return blockFields;
        } else {
            return super.buildFields(node);
        }
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (node instanceof PackageDeclaration && (child instanceof Name)) {
            return true;
        }
        return false;
    }
}
