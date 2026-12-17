public class Kernel extends Process {

    // these are the types of requests that can be sent to kernel
    //
    // ordinal() gives each enum value an integer:
    // createProcess = 0
    // locate        = 1
    public enum KernelMessageType {
        createProcess,
        locate
    }

    // MessageExchange is responsible for moving messages
    // between all of these registered processes
    private final MessageExchange messageExchange;


    public Kernel(Process[] startingProcesses) {

        // create/start kernel process
        super("Kernel");

        /*
         * this is to create Kernel's PCB first
         *
         * PCB.nextPid starts at 0, so the first PCB created
         * receives PID 0
         */
        PCB kernelPCB = new PCB(this);

        /*
         * this creates the MessageExchange that'll handle
         * communication between those processes
         */
        this.messageExchange = new MessageExchange();

        /*
         * this registers the kernel with MessageExchange
         *
         * this is vital because other processes send
         * messages to PID 0 when they want the kernel
         */
        messageExchange.addPCB(kernelPCB);

        /*
         * it creates a PCB for every process that should
         * already exist when the operating system starts
         */
        for (Process process : startingProcesses) {

            PCB pcb = new PCB(process);

            // it registers that PCB so MessageExchange
            // knows about the process
            messageExchange.addPCB(pcb);
        }

    }

    @Override
    public void run() {

        // kernel continuously waits for requests
        while (true) {

            /*
             * it waits until another process sends a message
             * to the kernel
             */
            Message message = getMessage();

            // if thread was interrupted and no message was
            // returned, start loop again
            if (message == null) {
                continue;
            }

            /*
             * the message.getWhat() contains an integer
             *
             * it converts that integer back into one of
             * their KernelMessageType enum values
             */
            int messageTypeNumber = message.getWhat();

            /*
             * to make sure the number is actually a valid
             * KernelMessageType before using it
             */
            if (messageTypeNumber < 0 ||
                    messageTypeNumber >= KernelMessageType.values().length) {

                continue;
            }

            KernelMessageType messageType =
                    KernelMessageType.values()[messageTypeNumber];

            /*
             * it decides what the kernel should do
             * based on the type of request
             */
            switch (messageType) {

                case createProcess:

                    /*
                     * process object that should be created
                     * is stored inside data[0]
                     */
                    Process newProcess =
                            (Process) message.getData()[0];

                    /*
                     * it gives the process its own PCB and therefore
                     * its own PID
                     */
                    PCB newPCB = new PCB(newProcess);

                    /*
                     * it registers it with MessageExchange so that
                     * it can both send and receive messages
                     */
                    messageExchange.addPCB(newPCB);

                    break;

                case locate:

                    /*
                     * the data[0] contains the name of the process
                     * that the sender wants to locate
                     *
                     * example:
                     * "Console"
                     */
                    String processName =
                            (String) message.getData()[0];

                    /*
                     * it asks MessageExchange to find the PCB
                     * that belongs to that process name
                     */
                    PCB foundPCB =
                            messageExchange.findPCBByProcessName(processName);

                    /*
                     * it uses -1 if no process with that name exists
                     */
                    int foundPid = -1;

                    if (foundPCB != null) {
                        foundPid = foundPCB.getPid();
                    }

                    /*
                     * it sends the PID back to the process
                     * that originally requested the lookup
                     *
                     * targetPid = original sender
                     * what      = locate
                     * data      = PID that was found
                     */
                    Message response =
                            new Message(
                                    message.getSenderPid(),
                                    KernelMessageType.locate.ordinal(),
                                    foundPid
                            );

                    sendMessage(response);

                    break;
            }
        }
    }
}
