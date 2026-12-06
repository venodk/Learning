import java.util.ArrayList;
import java.util.List;

public class MethodTesting {
    public static void main(String[] args) {
        Parent obj = new Child();
        obj.parentMethod(); // No Compilation error
        List<Parent> myList = new ArrayList<>();
        // Parent display
        // Child packageMethod
    }
}

class Parent {
    public void parentMethod() {
        this.display();
        this.packageMethod();
    }
    private void display() {
        System.out.println("Parent display");
    }
    void packageMethod() {
        System.out.println("Parent packageMethod");
    }
}
class Child extends Parent {
    private void display() {
        System.out.println("Child display");
    }
    void packageMethod() {
        System.out.println("Child packageMethod");
    }
}
