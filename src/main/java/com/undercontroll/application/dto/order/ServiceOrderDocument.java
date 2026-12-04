package com.undercontroll.application.dto.order;

import java.util.List;

public record ServiceOrderDocument(
        String numeroOs,
        String os,
        String nf,
        String data,
        String loja,

        List<ServiceOrderProductInfo> produtos,

        String nome,
        String endereco,
        String telefone,
        String recepcao,

        List<ServiceOrderPartInfo> pecas,
        String total,

        String dataConserto,
        String tecnico,

        Boolean garantiaFabrica,
        Boolean orcamento,
        Boolean retornoGarantia
) {

}
