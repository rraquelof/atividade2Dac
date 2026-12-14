package org.example.requestreply;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class Cliente {

    private static final int PORTA_SERVIDOR = 5000;

    public static void main(String[] args) {

        try (DatagramSocket socket = new DatagramSocket()) {

            ProtocoloRequestReply protocolo =
                    new ProtocoloRequestReply(socket);

            InetAddress enderecoServidor =
                    InetAddress.getByName("localhost");

            String argumento = "Ola, servidor!";

            System.out.println("Enviando requisicao: " + argumento);

            Mensagem resposta = protocolo.doOperation(
                    "Servidor",
                    1,
                    argumento.getBytes(StandardCharsets.UTF_8),
                    enderecoServidor,
                    PORTA_SERVIDOR
            );

            String resultado = new String(
                    resposta.getArguments(),
                    StandardCharsets.UTF_8
            );

            System.out.println("Resposta recebida: " + resultado);

        } catch (IOException e) {
            System.out.println("Erro no cliente: " + e.getMessage());
        }
    }
}