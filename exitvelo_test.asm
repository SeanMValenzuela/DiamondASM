ADDI $t0,$zero,98
STORE_STAT $t0, 0($gp)
ADDI $t0,$zero,104
STORE_STAT $t0, 4($gp)
ADDI $t0,$zero,91
STORE_STAT $t0, 8($gp)
ADDI $t0,$zero,107
STORE_STAT $t0, 12($gp)
ADDI $t0,$zero,95
STORE_STAT $t0, 16($gp)

ADDI $t1,$gp,0
ADDI $t2,$zero,0
ADDI $t3,$zero,0
ADDI $t4,$zero,5
ADDI $t5,$zero,0
loop:
LOAD_STAT $t6, 0($t1)
ADD $t2,$t2,$t6
SLT $t7,$t5,$t6
BEQ $t7,$zero,skip
ADD $t5,$t6,$zero
skip:
ADDI $t1,$t1,4
ADDI $t3,$t3,1
BNE $t3,$t4,loop
DIV $t8,$t2,$t4
END