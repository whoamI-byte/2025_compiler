package backend.mips.assembly.data;

public class Asciiz extends MipsData{
    private final String name;
    private final String value;
    public Asciiz(String name, String value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String toString() {
        return name + ": .asciiz \"" + value + "\"";
    }
}
