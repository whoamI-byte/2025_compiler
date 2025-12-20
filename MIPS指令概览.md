MIPS常用指令可以分为几大类，以下是最核心和常用的指令：

## **1. 算术运算指令**

### **基本算术**
```mips
add $t0, $t1, $t2     # 加法：$t0 = $t1 + $t2
sub $t0, $t1, $t2     # 减法：$t0 = $t1 - $t2
addi $t0, $t1, 100    # 加立即数：$t0 = $t1 + 100
```

### **乘法/除法**
```mips
mult $t0, $t1         # 乘法：Hi,Lo = $t0 × $t1
div $t0, $t1          # 除法：$t0 ÷ $t1，商在Lo，余数在Hi
mflo $t0              # 从Lo寄存器读取到$t0
mfhi $t1              # 从Hi寄存器读取到$t1
```

## **2. 逻辑运算指令**
```mips
and $t0, $t1, $t2     # 按位与
or  $t0, $t1, $t2     # 按位或
xor $t0, $t1, $t2     # 按位异或
nor $t0, $t1, $t2     # 按位或非
andi $t0, $t1, 0xFF   # 与立即数
ori  $t0, $t1, 0xFF   # 或立即数
```

## **3. 移位指令**
```mips
sll $t0, $t1, 2       # 逻辑左移2位：$t0 = $t1 << 2
srl $t0, $t1, 2       # 逻辑右移2位：$t0 = $t1 >> 2（无符号）
sra $t0, $t1, 2       # 算术右移2位：$t0 = $t1 >> 2（有符号）
```

## **4. 数据传送指令**

### **加载指令**
```mips
lw $t0, 100($t1)      # 从内存加载字：$t0 = Mem[$t1 + 100]
lh $t0, 100($t1)      # 加载半字（有符号扩展）
lhu $t0, 100($t1)     # 加载半字（无符号扩展）
lb $t0, 100($t1)      # 加载字节（有符号扩展）
lbu $t0, 100($t1)     # 加载字节（无符号扩展）
la $t0, label         # 加载地址：$t0 = label的地址
lui $t0, 0x1000       # 加载到高半字：$t0 = 0x1000 << 16
```

### **存储指令**
```mips
sw $t0, 100($t1)      # 存储字：Mem[$t1 + 100] = $t0
sh $t0, 100($t1)      # 存储半字
sb $t0, 100($t1)      # 存储字节
```

## **5. 分支跳转指令**

### **条件分支**
```mips
beq $t0, $t1, label   # 相等则跳转：if ($t0 == $t1) goto label
bne $t0, $t1, label   # 不相等则跳转：if ($t0 != $t1) goto label
blez $t0, label       # 小于等于0则跳转：if ($t0 <= 0) goto label
bgtz $t0, label       # 大于0则跳转：if ($t0 > 0) goto label
bltz $t0, label       # 小于0则跳转：if ($t0 < 0) goto label
bgez $t0, label       # 大于等于0则跳转：if ($t0 >= 0) goto label
```

### **比较+分支**
```mips
slt $t0, $t1, $t2     # 置小于：if ($t1 < $t2) $t0 = 1 else $t0 = 0
slti $t0, $t1, 100    # 与立即数比较：if ($t1 < 100) $t0 = 1 else $t0 = 0
sltu $t0, $t1, $t2    # 无符号比较
```

### **跳转指令**
```mips
j label               # 无条件跳转：goto label
jal label             # 跳转并链接：$ra = PC+4; goto label（用于函数调用）
jr $ra                # 跳转到寄存器地址：goto $ra（用于函数返回）
jalr $t0              # 跳转并链接到寄存器地址
```

## **6. 系统调用指令**
```mips
syscall               # 系统调用（根据$v0的值执行不同功能）
```

## **常用伪指令（由汇编器转换）**

### **数据传输**
```mips
move $t0, $t1         # 复制寄存器：$t0 = $t1（实际是add $t0, $t1, $0）
li $t0, 100           # 加载立即数：$t0 = 100
li $t0, 0x12345678    # 大立即数（转换为lui+ori）
la $t0, label         # 加载地址：$t0 = &label
```

### **条件分支**
```mips
blt $t0, $t1, label   # 小于则跳转（实际是slt + bne）
bgt $t0, $t1, label   # 大于则跳转
ble $t0, $t1, label   # 小于等于则跳转
bge $t0, $t1, label   # 大于等于则跳转
```

## **7. 栈操作模式**

### **函数调用惯例**
```mips
# 函数序言
subu $sp, $sp, 32     # 分配栈帧
sw $ra, 28($sp)       # 保存返回地址
sw $fp, 24($sp)       # 保存帧指针
addiu $fp, $sp, 32    # 设置新帧指针

# 函数结尾
lw $ra, 28($sp)       # 恢复返回地址
lw $fp, 24($sp)       # 恢复帧指针
addiu $sp, $sp, 32    # 释放栈帧
jr $ra                # 返回
```

## **实际编程示例**

### **条件语句翻译**
```mips
# C: if (a == b) x = 10; else x = 20;
lw $t0, a
lw $t1, b
bne $t0, $t1, else
li $t2, 10
j endif
else:
    li $t2, 20
endif:
sw $t2, x
```

### **循环翻译**
```mips
# C: for (i=0; i<10; i++) { sum += i; }
li $t0, 0          # i = 0
li $t1, 0          # sum = 0
loop:
    bge $t0, 10, end_loop
    add $t1, $t1, $t0
    addi $t0, $t0, 1
    j loop
end_loop:
sw $t1, sum
```

## **寄存器使用约定**

| 寄存器 | 别名 | 用途 |
|--------|------|------|
| $0 | $zero | 永远为0 |
| $1 | $at | 汇编器临时寄存器 |
| $2-$3 | $v0-$v1 | 函数返回值 |
| $4-$7 | $a0-$a3 | 函数参数 |
| $8-$15 | $t0-$t7 | 临时寄存器（调用者保存） |
| $16-$23 | $s0-$s7 | 保存寄存器（被调用者保存） |
| $24-$25 | $t8-$t9 | 更多临时寄存器 |
| $26-$27 | $k0-$k1 | 内核使用 |
| $28 | $gp | 全局指针 |
| $29 | $sp | 栈指针 |
| $30 | $fp | 帧指针 |
| $31 | $ra | 返回地址 |

## **MIPS指令格式**

```mips
# R型指令（寄存器操作）
add $rd, $rs, $rt    # opcode=0, rs, rt, rd, shamt=0, funct=32

# I型指令（立即数/访存）
addi $rt, $rs, imm   # opcode=8, rs, rt, immediate
lw $rt, offset($rs)  # opcode=35, rs, rt, offset

# J型指令（跳转）
j target             # opcode=2, target address
```

## **编译器开发中最常用的**

对于Sysy编译器，你主要会用到：

1. **算术指令**：`add`, `sub`, `mul`, `div`
2. **逻辑指令**：`and`, `or`, `sll`, `sra`
3. **访存指令**：`lw`, `sw`, `lb`, `sb`
4. **控制流指令**：`beq`, `bne`, `j`, `jal`, `jr`
5. **伪指令**：`li`, `la`, `move`

这些指令足够覆盖大部分Sysy语言特性的实现。