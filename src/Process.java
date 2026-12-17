import java.util.concurrent.Semaphore;

public abstract class Process implements Runnable {

    // this is the maximum # of messages each queue can hold
    private static final int MESSAGE_QUEUE_SIZE = 10;

    // the name of the process
    private final String name;

    // every process has its own java thread. the thread
    // will execute this process's run() method
    private final Thread thread;

    // messages that are being sent to this process are
    // stored here
    private final MessageQueue incomingMessages;

    // messages this process wants to send are stored
    // here
    private final MessageQueue outgoingMessages;

    // this is used when this process tries to receive a
    // message, but its incoming queue is empty
    // this process can wait here until MessageExchange
    // delivers a message and wakes it up
    private final Semaphore inboxEmpty;

    // this is used when this process tries to send a message,
    // but its outgoing queue is full
    //
    // this process can wait here until MessageExchange
    // removes a message and frees some space
    private final Semaphore outboxFull;


    protected Process(String name) {

        // saves the name given to this process
        this.name = name;

        // creates this process's incoming and outgoing
        // message queues
        this.incomingMessages = new MessageQueue(MESSAGE_QUEUE_SIZE);
        this.outgoingMessages = new MessageQueue(MESSAGE_QUEUE_SIZE);

        // this starts both semaphores with 0 permits
        //
        // this means acquire() will cause the process to wait
        // until another thread calls release()
        this.inboxEmpty = new Semaphore(0);
        this.outboxFull = new Semaphore(0);

        // this creates a new java thread for this process
        //
        // "this" works because process does implement runnable
        // therefore, the thread does know it should eventually
        // execute this object's run() method
        this.thread = new Thread(this);

        // this starts the thread
        // java will then call this process's run() method
        this.thread.start();

    }

        protected void sendMessage(Message m) {

            // tries to place the message into the outgoing queue
            //
            // writeMessage() returns:
            // true = the message was successfully added
            // false = the outgoing queue is full
            while (!outgoingMessages.writeMessage(m)) {
                try {

                    // if outgoing queue is full, wait here
                    //
                    // MessageExchange will eventually remove something
                    // from outgoing queue and release this semaphore
                    outboxFull.acquire();

                } catch (InterruptedException e) {

                    // if thread is interrupted while waiting,
                    // restore its interrupted status and stop trying
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            // if we do get here, writeMessage() returned true,
            // so the message was successfully placed in queue
        }

        protected Message getMessage() {

             // keep trying until we successfully receive a message
            while (true) {


                // ask incoming queue for its next message
                //
                // MessageQueue.getMessage() returns an Optional:
                // - Optional containing a Message if one does exist
                // - Optional.empty() if the queue is empty
                var message = incomingMessages.getMessage();

                // check whether Optional actually contains a message
                if (message.isPresent()) {

                    // a message exists, so take it out of Optional
                    // and return it to the process
                    return message.get();
                }

                try {

                    // if there was no message, the inbox is empty
                    //
                    // wait until MessageExchange delivers a message
                    // and releases this semaphore
                    inboxEmpty.acquire();

                }  catch (InterruptedException e) {


                    // if thread is interrupted while waiting,
                    // restore its interrupted status
                    Thread.currentThread().interrupt();

                    return null;
                }
            }
        }

        public String getProcessName() {

            // give caller this process's name
            return name;
        }

        protected MessageQueue getIncomingMessages() {

            // gives kernel-side code access to this process's
            // incoming message queue
            return incomingMessages;
        }

        protected MessageQueue getOutgoingMessages() {

            // gives kernel-side code access to this process's
            // outgoing message queue
            return outgoingMessages;
        }

        protected Semaphore getInboxEmptySemaphore() {

            // gives kernel-side code access to the semaphore
            // it's used to wake a process waiting for an incoming message
            return inboxEmpty;
        }

        protected Semaphore getOutboxFullSemaphore() {

            // gives kernel-side code access to the semaphore
            // it's used to wake a process waiting for space in its outbox
            return outboxFull;
        }

        protected Thread getThread() {

            // returns the java thread that belongs to this process
            return thread;
        }
    }


