# DiamondASM

## Overview
DiamondASM is a custom assembly language using the MARS MIPS simulator.  
It is designed to calculate various baseball statistics using custom instructions.  

This project uses Route 2 by demonstrating two scenarios within the DiamondASM project:  
1. Calculating hitting statistics for Ken Griffey Jr. (found in hitter_test.asm)
2. Calculating pitching statistics for Clayton Kershaw (found in pitcher_test.asm)  

DiamondASM also includes general-purpose arithmetic, comparison, branching, memory, and output instructions, similar to those you would find in traditional assembly languages.  

## Project Structure
```text
DiamondASM/
├── README.md
├── mars/
│   └── mips/
│       └── instructions/
│           └── customlangs/
│               ├── DiamondASM.java
│               └── DiamondASM.jar
└── DiamondASM Tests/
    ├── hitter_test.asm
    ├── pitcher_test.asm
    └── exit_velocity_test.asm
```
    
## How to Build and Run
Open Terminal and navigate to the repository:  
```text
cd ~/DiamondASM
```  

Compile the DiamondASM Java source:
```text
rm -rf out  
javac -d out mars/mips/instructions/customlangs/DiamondASM.java
```

Create the custom-language JAR file:
```text
jar cf DiamondASM.jar -C out .
rm -rf out
mv DiamondASM.jar mars/mips/instructions/customlangs/
```  

Launch MARS:
```text
java Mars
```  

In Mars:  
1. Select ``` DiamondASM ``` as the custom language.  
2. Open an assembly test file from the ``` DiamondASM Tests ``` folder.  
3. Assemble the program.  
4. Run the program.  
5. Compare the actual output with the expected output below.  

## Custom Instructions
### Arithmetic  
```text
ADD  
SUB  
MUL  
DIV  
ADDI  
```
### Comparison
```text
SLT  
```

### Branching and Control Flow
```text
BEQ  
BNE  
J  
END  
```

### Memory
```text
STORE_STAT  
LOAD_STAT  
```
### Loading Baseball Statistics
```text
LOAD_HITS  
LOAD_ABS  
LOAD_BASES  
LOAD_WALKS  
LOAD_HBP  
LOAD_SF  
LOAD_ER  
LOAD_OUTS  
```

### Baseball Calculations
```text
CALC_AVG  
CALC_OBP  
CALC_SLG  
CALC_OPS  
CALC_ERA  
```
### Display and State Management
```text
DISPLAY_AVG  
DISPLAY_OBP  
DISPLAY_SLG  
DISPLAY_OPS  
DISPLAY_ERA  
DISPLAY_INT  
RESET_STATS  
NEWLINE  
```

## Statistical Formulas
DiamondASM uses integer registers, so decimal values are stored using scaling.  
  
AVG, OBP, SLG, and OPS are stored using a scale of 1000:
```text
0.284 is stored as 284  
```

ERA is stored using a scale of 100:
```text
2.53 is stored as 253  
```

### Batting Average (AVG)
```text
AVG = hits / at-bats  
```
### On-Base Percentage
```text
OBP = (hits + walks + hit-by-pitches) / (at-bats + walks + hit-by-pitches + sacrifice flies)  
```
### Slugging Percentage
```text
SLG = total bases / at-bats  
```
### On-Base Plus Slugging
```text
OPS = unrounded OBP + unrounded SLG  
```
OPS uses the unrounded values before displaying the final three-decimal result. This prevents separate round of OBP and SLG from producing an inaccurate OPS.  

### Earned Run Average
```text
ERA = earned runs x 27 / outs recorded
```
DiamondASM uses outs recorded instead of decimal innings because innings are divided into thirds.  
For example, 6 1/3 innings cannot be represented exactly as a regular integer or decimal value.  
```text
3 outs = 1 inning  
18 outs = 6 innings
19 outs = 6 1/3 innings  
20 outs = 6 2/3 innings  
```

## Demonstration Scenarios
### Scenario 1: Ken Griffey Jr.'s Hitting Statistics
The hitter test loads Ken Griffey Jr.'s career statistics:
```text
LOAD_HITS $t0, 2781  
LOAD_ABS $t1, 9801  
LOAD_BASES $t2, 5271  
LOAD_HBP $t3, 81  
LOAD_SF $t4, 102  
LOAD_WALKS $t5,1312  
```
  
It then calculates his batting statistics:
```text
CALC_AVG $s0, $t0, $t1  
CALC_OBP $s1  
CALC_SLG $s2, $t2, $t1  
CALC_OPS $s3  
```

Expected output:
```text
AVG: 0.284  
OBP: 0.370  
SLG: 0.538  
OPS: 0.907  
```
  
This scenario demonstrates the custom loading and baseball-calculation instructions.  

### Scenario 2: Clayton Kershaw's Pitching Statistics
The pitcher test loads Clayton Kershaw's earned runs and outs recorded:  
```text
LOAD_ER $t0, 804  
LOAD_OUTS $t1, 8566  
```

It calculates ERA:
```text
CALC_ERA $s0, $t0, $t1  
DISPLAY_ERA $s0  
```

Expected output:  
```text
ERA: 2.53  
```

This scenario demonstrates how DiamondASM represents innings as outs and calculates ERA using the formula:  
```text
earned runs × 27 / outs recorded  
```

### Additional Exit-Velocity Test
The exit-velocity test demonstrates DiamondASM's general-purpose and memory instructions.  
It:  
1. Stores five exit-velocity values in memory.  
2. Loads them one at a time.  
3. Adds them to calculate the total.  
4. Uses ``` SLT ``` to find the maximum value.  
5. Uses ``` BEQ ``` and ``` BNE ``` to control the loop.  
6. Uses ``` DIV ``` to calculate the average.  

Input values:  
```text
98, 104, 91, 107, 95  
``` 

Expected output:  
```text
107  
99  
``` 

The maximum exit velocity is ``` 107 ```, and the integer average is ``` 99 ```.  

## Testing
The following tests cover normal cases, edge cases, and instruction behavior.

| Test | Input or scenario | Expected result | Actual result |
|---|---|---:|---:|
| AVG calculation | 2781 hits, 9801 at-bats | 0.284 | 0.284 |
| OBP calculation | Griffey’s hitting statistics | 0.370 | 0.370 |
| SLG calculation | 5271 total bases, 9801 at-bats | 0.538 | 0.538 |
| OPS calculation | Unrounded OBP plus SLG | 0.907 | 0.907 |
| ERA calculation | 804 earned runs, 8566 outs | 2.53 | 2.53 |
| AVG zero denominator | 0 at-bats | 0.000 | 0.000 |
| OBP zero denominator | No plate appearances | 0.000 | 0.000 |
| SLG zero denominator | 0 at-bats | 0.000 | 0.000 |
| ERA zero denominator | 0 outs recorded | 0.00 | 0.00 |
| Reset statistics | Run `RESET_STATS` | Stored values cleared | Passed |
| Memory test | Store and reload a value | Original value restored | Passed |
| Exit velocity | 98, 104, 91, 107, 95 | Max 107, average 99 | Passed |  

## Limitations
- DiamondASM uses integer registers instead of floating-point registers.  
- Decimal statistics are represented using scaled integers.  
- Player and team names are represented using comments rather than text input.  
- Input values are entered directly into assembly programs.  
- The language does not currently support every possible baseball statistic.  
- The current ERA implementation requires outs recorded rather than decimal innings.  

## Future Improvements
Possible future improvements include:  
- Adding more baseball statistics such as WHIP, BABIP, or strikeout rate.
- Adding text input for player and team names.
- Adding floating-point support.  
- Adding stronger validation for invalid baseball statistics.  
- Adding more automated tests.  
- Improving formatted output for groups of players.  
- Creating instructions for more advanced baseball analysis.  

## Sources
This project was built using the MARS custom-language framework and related resources:  
- Customizable MARS: https://github.com/johnaedelman/CustomizableMARS
- MARS MIPS Simulator: https://dpetersanderson.github.io/
- Baseball Reference (for statistics): https://www.baseball-reference.com

## AI Acknowledgement
- Used Sonnet 5.5 for assistance in understanding how MARS LE worked.
- Used Sonnet 5.5 for assistance in structuring DiamondASM.java.
- Used GPT-5.6 Luna for assistance in formatting README and other related documentation.

## MARS
MARS (official) MIPS Assembler and Runtime Simulator

 MARS is a lightweight interactive development environment (IDE) for programming in MIPS assembly language, intended for educational-level use with Patterson and Hennessy's Computer Organization and Design.
 MARS was developed by Pete Sanderson and Ken Vollmar and can be found at https://dpetersanderson.github.io/.

 This fork of MARS is a research project undertaken by John Edelman, Jun Law, and Dominic Dabish in summer 2025, aiming to modernize MARS and specifically to enable students to specify their own custom assembly languages for use with the MARS simulator.
