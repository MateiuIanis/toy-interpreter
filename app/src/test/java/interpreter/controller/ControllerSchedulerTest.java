
package interpreter.controller;

import interpreter.exceptions.ADTException;
import interpreter.model.PrgState;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerSchedulerTest {

    @TempDir
    Path dir;

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates() throws ADTException {
        PrgState running1 = PrgState.of(
                new VarDeclStmt("x", new IntType())
        );

        PrgState completed = PrgState.of(
                new VarDeclStmt("y", new IntType())
        );
        completed.getExeStack().pop();

        PrgState running2 = PrgState.of(
                new VarDeclStmt("z", new IntType())
        );

        Controller controller = new Controller(
                new Repository(running1, dir.resolve("scheduler-log.txt").toString())
        );

        List<PrgState> result = controller.removeCompletedPrg(
                List.of(running1, completed, running2)
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(running1));
        assertTrue(result.contains(running2));
        assertFalse(result.contains(completed));
    }


    @Test
    void example11ExecutesForkCorrectly() throws Exception {
        PrgState state = PrgState.of(Examples.EX11);

        Controller controller = new Controller(
                new Repository(state, dir.resolve("ex11-log.txt").toString())
        );

        controller.allStep();

        List<IntValue> expected = List.of(
                new IntValue(10),
                new IntValue(30),
                new IntValue(32),
                new IntValue(30)
        );

        assertEquals(
                expected.stream().collect(java.util.stream.Collectors.toSet()),
                state.getOut().toList().stream()
                        .map(v -> (IntValue) v)
                        .collect(java.util.stream.Collectors.toSet())
        );

        assertEquals(4, state.getOut().size());
    }

}
