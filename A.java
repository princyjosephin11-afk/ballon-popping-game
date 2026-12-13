package mypack;
 public class A { public void msg() { System.out.println("Hello from package"); } }
 import mypack.A;
 public class TestPackage {
    public static void main(String[] args) { new A().msg(); }
 }