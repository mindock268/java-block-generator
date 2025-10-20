
# java-block-generator


[![License](https://img.shields.io/github/license/mindock268/java-block-generator)](LICENSE)
[![Build Status](https://github.com/mindock268/java-block-generator/actions/workflows/build.yml/badge.svg)](https://github.com/mindock268/java-block-generator/actions)
[![Java](https://img.shields.io/badge/java-11%2B%20%7C%2021-blue)](https://www.oracle.com/java/technologies/downloads/)
[![Release](https://img.shields.io/github/v/release/mindock268/java-block-generator)](https://github.com/mindock268/java-block-generator/releases)
[![Issues](https://img.shields.io/github/issues/mindock268/java-block-generator)](https://github.com/mindock268/java-block-generator/issues)
[![PRs](https://img.shields.io/github/issues-pr/mindock268/java-block-generator)](https://github.com/mindock268/java-block-generator/pulls)
[![Stars](https://img.shields.io/github/stars/mindock268/java-block-generator?style=social)](https://github.com/mindock268/java-block-generator/stargazers)

> 项目地址：[https://github.com/mindock268/java-block-generator](https://github.com/mindock268/java-block-generator)


## 项目简介

**java-block-generator** 是一个创新的 Java 工具包，支持 Java 源码与 Google Blockly 积木的双向转换。依托 Google JavaParser，项目可将任意 Java 源码智能解析为 Blockly 积木结构，同时也能将积木结构还原为标准 Java 源码。该能力极大提升了 Java 代码的可视化、交互式编程体验，助力低代码平台、教学、代码分析、代码生成等多种场景。


## 项目亮点

- � **源码与积木的双向转换**：不仅支持将 Java 源码解析为 Blockly 积木，还支持将积木结构还原为 Java 源码，真正实现可视化与代码的无缝衔接。
- �🚀 **自动解析任意 Java 源码**：支持类、方法、属性、表达式等多种语法结构，覆盖主流 Java 语法。
- 🧩 **智能映射为 Blockly 积木**：通过灵活的绑定机制，将 AST 节点转化为可视化积木，支持自定义扩展。
- 🛠️ **积木还原源码能力**：支持将 Blockly 积木结构自动生成标准 Java 源码，便于低代码平台与传统开发协同。
- 🔄 **支持自定义扩展**：可通过配置或编码方式注册/卸载/替换积木映射规则，满足多样化需求。
- 📦 **易集成、易扩展**：适用于低代码平台、代码可视化、教学工具、代码生成器等多种应用场景。
- 💡 **高性能、可递归处理复杂结构**：支持递归解析、条件映射、属性/子积木自动处理，适配复杂项目结构。


## 主要功能

- **Java 源码解析为积木**：自动扫描并解析 Java 源码文件，生成 AST 并映射为 Blockly 积木结构。
- **积木结构还原为源码**：支持将 Blockly 积木结构自动生成标准 Java 源码，实现可视化与代码的互通。
- **积木生成与扩展**：将 AST 节点映射为 Blockly 积木，支持单一/多条件映射，支持自定义扩展。
- **自定义绑定机制**：通过 `BindUtil.registerBind` 注册映射规则，支持 JSON 配置与编码扩展，灵活适配不同业务需求。
- **属性与子积木处理**：灵活处理节点属性与子节点，支持自动与手动扩展，适配复杂语法结构。
- **结果合并与排序**：支持积木 JSON 结构的合并与排序，便于前端渲染与交互。
- **高性能递归处理**：支持复杂项目结构的递归解析与还原，适合大规模代码库。


## 使用场景

- 低代码/可视化编程平台：通过积木拖拽生成 Java 源码，或将源码可视化为积木，提升开发效率。
- Java 教学与代码演示：将复杂 Java 语法结构可视化，便于教学与演示。
- 代码结构分析与重构：通过 AST 与积木结构分析源码，辅助代码重构与优化。
- 自动化 API 文档生成：通过源码解析与积木映射，自动生成可视化 API 文档。
- 代码片段可视化展示：将关键代码片段转化为积木，便于展示与交互。
- 代码生成器与辅助开发工具：积木生成源码，辅助低代码平台与自动化开发。

## 安装与集成

### 方式一：源码集成

1. 克隆项目源码
    ```shell
    git clone https://github.com/mindock268/java-block-generator.git
    ```
2. 导入到您的 Java 项目中，确保依赖 JavaParser 和 fastjson2。

### 方式二：Maven 依赖（如已发布到中央仓库）

```xml
<dependency>
		<groupId>com.veap</groupId>
		<artifactId>java-block-generator</artifactId>
		<version>最新版本</version>
</dependency>
```

> 如未发布到中央仓库，可采用源码集成方式。


## 快速开始

1. **环境要求**：Java 11 及以上，推荐 Java 21
2. **依赖安装**：请确保已安装 [Google JavaParser](https://javaparser.org/) 和 [Google Blockly](https://developers.google.com/blockly)
3. **示例代码**：

```java
// 解析源码为积木
List<JSONObject> blocks = BlockGenerator.parserClassBlock(new File("YourJavaFile.java"));
// 或解析源码字符串
        List<JSONObject> blocks = BlockGenerator.parserClassBlock("public class Demo { ... }");

// 积木结构还原为源码（示例，具体接口请参考 BlockGenerator 相关方法）
        String javaCode = BlockGenerator.blockToJavaCode(blockJson);
```

## 积木映射规则示例

- 单一映射：
  ```java
  BindUtil.registerBind("MethodDeclaration", "MethodDeclarationBlockDef");
  ```
- 多条件映射：
  ```java
  BindUtil.registerBind("MethodDeclaration", blockClass, fieldsStream, statementsStream, conditionJson);
  ```

## 贡献指南

欢迎提交 Issue、PR 或建议！请遵循 [贡献规范](CONTRIBUTING.md)。

- Fork 本仓库，提交您的改进
- 提交 Issue 反馈 bug 或建议
- 欢迎参与文档完善与功能扩展

## 许可证

本项目采用 MIT 许可证，详见 [LICENSE](LICENSE)。

## 联系与交流

- 作者：mindock268
- 项目地址：[https://github.com/mindock268/java-block-generator](https://github.com/mindock268/java-block-generator)
- Issues & PR：欢迎在 GitHub 提交
- 邮箱：mindock@126.com

## 社区与支持

- 欢迎 Star、Fork 支持项目发展
- 有任何问题或建议，欢迎在 Issues 区留言
- 期待您的加入，共同推动 Java 可视化编程创新

---

> **让 Java 代码可视化，助力低代码创新！Star & Fork 支持我们吧！**

---
