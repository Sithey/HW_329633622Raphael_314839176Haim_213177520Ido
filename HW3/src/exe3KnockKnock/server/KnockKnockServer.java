package exe3KnockKnock.server;
import exe3KnockKnock.client.ClientHandler;
import exe3KnockKnock.client.ClientRegistry;
import exe3KnockKnock.protocol.ConversationProtocol;
import exe3KnockKnock.protocol.KnockKnockProtocol;
import exe3KnockKnock.protocol.RuppinRegistrationProtocol;

import java.net.*;
import java.io.*;
import java.util.function.Supplier;

public class KnockKnockServer {
    public static void main(String[] args) throws IOException {
        try (ServerSocket knockknockSocket = new ServerSocket(4444); ServerSocket ruppinSocket = new ServerSocket(4445)){
            ClientRegistry registry = new ClientRegistry();
            new Thread(() -> listen(ruppinSocket, () -> new RuppinRegistrationProtocol(registry))).start();
            listen(knockknockSocket, KnockKnockProtocol::new);
        }
    }

    private static void listen(ServerSocket serverSocket, Supplier<ConversationProtocol> protocolSupplier){
        try {
            while (true){
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket, protocolSupplier.get())).start();
            }
        } catch (IOException e){
            System.err.println("Error on port: " + serverSocket.getLocalPort() + " : " + e.getMessage());
        }
    }
}
