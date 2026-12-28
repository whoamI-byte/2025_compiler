# SysY→MIPS 编译器（Java）

使用 Java 实现的 SysY 语言到 MIPS32 汇编的编译器课程设计项目。项目采用自定义的 LLVM 风格中间表示，不依赖 LLVM 或其他编译器框架。

## 功能概览

- **前端**：手写词法分析、递归下降语法分析，生成 AST，支持变量、常量、静态变量、一维数组、函数、条件与循环语句。
- **语义分析**：符号表与作用域管理，检查变量/函数定义、参数数量与类型、返回值、`const` 赋值等，并按行输出错误信息。
- **中间代码**：基于访问者模式生成类 LLVM IR，支持算术运算、比较、分支、循环、函数调用、数组寻址与全局数据。
- **MIPS32 后端**：生成 `.data`/`.text` 汇编，处理全局变量、字符串常量、栈帧、参数传递、寄存器保存与恢复、`getint`/`putint` 及 `printf` 输出。
- **优化**：当前主流程启用常量折叠、常量乘法简化、基本块合并、块内重复 Load 消除、块内死代码删除和简化寄存器分配。

## 项目结构

```text
src/
├── Compiler.java        # 程序入口
├── frontend/            # 词法分析、语法分析、AST 与错误收集
├── midend/              # 符号表、语义分析、自定义 IR 与代码生成
├── backend/             # MIPS32 汇编、寄存器与指令封装
└── optimize/            # 优化 Pass（含未启用的实验性代码）
```

## 运行方式

项目是 IntelliJ IDEA 的普通 Java 模块，无 Maven/Gradle 构建配置；`misc.xml` 中原环境为 JDK 22。

1. 用 IntelliJ IDEA 打开项目根目录，确认 JDK 已配置。
2. 将待编译的 SysY 源码写入根目录的 `testfile.txt`。
3. 运行 `src/Compiler.java` 的 `main` 方法，工作目录设为项目根目录。
4. 在项目根目录查看输出：

```text
error.txt           错误信息
symbol.txt          符号表
llvm_ir.txt         优化前的中间表示
llvm_optimize.txt   优化后的中间表示
mips.txt            MIPS32 汇编
```

> 说明：项目面向课程实验约定的 SysY 整型子集；`optimize/` 中的活跃变量分析、DAG 公共子表达式合并等仍属未接入主流程的实验代码。
