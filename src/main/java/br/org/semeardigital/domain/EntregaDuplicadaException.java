package br.org.semeardigital.domain;

import java.time.LocalDateTime;

/** Lançada quando a família já retirou a cesta no mês de referência (RF03). */
public class EntregaDuplicadaException extends RuntimeException {

    private final LocalDateTime dataUltimaRetirada;

    public EntregaDuplicadaException(String nomeFamilia, LocalDateTime dataUltimaRetirada) {
        super(nomeFamilia + " já retirou a cesta deste mês.");
        this.dataUltimaRetirada = dataUltimaRetirada;
    }

    public LocalDateTime getDataUltimaRetirada() {
        return dataUltimaRetirada;
    }
}
