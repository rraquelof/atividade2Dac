
package org.example.requestreply;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;
import java.net.SocketTimeoutException;
import java.util.concurrent.atomic.AtomicLong;

public class ProtocoloRequestReply {

    private final DatagramSocket socket;

    // Armazena o endereço e a porta do último cliente
    private InetAddress clientAddress;
    private int clientPort;
    private static final AtomicLong contadorRequisicoes = new AtomicLong(0);

    // Construtor
    public ProtocoloRequestReply(DatagramSocket socket) {
        this.socket = socket;
    }

    /**
     * Aguarda e recebe uma requisição UDP de um cliente.
     *
     * @return mensagem recebida do cliente.
     * @throws IOException caso ocorra algum erro na comunicação.
     */
    public Mensagem getRequest() throws IOException {

        // Buffer para receber os dados do pacote UDP
        byte[] buffer = new byte[65507];

        // Cria o pacote que armazenará a mensagem recebida
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

        // Aguarda a chegada de uma requisição
        socket.receive(packet);

        // Armazena o endereço IP e a porta do cliente
        clientAddress = packet.getAddress();
        clientPort = packet.getPort();

        // Extrai somente os bytes efetivamente recebidos
        byte[] data = Arrays.copyOfRange(
                packet.getData(),
                packet.getOffset(),
                packet.getOffset() + packet.getLength()
        );

        // Reconstrói a mensagem recebida
        Mensagem mensagem = Mensagem.fromBytes(data);

        // Verifica se a mensagem é uma requisição
        if (mensagem.getMessageType() != Mensagem.REQUEST) {
            throw new IOException("Mensagem recebida não é uma requisição.");
        }

        return mensagem;
    }

    public void sendReply(Mensagem mensagem) throws IOException {
        if (clientAddress == null || clientPort == 0) {
            throw new IOException("Nenhuma requisição foi recebida.");
        }

        if (mensagem.getMessageType() != Mensagem.REPLY) {
            throw new IOException("A mensagem enviada não é uma resposta.");
        }

        byte[] data = mensagem.toBytes();

        DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                clientAddress,
                clientPort
        );

        socket.send(packet);
    }

    public Mensagem doOperation(String remoteReference,
                                int operationId,
                                byte[] arguments,
                                InetAddress serverAddress,
                                int serverPort) throws IOException {

        final int MAX_TENTATIVAS = 3;
        final int TIMEOUT = 5000;

        socket.setSoTimeout(TIMEOUT);

        long requestId = contadorRequisicoes.incrementAndGet();

        Mensagem requisicao = new Mensagem(
                Mensagem.REQUEST,
                requestId,
                remoteReference,
                operationId,
                arguments
        );

        byte[] data = requisicao.toBytes();

        DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                serverAddress,
                serverPort
        );

        for (int tentativa = 1; tentativa <= MAX_TENTATIVAS; tentativa++) {

            System.out.println("Tentativa " + tentativa + " de envio...");

            socket.send(packet);

            try {
                byte[] buffer = new byte[65507];

                DatagramPacket respostaPacket =
                        new DatagramPacket(buffer, buffer.length);

                socket.receive(respostaPacket);

                if (!respostaPacket.getAddress().equals(serverAddress)
                        || respostaPacket.getPort() != serverPort) {
                    throw new IOException("Resposta recebida de um servidor desconhecido.");
                }

                byte[] respostaData = Arrays.copyOfRange(
                        respostaPacket.getData(),
                        respostaPacket.getOffset(),
                        respostaPacket.getOffset() + respostaPacket.getLength()
                );

                Mensagem resposta = Mensagem.fromBytes(respostaData);

                if (resposta.getMessageType() != Mensagem.REPLY) {
                    throw new IOException("Mensagem recebida não é uma resposta.");
                }

                if (resposta.getRequestId() != requestId) {
                    throw new IOException("Identificador da resposta inválido.");
                }

                if (resposta.getOperationId() != operationId) {
                    throw new IOException("Identificador da operação inválido.");
                }

                if (!resposta.getRemoteReference().equals(remoteReference)) {
                    throw new IOException("Referência remota inválida.");
                }

                return resposta;

            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Nenhuma resposta recebida.");
            }
        }

        throw new IOException(
                "Falha na comunicação: limite de tentativas atingido."
        );
    }

    public InetAddress getClientAddress() {
        return clientAddress;
    }

    public int getClientPort() {
        return clientPort;
    }
}
