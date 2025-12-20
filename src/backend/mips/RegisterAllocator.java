package backend.mips;

import java.util.HashMap;

public class RegisterAllocator {
    private static final HashMap<Register, Integer> localRegisters = new HashMap<>();
    private static final HashMap<Register, Integer> globalRegisters = new HashMap<>();

    public static Register allocate() {
        return Register.T0;
    }
}
