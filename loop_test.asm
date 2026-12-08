ADDI $t4,$zero,10
STORE_STAT $t4, 0($gp)
ADDI $t4,$zero,20
STORE_STAT $t4, 4($gp)
ADDI $t4,$zero,30
STORE_STAT $t4, 8($gp)

ADDI $t0,$gp,0
ADDI $t1,$zero,0
ADDI $t2,$zero,0
ADDI $t3,$zero,3
loop:
LOAD_STAT $t5, 0($t0)
ADD $t1,$t1,$t5
ADDI $t0,$t0,4
ADDI $t2,$t2,1
BNE $t2,$t3,loop
END
