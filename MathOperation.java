import java.util.Comparator;
import java.util.List;
import java.util.Optional;

class MathOperation {
    public static void main(String[] args) {
        System.out.println("This is math operation.");
    }

    public static int specialMax(List<Integer> integers) throws InterruptedException {
        Thread.sleep(10000);
        return integers.stream()
                .max(Comparator.comparingInt(Integer::intValue))
                .orElse(0);
    }

    public static int smartMax(List<Integer> integers) {
        return integers.stream()
                .max(Comparator.comparingInt(Integer::intValue))
                .orElse(0);
    }
}
