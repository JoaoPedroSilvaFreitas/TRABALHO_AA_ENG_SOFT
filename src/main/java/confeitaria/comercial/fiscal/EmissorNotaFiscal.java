package confeitaria.comercial.fiscal;

import java.util.UUID;

public class EmissorNotaFiscal {

    public String gerarDocumentoFiscalEletronico(
            String documentoDestinatario,
            String razaoOuNomeDestinatario,
            double valorTotalNota,
            String discriminacaoServicosOuProdutos) {
        String protocolo = "NF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format(
                "<NFe protocolo=\"%s\"><Destinatario cpf=\"%s\">%s</Destinatario><Valor>%.2f</Valor><Itens>%s</Itens></NFe>",
                protocolo,
                documentoDestinatario,
                razaoOuNomeDestinatario,
                valorTotalNota,
                discriminacaoServicosOuProdutos);
    }
}