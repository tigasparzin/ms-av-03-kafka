package br.edu.microservices.financial;

import java.util.ArrayList;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(AtendimentoEncerradoException.class)
    public ProblemDetail encerrado(AtendimentoEncerradoException exception) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        body.setTitle("Atendimento encerrado");
        return body;
    }

    @ExceptionHandler(RetornoNaoConfirmadoException.class)
    public ProblemDetail retornoNaoConfirmado(RetornoNaoConfirmadoException exception) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "A alteração foi salva localmente, mas o retorno ao serviço central não foi confirmado. "
                + "O histórico central pode estar desatualizado. Consulte o atendimento antes de repetir o PUT.");
        body.setTitle("Retorno não confirmado");
        body.setProperty("persistido", true);
        body.setProperty("idChamado", exception.getEvento().idChamado());
        body.setProperty("idEvento", exception.getEvento().idEvento());
        body.setProperty("statusLocal", exception.getStatusLocal());
        body.setProperty("publicacao", "NAO_CONFIRMADA");
        body.setProperty("consulta", "/api/chamados/financeiro/" + exception.getEvento().idChamado());
        return body;
    }
    private ProblemDetail invalido(String detalhe) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhe);
        body.setTitle("Requisição inválida");
        return body;
    }

    @ExceptionHandler(ChamadoFinanceiroNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(ChamadoFinanceiroNaoEncontradoException exception) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        body.setTitle("Chamado financeiro não encontrado");
        return body;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = invalido("Revise os campos financeiros informados.");
        body.setProperty("campos", exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage()).toList());
        return handleExceptionInternal(exception, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = invalido("Revise o identificador e os campos financeiros informados.");
        var campos = new ArrayList<String>();
        exception.getParameterValidationResults().forEach(result ->
                result.getResolvableErrors().forEach(error -> campos.add(error.getDefaultMessage())));
        body.setProperty("campos", campos);
        return handleExceptionInternal(exception, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(exception,
                invalido("JSON inválido: confira os campos editáveis, tipos e valores permitidos."),
                headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(exception, invalido("O ID deve ser um inteiro positivo válido."),
                headers, status, request);
    }
}
