package midend.symbol;

import frontend.AllErrors;
import frontend.Error;
import frontend.ErrorComparator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;

public class SymbolControl {
    private static final SymbolTable rootTable = new SymbolTable(1, null);
    private static SymbolTable currentTable = rootTable;
    private static BufferedWriter symbolWriter;
    private static BufferedWriter errorWriter;
    private static PriorityQueue<Error> errors = new PriorityQueue<>(new ErrorComparator());
    static class SymbolPrint{
        ArrayList<Symbol> symbols;
        int order;

        public SymbolPrint(ArrayList<Symbol> symbols, int order) {
            this.symbols = symbols;
            this.order = order;
        }

        public int getOrder() {
            return order;
        }

        public ArrayList<Symbol> getSymbols() {
            return symbols;
        }
    }

    public static void addGetInt() {
        FuncSymbol funcSymbol = new FuncSymbol("getint", SymbolType.IntFunc);
        rootTable.addDefaultFunc(funcSymbol);
    }

    private final static PriorityQueue<SymbolPrint> symbolQueue = new PriorityQueue<>(
            new Comparator<>() {
                @Override
                public int compare(SymbolPrint o1, SymbolPrint o2) {
                    return o1.getOrder() -  o2.getOrder();
                }
            }
    );

    public static SymbolTable getCurTable() {
        return currentTable;
    }

    public static void createSymbolTable() {
        currentTable = new SymbolTable(currentTable.getDepth() + 1, currentTable);
    }

    public static void dropSymbolTable() {
        ArrayList<Symbol> symbols = currentTable.getSymbols();
        if (!symbols.isEmpty()) {
            SymbolPrint symbolPrint = new SymbolPrint(symbols, currentTable.getOrder());
            symbolQueue.add(symbolPrint);
        }
        currentTable = currentTable.getFather();
    }

    public static void setWriter(BufferedWriter writer) {
        symbolWriter = writer;
    }

    public static void setErrorWriter(BufferedWriter Writer) {
        errorWriter = Writer;
    }

    public static void print() throws IOException {
        errors.addAll(AllErrors.getErrors());
        if (!errors.isEmpty()) {
            printErrors();
        } else {
            while (!symbolQueue.isEmpty()) {
                SymbolPrint symbolPrint = symbolQueue.poll();
                int order = symbolPrint.getOrder();
                for (Symbol symbol : symbolPrint.getSymbols()) {
                    String str = order + " " + symbol.getName() + " " +  symbol.getType();
                    symbolWriter.write(str);
                    symbolWriter.newLine();
                }
            }
        }

    }

    private static void printErrors() throws IOException {
        while (!errors.isEmpty()) {
            Error error = errors.poll();
            errorWriter.write(error.toString());
            errorWriter.newLine();
        }
    }
}
