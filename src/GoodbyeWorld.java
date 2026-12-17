public class GoodbyeWorld extends Process {

    public GoodbyeWorld() {

        super("GoodbyeWorld");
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

        // it waits for Kernel to send back Console's PID
        Message response = getMessage();

        if (response == null) {
            return;
        }

        // the Kernel places Console's PID inside data[0]
        int consolePid = (int) response.getData()[0];

        // it sends "Goodbye World 1" through "Goodbye World 99"
        // to Console process
        for (int i = 1; i <= 99; i++) {

            Message goodbyeMessage = new Message(
                    consolePid,
                    0,
                    "Goodbye World " + i
            );

            sendMessage(goodbyeMessage);
        }
    }
}
