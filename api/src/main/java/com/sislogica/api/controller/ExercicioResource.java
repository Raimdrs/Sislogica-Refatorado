package com.sislogica.api.controller;

import com.sislogica.api.domain.model.TipoExercicio;
import com.sislogica.api.dto.ExercicioRequestDTO;
import com.sislogica.api.dto.ExercicioResponseDTO;
import com.sislogica.api.dto.ProblemDetails;
import com.sislogica.api.dto.ResultadoCorrecaoDTO;
import com.sislogica.api.dto.SubmissaoRequestDTO;
import com.sislogica.api.service.CorrecaoService;
import com.sislogica.api.service.ExercicioService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

@Path("/api/v1/exercicios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Exercícios e Submissões", description = "Cadastro, listagem, submissão e correção automática de exercícios de lógica formal")
public class ExercicioResource {

    @Inject
    public ExercicioService exercicioService;

    @Inject
    public CorrecaoService correcaoService;

    @POST
    @Operation(summary = "Cadastrar exercício", description = "Cria um novo exercício prático de lógica formal com gabarito e explicação")
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Exercício criado com sucesso",
                    content = @Content(schema = @Schema(implementation = ExercicioResponseDTO.class))
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Dados inválidos (Problem Details RFC 9457)",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetails.class))
            )
    })
    public Response criarExercicio(@Valid ExercicioRequestDTO dto) {
        ExercicioResponseDTO criado = exercicioService.criar(dto);
        URI location = URI.create("/api/v1/exercicios/" + criado.id());
        return Response.created(location).entity(criado).build();
    }

    @GET
    @Operation(summary = "Listar exercícios", description = "Lista exercícios paginados no banco com filtro opcional por tipo")
    @APIResponse(responseCode = "200", description = "Lista de exercícios retornada com sucesso")
    public Response listarExercicios(
            @QueryParam("pagina") @PositiveOrZero(message = "A página deve ser maior ou igual a zero") @DefaultValue("0") int pagina,
            @QueryParam("tamanho") @Min(value = 1, message = "O tamanho deve ser de no mínimo 1") @DefaultValue("10") int tamanho,
            @QueryParam("tipo") TipoExercicio tipo
    ) {
        List<ExercicioResponseDTO> exercicios = exercicioService.listarPaginado(pagina, tamanho, tipo);
        return Response.ok(exercicios).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Buscar exercício por ID", description = "Retorna os detalhes de um exercício específico sem expor o gabarito")
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Exercício encontrado",
                    content = @Content(schema = @Schema(implementation = ExercicioResponseDTO.class))
            ),
            @APIResponse(responseCode = "404", description = "Exercício não encontrado")
    })
    public Response buscarExercicioPorId(@PathParam("id") @Positive(message = "O ID deve ser um número positivo") Long id) {
        return exercicioService.buscarPorId(id)
                .map(dto -> Response.ok(dto).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Remover exercício", description = "Remove um exercício e seu histórico de submissões")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Exercício removido com sucesso"),
            @APIResponse(responseCode = "404", description = "Exercício não encontrado")
    })
    public Response deletarExercicio(@PathParam("id") @Positive(message = "O ID deve ser um número positivo") Long id) {
        if (exercicioService.deletar(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    @Path("/{id}/submeter")
    @Operation(
            summary = "Submeter resposta de exercício",
            description = "Avalia automaticamente a resposta do aluno (múltipla escolha, tabela-verdade ou equivalência lógica), "
                    + "registra o histórico da tentativa e retorna pontuação e explicação passo a passo."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Submissão corrigida e registrada com sucesso",
                    content = @Content(schema = @Schema(implementation = ResultadoCorrecaoDTO.class))
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Resposta malformada ou campos obrigatórios ausentes (Problem Details RFC 9457)",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetails.class))
            ),
            @APIResponse(responseCode = "404", description = "Exercício não encontrado")
    })
    public Response submeterResposta(
            @PathParam("id") @Positive(message = "O ID deve ser um número positivo") Long id,
            @Valid SubmissaoRequestDTO dto
    ) {
        return correcaoService.submeterECorrigir(id, dto)
                .map(resultado -> {
                    URI location = URI.create("/api/v1/exercicios/" + id + "/submissoes/" + resultado.submissaoId());
                    return Response.created(location).entity(resultado).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/{id}/submissoes")
    @Operation(summary = "Listar histórico de submissões", description = "Lista as tentativas registradas para um exercício, com filtro opcional por aluno")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Histórico de submissões retornado com sucesso"),
            @APIResponse(responseCode = "404", description = "Exercício não encontrado")
    })
    public Response listarSubmissoes(
            @PathParam("id") @Positive(message = "O ID deve ser um número positivo") Long id,
            @QueryParam("aluno") String aluno,
            @QueryParam("pagina") @PositiveOrZero(message = "A página deve ser maior ou igual a zero") @DefaultValue("0") int pagina,
            @QueryParam("tamanho") @Min(value = 1, message = "O tamanho deve ser de no mínimo 1") @DefaultValue("10") int tamanho
    ) {
        return correcaoService.listarHistorico(id, aluno, pagina, tamanho)
                .map(lista -> Response.ok(lista).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/{id}/submissoes/{submissaoId}")
    @Operation(summary = "Buscar submissão específica", description = "Retorna os detalhes de uma submissão registrada para o exercício")
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Submissão encontrada",
                    content = @Content(schema = @Schema(implementation = ResultadoCorrecaoDTO.class))
            ),
            @APIResponse(responseCode = "404", description = "Exercício ou submissão não encontrados")
    })
    public Response buscarSubmissao(
            @PathParam("id") @Positive(message = "O ID do exercício deve ser positivo") Long id,
            @PathParam("submissaoId") @Positive(message = "O ID da submissão deve ser positivo") Long submissaoId
    ) {
        return correcaoService.buscarSubmissaoPorId(id, submissaoId)
                .map(dto -> Response.ok(dto).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }
}
