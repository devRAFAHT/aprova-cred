package com.github.devrafaht.mscartoes.application;

import com.github.devrafaht.mscartoes.application.representation.CartaoSaveRequest;
import com.github.devrafaht.mscartoes.application.representation.CartoesPorClienteResponse;
import com.github.devrafaht.mscartoes.domain.Cartao;
import com.github.devrafaht.mscartoes.domain.ClienteCartao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/cartoes")
public class CartoesResource {

    private final CartaoService service;
    private final ClienteCartaoService clienteCartaoService;

    @PostMapping
    public ResponseEntity cadastra(@RequestBody CartaoSaveRequest request){
        var cartao = request.toModel();

        log.info("Cartao no reource {}", cartao.getNome());

        service.save(cartao);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping(params = "renda")
    public ResponseEntity<List<Cartao>> getCartoesRendaAte(@RequestParam("renda") Long renda){
        List<Cartao> cartoes = service.getCartoesRendaMenorIgual(renda);
        return ResponseEntity.ok().body(cartoes);
    }

    @GetMapping(params = "cpf")
    public ResponseEntity<List<CartoesPorClienteResponse>> getCartoesByCliente(@RequestParam("cpf") String cpf){
        List<ClienteCartao> cartoesCliente = clienteCartaoService.listCartoesByCpf(cpf);

        List<CartoesPorClienteResponse> cartoesClienteResult = cartoesCliente.stream()
                .map(CartoesPorClienteResponse::fromModel).toList();

        return ResponseEntity.ok(cartoesClienteResult);
    }

}
