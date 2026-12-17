public class HelloWorld extends Process {

    public HelloWorld() {

        super("HelloWorld");
    }

    @Override
    public void run() {

        // it asks the Kernel (PID 0) to locate Console process
        Message locateConsole = new Message(
                0,
                Kernel.KernelMessageType.locate.ordinal(),
                "Console"
        );

        sendMessage(locateConsole);

        // it waits for Kernel to respond with Console's PID
        Message response = getMessage();

        if (response == null) {
            return;
        }

        // the Kernel sends Console's PID back in data[0]
        int consolePid = (int) response.getData()[0];

        // it sends "Hello World 1" through "Hello World 99"
        // to Console process
        for (int i = 1; i <= 99; i++) {

            Message helloMessage = new Message(
                    consolePid,
                    0,
                    "Hello World " + i
            );

            sendMessage(helloMessage);
        }
    }
}
