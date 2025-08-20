package com.github.devrafaht.mscartoes.application.representation;

import com.github.devrafaht.mscartoes.domain.BandeiraCartao;
import com.github.devrafaht.mscartoes.domain.Cartao;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartaoSaveRequest {

    private String nome;
    private BandeiraCartao bandeiraCartao;
    private BigDecimal renda;
    private BigDecimal limiteBasico;

    public Cartao toModel(){
        return new Cartao(nome, bandeiraCartao, renda, limiteBasico);
    }

}
