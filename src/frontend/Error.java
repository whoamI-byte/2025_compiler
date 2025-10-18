package frontend;

public class Error {
    private final String type;
    private final int line;

    public Error(String type, int line) {
        this.type = type;
        this.line = line;
    }

    public String toString() {
        return line + " " + type;
    }

    public int getLine() {
        return line;
    }

    public String getType() {
        return type;
    }
}
