# Protocolo Request-Reply com Java e UDP

## Sobre o projeto

Este projeto implementa o protocolo de comunicação Request-Reply utilizando Java e UDP, com base nos conceitos apresentados no capítulo 5 do livro de Coulouris.

O sistema permite que um cliente envie requisições a um servidor, que processa a mensagem e retorna uma resposta.

A implementação inclui:
- Envio e recebimento de mensagens utilizando UDP.
- Identificação das requisições por meio de um ID.
- Verificação do tipo de mensagem (REQUEST ou REPLY).
- Timeout de 5 segundos para aguardar respostas.
- Até 3 tentativas de envio em caso de ausência de resposta.
- Armazenamento de respostas para evitar o processamento de requisições duplicadas.

## Estrutura do projeto

- `Mensagem.java`: define a estrutura das mensagens e os métodos de serialização e desserialização.
- `ProtocoloRequestReply.java`: implementa as operações de envio e recebimento, controle de timeout e retransmissões.
- `Servidor.java`: recebe as requisições, processa as mensagens e envia as respostas.
- `Cliente.java`: envia requisições ao servidor e recebe as respostas.

## Como executar

1. Abra o projeto no IntelliJ IDEA.
2. Execute a classe `Servidor.java`.
3. Aguarde a mensagem indicando que o servidor está aguardando requisições.
4. Sem fechar o servidor, execute a classe `Cliente.java`.
5. Observe os resultados nos consoles das duas execuções.

## Como testar e visualizar os resultados

### 1. Teste de comunicação normal

- Execute primeiro o `Servidor.java`.
- Em seguida, execute o `Cliente.java`.
- Verifique se a requisição foi enviada e a resposta recebida.

**Console do cliente:**

```text
Enviando requisicao: Ola, servidor!
Tentativa 1 de envio...
Resposta recebida: Resposta do servidor: Ola, servidor!
```

**Console do servidor:**

```text
Servidor iniciado na porta 5000
Aguardando requisicoes...
Requisicao recebida: Ola, servidor!
Resposta enviada!
```

### 2. Teste de timeout e retransmissão

- Pare a execução do servidor.
- Execute novamente o `Cliente.java`.
- Como não haverá servidor para responder, o cliente aguardará 5 segundos e tentará enviar a requisição novamente.
- Após três tentativas sem resposta, será exibida uma mensagem de falha.

**Resultado esperado no console do cliente:**

```text
Enviando requisicao: Ola, servidor!
Tentativa 1 de envio...
Timeout! Nenhuma resposta recebida.
Tentativa 2 de envio...
Timeout! Nenhuma resposta recebida.
Tentativa 3 de envio...
Timeout! Nenhuma resposta recebida.
Erro no cliente: Falha na comunicação: limite de tentativas atingido.
```

### 3. Teste de requisições duplicadas

Esse teste simula a perda de uma resposta para verificar se o servidor consegue identificar uma requisição repetida.

- Abra `Servidor.java`.
- Localize a linha `protocolo.sendReply(resposta);`.
- Substitua temporariamente por:

```java
if (requestId == 1) {
    System.out.println("Simulando perda da resposta...");
} else {
    protocolo.sendReply(resposta);
}
```

- Reinicie o servidor.
- Execute o cliente. Na primeira tentativa, o servidor não enviará a resposta.
- Quando o cliente retransmitir a requisição, o servidor identificará a duplicidade e reenviará a resposta armazenada.

**Resultado esperado no console do servidor:**

```text
Requisicao recebida: Ola, servidor!
Simulando perda da resposta...
Requisicao duplicada! Reenviando resposta armazenada.
```

Após o teste, restaure a linha original:

```java
protocolo.sendReply(resposta);
```

## Observação

O servidor utiliza a porta 5000 e o cliente se conecta ao endereço `localhost`. Os testes devem ser executados na mesma máquina, com o servidor iniciado antes do cliente, exceto no teste de timeout.
