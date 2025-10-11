package frontend;

import java.util.PriorityQueue;

public class AllErrors {
    public static PriorityQueue<Error> errors = new PriorityQueue<>(new ErrorComparator());
}
