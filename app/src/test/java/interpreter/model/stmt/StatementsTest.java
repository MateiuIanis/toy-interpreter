
package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.BoolValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class StatementsTest {

    @TempDir
    Path dir;

    private PrgState emptyState() {
        return PrgState.of(new VarDeclStmt("dummy", new IntType()));
    }

    @Test
    void assignReturnsEmpty() throws Exception {
        PrgState state = emptyState();
        state.getSymTable().put("x", new IntValue(1));

        assertTrue(new AssignStmt("x", new ValueExp(new IntValue(2)))
                .execute(state).isEmpty());
    }

    @Test
    void compReturnsEmpty() throws Exception {
        PrgState state = emptyState();

        IStmt stmt = new CompStmt(
                new VarDeclStmt("x", new IntType()),
                new VarDeclStmt("y", new IntType())
        );

        assertTrue(stmt.execute(state).isEmpty());
    }

    @Test
    void ifReturnsEmpty() throws Exception {
        PrgState state = emptyState();

        IStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new VarDeclStmt("x", new IntType()),
                new VarDeclStmt("y", new IntType())
        );

        assertTrue(stmt.execute(state).isEmpty());
    }

    @Test
    void newReturnsEmpty() throws Exception {
        PrgState state = emptyState();
        state.getSymTable().put("r",
                new RefValue(0, new IntType()));

        assertTrue(new NewStmt("r", new ValueExp(new IntValue(10)))
                .execute(state).isEmpty());
    }

    @Test
    void printReturnsEmpty() throws Exception {
        PrgState state = emptyState();

        assertTrue(new PrintStmt(new ValueExp(new IntValue(10)))
                .execute(state).isEmpty());
    }

    @Test
    void varDeclReturnsEmpty() throws Exception {
        PrgState state = emptyState();

        assertTrue(new VarDeclStmt("x", new IntType())
                .execute(state).isEmpty());
    }

    @Test
    void whileReturnsEmpty() throws Exception {
        PrgState state = emptyState();

        IStmt stmt = new WhileStmt(
                new ValueExp(new BoolValue(false)),
                new VarDeclStmt("x", new IntType())
        );

        assertTrue(stmt.execute(state).isEmpty());
    }

    @Test
    void writeHeapReturnsEmpty() throws Exception {
        PrgState state = emptyState();

        int address = state.getHeap().allocate(new IntValue(10));
        state.getSymTable().put("r",
                new RefValue(address, new IntType()));

        assertTrue(new WriteHeapStmt("r", new ValueExp(new IntValue(20)))
                .execute(state).isEmpty());
    }

    @Test
    void fileStatementsReturnEmpty() throws Exception {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, "42");

        PrgState state = emptyState();
        state.getSymTable().put("x", new IntValue(0));

        var fileExp = new ValueExp(new StringValue(file.toString()));

        assertTrue(new OpenRFileStmt(fileExp).execute(state).isEmpty());
        assertTrue(new ReadFileStmt(fileExp, "x").execute(state).isEmpty());
        assertEquals(new IntValue(42), state.getSymTable().lookup("x"));
        assertTrue(new CloseRFileStmt(fileExp).execute(state).isEmpty());
    }
}
