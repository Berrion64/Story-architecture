package epic.equipment.application;

import epic.equipment.domain.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetEquipmentCatalogUseCaseTest {

    @Mock
    private EquipmentRepository repository;

    @Mock
    private EquipmentOutputMapper mapper;

    private GetEquipmentCatalogUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetEquipmentCatalogUseCase(
                repository,
                mapper
        );
    }

    @Test
    void givenEquipment_whenExecuting_thenReturnsMappedEquipment() {
        Weapon weapon = new Weapon(
                new EquipmentId("longsword"),
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        EquipmentOutput expectedOutput = new EquipmentOutput(
                "longsword",
                "Épée longue",
                "WEAPON",
                "1d8",
                "STRENGTH",
                null,
                null,
                null
        );

        when(repository.findAll()).thenReturn(List.of(weapon));
        when(mapper.toOutput(weapon)).thenReturn(expectedOutput);

        List<EquipmentOutput> outputs = useCase.execute();

        assertThat(outputs).containsExactly(expectedOutput);
    }

    @Test
    void givenMultipleEquipment_whenExecuting_thenReturnsAllOutputs() {
        Weapon weapon = new Weapon(
                new EquipmentId("longsword"),
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        Potion potion = new Potion(
                new EquipmentId("healing-potion"),
                "Potion de soin",
                "2d4 + 2"
        );

        EquipmentOutput weaponOutput = new EquipmentOutput(
                "longsword",
                "Épée longue",
                "WEAPON",
                "1d8",
                "STRENGTH",
                null,
                null,
                null
        );

        EquipmentOutput potionOutput = new EquipmentOutput(
                "healing-potion",
                "Potion de soin",
                "POTION",
                null,
                null,
                null,
                null,
                "2d4 + 2"
        );

        when(repository.findAll()).thenReturn(List.of(weapon, potion));
        when(mapper.toOutput(weapon)).thenReturn(weaponOutput);
        when(mapper.toOutput(potion)).thenReturn(potionOutput);

        List<EquipmentOutput> outputs = useCase.execute();

        assertThat(outputs)
                .containsExactly(weaponOutput, potionOutput)
                .inOrder();
    }

    @Test
    void givenEmptyRepository_whenExecuting_thenReturnsEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        List<EquipmentOutput> outputs = useCase.execute();

        assertThat(outputs).isEmpty();
    }

    @Test
    void givenRepository_whenExecuting_thenRetrievesCatalog() {
        when(repository.findAll()).thenReturn(List.of());

        useCase.execute();

        verify(repository).findAll();
    }

    @Test
    void givenEquipment_whenExecuting_thenUsesMapper() {
        Weapon weapon = new Weapon(
                new EquipmentId("longsword"),
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        EquipmentOutput output = new EquipmentOutput(
                "longsword",
                "Épée longue",
                "WEAPON",
                "1d8",
                "STRENGTH",
                null,
                null,
                null
        );

        when(repository.findAll()).thenReturn(List.of(weapon));
        when(mapper.toOutput(weapon)).thenReturn(output);

        useCase.execute();

        verify(mapper).toOutput(weapon);
    }
}
