public class MessageExchange extends Process {

    // it stores the PCBs for all the processes known to the system
    // each PCB gives MessageExchange access to a process
    // its PID, and its backlog of these undelivered messages
    private PCB[] processes;

    public MessageExchange() {

        // it gives this process the name "MessageExchange"
        // and it creates/starts its thread through the process constructor
        super("MessageExchange");

        // it stores references to the PCBs in the system
        //
        // the purpose of the 100 is simply the chosen maximum capacity here
        this.processes = new PCB[100];
    }

    @Override
    public void run() {

        /*
         * it gives the constructor a moment to finish before this
         * the thread starts working with the PCB array
         */
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        // MessageExchange should continue running forever
        while (true) {

            // it looks through every PCB in the system
            for (PCB senderPCB : processes) {

                // it ignores unused positions in the array
                if (senderPCB == null) {
                    continue;
                }

                /*
                 * first, it tries to deliver any messages that
                 * were previously placed in this process's backlog
                 */
                deliverBacklog(senderPCB);

                /*
                 * it checks whether this process has placed a message
                 * in its outgoing queue
                 */
                var outgoingMessage =
                        senderPCB.getProcess()
                                .getOutgoingMessages()
                                .getMessage();

                // if there's no outgoing message, move to the next PCB
                if (outgoingMessage.isEmpty()) {
                    continue;
                }

                // it gets the actual Message from the Optional
                Message message = outgoingMessage.get();

                /*
                 * MessageExchange does know which PCB the message
                 * came from
                 * because of that, it can fill the sender PID
                 */
                message.setSenderPid(senderPCB.getPid());

                /*
                 * a message that was removed from the sender's outgoing queue
                 *
                 * therefore, there's now room in that queue
                 * wake a sender that may have been waiting because its outbox
                 * was full
                 */
                senderPCB.getProcess()
                         .getOutboxFullSemaphore()
                         .release();

                /*
                 * it uses the target PID stored inside the Message
                 * to find the receiving process
                 */
                PCB recipientPCB = findPCBByPid(message.getTargetPid());

                // if no PCB has that PID, we can't deliver the message
                if (recipientPCB == null) {
                    continue;
                }

                /*
                 * it tries to put the message into the recipient's
                 * incoming message queue
                 */

                boolean delivered =
                        recipientPCB.getProcess()
                                    .getIncomingMessages()
                                    .writeMessage(message);


                if (delivered) {

                    /*
                     * the message reached the recipient's inbox
                     *
                     * if the recipient was waiting in getMessage(),
                     * release this semaphore, so that it can be able to
                     * wake up
                     */
                    recipientPCB.getProcess()
                            .getInboxEmptySemaphore()
                            .release();

                } else {

                    /*
                     * the recipient's incoming queue is full
                     *
                     * it's important to not lose this message
                     * it stores it in the recipient PCB's backlog
                     * and tries again later
                     */
                    recipientPCB.getMessageBacklog().add(message);
                }
            }

            /*
             * it pauses after scanning all the PCBs.
             *
             * this gives other process threads time to run
             * instead of MessageExchange constantly using the CPU
             */
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /*
     * it adds a PCB to the first available position
     * in the processes array
     */
    protected boolean addPCB(PCB pcb) {

        for (int i = 0; i < processes.length; i++) {

            if (processes[i] == null) {
                processes[i] = pcb;
                return true;
            }
        }

        // the PCB array is full
        return false;
    }

    /*
     * it searches for a PCB using its process ID
     *
     * the messages store the target PID, so MessageExchange
     * uses this method to find the recipient
     */
    protected PCB findPCBByPid(int pid) {

        for (PCB pcb : processes) {

            if (pcb != null && pcb.getPid() == pid) {
                return pcb;
            }
        }

        // there is no process with this PID exists
        return null;
    }

    /*
     * it searches for a PCB using the process's name
     *
     * it's useful when the kernel handles
     * requests such as locating "Console"
     */
    protected PCB findPCBByProcessName(String name) {

        for (PCB pcb : processes) {

            if (pcb != null &&
                         pcb.getProcess()
                            .getProcessName()
                            .equals(name)) {
                return pcb;
            }
        }

        return null;
    }

    /*
     * it attempts to deliver messages that couldn't be
     * delivered earlier because this process's inbox was full
     */
    private void deliverBacklog(PCB recipientPCB) {

        /*
         * continue while there are still messages waiting
         * in the backlog
         */
        while (!recipientPCB.getMessageBacklog().isEmpty()) {

            // look at oldest waiting message
            Message message =
                    recipientPCB.getMessageBacklog().peekFirst();

            /*
             * try to place that message into recipient's incoming
             * queue
             */
            boolean delivered =
                    recipientPCB.getProcess()
                                .getIncomingMessages()
                                .writeMessage(message);


            /*
             * if incoming queue is still full, stop trying for now
             */
            if (!delivered) {
                return;
            }

            /*
             * because the delivery succeeded, remove message from
             * backlog
             */
            recipientPCB.getMessageBacklog().removeFirst();

            /*
             * wake recipient in case it was waiting for an
             * incoming message
             */
            recipientPCB.getProcess()
                        .getInboxEmptySemaphore()
                        .release();
        }
    }
}
