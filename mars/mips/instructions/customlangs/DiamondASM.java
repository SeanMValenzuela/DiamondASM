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
        addLoad("LOAD_HITS",  "110001"); // builds instruction to load number of hits and adds it to DiamondASM's instruction list
        addLoad("LOAD_ABS",   "110010"); // builds instruction to load number of at-bats and adds it to DiamondASM's instruction list
        addLoad("LOAD_WALKS", "110011"); // builds instruction to load number of walks and adds it to DiamondASM's instruction list
        addLoad("LOAD_BASES", "110100"); // builds instruction to load number of bases and adds it to DiamondASM's instruction list
        addLoad("LOAD_ER",    "110101"); // builds instruction to load number of earned runs and adds it to DiamondASM's instruction list
        addLoad("LOAD_IP",    "110110"); // builds instruction to load number of innings pitched and adds it to DiamondASM's instruction list
        addLoad("LOAD_HBP", "110111"); // builds instruction to load number of hit-by-pitches and adds it to DiamondASM's instruction list
        addLoad("LOAD_SF", "111000"); // builds instruction to load number of sacrifice flies and adds it to DiamondASM's instruction list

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
                        int[] ops = statement.getOperands();
                        RegisterFile.updateRegister(ops[0],
                                RegisterFile.getValue(ops[1]) + RegisterFile.getValue(ops[2]));
                    }
                }));

        instructionList.add(new BasicInstruction("ADD $t1,$t2,$t3",
                "Addition: $t1 = $t2 + $t3",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 000110",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        RegisterFile.updateRegister(ops[0],
                                RegisterFile.getValue(ops[1]) + RegisterFile.getValue(ops[2]));
                    }
                }));

        instructionList.add(new BasicInstruction("SUB $t1,$t2,$t3",
                "Subtraction: $t1 = $t2 - $t3",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001010",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        RegisterFile.updateRegister(ops[0],
                                RegisterFile.getValue(ops[1]) - RegisterFile.getValue(ops[2]));
                    }
                }));

        instructionList.add(new BasicInstruction("MUL $t1,$t2,$t3",
                "Multiplication: $t1 = $t2 * $t3",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001011",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        RegisterFile.updateRegister(ops[0],
                                RegisterFile.getValue(ops[1]) * RegisterFile.getValue(ops[2]));
                    }
                }));

        instructionList.add(new BasicInstruction("DIV $t1,$t2,$t3",
                "Integer Division: $t1 = $t2 / $t3 (0 if $t3 is 0)",
                BasicInstructionFormat.R_FORMAT,
                "011111 sssss ttttt fffff 00000 001100",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        int den = RegisterFile.getValue(ops[2]);
                        RegisterFile.updateRegister(ops[0],
                                den == 0 ? 0 : RegisterFile.getValue(ops[1]) / den);
                    }
                }));

        instructionList.add(new BasicInstruction("DISPLAY_STAT $t1",
                "Print a x1000 stat as a decimal, e.g. 312 prints 0.312",
                BasicInstructionFormat.R_FORMAT,
                "011111 fffff 00000 00000 00000 000111",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        int v = RegisterFile.getValue(ops[0]);
                        SystemIO.printString(String.format("%d.%03d\n", v / 1000, v % 1000));
                    }
                }));

        instructionList.add(new BasicInstruction("DISPLAY_ERA $t1",
                "Print a x100 ERA as a decimal, e.g. 300 prints 3.00",
                BasicInstructionFormat.R_FORMAT,
                "011111 fffff 00000 00000 00000 001000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] ops = statement.getOperands();
                        int v = RegisterFile.getValue(ops[0]);
                        SystemIO.printString(String.format("%d.%02d\n", v / 100, v % 100));
                    }
                }));

        instructionList.add(new BasicInstruction("END",
                "Terminate the program",
                BasicInstructionFormat.R_FORMAT,
                "011111 00000 00000 00000 00000 001001",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        throw new ProcessingException();
                    }
                }));
    }
}