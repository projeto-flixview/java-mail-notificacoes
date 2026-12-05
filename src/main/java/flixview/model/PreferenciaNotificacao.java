package flixview.model;

public class PreferenciaNotificacao {

    private Integer idUsuario;
    private Boolean processamentoConcluido;
    private Boolean falhaProcessamento;
    private Boolean catalogoAtualizado;
    private Boolean insightPositivo;
    private Boolean insightAlerta;
    private Boolean insightRisco;
    private Boolean insightOportunidade;

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Boolean getProcessamentoConcluido() {
        return processamentoConcluido;
    }

    public void setProcessamentoConcluido(Boolean processamentoConcluido) {
        this.processamentoConcluido = processamentoConcluido;
    }

    public Boolean getFalhaProcessamento() {
        return falhaProcessamento;
    }

    public void setFalhaProcessamento(Boolean falhaProcessamento) {
        this.falhaProcessamento = falhaProcessamento;
    }

    public Boolean getCatalogoAtualizado() {
        return catalogoAtualizado;
    }

    public void setCatalogoAtualizado(Boolean catalogoAtualizado) {
        this.catalogoAtualizado = catalogoAtualizado;
    }

    public Boolean getInsightPositivo() {
        return insightPositivo;
    }

    public void setInsightPositivo(Boolean insightPositivo) {
        this.insightPositivo = insightPositivo;
    }

    public Boolean getInsightAlerta() {
        return insightAlerta;
    }

    public void setInsightAlerta(Boolean insightAlerta) {
        this.insightAlerta = insightAlerta;
    }

    public Boolean getInsightRisco() {
        return insightRisco;
    }

    public void setInsightRisco(Boolean insightRisco) {
        this.insightRisco = insightRisco;
    }

    public Boolean getInsightOportunidade() {
        return insightOportunidade;
    }

    public void setInsightOportunidade(Boolean insightOportunidade) {
        this.insightOportunidade = insightOportunidade;
    }
}