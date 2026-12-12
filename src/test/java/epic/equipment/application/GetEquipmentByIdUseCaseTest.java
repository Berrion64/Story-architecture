package epic.equipment.application;

import epic.equipment.domain.Ability;
import epic.equipment.domain.EquipmentId;
import epic.equipment.domain.EquipmentNotFoundException;
import epic.equipment.domain.EquipmentRepository;
import epic.equipment.domain.Weapon;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetEquipmentByIdUseCaseTest {

    private static final String EQUIPMENT_ID = "longsword";

    @Mock
    private EquipmentRepository repository;

    @Mock
    private EquipmentOutputMapper mapper;

    private GetEquipmentByIdUseCase useCase;

    private EquipmentId id;
    private Weapon weapon;
    private EquipmentOutput output;

    @BeforeEach
    void setUp() {
        useCase = new GetEquipmentByIdUseCase(repository, mapper);

        id = new EquipmentId(EQUIPMENT_ID);

        weapon = new Weapon(
                id,
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        output = new EquipmentOutput(
                EQUIPMENT_ID,
                "Épée longue",
                "WEAPON",
                "1d8",
                "STRENGTH",
                null,
                null,
                null
        );
    }

    @Test
    void givenExistingEquipmentId_whenExecuting_thenReturnsEquipmentOutput() {
        when(repository.findById(id))
                .thenReturn(Optional.of(weapon));

        when(mapper.toOutput(weapon))
                .thenReturn(output);

        EquipmentOutput result = useCase.execute(EQUIPMENT_ID);

        assertThat(result).isEqualTo(output);
    }

    @Test
    void givenExistingEquipmentId_whenExecuting_thenSearchesRepository() {
        when(repository.findById(id))
                .thenReturn(Optional.of(weapon));

        useCase.execute(EQUIPMENT_ID);

        verify(repository).findById(id);
    }

    @Test
    void givenExistingEquipmentId_whenExecuting_thenMapsEquipment() {
        when(repository.findById(id))
                .thenReturn(Optional.of(weapon));

        useCase.execute(EQUIPMENT_ID);

        verify(mapper).toOutput(weapon);
    }

    @Test
    void givenUnknownEquipmentId_whenExecuting_thenThrowsEquipmentNotFoundException() {
        EquipmentId unknownId = new EquipmentId("unknown-equipment");

        when(repository.findById(unknownId))
                .thenReturn(Optional.empty());

        assertThrows(
                EquipmentNotFoundException.class,
                () -> useCase.execute("unknown-equipment")
        );
    }

    @Test
    void givenUnknownEquipmentId_whenExecuting_thenExceptionContainsIdentifier() {
        EquipmentId unknownId = new EquipmentId("unknown-equipment");

        when(repository.findById(unknownId))
                .thenReturn(Optional.empty());

        EquipmentNotFoundException exception = assertThrows(
                EquipmentNotFoundException.class,
                () -> useCase.execute("unknown-equipment")
        );

        assertThat(exception.getMessage())
                .contains("unknown-equipment");
    }

    @Test
    void givenUnknownEquipmentId_whenExecuting_thenDoesNotCallMapper() {
        EquipmentId unknownId = new EquipmentId("unknown-equipment");

        when(repository.findById(unknownId))
                .thenReturn(Optional.empty());

        assertThrows(
                EquipmentNotFoundException.class,
                () -> useCase.execute("unknown-equipment")
        );

        verifyNoInteractions(mapper);
    }
}