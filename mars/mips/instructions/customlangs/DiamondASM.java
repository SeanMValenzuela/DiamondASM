package mars.mips.instructions.customlangs;

import mars.simulator.*;
import mars.mips.hardware.*;
import mars.*;
import mars.util.*;
import mars.mips.instructions.*;

public class DiamondASM extends CustomAssembly {

    @Override
    public String getName() { return "DiamondASM"; }

    @Override
    public String getDescription() {
        return "A custom assembly language for calculating and storing baseball statistics.";
    }

    // LOAD_xxx $t1,100 : put a raw stat into a register
    private void addLoad(String name, String opcode) {
        instructionList.add(new BasicInstruction(name + " $t1,100",
                "Load a raw stat value into $t1",
                BasicInstructionFormat.I_FORMAT,
                opcode + " 00000 fffff ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        RegisterFile.updateRegister(ops[0], ops[1] << 16 >> 16);
                    }
                }));
    }

    // CALC_xxx $t1,$t2,$t3 : $t1 = ($t2 * scale) / $t3, or 0 if $t3 is 0
    private void addRatio(String name, String funct, final int scale, String desc) {
        instructionList.add(new BasicInstruction(name + " $t1,$t2,$t3",
                desc,
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 " + funct,
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        long num = RegisterFile.getValue(ops[1]);
                        long den = RegisterFile.getValue(ops[2]);
                        RegisterFile.updateRegister(ops[0], den == 0 ? 0 : (int) (num * scale / den));
                    }
                }));
    }

    @Override
    protected void populate() {

        // =====================================================================
        // BASIC INSTRUCTIONS
        // General-purpose instructions: arithmetic, comparison, branching,
        // memory access, and program control
        // =====================================================================

        // ---------- Arithmetic ----------

        instructionList.add(new BasicInstruction("ADD $t1,$t2,$t3",
                "Addition: $t1 = $t2 + $t3",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 000110",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] and ops[2] = the two numbers to add
                        RegisterFile.updateRegister(ops[0], // stores result in destination register
                                RegisterFile.getValue(ops[1]) + RegisterFile.getValue(ops[2])); // read both source registers and adds them
                    }
                })); // builds instruction to add two registers ($t2, $t3) and adds to DiamondASM's instruction list

        instructionList.add(new BasicInstruction("SUB $t1,$t2,$t3",
                "Subtraction: $t1 = $t2 - $t3",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001010",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] and ops[2] = the two numbers to subtract
                        RegisterFile.updateRegister(ops[0], // stores result in destination register
                                RegisterFile.getValue(ops[1]) - RegisterFile.getValue(ops[2])); // read both source registers and subtracts them
                    }
                })); // builds instruction to subtract two registers ($t2, $t3) and adds to DiamondASM's instruction list

        instructionList.add(new BasicInstruction("MUL $t1,$t2,$t3",
                "Multiplication: $t1 = $t2 * $t3",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001011",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] and ops[2] = the two numbers to multiply
                        RegisterFile.updateRegister(ops[0], // stores result in destination register
                                RegisterFile.getValue(ops[1]) * RegisterFile.getValue(ops[2])); // read both source registers and multiplies them
                    }
                })); // builds instruction to multiply two registers ($t2, $t3) and adds to DiamondASM's instruction list

        instructionList.add(new BasicInstruction("DIV $t1,$t2,$t3",
                "Integer Division: $t1 = $t2 / $t3 (0 if $t3 is 0)",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001100",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] and ops[2] = the two numbers to divide
                        int den = RegisterFile.getValue(ops[2]); // den = denominator, the value in $t3 (the number we divide by)
                        RegisterFile.updateRegister(ops[0], // stores result in destination register
                                den == 0 ? 0 : RegisterFile.getValue(ops[1]) / den); // checks if denominator is 0, and performs division if it is not
                    }
                })); // builds instruction to divide two registers ($t2, $t3) and adds to DiamondASM's instruction list

        instructionList.add(new BasicInstruction("ADDI $t1,$t2,-100",
                "Add a signed 16-bit immediate: $t1 = $t2 + immediate",
                BasicInstructionFormat.I_FORMAT,
                "001000 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] = source register, ops[2] = constant
                        RegisterFile.updateRegister(ops[0],
                                RegisterFile.getValue(ops[1]) + (ops[2] << 16 >> 16)); // add the constant to the source register
                    }
                })); // builds instruction to add a constant to a register

        // ---------- Comparison ----------

        instructionList.add(new BasicInstruction("SLT $t1,$t2,$t3",
                "Set less than: $t1 = 1 if $t2 < $t3, otherwise 0",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001101",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] and ops[2] = values to compare
                        RegisterFile.updateRegister(ops[0],
                                RegisterFile.getValue(ops[1]) < RegisterFile.getValue(ops[2]) ? 1 : 0); // 1 if the first is smaller
                    }
                })); // builds instruction to compare two registers

        // ---------- Branching and jumping ----------

        instructionList.add(new BasicInstruction("BNE $t1,$t2,label",
                "Branch if not equal: go to label if $t1 and $t2 differ",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "000100 fffff sssss tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] and ops[1] = registers to compare, ops[2] = branch target
                        if (RegisterFile.getValue(ops[0]) != RegisterFile.getValue(ops[1])) {
                            Globals.instructionSet.processBranch(ops[2]); // jump to the label if the values differ
                        }
                    }
                })); // builds instruction to branch when two registers are not equal

        instructionList.add(new BasicInstruction("BEQ $t1,$t2,label",
                "Branch if equal: go to label if $t1 and $t2 are the same",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "000101 fffff sssss tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] and ops[1] = registers to compare, ops[2] = branch target
                        if (RegisterFile.getValue(ops[0]) == RegisterFile.getValue(ops[1])) {
                            Globals.instructionSet.processBranch(ops[2]); // jump to the label if the values match
                        }
                    }
                })); // builds instruction to branch when two registers are equal

        instructionList.add(new BasicInstruction("J target",
                "Jump unconditionally to the label",
                BasicInstructionFormat.J_FORMAT,
                "000010 ffffffffffffffffffffffffff",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = jump target
                        Globals.instructionSet.processJump(
                                (RegisterFile.getProgramCounter() & 0xF0000000) | (ops[0] << 2)); // go to the target address
                    }
                })); // builds instruction to jump to a label

        // ---------- Memory ----------

        instructionList.add(new BasicInstruction("STORE_STAT $t1, -100($t2)",
                "Store a x1000 stat as a whole number, e.g. 0.316 stored as 316, from $t1 into memory at ($t2 + offset)",
                BasicInstructionFormat.I_FORMAT,
                "111001 ttttt fffff ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = source register, ops[1] = offset, ops[2] = base register holding memory address
                        try {
                            Globals.memory.setWord(
                                    RegisterFile.getValue(ops[2]) + (ops[1] << 16 >> 16), // reads base register and adds offset
                                    RegisterFile.getValue(ops[0])); // reads the register holding the stat and writes the stat into memory
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                    }
                })); // builds instruction to store a stat in memory

        instructionList.add(new BasicInstruction("LOAD_STAT $t1, -100($t2)",
                "Load a x1000 stat as a whole number, e.g. 0.275 loaded as 275, from memory at ($t2 + offset) into $t1",
                BasicInstructionFormat.I_FORMAT,
                "111010 ttttt fffff ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination register, ops[1] = offset, ops[2] = base register holding memory address
                        try {
                            RegisterFile.updateRegister(ops[0],
                                    Globals.memory.getWord(
                                            RegisterFile.getValue(ops[2]) + (ops[1] << 16 >> 16))); // reads base register, adds offset, and loads the stat from memory
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                    }
                })); // builds instruction to load a stat from memory

        // ---------- Output and program control ----------

        instructionList.add(new BasicInstruction("DISPLAY_INT $t1",
                "Print the whole number in $t1",
                BasicInstructionFormat.R_FORMAT,
                "011111 fffff 00000 00000 00000 001110",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = source register
                        SystemIO.printString(RegisterFile.getValue(ops[0]) + "\n"); // print the value as a plain integer
                    }
                })); // builds instruction to print a whole number

        instructionList.add(new BasicInstruction("END",
                "Terminate the program",
                BasicInstructionFormat.R_FORMAT,
                "011111 00000 00000 00000 00000 001001",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        throw new ProcessingException();
                    }
                })); // responsible for terminating a DiamondASM program

        // =====================================================================
        // CUSTOM INSTRUCTIONS
        // Baseball-specific instructions: loading raw stats, calculating
        // statistics, and displaying them
        // =====================================================================

        // ---------- Load raw stats ----------

        addLoad("LOAD_HITS",  "110001"); // builds instruction to load number of hits and adds it to DiamondASM's instruction list
        addLoad("LOAD_ABS",   "110010"); // builds instruction to load number of at-bats and adds it to DiamondASM's instruction list
        addLoad("LOAD_WALKS", "110011"); // builds instruction to load number of walks and adds it to DiamondASM's instruction list
        addLoad("LOAD_BASES", "110100"); // builds instruction to load number of bases and adds it to DiamondASM's instruction list
        addLoad("LOAD_ER",    "110101"); // builds instruction to load number of earned runs and adds it to DiamondASM's instruction list
        addLoad("LOAD_IP",    "110110"); // builds instruction to load number of innings pitched and adds it to DiamondASM's instruction list
        addLoad("LOAD_HBP", "110111"); // builds instruction to load number of hit-by-pitches and adds it to DiamondASM's instruction list
        addLoad("LOAD_SF", "111000"); // builds instruction to load number of sacrifice flies and adds it to DiamondASM's instruction list

        // ---------- Calculate stats ----------

        addRatio("CALC_AVG", "000001", 1000,
                "Batting average x1000: $t1 = hits ($t2) / at-bats ($t3)"); // builds instruction to calculate batting average and adds it to DiamondASM's instruction list
        addRatio("CALC_OBP", "000010", 1000,
                "On-base pct x1000: $t1 = times on base ($t2) / plate appearances ($t3)"); // builds instruction to calculate on-base percentage and adds it to DiamondASM's instruction list
        addRatio("CALC_SLG", "000011", 1000,
                "Slugging x1000: $t1 = total bases ($t2) / at-bats ($t3)"); // builds instruction to calculate slugging percentage and adds it to DiamondASM's instruction list
        addRatio("CALC_ERA", "000100", 900,
                "ERA x100: $t1 = (earned runs ($t2) * 9) / innings pitched ($t3)"); // builds instruction to calculate earned-run average and adds it to DiamondASM's instruction list

        instructionList.add(new BasicInstruction("CALC_OPS $t1,$t2,$t3",
                "OPS: $t1 = OBP ($t2) + SLG ($t3)",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 000101",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = destination, ops[1] and ops[2] = the two numbers to add
                        RegisterFile.updateRegister(ops[0], // stores result in destination register
                                RegisterFile.getValue(ops[1]) + RegisterFile.getValue(ops[2])); // read both source registers and adds them
                    }
                })); // builds instruction to calculate on-base plus slugging and adds it to DiamondASM's instruction list

        // ---------- Display stats ----------

        instructionList.add(new BasicInstruction("DISPLAY_STAT $t1",
                "Print a x1000 stat as a decimal, e.g. 312 prints 0.312",
                BasicInstructionFormat.R_FORMAT,
                "011111 fffff 00000 00000 00000 000111",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = source register
                        int v = RegisterFile.getValue(ops[0]); // gets value of statistic from source register
                        SystemIO.printString(String.format("%d.%03d\n", v / 1000, v % 1000)); // prints the desired statistic into CLI
                    }
                }));

        instructionList.add(new BasicInstruction("DISPLAY_ERA $t1",
                "Print a x100 ERA as a decimal, e.g. 300 prints 3.00",
                BasicInstructionFormat.R_FORMAT,
                "011111 fffff 00000 00000 00000 001000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands(); // ops[0] = source register
                        int v = RegisterFile.getValue(ops[0]); // gets ERA value from source register
                        SystemIO.printString(String.format("%d.%02d\n", v / 100, v % 100)); // prints ERA into CLI
                    }
                }));
    }
}