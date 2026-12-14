
package org.example.requestreply;

import java.io.*;
import java.util.Arrays;

public class Mensagem {

    // Tipos de mensagem
    public static final int REQUEST = 0;
    public static final int REPLY = 1;

    // Campos da mensagem
    private final int messageType;
    private final long requestId;
    private final String remoteReference;
    private final int operationId;
    private final byte[] arguments;

    // Construtor
    public Mensagem(int messageType, long requestId,
                    String remoteReference, int operationId,
                    byte[] arguments) {

        this.messageType = messageType;
        this.requestId = requestId;
        this.remoteReference = remoteReference;
        this.operationId = operationId;
        if (arguments == null) {
            throw new IllegalArgumentException("Os argumentos não podem ser nulos.");
        }

        this.arguments = Arrays.copyOf(arguments, arguments.length);
    }

    // Retorna o tipo da mensagem
    public int getMessageType() {
        return messageType;
    }

    // Retorna o identificador da requisição
    public long getRequestId() {
        return requestId;
    }

    // Retorna a referência do servidor remoto
    public String getRemoteReference() {
        return remoteReference;
    }

    // Retorna o identificador da operação
    public int getOperationId() {
        return operationId;
    }

    // Retorna os argumentos ou o resultado da operação
    public byte[] getArguments() {
        return Arrays.copyOf(arguments, arguments.length);
    }

    // Converte a mensagem em um vetor de bytes
    public byte[] toBytes() throws IOException {

        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(byteStream);

        output.writeInt(messageType);
        output.writeLong(requestId);
        output.writeUTF(remoteReference);
        output.writeInt(operationId);
        output.writeInt(arguments.length);
        output.write(arguments);

        output.flush();

        return byteStream.toByteArray();
    }

    // Reconstrói uma mensagem a partir de um vetor de bytes
    public static Mensagem fromBytes(byte[] data) throws IOException {

        ByteArrayInputStream byteStream = new ByteArrayInputStream(data);
        DataInputStream input = new DataInputStream(byteStream);

        int messageType = input.readInt();
        long requestId = input.readLong();
        String remoteReference = input.readUTF();
        int operationId = input.readInt();

        int argumentsLength = input.readInt();

        if (argumentsLength < 0 || argumentsLength > byteStream.available()) {
            throw new IOException("Tamanho dos argumentos inválido.");
        }

        byte[] arguments = new byte[argumentsLength];
        input.readFully(arguments);

        if (input.available() != 0) {
            throw new IOException("Dados adicionais na mensagem.");
        }

        if (messageType != REQUEST && messageType != REPLY) {
            throw new IOException("Tipo de mensagem inválido.");
        }

        return new Mensagem(
                messageType,
                requestId,
                remoteReference,
                operationId,
                arguments
        );
    }
}
