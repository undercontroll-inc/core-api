package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightCoberturaMatchJson(
        @JsonProperty("nivel_1_exato") int nivel1Exato,
        @JsonProperty("nivel_2_marca_categoria") int nivel2MarcaCategoria,
        @JsonProperty("nivel_3_categoria") int nivel3Categoria,
        @JsonProperty("sem_match") int semMatch
) {
}
