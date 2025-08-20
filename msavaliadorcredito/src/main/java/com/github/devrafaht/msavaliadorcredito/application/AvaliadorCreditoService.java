package com.github.devrafaht.msavaliadorcredito.application;

import com.github.devrafaht.msavaliadorcredito.application.exception.DadosClienteNotFoundException;
import com.github.devrafaht.msavaliadorcredito.application.exception.ErroComunicacaoMicroservicesException;
import com.github.devrafaht.msavaliadorcredito.application.exception.ErroSolicitacaoCartaoException;
import com.github.devrafaht.msavaliadorcredito.domain.model.*;
import com.github.devrafaht.msavaliadorcredito.infra.clients.CartoesResourceClient;
import com.github.devrafaht.msavaliadorcredito.infra.clients.ClienteResourceClient;
import com.github.devrafaht.msavaliadorcredito.infra.mqueue.EmissaoCartaoPublisher;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class AvaliadorCreditoService {

    private final ClienteResourceClient clientesClient;
    private final CartoesResourceClient cartoesClient;
    private final EmissaoCartaoPublisher emissaoCartaoPublisher;

    public SituacaoCliente obterSituacaoCliente(String cpf) throws DadosClienteNotFoundException, ErroComunicacaoMicroservicesException {
        try {
            ResponseEntity<DadosCliente> dadosClienteResponse = clientesClient.dadosCliente(cpf);
            ResponseEntity<List<CartaoCliente>> cartoesResponse = cartoesClient.getCartoesByCliente(cpf);

            return SituacaoCliente
                    .builder()
                    .cliente(dadosClienteResponse.getBody())
                    .cartoes(cartoesResponse.getBody())
                    .build();
        }catch (FeignException.FeignClientException e){
            int status = e.status();

            if(status == HttpStatus.NOT_FOUND.value()){
                throw new DadosClienteNotFoundException("Dados do cliente não encontrados para o CPF informado.");
            }

            throw new ErroComunicacaoMicroservicesException(e.getMessage(), status);

        }
    }

    public RetornoAvaliacaoCliente realiazarAvalicao(String cpf, Long renda) throws DadosClienteNotFoundException, ErroComunicacaoMicroservicesException{
        try{
            ResponseEntity<DadosCliente> dadosClienteResponse = clientesClient.dadosCliente(cpf);
            ResponseEntity<List<Cartao>> cartoesResponse = cartoesClient.getCartoesRendaAte(renda);

            List<Cartao> cartoes = cartoesResponse.getBody();

            var listaCartoesAprovados = cartoes.stream().map(cartao -> {
                DadosCliente dadosCliente = dadosClienteResponse.getBody();

                BigDecimal limiteBasico = cartao.getLimiteBasico();
                BigDecimal rendaBD = BigDecimal.valueOf(renda);
                BigDecimal idadeBD = BigDecimal.valueOf(dadosCliente.getIdade());

                var fator = idadeBD.divide(BigDecimal.valueOf(10));
                BigDecimal limiteAprovado = fator.multiply(limiteBasico);

                CartaoAprovado aprovado = new CartaoAprovado();
                aprovado.setCartao(cartao.getNome());
                aprovado.setBandeira(cartao.getBandeira());
                aprovado.setLimiteAprovado(limiteAprovado);
                aprovado.setId(cartao.getId());

                return aprovado;
            }).toList();

            return new RetornoAvaliacaoCliente(listaCartoesAprovados);

        }catch (FeignException.FeignClientException e){
            int status = e.status();

            if(status == HttpStatus.NOT_FOUND.value()){
                throw new DadosClienteNotFoundException("Dados do cliente não encontrados para o CPF informado.");
            }

            throw new ErroComunicacaoMicroservicesException(e.getMessage(), status);

        }
    }

    public Object solicitarEmissaoCartao(DadosSolicitarEmissaoCartao dados){
        try{
            emissaoCartaoPublisher.solicitarCartao(dados);
            var protocolo = UUID.randomUUID().toString();
            return new ProtocoloSolicitacaoCartao(protocolo);
        }catch(Exception e){
            throw new ErroSolicitacaoCartaoException(e.getMessage());
        }
    }

}
