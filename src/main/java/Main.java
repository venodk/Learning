import java.util.*;

public class Main {
    public static void main(String[] args) {
        int[] nums = new int[10];
        int maxElement = Arrays.stream(nums).max().getAsInt();

        StringJoiner joiner = new StringJoiner(", ");
        Set<Integer> result = new HashSet<>();
        result.add(10);
        result.add(1);

        result.stream().sorted().map(Object::toString).forEach(joiner::add);
        String res = joiner.toString();
        System.out.println(res);

        // check sublist modify the stack or not. Also, the list order.
        Stack<Integer> stack = new Stack<>();
        stack.add(2);
        stack.add(30);
        stack.add(4);

        System.out.println("Stack original size: " + stack.size()); //3
        var list = stack.subList(0, 3);
        System.out.println("Stack after size: " + stack.size()); //3
        list.forEach(x -> System.out.print(x + ", ") ); // 2, 30, 4

        for (Integer i = 0; i < list.size(); i++) {
            System.out.print(list.get(i) + ", ");  // 2, 30, 4
        }
    }

    public static Integer[] tryWith(final Collection<Integer> numbers) {
        Integer[] x = numbers.stream().map(e -> e * e).sorted().toArray(Integer[]::new);
        return numbers.parallelStream().sorted().toArray(Integer[]::new);
    }

    private static void caller() {
        tryWith( Set.of(3, 4));
    }
}

