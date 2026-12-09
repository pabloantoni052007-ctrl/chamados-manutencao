package com.senai.chamados.exception;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

// Converte as excecoes lancadas em qualquer controller em respostas JSON padronizadas (ErroResponse)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 400: campos que nao passaram nas anotacoes de validacao (@NotBlank, @Size, @NotNull)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            // putIfAbsent: se um campo tiver mais de um erro, mostra so o primeiro
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        ErroResponse corpo = new ErroResponse(HttpStatus.BAD_REQUEST.value(), "Requisição inválida",
                "Um ou mais campos estão inválidos", LocalDateTime.now(), campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    // 400: JSON malformado ou valor que nao existe no enum (ex.: prioridade "URGENTE")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonInvalido(HttpMessageNotReadableException ex) {
        String mensagem = "Corpo da requisição inválido ou malformado";

        // Quando o problema e um enum invalido, informa o campo e os valores aceitos
        if (ex.getCause() instanceof InvalidFormatException causa && causa.getTargetType().isEnum()) {
            mensagem = "Valor '" + causa.getValue() + "' inválido para o campo '" + nomeDoCampo(causa)
                    + "'. Valores aceitos: " + Arrays.toString(causa.getTargetType().getEnumConstants());
        }
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida", mensagem);
    }

    // 400: parametro da URL com tipo errado (ex.: /chamados/abc, quando o id deveria ser numero)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        String mensagem = "Valor '" + ex.getValue() + "' inválido para o parâmetro '" + ex.getName() + "'";
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida", mensagem);
    }

    // 404: id de chamado ou categoria que nao existe
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return montar(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    // 404: rota que nao existe na API (ex.: GET /xyz)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> tratarRotaInexistente(NoResourceFoundException ex) {
        return montar(HttpStatus.NOT_FOUND, "Recurso não encontrado",
                "A rota /" + ex.getResourcePath() + " não existe");
    }

    // 405: rota existe, mas nao aceita o metodo HTTP usado (ex.: DELETE /categorias)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
        return montar(HttpStatus.METHOD_NOT_ALLOWED, "Método não permitido",
                "O método " + ex.getMethod() + " não é suportado nesta rota");
    }

    // 415: corpo enviado sem Content-Type application/json
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResponse> tratarTipoDeMidia(HttpMediaTypeNotSupportedException ex) {
        return montar(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de mídia não suportado",
                "Envie o corpo da requisição como application/json");
    }

    // 500: qualquer erro nao previsto; o detalhe vai para o log e nao para o cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return montar(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde");
    }

    private ResponseEntity<ErroResponse> montar(HttpStatus status, String erro, String mensagem) {
        ErroResponse corpo = new ErroResponse(status.value(), erro, mensagem, LocalDateTime.now(), null);
        return ResponseEntity.status(status).body(corpo);
    }

    // Pega o nome do campo do JSON onde o erro aconteceu (o ultimo item do caminho)
    private String nomeDoCampo(InvalidFormatException ex) {
        List<JsonMappingException.Reference> caminho = ex.getPath();
        if (caminho.isEmpty()) {
            return "desconhecido";
        }
        return caminho.get(caminho.size() - 1).getFieldName();
    }
}
