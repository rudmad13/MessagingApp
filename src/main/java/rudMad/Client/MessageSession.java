package rudMad.Client;


import rudMad.Client.Threads.ServerListener;
import rudMad.Client.Threads.WriterThread;

public class MessageSession {


    public String sessionName;

    private Thread listenerThread;
    private Thread writerThread;

    public MessageSession(ServerListener listener,WriterThread writer){

        listenerThread = new Thread(listener);
        writerThread = new Thread(writer);
        
    }


    /**
     * Start up the listening and writer threads
     * 
     */
    public void start(){


        listenerThread.start();
        writerThread.start();
    }


    /**
     * Interrupts listening and writer threads
     */
    public void stop(){
        listenerThread.interrupt();
        writerThread.interrupt();
    }



    
    
}
