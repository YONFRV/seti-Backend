package com.seti.btg.funds.application.domain.service;

import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.repository.FundRepository;
import com.seti.btg.funds.domain.service.FundService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FundService - Pruebas unitarias")
class FundServiceTest {

    @Mock
    private FundRepository fundRepository;

    @InjectMocks
    private FundService fundService;

    private UUID fundId;
    private FundModel fundModel;

    @BeforeEach
    void setUp() {
        fundId = UUID.randomUUID();
        fundModel = FundModel.builder()
                .id(fundId)
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minAmount(75_000L)
                .category("FPV")
                .state(true)
                .build();
    }


    @Test
    @DisplayName("findById - OK: retorna fondo existente")
    void findById_ok_returnsFund() {
        when(fundRepository.findFundById(fundId)).thenReturn(Optional.of(fundModel));

        FundModel result = fundService.findById(fundId);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("FPV_BTG_PACTUAL_RECAUDADORA");
        assertThat(result.getMinAmount()).isEqualTo(75_000L);
    }

    @Test
    @DisplayName("findById - ERROR: fondo no encontrado lanza NotFoundException")
    void findById_notFound_throwsNotFoundException() {
        when(fundRepository.findFundById(fundId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fundService.findById(fundId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Fund no encontrado");
    }


    @Test
    @DisplayName("createFund - OK: guarda y retorna el fondo creado")
    void createFund_ok_savesAndReturnsFund() {
        when(fundRepository.save(fundModel)).thenReturn(fundModel);

        FundModel result = fundService.createFund(fundModel);

        assertThat(result).isEqualTo(fundModel);
        verify(fundRepository).save(fundModel);
    }

    @Test
    @DisplayName("createFund - ERROR: excepción del repositorio se propaga como RuntimeException")
    void createFund_repositoryThrows_propagatesAsRuntimeException() {
        when(fundRepository.save(any())).thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> fundService.createFund(fundModel))
                .isInstanceOf(RuntimeException.class);
    }


    @Test
    @DisplayName("fallFund - OK: retorna lista de todos los fondos BTG")
    void fallFund_ok_returnsAllFunds() {
        List<FundModel> fondos = List.of(
                FundModel.builder().id(UUID.randomUUID()).name("FPV_BTG_PACTUAL_RECAUDADORA").minAmount(75_000L).category("FPV").build(),
                FundModel.builder().id(UUID.randomUUID()).name("FPV_BTG_PACTUAL_ECOPETROL").minAmount(125_000L).category("FPV").build(),
                FundModel.builder().id(UUID.randomUUID()).name("DEUDAPRIVADA").minAmount(50_000L).category("FIC").build(),
                FundModel.builder().id(UUID.randomUUID()).name("FDO-ACCIONES").minAmount(250_000L).category("FIC").build(),
                FundModel.builder().id(UUID.randomUUID()).name("FPV_BTG_PACTUAL_DINAMICA").minAmount(100_000L).category("FPV").build()
        );
        when(fundRepository.finAll()).thenReturn(fondos);

        List<FundModel> result = fundService.fallFund();

        assertThat(result).hasSize(5);
        assertThat(result).extracting(FundModel::getName)
                .contains("FPV_BTG_PACTUAL_RECAUDADORA", "FDO-ACCIONES", "DEUDAPRIVADA");
    }

    @Test
    @DisplayName("fallFund - OK: retorna lista vacía cuando no hay fondos")
    void fallFund_ok_returnsEmptyList() {
        when(fundRepository.finAll()).thenReturn(List.of());

        List<FundModel> result = fundService.fallFund();

        assertThat(result).isEmpty();
    }
}