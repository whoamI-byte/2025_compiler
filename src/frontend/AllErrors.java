package frontend;

import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Stack;

public class AllErrors {
    private static ArrayList<Error> errors = new ArrayList<>();
    private static int index = 0;
    private static Stack<Integer> stack = new Stack<>();

    public static void setBackPosition() {
        stack.push(errors.size());
    }

    public static void goBack() {
        index = stack.pop();
        for (int i = index; i < errors.size(); i++) {
            errors.remove(i);
            i--;
        }
    }

    public static void addError(String type, int line) {
        errors.add(new Error(type, line));
        index++;
    }

    public static ArrayList<Error> getErrors() {
        return errors;
    }

    public static boolean haveError() {
        return !errors.isEmpty();
    }
}
