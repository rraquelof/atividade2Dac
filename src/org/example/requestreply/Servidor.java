
package org.example.requestreply;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Servidor {

    private static final int PORTA = 5000;

    private static final Map<String, Mensagem> respostasArmazenadas =
            new HashMap<>();

    public static void main(String[] args) {

        try (DatagramSocket socket = new DatagramSocket(PORTA)) {

            ProtocoloRequestReply protocolo =
                    new ProtocoloRequestReply(socket);

            System.out.println("Servidor iniciado na porta " + PORTA);
            System.out.println("Aguardando requisicoes...");

            while (true) {

                Mensagem requisicao = protocolo.getRequest();

                long requestId = requisicao.getRequestId();

                // Identifica o cliente
                InetAddress enderecoCliente = protocolo.getClientAddress();
                int portaCliente = protocolo.getClientPort();

                String identificador = enderecoCliente.getHostAddress()
                        + ":" + portaCliente
                        + ":" + requestId;

                // Verifica se a requisicao ja foi processada
                if (respostasArmazenadas.containsKey(identificador)) {

                    System.out.println(
                            "Requisicao duplicada! Reenviando resposta armazenada."
                    );

                    protocolo.sendReply(
                            respostasArmazenadas.get(identificador)
                    );

                    continue;
                }

                // Processa uma nova requisicao
                String argumento = new String(
                        requisicao.getArguments(),
                        StandardCharsets.UTF_8
                );

                System.out.println("Requisicao recebida: " + argumento);

                String resultado = "Resposta do servidor: " + argumento;

                Mensagem resposta = new Mensagem(
                        Mensagem.REPLY,
                        requestId,
                        requisicao.getRemoteReference(),
                        requisicao.getOperationId(),
                        resultado.getBytes(StandardCharsets.UTF_8)
                );

                // Armazena a resposta antes de envia-la
                respostasArmazenadas.put(identificador, resposta);

                // Envia a resposta ao cliente
                protocolo.sendReply(resposta);

                System.out.println("Resposta enviada!");
            }

        } catch (IOException e) {
            System.out.println("Erro no servidor: " + e.getMessage());
        }
    }
}
