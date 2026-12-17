public class Main {

    public static void main(String[] args) {

        // these are processes that should exist when system starts
        Process[] startingProcesses = {
                new Console(),
                new HelloWorld(),
                new GoodbyeWorld()
        };

        // it creates the Kernel and gives it the starting processes
        // after this, the process threads handle the rest of work
        new Kernel(startingProcesses);
    }
  }
