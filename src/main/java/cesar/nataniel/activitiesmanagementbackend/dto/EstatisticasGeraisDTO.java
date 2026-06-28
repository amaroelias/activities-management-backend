package cesar.nataniel.activitiesmanagementbackend.dto;

import lombok.Data;

@Data
public class EstatisticasGeraisDTO {
    private String usuario;
    private double porcentagemCorretas;
    private long totalRespostas;

    public EstatisticasGeraisDTO(String usuario, long totalRespostas, long totalCorretas) {
        this.usuario = usuario;
        this.totalRespostas = totalRespostas;
        // calcula % se o total de respostas for maior que 0
        this.porcentagemCorretas = totalRespostas > 0
                ? ((double) totalCorretas / totalRespostas) * 100.0
                : 0.0;
    }
}
