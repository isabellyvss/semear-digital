package br.org.semeardigital.web;

import br.org.semeardigital.domain.EntregaDuplicadaException;
import br.org.semeardigital.domain.RegraNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

/** Mensagens amigáveis para o usuário, sem stack trace nem detalhes técnicos (RNF02). */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM");

    @ExceptionHandler(EntregaDuplicadaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Dtos.Erro duplicada(EntregaDuplicadaException e) {
        return new Dtos.Erro(e.getMessage(), "Última retirada em " + DATA.format(e.getDataUltimaRetirada()) + ".");
    }

    @ExceptionHandler(RegraNegocioException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Dtos.Erro regra(RegraNegocioException e) {
        return new Dtos.Erro(e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Dtos.Erro validacao(MethodArgumentNotValidException e) {
        String campos = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return new Dtos.Erro("Verifique os dados informados.", campos);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Dtos.Erro inesperado(Exception e) {
        log.error("Erro inesperado", e);
        return new Dtos.Erro("Erro ao processar a solicitação. Tente novamente.", null);
    }
}
