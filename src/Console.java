public class Console extends Process {

    public Console() {

        // it creates this process with name "Console"
        super("Console");
    }

    @Override
    public void run() {

        // the Console should continuously wait for the messages
        while (true) {

            // it waits for and receive the next incoming message
            Message message = getMessage();

            // it makes sure a message was successfully received
            if (message != null) {

                // it prints the first data object that is contained in message
                // the Console is the process that's responsible for displaying
                // output to the screen
                System.out.println(message.getData()[0]);
            }
        }
    }
}
