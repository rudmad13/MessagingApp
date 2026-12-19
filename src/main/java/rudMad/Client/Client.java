package rudMad.Client;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.Scanner;

import javax.sound.sampled.LineUnavailableException;

import rudMad.Client.Audio.VoiceSession;
import rudMad.Client.Audio.VoiceSessionFactory;
import rudMad.Client.Commands.CommandHandler;
import rudMad.Client.ServerResponses.ServerResponseHandler;
import rudMad.Client.Threads.ServerListener;
import rudMad.Client.Threads.WriterThread;
import rudMad.Client.UDP.UdpConnection;

public class Client {

    private TlsConnection connection;
    private String username;
    private UdpConnection udpConnection;

    private VoiceSession voiceSession;
    private MessageSession messageSession;

    private final Scanner input;

    private final CommandHandler commandHandler;
    private final ServerResponseHandler responseHandler;
    
    public Client(TlsConnection connection, String username) {
        
        this.connection = connection;
        this.username = username;
        this.input = new Scanner(System.in);
        this.commandHandler = new CommandHandler(this);
        this.responseHandler = new ServerResponseHandler(this);
    }

    public void setTlsConnection(TlsConnection connection){
        this.connection = connection;

    }

    public synchronized void setUdpConnection(UdpConnection connection){
        this.udpConnection = connection;
    
    }

    public String getUsername(){
        return this.username;

    }

    public synchronized UdpConnection getUdpConnection(){
        return this.udpConnection;
    }

    public synchronized void closeUdpConnection(){

        if(udpConnection == null){
            return;
        }

        udpConnection.close();
        udpConnection = null;
    }

    public void closeTlsConnection(){

        try{
        connection.close();
        } catch(IOException e){
            System.err.println("Error closing connection: " + e.getMessage());

        }
    }

    /**
     * Sends message  to server
     * @param String message - Representing the message being sent to the server
     */
    public synchronized void sendMessage(String message) throws IOException{
        BufferedWriter out = connection.getOut();

        out.write(message);
        out.newLine();
        out.flush();

    }
    
    /**
     * Open UDP port locally on client machine
     * @param localPort - Port wanting to be opened
     * @return boolean - Successful port opening
     */
    public synchronized boolean openUDPPort(int localPort) {
        if (udpConnection != null) {
            System.err.println("A UDP connection is already open.");
            return false;
        }

        try {
            udpConnection = new UdpConnection(localPort);
            return true;
        } catch (IOException e) {
            System.err.println("Error opening UDP port: " + e.getMessage());
            return false;
        }
    }

    /**
     * Links udp port to a remote port on the server
     * @returns false - if local port is not open or unable to connect to remort port
     * @return true - if able to connect to remote port
     */
    public synchronized boolean ConnectToServer(int remotePort) {
        if (udpConnection == null) {
            System.err.println("Open a local UDP port before connecting to the server.");
            return false;
        }

        try {
            udpConnection.connect(connection.getHost(), remotePort);
            return true;
        } catch (IOException e) {
            System.err.println("Error connecting UDP socket: " + e.getMessage());
            return false;
        }
    }
   
    public synchronized boolean startVoiceSession(){

        if(voiceSession == null && udpConnection != null){

            try{
                voiceSession = VoiceSessionFactory.create(udpConnection);
                voiceSession.start();
                return true;
            } catch (LineUnavailableException e){
                System.err.println("Unable to start voice session: " + e.getMessage());
                return false;
            }

        }

        voiceSession.start();
        return true;

    }


    /**
     *  Create a MessageSession and start threads
     * 
     */
    public synchronized void startMessageSession(){

        ServerListener listener = new ServerListener(connection.getIn(), responseHandler);
        WriterThread writer = new WriterThread(connection, input, commandHandler);

        messageSession = new MessageSession(listener, writer);
        messageSession.start();
    }


    public synchronized void stopMessageSession(){
        messageSession.stop();
    }

    public synchronized void closeVoiceSession(){

        if (voiceSession == null) return;

        voiceSession.stop();
        voiceSession = null;

    }
    
    /**
     * Start the Message session
     */
    public void start() {

        startMessageSession();
    }

}
