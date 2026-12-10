
package interpreter.model;

import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void programStateIdsAreDistinct() {
        PrgState state1 = PrgState.of(new VarDeclStmt("x", new IntType()));
        PrgState state2 = PrgState.of(new VarDeclStmt("y", new IntType()));

        assertNotEquals(state1.getId(), state2.getId());
    }

    @Test
    void isNotCompletedReflectsStackState() throws Exception {
        PrgState state = PrgState.of(new VarDeclStmt("x", new IntType()));

        assertTrue(state.isNotCompleted());

        state.getExeStack().pop();

        assertFalse(state.isNotCompleted());
    }
}
