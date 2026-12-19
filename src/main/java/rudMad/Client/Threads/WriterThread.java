package rudMad.Client.Threads;

import java.io.BufferedWriter;
import java.net.Socket;
import java.util.Scanner;

import rudMad.Client.TlsConnection;
import rudMad.Client.Commands.CommandHandler;


public class WriterThread implements Runnable {

    private final BufferedWriter out;
    private final Scanner scanner;
    private final Socket socket;
    private final CommandHandler commandHandler;


    public WriterThread(TlsConnection connection, Scanner input, CommandHandler commandHandler) {
        this.out = connection.getOut();
        this.scanner = input;
        this.socket = connection.getSocket();
        this.commandHandler = commandHandler;
    }

    @Override
    public void run() {
        try{
            String message;
            while (!socket.isClosed() && (message = scanner.nextLine()) != null) {
                if(message.startsWith("/")){//Handle commands
                    commandHandler.handle(message);
                    if(message.equals("/quit")){
                        return; 
                    }
                }else{//Write to the server stream
                    out.write(message);
                    out.newLine();
                    out.flush();
                }

                
            }
        } catch (Exception e) {
            System.out.println("Connection has been closed!");
        }
    }


}
