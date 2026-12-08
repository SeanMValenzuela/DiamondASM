# Player records: hits at 0, at-bats at 4; each player is 8 bytes
LOAD_HITS $t0,125
LOAD_ABS $t1,400
STORE_STAT $t0, 0($gp)
STORE_STAT $t1, 4($gp)

LOAD_HITS $t0,90
LOAD_ABS $t1,300
STORE_STAT $t0, 8($gp)
STORE_STAT $t1, 12($gp)

LOAD_HITS $t0,60
LOAD_ABS $t1,200
STORE_STAT $t0, 16($gp)
STORE_STAT $t1, 20($gp)

ADDI $t2,$gp,0
ADDI $t3,$zero,0
ADDI $t4,$zero,0
ADDI $t5,$zero,0
ADDI $t6,$zero,3
loop:
LOAD_STAT $t7, 0($t2)
ADD $t3,$t3,$t7
LOAD_STAT $t7, 4($t2)
ADD $t4,$t4,$t7
ADDI $t2,$t2,8
ADDI $t5,$t5,1
BNE $t5,$t6,loop

CALC_AVG $t8,$t3,$t4
DISPLAY_STAT $t8
END