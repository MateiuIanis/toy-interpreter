
package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GarbageCollectorConcurrencyTest {

    @TempDir
    Path dir;

    @Test
    void keepsLocationReachableOnlyFromChildSymTable() throws Exception {
        PrgState parent = PrgState.of(new VarDeclStmt("x", new IntType()));

        int address = parent.getHeap().allocate(new IntValue(42));

        PrgState child = new ForkStmt(new VarDeclStmt("x", new IntType()))
                .execute(parent)
                .orElseThrow();

        child.getSymTable().put(
                "r",
                new RefValue(address, new IntType())
        );

        assertFalse(parent.getSymTable().isDefined("r"));

        Controller controller = new Controller(
                new Repository(parent, dir.resolve("gc-log.txt").toString())
        );

        controller.collectGarbage(List.of(parent, child));

        assertTrue(parent.getHeap().isDefined(address));
        assertEquals(new IntValue(42), parent.getHeap().get(address));
    }
}
