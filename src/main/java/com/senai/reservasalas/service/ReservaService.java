package com.senai.reservasalas.service;

import com.senai.reservasalas.dto.ReservaCancelamentoResponse;
import com.senai.reservasalas.dto.ReservaListaResponse;
import com.senai.reservasalas.dto.ReservaRequest;
import com.senai.reservasalas.dto.ReservaResponse;
import com.senai.reservasalas.entity.Reserva;
import com.senai.reservasalas.entity.Sala;
import com.senai.reservasalas.entity.StatusReserva;
import com.senai.reservasalas.exception.ConflitoException;
import com.senai.reservasalas.exception.PeriodoInvalidoException;
import com.senai.reservasalas.exception.RecursoNaoEncontradoException;
import com.senai.reservasalas.exception.RegraNegocioException;
import com.senai.reservasalas.repository.ReservaRepository;
import com.senai.reservasalas.repository.SalaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservaService {

    private static final Sort ORDEM_PADRAO = Sort.by("dataHoraInicio", "id");

    private final ReservaRepository reservaRepository;
    private final SalaRepository salaRepository;

    public ReservaService(ReservaRepository reservaRepository, SalaRepository salaRepository) {
        this.reservaRepository = reservaRepository;
        this.salaRepository = salaRepository;
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest request) {
        Sala sala = validarReserva(request, null);
        Reserva reserva = new Reserva(
                request.responsavel().trim(),
                request.emailResponsavel().trim(),
                request.quantidadeParticipantes(),
                request.dataHoraInicio(),
                request.dataHoraFim(),
                request.finalidade().trim(),
                sala);
        return ReservaResponse.from(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaListaResponse> listar(Long salaId, StatusReserva status) {
        List<Reserva> reservas;
        if (salaId != null && status != null) {
            reservas = reservaRepository.findBySalaIdAndStatus(salaId, status, ORDEM_PADRAO);
        } else if (salaId != null) {
            reservas = reservaRepository.findBySalaId(salaId, ORDEM_PADRAO);
        } else if (status != null) {
            reservas = reservaRepository.findByStatus(status, ORDEM_PADRAO);
        } else {
            reservas = reservaRepository.findAll(ORDEM_PADRAO);
        }
        return reservas.stream().map(ReservaListaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscarPorId(Long id) {
        return ReservaResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ReservaResponse atualizar(Long id, ReservaRequest request) {
        Reserva reserva = buscarEntidade(id);
        Sala sala = validarReserva(request, id);
        // id e status são preservados; apenas os dados editáveis e a sala mudam
        reserva.atualizarDados(
                request.responsavel().trim(),
                request.emailResponsavel().trim(),
                request.quantidadeParticipantes(),
                request.dataHoraInicio(),
                request.dataHoraFim(),
                request.finalidade().trim(),
                sala);
        return ReservaResponse.from(reserva);
    }

    @Transactional
    public ReservaCancelamentoResponse cancelar(Long id) {
        Reserva reserva = buscarEntidade(id);
        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new ConflitoException("Reserva já está cancelada");
        }
        if (reserva.getStatus() == StatusReserva.CONCLUIDA) {
            throw new ConflitoException("Reserva concluída não pode ser cancelada");
        }
        reserva.cancelar();
        return ReservaCancelamentoResponse.from(reserva);
    }

    /**
     * Regras comuns a cadastro e atualização. Retorna a sala validada.
     *
     * @param reservaIdIgnorada id da reserva em atualização (não conta como conflito consigo mesma);
     *                          {@code null} no cadastro
     */
    private Sala validarReserva(ReservaRequest request, Long reservaIdIgnorada) {
        // 1) período válido
        if (!request.dataHoraInicio().isBefore(request.dataHoraFim())) {
            throw new PeriodoInvalidoException("A data e hora de início devem ser anteriores à data e hora de término");
        }

        // 2) sala existe (linha bloqueada até o fim da transação para evitar reservas simultâneas)
        Sala sala = salaRepository.findByIdParaReserva(request.salaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada: id " + request.salaId()));

        // 3) sala ativa
        if (!sala.isAtiva()) {
            throw new RegraNegocioException("Sala inativa");
        }

        // 4) capacidade
        if (request.quantidadeParticipantes() > sala.getCapacidade()) {
            throw new RegraNegocioException("Capacidade da sala excedida: a sala comporta "
                    + sala.getCapacidade() + " pessoas e foram informados " + request.quantidadeParticipantes());
        }

        // 5) conflito de horário com outra reserva AGENDADA da mesma sala
        boolean conflito = reservaIdIgnorada == null
                ? reservaRepository.existsConflito(sala.getId(), request.dataHoraInicio(), request.dataHoraFim())
                : reservaRepository.existsConflitoIgnorando(sala.getId(), request.dataHoraInicio(),
                        request.dataHoraFim(), reservaIdIgnorada);
        if (conflito) {
            throw new ConflitoException("Já existe uma reserva agendada para esta sala em horário conflitante");
        }

        return sala;
    }

    private Reserva buscarEntidade(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada: id " + id));
    }
}
