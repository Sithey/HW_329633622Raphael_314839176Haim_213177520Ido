package exe3KnockKnock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;

    public ClientHandler(Socket clientSocket){
        this.clientSocket = clientSocket;
    }


    @Override
    public void run() {

        try (Socket socket = clientSocket;
             BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)){

            String inputLine;
            KnockKnockProtocol protocol = new KnockKnockProtocol();
            out.println(protocol.processInput(null));

            while ((inputLine = in.readLine()) != null){
                if (inputLine.equals("q")){
                    break;
                }
                out.println(protocol.processInput(inputLine));
            }
        }catch (IOException e){
            System.err.println("Error: " + e.getMessage());
        }

    }
}
