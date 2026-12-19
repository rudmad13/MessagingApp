package rudMad.Client.Threads;

import java.io.BufferedReader;
import java.io.IOException;
import rudMad.Client.ServerResponses.ServerResponseHandler;

public class ServerListener implements Runnable {
    private final BufferedReader in;
    private final ServerResponseHandler responseHandler;

    public ServerListener(BufferedReader in, ServerResponseHandler responseHandler) {
        this.in = in;
        this.responseHandler = responseHandler;
    }

    /**
     * The thread will recieve data from the server
     * If it is a commmand response then it will delegate to the responese handler
     * If it is a message send by other users on the server it will print to the console
     */
    @Override
    public void run() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("/")) {
                    responseHandler.handle(message);
                } else {
                    System.out.println(message);
                }
            }
        } catch (IOException e) {
            System.out.println("Connection has been closed!");
        }
    }
}
