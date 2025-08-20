package com.github.devrafaht.mscartoes.application;

import com.github.devrafaht.mscartoes.domain.Cartao;
import com.github.devrafaht.mscartoes.infra.repository.CartaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartaoService {

    private final CartaoRepository repository;

    @Transactional
    public Cartao save(Cartao cartao){

        log.info("Cartao que será salvo {}", cartao.getNome());

        cartao = repository.save(cartao);

        log.info("Cartao salvo {}", cartao.getNome());

        return cartao;
    }

    @Transactional(readOnly = true)
    public List<Cartao> getCartoesRendaMenorIgual(Long renda){
        BigDecimal rendaBigDecimal = BigDecimal.valueOf(renda);

        List<Cartao> cartoes = repository.findByRendaLessThanEqual(rendaBigDecimal);

        log.info("Retornando {} cartoes", cartoes.size());

        return cartoes;
    }

}
