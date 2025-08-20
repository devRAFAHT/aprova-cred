package com.github.devrafaht.mscartoes.infra.mqueue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.devrafaht.mscartoes.domain.Cartao;
import com.github.devrafaht.mscartoes.domain.ClienteCartao;
import com.github.devrafaht.mscartoes.domain.DadosSolicitarEmissaoCartao;
import com.github.devrafaht.mscartoes.infra.repository.CartaoRepository;
import com.github.devrafaht.mscartoes.infra.repository.ClienteCartaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmissoCartaoSubscriber {

    private final CartaoRepository repository;
    private final ClienteCartaoRepository clienteCartaoRepository;

    @RabbitListener(queues = "${mq.queues.emissao-cartoes}")
    public void receberSolicitacaoEmissao(@Payload String payload) {
        log.info("Recebendo solicitação de emissão de cartão. Payload: {}", payload);
        try {
            var mapper = new ObjectMapper();
            DadosSolicitarEmissaoCartao dadosSolicitarEmissaoCartao = mapper.readValue(payload, DadosSolicitarEmissaoCartao.class);

            log.info("Dados processados: idCartao={}, cpf={}, limiteLiberado={}",
                    dadosSolicitarEmissaoCartao.getIdCartao(),
                    dadosSolicitarEmissaoCartao.getCpf(),
                    dadosSolicitarEmissaoCartao.getLimiteLiberado());

            Cartao cartao = repository.findById(dadosSolicitarEmissaoCartao.getIdCartao())
                    .orElseThrow(() -> {
                        log.error("Cartão não encontrado para id: {}", dadosSolicitarEmissaoCartao.getIdCartao());
                        return new IllegalArgumentException("Cartão não encontrado");
                    });

            ClienteCartao clienteCartao = new ClienteCartao();
            clienteCartao.setCartao(cartao);
            clienteCartao.setCpf(dadosSolicitarEmissaoCartao.getCpf());
            clienteCartao.setLimite(dadosSolicitarEmissaoCartao.getLimiteLiberado());

            clienteCartaoRepository.save(clienteCartao);

            log.info("ClienteCartao salvo com sucesso. CPF: {}", clienteCartao.getCpf());
        } catch (JsonProcessingException e) {
            log.error("Erro ao processar o payload JSON: {}", payload, e);
        } catch (Exception e) {
            log.error("Erro inesperado ao processar solicitação de emissão: {}", e.getMessage(), e);
        }
    }
}
