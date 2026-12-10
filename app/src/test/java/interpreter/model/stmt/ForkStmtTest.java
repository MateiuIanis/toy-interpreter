
package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void forkCreatesChildWithNewIdAndSharedStructures() throws Exception {
        PrgState parent = PrgState.of(
                new VarDeclStmt("x", new IntType())
        );

        parent.getSymTable().put("x", new IntValue(10));

        ForkStmt fork = new ForkStmt(
                new AssignStmt("x", new interpreter.model.exp.ValueExp(new IntValue(20)))
        );

        PrgState child = fork.execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());

        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(parent.getSymTable().lookup("x"),
                child.getSymTable().lookup("x"));

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
    }

    @Test
    void changingChildSymTableDoesNotChangeParent() throws Exception {
        PrgState parent = PrgState.of(
                new VarDeclStmt("x", new IntType())
        );

        parent.getSymTable().put("x", new IntValue(10));

        PrgState child = new ForkStmt(
                new AssignStmt("x", new interpreter.model.exp.ValueExp(new IntValue(20)))
        ).execute(parent).orElseThrow();

        child.getSymTable().update("x", new IntValue(20));

        assertEquals(new IntValue(20), child.getSymTable().lookup("x"));
        assertEquals(new IntValue(10), parent.getSymTable().lookup("x"));
    }

    @Test
    void forkReturnsChildProgramState() throws Exception {
        PrgState parent = PrgState.of(
                new VarDeclStmt("x", new IntType())
        );

        var result = new ForkStmt(
                new PrintStmt(new interpreter.model.exp.ValueExp(new IntValue(5)))
        ).execute(parent);

        assertTrue(result.isPresent());
    }
}
