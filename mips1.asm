# Player: Ken Griffey Jr. (1989-2010)
# Team: Seattle Mariners (1989-1999, 2009-2010), Cincinnati Reds (2000-2008), Chicago White Sox (2008)
LOAD_HITS $t0, 2781
LOAD_ABS $t1, 9801
LOAD_BASES $t2, 5271
LOAD_HBP $t3, 81
LOAD_SF $t4, 102
LOAD_WALKS $t5, 1312

CALC_AVG $s0, $t0, $t1
CALC_OBP $s1
CALC_SLG $s2, $t2, $t1
CALC_OPS $s3

DISPLAY_AVG $s0
DISPLAY_OBP $s1
DISPLAY_SLG $s2
DISPLAY_OPS $s3

RESET_STATS
NEWLINE

# Player: Clayton Kershaw (2008-2025)
# Team: Los Angeles Dodgers (2008-2025)
LOAD_ER $t0, 804
LOAD_OUTS $t1, 8566

CALC_ERA $s0, $t0, $t1

DISPLAY_ERA $s0

RESET_STATS
NEWLINE

# Exit Velocity Test
# Values: 98, 104, 91, 107, 95
ADDI $t0, $zero, 98
STORE_STAT $t0, 0($gp)

ADDI $t0, $zero, 104
STORE_STAT $t0, 4($gp)

ADDI $t0, $zero, 91
STORE_STAT $t0, 8($gp)

ADDI $t0, $zero, 107
STORE_STAT $t0, 12($gp)

ADDI $t0, $zero, 95
STORE_STAT $t0, 16($gp)

# Set up loop
ADDI $t1,$gp,0       # memory address
ADDI $t2,$zero,0     # total
ADDI $t3,$zero,0     # counter
ADDI $t4,$zero,5     # number of values
ADDI $t5,$zero,0     # maximum

exit_velocity_loop:
LOAD_STAT $t6,0($t1)
ADD $t2,$t2,$t6

# If maximum < current value, update maximum
SLT $t7,$t5,$t6
BEQ $t7,$zero,skip_max
ADD $t5,$t6,$zero

skip_max:
ADDI $t1,$t1,4
ADDI $t3,$t3,1
BNE $t3,$t4,exit_velocity_loop

# Calculate average exit velocity
DIV $t8,$t2,$t4

DISPLAY_INT $t5     # Maximum: 107
DISPLAY_INT $t8     # Average: 99

END

