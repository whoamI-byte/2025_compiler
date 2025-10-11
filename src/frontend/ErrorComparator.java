package frontend;

public class ErrorComparator implements java.util.Comparator<Error> {
    @Override
    public int compare(Error o1, Error o2) {
        return o1.getLine()-o2.getLine();
    }
}
