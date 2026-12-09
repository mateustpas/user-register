package dev.mateustpas.user_register.business.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnderecoDTO {

    private Long id;
    private String estado;
    private String cidade;
    private String rua;
    private String numero;
    private String complemento;
    private String cep;
}
