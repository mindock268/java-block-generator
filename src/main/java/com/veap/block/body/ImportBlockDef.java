package com.veap.block.body;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.Name;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ImportBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ImportBlockDef.class);

    public ImportBlockDef() {
        super();
        super.setType("importBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown", "annotationCode"),
                new BlockCom("field_input", "annotationValue"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(ImportDeclaration.class.getSimpleName(), ImportBlockDef.class.getName(), null, null, null);
    }


    @Override
    public JSONObject buildFields(Node node) {
        if (node instanceof ImportDeclaration) {
            JSONObject blockFields = new JSONObject();
            ImportDeclaration packageDeclaration = (ImportDeclaration) node;
            blockFields.put("name", packageDeclaration.getName().asString());
            return blockFields;
        } else {
            return super.buildFields(node);
        }
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (node instanceof ImportDeclaration && (child instanceof Name)) {
            return true;
        }
        return false;
    }

}
